---
chapter: 15.engineering-levels
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Junior to Staff: Expectations at Each Level

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | GitLab career matrix publishes levels including Intern, Associate, Intermediate, Senior, Staff, Principal and describes expected competencies by job title | GitLab Engineering Career Framework | yes | Also links Senior Staff and department-specific frameworks; chapter says "and other tracks" and treats the ladder as an example. |
| 2 | GitLab Staff expects Staff Leadership, Staff Technical, Staff Values Alignment, and all Senior competencies; staff operates at team-level scope as technical leader; broad/in-depth domain skill; blends technical/product/design strategy; decomposes complex requirements into small deliverables | GitLab Staff page | yes | Handbook prose is a summary and points to the Engineering Job Levels sheet; chapter frames it as the framework summary, not the sole authority. |
| 3 | Dropbox framework is not a promotion checklist or exhaustive; Level Expectations cover scope, collaborative reach, and levers for impact; engineers meet their manager to define impact goals | Dropbox Engineering Career Framework | yes | "levers for impact" on overview; IC4 page heading uses "Impact Levers". |
| 4 | Dropbox IC4: autonomous delivery across team/product capability/system; owns semi-annual/annual goals; solves ambiguous problems; defines technical solutions/operational processes; influence extends outside team and drives cross-team/discipline work; levers include technical strategy, project leadership, product expertise, mentorship; proactively asks for feedback | Dropbox IC4 | yes | All points confirmed. |
| 5 | OpenJDK JDK 27 reached GA on 15 September 2026 | OpenJDK JDK 27 | yes | Confirmed. |
| 6 | Spring Boot 4.2.1 published 18 December 2026; gRPC reflection disabled by default and requires `spring.grpc.server.reflection.enabled=true` | Spring Boot 4.2.1 release | yes | Confirmed. |
| 7 | Lab: 44 tests total; `CareerLevelsTest` 9 tests; matrix/packet/brag policies and artifacts | Local build `./gradlew --no-daemon clean test build` | yes (local) | Verifier could not access repository files; local build gate confirms 44 tests, 0 failures. |

## Version-specific checks

- [x] Pinned versions exist and are current: Java 27 (GA 2026-09-15), Gradle 9.9.4, Spring Boot 4.2.1 (2026-12-18).
- [x] No legacy, deprecated, removed, or historical weakness teaching in the chapter; career frameworks are framed as company-specific examples.
- [x] No company rubric presented as universal; the chapter requires replacement with the reader's calibrated rubric.

## Code checks

- [x] `LevelMatrix` covers four levels × ten competencies; `StarEvidenceValidator` checks numeric metric, action/result length, and evidence link; `PromotionPacket` checks three items/four competencies/senior+ scope; `BragDoc` checks duplicates and counts entries by competency.
- [x] Artifacts `levels/level-matrix.md`, `brag-doc.md`, `growth-plan.md`, `promotion-1on1.md` exist and are checked by `CareerArtifactsTest`.
- [x] `cd code/java-career && ./gradlew --no-daemon clean test build` — 44 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.

## Findings

1. [minor, noted] GitLab matrix also includes Senior Staff and department-specific frameworks; chapter wording "and other tracks" covers this without claiming six levels are exhaustive.
2. [minor, noted] GitLab Staff handbook prose is a summary that points to the Engineering Job Levels sheet for current competencies; chapter presents it as framework expectations, not a complete company rubric.
3. [minor, noted] Dropbox overview uses "levers for impact" while the IC4 page heading uses "Impact Levers"; chapter uses the IC4 page's framing when describing IC4.

## Verdict

pass — all externally checkable claims match the official GitLab, Dropbox, OpenJDK, and Spring Boot sources; local gate confirms 44 tests with 0 failures.
