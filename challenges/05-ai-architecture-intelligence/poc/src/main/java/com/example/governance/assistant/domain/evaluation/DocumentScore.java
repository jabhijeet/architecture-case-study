package com.example.governance.assistant.domain.evaluation;

import com.example.governance.assistant.domain.evaluation.ExtractionScorer.FieldMismatch;

import java.util.List;

/** Evaluation result for one labelled document. */
public record DocumentScore(String document, int truePositives, int falsePositives, int falseNegatives,
                            int unsupportedClaims, int proposals, List<FieldMismatch> mismatches) {

    public DocumentScore {
        mismatches = List.copyOf(mismatches);
    }
}
