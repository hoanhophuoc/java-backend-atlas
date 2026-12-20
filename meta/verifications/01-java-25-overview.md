---
chapter: 01.java-25-overview
verifier: researcher-web (fresh-context subagent)
date: 2026-12-17
result: pass
---

# Verification: Java 25 LTS: What's New and What Changed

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

- [x] Snippets correspond to files in `code/java25-overview/`
- [x] `./gradlew build` -> BUILD SUCCESSFUL (6 JUnit tests pass)
- [x] `java examples/CompactHello.java` -> prints expected line

## Findings

1. [fixed] Name removed `SynthLookAndFeel.load(URL)` overload precisely.
2. [fixed] Tighten prologue field-assignment rule (same-class uninitialized fields, simple assignment).
3. [fixed] Note Generational Shenandoah is not default; LTS is "from most vendors".

## Verdict

pass — all claims supported after the three wording fixes.
