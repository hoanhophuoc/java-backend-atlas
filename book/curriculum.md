# Full Curriculum (Approved, Revision 4)

**Status:** approved by the owner on 2026-12-28 · **24 volumes · 213 chapters**

This is the complete target outline of *Java Backend Atlas*, from zero knowledge to mastery, then the flagship project, then career. The authoritative source is `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md` §5 (chapter lists), §5A (per-volume review), §7 (tracks), and §8 (prerequisites).

**Labels:** *existing* = the chapter is mapped from one of the 85 authored chapters. That chapter is currently an outline-depth summary and will be rewritten to the book standard. *new* = not yet authored. *new (rev 4)* = added by the 2026-12-28 completeness review. By chapter slot: 86 chapters are *existing* and 127 are *new*.

**Current files vs target:** the `book/` folders still follow the old 16-volume layout until the structural renumber commit (roadmap §9). This page lists the approved target. The old chapter that feeds each chapter is shown in parentheses, for example `(was 01.02)`.

## Volume summary

| # | Volume | Chapters | Built from | Main change |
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
| **Total** | | **213** | 85 existing + 128 new or split | |

## 00 — Orientation (4 chapters)

1. How to Use This Atlas (was 00.01) · *existing*
2. Learning Paths: Junior to Staff (was 00.02) — rewritten around the new map · *existing*
3. Backend Mental Models (was 00.03) · *existing*
4. Source Tiers and the Verification Workflow (was 00.04) · *existing*

## 01 — Computer and Web Foundations (8 chapters, all new)

1. How computers run programs: CPU, memory, operating system, processes, files · *new*
2. Linux and the command line from zero · *new*
3. Networking foundations: IP, DNS, TCP, UDP, TLS, ports, firewalls · *new*
4. HTTP and the web: requests, responses, methods, headers, status codes, cookies, caching · *new*
5. Data in memory and on disk: binary, text encodings, JSON, time, money · *new*
6. Your development machine: JDK 27, PATH, jshell, IDE, and the first program · *new*
7. Debugging basics: reading errors, logs, exit codes, and using a debugger · *new*
8. Git from zero: repositories, commits, branches, remotes, merges, conflicts · *new*

## 02 — Developer Toolchain and Engineering Craft (7 chapters)

1. Gradle Kotlin DSL and Dependency Management (was 12.01) · *existing*
2. Maven essentials and build-tool selection: POM, BOMs, wrapper, Maven vs Gradle · *new (rev 4)*
3. Code Review and Git Workflow (was 14.02) — deepens Git from 01.8; CODEOWNERS, review load · *existing*
4. Code Quality, Static Analysis, and SonarQube (was 14.01) — formatting, Checkstyle, Spotless, Error Prone · *existing*
5. Dependency Hygiene and Supply Chain Security (was 14.05) · *existing*
6. Technical Writing, API Docs, and ADRs (was 14.03) — design-doc/RFC process · *existing*
7. Refactoring Brownfield Codebases (was 14.04) — technical debt, strangler-fig moves · *existing*

## 03 — Java Language Foundations (12 chapters)

1. Java platform and language basics: JVM/JDK/JRE, first program, variables, primitives, operators, control flow, arrays, strings, text blocks, `var` · *new*
2. Classes, objects, encapsulation, static members, packages, access control · *new*
3. Inheritance, interfaces, abstract classes, polymorphism, enums, and sealed types · *new*
4. Records, pattern matching, switch expressions, and modern data modeling (was 01.02, expanded) · *existing*
5. Exceptions, error handling, try-with-resources, and AutoCloseable · *new*
6. Generics and the type system: type parameters, bounds, wildcards, erasure · *new*
7. Collections framework in depth: List, Set, Map, Deque, sequenced collections (split from 01.05) · *existing*
8. Lambdas, functional interfaces, method references, and Optional · *new*
9. Streams and functional pipelines: lazy streams, collectors, gatherers, mapMulti (split from 01.05) · *existing*
10. Annotations, reflection, and dynamic proxies: annotation types, retention, `Class<?>`, Method/Field, proxy creation, uses in Spring/Jackson/JPA · *new (rev 4)*
11. I/O, files, NIO.2, serialization, JSON/Jackson 3, date/time, BigDecimal, regex · *new*
12. Java 27: what is new and what changed (was 01.01) · *existing*

## 04 — Java Concurrency and the JVM (10 chapters)

1. Threads and the Java Memory Model: threads, races, synchronized, volatile, happens-before · *new*
2. Locks, atomics, and concurrent collections — CAS, memory ordering, `jcstress` · *new*
3. Executors, thread pools, CompletableFuture, cancellation, timeouts · *new*
4. ForkJoinPool, parallel streams, and structured parallel work · *new*
5. Virtual threads in Java 27 (was 01.03) · *existing*
6. Structured concurrency and scoped values (was 01.04) · *existing*
7. JVM architecture: class loading, bytecode, verification, tiered JIT, JPMS modules, jlink/jpackage · *new*
8. JVM memory and garbage collection — heap, Metaspace, NMT, off-heap (was 01.06) · *existing*
9. JVM performance and profiling: JIT, JFR, JMH, async-profiler, heap dumps, thread dumps, remote debugging (was 01.07) · *existing*
10. Foreign Function and Memory API, AOT cache, and CDS · *new*

## 05 — Spring Framework and Spring Boot Foundations (11 chapters)

1. Spring Framework 7.1 and Spring Boot 4.2.1 overview (was 02.01) — JSpecify null-safety · *existing*
2. IoC container, dependency injection, bean lifecycle, scopes (was 02.02) — ApplicationContext hierarchy · *existing*
3. Auto-configuration and starters (was 02.03) · *existing*
4. Configuration properties, profiles, and validation (was 02.05) — precedence rules · *existing*
5. Spring AOP and proxy mechanics — JDK/CGLIB proxies, SpEL, how `@Transactional` and `@Cacheable` rely on proxies · *new*
6. Spring events and decoupled application flow · *new*
7. Resource loading, type conversion, formatting, and Bean Validation — SpEL, validation groups · *new*
8. Logging, startup, failure analysis, and developer tooling — DevTools, Docker Compose dev services · *new*
9. Spring cache abstraction: @Cacheable, cache managers, consistency · *new*
10. Scheduling and async execution: @Scheduled, @Async, task executors — virtual-thread executors · *new*
11. Spring Batch: jobs, steps, chunk processing, restart, partitioning · *new*

## 06 — Spring Web, Reactive, and Production (9 chapters)

1. Spring MVC internals: DispatcherServlet, handler mapping, argument resolvers, filters, interceptors, error handling, functional endpoints, filter/interceptor ordering · *new*
2. Spring MVC in practice: REST controllers, JSON, content negotiation, validation, file upload/download, ETag/conditional requests, HTTP caching, HTTP/2, compression, error advice (was 02.04) · *existing*
3. HTTP clients: RestClient, HTTP Service Clients, WebClient, timeouts, error mapping, proxy/TLS, observability · *new*
4. Real-time web: SSE, WebSocket, STOMP, scaling long-lived connections · *new*
5. Reactor and reactive programming: Mono, Flux, operators, backpressure, schedulers · *new*
6. WebFlux in practice: functional endpoints, WebClient, R2DBC, reactive transactions, WebTestClient/StepVerifier · *new*
7. WebFlux/Reactor vs virtual threads: decision guide · *new*
8. Spring Boot Actuator and production features: health, metrics, graceful shutdown, startup, virtual-thread server config, client metrics · *new*
9. Spring Cloud: config, discovery, gateway, load balancing · *new*

## 07 — API Design (8 chapters)

1. REST API Design Principles (was 06.01) · *existing*
2. Validation at the Boundary (was 06.03) · *existing*
3. ProblemDetail and RFC 9457 (was 06.02) · *existing*
4. Versioning, Pagination, Filtering (was 06.04) — ETag/conditional requests, idempotency keys · *existing*
5. OpenAPI Contract-First (was 06.05) · *existing*
6. GraphQL: schema, resolvers, batching, subscriptions, federation (split from 06.06) · *existing*
7. gRPC and Protobuf: unary, streaming, deadlines, health, reflection, load balancing (split from 06.06) · *existing*
8. Webhooks, Async APIs (202 + polling job resources, SSE), file transfer, and Gateway Contracts — plus the REST/GraphQL/gRPC/event-driven choice · *new*

## 08 — SQL and Relational Data Modeling (9 chapters, all new)

1. SQL foundations: SELECT, types, NULL semantics, DDL, DML, constraints, set operations · *new*
2. Joins, aggregates, and subqueries · *new*
3. Advanced SQL: CTEs, window functions, recursive queries, LATERAL, upserts, GROUPING SETS/CUBE/ROLLUP · *new*
4. SQL/JSON and JSONB: JSON path, containment, GIN indexes · *new*
5. Data modeling and normalization: ER, keys, 1NF–BCNF, denormalization · *new*
6. Schema design patterns: audit/history, soft deletes, money/time, tenant keys · *new*
7. Views, materialized views, functions, triggers, and stored procedures · *new (rev 4)*
8. Transactions in SQL: transaction control, isolation basics, savepoints, row locks · *new (rev 4)*
9. Query design for performance: sargability, joins, pagination, bulk operations · *new*

## 09 — PostgreSQL and Data Stores (9 chapters)

1. PostgreSQL 19 Essentials and New Features — roles/GRANT, extensions, configuration (was 04.01) · *existing*
2. Indexing and EXPLAIN Analysis — partial/expression/covering/BRIN/GIN indexes (was 04.02) · *existing*
3. Transactions, Isolation, MVCC, and Vacuum (was 04.03, expanded with anomalies) · *existing*
4. PostgreSQL Internals: Storage, WAL, Planner Statistics, Autovacuum, configuration and tuning, backups · *new*
5. Partitioning, Replication, and High Availability — backup/PITR, failover · *new*
6. Redis 8 Caching Patterns — data types, persistence (RDB/AOF), Streams, Cluster, Lua (was 04.04) · *existing*
7. MongoDB 9 Essentials and the Java Driver — schema design, aggregation, indexing, sharding (was 04.05) · *existing*
8. SQL vs NoSQL, OLAP, Time-Series, and Datastore Selection — Cassandra, DynamoDB, ClickHouse overview (was 04.06, expanded) · *existing*
9. PostgreSQL for Search and Vectors: Full-Text, pg_trgm, pgvector — hybrid search, reranking · *new*

## 10 — Persistence: JPA and Hibernate (8 chapters)

1. JPA and Hibernate 7 Fundamentals — persistence context, flush modes, entity lifecycle (was 03.01) · *existing*
2. Spring Data JPA Repositories — auditing, projections, Specifications, Querydsl (was 03.02) · *existing*
3. Transactions, Isolation Levels, and Locking — `@Transactional` propagation, rollback rules, programmatic transactions, optimistic/pessimistic locking, read replicas (was 03.03) · *existing*
4. Entity Mapping and Performance: N+1, Fetching, Batching, bulk loading, second-level cache (was 03.04) · *existing*
5. Hibernate 7 Query and Schema Validation — Criteria API, native queries, projections (was 03.05) · *existing*
6. Schema migrations with Flyway and Liquibase — expand/contract zero-downtime changes · *new*
7. Spring Data JDBC, JdbcClient, and choosing between SQL and ORM — bulk COPY · *new*
8. Multi-Tenancy, Row-Level Security, and Pooling at Scale — read/write splitting, replica routing · *new*

## 11 — Testing (7 chapters)

1. Testing Strategy (was 08.01) · *existing*
2. JUnit 6 and AssertJ — parameterized tests, JSON assertions, clock/time control (was 08.02) · *existing*
3. Test doubles, Mockito, and test design — test-data builders, Awaitility · *new*
4. Spring Boot Test Slices — RestTestClient, MockMvcTester, OutputCapture (was 02.06 + 08.04, merged) · *existing*
5. Testcontainers Integration — modules, reuse, cleanup, anonymized test data (was 08.03) · *existing*
6. Contract and End-to-End Testing — Pact, WireMock, smoke tests (was 08.05) · *existing*
7. Load, Chaos, Property-Based, and Mutation Testing — k6/Gatling thresholds, PIT, flaky tests · *new*

## 12 — Security (8 chapters)

1. Security foundations and threat modeling — STRIDE, attack trees (was 07.06, expanded) · *existing*
2. Cryptography for backend engineers: argon2/bcrypt hashing, AEAD encryption, TLS, PKI, KMS, mTLS · *new*
3. Spring Security 7 Architecture — filter chain, method security (was 07.01) · *existing*
4. Authentication: sessions, JWT, OAuth 2.0/OIDC flows (code+PKCE, client credentials, device), JWKS rotation/revocation, MFA, brute-force protection, DPoP, passkeys/WebAuthn (was 07.02, expanded) · *existing*
5. Authorization Modeling: RBAC, ABAC, ReBAC, policy engines (OPA/Cedar), multi-tenancy (was 07.03) · *existing*
6. OWASP Backend Checklist — OWASP Top 10:2025, Java injection/deserialization/SSRF/XXE/path traversal, SAST/DAST (was 07.04) · *existing*
7. Secrets management, rotation, and workload identity (was 07.05) · *existing*
8. Browser and API security: CORS, CSRF, CSP, headers, Trusted Types · *new*

## 13 — Architecture (7 chapters)

1. Software design foundations: coupling, cohesion, boundaries, layered/onion/vertical-slice design, monorepo vs polyrepo, package-by-feature · *new*
2. Hexagonal and Clean Architecture (was 09.03) · *existing*
3. DDD Strategic and Tactical (was 09.02) · *existing*
4. Modular Monolith and Spring Modulith (was 09.01) · *existing*
5. Microservices Boundaries and decomposition — BFF, strangler fig, cell-based and multi-tenant links (was 09.05) · *existing*
6. Architecture Trade-offs and ADRs — quality attributes/ATAM, C4/arc42 (was 09.04) · *existing*
7. Architecture fitness functions and continuous governance — ArchUnit, CODEOWNERS, team topologies, cost as an architecture concern · *new*

## 14 — Messaging and Event-Driven Architecture (7 chapters)

1. Integration foundations: sync vs async, queues vs logs, integration patterns, event design, ordering, event notification vs state transfer vs event sourcing · *new*
2. Kafka 4 Fundamentals — producer acks, transactions/EOS, consumer groups/rebalance, tiered storage (was 05.01) · *existing*
3. Spring Kafka — retries, DLT, poison messages (was 05.02) · *existing*
4. Kafka Streams — ksqlDB, state stores, Flink link (was 05.03) · *existing*
5. CDC, Schema Registry, Kafka Connect, Debezium, Avro/Protobuf/JSON Schema compatibility, stream operations · *new*
6. Event-Driven Patterns: Outbox, Saga, Transactions (was 05.04) · *existing*
7. Messaging Alternatives: RabbitMQ, SQS, SNS, EventBridge, Pulsar, NATS (was 05.05) · *existing*

## 15 — Distributed Systems (9 chapters)

1. Distributed systems foundations: RPC, serialization, time, clocks, fallacies · *new*
2. Failure Modes and Partial Failure (was 10.01) · *existing*
3. Consistency Models and Consensus (was 10.02) · *existing*
4. Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads (was 10.03) · *existing*
5. Idempotency and Delivery Guarantees (was 10.04) · *existing*
6. Distributed Caching and Invalidation (was 10.05) · *existing*
7. Cross-service consistency in practice: saga, outbox, compensation, 2PC limits · *new*
8. Platform services: service discovery, load balancing, and traffic control · *new*
9. Distributed coordination and workflow: leader election, distributed locks, leases, fencing tokens, job scheduling, durable execution (Temporal/Camunda) · *new (rev 4)*

## 16 — Observability and JVM Operations (7 chapters)

1. Observability Pillars (was 11.01) — observability-driven development · *existing*
2. Logging in practice: SLF4J, Logback, structured logs, sensitive data, log aggregation, correlation, audit logs · *new*
3. Micrometer and OpenTelemetry — PromQL, dashboards, trace context, baggage, exemplars (was 11.02) · *existing*
4. Sampling, Cardinality, and Continuous Profiling at Scale · *new*
5. JVM GC Tuning (was 11.03) · *existing*
6. Profiling and Troubleshooting — heap dumps, thread dumps, deadlocks, Kubernetes diagnostics (was 11.04) · *existing*
7. SLOs, Alerting, and Runbooks — burn-rate alerts, synthetic checks (was 11.05) · *existing*

## 17 — Modern Frontend for Backend Engineers (15 chapters, all new)

1. HTML, CSS, and the browser rendering model from zero · *new*
2. JavaScript for Java engineers: language, DOM, events, fetch, modules · *new*
3. TypeScript 7 for Java engineers · *new*
4. Frontend toolchain and project setup: Node.js 26, pnpm, Vite 8, bundling, linting, environment config · *new (rev 4)*
5. Frontend architecture and the rendering model: CSR, SSR, SSG, RSC · *new*
6. React 19.3.1 essentials for backend engineers — components, hooks, Suspense, Actions, transitions, Compiler, routing (Next.js App Router / React Router), forms and validation (React Hook Form + Zod) · *new*
7. Server state and client state · *new*
8. Design system, styling, and accessibility — Tailwind, Radix/React Aria, WCAG 2.2, i18n · *new*
9. Browser identity and session security · *new*
10. Real-time UX — SSE vs WebSocket, reconnection, Last-Event-ID, offline/PWA · *new*
11. Web performance and Core Web Vitals · *new*
12. Frontend testing and quality · *new*
13. Frontend observability and error handling · *new*
14. Edge, CDN, and frontend deployment · *new*
15. Full-stack integration playbook · *new*

## 18 — Delivery and Cloud (6 chapters)

1. Packaging and running Java applications: jars, layouts, JVM runtime, config, 12-factor, jlink/jpackage · *new*
2. Containerizing Java Applications — multi-stage, distroless, Compose, probes (was 12.02) · *existing*
3. Kubernetes for Backend Engineers — Deployments, Services, Ingress, ConfigMaps/Secrets, HPA, Jobs, RBAC, Helm basics, local clusters (was 12.03) · *existing*
4. CI/CD and Software Supply Chain Security — GitHub Actions/GitLab CI, caching, matrix, environments, approvals, SLSA/Sigstore (was 12.04) · *existing*
5. Cloud Strategy and AWS for Java Backends — EC2/ECS/Fargate/Lambda/EKS, IAM, VPC link, migration 6 Rs (was 12.05) · *existing*
6. GraalVM Native Images with Spring Boot (was 12.06) · *existing*

## 19 — Platform, Cloud, and Operations (12 chapters, all new)

1. Cloud networking for backend engineers · *new*
2. Linux performance and networking diagnostics · *new*
3. Infrastructure as code and environment management — OPA/Kyverno policy as code · *new*
4. GitOps and progressive delivery · *new*
5. Secrets and workload identity — cloud IAM, multi-account strategy, least privilege · *new*
6. JVM runtime in containers and AOT · *new*
7. Database operations at production scale — PITR/restore drills · *new*
8. Messaging and stream operations · *new*
9. Observability platform and incident response — paging/on-call tooling · *new*
10. Platform engineering and the internal developer platform · *new*
11. Compliance, privacy, and data governance · *new*
12. Mobile and multi-client backends · *new*

## 20 — Hyperscale Systems Engineering (15 chapters, all new)

1. Scale fundamentals: estimation, capacity, load testing · *new*
2. Partitioning, sharding, and hot keys — feed/timeline fan-out · *new*
3. Multi-region architecture, consistency, CRDTs · *new*
4. CQRS, event sourcing, and projection operations · *new*
5. Caching at hyperscale · *new*
6. Overload engineering: rate limits, load shedding, backpressure · *new*
7. API gateway, service mesh, eBPF, global traffic steering — DDoS, WAF, bot management · *new*
8. Compute at scale: scheduling, autoscaling, multi-tenancy, isolation · *new*
9. Streaming and async at millions of messages per second · *new*
10. Storage engines and hyperscale datastores · *new*
11. Search, vector retrieval, and AI data at scale · *new*
12. Fault isolation, high availability, disaster recovery — data residency · *new*
13. Observability at scale · *new*
14. FinOps and unit economics · *new*
15. Hyperscale interview mastery · *new*

## 21 — Spring AI (6 chapters)

1. Spring AI 2.1 Fundamentals (was 13.01) · *existing*
2. Chat Clients and Model Configuration — streaming, chat memory, structured output, LLM gateway/multi-provider routing (was 13.02) · *existing*
3. RAG and Vector Stores — chunking, hybrid search/reranking (was 13.03) · *existing*
4. Tool Calling and MCP — advisors, MCP server mode (was 13.04) · *existing*
5. AI Observability and Evaluation (was 13.05) · *existing*
6. Production AI: Guardrails, Token Budgets, and Agents — prompt injection/PII, caching, human approval, red teaming · *new*

## 22 — Flagship Project: HoldFast (12 chapters, all new)

1. Project charter and architecture vision · *new*
2. M0 — Modular monolith skeleton · *new*
3. M1 — Contention core · *new*
4. M2 — Money correctness · *new*
5. M3 — Observability and SLOs · *new*
6. M4 — React 19.3.1 seat map · *new*
7. M5 — Extract `inventory` service · *new*
8. M6 — Event backbone · *new*
9. M7 — Caching and fairness · *new*
10. M8 — Delivery and production infrastructure: containers, CI/CD, Kubernetes, IaC, progressive delivery · *new (rev 4)*
11. M9 — Chaos, region simulation, operations · *new*
12. Portfolio and interview packaging · *new*

## 23 — Career (7 chapters)

1. Junior to Staff: Expectations at Each Level (was 15.01) · *existing*
2. System Design Interviews (was 15.02) · *existing*
3. Portfolio, CV, and Communication (was 15.03) — CV/ATS, LinkedIn, referrals · *existing*
4. Coding interviews: complexity, data structures, and problem patterns · *new (rev 4)*
5. Concurrency, machine-coding, SQL, and behavioral rounds  (split from rev-3 23.4) · *new (rev 4)*
6. Offers, negotiation, and onboarding: level and compensation · *new (rev 4)*
7. Continuous Learning (was 15.04) · *existing*

## Learning tracks

| Track | Volume sequence | Goal |
|---|---|---|
| Absolute beginner | 00 → 01 → 02 → 03 → 04 | Computer, Linux, network, HTTP, Git, Java language, concurrency, JVM |
| Spring backend core | 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12 | Spring service with API, SQL, PostgreSQL, JPA, tests, security |
| Backend professional | Spring backend core → 13 → 14 → 15 → 16 → 18 | Architecture, events, distributed systems, telemetry, delivery |
| Data engineering | 08 → 09 (all) → 19.7 → 20.2/20.3/20.10 | SQL, modeling, PostgreSQL internals, data at scale |
| Full-stack | Spring backend core → 16 → 17 → 22 | React 19.3.1 frontend over the Java API, then HoldFast |
| Scale and platform | Backend professional → 19 → 20 → 21 | Platform operations, hyperscale design, production AI |
| Interview sprint | Backend professional → 13 → 20 (ch. 1, 6, 12, 15) → 23 (ch. 1–6) | System design, concurrency, SQL, behavioral with the flagship as evidence |

## Reading order

Zero knowledge: 00 → 01 → 02 → 03 → 04 → 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12 → 13 → 14 → 15 → 16 → 17 → 18 → 19 → 20 → 21 → 22 → 23. Volume 22 (HoldFast) quotes every earlier volume; volume 23 closes the book with interviews and career. See roadmap §8 for hard chapter-level prerequisites.
