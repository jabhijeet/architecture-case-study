package com.example.governance.assistant.application;

import com.example.governance.assistant.application.port.in.GovernanceQueryUseCase;
import com.example.governance.assistant.application.port.out.ExceptionRegister;
import com.example.governance.assistant.application.port.out.RuleBundleSource;
import com.example.governance.assistant.application.port.out.SolutionCatalogue;
import com.example.governance.assistant.application.port.out.VendorAssessments;
import com.example.governance.assistant.domain.ManifestField;
import com.example.governance.assistant.domain.tollgate.Facts;
import com.example.governance.assistant.domain.tollgate.Gate;
import com.example.governance.assistant.domain.tollgate.GateAssessment;
import com.example.governance.assistant.domain.tollgate.ManifestFacts;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import com.example.governance.assistant.domain.tollgate.Solution;
import com.example.governance.assistant.domain.tollgate.TollgateEvaluator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Same rules, same evaluator, same enrichment as the binding Design gate, so a developer's pre-check
 * cannot disagree with the gate. The difference is what happens after: nothing is stored.
 */
public class GovernanceQueryService implements GovernanceQueryUseCase {

    private final SolutionCatalogue catalogue;
    private final RuleBundleSource rules;
    private final VendorAssessments vendors;
    private final ExceptionRegister exceptions;
    private final TollgateEvaluator evaluator;
    private final Clock clock;

    public GovernanceQueryService(SolutionCatalogue catalogue, RuleBundleSource rules, VendorAssessments vendors,
                                  ExceptionRegister exceptions, TollgateEvaluator evaluator, Clock clock) {
        this.catalogue = catalogue;
        this.rules = rules;
        this.vendors = vendors;
        this.exceptions = exceptions;
        this.evaluator = evaluator;
        this.clock = clock;
    }

    @Override
    public RuleBundle ruleBundle() {
        return rules.load();
    }

    @Override
    public List<Solution> solutions() {
        return catalogue.all();
    }

    @Override
    public GateAssessment precheck(String solution, Map<ManifestField, String> values) {
        if (catalogue.find(solution).isEmpty()) {
            throw new UnknownSolutionException(solution, catalogue.all().stream().map(Solution::id).toList());
        }
        Facts facts = ManifestFacts.fromValues(values, vendors::assessmentStatus);
        return evaluator.assess(rules.load(), Gate.DESIGN, solution, facts, exceptions.approvedFor(solution),
                LocalDate.now(clock));
    }
}
