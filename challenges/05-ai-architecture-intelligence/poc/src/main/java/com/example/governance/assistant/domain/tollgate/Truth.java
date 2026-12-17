package com.example.governance.assistant.domain.tollgate;

/** Three-valued result of a condition. UNKNOWN means a fact the condition needs is missing. */
public enum Truth {
    TRUE,
    FALSE,
    UNKNOWN;

    static Truth of(boolean value) {
        return value ? TRUE : FALSE;
    }
}
