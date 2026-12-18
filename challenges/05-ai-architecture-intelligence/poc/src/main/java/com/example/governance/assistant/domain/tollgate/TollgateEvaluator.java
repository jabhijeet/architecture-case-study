package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The deterministic tollgate check of Challenge 3. A pure function: the same facts, bundle, exceptions and date
 * always give the same result. The evidence record keeps all four (facts and their hash, bundle reference and
 * digest, exceptions considered, assessment time), so any decision can be reproduced from it.
 *
 * <p>Order per rule: in force, then scope, then insufficient-information conditions, then the pass condition, then
 * the exception lookup. A fact needed at any step that is missing gives insufficient-information, never pass. Only
 * a fail can be turned into an exception, and only by an exception for this solution and rule that also meets the
 * rule's own exception policy (approver, maximum duration, same major rule version, not expired).
 */
public class TollgateEvaluator {

    public GateAssessment assess(RuleBundle bundle, Gate gate, String solution, Facts facts,
                                 List<ApprovedException> exceptions, LocalDate today) {
        List<RuleResult> results = bundle.rules().stream()
                .filter(rule -> rule.gates().contains(gate))
                .map(rule -> evaluate(rule, solution, facts, exceptions, today))
                .toList();
        GateDecision decision = results.stream().anyMatch(r -> r.outcome().blocksGate())
                ? GateDecision.BLOCKED
                : GateDecision.PROCEED;
        return new GateAssessment(gate, bundle.reference(), bundle.sha256(), results, decision, exceptions);
    }

    RuleResult evaluate(GovernanceRule rule, String solution, Facts facts, List<ApprovedException> exceptions,
                        LocalDate today) {
        Map<String, String> used = new LinkedHashMap<>();
        rule.fieldsUsed().forEach(f -> used.put(f, facts.display(f)));

        if (!rule.lifecycle().inForceOn(today)) {
            return result(rule, Outcome.NOT_APPLICABLE, "Not yet in force; effective from "
                    + rule.lifecycle().effectiveFrom(), used, null, null);
        }
        Truth applies = rule.appliesWhen().evaluate(facts);
        if (applies == Truth.UNKNOWN) {
            return insufficient(rule, used, "Cannot decide whether the rule applies; " + undecided(rule.appliesWhen(), facts));
        }
        if (applies == Truth.FALSE) {
            return result(rule, Outcome.NOT_APPLICABLE, "Out of scope for this solution", used, null, null);
        }
        if (rule.insufficientWhen() != null && rule.insufficientWhen().evaluate(facts) != Truth.FALSE) {
            return insufficient(rule, used, "The facts needed to decide are missing or not yet final: "
                    + describe(rule.insufficientWhen(), facts));
        }
        Truth passes = rule.passWhen().evaluate(facts);
        if (passes == Truth.UNKNOWN) {
            return insufficient(rule, used, "Cannot decide; " + undecided(rule.passWhen(), facts));
        }
        if (passes == Truth.TRUE) {
            return result(rule, Outcome.PASS, "Requirement met", used, null, null);
        }
        return failOrException(rule, solution, used, exceptions, today);
    }

    private RuleResult failOrException(GovernanceRule rule, String solution, Map<String, String> used,
                                       List<ApprovedException> exceptions, LocalDate today) {
        List<ApprovedException> raised = exceptions.stream().filter(e -> e.concerns(solution, rule.id())).toList();
        Optional<ApprovedException> valid = raised.stream()
                .filter(e -> e.problemWith(rule, today).isEmpty())
                .findFirst();
        if (valid.isPresent()) {
            ApprovedException e = valid.get();
            return new RuleResult(rule.id(), rule.version(), rule.owner(), Outcome.EXCEPTION,
                    rule.failMessage() + " Covered by " + e.id() + ", approved by " + e.approvedBy()
                            + " until " + e.expires() + ".",
                    used, e.id(), e.expires(), null, 0);
        }
        String reason = raised.stream().findFirst()
                .flatMap(e -> e.problemWith(rule, today))
                .map(problem -> rule.failMessage() + " " + problem)
                .orElse(rule.failMessage());
        return result(rule, Outcome.FAIL, reason, used, rule.escalateFail(), null);
    }

    private static RuleResult insufficient(GovernanceRule rule, Map<String, String> used, String reason) {
        return result(rule, Outcome.INSUFFICIENT_INFORMATION, reason, used, rule.escalateInsufficient(), null);
    }

    private static RuleResult result(GovernanceRule rule, Outcome outcome, String reason, Map<String, String> used,
                                     String escalateTo, String exceptionId) {
        int days = escalateTo == null ? 0 : rule.responseWorkingDays();
        return new RuleResult(rule.id(), rule.version(), rule.owner(), outcome, reason, used, exceptionId, null,
                escalateTo, days);
    }

    /** Names the missing facts, or, when all are present, the values the condition could not decide on. */
    private static String undecided(Condition condition, Facts facts) {
        List<String> absent = condition.fields().stream().filter(f -> !facts.has(f)).toList();
        return absent.isEmpty()
                ? "the values are not usable: " + describe(condition, facts)
                : "missing: " + String.join(", ", absent);
    }

    private static String describe(Condition condition, Facts facts) {
        return String.join("; ", condition.fields().stream().map(f -> f + " = " + facts.display(f)).toList());
    }
}
