package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The deterministic tollgate check of Challenge 3. A pure function: the same facts, bundle, exceptions and date
 * always give the same result, so any decision can be reproduced from the evidence record.
 *
 * <p>Order per rule: scope, then insufficient-information conditions, then the pass condition, then the exception
 * lookup. A fact needed at any step that is missing gives insufficient-information, never pass. Only a fail can be
 * turned into an exception, and only by an approved, unexpired exception for this solution and rule.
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
        return new GateAssessment(gate, bundle.reference(), results, decision);
    }

    RuleResult evaluate(GovernanceRule rule, String solution, Facts facts, List<ApprovedException> exceptions,
                        LocalDate today) {
        Map<String, String> used = new LinkedHashMap<>();
        rule.fieldsUsed().forEach(f -> used.put(f, facts.display(f)));

        Truth applies = rule.appliesWhen().evaluate(facts);
        if (applies == Truth.UNKNOWN) {
            return insufficient(rule, used, "Cannot decide whether the rule applies; missing: "
                    + missing(rule.appliesWhen(), facts));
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
            return insufficient(rule, used, "Missing: " + missing(rule.passWhen(), facts));
        }
        if (passes == Truth.TRUE) {
            return result(rule, Outcome.PASS, "Requirement met", used, null, null);
        }
        return failOrException(rule, solution, used, exceptions, today);
    }

    private RuleResult failOrException(GovernanceRule rule, String solution, Map<String, String> used,
                                       List<ApprovedException> exceptions, LocalDate today) {
        if (rule.exceptionAllowed()) {
            Optional<ApprovedException> valid = exceptions.stream()
                    .filter(e -> e.covers(solution, rule.id(), today))
                    .findFirst();
            if (valid.isPresent()) {
                ApprovedException e = valid.get();
                return new RuleResult(rule.id(), rule.version(), rule.owner(), Outcome.EXCEPTION,
                        rule.failMessage() + " Covered by " + e.id() + ", approved by " + e.approvedBy()
                                + " until " + e.expires() + ".",
                        used, e.id(), e.expires(), null, 0);
            }
            Optional<ApprovedException> expired = exceptions.stream()
                    .filter(e -> e.solution().equals(solution) && e.ruleId().equals(rule.id()))
                    .findFirst();
            if (expired.isPresent()) {
                return result(rule, Outcome.FAIL, rule.failMessage() + " Exception " + expired.get().id()
                        + " expired on " + expired.get().expires() + ".", used, rule.escalateFail(), null);
            }
        }
        return result(rule, Outcome.FAIL, rule.failMessage(), used, rule.escalateFail(), null);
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

    private static String missing(Condition condition, Facts facts) {
        List<String> absent = condition.fields().stream().filter(f -> !facts.has(f)).toList();
        return absent.isEmpty() ? describe(condition, facts) : String.join(", ", absent);
    }

    private static String describe(Condition condition, Facts facts) {
        return String.join("; ", condition.fields().stream().map(f -> f + " = " + facts.display(f)).toList());
    }
}
