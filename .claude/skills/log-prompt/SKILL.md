---
name: log-prompt
description: Append an entry to docs/ai-prompt-log.md recording an AI prompt used in this case study, with context, verbatim ask, design decision, rejected alternatives, answer, and validation. Use at the end of every turn that answers a substantive prompt from the author.
---

# Log an AI prompt

The case study brief requires the author to disclose how AI assistants were used and how their outputs were validated. This log is that evidence. Its readers are the Platform Architecture Lead and the Global Head of Architecture, so every entry must be meaningful to them.

## What to log

Log a prompt only if it shaped the design, the PoC, a decision, or the presentation. Do not log confirmations, typos, assistant settings, or prompts about the log itself.

## Steps

1. Open `docs/ai-prompt-log.md` and find the highest `PROMPT-NNN` id. The new id is that number plus one, zero-padded to three digits.
2. Add the new entry at the end of the matching phase section (Setup, Solution Design, Proof of Concept, Demonstration), using exactly the template below, and add its row to the **At a Glance** table. If the author made a decision in it, add a row to **What stayed with the author**; if something is left unverified, add it to **Still open**. Write for the Platform Architecture Lead: decisions and their consequences, not tool names, file formats, or implementation detail. Do not rewrite earlier entries; if one is wrong, add a new entry that corrects it and reference the old id. Ask, design decision, and rationale never name a real company or the setting in which the case study is assessed; the readers are the Platform Architecture Lead and the Global Head of Architecture.
3. Fill every field. If a field does not apply, write "Not applicable" and say why in one clause.

## Template

```markdown
### PROMPT-NNN: <short title>

*YYYY-MM-DD · <tool and model, e.g. Claude Code, Claude Opus 5.5> · <challenge(s), "Setup", or "presentation">*

**Context.** What state the work was in and why this prompt was needed. One to three sentences.

**Ask.**
> <the author's request, faithful in meaning, written as a direct instruction>

**Decision.** What was decided, stated as a decision and its consequence.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| <chosen option> | Chosen | <why it best fits the brief, the audience, or the constraints> |
| <alternative> | Rejected | <why it lost> |

**Answer.** One line naming what was delivered, with links to the main files.

**Validation.** How the output was checked: test run, manual review by the author, cross-check against the brief. If not yet checked, say "Pending author review".
```

## Rules

- **Ask** keeps the author's meaning exactly, written as a clear, direct instruction from a senior leader: imperative voice, decisions stated as decisions ("My decisions: ..."), no hedging ("I was thinking", "can you", "a bit unclear"), no questions where a direction was meant. Never add, drop, or soften a request.
- **Why this option and not that** needs at least one real rejected alternative. A table with only the chosen row, or a straw-man alternative, is incomplete.
- Keep the **Answer** short and link to files; the log is an index, not a copy of the deliverable.
- No assistant internals, session details, output-style settings, or placeholder text.
