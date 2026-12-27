package com.example.governance.assistant.adapter.out.ai;

import com.example.governance.assistant.adapter.out.examples.ExampleFiles;
import com.example.governance.assistant.application.port.out.AiModelUnavailableException;
import com.example.governance.assistant.application.port.out.CitationVerifier;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.VerifierVerdict;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Replays recorded verdicts of the second check, keyed by document SHA-256 and field. A field without a recording
 * fails loudly, as in the recorded drafting adapter: a verdict is never made up.
 */
public class RecordedCitationVerifier implements CitationVerifier {

    private final Map<String, Map<String, VerifierVerdict>> verdictsByDocumentHash = new HashMap<>();

    public RecordedCitationVerifier(ExampleFiles files, ObjectMapper mapper) {
        for (DesignDocument document : files.documents()) {
            files.recordedVerification(document.name()).ifPresent(json -> {
                Map<String, VerifierVerdict> byField = new HashMap<>();
                mapper.readValue(json, RecordedVerdicts.class).verdicts().forEach(v -> byField.put(v.field(),
                        new VerifierVerdict(parse(v.verdict()), v.reason(), v.contradiction())));
                verdictsByDocumentHash.put(document.sha256(), byField);
            });
        }
    }

    @Override
    public VerifierVerdict verify(DesignDocument document, ManifestField field, String value, String citedSentence) {
        VerifierVerdict verdict = verdictsByDocumentHash.getOrDefault(document.sha256(), Map.of()).get(field.key());
        if (verdict == null) {
            throw new AiModelUnavailableException("No recorded second-check verdict for " + field.key() + " in '"
                    + document.name() + "'. Recorded mode only covers the unchanged example documents; restart "
                    + "with governance.ai.mode=claude, or switch the check off with "
                    + "governance.ai.verification.enabled=false.");
        }
        return verdict;
    }

    static VerifierVerdict.Verdict parse(String text) {
        return VerifierVerdict.Verdict.valueOf(text.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }

    record RecordedVerdicts(List<RecordedVerdict> verdicts) {
    }

    record RecordedVerdict(String field, String verdict, String reason, String contradiction) {
    }
}
