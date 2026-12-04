package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.DesignDocument;
import com.example.governance.assistant.domain.evaluation.LabelledDocument;

import java.util.List;
import java.util.Optional;

/** Driven port: the synthetic design documents and their hand-labelled manifests. */
public interface ExampleCatalogue {
    List<LabelledDocument> labelledDocuments();

    Optional<DesignDocument> document(String name);
}
