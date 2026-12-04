# Manifest Assistant: proof of concept for Challenge 5

An AI assistant drafts a solution manifest (`solution.yaml`) from a design document. Every proposed value carries a verbatim citation. Deterministic guardrails check each proposal, and a named reviewer must confirm, edit, or reject every field before the manifest can be finalised for the tollgate.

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

## Prerequisites

- Java 21 and Maven 3.9 or later.
- For live mode only: Claude API credentials. Run `ant auth login` (this needs a Claude Console account; a claude.ai subscription does not include API access), or set `ANTHROPIC_API_KEY`.

## Run the tests

Commands run from the repository root. The application finds `examples/` relative to this `poc` folder.

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" clean verify
```

There are 19 tests, all running in recorded mode with no network access. The end-to-end test asserts the evaluation baseline below.

## Run the demo (recorded mode, default)

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" spring-boot:run
```

Then open http://localhost:8080. The badge in the header shows the mode.

Suggested walkthrough (about 5 minutes):

1. Select `client-reporting-portal` and click **Draft manifest**. Click a citation to highlight it in the document. Point out the encryption claim that the guardrails removed.
2. Select `market-data-ingest` and draft it. The classification is wrong but has a real citation. **Edit** it to `internal`. Point out the VND-042 vendor-register question.
3. Select `portfolio-risk-service` and draft it. Try **Finalise manifest** first: it is refused. Confirm each field, then use **Add missing field** for `resilience.rto_hours`, and finalise. The YAML shows per-field provenance and the drafting mode.
4. Click **Run evaluation**.

## Run in live mode (Claude API)

```powershell
mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" spring-boot:run "-Dspring-boot.run.arguments=--governance.ai.mode=claude"
```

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

## Recorded inputs and outputs

| Folder | Content |
|---|---|
| `examples/documents/` | Four synthetic design documents (inputs) |
| `examples/labels/` | Hand-labelled expected manifests (ground truth) |
| `examples/recorded/` | Recorded model responses, keyed to the documents (by SHA-256) |
| `examples/enterprise/vendor-register.json` | Mock vendor register |
| `examples/outputs/` | Captured outputs: drafts, a confirmed `solution.yaml`, and the evaluation report |

Recorded-mode baseline: 25 true positives, 1 false positive, 1 false negative, precision 0.962, recall 0.962, 1 unsupported claim removed out of 27 proposals.

## Design

The code follows hexagonal architecture (`com.example.governance.assistant`):

- `domain`: manifest fields and allowed values, guardrails, the review aggregate (`ManifestDraft`), and scoring. It has no framework dependencies.
- `application`: use cases, plus ports to the model, the repository, the vendor register, and the example catalogue.
- `adapter.in.web`: the REST controller, error mapping, and the review page (`src/main/resources/static/index.html`).
- `adapter.out`: the Claude and recorded model adapters, file-based examples and vendor register, and an in-memory repository.
- `config`: the only place that wires adapters to ports and selects the model by `governance.ai.mode`.

## Limitations

- Drafts are kept in memory and lost on restart. There is no authentication; the reviewer name is free text.
- The evaluation set has four documents. That shows the method but is not statistically meaningful. The design calls for 30 to 50.
- Prompt-injection resistance is shown with a recorded response only. It must be re-tested against the live model.
- No hand-off to the Challenge 3 tollgate, and no signed evidence records (Challenge 4).
- Production needs an enterprise-approved, in-region model endpoint, identity-bound reviewers, an append-only evidence store, and monitoring. See the Challenge 5 design, Path to Implementation.
