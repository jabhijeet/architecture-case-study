package com.example.governance.assistant.domain.tollgate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The deliberately small rule language of Challenge 2. Each operator is a record; a rule combines them.
 * A condition that needs a missing fact returns {@link Truth#UNKNOWN}, which the evaluator turns into
 * insufficient-information. No condition can turn a missing fact into a pass.
 */
public sealed interface Condition permits Condition.Always, Condition.Missing, Condition.Equals, Condition.In,
        Condition.NotIn, Condition.AllIn, Condition.AnyIn, Condition.AtMostBy, Condition.All, Condition.Any {

    Truth evaluate(Facts facts);

    /** Every fact the condition reads, listed in evidence as the facts used. */
    List<String> fields();

    /** No condition: the rule always applies. */
    record Always() implements Condition {
        public Truth evaluate(Facts facts) {
            return Truth.TRUE;
        }

        public List<String> fields() {
            return List.of();
        }
    }

    /** True when any listed fact is absent. Never unknown. */
    record Missing(List<String> fields) implements Condition {
        public Missing {
            fields = List.copyOf(fields);
        }

        public Truth evaluate(Facts facts) {
            return Truth.of(fields.stream().anyMatch(f -> !facts.has(f)));
        }
    }

    record Equals(String field, String value) implements Condition {
        public Truth evaluate(Facts facts) {
            return facts.single(field).map(v -> Truth.of(v.equals(value))).orElse(Truth.UNKNOWN);
        }

        public List<String> fields() {
            return List.of(field);
        }
    }

    record In(String field, Set<String> values) implements Condition {
        public In {
            values = Set.copyOf(values);
        }

        public Truth evaluate(Facts facts) {
            return facts.single(field).map(v -> Truth.of(values.contains(v))).orElse(Truth.UNKNOWN);
        }

        public List<String> fields() {
            return List.of(field);
        }
    }

    /** True when none of the fact's values is in the set. */
    record NotIn(String field, Set<String> values) implements Condition {
        public NotIn {
            values = Set.copyOf(values);
        }

        public Truth evaluate(Facts facts) {
            return facts.list(field).map(l -> Truth.of(l.stream().noneMatch(values::contains))).orElse(Truth.UNKNOWN);
        }

        public List<String> fields() {
            return List.of(field);
        }
    }

    /** True when every value of a list fact is in the set, for example every vendor assessment is approved. */
    record AllIn(String field, Set<String> values) implements Condition {
        public AllIn {
            values = Set.copyOf(values);
        }

        public Truth evaluate(Facts facts) {
            return facts.list(field).map(l -> Truth.of(values.containsAll(l))).orElse(Truth.UNKNOWN);
        }

        public List<String> fields() {
            return List.of(field);
        }
    }

    /** True when at least one value of a list fact is in the set. */
    record AnyIn(String field, Set<String> values) implements Condition {
        public AnyIn {
            values = Set.copyOf(values);
        }

        public Truth evaluate(Facts facts) {
            return facts.list(field).map(l -> Truth.of(l.stream().anyMatch(values::contains))).orElse(Truth.UNKNOWN);
        }

        public List<String> fields() {
            return List.of(field);
        }
    }

    /**
     * A number at most a limit that depends on another fact, for example the recovery time allowed for a criticality.
     * An unknown key or a non-numeric value is treated as unknown, never as a pass.
     */
    record AtMostBy(String field, String by, Map<String, Integer> limits) implements Condition {
        public AtMostBy {
            limits = Map.copyOf(limits);
        }

        public Truth evaluate(Facts facts) {
            Optional<Integer> limit = facts.single(by).map(limits::get);
            Optional<Integer> actual = facts.single(field).flatMap(AtMostBy::parse);
            if (limit.isEmpty() || actual.isEmpty()) {
                return Truth.UNKNOWN;
            }
            return Truth.of(actual.get() <= limit.get());
        }

        public List<String> fields() {
            return List.of(field, by);
        }

        private static Optional<Integer> parse(String value) {
            try {
                return Optional.of(Integer.parseInt(value));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
    }

    /** All must hold: false wins, then unknown. */
    record All(List<Condition> conditions) implements Condition {
        public All {
            conditions = List.copyOf(conditions);
        }

        public Truth evaluate(Facts facts) {
            List<Truth> results = conditions.stream().map(c -> c.evaluate(facts)).toList();
            if (results.contains(Truth.FALSE)) {
                return Truth.FALSE;
            }
            return results.contains(Truth.UNKNOWN) ? Truth.UNKNOWN : Truth.TRUE;
        }

        public List<String> fields() {
            return union(conditions);
        }
    }

    /** At least one must hold: true wins, then unknown. */
    record Any(List<Condition> conditions) implements Condition {
        public Any {
            conditions = List.copyOf(conditions);
        }

        public Truth evaluate(Facts facts) {
            List<Truth> results = conditions.stream().map(c -> c.evaluate(facts)).toList();
            if (results.contains(Truth.TRUE)) {
                return Truth.TRUE;
            }
            return results.contains(Truth.UNKNOWN) ? Truth.UNKNOWN : Truth.FALSE;
        }

        public List<String> fields() {
            return union(conditions);
        }
    }

    private static List<String> union(List<Condition> conditions) {
        List<String> fields = new ArrayList<>();
        conditions.forEach(c -> c.fields().stream().filter(f -> !fields.contains(f)).forEach(fields::add));
        return List.copyOf(fields);
    }
}
