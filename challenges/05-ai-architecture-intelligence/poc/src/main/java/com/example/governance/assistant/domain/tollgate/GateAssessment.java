package com.example.governance.assistant.domain.tollgate;

import java.util.List;

/** All rule results at one gate and the combined decision. */
public record GateAssessment(Gate gate, String ruleBundle, List<RuleResult> results, GateDecision decision) {

    public GateAssessment {
        results = List.copyOf(results);
    }
}
