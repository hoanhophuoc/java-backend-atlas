## Problem

What user or system problem does this change solve? Link the issue.

## Change

What changed, and which alternatives were rejected? Keep this focused on behavior, not a file list.

## Tests

Which automated tests prove the change and its failure paths?

```bash
./gradlew --no-daemon test build
```

## Risk

What can break, who is affected, and how is it detected?

## Rollback

How do we revert or disable the change safely? Include a feature-flag or revert step.
