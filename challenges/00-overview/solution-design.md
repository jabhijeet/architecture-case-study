# Overview: Engineering-Led Architecture Governance

## Executive Summary

Architecture governance today relies on documents, meetings, and individual judgement: it slows delivery, varies by reviewer, and is hard to evidence. We propose one connected system in which standards become owned, versioned rules; every delivery pipeline checks them automatically at a Design and a Release gate; every result and human decision is stored as tamper-evident evidence; AI improves the quality of the inputs under human confirmation; and the same rules check migration plans. Routine compliant change flows in minutes, experts spend their time on genuine risk, and every decision can be traced for audit. The India architecture team engineers and runs the platform, while global architecture and the control functions keep ownership of the standards. The main risk, control functions not taking ownership of their rules, is contained by starting with willing owners and having the India team do the engineering for them.

**Ask.** Approve the three-month Prove phase: about EUR 0.2 million, a core team of about five people in Pune, a half-time standards architect in Frankfurt, and about 10% of the time of a named rule owner in each of the four control functions. Two volunteer delivery teams run in advisory mode, and an internal audit walkthrough of the pilot evidence is the exit test. Funding is released phase by phase: the full twelve months are estimated at about EUR 1.1 million, and the Platform Architecture Lead and the Global Head of Architecture decide at month three, on the evidence, whether to fund the Enforce phase and let the Release gate start blocking.

## Challenge

> The organization aims to make architecture more engineering-led, automated, and evidence-based while maintaining effective technology, data, security, risk, and regulatory controls.
>
> Conceptual design (required for all challenges): Describe how you would address each challenge and how the proposed approaches fit together. For each challenge, explain the approach, required inputs, expected outputs, and key assumptions or limitations.

The overview must show how the six designs fit together as one system, with a shared data model and operating model.

## Solution Summary

- **One pipeline, four stages**: rules (Challenge 2) are applied by checks (Challenge 3) at two tollgates in the delivery workflow (Challenge 1), producing evidence and human decisions (Challenge 4).
- **One shared data model**: rule ID and version, solution ID, check run, evidence, exception, and decision IDs link every artefact.
- **AI on the inputs, not the decisions** (Challenge 5): drafts manifests with citations; humans confirm.
- **Same rules for change at portfolio scale** (Challenge 6): every intermediate migration state is checked like a release.
- **Fail-safe throughout**: missing information or broken automation never produces a pass.

## Solution Design

### Approach

```mermaid
flowchart LR
    C2[Challenge 2<br/>Rules as code<br/>SEC-001 v1.2.0] --> C3[Challenge 3<br/>Tollgate check<br/>4 outcomes]
    M[Solution manifest] --> C3
    C5[Challenge 5<br/>AI drafts manifest,<br/>human confirms] --> M
    C3 --> C4[Challenge 4<br/>Evidence, exceptions,<br/>decisions]
    C1[Challenge 1<br/>Design and Release gates<br/>in every pipeline] -.frames.-> C3
    C4 --> C6[Challenge 6<br/>Transition paths reuse<br/>rules and checks]
    C2 --> C6
    C4 -. history .-> C5
```

**Shared data model**

| Entity | Key | Created in | Used in |
|---|---|---|---|
| Rule | `rule_id` + `version` | Challenge 2 | 3, 4, 6 |
| Rule bundle | `governance-rules@x.y.z` | Challenge 2 | 1, 3, 4 |
| Solution manifest | `solution.id` + commit | Challenge 1 (drafted by 5) | 3, 6 |
| Check run and results | `check_run_id` | Challenge 3 | 4 |
| Evidence record | `evidence_id` | Challenge 4 | Audit, metrics, 5 |
| Exception and decision | `exception_id`, `decision_id` | Challenge 4 | 3 (next run) |

**Operating model**

| Role | Responsibility |
|---|---|
| Global architecture and control functions | Own standards and rules; approve rule changes and exceptions |
| India architecture team | Engineer and run the platform (rules repository, pipeline step, evidence repository, AI assistant); onboard teams; propose rule changes |
| Architecture Review Board (global and India members) | Decide high-risk solutions, escalations, and repeated exceptions |
| Delivery teams | Keep manifests accurate; fix or request exceptions |
| Second line and internal audit | Assurance sampling; accept the evidence format |

**Cross-cutting considerations**

- **Interfaces**: JSON and YAML with published schemas; the check runs as a container in any pipeline; enterprise sources read through APIs (mocked).
- **Security**: centrally owned pipeline step; signed, hash-chained, append-only evidence; least-privilege service identities.
- **Data**: governance metadata only, no client data; AI runs in an enterprise-approved environment.
- **AI**: assists inputs and reviews, never decides; evaluated, monitored, and switchable off.

### Inputs

Standards and decisions from global architecture and control functions; solution design documents and manifests from delivery teams; enterprise sources (inventory, vendor register, scans); current and target architecture data for migrations. All examples in this case study are synthetic.

### Outputs

Versioned rule bundles; tollgate decisions with four outcomes; linked evidence, exception, and decision records; AI-drafted manifests with citations; rule-checked migration plans. One example solution, SOL-0042, and four rules (SEC-001, DATA-002, TPR-003, RES-004) run through all challenges.

### Assumptions and Limitations

**Assumptions**: teams deliver through pipelines; control functions will own rules; enterprise data is reachable; a risk-tiering scheme exists.

**Limitations**: automation covers checkable facts only; design quality stays with experts; runtime drift is out of scope. AI assistants were used to draft this design; their use and validation are recorded in the AI prompt log, and significant choices are recorded as decision records in `docs/adr/`.

**What is built and what is designed only.** The proof of concept implements Challenge 5 end to end and hands its output to a working slice of Challenges 2 to 4 at the Design gate. Everything else is designed, not built.

| Capability | Status | Where to look |
|---|---|---|
| AI drafts the manifest with citations; guardrails; field-by-field human review; offline evaluation (Challenge 5) | Built | `challenges/05-ai-architecture-intelligence/poc/` |
| Four rules as versioned YAML with owner, scope, outcome conditions, exception policy, and escalation (Challenge 2) | Built, four rules | `poc/examples/rules/` |
| Deterministic Design gate with pass, fail, exception, and insufficient-information, and a gate decision, for a solution in the service catalogue; exceptions re-checked against each rule's policy (Challenge 3) | Built, Design gate only | `TollgateEvaluator`; `poc/README.md` |
| Evidence record with input hash, rule versions and bundle digest, exceptions considered, results, escalations, and manifest lineage (Challenge 4) | Built, unsigned and in memory | `poc/examples/outputs/portfolio-risk-service.design-gate-evidence.json` |
| Rules repository with schema checks and owner approval in CI; Release gate; signed, append-only evidence store; exception workflow; risk-tier routing to the ARB | Designed only | Challenges 1 to 4 |
| MCP server for AI assistants (six read-and-advise tools) and five agent skills for delivery teams | Built, bound to localhost and unauthenticated | `developer-kit/`; `poc/README.md` |
| Exception-review assistant (second AI use case); transition-path method (Challenge 6) | Designed only | Challenges 5 and 6 |

## Trade-offs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: modular pipeline (rules, checks, evidence) with in-pipeline checks, central evidence, risk-tiered ARB | Incremental, explainable, vendor-neutral; fast value | Integrity of in-pipeline checks must be engineered | Chosen |
| **More advanced**: continuous compliance platform with an enterprise architecture knowledge graph, central policy service, and runtime monitoring | Real-time, estate-wide posture | High cost; needs mature data and organisation | Target direction once the foundations prove value |
| **Status quo plus tooling**: ARB process with a portal and checklists | Low change | Not engineering-led; weak evidence | Rejected |

Decision records: [0001 rule format](../../docs/adr/0001-represent-governance-rules-as-yaml-with-a-small-operator-set.md), [0002 checks in the pipeline](../../docs/adr/0002-run-tollgate-checks-inside-each-delivery-pipeline.md), [0003 four outcomes](../../docs/adr/0003-treat-missing-information-as-a-blocking-outcome.md), [0004 proof of concept scope](../../docs/adr/0004-implement-challenge-5-with-a-design-gate-slice.md), [0005 model behind a port](../../docs/adr/0005-put-the-drafting-model-behind-a-port-with-recorded-and-live-adapters.md), [0007 catalogue solution IDs and exception re-checks](../../docs/adr/0007-bind-gate-runs-to-catalogue-solutions-and-re-check-exceptions.md).

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Control functions do not take ownership of rules | Adoption | Medium | High | Start with willing owners; India team does the engineering for them | Global Head of Architecture |
| R2 | Teams see governance as friction and bypass it | Adoption | Medium | High | Paved road; fast feedback; deployment requires evidence | Platform Architecture Lead |
| R3 | Automated passes create false confidence | Control | Medium | High | High-risk ARB review; assurance sampling | Architecture assurance |
| R4 | Poor enterprise data quality | Data | High | Medium | Insufficient-information outcome makes gaps visible and owned | Source system owners |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | Owner (role) |
|---|---|---|---|
| Gate decision time for low and medium risk | Speed | Minutes, not weeks | Platform Architecture Lead |
| Production deployments with valid evidence | Control | 100% | Release management |
| ARB time on exceptions and high-risk items | Control | Above 80% | ARB chair |
| Teams on the paved road | Adoption | All in-scope teams within 12 months | Platform Architecture Lead |

## Path to Implementation

### Phased Roadmap

| Phase | Timeframe | Scope | Milestone |
|---|---|---|---|
| 1. Prove | 0-3 months | Rules, check, and evidence for a few rules and two pilot teams, advisory mode; AI evaluation offline (the proof of concept is the starting point) | Audit walkthrough of pilot evidence |
| 2. Enforce | 3-6 months | Blocking at Release; exception workflow; AI pilot; more rules and teams | No deployment without evidence for onboarded teams |
| 3. Default | 6-12 months | Paved road for all in-scope teams; assurance sampling; transition-path method on one domain | Metrics reviewed in governance forums |

### Team, Effort and Budget

The platform is engineered and run from Pune; the standards and the decisions stay with their owners in Frankfurt. Figures are indicative planning estimates, to be replaced with internal rates and confirmed in the Prove phase.

**Who does what** (full-time equivalent per phase)

| Role | Location | Responsibility | Prove | Enforce | Default |
|---|---|---|---|---|---|
| Platform Architecture Lead | Pune | Accountable for delivery, the India team, and the phase-gate evidence | 0.3 | 0.3 | 0.3 |
| Lead architect and platform product owner | Pune | Rule and manifest schemas, backlog, pilot-team relationships | 1 | 1 | 1 |
| Platform engineers | Pune | Rule evaluator, pipeline step, evidence store, templates | 2 | 3 | 3 |
| AI engineer | Pune | Manifest assistant, evaluation set, monitoring | 1 | 1 | 1 |
| Integration engineer | Pune | Vendor register, configuration database, and scan adapters | 0 | 1 | 1 |
| Solution architects | Pune | Onboarding teams, paved road, first-line manifest review | 0.5 | 1 | 2 |
| Site reliability engineer | Pune | Availability of the gate, alerting, on-call rota | 0 | 0.5 | 1 |
| Global standards architect | Frankfurt | Rule catalogue, alignment with global standards and ADRs | 0.5 | 0.5 | 0.5 |
| Rule owners, four control functions (10% each) | Frankfurt | Approve their rules and exceptions; security, data, third-party risk, resilience | 0.4 | 0.4 | 0.4 |
| ARB chair and Global Head of Architecture (sponsor) | Frankfurt | Escalations, high-risk decisions, phase-gate decisions | 0.15 | 0.2 | 0.2 |
| Internal audit liaison and compliance | Frankfurt | Evidence format sign-off; EU AI Act classification | 0.2 | 0.1 | 0.1 |
| **Total** | | | **6.05** | **9.0** | **10.5** |

Pilot and onboarded delivery teams spend about half a day per team per month on manifests and reviews, inside their own budgets.

**Effort and budget by phase** (EUR thousand; assumed fully loaded rates of 6.5 per person-month in Pune and 15 in Frankfurt)

| Phase | Months | Person-months, Pune / Frankfurt | People cost | Run cost (model use, CI, environments) | Enablement and travel | Contingency 15% | Total |
|---|---|---|---|---|---|---|---|
| 1. Prove | 0-3 | 14.4 / 3.75 | 150 | 15 | 10 | 26 | **about 200** |
| 2. Enforce | 3-6 | 23.4 / 3.6 | 206 | 18 | 15 | 36 | **about 275** |
| 3. Default | 6-12 | 55.8 / 7.2 | 471 | 48 | 20 | 81 | **about 620** |
| **Twelve months** | | **93.6 / 14.55 (about 108)** | **827** | **81** | **45** | **143** | **about 1,100** |

About 85% of the effort sits in Pune, at under half the cost of the same team in Frankfurt, while the 15% in Frankfurt is the decision-making time that must stay with the standard and control owners. Each phase is funded only after its exit criterion is met, so the committed spend at any time is one phase, at most about EUR 0.6 million.

### Working Across Time Zones

Pune (UTC+5:30) is 4.5 hours ahead of Frankfurt in winter and 3.5 hours in summer, which gives a shared window of about four hours: 13:00 to 17:00 in Pune is 08:30 to 12:30 in Frankfurt in winter (09:30 to 13:30 in summer). Delivery teams in the Americas have no overlap with Pune, so the operating model is asynchronous by default and uses the window only for decisions that need a conversation.

| Cadence | When (Pune / Frankfurt, winter) | Who | Purpose |
|---|---|---|---|
| Daily platform stand-up | 13:00 / 08:30, 15 minutes | Pune team; standards architect optional | Blockers that need Frankfurt |
| Rule review | Asynchronous in the pull request; answer within 2 working days | Rule owners, lead architect | Approve rule changes |
| Architecture Review Board | Thursday 15:00 / 10:30, 60 minutes | ARB, Pune and Frankfurt members | Escalations, high-risk solutions, exceptions |
| Steering | Monthly, 15:30 / 11:00 | Platform Architecture Lead, Global Head of Architecture | Metrics, risks, funding |
| Phase-gate review | Months 3, 6, and 12, in person | Steering group, audit liaison | Go or no-go for the next phase |

- **Decisions live in writing.** Rule changes, exceptions, and design choices are made in pull requests and decision records, so nobody waits for a meeting in another time zone.
- **Response times count in the approver's working days**, and every rule domain has a named deputy approver to cover holidays in either country.
- **Support follows the working day.** Pune covers the gate from 08:30 to 17:30 IST, which includes the Frankfurt morning. The Frankfurt afternoon and the Americas are covered by an on-call rota from the Enforce phase, and by the fail-safe design: if the gate is unavailable, it blocks or routes to a person rather than passing.

### Paved Road

One pipeline template, one manifest template with an AI-assisted draft, a readable rule catalogue, self-service exceptions, and automatic evidence. Doing it right is the default and the easiest path.

### Developer Tooling

**Decision: bring governance into the developer's AI assistant, read-only.** One governance MCP server per environment, run by the Pune platform team, gives any MCP-capable assistant the rules, an advisory pre-check, the manifest assistant, and gate evidence. A set of agent skills, versioned in the [developer kit](../../developer-kit/README.md), teaches the assistant the procedures: prepare a manifest, pre-check the gate, propose a rule, request an exception, plan a transition. The proof of concept runs the server and all five skills; a [worked example](../../examples/developer-tooling.md) shows them in use.

```mermaid
flowchart LR
  dev["Developer or architect<br/>in the IDE"] --> asst["AI assistant<br/>with governance skills"]
  asst -- MCP --> mcp["Governance MCP server<br/>(read and advise only)"]
  mcp --> rules["Released rule bundle"]
  mcp --> eval["Gate evaluator<br/>(same code as the gate)"]
  mcp --> regs["Vendor and exception registers"]
  mcp --> ev["Evidence records"]
  pipe["Delivery pipeline<br/>Design and Release gates"] --> eval
  pipe --> ev
```

| Challenge | What developers get in their assistant | Built now |
|---|---|---|
| 1. Workflow | Manifest preparation; last gate result; status and blockers | Skill, `get_evidence` (status tool designed) |
| 2. Governance as code | Rules explained on demand; draft rules with tests for the owner | `list_rules`, `explain_rule`, skill |
| 3. Tollgate checks | Advisory pre-check with the gate's own engine | `precheck_manifest`, skill |
| 4. Evidence and review | Evidence on demand; complete exception requests | `get_evidence`, skill |
| 5. AI | The manifest assistant inside the IDE | `draft_manifest`, `list_manifest_fields`, skill |
| 6. Transitions | Every intermediate state pre-checked | Skill with `precheck_manifest` |

- **Same answer everywhere.** The pre-check, the pipeline gate, and every assistant use one evaluator and one released rule bundle, so a developer is never told one thing by the assistant and another by the gate.
- **Decisions stay with people.** No tool confirms a manifest, runs the binding gate, approves an exception, or activates a rule.
- **Vendor-neutral.** MCP and the Agent Skills format are open standards; the same server and skills work with any assistant that supports them.
- **Run like a product.** The platform team owns the server and skills inside the Enforce-phase plan, with no extra headcount; skill changes go through pull-request review like rules; adoption is measured by pre-checks per gate run and by fewer gate failures that a pre-check would have caught.

## What If Something Fails

The design is fail-safe at every stage: unavailable rules, sources, or evidence storage block the gate or route to a person; insufficient information never passes; AI can be switched off without affecting governance; emergency changes use an explicit break-glass route with retrospective assessment. Details are in each challenge.

## Conclusion

Together, the six designs turn architecture governance into an engineered product: owned rules, automated checks, traceable evidence, AI-assisted inputs, and compliant transitions, with humans deciding where judgement is needed. The India architecture team builds and runs it; global architecture and control functions own what it enforces. The next step is the decision asked for in the Executive Summary: approve the three-month Prove phase with two pilot teams and named rule owners.
