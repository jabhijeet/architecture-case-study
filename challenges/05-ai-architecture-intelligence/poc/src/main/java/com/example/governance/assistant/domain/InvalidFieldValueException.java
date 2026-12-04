package com.example.governance.assistant.domain;

public class InvalidFieldValueException extends DomainException {
    public InvalidFieldValueException(ManifestField field, String value) {
        super("Value '" + value + "' is not allowed for " + field.key() + "; expected " + field.allowedValues());
    }
}
