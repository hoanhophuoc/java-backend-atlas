---
chapter: 15.continuous-learning
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Continuous Learning and Staying Current

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | OpenJDK JDK 27 reached GA 2026-09-15; reference implementation of Java SE 27 via JSR 402; features tracked by JEP process | OpenJDK JDK 27 | yes | Confirmed. |
| 2 | Spring Boot 4.2.1 published 2026-12-18; gRPC reflection disabled by default with `spring.grpc.server.reflection.enabled=true` needed; inbound message/metadata max-size support `-1` unlimited; includes bug fixes, docs, dependency upgrades | Spring Boot 4.2.1 release | yes | Confirmed. |
| 3 | Spring Boot 4.2 Release Notes wiki exists as release-train reference | Spring Boot 4.2 wiki | yes | Page heading is "Spring Boot 4.2.0 Release Notes"; packet wording corrected. |
| 4 | Kafka 4.4.0 announcement 2026-10-22, 25 KIPs and 963 commits since 4.3.0; KIP-1191 share-group DLQ after max delivery count/rejection once share.version is 2; KIP-892 transactional state stores; KIP-1356 IQv2 headers-aware state stores | Kafka 4.4 announcement | yes | Confirmed. KRaft-only is from the upgrade guide, not the announcement; removed from chapter/packet tables to keep the cited claim exact. |
| 5 | PostgreSQL 19 released 2026-11-19; REPACK (CONCURRENTLY), WAIT for standby read-your-writes, logical sequence replication, pg_plan_advice/pg_stash_advice | PostgreSQL 19 release notes | yes | Confirmed; notes call pg_plan_advice a module and pg_stash_advice an extension. |
| 6 | GitHub Advisory Database publishes OSV JSON; sources include GitHub-reported, NVD, ecosystem databases, community contributions; reviewed/unreviewed/malware; severity CVSS Low/Medium/High/Critical; EPSS from FIRST; may include affected package/versions, patched versions, impact, references, workarounds, credits | GitHub Advisory Database docs | yes | Packet severity list was already Low, Medium/Moderate, High, Critical; chapter only says severity and patched versions. |
| 7 | GitLab Talent Development purpose/vision/principles; adult learning theory includes transformative, self-directed, experiential learning; quote "Adults learn through experiences and by doing"; training principles include know audience, define two to three broad statements of learner outcomes, break down complex info, engage learner, blended learning | GitLab Talent Development | yes (fixed) | Packet wording corrected from "learning objectives" to "broad overall statements of learner outcomes". |
| 8 | Google Technical Writing: "Every engineer is also a writer"; courses and resources | Google Technical Writing | yes | Quote is on the root landing page, which the packet cites. |
| 9 | Lab: 47 tests total; `ContinuousLearningTest` 10 tests; plan/source/retro/release-watch artifacts | Local build | yes (local) | Verifier could not access repository files; local build gate confirms 47 tests, 0 failures. |

## Version-specific checks

- [x] Pinned versions exist and are current: Java 27 (GA 2026-09-15), Spring Boot 4.2.1 (2026-12-18), PostgreSQL 19.0 (2026-11-19), Kafka 4.4.0 (2026-10-22), Gradle 9.9.4.
- [x] Current release notes, announcement, advisory database, and learning sources are official primary pages; dates and version pins recorded.
- [x] No legacy/deprecated/removed guidance is taught; current release features are described as learning sources.

## Code checks

- [x] `LearningPlanValidator` enforces 1-3 goals, <=8 weekly hours, unique skills, review dates within 90 days, and reviewable evidence; `SourceQualityPolicy` accepts current primary versioned sources, verifies secondary/unpinned sources, and rejects stale secondary or future-dated sources.
- [x] `ReviewRhythm`, `WeeklyRetro`/`RetroValidator`, and `ReleaseWatch` enforce cadence, actionable retros, five-feed cap, duplicates, and due dates.
- [x] Artifacts `learning/90-day-plan.md`, `skills-map.md`, `source-checklist.md`, `weekly-retro.md`, `release-watch.md` exist and are checked by `CareerArtifactsTest`.
- [x] `cd code/java-career && ./gradlew --no-daemon clean test build` — 47 tests, 0 failures.

## Findings

1. [minor, applied] Corrected packet description of the Spring Boot 4.2 wiki page to its actual title "Spring Boot 4.2.0 Release Notes".
2. [minor, applied] Removed KRaft-only from Kafka 4.4 chapter/packet tables because the cited release announcement does not state it; the tables now list announcement-supported capabilities only.
3. [minor, applied] Corrected packet GitLab wording to "two to three broad overall statements of learner outcomes".
4. [minor, noted] Google's "Every engineer is also a writer" appears on the `/tech-writing` landing page; packet cites that root URL, while chapters cite the overview page for course details.

## Verdict

pass — all externally checkable claims match official OpenJDK, Spring Boot, Kafka, PostgreSQL, GitHub, GitLab, and Google sources; precision fixes applied; local gate confirms 47 tests with 0 failures.
