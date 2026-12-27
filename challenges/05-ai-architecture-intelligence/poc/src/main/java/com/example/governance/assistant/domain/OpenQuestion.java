package com.example.governance.assistant.domain;

/**
 * A question for the delivery team that must be answered before the tollgate.
 * The source shows whether the model raised it or a deterministic check did.
 */
public record OpenQuestion(Source source, String text) {

    public enum Source {
        /** Raised by the drafting model. */
        MODEL,
        /** A manifest field has no value after the guardrails. */
        COMPLETENESS_CHECK,
        /** A vendor named in the document is not in the enterprise vendor register. */
        VENDOR_REGISTER_CHECK,
        /** The second check could not confirm that a key field's cited sentence supports its value. */
        CITATION_CHECK
    }
}
