# Challenge 5: AI and Architecture Intelligence

## Executive Summary

The weakest input to automated governance is the solution manifest, which teams fill in by hand from long design documents, so facts are missed or wrong and gates end in insufficient-information. We propose an AI assistant that reads a team's design document, drafts the manifest with a source quote for every field, and lists the questions it could not answer; a solution architect confirms every field before anything reaches the tollgate. Teams save effort, input quality rises, and the AI never makes a governance decision. The main risks, wrong extractions and confidential content in prompts, are contained by mandatory human confirmation, citation checks, a second check on key fields, an evaluation set, and an enterprise-approved model environment. A second use case, an exception-review assistant for the ARB, is outlined.

**Ask.** Approve a three-month offline evaluation in an enterprise-approved model environment, using synthetic and approved documents only. Ask compliance to confirm the EU AI Act classification before any pilot team uses the assistant. If the evaluation thresholds are not met, the assistant does not move to the pilot.

## Challenge

> AI and architecture intelligence: Design one AI-enabled capability and outline a second use case. Address data quality, lineage, evaluation, human oversight, monitoring, and safe production use.

AI in a regulated firm must have a clear purpose, measurable quality, and a human accountable for its use.

The design must show, for the designed capability: purpose, data quality, lineage, evaluation, human oversight, monitoring, and safe production use; and an outline of a second use case.

## Solution Summary

- **Capability 1 (designed)**: design document to draft manifest. A large language model, hosted in an enterprise-approved environment, extracts manifest fields into the manifest JSON Schema, with a source quote and confidence per field, plus open questions.
- **Guardrails**: schema-constrained output; every field must cite text from the document, or it is dropped; drafts are checked against enterprise data and contradictions flagged. Key fields (hosting model, region, classification) get a second, narrow check that the cited sentence actually supports the value; a dispute flags the field for the reviewer and never changes it.
- **Human in the loop**: fields are marked AI-proposed until a solution architect confirms them in the pull request; only confirmed manifests go to the gate.
- **Lineage**: document hash, model and prompt versions, and per-field citations are stored with the manifest and referenced in evidence (Challenge 4).
- **Capability 2 (outlined)**: exception-review assistant that summarises an exception request and similar past decisions for the approver.

## Solution Design

### Approach

```mermaid
flowchart LR
    D[Design document<br/>team repository] --> Q[Quality pre-check<br/>completeness, size, format]
    Q --> L[LLM extraction<br/>schema-constrained, with citations]
    L --> V[Validation<br/>schema, citation present in doc,<br/>cross-check enterprise data]
    V --> C[Second check on key fields<br/>does the cited sentence<br/>support the value?]
    C --> PR[Pull request with draft manifest<br/>fields marked AI-proposed,<br/>disputes flagged]
    PR --> H{Solution architect<br/>confirms or edits each field}
    H --> M[Confirmed solution.yaml]
    M --> G[Tollgate check<br/>Challenge 3]
    H -. edits and rejections .-> E[Evaluation data]
```

**Data quality.** A pre-check rejects documents that are too short, unstructured, or missing key sections, and tells the team what to add. During validation, a field without a citation found verbatim in the document is discarded, and conflicts with enterprise sources (for example, a vendor not in the vendor register) become open questions.

**Second check on key fields.** A real quote can still be read wrongly: in one example the model proposed `data.classification = confidential` citing "our confidential market feeds contract". The quote is real, so the citation check passes, but "confidential" describes the contract, not the data, and the same document says "Price data is classified internal." For the fields that decide whether a data-protection rule applies (`hosting.model`, `hosting.region`, `data.classification`), a separate call with its own prompt asks one question: does the cited sentence, read on its own, establish this value? It sees the whole cited sentence and the allowed values, not the drafting model's reasoning, and it names any sentence in the document that states a different value. Only "entailed" verifies; "not entailed" and "cannot tell" both dispute. A contradicting sentence is shown only if it is in the document word for word. A dispute never changes the value: it marks the field, adds an open question with the reason, and the reviewer decides. The confirmed manifest records the check's result per key field, so evidence shows when a reviewer kept a disputed value. The check can be switched off without affecting drafting or the gate.

**Lineage.** Each draft records: document path and SHA-256 hash, model identifier and version, prompt template version, timestamp, and for each field its citation and confidence. The confirmed manifest keeps a `provenance` block, so evidence shows which facts were AI-proposed and who confirmed them.

**Evaluation.** Before release and on every model or prompt change: a curated set of synthetic and anonymised design documents with human-labelled manifests is used to measure field-level precision and recall, unsupported-claim rate (fields whose citation does not support the value), open-question usefulness, and for the second check two numbers that pull in opposite directions: wrong key values it caught and right values it flagged by mistake (false alarms, which cost reviewer time and teach reviewers to ignore the flag). Release thresholds are agreed with the architecture team (for example, precision of at least 95% on classification and hosting fields).

**Human oversight.** The AI never sets a gate outcome or confirms a fact. Every AI-proposed field needs an explicit human confirmation, recorded with the confirmer's identity. Users can report bad drafts in one click.

**Monitoring.** In production: per-field human edit rate, rejection rate, unsupported-claim rate, latency, and cost; alerts when the edit rate drifts above the evaluation baseline, triggering re-evaluation.

**Safe production use.**

- Model hosted in an enterprise-approved environment; no training on submitted documents; data stays in approved regions.
- Design documents are treated as data, never as instructions; the model has no tools and can only return the schema, which limits prompt-injection impact.
- Access follows repository permissions; documents with personal data are flagged and minimised.
- Under the EU AI Act this internal assistant is expected to be limited-risk; transparency (AI-proposed labels), logging, and human oversight are still applied, and the classification is confirmed with compliance.
- Kill switch: the assistant can be disabled without affecting the gate; teams fall back to manual manifests.

**Capability 2 (outline): exception-review assistant.** When an exception is requested, the assistant summarises the request, the failing rule and rationale, and the most similar past exception decisions from the evidence repository, and drafts questions for the approver. Data: exception and decision records (Challenge 4). Evaluation: approver usefulness ratings and agreement between suggested and actual similar cases. Oversight: it never recommends approve or reject, only prepares the review. Risk to manage: anchoring the approver on past decisions.

### Inputs

- Design document (Markdown or text) from the team repository.
- Manifest JSON Schema (Challenge 1); enterprise sources for cross-checks.

Example extract from a synthetic design document:

> "The service will run on our public cloud tenancy in the EU Central region. It stores portfolio risk results, classified confidential, in a managed database with encryption enabled. Market data is sourced from an external provider (VND-017)."

### Outputs

```yaml
# Draft solution.yaml (AI-proposed, pending confirmation)
hosting:
  model: public-cloud          # cite: "run on our public cloud tenancy"; confidence: high
  region: eu-central           # cite: "in the EU Central region"; confidence: high
data:
  classification: confidential # cite: "classified confidential"; confidence: high
security:
  encryption_at_rest: true     # cite: "with encryption enabled"; confidence: medium
dependencies:
  third_parties: [VND-017]     # cite: "external provider (VND-017)"; confidence: high
open_questions:
  - "No recovery time objective found. What is the RTO for this service?"
  - "No criticality stated. Is this an important or critical business service?"
provenance:
  document_sha256: 4be1c0...
  model: enterprise-llm/2026-10
  prompt_version: manifest-extract@1.0.0
```

The missing resilience fields would have caused insufficient-information on RES-004 at the gate; here they are raised before the gate, to the team.

### Assumptions and Limitations

**Assumptions**

- An enterprise-approved LLM environment is available.
- Teams write design documents in a broadly consistent template.
- Architects can label 30-50 documents to build the evaluation set.

**Limitations**

- The assistant only extracts what the document says; if the document is wrong, the draft is wrong.
- Confidence values are model-reported and indicative, not calibrated probabilities.
- Evaluation on synthetic data may overstate real-world quality; thresholds are re-checked during the pilot.

**Implemented in the proof of concept versus designed only**

The PoC in `poc/` (Java 21, Spring Boot, hexagonal architecture; run instructions in `poc/README.md`) implements the core loop end to end. Everything else in this design is designed, not built.

| Capability | Status | Evidence |
|---|---|---|
| Model behind a port, two adapters: `recorded` (default) and `claude` (live API), switched by `governance.ai.mode`, no silent fallback | Implemented | `ManifestDraftingModel`, `ApiExceptionHandler` returns 503 on model failure |
| Structured output with a verbatim citation per field; document treated as data | Implemented | `ClaudeManifestDraftingAdapter`, prompt `manifest-extract@1.0.0` |
| Deterministic guardrails: unknown field, missing or unfound citation, invalid value, duplicate | Implemented | `DraftGuardrails`; invented encryption claim removed in `client-reporting-portal` |
| Completeness and vendor-register questions raised before the gate | Implemented | `DraftManifestService`; VND-042 flagged in `market-data-ingest` |
| Second check on key fields: cited sentence must support the value; contradiction search; disputes flag, never change; result kept in evidence lineage; kill switch `governance.ai.verification.enabled` | Implemented | `KeyFieldVerification`, `CitationCheck`, port `CitationVerifier` with recorded and live adapters (prompt `citation-verify@1.0.0`); disputes the `market-data-ingest` classification, citing "Price data is classified internal." On the labelled set: 11 key fields checked, 1 wrong value caught, 0 missed, 0 false alarms. Recorded verdicts only: the live verifier must be evaluated on the 30-50 document set, with seeded wrong values, before its numbers mean anything |
| Field-by-field human review; finalise blocked until every AI proposal is decided; per-field provenance in `solution.yaml` | Implemented | `ManifestDraft`; `examples/outputs/portfolio-risk-service.solution.yaml` |
| Offline evaluation against hand-labelled manifests (precision, recall, unsupported claims) | Implemented, 4 documents | `examples/outputs/evaluation-report.json`: precision 0.962, recall 0.962, 1 unsupported claim removed. With 4 documents and 27 proposals these figures show that the method works, not how good the model is: one more error moves precision by about 4 points. Release thresholds are set and tested on the 30-50 document set in Phase 1 |
| Prompt-injection resistance | Shown with a recorded response only | `trade-surveillance-archive`; must be re-tested against the live model |
| Hand-off to the Design gate for a catalogue solution: four YAML rules with lifecycle and exception policy (Challenge 2), four outcomes, exceptions re-checked against the rule's policy, and a gate decision (Challenge 3), an evidence record with input hash, rule versions and bundle digest, exceptions considered, and manifest lineage (Challenge 4) | Implemented, Design gate only | `TollgateEvaluator`; `examples/rules/`; `examples/outputs/portfolio-risk-service.design-gate-evidence.json` |
| Signed, hash-chained, append-only evidence store; Release gate with scan evidence; exception workflow; ARB routing by risk tier; persistent drafts | Designed only | Drafts and evidence are held in memory; see [ADR 0004](../../docs/adr/0004-implement-challenge-5-with-a-design-gate-slice.md) |
| Enterprise-hosted model, access control and reviewer identity, monitoring dashboards, 30-50 document evaluation set, release thresholds in CI | Designed only | Phases 2-3 of the roadmap |

Validation: 83 automated tests, run on every pull request by the repository's CI workflow (`mvn -f "...\poc\pom.xml" clean verify`). They cover the guardrails, the review rules, the service with fakes, the web error mapping, an end-to-end run in recorded mode that asserts the evaluation baseline above, and the Design gate: every outcome path of the rule evaluator, the YAML rule loader against the released rule files, and exception validity (wrong approver, too long, older major version), the catalogue binding (unknown solution, reviewer not accountable), an end-to-end run from finalised manifest to evidence record compared with the recorded output, and the MCP server for AI assistants in both protocol versions. The `market-data-ingest` result is a deliberate example of a wrong value with a real citation: the citation check cannot catch it, so it is the case the second check exists for, and human review stays mandatory either way.

## Trade-offs

### Alternative designs

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| **Chosen**: LLM drafts manifest with citations; human confirms each field | Targets the weakest input; measurable; AI never decides | Needs reviewer time; depends on document quality | Chosen: clear purpose and full human control |
| **More advanced**: AI agent that reads code, infrastructure definitions, and documents, keeps the manifest continuously in sync, and proposes rule changes | Closes drift; less manual effort | Hard to evaluate; tool access widens attack surface; harder to oversee | Not now: revisit after the extraction capability proves reliable and controls for agent tool use are in place |
| **Different**: AI decides tollgate outcomes directly from documents | Fastest | Not explainable or reproducible; unacceptable for a control | Rejected |

### Key decision trade-offs

| Decision | Chosen | Rejected | Why |
|---|---|---|---|
| Output | Schema-constrained with citations | Free-text summary | Machine-checkable and verifiable against the source |
| Uncited fields | Dropped | Kept with low confidence | Prevents invented facts reaching the gate |
| Model hosting | Enterprise-approved environment | Public consumer service | Confidential content and data residency |
| Oversight | Per-field human confirmation | Spot checks | Facts drive control decisions |
| Wrong value with a real quote | Second check on key fields, which flags and never corrects | Same model asked twice; derive classification from cited data categories by rule; rely on the reviewer alone | Asking the same model again repeats its blind spot. A rule from data categories is more explainable but needs a category taxonomy owned by the Chief Data Officer; it is the next step once that exists. The reviewer alone was the gap this closes. Letting the check correct the value would replace one unverified answer with another |

Decision records: [ADR 0008, second check on key fields](../../docs/adr/0008-add-a-second-check-on-key-fields.md); [ADR 0004, proof of concept scope](../../docs/adr/0004-implement-challenge-5-with-a-design-gate-slice.md); [ADR 0005, model behind a port with recorded and live adapters](../../docs/adr/0005-put-the-drafting-model-behind-a-port-with-recorded-and-live-adapters.md).

## Risk and Mitigation

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|
| R1 | Wrong field confirmed by a busy reviewer | AI over-reliance | Medium | High | Citation shown next to each field; second check flags key fields whose quote does not support the value; release gate re-checks facts; assurance sampling | Solution architect; architecture assurance |
| R6 | Reviewers learn to ignore second-check flags because of false alarms | AI over-reliance | Medium | Medium | False-alarm rate is a release threshold; key fields only; reason and contradicting sentence shown, not just a flag | Platform team (India) |
| R2 | Confidential data leaves the approved environment | Data | Low | High | Enterprise-hosted model; no retention; access control | Platform team (India); CISO office |
| R3 | Prompt injection through document content | Security | Low | Medium | No tools; schema-only output; documents treated as data | Platform team (India) |
| R4 | Quality degrades after a model update | Model | Medium | Medium | Evaluation set run on every change; edit-rate monitoring | Platform team (India) |
| R5 | Teams stop writing design documents and rely on AI | Adoption | Low | Medium | Assistant only extracts; open questions push teams back to the document | Platform Architecture Lead |

## Success Metrics

Targets are illustrative.

| Metric | Type | Target | How measured | Owner (role) |
|---|---|---|---|---|
| Field precision on evaluation set | AI quality | At least 95% on key fields | Offline evaluation | Platform team (India) |
| Second check on key fields | AI quality | Catches at least 80% of seeded wrong values; false alarms on no more than 5% of right values | Offline evaluation with seeded errors | Platform team (India) |
| Human edit rate per field in production | AI quality (leading) | Below 10% and stable | Pull request diffs | Platform team (India) |
| Insufficient-information outcomes at Design gate | Outcome (lagging) | Down 50% for teams using the assistant | Evidence records | Platform Architecture Lead |
| Time to prepare a manifest | Speed | Down from hours to under 30 minutes | Team survey and timestamps | Platform Architecture Lead |

## Path to Implementation

### Phased Roadmap

Timeframes are indicative.

| Phase | Timeframe | Scope | Milestone (exit criterion) | Owner (role) | Dependencies |
|---|---|---|---|---|---|
| 1. Evaluate | 0-3 months | Evaluation set; prompt and schema; offline tests only | Thresholds met on evaluation set; compliance classification confirmed | Platform Architecture Lead; compliance | Manifest schema; approved model environment |
| 2. Pilot | 3-6 months | Pilot teams; drafts in pull requests; monitoring live | Edit rate within target for two months | Platform team (India) | Pilot teams on the paved road |
| 3. Scale and second use case | 6-12 months | All teams; start exception-review assistant evaluation | Insufficient-information reduction achieved | Global Head of Architecture | Evidence history (Challenge 4) |

### Paved Road

- **For teams**: one command or pull-request label generates the draft manifest with citations and questions.
- **For reviewers**: side-by-side view of field, citation, and confidence; confirm or edit per field.
- **Leaving the paved road**: teams may write the manifest by hand; the gate treats both identically.

### Developer Tooling

The manifest assistant is available where developers work, not only in the review page, through the MCP server of the proof of concept.

| Job | AI tool | Status |
|---|---|---|
| Draft `solution.yaml` from a design document, with a citation per value | MCP tool `draft_manifest`, used by the skill [`prepare-solution-manifest`](../../developer-kit/skills/prepare-solution-manifest/SKILL.md) | Built |
| Know which fields exist and what they accept | MCP tool `list_manifest_fields` | Built |
| Connect any MCP-capable assistant | Streamable HTTP endpoint `/mcp`, current and earlier protocol versions | Built |

**Guardrail.** The tool creates an unconfirmed draft; confirming each field stays in the review page with a named reviewer. The model's mode and prompt version stay on the draft and flow into the evidence. See [ADR 0006](../../docs/adr/0006-expose-governance-to-ai-assistants-through-a-read-only-mcp-server.md).

## What If Something Fails

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|
| Model unavailable | Request error | Teams write the manifest manually; gate unaffected | Restore service | Platform team (India) |
| Systematic wrong extraction | Edit-rate alert or assurance finding | Disable affected field extraction | Fix prompt or model; re-evaluate | Platform team (India) |
| Second check unavailable or raising too many false alarms | Request error; false-alarm rate in monitoring | Switch it off: key fields show "not checked", drafting and the gate continue | Fix prompt; re-evaluate against thresholds | Platform team (India) |
| AI-proposed field reaches gate unconfirmed | Gate rejects manifests with unconfirmed provenance | Insufficient-information on affected rules | Reviewer confirms | Solution architect |
| Data handling incident | Security monitoring | Kill switch disables the assistant | Incident process | CISO office |

## Conclusion

The assistant raises the quality of the tollgate's most fragile input while keeping every fact under human confirmation and every draft traceable. It strengthens Challenges 1 and 3 and uses Challenge 4's evidence for its own lineage and for the second use case. The first decision is to approve the evaluation thresholds and the model environment.
