# AI Prompt Log

The brief allows AI assistants but asks how they were used and how their output was checked. This log answers both. It records each request that shaped the design, the proof of concept, or the presentation, the decision that followed, the options turned down, and how the result was checked. Routine prompts are left out. Each ask keeps the author's meaning and is edited for clarity; nothing is added to it.

## Summary

**How AI was used.** One assistant, Claude Code (Claude Opus 5.5), worked as a drafting and engineering partner. It drafted the seven solution designs, built and tested the Challenge 5 proof of concept, prepared the demo, applied the designs to a real engineering project, and later reviewed the whole repository against the brief, closing the gaps the review found.

**What stayed with the author.** The assistant was told to ask, not assume, on any choice the author would have to defend. The author decided:

| Decision | Entry |
|---|---|
| Two tollgates (Design and Release), checks inside each delivery pipeline, evidence held centrally, review board by exception for high-risk solutions only | 004 |
| Rules written as readable files, approved by control owners together with global architecture | 006 |
| AI drafts the solution manifest; a named person confirms every value | 009 |
| On-premises-to-cloud move as the transition example | 010 |
| Challenge 5 as the proof of concept; no silent fallback when the AI service fails | 014 |
| Java 21, Spring Boot, and Maven as the stack; a review page for the demo | 003, 015 |
| Close every gap the review found, including a Design gate in the proof of concept, delivered as a reviewable change | 018 |
| A costed team plan, phased funding, and a time-zone working model | 019 |
| Governance in the developer's AI assistant: a working MCP server and agent skills | 020 |
| An independent code and architecture review of both changes, with every finding fixed before the demo | 021 |
| A second check on key AI-proposed fields, catching a wrong reading of a real quote | 022 |

**How output was checked.**

| Output | Check |
|---|---|
| Solution designs | Cross-checked against the brief and its evaluation criteria; worked examples checked rule by rule by hand; the build rejects any design that breaks the agreed structure; author review |
| Proof of concept | 19 automated tests pass; evaluation results (precision and recall 0.962) checked by hand against labelled answers; review page checked in a browser. After the Design gate (018), the MCP server (020), and the review fixes (021), the suite has 73 tests; all pass in the CI build on GitHub (021) |
| Demo and worked example | Each demo step checked against the running application; every fact about the real project traced to a named file |

**Still open.**

- The live AI mode has not been run against the service; only the recorded mode is verified.
- Assumed values in the real-project example (risk tier, data classification) need the author's confirmation.
- Demo timings need a rehearsal.
- The full Maven test run now happens in CI on every pull request (021); the author should also run it once locally on Windows.
- The decision records in `docs/adr/` are Proposed until the author accepts them.
- Budget rates in 019 are planning assumptions, to be replaced with internal rates.

## At a Glance

| ID | Phase | Topic | Decision |
|---|---|---|---|
| 001 | Setup | Audience and AI disclosure | One shared instruction set for every assistant; every substantive prompt logged |
| 002 | Setup | Design structure | Ten fixed sections per challenge; one offline page for the walkthrough |
| 003 | Setup | Quality bar and stack | A written standard per section; Java 21, Spring Boot, Maven |
| 004 | Design | Challenge 1 workflow | Two tollgates, checks in pipelines, central evidence, review board by exception |
| 005 | Design | Challenge 1 worked example | One example that produces pass, insufficient-information, and exception |
| 006 | Design | Challenge 2 governance as code | Readable, versioned rules approved by control owners with global architecture |
| 007 | Design | Challenge 3 tollgate checks | Four outcomes in a fixed order; missing information never passes |
| 008 | Design | Challenge 4 evidence and manual review | Signed, append-only records; named human review for each automation gap |
| 009 | Design | Challenge 5 AI capability | AI drafts the manifest with sources; a person confirms every value |
| 010 | Design | Challenge 6 transition paths | Dependency map; every intermediate state checked against the same rules |
| 011 | Design | Overview | One data model links rules, checks, and evidence; clear India and global roles |
| 012 | Design | Executive summaries | Each ends with a concrete decision request |
| 013 | Design | Challenge 1 and 2 summaries | Each covers a different part of the design |
| 014 | Proof of concept | Which challenge to build | Challenge 5, with a recorded mode and a live mode |
| 015 | Proof of concept | Build | Code checks the AI; a person confirms every value |
| 016 | Demonstration | Demo script | Scenario-led, ending with the evaluation and the decision request |
| 017 | Demonstration | Real-project example | Unknown facts left empty, so the gate blocks instead of passing |
| 018 | Review | Gaps against the brief | Fix stale text; add README and decision records; extend the proof of concept to a Design gate with evidence |
| 019 | Review | Team, effort, and budget | Engineering in Pune, decisions in Frankfurt; funded phase by phase; asynchronous by default |
| 020 | Review | Developer tooling | Read-only MCP server over the gate's own engine, five agent skills, a worked example |
| 021 | Review | Independent review of the changes | Gate keyed on catalogue solutions; exceptions re-checked against each rule; reproducible evidence; tests run in CI |
| 022 | Build | Second check on key fields | Separate entailment check on hosting and classification; disputes flag, never correct; caught and false-alarm rates reported |

## Phase 1: Setup

### PROMPT-001: Audience, working practices, and AI disclosure

*2026-12-04 · Claude Code, Claude Opus 5.5 · Setup*

**Context.** The repository held only the brief. Before any design work, the audience, the expected seniority, and the disclosure duty had to be fixed so that every later output is consistent.

**Ask.**
> Pitch every answer, design, and recommendation at the level of a senior architecture leader. Set up the context, the architecture-function practices, and the assistant instructions that enforce this. Record every AI prompt used in this assignment with its context, ask, decision, rejected alternatives, and outcome, because the brief requires AI use to be disclosed. Once all solutions are designed, I will select one to implement.

**Decision.** One instruction file shared by every assistant sets the audience, the regulatory frame, the constraints, and a phased plan in which the author, not the assistant, picks what to build. Three architecture-function practices become reusable procedures: decision records, leadership-level review, and this log. The log adds a **Validation** field because the brief asks how AI output was checked.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| One instruction file shared by every assistant | Chosen | Disclosure must cover all AI tools; one source keeps them consistent |
| Separate instructions per assistant | Rejected | Copies drift, and the disclosure becomes inconsistent |
| Automatic capture of raw prompts | Rejected | Records the request but not the decision or the reasoning |

**Answer.** [`AGENTS.md`](../AGENTS.md), the procedures in `.claude/skills/`, and this log.

**Validation.** Deliverables, challenges, and evaluation criteria were cross-checked against the brief. Regulations are cited at the level of principle only. The author set the audience as the Platform Architecture Lead and the Global Head of Architecture.

### PROMPT-002: Design structure and presentation format

*2026-12-04 · Claude Code, Claude Opus 5.5 · All challenges, presentation*

**Context.** The six challenges needed one shape before any content was written, so readers can compare them and the walkthrough can reuse the same material.

**Ask.**
> Set up one folder per challenge and design each solution from the brief in a fixed structure: Challenge, Solution Summary, Solution Design, Trade-offs, Risk and Mitigation, Success Metrics, Path to Implementation with a paved road, What If Something Fails, and Conclusion. Each design states its approach, inputs, outputs, assumptions, and limitations, shown through a small example rather than a full project. Bring any open choice to me rather than assume. Publish everything as one page with an executive summary per challenge, generated from the design files so there is a single source.

**Decision.** Ten fixed sections per challenge, starting with an Executive Summary. Small synthetic examples reuse the same identifiers across challenges, so a rule defined in Challenge 2 is visibly checked in Challenge 3 and recorded in Challenge 4. The written designs are the single source; one page is generated from them, opens offline, and refuses any design that breaks the structure.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Small linked examples with shared identifiers | Chosen | Shows how the challenges connect without a story to defend |
| One fictional project across all challenges | Rejected | More effort, and more detail open to challenge that is not being assessed |
| Hand-written presentation page | Rejected | Double work, and it drifts from the designs |

**Answer.** [`challenges/`](../challenges/) with seven design outlines, the build script, and the generated [`index.html`](../index.html).

**Validation.** The build passed for all seven designs; the page opened offline in a browser with working navigation and diagrams. The challenge text in each design is quoted verbatim from the brief.

### PROMPT-003: Quality bar per section and the implementation stack

*2026-12-04 · Claude Code, Claude Opus 5.5 · All challenges, implementation*

**Context.** The structure existed, but nothing defined what good looks like inside each section, and the technology for the proof of concept was open.

**Ask.**
> Define a quality standard for every section. Each design explains its approach, tests it against stronger alternative designs, and shows inputs, outputs, assumptions, and limitations through an example. Implement in Java and Spring Boot, with clean design and SOLID principles.

**Decision.** A written standard for every section. The comparison with better designs lives in Trade-offs: at least two real alternatives, one more advanced, each with the reason it is not chosen now. Failure handling follows one principle: automation never fails into a silent pass. The stack is Java 21, Spring Boot, and Maven, with governance logic kept separate from the framework so it can be tested and explained on its own.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Java 21 and Maven | Chosen (author) | The most common runtime and build tool in regulated enterprise estates; easy for reviewers to read |
| Java 25 or Gradle | Rejected | Newer or more flexible, but nothing the proof of concept needs |
| Governance logic inside the framework layers | Rejected | Harder to test and to explain to control functions |

**Answer.** Ten section standards and an implementation standard in `.claude/skills/`.

**Validation.** Section standards were checked against the brief's wording and evaluation criteria. Java 21 and Maven were confirmed on the build machine.

## Phase 2: Solution Design

### PROMPT-004: Challenge 1, end-to-end workflow

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 1*

**Context.** The author chose to design the challenges in order, so Challenge 1 sets the frame that Challenges 2 to 4 detail. The assistant asked the author to settle four choices first.

**Ask.**
> Design the challenges in sequence, starting with Challenge 1. My decisions: assess at two gates, Design and Release; run the checks inside each delivery pipeline but hold the evidence centrally in a standard format; assess a solution manifest enriched with enterprise data; and apply a risk-tiered model in which the Architecture Review Board reviews by exception only.

**Decision.** Six stages (codify, declare, enrich, assess, record evidence, decide), each handing the next an identifiable artefact, so any decision can be traced back to the rule version and input that produced it. Because checks run in team pipelines, the central team owns the check step, sets the rule version, signs evidence, and reconciles deployments against evidence. Emergency fixes use an explicit break-glass route with assessment afterwards.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Checks in each pipeline, evidence held centrally | Chosen (author) | Fast feedback for engineers, one complete record for auditors, no central system every release depends on |
| One central engine called by every pipeline | Rejected | Stronger by default, but a single point of failure; signing and reconciliation close the gap |
| Review board sees every solution | Rejected | Lowest change risk but little speed gain, which misses the brief's goal |
| Central policy service with continuous compliance | Not now | Revisit once rule coverage and enterprise data quality are proven |

**Answer.** [Challenge 1 design](../challenges/01-end-to-end-workflow/solution-design.md).

**Validation.** Checked against the brief's ask: coded requirements, tollgate assessment, evidence, and how they connect. The author confirmed the ownership split: global architecture and control functions own rules; the India team engineers and runs the platform.

### PROMPT-005: Challenge 1, worked example

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 1*

**Context.** The author found the first draft unclear on what the solution manifest is and what the rules check.

**Ask.**
> The draft does not yet make the solution manifest and the rules clear. Add a worked example that shows what `solution.yaml` holds and how the rules are applied to it.

**Decision.** A five-step example: what the manifest is and who maintains it, the four rules in plain language with their owners, the enterprise facts added, a rule-by-rule result, and the evidence record. It deliberately produces three different outcomes so the reader sees the logic, not only a clean pass. Two errors in the draft were corrected along the way.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Rules in plain language | Chosen | Clear to non-technical readers, and leaves the rule format to Challenge 2 |
| Rules in a machine format already | Rejected | Commits to a format too early and adds syntax to decode |

**Answer.** Worked example added to the [Challenge 1 design](../challenges/01-end-to-end-workflow/solution-design.md).

**Validation.** Each outcome checked by hand against the rules and the manifest; the evidence record matches the results.

### PROMPT-006: Challenge 2, architecture and governance as code

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 2*

**Context.** Challenge 1 named four rules but left their format and their change process open. Before drafting, the assistant asked the author to decide both.

**Ask.**
> Design Challenge 2, architecture and governance as code. My decisions: rules are written in YAML and validated against a JSON Schema, and control owners approve rule changes jointly with global architecture. Each rule must state its scope, rationale, inputs, and expected outcomes, and carry a version that flows into every check result and evidence record.

**Decision.** Each rule is a readable file with an owner, a rationale, the facts it needs, and its own test cases. Rules and the rule bundle are versioned. Control owners and global architecture approve every change; the India team engineers the rules and proposes changes. A rule change reaches all pipelines through a release, never by editing a pipeline.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Readable rule files with a schema and a small set of conditions | Chosen (author) | Control owners can read and approve the rules they own |
| Rules written inside the checking application | Rejected | Every change needs a developer, and owners cannot read their own rules |
| A general policy language and engine | Not now | Powerful, but owners cannot read it; revisit when the rule count outgrows the simple format |

**Answer.** [Challenge 2 design](../challenges/02-governance-as-code/solution-design.md).

**Validation.** Rule identifiers and versions cross-checked against Challenge 1; the build passed. Design content: pending author review.

### PROMPT-007: Challenge 3, automated tollgate checks

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 3*

**Context.** The rules from Challenge 2 now had to be applied to solution data at the gate. The brief asks for four outcomes, each handled explicitly.

**Ask.**
> Design Challenge 3, automated tollgate checks, applying the Challenge 2 rules to the Challenge 1 example. Handle all four outcomes explicitly, pass, fail, exception, and insufficient-information, and define where each one escalates.

**Decision.** Every rule returns one outcome, or not-applicable. The gate decision follows a fixed order: fail, then insufficient-information, then high-risk tier, then exception, then pass. Missing information never passes. An escalation table names who decides each case and how quickly.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Fixed outcome per rule, fixed order for the gate decision | Chosen | Easy to audit and explain; the same inputs always give the same decision |
| Three outcomes (pass, fail, manual review) | Rejected | Merges missing facts with cases that need judgement, so neither reaches the right person |
| A risk score with thresholds per tier | Not now | Hard to explain and calibrate; revisit once evidence history exists, and use it to prioritise review, not to pass |

**Answer.** [Challenge 3 design](../challenges/03-tollgate-checks/solution-design.md).

**Validation.** Each outcome in the example checked by hand against the rules; results match Challenge 1. Design content: pending author review.

### PROMPT-008: Challenge 4, evidence and manual review

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 4*

**Context.** Gate decisions from Challenge 3 had to be provable to auditors, and the limits of automation had to be stated.

**Ask.**
> Design Challenge 4, evidence and manual review. Every gate decision must be traceable to its inputs, rule versions, results, exceptions, and approvals. Be explicit about where automation falls short and which manual checks or expertise cover each gap.

**Decision.** Four linked record types (run, result, exception, decision) in an append-only store, signed and chained so tampering is visible. Each event is recorded when it happens; nothing is overwritten. A table lists each gap in automation, such as judging design quality or the true sensitivity of data, and the human review that covers it.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Signed, append-only linked records | Chosen | Tamper-evident and queryable, and auditors can read them |
| Pipeline logs and ticket comments as evidence | Rejected | Scattered and editable, so they fail traceability |
| An evidence ledger integrated with the enterprise risk platform | Not now | Large integration effort; the record format is designed to move there later |

**Answer.** [Challenge 4 design](../challenges/04-evidence-manual-review/solution-design.md).

**Validation.** The example evidence record checked against the Challenge 3 results and the rule versions it cites. Design content: pending author review.

### PROMPT-009: Challenge 5, AI and architecture intelligence

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 5*

**Context.** The gate is only as good as the manifest it assesses, and manifests are written by hand. The assistant asked the author which AI capability to design.

**Ask.**
> Design Challenge 5, AI and architecture intelligence. My decision: the AI capability drafts the solution manifest from a design document. Cover data quality, lineage, evaluation, human oversight, monitoring, and safe production use, and outline a second capability.

**Decision.** The AI proposes each manifest value with a quote from the document as its source; a person confirms, edits, or rejects every value before the gate sees it. The AI never decides an outcome. Release depends on measured accuracy against hand-labelled examples, with monitoring and a kill switch in production. The capability is placed in the EU AI Act limited-risk category, subject to confirmation by compliance. A second capability, an assistant that prepares exception reviews, is outlined.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| AI drafts with sources; a person confirms each value | Chosen (author) | Targets the weakest input to the gate, can be measured, and keeps the decision with a person |
| AI decides gate outcomes directly from documents | Rejected | Not explainable or repeatable, so unfit for a control |
| An AI agent that keeps manifests in sync with code and infrastructure | Not now | Harder to evaluate and oversee; revisit once drafting proves reliable |

**Answer.** [Challenge 5 design](../challenges/05-ai-architecture-intelligence/solution-design.md).

**Validation.** Oversight, evaluation, and monitoring checked against the brief's list for Challenge 5. Design content: pending author review.

### PROMPT-010: Challenge 6, architecture transition paths

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 6*

**Context.** The bonus challenge needed a concrete example. The assistant asked the author to choose it.

**Ask.**
> Design Challenge 6, architecture transition paths. My decision: the example is an on-premises application moving to the cloud. Make the gaps, dependencies, intermediate states, sequencing, risks, and the human validation each step needs explicit.

**Decision.** The move is planned on a dependency map that records how certain each dependency is (applications APP-A to APP-C, database DB-1). Every intermediate state is checked against the same governance rules as delivery, so compliance has one definition. A person validates each migration wave before it is sequenced.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Dependency map with rule-checked intermediate states | Chosen | Reuses the governance rules and makes uncertainty visible |
| Workshops and spreadsheets as the main method | Rejected | Hidden dependencies get missed and intermediate states go unchecked; workshops remain a validation step |
| An optimisation engine generating roadmaps | Not now | Needs complete data and a modelling team, and its output is hard to explain |

**Answer.** [Challenge 6 design](../challenges/06-transition-paths/solution-design.md).

**Validation.** Intermediate states checked by hand against the Challenge 2 rules. Design content: pending author review.

### PROMPT-011: Overview, how the challenges connect

*2026-12-04 · Claude Code, Claude Opus 5.5 · Overview*

**Context.** With the six designs drafted, the reader needed one view of how they work together and who runs what.

**Ask.**
> Complete the overview: show how the six challenges connect into one governance system, and how the India architecture team, global architecture, and the control functions share the work.

**Decision.** One shared data model links each rule and its version to every check result and evidence record. The operating model is explicit: control functions own rules, global architecture sets standards, and the India team engineers and runs the platform. The main risk, control functions not taking ownership of rules, is mitigated by starting with willing owners while the India team does the engineering for them.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| A modular pipeline of rules, checks, and evidence | Chosen | Can be adopted step by step, explained, and kept vendor-neutral |
| The current review board process with a portal and checklists | Rejected | Not engineering-led, and evidence stays weak |
| A continuous compliance platform across the estate | Not now | The target direction once the foundations prove their value |

**Answer.** [Overview design](../challenges/00-overview/solution-design.md).

**Validation.** Identifiers cross-checked across all seven designs; the build passed. Design content: pending author review.


### PROMPT-012: Executive summaries end with a decision request

*2026-12-04 · Claude Code, Claude Opus 5.5 · All designs*

**Context.** Every Executive Summary described problem, answer, outcome, and risk, but none said what the reader was asked to decide.

**Ask.**
> Strengthen every executive summary so that it closes with a conclusive ask of the audience.

**Decision.** Each summary ends with an **Ask**: a concrete decision, who gives it, and by when, taken from the first phase of that design's roadmap. The overview also gained its main-risk sentence.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| One ask per design, taken from its own roadmap | Chosen | Every ask is already backed by an owner, a time frame, and an exit test |
| One ask in the overview only | Rejected | A reader of a single challenge would not know what is asked of them |
| A generic "seek feedback" close | Rejected | Names no decision, owner, or date, so it cannot be approved or tracked |

**Answer.** Executive Summaries updated in all seven designs.

**Validation.** Each ask checked against its own roadmap, so none commits to anything the design does not contain. Wording reviewed by the author.

### PROMPT-013: Remove overlap between the Challenge 1 and 2 summaries

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenges 1 and 2*

**Context.** The two summaries opened with the same problem and made the same claim.

**Ask.**
> The Challenge 1 and Challenge 2 executive summaries overlap. Rewrite them so that each makes its own case.

**Decision.** Challenge 1 covers the route from a standard to production and who decides at each step. Challenge 2 covers the rule as a controlled asset: what it states, how it changes, and who has authority over it.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Each summary covers a distinct part and refers to the other | Chosen | Every summary adds new information |
| Only shorten the sentences | Rejected | Both would still make the same claim |

**Answer.** Rewrote both summaries in [Challenge 1](../challenges/01-end-to-end-workflow/solution-design.md) and [Challenge 2](../challenges/02-governance-as-code/solution-design.md).

**Validation.** Figures and mitigations checked against each design's own metrics and risk tables.

## Phase 3: Proof of Concept

### PROMPT-014: Which challenge to build, and how to use the AI model

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 5*

**Context.** With all designs complete, the author had to choose what to build. The assistant had recommended Challenge 3; the author favoured Challenge 5 and asked for a comparison to test that choice.

**Ask.**
> My preference is Challenge 5, AI and architecture intelligence. Compare it with Challenge 3 to test the choice. For the model, integrate the Claude API, with a switch to recorded responses so the demo does not depend on the service being available.

**Decision.** Build Challenge 5. The model can be swapped by configuration: a recorded mode (the default, used by all tests, needs no credentials) and a live mode against the Claude API. If the live service fails, the error is shown and the presenter switches mode; nothing is silently substituted. Every draft records which mode produced it. Only synthetic documents are sent to the service; production would need an approved, in-region model.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Challenge 5 | Chosen (author) | The designs already show governance depth; a working AI capability with measured evaluation and human confirmation adds the most new evidence |
| Challenge 3 | Rejected | Lowest risk, but largely repeats what the written design shows |
| Mocked responses only | Rejected | Cannot show real model behaviour or a real evaluation |
| Automatic switch to recorded responses on failure | Rejected | Smoother demo, but a silent substitution, which the design forbids |

**Answer.** Comparison given in discussion; the build followed in PROMPT-015.

**Validation.** The comparison was checked against the brief's evaluation criteria; the model and SDK details against the current Claude API reference.

### PROMPT-015: Building the Challenge 5 proof of concept

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 5*

**Context.** The assistant asked whether reviewers should work through the API only or through a page. The author chose a page.

**Ask.**
> Provide a simple review page. It shows the reviewer's decisions in the demo better than the API alone.

**Decision.**
- **The AI drafts, code checks, a person decides.** Code removes any proposal whose citation is not found word for word in the document, and itself raises questions the AI missed, such as a missing recovery target or an unregistered vendor.
- **No unreviewed AI value reaches the tollgate.** The manifest cannot be finalised until every AI proposal is confirmed, edited, or rejected, and the result records how each value was decided.
- **Four synthetic documents, one behaviour each.** A clean draft, an invented claim removed by code, a wrong value with a real citation that only a person catches, and a hidden instruction that is ignored.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Simple review page | Chosen (author) | Makes the human decision point visible in the demo |
| API only, shown with scripted calls | Rejected | The human review step is invisible live |
| A second AI to judge the first | Rejected | More cost and another unpredictable component to validate |
| Include a wrong-but-cited example | Chosen | Shows honestly what code cannot catch, and why human confirmation is mandatory |

**Answer.** The [proof of concept](../challenges/05-ai-architecture-intelligence/poc/README.md) with synthetic inputs, recorded responses, and captured outputs. The [Challenge 5 design](../challenges/05-ai-architecture-intelligence/solution-design.md) now separates what is built from what is designed.

**Validation.** 19 automated tests pass. Evaluation in recorded mode: precision and recall 0.962, one invented claim removed out of 27 proposals, checked by hand against the labels. The review page was checked in a browser. Live mode, including resistance to hidden instructions: pending verification by the author.

## Phase 4: Demonstration

### PROMPT-016: Demo script

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenge 5, presentation*

**Context.** The proof of concept was complete and tested; the author needed a way to present it live.

**Ask.**
> Prepare the demo: the opening messages first, then the flow of the walkthrough.

**Decision.** Three opening points before any screen: the problem is the input to the tollgate, not the rules; the AI drafts, code verifies, a named person decides; trust comes from evidence and measurement. Then one behaviour per document, in rising order of risk, followed by the evaluation, and a close on what is built versus designed, the operating model, and the decision request. The evaluation step points out that classification was right in only 3 of 4 documents, below the 95% release bar, so the model would be held back from a pilot.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Scenario-led flow ending with a decision request | Chosen | Each step makes one governance point the audience can probe |
| Feature tour of the screen | Rejected | Shows the tool, not the controls or the reasoning |
| Headline figures only | Rejected | 0.962 overall hides the classification miss; showing it proves the release bar works |

**Answer.** [docs/demo-script.md](demo-script.md).

**Validation.** Every step checked against the running application. Timings: pending rehearsal.

### PROMPT-017: Applying Challenges 1 to 5 to a real engineering project

*2026-12-04 · Claude Code, Claude Opus 5.5 · Challenges 1 to 5, presentation*

**Context.** The designs used only synthetic examples. The author wanted to show a real project, their public trade-store repository, going through the workflow.

**Ask.**
> Apply the Challenge 1 to 5 approach to my public project, https://github.com/jabhijeet/trade-store. Show what changes on the architecture side for the Platform Architecture Lead and on the engineering side for implementation, and add the example at the end of `index.html`.

**Decision.** Use the existing rules unchanged. Facts the repository does not state (hosting, data classification, encryption, recovery targets) are left empty, so the Design gate blocks and escalates instead of the example inventing a pass. Two good practices found in the repository are put to the security owner as candidate rules.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Leave unknown facts empty; show the blocked gate | Chosen | Shows the insufficient-information outcome and the human decision points on a real project |
| Fill in plausible values so the example passes | Rejected | Hides real gaps and breaks the rule that missing information never passes |

**Answer.** [examples/trade-store.md](../examples/trade-store.md), shown after the designs in `index.html`, with the architecture-side and engineering-side changes.

**Validation.** Every repository fact traced to a named file; the application code itself was not reviewed, and the example says so. Identifiers checked against Challenges 1 to 4. Assumed risk tier and classification: pending author review.

## Phase 5: Review

### PROMPT-018: Review the repository against the brief and close the gaps

*2026-12-17 · Claude, Claude Opus 5.5 · All challenges, proof of concept*

**Context.** All deliverables existed. The author asked for a critical review from the point of view of the Platform Architecture Lead and the Global Head of Architecture, followed by fixes for every gap found.

**Ask.**
> Review the repository against the brief and its evaluation criteria, as the Platform Architecture Lead and the Global Head of Architecture would read it, and list the gaps. Then fix all of them: stale text, a missing entry point, missing decision records, a proof of concept that stops before governance, no resourcing in the decision request, and an unqualified evaluation figure. Deliver the changes on a new branch as a pull request for my review.

**Decision.** Extend the proof of concept so the confirmed manifest goes through a deterministic Design gate: the four Challenge 2 rules as YAML, the Challenge 3 four-outcome logic, and a Challenge 4 evidence record, with the AI kept out of the gate decision. Record the five most defended choices as decision records, add a README, mark built versus designed at the top level, and state plainly that four documents show the evaluation method, not model quality.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Add a thin Design-gate slice behind its own ports, reusing the design's rule IDs and evidence shape | Chosen | Shows rules, checks, and evidence working together in code, the part the criteria weight most, without touching the drafting code |
| Leave the proof of concept at Challenge 5 and describe the hand-off in words | Rejected | The demonstration would still stop at the manifest |
| Build the full pipeline: rules repository, signed evidence store, Release gate | Rejected | Too much to explain and test well; the slice proves the integration, and the rest stays designed |

**Answer.** Design gate in [the proof of concept](../challenges/05-ai-architecture-intelligence/poc/README.md) with rules in `poc/examples/rules/` and a captured [evidence record](../challenges/05-ai-architecture-intelligence/poc/examples/outputs/portfolio-risk-service.design-gate-evidence.json); [decision records](adr/README.md); [README](../README.md); updated [overview](../challenges/00-overview/solution-design.md), [Challenge 5 design](../challenges/05-ai-architecture-intelligence/solution-design.md), and [demo script](demo-script.md).

**Validation.** The 17 new unit tests (every outcome path of the evaluator, rule loading from the released YAML files) and the full gate flow (open draft refused, finalised manifest to evidence record) were run against the real rule files and passed. The whole source tree was compiled; the full Maven suite of 40 tests is pending on the author's machine. Outcomes cross-checked by hand against the Challenge 1 to 3 rule tables. Pending author review.

### PROMPT-019: Team, effort, budget, and working across time zones

*2026-12-17 · Claude, Claude Opus 5.5 · Overview*

**Context.** The decision request asked for a pilot but did not say who would do the work, at what effort and cost, or how a team split between Pune and Frankfurt would work together.

**Ask.**
> Add the team: who does what, how much effort is needed, how many people, the budget, and a phase-wise timeline, with people spread across time zones.

**Decision.** About 85% of the effort sits in Pune (platform engineering, AI, onboarding), and about 15% in Frankfurt (standards, rule ownership, review board, audit), because that is where decisions must stay. Twelve months come to about 108 person-months and about EUR 1.1 million, funded one phase at a time; Prove is about EUR 0.2 million. The team works asynchronously by default, with decisions in pull requests and decision records, and uses the four-hour overlap for conversations only.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Engineering in Pune, ownership in Frankfurt, phased funding | Chosen | Matches the operating model of the designs and keeps the committed spend to one phase |
| A co-located team in Frankfurt | Rejected | About twice the cost for the same effort, and the platform would not be run from India |
| One twelve-month budget approved up front | Rejected | Commits money before the pilot has produced any evidence |

**Answer.** "Team, Effort and Budget" and "Working Across Time Zones" in the [overview](../challenges/00-overview/solution-design.md); the decision request now states the cost.

**Validation.** Totals and phase sums recomputed by script. Rates and allocations are planning assumptions, to be confirmed with internal rates. Pending author review.

### PROMPT-020: Governance in the developer's AI assistant

*2026-12-18 · Claude, Claude Opus 5.5 · All challenges, proof of concept*

**Context.** The designs automate governance for the pipeline, but developers increasingly ask an AI assistant in the IDE first. Without governance in that assistant, it answers from general knowledge.

**Ask.**
> Add a section to each challenge on how architects can make developers' lives easier with a supporting MCP server, agent skills, or other AI tools. Build a working MCP server in the proof of concept, add the skills, and include an example of how to use the MCP server, the skills, and other AI tools.

**Decision.** A read-and-advise MCP server over the gate's own evaluator and rule bundle, with six tools, and five agent skills, one per governance procedure. No tool confirms, runs the binding gate, approves, or activates anything. The server supports the current protocol version and the earlier initialize-based versions so every assistant in use can connect.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Read-and-advise MCP server and versioned skills on open standards | Chosen | One answer everywhere, any assistant, decisions stay with people |
| A plugin for one assistant or IDE | Rejected | Vendor lock-in and duplicated logic |
| Let the assistant also confirm manifests and run the gate | Rejected | Moves control decisions to an agent and breaks segregation of duties |
| An MCP library dependency | Rejected | Its versions for the current framework could not be confirmed; the protocol is small enough to implement and test directly |

**Answer.** MCP server in the [proof of concept](../challenges/05-ai-architecture-intelligence/poc/README.md); [developer kit](../developer-kit/README.md) with five skills; [worked example](../examples/developer-tooling.md); a "Developer Tooling" subsection in every design; [ADR 0006](adr/0006-expose-governance-to-ai-assistants-through-a-read-only-mcp-server.md).

**Validation.** Protocol details checked against the current MCP specification (2026-07-28) and the Claude Code documentation for adding servers and skills. The 13 MCP unit tests, with the evaluator and rule-loader tests, were run and passed (30 tests); the tool outputs in the worked example were produced by the code. The Spring end-to-end tests and the full suite of 57 are pending on the author's machine. Pending author review.

### PROMPT-021: Independent review of the changes, then fix every finding

*2026-12-18 · Claude, Claude Opus 5.5 · Challenges 2 to 5, proof of concept*

**Context.** Two large changes (the Design gate in 018 and the developer tooling in 020) had been merged or opened without a reviewer and without an automated build.

**Ask.**
> Review both pull requests as an independent reviewer, from the position of a principal software engineer and architecture lead. Then fix every finding.

**Decision.** Eight findings fixed. The gate now runs for a solution ID from the service catalogue, and only if the person who confirmed the manifest is accountable for that solution. Every exception is re-checked at the gate against the rule's own policy: named approver, maximum duration, same major rule version, not expired. Evidence adds the rule bundle digest and every exception considered, and the input hash can no longer be imitated by separators in values. Rules carry status and dates that the loader and the gate enforce. The service listens on localhost only. A CI workflow runs the full test suite and checks that `index.html` is current.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Fix the controls in the gate itself, where the decision is taken | Chosen | Simple to explain; the evidence shows what was checked; does not depend on another system being right |
| Trust the exception workflow to enforce approver and duration | Rejected | A register defect would waive a control silently, and it does not stop a team borrowing another solution's exception |
| Signed exceptions and identity-bound reviewers now | Rejected for now | Needs enterprise identity and signing that the proof of concept does not have; kept as the production design |

**Answer.** [ADR 0007](adr/0007-bind-gate-runs-to-catalogue-solutions-and-re-check-exceptions.md); the [service catalogue](../challenges/05-ai-architecture-intelligence/poc/examples/enterprise/service-catalogue.json) and updated [exception register](../challenges/05-ai-architecture-intelligence/poc/examples/enterprise/exception-register.json); the regenerated [evidence record](../challenges/05-ai-architecture-intelligence/poc/examples/outputs/portfolio-risk-service.design-gate-evidence.json); [CI workflow](../.github/workflows/verify.yml); Challenge 3, 4, and 5 designs, READMEs, the demo script, and the developer kit updated.

**Validation.** The suite grows from 57 to 73 tests. The first CI build ran the full Maven suite on GitHub: 73 tests, no failures, including the Spring end-to-end tests and the check that the evidence record matches the recorded output field by field. The `index.html` freshness check also passed. The `explain_rule` output in the worked example was regenerated from the code. Pending author review.

### PROMPT-022: Second check on key fields

*2026-12-27 · Claude, Claude Opus 5.5 · Challenge 5, proof of concept*

**Context.** The evaluation showed a wrong value with a real quote: `data.classification = confidential` for `market-data-ingest`, citing "our confidential market feeds contract". The citation check cannot catch that, and the wrong value would have made the data-residency rule fail the service. A reader of the published write-up suggested a narrow second pass; the author adopted it.

**Ask.**
> Add a second pass that asks only whether the cited sentence actually supports the chosen label, on key fields only.

**Decision.** A separate check, with its own prompt, runs on `hosting.model`, `hosting.region` and `data.classification`. It sees the whole cited sentence and the allowed values, not the drafting model's reasoning, and it names any sentence in the document that states a different value. Only "entailed" verifies. A dispute adds an open question and marks the field; it never changes the value. The confirmed manifest records the result, so evidence shows when a reviewer kept a disputed value. The evaluation reports wrong values caught and false alarms separately. A kill switch turns the check off without affecting drafting or the gate.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| Separate entailment check on key fields that flags and never corrects | Chosen | Targets the exact failure the citation check misses; cheap; the reviewer keeps the decision |
| Ask the drafting model to re-check its own answer | Rejected | It shares the same blind spot and tends to agree with itself |
| Let the check correct the value | Rejected | A corrected value is another unverified model answer |
| Derive classification by rule from cited data categories | Deferred | More explainable, but needs a data-category taxonomy owned by the Chief Data Officer that does not exist yet |

**Answer.** [ADR 0008](adr/0008-add-a-second-check-on-key-fields.md); `KeyFieldVerification`, `CitationCheck` and the `CitationVerifier` port with recorded and live adapters in the proof of concept; recorded verdicts in `examples/recorded/verification/`; Challenge 5 design, captured outputs, and READMEs updated.

**Validation.** Ten new tests: key-field selection, whole-sentence extraction, disputes that keep the value and raise a question, contradictions that must be in the document word for word, the kill switch, the evidence lineage, and an end-to-end run that disputes the `market-data-ingest` classification. On the labelled set the recorded verdicts give 11 key fields checked, 1 wrong value caught, 0 missed, 0 false alarms; the live verifier still needs the larger set with seeded errors. The CI build ran the full suite on the pull request: 83 tests, no failures. Pending author review.

