package com.example.governance.assistant.domain.tollgate;

import java.util.List;

/**
 * All rule results at one gate and the combined decision, with what is needed to reproduce it: the bundle digest
 * and every exception the evaluator was given, valid or not.
 */
public record GateAssessment(Gate gate, String ruleBundle, String ruleBundleSha256, List<RuleResult> results,
                             GateDecision decision, List<ApprovedException> exceptionsConsidered) {

    public GateAssessment {
        results = List.copyOf(results);
        exceptionsConsidered = List.copyOf(exceptionsConsidered);
    }
}
