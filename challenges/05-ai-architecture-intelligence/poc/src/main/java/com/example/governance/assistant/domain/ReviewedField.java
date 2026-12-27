package com.example.governance.assistant.domain;

/**
 * A field and its review state. Keeps the model's proposal, its citation and the second check's result next to the
 * reviewer's decision, so evidence shows what the AI said, whether it held up, and what a human accepted.
 */
public record ReviewedField(ManifestField field, String proposedValue, String citation, Confidence confidence,
                            Verification verification, ReviewStatus status, String finalValue, String reviewer) {

    static ReviewedField proposed(AcceptedField accepted, Verification verification) {
        return new ReviewedField(accepted.field(), accepted.value(), accepted.citation(), accepted.confidence(),
                verification, ReviewStatus.PROPOSED, null, null);
    }

    static ReviewedField addedByHuman(ManifestField field, String value, String reviewer) {
        return new ReviewedField(field, null, null, null, Verification.notChecked("Entered by a reviewer"),
                ReviewStatus.ADDED, value, reviewer);
    }

    ReviewedField confirmedBy(String reviewer) {
        if (proposedValue == null) {
            // A human-added field has nothing to confirm; it is already a human decision.
            return this;
        }
        return new ReviewedField(field, proposedValue, citation, confidence, verification, ReviewStatus.CONFIRMED,
                proposedValue, reviewer);
    }

    ReviewedField editedBy(String value, String reviewer) {
        ReviewStatus newStatus = proposedValue == null ? ReviewStatus.ADDED : ReviewStatus.EDITED;
        return new ReviewedField(field, proposedValue, citation, confidence, verification, newStatus, value, reviewer);
    }

    ReviewedField rejectedBy(String reviewer) {
        return new ReviewedField(field, proposedValue, citation, confidence, verification, ReviewStatus.REJECTED, null,
                reviewer);
    }

    FieldSource source() {
        return switch (status) {
            case CONFIRMED -> FieldSource.AI_PROPOSED_HUMAN_CONFIRMED;
            case EDITED -> FieldSource.AI_PROPOSED_HUMAN_EDITED;
            case ADDED -> FieldSource.HUMAN_ENTERED;
            case PROPOSED, REJECTED -> throw new IllegalStateException("Field " + field.key() + " has no final value");
        };
    }
}
