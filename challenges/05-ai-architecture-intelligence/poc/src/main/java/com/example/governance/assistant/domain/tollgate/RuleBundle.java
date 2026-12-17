package com.example.governance.assistant.domain.tollgate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A released, versioned set of rules, for example {@code governance-rules@1.4.0}. Evidence records name it. */
public record RuleBundle(String name, String version, List<GovernanceRule> rules) {

    public RuleBundle {
        rules = List.copyOf(rules);
        Set<String> ids = new HashSet<>();
        for (GovernanceRule rule : rules) {
            if (!ids.add(rule.id())) {
                throw new IllegalArgumentException("Duplicate rule " + rule.id() + " in bundle " + name);
            }
        }
    }

    public String reference() {
        return name + "@" + version;
    }
}
