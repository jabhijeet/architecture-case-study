---
name: request-exception
description: Draft a time-limited exception request for a governance rule that a solution fails, with the risk, compensating controls, and exit plan the approver needs. Use when a pre-check or gate result shows a fail the team cannot fix before release.
---

# Draft an exception request

An exception is a risk decision taken by the rule owner. The assistant prepares a complete, honest request so the owner can decide quickly; it never approves one.

## Steps

1. Call `explain_rule` for the failing rule. If exceptions are not allowed, stop and say so: the design has to change.
2. Gather from the user: the solution, why the rule cannot be met now, the risk while it is not met, compensating controls already in place, the fix and its date.
3. Check the requested duration against the rule's maximum, which `explain_rule` reports as "for at most N days". Propose the shortest duration that covers the fix. The gate ignores an exception that runs longer, is approved by anyone but the named approver, or was granted against an earlier major version of the rule.
4. Draft the request with: rule ID and version, solution ID from the service catalogue, failing fact and value, risk statement, compensating controls, exit plan with date, requested expiry, approver role from the rule, and the requester.
5. Tell the user that the request goes through the exception workflow to the named approver, and that the gate will show **exception** only once it is approved and until it expires.

## Do not

- Suggest the requester approves their own exception.
- Understate the risk or claim compensating controls the user has not confirmed.
