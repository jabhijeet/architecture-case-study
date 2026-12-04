package com.example.governance.assistant.adapter.out.ai;

import com.example.governance.assistant.adapter.out.examples.ExampleFiles;
import com.example.governance.assistant.application.port.out.AiModelUnavailableException;
import com.example.governance.assistant.application.port.out.ManifestDraftingModel;
import com.example.governance.assistant.domain.Confidence;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ModelDraft;
import com.example.governance.assistant.domain.ModelProvenance;
import com.example.governance.assistant.domain.ProposedField;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Replays recorded model responses for the example documents, keyed by document SHA-256.
 * Used by every test and as the demo fallback. Provenance always says {@code recorded}, so a replayed
 * answer can never be mistaken for a live one. A document without a recording fails loudly.
 */
public class RecordedManifestDraftingAdapter implements ManifestDraftingModel {

    static final String MODEL_NAME = "recorded-response";

    private final Map<String, ModelDraft> responsesByDocumentHash = new HashMap<>();

    public RecordedManifestDraftingAdapter(ExampleFiles files, ObjectMapper mapper) {
        for (DesignDocument document : files.documents()) {
            files.recordedResponse(document.name()).ifPresent(json -> {
                RecordedResponse recorded = mapper.readValue(json, RecordedResponse.class);
                List<ProposedField> fields = recorded.fields().stream()
                        .map(f -> new ProposedField(f.field(), f.value(), f.citation(), Confidence.parse(f.confidence())))
                        .toList();
                responsesByDocumentHash.put(document.sha256(), new ModelDraft(fields, recorded.openQuestions(),
                        new ModelProvenance("recorded", MODEL_NAME, ClaudeManifestDraftingAdapter.PROMPT_VERSION)));
            });
        }
    }

    @Override
    public ModelDraft draft(DesignDocument document) {
        ModelDraft draft = responsesByDocumentHash.get(document.sha256());
        if (draft == null) {
            throw new AiModelUnavailableException("No recorded response exists for document '" + document.name()
                    + "'. Recorded mode only covers the unchanged example documents; restart with "
                    + "governance.ai.mode=claude to draft other documents.");
        }
        return draft;
    }

    record RecordedResponse(List<RecordedField> fields, List<String> openQuestions) {
    }

    record RecordedField(String field, String value, String citation, String confidence) {
    }
}
