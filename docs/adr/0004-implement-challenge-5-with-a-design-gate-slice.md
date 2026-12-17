# 0004. Implement Challenge 5, extended with a Design-gate slice of Challenges 2 to 4

- **Status:** Proposed
- **Date:** 2026-12-17
- **Challenge(s):** 5, with 2, 3, 4
- **Decision owner:** The author (Head of Architecture India candidate)

## Context

The brief asks for a working proof of concept of at least one challenge. Challenge 5 was chosen because the manifest is the weakest input to automated governance and because AI with human oversight is the least proven part of the design. A review against the evaluation criteria found that a Challenge 5 demonstration alone stops at the confirmed manifest, so it does not show rules, checks, and evidence working together, which the criteria weight heavily.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. Challenge 5 only (the original scope) | Focused; deep on AI quality, guardrails, and oversight | The governance pipeline stays on paper; the AI looks like an end in itself |
| B. Challenges 1 to 4 only, without AI | Shows the core control chain | Skips the hardest part to trust; the manifest stays hand-written |
| C. Challenge 5, extended with a thin Design-gate slice: four YAML rules, the four-outcome evaluator, and an evidence record | Shows the whole chain from document to evidence, with the AI clearly kept out of the decision; reuses the same rule IDs as the designs | Wider scope; the slice is deliberately partial (Design gate only, unsigned in-memory evidence) |

## Decision

Use option C. The slice reuses the rule IDs, versions, and evidence shape from the Challenge 1 to 4 designs, so the integration is visible in running code. Signing, the append-only store, the Release gate, the exception workflow, and risk-tier routing stay designed only, and the documents say so.

## Consequences

- Positive: the demonstration answers "and then what happens to the manifest?" with a real gate decision and evidence record.
- Negative and accepted risks: reviewers may treat the slice as a complete Challenge 3; the implemented-versus-designed tables in the overview, the Challenge 5 design, and the proof of concept README make the limits explicit.
- Controls impact: none in production; this is a demonstration on synthetic data.
- Reversibility: high; the slice is a separate package behind its own ports.

## Validation

The end-to-end test runs a finalised manifest through the gate and asserts the outcome of every rule and the evidence lineage.
