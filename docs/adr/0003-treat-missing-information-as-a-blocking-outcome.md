# 0003. Use four outcomes and treat missing information as blocking, never as a pass

- **Status:** Proposed
- **Date:** 2026-12-17
- **Challenge(s):** 3, 4
- **Decision owner:** Global Head of Architecture, with the ARB chair

## Context

A gate that guesses when data is missing is a control weakness, and in a new estate data is often missing: manifests are incomplete, vendor assessments are in progress, enterprise sources are unavailable. The outcome model is shared by the rules, the checks, and the evidence (Challenges 2 to 4), so it is costly to change later.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. Four outcomes: pass, fail, exception, insufficient-information; fail and insufficient-information block, each routed to a named role with a response time | Missing data is visible, owned, and never mistaken for compliance; exceptions are explicit and expire | More outcomes to explain; teams can be blocked for data gaps rather than real failures |
| B. Pass or fail only; missing data counts as fail | Simple | Teams cannot tell a real failure from a gap, so they contest rules; data owners are never asked to fix their sources |
| C. Missing data gives an advisory warning and the gate passes | Least friction | Silent pass on unknown facts; unacceptable for a control |

## Decision

Use option A. The evaluator checks in a fixed order: scope, then insufficient-information conditions, then the pass condition, then the exception lookup. A fact needed at any step that is missing gives insufficient-information. Only a fail can become an exception, and only through an approved, unexpired exception for that solution and rule. Automation failures follow the same principle: they block or route to a person, never pass.

## Consequences

- Positive: every gap has an owner and a due date, and metrics on insufficient-information outcomes show which data sources need fixing.
- Negative and accepted risks: early in adoption, gates block more often; this is contained by an advisory phase before blocking.
- Controls impact: the proof of concept implements this logic (`TollgateEvaluator`), with a test for every outcome path.
- Reversibility: low. Changing the outcome model changes rules, evidence, and metrics together.

## Validation

Insufficient-information outcomes resolved within the agreed time in more than 90% of cases; their share falls as enrichment sources and the manifest assistant (Challenge 5) mature.
