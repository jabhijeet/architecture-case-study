package com.example.governance.assistant.application;

import com.example.governance.assistant.adapter.out.persistence.InMemoryDraftRepository;
import com.example.governance.assistant.application.port.out.CitationVerifier;
import com.example.governance.assistant.domain.Confidence;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.DraftGuardrails;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.ModelDraft;
import com.example.governance.assistant.domain.ModelProvenance;
import com.example.governance.assistant.domain.OpenQuestion;
import com.example.governance.assistant.domain.OpenQuestion.Source;
import com.example.governance.assistant.domain.ProposedField;
import com.example.governance.assistant.domain.ReviewedField;
import com.example.governance.assistant.domain.Verification;
import com.example.governance.assistant.domain.VerifierVerdict;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DraftManifestServiceTest {

    private final InMemoryDraftRepository repository = new InMemoryDraftRepository();
    private final DesignDocument document = new DesignDocument("doc",
            "Runs on public cloud. Feeds come from VND-017 and VND-042.");

    private final List<String> verifiedFields = new ArrayList<>();

    private DraftManifestService serviceReturning(List<ProposedField> fields, List<String> questions) {
        return serviceReturning(fields, questions, (doc, field, value, sentence) -> {
            verifiedFields.add(field.key() + " | " + sentence);
            return new VerifierVerdict(VerifierVerdict.Verdict.ENTAILED, "supported", null);
        });
    }

    private DraftManifestService serviceReturning(List<ProposedField> fields, List<String> questions,
                                                  CitationVerifier verifier) {
        ModelDraft modelDraft = new ModelDraft(fields, questions, new ModelProvenance("recorded", "fake", "v1"));
        Set<String> register = Set.of("VND-017");
        return new DraftManifestService(doc -> modelDraft, new DraftGuardrails(), new KeyFieldVerification(verifier),
                register::contains, repository, Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC),
                () -> "DRAFT-0001");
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

    @Test
    void onlyKeyFieldsGoToTheSecondCheckWithTheirWholeSentence() {
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("hosting.model", "public-cloud", "public cloud", Confidence.HIGH),
                new ProposedField("dependencies.third_parties", "VND-017, VND-042", "VND-017 and VND-042", Confidence.HIGH)),
                List.of());

        ManifestDraft draft = service.draft(document);

        assertThat(verifiedFields).containsExactly("hosting.model | Runs on public cloud.");
        assertThat(draft.fieldMap().get(ManifestField.HOSTING_MODEL).verification().status())
                .isEqualTo(Verification.Status.VERIFIED);
        assertThat(draft.fieldMap().get(ManifestField.THIRD_PARTIES).verification().status())
                .isEqualTo(Verification.Status.NOT_CHECKED);
    }

    @Test
    void disputedKeyFieldKeepsItsValueAndRaisesAQuestionWithTheContradiction() {
        DesignDocument doc = new DesignDocument("doc", "Feeds come under our confidential contract. "
                + "Price data is classified internal.");
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("data.classification", "confidential", "our confidential contract", Confidence.MEDIUM)),
                List.of(), (d, field, value, sentence) -> new VerifierVerdict(VerifierVerdict.Verdict.NOT_ENTAILED,
                        "The word describes the contract, not the data.", "Price data is classified internal."));

        ManifestDraft draft = service.draft(doc);

        ReviewedField classification = draft.fieldMap().get(ManifestField.DATA_CLASSIFICATION);
        assertThat(classification.proposedValue()).isEqualTo("confidential");
        assertThat(classification.verification().status()).isEqualTo(Verification.Status.DISPUTED);
        assertThat(draft.openQuestions()).filteredOn(q -> q.source() == Source.CITATION_CHECK).singleElement()
                .satisfies(q -> assertThat(q.text()).contains("data.classification = confidential",
                        "describes the contract", "Price data is classified internal."));
    }

    @Test
    void contradictionNotFoundInTheDocumentIsDropped() {
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("hosting.model", "public-cloud", "public cloud", Confidence.HIGH)),
                List.of(), (d, field, value, sentence) -> new VerifierVerdict(VerifierVerdict.Verdict.CANNOT_TELL,
                        "Too vague.", "It runs on premises."));

        ManifestDraft draft = service.draft(document);

        Verification v = draft.fieldMap().get(ManifestField.HOSTING_MODEL).verification();
        assertThat(v.status()).isEqualTo(Verification.Status.DISPUTED);
        assertThat(v.contradiction()).isNull();
    }

    @Test
    void switchedOffCheckMarksKeyFieldsNotChecked() {
        DraftManifestService service = serviceReturning(List.of(
                new ProposedField("hosting.model", "public-cloud", "public cloud", Confidence.HIGH)),
                List.of(), CitationVerifier.off());

        ManifestDraft draft = service.draft(document);

        assertThat(draft.fieldMap().get(ManifestField.HOSTING_MODEL).verification().status())
                .isEqualTo(Verification.Status.NOT_CHECKED);
        assertThat(draft.openQuestions()).noneMatch(q -> q.source() == Source.CITATION_CHECK);
    }
}
