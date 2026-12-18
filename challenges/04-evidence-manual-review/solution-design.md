# Challenge 4: Evidence and Manual Review

## Executive Summary

Governance evidence today is scattered across slides, emails, and meeting minutes, so proving why a change was approved takes days and is often incomplete. We propose that every tollgate run, exception, and human decision produces a small, signed, linked record in one central architecture governance repository, so any decision can be traced to its inputs, rule versions, results, and approvers in minutes. Automation handles the checkable facts; this design is equally explicit about where it stops, and names the manual reviews, expertise, and evidence required there. The main risk, evidence that looks complete but cannot be trusted, is contained by append-only storage, signatures, hash chaining, and independent sampling.

**Ask.** Nominate an internal audit liaison to agree the evidence record format during the first three months, so the pilot records pass an audit walkthrough. Confirm the manual-review points this design names as human decisions that automation will not take over.

## Challenge

> Evidence and manual review: Describe how to generate traceable evidence of inputs, rule versions, results, decisions, exceptions, and approvals. Identify where automation is insufficient and specify the manual checks, evidence, or expertise required.

For a regulated firm, a control that cannot be evidenced is treated as a control that did not operate.

The design must show:

- traceable evidence of inputs, rule versions, results, decisions, exceptions, and approvals;
- where automation is insufficient;
- the manual checks, evidence, and expertise required there.

## Solution Summary

- **Four record types**, all JSON with published schemas: assessment (automated gate run), exception, decision (human approval or rejection), and assurance (sample review). They link by ID.
- **Central architecture governance repository**: append-only, written only by pipeline and workflow identities; records are signed and hash-chained per solution, so any change or deletion is detectable.
- **Reproducible**: each assessment stores the input hash and the input snapshot, the rule bundle version and a digest of the released rule files, every exception the gate considered as it stood in the register, and the per-rule results, so it can be re-run and compared. A rule edited without a version change shows up as a different digest.
- **Manual review is designed, not left over**: a defined list of review types, each with a trigger, a reviewer role, a checklist, and the record it produces.
- **Exception process**: request, owner review, time-boxed approval with conditions, expiry tracking, re-assessment.

## Solution Design

### Approach

```mermaid
flowchart LR
    A[Assessment record<br/>EVD-...] -->|fail or exception needed| X[Exception record<br/>EXC-...]
    X --> D1[Decision record<br/>approval by rule owner]
    A -->|high-risk or escalation| D2[Decision record<br/>ARB outcome]
    A -->|random sample| S[Assurance record<br/>second-line review]
    D1 --> A2[Next assessment<br/>references EXC-...]
```

**What is recorded, and where it comes from**

| Evidence element | Record | Source |
|---|---|---|
| Inputs | Assessment: input snapshot and SHA-256 hash, manifest commit, enrichment sources with timestamps | Pipeline step |
| Rule versions | Assessment: bundle version and each rule's version | Pipeline step |
| Results | Assessment: per-rule outcome, facts used, reason | Pipeline step |
| Decisions | Decision: gate or ARB outcome, approver role and identity, rationale, conditions | Review workflow |
| Exceptions | Exception: rule, solution, justification, compensating controls, expiry, approver | Exception workflow |
| Approvals | Decision records linked to an exception or assessment | Review workflow |

**Integrity.** Records are never edited; a correction is a new record that references the old one. Each record includes the hash of the previous record for the same solution, and is signed by the writing identity. Teams and auditors have read access; only service identities can write.

**Exception process.** The team requests an exception from the failing result, stating justification, compensating controls, and a remediation date. The rule owner (or delegate) approves or rejects within five working days, within the rule's maximum duration. Approved exceptions are picked up automatically by the next check; reminders go out 30 days before expiry; on expiry the rule fails again.

**Where automation is insufficient, and what replaces it**

| Area | Why automation falls short | Manual check | Expertise | Evidence produced |
|---|---|---|---|---|
| Design quality and fitness for purpose | Not reducible to facts | ARB or domain architect review for high-risk tier and novel patterns | Senior architect in the domain | Decision record with rationale |
| Exception risk acceptance | Requires a risk judgement | Rule owner assesses justification and compensating controls | Control function (security, data, third-party risk, resilience) | Exception and decision records |
| Insufficient-information resolution | Facts are missing or disputed | Owner of the fact confirms or corrects it | Source system owner or solution architect | Updated source, then new assessment |
| Truth of self-declared facts | Manifest may be wrong | Sample comparison of manifest with actual design and infrastructure | Architecture assurance | Assurance record |
| Correctness of the rules themselves | Rules can be wrong | Annual rule review against standards and incidents | Rule owner, internal audit input | Rule change pull request |
| AI-proposed inputs (Challenge 5) | Model can be wrong | Human confirms each AI-proposed field before the gate | Solution architect | Confirmation recorded in the assessment |

**Assurance sampling.** Each month a second-line function samples passed assessments (for example 5%, weighted to higher tiers) and checks the facts against reality. Findings feed rule and process improvements.

### Inputs

- Check results and input snapshots from the pipeline step (Challenge 3).
- Exception requests and human decisions from the review workflow.
- Rule bundle metadata (Challenge 2).

### Outputs

Example records for the Challenge 1 solution (synthetic):

```json
{
  "record_type": "exception",
  "exception_id": "EXC-0007",
  "solution_id": "SOL-0042",
  "rule_id": "RES-004",
  "rule_version": "1.1.0",
  "raised_from": "EVD-2026-000098",
  "justification": "Active-active setup scheduled; current RTO 4 hours",
  "compensating_controls": ["Tested manual failover runbook", "Daily recovery drill in test"],
  "remediation_due": "2027-03-15",
  "expires": "2027-03-31",
  "status": "approved"
}
```

```json
{
  "record_type": "decision",
  "decision_id": "DEC-2026-0311",
  "refers_to": "EXC-0007",
  "decision": "approved",
  "approver_role": "head-of-operational-resilience",
  "approver_id": "user-4471",
  "conditions": ["Monthly progress update to resilience office"],
  "decided_at": "2026-11-02T10:14:00Z",
  "previous_record_sha256": "c71a09e2...",
  "signature": "sig:workflow-identity:..."
}
```

Traceability query example: "Which production releases relied on RES-004 version 1.1.0 with an exception?" is answered by filtering assessment records by rule ID, version, and outcome.

### Assumptions and Limitations

**Assumptions**

- Internal audit and control functions agree the record format before scale-up.
- Approver identities come from the enterprise identity system.
- Retention follows the firm's record-keeping policy.

**Limitations**

- Evidence proves what was declared, checked, and decided, not that the running system still matches (drift is out of scope).
- A Git-based repository suits pilot volumes; scale needs a dedicated append-only store with the same schema.
- Assurance sampling finds problems after the fact; it does not prevent them.

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: linked JSON records in an append-only repository, signed and hash-chained, with designed manual review types | Simple, queryable, tamper-evident; auditors can read records | We build the review workflow; Git does not scale indefinitely | Chosen: proportionate and explainable |
| **More advanced**: dedicated immutable evidence ledger integrated with the enterprise GRC platform, with control mapping and automated control-testing reports | Enterprise-scale; direct reporting to risk and audit | Large integration effort and cost; depends on GRC data model | Not now: target state once volumes and audit acceptance are proven; the record schema is designed to migrate |
| **Different**: pipeline logs and ticket comments as evidence | No new tooling | Scattered, mutable, hard to query; fails traceability | Rejected |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Record model | Separate linked record types | One large record per solution | Each event is evidenced when it happens; nothing is overwritten |
| Integrity | Signature plus hash chain | Access control only | Detects tampering even by privileged users |
| Input storage | Snapshot plus hash | Hash only | Enables re-running past decisions |
| Manual review | Defined review types with checklists | Ad hoc ARB discussion | Makes human controls as evidenced as automated ones |

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Evidence format not accepted by audit | Regulatory | Low | High | Agree format with internal audit in phase 1 | Global architecture |
| R2 | Exceptions renewed indefinitely | Control | Medium | High | Maximum duration per rule; second renewal needs ARB | ARB chair |
| R3 | Sensitive information entered in free-text fields | Data | Low | Medium | Field guidance; no client data in manifests; scanning for sensitive patterns | Platform team (India) |
| R4 | Manual reviews become rubber stamps | Control | Medium | High | Checklists, rationale required, assurance sampling of decisions | Architecture assurance |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| Time to answer an audit request for a decision trail | Speed (lagging) | Under 1 hour | Audit request log | Global architecture |
| Decisions with complete linked evidence | Control | 100% | Schema and link validation | Platform team (India) |
| Exceptions closed or renewed before expiry | Control (leading) | Above 95% | Exception records | Rule owners |
| Assurance samples with material findings | Quality (lagging) | Falling quarter on quarter | Assurance records | Architecture assurance |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Record | 0-3 months | Assessment records with signing; format agreed with audit | Audit walkthrough of pilot records | Head of Architecture India; internal audit liaison | Check results (Challenge 3) |
| 2. Decide | 3-6 months | Exception and decision workflow; reminders; ARB records | All exceptions and ARB outcomes recorded | ARB chair; rule owners | Identity integration |
| 3. Assure | 6-12 months | Monthly assurance sampling; dashboards; migration plan to enterprise store | First quarterly assurance report | Second-line function | Volume and retention needs |

### Paved Road

- **For teams**: evidence is written automatically; exceptions are requested from the failing result in one step.
- **For reviewers**: a review view showing the assessment, facts, rule rationale, and checklist; decisions recorded in the same place.
- **For auditors**: read-only access and saved queries by solution, rule, and period.

### Developer Tooling

Evidence and exceptions stop being documents to chase and become answers the assistant can fetch and drafts it can prepare.

| Job | AI tool | Status |
|---|---|---|
| Read what the gate decided, on which facts and rule versions | MCP tool `get_evidence` | Built |
| Prepare a complete, time-limited exception request | Skill [`request-exception`](../../developer-kit/skills/request-exception/SKILL.md): checks the rule allows exceptions, keeps the duration within the rule's maximum, names the approver | Built |
| Give approvers and auditors a summary of a request or an evidence trail | Exception-review assistant (Challenge 5, second use case) and an evidence summary for auditors | Designed |

**Guardrail.** No tool approves an exception; the workflow enforces that the requester is not the approver.

## What If Something Fails

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| Evidence repository unavailable | Write failure | Release blocked; no evidence, no release | Restore; pipeline retries | Platform team (India) |
| Hash chain or signature check fails | Daily integrity check | Affected solution flagged; investigation | Restore from backup; incident review | Platform team; security |
| Approver leaves mid-process | Workflow ageing | Delegated approver | Reassign | Control function head |
| Exception expires unnoticed | Expiry check | Next run fails the rule automatically | Team renews or remediates | Rule owner |

## Conclusion

Evidence becomes a by-product of delivery: every automated result and every human decision is recorded, linked, and tamper-evident, and the limits of automation are covered by defined manual reviews. It completes the pipeline started in Challenges 1 to 3 and provides the data that the AI capability (Challenge 5) and metrics rely on. The first leadership step is agreeing the record format with internal audit.
