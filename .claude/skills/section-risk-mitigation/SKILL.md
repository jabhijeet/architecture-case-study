---
name: section-risk-mitigation
description: Write the Risk and Mitigation section of a challenge solution design. Use when drafting or revising "## Risk and Mitigation" in challenges/NN-*/solution-design.md.
---

# Section: Risk and Mitigation

The risks of adopting this design, as a risk owner would want to see them.

## Content

| ID | Risk | Category | Likelihood | Impact | Mitigation | Owner (role) |
|---|---|---|---|---|---|---|

- **Categories** to consider: control (a non-compliant change passes), delivery (governance slows teams), adoption (teams bypass the process), data quality (inputs are incomplete or wrong), technology (tooling fails or locks in), people (skills, key-person dependency across India and global teams), regulatory (evidence does not satisfy audit or supervisory expectations), and for AI: model error, bias, and over-reliance.
- **Likelihood and impact**: High, Medium, or Low.
- **Mitigation**: a concrete action, not "monitor closely". Say whether it prevents, detects, or corrects.
- **Owner**: a role, never a person.

## Rules

- Five to eight risks; the most material first.
- Include at least one risk that the design itself introduces (for example, false confidence in automated passes).
- Operational failures of the running solution belong in **What If Something Fails**; this section is about adoption and design risk.
