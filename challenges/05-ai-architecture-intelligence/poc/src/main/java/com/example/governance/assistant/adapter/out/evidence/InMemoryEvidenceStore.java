package com.example.governance.assistant.adapter.out.evidence;

import com.example.governance.assistant.application.port.out.EvidenceStore;
import com.example.governance.assistant.domain.tollgate.EvidenceRecord;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo store. Records are never overwritten, which mimics the append-only rule; production writes signed,
 * hash-chained records to the central architecture governance repository (Challenge 4).
 */
public class InMemoryEvidenceStore implements EvidenceStore {

    private final Map<String, EvidenceRecord> records = new ConcurrentHashMap<>();

    @Override
    public void append(EvidenceRecord record) {
        if (records.putIfAbsent(record.evidenceId(), record) != null) {
            throw new IllegalStateException("Evidence record " + record.evidenceId() + " already exists; records are append-only");
        }
    }

    @Override
    public Optional<EvidenceRecord> findById(String evidenceId) {
        return Optional.ofNullable(records.get(evidenceId));
    }
}
