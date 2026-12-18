---
name: propose-governance-rule
description: Turn a checkable sentence from an architecture, security, data, or resilience standard into a draft governance rule in YAML, with test cases, ready for the rule owner's review. Use when an architect or control owner wants to automate a standard, or when a manual review keeps checking the same fact.
---

# Propose a governance rule

Rules are owned by a control function and approved by its owner, never by the assistant. This skill produces a draft pull request; the owner decides.

## Steps

1. Call `list_rules` and `explain_rule` on one or two existing rules to match the format and avoid duplicates.
2. Check the requirement is checkable: it must depend only on facts in the manifest or an enterprise source. If it needs judgement (for example "the design is well structured"), stop and recommend a manual review step instead.
3. Draft `<RULE-ID>.yaml` in the bundle format: `id`, `version: 1.0.0`, `title`, `owner`, `status: draft`, `rationale`, `source`, `scope` (gates and `applies_when`), `inputs`, `outcomes` (`insufficient_information_when` if needed, `pass_when`, `otherwise: fail`), `exception`, `escalation`, `messages`. Use only the operators `missing`, `equals`, `in`, `not_in`, `all_in`, `any_in`, `at_most_by`, `all`, `any`.
4. Write test cases as manifest values with the expected outcome: at least one pass, one fail, one insufficient-information, and one not-applicable if the rule has a scope. Check each with `precheck_manifest` once the rule is loaded in a test environment.
5. If the rule needs a manifest field that does not exist, say so: the manifest schema change is a separate decision for the architecture team.
6. Prepare the pull request description: the standard it implements, the owner who must approve, and the test table.

## Do not

- Mark a rule active or merge it.
- Invent a standard, a section number, or an owner. Ask the user for them.
