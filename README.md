# Engineering-Led Architecture Governance: Case Study

A response to an architecture case study for a regulated, EU-supervised asset manager, written from the position of Head of Architecture, India. The goal: make architecture governance engineering-led, automated, and evidence-based, while keeping technology, data, security, risk, and regulatory controls intact.

All data is synthetic and all enterprise interfaces are mocks.

## Start here

1. **Read the design**: open `index.html` by double-click (it works offline). It renders the overview and all six challenge designs, a worked example, and the AI prompt log.
2. **See it run**: the proof of concept is in [`challenges/05-ai-architecture-intelligence/poc/`](challenges/05-ai-architecture-intelligence/poc/README.md).
3. **Check the decisions**: the significant choices, with their rejected alternatives, are in [`docs/adr/`](docs/adr/README.md).
4. **Try it from your AI assistant**: connect the governance MCP server and add the skills from [`developer-kit/`](developer-kit/README.md).

## What is in the repository

| Path | Content |
|---|---|
| [`challenges/00-overview/`](challenges/00-overview/solution-design.md) | How the six designs fit together: shared data model, operating model, team, effort and budget, time-zone working model |
| [`challenges/01-end-to-end-workflow/`](challenges/01-end-to-end-workflow/solution-design.md) | From coded rules to tollgate assessment to evidence |
| [`challenges/02-governance-as-code/`](challenges/02-governance-as-code/solution-design.md) | Standards as owned, versioned, tested YAML rules |
| [`challenges/03-tollgate-checks/`](challenges/03-tollgate-checks/solution-design.md) | Pass, fail, exception, and insufficient-information, with escalation |
| [`challenges/04-evidence-manual-review/`](challenges/04-evidence-manual-review/solution-design.md) | Traceable evidence, exceptions, and where people must decide |
| [`challenges/05-ai-architecture-intelligence/`](challenges/05-ai-architecture-intelligence/solution-design.md) | AI drafts the solution manifest with citations; humans confirm. Contains the proof of concept |
| [`challenges/06-transition-paths/`](challenges/06-transition-paths/solution-design.md) | Rule-checked migration waves from current to target state (bonus) |
| [`examples/trade-store.md`](examples/trade-store.md) | One project followed through Challenges 1 to 5 |
| [`examples/developer-tooling.md`](examples/developer-tooling.md) | The MCP server and skills used from an AI assistant, with real tool output |
| [`developer-kit/`](developer-kit/README.md) | MCP setup, tool catalogue, and five agent skills for delivery teams |
| [`.github/workflows/verify.yml`](.github/workflows/verify.yml) | CI on every pull request: the full PoC test suite, and a check that `index.html` is current |
| [`docs/demo-script.md`](docs/demo-script.md) | Walkthrough for the live demonstration |
| [`docs/ai-prompt-log.md`](docs/ai-prompt-log.md) | How AI assistants were used and how their output was validated |
| `docs/adr/` | Architecture decision records |

## What is built and what is designed

| Built (proof of concept) | Designed only |
|---|---|
| AI drafts `solution.yaml` from a design document, with a verbatim citation per field; deterministic guardrails remove unsupported claims; a named reviewer confirms, edits, or rejects every field | Enterprise-hosted model, reviewer identity and access control, monitoring dashboards |
| Offline evaluation against hand-labelled manifests (4 documents: a check of the method, not of model quality) | The 30 to 50 document evaluation set and release thresholds in CI |
| Design gate: four YAML rules (SEC-001, DATA-002, TPR-003, RES-004), four outcomes, gate decision, escalation routing, exception lookup with expiry | Release gate with scan evidence; exception workflow; ARB routing by risk tier |
| Evidence record with input hash, rule bundle and versions, per-rule results, and manifest lineage | Signing, hash chaining, append-only central store |
| MCP server for AI assistants (six read-and-advise tools, current and earlier protocol versions) and five agent skills | Authentication, audit logging, and one shared endpoint per environment; pull-request comments; status and dependency tools |
| | Challenge 1 pipeline template, Challenge 4 manual-review workflow, Challenge 6 transition-path method, second AI use case |

## Validation

- 73 automated tests run in recorded mode, with no network, on every pull request (`.github/workflows/verify.yml`) and locally: `mvn -f "challenges/05-ai-architecture-intelligence/poc/pom.xml" clean verify`. They cover the guardrails, the review rules, every outcome path of the rule evaluator, exception re-checks against each rule's policy, the service-catalogue binding, rule loading and lifecycle checks from the released YAML files, the MCP server in both protocol versions, and three end-to-end runs: drafting with evaluation, a finalised manifest through the Design gate to an evidence record that must match the recorded output, and an assistant drafting and pre-checking over MCP.
- Representative inputs and outputs are committed in `challenges/05-ai-architecture-intelligence/poc/examples/`.
- Where automation stops and people decide is set out in Challenge 4 and in each design's "What If Something Fails" section.

## Commands

Requires Java 21 and Maven 3.9 or later for the proof of concept, and `uv` to rebuild the site.

| Task | Command |
|---|---|
| Run the tests | `mvn -f "challenges/05-ai-architecture-intelligence/poc/pom.xml" clean verify` |
| Run the demo (recorded mode) | `mvn -f "challenges/05-ai-architecture-intelligence/poc/pom.xml" spring-boot:run`, then open http://localhost:8080 |
| Rebuild `index.html` from the Markdown designs | `uv run tools/build_site.py` |

## Use of AI assistants

AI assistants helped draft the designs and the code. Every substantive prompt, the decision it led to, the alternatives rejected, and how the output was checked are recorded in [`docs/ai-prompt-log.md`](docs/ai-prompt-log.md). The author reviewed every output and can explain each decision.
