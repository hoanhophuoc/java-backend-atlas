# Code review checklist

Review the change, not the author. Separate blocking defects from optional suggestions.

## Blocking checks

- [ ] R1 Correctness: the change matches the stated intent and handles edge cases.
- [ ] R2 Security: input validation and authorization are enforced at the boundary.
- [ ] R3 Tests: assertions cover behavior and at least one failure path.
- [ ] R5 Rollback: risky changes have a feature flag or revert path.

## Non-blocking checks

- [ ] R4 Readability: names and control flow are clear without reading commit history.
- [ ] Automated formatting, lint, and build checks pass before human review.

## Review comments

Use severity labels: `blocker:` for correctness/security/data loss, `suggestion:` for optional
improvements, `question:` for missing context. Reply to every blocker with a fix or a reasoned
decision, then re-request review. Do not rewrite another author's shared branch.
