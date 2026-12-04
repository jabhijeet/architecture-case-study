package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.ConfirmedManifest;
import com.example.governance.assistant.domain.ManifestDraft;
import com.example.governance.assistant.domain.ManifestField;

/** Driving port: the human review of a draft, field by field, then finalisation. */
public interface ReviewDraftUseCase {
    ManifestDraft get(String draftId);

    ManifestDraft confirm(String draftId, ManifestField field, String reviewer);

    ManifestDraft edit(String draftId, ManifestField field, String value, String reviewer);

    ManifestDraft reject(String draftId, ManifestField field, String reviewer);

    ConfirmedManifest finalizeReview(String draftId, String reviewer);
}
