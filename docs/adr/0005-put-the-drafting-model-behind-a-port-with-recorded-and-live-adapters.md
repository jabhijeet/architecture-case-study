# 0005. Put the drafting model behind a port, with recorded and live adapters and no silent fallback

- **Status:** Proposed
- **Date:** 2026-12-17
- **Challenge(s):** 5
- **Decision owner:** Head of Architecture India, with the CISO office for model hosting

## Context

The design must be vendor-neutral, the proof of concept must be testable without network access, and an AI failure must never be hidden from the person relying on the result. Under the EU AI Act and the firm's model risk expectations, every draft must show which model produced it.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. A drafting-model port with two adapters chosen by configuration: recorded responses (default, used by all tests) and a live model API; on failure, show the error, never switch automatically | Deterministic tests; vendor swap is one adapter; provenance records the mode and model of every draft | Live behaviour can drift from the recorded baseline, so evaluation must be re-run |
| B. Live model only | Always current | Tests need network and credentials; results not reproducible |
| C. Live model with automatic fallback to recorded responses | Demo never fails | Silently presents recorded output as live; breaks traceability |

## Decision

Use option A. The live adapter uses one vendor's API as an example; an enterprise-hosted model in an approved region replaces it through the same port. Every draft records its mode, model, and prompt version, and that lineage is carried into the gate's evidence record.

## Consequences

- Positive: vendor neutrality in practice, not only on paper; reproducible validation.
- Negative and accepted risks: two adapters to maintain.
- Controls impact: transparency on which model produced each fact; a kill switch is a configuration change.
- Reversibility: high.

## Validation

Every model or prompt change re-runs the labelled evaluation set in both modes before release.
