# Challenge 1: End-to-End Workflow

## Executive Summary

Today a standard, the review that applies it, and the audit trail that proves it are separate activities joined only by people and meetings, so nobody can quickly show which standards a release was checked against. We propose one route from standard to production: each solution declares its facts once, a centrally owned step inside its own delivery pipeline checks them at the Design and Release tollgates, and the result is recorded before anything deploys. The rule format, the check logic, and the evidence record are designed in Challenges 2, 3, and 4. Low- and medium-risk changes that pass go ahead without a meeting, with a target of at least 80% less time to a decision, and the Architecture Review Board spends its agenda on exceptions, escalations, and high-risk solutions. The main risk, teams bypassing or altering the step, is contained because teams cannot edit the step and no deployment goes ahead without a valid evidence record.

**Ask.** Sponsor a three-month pilot with two volunteer teams and five to eight rules, with both gates in advisory mode. Endorse now the principle that will apply from month three: no deployment without a valid evidence record for onboarded teams.

## Challenge

> End-to-end workflow: Design an end-to-end workflow from coded architecture and governance requirements through automated assessment at a delivery tollgate to evidence generation. Explain how the stages connect.

For a regulated asset manager, every production change must be traceable to the controls it satisfies. Supervisors and auditors expect that evidence to be complete and reproducible, not reconstructed after the fact.

The design must show:

- how requirements become coded rules;
- where and how the automated assessment runs at a tollgate;
- how evidence is generated and stored;
- how the stages connect, including the identifiers that link them;
- where people decide, and how outcomes other than pass are escalated.

## Solution Summary

- **Codify**: architecture standards and control requirements are maintained as versioned rules in a central rules repository and released as a numbered rule bundle (Challenge 2).
- **Declare**: each solution keeps a small machine-readable manifest in its own repository, enriched at assessment time with facts from enterprise systems of record (configuration database, vendor register, security scans; all mocked here).
- **Assess**: a centrally owned governance step runs **inside each delivery pipeline** at the **Design** and **Release** tollgates, evaluates the manifest against the pinned rule bundle, and returns pass, fail, exception, or insufficient-information per rule (Challenge 3).
- **Evidence**: every assessment writes a signed evidence record, in a fixed format, to the **central architecture governance repository** (Challenge 4). No evidence record, no release.
- **Decide**: risk-tiered. Low and medium risk solutions that pass proceed automatically; the Architecture Review Board reviews exceptions, contested failures, insufficient-information escalations, and all high-risk solutions.

## Solution Design

### Approach

```mermaid
flowchart LR
    subgraph Central["Central (architecture governance)"]
        R[Rules repository<br/>versioned rule bundle]
        E[(Architecture governance<br/>repository: evidence)]
        ARB[Architecture Review Board<br/>and control owners]
    end
    subgraph Team["Delivery team pipeline"]
        M[Solution manifest<br/>in team repository]
        G{Governance step<br/>at Design or Release gate}
    end
    S[Enterprise sources<br/>CMDB, vendor register, scans]

    R -- pinned bundle version --> G
    M --> G
    S -- enrichment --> G
    G -- signed evidence record --> E
    G -- pass --> P[Proceed]
    G -- fail / insufficient-information --> B[Blocked, routed to owner]
    G -- exception or high-risk tier --> ARB
    ARB -- decision and approval --> E
```

The workflow has six stages. Each stage hands the next a versioned, identifiable artefact, which is how the stages connect.

| Stage | What happens | Owner (role) | Produces |
|---|---|---|---|
| 1. Codify | Standards and control requirements are written as rules, reviewed by their owners, and released as a rule bundle with a semantic version. | Global architecture; control owners for their domains | `governance-rules@1.4.0` |
| 2. Declare | The team maintains `solution.yaml` next to its code, changed through normal pull requests. | Delivery team | Manifest at a commit ID |
| 3. Enrich | The governance step adds facts the team cannot self-declare reliably: vendor assessment status, configuration records, scan results. | Governance step (automated) | Enriched input, hashed |
| 4. Assess | Each rule in the bundle is evaluated against the enriched input; results are combined into a gate decision. | Governance step (automated) | Per-rule outcomes and gate decision |
| 5. Evidence | A signed evidence record is written to the central repository; the pipeline continues only after the write succeeds. | Governance step (automated) | Evidence record ID |
| 6. Decide and escalate | Anything other than a clean pass for a non-high-risk solution goes to the named owner or the ARB; their decision is recorded against the same evidence ID. | Rule owners, ARB | Approval or rejection record |

**The two tollgates check different things.** The Design gate runs before build and checks architectural choices: hosting model, data classification, third-party dependencies, resilience tier. The Release gate runs before production and checks that what was declared is implemented and still true: encryption configured, vendor assessment current, monitoring in place, any exception still valid.

**Gate decision logic** (detailed in Challenge 3). Outcomes are combined by severity: any fail or insufficient-information blocks the gate and routes to the responsible owner; a valid, unexpired, approved exception allows the gate to pass and is recorded as such; a high-risk tier requires ARB sign-off even when every rule passes.

**Integrity of an in-pipeline check.** Because the assessment runs in team pipelines, the design protects it in three ways:

1. The governance step is a centrally owned, versioned pipeline template; teams include it but cannot edit it.
2. The rule bundle version is set centrally per gate, not by the team.
3. Each evidence record is signed with the pipeline's service identity, and the production deployment process checks for a valid evidence record before it deploys. A periodic reconciliation compares production deployments with evidence records to detect bypass.

**Interfaces.** The governance step reads the rule bundle and writes evidence over the central repository's API using a service identity with append-only permission; enterprise sources are read-only. Everything is exchanged as JSON or YAML validated against published schemas, so any pipeline technology can run the step as a container.

**Security and data.** Manifests and evidence hold metadata about solutions, not business or client data. Evidence records are append-only and tamper-evident (signature plus content hash). Access to the evidence repository is read-only for teams and auditors, write-only through the pipeline identity.

### Inputs

| Input | Source | Owner (role) |
|---|---|---|
| Rule bundle at a pinned version | Central rules repository (Challenge 2) | Global architecture, control owners |
| Solution manifest `solution.yaml` | Team repository, at the commit being built | Delivery team |
| Enterprise facts | Configuration database, vendor register, security scan results (mocked) | Respective system owners |
| Approved exceptions | Central architecture governance repository (Challenge 4) | ARB, rule owners |

#### Worked example, step 1: the solution manifest

`solution.yaml` is a short file the delivery team keeps in its own code repository, next to the application code. It describes the solution in the terms governance cares about: where it runs, what data it holds, what it depends on, and how resilient it must be. The team fills it in at the start of the project and keeps it current through normal pull requests; the governance step reads it at each gate. It contains no application or client data.

```yaml
# solution.yaml (synthetic example, kept in the team's repository)
solution:
  id: SOL-0042                  # unique solution ID from the application inventory
  risk_tier: medium             # low | medium | high, from the risk-tiering scheme
hosting:
  model: public-cloud           # on-premises | private-cloud | public-cloud
  region: eu-central            # where the solution and its data are hosted
data:
  classification: confidential  # public | internal | confidential | strictly-confidential
  personal_data: false          # does it process personal data (GDPR)?
security:
  encryption_at_rest: true      # declared at Design gate, verified by scan at Release gate
dependencies:
  third_parties: [VND-017]      # IDs of external vendors or services, from the vendor register
resilience:
  criticality: important        # standard | important | critical business service
  rto_hours: 4                  # recovery time objective the solution is designed for
```

#### Worked example, step 2: the rules applied

The rule bundle `governance-rules@1.4.0` contains, among others, these four rules. Each rule states when it applies, what it checks, and which outcome results. The machine-readable form of a rule is defined in Challenge 2; here they are shown in plain language.

| Rule | Owner (role) | Applies when | Pass if | Fail if | Insufficient-information if |
|---|---|---|---|---|---|
| **SEC-001** Encryption at rest | Chief Information Security Officer | `data.classification` is confidential or strictly-confidential | `security.encryption_at_rest` is true | it is false | it is missing |
| **DATA-002** Data residency | Chief Data Officer | `hosting.model` is public-cloud and data is confidential or above | `hosting.region` is in the approved list (EU regions) | the region is outside the approved list | the region is missing |
| **TPR-003** Third-party assessment | Head of Third-Party Risk | `dependencies.third_parties` is not empty | every listed vendor has a completed, unexpired risk assessment in the vendor register | any vendor's assessment is rejected or expired | any vendor is not in the register, or its assessment is not yet completed |
| **RES-004** Recovery time | Head of Operational Resilience | always | `resilience.rto_hours` is within the maximum for the declared criticality (important: 2 hours or less) | it exceeds the maximum | criticality or RTO is missing |

Any rule that would fail returns **exception** instead when an approved, unexpired exception exists for this solution and rule.

#### Worked example, step 3: enrichment

The governance step looks up facts the team should not self-declare. In this example the mock vendor register returns `VND-017: assessment_status = in-progress`, and the exception register returns `EXC-0007` for SOL-0042 and RES-004, approved by the Head of Operational Resilience, expiring 2027-03-31 (the team is moving to an active-active setup by then).

### Outputs

| Output | Consumer |
|---|---|
| Gate decision (proceed, blocked, needs ARB review) | Delivery pipeline |
| Per-rule outcomes with reasons | Delivery team, rule owners |
| Signed evidence record | Auditors, control functions, metrics (Challenge 4) |
| Escalation item routed to the right owner | Rule owner or ARB |

#### Worked example, step 4: evaluation

| Rule | Facts used | Outcome | Why |
|---|---|---|---|
| SEC-001 | classification = confidential; encryption_at_rest = true | **pass** | Rule applies and the requirement is met |
| DATA-002 | public-cloud; confidential; region = eu-central | **pass** | eu-central is an approved region |
| TPR-003 | VND-017 assessment = in-progress (vendor register) | **insufficient-information** | The vendor's risk is not yet known, so the rule cannot conclude pass or fail |
| RES-004 | criticality = important; rto_hours = 4; exception EXC-0007 valid | **exception** | 4 hours exceeds the 2-hour maximum, but an approved exception covers it until 2027-03-31 |

**Gate decision: blocked.** The insufficient-information result on TPR-003 stops the Design gate and routes an escalation to the third-party risk owner, due in five working days. The exception on RES-004 does not block, but it is recorded so its expiry can be tracked. Once the vendor assessment completes, the team re-runs the pipeline: if VND-017 is approved, the gate passes; if it is rejected, TPR-003 becomes a fail.

#### Worked example, step 5: the evidence record

The evidence record written to the central repository (synthetic; format defined in Challenge 4):

```json
{
  "evidence_id": "EVD-2026-000123",
  "solution_id": "SOL-0042",
  "gate": "design",
  "rule_bundle": "governance-rules@1.4.0",
  "inputs_sha256": "9f2c41d0...",
  "results": [
    { "rule_id": "SEC-001", "rule_version": "1.2.0", "outcome": "pass" },
    { "rule_id": "DATA-002", "rule_version": "1.0.0", "outcome": "pass" },
    { "rule_id": "TPR-003", "rule_version": "2.1.0", "outcome": "insufficient-information",
      "reason": "Vendor VND-017 risk assessment is in progress in the vendor register" },
    { "rule_id": "RES-004", "rule_version": "1.1.0", "outcome": "exception",
      "exception_id": "EXC-0007", "exception_expires": "2027-03-31" }
  ],
  "gate_decision": "blocked",
  "escalation": { "route": "third-party-risk-owner", "due_in_days": 5 },
  "signed_by": "pipeline-identity/team-ci"
}
```

The identifiers carry the connection end to end: rule ID and version (Challenge 2), per-rule outcome (Challenge 3), evidence and exception IDs (Challenge 4).

At the **Release gate**, the same rules run again with stronger evidence: for example, SEC-001 then checks the infrastructure scan result for encryption instead of the team's declaration, and RES-004 re-checks that EXC-0007 has not expired.

### Assumptions and Limitations

**Assumptions**

- Delivery teams build and deploy through CI/CD pipelines that can run a shared, centrally versioned step.
- Enterprise systems of record (configuration database, vendor register, scanners) expose their data through APIs. Here they are mocked.
- A solution risk-tiering scheme exists or can be agreed with risk management.
- Each rule has a named owning role in global architecture or a control function.

**Limitations**

- At the Design gate, the manifest is self-declared; enrichment and the Release gate reduce, but do not remove, the risk of inaccurate declarations.
- Automation checks declared and observable facts. It cannot judge design quality, fitness for purpose, or novel patterns; those remain with architects and the ARB.
- Configuration drift after release is out of scope here; continuous compliance in production is a later step.
- A Git-based evidence repository suits the pilot scale; at enterprise volume, evidence moves to a dedicated append-only store with the same record format.

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: checks inside each pipeline at Design and Release gates, central rules and central evidence repository | Fast feedback where engineers work; no runtime dependency on a central service; one place for evidence and rule versions | Check runs in team-controlled infrastructure, so integrity must be engineered (central template, signing, deployment check, reconciliation) | Chosen: engineering-led and fast, with evidence still centralised |
| **More advanced**: central policy decision service with continuous compliance, an architecture knowledge graph, and event-driven assessment of every change in design, build, and runtime | Real-time posture across the estate; covers drift after release; strongest integrity because evaluation is fully centralised | High build and run cost; needs mature, reliable enterprise data; central service becomes a critical dependency of every pipeline | Not now: revisit once rule coverage and source data quality are proven, and when runtime drift becomes the dominant risk |
| **Simpler**: governance portal with checklists and ARB sign-off at each gate | Familiar; low technology effort | Manual, slow, inconsistent; evidence is documents, not data; not engineering-led | Rejected: does not meet the brief's goal |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Number of tollgates | Design and Release | Continuous only; four lifecycle gates | Two gates catch problems early and confirm them before go-live without adding process for agile teams |
| Where assessment runs | Inside each pipeline, centrally owned step | Central engine called by pipelines | Keeps feedback in the engineer's workflow and avoids a central runtime dependency; integrity is handled by template ownership, signing, and reconciliation |
| Where evidence lives | Central architecture governance repository, fixed format | Evidence kept in each pipeline's logs | Auditors and control functions need one complete, queryable record |
| Solution data | Team manifest enriched from enterprise sources | Manifest only; enterprise sources only | Team-owned and versioned, but cross-checked against systems of record; enterprise data alone is incomplete for new solutions |
| ARB role | Risk-tiered, by exception | ARB reviews everything; ARB replaced | Moves scarce expert time to decisions that need judgement while keeping a human gate for high risk |

Evaluation criteria applied: control strength and auditability, explainability, time to value, operating cost, scalability across teams, vendor neutrality, and fit with the India and global operating model.

Decision record: [ADR 0002, run tollgate checks inside each delivery pipeline](../../docs/adr/0002-run-tollgate-checks-inside-each-delivery-pipeline.md).

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Teams bypass or alter the in-pipeline governance step | Control | Medium | High | Prevent: centrally owned template teams cannot edit. Detect: deployment requires a valid signed evidence record; periodic reconciliation of deployments against evidence | Head of Architecture India (platform); release management |
| R2 | Manifest misdeclares a solution (for example, wrong data classification) | Data quality | Medium | High | Detect: enrichment cross-checks against systems of record; Release gate re-checks implemented facts; sample audits by the architecture team | Delivery team lead; architecture assurance |
| R3 | Automated passes create false confidence in design quality | Control | Medium | Medium | Prevent: rules scoped to objective, checkable facts; high-risk tier always reviewed by the ARB; rules reviewed against incidents | Global architecture |
| R4 | The ARB becomes a bottleneck for escalations | Delivery | Medium | Medium | Correct: response-time targets, delegated approvers per domain, weekly triage; metrics on queue age | ARB chair |
| R5 | Pipelines use outdated rule bundles | Control | Low | High | Prevent: bundle version set centrally per gate; minimum version enforced at evidence write | Rules repository owner |
| R6 | Diverse pipeline technologies slow adoption | Adoption | High | Medium | Prevent: the step ships as a container with templates for the main CI platforms; India platform team supports onboarding | Head of Architecture India |
| R7 | Evidence does not meet audit expectations | Regulatory | Low | High | Prevent: record format agreed with internal audit and control functions before scale-up (Challenge 4) | Global architecture; internal audit liaison |

## Success Metrics

Targets are illustrative, since no real baseline exists.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| Median time from gate request to decision for low and medium risk solutions | Speed (lagging) | Down by at least 80% versus manual review | Timestamps in evidence records | Head of Architecture India |
| Production deployments with a valid evidence record | Control (lagging) | 100%; any gap investigated | Reconciliation of deployments against evidence repository | Release management |
| Share of ARB agenda spent on exceptions, escalations, and high-risk items | Control (leading) | Above 80% | ARB agenda tagged by evidence ID | ARB chair |
| Insufficient-information outcomes resolved within the agreed time | Control (leading) | Above 90% | Escalation records against due dates | Rule owners |
| Delivery teams running the governance step at both gates | Adoption (leading) | Pilot teams by month 3, all in-scope teams by month 12 | Pipeline inventory against evidence records | Head of Architecture India |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Pilot | 0-3 months | Five to eight rules; two volunteer teams; both gates in advisory mode (results recorded, nothing blocked) | Evidence records produced for every pilot release; rule false-fail rate understood | Head of Architecture India, with global architecture | Rule format (Challenge 2); evidence format (Challenge 4) |
| 2. Enforce | 3-6 months | Fail blocks at the Release gate; exception process live; ten or more teams; enrichment from vendor register and configuration database | No deployment without evidence for onboarded teams; exception decisions recorded | Head of Architecture India; ARB chair | Check logic (Challenge 3); data access to enterprise sources |
| 3. Default | 6-12 months | Paved road is the default for all in-scope teams; reconciliation running; metrics reviewed in governance forums | Adoption and control targets met; audit walkthrough passed | Global Head of Architecture; control functions | Organisation-wide pipeline templates |

**Operating model.** Global architecture and the control functions (security, data, third-party risk, operational resilience) own the standards and approve rule changes. The India architecture team engineers and runs the shared governance step, the rules and evidence repositories, and onboarding, and contributes rule changes through the same review process. The ARB, with members from both, decides escalations.

### Paved Road

- **What teams get**: a pipeline template with the governance step already wired to both gates; a `solution.yaml` template with schema validation in the editor and on pull request; clear messages on each outcome with the rule rationale and owner; a self-service exception request linked to the failing rule.
- **What teams do**: keep `solution.yaml` accurate and fix or request exceptions for any non-pass outcome.
- **Leaving the paved road**: a team that cannot use the shared step goes to the ARB for a one-off assessment and records equivalent evidence manually; this is tracked as an exception with an expiry.
- **Ownership**: the India architecture platform team versions and maintains the template; changes follow the same review and release process as the rules.

### Developer Tooling

Developers see where their solution stands in the workflow from their AI assistant, through the governance MCP server, instead of asking the architecture team. The gate itself runs only in the pipeline.

| Developer job | AI tool | Status |
|---|---|---|
| Write the manifest at the start of the workflow | Skill [`prepare-solution-manifest`](../../developer-kit/skills/prepare-solution-manifest/SKILL.md) with MCP tools `list_manifest_fields` and `draft_manifest` | Built |
| See the last gate result and why | MCP tool `get_evidence` | Built |
| See open escalations and what blocks the next gate | MCP tool `get_gate_status` (latest evidence per solution and gate, open escalations with owner and due date) | Designed |
| Get the result where code is reviewed | Pipeline step posts a pull-request comment with the outcome per rule and a link to the evidence record | Designed |

**Guardrail.** Assistants read the workflow state; they cannot move a solution through a gate. Setup and a worked example: [developer kit](../../developer-kit/README.md).

## What If Something Fails

Principle: **automation failure never results in a silent pass.** When the governance step cannot decide, the gate is blocked or routed to a person.

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| Rules repository unavailable, bundle cannot be fetched | Step error, alert to platform team | Gate blocked (fail-safe); Design gate may proceed in advisory mode only | Restore service; re-run step; cached signed bundles reduce exposure | Platform team (India) |
| Enterprise source unavailable during enrichment | Enrichment timeout recorded per rule | Affected rules return insufficient-information; others still evaluated | Re-run when source returns | Platform team; source system owner |
| Evidence write fails | Write not acknowledged | Release blocked until evidence is stored: no evidence, no release | Retry with backoff; incident if prolonged | Platform team |
| False fail (valid design blocked) | Team contests through the exception request | Rule owner can grant a time-boxed exception the same day | Rule corrected and re-released with a new version | Rule owner |
| False pass discovered later | Incident, audit sample, or rule review | Affected solutions found by querying evidence by rule ID and version | Rule fixed; affected solutions re-assessed from stored inputs; owners notified | Rule owner; global architecture |
| Emergency production fix cannot wait for the gate | Break-glass request | Fail-open with compensating control: deploy with incident-manager approval, evidence recorded as break-glass | Full assessment within an agreed window, for example two working days | Incident manager; ARB |
| Team bypasses the gate | Reconciliation finds a deployment without evidence | Escalation to the team's management and the ARB | Retrospective assessment; access controls tightened | Release management |

## Conclusion

This workflow makes governance part of delivery: rules are code, assessment runs in the pipeline at two tollgates, and every decision leaves a signed evidence record in one central repository. It is the frame for the next three challenges, which define the rules (Challenge 2), the check logic (Challenge 3), and the evidence and review model (Challenge 4). The first leadership decision is to agree the risk-tiering scheme and the pilot teams so that phase 1 can start.
