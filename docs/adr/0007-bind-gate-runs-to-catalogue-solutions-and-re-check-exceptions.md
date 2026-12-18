# 0007. Bind gate runs to catalogue solutions and re-check every exception at the gate

- **Status:** Proposed
- **Date:** 2026-12-18
- **Challenge(s):** 2, 3, 4
- **Decision owner:** Head of Architecture India, with the rule owners and the second line for the exception policy

## Context

An independent review of the proof of concept found two control gaps. First, the gate identified a solution by the name of its design document, and exceptions and evidence were keyed on that name, so any document submitted under the name of a solution that holds an exception would inherit it. Second, the gate accepted any exception the register marked approved, without checking it against the rule: not who approved it, not how long it runs, not which rule version it was granted against. A rule tightened in a new major version would still be waived by an exception granted against the old one. Supervisors expect an exception to be a time-limited risk decision by the accountable owner (DORA ICT risk management; national IT risk expectations such as MaRisk).

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. Gate runs name a service-catalogue solution ID; the reviewer who confirmed the manifest must be accountable for it; the gate re-checks each exception against the rule's policy | Closes both gaps where the decision is taken; simple to explain; evidence shows what was checked | The catalogue becomes a dependency of the gate; rules must state their exception policy completely |
| B. Keep document names; rely on the exception workflow to enforce approver and duration | No change to the gate | The gate trusts a register it cannot verify; one register defect waives controls silently; does not solve exception borrowing |
| C. Signed exceptions verified cryptographically at the gate, with identity-bound reviewers | Strongest assurance | Needs enterprise identity and signing infrastructure the proof of concept does not have; designed for production, not chosen now |

## Decision

Use option A. The Design gate request names a solution ID from the service catalogue, never a document or repository name. The gate runs only if the person who finalised the manifest is listed as an accountable reviewer for that solution. An exception covers a fail only if it is for that solution and rule, was approved by the approver the rule names, runs no longer than the rule's `max_duration_days`, was granted against the same major version of the rule, and has not expired; otherwise the fail stands and the reason is recorded. A new minor or patch version keeps existing exceptions; a new major version needs a new one. The evidence record adds the rule bundle digest and every exception the gate considered, so the decision can be re-run. Rules carry `status`, `effective_from`, and `review_by`; a released bundle holds only active rules, and a rule not yet in force is not applied.

## Consequences

- Positive: an exception cannot be borrowed by renaming a document; a register error cannot waive a control; a rule edited without a version change is visible in the digest.
- Negative and accepted risks: teams must be registered in the catalogue before their first gate run; accountable-reviewer lists need an owner (the domain architect for each portfolio) and must be kept current.
- Controls impact: strengthens the exception control and its evidence. In the proof of concept the reviewer name is free text, so the accountability check is only as strong as that name; production binds it to enterprise identity (option C's identity part).
- Reversibility: high; the checks are in one evaluator method and one service method.

## Validation

Automated tests cover each exception check (wrong approver, too long, older major version, minor version still valid, expired), a rule not yet in force, an inactive rule and a mismatched rule ID rejected at load, the bundle digest changing when a rule file changes, a gate run refused for an unknown solution and for a reviewer not accountable for the solution, and the evidence record compared field by field with the recorded output. They run on every pull request.
