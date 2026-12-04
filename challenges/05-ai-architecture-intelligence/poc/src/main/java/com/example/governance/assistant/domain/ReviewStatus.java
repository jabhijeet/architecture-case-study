package com.example.governance.assistant.domain;

/** Review state of one manifest field. Only PROPOSED blocks finalisation. */
public enum ReviewStatus {
    /** Proposed by the model, not yet reviewed. */
    PROPOSED,
    /** Model value accepted unchanged by a reviewer. */
    CONFIRMED,
    /** Model value replaced by a reviewer. */
    EDITED,
    /** Value supplied by a reviewer for a field the model did not propose. */
    ADDED,
    /** Model value removed by a reviewer; the field is left out of the manifest. */
    REJECTED
}
