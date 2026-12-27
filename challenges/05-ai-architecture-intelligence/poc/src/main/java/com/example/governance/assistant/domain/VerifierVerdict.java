package com.example.governance.assistant.domain;

/**
 * Raw answer of the second check for one key field. Like every model output it is a proposal: {@link CitationCheck}
 * decides what it means for the draft, and a person still reviews the field.
 *
 * @param contradiction a sentence the verifier says contradicts the value; kept only if found word for word
 */
public record VerifierVerdict(Verdict verdict, String reason, String contradiction) {

    public enum Verdict {
        /** The cited sentence, read on its own, establishes the value. */
        ENTAILED,
        /** The cited sentence does not establish the value, or points elsewhere. */
        NOT_ENTAILED,
        /** The sentence is too vague to tell. */
        CANNOT_TELL
    }
}
