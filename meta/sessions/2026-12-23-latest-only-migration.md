# 2026-12-23 — Latest-only migration: Java 27 / Spring Boot 4.2.1

Owner direction: migrate remaining verified chapters and outlines to latest-only Java 27
and Spring Boot 4.2.1, mention no old tools/versions/deprecated/removed content, in
verified batches; skip `02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md`.

## Batch 0 — chapter 06 (committed `2d7d0b2`)

Spring Boot testing chapter, lab `code/java-spring-boot-test-slices/`, latest-only rules
and authoring template.

## Batch 1 — outlines and navigation

- Migrated 72 outlines to Java 27 / Boot 4.2.1 / Framework 7.1.1 / current versions;
  rewrote section 4 in every outline; renamed the two off-standard outlines to
  `03.hibernate-7-query-and-schema-validation` and
  `14.refactoring-brownfield-codebases`.
- Updated nav (`book/index.md`, volume READMEs, `meta/coverage-matrix.md`,
  `meta/frontmatter-schema.md`, `AGENTS.md`, `README.md`).
- Excluded the Boot 3-to-4 migration outline.

## Batch 2 — Spring verified chapters 01–05

- Rewrote chapter 01 (`Spring Framework 7.1.1 and Spring Boot 4.2.1: Capabilities and
  Architecture`); migrated chapters 02–05 to current-only coverage, current capabilities
  tables, current sources, and Java 27.
- Removed stale book/migration-guide citations; labs remain on Boot 4.2.1 BOM and build
  on Temurin 27.0.1.1 (tests: overview 1, IoC 12, auto-config 9, web 13, config 9).

## Batch 3 — Java volume migrated to Java 27

- Renamed `book/01-java-25-lts` -> `book/01-java-27`, chapter 01 file/id, packet,
  verification, and `code/java25-overview` -> `code/java27-overview`; packages renamed
  `bible.java25` -> `bible.java27` across labs; all Gradle toolchains target Java 27.
- Rewrote chapter 01 for Java 27 (JDK 26/27 JEPs 500, 516, 517, 522, 523, 527, 531,
  532, 533, 534, 536).
- Updated chapters 02–07:
  - 02: JEP 532 primitive patterns fifth preview.
  - 03: JEP 533 seventh preview structured concurrency; JEP 491/506 current guidance.
  - 04: JEP 533 current API (`ExecutionException`, `CancelledByTimeoutException`,
    `anySuccessfulOrThrow`, `awaitAllSuccessfulOrThrow`, `Joiner.result/timeout`);
    lab fixed and 11 tests pass.
  - 05: current collections/streams/generics API map.
  - 06: G1 default all environments (JEP 523), compact object headers default (JEP 534),
    G1 throughput (JEP 522); lab test asserts default G1 and feature 27 (5 tests).
  - 07: JFR in-process redaction (JEP 536), current profiling capabilities.
- Added `Java27PlatformTest` to overview lab (10 tests total).

## Verification and gates

- Independent researcher-web verifier confirmed JDK 26/27 dates and JEPs, JEP 533 API,
  Spring Boot 4.2.1 stack baseline, and Boot config package locations. Fixes applied:
  JEP 533 `onComplete` is a default hook (custom joiner must implement `result()` and
  `timeout()`); Boot Set/Map binding claim narrowed to indexed-property harmonization.
- All 13 labs: `./gradlew test build` pass on Temurin 27.0.1.1 / Gradle 9.9.4.
- `verify_kb.py` 86 pages / 13 verified / 73 outline / 0 errors;
  `verify_sources.py` 22 version rows / 171 official sources valid.
- Packets and verification records updated for re-verification; verification records
  added for the outline batch.

## Remaining

73 outline chapters remain to be authored to the deeper standard. The excluded
Boot 3-to-4 migration outline stays untouched unless the owner explicitly requests it.
Local commits only; no push.
