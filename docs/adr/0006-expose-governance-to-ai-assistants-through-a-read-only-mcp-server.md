# 0006. Expose governance to AI assistants through a read-only MCP server and agent skills

- **Status:** Proposed
- **Date:** 2026-12-18
- **Challenge(s):** 1 to 6
- **Decision owner:** Head of Architecture India (platform), with the CISO office for access and audit

## Context

Developers increasingly ask an AI assistant in the IDE before they ask an architect. If governance is not available there, the assistant answers from general knowledge, which can contradict the firm's rules. Automating governance (Challenges 1 to 4) only pays off if teams can find out early, in their own tools, why a design would pass or not. At the same time, an assistant must not take decisions that controls reserve for named people.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. A read-and-advise MCP server over the gate's own evaluator and rule bundle, plus versioned agent skills for the governance procedures | One answer everywhere; works with any MCP-capable assistant; open standards; decisions stay in the workflow | A service and a set of skills to run and keep current |
| B. A plugin or extension for one assistant or IDE | Richer user interface in that tool | Vendor lock-in; teams on other tools get nothing; logic duplicated per tool |
| C. Documentation and prompt templates only | Nothing to run | Assistants paraphrase and drift from the rules; no pre-check; no evidence access |
| D. An MCP server that can also confirm manifests, run the gate, or approve exceptions | Fewer clicks | Puts control decisions in an agent's hands; breaks segregation of duties and the human oversight expected under the EU AI Act |

## Decision

Use option A. Tools read and advise: `list_rules`, `explain_rule`, `list_manifest_fields`, `precheck_manifest` (advisory, never stored), `draft_manifest` (creates an unconfirmed draft only), and `get_evidence`. Five skills cover the procedures of Challenges 1 to 6. The server supports the current MCP protocol version and the earlier initialize-based versions so that every assistant in use can connect, and refuses requests from other web origins.

## Consequences

- Positive: teams find problems before the gate; the architecture team answers fewer routine questions; the assistant's answers are the rules' answers.
- Negative and accepted risks: one more platform service; skills must change when rules or procedures change, which is why they are versioned and reviewed like rules.
- Controls impact: no control decision moves to an agent. Production adds authentication through enterprise identity, per-tool audit logging, and rate limits.
- Reversibility: high; the server is a thin adapter over existing use cases.

## Validation

Nineteen automated tests cover both protocol versions, every tool, the origin check, and a pre-check for a solution not in the catalogue. In the pilot, measure pre-checks per gate run and the share of gate failures that a pre-check would have caught.
