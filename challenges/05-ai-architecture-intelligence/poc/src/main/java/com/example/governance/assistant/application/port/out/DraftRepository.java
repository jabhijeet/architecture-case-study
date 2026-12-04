package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.ManifestDraft;

import java.util.Optional;

/** Driven port: stores drafts under review. */
public interface DraftRepository {
    void save(ManifestDraft draft);

    Optional<ManifestDraft> findById(String id);
}
