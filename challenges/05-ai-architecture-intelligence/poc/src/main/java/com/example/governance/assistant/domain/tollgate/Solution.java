package com.example.governance.assistant.domain.tollgate;

import java.util.List;

/**
 * A solution as registered in the service catalogue. The catalogue ID, not the design document's file name, is what
 * exceptions and evidence records are keyed on.
 *
 * @param accountableReviewers people who may confirm a manifest that goes to the gate for this solution
 */
public record Solution(String id, String name, String ownerTeam, List<String> accountableReviewers) {

    public Solution {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Solution ID is required");
        }
        accountableReviewers = List.copyOf(accountableReviewers);
    }

    public boolean acceptsReviewer(String reviewer) {
        return accountableReviewers.contains(reviewer);
    }
}
