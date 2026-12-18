package com.example.governance.assistant.application.port.in;

import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.tollgate.GateAssessment;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import com.example.governance.assistant.domain.tollgate.Solution;

import java.util.List;
import java.util.Map;

/**
 * Driving port for developer tooling (the MCP server): read the released rules and run an advisory pre-check.
 * Nothing here changes a draft, a decision, or an evidence record.
 */
public interface GovernanceQueryUseCase {

    RuleBundle ruleBundle();

    /** Solutions registered in the service catalogue; a pre-check or gate run names one of them. */
    List<Solution> solutions();

    /**
     * Applies the Design gate rules to manifest values a developer is still working on. The result is advisory:
     * it is not stored, it is not evidence, and it does not replace the binding gate on a confirmed manifest.
     */
    GateAssessment precheck(String solution, Map<ManifestField, String> values);
}
