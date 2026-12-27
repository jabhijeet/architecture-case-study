package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.out.CitationVerifier;
import com.example.governance.assistant.domain.AcceptedField;
import com.example.governance.assistant.domain.CitationCheck;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.Verification;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the second check on every accepted key field. Shared by drafting and by the offline evaluation, so the
 * evaluation measures exactly what reviewers see.
 */
public class KeyFieldVerification {

    private final CitationVerifier verifier;
    private final CitationCheck check = new CitationCheck();

    public KeyFieldVerification(CitationVerifier verifier) {
        this.verifier = verifier;
    }

    public Map<ManifestField, Verification> verify(DesignDocument document, List<AcceptedField> accepted) {
        Map<ManifestField, Verification> result = new EnumMap<>(ManifestField.class);
        for (AcceptedField field : accepted) {
            if (!field.field().keyField()) {
                continue;
            }
            if (!verifier.enabled()) {
                result.put(field.field(), Verification.notChecked("The second check is switched off"));
                continue;
            }
            String sentence = check.citedSentence(document, field.citation());
            result.put(field.field(), check.judge(
                    verifier.verify(document, field.field(), field.value(), sentence), document));
        }
        return result;
    }
}
