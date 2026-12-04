package com.example.governance.assistant.domain;

/** A proposal the guardrails removed, kept with its reason so reviewers and evaluation can see it. */
public record DiscardedField(String fieldKey, String value, String citation, DiscardReason reason, String explanation) {

    static DiscardedField of(ProposedField proposal, DiscardReason reason, String explanation) {
        return new DiscardedField(proposal.fieldKey(), proposal.value(), proposal.citation(), reason, explanation);
    }
}
