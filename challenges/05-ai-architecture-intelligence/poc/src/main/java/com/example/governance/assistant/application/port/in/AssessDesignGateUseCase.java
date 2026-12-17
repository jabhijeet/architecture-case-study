package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.tollgate.EvidenceRecord;

/** Driving port: run the Design gate on a finalised manifest and read back the evidence it produced. */
public interface AssessDesignGateUseCase {
    EvidenceRecord assessDesignGate(String draftId);

    EvidenceRecord evidence(String evidenceId);
}
