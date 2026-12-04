package com.example.governance.assistant.domain;

public class FieldNotInDraftException extends DomainException {
    public FieldNotInDraftException(ManifestField field) {
        super("Field " + field.key() + " is not in this draft; use edit to add a value");
    }
}
