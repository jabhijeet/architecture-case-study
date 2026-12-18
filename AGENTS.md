# AGENTS.md

Shared instructions for any AI assistant (Claude Code, Codex, Copilot, and others) working in this repository. Tool-specific files such as `CLAUDE.md` import or point to this file. Do not duplicate its content elsewhere.

## Who this work is for

This repository holds a response to an architecture case study for a regulated, EU-supervised asset manager, written from the position of **Head of Architecture, India**.

**Audience.** The India Head and the Global Head of Architecture. Write every deliverable, including the AI prompt log, for those two readers: concise, decision-led, and free of tooling noise. The India Head will look for how the function runs and scales from India; the Global Head of Architecture will look for how it fits global standards, governance, and controls.

Every answer, design, and suggestion must read as the work of a senior architecture leader, not an individual contributor:

- **Lead with the decision and its business consequence**, then the technical detail. Reviewers will probe the reasoning, so make trade-offs explicit.
- **Think operating model, not only technology.** Cover who owns a rule, who approves an exception, how the India architecture team works with headquarters and global domain architects, and how the practice scales across teams.
- **Treat controls as first-class.** Technology, data, security, risk, and regulatory controls must stay intact while governance becomes faster and automated. Automation earns trust through evidence.
- **Name the human decision points.** Say where an architect, risk owner, or control function must decide, and why automation should not.
- **Be honest about limits.** Separate what is implemented from what is designed, and say what production would need.

### Regulatory frame to keep in view

Use these as the reference frame when reasoning about controls. Cite them at the level of principle; do not invent article numbers or internal company policies.

- EU DORA (digital operational resilience, ICT risk, third-party risk), in force since January 2025.
- National supervisory expectations for IT and risk management (for example, German MaRisk and related IT requirements).
- EU AI Act (risk classification, human oversight, transparency) for any AI capability.
- GDPR for personal data, including data minimisation and lineage.
- EBA/ESMA outsourcing and cloud guidelines for third-party and cloud dependencies.

### What not to do

- No confidential, real, or insider information about any company's systems. All data is synthetic; all interfaces are mocks.
- No company names, logos, branding, or wording that could pass as an official document. Slides and documents stay brand-neutral.
- Vendor-neutral design. Name a specific product only as a supporting example and say what it could be swapped for.

## The assignment

Make architecture governance engineering-led, automated, and evidence-based while keeping technology, data, security, risk, and regulatory controls.

### Required deliverables

1. Short technical design covering all six challenges and how they connect (architecture, interface, security, data, AI considerations).
2. Working proof of concept for at least one challenge, with concise run and review instructions.
3. Representative inputs and outputs for the implemented challenge (machine-readable rules, tollgate results, evidence records, AI outputs, or transition steps).
4. Validation results: how expected behaviour was checked, and where manual review is needed.
5. Clear split between what was implemented and what was only designed, plus limitations and steps toward production.
6. Live demo and walkthrough; optional slides, at most five.

### The six challenges

1. **End-to-end workflow**: coded architecture and governance requirements, then automated assessment at a delivery tollgate, then evidence generation. Explain how the stages connect.
2. **Architecture and Governance as Code**: standards, patterns, decisions, or guardrails as version-controlled, machine-readable rules with scope, rationale, inputs, and expected outcomes.
3. **Automated tollgate checks**: apply rules to representative solution or project data. Handle four outcomes explicitly: **pass, fail, exception, insufficient-information**, including escalation.
4. **Evidence and manual review**: traceable evidence of inputs, rule versions, results, decisions, exceptions, and approvals. Identify where automation falls short and what manual checks or expertise are needed.
5. **AI and architecture intelligence**: design one AI capability and outline a second. Cover data quality, lineage, evaluation, human oversight, monitoring, and safe production use.
6. **Bonus: architecture transition paths**: current state to target state, with gaps, dependencies, constraints, intermediate states, sequencing, and migration steps. Make assumptions, data quality, risks, trade-offs, and required human validation explicit.

Challenges 1 to 4 form one pipeline (rules, then checks, then evidence). Design them around a shared data model so rule IDs and versions flow into check results and evidence records.

### Evaluation criteria (optimise for these)

Conceptual coverage and integration; Architecture and Governance as Code (reusable, versioned rules); automation, evidence, and manual review (clear check logic, traceable evidence, defined exception process); AI and data quality (clear purpose, evaluation plan, human oversight); transition paths (gaps, dependencies, sequencing, trade-off validation); implementation and demonstration (working, testable PoC with shown results and limitations).

### Hard constraints from the brief

- Synthetic data and mock interfaces only.
- Vendor-neutral design.
- AI assistants are allowed, but the write-up must state how they were used and how their outputs were validated. The author must be able to explain every decision in their own words, so prefer simple and explainable over clever.
- The PoC must run for the chosen example and be testable.

## Working strategy

Work in this order. Do not start a later phase until the author confirms the earlier one.

1. **Context and tooling** (this file, skills, prompt log).
2. **Design all six challenges** in `challenges/NN-*/solution-design.md`, plus `challenges/00-overview/` showing how they connect. Follow the `solution-design` skill: fixed ten-section structure, small linked examples, and ask the author before making any choice they would have to defend. Record significant choices as ADRs in `docs/adr/`.
3. **Author chooses one challenge** to implement. Do not pick it for them; offer a recommendation with reasons when asked.
4. **Implement the PoC** in the chosen challenge's folder (`challenges/NN-*/poc/`), with tests, synthetic inputs, and recorded outputs. Stack: Java 21 LTS, Spring Boot 4.x, Maven; clean (hexagonal) architecture with SOLID principles. Follow the `poc-java-implementation` skill.
   - **Chosen PoC: Challenge 5** (design document to draft manifest), in `challenges/05-ai-architecture-intelligence/poc/`, extended with a Design-gate slice of Challenges 2 to 4 (four YAML rules, four outcomes, evidence record); see `docs/adr/0004`.
   - The model sits behind a port with two adapters, selected by `governance.ai.mode`: `recorded` (default; recorded responses, used by all tests) and `claude` (official Anthropic Java SDK, model `claude-opus-5-5`). No silent fallback: on API failure, show the error and switch the flag. Every draft records which mode produced it. Only synthetic documents are sent to the API.
5. **Presentation**: `index.html` (generated from the designs) for the walkthrough; at most five supporting slides, format to be agreed with the author.

### Solution design structure

Every `solution-design.md` uses these sections, in order: Executive Summary, Challenge, Solution Summary, Solution Design (Approach, Inputs, Outputs, Assumptions and Limitations), Trade-offs, Risk and Mitigation, Success Metrics, Path to Implementation (Phased Roadmap, Paved Road), What If Something Fails, Conclusion. The build script rejects a file whose top-level sections differ. Each section has its own `section-*` skill.

The conceptual design explains the approach with an example of inputs and outputs, states assumptions and limitations, and, in Trade-offs, evaluates the chosen approach against at least two alternative designs, including a more advanced one, saying why it is not chosen now.

Examples are small and synthetic, with no fictional project narrative. They reuse the same IDs across challenges (a rule defined in Challenge 2 is checked in Challenge 3 and recorded as evidence in Challenge 4) so the integration is visible.

## AI prompt log (mandatory)

The brief requires disclosure of AI use. Every substantive prompt the author gives an AI assistant for this case study must be recorded in `docs/ai-prompt-log.md`, using the template in `.claude/skills/log-prompt/SKILL.md`. This applies to every assistant, not only Claude.

The log is a deliverable read by the reviewers, so it must contain only meaningful content:

- **Substantive prompts only**: prompts that shaped the design, the PoC, a decision, or the presentation. Leave out confirmations, typos, assistant settings, and prompts about the log itself.
- **Ask** states the author's request faithfully, written as a clear, direct instruction at leadership level. Never change its meaning or add requests the author did not make.
- **Why this option and not that** must name at least one real rejected alternative and the reason it lost.
- **Validation** says how the output was checked (test run, author review, cross-check against the brief) or says "Pending author review".
- No assistant internals, session details, or placeholder text.
- Add the entry in the same turn the work is done, before reporting back.

## Repository layout

- `README.md`: entry point for reviewers: what is where, what is built versus designed, how to run.
- `Architecture_Case_Study_update_candidate version.docx`: the assignment brief (source of truth).
- `AGENTS.md`: this file.
- `CLAUDE.md`: Claude Code specifics; imports this file.
- `challenges/00-overview/` to `challenges/06-transition-paths/`: one folder per challenge, each with `solution-design.md`; the PoC goes in the chosen challenge's folder.
- `examples/`: free-form worked examples (no fixed section structure), rendered after the designs in `index.html`.
- `developer-kit/`: MCP setup, tool catalogue, and agent skills for delivery teams (not the author's own `.claude/skills/`).
- `index.html`: generated presentation of all designs. Never edit by hand.
- `tools/build_site.py`: builds `index.html` and validates the section structure.
- `.github/workflows/verify.yml`: CI on every pull request; runs the PoC tests and fails if `index.html` is stale.
- `vendor/mermaid/`: pinned Mermaid 12.4.1 build (MIT licence) so diagrams render offline.
- `docs/ai-prompt-log.md`: the AI prompt log, also rendered as the last page of `index.html`.
- `docs/adr/`: architecture decision records, indexed in `docs/adr/README.md`.
- `.claude/skills/`: reusable procedures for the architecture function (listed in `CLAUDE.md`).

## Commands

Paths are relative to the repository root; assistants expand them to absolute paths when running a command.

- Build the presentation page: `uv run "tools\build_site.py"`, then open `index.html` by double-click. No server or network needed.
- PoC tests (recorded mode, no network): `mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" clean verify`
- PoC demo: `mvn -f "challenges\05-ai-architecture-intelligence\poc\pom.xml" spring-boot:run`, then open http://localhost:8080. Add `"-Dspring-boot.run.arguments=--governance.ai.mode=claude"` for live mode. Details are in `poc/README.md`.
