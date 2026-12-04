---
name: architecture-decision
description: Record a significant architecture or governance design choice as an Architecture Decision Record (ADR) in docs/adr/, with drivers, options considered, consequences, and control impact. Use when a design choice in the case study would be questioned by a reviewer or would be costly to reverse.
---

# Write an architecture decision record

An ADR is itself an example of "decisions as code": versioned, reviewable, and traceable. Treat each one as evidence that the governance model in this case study is practised, not only described.

## When to write one

Write an ADR when a choice:

- shapes the shared data model across challenges 1 to 4 (rule schema, outcome model, evidence record);
- picks a technology, format, or pattern that the author must defend;
- trades off automation against human control;
- would be expensive to change later.

Do not write ADRs for routine implementation detail.

## Steps

1. Create `docs/adr/` if it does not exist.
2. Number sequentially: `docs/adr/NNNN-<kebab-case-title>.md`, starting at `0001`.
3. Use the template below. Status starts as `Proposed`; only the author changes it to `Accepted`.
4. Link the ADR from the relevant `challenges/NN-*/solution-design.md` and from the prompt log entry for the turn.

## Template

```markdown
# NNNN. <Title as a decision, e.g. "Represent governance rules as YAML with JSON Schema validation">

- **Status:** Proposed
- **Date:** YYYY-MM-DD
- **Challenge(s):** <1-6>
- **Decision owner:** <role, e.g. Head of Architecture India; Chief Data Officer for data rules>

## Context

The problem and the forces at play: business need, regulatory drivers (DORA, national supervisory IT requirements, EU AI Act, GDPR as relevant), team and operating-model constraints.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A | | |
| B | | |
| C | | |

## Decision

What we chose, in one paragraph.

## Consequences

- Positive:
- Negative and accepted risks:
- Controls impact: which control stays manual, which becomes automated, and what evidence proves it.
- Reversibility: what it would take to change this decision.

## Validation

How we will know the decision was right, and when to revisit it.
```

## Quality bar

- At least two genuine options; a straw man does not count.
- Every rejected option has a concrete reason.
- Name the human decision owner as a role, never a real person.
