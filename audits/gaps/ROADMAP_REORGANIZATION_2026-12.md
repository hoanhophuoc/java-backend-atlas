# Roadmap Reorganization Proposal (2026-12-28)

**Scope:** reorder the whole Java Backend Atlas — existing 16 volumes plus the new
volumes approved under Q12–Q15 — into one learning sequence that moves from zero
knowledge to mastery, then the flagship project, then career.

**Status:** the owner approved the revision-3 order on 2026-12-28. Revision 4 is the
volume-by-volume completeness review the owner asked for at approval; it adds 9 net
chapters (204 → 213) and keeps the approved volume order. No chapter is renamed,
moved, or rewritten until the structural renumber commit in §9.

**Supersedes:** the append-only order in
`audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` §2, §4, and §5. Topic lists, lab keep
rules, and the version pins stay from that proposal.

**Revision 3 (2026-12-28):** full zero-to-master outline. Revision 2 added the SQL
volume and moved PostgreSQL before JPA. This revision audits Java and Spring Boot
(§3), adds a Computer and Web Foundations volume, splits Java into Language
Foundations and Concurrency/JVM, splits Spring into Foundations and Web/Reactive/
Production, and adds the missing fundamentals to every other volume. Totals became
**24 volumes, 204 chapters** at revision 3.

**Revision 4 (2026-12-28):** every volume 00–23 and all 85 existing chapters were
reviewed one by one at outline level (title, section headings, word count, mapped
new home); findings and additions per volume are in §5A. Revision 4 adds 8 new
chapters (02.2 Maven, 03.10 annotations/reflection/proxies, 08.7 database objects,
08.8 SQL transactions, 15.9 distributed coordination/workflow, 17.4 frontend
toolchain, 22.10 delivery milestone, 23.6 offers/negotiation) and splits revision-3
23.4 into 23.4 and 23.5. Totals are now **24 volumes, 213 chapters**: 85 existing
chapters, all mapped in §6, and 128 new or split chapters.

## 1. Answer: appending volumes 16–19 at the end is not good enough

The current order follows the order in which the chapters were authored, not the
order in which a reader learns. If the new volumes stay at the end:

- The reader meets **Kafka (05)** and **microservices (09/10)** before **API design
  (06)** and **security (07)**. The reader cannot judge a service boundary before
  knowing transactions, contracts, and access control.
- **Gradle, Git workflow, code review, and static analysis (12/14)** arrive after
  everything they serve. A learner cannot build, test, or review code during the
  first ten volumes.
- **Observability (11)** and **deployment (12)** arrive after distributed systems.
  The reader learns failure modes without the tools to see them, and reads about
  production before deploying anything.
- **Frontend (16)** lands after delivery. The full-stack reader waits for 100+
  chapters before writing a single React component.
- **Hyperscale (17)** and **Platform (18)** land after the project would need them.
- **JPA/Hibernate (03) stands before SQL and PostgreSQL (04)**, and the book has no
  SQL-language or data-modeling chapter.
- **Java starts at "What's new in Java 27" (01.01)** and **Spring starts at a
  release-overview chapter (02.01)**. A reader who knows nothing has no Java basics,
  no OOP, no exceptions, no I/O, no threads/JMM, no Spring AOP/events/caching, and no
  Spring MVC internals (§3).

So yes: the roadmap must be reordered and expanded first, in one pass, before any
rewrite.

## 2. Ordering principles

1. **Zero knowledge first.** Every track starts from "I have never done this":
   computers, Linux, network, HTTP, then Java, then Spring, then databases, then
   distributed systems, then production.
2. **Language before framework, framework before architecture.** Concurrency and
   JVM behaviour explain Spring abstractions; Spring abstractions explain module
   boundaries.
3. **Toolchain at the start.** A reader must be able to build, test, review, and
   document code from the first lab onward. Git, Gradle, and quality gates belong
   near the beginning.
4. **SQL and data before ORM.** The reader learns the relational model, SQL, and
   PostgreSQL before JPA/Hibernate hides them. The ORM is a mapping, not a
   substitute for the database.
5. **Correctness before distribution.** Transactions, locking, idempotency, and
   contracts come before messaging and distributed systems.
6. **Measure before scale.** Observability comes before hyperscale; the reader
   must see latency, load, and failure before reasoning about billion users.
7. **Ship before platform depth.** Containers, Kubernetes basics, and CI/CD come
   before cloud networking, IaC, GitOps, and incident command.
8. **Frontend after a secure, tested API.** The frontend volume starts at HTML/CSS/
   JS and assumes REST, validation, error format, security, and testing.
9. **Capstone after all building blocks.** The flagship quotes every volume, so it
   comes after scale and platform. Career and interviews close the book.
10. **No topic is left orphaned.** Any chapter whose volume is dissolved gets an
    explicit new home and a mapping in §6.

## 3. Java and Spring Boot audit (revision 3)

### 3.1 Java volume today (7 chapters, 2,362–8,076 words)

| Old chapter | Words | Covers | Missing at zero-to-master |
|---|---:|---|---|
| 01 Java 27: What's New | 2,362 | JEPs and platform changes | language basics, OOP, everything below |
| 02 Language features | 2,898 | records, sealed types, pattern matching, switch | classes/objects, inheritance/interfaces basics, exceptions, I/O |
| 03 Virtual threads | 2,741 | virtual threads, pinning, limiters | platform threads, races, `synchronized`, `volatile`, JMM |
| 04 Structured concurrency, scoped values | 3,807 | preview API, confinement | executors, thread pools, CompletableFuture, locks, atomics |
| 05 Collections, generics, streams | 4,533 | collections, a slice of generics, streams | generics from zero, lambdas/functional interfaces, Optional, I/O |
| 06 JVM memory and GC | 4,117 | heap, GCs, management APIs | class loading, bytecode, JIT/tiered compilation |
| 07 JVM performance and profiling | 8,076 | JIT, JFR, sampling, JMH | FFM API, AOT/CDS, diagnostics workflow basics |

Missing topics verified with a text search of `book/01-java-27/`: no chapter on
language basics (variables, control flow, arrays, strings), classes/objects,
inheritance/interfaces, exceptions, generics from zero, lambdas/Optional, I/O and
files, JSON/Jackson 3, date/time, BigDecimal/regex, threads/JMM/`java.util.concurrent`
(found only as passing references), or class loading/bytecode/JIT.

### 3.2 Spring Boot volume today (6 chapters, 2,453–12,089 words)

| Old chapter | Words | Covers | Missing at zero-to-master |
|---|---:|---|---|
| 01 Framework 7.1/Boot 4.2 overview | 2,453 | release overview | place to start for a beginner |
| 02 IoC, DI, bean lifecycle | 5,550 | container basics | the rest of the framework below |
| 03 Auto-configuration and starters | 5,011 | conditions, metadata | Boot internals at depth |
| 04 MVC and REST controllers | 6,842 | controllers, JSON, validation, ProblemDetail | MVC internals: DispatcherServlet, handler mapping, argument resolvers, filters, interceptors |
| 05 Configuration and profiles | 9,205 | properties, profiles, metadata | — |
| 06 Boot testing slices | 12,089 | test slices | (merges into the Testing volume) |

Missing topics verified with a text search of `book/02-spring-boot-4-2/`: no chapter
on Spring AOP/proxy mechanics, Spring events, resource loading/type conversion,
Bean Validation as a topic, logging/startup/devtools, caching abstraction,
`@Scheduled`/`@Async`, Spring Batch, HTTP clients (RestClient/HTTP Service
Clients/WebClient), SSE/WebSocket endpoints, Reactor/Mono/Flux/backpressure,
WebFlux/R2DBC, Actuator/production features, or Spring Cloud.

### 3.3 Verdict

1. **Java is not zero-to-master.** It starts at Java 27 features and jumps to
   virtual threads. A beginner cannot start, and a Java 21 developer misses JMM,
   executors, CompletableFuture, class loading, bytecode, and the FFM API. The fix
   is two volumes: **03 Java Language Foundations** (11 chapters, 8 new) and
   **04 Java Concurrency and the JVM** (10 chapters, 5 new).
2. **Spring Boot is not zero-to-master.** It covers IoC/auto-configuration/MVC
   basics but not the framework mechanics a master needs. The fix is two volumes:
   **05 Spring Framework and Spring Boot Foundations** (11 chapters, 6 new) and
   **06 Spring Web, Reactive, and Production** (9 chapters, 8 new).
3. **Every other volume had the same pattern:** it assumed the reader already knew
   the domain basics. Revision 3 adds one or more foundations chapters to each
   domain (computer/network/HTTP in 01, security foundations, design foundations,
   integration foundations, distributed-systems foundations, logging, packaging,
   HTML/CSS/JS before TypeScript/React). See §5.

## 4. New volume map (24 volumes, 213 chapters)

| New # | Volume | Chapters | Built from | Main change |
|---:|---|---:|---|---|
| 00 | Orientation | 4 | 00 | unchanged order; paths rewritten for the new map |
| 01 | Computer and Web Foundations | 8 | new | all new; zero-knowledge start: computer, Linux, network, HTTP, data, dev setup, Git, debugging |
| 02 | Developer Toolchain and Engineering Craft | 7 | 14 + 12.01 | moved early; Gradle chapter joins here; Maven added (rev 4) |
| 03 | Java Language Foundations | 12 | 01 (part) + new | basics, OOP, exceptions, generics, collections, lambdas, streams, annotations/reflection, I/O; 9 new |
| 04 | Java Concurrency and the JVM | 10 | 01 (part) + new | threads/JMM, executors, CompletableFuture, FJP, virtual threads, JVM/JIT, GC, profiling, FFM; 5 new |
| 05 | Spring Framework and Spring Boot Foundations | 11 | 02 (part) + new | IoC, auto-config, config, AOP, events, validation, logging, caching, scheduling, Batch; 6 new |
| 06 | Spring Web, Reactive, and Production | 9 | 02 (part) + new | MVC internals, clients, SSE/WebSocket, Reactor, WebFlux, virtual-thread choice, Actuator, Spring Cloud; 8 new |
| 07 | API Design | 8 | 06 | GraphQL and gRPC split; new webhooks/async/gateway chapter |
| 08 | SQL and Relational Data Modeling | 9 | new | all new; SQL from foundations to advanced, database objects, transactions, data modeling |
| 09 | PostgreSQL and Data Stores | 9 | 04 + 2 new | PG before JPA; new internals, partitioning/HA, search/vector chapters |
| 10 | Persistence: JPA and Hibernate | 8 | 03 + new | after SQL/PG; new migrations basics, JdbcClient/Spring Data JDBC; multi-tenancy/RLS/pooling |
| 11 | Testing | 7 | 08 (+ 02.06) | new test doubles, load/chaos/property chapters; Boot slices merged in |
| 12 | Security | 8 | 07 + new | new foundations/crypto and browser-security chapters; threat model first |
| 13 | Architecture | 7 | 09 + new | new design foundations and fitness-functions chapters |
| 14 | Messaging and Event-Driven Architecture | 7 | 05 + 2 new | new integration foundations and CDC/schema/stream-ops chapters |
| 15 | Distributed Systems | 9 | 10 + 4 new | new foundations, cross-service consistency, platform services, coordination/workflow chapters |
| 16 | Observability and JVM Operations | 7 | 11 + new | new logging chapter; sampling/cardinality/profiling at scale |
| 17 | Modern Frontend for Backend Engineers | 15 | new (16) | new; HTML/CSS/JS and frontend toolchain before TypeScript and React |
| 18 | Delivery and Cloud | 6 | 12 − 12.01 + new | new packaging/runtime chapter; Docker, K8s, CI/CD, AWS, GraalVM |
| 19 | Platform, Cloud, and Operations | 12 | new (18) | new |
| 20 | Hyperscale Systems Engineering | 15 | new (17) | new |
| 21 | Spring AI | 6 | 13 | new production AI chapter |
| 22 | Flagship Project: HoldFast | 12 | new (19) | new; capstone; adds a delivery milestone (rev 4) |
| 23 | Career | 7 | 15 | new coding, interview-round, and offers chapters; last volume |
| **Total** | | **213** | 85 existing + 128 new/moved | |

Count note: revision 2 listed 21 volumes / 153 chapters. Revision 3 adds the
foundations volume (8), Java split (+7), Spring split (+12), and foundations in the
other volumes (+24), minus overlaps/merges; the authoritative list is §5.
Revision 4 adds 8 new chapters and splits 23.4 into two (+1 net), all listed in §5A;
totals are 213. None of the 85 existing chapters is dropped; `02.spring-boot-testing-overview`
merges into the Testing chapter instead of existing twice; `06.06 GraphQL/gRPC`
splits into two chapters; `01.05 Collections/generics/streams` splits into three.

## 5. Chapter order in every new volume

`[new]` marks a chapter not yet authored. `[new, rev 4]` marks a chapter added by
the revision-4 completeness review (§5A). `(was NN.MM)` gives the origin chapter.
The rendered reader-facing copy of this list is `book/curriculum.md` (linked from
the site home page); keep it in sync when this section changes.

### 00 Orientation (4)

1. How to Use This Atlas (was 00.01)
2. Learning Paths: Junior to Staff (was 00.02) — rewritten around the new map
3. Backend Mental Models (was 00.03)
4. Source Tiers and the Verification Workflow (was 00.04)

### 01 Computer and Web Foundations (8, all new)

1. How computers run programs: CPU, memory, operating system, processes, files
2. Linux and the command line from zero
3. Networking foundations: IP, DNS, TCP, UDP, TLS, ports, firewalls
4. HTTP and the web: requests, responses, methods, headers, status codes, cookies, caching
5. Data in memory and on disk: binary, text encodings, JSON, time, money
6. Your development machine: JDK 27, PATH, jshell, IDE, and the first program
7. Debugging basics: reading errors, logs, exit codes, and using a debugger
8. Git from zero: repositories, commits, branches, remotes, merges, conflicts

### 02 Developer Toolchain and Engineering Craft (7)

1. Gradle Kotlin DSL and Dependency Management (was 12.01)
2. Maven essentials and build-tool selection: POM, BOMs, wrapper, Maven vs Gradle [new, rev 4]
3. Code Review and Git Workflow (was 14.02) — deepens Git from 01.8; CODEOWNERS, review load
4. Code Quality, Static Analysis, and SonarQube (was 14.01) — formatting, Checkstyle, Spotless, Error Prone
5. Dependency Hygiene and Supply Chain Security (was 14.05)
6. Technical Writing, API Docs, and ADRs (was 14.03) — design-doc/RFC process
7. Refactoring Brownfield Codebases (was 14.04) — technical debt, strangler-fig moves

### 03 Java Language Foundations (12)

1. Java platform and language basics: JVM/JDK/JRE, first program, variables, primitives, operators, control flow, arrays, strings, text blocks, `var` [new]
2. Classes, objects, encapsulation, static members, packages, access control [new]
3. Inheritance, interfaces, abstract classes, polymorphism, enums, and sealed types [new]
4. Records, pattern matching, switch expressions, and modern data modeling (was 01.02, expanded)
5. Exceptions, error handling, try-with-resources, and AutoCloseable [new]
6. Generics and the type system: type parameters, bounds, wildcards, erasure [new]
7. Collections framework in depth: List, Set, Map, Deque, sequenced collections (split from 01.05)
8. Lambdas, functional interfaces, method references, and Optional [new]
9. Streams and functional pipelines: lazy streams, collectors, gatherers, mapMulti (split from 01.05)
10. Annotations, reflection, and dynamic proxies: annotation types, retention, `Class<?>`, Method/Field, proxy creation, uses in Spring/Jackson/JPA [new, rev 4]
11. I/O, files, NIO.2, serialization, JSON/Jackson 3, date/time, BigDecimal, regex [new]
12. Java 27: what is new and what changed (was 01.01)

### 04 Java Concurrency and the JVM (10)

1. Threads and the Java Memory Model: threads, races, synchronized, volatile, happens-before [new]
2. Locks, atomics, and concurrent collections — CAS, memory ordering, `jcstress` [new]
3. Executors, thread pools, CompletableFuture, cancellation, timeouts [new]
4. ForkJoinPool, parallel streams, and structured parallel work [new]
5. Virtual threads in Java 27 (was 01.03)
6. Structured concurrency and scoped values (was 01.04)
7. JVM architecture: class loading, bytecode, verification, tiered JIT, JPMS modules, jlink/jpackage [new]
8. JVM memory and garbage collection — heap, Metaspace, NMT, off-heap (was 01.06)
9. JVM performance and profiling: JIT, JFR, JMH, async-profiler, heap dumps, thread dumps, remote debugging (was 01.07)
10. Foreign Function and Memory API, AOT cache, and CDS [new]

### 05 Spring Framework and Spring Boot Foundations (11)

1. Spring Framework 7.1 and Spring Boot 4.2.1 overview (was 02.01) — JSpecify null-safety
2. IoC container, dependency injection, bean lifecycle, scopes (was 02.02) — ApplicationContext hierarchy
3. Auto-configuration and starters (was 02.03)
4. Configuration properties, profiles, and validation (was 02.05) — precedence rules
5. Spring AOP and proxy mechanics — JDK/CGLIB proxies, SpEL, how `@Transactional` and `@Cacheable` rely on proxies [new]
6. Spring events and decoupled application flow [new]
7. Resource loading, type conversion, formatting, and Bean Validation — SpEL, validation groups [new]
8. Logging, startup, failure analysis, and developer tooling — DevTools, Docker Compose dev services [new]
9. Spring cache abstraction: @Cacheable, cache managers, consistency [new]
10. Scheduling and async execution: @Scheduled, @Async, task executors — virtual-thread executors [new]
11. Spring Batch: jobs, steps, chunk processing, restart, partitioning [new]

### 06 Spring Web, Reactive, and Production (9)

1. Spring MVC internals: DispatcherServlet, handler mapping, argument resolvers, filters, interceptors, error handling, functional endpoints, filter/interceptor ordering [new]
2. Spring MVC in practice: REST controllers, JSON, content negotiation, validation, file upload/download, ETag/conditional requests, HTTP caching, HTTP/2, compression, error advice (was 02.04)
3. HTTP clients: RestClient, HTTP Service Clients, WebClient, timeouts, error mapping, proxy/TLS, observability [new]
4. Real-time web: SSE, WebSocket, STOMP, scaling long-lived connections [new]
5. Reactor and reactive programming: Mono, Flux, operators, backpressure, schedulers [new]
6. WebFlux in practice: functional endpoints, WebClient, R2DBC, reactive transactions, WebTestClient/StepVerifier [new]
7. WebFlux/Reactor vs virtual threads: decision guide [new]
8. Spring Boot Actuator and production features: health, metrics, graceful shutdown, startup, virtual-thread server config, client metrics [new]
9. Spring Cloud: config, discovery, gateway, load balancing [new]

### 07 API Design (8)

1. REST API Design Principles (was 06.01)
2. Validation at the Boundary (was 06.03)
3. ProblemDetail and RFC 9457 (was 06.02)
4. Versioning, Pagination, Filtering (was 06.04) — ETag/conditional requests, idempotency keys
5. OpenAPI Contract-First (was 06.05)
6. GraphQL: schema, resolvers, batching, subscriptions, federation (split from 06.06)
7. gRPC and Protobuf: unary, streaming, deadlines, health, reflection, load balancing (split from 06.06)
8. Webhooks, Async APIs (202 + polling job resources, SSE), file transfer, and Gateway Contracts — plus the REST/GraphQL/gRPC/event-driven choice [new]

### 08 SQL and Relational Data Modeling (9, all new)

1. SQL foundations: SELECT, types, NULL semantics, DDL, DML, constraints, set operations
2. Joins, aggregates, and subqueries
3. Advanced SQL: CTEs, window functions, recursive queries, LATERAL, upserts, GROUPING SETS/CUBE/ROLLUP
4. SQL/JSON and JSONB: JSON path, containment, GIN indexes
5. Data modeling and normalization: ER, keys, 1NF–BCNF, denormalization
6. Schema design patterns: audit/history, soft deletes, money/time, tenant keys
7. Views, materialized views, functions, triggers, and stored procedures [new, rev 4]
8. Transactions in SQL: transaction control, isolation basics, savepoints, row locks [new, rev 4]
9. Query design for performance: sargability, joins, pagination, bulk operations

### 09 PostgreSQL and Data Stores (9)

1. PostgreSQL 19 Essentials and New Features — roles/GRANT, extensions, configuration (was 04.01)
2. Indexing and EXPLAIN Analysis — partial/expression/covering/BRIN/GIN indexes (was 04.02)
3. Transactions, Isolation, MVCC, and Vacuum (was 04.03, expanded with anomalies)
4. PostgreSQL Internals: Storage, WAL, Planner Statistics, Autovacuum, configuration and tuning, backups [new]
5. Partitioning, Replication, and High Availability — backup/PITR, failover [new]
6. Redis 8 Caching Patterns — data types, persistence (RDB/AOF), Streams, Cluster, Lua (was 04.04)
7. MongoDB 9 Essentials and the Java Driver — schema design, aggregation, indexing, sharding (was 04.05)
8. SQL vs NoSQL, OLAP, Time-Series, and Datastore Selection — Cassandra, DynamoDB, ClickHouse overview (was 04.06, expanded)
9. PostgreSQL for Search and Vectors: Full-Text, pg_trgm, pgvector — hybrid search, reranking [new]

### 10 Persistence: JPA and Hibernate (8)

1. JPA and Hibernate 7 Fundamentals — persistence context, flush modes, entity lifecycle (was 03.01)
2. Spring Data JPA Repositories — auditing, projections, Specifications, Querydsl (was 03.02)
3. Transactions, Isolation Levels, and Locking — `@Transactional` propagation, rollback rules, programmatic transactions, optimistic/pessimistic locking, read replicas (was 03.03)
4. Entity Mapping and Performance: N+1, Fetching, Batching, bulk loading, second-level cache (was 03.04)
5. Hibernate 7 Query and Schema Validation — Criteria API, native queries, projections (was 03.05)
6. Schema migrations with Flyway and Liquibase — expand/contract zero-downtime changes [new]
7. Spring Data JDBC, JdbcClient, and choosing between SQL and ORM — bulk COPY [new]
8. Multi-Tenancy, Row-Level Security, and Pooling at Scale — read/write splitting, replica routing [new]

### 11 Testing (7)

1. Testing Strategy (was 08.01)
2. JUnit 6 and AssertJ — parameterized tests, JSON assertions, clock/time control (was 08.02)
3. Test doubles, Mockito, and test design — test-data builders, Awaitility [new]
4. Spring Boot Test Slices — RestTestClient, MockMvcTester, OutputCapture (was 02.06 + 08.04, merged)
5. Testcontainers Integration — modules, reuse, cleanup, anonymized test data (was 08.03)
6. Contract and End-to-End Testing — Pact, WireMock, smoke tests (was 08.05)
7. Load, Chaos, Property-Based, and Mutation Testing — k6/Gatling thresholds, PIT, flaky tests [new]

### 12 Security (8)

1. Security foundations and threat modeling — STRIDE, attack trees (was 07.06, expanded)
2. Cryptography for backend engineers: argon2/bcrypt hashing, AEAD encryption, TLS, PKI, KMS, mTLS [new]
3. Spring Security 7 Architecture — filter chain, method security (was 07.01)
4. Authentication: sessions, JWT, OAuth 2.0/OIDC flows (code+PKCE, client credentials, device), JWKS rotation/revocation, MFA, brute-force protection, DPoP, passkeys/WebAuthn (was 07.02, expanded)
5. Authorization Modeling: RBAC, ABAC, ReBAC, policy engines (OPA/Cedar), multi-tenancy (was 07.03)
6. OWASP Backend Checklist — OWASP Top 10:2025, Java injection/deserialization/SSRF/XXE/path traversal, SAST/DAST (was 07.04)
7. Secrets management, rotation, and workload identity (was 07.05)
8. Browser and API security: CORS, CSRF, CSP, headers, Trusted Types [new]

### 13 Architecture (7)

1. Software design foundations: coupling, cohesion, boundaries, layered/onion/vertical-slice design, monorepo vs polyrepo, package-by-feature [new]
2. Hexagonal and Clean Architecture (was 09.03)
3. DDD Strategic and Tactical (was 09.02)
4. Modular Monolith and Spring Modulith (was 09.01)
5. Microservices Boundaries and decomposition — BFF, strangler fig, cell-based and multi-tenant links (was 09.05)
6. Architecture Trade-offs and ADRs — quality attributes/ATAM, C4/arc42 (was 09.04)
7. Architecture fitness functions and continuous governance — ArchUnit, CODEOWNERS, team topologies, cost as an architecture concern [new]

### 14 Messaging and Event-Driven Architecture (7)

1. Integration foundations: sync vs async, queues vs logs, integration patterns, event design, ordering, event notification vs state transfer vs event sourcing [new]
2. Kafka 4 Fundamentals — producer acks, transactions/EOS, consumer groups/rebalance, tiered storage (was 05.01)
3. Spring Kafka — retries, DLT, poison messages (was 05.02)
4. Kafka Streams — ksqlDB, state stores, Flink link (was 05.03)
5. CDC, Schema Registry, Kafka Connect, Debezium, Avro/Protobuf/JSON Schema compatibility, stream operations [new]
6. Event-Driven Patterns: Outbox, Saga, Transactions (was 05.04)
7. Messaging Alternatives: RabbitMQ, SQS, SNS, EventBridge, Pulsar, NATS (was 05.05)

### 15 Distributed Systems (9)

1. Distributed systems foundations: RPC, serialization, time, clocks, fallacies [new]
2. Failure Modes and Partial Failure (was 10.01)
3. Consistency Models and Consensus (was 10.02)
4. Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads (was 10.03)
5. Idempotency and Delivery Guarantees (was 10.04)
6. Distributed Caching and Invalidation (was 10.05)
7. Cross-service consistency in practice: saga, outbox, compensation, 2PC limits [new]
8. Platform services: service discovery, load balancing, and traffic control [new]
9. Distributed coordination and workflow: leader election, distributed locks, leases, fencing tokens, job scheduling, durable execution (Temporal/Camunda) [new, rev 4]

### 16 Observability and JVM Operations (7)

1. Observability Pillars (was 11.01) — observability-driven development
2. Logging in practice: SLF4J, Logback, structured logs, sensitive data, log aggregation, correlation, audit logs [new]
3. Micrometer and OpenTelemetry — PromQL, dashboards, trace context, baggage, exemplars (was 11.02)
4. Sampling, Cardinality, and Continuous Profiling at Scale [new]
5. JVM GC Tuning (was 11.03)
6. Profiling and Troubleshooting — heap dumps, thread dumps, deadlocks, Kubernetes diagnostics (was 11.04)
7. SLOs, Alerting, and Runbooks — burn-rate alerts, synthetic checks (was 11.05)

### 17 Modern Frontend for Backend Engineers (15, all new)

1. HTML, CSS, and the browser rendering model from zero
2. JavaScript for Java engineers: language, DOM, events, fetch, modules
3. TypeScript 7 for Java engineers
4. Frontend toolchain and project setup: Node.js 26, pnpm, Vite 8, bundling, linting, environment config [new, rev 4]
5. Frontend architecture and the rendering model: CSR, SSR, SSG, RSC
6. React 19.3.1 essentials for backend engineers — components, hooks, Suspense, Actions, transitions, Compiler, routing (Next.js App Router / React Router), forms and validation (React Hook Form + Zod)
7. Server state and client state
8. Design system, styling, and accessibility — Tailwind, Radix/React Aria, WCAG 2.2, i18n
9. Browser identity and session security
10. Real-time UX — SSE vs WebSocket, reconnection, Last-Event-ID, offline/PWA
11. Web performance and Core Web Vitals
12. Frontend testing and quality
13. Frontend observability and error handling
14. Edge, CDN, and frontend deployment
15. Full-stack integration playbook

### 18 Delivery and Cloud (6)

1. Packaging and running Java applications: jars, layouts, JVM runtime, config, 12-factor, jlink/jpackage [new]
2. Containerizing Java Applications — multi-stage, distroless, Compose, probes (was 12.02)
3. Kubernetes for Backend Engineers — Deployments, Services, Ingress, ConfigMaps/Secrets, HPA, Jobs, RBAC, Helm basics, local clusters (was 12.03)
4. CI/CD and Software Supply Chain Security — GitHub Actions/GitLab CI, caching, matrix, environments, approvals, SLSA/Sigstore (was 12.04)
5. Cloud Strategy and AWS for Java Backends — EC2/ECS/Fargate/Lambda/EKS, IAM, VPC link, migration 6 Rs (was 12.05)
6. GraalVM Native Images with Spring Boot (was 12.06)

### 19 Platform, Cloud, and Operations (12, all new)

1. Cloud networking for backend engineers
2. Linux performance and networking diagnostics
3. Infrastructure as code and environment management — OPA/Kyverno policy as code
4. GitOps and progressive delivery
5. Secrets and workload identity — cloud IAM, multi-account strategy, least privilege
6. JVM runtime in containers and AOT
7. Database operations at production scale — PITR/restore drills
8. Messaging and stream operations
9. Observability platform and incident response — paging/on-call tooling
10. Platform engineering and the internal developer platform
11. Compliance, privacy, and data governance
12. Mobile and multi-client backends

### 20 Hyperscale Systems Engineering (15, all new)

1. Scale fundamentals: estimation, capacity, load testing
2. Partitioning, sharding, and hot keys — feed/timeline fan-out
3. Multi-region architecture, consistency, CRDTs
4. CQRS, event sourcing, and projection operations
5. Caching at hyperscale
6. Overload engineering: rate limits, load shedding, backpressure
7. API gateway, service mesh, eBPF, global traffic steering — DDoS, WAF, bot management
8. Compute at scale: scheduling, autoscaling, multi-tenancy, isolation
9. Streaming and async at millions of messages per second
10. Storage engines and hyperscale datastores
11. Search, vector retrieval, and AI data at scale
12. Fault isolation, high availability, disaster recovery — data residency
13. Observability at scale
14. FinOps and unit economics
15. Hyperscale interview mastery

### 21 Spring AI (6)

1. Spring AI 2.1 Fundamentals (was 13.01)
2. Chat Clients and Model Configuration — streaming, chat memory, structured output, LLM gateway/multi-provider routing (was 13.02)
3. RAG and Vector Stores — chunking, hybrid search/reranking (was 13.03)
4. Tool Calling and MCP — advisors, MCP server mode (was 13.04)
5. AI Observability and Evaluation (was 13.05)
6. Production AI: Guardrails, Token Budgets, and Agents — prompt injection/PII, caching, human approval, red teaming [new]

### 22 Flagship Project: HoldFast (12, all new)

1. Project charter and architecture vision
2. M0 — Modular monolith skeleton
3. M1 — Contention core
4. M2 — Money correctness
5. M3 — Observability and SLOs
6. M4 — React 19.3.1 seat map
7. M5 — Extract `inventory` service
8. M6 — Event backbone
9. M7 — Caching and fairness
10. M8 — Delivery and production infrastructure: containers, CI/CD, Kubernetes, IaC, progressive delivery [new, rev 4]
11. M9 — Chaos, region simulation, operations (was rev-3 M8)
12. Portfolio and interview packaging

### 23 Career (7)

1. Junior to Staff: Expectations at Each Level (was 15.01)
2. System Design Interviews (was 15.02)
3. Portfolio, CV, and Communication (was 15.03) — CV/ATS, LinkedIn, referrals
4. Coding interviews: complexity, data structures, and problem patterns [new, rev 4]
5. Concurrency, machine-coding, SQL, and behavioral rounds [new, rev 4] (split from rev-3 23.4)
6. Offers, negotiation, and onboarding: level and compensation [new, rev 4]
7. Continuous Learning (was 15.04)

## 5A. Per-volume completeness review (revision 4, 00–23)

The owner approved the revision-3 order and asked for a volume-by-volume check that
every volume runs from basics to advanced with nothing missing. Method: each of the
85 existing chapters was read at outline level — title, the 12-section template, all
H2/H3 headings, and word count — and matched to its new home in §6. Findings:

- **All 85 existing chapters are reviewed and mapped** (§6). None is dropped.
- **Existing chapters are outline-depth summaries.** 79 of 85 are under 5,000 words;
  15 are under 2,000 words (Persistence 03.01–03.05 and Data Stores 04.01–04.06 are
  1,288–1,678 words). No chapter reaches the ≥10,000-word technical standard; the
  longest are 02.06 (12,089, merged into 11.4), 02.05 (9,205), and 01.07 (8,076).
  The outline below is complete; the depth arrives in the rewrite phase (§9 step 4).
- **Advanced topics that old chapters mention only in passing** now have a full
  chapter or an explicit section: Actuator (09.05, 11), CORS (07.01), Flyway (04.01),
  WebSocket/SSE (06.06), leader election (10.02), distributed lock (10.05).
- **Revision 4 adds 8 new chapters and splits one** (+9 net, 204 → 213):
  02.2 Maven, 03.10 annotations/reflection/proxies, 08.7 database objects, 08.8 SQL
  transactions, 15.9 distributed coordination/workflow, 17.4 frontend toolchain,
  22.10 delivery milestone, 23.6 offers/negotiation, and the 23.4 → 23.4/23.5 split.
- **Scope expansions** inside existing chapters are listed per volume below and are
  now written into §5.

### 00 Orientation — 4 old chapters → 4 chapters

- Reviewed: 00.01 How to Use This Atlas, 00.02 Learning Paths, 00.03 Backend Mental
  Models, 00.04 Source Tiers and Verification (1,540–1,671 words each).
- Gap: 00.02 still describes the old 16-volume order; it must be rewritten around the
  tracks in §7 (absolute beginner, Spring backend core, backend professional, data,
  full-stack, scale and platform, interview sprint) and the flagship. No new chapter.
- Progression: start here → know the workflow. Complete.

### 01 Computer and Web Foundations — 0 old → 8 chapters (all new)

- Nothing existed; the old book started at Java 27 features and assumed a machine,
  shell, network, files, and Git.
- Checked the 8 titles for zero-level order: hardware/OS → Linux CLI → networking →
  HTTP → data/time/money/Unicode → dev setup → debugging → Git. Add shell scripting,
  permissions, processes, signals, and environment variables to 01.2; the full URL
  journey (browser → DNS → TCP → HTTP → server → database) and proxies to 01.3/01.4.
- Progression: no computer knowledge → first program, debugger, and Git. Complete.

### 02 Developer Toolchain and Engineering Craft — 6 old → 7 chapters

- Reviewed: 14.01 quality/SonarQube (3,032), 14.02 review/Git (2,639), 14.03
  writing/ADRs (2,512), 14.04 refactoring (2,741), 14.05 dependency hygiene (2,971),
  12.01 Gradle (3,071).
- Gap found: the book taught Gradle only. Many Spring teams use Maven and the version
  registry has Maven 3.10.3. **Add 02.2 Maven essentials and build-tool selection**
  (POM, BOMs, wrapper, Maven vs Gradle). Add CODEOWNERS/review load to 02.3,
  design-doc/RFC process to 02.6, technical-debt/strangler moves to 02.7.
- Progression: build → review → quality → supply chain → docs → refactoring. Complete.

### 03 Java Language Foundations — 3 old → 12 chapters

- Reviewed: 01.01 Java 27 overview (2,362), 01.02 modern language (2,898), 01.05
  collections/generics/streams (4,533). No basics, OOP, exceptions, lambdas, or I/O.
- Gap found beyond revision 3: no chapter on **annotations, reflection, and dynamic
  proxies**, which Spring (component scanning, `@Transactional` proxies), Jackson,
  and Bean Validation depend on. **Add 03.10.** Also add `var`/text blocks to 03.1.
- Progression: syntax → OOP → modern data → exceptions → generics → collections →
  lambdas → streams → reflection/proxies → standard library → Java 27 changes. Complete.

### 04 Java Concurrency and the JVM — 4 old → 10 chapters

- Reviewed: 01.03 virtual threads (2,741), 01.04 structured concurrency (3,807),
  01.06 memory/GC (4,117), 01.07 performance (8,076). Threads/races appear only in
  passing; no JMM, locks, executors, CompletableFuture, FJP, class loading, bytecode.
- No new chapter in revision 4. Scope added: `jcstress` and memory ordering (04.2),
  JPMS modules + `jlink`/`jpackage` (04.7), Metaspace/NMT/off-heap (04.8), heap
  dumps/thread dumps/remote debugging (04.9).
- Progression: JMM → primitives → executors → parallel → virtual threads → structured
  concurrency → JVM/bytecode → GC → profiling → FFM/AOT. Complete.

### 05 Spring Framework and Spring Boot Foundations — 4 old → 11 chapters

- Reviewed: 02.01 overview (2,453), 02.02 IoC (5,550), 02.03 auto-configuration
  (5,011), 02.05 configuration (9,205). No AOP, events, validation, logging, cache,
  scheduling, or Batch.
- No new chapter in revision 4 (revision 3 added 6). Scope added: JSpecify null-safety
  (05.1), ApplicationContext hierarchy (05.2), config precedence (05.4), proxy
  mechanics and how `@Transactional`/`@Cacheable` rely on them (05.5), SpEL and
  validation groups (05.7), DevTools and Docker Compose dev services (05.8),
  virtual-thread executors (05.10).
- Progression: overview → IoC → auto-config → config → AOP → events → conversion/
  validation → logging/tooling → cache → scheduling → Batch. Complete.

### 06 Spring Web, Reactive, and Production — 1 old → 9 chapters

- Reviewed: 02.04 MVC/REST (6,842): controllers, binding, JSON, validation,
  ProblemDetail, versioning. No MVC internals, clients, SSE/WebSocket, Reactor,
  WebFlux, Actuator, or Spring Cloud.
- No new chapter in revision 4 (revision 3 added 8). Scope added: functional
  endpoints and filter ordering (06.1), file upload/download, ETag/conditional
  requests, HTTP caching, HTTP/2, compression (06.2), proxy/TLS and client
  observability (06.3), reactive transactions and WebTestClient/StepVerifier (06.6),
  virtual-thread server config and client metrics (06.8).
- Progression: internals → practice → clients → realtime → Reactor → WebFlux →
  decision guide → production features → Spring Cloud. Complete.

### 07 API Design — 6 old → 8 chapters

- Reviewed: 06.01 REST (1,976), 06.02 ProblemDetail (1,975), 06.03 validation (2,087),
  06.04 versioning/pagination (2,150), 06.05 OpenAPI (1,823), 06.06 GraphQL/gRPC
  (2,322). All are short summaries.
- No new chapter in revision 4. Scope added: ETag/conditional requests and
  idempotency-key semantics (07.4), GraphQL federation (07.6), gRPC health/reflection
  (07.7), polling job resources, file transfer, rate-limit headers, and the REST vs
  GraphQL vs gRPC vs event-driven choice (07.8).
- Progression: resource design → validation → errors → evolution/pagination →
  contracts → GraphQL → gRPC → async/webhooks/gateway. Complete.

### 08 SQL and Relational Data Modeling — 0 old → 9 chapters (all new)

- The old book had no SQL chapter; 04.01 assumed SQL knowledge.
- Gap found in revision 3's list: no database objects chapter and no SQL-level
  transaction chapter. **Add 08.7 views, materialized views, functions, triggers,
  and stored procedures** and **08.8 transactions in SQL** (transaction control,
  isolation basics, savepoints, row locks). Also add set operations, GROUPING
  SETS/CUBE/ROLLUP, and a schema-design case study.
- Progression: single-table SQL → joins/aggregates → advanced queries → JSON →
  modeling → schema patterns → database objects → transactions →
  query design. Complete.

### 09 PostgreSQL and Data Stores — 6 old → 9 chapters

- Reviewed: 04.01 PG essentials (1,288), 04.02 indexing/EXPLAIN (1,405), 04.03
  MVCC/vacuum (1,453), 04.04 Redis (1,531), 04.05 MongoDB (1,616), 04.06 SQL vs
  NoSQL (1,540).
- No new chapter in revision 4. Scope added: roles/GRANT/extensions/configuration
  (09.1), partial/expression/covering/BRIN/GIN indexes (09.2), configuration/tuning
  (09.4), backup/PITR and failover (09.5), Redis data types/persistence/Streams/
  Cluster/Lua (09.6), MongoDB schema/aggregation/sharding (09.7), Cassandra,
  DynamoDB, ClickHouse and time-series overview (09.8), hybrid search and reranking
  (09.9).
- Progression: essentials → indexing → transactions → internals → partitioning/HA →
  Redis → MongoDB → selection → search/vector. Complete.

### 10 Persistence: JPA and Hibernate — 5 old → 8 chapters

- Reviewed: 03.01–03.05 (1,360–1,678 words): JPA basics, repositories, transactions/
  locking, mapping/performance, query/validation.
- No new chapter in revision 4 (revision 3 added 3). Scope added: persistence
  context/flush/lifecycle (10.1), auditing/projections/Specifications/Querydsl
  (10.2), `@Transactional` propagation, rollback rules, programmatic transactions,
  optimistic/pessimistic locking, read replicas (10.3), bulk loading and second-level
  cache (10.4), Criteria API/native queries (10.5), expand/contract migrations
  (10.6), bulk COPY (10.7), read/write splitting (10.8).
- Progression: fundamentals → repositories → transactions → mapping/performance →
  queries → migrations → SQL-first alternatives → multi-tenancy/pooling. Complete.

### 11 Testing — 6 old → 7 chapters

- Reviewed: 08.01 strategy (2,406), 08.02 JUnit/AssertJ (2,356), 08.03 Testcontainers
  (2,260), 08.04 test slices (2,266), 08.05 contract/E2E/performance (2,824), 02.06
  Boot testing (12,089).
- No new chapter in revision 4. Scope added: parameterized tests, JSON assertions,
  clock/time control (11.2), test-data builders and Awaitility (11.3),
  RestTestClient/MockMvcTester/OutputCapture (11.4), Testcontainers modules/reuse/
  cleanup and anonymized data (11.5), Pact/WireMock/smoke tests (11.6), mutation
  testing (PIT), k6/Gatling thresholds, flaky tests (11.7).
- Progression: strategy → tools → doubles → slices → containers → contract/E2E →
  load/chaos/property/mutation. Complete.

### 12 Security — 6 old → 8 chapters

- Reviewed: 07.01 Spring Security architecture (2,046), 07.02 authentication (2,223),
  07.03 authorization (2,010), 07.04 OWASP checklist (2,267), 07.05 crypto/secrets
  (2,545), 07.06 threat modeling (2,058).
- No new chapter in revision 4. Scope added: STRIDE/attack trees (12.1),
  argon2/bcrypt, AEAD, KMS, mTLS (12.2), filter chain/method security (12.3), OAuth2
  flows incl. client credentials and device flow, JWKS rotation/revocation, MFA,
  brute-force protection, DPoP (12.4), policy engines (OPA/Cedar) and tenant
  isolation (12.5), OWASP Top 10:2025 and Java-specific injection/deserialization/
  SSRF/XXE/path traversal, SAST/DAST (12.6).
- Progression: threat model → crypto → Spring Security → authn → authz → OWASP →
  secrets/identity → browser/API. Complete.

### 13 Architecture — 5 old → 7 chapters

- Reviewed: 09.01 Modulith (2,919), 09.02 DDD (2,749), 09.03 hexagonal (2,645),
  09.04 trade-offs/ADRs (2,615), 09.05 microservices boundaries (3,000).
- No new chapter in revision 4. Scope added: layered/onion/vertical-slice, monorepo
  vs polyrepo, package-by-feature (13.1), BFF, strangler fig, cell-based and
  multi-tenant links (13.5), quality attributes/ATAM and C4/arc42 (13.6), ArchUnit,
  CODEOWNERS, team topologies, cost as an architecture concern (13.7).
- Progression: design basics → hexagonal → DDD → Modulith → microservices →
  trade-offs → fitness/governance. Complete.

### 14 Messaging and Event-Driven Architecture — 5 old → 7 chapters

- Reviewed: 05.01 Kafka 4 (1,869), 05.02 Spring Kafka (1,862), 05.03 Kafka Streams
  (1,877), 05.04 event patterns (2,224), 05.05 alternatives (2,125).
- No new chapter in revision 4 (revision 3 added 2). Scope added: event design,
  ordering, event notification vs state transfer vs event sourcing (14.1), producer
  acks/transactions/EOS, consumer groups/rebalance, tiered storage (14.2), retries/
  DLT/poison messages (14.3), ksqlDB and Flink link (14.4), Kafka Connect/Debezium
  and Avro/Protobuf/JSON Schema compatibility (14.5), SNS/EventBridge/NATS (14.7).
- Progression: integration basics → Kafka → Spring Kafka → Streams → CDC/schema/ops
  → patterns → alternatives. Complete.

### 15 Distributed Systems — 5 old → 9 chapters

- Reviewed: 10.01 failure modes (3,002), 10.02 consistency/consensus (2,985), 10.03
  resilience (2,863), 10.04 idempotency (3,571), 10.05 distributed caching (3,447).
- Gap found: leader election and distributed locks appear only in passing (10.02,
  10.05); the book had no chapter on the coordination toolkit. **Add 15.9 distributed
  coordination and workflow** (leader election, locks, leases, fencing tokens, job
  scheduling, durable execution with Temporal/Camunda). Add 2PC limits to 15.7 and
  RPC/serialization to 15.1.
- Progression: foundations → failure → consistency → resilience → idempotency →
  caching → cross-service consistency → platform services → coordination/workflow.
  Complete.

### 16 Observability and JVM Operations — 5 old → 7 chapters

- Reviewed: 11.01 pillars (2,247), 11.02 Micrometer/OTel (2,202), 11.03 GC tuning
  (2,401), 11.04 profiling (2,234), 11.05 SLOs (2,342).
- No new chapter in revision 4 (revision 3 added 2). Scope added: observability-driven
  development (16.1), log aggregation/audit logs (16.2), PromQL/dashboards, trace
  context/baggage/exemplars (16.3), heap dumps/thread dumps/deadlocks and Kubernetes
  diagnostics (16.6), burn-rate alerts and synthetic checks (16.7).
- Progression: pillars → logging → metrics/traces → sampling/profiling → GC →
  troubleshooting → SLO/alerting/runbooks. Complete.

### 17 Modern Frontend for Backend Engineers — 0 old → 15 chapters (all new)

- Nothing existed. Gap found: the revision-3 list had no frontend build tooling
  chapter, so the reader could not create or run the project. **Add 17.4 frontend
  toolchain and project setup** (Node.js 26, pnpm, Vite 8, bundling, linting,
  environment config). Also add routing and forms/validation (React Hook Form + Zod)
  to 17.6, i18n to 17.8, offline/PWA to 17.10.
- Progression: HTML/CSS → JavaScript → TypeScript → toolchain → architecture →
  React → state → design/accessibility → security → realtime → performance →
  testing → observability → deployment → integration. Complete.

### 18 Delivery and Cloud — 5 old → 6 chapters

- Reviewed: 12.02 Docker (3,458), 12.03 Kubernetes (3,968), 12.04 CI/CD/supply chain
  (3,666), 12.05 AWS (4,015), 12.06 GraalVM (3,526).
- No new chapter in revision 4 (revision 3 added 18.1). Scope added: 12-factor and
  jlink/jpackage (18.1), multi-stage/distroless/Compose/probes (18.2), ConfigMaps/
  Secrets, Ingress, Jobs, Helm basics, local clusters (18.3), GitHub Actions/GitLab
  CI, caching, matrix, environments, approvals (18.4), EC2/ECS/Fargate/Lambda/EKS
  and migration 6 Rs (18.5).
- Progression: packaging → containers → Kubernetes → CI/CD → cloud → native. Complete.

### 19 Platform, Cloud, and Operations — 0 old → 12 chapters (all new)

- New volume. Gap found: cloud IAM was implicit. Scope added: multi-account strategy
  and least privilege (19.5), OPA/Kyverno policy as code (19.3), PITR/restore drills
  (19.7), paging/on-call tooling (19.9). No new chapter.
- Progression: networking → Linux diagnostics → IaC → GitOps → secrets/IAM → JVM
  runtime → DB ops → messaging ops → observability/incident → platform engineering →
  compliance → mobile/multi-client. Complete.

### 20 Hyperscale Systems Engineering — 0 old → 15 chapters (all new)

- New volume. Scope added: feed/timeline fan-out (20.2), DDoS/WAF/bot management
  (20.7), data residency (20.12), and published case studies (Meta TAO, Discord,
  LinkedIn Kafka, Uber rate limiting) inside the relevant chapters. No new chapter.
- Progression: estimation → partitioning → multi-region → CQRS/ES → caching →
  overload → edge/gateway → compute → streaming → storage → search/AI data →
  isolation/DR → observability → FinOps → interview. Complete.

### 21 Spring AI — 5 old → 6 chapters

- Reviewed: 13.01 Spring AI 2.1 (2,710), 13.02 chat clients (2,943), 13.03 RAG/vector
  stores (3,306), 13.04 tool calling/MCP (3,098), 13.05 observability/evaluation
  (3,282).
- No new chapter in revision 4 (revision 3 added 21.6). Scope added: streaming, chat
  memory, structured output, LLM gateway/multi-provider routing (21.2), chunking,
  hybrid search/reranking (21.3), advisors and MCP server mode (21.4), prompt
  injection/PII, caching, human approval, red teaming (21.6).
- Progression: fundamentals → chat/models → RAG → tools/MCP → eval/observability →
  production hardening. Complete.

### 22 Flagship Project: HoldFast — 0 old → 12 chapters (all new)

- New volume. Gap found: the revision-3 milestones went from M7 caching straight to
  M8 chaos and had no delivery milestone, so the delivery volume was never exercised
  by the capstone. **Add 22.10 M8 delivery and production infrastructure**
  (containers, CI/CD, Kubernetes, IaC, progressive delivery). The old M8 becomes
  M9. Progression: charter → M0 skeleton → M1 contention → M2 money → M3 SLOs →
  M4 React → M5 extraction → M6 events → M7 caching/fairness → M8 delivery → M9
  chaos/region/ops → portfolio. Complete.

### 23 Career — 4 old → 7 chapters

- Reviewed: 15.01 levels (3,361), 15.02 system design (3,453), 15.03 portfolio
  (3,348), 15.04 continuous learning (3,242).
- Gap found: revision 3 put coding, concurrency, machine-coding, SQL, and behavioral
  rounds into one chapter and the book has no algorithms chapter. **Split into 23.4
  coding interviews** (complexity, data structures, problem patterns) **and 23.5
  concurrency, machine-coding, SQL, and behavioral rounds**, and **add 23.6 offers,
  negotiation, and onboarding** (level and compensation evaluation — absent from
  every volume). Add CV/ATS and referrals to 23.3. Old 15.04 becomes 23.7.
- Progression: levels → system design → portfolio → coding → rounds → offers →
  continuous learning. Complete.

### Verdict

After revision 4 every volume (00–23) starts at its own basics (assuming only the
earlier volumes listed in §8) and ends at mastery level; every existing chapter is
preserved and mapped; the 9 net additions close the last outline gaps found in this
review. Nothing in the outline is left without a chapter or an explicit section.
Chapter count: **24 volumes, 213 chapters** (§4, §5).

## 6. Existing chapter → new home (all 85 preserved)

| Old volume | New home (volume.chapter) |
|---|---|
| 00.01–00.04 | 00.1–00.4 |
| 01.01 | 03.12 |
| 01.02 | 03.4 |
| 01.03 | 04.5 |
| 01.04 | 04.6 |
| 01.05 | 03.6, 03.7, 03.9 (split; lambda parts to 03.8) |
| 01.06 | 04.8 |
| 01.07 | 04.9 |
| 02.01 | 05.1 |
| 02.02 | 05.2 |
| 02.03 | 05.3 |
| 02.04 | 06.2 |
| 02.05 | 05.4 |
| 02.06 | 11.4 (merged with 08.04) |
| 03.01–03.05 | 10.1–10.5 |
| 04.01–04.03 | 09.1–09.3 |
| 04.04 | 09.6 |
| 04.05 | 09.7 |
| 04.06 | 09.8 |
| 05.01–05.03 | 14.2–14.4 |
| 05.04 | 14.6 |
| 05.05 | 14.7 |
| 06.01 | 07.1 |
| 06.02 | 07.3 |
| 06.03 | 07.2 |
| 06.04 | 07.4 |
| 06.05 | 07.5 |
| 06.06 | 07.6, 07.7 (split) |
| 07.01 | 12.3 |
| 07.02 | 12.4 |
| 07.03 | 12.5 |
| 07.04 | 12.6 |
| 07.05 | 12.7 (crypto moves to 12.2) |
| 07.06 | 12.1 |
| 08.01 | 11.1 |
| 08.02 | 11.2 |
| 08.03 | 11.5 |
| 08.04 | 11.4 (merged) |
| 08.05 | 11.6 |
| 09.01 | 13.4 |
| 09.02 | 13.3 |
| 09.03 | 13.2 |
| 09.04 | 13.6 |
| 09.05 | 13.5 |
| 10.01–10.05 | 15.2–15.6 |
| 11.01 | 16.1 |
| 11.02 | 16.3 |
| 11.03 | 16.5 |
| 11.04 | 16.6 |
| 11.05 | 16.7 |
| 12.01 | 02.1 |
| 12.02 | 18.2 |
| 12.03 | 18.3 |
| 12.04 | 18.4 |
| 12.05 | 18.5 |
| 12.06 | 18.6 |
| 13.01–13.05 | 21.1–21.5 |
| 14.01 | 02.3 |
| 14.02 | 02.2 |
| 14.03 | 02.5 |
| 14.04 | 02.6 |
| 14.05 | 02.4 |
| 15.01 | 23.1 |
| 15.02 | 23.2 |
| 15.03 | 23.3 |
| 15.04 | 23.7 |

Chapters new in revision 4 with no old source: 02.2, 03.10, 08.7, 08.8, 15.9,
17.4, 22.10, 23.4, 23.5, 23.6. Chapters added at revision 3: 01.1–01.8, 03.1–03.3,
03.5, 03.6, 03.8, 03.10, 03.11, 04.1–04.4, 04.7, 04.10, 05.5–05.11, 06.1, 06.3–06.9,
07.8, 08.1–08.9, 09.4, 09.5, 09.9, 10.6–10.8, 11.3, 11.7, 12.1, 12.2, 12.8, 13.1,
13.7, 14.1, 14.5, 15.1, 15.7, 15.8, 16.2, 16.4, 17.1–17.15, 18.1, 19.1–19.12,
20.1–20.15, 21.6, 22.1–22.12, 23.4–23.6.

## 7. Learning tracks on the new map

| Track | Volume sequence | Goal |
|---|---|---|
| Absolute beginner | 00 → 01 → 02 → 03 → 04 | Computer, Linux, network, HTTP, Git, Java language, concurrency, JVM |
| Spring backend core | 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12 | Spring service with API, SQL, PostgreSQL, JPA, tests, security |
| Backend professional | Spring backend core → 13 → 14 → 15 → 16 → 18 | Architecture, events, distributed systems, telemetry, delivery |
| Data engineering | 08 → 09 (all) → 19.7 → 20.2/20.3/20.10 | SQL, modeling, PostgreSQL internals, data at scale |
| Full-stack | Spring backend core → 16 → 17 → 22 | React 19.3.1 frontend over the Java API, then HoldFast |
| Scale and platform | Backend professional → 19 → 20 → 21 | Platform operations, hyperscale design, production AI |
| Interview sprint | Backend professional → 13 → 20 (ch. 1, 6, 12, 15) → 23 (ch. 1–6) | System design, concurrency, SQL, behavioral with the flagship as evidence |

## 8. Hard dependency checks

- 01 (computer, Linux, network, HTTP, data, setup, debugging, Git) precedes every
  later volume. 01.6 setup is a prerequisite for 02.1/02.2 build tools and 03.1 Java.
- 02.1 Gradle and 02.2 Maven are prerequisites for every lab from volume 03 on.
- 03 (Java language) precedes 04 (concurrency/JVM); 03.6 generics and 03.8 lambdas
  precede 03.9 streams; 03.10 reflection/proxies precedes 05.5 AOP. 04.1–04.4 (JMM,
  executors, CompletableFuture) precede 04.5 virtual threads.
- 05 (Spring foundations) assumes 03/04; 05.2 IoC precedes 05.5 AOP (proxies).
  06.1 MVC internals precedes 06.2 MVC practice; 06.3 HTTP clients precedes 06.5/06.6
  Reactor/WebFlux and 07.8 async APIs. 06.8 Actuator links to 16.
- 07 API design assumes 01.4 HTTP and 06.2 MVC. 07.8 webhooks/async APIs depends on
  06.4 SSE/WebSocket and 11.6 contract testing.
- 08 SQL assumes no prior database knowledge. 08.7 database objects and 08.8 SQL
  transactions precede 09.3/09.4; 09.2 indexing references 08.3 (query shapes), 08.9
  (sargability), 08.5 (keys); 09.4 internals references 09.1–09.3.
- 10 JPA references 08 (SQL/modeling) and 09.1–09.3. 10.6 migrations precedes 19.7
  database operations. 10.8 multi-tenancy depends on 08.6 and 12.5.
- 11.3 test doubles precedes 11.4 test slices; 11.7 load/chaos links to 19.4 and the
  flagship chaos milestone (22.11).
- 12.1 threat modeling and 12.2 cryptography precede 12.3 Spring Security; 12.8
  browser/API security links to 17.9.
- 13.1 design foundations precedes 13.2–13.5; 13.4 Modulith precedes the flagship.
- 14.1 integration foundations precedes 14.2 Kafka; 14.5 CDC links to 20.9.
- 15.1 foundations precedes 15.2–15.9; 15.7 cross-service consistency links to
  14.6; 15.8 platform services links to 06.9 Spring Cloud and 20.7; 15.9 coordination
  links to 15.3/15.4.
- 16.2 logging precedes 16.3 Micrometer/OTel; 16.4 sampling links to 20.13.
- 17.1 HTML/CSS and 17.2 JavaScript precede 17.3 TypeScript; 17.4 toolchain
  precedes 17.5 architecture and 17.6 React; 17.9 browser identity depends on 12;
  17.12 testing depends on 11.6.
- 18.1 packaging precedes 18.2 Docker; 18.2–18.5 precede 19.1–19.7.
- 20 hyperscale assumes 19 platform and 15 distributed systems; 20.11 search/vector
  precedes 21.3 RAG links.
- 22 flagship cites 13 (modulith), 09/10 (locking), 14 (outbox), 16 (telemetry),
  17 (React), 18/19 (delivery: 22.10), 20 (scale).
- 23 career closes the book and cites the flagship as portfolio evidence; 23.4–23.5
  cite 03/04/08/11 and 23.6 cites 23.1–23.2.

## 9. Migration mechanics (approved 2026-12-28)

1. **Map approved 2026-12-28.** Revision 4 records the owner's follow-up review
   (§5A); the structural renumber commit below is the next action.
2. **Structural renumber commit.** Pure move, no content rewrite: rename volume
   folders, chapter files, frontmatter `id` (`NN.MM`), `part`, `related` links,
   `sources/excerpts/NN-*.md`, `meta/verifications/NN-*.md`, README tables,
   `meta/coverage-matrix.md`, `book/index.md`, and the orientation learning paths.
   Labs stay in `code/` unchanged. All 85 chapters stay `verified`; the two moved
   chapters (Gradle, refactoring) keep their verification records under the new
   prefix; split chapters keep their verified parts in the new chapters, with new
   material marked draft. `scripts/verify_kb.py` and `scripts/verify_sources.py`
   must stay green.
3. **Pilot rewrite.** `05.2 IoC container and beans` (`05-ioc-container-and-beans`,
   was `02-…`) becomes the style and depth pilot, as agreed under Q7.
4. **Backbone upgrade.** Rewrite existing chapters in the new volume order,
   applying the additions in the curriculum proposal and §5 of this document as
   each volume is rewritten; each rewrite is a draft until independently verified.
5. **New volumes in place.** Author the new chapters inside their new volumes, in
   the order the tracks need them (01 → 03 → 04 → 05 → 06 → 08 → …), not as a
   separate block at the end.
6. **Re-verify and commit** per volume; update STATE, coverage matrix, session
   log, NEXT-SESSION.

Site URLs change after step 2 because folder names carry the volume number. This
is acceptable before publication. No external links are known to depend on them.

## 10. Decisions (resolved 2026-12-28)

1. **Approved:** the 24-volume zero-to-master order.
2. **Approved:** the two Java volumes (03 Language Foundations, 04 Concurrency and
   JVM) and the two Spring volumes (05 Foundations, 06 Web/Reactive/Production).
3. **Approved:** the new volume 01 Computer and Web Foundations and the added
   foundation chapters in every other volume (§4–§5).
4. **Approved:** the data reorder (08 SQL → 09 PostgreSQL → 10 JPA) and the
   structural moves (Gradle → 02; `02.06`/`08.04` merge into 11; `01.05` and `06.06`
   splits).
5. **Done before the renumber commit:** the owner's follow-up volume-by-volume
   completeness review is revision 4 (§5A): 24 volumes, 213 chapters.
6. **Next work item:** the structural renumber commit (step 2), then the pilot
   rewrite (step 3), then volume-by-volume rewrites and new chapters in the new order.
