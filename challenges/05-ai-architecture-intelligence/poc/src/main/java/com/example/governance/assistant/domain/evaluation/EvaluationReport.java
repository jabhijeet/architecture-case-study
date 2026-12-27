package com.example.governance.assistant.domain.evaluation;

import com.example.governance.assistant.domain.ModelProvenance;

import java.time.Instant;
import java.util.List;

/**
 * Aggregate evaluation over the labelled set. Release thresholds (Challenge 5 design) are checked
 * against these numbers before any model or prompt change goes live.
 */
public record EvaluationReport(ModelProvenance provenance, Instant evaluatedAt, List<DocumentScore> documents,
                               int truePositives, int falsePositives, int falseNegatives,
                               int unsupportedClaims, int proposals,
                               double precision, double recall, double unsupportedClaimRate,
                               VerificationScore verification) {

    public static EvaluationReport of(ModelProvenance provenance, Instant evaluatedAt, List<DocumentScore> documents) {
        return of(provenance, evaluatedAt, documents, VerificationScore.NONE);
    }

    public static EvaluationReport of(ModelProvenance provenance, Instant evaluatedAt, List<DocumentScore> documents,
                                      VerificationScore verification) {
        int tp = documents.stream().mapToInt(DocumentScore::truePositives).sum();
        int fp = documents.stream().mapToInt(DocumentScore::falsePositives).sum();
        int fn = documents.stream().mapToInt(DocumentScore::falseNegatives).sum();
        int unsupported = documents.stream().mapToInt(DocumentScore::unsupportedClaims).sum();
        int proposals = documents.stream().mapToInt(DocumentScore::proposals).sum();
        return new EvaluationReport(provenance, evaluatedAt, List.copyOf(documents), tp, fp, fn, unsupported, proposals,
                ratio(tp, tp + fp), ratio(tp, tp + fn), ratio(unsupported, proposals), verification);
    }

    private static double ratio(int numerator, int denominator) {
        return denominator == 0 ? 0.0 : Math.round(1000.0 * numerator / denominator) / 1000.0;
    }
}
