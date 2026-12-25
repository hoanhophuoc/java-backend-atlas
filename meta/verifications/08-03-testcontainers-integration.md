---
chapter: 08.testcontainers-integration
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Testcontainers Integration Tests

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Testcontainers 2.0.5 requires a Docker-compatible runtime; `org.testcontainers.postgresql.PostgreSQLContainer` and the `testcontainers-postgresql` module exist. | Testcontainers runtime requirements; PostgreSQLContainer 2.0.5 source; PostgreSQL module docs | yes |
| 2 | Default wait is the first mapped port with a 60-second timeout; `Wait.forHttp`, `Wait.forHealthcheck`, `Wait.forLogMessage`, and `withStartupTimeout` express readiness. | Testcontainers Startup and waits | yes |
| 3 | Reuse is experimental and not recommended for CI; opt-in via `TESTCONTAINERS_REUSE_ENABLE=true` or `~/.testcontainers.properties` `testcontainers.reuse.enable=true`, `.withReuse(true)`, manual `start()`, same configuration. | Testcontainers Reuse | yes |
| 4 | Spring-managed container beans start before other beans and stop after dependent beans are destroyed; Testcontainers-managed containers have no shutdown ordering guarantee; `@ServiceConnection` needs `spring-boot-testcontainers`, overrides connection properties, and creates `JdbcConnectionDetails`; `@DynamicPropertySource` is the alternative. | Spring Boot 4.2 Testcontainers | yes |
| 5 | `@Transactional` tests roll back by default; `TestTransaction` controls transactions; with `RANDOM_PORT`, HTTP client/server run on separate threads and server transactions do not roll back with the test transaction. | Spring Framework 7.1 Transaction Management; Boot 4.2 Testing Spring Boot Applications | yes |
| 6 | Lab `TestcontainersIntegrationTest` (5 tests) verifies real PostgreSQL metadata, unique ISBN constraint, repository queries, `TransactionTemplate` rollback, and service create/duplicate rejection with shared `@ServiceConnection` `postgres:19-alpine` bean; full lab passes 58 tests. | Local `code/java-testing/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-testing/`).
- [x] `./gradlew --no-daemon test build` in `code/java-testing` — 58 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources and found no blocking errors. Confirmed 2.0.5 is the latest release, the PostgreSQL package/module names, 60-second default wait, experimental reuse caveats, Spring bean lifecycle ordering, and separate HTTP transactions.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
