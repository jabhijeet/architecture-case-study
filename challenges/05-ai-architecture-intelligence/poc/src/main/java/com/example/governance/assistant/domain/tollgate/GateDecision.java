package com.example.governance.assistant.domain.tollgate;

/** Combined result of all rules at one gate. */
public enum GateDecision {
    /** Every rule passed, was not applicable, or is covered by a valid approved exception. */
    PROCEED,
    /** At least one rule failed or lacked information; the gate stops and the result is routed to the owner. */
    BLOCKED
}
