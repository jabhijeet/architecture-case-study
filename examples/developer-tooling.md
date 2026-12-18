# Worked Example: Governance in the Developer's Assistant

This example shows the [developer kit](../developer-kit/README.md) in use: the MCP server of the proof of concept and the agent skills, called from an AI assistant in the IDE. Four short scenes follow a change to the same synthetic solution, `portfolio-risk-service`, from the developer's first question to the architect's migration plan.

**What is real here.** Every tool output below was produced by the proof-of-concept code against the released rule bundle (`governance-rules@1.4.0`) and the mock registers. The assistant's wording around the tool output is illustrative: any MCP-capable assistant could produce it. All data is synthetic.

## Setup

```bash
# Start the governance service (the proof of concept)
mvn -f "challenges/05-ai-architecture-intelligence/poc/pom.xml" spring-boot:run

# Connect the assistant (Claude Code shown; other MCP clients take the same URL)
claude mcp add --transport http architecture-governance http://localhost:8080/mcp

# Give the assistant the team's governance procedures
cp -r developer-kit/skills/* .claude/skills/
```

## Scene 1: "Will my change pass the Design gate?"

A developer is adding a new analytics vendor, VND-031, to the service.

> **Developer:** We're adding the analytics vendor VND-031 to portfolio-risk-service. Will the Design gate still pass?

The request matches the `precheck-design-gate` skill. The assistant reads `solution.yaml`, adds the vendor, and calls the pre-check:

```json
{ "tool": "precheck_manifest",
  "arguments": { "solution": "portfolio-risk-service",
    "fields": { "hosting.model": "public-cloud", "hosting.region": "eu-central",
      "data.classification": "confidential", "data.personal_data": "false",
      "security.encryption_at_rest": "true", "dependencies.third_parties": "VND-017, VND-031",
      "resilience.criticality": "important", "resilience.rto_hours": "4" } } }
```

```text
ADVISORY pre-check of portfolio-risk-service against governance-rules@1.4.0. Not evidence; the binding Design gate runs on the reviewer-confirmed manifest.
Would the gate proceed? blocked
- SEC-001 v1.2.0: pass. Requirement met.
- DATA-002 v1.0.0: pass. Requirement met.
- TPR-003 v2.1.0: insufficient-information. The facts needed to decide are missing or not yet final: vendor_register.assessment_status = approved, not-registered. Routed to third-party-risk-owner.
- RES-004 v1.1.0: exception. The recovery time objective exceeds the maximum for the declared criticality. Covered by EXC-0007, approved by head-of-operational-resilience until 2027-03-31.
```

The skill tells the assistant to explain every outcome that is not a pass, so it calls `explain_rule` for TPR-003:

```text
TPR-003 v2.1.0: Third-party risk assessment completed
Owner: head-of-third-party-risk
Why: ICT third-party dependencies must have a completed, current risk assessment before a solution relies on them.
Applies when: dependencies.third_parties is not none
Insufficient-information when: any value of vendor_register.assessment_status is one of in-progress, not-registered
Passes when: every value of vendor_register.assessment_status is one of approved
Otherwise: fail. Every third-party dependency needs an approved, unexpired risk assessment in the vendor register.
Facts read: dependencies.third_parties, vendor_register.assessment_status
Missing facts: insufficient-information, never pass
In force from: 2026-10-01; owner review due by 2027-10-01
Exceptions: allowed, approved by head-of-third-party-risk for at most 90 days; only a fail can be covered; an exception granted against an earlier major version of the rule does not apply
Escalation: fail to delivery-team, insufficient-information to third-party-risk-owner, within 5 working days
```

> **Assistant:** As things stand the gate would be **blocked**, not because the design is wrong but because VND-031 is not in the vendor register yet, so TPR-003 cannot be decided. Ask third-party risk to register and assess VND-031; once its assessment is approved, the same pre-check proceeds. Separately, RES-004 is covered by exception EXC-0007 until 2027-03-31: the move to active-active needs to land before then. This is advisory; the binding result comes from the Design gate on your reviewed manifest.

**What the developer gained:** the answer in a minute, the owner to contact, and the reason, without a meeting or a rules document.

## Scene 2: a fail with no way round it

To be closer to a US market-data provider, the developer asks about hosting in `us-east`. The pre-check comes back:

```text
Would the gate proceed? blocked
- DATA-002 v1.0.0: fail. Confidential data in public cloud must be hosted in an approved EU region. Routed to delivery-team.
```

`explain_rule DATA-002` shows `Exceptions: not allowed`, so the skill does not suggest an exception request. The assistant says the design must change: keep confidential data in an EU region and reach the provider from there, or ask the data owner whether a reduced, non-confidential data set could be hosted elsewhere, which is the owner's decision, not the assistant's.

## Scene 3: the architect plans the migration

The solution architect uses `plan-transition-wave` to move an on-premises deployment to the public cloud target. The skill pre-checks every intermediate state, not only the target:

| State | What changes | Pre-check | Decision or dependency |
|---|---|---|---|
| 1. Today | On premises, RTO 2 hours | proceed: SEC-001 and TPR-003 pass; DATA-002 not applicable; RES-004 pass | None |
| 2. Target | Public cloud in `eu-central`, RTO 4 hours | proceed: RES-004 covered by EXC-0007 until 2027-03-31 | Active-active work planned before the exception expires |
| Rejected order | Public cloud in `us-east` first, EU region later | blocked: DATA-002 fails | Not allowed: an intermediate state cannot break a rule that allows no exception |

The plan goes to the solution architect and the rule owners for validation; the assistant marks it as a proposal.

## Scene 4: the rule owner automates a standard

The security architecture team wants to automate "audit logs for confidential data are kept for at least seven years". With `propose-governance-rule`, the assistant reads two existing rules as templates and drafts `LOG-005.yaml`, with test cases for pass, fail, insufficient-information, and not-applicable. It also reports the one thing it cannot solve: the manifest has no `logging.retention_years` field, so the rule needs a manifest schema change, which is a decision for the architecture team. The draft goes to the CISO's team as a pull request; nobody but the owner can make it active.

## Other AI Tools Around the Same Rules

| Tool | Where | Status |
|---|---|---|
| Pull-request comment with the pre-check result when `solution.yaml` changes | Code review | Designed |
| `solution.yaml` and rule files validated in the editor against their JSON Schemas | IDE | Designed |
| Exception-review assistant: summarises a request and the evidence for the approver (Challenge 5, second use case) | Exception workflow | Designed |
| Evidence summary for auditors, generated from evidence records | Governance repository | Designed |

All of them call the same rule bundle and evaluator, so every tool gives the same answer as the gate.
