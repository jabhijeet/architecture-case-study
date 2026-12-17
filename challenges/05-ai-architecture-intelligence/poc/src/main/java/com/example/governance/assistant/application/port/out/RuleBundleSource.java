package com.example.governance.assistant.application.port.out;

import com.example.governance.assistant.domain.tollgate.RuleBundle;

/** Driven port: the released rule bundle pinned for the gate (Challenge 2). Here, YAML files in poc/examples/rules. */
public interface RuleBundleSource {
    RuleBundle load();
}
