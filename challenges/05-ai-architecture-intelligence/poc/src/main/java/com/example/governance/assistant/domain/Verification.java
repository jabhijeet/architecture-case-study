package com.example.governance.assistant.domain;

/**
 * Outcome of the second check on one AI-proposed field, shown to the reviewer and kept in the evidence lineage.
 * A dispute never changes the value: it flags the field so the reviewer decides with the reason in front of them.
 */
public record Verification(Status status, String reason, String contradiction) {

    public enum Status {
        /** The cited sentence supports the value. */
        VERIFIED,
        /** The second check could not confirm that the cited sentence supports the value. */
        DISPUTED,
        /** Not a key field, or the second check is switched off. */
        NOT_CHECKED
    }

    public static Verification notChecked(String reason) {
        return new Verification(Status.NOT_CHECKED, reason, null);
    }
}
