# CLAUDE.md

Guidance for Claude Code in this repository. The shared project context, audience, constraints, strategy, and the mandatory AI prompt log rule live in `AGENTS.md`, imported below. Read it first; it overrides nothing in the user's global instructions.

@AGENTS.md

## Claude Code specifics

### Reading the brief

The .docx is often open in Word and locked. Copy it to the scratchpad, rename it to `.zip`, expand it, and read `word/document.xml` (paragraph text is in `w:p` elements).

### Project skills

Use these from `.claude/skills/`:

- `solution-design`: write or revise a challenge design in the fixed ten-section structure, then rebuild `index.html`. It names the section skill to use for each section:
  - `section-executive-summary`, `section-challenge`, `section-solution-summary`, `section-solution-design`, `section-trade-offs`, `section-risk-mitigation`, `section-success-metrics`, `section-path-to-implementation`, `section-failure-handling`, `section-conclusion`.
- `poc-java-implementation`: build the PoC in Java 21, Spring Boot 4.x, and Maven, using hexagonal architecture and SOLID principles, with tests and recorded synthetic inputs and outputs.
- `log-prompt`: append an entry to `docs/ai-prompt-log.md`. Run it at the end of every turn that answers a substantive prompt.
- `architecture-decision`: write an ADR in `docs/adr/` for any significant design choice, with options considered and the reason each was rejected.
- `architecture-review`: review a design, rule, or PoC artefact from the Head of Architecture point of view (controls, operating model, evaluation criteria) before showing it to the author.

### Prompt log is part of done

A turn that produced design content, code, a decision, or presentation material is not finished until its prompt log entry exists. Turns about tooling, assistant settings, or the log itself are not logged. Reviewers read the log, so it holds no conversational noise.
