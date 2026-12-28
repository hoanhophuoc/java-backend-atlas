# Roadmap Reorganization Proposal (2026-12-28)

**Scope:** reorder the whole Java Backend Atlas — existing 16 volumes plus the new
volumes approved under Q12–Q15 — into one learning sequence that moves from
foundations to advanced practice, then the flagship project, then career.

**Status:** proposal for owner approval. This document changes the order only.
No chapter is renamed, moved, or rewritten until the owner approves this order.

**Supersedes:** the append-only order in
`audits/gaps/CURRICULUM_PROPOSAL_2026-12.md` §2, §4, and §5. Topic lists, lab keep
rules, and the version pins stay from that proposal.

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

So yes: the roadmap must be reordered first, in one pass, before any rewrite.

## 2. Ordering principles

1. **Language before framework, framework before architecture.** Concurrency and
   JVM behaviour explain Spring abstractions; Spring abstractions explain module
   boundaries.
2. **Toolchain at the start.** A reader must be able to build, test, review, and
   document code from the first lab onward. Git, Gradle, and quality gates belong
   near the beginning, not in volume 14.
3. **Correctness before distribution.** Transactions, locking, idempotency, and
   contracts come before messaging and distributed systems.
4. **Measure before scale.** Observability comes before hyperscale; the reader
   must see latency, load, and failure before reasoning about billion users.
5. **Ship before platform depth.** Containers, Kubernetes basics, and CI/CD come
   before cloud networking, IaC, GitOps, and incident command.
6. **Full-stack after a secure, tested API.** The frontend volume assumes REST,
   validation, error format, security, testing, and basic observability.
7. **Capstone after all building blocks.** The flagship project quotes every
   volume, so it comes after scale and platform. Career and interviews close the
   book because they use the flagship as evidence.
8. **No topic is left orphaned.** Any chapter whose volume is dissolved (the
   Gradle chapter, the duplicate test-slices chapter) gets an explicit new home.

## 3. New volume map (20 volumes, 144 chapters)

| New # | Volume | Chapters | Built from | Main change |
|---:|---|---:|---|---|
| 00 | Orientation | 4 | 00 | unchanged order; new full-stack and hyperscale paths |
| 01 | Java 27 | 7 | 01 | reorder: collections before concurrency |
| 02 | Engineering Craft and Toolchain | 6 | 14 + 12.01 | moved early; Gradle chapter joins here |
| 03 | Spring Boot 4.2.1 | 7 | 02 | new HTTP client/SSE/WebSocket and reactive-vs-virtual-threads chapters; test-slices chapter merges into 07 |
| 04 | API Design | 7 | 06 | new webhooks, async APIs, gateway contract chapter |
| 05 | Persistence | 6 | 03 | new multi-tenancy and pooling-at-scale chapter |
| 06 | Data Stores | 7 | 04 | new partitioning, replication, and selection-at-scale chapter |
| 07 | Testing | 6 | 08 (+ 02.06) | new load, chaos, property-based testing chapter; Boot slices merged in |
| 08 | Security | 6 | 07 | upgrade only |
| 09 | Architecture | 5 | 09 | upgrade only |
| 10 | Messaging and Event-Driven Architecture | 6 | 05 | new CDC, schema evolution, stream-operations chapter |
| 11 | Distributed Systems | 5 | 10 | upgrade only |
| 12 | Observability and JVM | 6 | 11 | new sampling, cardinality, continuous profiling chapter |
| 13 | Modern Frontend for Backend Engineers | 12 | new (16) | new; TypeScript before React |
| 14 | Delivery and Cloud | 5 | 12 − 12.01 | Docker, Kubernetes, CI/CD, AWS, GraalVM |
| 15 | Platform, Cloud, and Operations | 12 | new (18) | new |
| 16 | Hyperscale Systems Engineering | 15 | new (17) | new |
| 17 | Spring AI | 6 | 13 | new production AI chapter |
| 18 | Flagship Project: HoldFast | 11 | new (19) | new; capstone |
| 19 | Career | 5 | 15 | new top-company interview loop chapter; last volume |
| **Total** | | **144** | 85 existing + 10 upgrades + 49 new | |

Count note: the earlier proposal listed 146. It added one chapter twice and kept a
duplicate testing-slices chapter. The corrected total is **144** (existing
`02.06 Spring Boot Testing Slices` merges into `07 Testing`), and the earlier
proposal's count is corrected to match.

Deleted/merged items: none of the 85 existing chapters is dropped;
`02.spring-boot-testing-overview` is merged into the deeper Testing chapter
instead of existing twice.

## 4. Chapter order in every new volume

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

### 05 Persistence (6)

1. JPA and Hibernate 7 Fundamentals (was 03.01)
2. Spring Data JPA Repositories (was 03.02)
3. Transactions, Isolation Levels, and Locking (was 03.03)
4. Entity Mapping and Performance: N+1, Fetching, Batching (was 03.04)
5. Hibernate 7 Query and Schema Validation (was 03.05)
6. Multi-Tenancy, Row-Level Security, and Pooling at Scale [new]

### 06 Data Stores (7)

1. PostgreSQL 19 Essentials (was 04.01)
2. Indexing and EXPLAIN Analysis (was 04.02)
3. Transactions, MVCC, and Vacuum (was 04.03)
4. Redis 8 Caching Patterns (was 04.04)
5. MongoDB 9 Essentials and the Java Driver (was 04.05)
6. SQL vs NoSQL Decision Guide (was 04.06)
7. Partitioning, Replication, and Datastore Selection at Scale [new]

### 07 Testing (6)

1. Testing Strategy (was 08.01)
2. JUnit 6 and AssertJ (was 08.02)
3. Spring Boot Test Slices (was 02.06 + 08.04, merged)
4. Testcontainers Integration (was 08.03)
5. Contract and End-to-End Testing (was 08.05)
6. Load, Chaos, and Property-Based Testing [new]

### 08 Security (6)

1. Spring Security 7 Architecture (was 07.01)
2. Authentication, Sessions, JWT, OIDC (was 07.02)
3. Authorization Modeling (was 07.03)
4. OWASP Backend Checklist (was 07.04)
5. Cryptography and Secrets (was 07.05)
6. Threat Modeling (was 07.06)

### 09 Architecture (5)

1. Modular Monolith and Spring Modulith (was 09.01)
2. DDD Strategic and Tactical (was 09.02)
3. Hexagonal and Clean Architecture (was 09.03)
4. Architecture Trade-offs and ADRs (was 09.04)
5. Microservices Boundaries (was 09.05)

### 10 Messaging and Event-Driven Architecture (6)

1. Kafka 4 Fundamentals (was 05.01)
2. Spring Kafka (was 05.02)
3. Kafka Streams (was 05.03)
4. CDC, Schema Registry, and Stream Operations [new]
5. Event-Driven Patterns: Outbox, Saga, Transactions (was 05.04)
6. Messaging Alternatives: RabbitMQ, SQS, Pulsar (was 05.05)

### 11 Distributed Systems (5)

1. Failure Modes and Partial Failure (was 10.01)
2. Consistency Models and Consensus (was 10.02)
3. Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads (was 10.03)
4. Idempotency and Delivery Guarantees (was 10.04)
5. Distributed Caching and Invalidation (was 10.05)

### 12 Observability and JVM (6)

1. Observability Pillars (was 11.01)
2. Micrometer and OpenTelemetry (was 11.02)
3. Sampling, Cardinality, and Continuous Profiling at Scale [new]
4. JVM GC Tuning (was 11.03)
5. Profiling and Troubleshooting (was 11.04)
6. SLOs, Alerting, and Runbooks (was 11.05)

### 13 Modern Frontend for Backend Engineers (12, all new)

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

### 14 Delivery and Cloud (5)

1. Containerizing Java Applications (was 12.02)
2. Kubernetes for Backend Engineers (was 12.03)
3. CI/CD and Software Supply Chain Security (was 12.04)
4. Cloud Strategy and AWS for Java Backends (was 12.05)
5. GraalVM Native Images with Spring Boot (was 12.06)

### 15 Platform, Cloud, and Operations (12, all new)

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

### 16 Hyperscale Systems Engineering (15, all new)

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

### 17 Spring AI (6)

1. Spring AI 2.1 Fundamentals (was 13.01)
2. Chat Clients and Model Configuration (was 13.02)
3. RAG and Vector Stores (was 13.03)
4. Tool Calling and MCP (was 13.04)
5. AI Observability and Evaluation (was 13.05)
6. Production AI: Guardrails, Token Budgets, and Agents [new]

### 18 Flagship Project: HoldFast (11, all new)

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

### 19 Career (5)

1. Junior to Staff: Expectations at Each Level (was 15.01)
2. System Design Interviews (was 15.02)
3. Portfolio and Communication (was 15.03)
4. Top-Company Interview Loops: Coding, Concurrency, Machine-Coding, Behavioral [new]
5. Continuous Learning (was 15.04)

## 5. Learning tracks on the new map

The volume order is the default path. Tracks give shorter routes for specific goals.

| Track | Volume sequence | Goal |
|---|---|---|
| Backend core | 00 → 01 → 02 → 03 → 04 → 05 → 06 → 07 → 08 | One secured, tested Spring service with SQL and caching |
| Backend professional | Backend core → 09 → 10 → 11 → 12 → 14 | A service with modules, events, failure handling, telemetry, and delivery |
| Full-stack | Backend core → 12 → 13 → 18 | React 19.3.1 frontend over the Java API, then HoldFast |
| Scale and platform | Backend professional → 15 → 16 → 17 | Platform operations, hyperscale design, production AI |
| Interview sprint | Backend professional → 09 → 16 (ch. 1, 6, 12, 15) → 19 | System-design and behavioral preparation with the flagship as evidence |

Prerequisite shortcuts are explicit: a reader who takes the full-stack track
after 08 already knows REST, validation, ProblemDetail, security, and testing, so
volume 13 assumes no Java topics beyond volume 08.

## 6. Hard dependency checks

- `02.01` Gradle is a prerequisite for every lab from volume 03 on. It is now in
  volume 02.
- `03.06` HTTP clients and `03.07` WebFlux/virtual threads must come after
  `01.03 Virtual Threads` and `03.05 MVC`; both are in place.
- `04.07` webhooks/async APIs depends on `03.06` (SSE/WebSocket) and on `07.05`
  contract testing; it sits at the end of volume 04 and links forward, as the
  current chapters already link forward.
- `05.06` multi-tenancy depends on `05.03` transactions/RLS concepts and on
  `08.03` authorization modeling; the chapter covers enforcement at the database
  layer and links forward to security.
- `07.06` load/chaos testing depends on `07.04` Testcontainers and forward-links to
  `15.04` progressive delivery and `18` chaos milestone.
- `10.04` CDC/schema registry depends on `05` Kafka basics and forward-links to
  `16.09` streaming at scale.
- `12.03` sampling/cardinality depends on `12.02` Micrometer/OTel, and is the
  bridge to `16.13` observability at scale.
- `13.06` browser identity depends on `08` Security; `13.09` frontend testing
  depends on `07.05` contract tests; `13.12` integration playbook ties to `12`.
- `15.01`/`15.07` cloud networking and database operations depend on `14.01–14.04`.
- `16` hyperscale assumes `15` platform and `11` distributed systems; `16.11`
  search/vector retrieval precedes `17.03` RAG links.
- `18` flagship cites `09` (modulith), `05` (locking), `10` (outbox), `12`
  (telemetry), `13` (React), `15` (operations), `16` (scale).
- `19` career closes the book and cites the flagship as portfolio evidence.

## 7. Migration mechanics (after approval only)

1. **Approve this map.** The owner answers the two questions in §8.
2. **Structural renumber commit.** Pure move, no content rewrite: rename volume
   folders, chapter files, frontmatter `id` (`NN.MM`), `part`, `related` links,
   `sources/excerpts/NN-*.md`, `meta/verifications/NN-*.md`, README tables,
   `meta/coverage-matrix.md`, `book/index.md`, and the orientation learning paths.
   Labs stay in `code/` unchanged. All 85 chapters stay `verified`; the two moved
   chapters (Gradle, refactoring) keep their verification records under the new
   prefix. `scripts/verify_kb.py` and `scripts/verify_sources.py` must stay green.
3. **Pilot rewrite.** `02-ioc-container-and-beans` (now in volume 03) becomes the
   style and depth pilot, as agreed under Q7.
4. **Backbone upgrade.** Rewrite existing chapters in the new volume order
   (02 → 19), applying the §3 additions of the curriculum proposal as each
   volume is rewritten; each rewrite is a draft until independently verified.
5. **New volumes in place.** Author the new chapters inside their new volumes
   (03 ch. 6–7, 04 ch. 7, 05 ch. 6, 06 ch. 7, 07 ch. 6, 10 ch. 4, 12 ch. 3,
   13, 15, 16, 17 ch. 6, 18, 19 ch. 4), not as a separate block at the end.
6. **Re-verify and commit** per volume; update STATE, coverage matrix, session
   log, NEXT-SESSION.

Site URLs change after step 2 because folder names carry the volume number. This
is acceptable before publication. No external links are known to depend on them.

## 8. Decisions needed

1. Approve this new 20-volume, 144-chapter order (or name the volumes/chapters to
   move). The default track order is the table in §3.
2. Approve the two structural moves inside existing volumes: Gradle chapter from
   volume 12 into volume 02, and the `02.06`/`08.04` testing-slices merge into
   volume 07. If not approved, say which alternative you prefer.
3. After approval, the first work item is the structural renumber commit (step 2),
   then the pilot rewrite (step 3), then volume-by-volume rewrites in the new order.
