package com.example.governance.assistant.domain;

import java.util.List;

/**
 * Raw output of a drafting model: proposed fields and the questions it could not answer.
 * Nothing in here is trusted until the guardrails and a human reviewer have checked it.
 */
public record ModelDraft(List<ProposedField> fields, List<String> openQuestions, ModelProvenance provenance) {

    public ModelDraft {
        fields = List.copyOf(fields);
        openQuestions = List.copyOf(openQuestions);
    }
}
