package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.in.ReviewDraftUseCase;
import com.example.governance.assistant.application.port.out.DraftRepository;
import com.example.governance.assistant.domain.ConfirmedManifest;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ManifestField;

import java.time.Clock;

/** Applies reviewer decisions to a stored draft. All review rules live in {@link ManifestDraft}. */
public class ReviewDraftService implements ReviewDraftUseCase {

    private final DraftRepository repository;
    private final Clock clock;

    public ReviewDraftService(DraftRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public ManifestDraft get(String draftId) {
        return repository.findById(draftId).orElseThrow(() -> new DraftNotFoundException(draftId));
    }

    @Override
    public ManifestDraft confirm(String draftId, ManifestField field, String reviewer) {
        ManifestDraft draft = get(draftId);
        draft.confirm(field, reviewer);
        repository.save(draft);
        return draft;
    }

    @Override
    public ManifestDraft edit(String draftId, ManifestField field, String value, String reviewer) {
        ManifestDraft draft = get(draftId);
        draft.edit(field, value, reviewer);
        repository.save(draft);
        return draft;
    }

    @Override
    public ManifestDraft reject(String draftId, ManifestField field, String reviewer) {
        ManifestDraft draft = get(draftId);
        draft.reject(field, reviewer);
        repository.save(draft);
        return draft;
    }

    @Override
    public ConfirmedManifest finalizeReview(String draftId, String reviewer) {
        ManifestDraft draft = get(draftId);
        ConfirmedManifest manifest = draft.finalizeReview(reviewer, clock.instant());
        repository.save(draft);
        return manifest;
    }
}
