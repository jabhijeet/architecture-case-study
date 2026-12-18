package com.example.governance.assistant.adapter.in.mcp;

import com.example.governance.assistant.domain.tollgate.Condition;

import java.util.TreeSet;
import java.util.stream.Collectors;

/** Plain-language rendering of a rule condition, so an assistant can explain a rule without reading YAML. */
final class ConditionText {

    private ConditionText() {
    }

    static String describe(Condition condition) {
        return switch (condition) {
            case Condition.Always a -> "always";
            case Condition.Missing m -> "any of " + String.join(", ", m.fields()) + " is missing";
            case Condition.Equals e -> e.field() + " is " + e.value();
            case Condition.In in -> in.field() + " is one of " + sorted(in.values());
            case Condition.NotIn n -> n.values().size() == 1
                    ? n.field() + " is not " + n.values().iterator().next()
                    : n.field() + " includes none of " + sorted(n.values());
            case Condition.AllIn a -> "every value of " + a.field() + " is one of " + sorted(a.values());
            case Condition.AnyIn a -> "any value of " + a.field() + " is one of " + sorted(a.values());
            case Condition.AtMostBy b -> b.field() + " is at most the limit for " + b.by() + " "
                    + b.limits().entrySet().stream().sorted(java.util.Map.Entry.comparingByValue())
                    .map(e -> e.getKey() + " " + e.getValue()).collect(Collectors.joining(", ", "(", ")"));
            case Condition.All all -> all.conditions().stream().map(ConditionText::describe)
                    .collect(Collectors.joining(" and "));
            case Condition.Any any -> any.conditions().stream().map(ConditionText::describe)
                    .collect(Collectors.joining(" or "));
        };
    }

    private static String sorted(java.util.Set<String> values) {
        return String.join(", ", new TreeSet<>(values));
    }
}
