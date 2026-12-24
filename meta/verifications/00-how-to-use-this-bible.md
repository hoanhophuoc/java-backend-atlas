---
chapter: 00.how-to-use-this-bible
verifier: fresh-context internal audit and source check
date: 2026-12-23
result: pass
---

# Verification: How to Use This Bible

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Status lifecycle and required frontmatter match `meta/frontmatter-schema.md` and `meta/authoring-protocol.md`. | official/internal packet + local files | yes |
| 2 | Gate commands match `AGENTS.md` and `scripts/`; lab command uses wrapper and Java 27 toolchain. | official/internal packet + local files | yes |
| 3 | Walkthrough matches `code/java27-overview/` (10 tests including `Java27PlatformTest`). | official/internal packet + local files | yes |

## Code and gates

- [x] Repository gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`, `python3 -m unittest discover -s tests -v`.
- [x] Referenced lab modules build on Java 27 / Gradle 9.9.4 (139 tests across 13 labs).
- [x] Internal file links and command examples resolve in the repository.

## Findings

No findings; internal doc links resolve and gates pass.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with
`verified_at: 2026-12-23`.
