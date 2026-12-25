---
chapter: 09.modular-monolith-and-spring-modulith
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Modular Monolith and Spring Modulith

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Simple modules use the base package as API and hide sub-package internals; `@ApplicationModule` can declare allowed dependencies and named interfaces; open modules allow internal access. | Spring Modulith 2.2 Fundamentals | yes |
| 2 | `ApplicationModules.verify()` checks cycles, API-only access, and allowed dependencies; `detectViolations()` returns `Violations` with `hasViolations()`, `getMessages()`, `throwIfPresent()`; `VerificationOptions` adds verifications and jMolecules ArchUnit rules integrate when present. | Spring Modulith 2.2 Verification | yes |
| 3 | `@ApplicationModuleListener` combines `@Async`, `@TransactionalEventListener`, and `@Transactional(REQUIRES_NEW)`; the JPA publication registry persists entries in the publisher transaction and completes after listener success; completion mode defaults to `UPDATE` and supports `DELETE` (and 2.2 supports `ARCHIVE`). | Spring Modulith 2.2 Events | yes |
| 4 | `@ApplicationModuleTest` supports `STANDALONE`, `DIRECT_DEPENDENCIES`, `ALL_DEPENDENCIES`; `Scenario` supports `stimulate`, `publish`, state/event waits and matching; `PublishedEvents` is injectable. | Spring Modulith 2.2 Testing | yes |
| 5 | `Documenter` generates C4/UML diagrams and module canvases (beans, aggregate roots, published/listened events, configuration properties) through `writeModulesAsPlantUml()`, `writeIndividualModulesAsPlantUml()`, `writeModuleCanvases()`, `writeDocumentation()`, `writeAggregatingDocument()`. | Spring Modulith 2.2 Documentation | yes |
| 6 | Production-ready features expose architectural information via a Boot actuator endpoint and observe module interaction with metrics and traces. | Spring Modulith 2.2 Production-ready | yes |
| 7 | Maven Central metadata lists Spring Modulith BOM 2.2.0 and ArchUnit 1.5.1 as latest releases; ArchUnit supports `@AnalyzeClasses`, `@ArchTest`, onion/layered rules, slices, and freezing. | Maven metadata; ArchUnit User Guide | yes |
| 8 | Lab has 41 passing tests on Java 27 / Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1, including module verification, violation fixture, boundary rules, `Scenario` event tests, publication registry update/delete tests, and docs generation. | Local `code/java-architecture/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-architecture/`).
- [x] `./gradlew --no-daemon test build` in `code/java-architecture` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and returned PASS. Findings applied: noted `ARCHIVE` completion mode in 2.2; confirmed `@ApplicationModuleListener` meta-annotations against Javadoc; kept all version-pinned statements on Spring Modulith 2.2.0, Spring Boot 4.2.1, Java 27, and ArchUnit 1.5.1. No compatibility claim relies on the reference appendix table.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
