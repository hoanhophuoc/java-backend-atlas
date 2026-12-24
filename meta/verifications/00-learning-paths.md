---
chapter: 00.learning-paths
verifier: fresh-context internal audit and source check
date: 2026-12-23
result: pass
---

# Verification: Learning Paths: Junior to Staff

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Layer graph and volumes match `meta/coverage-matrix.md` and volume READMEs. | official/internal packet + local files | yes |
| 2 | Verified chapter/lab references match `meta/STATE.md` (7 Java + 6 Spring verified chapters, 13 labs). | official/internal packet + local files | yes |
| 3 | Java 27 / Spring Boot 4.2.1 baseline matches `sources/registry/versions.yaml` and official pages. | official/internal packet + local files | yes |

## Code and gates

- [x] Repository gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`, `python3 -m unittest discover -s tests -v`.
- [x] Referenced lab modules build on Java 27 / Gradle 9.9.4 (139 tests across 13 labs).
- [x] Internal file links and command examples resolve in the repository.

## Findings

No blocking findings; plan is guidance, not a claim of external certification.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with
`verified_at: 2026-12-23`.
