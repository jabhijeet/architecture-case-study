---
name: log-prompt
description: Append an entry to docs/ai-prompt-log.md recording an AI prompt used in this case study, with context, verbatim ask, design decision, rejected alternatives, answer, and validation. Use at the end of every turn that answers a substantive prompt from the author.
---

# Log an AI prompt

The case study brief requires the author to disclose how AI assistants were used and how their outputs were validated. This log is that evidence. Its readers are the India Head and the Global Head of Architecture, so every entry must be meaningful to them.

## What to log

Log a prompt only if it shaped the design, the PoC, a decision, or the presentation. Do not log confirmations, typos, assistant settings, or prompts about the log itself.

## Steps

1. Open `docs/ai-prompt-log.md` and find the highest `PROMPT-NNN` id. The new id is that number plus one, zero-padded to three digits.
2. Add the new entry at the end of the matching phase section (Setup and Standards, Solution Design, Proof of Concept, Demonstration), using exactly the template below, and add its row to the **At a Glance** table. If the author made a decision in it, add it to **Decisions kept with the author**. Do not rewrite earlier entries; if one is wrong, add a new entry that corrects it and reference the old id. Ask, design decision, and rationale never name a real company or the setting in which the case study is assessed; the readers are the India Head and the Global Head of Architecture.
3. Fill every field. If a field does not apply, write "Not applicable" and say why in one clause.

## Template

```markdown
### PROMPT-NNN: <short title>

- **Date:** YYYY-MM-DD
- **Assistant:** <tool and model, e.g. Claude Code, Claude Opus 5.5>
- **Challenge(s):** <1-6, "setup", or "presentation">

**Context.** What state the work was in and why this prompt was needed. Two to four sentences.

**Ask.**
> <the author's request, faithful in meaning, edited only for spelling and clarity>

**Design decision.** What was decided or produced, stated as a decision.

**Why this option and not that.**

| Option | Verdict | Reason |
|---|---|---|
| <chosen option> | Chosen | <why it best fits the brief, the audience, or the constraints> |
| <alternative> | Rejected | <why it lost> |

**Answer.** Summary of what the assistant delivered, with links to the files created or changed.

**Validation.** How the output was checked: test run, manual review by the author, cross-check against the brief. If not yet checked, say "Pending author review".
```

## Rules

- **Ask** keeps the author's meaning exactly. Fix spelling and grammar; never add, drop, or soften a request.
- **Why this option and not that** needs at least one real rejected alternative. A table with only the chosen row, or a straw-man alternative, is incomplete.
- Keep the **Answer** short and link to files; the log is an index, not a copy of the deliverable.
- No assistant internals, session details, output-style settings, or placeholder text.
