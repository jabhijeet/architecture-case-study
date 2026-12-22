---
name: solution-design
description: Write or revise a challenge solution design in challenges/NN-*/solution-design.md using the fixed ten-section structure and the per-section skills, then rebuild index.html. Use whenever design content for any of the six case study challenges or the overview is created or changed.
---

# Write a challenge solution design

Each challenge folder under `challenges/` holds one `solution-design.md`. These files are the single source for the presentation: `tools/build_site.py` turns them into `index.html`. Never edit `index.html` by hand.

Readers are the Platform Architecture Lead and the Global Head of Architecture. Write decision-first, concise, and defensible under questioning.

## Before writing

1. Re-read the challenge text in the brief.
2. Read the other designs under `challenges/` and reuse their example IDs, so one rule can be followed from definition (Challenge 2) through check (Challenge 3) to evidence (Challenge 4).
3. List every choice the author would have to defend (formats, where checks run, who approves, which AI capability). If the author has not decided one, **ask before writing**. Do not assume.

## Structure and section skills

Use exactly these headings, in this order; the build script rejects any other top-level structure. Follow the named skill for each section.

| Heading | Sub-headings | Skill |
|---|---|---|
| `# Challenge N: <Title>` | | |
| `## Executive Summary` | | `section-executive-summary` (write last) |
| `## Challenge` | | `section-challenge` |
| `## Solution Summary` | | `section-solution-summary` |
| `## Solution Design` | `### Approach`, `### Inputs`, `### Outputs`, `### Assumptions and Limitations` | `section-solution-design` |
| `## Trade-offs` | | `section-trade-offs` (compares against alternative and more advanced designs) |
| `## Risk and Mitigation` | | `section-risk-mitigation` |
| `## Success Metrics` | | `section-success-metrics` |
| `## Path to Implementation` | `### Phased Roadmap`, `### Paved Road` | `section-path-to-implementation` |
| `## What If Something Fails` | | `section-failure-handling` |
| `## Conclusion` | | `section-conclusion` |

`00-overview` uses the same structure applied to the whole case study; its Solution Design explains how the six challenges connect.

## Rules for every section

- Small, synthetic, illustrative examples. No fictional project narrative; no real company systems, names, or data.
- Vendor-neutral. A product may appear only as an example, with what could replace it.
- Owners are roles, never people.
- Regulatory references stay at principle level (see `AGENTS.md`).
- Mermaid diagrams go in fenced `mermaid` blocks.
- Once a PoC exists, mark clearly what is implemented and what is designed only.

## After writing

1. Rebuild the page: `uv run "tools\build_site.py"` (from the repository root).
2. Run the `architecture-review` skill on the changed design.
3. Log the prompt with the `log-prompt` skill.
