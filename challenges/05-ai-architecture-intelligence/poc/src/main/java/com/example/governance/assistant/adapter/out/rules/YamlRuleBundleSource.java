package com.example.governance.assistant.adapter.out.rules;

import com.example.governance.assistant.application.port.out.RuleBundleSource;
import com.example.governance.assistant.domain.tollgate.Condition;
import com.example.governance.assistant.domain.tollgate.Gate;
import com.example.governance.assistant.domain.tollgate.GovernanceRule;
import com.example.governance.assistant.domain.tollgate.RuleBundle;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Loads the rule bundle from YAML files in the format of Challenge 2: {@code bundle.yaml} names the bundle, its
 * version and its rules; each rule is {@code <rule-id>.yaml}. An invalid rule stops loading with a clear message,
 * the equivalent of the schema check that blocks a rule release in CI.
 */
public class YamlRuleBundleSource implements RuleBundleSource {

    private final Path rulesDir;

    public YamlRuleBundleSource(Path rulesDir) {
        this.rulesDir = rulesDir;
    }

    @Override
    public RuleBundle load() {
        Map<String, Object> bundle = read(rulesDir.resolve("bundle.yaml"));
        List<GovernanceRule> rules = new ArrayList<>();
        for (Object id : list(bundle, "rules", "bundle.yaml")) {
            rules.add(parseRule(read(rulesDir.resolve(id + ".yaml")), id.toString()));
        }
        return new RuleBundle(text(bundle, "bundle", "bundle.yaml"), text(bundle, "version", "bundle.yaml"), rules);
    }

    static GovernanceRule parseRule(Map<String, Object> rule, String file) {
        try {
            Map<String, Object> scope = map(rule, "scope", file);
            Map<String, Object> outcomes = map(rule, "outcomes", file);
            if (!"fail".equals(String.valueOf(outcomes.get("otherwise")))) {
                throw new IllegalArgumentException("outcomes.otherwise must be 'fail'");
            }
            Map<String, Object> exception = optionalMap(rule, "exception");
            Map<String, Object> escalation = map(rule, "escalation", file);
            Map<String, Object> messages = optionalMap(rule, "messages");
            Set<Gate> gates = list(scope, "gates", file).stream()
                    .map(g -> Gate.fromLabel(g.toString()))
                    .collect(Collectors.toSet());
            return new GovernanceRule(
                    text(rule, "id", file),
                    text(rule, "version", file),
                    text(rule, "title", file),
                    text(rule, "owner", file),
                    String.valueOf(rule.getOrDefault("rationale", "")).trim(),
                    gates,
                    scope.containsKey("applies_when") ? condition(scope.get("applies_when"), file) : null,
                    outcomes.containsKey("insufficient_information_when")
                            ? condition(outcomes.get("insufficient_information_when"), file) : null,
                    condition(outcomes.get("pass_when"), file),
                    Boolean.TRUE.equals(exception.get("allowed")),
                    exception.containsKey("approver") ? exception.get("approver").toString() : null,
                    text(escalation, "fail", file),
                    text(escalation, "insufficient_information", file),
                    escalation.containsKey("response_working_days")
                            ? Integer.parseInt(escalation.get("response_working_days").toString()) : 5,
                    messages.containsKey("fail") ? messages.get("fail").toString().trim() : "Requirement not met.");
        } catch (RuntimeException e) {
            throw new IllegalStateException("Invalid rule file " + file + ".yaml: " + e.getMessage(), e);
        }
    }

    /** One operator per condition map, from the small rule language: exists checks are expressed with 'missing'. */
    static Condition condition(Object node, String file) {
        if (!(node instanceof Map<?, ?> raw) || raw.size() != 1) {
            throw new IllegalArgumentException("each condition must have exactly one operator, found: " + node);
        }
        Map.Entry<?, ?> entry = raw.entrySet().iterator().next();
        String operator = entry.getKey().toString();
        Object arg = entry.getValue();
        return switch (operator) {
            case "missing" -> new Condition.Missing(strings(arg));
            case "equals" -> new Condition.Equals(field(arg), value(arg));
            case "in" -> new Condition.In(field(arg), Set.copyOf(strings(args(arg).get("values"))));
            case "not_in" -> new Condition.NotIn(field(arg), Set.copyOf(strings(args(arg).get("values"))));
            case "all_in" -> new Condition.AllIn(field(arg), Set.copyOf(strings(args(arg).get("values"))));
            case "any_in" -> new Condition.AnyIn(field(arg), Set.copyOf(strings(args(arg).get("values"))));
            case "at_most_by" -> new Condition.AtMostBy(field(arg), args(arg).get("by").toString(), limits(args(arg)));
            case "all" -> new Condition.All(children(arg, file));
            case "any" -> new Condition.Any(children(arg, file));
            default -> throw new IllegalArgumentException("unknown operator '" + operator + "'");
        };
    }

    private static List<Condition> children(Object arg, String file) {
        if (!(arg instanceof List<?> items) || items.isEmpty()) {
            throw new IllegalArgumentException("'all' and 'any' need a non-empty list of conditions");
        }
        return items.stream().map(item -> condition(item, file)).toList();
    }

    private static Map<String, Integer> limits(Map<String, Object> args) {
        if (!(args.get("limits") instanceof Map<?, ?> raw)) {
            throw new IllegalArgumentException("'at_most_by' needs a 'limits' map");
        }
        Map<String, Integer> limits = new LinkedHashMap<>();
        raw.forEach((k, v) -> limits.put(k.toString(), Integer.parseInt(v.toString())));
        return limits;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> args(Object arg) {
        if (!(arg instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("operator arguments must be a map, found: " + arg);
        }
        return (Map<String, Object>) arg;
    }

    private static String field(Object arg) {
        Object field = args(arg).get("field");
        if (field == null) {
            throw new IllegalArgumentException("operator needs a 'field'");
        }
        return field.toString();
    }

    private static String value(Object arg) {
        Object value = args(arg).get("value");
        if (value == null) {
            throw new IllegalArgumentException("'equals' needs a 'value'");
        }
        return value.toString();
    }

    private static List<String> strings(Object node) {
        if (!(node instanceof List<?> items) || items.isEmpty()) {
            throw new IllegalArgumentException("expected a non-empty list, found: " + node);
        }
        return items.stream().map(Object::toString).toList();
    }

    private static String text(Map<String, Object> node, String key, String file) {
        Object value = node.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("'" + key + "' is required in " + file);
        }
        return value.toString().trim();
    }

    private static List<?> list(Map<String, Object> node, String key, String file) {
        if (!(node.get(key) instanceof List<?> items) || items.isEmpty()) {
            throw new IllegalArgumentException("'" + key + "' must be a non-empty list in " + file);
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Map<String, Object> node, String key, String file) {
        if (!(node.get(key) instanceof Map<?, ?> child)) {
            throw new IllegalArgumentException("'" + key + "' is required in " + file);
        }
        return (Map<String, Object>) child;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> optionalMap(Map<String, Object> node, String key) {
        return node.get(key) instanceof Map<?, ?> child ? (Map<String, Object>) child : Map.of();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> read(Path file) {
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            Object parsed = new Yaml(new SafeConstructor(new LoaderOptions())).load(text);
            if (!(parsed instanceof Map<?, ?>)) {
                throw new IllegalStateException("Expected a YAML mapping in " + file);
            }
            return (Map<String, Object>) parsed;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read rule file " + file, e);
        }
    }
}
