# 0008. Add a second check on key fields: does the cited sentence support the value?

- **Status:** Proposed
- **Date:** 2026-12-27
- **Challenge(s):** 5
- **Decision owner:** Platform Architecture Lead, with the Chief Data Officer for the choice of key fields

## Context

The citation check removes values with no real source, but it cannot catch a wrong reading of a real quote. In the evaluation set the model proposed `data.classification = confidential` for `market-data-ingest`, citing "our confidential market feeds contract". The quote is real; "confidential" describes the contract, not the data, and the document says "Price data is classified internal." The wrong value would have made data-residency rule DATA-002 apply and fail the service at the gate. Only the reviewer stood between that reading and the gate. The idea for a narrow second check came from a reader of the published write-up.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. Second check on key fields: a separate call asks only whether the cited sentence entails the value, and names any contradicting sentence; disputes flag the field, never change it | Targets exactly the failure the citation check misses; cheap (key fields only); explainable; the reviewer keeps the decision | One more model call per key field; can raise false alarms; needs its own evaluation |
| B. Ask the drafting model to re-check its own answer | No new component | Shares the same blind spot; tends to agree with itself |
| C. Derive classification by rule from cited data categories (for example, client contact data means confidential) | Deterministic and auditable; governance as code | Needs a data-category taxonomy owned by the Chief Data Officer that does not exist yet; covers classification only |
| D. Rely on the reviewer alone | No change | The reviewer sees a real quote and a plausible value; this is the gap |

## Decision

Use option A for `hosting.model`, `hosting.region` and `data.classification`, the fields that decide whether a data-protection rule applies. The check sees the whole cited sentence and the allowed values, not the drafting model's reasoning. Only "entailed" verifies; "not entailed" and "cannot tell" dispute. A contradicting sentence is shown only if it is in the document word for word. A dispute adds an open question and marks the field; it never changes the value, because a corrected value would be another unverified model answer. The confirmed manifest records the check's result per key field, so evidence shows when a reviewer kept a disputed value. Option C is the next step once the taxonomy exists.

## Consequences

- Positive: the known failure is now flagged with its reason and the contradicting sentence; the evaluation reports errors caught and false alarms separately.
- Negative and accepted risks: false alarms cost reviewer time and can teach reviewers to ignore the flag, so the false-alarm rate is a release threshold. Recorded verdicts prove the flow, not the live model's accuracy.
- Controls impact: strengthens human oversight (EU AI Act principle) by giving the reviewer a reason to look, without moving any decision to the model.
- Reversibility: high; `governance.ai.verification.enabled=false` marks key fields "not checked" and leaves drafting and the gate unchanged.

## Validation

Tests cover: only key fields go to the check, with their whole sentence; a disputed field keeps its value and raises an open question with the contradiction; a contradiction not in the document is dropped; the switched-off check marks fields "not checked"; the confirmed manifest records a kept disputed value; and an end-to-end run disputes the `market-data-ingest` classification. On the labelled set, recorded verdicts give 11 key fields checked, 1 wrong value caught, 0 missed, 0 false alarms. The live verifier is evaluated on the 30-50 document set, with seeded wrong values, before any pilot.
