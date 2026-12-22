---
name: architecture-review
description: Review a case study artefact (design document, governance rule, tollgate logic, evidence record, AI capability, transition plan, or slide) from the Head of Architecture point of view before presenting it. Checks brief coverage, controls, operating model, explainability, and evaluation criteria. Use before showing any deliverable to the author as finished.
---

# Head of Architecture review

Review the artefact as its two readers would: the Platform Architecture Lead (how the function runs and scales across regions) and the Global Head of Architecture (fit with global standards, governance, and controls). Report findings; do not rewrite the artefact unless asked.

## Lenses

Work through each lens and note only real gaps.

1. **Brief coverage.** Does it answer every part of the challenge it addresses, as listed in `AGENTS.md`? For challenge 3, are all four outcomes (pass, fail, exception, insufficient-information) and escalation handled? For challenge 5, are data quality, lineage, evaluation, human oversight, monitoring, and safe production use all covered?
2. **Integration.** Do rule IDs and versions flow through checks into evidence? Does the artefact fit the shared data model, or does it invent a parallel one?
3. **Controls.** Are technology, data, security, risk, and regulatory controls preserved? Is each automated decision backed by evidence a second-line function or auditor could inspect? Is the regulatory frame in `AGENTS.md` reflected where relevant, at the level of principle?
4. **Human decision points.** Is it clear where automation stops and which role decides? Is there a defined exception path with an owner, an expiry, and an approval record?
5. **Operating model.** Who owns, changes, and approves the rules? How does this scale across delivery teams and across the India and global architecture teams? Is it practical for engineers, not only for architects?
6. **Explainability.** Could the author explain every element in their own words under questioning? Flag anything clever, opaque, or unjustified.
7. **Honesty.** Is implemented work clearly separated from designed-only work? Are limitations and the path to production stated?
8. **Constraints.** Synthetic data only, mock interfaces, vendor-neutral, no company names, branding, or confidential information.

## Output

A short list, most important first. For each finding: the lens, the location, the gap, and a concrete fix. End with a one-line verdict: ready to show, ready after fixes, or needs rework.
