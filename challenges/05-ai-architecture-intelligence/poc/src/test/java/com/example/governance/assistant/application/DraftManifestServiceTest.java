package com.example.governance.assistant.application;

import com.example.governance.assistant.adapter.out.persistence.InMemoryDraftRepository;
import com.example.governance.assistant.domain.Confidence;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ModelDraft;
import com.example.governance.assistant.domain.ModelProvenance;
import com.example.governance.assistant.domain.OpenQuestion;
import com.example.governance.assistant.domain.OpenQuestion.Source;
import com.example.governance.assistant.domain.ProposedField;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DraftManifestServiceTest {

    private final InMemoryDraftRepository repository = new InMemoryDraftRepository();
    private final DesignDocument document = new DesignDocument("doc",
            "Runs on public cloud. Feeds come from VND-017 and VND-042.");

    private DraftManifestService serviceReturning(List<ProposedField> fields, List<String> questions) {
        ModelDraft modelDraft = new ModelDraft(fields, questions, new ModelProvenance("recorded", "fake", "v1"));
        Set<String> register = Set.of("VND-017");
        return new DraftManifestService(doc -> modelDraft, new DraftGuardrails(), register::contains, repository,
                Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC), () -> "DRAFT-0001");
    }

    @Test
    void addsDeterministicQuestionsForMissingFieldsAndUnregisteredVendors() {
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("hosting.model", "public-cloud", "Runs on public cloud", Confidence.HIGH),
                new ProposedField("dependencies.third_parties", "VND-017, VND-042", "VND-017 and VND-042", Confidence.HIGH)),
                List.of("Which region?"));

        ManifestDraft draft = service.draft(document);

        assertThat(draft.openQuestions()).extracting(OpenQuestion::source)
                .containsOnly(Source.MODEL, Source.COMPLETENESS_CHECK, Source.VENDOR_REGISTER_CHECK);
        assertThat(draft.openQuestions()).filteredOn(q -> q.source() == Source.COMPLETENESS_CHECK).hasSize(6);
        assertThat(draft.openQuestions()).filteredOn(q -> q.source() == Source.VENDOR_REGISTER_CHECK)
                .singleElement().satisfies(q -> assertThat(q.text()).contains("VND-042").doesNotContain("VND-017 "));
        assertThat(repository.findById("DRAFT-0001")).isPresent();
    }

    @Test
    void storesDiscardedProposalsSoReviewersSeeWhatWasRemoved() {
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("security.encryption_at_rest", "true", "encrypted at rest", Confidence.HIGH)), List.of());

        ManifestDraft draft = service.draft(document);

        assertThat(draft.fields()).isEmpty();
        assertThat(draft.discarded()).hasSize(1);
    }
}
