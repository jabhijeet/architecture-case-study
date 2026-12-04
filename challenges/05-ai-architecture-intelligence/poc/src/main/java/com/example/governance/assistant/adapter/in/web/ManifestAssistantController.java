package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.adapter.in.web.WebDtos.ConfirmedManifestView;
import com.example.governance.assistant.adapter.in.web.WebDtos.DraftRequest;
import com.example.governance.assistant.adapter.in.web.WebDtos.DraftView;
import com.example.governance.assistant.adapter.in.web.WebDtos.ExampleView;
import com.example.governance.assistant.adapter.in.web.WebDtos.ExamplesView;
import com.example.governance.assistant.adapter.in.web.WebDtos.FinalizeRequest;
import com.example.governance.assistant.adapter.in.web.WebDtos.ReviewRequest;
import com.example.governance.assistant.application.port.in.DraftManifestUseCase;
import com.example.governance.assistant.application.port.in.EvaluateExtractionUseCase;
import com.example.governance.assistant.application.port.in.ReviewDraftUseCase;
import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.evaluation.EvaluationReport;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST adapter. Translates HTTP to use-case calls; holds no review or validation rules itself. */
@RestController
@RequestMapping("/api/v1")
class ManifestAssistantController {

    private final DraftManifestUseCase drafting;
    private final ReviewDraftUseCase review;
    private final EvaluateExtractionUseCase evaluation;
    private final ExampleCatalogue examples;
    private final String mode;

    ManifestAssistantController(DraftManifestUseCase drafting, ReviewDraftUseCase review,
                                EvaluateExtractionUseCase evaluation, ExampleCatalogue examples,
                                @Value("${governance.ai.mode:recorded}") String mode) {
        this.drafting = drafting;
        this.review = review;
        this.evaluation = evaluation;
        this.examples = examples;
        this.mode = mode;
    }

    @GetMapping("/examples")
    ExamplesView examples() {
        return new ExamplesView(mode, examples.labelledDocuments().stream()
                .map(l -> new ExampleView(l.document().name(), l.document().text()))
                .toList());
    }

    @PostMapping("/drafts")
    @ResponseStatus(HttpStatus.CREATED)
    DraftView createDraft(@RequestBody DraftRequest request) {
        DesignDocument document = request.text() != null && !request.text().isBlank()
                ? new DesignDocument(request.documentName() == null ? "uploaded-document" : request.documentName(),
                request.text())
                : examples.document(request.documentName())
                .orElseThrow(() -> new IllegalArgumentException("Unknown example document: " + request.documentName()));
        return DraftView.from(drafting.draft(document));
    }

    @GetMapping("/drafts/{id}")
    DraftView getDraft(@PathVariable String id) {
        return DraftView.from(review.get(id));
    }

    @PostMapping("/drafts/{id}/reviews")
    DraftView reviewField(@PathVariable String id, @Valid @RequestBody ReviewRequest request) {
        ManifestField field = ManifestField.fromKey(request.field())
                .orElseThrow(() -> new IllegalArgumentException("Unknown manifest field: " + request.field()));
        ManifestDraft draft = switch (request.action()) {
            case CONFIRM -> review.confirm(id, field, request.reviewer());
            case EDIT -> review.edit(id, field, request.value(), request.reviewer());
            case REJECT -> review.reject(id, field, request.reviewer());
        };
        return DraftView.from(draft);
    }

    @PostMapping("/drafts/{id}/finalize")
    ConfirmedManifestView finalizeDraft(@PathVariable String id, @Valid @RequestBody FinalizeRequest request) {
        return ConfirmedManifestView.from(review.finalizeReview(id, request.reviewer()));
    }

    @PostMapping("/evaluations")
    EvaluationReport evaluate() {
        return evaluation.evaluate();
    }
}
