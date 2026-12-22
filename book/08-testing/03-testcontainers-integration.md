---
id: 08.testcontainers-integration
title: Testcontainers Integration Tests
part: 08-testing
chapter: 3
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  testcontainers: 2.0.5
sources: []
prerequisites: []
related: []
tags:
- testing
- testcontainers
---

# Testcontainers Integration Tests

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** mocks/H2 hide the failures that matter most — SQL dialect, transactions, serialization, broker semantics; Testcontainers runs real dependencies in tests.
- **Mental model:** test JVM → Testcontainers lifecycle → real Docker container (Postgres/Kafka/Redis) → Spring Boot wiring via dynamic properties → isolated test data.
- **Learning outcomes:** start/stop containers per test class or shared; wire Boot properties; manage schema/migrations; test transactions/containers; tune reuse and CI cost.
- **Prerequisites / artifact:** Docker, JUnit 6/Boot testing; lab with PostgreSQL + Kafka Testcontainers integration tests and migrations.

## 2. How it works (deep dive)

- Testcontainers lifecycle: `GenericContainer`, `@Container`/`@Testcontainers`, static shared containers, `@ServiceConnection`, wait strategies, startup timeouts, logs on failure.
- Boot integration: `@ServiceConnection` vs `@DynamicPropertySource`, `spring.datasource.*`, `spring.kafka.*`, connection details, container reuse (`testcontainers.reuse.enable`) trade-offs.
- Module specifics: PostgreSQL (`PostgreSQLContainer`), Kafka (`KafkaContainer`/KRaft), Redis, LocalStack/RabbitMQ; init scripts/schema migrations (Flyway/Liquibase).
- Test isolation: per-test cleanup, transaction rollback limits with async/HTTP, unique schemas/databases, data cleanup vs truncation, parallel test containers.
- Docker/CI: image pinning, registry/auth, Docker-in-Docker/rootless, failure diagnosis, resource limits, container startup overhead, GitHub Actions service vs Testcontainers.
- Testing behavior: real SQL types/constraints, transaction boundaries/rollback/timeouts, async consumer ordering/redelivery, connection pooling, migration/upgrade paths.
- Performance: shared containers per suite, context caching, reuse, parallelization, avoiding starting a container for trivial unit tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / testcontainers=2.0.5)

- **Version-pinned setup:** Boot 4.2.1, Testcontainers 2.0.5, PostgreSQL 19 image, Kafka 4 image, Java 25; Docker/Podman-compatible local runner.
- **Guided labs:** PostgreSQL integration test with Flyway + real constraints; Kafka container test with consumer group/redelivery; `@ServiceConnection` wiring; shared container + cleanup pattern.
- **Best practices:** pin image versions; use real DB/Kafka for risky paths; keep container tests focused; isolate data; diagnose container startup failures with logs.
- **Code module (planned):** `code/java-testcontainers/` — not written.

## 4. What changed, deprecated, or removed

- Testcontainers 2.0.x artifact/package changes (e.g. JDBC/PostgreSQL module coordinates), Docker client APIs, Java baseline; verify migration notes.
- Spring Boot 4.2 `@ServiceConnection` support and Kafka container image changes (KRaft defaults); Boot starter test changes.
- Image/tag deprecations for DB/Kafka; update pins.

## 5. Alternatives and trade-offs

- **Testcontainers vs H2/in-memory:** H2 is fast/simple but dialect/constraint differences; Testcontainers gives real behavior with Docker overhead.
- **Shared static container vs per-test:** shared is faster; per-test gives stronger isolation at higher cost; reset data carefully.
- **Testcontainers vs cloud dev services/embedded:** cloud dev services can reduce local Docker needs but add cost/latency; embedded lacks real fidelity.
- **Real broker vs mock:** real broker verifies serialization/acks/redelivery; mocking Kafka can hide protocol-level bugs.
- **When not to use Testcontainers:** pure unit tests/domain logic; tests that don't touch external systems.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| PostgreSQL-specific SQL/migrations | PostgreSQL Testcontainers | H2-only integration tests |
| Kafka serialization/consumer groups | Kafka Testcontainers | MockConsumer for end-to-end semantics |
| Local dev speed | Shared container per suite + cleanup | Starting containers per test method |
| CI runner without Docker | Managed service container or compatible setup | Unverified local-only tests |
| Simple controller slice | `@WebMvcTest` mocks | Full container spin-up |

## 7. Production checklist

- [ ] Container images pinned and updated deliberately.
- [ ] Container waits/timeouts and failure logs configured.
- [ ] Schema migrations run on real DB in tests.
- [ ] Test data fully isolated; no order/parallel dependence.
- [ ] CI runtime and Docker requirements documented; container tests reliable.

## 8. Pitfalls

1. **H2 hiding production SQL** — dialect/locking/constraint differences; use PostgreSQL container for DB logic.
2. **Shared container data leakage** — tests interfere; reset/truncate or unique schemas.
3. **Flaky container startup** — no wait strategy/timeouts; use proper wait strategies and logs.
4. **Transaction rollback illusion** — async/Kafka/HTTP work commits outside rollback; clean up explicitly.
5. **Unpinned `latest` images** — sudden breaking behavior; pin digests/tags.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** PostgreSQL Testcontainers + Flyway + constraint/transaction tests; Kafka Testcontainers consumer/redelivery test; shared container cleanup and parallel-safe suite.
- **Evidence required at verification:** Gradle test output, container logs/cleanup evidence, and Testcontainers/Boot citations.

## 10. Self-check

1. What does Testcontainers add over H2 and mocks?
2. How does Spring Boot connect to a Testcontainers database?
3. Why do transaction rollbacks fail for async/HTTP side effects in tests?
4. How do you share containers without leaking state between tests?

## 11. Sources

- **Target official sources:** Testcontainers Java docs, Spring Boot 4.2 Testcontainers support docs, PostgreSQL/Kafka container image docs, Flyway docs.
- **Volume books:** Testing Spring Boot Applications Demystified; Effective Software Testing; Spring in Practice.
- **Packet plan:** create `sources/excerpts/08-testcontainers-integration.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
