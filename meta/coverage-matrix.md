# Coverage Matrix

Chapter <-> sources <-> pinned versions. Regenerated manually (or via the snippet in
`meta/sessions/2026-12-17-phase-0.md`) when chapters are added; `scripts/verify_kb.py`
is the gate.

Status legend: `outline` = structure only, no verified claims.

## Orientation

_No dedicated book; orientation authored from official docs/workflow rules._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | How to Use This Bible | `00.how-to-use-this-bible` | junior | — | — | verified |
| 2 | Learning Paths: Junior to Staff | `00.learning-paths` | junior | — | — | verified |
| 3 | Backend Mental Models | `00.backend-mental-models` | middle | — | — | verified |
| 4 | Source Tiers and the Verification Workflow | `00.source-tiers-and-verification` | junior | — | — | verified |

## Java 27

_Books: Core Java 14e (2026), Effective Java 3e, Modern Concurrency (2025), Java Concurrency in Practice, Java Performance 2e, Troubleshooting Java 2e. Java 27 features: official JEPs/API docs only._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Java 27: Current Features and Platform Capabilities | `01.java-27-overview` | middle | `java=27`, `spring-boot=4.2.1` | `sources/excerpts/01-java-27-overview.md` (11 official source ids + 1 internal packet) | verified |
| 2 | Modern Java Language: Records, Sealed Types, Pattern Matching, Switch | `01.language-features` | middle | `java=27` | `sources/excerpts/02-language-features.md` (7 official source ids + 1 books) | verified |
| 3 | Virtual Threads in Java 27 | `01.virtual-threads` | middle | `java=27` | `sources/excerpts/03-virtual-threads.md` (5 official source ids + 2 books) | verified |
| 4 | Structured Concurrency and Scoped Values | `01.structured-concurrency-scoped-values` | senior | `java=27` | `sources/excerpts/04-structured-concurrency-scoped-values.md` (4 official source ids + 2 books) | verified |
| 5 | Collections, Generics, and Streams in Practice | `01.collections-streams-generics` | middle | `java=27` | `sources/excerpts/05-collections-streams-generics.md` (4 official source ids + 3 books) | verified |
| 6 | JVM Memory Model and Garbage Collection | `01.jvm-memory-and-gc` | senior | `java=27` | `sources/excerpts/06-jvm-memory-and-gc.md` (13 official source ids + 4 books) | verified |
| 7 | JVM Performance and Profiling | `01.jvm-performance-profiling` | senior | `java=27` | `sources/excerpts/07-jvm-performance-profiling.md` (14 official source ids + 3 books) | verified |

## Spring Boot 4.2.1

_Books: Pro Spring Boot 4 (2026), Learning Spring Boot 4 (2026), Spring Start Here, Cloud Native Spring in Action, Spring Security in Action 2e, Spring AI in Action (2026). Boot 4.2.1 / Framework 7.1.1 release notes and reference docs are primary._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Spring Framework 7.1.1 and Spring Boot 4.2.1: Capabilities and Architecture | `02.spring-7-1-boot-4-2-overview` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/02-spring-7-1-boot-4-2-overview.md` (8 official source ids + 0 books) | verified |
| 2 | IoC Container, Dependency Injection, and Bean Lifecycle | `02.ioc-container-and-beans` | junior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/02-ioc-container-and-beans.md` (26 official source ids + 3 books) | verified |
| 3 | Auto-Configuration and Starters | `02.auto-configuration-and-starters` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/03-auto-configuration-and-starters.md` (15 official source ids + 3 books) | verified |
| 4 | Spring MVC and REST Controllers | `02.web-mvc-and-rest` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/04-web-mvc-and-rest.md` (21 official source ids + 2 books) | verified |
| 5 | Configuration Properties, Profiles, and Validation | `02.configuration-and-profiles` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/02-configuration-and-profiles.md` (13 official source ids + 2 books) | verified |
| 6 | Spring Boot Testing Slices | `02.spring-boot-testing-overview` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `junit=6.1.3`, `testcontainers=2.0.5` | `sources/excerpts/02-spring-boot-testing-overview.md` (27 official source ids + 2 books) | verified |

## Persistence

_Books: High-Performance Java Persistence, Java Persistence with Spring Data and Hibernate. Current official docs: Spring Boot 4.2.1, Spring Data JPA 4.2.1, Hibernate ORM 7.4.18.Final, Spring Framework 7.1.1._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | JPA and Hibernate 7 Fundamentals | `03.jpa-hibernate-7-basics` | middle | `java=27`, `spring-boot=4.2.1`, `spring-data-jpa=4.2.1`, `hibernate-orm=7.4.18.Final` | `sources/excerpts/03-jpa-hibernate-7-basics.md` (3 official source ids + 1 internal packet) | verified |
| 2 | Spring Data JPA Repositories | `03.spring-data-jpa-repositories` | middle | `java=27`, `spring-boot=4.2.1`, `spring-data-jpa=4.2.1`, `hibernate-orm=7.4.18.Final` | `sources/excerpts/03-spring-data-jpa-repositories.md` (3 official source ids + 1 internal packet) | verified |
| 3 | Transactions, Isolation Levels, and Locking | `03.transactions-and-locking` | senior | `java=27`, `spring-boot=4.2.1`, `spring-framework=7.1.1`, `hibernate-orm=7.4.18.Final` | `sources/excerpts/03-transactions-and-locking.md` (3 official source ids + Hibernate guide + 1 internal packet) | verified |
| 4 | Entity Mapping and Performance: N+1, Fetching, Batching | `03.entity-mapping-and-performance` | senior | `java=27`, `spring-boot=4.2.1`, `spring-data-jpa=4.2.1`, `hibernate-orm=7.4.18.Final` | `sources/excerpts/03-entity-mapping-and-performance.md` (3 official source ids + 1 internal packet) | verified |
| 5 | Hibernate 7 Query and Schema Validation | `03.hibernate-7-query-and-schema-validation` | senior | `java=27`, `spring-boot=4.2.1`, `spring-data-jpa=4.2.1`, `hibernate-orm=7.4.18.Final` | `sources/excerpts/03-hibernate-7-query-and-schema-validation.md` (3 official source ids + 1 internal packet) | verified |

## Data Stores

_Books: PostgreSQL 14 Internals, Just Use Postgres (2026), SQL Performance Explained, High Performance MySQL, Relevant Search, Elasticsearch in Action 2e, SQL Antipatterns. PG 19, Redis 8.12, MongoDB 9: official docs._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | PostgreSQL 19 Essentials and New Features | `04.postgresql-19-essentials` | middle | `java=27`, `spring-boot=4.2.1`, `postgresql=19.0` | `sources/excerpts/04-postgresql-19-essentials.md` (4 official source ids + 1 internal packet) | verified |
| 2 | Indexing and EXPLAIN Analysis | `04.postgresql-indexing-and-explain` | senior | `postgresql=19.0` | `sources/excerpts/04-postgresql-indexing-and-explain.md` (4 official source ids + 1 internal packet) | verified |
| 3 | Transactions, MVCC, and Vacuum | `04.postgresql-mvcc-and-vacuum` | senior | `postgresql=19.0` | `sources/excerpts/04-postgresql-mvcc-and-vacuum.md` (4 official source ids + 1 internal packet) | verified |
| 4 | Redis 8.12 Caching Patterns | `04.redis-8-caching-patterns` | middle | `java=27`, `spring-boot=4.2.1`, `redis=8.12.2` | `sources/excerpts/04-redis-8-caching-patterns.md` (4 official source ids + 1 internal packet) | verified |
| 5 | MongoDB 9 Essentials and the Java Driver | `04.mongodb-9-essentials` | middle | `java=27`, `spring-boot=4.2.1`, `mongodb=9.0.9` | `sources/excerpts/04-mongodb-9-essentials.md` (9 official source ids + 1 internal packet) | verified |
| 6 | SQL vs NoSQL Decision Guide | `04.sql-vs-nosql-decision-guide` | senior | `postgresql=19.0`, `redis=8.12.2`, `mongodb=9.0.9` | `sources/excerpts/04-sql-vs-nosql-decision-guide.md` (7 official source ids + 1 internal packet) | verified |

## Messaging & Event-Driven Architecture

_Books: Kafka: The Definitive Guide 2e, Mastering Kafka Streams & ksqlDB, Enterprise Integration Patterns. Kafka 4.4 KRaft-only, Spring Kafka 4.2.1, RabbitMQ 4.4.2, AWS SDK SQS 2.61.7: official docs. Lab: `code/java-messaging-eda/` (21 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Kafka 4 Fundamentals and KRaft | `05.kafka-4-fundamentals` | middle | `java=27`, `spring-boot=4.2.1`, `kafka=4.4.0`, `kafka-clients=4.4.0`, `gradle=9.9.4` | `sources/excerpts/05-kafka-4-fundamentals.md` (10 official source ids + 1 internal packet) | verified |
| 2 | Spring Kafka Producers and Consumers | `05.spring-kafka` | middle | `java=27`, `spring-boot=4.2.1`, `spring-kafka=4.2.1`, `kafka-clients=4.4.0`, `gradle=9.9.4` | `sources/excerpts/05-spring-kafka.md` (13 official source ids + 1 internal packet) | verified |
| 3 | Kafka Streams and ksqlDB | `05.kafka-streams` | senior | `java=27`, `spring-boot=4.2.1`, `spring-kafka=4.2.1`, `kafka-streams=4.4.0`, `kafka-clients=4.4.0`, `gradle=9.9.4` | `sources/excerpts/05-kafka-streams.md` (12 official source ids + 1 internal packet) | verified |
| 4 | Outbox, Saga, Idempotency, and Delivery Semantics | `05.event-driven-patterns` | senior | `java=27`, `spring-boot=4.2.1`, `spring-kafka=4.2.1`, `kafka-clients=4.4.0`, `postgresql=19.0`, `gradle=9.9.4` | `sources/excerpts/05-event-driven-patterns.md` (13 official/reference source ids + 1 internal packet) | verified |
| 5 | RabbitMQ, SQS, and Broker Trade-offs | `05.messaging-alternatives` | senior | `java=27`, `spring-boot=4.2.1`, `spring-amqp=4.2.1`, `rabbitmq=4.4.2`, `aws-sdk-sqs=2.61.7`, `kafka-clients=4.4.0`, `gradle=9.9.4` | `sources/excerpts/05-messaging-alternatives.md` (20 official/reference source ids + 1 internal packet) | verified |

## API Design

_Books: API Design Patterns, Designing Web APIs. RFC 9110/9457/9745/8594, OpenAPI 3.2.1, Spring Framework 7.1 API versioning/errors/validation, GraphQL September 2026, Spring GraphQL 2.1.1, Spring gRPC 1.1.2: official sources. Lab: `code/java-api-design/` (28 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | REST API Design Principles | `06.rest-api-design-principles` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/06-rest-api-design-principles.md` (7 official source ids + 1 internal packet) | verified |
| 2 | Error Handling with ProblemDetail and RFC 9457 | `06.problem-detail-rfc9457` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/06-problem-detail-rfc9457.md` (6 official source ids + 1 internal packet) | verified |
| 3 | Validation at the Boundary | `06.validation-at-the-boundary` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `hibernate-validator=9.1.6.Final` | `sources/excerpts/06-validation-at-the-boundary.md` (6 official source ids + 1 internal packet) | verified |
| 4 | Versioning, Pagination, and Filtering | `06.versioning-pagination-filtering` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1` | `sources/excerpts/06-versioning-pagination-filtering.md` (7 official source ids + 1 internal packet) | verified |
| 5 | OpenAPI and Contract-First Design | `06.openapi-contract-first` | middle | `java=27`, `spring-boot=4.2.1`, `openapi=3.2.1`, `springdoc-openapi=3.3.1`, `json-schema-validator=3.0.9` | `sources/excerpts/06-openapi-contract-first.md` (6 official source ids + 1 internal packet) | verified |
| 6 | GraphQL, gRPC, and Alternatives | `06.graphql-grpc-alternatives` | senior | `java=27`, `spring-boot=4.2.1`, `spring-graphql=2.1.1`, `graphql-java=26.2`, `graphql-spec=2026-09`, `spring-grpc=1.1.2`, `grpc-java=1.84.1`, `protobuf=4.36.2` | `sources/excerpts/06-graphql-grpc-alternatives.md` (8 official source ids + 1 internal packet) | verified |

## Security

_Books: Spring Security in Action 2e, API Security in Action, OAuth 2 in Action, Alice and Bob, Designing Secure Software. OWASP Top 10:2025, ASVS 5.0.0, OWASP Cheat Sheets, Spring Security 7.2 docs, RFC 9700/8725/7636, OIDC Core, Java 27 JEPs, NIST FIPS 203/204/205. Lab: `code/java-security/` (38 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Spring Security 7 Architecture | `07.spring-security-7-architecture` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1` | `sources/excerpts/07-spring-security-7-architecture.md` (11 official source ids + 1 internal packet) | verified |
| 2 | Authentication: Sessions, JWT, OAuth2, and OIDC | `07.authentication-sessions-jwt-oidc` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1` | `sources/excerpts/07-authentication-sessions-jwt-oidc.md` (12 official source ids + 1 internal packet) | verified |
| 3 | Authorization: Roles, Scopes, and ABAC | `07.authorization-modeling` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1` | `sources/excerpts/07-authorization-modeling.md` (6 official source ids + 1 internal packet) | verified |
| 4 | OWASP Backend Security Checklist | `07.owasp-backend-checklist` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1`, `owasp-top10=2025`, `owasp-asvs=5.0.0` | `sources/excerpts/07-owasp-backend-checklist.md` (12 official source ids + 1 internal packet) | verified |
| 5 | Cryptography and Secrets Management | `07.cryptography-and-secrets` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1` | `sources/excerpts/07-cryptography-and-secrets.md` (14 official source ids + 1 internal packet) | verified |
| 6 | Threat Modeling for Backend Services | `07.threat-modeling` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-security=7.2.1` | `sources/excerpts/07-threat-modeling.md` (6 official source ids + 1 internal packet) | verified |

## Testing

_Books: Unit Testing (Khorikov), Effective Software Testing, GOOS, TDD by Example, Testing Spring Boot Applications Demystified, Building Microservices 2e. Current: JUnit 6.1.3, AssertJ 3.27.7, Mockito 5.24.0, Testcontainers 2.0.5, Boot 4.2.1 test slices, Pact, JMH, WireMock, JSON Schema draft 2020-12: official sources. Lab: `code/java-testing/` (58 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Testing Strategy and the Test Pyramid | `08.testing-strategy` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `junit=6.1.3`, `testcontainers=2.0.5` | `sources/excerpts/08-testing-strategy.md` (7 official source ids + 1 internal packet) | verified |
| 2 | JUnit 6 and AssertJ | `08.junit-6-and-assertj` | junior | `java=27`, `spring-boot=4.2.1`, `junit=6.1.3`, `assertj=3.27.7`, `mockito=5.24.0` | `sources/excerpts/08-junit-6-and-assertj.md` (14 official source ids + 1 internal packet) | verified |
| 3 | Testcontainers Integration Tests | `08.testcontainers-integration` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `testcontainers=2.0.5`, `postgresql=19.0` | `sources/excerpts/08-testcontainers-integration.md` (8 official source ids + 1 internal packet) | verified |
| 4 | Spring Boot Test Slices and Mocking | `08.spring-boot-test-slices` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `junit=6.1.3` | `sources/excerpts/08-spring-boot-test-slices.md` (8 official source ids + 1 internal packet) | verified |
| 5 | Contract, E2E, and Performance Testing | `08.contract-and-e2e-testing` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `junit=6.1.3`, `testcontainers=2.0.5` | `sources/excerpts/08-contract-and-e2e-testing.md` (11 official source ids + 1 internal packet) | verified |

## Architecture

_Books: Fundamentals of Software Architecture 2e, Hard Parts, DDIA 2e, Microservices Patterns, Implementing DDD, Monolith to Microservices, Balancing Coupling. Current: Spring Modulith 2.2.0, ArchUnit 1.5.1, Spring Framework 7.1.1, Spring Boot 4.2.1, Spring Data JPA 4.2.1, ADR/MADR, microservices.io, Kubernetes: official sources. Lab: `code/java-architecture/` (41 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Modular Monolith and Spring Modulith | `09.modular-monolith-and-spring-modulith` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `spring-modulith=2.2.0`, `archunit=1.5.1` | `sources/excerpts/09-modular-monolith-and-spring-modulith.md` (9 official source ids + 1 internal packet) | verified |
| 2 | DDD: Strategic and Tactical Patterns | `09.ddd-strategic-and-tactical` | senior | `java=27`, `spring-boot=4.2.1`, `spring-modulith=2.2.0`, `spring-data-jpa=4.2.1` | `sources/excerpts/09-ddd-strategic-and-tactical.md` (5 official source ids + 1 internal packet) | verified |
| 3 | Hexagonal and Clean Architecture | `09.hexagonal-and-clean-architecture` | middle | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `archunit=1.5.1` | `sources/excerpts/09-hexagonal-and-clean-architecture.md` (4 official source ids + 1 internal packet) | verified |
| 4 | Architecture Trade-offs and ADRs | `09.architecture-tradeoffs-and-adrs` | senior | `java=27`, `spring-boot=4.2.1`, `spring-modulith=2.2.0`, `archunit=1.5.1` | `sources/excerpts/09-architecture-tradeoffs-and-adrs.md` (6 official source ids + 1 internal packet) | verified |
| 5 | Microservices Boundaries and Decomposition | `09.microservices-boundaries` | senior | `java=27`, `spring-boot=4.2.1`, `spring-modulith=2.2.0` | `sources/excerpts/09-microservices-boundaries.md` (10 official source ids + 1 internal packet) | verified |

## Distributed Systems

_Books: DDIA 2e (2026), Understanding Distributed Systems 2e, Microservices Patterns, Release It! 2e. Current: Resilience4j 2.4.0, Caffeine 3.3.1, Redis 8.12.2, PostgreSQL 19.0, Spring Framework 7.1.1, Spring Boot 4.2.1, Spring Kafka 4.2.1, HTTP RFCs: official sources. Lab: `code/java-distributed-systems/` (40 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Failure Modes and Partial Failure | `10.failure-modes-and-partial-failure` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `resilience4j=2.4.0` | `sources/excerpts/10-failure-modes-and-partial-failure.md` (10 official source ids + 1 internal packet) | verified |
| 2 | Consistency Models and Consensus | `10.consistency-models-and-consensus` | staff | `java=27`, `spring-boot=4.2.1`, `spring-data-jpa=4.2.1`, `postgresql=19.0` | `sources/excerpts/10-consistency-models-and-consensus.md` (9 official source ids + 1 internal packet) | verified |
| 3 | Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads | `10.resilience-patterns` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `resilience4j=2.4.0` | `sources/excerpts/10-resilience-patterns.md` (13 official source ids + 1 internal packet) | verified |
| 4 | Idempotency and Delivery Guarantees | `10.idempotency-and-delivery-guarantees` | senior | `java=27`, `spring-boot=4.2.1`, `spring-kafka=4.2.1`, `kafka-clients=4.4.0`, `postgresql=19.0` | `sources/excerpts/10-idempotency-and-delivery-guarantees.md` (11 official source ids + 1 internal packet) | verified |
| 5 | Distributed Caching and Invalidation | `10.distributed-caching` | senior | `java=27`, `spring-framework=7.1.1`, `spring-boot=4.2.1`, `caffeine=3.3.1`, `redis=8.12.2` | `sources/excerpts/10-distributed-caching.md` (11 official source ids + 1 internal packet) | verified |

## Observability & JVM Performance

_Books: Observability Engineering 2e, SRE 2e, Release It! 2e, Java Performance 2e, Troubleshooting Java 2e. Micrometer/OpenTelemetry: official docs. Current: Micrometer 1.18.1, Micrometer Tracing 1.8.1, OpenTelemetry 1.68.0, Spring Boot 4.2.1, Java 27. Lab: `code/java-observability/` (41 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Logs, Metrics, and Traces: Pillars of Observability | `11.observability-pillars` | middle | `java=27`, `spring-boot=4.2.1`, `micrometer=1.18.1`, `opentelemetry=1.68.0` | `sources/excerpts/11-observability-pillars.md` (11 official source ids + 1 internal packet) | verified |
| 2 | Micrometer and OpenTelemetry in Spring Boot 4 | `11.micrometer-and-opentelemetry` | middle | `java=27`, `spring-boot=4.2.1`, `micrometer=1.18.1`, `micrometer-tracing=1.8.1`, `opentelemetry=1.68.0` | `sources/excerpts/11-micrometer-and-opentelemetry.md` (15 official source ids + 1 internal packet) | verified |
| 3 | Garbage Collection Tuning: G1, ZGC, Generational ZGC | `11.jvm-gc-tuning` | senior | `java=27`, `spring-boot=4.2.1` | `sources/excerpts/11-jvm-gc-tuning.md` (10 official source ids + 1 internal packet) | verified |
| 4 | Profiling and Troubleshooting JVM Applications | `11.profiling-and-troubleshooting` | senior | `java=27`, `spring-boot=4.2.1` | `sources/excerpts/11-profiling-and-troubleshooting.md` (13 official source ids + 1 internal packet) | verified |
| 5 | SLOs, Alerting, and Runbooks | `11.slo-alerting-and-runbooks` | senior | `java=27`, `spring-boot=4.2.1`, `micrometer=1.18.1`, `opentelemetry=1.68.0` | `sources/excerpts/11-slo-alerting-and-runbooks.md` (10 official source ids + 1 internal packet) | verified |

## Build & Delivery

_Books: Docker Deep Dive, Kubernetes in Action 2e, IaC 3e, Terraform Up & Running 3e, Accelerate, DevOps Handbook 2e, Stratospheric. Gradle 9.9.4, Spring Boot 4.2.1, Kubernetes 1.38.0, SLSA 1.2, CycloneDX 1.7, AWS SDK SQS 2.61.7, GraalVM 25: official docs. Lab: `code/java-build-delivery/` (40 tests)._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Gradle Kotlin DSL and Dependency Management | `12.gradle-kotlin-dsl` | middle | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1` | `sources/excerpts/12-gradle-kotlin-dsl.md` (9 official source ids + 1 internal packet) | verified |
| 2 | Containerizing Java Applications | `12.docker-for-java` | middle | `java=27`, `spring-boot=4.2.1` | `sources/excerpts/12-docker-for-java.md` (14 official source ids + 1 internal packet) | verified |
| 3 | Kubernetes for Backend Engineers | `12.kubernetes-for-backend` | senior | `java=27`, `spring-boot=4.2.1`, `kubernetes=1.38.0` | `sources/excerpts/12-kubernetes-for-backend.md` (12 official source ids + 1 internal packet) | verified |
| 4 | CI/CD and Software Supply Chain Security | `12.ci-cd-and-supply-chain` | senior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `slsa=1.2`, `cyclonedx=1.7` | `sources/excerpts/12-ci-cd-and-supply-chain.md` (10 official source ids + 1 internal packet) | verified |
| 5 | Cloud Strategy and AWS for Java Backends | `12.cloud-strategy-aws` | senior | `java=27`, `spring-boot=4.2.1`, `aws-sdk-sqs=2.61.7`, `postgresql=19.0` | `sources/excerpts/12-cloud-strategy-aws.md` (15 official source ids + 1 internal packet) | verified |
| 6 | GraalVM Native Images with Spring Boot | `12.graalvm-native-images` | senior | `java=27`, `spring-boot=4.2.1`, `graalvm=25.6.5.1` | `sources/excerpts/12-graalvm-native-images.md` (10 official source ids + 1 internal packet) | verified |

## Spring AI

_Books: Spring AI in Action (2026), AI Engineering (2025). Spring AI 2.1 reference docs and MCP spec are primary._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Spring AI 2.1 Fundamentals | `13.spring-ai-2-basics` | middle | `java=27`, `spring-boot=4.2.1`, `spring-ai=2.1.1` | `sources/excerpts/13-spring-ai-2-basics.md` (8 official source ids + 1 internal packet) | verified |
| 2 | Chat Clients and Model Configuration | `13.chat-clients-and-models` | middle | `java=27`, `spring-boot=4.2.1`, `spring-ai=2.1.1` | `sources/excerpts/13-chat-clients-and-models.md` (7 official source ids + 1 internal packet) | verified |
| 3 | RAG and Vector Stores | `13.rag-and-vector-stores` | senior | `java=27`, `spring-boot=4.2.1`, `spring-ai=2.1.1`, `postgresql=19.0` | `sources/excerpts/13-rag-and-vector-stores.md` (8 official source ids + 1 internal packet) | verified |
| 4 | Tool Calling and MCP | `13.tool-calling-and-mcp` | senior | `java=27`, `spring-boot=4.2.1`, `spring-ai=2.1.1` | `sources/excerpts/13-tool-calling-and-mcp.md` (7 official source ids + 1 internal packet) | verified |
| 5 | AI Observability and Evaluation | `13.ai-observability-and-evaluation` | senior | `java=27`, `spring-boot=4.2.1`, `spring-ai=2.1.1` | `sources/excerpts/13-ai-observability-and-evaluation.md` (7 official source ids + 1 internal packet) | verified |

## Engineering Craft

_Books: Pragmatic Programmer, A Philosophy of Software Design 2e, Refactoring 2e, Clean Code 2e, Google SWE book. SonarQube rules / docs-as-code: official docs._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Code Quality, Static Analysis, and SonarQube | `14.code-quality-and-sonarqube` | middle | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `sonarqube=2026.6` | `sources/excerpts/14-code-quality-and-sonarqube.md` (10 official source ids + 1 internal packet) | verified |
| 2 | Code Review and Git Workflow | `14.code-review-and-git-workflow` | junior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `conventional-commits=1.0.0` | `sources/excerpts/14-code-review-and-git-workflow.md` (9 official source ids + 1 internal packet) | verified |
| 3 | Technical Writing, API Docs, and ADRs | `14.technical-writing-and-adrs` | middle | `java=27`, `spring-boot=4.2.1`, `madr=4.0.0` | `sources/excerpts/14-technical-writing-and-adrs.md` (6 official source ids + 1 internal packet) | verified |
| 4 | Refactoring Brownfield Codebases | `14.refactoring-brownfield-codebases` | senior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1` | `sources/excerpts/14-refactoring-brownfield-codebases.md` (6 official source ids + 1 internal packet) | verified |
| 5 | Dependency Hygiene and Supply Chain Security | `14.dependency-and-security-hygiene` | senior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `cyclonedx=1.7`, `slsa=1.2` | `sources/excerpts/14-dependency-and-security-hygiene.md` (12 official source ids + 1 internal packet) | verified |

Lab: `code/java-engineering-craft/` (51 tests; artifacts under `quality/`, `review/`, `docs/`, `refactor/`, `dependencies/`).

## Career

_Books: Software Engineer's Guidebook, Staff Engineer, Staff Engineer's Path, Missing README, Beyond CTCI, System Design Interview 1-2._

| Ch | Title | ID | Level | Versions | Sources | Status |
|---:|---|---|---|---|---|---|
| 1 | Junior to Staff: Expectations at Each Level | `15.engineering-levels` | junior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1` | `sources/excerpts/15-engineering-levels.md` (6 official source ids + 1 internal packet) | verified |
| 2 | System Design Interviews | `15.system-design-interviews` | senior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `postgresql=19.0`, `kafka=4.4.0` | `sources/excerpts/15-system-design-interviews.md` (8 official source ids + 1 internal packet) | verified |
| 3 | Portfolio, Writing, and Communication | `15.portfolio-and-communication` | middle | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1` | `sources/excerpts/15-portfolio-and-communication.md` (5 official source ids + 1 internal packet) | verified |
| 4 | Continuous Learning and Staying Current | `15.continuous-learning` | junior | `java=27`, `gradle=9.9.4`, `spring-boot=4.2.1`, `postgresql=19.0`, `kafka=4.4.0` | `sources/excerpts/15-continuous-learning.md` (8 official source ids + 1 internal packet) | verified |

Lab: `code/java-career/` (47 tests; artifacts under `levels/`, `interview/`, `portfolio/`, `learning/`).
