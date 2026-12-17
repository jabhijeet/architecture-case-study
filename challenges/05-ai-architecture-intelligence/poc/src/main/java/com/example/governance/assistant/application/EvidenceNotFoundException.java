package com.example.governance.assistant.application;

/** No evidence record with this ID exists. */
public class EvidenceNotFoundException extends RuntimeException {
    public EvidenceNotFoundException(String evidenceId) {
        super("Evidence record not found: " + evidenceId);
    }
}
