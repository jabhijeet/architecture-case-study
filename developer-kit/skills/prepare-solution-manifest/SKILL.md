---
name: prepare-solution-manifest
description: Draft or update solution.yaml for a delivery team from its design document, with a cited source for every value. Use when a team starts a new solution, changes its hosting, data, vendors or recovery targets, or is asked for its manifest before the Design gate.
---

# Prepare the solution manifest

The manifest is the team's declaration of the facts the governance rules check. A wrong fact here becomes a wrong gate decision, so every value needs a source and a named person confirms it.

## Steps

1. Call `list_manifest_fields` to get the fields and the values each accepts.
2. If the design document is one the governance service knows, call `draft_manifest` with its name. Otherwise read the team's design document yourself and propose values in the same form: field, value, and a verbatim sentence from the document that supports it.
3. Leave a field empty when the document does not state it. Never infer a classification, a region, a vendor, or a recovery target from what is usual. Missing facts give insufficient-information at the gate, which is safe; guessed facts can give a wrong pass, which is not.
4. List the open questions for the team: each empty field and who is likely to know (for example, the data owner for classification).
5. Show the proposed `solution.yaml` with a comment per field naming its source, and tell the user that a named reviewer must confirm, edit, or reject every field in the review page before the Design gate.

## Do not

- Confirm, edit, or finalise fields in the review workflow on the user's behalf.
- Copy values from another solution's manifest.
- Remove a field because it would fail a rule.
