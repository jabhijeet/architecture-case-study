package com.example.governance.assistant.adapter.out.rules;

import com.example.governance.assistant.domain.tollgate.Condition;
import com.example.governance.assistant.domain.tollgate.Gate;
import com.example.governance.assistant.domain.tollgate.GovernanceRule;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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
        assertThat(bundle.sha256()).hasSize(64);
    }

    @Test
    void load_bundleDigestChangesWhenARuleFileChangesWithoutAVersionBump(@TempDir Path dir) throws IOException {
        copyRules(dir);
        String before = new YamlRuleBundleSource(dir).load().sha256();

        Path res004 = dir.resolve("RES-004.yaml");
        Files.writeString(res004, Files.readString(res004).replace("important: 2", "important: 4"));
        RuleBundle after = new YamlRuleBundleSource(dir).load();

        assertThat(after.reference()).isEqualTo("governance-rules@1.4.0");
        assertThat(after.sha256()).isNotEqualTo(before);
    }

    @Test
    void load_rejectsARuleThatIsNotActive(@TempDir Path dir) throws IOException {
        copyRules(dir);
        Path sec001 = dir.resolve("SEC-001.yaml");
        Files.writeString(sec001, Files.readString(sec001).replace("status: active", "status: draft"));

        assertThatThrownBy(() -> new YamlRuleBundleSource(dir).load())
                .hasMessageContaining("SEC-001.yaml")
                .hasMessageContaining("only active rules");
    }

    @Test
    void load_rejectsARuleWhoseIdDoesNotMatchItsFile(@TempDir Path dir) throws IOException {
        copyRules(dir);
        Path sec001 = dir.resolve("SEC-001.yaml");
        Files.writeString(sec001, Files.readString(sec001).replace("id: SEC-001", "id: SEC-009"));

        assertThatThrownBy(() -> new YamlRuleBundleSource(dir).load())
                .hasMessageContaining("does not match the file name");
    }

    @Test
    void load_mapsLifecycleAndExceptionPolicy() {
        GovernanceRule res004 = new YamlRuleBundleSource(Path.of("examples", "rules")).load().rules().get(3);

        assertThat(res004.lifecycle().effectiveFrom()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(res004.lifecycle().reviewBy()).isEqualTo(LocalDate.of(2027, 10, 1));
        assertThat(res004.exceptionPolicy().approver()).isEqualTo("head-of-operational-resilience");
        assertThat(res004.exceptionPolicy().maxDurationDays()).isEqualTo(180);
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
    void parseRule_allowingExceptionsWithoutMaximumDurationIsRejected() {
        Map<String, Object> rule = minimalRule();
        rule.put("exception", Map.of("allowed", true, "approver", "rule-owner"));

        assertThatThrownBy(() -> YamlRuleBundleSource.parseRule(rule, "TEST-001"))
                .hasMessageContaining("max_duration_days");
    }

    @Test
    void parseRule_withoutOwnerIsRejectedWithTheFileName() {
        Map<String, Object> rule = new LinkedHashMap<>();
        rule.put("id", "TEST-001");
        rule.put("status", "active");
        rule.put("version", "1.0.0");
        rule.put("title", "No owner");
        rule.put("scope", Map.of("gates", List.of("design")));
        rule.put("outcomes", Map.of("pass_when", Map.of("missing", List.of("a")), "otherwise", "fail"));
        rule.put("escalation", Map.of("fail", "delivery-team", "insufficient_information", "solution-architect"));

        assertThatThrownBy(() -> YamlRuleBundleSource.parseRule(rule, "TEST-001"))
                .hasMessageContaining("TEST-001.yaml")
                .hasMessageContaining("owner");
    }

    private static Map<String, Object> minimalRule() {
        Map<String, Object> rule = new LinkedHashMap<>();
        rule.put("id", "TEST-001");
        rule.put("status", "active");
        rule.put("version", "1.0.0");
        rule.put("title", "Minimal");
        rule.put("owner", "rule-owner");
        rule.put("effective_from", "2026-10-01");
        rule.put("review_by", "2027-10-01");
        rule.put("scope", Map.of("gates", List.of("design")));
        rule.put("outcomes", Map.of("pass_when", Map.of("missing", List.of("a")), "otherwise", "fail"));
        rule.put("escalation", Map.of("fail", "delivery-team", "insufficient_information", "solution-architect"));
        return rule;
    }

    private static void copyRules(Path target) throws IOException {
        try (Stream<Path> files = Files.list(Path.of("examples", "rules"))) {
            for (Path file : files.toList()) {
                Files.copy(file, target.resolve(file.getFileName()));
            }
        }
    }
}
