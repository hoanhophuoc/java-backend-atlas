---
chapter: 00.source-tiers-and-verification
verifier: fresh-context internal audit and source check
date: 2026-12-23
result: pass
---

# Verification: Source Tiers and the Verification Workflow

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Source hierarchy matches `AGENTS.md` rule 1. | official/internal packet + local files | yes |
| 2 | Packet and verification fields match templates and authoring protocol. | official/internal packet + local files | yes |
| 3 | Worked G1 claim matches JEP 523, packet, chapter 01, GC lab, and verification record. | official/internal packet + local files | yes |

## Code and gates

- [x] Repository gates: `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`, `python3 -m unittest discover -s tests -v`.
- [x] Referenced lab modules build on Java 27 / Gradle 9.9.4 (139 tests across 13 labs).
- [x] Internal file links and command examples resolve in the repository.

## Findings

No blocking findings; example trace is reproducible.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with
`verified_at: 2026-12-23`.
