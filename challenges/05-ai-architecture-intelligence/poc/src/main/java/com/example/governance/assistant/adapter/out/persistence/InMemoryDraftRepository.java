package com.example.governance.assistant.adapter.out.persistence;

import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.domain.ManifestDraft;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo store. Production would write drafts and review decisions to the architecture governance
 * repository as append-only evidence records (Challenge 4).
 */
public class InMemoryDraftRepository implements DraftRepository {

    private final Map<String, ManifestDraft> drafts = new ConcurrentHashMap<>();

    @Override
    public void save(ManifestDraft draft) {
        drafts.put(draft.id(), draft);
    }

    @Override
    public Optional<ManifestDraft> findById(String id) {
        return Optional.ofNullable(drafts.get(id));
    }
}
