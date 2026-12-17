# 0002. Run tollgate checks inside each delivery pipeline, with central rules and central evidence

- **Status:** Proposed
- **Date:** 2026-12-17
- **Challenge(s):** 1, 3, 4
- **Decision owner:** Head of Architecture India (platform), with release management

## Context

Every production change must be traceable to the controls it satisfies, and teams need fast feedback where they work. Delivery teams use different pipeline technologies and work across time zones from Pune to the Americas, so the check cannot depend on a meeting or on a single central service being reachable at all hours.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. A centrally owned, versioned governance step that runs inside each team's pipeline at the Design and Release gates; rule bundle pinned centrally; evidence written to one central repository | Feedback in minutes in the engineer's workflow; no central runtime dependency; one place for evidence | The check runs on team infrastructure, so its integrity must be engineered |
| B. A central policy decision service called by every pipeline, with continuous compliance across design, build, and runtime | Strongest integrity; covers drift after release | High build and run cost; a critical dependency for every pipeline in every time zone; needs mature enterprise data |
| C. A governance portal with checklists and ARB sign-off at each gate | Familiar; little technology | Slow, inconsistent, evidence is documents rather than data |

## Decision

Use option A. Protect integrity in three ways: teams include the step but cannot edit it; the rule bundle version is set centrally per gate; every evidence record is signed with the pipeline identity, the deployment process refuses to deploy without one, and a reconciliation compares deployments with evidence to detect bypass.

## Consequences

- Positive: routine compliant change goes ahead without a meeting; the ARB spends its time on exceptions and high-risk solutions.
- Negative and accepted risks: the template, signing, and reconciliation must be built and run by the Pune platform team.
- Controls impact: the gate decision becomes automated and reproducible; exception approval and high-risk review stay human.
- Reversibility: high. The evaluator is the same code in a pipeline step or a central service, so option B can be adopted later without changing rules or evidence.

## Validation

Pilot: 100% of pilot releases produce an evidence record and the reconciliation finds no gaps. Revisit when runtime drift becomes the dominant risk.
