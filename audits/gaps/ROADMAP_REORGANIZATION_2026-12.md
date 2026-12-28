# Roadmap Reorganization Proposal (2026-12-28)

**Scope:** reorder the whole Java Backend Atlas — existing 16 volumes plus the new
volumes approved under Q12–Q15 — into one learning sequence that moves from zero
knowledge to mastery, then the flagship project, then career.

**Status:** proposal for owner approval. This document changes the order and the
outline only. No chapter is renamed, moved, or rewritten until the owner approves.

**Supersedes:** the append-only order in
`audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` §2, §4, and §5. Topic lists, lab keep
rules, and the version pins stay from that proposal.

**Revision 3 (2026-12-28):** full zero-to-master outline. Revision 2 added the SQL
volume and moved PostgreSQL before JPA. This revision audits Java and Spring Boot
(§3), adds a Computer and Web Foundations volume, splits Java into Language
Foundations and Concurrency/JVM, splits Spring into Foundations and Web/Reactive/
Production, and adds the missing fundamentals to every other volume. Totals are now
**24 volumes, 204 chapters**.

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

## 4. New volume map (24 volumes, 204 chapters)

| New # | Volume | Chapters | Built from | Main change |
|---:|---|---:|---|---|
| 00 | Orientation | 4 | 00 | unchanged order; paths rewritten for the new map |
| 01 | Computer and Web Foundations | 8 | new | all new; zero-knowledge start: computer, Linux, network, HTTP, data, dev setup, Git, debugging |
| 02 | Developer Toolchain and Engineering Craft | 6 | 14 + 12.01 | moved early; Gradle chapter joins here |
| 03 | Java Language Foundations | 11 | 01 (part) + new | basics, OOP, exceptions, generics, collections, lambdas, streams, I/O; 8 new |
| 04 | Java Concurrency and the JVM | 10 | 01 (part) + new | threads/JMM, executors, CompletableFuture, FJP, virtual threads, JVM/JIT, GC, profiling, FFM; 5 new |
| 05 | Spring Framework and Spring Boot Foundations | 11 | 02 (part) + new | IoC, auto-config, config, AOP, events, validation, logging, caching, scheduling, Batch; 6 new |
| 06 | Spring Web, Reactive, and Production | 9 | 02 (part) + new | MVC internals, clients, SSE/WebSocket, Reactor, WebFlux, virtual-thread choice, Actuator, Spring Cloud; 8 new |
| 07 | API Design | 8 | 06 | GraphQL and gRPC split; new webhooks/async/gateway chapter |
| 08 | SQL and Relational Data Modeling | 7 | new | all new; SQL from foundations to advanced, data modeling |
| 09 | PostgreSQL and Data Stores | 9 | 04 + 2 new | PG before JPA; new internals, partitioning/HA, search/vector chapters |
| 10 | Persistence: JPA and Hibernate | 8 | 03 + new | after SQL/PG; new migrations basics, JdbcClient/Spring Data JDBC; multi-tenancy/RLS/pooling |
| 11 | Testing | 7 | 08 (+ 02.06) | new test doubles, load/chaos/property chapters; Boot slices merged in |
| 12 | Security | 8 | 07 + new | new foundations/crypto and browser-security chapters; threat model first |
| 13 | Architecture | 7 | 09 + new | new design foundations and fitness-functions chapters |
| 14 | Messaging and Event-Driven Architecture | 7 | 05 + 2 new | new integration foundations and CDC/schema/stream-ops chapters |
| 15 | Distributed Systems | 8 | 10 + 3 new | new foundations, cross-service consistency, platform services chapters |
| 16 | Observability and JVM Operations | 7 | 11 + new | new logging chapter; sampling/cardinality/profiling at scale |
| 17 | Modern Frontend for Backend Engineers | 14 | new (16) | new; HTML/CSS/JS before TypeScript and React |
| 18 | Delivery and Cloud | 6 | 12 − 12.01 + new | new packaging/runtime chapter; Docker, K8s, CI/CD, AWS, GraalVM |
| 19 | Platform, Cloud, and Operations | 12 | new (18) | new |
| 20 | Hyperscale Systems Engineering | 15 | new (17) | new |
| 21 | Spring AI | 6 | 13 | new production AI chapter |
| 22 | Flagship Project: HoldFast | 11 | new (19) | new; capstone |
| 23 | Career | 5 | 15 | new top-company interview loop chapter; last volume |
| **Total** | | **204** | 85 existing + 119 new/moved | |

Count note: revision 2 listed 21 volumes / 153 chapters. Revision 3 adds the
foundations volume (8), Java split (+7), Spring split (+12), and foundations in the
other volumes (+24), minus overlaps/merges; the authoritative list is §5.
None of the 85 existing chapters is dropped; `02.spring-boot-testing-overview`
merges into the Testing chapter instead of existing twice; `06.06 GraphQL/gRPC`
splits into two chapters; `01.05 Collections/generics/streams` splits into three.

## 5. Chapter order in every new volume

`[new]` marks a chapter not yet authored. `(was NN.MM)` gives the origin chapter.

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

### 02 Developer Toolchain and Engineering Craft (6)

1. Gradle Kotlin DSL and Dependency Management (was 12.01)
2. Code Review and Git Workflow (was 14.02) — deepens Git from 01.8
3. Code Quality, Static Analysis, and SonarQube (was 14.01)
4. Dependency Hygiene and Supply Chain Security (was 14.05)
5. Technical Writing, API Docs, and ADRs (was 14.03)
6. Refactoring Brownfield Codebases (was 14.04)

### 03 Java Language Foundations (11)

1. Java platform and language basics: JVM/JDK/JRE, first program, variables, primitives, operators, control flow, arrays, strings [new]
2. Classes, objects, encapsulation, static members, packages, access control [new]
3. Inheritance, interfaces, abstract classes, polymorphism, enums, and sealed types [new]
4. Records, pattern matching, switch expressions, and modern data modeling (was 01.02, expanded)
5. Exceptions, error handling, try-with-resources, and AutoCloseable [new]
6. Generics and the type system: type parameters, bounds, wildcards, erasure [new]
7. Collections framework in depth: List, Set, Map, Deque, sequenced collections (split from 01.05)
8. Lambdas, functional interfaces, method references, and Optional [new]
9. Streams and functional pipelines: lazy streams, collectors, gatherers, mapMulti (split from 01.05)
10. I/O, files, NIO.2, serialization, JSON/Jackson 3, date/time, BigDecimal, regex [new]
11. Java 27: what is new and what changed (was 01.01)

### 04 Java Concurrency and the JVM (10)

1. Threads and the Java Memory Model: threads, races, synchronized, volatile, happens-before [new]
2. Locks, atomics, and concurrent collections [new]
3. Executors, thread pools, CompletableFuture, cancellation, timeouts [new]
4. ForkJoinPool, parallel streams, and structured parallel work [new]
5. Virtual threads in Java 27 (was 01.03)
6. Structured concurrency and scoped values (was 01.04)
7. JVM architecture: class loading, bytecode, verification, tiered JIT [new]
8. JVM memory and garbage collection (was 01.06)
9. JVM performance and profiling: JIT, JFR, JMH, async-profiler (was 01.07)
10. Foreign Function and Memory API, AOT cache, and CDS [new]

### 05 Spring Framework and Spring Boot Foundations (11)

1. Spring Framework 7.1 and Spring Boot 4.2.1 overview (was 02.01)
2. IoC container, dependency injection, bean lifecycle, scopes (was 02.02)
3. Auto-configuration and starters (was 02.03)
4. Configuration properties, profiles, and validation (was 02.05)
5. Spring AOP and proxy mechanics [new]
6. Spring events and decoupled application flow [new]
7. Resource loading, type conversion, formatting, and Bean Validation [new]
8. Logging, startup, failure analysis, and developer tooling [new]
9. Spring cache abstraction: @Cacheable, cache managers, consistency [new]
10. Scheduling and async execution: @Scheduled, @Async, task executors [new]
11. Spring Batch: jobs, steps, chunk processing, restart, partitioning [new]

### 06 Spring Web, Reactive, and Production (9)

1. Spring MVC internals: DispatcherServlet, handler mapping, argument resolvers, filters, interceptors, error handling [new]
2. Spring MVC in practice: REST controllers, JSON, content negotiation, validation, file upload, error advice (was 02.04)
3. HTTP clients: RestClient, HTTP Service Clients, WebClient, timeouts, error mapping [new]
4. Real-time web: SSE, WebSocket, STOMP, scaling long-lived connections [new]
5. Reactor and reactive programming: Mono, Flux, operators, backpressure, schedulers [new]
6. WebFlux in practice: functional endpoints, WebClient, R2DBC [new]
7. WebFlux/Reactor vs virtual threads: decision guide [new]
8. Spring Boot Actuator and production features: health, metrics, graceful shutdown, startup [new]
9. Spring Cloud: config, discovery, gateway, load balancing [new]

### 07 API Design (8)

1. REST API Design Principles (was 06.01)
2. Validation at the Boundary (was 06.03)
3. ProblemDetail and RFC 9457 (was 06.02)
4. Versioning, Pagination, Filtering (was 06.04)
5. OpenAPI Contract-First (was 06.05)
6. GraphQL: schema, resolvers, batching, subscriptions (split from 06.06)
7. gRPC and Protobuf: unary, streaming, deadlines, load balancing (split from 06.06)
8. Webhooks, Async APIs (202 + SSE), and Gateway Contracts [new]

### 08 SQL and Relational Data Modeling (7, all new)

1. SQL foundations: SELECT, types, NULL semantics, DDL, DML, constraints
2. Joins, aggregates, and subqueries
3. Advanced SQL: CTEs, window functions, recursive queries, LATERAL, upserts
4. SQL/JSON and JSONB: JSON path, containment, GIN indexes
5. Data modeling and normalization: ER, keys, 1NF–BCNF, denormalization
6. Schema design patterns: audit/history, soft deletes, money/time, tenant keys
7. Query design for performance: sargability, joins, pagination, bulk operations

### 09 PostgreSQL and Data Stores (9)

1. PostgreSQL 19 Essentials and New Features (was 04.01)
2. Indexing and EXPLAIN Analysis (was 04.02)
3. Transactions, Isolation, MVCC, and Vacuum (was 04.03, expanded with anomalies)
4. PostgreSQL Internals: Storage, WAL, Planner Statistics, Autovacuum [new]
5. Partitioning, Replication, and High Availability [new]
6. Redis 8 Caching Patterns (was 04.04)
7. MongoDB 9 Essentials and the Java Driver (was 04.05)
8. SQL vs NoSQL, OLAP, Time-Series, and Datastore Selection (was 04.06, expanded)
9. PostgreSQL for Search and Vectors: Full-Text, pg_trgm, pgvector [new]

### 10 Persistence: JPA and Hibernate (8)

1. JPA and Hibernate 7 Fundamentals (was 03.01)
2. Spring Data JPA Repositories (was 03.02)
3. Transactions, Isolation Levels, and Locking (was 03.03)
4. Entity Mapping and Performance: N+1, Fetching, Batching (was 03.04)
5. Hibernate 7 Query and Schema Validation (was 03.05)
6. Schema migrations with Flyway and Liquibase [new]
7. Spring Data JDBC, JdbcClient, and choosing between SQL and ORM [new]
8. Multi-Tenancy, Row-Level Security, and Pooling at Scale [new]

### 11 Testing (7)

1. Testing Strategy (was 08.01)
2. JUnit 6 and AssertJ (was 08.02)
3. Test doubles, Mockito, and test design [new]
4. Spring Boot Test Slices (was 02.06 + 08.04, merged)
5. Testcontainers Integration (was 08.03)
6. Contract and End-to-End Testing (was 08.05)
7. Load, Chaos, and Property-Based Testing [new]

### 12 Security (8)

1. Security foundations and threat modeling (was 07.06, expanded with principles)
2. Cryptography for backend engineers: hashing, encryption, TLS, PKI [new]
3. Spring Security 7 Architecture (was 07.01)
4. Authentication: sessions, JWT, OAuth 2.0/OIDC, passkeys/WebAuthn (was 07.02, expanded)
5. Authorization Modeling: RBAC, ABAC, ReBAC, multi-tenancy (was 07.03)
6. OWASP Backend Checklist (was 07.04)
7. Secrets management, rotation, and workload identity (was 07.05)
8. Browser and API security: CORS, CSRF, CSP, headers, Trusted Types [new]

### 13 Architecture (7)

1. Software design foundations: coupling, cohesion, boundaries, layered design [new]
2. Hexagonal and Clean Architecture (was 09.03)
3. DDD Strategic and Tactical (was 09.02)
4. Modular Monolith and Spring Modulith (was 09.01)
5. Microservices Boundaries and decomposition (was 09.05)
6. Architecture Trade-offs and ADRs (was 09.04)
7. Architecture fitness functions and continuous governance [new]

### 14 Messaging and Event-Driven Architecture (7)

1. Integration foundations: sync vs async, queues vs logs, integration patterns [new]
2. Kafka 4 Fundamentals (was 05.01)
3. Spring Kafka (was 05.02)
4. Kafka Streams (was 05.03)
5. CDC, Schema Registry, and Stream Operations [new]
6. Event-Driven Patterns: Outbox, Saga, Transactions (was 05.04)
7. Messaging Alternatives: RabbitMQ, SQS, Pulsar (was 05.05)

### 15 Distributed Systems (8)

1. Distributed systems foundations: RPC, serialization, time, clocks, fallacies [new]
2. Failure Modes and Partial Failure (was 10.01)
3. Consistency Models and Consensus (was 10.02)
4. Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads (was 10.03)
5. Idempotency and Delivery Guarantees (was 10.04)
6. Distributed Caching and Invalidation (was 10.05)
7. Cross-service consistency in practice: saga, outbox, compensation [new]
8. Platform services: service discovery, load balancing, and traffic control [new]

### 16 Observability and JVM Operations (7)

1. Observability Pillars (was 11.01)
2. Logging in practice: SLF4J, Logback, structured logs, sensitive data [new]
3. Micrometer and OpenTelemetry (was 11.02)
4. Sampling, Cardinality, and Continuous Profiling at Scale [new]
5. JVM GC Tuning (was 11.03)
6. Profiling and Troubleshooting (was 11.04)
7. SLOs, Alerting, and Runbooks (was 11.05)

### 17 Modern Frontend for Backend Engineers (14, all new)

1. HTML, CSS, and the browser rendering model from zero
2. JavaScript for Java engineers: language, DOM, events, fetch, modules
3. TypeScript 7 for Java engineers
4. Frontend architecture and the rendering model: CSR, SSR, SSG, RSC
5. React 19.3.1 essentials for backend engineers
6. Server state and client state
7. Design system, styling, and accessibility
8. Browser identity and session security
9. Real-time UX
10. Web performance and Core Web Vitals
11. Frontend testing and quality
12. Frontend observability and error handling
13. Edge, CDN, and frontend deployment
14. Full-stack integration playbook

### 18 Delivery and Cloud (6)

1. Packaging and running Java applications: jars, layouts, JVM runtime, config [new]
2. Containerizing Java Applications (was 12.02)
3. Kubernetes for Backend Engineers (was 12.03)
4. CI/CD and Software Supply Chain Security (was 12.04)
5. Cloud Strategy and AWS for Java Backends (was 12.05)
6. GraalVM Native Images with Spring Boot (was 12.06)

### 19 Platform, Cloud, and Operations (12, all new)

1. Cloud networking for backend engineers
2. Linux performance and networking diagnostics
3. Infrastructure as code and environment management
4. GitOps and progressive delivery
5. Secrets and workload identity
6. JVM runtime in containers and AOT
7. Database operations at production scale
8. Messaging and stream operations
9. Observability platform and incident response
10. Platform engineering and the internal developer platform
11. Compliance, privacy, and data governance
12. Mobile and multi-client backends

### 20 Hyperscale Systems Engineering (15, all new)

1. Scale fundamentals: estimation, capacity, load testing
2. Partitioning, sharding, and hot keys
3. Multi-region architecture, consistency, CRDTs
4. CQRS, event sourcing, and projection operations
5. Caching at hyperscale
6. Overload engineering: rate limits, load shedding, backpressure
7. API gateway, service mesh, eBPF, global traffic steering
8. Compute at scale: scheduling, autoscaling, multi-tenancy, isolation
9. Streaming and async at millions of messages per second
10. Storage engines and hyperscale datastores
11. Search, vector retrieval, and AI data at scale
12. Fault isolation, high availability, disaster recovery
13. Observability at scale
14. FinOps and unit economics
15. Hyperscale interview mastery

### 21 Spring AI (6)

1. Spring AI 2.1 Fundamentals (was 13.01)
2. Chat Clients and Model Configuration (was 13.02)
3. RAG and Vector Stores (was 13.03)
4. Tool Calling and MCP (was 13.04)
5. AI Observability and Evaluation (was 13.05)
6. Production AI: Guardrails, Token Budgets, and Agents [new]

### 22 Flagship Project: HoldFast (11, all new)

1. Project charter and architecture vision
2. M0 — Modular monolith skeleton
3. M1 — Contention core
4. M2 — Money correctness
5. M3 — Observability and SLOs
6. M4 — React 19.3.1 seat map
7. M5 — Extract `inventory` service
8. M6 — Event backbone
9. M7 — Caching and fairness
10. M8 — Chaos, region simulation, operations
11. Portfolio and interview packaging

### 23 Career (5)

1. Junior to Staff: Expectations at Each Level (was 15.01)
2. System Design Interviews (was 15.02)
3. Portfolio and Communication (was 15.03)
4. Top-Company Interview Loops: Coding, Concurrency, Machine-Coding, Behavioral, SQL [new]
5. Continuous Learning (was 15.04)

## 6. Existing chapter → new home (all 85 preserved)

| Old volume | New home (volume.chapter) |
|---|---|
| 00.01–00.04 | 00.1–00.4 |
| 01.01 | 03.11 |
| 01.02 | 03.4 |
| 01.03 | 04.5 |
| 01.04 | 04.6 |
| 01.05 | 03.6, 03.7, 03.9 (split) |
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
| 15.04 | 23.5 |

## 7. Learning tracks on the new map

| Track | Volume sequence | Goal |
|---|---|---|
| Absolute beginner | 00 → 01 → 02 → 03 → 04 | Computer, Linux, network, HTTP, Git, Java language, concurrency, JVM |
| Spring backend core | 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12 | Spring service with API, SQL, PostgreSQL, JPA, tests, security |
| Backend professional | Spring backend core → 13 → 14 → 15 → 16 → 18 | Architecture, events, distributed systems, telemetry, delivery |
| Data engineering | 08 → 09 (all) → 19.7 → 20.2/20.3/20.10 | SQL, modeling, PostgreSQL internals, data at scale |
| Full-stack | Spring backend core → 16 → 17 → 22 | React 19.3.1 frontend over the Java API, then HoldFast |
| Scale and platform | Backend professional → 19 → 20 → 21 | Platform operations, hyperscale design, production AI |
| Interview sprint | Backend professional → 13 → 20 (ch. 1, 6, 12, 15) → 23 | System design, concurrency, SQL, behavioral with the flagship as evidence |

## 8. Hard dependency checks

- 01 (computer, Linux, network, HTTP, data, setup, debugging, Git) precedes every
  later volume. 01.6 setup is a prerequisite for 02.1 Gradle and 03.1 Java.
- 02.1 Gradle is a prerequisite for every lab from volume 03 on.
- 03 (Java language) precedes 04 (concurrency/JVM); 03.6 generics and 03.8 lambdas
  precede 03.9 streams. 04.1–04.4 (JMM, executors, CompletableFuture) precede 04.5
  virtual threads.
- 05 (Spring foundations) assumes 03/04; 05.2 IoC precedes 05.5 AOP (proxies).
  06.1 MVC internals precedes 06.2 MVC practice; 06.3 HTTP clients precedes 06.5/06.6
  Reactor/WebFlux and 07.8 async APIs. 06.8 Actuator links to 16.
- 07 API design assumes 01.4 HTTP and 06.2 MVC. 07.8 webhooks/async APIs depends on
  06.4 SSE/WebSocket and 11.6 contract testing.
- 08 SQL assumes no prior database knowledge. 09.2 indexing references 08.3 (query
  shapes), 08.7 (sargability), 08.5 (keys); 09.4 internals references 09.1–09.3.
- 10 JPA references 08 (SQL/modeling) and 09.1–09.3. 10.6 migrations precedes 19.7
  database operations. 10.8 multi-tenancy depends on 08.6 and 12.5.
- 11.3 test doubles precedes 11.4 test slices; 11.7 load/chaos links to 19.4 and the
  flagship chaos milestone.
- 12.1 threat modeling and 12.2 cryptography precede 12.3 Spring Security; 12.8
  browser/API security links to 17.8.
- 13.1 design foundations precedes 13.2–13.5; 13.4 Modulith precedes the flagship.
- 14.1 integration foundations precedes 14.2 Kafka; 14.5 CDC links to 20.9.
- 15.1 foundations precedes 15.2–15.8; 15.7 cross-service consistency links to
  14.6; 15.8 platform services links to 06.9 Spring Cloud and 20.7.
- 16.2 logging precedes 16.3 Micrometer/OTel; 16.4 sampling links to 20.13.
- 17.1 HTML/CSS and 17.2 JavaScript precede 17.3 TypeScript and 17.5 React; 17.8
  browser identity depends on 12; 17.11 testing depends on 11.6.
- 18.1 packaging precedes 18.2 Docker; 18.2–18.5 precede 19.1–19.7.
- 20 hyperscale assumes 19 platform and 15 distributed systems; 20.11 search/vector
  precedes 21.3 RAG links.
- 22 flagship cites 13 (modulith), 09/10 (locking), 14 (outbox), 16 (telemetry),
  17 (React), 19 (operations), 20 (scale).
- 23 career closes the book and cites the flagship as portfolio evidence.

## 9. Migration mechanics (after approval only)

1. **Approve this map.** The owner answers the decisions in §10.
2. **Structural renumber commit.** Pure move, no content rewrite: rename volume
   folders, chapter files, frontmatter `id` (`NN.MM`), `part`, `related` links,
   `sources/excerpts/NN-*.md`, `meta/verifications/NN-*.md`, README tables,
   `meta/coverage-matrix.md`, `book/index.md`, and the orientation learning paths.
   Labs stay in `code/` unchanged. All 85 chapters stay `verified`; the two moved
   chapters (Gradle, refactoring) keep their verification records under the new
   prefix; split chapters keep their verified parts in the new chapters, with new
   material marked draft. `scripts/verify_kb.py` and `scripts/verify_sources.py`
   must stay green.
3. **Pilot rewrite.** `05-ioc-container-and-beans` (was `02-…`) becomes the style
   and depth pilot, as agreed under Q7.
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

## 10. Decisions needed

1. Approve this new 24-volume, 204-chapter zero-to-master order (or name the
   volumes/chapters to move).
2. Approve the two Java volumes (03 Language Foundations, 04 Concurrency and JVM)
   and the two Spring volumes (05 Foundations, 06 Web/Reactive/Production).
3. Approve the new volume 01 Computer and Web Foundations and the added foundation
   chapters in every other volume (§4–§5).
4. Approve the data reorder (08 SQL → 09 PostgreSQL → 10 JPA) and the structural
   moves (Gradle → 02; `02.06`/`08.04` merge into 11; `01.05` and `06.06` splits).
5. After approval, the first work item is the structural renumber commit (step 2),
   then the pilot rewrite (step 3), then volume-by-volume rewrites in the new order.
