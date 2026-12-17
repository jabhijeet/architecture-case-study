package com.example.governance.assistant.adapter.out.rules;

import com.example.governance.assistant.domain.tollgate.Condition;
import com.example.governance.assistant.domain.tollgate.Gate;
import com.example.governance.assistant.domain.tollgate.GovernanceRule;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class YamlRuleBundleSourceTest {

    @Test
    void load_readsTheReleasedBundleWithEveryRuleVersion() {
        RuleBundle bundle = new YamlRuleBundleSource(Path.of("examples", "rules")).load();

        assertThat(bundle.reference()).isEqualTo("governance-rules@1.4.0");
        assertThat(bundle.rules()).extracting(GovernanceRule::id)
                .containsExactly("SEC-001", "DATA-002", "TPR-003", "RES-004");
        assertThat(bundle.rules()).extracting(GovernanceRule::version)
                .containsExactly("1.2.0", "1.0.0", "2.1.0", "1.1.0");
    }

    @Test
    void load_mapsScopeOwnershipAndExceptionPolicy() {
        RuleBundle bundle = new YamlRuleBundleSource(Path.of("examples", "rules")).load();
        GovernanceRule data002 = bundle.rules().get(1);

        assertThat(data002.owner()).isEqualTo("chief-data-officer");
        assertThat(data002.gates().contains(Gate.DESIGN)).isEqualTo(true);
        assertThat(data002.exceptionAllowed()).isEqualTo(false);
        assertThat(data002.appliesWhen() instanceof Condition.All).isEqualTo(true);
        assertThat(bundle.rules().get(3).appliesWhen() instanceof Condition.Always).isEqualTo(true);
    }

    @Test
    void condition_withUnknownOperatorIsRejected() {
        assertThatThrownBy(() -> YamlRuleBundleSource.condition(Map.of("matches", Map.of("field", "x")), "TEST-001"))
                .hasMessageContaining("unknown operator 'matches'");
    }

    @Test
    void condition_withTwoOperatorsIsRejected() {
        Map<String, Object> twoOperators = new LinkedHashMap<>();
        twoOperators.put("missing", List.of("a"));
        twoOperators.put("equals", Map.of("field", "b", "value", "c"));

        assertThatThrownBy(() -> YamlRuleBundleSource.condition(twoOperators, "TEST-001"))
                .hasMessageContaining("exactly one operator");
    }

    @Test
    void parseRule_withoutOwnerIsRejectedWithTheFileName() {
        Map<String, Object> rule = new LinkedHashMap<>();
        rule.put("id", "TEST-001");
        rule.put("version", "1.0.0");
        rule.put("title", "No owner");
        rule.put("scope", Map.of("gates", List.of("design")));
        rule.put("outcomes", Map.of("pass_when", Map.of("missing", List.of("a")), "otherwise", "fail"));
        rule.put("escalation", Map.of("fail", "delivery-team", "insufficient_information", "solution-architect"));

        assertThatThrownBy(() -> YamlRuleBundleSource.parseRule(rule, "TEST-001"))
                .hasMessageContaining("TEST-001.yaml")
                .hasMessageContaining("owner");
    }
}
