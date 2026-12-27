package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.in.EvaluateExtractionUseCase;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.application.port.out.ManifestDraftingModel;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.DraftGuardrails.GuardrailResult;
import com.example.governance.assistant.domain.ModelDraft;
import com.example.governance.assistant.domain.ModelProvenance;
import com.example.governance.assistant.domain.evaluation.DocumentScore;
import com.example.governance.assistant.domain.evaluation.EvaluationReport;
import com.example.governance.assistant.domain.evaluation.ExtractionScorer;
import com.example.governance.assistant.domain.evaluation.LabelledDocument;
import com.example.governance.assistant.domain.evaluation.VerificationScore;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/**
 * Offline evaluation: the same model, guardrails and second check as production, scored against hand-labelled
 * manifests.
 */
public class EvaluateExtractionService implements EvaluateExtractionUseCase {

    private final ManifestDraftingModel model;
    private final DraftGuardrails guardrails;
    private final KeyFieldVerification verification;
    private final ExtractionScorer scorer;
    private final ExampleCatalogue catalogue;
    private final Clock clock;

    public EvaluateExtractionService(ManifestDraftingModel model, DraftGuardrails guardrails,
                                     KeyFieldVerification verification, ExtractionScorer scorer,
                                     ExampleCatalogue catalogue, Clock clock) {
        this.model = model;
        this.guardrails = guardrails;
        this.verification = verification;
        this.scorer = scorer;
        this.catalogue = catalogue;
        this.clock = clock;
    }

    @Override
    public EvaluationReport evaluate() {
        List<DocumentScore> scores = new ArrayList<>();
        VerificationScore verificationScore = VerificationScore.NONE;
        ModelProvenance provenance = null;
        for (LabelledDocument labelled : catalogue.labelledDocuments()) {
            ModelDraft draft = model.draft(labelled.document());
            provenance = draft.provenance();
            GuardrailResult checked = guardrails.apply(labelled.document(), draft.fields());
            scores.add(scorer.score(labelled, checked));
            verificationScore = verificationScore.plus(scorer.scoreVerification(labelled, checked.accepted(),
                    verification.verify(labelled.document(), checked.accepted())));
        }
        return EvaluationReport.of(provenance, clock.instant(), scores, verificationScore);
    }
}
