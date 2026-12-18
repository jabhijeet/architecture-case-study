# Developer Kit: Governance in the Developer's Assistant

Architecture governance helps delivery teams most when it answers their questions where they already work: in the IDE and the AI assistant. This kit gives them two things:

- **An MCP server** (Model Context Protocol, an open standard) that any MCP-capable assistant can call: to understand the rules, draft and pre-check a manifest, and read gate evidence.
- **Agent skills** that teach the assistant the team's governance procedures step by step, in the open Agent Skills format (a folder with a `SKILL.md`).

The tools read and advise. They never confirm a manifest, run the binding gate, approve an exception, or merge a rule: those stay with named people. A worked example of the kit in use is in [`examples/developer-tooling.md`](../examples/developer-tooling.md).

## Set up (five minutes)

1. Start the governance service, the proof of concept: `mvn -f "challenges/05-ai-architecture-intelligence/poc/pom.xml" spring-boot:run`. The MCP endpoint is `http://localhost:8080/mcp`.
2. Connect your assistant. With Claude Code:

   ```bash
   claude mcp add --transport http architecture-governance http://localhost:8080/mcp
   ```

   To share the server with your whole team, add `--scope project`, or copy [`example.mcp.json`](example.mcp.json) to your repository root as `.mcp.json`. Other MCP-capable assistants (for example GitHub Copilot or Cursor) take the same URL in their own MCP settings.
3. Add the skills. Copy the folders in [`skills/`](skills/) into your repository's `.claude/skills/` (Claude Code), or into the skills folder of any assistant that supports Agent Skills. The assistant uses a skill when the request matches its description, or when you name it, for example `/precheck-design-gate`.

In production, the platform team in Pune runs one shared, authenticated MCP endpoint per environment instead of a local service; nothing changes for developers except the URL.

## MCP tools

| Tool | What it does | Challenge | Changes anything? |
|---|---|---|---|
| `list_rules` | Rules in the released bundle, with version, owner, and gates | 2 | No |
| `explain_rule` | One rule in plain words: why, when it applies, facts read, outcomes, exception policy, escalation | 2 | No |
| `list_manifest_fields` | The `solution.yaml` fields and their accepted values | 1, 5 | No |
| `precheck_manifest` | Advisory run of the Design gate on draft values; same rules, enrichment, and exceptions as the real gate; not stored, not evidence | 3 | No |
| `draft_manifest` | The manifest assistant drafts `solution.yaml` from a design document, with a citation per value | 5 | Creates an unconfirmed draft for human review |
| `get_evidence` | A Design gate evidence record: decision, per-rule outcome, facts used, who confirmed the manifest | 4 | No |

Deliberately not offered: confirming or editing fields, finalising a manifest, running the binding Design gate, approving an exception, publishing a rule.

## Skills

| Skill | Use it when | Uses |
|---|---|---|
| [`prepare-solution-manifest`](skills/prepare-solution-manifest/SKILL.md) | Starting or changing a solution's manifest | `list_manifest_fields`, `draft_manifest` |
| [`precheck-design-gate`](skills/precheck-design-gate/SKILL.md) | "Will this design pass?" before a pull request | `precheck_manifest`, `explain_rule` |
| [`propose-governance-rule`](skills/propose-governance-rule/SKILL.md) | Automating a checkable sentence of a standard | `list_rules`, `explain_rule`, `precheck_manifest` |
| [`request-exception`](skills/request-exception/SKILL.md) | A fail the team cannot fix before release | `explain_rule` |
| [`plan-transition-wave`](skills/plan-transition-wave/SKILL.md) | Planning a migration in safe intermediate states | `precheck_manifest` |

## Guardrails

- **Advice, not decisions.** Pre-checks say "advisory" in every answer; only the gate on a reviewer-confirmed manifest is binding.
- **Same engine.** The pre-check uses the gate's own evaluator and rule bundle, so a developer is never told one thing by the assistant and another by the gate.
- **Missing facts never pass.** The skills tell the assistant to leave unknown facts empty rather than guess them.
- **Local by default.** The service listens on 127.0.0.1 only, so other machines cannot reach it; the endpoint also refuses requests from other web origins (DNS-rebinding protection) and exposes no write tool beyond creating an unconfirmed draft. It has no authentication, so do not expose it on a network. Production adds authentication through enterprise identity and per-tool audit logging.
- **Owned like code.** The platform team owns the MCP server; skill changes go through pull-request review, like rules.
