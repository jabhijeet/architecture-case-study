---
name: section-trade-offs
description: Write the Trade-offs section of a challenge solution design, evaluating the chosen approach against alternative and more advanced designs. Use when drafting or revising "## Trade-offs" in challenges/NN-*/solution-design.md.
---

# Section: Trade-offs

Shows the reader that the design was chosen, not defaulted to. This is where the chosen approach is evaluated against better and different designs.

## Content

### 1. Alternative designs

Compare the chosen approach with **at least two** genuine alternatives, one of which is a **more advanced design** (the "gold standard" a mature organisation might run, for example a fully event-driven platform or a commercial policy engine). For each, say why it is not chosen **now** and what would make it the right choice later.

| Design | Strengths | Weaknesses | Verdict |
|---|---|---|---|
| Chosen approach | | | Chosen: <reason> |
| More advanced alternative | | | Not now: <reason, and the trigger to revisit> |
| Simpler or different alternative | | | Rejected: <reason> |

### 2. Key decision trade-offs

A table of the individual decisions named in the Solution Summary:

| Decision | Chosen | Rejected | Why |
|---|---|---|---|

### Evaluation criteria

Judge each option on the same criteria, and name them: control strength and auditability, explainability to engineers and auditors, time to value, cost and operating effort, scalability across teams, vendor neutrality, and fit with the India and global operating model.

## Rules

- No straw men. Each alternative must be something a competent architect would propose.
- Be honest where the alternative is better on a criterion; explain why that criterion matters less here.
- Decisions that are expensive to reverse also get an ADR (`architecture-decision` skill); link it.
