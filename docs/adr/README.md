# Architecture decision records

Significant design choices, each with the options considered and why the others were rejected. Status stays Proposed until the author accepts it.

| ADR | Decision | Challenge(s) |
|---|---|---|
| [0001](0001-represent-governance-rules-as-yaml-with-a-small-operator-set.md) | Represent governance rules as YAML with a small operator set | 2, 3 |
| [0002](0002-run-tollgate-checks-inside-each-delivery-pipeline.md) | Run tollgate checks inside each delivery pipeline, with central rules and central evidence | 1, 3, 4 |
| [0003](0003-treat-missing-information-as-a-blocking-outcome.md) | Use four outcomes and treat missing information as blocking, never as a pass | 3, 4 |
| [0004](0004-implement-challenge-5-with-a-design-gate-slice.md) | Implement Challenge 5, extended with a Design-gate slice of Challenges 2 to 4 | 5, 2-4 |
| [0005](0005-put-the-drafting-model-behind-a-port-with-recorded-and-live-adapters.md) | Put the drafting model behind a port, with recorded and live adapters and no silent fallback | 5 |
| [0006](0006-expose-governance-to-ai-assistants-through-a-read-only-mcp-server.md) | Expose governance to AI assistants through a read-only MCP server and agent skills | 1-6 |
| [0007](0007-bind-gate-runs-to-catalogue-solutions-and-re-check-exceptions.md) | Bind gate runs to catalogue solutions and re-check every exception at the gate | 2, 3, 4 |
| [0008](0008-add-a-second-check-on-key-fields.md) | Add a second check on key fields: does the cited sentence support the value? | 5 |
