package com.example.governance.assistant.domain.tollgate;

import java.util.Locale;

/** Per-rule outcome of a tollgate check. The four outcomes of Challenge 3, plus not-applicable for rules out of scope. */
public enum Outcome {
    PASS,
    FAIL,
    EXCEPTION,
    INSUFFICIENT_INFORMATION,
    NOT_APPLICABLE;

    /** The spelling used in the designs and in evidence records, for example {@code insufficient-information}. */
    public String label() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /** Fail and insufficient-information block the gate. Missing information is never treated as compliance. */
    public boolean blocksGate() {
        return this == FAIL || this == INSUFFICIENT_INFORMATION;
    }
}
