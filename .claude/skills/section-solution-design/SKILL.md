---
name: section-solution-design
description: Write the Solution Design section (Approach, Inputs, Outputs, Assumptions and Limitations) of a challenge solution design. Use when drafting or revising "## Solution Design" in challenges/NN-*/solution-design.md.
---

# Section: Solution Design

The conceptual design. The brief requires, for every challenge: "the approach, required inputs, expected outputs, and key assumptions or limitations". The four sub-sections map one-to-one to that sentence.

## Sub-sections (fixed)

### Approach

- How the solution works, step by step, at the level an architect would whiteboard.
- One Mermaid diagram (flowchart or sequence) where it clarifies flow or responsibilities. Keep it readable on one screen.
- Cover the architecture, interface, security, data, and AI considerations the brief lists, where they apply.
- Name the human decision points and the role that owns each.

### Inputs

- What the solution needs, where it comes from, and who owns it.
- One small, synthetic example (YAML, JSON, or a table) that a reader can follow.

### Outputs

- What the solution produces and who consumes it.
- One small, synthetic example that is the result of processing the Inputs example. Input and output examples must agree.

### Assumptions and Limitations

- Assumptions: what must be true for the design to work (data availability, ownership, tooling, maturity).
- Limitations: what the design deliberately does not do, and where automation stops and expert judgement is required.

## Linked examples

Examples are small, synthetic, and reuse the same IDs across challenges so integration is visible. Before inventing an ID, search `challenges/` for one already in use. The chain to preserve:

rule (Challenge 2) → tollgate result (Challenge 3) → evidence record (Challenge 4), all carrying rule ID and rule version.

## Rules

- Compare against alternative designs in the **Trade-offs** section, not here. Approach explains the chosen design only.
- No real systems, names, or data. No fictional project narrative.
- If a design choice has not been agreed with the author, ask before writing it.
