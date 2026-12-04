package com.example.governance.assistant.application;

public class DraftNotFoundException extends RuntimeException {
    public DraftNotFoundException(String draftId) {
        super("No draft with id " + draftId);
    }
}
