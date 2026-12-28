# Roadmap Reorganization Proposal (2026-12-28)

**Scope:** reorder the whole Java Backend Atlas — existing 16 volumes plus the new
volumes approved under Q12–Q15 — into one learning sequence that moves from
foundations to advanced practice, then the flagship project, then career.

**Status:** proposal for owner approval. This document changes the order only.
No chapter is renamed, moved, or rewritten until the owner approves this order.

**Supersedes:** the append-only order in
`audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` §2, §4, and §5. Topic lists, lab keep
rules, and the version pins stay from that proposal.

**Revision 2 (2026-12-28):** added the database and SQL audit (§3). The book had no
chapter on the SQL language or on data modeling, and JPA stood before SQL and
PostgreSQL. This revision adds a new volume 05 **SQL and Relational Data Modeling**,
moves PostgreSQL before JPA, and expands the data-store volume. Totals are now
**21 volumes, 153 chapters**.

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
  chapters before writing a single React component, and the integration chapter
  has no Java API to integrate with in the reader's head yet.
- **Hyperscale (17)** and **Platform (18)** land after the project would need them.
  The flagship milestones (Kafka, caching, chaos, operations) would cite volumes
  that are printed after the milestone.
- **JPA/Hibernate (03) stands before SQL and PostgreSQL (04).** The reader meets
  entities and persistence contexts before learning `SELECT`, joins, or data
  modeling.
- **No chapter teaches the SQL language.** Joins, aggregates, window functions,
  CTEs, and data modeling are assumed, not taught (§3).

So yes: the roadmap must be reordered first, in one pass, before any rewrite.

## 2. Ordering principles

1. **Language before framework, framework before architecture.** Concurrency and
   JVM behaviour explain Spring abstractions; Spring abstractions explain module
   boundaries.
2. **Toolchain at the start.** A reader must be able to build, test, review, and
   document code from the first lab onward. Git, Gradle, and quality gates belong
   near the beginning, not in volume 14.
3. **SQL and data before ORM.** The reader learns the relational model, SQL, and
   PostgreSQL before JPA/Hibernate hides them. The ORM is a mapping, not a
   substitute for the database.
4. **Correctness before distribution.** Transactions, locking, idempotency, and
   contracts come before messaging and distributed systems.
5. **Measure before scale.** Observability comes before hyperscale; the reader
   must see latency, load, and failure before reasoning about billion users.
6. **Ship before platform depth.** Containers, Kubernetes basics, and CI/CD come
   before cloud networking, IaC, GitOps, and incident command.
7. **Full-stack after a secure, tested API.** The frontend volume assumes REST,
   validation, error format, security, testing, and basic observability.
8. **Capstone after all building blocks.** The flagship project quotes every
   volume, so it comes after scale and platform. Career and interviews close the
   book because they use the flagship as evidence.
9. **No topic is left orphaned.** Any chapter whose volume is dissolved (the
   Gradle chapter, the duplicate test-slices chapter) gets an explicit new home.

## 3. Database and SQL audit (revision 2)

### 3.1 What exists today

| Old chapter | Words | Covers | Missing at book depth |
|---|---:|---|---|
| 03.01–03.05 Persistence (JPA, Spring Data, transactions/locking, mapping/N+1, Hibernate query) | 1,360–1,680 | ORM mapping, persistence context, repository queries, isolation/locking from Java | SQL language, data modeling, query plans, PostgreSQL internals |
| 04.01 PostgreSQL 19 Essentials | 1,288 | cluster/schema model, constraints, types, JSONB, `JdbcClient`, pool config | SQL `SELECT`/joins/aggregates, normalization, schema design |
| 04.02 Indexing and EXPLAIN | 1,405 | index types, `EXPLAIN` basics, index selection | planner statistics, join strategies, tuning workflow |
| 04.03 MVCC and Vacuum | 1,453 | MVCC, vacuum, visibility | isolation anomalies table, WAL/checkpoint relationship, autovacuum tuning |
| 04.04–04.06 Redis, MongoDB, SQL vs NoSQL | 1,531–1,616 | caching, document model, selection | OLAP/time-series/columnar choice |
| Planned 06.7 Partitioning, replication, selection at scale | — | shard keys, replicas | — |
| Platform 15.7 Database operations at production scale | — | migrations, PgBouncer, PITR, zero-downtime DDL | — |
| Hyperscale 16.2/3/10 | — | sharding, multi-region, storage engines | — |

Verified search of `book/03-persistence/` and `book/04-data-stores/`: zero chapter
teaches `JOIN`, `GROUP BY`, window functions, CTEs, subqueries, normalization
scales, ER modeling, or DDL/DML as a topic. Every chapter is 1,288–1,680 words,
which is the pre-upgrade outline depth; the 10,000-word book standard is not met
yet.

### 3.2 Verdict on the two questions

1. **Do we have database and SQL chapters from basic to advanced?** Partly.
   PostgreSQL basics, indexing, MVCC, Redis, MongoDB, and datastore selection
   exist. The **SQL language and data modeling are absent**: no foundations, no
   joins/aggregates, no window functions/CTEs, no ER/normalization. PostgreSQL
   internals and advanced features (planner, WAL, partitioning, full-text,
   pgvector) are not at book depth.
2. **Are they in the right order?** No. In the reordered map, Persistence (JPA)
   came before Data Stores, so JPA was taught before SQL. SQL and PostgreSQL must
   come **before** JPA, and SQL foundations must come **before** PostgreSQL
   specifics.

### 3.3 New data sequence (three volumes)

**05 — SQL and Relational Data Modeling** (new, 7 chapters, all new):

1. SQL foundations: `SELECT`, filtering, sorting, `NULL` semantics, data types,
   DDL, DML, constraints, transactions at the statement level.
2. Joins, aggregates, and subqueries: inner/outer/anti joins, `GROUP BY`/`HAVING`,
   set operations, correlated subqueries, `EXISTS`, `IN`.
3. Advanced SQL: CTEs, window functions (`OVER`, `PARTITION BY`, frames, ranking),
   recursive CTEs, `LATERAL`, upserts (`INSERT ... ON CONFLICT`, `MERGE`).
4. SQL/JSON and JSONB: JSON path, containment, `jsonb` operators, GIN indexes,
   when semi-structured data is justified.
5. Data modeling and normalization: ER modeling, keys, functional dependencies,
   1NF–BCNF, denormalization trade-offs, when to break the rules.
6. Schema design patterns: audit/history tables, soft deletes, money and time
   types, multi-tenant keys, surrogate vs natural keys, migration-friendly schema.
7. Query design for performance: sargability, join order, pagination (keyset vs
   offset), bulk operations, avoiding N+1 at the SQL level.

**06 — PostgreSQL and Data Stores** (was 04; 9 chapters, 4 new):

1. PostgreSQL 19 Essentials and New Features (was 04.01)
2. Indexing and EXPLAIN Analysis (was 04.02)
3. Transactions, Isolation, MVCC, and Vacuum (was 04.03; add the isolation
   anomaly table and write-skew/lost-update cases)
4. PostgreSQL Internals: Process Model, Storage, WAL, Planner Statistics, and
   Autovacuum Tuning [new]
5. Partitioning, Replication, and High Availability [new; replaces planned 06.7]
6. Redis 8 Caching Patterns (was 04.04)
7. MongoDB 9 Essentials and the Java Driver (was 04.05)
8. SQL vs NoSQL, OLAP, Time-Series, and Datastore Selection (was 04.06; expand
   with columnar/warehouse choices such as ClickHouse and DuckDB overview)
9. PostgreSQL for Search and Vectors: Full-Text, pg_trgm, and pgvector [new]

**07 — Persistence: JPA and Hibernate** (was 03; 6 chapters, unchanged list):

1. JPA and Hibernate 7 Fundamentals (was 03.01)
2. Spring Data JPA Repositories (was 03.02)
3. Transactions, Isolation Levels, and Locking (was 03.03)
4. Entity Mapping and Performance: N+1, Fetching, Batching (was 03.04)
5. Hibernate 7 Query and Schema Validation (was 03.05)
6. Multi-Tenancy, Row-Level Security, and Pooling at Scale [new]

Database operations stay in 16.7; sharding, multi-region, and storage engines stay
in 17.2, 17.3, and 17.10; SQL drills join the interview chapter 20.4.

### 3.4 Research pointers to verify at authoring time

[PostgreSQL 19 SQL reference](https://www.postgresql.org/docs/19/sql.html),
[PostgreSQL queries](https://www.postgresql.org/docs/19/queries.html),
[Advanced features](https://www.postgresql.org/docs/19/tutorial-advanced.html),
[Window functions](https://www.postgresql.org/docs/19/functions-window.html),
[CTEs](https://www.postgresql.org/docs/19/queries-with.html),
[Diagram of access methods (WAL)](https://www.postgresql.org/docs/19/wal-internals.html),
[Planner/optimizer](https://www.postgresql.org/docs/19/planner-optimizer.html),
[Monitoring statistics](https://www.postgresql.org/docs/19/monitoring-stats.html),
[Table partitioning](https://www.postgresql.org/docs/19/ddl-partitioning.html),
[Logical replication](https://www.postgresql.org/docs/19/logical-replication.html),
[Full-text search](https://www.postgresql.org/docs/19/textsearch.html),
[pgvector](https://github.com/pgvector/pgvector),
[SQL:2023 standard](https://www.iso.org/standard/76583.html),
[ClickHouse docs](https://clickhouse.com/docs),
[DuckDB docs](https://duckdb.org/docs).

## 4. New volume map (21 volumes, 153 chapters)

| New # | Volume | Chapters | Built from | Main change |
|---:|---|---:|---|---|
| 00 | Orientation | 4 | 00 | unchanged order; new full-stack and hyperscale paths |
| 01 | Java 27 | 7 | 01 | reorder: collections before concurrency |
| 02 | Engineering Craft and Toolchain | 6 | 14 + 12.01 | moved early; Gradle chapter joins here |
| 03 | Spring Boot 4.2.1 | 7 | 02 | new HTTP client/SSE/WebSocket and reactive-vs-virtual-threads chapters; test-slices chapter merges into 08 |
| 04 | API Design | 7 | 06 | new webhooks, async APIs, gateway contract chapter |
| 05 | SQL and Relational Data Modeling | 7 | new | all new; SQL language and data modeling from foundations to advanced |
| 06 | PostgreSQL and Data Stores | 9 | 04 + 2 new | PG before JPA; new internals, partitioning/HA, search/vector chapters |
| 07 | Persistence: JPA and Hibernate | 6 | 03 | now after SQL and PostgreSQL; new multi-tenancy/RLS/pooling chapter |
| 08 | Testing | 6 | 08 (+ 02.06) | new load, chaos, property-based testing chapter; Boot slices merged in |
| 09 | Security | 6 | 07 | upgrade only |
| 10 | Architecture | 5 | 09 | upgrade only |
| 11 | Messaging and Event-Driven Architecture | 6 | 05 | new CDC, schema evolution, stream-operations chapter |
| 12 | Distributed Systems | 5 | 10 | upgrade only |
| 13 | Observability and JVM | 6 | 11 | new sampling, cardinality, continuous profiling chapter |
| 14 | Modern Frontend for Backend Engineers | 12 | new (16) | new; TypeScript before React |
| 15 | Delivery and Cloud | 5 | 12 − 12.01 | Docker, Kubernetes, CI/CD, AWS, GraalVM |
| 16 | Platform, Cloud, and Operations | 12 | new (18) | new |
| 17 | Hyperscale Systems Engineering | 15 | new (17) | new |
| 18 | Spring AI | 6 | 13 | new production AI chapter |
| 19 | Flagship Project: HoldFast | 11 | new (19) | new; capstone |
| 20 | Career | 5 | 15 | new top-company interview loop chapter; last volume |
| **Total** | | **153** | 85 existing + 10 upgrades + 58 new | |

Count note: revision 1 listed 144; this revision adds the 7-chapter SQL volume and
2 PostgreSQL chapters (old vol 06 grew 7 → 9) for **153**. The original proposal's
"146" was corrected to 145 in revision 1 and is moot now; the authoritative total
is this table.

Deleted/merged items: none of the 85 existing chapters is dropped;
`02.spring-boot-testing-overview` is merged into the deeper Testing chapter
instead of existing twice.

## 5. Chapter order in every new volume

`[new]` marks a chapter not yet authored. `(was NN.MM)` gives the origin chapter.

### 00 Orientation (4)

1. How to Use This Atlas (was 00.01)
2. Learning Paths: Junior to Staff (was 00.02) — rewritten around the new map
3. Backend Mental Models (was 00.03)
4. Source Tiers and the Verification Workflow (was 00.04)

### 01 Java 27 (7)

1. Java 27: What's New and What Changed (was 01.01)
2. Modern Java Language: Records, Sealed Types, Pattern Matching, Switch (was 01.02)
3. Collections, Generics, and Streams in Practice (was 01.05)
4. Virtual Threads in Java 27 (was 01.03)
5. Structured Concurrency and Scoped Values (was 01.04)
6. JVM Memory Model and Garbage Collection (was 01.06)
7. JVM Performance and Profiling (was 01.07)

### 02 Engineering Craft and Toolchain (6)

1. Gradle Kotlin DSL and Dependency Management (was 12.01)
2. Code Review and Git Workflow (was 14.02)
3. Code Quality, Static Analysis, and SonarQube (was 14.01)
4. Dependency Hygiene and Supply Chain Security (was 14.05)
5. Technical Writing, API Docs, and ADRs (was 14.03)
6. Refactoring Brownfield Codebases (was 14.04)

### 03 Spring Boot 4.2.1 (7)

1. Spring Framework 7.1.1 and Spring Boot 4.2.1: What's New (was 02.01)
2. IoC Container, Dependency Injection, and Bean Lifecycle (was 02.02)
3. Auto-Configuration and Starters (was 02.03)
4. Configuration Properties, Profiles, and Validation (was 02.05)
5. Spring MVC and REST Controllers (was 02.04)
6. HTTP Clients, SSE, and WebSocket Endpoints [new]
7. WebFlux/Reactor vs Virtual Threads [new]

### 04 API Design (7)

1. REST API Design Principles (was 06.01)
2. Validation at the Boundary (was 06.03)
3. ProblemDetail and RFC 9457 (was 06.02)
4. Versioning, Pagination, Filtering (was 06.04)
5. OpenAPI Contract-First (was 06.05)
6. GraphQL and gRPC Alternatives (was 06.06)
7. Webhooks, Async APIs (202 + SSE), and Gateway Contracts [new]

### 05 SQL and Relational Data Modeling (7, all new)

1. SQL foundations: SELECT, types, NULL semantics, DDL, DML, constraints
2. Joins, aggregates, and subqueries
3. Advanced SQL: CTEs, window functions, recursive queries, LATERAL, upserts
4. SQL/JSON and JSONB: JSON path, containment, GIN indexes
5. Data modeling and normalization: ER, keys, 1NF–BCNF, denormalization
6. Schema design patterns: audit/history, soft deletes, money/time, tenant keys
7. Query design for performance: sargability, joins, pagination, bulk operations

### 06 PostgreSQL and Data Stores (9)

1. PostgreSQL 19 Essentials and New Features (was 04.01)
2. Indexing and EXPLAIN Analysis (was 04.02)
3. Transactions, Isolation, MVCC, and Vacuum (was 04.03, expanded)
4. PostgreSQL Internals: Storage, WAL, Planner Statistics, Autovacuum [new]
5. Partitioning, Replication, and High Availability [new]
6. Redis 8 Caching Patterns (was 04.04)
7. MongoDB 9 Essentials and the Java Driver (was 04.05)
8. SQL vs NoSQL, OLAP, Time-Series, and Datastore Selection (was 04.06, expanded)
9. PostgreSQL for Search and Vectors: Full-Text, pg_trgm, pgvector [new]

### 07 Persistence: JPA and Hibernate (6)

1. JPA and Hibernate 7 Fundamentals (was 03.01)
2. Spring Data JPA Repositories (was 03.02)
3. Transactions, Isolation Levels, and Locking (was 03.03)
4. Entity Mapping and Performance: N+1, Fetching, Batching (was 03.04)
5. Hibernate 7 Query and Schema Validation (was 03.05)
6. Multi-Tenancy, Row-Level Security, and Pooling at Scale [new]

### 08 Testing (6)

1. Testing Strategy (was 08.01)
2. JUnit 6 and AssertJ (was 08.02)
3. Spring Boot Test Slices (was 02.06 + 08.04, merged)
4. Testcontainers Integration (was 08.03)
5. Contract and End-to-End Testing (was 08.05)
6. Load, Chaos, and Property-Based Testing [new]

### 09 Security (6)

1. Spring Security 7 Architecture (was 07.01)
2. Authentication, Sessions, JWT, OIDC (was 07.02)
3. Authorization Modeling (was 07.03)
4. OWASP Backend Checklist (was 07.04)
5. Cryptography and Secrets (was 07.05)
6. Threat Modeling (was 07.06)

### 10 Architecture (5)

1. Modular Monolith and Spring Modulith (was 09.01)
2. DDD Strategic and Tactical (was 09.02)
3. Hexagonal and Clean Architecture (was 09.03)
4. Architecture Trade-offs and ADRs (was 09.04)
5. Microservices Boundaries (was 09.05)

### 11 Messaging and Event-Driven Architecture (6)

1. Kafka 4 Fundamentals (was 05.01)
2. Spring Kafka (was 05.02)
3. Kafka Streams (was 05.03)
4. CDC, Schema Registry, and Stream Operations [new]
5. Event-Driven Patterns: Outbox, Saga, Transactions (was 05.04)
6. Messaging Alternatives: RabbitMQ, SQS, Pulsar (was 05.05)

### 12 Distributed Systems (5)

1. Failure Modes and Partial Failure (was 10.01)
2. Consistency Models and Consensus (was 10.02)
3. Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads (was 10.03)
4. Idempotency and Delivery Guarantees (was 10.04)
5. Distributed Caching and Invalidation (was 10.05)

### 13 Observability and JVM (6)

1. Observability Pillars (was 11.01)
2. Micrometer and OpenTelemetry (was 11.02)
3. Sampling, Cardinality, and Continuous Profiling at Scale [new]
4. JVM GC Tuning (was 11.03)
5. Profiling and Troubleshooting (was 11.04)
6. SLOs, Alerting, and Runbooks (was 11.05)

### 14 Modern Frontend for Backend Engineers (12, all new)

1. Frontend architecture and the rendering model
2. TypeScript 7 for Java engineers
3. React 19.3.1 essentials for backend engineers
4. Server state and client state
5. Design system, styling, and accessibility
6. Browser identity and session security
7. Real-time UX
8. Web performance and Core Web Vitals
9. Frontend testing and quality
10. Frontend observability and error handling
11. Edge, CDN, and frontend deployment
12. Full-stack integration playbook

### 15 Delivery and Cloud (5)

1. Containerizing Java Applications (was 12.02)
2. Kubernetes for Backend Engineers (was 12.03)
3. CI/CD and Software Supply Chain Security (was 12.04)
4. Cloud Strategy and AWS for Java Backends (was 12.05)
5. GraalVM Native Images with Spring Boot (was 12.06)

### 16 Platform, Cloud, and Operations (12, all new)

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

### 17 Hyperscale Systems Engineering (15, all new)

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

### 18 Spring AI (6)

1. Spring AI 2.1 Fundamentals (was 13.01)
2. Chat Clients and Model Configuration (was 13.02)
3. RAG and Vector Stores (was 13.03)
4. Tool Calling and MCP (was 13.04)
5. AI Observability and Evaluation (was 13.05)
6. Production AI: Guardrails, Token Budgets, and Agents [new]

### 19 Flagship Project: HoldFast (11, all new)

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

### 20 Career (5)

1. Junior to Staff: Expectations at Each Level (was 15.01)
2. System Design Interviews (was 15.02)
3. Portfolio and Communication (was 15.03)
4. Top-Company Interview Loops: Coding, Concurrency, Machine-Coding, Behavioral [new]
5. Continuous Learning (was 15.04)

## 6. Learning tracks on the new map

The volume order is the default path. Tracks give shorter routes for specific goals.

| Track | Volume sequence | Goal |
|---|---|---|
| Backend core | 00 → 01 → 02 → 03 → 04 → 05 → 06 → 07 → 08 | One secured, tested Spring service with SQL, PostgreSQL, and caching |
| Data engineering | 05 → 06 (all) → 16.7 → 17.2/17.3/17.10 | SQL, data modeling, PostgreSQL internals, and data at scale |
| Backend professional | Backend core → 09 → 10 → 11 → 12 → 13 → 15 | A service with modules, events, failure handling, telemetry, and delivery |
| Full-stack | Backend core → 13 → 14 → 19 | React 19.3.1 frontend over the Java API, then HoldFast |
| Scale and platform | Backend professional → 16 → 17 → 18 | Platform operations, hyperscale design, production AI |
| Interview sprint | Backend professional → 10 → 17 (ch. 1, 6, 12, 15) → 20 | System-design, SQL, and behavioral preparation with the flagship as evidence |

Prerequisite shortcuts are explicit: a reader who takes the full-stack track
after 08 already knows REST, validation, ProblemDetail, SQL, security, and testing,
so volume 14 assumes no Java topics beyond volume 08.

## 7. Hard dependency checks

- `02.01` Gradle is a prerequisite for every lab from volume 03 on. It is now in
  volume 02.
- `03.06` HTTP clients and `03.07` WebFlux/virtual threads must come after
  `01.04 Virtual Threads` and `03.05 MVC`; both are in place.
- `04.07` webhooks/async APIs depends on `03.06` (SSE/WebSocket) and on `08.05`
  contract testing; it sits at the end of volume 04 and links forward, as the
  current chapters already link forward.
- `05` SQL assumes no prior database knowledge and teaches the query language used
  by every later data chapter. `06.2` indexing references `05.3` (window/CTE
  shapes), `05.7` (sargability), and `05.5` (keys). `06.4` internals references
  `06.1–06.3`.
- `07` JPA/Hibernate references `05` (SQL and modeling) and `06.1–06.3`; SQL
  executes under the ORM. `07.6` multi-tenancy depends on `05.6` (tenant keys) and
  `09.3` authorization modeling; it covers enforcement at the database layer and
  links forward to security.
- `08.06` load/chaos testing depends on `08.04` Testcontainers and forward-links
  to `16.4` progressive delivery and `19` chaos milestone.
- `11.4` CDC/schema registry depends on `11.1–11.3` Kafka basics and forward-links
  to `17.9` streaming at scale.
- `13.3` sampling/cardinality depends on `13.2` Micrometer/OTel, and is the bridge
  to `17.13` observability at scale.
- `14.6` browser identity depends on `09` Security; `14.9` frontend testing
  depends on `08.5` contract tests; `14.12` integration playbook ties to `13`.
- `16.1`/`16.7` cloud networking and database operations depend on `15.1–15.4`.
- `17` hyperscale assumes `16` platform and `12` distributed systems; `17.11`
  search/vector retrieval precedes `18.3` RAG links.
- `19` flagship cites `10` (modulith), `06`/`07` (locking), `11` (outbox), `13`
  (telemetry), `14` (React), `16` (operations), `17` (scale).
- `20` career closes the book and cites the flagship as portfolio evidence.

## 8. Migration mechanics (after approval only)

1. **Approve this map.** The owner answers the decisions in §9.
2. **Structural renumber commit.** Pure move, no content rewrite: rename volume
   folders, chapter files, frontmatter `id` (`NN.MM`), `part`, `related` links,
   `sources/excerpts/NN-*.md`, `meta/verifications/NN-*.md`, README tables,
   `meta/coverage-matrix.md`, `book/index.md`, and the orientation learning paths.
   Labs stay in `code/` unchanged. All 85 chapters stay `verified`; the two moved
   chapters (Gradle, refactoring) keep their verification records under the new
   prefix. `scripts/verify_kb.py` and `scripts/verify_sources.py` must stay green.
3. **Pilot rewrite.** `03-ioc-container-and-beans` (was `02-…`) becomes the style
   and depth pilot, as agreed under Q7.
4. **Backbone upgrade.** Rewrite existing chapters in the new volume order,
   applying the additions in the curriculum proposal and §3 of this document as
   each volume is rewritten; each rewrite is a draft until independently verified.
5. **New volumes in place.** Author the new chapters inside their new volumes
   (03 ch. 6–7, 04 ch. 7, 05 ch. 1–7, 06 ch. 4/5/9, 07 ch. 6, 08 ch. 6, 11 ch. 4,
   13 ch. 3, 14, 16, 17, 18 ch. 6, 19, 20 ch. 4), not as a separate block at the
   end.
6. **Re-verify and commit** per volume; update STATE, coverage matrix, session
   log, NEXT-SESSION.

Site URLs change after step 2 because folder names carry the volume number. This
is acceptable before publication. No external links are known to depend on them.

## 9. Decisions needed

1. Approve this new 21-volume, 153-chapter order (or name the volumes/chapters to
   move). The default track order is the table in §4.
2. Approve the new volume 05 **SQL and Relational Data Modeling** (7 new chapters)
   and the data reorder: SQL → PostgreSQL/Data Stores → JPA/Hibernate.
3. Approve the structural moves inside existing volumes: Gradle chapter from
   volume 12 into volume 02, and the `02.06`/`08.04` testing-slices merge into
   volume 08.
4. After approval, the first work item is the structural renumber commit (step 2),
   then the pilot rewrite (step 3), then volume-by-volume rewrites in the new order.
