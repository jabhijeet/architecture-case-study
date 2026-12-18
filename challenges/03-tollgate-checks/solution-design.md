# Challenge 3: Automated Tollgate Checks

## Executive Summary

Tollgate reviews today give different answers for the same facts and leave "we don't know yet" situations unresolved. We propose a deterministic check that applies each versioned rule to the solution's data and returns one of four explicit outcomes, pass, fail, exception, or insufficient-information, then combines them into a gate decision with a defined escalation route and response time for each non-pass outcome. Teams get an immediate, explained answer, and missing information is never treated as compliance. The main risk, the check being wrong at scale, is contained by rule test cases, reproducible results, and sampled human assurance.

**Ask.** Endorse the four-outcome policy, including that insufficient-information blocks the Release gate once the advisory phase ends. Have the ARB chair commit to the escalation response times, with a delegated approver per domain, before blocking starts.

## Challenge

> Automated tollgate checks: Design checks that apply the rules to representative solution or project data. Explain the logic for pass, fail, exception, and insufficient-information outcomes, including escalation.

A gate that guesses when data is missing is a control weakness. Regulators and auditors expect decisions to be consistent and reproducible.

The design must show:

- how rules are applied to solution data;
- the exact logic for pass, fail, exception, and insufficient-information;
- how per-rule outcomes become a gate decision;
- escalation for each non-pass outcome.

## Solution Summary

- **Deterministic evaluation**: same input and same rule bundle always give the same result; the check is a pure function, so any decision can be reproduced later from the stored inputs.
- **Per-rule logic in a fixed order**: scope, then required inputs, then the pass condition, then the exception lookup.
- **Gate decision by severity**: fail, then insufficient-information, then exception, then pass; a high-risk tier always adds ARB review.
- **Escalation matrix**: each outcome has a named role, a response time, and a next level if the time is missed.
- **Advisory before blocking**: new or changed rules run in advisory mode first (Challenge 2 effective dates).

## Solution Design

### Approach

Per-rule evaluation:

```mermaid
flowchart TD
    A[Rule at pinned version] --> B{In scope for this gate,<br/>tier and solution?}
    B -- no --> NA[not-applicable<br/>recorded, no effect]
    B -- yes --> C{All required inputs<br/>present and valid?}
    C -- no --> II[insufficient-information]
    C -- yes --> D{Pass condition met?}
    D -- yes --> P[pass]
    D -- no --> E{Approved, unexpired exception<br/>for this solution and rule?}
    E -- yes --> X[exception]
    E -- no --> F[fail]
```

The four outcomes, defined:

| Outcome | Meaning | Effect on gate |
|---|---|---|
| **pass** | Facts are known and meet the rule | None |
| **fail** | Facts are known and do not meet the rule, and no valid exception exists | Blocks |
| **exception** | Facts do not meet the rule, but an approved, unexpired exception covers this solution and rule | Does not block; recorded and tracked to expiry |
| **insufficient-information** | Required facts are missing, malformed, stale, or an enrichment source could not answer | Blocks until resolved; never treated as pass |

`not-applicable` is recorded for transparency when a rule is out of scope; it is not a decision outcome.

Gate decision:

| Condition (checked in this order) | Gate decision |
|---|---|
| Any rule is fail | **blocked**: fix or request an exception |
| Any rule is insufficient-information | **blocked, pending information**: routed to the information owner |
| Solution risk tier is high | **ARB review required**, whatever the rule outcomes |
| Any rule is exception | **pass with exceptions** |
| Otherwise | **pass** |

Escalation matrix:

| Outcome | First route | Response time | If not resolved |
|---|---|---|---|
| fail | Delivery team (fix) or rule owner (exception request) | Team-driven; exception decision within 5 working days | Rule owner's head of function, then ARB |
| insufficient-information | Owner of the missing fact: team for manifest gaps, source owner for enrichment gaps (for example, third-party risk for vendor status) | 5 working days | ARB chair |
| exception nearing expiry | Delivery team and exception approver | Reminder 30 days before | Becomes fail on expiry |
| high-risk tier | ARB | Next ARB session, at most 10 working days | Global Head of Architecture |

Check results carry the reason, the facts used, and the fix guidance from the rule's messages, so teams know what to do without a meeting.

### Inputs

- Enriched solution data (manifest plus enterprise facts, Challenge 1), hashed.
- Rule bundle at the centrally pinned version (Challenge 2).
- Exception register (Challenge 4). The gate does not trust it blindly: an exception covers a fail only if it was approved by the role the rule names, runs no longer than the rule's `max_duration_days`, was granted against the same major version of the rule, and has not expired. Otherwise the fail stands and the reason is recorded.
- Solution ID from the service catalogue, never a document or repository name. The gate runs only if the person who confirmed the manifest is an accountable reviewer for that solution, so a team cannot borrow another solution's exception.
- Solution risk tier.

Example, the Challenge 1 solution at the Release gate (synthetic):

```yaml
solution: { id: SOL-0042, risk_tier: medium }
gate: release
facts:
  data.classification: confidential
  security.encryption_at_rest: true
  scan.storage_encryption_enabled: false     # from infrastructure scan
  hosting: { model: public-cloud, region: eu-central }
  vendor_register: { VND-017: approved }     # assessment completed since Design gate
  resilience: { criticality: important, rto_hours: 4 }
exceptions:
  - { id: EXC-0007, rule: RES-004, expires: 2027-03-31, status: approved }
```

### Outputs

| Rule | Logic path | Outcome |
|---|---|---|
| SEC-001 1.2.0 | In scope; release input present; scan shows encryption disabled; no exception | **fail** |
| DATA-002 1.0.0 | In scope; region approved | **pass** |
| TPR-003 2.1.0 | In scope; VND-017 approved | **pass** |
| RES-004 1.1.0 | In scope; 4 hours over 2-hour limit; EXC-0007 valid | **exception** |

Gate decision: **blocked**, because SEC-001 fails. The declaration said encrypted, but the scan disagrees, which is exactly what the Release gate is for. Route: delivery team to fix storage encryption, or the CISO office for an exception. Result record:

```json
{
  "check_run_id": "RUN-2026-12-04-0193",
  "solution_id": "SOL-0042",
  "gate": "release",
  "rule_bundle": "governance-rules@1.4.0",
  "gate_decision": "blocked",
  "results": [
    { "rule_id": "SEC-001", "rule_version": "1.2.0", "outcome": "fail",
      "facts": { "scan.storage_encryption_enabled": false },
      "message": "Confidential data must be encrypted at rest. Enable storage encryption or request an exception.",
      "route": "delivery-team" }
  ]
}
```

(Other results omitted for brevity; the full record becomes evidence in Challenge 4.)

### Assumptions and Limitations

**Assumptions**

- Enrichment sources return a freshness timestamp so stale data can be detected.
- Exception records are machine-readable and authoritative.
- A risk-tiering scheme exists.

**Limitations**

- The check is only as good as its rules and inputs; it cannot detect a requirement nobody codified.
- Combining outcomes by severity is simple by design; it does not weigh one rule against another.
- Contradictions between declaration and scan are surfaced as fails at Release, but at Design only declarations exist.

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: deterministic per-rule outcomes, severity-ordered gate decision, explicit escalation matrix | Explainable; reproducible; insufficient-information never passes | Binary per rule; no notion of overall risk appetite | Chosen: easiest to audit and explain |
| **More advanced**: risk-scored decisions combining rule results, solution context, and history into a residual risk score with thresholds per tier | Nuanced; can prioritise review effort | Hard to explain and calibrate; scores invite debate; needs historical data | Not now: revisit once evidence history exists to calibrate scores, and use scores to prioritise review, not to pass |
| **Different**: three outcomes only (pass, fail, manual review) | Simpler | Merges "missing facts" with "needs judgement", losing the routing and the metric | Rejected: the brief asks for all four, and the distinction drives escalation |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Missing data | insufficient-information, blocks | Treat as pass with warning | Fail-safe; missing facts are not compliance |
| Exception check order | After a failed condition | Before evaluation | Evidence always shows what the facts were, even when covered by an exception |
| High-risk solutions | Always ARB review | Automated pass | Keeps a human gate where impact is highest |
| New rules | Advisory period before blocking | Immediate blocking | Avoids surprise failures; teams can prepare |

Decision record: [ADR 0003, four outcomes with missing information as blocking](../../docs/adr/0003-treat-missing-information-as-a-blocking-outcome.md). The Design gate logic runs in the proof of concept (`TollgateEvaluator` in `challenges/05-ai-architecture-intelligence/poc/`).

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Many insufficient-information results frustrate teams | Adoption | High (early) | Medium | Prevent: manifest validation in pull requests; Challenge 5 assistant pre-fills gaps | Head of Architecture India |
| R2 | False passes due to stale enrichment data | Control | Medium | High | Prevent: freshness limit per source; stale data gives insufficient-information | Platform team (India) |
| R3 | Escalations ignored | Control | Medium | High | Detect: response-time tracking; correct: automatic escalation to the next level | ARB chair |
| R4 | Exception becomes the default route | Control | Medium | Medium | Detect: exception rate per rule and team; owner reviews rules above threshold | Rule owners |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| Check run time per gate | Speed | Under 2 minutes | Run timestamps | Platform team (India) |
| Insufficient-information resolved within response time | Control (leading) | Above 90% | Escalation records | Rule owners |
| False-fail rate reported by teams | Quality (leading) | Below 5% of fails after pilot | Contested fails confirmed by rule owner | Rule owners |
| Reproducibility: re-run of a stored decision gives the same result | Control | 100% in quarterly sample | Re-run from stored inputs | Architecture assurance |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Advisory | 0-3 months | Evaluator with all four outcomes; both gates advisory | Outcomes match manual review on pilot solutions | Head of Architecture India | Rules (Challenge 2) |
| 2. Blocking | 3-6 months | Fail and insufficient-information block the Release gate; escalation matrix live | Response-time targets met for two months | ARB chair; rule owners | Exception register (Challenge 4) |
| 3. Scale | 6-12 months | Both gates blocking for all onboarded teams; freshness rules per source | Metrics reviewed monthly in governance forum | Global Head of Architecture | Enterprise source APIs |

### Paved Road

- **For teams**: the check runs automatically in the pipeline template; results show reason, facts, fix guidance, and a one-click exception request.
- **Local dry run**: the same check can run on a developer's machine against the manifest before pushing.
- **Leaving the paved road**: none for the check itself; disputes go through the exception route.

### Developer Tooling

Developers find out before the gate, not at it. The pre-check runs the gate's own evaluator, rule bundle, enrichment, and exceptions, so it can never disagree with the gate.

| Job | AI tool | Status |
|---|---|---|
| "Will my change pass?" | MCP tool `precheck_manifest`: the four outcomes per rule and the predicted gate decision, marked advisory | Built |
| Understand and fix each non-pass outcome | Skill [`precheck-design-gate`](../../developer-kit/skills/precheck-design-gate/SKILL.md): explains each fail, insufficient-information, and exception, names the owner, and never suggests hiding a fact | Built |
| Check before pushing | The same check as a pre-commit hook and a pull-request comment | Designed |

**Guardrail.** A pre-check is never stored and never counts as evidence; only the gate on a reviewer-confirmed manifest is binding.

## What If Something Fails

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| Evaluator crashes on a rule | Error recorded for the rule | That rule returns insufficient-information; gate blocked | Fix and re-run | Platform team (India) |
| Exception register unavailable | Lookup timeout | Failed conditions stay fail, never silently exception | Re-run when available | Platform team (India) |
| Systematic false fails after a rule release | Spike in contested fails | Revert bundle version | Correct rule; new version | Rule owner |
| ARB cannot meet the response time | Queue-age alert | Delegated approver for the domain | Capacity review | ARB chair |

## Conclusion

The tollgate check turns versioned rules into consistent, explained decisions with four explicit outcomes and a clear owner for every non-pass result. It consumes the rules from Challenge 2 and produces the results that Challenge 4 records as evidence. The key leadership decision is to approve the escalation matrix and its response times.
