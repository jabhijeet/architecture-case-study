package com.example.governance.assistant.domain;

/**
 * One field value proposed by the model, before any check.
 *
 * @param fieldKey   dotted manifest path as returned by the model; may be unknown or misspelled
 * @param value      raw value as returned by the model
 * @param citation   text the model claims supports the value; must appear in the document
 * @param confidence model-reported confidence; indicative only, not a calibrated probability
 */
public record ProposedField(String fieldKey, String value, String citation, Confidence confidence) {
}
