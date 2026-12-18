package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * An exception from the exception register (Challenge 4), granted for one solution, one rule, and the rule version
 * it was assessed against. The register is not trusted blindly: {@link #problemWith} re-checks every exception
 * against the rule's own exception policy at the gate.
 */
public record ApprovedException(String id, String solution, String ruleId, String ruleVersion, String approvedBy,
                                LocalDate approvedOn, LocalDate expires, String condition) {

    /** True when this exception was raised for this solution and rule, whether or not it is still valid. */
    public boolean concerns(String solutionId, String rule) {
        return solution.equals(solutionId) && ruleId.equals(rule);
    }

    /**
     * Why this exception cannot cover a fail of the rule today, or empty when it can. Checked in a fixed order so
     * the reason in the evidence record is predictable.
     */
    public Optional<String> problemWith(GovernanceRule rule, LocalDate today) {
        GovernanceRule.ExceptionPolicy policy = rule.exceptionPolicy();
        if (!policy.allowed()) {
            return Optional.of("Exception " + id + " cannot apply: " + rule.id() + " does not allow exceptions.");
        }
        if (today.isAfter(expires)) {
            return Optional.of("Exception " + id + " expired on " + expires + ".");
        }
        if (today.isBefore(approvedOn)) {
            return Optional.of("Exception " + id + " is dated " + approvedOn + ", after the assessment date.");
        }
        if (!policy.approver().equals(approvedBy)) {
            return Optional.of("Exception " + id + " was approved by " + approvedBy + ", but only "
                    + policy.approver() + " may approve exceptions to " + rule.id() + ".");
        }
        long days = ChronoUnit.DAYS.between(approvedOn, expires);
        if (days > policy.maxDurationDays()) {
            return Optional.of("Exception " + id + " runs " + days + " days, more than the "
                    + policy.maxDurationDays() + " allowed by " + rule.id() + ".");
        }
        if (GovernanceRule.majorOf(ruleVersion) != rule.majorVersion()) {
            return Optional.of("Exception " + id + " was granted against " + rule.id() + " v" + ruleVersion
                    + "; v" + rule.version() + " is a new major version and needs a new exception.");
        }
        return Optional.empty();
    }
}
