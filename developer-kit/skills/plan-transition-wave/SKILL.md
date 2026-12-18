---
name: plan-transition-wave
description: Draft the intermediate states of a migration from current to target architecture and check every state against the governance rules before it is reached. Use when a team plans a move such as on-premises to cloud, a vendor change, or splitting a system.
---

# Plan a transition wave

Every intermediate state is live in production for a while, so each one must meet the rules, not only the target. The plan is a proposal; the solution architect and the rule owners validate the sequence.

## Steps

1. Write the current and target manifests (use `prepare-solution-manifest` if needed).
2. List the differences field by field: these are the gaps.
3. Propose an order of steps that changes as few facts at a time as possible, and write the manifest of each intermediate state.
4. Call `precheck_manifest` on every intermediate state and on the target. A state that would fail or lack information is not allowed: reorder the steps, add a step (for example, complete a vendor assessment first), or flag it for an exception decision.
5. Present the plan as a table: state, what changes, pre-check result, dependency or decision needed, owner.
6. Name what needs human validation: dependencies the manifest cannot show, timing, and any exception.

## Do not

- Skip the pre-check of an intermediate state because it is short-lived.
- Present the plan as approved.
