---
chapter: 09.hexagonal-and-clean-architecture
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Hexagonal and Clean Architecture

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Hexagonal architecture isolates the application inside from external technology through ports and adapters, making it drivable by users, tests, or other systems and connectable to different external devices/stores. | Alistair Cockburn: Hexagonal Architecture | yes |
| 2 | Clean Architecture's dependency rule states that source-code dependencies point inward; inner circles (entities/use cases) know nothing about outer interfaces, adapters, frameworks, or drivers. | The Clean Architecture | yes |
| 3 | ArchUnit documents `@AnalyzeClasses`/`@ArchTest`, `onionArchitecture()`, `layeredArchitecture()`, `slices()`, `FreezingArchRule`, and JUnit 5/6 support via `archunit-junit5`. | ArchUnit User Guide | yes |
| 4 | Maven Central metadata lists ArchUnit 1.5.1 as latest release. | ArchUnit Maven metadata | yes |
| 5 | Lab verifies framework-free domain/application layers with 6 ArchUnit rules, tests use case with a fake outbound port, and tests controller/ProblemDetail with standalone MockMvc (14 tests across hexagonal classes). | Local `code/java-architecture/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-architecture/`).
- [x] `./gradlew --no-daemon test build` in `code/java-architecture` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and returned PASS. The lab enforces the dependency rule with ArchUnit 1.5.1 and keeps domain classes free of Spring/JPA/Jackson imports. No blocking corrections were found for this chapter.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
