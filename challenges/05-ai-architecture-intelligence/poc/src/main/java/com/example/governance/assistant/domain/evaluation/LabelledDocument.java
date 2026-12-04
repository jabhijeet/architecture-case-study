package com.example.governance.assistant.domain.evaluation;

import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestField;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * A design document with the manifest an architect labelled by hand: the ground truth for evaluation.
 * Fields the document does not state are absent from {@code expected}; proposing them is a false positive.
 */
public record LabelledDocument(DesignDocument document, Map<ManifestField, String> expected) {

    public LabelledDocument {
        expected = Collections.unmodifiableMap(expected.isEmpty()
                ? new EnumMap<>(ManifestField.class)
                : new EnumMap<>(expected));
    }
}
