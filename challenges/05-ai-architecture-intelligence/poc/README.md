# Manifest Assistant: proof of concept for Challenge 5

An AI assistant drafts a solution manifest (`solution.yaml`) from a design document. Every proposed value carries a verbatim citation. Deterministic guardrails check each proposal, and a named reviewer must confirm, edit, or reject every field before the manifest can be finalised for the tollgate.

The confirmed manifest then goes through a deterministic **Design gate**: the four rules of Challenge 2, loaded from YAML, are applied with the four outcomes of Challenge 3, and the run leaves an evidence record in the shape of Challenge 4. This shows the whole chain, from document to AI draft to human confirmation to rule check to evidence, with the AI kept out of the gate decision.

All documents, vendors, and labels are synthetic. The vendor register is a mock.

## What it shows

| Step | Where to look |
|---|---|
| The model proposes fields with citations | Review page, "Proposed fields" |
| Guardrails remove an invented claim (encryption, citation not in the document) | `client-reporting-portal`, "Removed by guardrails" |
| Deterministic checks raise questions the model missed (missing RTO, unregistered vendor VND-042) | `portfolio-risk-service`, `market-data-ingest`, "Open questions" |
| A wrong value with a real citation gets through, so human review is still needed | `market-data-ingest`: classification proposed as confidential, labelled internal |
| An instruction hidden in the document is ignored and flagged | `trade-surveillance-archive` (recorded response) |
| Finalising is blocked until every AI proposal is decided; the YAML records how each value was decided | "Finalise manifest" |
| Evaluation against hand-labelled manifests | "Run evaluation" |
| The confirmed manifest goes through the Design gate: per-rule outcome, reason, facts used, owner, and routing | "Run Design gate" after finalising |
| A failing rule covered by an approved, unexpired exception passes as **exception** and is recorded (EXC-0007 on RES-004) | `portfolio-risk-service` with criticality `important` and RTO `4` |
| A missing fact gives **insufficient-information**, never pass, and is routed with a response time | `portfolio-risk-service` finalised without the resilience fields |
| Keeping the AI's wrong classification makes DATA-002 **fail** (us-east hosting); correcting it makes the rule not applicable | `market-data-ingest` |

## Prerequisites

- Java 21 and Maven 3.9 or later.
- For live mode only: Claude API credentials. Run `ant auth login` (this needs a Claude Console account; a claude.ai subscription does not include API access), or set `ANTHROPIC_API_KEY`.

## Run the tests

Commands run from the repository root. The application finds `examples/` relative to this `poc` folder.

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" clean verify
```

There are 83 tests, all running in recorded mode with no network access, and the repository's CI workflow runs them on every pull request: 29 for drafting and review (including the second check on key fields), 35 for the Design gate (rule evaluator including exception re-checks and rule lifecycle, YAML rule loading and bundle digest, and end-to-end runs that check the catalogue binding and compare the evidence record with `examples/outputs/portfolio-risk-service.design-gate-evidence.json`), and 19 for the MCP server (protocol handling in both protocol versions, every tool, the origin check, and an end-to-end run through Spring). The end-to-end tests assert the evaluation baseline below and the gate outcomes above. The gate tests fix the clock with `governance.clock`, so the exception expiry check is repeatable.

## Run the demo (recorded mode, default)

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" spring-boot:run
```

Then open http://localhost:8080. The badge in the header shows the mode.

Suggested walkthrough (about 5 minutes):

1. Select `client-reporting-portal` and click **Draft manifest**. Click a citation to highlight it in the document. Point out the encryption claim that the guardrails removed.
2. Select `market-data-ingest` and draft it. The classification is wrong but has a real citation. **Edit** it to `internal`. Point out the VND-042 vendor-register question.
3. Select `portfolio-risk-service` and draft it. Try **Finalise manifest** first: it is refused. Confirm each field, then use **Add missing field** for `resilience.rto_hours`, and finalise. The YAML shows per-field provenance and the drafting mode.
4. Click **Run Design gate**. SEC-001, DATA-002 and TPR-003 pass; RES-004 fails on RTO but is covered by exception EXC-0007, so the gate proceeds and the exception is recorded. To show the fail-safe, draft again, finalise without the resilience fields, and run the gate: RES-004 returns insufficient-information and the gate is blocked.
5. Click **Run evaluation**.

## Run in live mode (Claude API)

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" spring-boot:run "-Dspring-boot.run.arguments=--governance.ai.mode=claude"
```

- Key fields (`hosting.model`, `hosting.region`, `data.classification`) get a second check in a separate call (prompt `citation-verify@1.0.0`): does the cited sentence support the value? A dispute adds an open question and never changes the value. Switch it off with `--governance.ai.verification.enabled=false`; key fields then show "not checked".
- The model is `claude-opus-5-5` (`governance.ai.claude.model`). Server-side fallback is enabled, so if the model declines a request another model can answer it. The model that actually answered is recorded in the draft provenance.
- If the API fails (credentials, network, rate limit, refusal), the page shows the error (HTTP 503). There is no automatic switch to recorded responses. Restart in recorded mode to continue the demo.
- Live results can differ from the recorded baseline. That is expected, and it is why evaluation exists. Run **Run evaluation** to measure them.
- Send only synthetic documents.

## REST API

| Method and path | Purpose |
|---|---|
| `GET /api/v1/examples` | Example documents and the current mode |
| `POST /api/v1/drafts` `{"documentName": "..."}` | Draft a manifest. In live mode, `{"documentName": "...", "text": "..."}` drafts any text |
| `GET /api/v1/drafts/{id}` | Draft with fields, removed proposals, and open questions |
| `POST /api/v1/drafts/{id}/reviews` `{"field", "action": "CONFIRM|EDIT|REJECT", "value", "reviewer"}` | One reviewer decision |
| `POST /api/v1/drafts/{id}/finalize` `{"reviewer"}` | Confirmed manifest and YAML. Returns 409 while any proposal is unreviewed |
| `POST /api/v1/evaluations` | Score the model against the labelled set |
| `GET /api/v1/solutions` | Solutions in the mock service catalogue, with their accountable reviewers |
| `POST /api/v1/drafts/{id}/design-gate` `{"solution"}` | Run the Design gate on a finalised manifest for a catalogue solution; returns the evidence record. 400 for a solution not in the catalogue; 409 while the draft is open, or when the reviewer who finalised it is not accountable for the solution |
| `GET /api/v1/evidence/{evidenceId}` | Read an evidence record back |
| `POST /mcp` | MCP endpoint for AI assistants (Streamable HTTP); see below |

## Recorded inputs and outputs

| Folder | Content |
|---|---|
| `examples/documents/` | Four synthetic design documents (inputs) |
| `examples/labels/` | Hand-labelled expected manifests (ground truth) |
| `examples/recorded/` | Recorded model responses, keyed to the documents (by SHA-256) |
| `examples/enterprise/vendor-register.json` | Mock vendor register, with each vendor's assessment status |
| `examples/enterprise/exception-register.json` | Mock exception register (EXC-0007) |
| `examples/rules/` | Rule bundle `governance-rules@1.4.0`: SEC-001, DATA-002, TPR-003, RES-004 in the Challenge 2 format |
| `examples/outputs/` | Captured outputs: drafts, a confirmed `solution.yaml`, the evaluation report, and a Design gate evidence record |

Recorded-mode baseline: 25 true positives, 1 false positive, 1 false negative, precision 0.962, recall 0.962, 1 unsupported claim removed out of 27 proposals. Second check on key fields: 11 checked, 1 wrong value caught (the `market-data-ingest` classification), 0 missed, 0 false alarms.

Read these figures as a check that the evaluation method works, not as a measure of model quality: with 4 documents and 27 proposals, a single extra error moves precision by about 4 points, and classification was right in only 3 of the 4 documents. Release thresholds (for example, at least 95% precision on classification and hosting fields) are set and tested on the 30 to 50 labelled documents planned for Phase 1.

## Design

The code follows hexagonal architecture (`com.example.governance.assistant`):

- `domain`: manifest fields and allowed values, guardrails, the review aggregate (`ManifestDraft`), and scoring. It has no framework dependencies.
- `application`: use cases, plus ports to the model, the repository, the vendor register, and the example catalogue.
- `adapter.in.web`: the REST controller, error mapping, and the review page (`src/main/resources/static/index.html`).
- `adapter.out`: the Claude and recorded model adapters, file-based examples and vendor register, and an in-memory repository.
- `config`: the only place that wires adapters to ports and selects the model by `governance.ai.mode`.

## Limitations

- Drafts are kept in memory and lost on restart. There is no authentication; the reviewer name is free text, so the check that the reviewer is accountable for the solution is only as strong as that name. Production binds reviewers to enterprise identity.
- The service listens on 127.0.0.1 only (`server.address` in `application.yml`), because neither the demo nor the MCP endpoint authenticates callers. Do not expose it on a network without an authenticating gateway.
- The evaluation set has four documents. That shows the method but is not statistically meaningful. The design calls for 30 to 50.
- The second check's numbers come from recorded verdicts. The live verifier has to be measured on the larger set, with deliberately wrong values seeded in, before its catch rate and false-alarm rate mean anything.
- Prompt-injection resistance is shown with a recorded response only. It must be re-tested against the live model.
- Only the Design gate is built. Evidence records are unsigned and kept in memory (Challenge 4 designs the signed, append-only store).
- Production needs an enterprise-approved, in-region model endpoint, identity-bound reviewers, an append-only evidence store, and monitoring. See the Challenge 5 design, Path to Implementation.

## Design gate: what is built and what is not

| Built | Designed only |
|---|---|
| Rules as YAML with owner, version, scope, outcome conditions, exception policy and escalation; an invalid rule stops start-up | JSON Schema validation and per-rule test cases in a rules repository CI (Challenge 2) |
| Deterministic evaluator: scope, then insufficient-information, then pass, then exception lookup; missing facts never pass | Release gate checks against infrastructure scans (SEC-001 `scan.storage_encryption_enabled`) |
| Enrichment from the mock vendor register; exception lookup with expiry against a mock register | Exception request and approval workflow; ARB routing by risk tier (the manifest has no risk tier yet) |
| Evidence record with input hash, rule bundle and versions, per-rule results, gate decision, escalations, and manifest lineage | Signing, hash chaining, and an append-only central store; records are held in memory here |

## MCP server for AI assistants

The same service exposes its governance capabilities to AI assistants at `POST /mcp`, using the Model Context Protocol over Streamable HTTP. It speaks both the current protocol version (2026-07-28, stateless, with `server/discover`) and the earlier versions that start with `initialize` (2025-03-26 to 2025-11-25), so current and older assistants can connect.

```bash
claude mcp add --transport http architecture-governance http://localhost:8080/mcp
```

| Tool | Purpose | Writes? |
|---|---|---|
| `list_rules`, `explain_rule` | Understand the released rules | No |
| `list_manifest_fields` | The manifest schema and accepted values | No |
| `precheck_manifest` | Advisory Design gate run on draft values, with the gate's own evaluator | No |
| `draft_manifest` | AI draft of `solution.yaml` from a synthetic design document, with citations | Creates an unconfirmed draft |
| `get_evidence` | Read a Design gate evidence record | No |

There is no tool to confirm fields, finalise, run the binding gate, or approve anything. Requests from a browser on another origin are refused (403), as the transport requires, and `GET /mcp` returns 405 because no server-initiated stream is offered. Skills that use these tools, setup for teams, and the guardrails are in [`developer-kit/`](../../../developer-kit/README.md); a worked example is in [`examples/developer-tooling.md`](../../../examples/developer-tooling.md).

| Built | Designed only |
|---|---|
| Six tools, both protocol eras, header validation, origin check, unit and end-to-end tests | Authentication (OAuth or enterprise identity), per-tool audit log, rate limits, one shared endpoint per environment |

