---
chapter: 01.language-features
verifier: researcher-web (fresh-context subagent)
date: 2026-12-17
result: pass
---

# Verification: Modern Java Language

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Record JEP 395 generated members, canonical/compact constructor, implicit final, transparent carrier | JEP 395 | yes | Additional-constructor delegation rule not confirmed by JEP excerpt; wording softened to "can delegate" |
| 2 | Sealed types JEP 409 rules (permits, module/package locality, inference, final/sealed/non-sealed, records final) | JEP 409 | yes | |
| 3 | `instanceof` pattern JEP 394 final in Java 16 | JEP 394 | yes | |
| 4 | Record patterns JEP 440 (accessor deconstruction, names, var, nesting, null never matches, exhaustive switch) | JEP 440 | yes | |
| 5 | Pattern switch JEP 441 (`when`, `case null`, NPE without null handling, exhaustiveness, dominance) | JEP 441, JLS §14.11 | **qualified -> fixed** | Ordinary guards do not prove exhaustiveness, but a guard that is the constant expression `true` is treated as unguarded; chapter and packet now say this |
| 6 | Unnamed variables/patterns JEP 456 contexts and `_` history | JEP 456 | **qualified -> fixed** | Bare `_` unnamed pattern elides a nested record component, not a standalone top-level pattern; chapter and packet clarified |
| 7 | Primitive patterns JEP 507 preview in Java 27 | JEP 507 | yes | |
| 8 | Core Java Vol I 14e section locators | O'Reilly TOC | **qualified -> fixed** | Correct TOC; publication year 2025, copyright 2026; citation updated |
| 9 | Flexible constructor bodies JEP 513 final in Java 27 | JEP 513 | yes | |
| 10 | No deprecation of old syntax; changes additive | JEP 441, JLS 25 | yes | |

## Version-specific checks

- [x] Pinned version Java 27 matches `sources/registry/versions.yaml`
- [x] Preview vs final status correct (JEP 507 preview, others final)
- [x] Deprecated/removed claims verified

## Code checks

- [x] Snippets match `code/java-language-features/`
- [x] `./gradlew build` -> BUILD SUCCESSFUL, 5 JUnit tests pass (Java 27 toolchain, Gradle 9.9.4)
- [x] Preview features are not used in code

## Findings

1. [fixed] Guarded exhaustiveness qualified with JLS §14.11 constant-`true` rule.
2. [fixed] Bare `_` unnamed-pattern scope clarified (nested record component only).
3. [fixed] Record additional-constructor wording softened to match JEP 395 source.
4. [fixed] Core Java 14e publication year corrected (published 2025, ©2026).

## Verdict

pass — all claims supported after edits.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 532 fifth preview primitive patterns; JEP 440/441/409/456 final language features. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
