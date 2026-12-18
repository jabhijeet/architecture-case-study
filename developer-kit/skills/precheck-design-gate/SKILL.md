---
name: precheck-design-gate
description: Pre-check a solution's manifest against the Design gate rules before it is submitted, explain every outcome, and say what would fix it. Use when a developer asks whether a design will pass governance, before raising a pull request that changes solution.yaml, or after a gate result they do not understand.
---

# Pre-check the Design gate

A pre-check runs the same rules, enrichment and exceptions as the real gate, so it cannot disagree with it. It is advisory: nothing is stored and it is not evidence.

## Steps

1. Get the manifest values from `solution.yaml` in the repository, or from the user.
2. Call `precheck_manifest` with the solution name and the values. If it returns an error about a field, fix the value using `list_manifest_fields` and call again.
3. Report the predicted gate decision first, then one line per rule.
4. For each outcome other than pass or not-applicable, call `explain_rule` and tell the user, in plain words:
   - **fail**: what the rule requires and the design change that would meet it.
   - **insufficient-information**: which fact is missing or not final, and who provides it (the rule's escalation route names the role).
   - **exception**: the exception ID and its expiry, and that the team should plan the fix before that date.
5. End by reminding the user that the binding result comes from the Design gate on the reviewer-confirmed manifest.

## Do not

- Suggest removing or changing a fact so a rule passes unless the design itself changes.
- Present a pre-check result as evidence or as approval.
- Suggest an exception for a rule whose policy does not allow one (`explain_rule` says so).
