package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * One governance rule as released in a rule bundle (Challenge 2). The rule, not the evaluator, says who owns it,
 * when it is in force, when it applies, which outcome results, which exceptions are acceptable, and where non-pass
 * results go.
 *
 * @param insufficientWhen      conditions that make the rule undecidable even when its facts are present
 *                              (for example, a vendor assessment still in progress); {@code null} if none
 * @param escalateFail          role that receives a fail
 * @param escalateInsufficient  role that receives an insufficient-information result
 */
public record GovernanceRule(String id, String version, String title, String owner, String rationale,
                             Lifecycle lifecycle, Set<Gate> gates, Condition appliesWhen, Condition insufficientWhen,
                             Condition passWhen, ExceptionPolicy exceptionPolicy,
                             String escalateFail, String escalateInsufficient, int responseWorkingDays,
                             String failMessage) {

    public GovernanceRule {
        requireText(id, "id");
        requireText(version, "version");
        if (!version.matches("\\d+\\.\\d+\\.\\d+")) {
            throw new IllegalArgumentException("Rule " + id + " version must be MAJOR.MINOR.PATCH, found " + version);
        }
        requireText(owner, "owner");
        Objects.requireNonNull(lifecycle, "Rule " + id + " needs effective_from and review_by");
        Objects.requireNonNull(passWhen, "Rule " + id + " needs a pass condition");
        Objects.requireNonNull(exceptionPolicy, "Rule " + id + " needs an exception policy");
        gates = Set.copyOf(gates);
        if (gates.isEmpty()) {
            throw new IllegalArgumentException("Rule " + id + " must name at least one gate");
        }
        appliesWhen = appliesWhen == null ? new Condition.Always() : appliesWhen;
        requireText(escalateFail, "escalation.fail");
        requireText(escalateInsufficient, "escalation.insufficient_information");
    }

    /** When the rule is in force and when its owner must review it. */
    public record Lifecycle(LocalDate effectiveFrom, LocalDate reviewBy) {
        public Lifecycle {
            Objects.requireNonNull(effectiveFrom, "effective_from is required");
            Objects.requireNonNull(reviewBy, "review_by is required");
            if (reviewBy.isBefore(effectiveFrom)) {
                throw new IllegalArgumentException("review_by " + reviewBy + " is before effective_from " + effectiveFrom);
            }
        }

        public boolean inForceOn(LocalDate day) {
            return !day.isBefore(effectiveFrom);
        }
    }

    /**
     * Whether a fail may be covered by an exception, who may approve one, and for how long at most.
     * The gate checks every exception against this policy instead of trusting the register.
     */
    public record ExceptionPolicy(boolean allowed, String approver, int maxDurationDays) {
        public ExceptionPolicy {
            if (allowed && (approver == null || approver.isBlank() || maxDurationDays <= 0)) {
                throw new IllegalArgumentException("an exception policy that allows exceptions needs an approver "
                        + "and a positive max_duration_days");
            }
        }

        public static ExceptionPolicy notAllowed() {
            return new ExceptionPolicy(false, null, 0);
        }
    }

    public boolean exceptionAllowed() {
        return exceptionPolicy.allowed();
    }

    public String exceptionApprover() {
        return exceptionPolicy.approver();
    }

    /** The MAJOR part of the version. A new major version is a stricter or different requirement. */
    public int majorVersion() {
        return majorOf(version);
    }

    static int majorOf(String version) {
        try {
            return Integer.parseInt(version.split("\\.")[0]);
        } catch (RuntimeException e) {
            return -1;
        }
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
