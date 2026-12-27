package com.example.governance.assistant.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * The deterministic half of the second check. It finds the whole sentence behind a citation (the verifier judges the
 * sentence, not a fragment), and turns the verifier's verdict into a {@link Verification}.
 *
 * <p>Rules: only ENTAILED verifies; NOT_ENTAILED and CANNOT_TELL both dispute, because a key fact that cannot be shown
 * to follow from its own quote needs a person. A contradicting sentence is shown only if it is in the document word
 * for word, the same test the guardrails apply to citations.
 */
public final class CitationCheck {

    /** The sentence (or line) of the document that contains the citation; the citation itself if none is found. */
    public String citedSentence(DesignDocument document, String citation) {
        String wanted = DraftGuardrails.normalizeForSearch(citation);
        return Arrays.stream(document.text().split("(?<=[.!?])\\s+|\\R"))
                .map(String::trim)
                .filter(s -> DraftGuardrails.normalizeForSearch(s).contains(wanted))
                .findFirst()
                .orElse(citation);
    }

    public Verification judge(VerifierVerdict verdict, DesignDocument document) {
        if (verdict.verdict() == VerifierVerdict.Verdict.ENTAILED) {
            return new Verification(Verification.Status.VERIFIED, verdict.reason(), null);
        }
        String contradiction = Optional.ofNullable(verdict.contradiction())
                .map(String::trim)
                .filter(c -> !c.isEmpty())
                .filter(c -> DraftGuardrails.normalizeForSearch(document.text())
                        .contains(DraftGuardrails.normalizeForSearch(c)))
                .orElse(null);
        return new Verification(Verification.Status.DISPUTED, verdict.reason(), contradiction);
    }
}
