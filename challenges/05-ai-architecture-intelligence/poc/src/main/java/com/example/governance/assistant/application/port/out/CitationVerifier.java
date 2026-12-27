package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.VerifierVerdict;

/**
 * Driven port: the second check on a key field. Asked one narrow question: does this sentence, read on its own,
 * establish this value? It sees the cited sentence and the field's allowed values, not the drafting model's
 * reasoning. It also names any sentence in the document that contradicts the value.
 * Implementations: recorded responses and a live model, selected by {@code governance.ai.mode}.
 */
public interface CitationVerifier {

    /**
     * @throws AiModelUnavailableException when no verdict can be produced; never answered on the model's behalf
     */
    VerifierVerdict verify(DesignDocument document, ManifestField field, String value, String citedSentence);

    /** False when the check is switched off; fields are then marked not checked rather than verified. */
    default boolean enabled() {
        return true;
    }

    /** The kill switch: the drafting flow keeps working, and every key field shows it was not checked. */
    static CitationVerifier off() {
        return new CitationVerifier() {
            @Override
            public VerifierVerdict verify(DesignDocument document, ManifestField field, String value,
                                          String citedSentence) {
                throw new IllegalStateException("The second check is switched off");
            }

            @Override
            public boolean enabled() {
                return false;
            }
        };
    }
}
