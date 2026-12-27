package com.example.governance.assistant.domain.evaluation;

import com.example.governance.assistant.domain.AcceptedField;
import com.example.governance.assistant.domain.DraftGuardrails.GuardrailResult;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.Verification;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Field-level scoring of one draft against its labelled manifest.
 * <ul>
 *   <li>true positive: field proposed with the expected value</li>
 *   <li>false positive: field proposed with a wrong value, or proposed although the document does not state it</li>
 *   <li>false negative: expected field missing or wrong</li>
 *   <li>unsupported claim: proposal removed because its citation is missing or not in the document</li>
 * </ul>
 * Scores are computed on what survives the guardrails, which is what a reviewer actually sees.
 */
public final class ExtractionScorer {

    public DocumentScore score(LabelledDocument labelled, GuardrailResult result) {
        Map<ManifestField, String> proposed = new EnumMap<>(ManifestField.class);
        for (AcceptedField accepted : result.accepted()) {
            proposed.put(accepted.field(), accepted.value());
        }

        int truePositives = 0;
        int falsePositives = 0;
        int falseNegatives = 0;
        List<FieldMismatch> mismatches = new ArrayList<>();

        for (ManifestField field : ManifestField.values()) {
            String expected = labelled.expected().get(field);
            String actual = proposed.get(field);
            if (expected == null && actual == null) {
                continue;
            }
            if (Objects.equals(expected, actual)) {
                truePositives++;
                continue;
            }
            if (actual != null) {
                falsePositives++;
            }
            if (expected != null) {
                falseNegatives++;
            }
            mismatches.add(new FieldMismatch(field.key(), expected, actual));
        }

        int unsupportedClaims = (int) result.discarded().stream()
                .filter(d -> d.reason().isUnsupportedClaim())
                .count();
        int proposals = result.accepted().size() + result.discarded().size();

        return new DocumentScore(labelled.document().name(), truePositives, falsePositives, falseNegatives,
                unsupportedClaims, proposals, mismatches);
    }

    /** Scores the second check: did it dispute the wrong key values and leave the right ones alone? */
    public VerificationScore scoreVerification(LabelledDocument labelled, List<AcceptedField> accepted,
                                               Map<ManifestField, Verification> verified) {
        int checked = 0;
        int caught = 0;
        int missed = 0;
        int falseAlarms = 0;
        for (AcceptedField field : accepted) {
            Verification v = verified.get(field.field());
            if (v == null || v.status() == Verification.Status.NOT_CHECKED) {
                continue;
            }
            checked++;
            boolean wrong = !Objects.equals(labelled.expected().get(field.field()), field.value());
            boolean disputed = v.status() == Verification.Status.DISPUTED;
            if (wrong && disputed) {
                caught++;
            } else if (wrong) {
                missed++;
            } else if (disputed) {
                falseAlarms++;
            }
        }
        return new VerificationScore(checked, caught, missed, falseAlarms);
    }

    /**
     * @param expected value from the label, or null if the document does not state the field
     * @param actual   value the draft proposed, or null if nothing survived the guardrails
     */
    public record FieldMismatch(String field, String expected, String actual) {
    }
}
