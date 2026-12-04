package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.application.port.out.ExampleCatalogue;
import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.evaluation.LabelledDocument;
import tools.jackson.databind.ObjectMapper;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Example documents with their hand-labelled manifests. Invalid labels fail at start-up, not during a demo. */
public class FileExampleCatalogue implements ExampleCatalogue {

    private final List<DesignDocument> documents;
    private final List<LabelledDocument> labelled;

    public FileExampleCatalogue(ExampleFiles files, ObjectMapper mapper) {
        this.documents = files.documents();
        this.labelled = documents.stream()
                .flatMap(doc -> files.label(doc.name()).stream()
                        .map(json -> new LabelledDocument(doc, parseLabel(doc.name(), json, mapper))))
                .toList();
    }

    @Override
    public List<LabelledDocument> labelledDocuments() {
        return labelled;
    }

    @Override
    public Optional<DesignDocument> document(String name) {
        return documents.stream().filter(d -> d.name().equals(name)).findFirst();
    }

    @SuppressWarnings("unchecked")
    private static Map<ManifestField, String> parseLabel(String name, String json, ObjectMapper mapper) {
        Map<String, Object> raw = mapper.readValue(json, LinkedHashMap.class);
        Map<ManifestField, String> expected = new EnumMap<>(ManifestField.class);
        raw.forEach((key, value) -> {
            ManifestField field = ManifestField.fromKey(key)
                    .orElseThrow(() -> new IllegalStateException("Label " + name + ": unknown field " + key));
            String normalized = field.normalize(String.valueOf(value))
                    .orElseThrow(() -> new IllegalStateException("Label " + name + ": invalid value for " + key));
            expected.put(field, normalized);
        });
        return expected;
    }
}
