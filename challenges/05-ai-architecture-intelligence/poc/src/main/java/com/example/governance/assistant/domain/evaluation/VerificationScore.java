package com.example.governance.assistant.domain.evaluation;

/**
 * How well the second check separates wrong key values from right ones, measured on the labelled set.
 * Both error types matter: a missed wrong value reaches the gate unflagged, and a false alarm costs reviewer time
 * and teaches reviewers to ignore the flag.
 *
 * @param keyFieldsChecked  key fields that went through the second check
 * @param wrongValuesCaught wrong values the check disputed
 * @param wrongValuesMissed wrong values the check verified
 * @param falseAlarms       right values the check disputed
 */
public record VerificationScore(int keyFieldsChecked, int wrongValuesCaught, int wrongValuesMissed, int falseAlarms) {

    public static final VerificationScore NONE = new VerificationScore(0, 0, 0, 0);

    public VerificationScore plus(VerificationScore other) {
        return new VerificationScore(keyFieldsChecked + other.keyFieldsChecked,
                wrongValuesCaught + other.wrongValuesCaught, wrongValuesMissed + other.wrongValuesMissed,
                falseAlarms + other.falseAlarms);
    }
}
