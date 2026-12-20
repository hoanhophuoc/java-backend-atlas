# Independent Verification Template

```markdown
---
chapter: volume.chapter-id
verifier: <subagent / person>
date: YYYY-MM-DD
result: pass | fail
---

# Verification: <Chapter Title>

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|

## Version-specific checks

- [ ] Pinned versions match `sources/registry/versions.yaml` (verified at date)
- [ ] Deprecated/removed list matches official release notes
- [ ] New features described match official docs

## Code checks

- [ ] Snippets correspond to files in `code/`
- [ ] Build/test output captured: `<command>` -> PASS

## Findings

1. [blocking/minor] ...

## Verdict

pass / fail — reasons.
```
