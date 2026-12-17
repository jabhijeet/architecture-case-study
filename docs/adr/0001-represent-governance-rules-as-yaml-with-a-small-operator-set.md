# 0001. Represent governance rules as YAML with a small operator set

- **Status:** Proposed
- **Date:** 2026-12-17
- **Challenge(s):** 2, 3
- **Decision owner:** Global Head of Architecture, with the rule owners in each control function

## Context

Checkable standards must become version-controlled, machine-readable rules. The people accountable for those standards (security, data, third-party risk, operational resilience) must be able to read and approve the rules they own, because supervisors expect controls to be owned and consistently applied (DORA ICT risk management; national supervisory IT requirements). The platform team that evaluates the rules sits in Pune; the owners sit in Frankfurt and approve asynchronously.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. One YAML file per rule, validated by a JSON Schema, with a small operator set (missing, equals, in, not in, all in, any in, at most by, all, any) | Owners can read and approve their rules in a pull request; easy to validate and test; simple evaluator anyone can explain | Limited expressiveness; we maintain a small evaluator |
| B. A general policy-as-code language and engine (for example Open Policy Agent with Rego; swappable for any similar engine) | Very expressive; mature tooling and testing | Control owners cannot read the language, so approval becomes a formality; more platform to run |
| C. Rules as code classes inside the checking application | Unlimited flexibility; type-safe | Every rule change needs a developer and a release; owners cannot see what they approve |

## Decision

Use option A. Each rule carries its ID, semantic version, owner, rationale, source standard, scope, required inputs, outcome conditions, exception policy, and escalation route. Anything that needs judgement stays a manual review (Challenge 4) instead of becoming a complex rule.

## Consequences

- Positive: owner accountability is real, because the owner reads and approves the exact rule that runs. The proof of concept shows the format working: `challenges/05-ai-architecture-intelligence/poc/examples/rules/`.
- Negative and accepted risks: some requirements cannot be expressed and are split into simpler rules or left manual; the evaluator is ours to maintain.
- Controls impact: rule logic becomes automated and versioned; judgement-based standards stay manual and are listed in the rule catalogue with a named reviewer.
- Reversibility: moderate. The rule content (scope, inputs, outcomes) can be translated mechanically into a policy language if option B is chosen later; the evidence format does not change.

## Validation

Revisit when the catalogue passes about 100 rules or when more than 10% of proposed rules cannot be expressed with the operator set.
