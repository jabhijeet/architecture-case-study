package com.example.governance.assistant.adapter.in.web;

import com.example.governance.assistant.adapter.in.web.TollgateDtos.EvidenceView;
import com.example.governance.assistant.application.port.in.AssessDesignGateUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST adapter for the Design gate: runs the deterministic check on a finalised manifest and returns its evidence. */
@RestController
@RequestMapping("/api/v1")
class TollgateController {

    private static final Logger log = LoggerFactory.getLogger(TollgateController.class);

    private final AssessDesignGateUseCase gate;

    TollgateController(AssessDesignGateUseCase gate) {
        this.gate = gate;
    }

    @PostMapping("/drafts/{id}/design-gate")
    @ResponseStatus(HttpStatus.CREATED)
    EvidenceView assessDesignGate(@PathVariable String id) {
        EvidenceView evidence = EvidenceView.from(gate.assessDesignGate(id));
        log.info("Design gate draft={} evidence={} decision={}", id, evidence.evidenceId(), evidence.gateDecision());
        return evidence;
    }

    @GetMapping("/evidence/{evidenceId}")
    EvidenceView evidence(@PathVariable String evidenceId) {
        return EvidenceView.from(gate.evidence(evidenceId));
    }
}
