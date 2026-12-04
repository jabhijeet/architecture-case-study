package com.example.governance.assistant.domain;

/** A proposal that passed the guardrails: known field, verified citation, allowed value in canonical form. */
public record AcceptedField(ManifestField field, String value, String citation, Confidence confidence) {
}
