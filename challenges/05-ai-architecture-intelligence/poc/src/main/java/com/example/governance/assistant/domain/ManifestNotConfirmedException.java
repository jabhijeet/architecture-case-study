package com.example.governance.assistant.domain;

/** The tollgate only checks a manifest a named reviewer has finalised; an open draft never reaches the gate. */
public class ManifestNotConfirmedException extends DomainException {
    public ManifestNotConfirmedException(String draftId) {
        super("Draft " + draftId + " is not finalised. Every AI-proposed field must be reviewed and the manifest "
                + "finalised before the Design gate can run.");
    }
}
