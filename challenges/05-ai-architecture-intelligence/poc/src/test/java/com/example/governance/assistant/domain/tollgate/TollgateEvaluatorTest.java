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

    private static final GovernanceRule.Lifecycle IN_FORCE = new GovernanceRule.Lifecycle(
            LocalDate.of(2026, 10, 1), LocalDate.of(2027, 10, 1));

    /** SEC-001 as in Challenge 2: applies to confidential data, needs encryption at rest, allows exceptions. */
    private final GovernanceRule sec001 = new GovernanceRule("SEC-001", "1.2.0", "Encryption at rest",
            "chief-information-security-officer", "rationale", IN_FORCE, Set.of(Gate.DESIGN, Gate.RELEASE),
            new Condition.In("data.classification", Set.of("confidential", "strictly-confidential")),
            new Condition.Missing(List.of("security.encryption_at_rest")),
            new Condition.Equals("security.encryption_at_rest", "true"),
            new GovernanceRule.ExceptionPolicy(true, "chief-information-security-officer", 90),
            "delivery-team", "solution-architect", 5, "Confidential data must be encrypted at rest.");

    /** RES-004 as in Challenge 2: always applies, maximum RTO by criticality, exceptions up to 180 days. */
    private final GovernanceRule res004 = res004("1.1.0", IN_FORCE);

    /** EXC-0007 as in the exception register: valid for RES-004 v1.x until 2027-03-31. */
    private final ApprovedException exc0007 = exception("head-of-operational-resilience", "1.1.0",
            LocalDate.of(2026, 10, 15), LocalDate.of(2027, 3, 31));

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
        RuleResult result = evaluate(res004, facts("resilience.criticality", "important",
                "resilience.rto_hours", "4"), List.of(exc0007));

        assertThat(result.outcome()).isEqualTo(Outcome.EXCEPTION);
        assertThat(result.exceptionId()).isEqualTo("EXC-0007");
        assertThat(result.exceptionExpires()).isEqualTo(LocalDate.of(2027, 3, 31));
        assertThat(result.escalateTo()).isNull();
    }

    @Test
    void evaluate_whenExceptionExpired_returnsFail() {
        ApprovedException expired = exception("head-of-operational-resilience", "1.1.0",
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 11, 30));

        RuleResult result = evaluate(res004, facts("resilience.criticality", "important",
                "resilience.rto_hours", "4"), List.of(expired));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.reason()).contains("EXC-0007 expired on 2026-11-30");
        assertThat(result.escalateTo()).isEqualTo("delivery-team");
    }

    @Test
    void evaluate_whenExceptionIsForAnotherSolution_returnsFail() {
        ApprovedException other = new ApprovedException("EXC-0007", "solution-b", "RES-004", "1.1.0",
                "head-of-operational-resilience", LocalDate.of(2026, 10, 15), LocalDate.of(2027, 3, 31), "Other");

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

        GateAssessment assessment = evaluator.assess(bundle, Gate.DESIGN, "solution-a",
                facts("data.classification", "confidential", "security.encryption_at_rest", "true",
                        "resilience.criticality", "important", "resilience.rto_hours", "4"),
                List.of(exc0007), TODAY);

        assertThat(assessment.results()).extracting(RuleResult::outcome)
                .containsExactly(Outcome.PASS, Outcome.EXCEPTION);
        assertThat(assessment.decision()).isEqualTo(GateDecision.PROCEED);
        assertThat(assessment.exceptionsConsidered()).containsExactly(exc0007);
    }

    @Test
    void evaluate_whenExceptionApprovedByWrongRole_returnsFail() {
        ApprovedException selfApproved = exception("delivery-team-lead", "1.1.0",
                LocalDate.of(2026, 10, 15), LocalDate.of(2027, 3, 31));

        RuleResult result = evaluate(res004, rtoTooHigh(), List.of(selfApproved));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.reason()).contains("approved by delivery-team-lead")
                .contains("only head-of-operational-resilience may approve");
    }

    @Test
    void evaluate_whenExceptionLongerThanPolicyAllows_returnsFail() {
        ApprovedException tooLong = exception("head-of-operational-resilience", "1.1.0",
                LocalDate.of(2026, 10, 15), LocalDate.of(2027, 10, 15));

        RuleResult result = evaluate(res004, rtoTooHigh(), List.of(tooLong));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.reason()).contains("runs 365 days, more than the 180 allowed");
    }

    @Test
    void evaluate_whenRuleHasNewMajorVersion_oldExceptionNoLongerCovers() {
        RuleResult result = evaluate(res004("2.0.0", IN_FORCE), rtoTooHigh(), List.of(exc0007));

        assertThat(result.outcome()).isEqualTo(Outcome.FAIL);
        assertThat(result.reason()).contains("granted against RES-004 v1.1.0; v2.0.0 is a new major version");
    }

    @Test
    void evaluate_whenRuleHasNewMinorVersion_exceptionStillCovers() {
        RuleResult result = evaluate(res004("1.2.0", IN_FORCE), rtoTooHigh(), List.of(exc0007));

        assertThat(result.outcome()).isEqualTo(Outcome.EXCEPTION);
    }

    @Test
    void evaluate_whenRuleNotYetInForce_returnsNotApplicable() {
        GovernanceRule future = res004("1.1.0", new GovernanceRule.Lifecycle(
                LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1)));

        RuleResult result = evaluate(future, rtoTooHigh(), List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.NOT_APPLICABLE);
        assertThat(result.reason()).contains("effective from 2027-01-01");
    }

    @Test
    void evaluate_whenSingleValueFactHasSeveralValues_returnsInsufficientInformationNotPass() {
        Facts ambiguous = new Facts(Map.of("data.classification", List.of("confidential"),
                "security.encryption_at_rest", List.of("true", "false")));

        RuleResult result = evaluate(sec001, ambiguous, List.of());

        assertThat(result.outcome()).isEqualTo(Outcome.INSUFFICIENT_INFORMATION);
        assertThat(result.reason()).contains("not usable").contains("security.encryption_at_rest = true, false");
    }

    @Test
    void facts_hashCannotBeImitatedBySeparatorsInValues() {
        Facts oneValue = new Facts(Map.of("dependencies.third_parties", List.of("VND-017,VND-020")));
        Facts twoValues = new Facts(Map.of("dependencies.third_parties", List.of("VND-017", "VND-020")));

        assertThat(oneValue.sha256()).isNotEqualTo(twoValues.sha256());
    }

    @Test
    void facts_hashIsIndependentOfInsertionOrder() {
        Facts a = facts("hosting.model", "public-cloud", "hosting.region", "eu-central");
        Facts b = facts("hosting.region", "eu-central", "hosting.model", "public-cloud");

        assertThat(a.sha256()).isEqualTo(b.sha256());
    }

    private static GovernanceRule res004(String version, GovernanceRule.Lifecycle lifecycle) {
        return new GovernanceRule("RES-004", version, "Recovery time", "head-of-operational-resilience", "rationale",
                lifecycle, Set.of(Gate.DESIGN, Gate.RELEASE), null, null,
                new Condition.AtMostBy("resilience.rto_hours", "resilience.criticality",
                        Map.of("critical", 1, "important", 2, "standard", 24)),
                new GovernanceRule.ExceptionPolicy(true, "head-of-operational-resilience", 180),
                "delivery-team", "solution-architect", 5, "RTO exceeds the maximum for the criticality.");
    }

    private static ApprovedException exception(String approvedBy, String ruleVersion, LocalDate approvedOn,
                                               LocalDate expires) {
        return new ApprovedException("EXC-0007", "solution-a", "RES-004", ruleVersion, approvedBy, approvedOn,
                expires, "Move to active-active");
    }

    private static Facts rtoTooHigh() {
        return facts("resilience.criticality", "important", "resilience.rto_hours", "4");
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
