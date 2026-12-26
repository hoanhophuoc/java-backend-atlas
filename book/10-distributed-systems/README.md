# Distributed Systems — Volume README

Books: DDIA 2e (2026), Understanding Distributed Systems 2e, Microservices Patterns, Release It! 2e. Resilience4j, Caffeine, Redis, PostgreSQL, Spring, Kafka, and HTTP specs: official docs.

Site overview: [`index.md`](index.md)

## Chapters

| # | Chapter | ID | Level | Status |
|---:|---|---|---|---|
| 1 | [Failure Modes and Partial Failure](01-failure-modes-and-partial-failure.md) | `10.failure-modes-and-partial-failure` | senior | verified |
| 2 | [Consistency Models and Consensus](02-consistency-models-and-consensus.md) | `10.consistency-models-and-consensus` | staff | verified |
| 3 | [Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads](03-resilience-patterns.md) | `10.resilience-patterns` | senior | verified |
| 4 | [Idempotency and Delivery Guarantees](04-idempotency-and-delivery-guarantees.md) | `10.idempotency-and-delivery-guarantees` | senior | verified |
| 5 | [Distributed Caching and Invalidation](05-distributed-caching.md) | `10.distributed-caching` | senior | verified |

Authoring workflow: `meta/authoring-protocol.md`. Live status: `meta/STATE.md`.

Lab: [`code/java-distributed-systems/`](../../code/java-distributed-systems/) — 40 tests on Java 27, Spring Boot 4.2.1, Resilience4j 2.4.0, Caffeine 3.3.1, PostgreSQL 19.0, and Redis 8.12.2.
