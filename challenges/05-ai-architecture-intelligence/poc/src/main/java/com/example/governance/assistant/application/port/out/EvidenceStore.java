package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.tollgate.EvidenceRecord;

import java.util.Optional;

/** Driven port: where gate evidence is written. Production: the append-only, signed governance repository. */
public interface EvidenceStore {
    void append(EvidenceRecord record);

    Optional<EvidenceRecord> findById(String evidenceId);
}
