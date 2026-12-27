package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.domain.ConfirmedManifest;
import com.example.governance.assistant.domain.DiscardedField;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ModelProvenance;
import com.example.governance.assistant.domain.OpenQuestion;
import com.example.governance.assistant.domain.ReviewedField;
import com.example.governance.assistant.domain.Verification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Request and response bodies of the REST API. Kept apart from the domain so the API can evolve separately. */
final class WebDtos {

    private WebDtos() {
    }

    /** Either the name of an example document, or a name and free text (claude mode only). */
    record DraftRequest(String documentName, String text) {
    }

    enum ReviewAction { CONFIRM, EDIT, REJECT }

    record ReviewRequest(@NotBlank String field, @NotNull ReviewAction action, String value,
                         @NotBlank String reviewer) {
    }

    record FinalizeRequest(@NotBlank String reviewer) {
    }

    record ExampleView(String name, String text) {
    }

    record ExamplesView(String mode, List<ExampleView> documents) {
    }

    record FieldView(String field, String allowedValues, String proposedValue, String citation, String confidence,
                     Verification verification, String status, String finalValue, String reviewer) {
        static FieldView from(ReviewedField f) {
            return new FieldView(f.field().key(), f.field().allowedValues(), f.proposedValue(), f.citation(),
                    f.confidence() == null ? null : f.confidence().name(), f.verification(), f.status().name(),
                    f.finalValue(), f.reviewer());
        }
    }

    record DraftView(String id, String documentName, String documentSha256, Instant createdAt,
                     ModelProvenance provenance, List<FieldView> fields, List<DiscardedField> discarded,
                     List<OpenQuestion> openQuestions, boolean finalized) {
        static DraftView from(ManifestDraft d) {
            return new DraftView(d.id(), d.documentName(), d.documentSha256(), d.createdAt(), d.provenance(),
                    d.fields().stream().map(FieldView::from).toList(), d.discarded(), d.openQuestions(),
                    d.isFinalized());
        }
    }

    record ConfirmedManifestView(String documentName, Map<String, String> values, Map<String, String> sources,
                                 ModelProvenance modelProvenance, String confirmedBy, Instant confirmedAt,
                                 String yaml) {
        static ConfirmedManifestView from(ConfirmedManifest m) {
            return new ConfirmedManifestView(m.documentName(),
                    m.values().entrySet().stream().collect(Collectors.toMap(e -> e.getKey().key(), Map.Entry::getValue,
                            (a, b) -> a, java.util.LinkedHashMap::new)),
                    m.sources().entrySet().stream().collect(Collectors.toMap(e -> e.getKey().key(), e -> e.getValue().name(),
                            (a, b) -> a, java.util.LinkedHashMap::new)),
                    m.modelProvenance(), m.confirmedBy(), m.confirmedAt(), m.toYaml());
        }
    }

    record ErrorView(String error, String message) {
    }
}
