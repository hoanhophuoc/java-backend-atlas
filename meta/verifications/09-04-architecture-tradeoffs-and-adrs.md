---
chapter: 09.architecture-tradeoffs-and-adrs
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Architecture Trade-offs and ADRs

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | ADRs capture justified architecture decisions with context, rationale, trade-offs, and consequences; the collection forms a decision log. | ADR GitHub Organization | yes |
| 2 | MADR template sections include Context and Problem Statement, Decision Drivers, Considered Options, Decision Outcome, Consequences, Confirmation (MADR 4.0; MADR 3.0 used Validation), Pros and Cons of the Options, and More Information; Status is an optional YAML front-matter field. MADR 3.0 merged positive/negative consequences into Consequences. | MADR documentation | yes, after wording correction |
| 3 | AWS Prescriptive Guidance describes ADRs as records of the decision, context, and consequences, with states and a lifecycle, forming a decision log. | AWS Prescriptive Guidance | yes |
| 4 | Spring Modulith verification and ArchUnit tests act as executable architecture fitness functions; `Documenter` generates module documentation from code. | Spring Modulith Verification/Documentation; ArchUnit User Guide | yes |
| 5 | Lab has 4 MADR-style ADRs with ADR-0002 superseded by ADR-0004, a trade-off matrix with QA-01–QA-04, 10-item review checklist, service canvas, and `ArchitectureArtifactsTest` (5 tests). | Local `code/java-architecture/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-architecture/`).
- [x] `./gradlew --no-daemon test build` in `code/java-architecture` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS with a wording correction: `Confirmation` is the MADR 4.0 heading while MADR 3.0 used `Validation`, and `Status` is an optional YAML front-matter field in MADR rather than a body heading. The packet and chapter were corrected; the lab's ADR files keep an explicit `## Status` heading for readability and are described as MADR-style.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
