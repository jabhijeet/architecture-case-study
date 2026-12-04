package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestDraft;

/** Driving port: draft a manifest from a design document for human review. */
public interface DraftManifestUseCase {
    ManifestDraft draft(DesignDocument document);
}
