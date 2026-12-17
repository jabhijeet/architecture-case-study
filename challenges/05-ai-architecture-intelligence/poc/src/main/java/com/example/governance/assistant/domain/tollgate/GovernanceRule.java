package com.example.governance.assistant.domain.tollgate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * One governance rule as released in a rule bundle (Challenge 2). The rule, not the evaluator, says who owns it,
 * when it applies, which outcome results, whether exceptions are allowed, and where non-pass results go.
 *
 * @param insufficientWhen      conditions that make the rule undecidable even when its facts are present
 *                              (for example, a vendor assessment still in progress); {@code null} if none
 * @param escalateFail          role that receives a fail
 * @param escalateInsufficient  role that receives an insufficient-information result
 */
public record GovernanceRule(String id, String version, String title, String owner, String rationale,
                             Set<Gate> gates, Condition appliesWhen, Condition insufficientWhen, Condition passWhen,
                             boolean exceptionAllowed, String exceptionApprover,
                             String escalateFail, String escalateInsufficient, int responseWorkingDays,
                             String failMessage) {

    public GovernanceRule {
        requireText(id, "id");
        requireText(version, "version");
        requireText(owner, "owner");
        Objects.requireNonNull(passWhen, "Rule " + id + " needs a pass condition");
        gates = Set.copyOf(gates);
        if (gates.isEmpty()) {
            throw new IllegalArgumentException("Rule " + id + " must name at least one gate");
        }
        appliesWhen = appliesWhen == null ? new Condition.Always() : appliesWhen;
        requireText(escalateFail, "escalation.fail");
        requireText(escalateInsufficient, "escalation.insufficient_information");
    }

    /** Every fact the rule reads, in a stable order, recorded in evidence as the facts used. */
    public List<String> fieldsUsed() {
        List<String> fields = new ArrayList<>();
        List<Condition> conditions = insufficientWhen == null
                ? List.of(appliesWhen, passWhen)
                : List.of(appliesWhen, insufficientWhen, passWhen);
        conditions.forEach(c -> c.fields().stream().filter(f -> !fields.contains(f)).forEach(fields::add));
        return List.copyOf(fields);
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Rule field '" + name + "' is required");
        }
    }
}
