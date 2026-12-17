# Worked Example: Trade Store Through Challenges 1 to 5

This example takes one real, public engineering project and runs it through the governance design: the AI drafts its manifest (Challenge 5), the manifest and rules feed the tollgate (Challenges 1 and 2), the check returns its outcomes (Challenge 3), and the result is recorded as evidence (Challenge 4). It then lists what changes for the architecture function and for the engineering team.

**Source.** The open-source [trade-store](https://github.com/jabhijeet/trade-store) project, read on 2026-12-04 from its README, `docs/architecture.md`, `pom.xml`, `application.yml`, `compose.yml`, and CI workflows. The source code itself was not reviewed. It is an independent open-source project, not an enterprise production system. Solution, evidence, and escalation IDs below are synthetic, and values marked *assumed* are illustrative decisions, not facts about the project.

## The Project in One Paragraph

Trade Store receives trades through Kafka and a REST API, validates them (a lower version is rejected, a past maturity date is rejected, trades are marked expired after maturity), and stores them in PostgreSQL, with a MongoDB read model and audit history fed through a transactional outbox. It is built with Java 21, Spring Boot 4.1, and Maven, secured with OAuth2 JWT scopes and Kafka SASL_SSL, and tested with unit and Testcontainers integration tests. CI builds and tests on every push and runs an OWASP dependency scan that fails on critical vulnerabilities. The repository has no deployment pipeline, container image, hosting target, data classification, or recovery objective.

## What the Repository Already Gives Governance

| Governance-relevant fact | Where in the repository | Used by |
|---|---|---|
| Design document with components, flows, security, and trade-offs | `docs/architecture.md` | Challenge 5: input to the AI manifest draft |
| API authentication with OAuth2 JWT scopes (`trades:write`, `trades:read`) | `docs/architecture.md` §2.11 | Candidate security rule; ARB review |
| Kafka over SASL_SSL with topic access control lists | `application-kafka-sasl.yml`; `docs/architecture.md` §2.11 | Candidate security rule |
| Dependency scan blocking on CVSS 9.0 or higher | `.github/workflows/ci.yml` | Candidate rule SEC-005 (below) |
| Retries, dead-letter topic, idempotent processing | `docs/architecture.md` §6 | Resilience review (manual) |
| Public API documentation enabled by default (`API_DOCS_ENABLED=true`) | `application.yml` | Candidate rule SEC-006 (below) |
| Design decisions and trade-offs written as prose, no ADRs | `docs/architecture.md` §9 | Architecture side change: convert to ADRs |

## Step 1, Challenge 5: The AI Drafts the Manifest

The team adds a pull-request label. The assistant reads `docs/architecture.md` and proposes each manifest field with a quote from the document, or lists it as a question when the document is silent. The document is public and contains no client data, so it may go to the approved model environment.

| Field | Proposed value | Citation from `docs/architecture.md` | Confidence |
|---|---|---|---|
| `data.personal_data` | false | Trade model holds trade, counterparty, and book identifiers only | Medium |
| `dependencies.third_parties` | none | Kafka, PostgreSQL, MongoDB, and Keycloak are run by the team (local compose only) | Low |
| `hosting.model` | *not proposed* | No deployment target described | Question |
| `hosting.region` | *not proposed* | No hosting region described | Question |
| `data.classification` | *not proposed* | No classification stated | Question |
| `security.encryption_at_rest` | *not proposed* | Local compose only; no statement on storage encryption | Question |
| `resilience.criticality`, `resilience.rto_hours` | *not proposed* | No recovery objective stated | Question |

The assistant does not guess the missing values; the questions go to the people who own the answers. The solution architect confirms every proposed field. Confidence on `third_parties` is low because a managed cloud Kafka or database service in production would be a third party, so the architect asks the team rather than accepting "none".

## Step 2, Challenge 1: The Confirmed Manifest

After confirmation, `solution.yaml` sits in the trade-store repository next to the code. Fields that nobody could answer yet stay empty on purpose: an empty field produces insufficient-information at the gate, which is the honest result.

```yaml
# solution.yaml (in the trade-store repository; synthetic IDs)
solution:
  id: SOL-0107                  # assigned by the architecture team
  risk_tier: high               # assumed: system of record for trades; set by architecture with risk
hosting:
  model:                        # open question: no deployment target yet
  region:                       # open question
data:
  classification: confidential  # assumed: confirmed by the data owner
  personal_data: false          # confirmed by the solution architect from the AI draft
security:
  encryption_at_rest:           # open question: depends on the hosting decision
dependencies:
  third_parties: []             # confirmed for now; revisit if managed services are chosen
resilience:
  criticality:                  # open question for operational resilience
  rto_hours:
```

## Step 3, Challenge 2: The Rules That Apply

The four rules of bundle `governance-rules@1.4.0` apply unchanged; no project-specific rules are written. The repository also suggests two candidate rules. They are proposals for the rule owner, not part of the bundle, and enter it only through the normal owner-approved release.

| Rule | Status | Plain-language check | Trade Store today |
|---|---|---|---|
| SEC-001 Encryption at rest | In bundle 1.4.0 | Confidential data is encrypted at rest | Not declared |
| DATA-002 Data residency | In bundle 1.4.0 | Public-cloud confidential data stays in approved EU regions | Hosting not declared |
| TPR-003 Third-party assessment | In bundle 1.4.0 | Every vendor has a completed assessment | No vendors declared |
| RES-004 Recovery time | In bundle 1.4.0 | Recovery time fits the declared criticality | Not declared |
| SEC-005 Dependency scan blocks critical vulnerabilities | Candidate, CISO to approve | The pipeline fails on CVSS 9.0 or higher | Already met by `ci.yml` |
| SEC-006 API documentation not public in production | Candidate, CISO to approve | Production configuration disables public API docs | Default is enabled; production value not declared |

## Step 4, Challenge 3: The Design Gate Result

| Rule | Facts used | Outcome | Why |
|---|---|---|---|
| SEC-001 | classification = confidential; encryption_at_rest missing | **insufficient-information** | The rule applies, but the fact it needs is missing |
| DATA-002 | hosting.model missing | **insufficient-information** | Applicability cannot be decided without the hosting model |
| TPR-003 | third_parties = [] | not-applicable | Out of scope; recorded, no effect on the decision |
| RES-004 | criticality and rto_hours missing | **insufficient-information** | The rule always applies and has no facts |

**Gate decision: blocked.** Three escalations are routed with response times: the hosting and region decision to the solution architect and the Head of Architecture India, encryption to the security architect, and criticality and recovery time to the operational resilience owner. Because the solution is high risk, the gate also needs an ARB review even after every rule passes.

## Step 5, Challenge 4: The Evidence Record

```json
{
  "evidence_id": "EVD-2026-000318",
  "solution_id": "SOL-0107",
  "gate": "design",
  "rule_bundle": "governance-rules@1.4.0",
  "inputs_sha256": "4be1c0a7...",
  "manifest_provenance": { "draft_id": "DRAFT-0019", "mode": "recorded", "confirmed_by": "solution-architect" },
  "results": [
    { "rule_id": "SEC-001", "rule_version": "1.2.0", "outcome": "insufficient-information",
      "reason": "security.encryption_at_rest is missing" },
    { "rule_id": "DATA-002", "rule_version": "1.0.0", "outcome": "insufficient-information",
      "reason": "hosting.model is missing" },
    { "rule_id": "TPR-003", "rule_version": "2.1.0", "outcome": "not-applicable" },
    { "rule_id": "RES-004", "rule_version": "1.1.0", "outcome": "insufficient-information",
      "reason": "resilience.criticality and resilience.rto_hours are missing" }
  ],
  "gate_decision": "blocked",
  "escalations": [
    { "route": "solution-architect", "topic": "hosting model and region", "due_in_days": 5 },
    { "route": "security-architect", "topic": "encryption at rest", "due_in_days": 5 },
    { "route": "operational-resilience-owner", "topic": "criticality and RTO", "due_in_days": 5 }
  ],
  "arb_review_required": true,
  "signed_by": "pipeline-identity/trade-store-ci"
}
```

Automation cannot judge everything here. These reviews stay manual and are recorded against the same evidence ID: the ARB review of a high-risk system of record; a resilience review of the outbox, retry, and dead-letter design (for example, the documented gap that an outage longer than ten minutes sends Kafka records to the dead-letter topic); and the data owner's confirmation of the classification.

At the **Release gate**, the same rules run again against observed facts: SEC-001 checks the infrastructure scan instead of the declaration, and DATA-002 checks the deployed region. Today the project has no deployment, so it cannot reach the Release gate. That gap is the first engineering change below.

## Changes on the Architecture Side

For the Head of Architecture India and the architecture function.

| Change | Why it is needed | Who decides |
|---|---|---|
| Register the solution and assign `SOL-0107` and a risk tier | Every rule, result, and evidence record keys on the solution ID; the tier sets whether the ARB must review | Head of Architecture India, with risk |
| Decide the hosting model and region for production | Blocks DATA-002 and SEC-001; also decides whether managed services make TPR-003 apply | Solution architect; Head of Architecture India approves |
| Obtain the data classification from the data owner | Determines which security and residency rules apply | Data owner |
| Agree criticality and recovery time with operational resilience | Blocks RES-004; a trade system of record is likely to be an important business service | Operational resilience owner |
| Turn the trade-offs in `docs/architecture.md` §9 into ADRs | Decisions such as the outbox, the single writer, and PostgreSQL plus MongoDB become traceable records the ARB can cite | Solution architect; reviewed by the India architecture team |
| Take SEC-005 and SEC-006 to the CISO as candidate rules | A good practice in one team becomes a rule for every team | CISO office (rule owner) |
| Schedule the ARB review for a high-risk solution | Automation passes facts, not design quality | ARB chair |
| Use `docs/architecture-v2.md` as the target state for a later transition plan | Each intermediate state can be checked against the same rules (Challenge 6) | Domain architect |

## Changes on the Engineering Side

For the delivery team implementing Trade Store.

| Change | Why it is needed | Effort |
|---|---|---|
| Add `solution.yaml` to the repository and keep it current through pull requests | The gate's input; generated once by the AI draft, then maintained by hand | Small |
| Add the shared governance step to CI at the Design gate (on pull request to `main`) | Gives feedback where engineers work; the step is the central template, not team code | Small |
| Add a release job: build a container image, scan it, deploy, and run the Release gate before deploy | The repository has no deployment or image today, so no Release gate or observed evidence is possible | Medium |
| Set `API_DOCS_ENABLED=false` in the production configuration | Meets candidate rule SEC-006 | Small |
| Move secrets from environment defaults to the enterprise secret store in non-local environments | Local defaults such as the compose passwords must never reach production | Medium |
| Export metrics to the enterprise monitoring platform and add a dead-letter metric | The documented gaps limit operational evidence for the resilience review | Small |
| Add a `docs/adr/` folder for the ADRs | Gives decisions a stable home the evidence can link to | Small |

A minimal sketch of the CI change, shown for the project's GitHub Actions but equally applicable to any CI platform. The governance step is a centrally versioned container that the team calls but does not edit:

```yaml
# .github/workflows/ci.yml (addition; the image name is illustrative)
  governance-design-gate:
    needs: build-and-test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v7
      - name: Design gate
        run: >
          docker run --rm -v "$PWD:/work" governance/check:1.4.0
          --gate design --manifest /work/solution.yaml
          --rules governance-rules@1.4.0
```

## What This Example Does Not Show

- Only documents and build files were read; claims about the code come from the project's own documentation and are not verified.
- The risk tier, classification, and hosting values are assumed to show the flow; in practice the named owners set them.
- The governance check image, the central rule bundle repository, and the signed evidence repository are designs. The implemented part is the Challenge 5 proof of concept, which drafts manifests from synthetic documents and runs the confirmed manifest through a Design gate with the same four rules, producing an unsigned, in-memory evidence record.
