package com.example.governance.assistant.domain.tollgate;

import java.time.LocalDate;

/** An exception from the exception register (Challenge 4), granted by the rule owner for one solution and one rule. */
public record ApprovedException(String id, String solution, String ruleId, String approvedBy, LocalDate expires,
                                String condition) {

    public boolean covers(String solutionName, String rule, LocalDate today) {
        return solution.equals(solutionName) && ruleId.equals(rule) && !today.isAfter(expires);
    }
}
