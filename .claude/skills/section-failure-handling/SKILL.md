---
name: section-failure-handling
description: Write the "What If Something Fails" section of a challenge solution design, covering detection, fallback, and recovery. Use when drafting or revising "## What If Something Fails" in challenges/NN-*/solution-design.md.
---

# Section: What If Something Fails

Shows operational resilience thinking, in the spirit of DORA: governance must keep working, or fail safe, when its automation does not.

## Content

| Failure scenario | Detection | Immediate fallback | Recovery | Owner (role) |
|---|---|---|---|---|

Cover at least:

- **Technical**: the check service, rule repository, evidence store, or AI model is unavailable or returns errors.
- **Wrong result**: a check passes something it should not (false pass) or blocks something valid (false fail).
- **Data**: inputs are missing, stale, or malformed.
- **Process**: an exception is not reviewed before expiry, or an approver is unavailable.
- **Adoption**: teams bypass the tollgate.

## The fail-safe principle

State it explicitly: **automation failure never results in a silent pass.** When the system cannot decide, the outcome is insufficient-information or a manual review, never pass. Name the manual fallback route and who staffs it.

## Rules

- Each detection is a concrete signal (an alert, a reconciliation, an audit sample), not "we would notice".
- Distinguish fail-safe (block or route to a human) from fail-open (allow with retrospective review), and justify any fail-open case with a business reason and a compensating control.
- Link to the risk IDs in Risk and Mitigation where a failure realises a listed risk.
