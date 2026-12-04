# AI Prompt Log

The brief allows AI assistants but requires the write-up to state how they were used and how their outputs were validated. This log is that record. It lists every prompt that shaped the design, the proof of concept, a decision, or the presentation, and for each one gives the context, the request, the decision taken, the alternatives rejected and why, the result, and how it was checked.

Requests are recorded faithfully, edited only for spelling and clarity. Routine prompts with no design content (confirmations, assistant settings) are left out.

## How AI Was Used

**Role of the assistant.** Claude Code (Claude Opus 5.5) was used as a drafting and engineering partner: to set up the repository standards, draft the seven solution designs, implement and test the Challenge 5 proof of concept, prepare the demo, and apply the designs to a real open-source project.

**Decisions kept with the author.** The assistant was instructed to ask rather than assume on any choice the author would have to defend. The author made these decisions, marked "Chosen (author)" in the entries:

- Java 21, Spring Boot, and Maven for the proof of concept (PROMPT-003).
- Design and Release tollgates, checks inside each pipeline, evidence held centrally, and a risk-tiered Architecture Review Board (PROMPT-004).
- Rules in YAML with a JSON Schema, rule changes approved by control owners with global architecture, manifest drafting as the AI use case, and an on-premises-to-cloud move as the transition example (PROMPT-012).
- Challenge 5 as the proof of concept, with recorded responses as the default and no silent fallback to them (PROMPT-006).
- A review page rather than an API-only demo (PROMPT-009).

**How outputs were validated.**

| Output | Validation |
|---|---|
| Solution designs | Cross-checked against the brief's wording and evaluation criteria; the build script rejects any design that breaks the ten-section structure; worked examples checked by hand rule by rule; author review |
| Proof of concept | 19 automated tests passing in recorded mode; evaluation baseline (precision 0.962, recall 0.962) checked by hand against the labels; review page checked in a browser |
| Live AI mode | Compiles against the official SDK; a live run against the API is still to be verified by the author |
| Demo and worked example | Every demo step checked against the running application; repository facts traced to named files |

## At a Glance

IDs follow the order in which the prompts were given; PROMPT-012 was recorded after the event. Entries below are grouped by phase.

| ID | Phase | Topic | Key decision |
|---|---|---|---|
| PROMPT-001 | Setup | Context, practices, AI-use disclosure | One shared instruction file; skills for decision records, review, and prompt logging |
| PROMPT-002 | Setup | Design structure and presentation format | Ten fixed sections; Markdown source built into one offline page |
| PROMPT-003 | Setup | Section standards and implementation stack | One standard per section; Java 21, Spring Boot, Maven, hexagonal architecture |
| PROMPT-004 | Design | Challenge 1 workflow | Design and Release gates, in-pipeline checks, central evidence, risk-tiered ARB |
| PROMPT-005 | Design | Challenge 1 worked example | Five-step example producing pass, insufficient-information, and exception |
| PROMPT-012 | Design | Challenges 2 to 6 and the overview | YAML rules, four outcomes with fixed precedence, signed evidence, AI-drafted manifest, rule-checked transition states |
| PROMPT-007 | Design | Executive summaries | Each summary ends with a concrete decision request |
| PROMPT-008 | Design | Challenge 1 and 2 summaries | Each summary covers a distinct part of the design |
| PROMPT-006 | Proof of concept | Choice of PoC and model integration | Challenge 5; model behind one port with recorded and live adapters |
| PROMPT-009 | Proof of concept | Implementation | Deterministic guardrails after the model; human confirmation of every field |
| PROMPT-010 | Demonstration | Demo script | Scenario-led flow ending with evaluation and the decision request |
| PROMPT-011 | Demonstration | Worked example on a real project | Unknown facts left empty, so the gate blocks rather than invents a pass |

## Phase 1: Setup and Standards

### PROMPT-001: Establish role context, architecture practices, and AI-use disclosure

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** setup

**Context.** The repository held only the assignment brief and a summary of it. Before any design work, the assistant needed to know the audience, the seniority expected, and that AI use had to be disclosed, so that every later output is consistent.

**Ask.**
> Answers, designs, and suggestions must be pitched at the level of a Head of Architecture, India. First, add this context to the challenge, and add skills and an agent instruction file relevant to the architecture function. Most importantly, document every AI prompt used in this assignment, with context, ask, design decision, why this option and not another, and the answer. After all the solutions are designed, I will choose one to implement and present it as slides, which we will discuss later.

**Design decision.** Keep all shared context in one tool-neutral instruction file (`AGENTS.md`) that the Claude-specific file imports. Encode three practices of an architecture function as reusable skills: decision records, a leadership-level review, and prompt logging. Keep this log as a single Markdown file with a fixed template, adding a **Validation** field because the brief asks how AI outputs were checked. Use a phased plan in which the author, not the assistant, chooses the challenge to implement.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| One shared instruction file, imported by tool-specific files | Chosen | One source of truth; every assistant used follows the same rules, which matters because disclosure must cover all AI tools. |
| Separate context per assistant | Rejected | Copies drift apart, and the disclosure would become inconsistent across tools. |
| Single Markdown log with a fixed template | Chosen | Readable as is, version-controlled, and easy to cite from the slides. |
| Structured JSON or YAML log | Rejected | Harder for a reader to scan and adds no value at this volume. |
| Automatic capture of raw prompts | Rejected | Records the request but not the decision and reasoning, and works for only one tool. |
| Skills for decision records, architecture review, and prompt logging | Chosen | Each mirrors a real architecture-function practice and maps to an evaluation criterion: decisions as code, review before release, traceable evidence. |
| One skill per challenge | Rejected | Challenge content belongs in design documents, not procedures; it would add maintenance without improving outputs. |

**Answer.** Created [`AGENTS.md`](../AGENTS.md) (audience, leadership framing, regulatory frame, constraints, phased plan, disclosure rule), updated [`CLAUDE.md`](../CLAUDE.md) to import it, added the skills [`log-prompt`](../.claude/skills/log-prompt/SKILL.md), [`architecture-decision`](../.claude/skills/architecture-decision/SKILL.md), and [`architecture-review`](../.claude/skills/architecture-review/SKILL.md), and created this log.

**Validation.** Deliverables, challenges, and evaluation criteria in `AGENTS.md` were cross-checked against the brief. Regulatory references are kept at the level of principle to avoid unsupported citations. The author reviewed the log for audience fit and set the audience as the India Head and the Global Head of Architecture.

### PROMPT-002: Define the solution design structure and presentation format

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** all (structure), presentation

**Context.** The six challenges needed a consistent home and shape before any design content was written, so readers can compare challenges side by side and the walkthrough can use the same material. The assistant was told to ask rather than assume on any open choice; the decisions below were confirmed by the author through a short set of questions.

**Ask.**
> Create a folder for each challenge and move on to solution design based on the brief. Structure every solution as: Challenge, Solution Summary, Solution Design, Trade-offs, Risk and Mitigation, Success Metrics, Path to Implementation with a paved roadmap, What If Something Fails, and Conclusion. Add AI skills accordingly so the agent can use them. If any suggestion is unclear, do not assume; ask and get my answer.
>
> For the conceptual design, each challenge must explain the approach, inputs, outputs, and assumptions and limitations; a small example should be enough rather than a full project. Present everything in one `index.html` with each section as a sub-section and an executive summary per challenge, embedding the Markdown so there is no double work.

**Design decision.**
- One folder per challenge under `challenges/` (plus `00-overview`), each with a `solution-design.md`; the chosen PoC lives beside its design.
- Ten fixed sections: Executive Summary first, then the nine requested sections. Solution Design always contains Approach, Inputs, Outputs, and Assumptions and Limitations, mirroring the brief's wording for the conceptual design.
- Path to Implementation has two parts: a phased roadmap with owners and milestones, and a paved road (the default, pre-approved path that makes compliance the easy route for delivery teams).
- Small synthetic examples that reuse the same IDs across challenges, instead of a fictional project, to make the rule-to-check-to-evidence integration visible.
- Markdown is the single source; a small build script generates one offline `index.html` and rejects any design that breaks the section structure. Diagrams use Mermaid, vendored at a pinned version.
- A `solution-design` skill encodes the structure and the ask-before-assuming rule.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Challenge folders at repository root | Chosen | Readers see the six challenges first, and each PoC sits next to its design. |
| Designs under `docs/design/`, PoC in a separate folder | Rejected | Splits each challenge across two places and hides the main content. |
| Small linked examples | Chosen | Concrete enough to show inputs and outputs, and the shared IDs show integration without the overhead of a project narrative. |
| One fictional project across all challenges | Rejected | More effort, and a larger surface for challenge on details that are not being assessed. |
| Markdown source, built to one offline HTML page | Chosen | No double work; opens with a double-click during the live demo with no server or network dependency. |
| Browser renders the Markdown at runtime | Rejected | Browsers block reading local files, so the demo would depend on a running local server. |
| Hand-written HTML only | Rejected | Harder to edit and review, and the challenge folders would hold no design file. |
| Build script validates the section structure | Chosen | The structure is a standard applied as code: a small, live example of the governance-as-code idea within the case study itself. |

**Answer.** Created [`challenges/`](../challenges/) with seven design skeletons quoting the brief's text for each challenge, [`tools/build_site.py`](../tools/build_site.py), the generated [`index.html`](../index.html), the pinned Mermaid library in [`vendor/mermaid/`](../vendor/mermaid/), and the [`solution-design`](../.claude/skills/solution-design/SKILL.md) skill.

**Validation.** The build ran and passed the structure check for all seven files. The page was opened in a browser: challenge navigation and section deep links worked, a test Mermaid diagram rendered offline, and the console showed no errors. Challenge text in each skeleton was copied verbatim from the brief.

### PROMPT-003: Section-level design standards and the implementation stack

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** all (design standards), implementation

**Context.** The ten-section structure existed, but nothing defined what good looks like inside each section, so quality would vary between challenges. The implementation technology was also still open. The author confirmed three choices when asked: where the comparison with alternative designs belongs, the Java version, and the build tool.

**Ask.**
> Add skills for each of the sections. The conceptual design should explain the approach, evaluate it against better designs for trade-offs, and give an example with inputs, outputs, assumptions, and limitations. For implementation, use Java and Spring Boot, with clean design and SOLID principles.

**Design decision.**
- One skill per section, each defining purpose, required content, table format, and quality checks. The `solution-design` skill orchestrates them instead of duplicating their guidance.
- The comparison against better designs lives in **Trade-offs**: at least two genuine alternatives, one of them more advanced, each with the reason it is not chosen now and the trigger to revisit. Solution Design explains only the chosen approach.
- Every section has an explicit standard, for example the fail-safe principle in What If Something Fails ("automation failure never results in a silent pass") and balanced speed, control, and adoption measures in Success Metrics.
- Implementation stack: Java 21 LTS, Spring Boot 4.x, Maven, with hexagonal (ports and adapters) architecture. A `poc-java-implementation` skill maps each SOLID principle to a concrete rule for the PoC.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Comparison with alternative designs in the Trade-offs section | Chosen | Keeps Solution Design focused on the chosen approach and avoids two sections repeating the same comparison. |
| A new "Alternatives Considered" sub-part in Solution Design | Rejected | Overlaps with Trade-offs and makes the design longer without adding information. |
| One skill per section, orchestrated by `solution-design` | Chosen | Each standard is defined once and reused across all six challenges. |
| One large skill covering every section | Rejected | Harder to maintain, and per-section guidance would be diluted. |
| Java 21 LTS | Chosen (author) | The most widely deployed LTS in regulated enterprise estates today, with the records and sealed types the domain model needs. |
| Java 25 LTS | Rejected | Newer, but adds nothing the PoC needs and is less representative of a typical enterprise runtime. |
| Maven | Chosen (author) | The common build tool in enterprise Java; a declarative `pom.xml` is easy for reviewers to read. |
| Gradle | Rejected | Faster and more flexible, but the build script is code, which makes review slightly harder. |
| Hexagonal architecture | Chosen | Governance logic stays in plain Java, testable without the framework, and inputs and outputs are swappable adapters: clean design and SOLID in a visible form. |
| Classic layered controller, service, repository | Rejected | Couples rule logic to the framework and persistence, making the core harder to test and explain in isolation. |

**Answer.** Added ten section skills (`section-executive-summary` to `section-conclusion`) and [`poc-java-implementation`](../.claude/skills/poc-java-implementation/SKILL.md) under `.claude/skills/`, and rewrote [`solution-design`](../.claude/skills/solution-design/SKILL.md) to orchestrate them.

**Validation.** Section requirements were cross-checked against the brief's wording for the conceptual design and against the evaluation criteria. The local toolchain was confirmed: Java 21 and Maven 3.9 are installed, and Spring Boot 4.x is current on Maven Central.

## Phase 2: Solution Design

### PROMPT-004: Challenge 1, end-to-end workflow design

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 1

**Context.** The author chose to design the challenges one at a time in numeric order, so Challenge 1 sets the frame that Challenges 2 to 4 detail. Before writing, the assistant asked the author to decide the four choices that define the workflow.

**Ask.**
> Let us go through the challenges one by one, in numeric order.
>
> Decisions for Challenge 1: run the assessment at a Design gate and a Release gate; run the checks inside each delivery pipeline, but store the evidence in the central architecture governance repository in a specified format; assess a solution manifest enriched with enterprise data; and use a risk-tiered model where the Architecture Review Board reviews only by exception.

**Design decision.** A six-stage workflow (codify, declare, enrich, assess, evidence, decide and escalate), where each stage hands the next a versioned, identifiable artefact: rule bundle version, manifest commit, input hash, per-rule outcome, evidence ID, approval record. Because the checks run inside team pipelines, the design adds integrity controls: a centrally owned pipeline step that teams cannot edit, a centrally set rule bundle version, signed evidence records, a deployment check that requires valid evidence, and reconciliation of deployments against evidence. Automation failure never results in a silent pass; emergency fixes use an explicit break-glass route with retrospective assessment.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Design and Release gates | Chosen (author) | Catches architectural issues before build and confirms implemented controls before production, with only two gates for teams to learn. |
| Continuous checks with a single Release gate | Rejected | Faster feedback, but leaves the design stage only implicitly governed. |
| Checks inside each pipeline, evidence centralised | Chosen (author) | Feedback stays in the engineer's workflow with no central runtime dependency, while auditors still get one complete evidence store. |
| Central assessment engine called by every pipeline | Rejected | Stronger integrity by default, but a critical shared dependency; the chosen option closes the integrity gap through template ownership, signing, and reconciliation. |
| Central policy service with continuous compliance and an architecture knowledge graph | Not now | The most advanced option; revisit once rule coverage and enterprise data quality are proven. Documented as the advanced alternative in Trade-offs. |
| Manifest enriched with enterprise data | Chosen (author) | Team-owned and versioned, cross-checked against systems of record. |
| Risk-tiered ARB, by exception | Chosen (author) | Moves scarce expert time to decisions that need judgement while keeping a human gate for high-risk solutions. |
| ARB reviews every solution | Rejected | Lowest change risk but little speed gain, which misses the brief's goal. |

**Answer.** Wrote [Challenge 1](../challenges/01-end-to-end-workflow/solution-design.md) with all ten sections: a workflow diagram, a synthetic manifest and evidence record that share rule IDs with later challenges, three alternative designs, seven risks, five metrics, a three-phase roadmap with the India and global operating model, the paved road, and seven failure scenarios.

**Validation.** The structure check passed in the build, and the page rendered in a browser with no console errors. The design was reviewed against the brief's ask: coded requirements, tollgate assessment, evidence, and how the stages connect. Rule ownership (global architecture and control functions own rules; the India team engineers and runs the platform) was confirmed by the author.

### PROMPT-005: Challenge 1, worked example for the manifest and rules

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 1

**Context.** The author found the solution manifest and the rules unclear in the first Challenge 1 draft: it showed a manifest and an evidence record, but not what the manifest is, what each field means, what the rules check, or how each outcome was reached.

**Ask.**
> We need to add a sample example; the `solution.yaml` and the rules are a bit unclear.

**Design decision.** A five-step worked example inside the existing Inputs and Outputs sub-sections: (1) what `solution.yaml` is, who maintains it, and when, with every field commented; (2) the four rules in plain language, each with owner, applicability, and the conditions for pass, fail, and insufficient-information, plus how an exception overrides a fail; (3) the enrichment facts; (4) a rule-by-rule evaluation table ending with the gate decision; (5) the resulting evidence record. The example deliberately produces three different outcomes so the reader sees the logic, not only a clean pass. Two inconsistencies in the first draft were fixed: the manifest lacked the encryption field that SEC-001 checks, and an expired vendor assessment had been mapped to insufficient-information although by the rule's own definition it is a fail.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Rules in plain language with explicit pass, fail, and insufficient-information conditions | Chosen | Clear to a non-technical reader and does not pre-empt the rule format decided in Challenge 2. |
| Rules in a machine-readable format (YAML or a policy language) | Rejected for Challenge 1 | Would commit to a format before the Challenge 2 decision and add syntax the reader must decode. |
| Worked example inside Inputs and Outputs | Chosen | Keeps the agreed section structure; the example follows the data from input to output. |
| A separate "Worked Example" section | Rejected | Would break the fixed ten-section structure used across all challenges. |

**Answer.** Updated [Challenge 1](../challenges/01-end-to-end-workflow/solution-design.md) with the five-step worked example and a note on how the same rules behave at the Release gate.

**Validation.** Each outcome was checked by hand against the rule table and the manifest values; the evidence record matches the evaluation table. The build passed its structure check, and the page rendered with no console errors.

### PROMPT-012: Designs for Challenges 2 to 6 and the overview

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** overview, 2, 3, 4, 5, 6

**Context.** Recorded after the event: this work took place between PROMPT-005 and PROMPT-006. Challenge 1 and its worked example were complete. The remaining designs had to follow the fixed ten-section structure and reuse the Challenge 1 identifiers (SOL-0042, SEC-001 to RES-004, EXC-0007, EVD-2026-000123) so the integration stays visible. The assistant asked the author four questions that each design depended on.

**Ask.**
> Design the remaining challenges and the overview. Rules are written in YAML with a JSON Schema. Rule changes are approved by the control owners together with global architecture. The AI use case is drafting the solution manifest from a design document. The transition example is an on-premises application moving to the cloud.

**Design decision.**
- **Challenge 2.** Rules are YAML files checked against a JSON Schema, using a small set of operators. Each rule, and the rule bundle as a whole, carries its own semantic version, and every rule comes with its own test cases. Control owners and global architecture approve rule changes through code-owner review; the India team engineers the rules and proposes changes.
- **Challenge 3.** Each rule produces one of four outcomes, or not-applicable. The gate decision follows a fixed order: fail, then insufficient-information, then high-risk tier, then exception, then pass. An escalation matrix names who decides each case. Missing information never results in a pass.
- **Challenge 4.** Evidence is kept as four linked JSON record types (run, result, exception, decision) in an append-only repository that is signed and hash-chained. A table lists where automation falls short and which manual review covers each gap.
- **Challenge 5.** An AI assistant drafts the manifest from the design document, cites the document for every value, and a person confirms each field. The design covers evaluation, lineage, monitoring, and a kill switch, and places the capability in the EU AI Act limited-risk category, subject to confirmation by compliance. A second use case, an exception-review assistant, is outlined.
- **Challenge 6.** The transition from on-premises to cloud is built as a dependency graph that records how confident each dependency is (applications APP-A to APP-C, database DB-1). Each intermediate state is checked against the governance rules, and migration waves are sequenced only after a person validates them.
- **Overview.** It shows the shared data model linking rule ID and version, check result, and evidence record, and the operating model between the India team, global architecture at headquarters, and the control functions.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| YAML rules with JSON Schema (Challenge 2) | Chosen (author) | Control owners can read and approve the rules they own; easy to validate and test. |
| Rules as code classes inside the checking application | Rejected | Every change needs a developer and a release, and owners cannot read their own rules. |
| Four outcomes with a fixed precedence (Challenge 3) | Chosen | Keeps missing facts apart from cases that need judgement, so each is routed to the right person and measured separately. |
| Three outcomes only (pass, fail, manual review) | Rejected | Merges insufficient-information with exception, losing the routing; the brief also asks for all four. |
| Signed, append-only JSON evidence records (Challenge 4) | Chosen | Tamper-evident and queryable, and auditors can read them. |
| Pipeline logs and ticket comments as evidence | Rejected | Scattered and mutable, so they fail traceability. |
| AI drafts the manifest and a person confirms it (Challenge 5) | Chosen (author) | Targets the weakest input to the gate, can be measured, and AI never decides. |
| AI decides tollgate outcomes directly from documents | Rejected | Not explainable or reproducible, so unacceptable for a control. |
| Dependency graph with rule-checked intermediate states (Challenge 6) | Chosen | Reuses the governance rules and makes uncertainty visible. |
| Expert workshops and spreadsheets as the main method | Rejected | Hidden dependencies are missed, and intermediate states are not checked. Workshops stay as a validation step. |

**Answer.** Wrote the ten-section designs for the [overview](../challenges/00-overview/solution-design.md), [Challenge 2](../challenges/02-governance-as-code/solution-design.md), [Challenge 3](../challenges/03-tollgate-checks/solution-design.md), [Challenge 4](../challenges/04-evidence-manual-review/solution-design.md), [Challenge 5](../challenges/05-ai-architecture-intelligence/solution-design.md), and [Challenge 6](../challenges/06-transition-paths/solution-design.md).

**Validation.** The build passed its section-structure check for all seven designs, and every Mermaid diagram rendered without console errors. Identifiers and rule versions were cross-checked against Challenge 1. Later revisions are recorded in PROMPT-007 and PROMPT-008. Design content: pending author review.

### PROMPT-007: Executive summaries end with a clear decision request

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** all designs

**Context.** All seven Executive Summaries covered problem, answer, outcome, and risk, but none said what decision was expected of the reader. The overview summary also lacked its main-risk sentence, and its Conclusion still named PoC selection as the next step although Challenge 5 had been chosen.

**Ask.**
> Review the executive summary of the challenges in the Markdown files; we need to enhance it to define a conclusive ask to the audience.

**Design decision.** Each Executive Summary ends with a separate **Ask** paragraph that names a concrete decision or commitment, the role that gives it, and the time frame, taken from Phase 1 of that design's Path to Implementation. The overview gained its main-risk sentence (rule ownership by control functions), and its Conclusion now points to the overview Ask. The `section-executive-summary` skill requires the Ask, so later revisions keep it.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| One decision-led Ask per design, taken from its Phase 1 roadmap | Chosen | Each ask is already supported by the design (owners, timeframes, exit tests), so it can be approved as written and defended. |
| A single ask in the overview only | Rejected | A reader of one challenge, for example the AI design, would still not know what is asked of them. |
| Generic closing line ("seek feedback and sponsorship") | Rejected | It names no decision, owner, or date, so it cannot be approved or tracked. |

**Answer.** Updated the Executive Summary in all seven designs, from the [overview](../challenges/00-overview/solution-design.md) to [Challenge 6](../challenges/06-transition-paths/solution-design.md), and the [section skill](../.claude/skills/section-executive-summary/SKILL.md).

**Validation.** Each ask was checked against the Phase 1 row of its own roadmap, so no ask commits to anything the design does not contain. The build passed its structure check for all seven designs. Wording reviewed by the author.

### PROMPT-008: Remove duplication between the Challenge 1 and Challenge 2 executive summaries

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 1, 2

**Context.** The author found that the Challenge 1 and Challenge 2 summaries repeated each other: both opened with "governance lives in documents and is inconsistent", Challenge 1 re-described the whole pipeline already covered by the overview, and both claimed traceability to the rule version.

**Ask.**
> Challenge 1 and Challenge 2 executive summaries can be better; they duplicate a lot of content.

**Design decision.** Each summary covers a different part of the design. Challenge 1 covers the route from a standard to production and who decides at each step, and points to Challenges 2 to 4 instead of describing them. Challenge 2 covers the rule as a controlled asset: what a rule states, how it changes, and who has authority over it.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Each summary covers a distinct part and cross-references the others | Chosen | Each summary gives new information, and the integration is shown by reference rather than repetition. |
| Merge Challenges 1 and 2 into one summary | Rejected | The brief lists them as separate challenges, and each design needs its own Executive Summary. |
| Keep the content and only shorten the sentences | Rejected | Both summaries would still state the same problem and the same claim. |

**Answer.** Rewrote the Executive Summary in [Challenge 1](../challenges/01-end-to-end-workflow/solution-design.md) and [Challenge 2](../challenges/02-governance-as-code/solution-design.md).

**Validation.** Outcome figures (at least 80% less time to a decision; under two weeks from an approved standard change to a released rule) and risk mitigations were checked against each design's own Success Metrics and Risk and Mitigation tables. The build passed its structure check.

## Phase 3: Proof of Concept

### PROMPT-006: Choice of proof of concept and AI model integration

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 5 (implementation)

**Context.** With all seven designs complete, the author needed to choose which challenge to implement. The assistant had recommended Challenge 3; the author preferred Challenge 5 and asked for a comparison, then asked how the AI model should be hosted for a demo.

**Ask.**
> I was thinking of Challenge 5, AI and architecture intelligence. Can you compare Challenges 3 and 5?
>
> Can we mock the model hosting and AI responses, since it is a demo? Or can I use the Claude API? Perhaps build it with the Claude API, with a feature flag to use mocked responses if the API does not work.

**Design decision.** Implement Challenge 5, the design-document-to-manifest assistant. The model sits behind a port with two adapters: a live adapter using the official Anthropic Java SDK (Claude Opus 5.5, output constrained to the manifest schema) and a recorded-response adapter for tests and as the demo default. A configuration flag selects the adapter, so anyone can run the PoC without credentials. If the live API fails, the error is shown and the presenter switches the flag; there is no silent automatic fallback. Every draft records which mode produced it. Only synthetic design documents are sent to the API; production use would require an enterprise-approved, in-region model environment.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Implement Challenge 5 | Chosen (author) | The designs already show governance depth through worked examples; a running AI capability with measured evaluation and human confirmation adds the most new evidence, and AI adoption is a leadership priority. |
| Implement Challenge 3 | Rejected | Lowest demo risk and fully deterministic, but largely repeats what the written design already shows. |
| Live Claude API with a recorded-response adapter behind one port | Chosen | Shows a real model working, keeps tests deterministic and offline, and demonstrates vendor neutrality: changing the model is a configuration change. |
| Mocked responses only | Rejected | Safe, but cannot show real model behaviour or a real evaluation run. |
| Local open-weight model | Rejected | Works offline, but lower extraction quality and more setup on the demo machine. |
| Manual switch to recorded mode on failure | Chosen (author) | Consistent with the design's fail-safe principle: no silent substitution of results. |
| Automatic labelled fallback | Rejected | Smoother demo, but one more behaviour to explain and test. |
| Recorded mode as default | Chosen (author) | Reviewers can clone and run with no key; live mode is switched on for the demonstration. |

**Answer.** The comparison and recommendation were given in the conversation; implementation followed in PROMPT-009.

**Validation.** The model identifier and SDK usage were taken from the current Claude API reference. The comparison was checked against the brief's evaluation criteria.

### PROMPT-009: Challenge 5 proof of concept implementation

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 5 (implementation)

**Context.** The assistant was implementing the Challenge 5 PoC: an AI drafts `solution.yaml` from a design document, and a human confirms it. The assistant asked whether reviewers should interact only through the REST API or also through a page. The author chose a page.

**Ask.**
> A simple review page, which is better for the demo.

**Design decision.** The PoC is a Spring Boot application in hexagonal form, following the `poc-java-implementation` skill.
- **Model.** It sits behind one port, with a recorded adapter (the default) and a live Claude adapter that uses structured output.
- **Guardrails.** Deterministic code checks every proposal: the field must be known, the citation must appear verbatim in the document, and the value must be allowed. A deterministic check, not the model, raises completeness and vendor-register questions.
- **Review.** The review refuses to finalise while any AI proposal is unreviewed, and records per field whether a value was confirmed, edited, or entered by a person.
- **Page.** One static page with no build step lets the reviewer work field by field, highlights citations in the document, and runs the evaluation.
- **Examples.** Four synthetic documents each demonstrate one behaviour: a clean extraction, an invented claim removed by the guardrails, a wrong value with a real citation that only a human catches, and an injected instruction that is ignored.
- **Fallback.** Server-side model fallback is enabled in live mode, and the model that answered is recorded in provenance.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Simple static review page served by the application | Chosen (author) | The human decision point is visible in the demo, with no front-end build or extra stack. |
| REST API only, demonstrated with scripted calls | Rejected | Proves the behaviour, but the human review step is invisible in a live demo. |
| Separate front-end application (for example React) | Rejected | More to build, run, and explain, and no added governance evidence. |
| Deterministic guardrails after the model | Chosen | Removes invented facts by checking them, without depending on the model's honesty; explainable to control functions. |
| A second model to judge the first | Rejected | Adds cost and another non-deterministic component to validate; deferred to the design's advanced alternative. |
| Include a wrong-but-cited example in the recorded set | Chosen | Shows honestly what guardrails cannot catch, which is why human confirmation is mandatory. |

**Answer.** Added the PoC in [`challenges/05-ai-architecture-intelligence/poc/`](../challenges/05-ai-architecture-intelligence/poc/README.md): domain, use cases, adapters, review page, synthetic documents, labels, recorded responses, and captured outputs (`examples/outputs/`). Updated the [Challenge 5 design](../challenges/05-ai-architecture-intelligence/solution-design.md) with an implemented-versus-designed table.

**Validation.** `mvn clean verify` ran 19 tests, all passing. They cover the guardrails, the review rules, the service with test doubles, the HTTP error mapping, and an end-to-end run in recorded mode. The review page was checked in a browser: the draft, removed proposals, open questions, and evaluation all rendered. The recorded baseline is precision 0.962, recall 0.962, and 1 unsupported claim removed out of 27 proposals, checked by hand against the labels. Live mode compiles against the Anthropic Java SDK but has not yet been run against the API; live behaviour, including prompt-injection resistance, is pending author verification.

## Phase 4: Demonstration

### PROMPT-010: Demo script for the proof of concept

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 5 (demonstration)

**Context.** The Challenge 5 PoC was complete and tested. The author needed a way to present it live.

**Ask.**
> How do I demo this? What are the opening points, and then the flow?

**Design decision.** The demo opens with three points before any screen is shown:
1. The problem is the input to the tollgate, not the rules.
2. The AI drafts, code verifies, and a named person decides.
3. Trust comes from evidence and measurement.

The flow then shows one behaviour per synthetic document, in rising order of risk: a normal draft that is reviewed and finalised, an invented fact the guardrails remove, a wrong but cited value that only a human catches, and a manipulated document. It then runs the evaluation and closes with what is implemented versus designed, the operating model, and the Ask from the Challenge 5 design. The evaluation step deliberately points out that classification was correct in only 3 of 4 documents, below the design's release threshold of at least 95% on key fields, so the gate would hold the model back from a pilot. The live-model step is optional and placed late, so a failure still demonstrates the no-silent-fallback control.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Scenario-led flow, one behaviour per document, ending with evaluation and the Ask | Chosen | Each step makes one governance point that can be probed, and the close ties the demo to a decision. |
| Feature tour of the screen (buttons, then API, then code) | Rejected | Shows the tool but not the controls or the reasoning; reads as individual-contributor work. |
| Lead with the live model | Rejected | Highest failure risk at the moment of first impression; the recorded run already shows the full behaviour. |
| Present only the headline evaluation figures | Rejected | 0.962 overall hides the classification miss; showing it demonstrates that the threshold gate works and builds credibility. |

**Answer.** Wrote [docs/demo-script.md](demo-script.md): preparation, the opening, a seven-step flow with timings and talking points, and answers to likely questions.

**Validation.** Every behaviour in the script was checked against the running application and the captured outputs in `examples/outputs/`. The 95% threshold and the Ask were taken from the Challenge 5 design. Timings and wording: pending author rehearsal.

### PROMPT-011: Worked example applying Challenges 1 to 5 to a real engineering project

- **Date:** 2026-12-04
- **Assistant:** Claude Code, Claude Opus 5.5
- **Challenge(s):** 1 to 5, presentation

**Context.** The designs used only small synthetic examples. The author wanted to show how a real engineering project would go through the designed workflow, using their public trade-store repository: a Java 21 and Spring Boot service with Kafka, PostgreSQL, and MongoDB.

**Ask.**
> Read https://github.com/jabhijeet/trade-store: how would this project follow what we have done in Challenges 1 to 5? What are the changes on the architecture side for the India Head of Architecture, and what are the changes on the engineering side for implementation? Add the example at the bottom of `index.html`.

**Design decision.** The example uses the existing rules and IDs (bundle `governance-rules@1.4.0`, SEC-001 to RES-004) and adds no project-specific rules. The repository's missing hosting, classification, encryption, and recovery facts are left empty, so the Design gate returns insufficient-information and blocks, rather than the example inventing a pass. Two good practices found in the repository become candidate rules (SEC-005, SEC-006) for the CISO to approve. The example is a free-form Markdown file in `examples/`, rendered as the last page of `index.html` by the build script.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Leave unknown facts empty and show a blocked gate with escalations | Chosen | Shows the insufficient-information outcome and the human decision points on a real project, which is the core control argument. |
| Fill in plausible values so the example passes | Rejected | It would hide the gaps the repository actually has and contradict the rule that missing information never passes. |
| Add the example as an eighth solution design | Rejected | The ten-section structure fits a design, not a walkthrough. |
| Edit `index.html` directly | Rejected | The page is generated; a hand edit is lost at the next build. |

**Answer.** Added [examples/trade-store.md](../examples/trade-store.md): the repository's governance-relevant facts, the five steps (AI draft, confirmed manifest, rules, Design gate result, evidence record), architecture-side and engineering-side changes, and limitations. Extended `tools/build_site.py` to render `examples/*.md` after the designs.

**Validation.** Repository facts were taken from the README, `docs/architecture.md`, `pom.xml`, `application.yml`, `compose.yml`, and the CI workflow files; the Java source was not reviewed, and the example says so. Rule IDs, versions, and the evidence format were checked against Challenges 1 to 4. The build passed. Assumed values (risk tier, classification): pending author review.
