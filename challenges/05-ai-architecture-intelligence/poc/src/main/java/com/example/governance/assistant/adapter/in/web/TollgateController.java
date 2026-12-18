package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.adapter.in.web.TollgateDtos.DesignGateRequest;
import com.example.governance.assistant.adapter.in.web.TollgateDtos.EvidenceView;
import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import com.example.governance.assistant.application.port.in.GovernanceQueryUseCase;
import com.example.governance.assistant.domain.tollgate.Solution;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST adapter for the Design gate: runs the deterministic check on a finalised manifest for a catalogue solution
 * and returns its evidence.
 */
@RestController
@RequestMapping("/api/v1")
class TollgateController {

    private static final Logger log = LoggerFactory.getLogger(TollgateController.class);

    private final AssessDesignGateUseCase gate;
    private final GovernanceQueryUseCase governance;

    TollgateController(AssessDesignGateUseCase gate, GovernanceQueryUseCase governance) {
        this.gate = gate;
        this.governance = governance;
    }

    @GetMapping("/solutions")
    List<Solution> solutions() {
        return governance.solutions();
    }

    @PostMapping("/drafts/{id}/design-gate")
    @ResponseStatus(HttpStatus.CREATED)
    EvidenceView assessDesignGate(@PathVariable String id, @Valid @RequestBody DesignGateRequest request) {
        EvidenceView evidence = EvidenceView.from(gate.assessDesignGate(id, request.solution()));
        log.info("Design gate draft={} solution={} evidence={} decision={}", id, request.solution(),
                evidence.evidenceId(), evidence.gateDecision());
        return evidence;
    }

    @GetMapping("/evidence/{evidenceId}")
    EvidenceView evidence(@PathVariable String evidenceId) {
        return EvidenceView.from(gate.evidence(evidenceId));
    }
}
