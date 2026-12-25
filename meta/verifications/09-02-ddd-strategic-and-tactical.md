---
chapter: 09.ddd-strategic-and-tactical
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: DDD — Strategic and Tactical Patterns

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Spring Modulith modules expose Spring beans and events as API and hide internal implementation; `allowedDependencies` and named interfaces express module dependencies. | Spring Modulith 2.2 Fundamentals | yes |
| 2 | Domain events are published through `ApplicationEventPublisher.publishEvent(...)` after aggregate state transitions; `@ApplicationModuleListener` provides async after-commit new-transaction handling with the publication registry. | Spring Framework Events; Spring Modulith 2.2 Events | yes |
| 3 | `@TransactionalEventListener` binds listener execution to transaction phases (`BEFORE_COMMIT`, `AFTER_COMMIT`, `AFTER_ROLLBACK`, `AFTER_COMPLETION`) and `fallbackExecution = true` runs without an active transaction. | Spring Framework 7.1 Transaction-bound Events | yes |
| 4 | Spring Data JPA `CrudRepository.save(...)` calls `EntityManager.persist(...)` for a new entity and `EntityManager.merge(...)` for an existing entity. | Spring Data JPA 4.2 Persisting Entities | yes |
| 5 | Lab models `Loan` as an aggregate with value objects and events, maps it via a repository port and JPA adapter, and passes `LoanTest` (6) and `LoanPersistenceTest` (2). | Local `code/java-architecture/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-architecture/`).
- [x] `./gradlew --no-daemon test build` in `code/java-architecture` — 41 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and returned PASS. The chapter uses current Spring Framework 7.1.1 and Spring Data JPA 4.2.1 APIs, keeps domain events and aggregate persistence distinct, and cites only current event/transaction/persistence behavior. Lab evidence was checked locally (aggregate invariants/events and JPA round-trip).

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
