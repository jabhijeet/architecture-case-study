package com.example.governance.assistant.domain.tollgate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A released, versioned set of rules, for example {@code governance-rules@1.4.0}. Evidence records name it and
 * record {@code sha256}, a digest of the released rule files, so a rule edited without a version change is caught.
 *
 * @param sha256 digest of the rule files as released; {@code null} when the bundle was not loaded from files
 */
public record RuleBundle(String name, String version, List<GovernanceRule> rules, String sha256) {

    public RuleBundle {
        rules = List.copyOf(rules);
        Set<String> ids = new HashSet<>();
        for (GovernanceRule rule : rules) {
            if (!ids.add(rule.id())) {
                throw new IllegalArgumentException("Duplicate rule " + rule.id() + " in bundle " + name);
            }
        }
    }

    public RuleBundle(String name, String version, List<GovernanceRule> rules) {
        this(name, version, rules, null);
    }

    public String reference() {
        return name + "@" + version;
    }
}
