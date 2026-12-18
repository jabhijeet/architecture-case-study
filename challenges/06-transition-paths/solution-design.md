# Challenge 6: Architecture Transition Paths (Bonus)

## Executive Summary

Migration plans are usually drawn by hand from incomplete inventories, so hidden dependencies and compliance gaps surface late and expensively. We propose a method that builds a dependency graph from current-state data, compares it with the target state, and generates sequenced migration waves in which every intermediate state is checked against the same governance rules used at the tollgates. Leaders get options with explicit assumptions, data-quality confidence, risks, and trade-offs, and architects validate the plan at defined points. The main risk, planning on wrong or missing dependency data, is made visible through confidence scores and resolved through targeted discovery and owner validation.

**Ask.** Nominate one small domain, with access to its inventory data and time from its domain architects, to prove the method within three months. The test is a plan those architects validate.

## Challenge

> Describe how you would generate actionable transition paths from the current architecture to the target architecture. Explain how you would use current- and target-state information to identify gaps, dependencies, constraints, intermediate states, sequencing options, and recommended migration steps. Show how you would make assumptions, data quality, risks, trade-offs, and required human validation explicit.

Intermediate states are where resilience and compliance usually break: a half-migrated estate must still meet data residency, security, and recovery requirements.

The design must show: gap and dependency identification, constraints, intermediate states, sequencing options, recommended steps, and explicit assumptions, data quality, risks, trade-offs, and human validation.

## Solution Summary

- **Model both states** as data: components, interfaces, data stores, hosting, and dependencies (current from inventory sources; target from target patterns and decisions).
- **Gap analysis** per component: what changes (hosting, platform, data store) and which governance rules the target must satisfy (Challenge 2 rules reused as constraints).
- **Dependency graph** with a confidence score per edge, from inventory, interface catalogue, and network flow data.
- **Sequencing**: components grouped into waves respecting dependencies and constraints; each intermediate state is evaluated by the tollgate check (Challenge 3) so no wave produces a non-compliant estate.
- **Options and validation**: two or three sequencing options with trade-offs; named human validation points before any plan is accepted.

## Solution Design

### Approach

```mermaid
flowchart LR
    C[Current state<br/>inventory, interfaces, flows] --> G[Gap analysis<br/>current vs target]
    T[Target state<br/>patterns, decisions, rules] --> G
    G --> DG[Dependency graph<br/>with confidence per edge]
    DG --> S[Sequencing options<br/>waves, constraints]
    S --> I[Check each intermediate state<br/>with tollgate rules]
    I --> O[Options with assumptions,<br/>risks, trade-offs]
    O --> H{Architect, owner, and risk<br/>validation}
    H --> P[Recommended migration plan]
```

1. **Gaps**: for each component, compare current and target attributes; classify the move (rehost, replatform, refactor, retire).
2. **Dependencies**: build a directed graph; edges carry type (synchronous call, batch, shared database) and confidence (high: confirmed by two sources; low: one source only).
3. **Constraints**: governance rules (for example, DATA-002 residency, RES-004 recovery time), business freeze windows, contract end dates, team capacity.
4. **Sequencing**: order by dependencies (dependants move with or after what they rely on, or a bridge is planned), group into waves, and generate options such as "data first" or "consumers first".
5. **Intermediate states**: each wave's resulting estate is described as manifests and run through the tollgate check; a wave that would fail a rule needs a bridge (for example, private connectivity) or re-sequencing.
6. **Explicitness**: each option lists assumptions, low-confidence dependencies, risks, and the decisions that need human validation.

AI (Challenge 5 pattern) can propose missing dependencies from documents, always as low-confidence edges for human confirmation.

### Inputs

Synthetic current-state estate:

| Component | Type | Current hosting | Target | Depends on | Edge confidence |
|---|---|---|---|---|---|
| DB-1 | Shared database, confidential | On-premises | Managed cloud database, eu-central | none | n/a |
| APP-A | Portfolio analytics | On-premises | Public cloud, eu-central | DB-1 (shared database) | High |
| APP-B | Reporting | On-premises | Public cloud, eu-central | APP-A (synchronous API) | High |
| APP-C | Client portal, personal data | On-premises | Public cloud, eu-central | APP-B (batch) | Low: one source only |

Constraints: year-end reporting freeze in December; APP-C must keep RTO of 2 hours or less (RES-004); all confidential data in approved regions (DATA-002).

### Outputs

Recommended option, "data first with bridge" (synthetic):

| Wave | Move | Intermediate state check | Bridge or condition |
|---|---|---|---|
| 1 | DB-1 to managed cloud database | DATA-002 pass (eu-central); SEC-001 pass | Private connectivity on-premises to cloud for APP-A, APP-B |
| 2 | APP-A, then APP-B | RES-004 pass once cloud failover tested | Latency test of APP-B to APP-A before cut-over |
| 3 | APP-C (after December freeze) | RES-004: insufficient-information until DR test | Validate the low-confidence APP-B to APP-C batch dependency first |
| 4 | Retire on-premises DB-1 copy and connectivity | Estate fully on target | Decommission sign-off |

Alternative option, "consumers first": move APP-C first for client benefit; rejected because APP-C would call on-premises systems across the bridge, adding latency and a residency review for personal data in transit.

Explicit for each option: **assumptions** (connectivity in place by wave 1; teams available), **data quality** (one low-confidence edge, 75% of interfaces confirmed by two sources), **risks** (shared database cut-over), **human validation** (domain architects confirm the dependency graph; business owners confirm freeze windows; resilience office approves the wave 3 DR test plan).

### Assumptions and Limitations

**Assumptions**

- Inventory and interface data exist for most components; gaps can be filled by discovery.
- Target state is defined by patterns and decisions, not only by a drawing.

**Limitations**

- Generated sequences are proposals; cost, people, and politics are weighed by humans.
- Dependency discovery from flows misses rarely used interfaces (for example, annual batches).
- Large estates need the graph analysis to be tool-supported; the method stays the same.

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: dependency graph with confidence, rule-checked intermediate states, options for human validation | Reuses governance rules; makes uncertainty visible; explainable | Needs reasonable inventory data | Chosen |
| **More advanced**: optimisation engine over a full enterprise architecture knowledge graph, simulating cost, risk, and capacity to generate optimal roadmaps continuously | Finds non-obvious sequences; updates with change | Needs high-quality, complete data and a modelling team; outputs are hard to explain | Not now: revisit when the repository data is mature and portfolio-scale migration justifies it |
| **Different**: expert-led workshops and spreadsheets | Uses tacit knowledge; low tooling | Hidden dependencies missed; no compliance check of intermediate states | Rejected as the main method; workshops remain as a validation step |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Constraint source | Reuse tollgate rules | Separate migration checklist | One definition of compliance for delivery and migration |
| Uncertainty | Confidence per dependency | Assume inventory is correct | Plans fail on unknown dependencies |
| Output | Two or three options with trade-offs | Single "optimal" plan | Leaders choose with risk appetite and context |

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Missing dependency breaks a service mid-migration | Data quality | Medium | High | Confidence scores; discovery for low-confidence edges; owner confirmation | Domain architect |
| R2 | Intermediate state breaches residency or resilience | Control | Low | High | Every wave checked with tollgate rules before approval | Head of Architecture India |
| R3 | Plan ignores capacity and business calendar | Delivery | Medium | Medium | Freeze windows and capacity as explicit constraints; business validation | Programme lead |
| R4 | Over-trust in generated plans | Over-reliance | Medium | Medium | Plans labelled as proposals; named validation points | Global Head of Architecture |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| Dependencies discovered after planning | Quality (lagging) | Below 5% of edges | Post-wave review | Domain architects |
| Intermediate states passing governance checks | Control | 100% before approval | Check results per wave | Head of Architecture India |
| Share of edges confirmed by two sources | Data quality (leading) | Above 90% before wave 1 | Graph statistics | Domain architects |
| Waves delivered without unplanned rollback | Outcome (lagging) | Above 90% | Programme records | Programme lead |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Method | 0-3 months | Data model for current and target state; method on one small domain | Plan validated by domain architects | Head of Architecture India | Inventory data; rules (Challenge 2) |
| 2. Tooling | 3-6 months | Graph analysis and intermediate-state checks automated | Two domains planned with the method | Platform team (India) | Tollgate check (Challenge 3) |
| 3. Portfolio | 6-12 months | Used for all major migrations; plans recorded as evidence | Metrics reviewed in governance forum | Global Head of Architecture | Evidence repository (Challenge 4) |

### Paved Road

- **For programmes**: a template data model, a dependency confidence report, and an automatic check of each planned wave.
- **For architects**: validation checklist per option; decisions recorded as ADRs.
- **Leaving the paved road**: workshop-only plans require ARB review of intermediate states.

### Developer Tooling

Every intermediate state of a migration is checked against the same rules as the target, from the architect's assistant.

| Job | AI tool | Status |
|---|---|---|
| Propose the waves and pre-check every intermediate state | Skill [`plan-transition-wave`](../../developer-kit/skills/plan-transition-wave/SKILL.md) with MCP tool `precheck_manifest` | Built |
| See real dependencies the manifest does not show | MCP tool `get_dependencies` from the configuration database | Designed |

**Guardrail.** The plan is a proposal; the solution architect and the rule owners validate the sequence and any exception.

## What If Something Fails

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| Unknown dependency found during a wave | Monitoring and incidents during cut-over | Roll back the wave using the bridge | Add edge; re-plan | Domain architect |
| Intermediate state fails a rule late | Pre-wave check | Wave postponed | Add bridge or exception through Challenge 4 | Programme lead |
| Inventory data too poor to plan | Low overall confidence score | Targeted discovery before sequencing | Improve source data ownership | Domain architects |

## Conclusion

Transition planning uses the same rules, checks, and evidence as delivery governance, so every intermediate state is compliant by construction and every uncertainty is visible before it becomes an incident. It extends Challenges 2 to 4 from single solutions to portfolio change. The first step is to pilot the method on one domain with good inventory data.
