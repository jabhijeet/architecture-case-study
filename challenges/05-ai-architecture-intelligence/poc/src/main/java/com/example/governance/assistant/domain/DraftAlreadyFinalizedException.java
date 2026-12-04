package com.example.governance.assistant.domain;

public class DraftAlreadyFinalizedException extends DomainException {
    public DraftAlreadyFinalizedException(String draftId) {
        super("Draft " + draftId + " is already finalised and can no longer change");
    }
}
