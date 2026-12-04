package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ModelDraft;

/**
 * Driven port: any model that can propose manifest fields from a design document.
 * Implementations: live Claude adapter, recorded-response adapter. Selected by {@code governance.ai.mode}.
 */
public interface ManifestDraftingModel {

    /**
     * @throws AiModelUnavailableException when the model cannot produce a draft; callers must surface this,
     *                                     never substitute another model's answer silently
     */
    ModelDraft draft(DesignDocument document);
}
