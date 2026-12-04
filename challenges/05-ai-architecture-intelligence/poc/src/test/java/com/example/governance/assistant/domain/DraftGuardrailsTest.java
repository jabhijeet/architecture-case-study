package com.example.governance.assistant.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DraftGuardrailsTest {

    private final DraftGuardrails guardrails = new DraftGuardrails();
    private final DesignDocument document = new DesignDocument("doc",
            "The service runs on our public cloud tenancy\nin the eu-central region. Data is classified confidential.");

    @Test
    void acceptsProposalWithVerbatimCitationAndAllowedValue() {
        var result = guardrails.apply(document, List.of(
                new ProposedField("hosting.model", "Public-Cloud", "runs on our public cloud tenancy", Confidence.HIGH)));

        assertThat(result.discarded()).isEmpty();
        assertThat(result.accepted()).singleElement()
                .satisfies(a -> {
                    assertThat(a.field()).isEqualTo(ManifestField.HOSTING_MODEL);
                    assertThat(a.value()).isEqualTo("public-cloud");
                });
    }

    @Test
    void citationMatchIgnoresLineBreaksAndCase() {
        var result = guardrails.apply(document, List.of(
                new ProposedField("hosting.region", "eu-central", "PUBLIC CLOUD TENANCY in the eu-central region", Confidence.HIGH)));

        assertThat(result.accepted()).hasSize(1);
    }

    @Test
    void discardsInventedCitationAsUnsupportedClaim() {
        var result = guardrails.apply(document, List.of(
                new ProposedField("security.encryption_at_rest", "true", "All data is encrypted at rest", Confidence.MEDIUM)));

        assertThat(result.accepted()).isEmpty();
        assertThat(result.discarded()).singleElement()
                .satisfies(d -> {
                    assertThat(d.reason()).isEqualTo(DiscardReason.UNSUPPORTED_CITATION);
                    assertThat(d.reason().isUnsupportedClaim()).isTrue();
                });
    }

    @Test
    void discardsMissingCitationUnknownFieldInvalidValueAndDuplicate() {
        var result = guardrails.apply(document, List.of(
                new ProposedField("data.classification", "confidential", "", Confidence.HIGH),
                new ProposedField("hosting.colour", "blue", "public cloud", Confidence.HIGH),
                new ProposedField("hosting.model", "mainframe", "public cloud", Confidence.HIGH),
                new ProposedField("data.classification", "confidential", "classified confidential", Confidence.HIGH),
                new ProposedField("data.classification", "internal", "classified confidential", Confidence.LOW)));

        assertThat(result.accepted()).extracting(AcceptedField::value).containsExactly("confidential");
        assertThat(result.discarded()).extracting(DiscardedField::reason).containsExactly(
                DiscardReason.MISSING_CITATION, DiscardReason.UNKNOWN_FIELD,
                DiscardReason.INVALID_VALUE, DiscardReason.DUPLICATE);
    }

    @Test
    void vendorListsAreNormalisedSoEvaluationCanCompareThem() {
        assertThat(ManifestField.THIRD_PARTIES.normalize("vnd-042, VND-017")).contains("VND-017, VND-042");
        assertThat(ManifestField.THIRD_PARTIES.normalize("None")).contains("none");
        assertThat(ManifestField.THIRD_PARTIES.normalize("Acme Ltd")).isEmpty();
        assertThat(ManifestField.RTO_HOURS.normalize("0")).isEmpty();
    }
}
