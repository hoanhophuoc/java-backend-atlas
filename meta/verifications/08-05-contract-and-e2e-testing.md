---
chapter: 08.contract-and-e2e-testing
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Contract, E2E, and Performance Testing

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Pact consumer tests generate pacts; provider verification uses `@Provider`, `@TestTemplate`, `PactVerificationInvocationContextProvider`, `context.verifyInteraction()`, `@PactFolder`, `@State`, and publishes results with `pact.verifier.publishResults=true` plus provider version; `can-i-deploy` checks the compatibility matrix and `record-deployment` records deployments; `au.com.dius.pact.consumer:junit5` latest Maven metadata is 4.7.7. | Pact docs: How Pact Works, Consumer/Provider JUnit5, can-i-deploy, system properties, Maven metadata | yes |
| 2 | JSON Schema draft 2020-12 supports `additionalProperties`, `pattern`, length/range keywords, `required`; NetworkNT 3.0.9 uses `SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)` and returns `List<Error>` from `validate`. | JSON Schema 2020-12; NetworkNT README/quickstart/3.0.9 | yes |
| 3 | Boot 4.2 `@SpringBootTest(RANDOM_PORT)` + `@AutoConfigureRestTestClient` autowires `RestTestClient`; HTTP client/server run in separate threads/transactions, so server work does not roll back with the test transaction. | Spring Boot Testing Spring Boot Applications; RestTestClient.BodySpec Javadoc | yes |
| 4 | JMH is the Java Microbenchmark Harness; a standalone project with annotation/bytecode processing is required, `jmh-core` alone is not enough, JMH is not used like JUnit; annotations include `@Benchmark`, `@Warmup`, `@Measurement`, `@Fork`, `@State`, `@Setup`, `@TearDown`, `@BenchmarkMode`, `@OutputTimeUnit`, `Blackhole`; trials are forked by default. | OpenJDK JMH README and forking docs | partial (corrected) |
| 5 | WireMock supports request matching, response templating, configurable delays/fault injection, record/playback, JUnit Jupiter, standalone/Docker/Testcontainers, Spring Boot integration. | WireMock docs | partial (corrected) |
| 6 | Lab `ContractTest` (5), `E2eSmokeTest` (3), `PerformanceSmokeTest` (2) cover schema/interaction validation, critical HTTP journey, and coarse timing smoke budgets; full lab passes 58 tests. | Local `code/java-testing/` test run | yes |

## Code and gates

- [x] Lab tests pass on Java 27 / Spring Boot 4.2.1 (`code/java-testing/`).
- [x] `./gradlew --no-daemon test build` in `code/java-testing` — 58 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier checked the claim list against public official sources. No blocking errors; two wording corrections applied:
- JMH is the Java Microbenchmark Harness; the informal "nano/micro/milli/macro" taxonomy is not in official JMH docs and was removed. JMH forks each trial in a fresh JVM process by default (one fork covers warmup plus measurement), not warmup and measurement in separate JVMs; packet and chapter now state this correctly.
- WireMock's official docs describe a mock server and its features; "does not replace provider contract verification" is authoring guidance, not a WireMock statement. Packet and chapter now present it as guidance and keep the official citation limited to WireMock features.
- Minor caveat recorded: Mockito's latest release is 5.25.0 while Boot 4.2.1 manages 5.24.0; chapters state the BOM-managed version.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
