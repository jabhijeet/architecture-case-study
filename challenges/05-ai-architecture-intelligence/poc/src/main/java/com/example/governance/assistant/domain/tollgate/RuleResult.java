package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The result of one rule, carrying the rule ID and version so traceability is structural, not optional.
 *
 * @param factsUsed  the value of every fact the rule read, or {@code (missing)}
 * @param escalateTo role that must act on a fail or insufficient-information; {@code null} otherwise
 */
public record RuleResult(String ruleId, String ruleVersion, String owner, Outcome outcome, String reason,
                         Map<String, String> factsUsed, String exceptionId, LocalDate exceptionExpires,
                         String escalateTo, int responseWorkingDays) {

    public RuleResult {
        factsUsed = Collections.unmodifiableMap(new LinkedHashMap<>(factsUsed));
    }
}
