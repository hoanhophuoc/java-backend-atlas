---
chapter: 01.java-27-overview
verifier: researcher-web (fresh-context subagent)
date: 2026-12-17
result: pass
---

# Verification: Java 27 LTS: What's New and What Changed

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | JDK 25 GA on 2025-09-16; LTS from most vendors | openjdk.org/projects/jdk/25 | yes | LTS depends on vendor support policy |
| 2 | 18 JEPs with final/preview/incubator/experimental status as listed | openjdk.org/projects/jdk/25 | yes | |
| 3 | Scoped Values final; `orElse` rejects null; bounded binding; nested rebinding | JEP 506 | yes | |
| 4 | Flexible constructor bodies: prologue/epilogue rules | JEP 513 | yes after fix | Prologue may only assign uninitialized fields declared in the same class, by simple assignment; fixed in chapter |
| 5 | KDF API final, HKDF example, PBKDF2 stays on `SecretKeyFactory` | JEP 510 | yes | |
| 6 | `import module M;` final, `java.base` = 54 package imports, classpath use | JEP 511 | yes | |
| 7 | Compact source files, `IO` in `java.lang`, instance `main` rules | JEP 512 | yes | |
| 8 | Compact object headers product feature, not default, flag still required | JEP 519 | yes | |
| 9 | Removed/deprecated APIs in JDK 25 | Oracle migration guide, release notes | yes after fix | Removed API is the `load(URL)` overload specifically; fixed in chapter |
| 10 | Spring Boot 4.2.0 date, Java 17–27, Framework 7.1.0+, Gradle/Maven, deprecations | Spring requirements, announcement, release notes | yes | |
| 11 | Generational Shenandoah product feature | JEP 521 | yes after fix | Not made default mode; noted in chapter |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (verified 2026-12-17)
- [x] Deprecated/removed list matches official release notes
- [x] New features described match official docs

## Code checks

- [x] Snippets correspond to files in `code/java27-overview/`
- [x] `./gradlew build` -> BUILD SUCCESSFUL (6 JUnit tests pass)
- [x] `java examples/CompactHello.java` -> prints expected line

## Findings

1. [fixed] Name removed `SynthLookAndFeel.load(URL)` overload precisely.
2. [fixed] Tighten prologue field-assignment rule (same-class uninitialized fields, simple assignment).
3. [fixed] Note Generational Shenandoah is not default; LTS is "from most vendors".

## Verdict

pass — all claims supported after the three wording fixes.

## Refresh re-verification (2026-12-22)

- **Trigger:** Spring Boot 4.2.1 (18 December 2026) and Spring Framework 7.1.1
  (17 December 2026) released; chapter pinned Spring Boot 4.2.0.
- **Verifier:** fresh-context subagent (`general`, session
  `ses_d648810d9ffeUxwlN337le8tDI`), read-only.
- **Result:** pass.
- **Claims re-checked:** Boot 4.2.1 release date and dependency upgrades (Framework
  7.1.1, Security 7.2.1, Kafka 4.2.1, Data 2026.1.1, Hibernate 7.4.18.Final, Jackson
  3.1.9, Tomcat 11.0.30) from GitHub release and the 4.2.1 BOM POM; Maven Central
  `spring-boot-starter-parent` release 4.2.1; System Requirements re-checked on
  2026-12-22 (still labelled Spring Boot 4.2.0; Java 17–27, Framework 7.1.0+,
  Gradle 8.14+/9.x, Maven 3.6.3+, Tomcat 11.0.x/Jetty 12.1.x, GraalVM 25+);
  historical 4.2.0/7.1.0 facts kept.
- **Code:** `code/java27-overview` `./gradlew build` -> BUILD SUCCESSFUL on
  Temurin 25.0.5.1 (no code changes needed).
- **Gates:** `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
  `python3 -m unittest discover -s tests`, `.venv/bin/zensical build` -> pass.
- **Findings:** none blocking; source locator tightened, build re-check noted.

## Latest-only revision verification (2026-12-23)

- **Direction:** rewrite as "Java 27: Current Features and Platform Capabilities" for
  the pinned stack Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1; current
  capabilities only.
- **Sources checked (2026-12-23):** OpenJDK JDK 26/27 project pages and JEPs 500, 516,
  517, 522, 523, 527, 531, 532, 533, 534, 536. Independent web verifier confirmed GA
  dates, JEP statuses, G1/compact-header/TLS/JFR/AOT/HTTP-3 facts, and the Spring
  Boot 4.2.1 baseline. Verifier fixes applied: JEP 533 `onComplete` is a default hook;
  custom joiners must implement `result()` and `timeout()`.
- **Code:** `code/java27-overview` rebuilt on Temurin 27.0.1.1; 10 tests pass
  (including `Java27PlatformTest`: feature 27, `HttpClient.Version.HTTP_3`, default
  G1). Compact object headers are not probed by the lab (not exposed by standard
  management API).
- **Result:** pass; packet rewritten and sources refreshed.
