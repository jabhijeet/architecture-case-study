package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.tollgate.EvidenceRecord;

/**
 * Driving port: run the Design gate on a finalised manifest for a solution in the service catalogue, and read back
 * the evidence it produced.
 */
public interface AssessDesignGateUseCase {
    EvidenceRecord assessDesignGate(String draftId, String solutionId);

    EvidenceRecord evidence(String evidenceId);
}
