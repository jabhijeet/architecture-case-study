# Challenge 2: Architecture and Governance as Code

## Executive Summary

A written standard is open to interpretation: two reviewers can read the same sentence differently, and when the standard changes, nobody can say which version an earlier decision used. We propose that every checkable standard becomes a short rule that states its owner, its rationale and source standard, the facts it needs, and the exact condition for each outcome. Rules change the way code does: each change is reviewed, approved by the control owner, tested, and released as a numbered version. Control owners keep authority over their standards and can release an approved change in under two weeks. The main risk, a rule drifting from the standard it encodes, is contained by a mandatory source reference, owner approval, test cases for every outcome, and an annual review against the standards.

**Ask.** Ask each control function (security, data, third-party risk, operational resilience) to name one rule owner who approves the first released rule bundle within three months. Agree that a standard which cannot be coded is marked "manual review" with a named reviewer, not left out.

## Challenge

> Architecture and Governance as Code: Describe how selected standards, patterns, decisions, or guardrails would be translated into version-controlled, machine-readable rules. Specify their scope, rationale, required inputs, and expected outcomes.

Supervisors expect controls to be clearly defined, owned, and consistently applied. Rules as code make "consistently applied" provable.

The design must show:

- how a written standard becomes a machine-readable rule;
- version control and the change process;
- for each rule: scope, rationale, required inputs, and expected outcomes.

## Solution Summary

- **Format**: one YAML file per rule, validated against a published JSON Schema. Declarative, readable by control owners, and simple to evaluate.
- **Content**: every rule carries ID, semantic version, owner, rationale, source standard, scope (gates, risk tiers, applicability), inputs, outcome conditions, exception policy, and escalation route.
- **Lifecycle**: rules live in a central rules repository; a change is a pull request approved by the rule's owner, validated by schema checks and the rule's own test cases, and released in a numbered bundle (`governance-rules@1.4.0`) consumed by the pipeline step (Challenge 1).
- **Ownership**: global architecture and the control functions own and approve rules; the India architecture team engineers the platform and proposes changes through the same review.
- **Deliberately small rule language**: a handful of operators (exists, equals, in, not in, less than or equal, for all). Anything that needs judgement stays a manual review (Challenge 4), not a complex rule.

## Solution Design

### Approach

```mermaid
flowchart LR
    S[Written standard<br/>or decision] --> A[Rule author drafts<br/>YAML + test cases]
    A --> PR[Pull request]
    PR --> V{Automated checks<br/>schema, tests, lint}
    V -- ok --> O[Owner approval<br/>per rule domain]
    O --> B[Release bundle<br/>governance-rules@x.y.z]
    B --> G[Pipeline step<br/>Challenge 1 and 3]
    V -- error --> A
```

1. **Select what to codify.** Only requirements that can be decided from facts become rules: hosting location, data classification, encryption, vendor status, resilience targets. Judgement-based guidance (for example, "choose the simplest fitting pattern") stays as guidance and manual review.
2. **Translate.** The author writes one YAML file per rule, linking back to the source standard and its rationale, and adds test cases: sample inputs with the expected outcome for each of pass, fail, and insufficient-information.
3. **Review.** A pull request runs schema validation and the rule's tests automatically. The owning control function approves through code-owner rules per domain folder (security rules need the security owner, and so on).
4. **Version and release.** Each rule has its own semantic version; a release of the repository is a bundle with its own version and changelog.

| Version change | Meaning | Example |
|---|---|---|
| Major | Stricter: solutions that passed may now fail | RTO limit for important services lowered from 4 to 2 hours |
| Minor | New optional check or broader scope, announced in advance | Rule now also applies to private cloud |
| Patch | Wording, messages, or metadata only | Clarified failure message |

Major changes get an effective date, so teams see them as advisory warnings before they block.

**Repository layout**

```
governance-rules/
  schema/rule.schema.json
  rules/security/SEC-001.yaml        # owned by CISO office
  rules/data/DATA-002.yaml           # owned by data office
  rules/third-party/TPR-003.yaml     # owned by third-party risk
  rules/resilience/RES-004.yaml      # owned by operational resilience
  tests/SEC-001/*.yaml               # sample inputs with expected outcomes
  CODEOWNERS                         # approval per domain folder
  CHANGELOG.md
```

### Inputs

- Written standards, architecture patterns, and decisions (ADRs) from global architecture and the control functions.
- The solution manifest schema (Challenge 1), which defines the facts a rule can refer to.
- The list of enrichment sources (vendor register, configuration database, scans) a rule may use.

Example: the source requirement, in a synthetic information security standard, "Data classified confidential or above must be encrypted at rest."

### Outputs

The rule file (synthetic):

```yaml
id: SEC-001
version: 1.2.0
title: Encryption at rest for confidential data
owner: chief-information-security-officer
status: active
effective_from: 2026-10-01
review_by: 2027-10-01
rationale: >
  Confidential data must be protected against unauthorised access to storage
  media and backups.
source:
  standard: Information Security Standard, section 7.2 (synthetic)
  regulatory_principle: ICT security and data protection (DORA, GDPR)
scope:
  gates: [design, release]
  risk_tiers: [low, medium, high]
  applies_when:
    in: { field: data.classification, values: [confidential, strictly-confidential] }
inputs:
  design: [security.encryption_at_rest]          # declared in solution.yaml
  release: [scan.storage_encryption_enabled]     # enrichment from infrastructure scan
outcomes:
  insufficient_information_when:
    missing: [security.encryption_at_rest]
  pass_when:
    equals: { field: security.encryption_at_rest, value: true }
  otherwise: fail
exception:
  allowed: true
  max_duration_days: 90
  approver: chief-information-security-officer
escalation:
  fail: delivery-team
  insufficient_information: solution-architect
messages:
  fail: Confidential data must be encrypted at rest. Enable storage encryption or request an exception.
```

A test case for the rule:

```yaml
rule: SEC-001
cases:
  - name: confidential and encrypted
    input: { data: { classification: confidential }, security: { encryption_at_rest: true } }
    expect: pass
  - name: confidential and not encrypted
    input: { data: { classification: confidential }, security: { encryption_at_rest: false } }
    expect: fail
  - name: encryption not declared
    input: { data: { classification: confidential } }
    expect: insufficient-information
  - name: internal data is out of scope
    input: { data: { classification: internal } }
    expect: not-applicable
```

The four rules used across this case study:

| Rule | Scope | Rationale | Required inputs | Expected outcomes |
|---|---|---|---|---|
| SEC-001 Encryption at rest | Confidential and above, both gates | Protect data at rest | `security.encryption_at_rest`; scan at Release | Pass, fail, insufficient-information, exception (up to 90 days) |
| DATA-002 Data residency | Public cloud with confidential data | Keep data in approved jurisdictions | `hosting.model`, `hosting.region` | Pass, fail, insufficient-information; no exceptions |
| TPR-003 Third-party assessment | Any third-party dependency | Manage ICT third-party risk | `dependencies.third_parties`; vendor register | Pass, fail, insufficient-information, exception |
| RES-004 Recovery time | All solutions | Recover within tolerance for criticality | `resilience.criticality`, `resilience.rto_hours` | Pass, fail, insufficient-information, exception (up to 180 days) |

### Assumptions and Limitations

**Assumptions**

- Written standards exist and owners are willing to state them precisely.
- Control functions accept pull-request review as their approval channel, with training and a simple review view.
- The manifest schema and the rule schema are versioned together.

**Limitations**

- Only fact-based requirements can be rules; design quality and judgement stay manual.
- A small rule language cannot express every nuance; complex cases are split into several simple rules or left to manual review.
- Rules check declared and enriched facts, so their strength depends on input quality (Challenges 1 and 5).

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: YAML rules with JSON Schema and a small operator set | Readable by control owners; easy to validate, test, and evaluate; vendor-neutral | Limited expressiveness; we maintain a small evaluator | Chosen: owners can read and approve what they own |
| **More advanced**: general policy-as-code language with a dedicated policy engine, plus a knowledge graph linking rules to standards, risks, and controls | Very expressive; mature tooling; enables impact analysis across controls | Control owners cannot read the policy language; steeper learning curve; more platform to run | Not now: revisit when rule count and complexity outgrow the small language, keeping YAML metadata as the owner-facing layer |
| **Different**: rules as code classes in the checking application | Unlimited flexibility; type-safe | Every change needs a developer and a release; owners cannot read their rules | Rejected: breaks owner accountability |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Rule format | YAML with JSON Schema | Policy language; Java classes | Readability and owner approval matter more than expressiveness at this stage |
| Granularity | One rule per file, one requirement per rule | Rule sets per standard | Precise versioning, ownership, and evidence per requirement |
| Versioning | Semantic version per rule and per bundle | Date stamps | Shows whether a change can break existing solutions |
| Approval | Owner approval per domain through code review | Central architecture approves all | Keeps accountability with the control function |
| Testing | Mandatory test cases per outcome | Review only | Prevents silent errors in rule logic |

Decision record: [ADR 0001, represent governance rules as YAML with a small operator set](../../docs/adr/0001-represent-governance-rules-as-yaml-with-a-small-operator-set.md). The four rules run in the proof of concept: `challenges/05-ai-architecture-intelligence/poc/examples/rules/`.

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | A rule does not match the written standard | Control | Medium | High | Prevent: source reference and owner approval required; detect: annual rule review against standards | Rule owner |
| R2 | Rule logic error passes non-compliant solutions | Control | Low | High | Prevent: mandatory test cases for every outcome; detect: assurance sampling (Challenge 4) | Rule owner; architecture assurance |
| R3 | Control owners do not engage with pull requests | Adoption | Medium | Medium | Prevent: simple review view, training, India team prepares changes for owner sign-off | Head of Architecture India |
| R4 | Rule sprawl: too many low-value rules slow teams | Delivery | Medium | Medium | Prevent: each rule needs a rationale and source; review rules with high exception rates | Global architecture |
| R5 | A major rule change suddenly blocks many teams | Delivery | Medium | High | Prevent: effective dates with advisory period; impact report from past evidence before release | Rule owner |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| In-scope checkable standards expressed as rules | Coverage (lagging) | 80% of agreed checkable requirements within 12 months | Rule catalogue against standards inventory | Global architecture |
| Rules with test cases for every outcome | Control (leading) | 100% | Repository check in CI | Platform team (India) |
| Median time from approved standard change to released rule | Speed (lagging) | Under 2 weeks | Pull request timestamps | Rule owners |
| Rules with exception rate above 30% | Quality (leading) | Reviewed within one quarter | Evidence records (Challenge 4) | Rule owner |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Foundation | 0-3 months | Rule schema, evaluator, repository, the four example rules plus four more | Rules released as a bundle and used by the pilot teams | Head of Architecture India; global architecture | Manifest schema (Challenge 1) |
| 2. Expand | 3-6 months | 20-30 rules across security, data, third-party, resilience; owner review in place for each domain | Each control function has approved its own rules | Control owners | Owner training |
| 3. Govern | 6-12 months | Rule catalogue published; impact reports before major changes; annual review cycle | All in-scope checkable standards covered or explicitly marked manual | Global Head of Architecture | Evidence data for impact reports (Challenge 4) |

### Paved Road

- **For rule authors**: a rule template, schema validation in the editor, a test-case template, and a pull-request checklist.
- **For delivery teams**: a readable rule catalogue showing each rule's rationale, what to declare, and how to fix a failure.
- **Leaving the paved road**: a standard that cannot be a rule is marked "manual review" in the catalogue, with the reviewing role named.
- **Ownership**: the India platform team maintains the schema, evaluator, and templates.

### Developer Tooling

The rules are code, so developers and rule authors work on them with the same AI tools as on any other code, and the assistant explains them on demand.

| Job | AI tool | Status |
|---|---|---|
| "Which rules apply to me, and why?" | MCP tools `list_rules` and `explain_rule` (rationale, scope, facts read, outcomes, exception policy, owner, escalation) | Built |
| Turn a sentence of a standard into a draft rule with test cases | Skill [`propose-governance-rule`](../../developer-kit/skills/propose-governance-rule/SKILL.md): checks the requirement is checkable, drafts the YAML, flags missing manifest fields, prepares the pull request for the owner | Built |
| Catch rule errors while writing | JSON Schema for rule files in the editor; the same schema runs in CI | Designed |

**Guardrail.** The assistant drafts; only the rule owner approves the pull request that makes a rule active.

## What If Something Fails

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| A released rule is wrong | False fails reported, or assurance sample finds a false pass | Revert to the previous bundle version; affected results flagged | Fix with a new version; re-assess affected solutions from stored inputs | Rule owner |
| Invalid rule file reaches the main branch | Schema check fails in CI | Release blocked | Correct and re-run | Platform team (India) |
| Rule owner unavailable to approve an urgent change | Pull request ageing alert | Delegated deputy approver per domain | Normal review afterwards | Control function head |
| Evaluator cannot interpret a rule at run time | Error in the pipeline step | Rule returns insufficient-information, never pass | Fix evaluator or rule | Platform team (India) |

## Conclusion

Rules as code turn written standards into owned, tested, and versioned controls that every pipeline applies the same way. They feed the tollgate checks (Challenge 3), and their IDs and versions are what make evidence traceable (Challenge 4). The first leadership decision is which standards the control functions will codify first.
