package com.example.governance.assistant.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ManifestDraftTest {

    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");

    private ManifestDraft draft() {
        return new ManifestDraft("DRAFT-0001", new DesignDocument("doc", "text"), NOW,
                new ModelProvenance("recorded", "recorded-response", "manifest-extract@1.0.0"),
                List.of(new AcceptedField(ManifestField.HOSTING_MODEL, "public-cloud", "public cloud", Confidence.HIGH),
                        new AcceptedField(ManifestField.DATA_CLASSIFICATION, "confidential", "confidential", Confidence.MEDIUM),
                        new AcceptedField(ManifestField.PERSONAL_DATA, "false", "no personal data", Confidence.HIGH)),
                List.of(), List.of());
    }

    @Test
    void cannotFinaliseWhileAnyAiProposalIsUnreviewed() {
        ManifestDraft draft = draft();
        draft.confirm(ManifestField.HOSTING_MODEL, "architect.a");

        assertThatThrownBy(() -> draft.finalizeReview("architect.a", NOW))
                .isInstanceOf(ReviewIncompleteException.class)
                .hasMessageContaining("data.classification")
                .hasMessageContaining("data.personal_data");
    }

    @Test
    void finalManifestRecordsHowEachValueWasDecided() {
        ManifestDraft draft = draft();
        draft.confirm(ManifestField.HOSTING_MODEL, "architect.a");
        draft.edit(ManifestField.DATA_CLASSIFICATION, "strictly-confidential", "architect.a");
        draft.reject(ManifestField.PERSONAL_DATA, "architect.a");
        draft.edit(ManifestField.RTO_HOURS, "4", "architect.a");

        ConfirmedManifest manifest = draft.finalizeReview("architect.a", NOW);

        assertThat(manifest.values()).containsOnlyKeys(
                ManifestField.HOSTING_MODEL, ManifestField.DATA_CLASSIFICATION, ManifestField.RTO_HOURS);
        assertThat(manifest.sources()).containsEntry(ManifestField.HOSTING_MODEL, FieldSource.AI_PROPOSED_HUMAN_CONFIRMED)
                .containsEntry(ManifestField.DATA_CLASSIFICATION, FieldSource.AI_PROPOSED_HUMAN_EDITED)
                .containsEntry(ManifestField.RTO_HOURS, FieldSource.HUMAN_ENTERED);
        assertThat(manifest.toYaml())
                .contains("  classification: strictly-confidential  # ai-proposed-human-edited")
                .contains("  rto_hours: 4  # human-entered")
                .contains("drafting_mode: recorded")
                .contains("confirmed_by: architect.a")
                .doesNotContain("personal_data");
    }

    @Test
    void reviewerEditsAreValidatedLikeModelOutput() {
        assertThatThrownBy(() -> draft().edit(ManifestField.DATA_CLASSIFICATION, "secret", "architect.a"))
                .isInstanceOf(InvalidFieldValueException.class);
    }

    @Test
    void everyActionNeedsANamedReviewer() {
        assertThatThrownBy(() -> draft().confirm(ManifestField.HOSTING_MODEL, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void finalisedDraftCannotChange() {
        ManifestDraft draft = draft();
        draft.reject(ManifestField.HOSTING_MODEL, "a");
        draft.reject(ManifestField.DATA_CLASSIFICATION, "a");
        draft.reject(ManifestField.PERSONAL_DATA, "a");
        draft.finalizeReview("a", NOW);

        assertThatThrownBy(() -> draft.confirm(ManifestField.HOSTING_MODEL, "a"))
                .isInstanceOf(DraftAlreadyFinalizedException.class);
    }

    @Test
    void evidenceShowsWhenAReviewerKeptAValueTheSecondCheckDisputed() {
        ManifestDraft draft = new ManifestDraft("DRAFT-0002", new DesignDocument("doc", "text"), NOW,
                new ModelProvenance("recorded", "recorded-response", "manifest-extract@1.0.0"),
                List.of(new AcceptedField(ManifestField.HOSTING_MODEL, "public-cloud", "public cloud", Confidence.HIGH),
                        new AcceptedField(ManifestField.DATA_CLASSIFICATION, "confidential", "confidential", Confidence.MEDIUM),
                        new AcceptedField(ManifestField.PERSONAL_DATA, "false", "no personal data", Confidence.HIGH)),
                java.util.Map.of(
                        ManifestField.HOSTING_MODEL, new Verification(Verification.Status.VERIFIED, "supported", null),
                        ManifestField.DATA_CLASSIFICATION, new Verification(Verification.Status.DISPUTED,
                                "describes the contract", "Price data is classified internal.")),
                List.of(), List.of());
        draft.confirm(ManifestField.HOSTING_MODEL, "architect.a");
        draft.confirm(ManifestField.DATA_CLASSIFICATION, "architect.a");
        draft.confirm(ManifestField.PERSONAL_DATA, "architect.a");

        ConfirmedManifest manifest = draft.finalizeReview("architect.a", NOW);

        assertThat(manifest.verification()).containsEntry(ManifestField.HOSTING_MODEL, Verification.Status.VERIFIED)
                .containsEntry(ManifestField.DATA_CLASSIFICATION, Verification.Status.DISPUTED)
                .doesNotContainKey(ManifestField.PERSONAL_DATA);
    }
}
