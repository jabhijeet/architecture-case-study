package com.example.governance.assistant.domain.tollgate;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TollgateEvaluatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 4);

    private final TollgateEvaluator evaluator = new TollgateEvaluator();

    /** SEC-001 as in Challenge 2: applies to confidential data, needs encryption at rest, allows exceptions. */
    private final GovernanceRule sec001 = new GovernanceRule("SEC-001", "1.2.0", "Encryption at rest",
            "chief-information-security-officer", "rationale", Set.of(Gate.DESIGN, Gate.RELEASE),
            new Condition.In("data.classification", Set.of("confidential", "strictly-confidential")),
            new Condition.Missing(List.of("security.encryption_at_rest")),
            new Condition.Equals("security.encryption_at_rest", "true"),
            true, "chief-information-security-officer", "delivery-team", "solution-architect", 5,
            "Confidential data must be encrypted at rest.");

    /** RES-004 as in Challenge 2: always applies, maximum RTO by criticality. */
    private final GovernanceRule res004 = new GovernanceRule("RES-004", "1.1.0", "Recovery time",
            "head-of-operational-resilience", "rationale", Set.of(Gate.DESIGN, Gate.RELEASE), null, null,
            new Condition.AtMostBy("resilience.rto_hours", "resilience.criticality",
                    Map.of("critical", 1, "important", 2, "standard", 24)),
            true, "head-of-operational-resilience", "delivery-team", "solution-architect", 5,
            "RTO exceeds the maximum for the criticality.");

    @Test
    void evaluate_whenRequirementMet_returnsPass() {
        RuleResult result = evaluate(sec001, facts("data.classification", "confidential",
                "security.encryption_at_rest", "true"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.PASS);
        assertThat(result.ruleVersion()).isEqualTo("1.2.0");
        assertThat(result.escalateTo()).isNull();
    }

    @Test
    void evaluate_whenRequirementNotMet_returnsFailRoutedToDeliveryTeam() {
        RuleResult result = evaluate(sec001, facts("data.classification", "confidential",
                "security.encryption_at_rest", "false"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.escalateTo()).isEqualTo("delivery-team");
        assertThat(result.responseWorkingDays()).isEqualTo(5);
    }

    @Test
    void evaluate_whenRequiredFactMissing_returnsInsufficientInformationNeverPass() {
        RuleResult result = evaluate(sec001, facts("data.classification", "confidential"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.INSUFFICIENT_INFORMATION);
        assertThat(result.escalateTo()).isEqualTo("solution-architect");
        assertThat(result.factsUsed()).containsEntry("security.encryption_at_rest", "(missing)");
    }

    @Test
    void evaluate_whenScopeFactMissing_returnsInsufficientInformation() {
        RuleResult result = evaluate(sec001, facts("security.encryption_at_rest", "true"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.INSUFFICIENT_INFORMATION);
        assertThat(result.reason()).contains("data.classification");
    }

    @Test
    void evaluate_whenOutOfScope_returnsNotApplicable() {
        RuleResult result = evaluate(sec001, facts("data.classification", "internal"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.NOT_APPLICABLE);
    }

    @Test
    void evaluate_whenFailCoveredByValidException_returnsException() {
        ApprovedException exc0007 = new ApprovedException("EXC-0007", "solution-a", "RES-004",
                "head-of-operational-resilience", LocalDate.of(2027, 3, 31), "Move to active-active");

        RuleResult result = evaluate(res004, facts("resilience.criticality", "important",
                "resilience.rto_hours", "4"), List.of(exc0007));

        assertThat(result.outcome()).isEqualTo(Outcome.EXCEPTION);
        assertThat(result.exceptionId()).isEqualTo("EXC-0007");
        assertThat(result.exceptionExpires()).isEqualTo(LocalDate.of(2027, 3, 31));
        assertThat(result.escalateTo()).isNull();
    }

    @Test
    void evaluate_whenExceptionExpired_returnsFail() {
        ApprovedException expired = new ApprovedException("EXC-0001", "solution-a", "RES-004",
                "head-of-operational-resilience", LocalDate.of(2026, 11, 30), "Expired");

        RuleResult result = evaluate(res004, facts("resilience.criticality", "important",
                "resilience.rto_hours", "4"), List.of(expired));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.reason()).contains("EXC-0001 expired");
    }

    @Test
    void evaluate_whenExceptionIsForAnotherSolution_returnsFail() {
        ApprovedException other = new ApprovedException("EXC-0007", "solution-b", "RES-004",
                "head-of-operational-resilience", LocalDate.of(2027, 3, 31), "Other solution");

        RuleResult result = evaluate(res004, facts("resilience.criticality", "important",
                "resilience.rto_hours", "4"), List.of(other));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
    }

    @Test
    void evaluate_whenCriticalityUnknownToRule_returnsInsufficientInformation() {
        RuleResult result = evaluate(res004, facts("resilience.criticality", "unknown-tier",
                "resilience.rto_hours", "1"), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.INSUFFICIENT_INFORMATION);
    }

    @Test
    void assess_whenAnyRuleLacksInformation_blocksGate() {
        RuleBundle bundle = new RuleBundle("governance-rules", "1.4.0", List.of(sec001, res004));

        GateAssessment assessment = evaluator.assess(bundle, Gate.DESIGN, "solution-a",
                facts("data.classification", "confidential", "security.encryption_at_rest", "true"), List.of(), TODAY);

        assertThat(assessment.ruleBundle()).isEqualTo("governance-rules@1.4.0");
        assertThat(assessment.results()).extracting(RuleResult::outcome)
                .containsExactly(Outcome.PASS, Outcome.INSUFFICIENT_INFORMATION);
        assertThat(assessment.decision()).isEqualTo(GateDecision.BLOCKED);
    }

    @Test
    void assess_whenOnlyPassesAndValidExceptions_proceeds() {
        RuleBundle bundle = new RuleBundle("governance-rules", "1.4.0", List.of(sec001, res004));
        ApprovedException exc0007 = new ApprovedException("EXC-0007", "solution-a", "RES-004",
                "head-of-operational-resilience", LocalDate.of(2027, 3, 31), "Move to active-active");

        GateAssessment assessment = evaluator.assess(bundle, Gate.DESIGN, "solution-a",
                facts("data.classification", "confidential", "security.encryption_at_rest", "true",
                        "resilience.criticality", "important", "resilience.rto_hours", "4"),
                List.of(exc0007), TODAY);

        assertThat(assessment.results()).extracting(RuleResult::outcome)
                .containsExactly(Outcome.PASS, Outcome.EXCEPTION);
        assertThat(assessment.decision()).isEqualTo(GateDecision.PROCEED);
    }

    @Test
    void facts_hashIsIndependentOfInsertionOrder() {
        Facts a = facts("hosting.model", "public-cloud", "hosting.region", "eu-central");
        Facts b = facts("hosting.region", "eu-central", "hosting.model", "public-cloud");

        assertThat(a.sha256()).isEqualTo(b.sha256());
    }

    private RuleResult evaluate(GovernanceRule rule, Facts facts, List<ApprovedException> exceptions) {
        return evaluator.evaluate(rule, "solution-a", facts, exceptions, TODAY);
    }

    private static Facts facts(String... keyValues) {
        java.util.Map<String, List<String>> values = new java.util.LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            values.put(keyValues[i], List.of(keyValues[i + 1]));
        }
        return new Facts(values);
    }
}
