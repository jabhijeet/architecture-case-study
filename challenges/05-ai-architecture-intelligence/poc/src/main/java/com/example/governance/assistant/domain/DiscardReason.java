package com.example.governance.assistant.domain;

/** Why a guardrail removed a proposal. */
public enum DiscardReason {
    UNKNOWN_FIELD,
    MISSING_CITATION,
    UNSUPPORTED_CITATION,
    INVALID_VALUE,
    DUPLICATE;

    /** A claim with no evidence in the document: the metric for invented facts. */
    public boolean isUnsupportedClaim() {
        return this == MISSING_CITATION || this == UNSUPPORTED_CITATION;
    }
}
