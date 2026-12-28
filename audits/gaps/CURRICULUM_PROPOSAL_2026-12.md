# Curriculum Review and Expansion Proposal (2026-12-28)

**Scope:** measure the current 16 volumes / 85 chapters of the Java Backend Atlas
against the knowledge needed to work on production systems at hyperscale companies
(billion-user scale), and to build and present a full-stack flagship project with
Java 27 + Spring Boot 4.2.1 on the backend and React 19.3.1 on the frontend.

**Status:** approved under Q12–Q15 (2026-12-28), with one change: the volume and
chapter **order** is superseded by `audits/gaps/ROADMAP_REORGANIZATION_2026-12.md`
(reorder before any rewrite; revision 3: 24 volumes, 204 chapters, zero-to-master
outline with Computer and Web Foundations, Java Language/Concurrency split, Spring
Foundations/Web split, and SQL and Relational Data Modeling). Topic lists, lab keep
rules, and version pins in this document still apply. No chapter in this document is drafted
yet; every version and source below is a research pointer and must be verified again
when the chapter is authored (`meta/authoring-protocol.md`).

**Method:** full inventory of the 85 chapter titles, comparison with
`audits/gaps/GAP_ANALYSIS.md`, and web research against official documentation,
release notes, standards, and engineering publications of hyperscale companies.

## 1. Verdict on the current curriculum

### 1.1 What is already strong

- Java 27 core through virtual threads, structured concurrency, scoped values,
  collections/streams, JVM memory, GC, JFR and profiling (7 chapters + 7 labs).
- Spring Boot 4.2.1 / Framework 7.1.1 foundation: IoC, auto-configuration, MVC/REST,
  configuration, testing slices (6 chapters + 6 labs).
- Persistence and data stores: JPA/Hibernate 7, transactions/locking, PostgreSQL 19
  (essentials, indexing, MVCC), Redis 8.12, MongoDB 9 (11 chapters).
- Messaging: Kafka 4 (KRaft), Spring Kafka, Kafka Streams, outbox/saga/idempotency,
  RabbitMQ/SQS trade-offs (5 chapters).
- API design, security, testing, architecture, distributed systems, observability,
  build and delivery, Spring AI basics, engineering craft, career
  (the remaining 55 chapters, 13 labs).
- Provenance: every chapter has a research packet, inline citations, an independent
  verification record, and a runnable Gradle lab (26 labs, 638 tests).

This is a solid backbone for a professional Java backend engineer at a normal
product company.

### 1.2 What is missing for hyperscale production

Three kinds of gaps exist.

**A. Whole areas absent from the book**

1. **Modern frontend and full-stack delivery.** Zero coverage of React 19.3.1,
   TypeScript 7, Next.js 16.5, server components, browser authentication, frontend
   security headers, Core Web Vitals, browser caching/CDN, real-time UX, browser
   observability, and frontend deployment.
2. **Hyperscale backend engineering.** The current distributed-systems volume covers
   failure modes, consistency models, resilience, idempotency, and caching basics.
   It does not cover partitioning and hot keys, multi-region active-active systems,
   CQRS/event sourcing at scale, caching at hyperscale (leases, stampedes, multi-tier,
   CDN), overload engineering (load shedding, backpressure, distributed rate limiting),
   gateway/service-mesh/eBPF data planes, cluster scheduling and multi-tenant
   isolation, streaming at millions of messages per second, storage-engine internals,
   search and vector retrieval at scale, cell-based fault isolation, global traffic
   steering, workload identity, sampling/cardinality at scale, capacity planning
   (NALSD), or FinOps and unit economics.
3. **Production platform and operations.** Existing chapters cover Docker, Kubernetes
   basics, CI/CD, AWS overview, and SLOs. Missing: cloud networking (VPC, load
   balancers, DNS, TLS, WAF, PrivateLink), Linux networking/performance debugging,
   IaC (Terraform/OpenTofu/Pulumi/Crossplane), GitOps and progressive delivery
   (Helm 4, Kustomize, Argo CD, Argo Rollouts/Flagger), runtime secrets (Vault, ESO,
   SOPS), JVM runtime tuning inside containers and AOT cache, database operations
   (migrations, PgBouncer, PITR/restore drills, zero-downtime DDL), messaging
   operations, incident command/on-call, platform engineering (Backstage), compliance
   and data governance, and mobile/multi-client BFF.
4. **A flagship product artifact.** The 26 labs are per-chapter proofs. There is no
   single integrated, multi-tenant, real-time, observable product that demonstrates
   frontend + backend + data + events + infrastructure + SRE in one story for a CV
   and interviews.

**B. Depth upgrades inside existing chapters**

Many existing chapters are 1,400–4,500 words and cover the standard path well. They
need the book-standard upgrade already agreed (Q5/Q6): more depth, official-source
depth (≥10 official sources including reference docs, API/Javadoc, release
notes/JEP), scale implications, and best practices — without adding noise.

**C. Interview and portfolio calibration for top companies**

The career volume covers levels, a system-design process, portfolio writing, and
continuous learning. Top-company loops add: timed coding/concurrency drills,
machine-coding, hyperscale system-design estimation (NALSD), and behavioral rounds
mapped to published rubrics (Amazon Leadership Principles; Google attributes; Meta's
rubric). The flagship project should supply evidence for these rounds.

## 2. Proposed new volumes (16–19)

### Volume 16 — Modern Frontend for Backend Engineers (React 19.3.1, TypeScript 7, Next.js 16.5)

Goal: a backend engineer can design, build, secure, test, observe, and deploy a
production React frontend that talks to Java services.

| # | Chapter | Core content |
|---:|---|---|
| 1 | Frontend architecture and the rendering model | CSR vs SSR vs SSG vs RSC, client/server boundary, Next.js 16 baseline (Turbopack default, React Compiler support, Cache Components, PPR), when to use a Java BFF, monorepo layout (Gradle + pnpm workspaces) |
| 2 | React 19.3.1 essentials for backend engineers | Components, hooks, Suspense, `use`, Actions, `useOptimistic`, transitions, `<ViewTransition>`, Fragment refs, Trusted Types support, React Compiler rules and incremental adoption |
| 3 | TypeScript 7 for Java engineers | Strict types, generics, narrowing, discriminated unions, inference, TS 7 native compiler, sharing API types from OpenAPI/GraphQL, CI type checks |
| 4 | Server state and client state | TanStack Query 5 (cache keys, stale/gc time, invalidation, optimistic updates, Suspense), Zustand 5 for local UI state, Redux Toolkit 2.17 when a normalized store is justified |
| 5 | Design system, styling, and accessibility | Tailwind CSS 4.3, Radix/React Aria primitives, WCAG 2.2 AA, European Accessibility Act, keyboard/screen-reader checks, accessibility tests in CI |
| 6 | Browser identity and session security | BFF pattern with OAuth 2.0/OIDC + PKCE (RFC 10017), cookie flags (`Secure`, `HttpOnly`, `SameSite`, no `Domain`), refresh rotation in the BFF, WebAuthn/Passkeys (W3C Level 3), CSRF with SameSite + Fetch Metadata, strict CSP with nonces, XSS and Trusted Types |
| 7 | Real-time UX | SSE vs WebSocket, reconnection and `Last-Event-ID`, auth on long-lived connections, backpressure, scaling with Redis/Kafka, optimistic UI and conflict UX (two users, one seat) |
| 8 | Web performance and Core Web Vitals | LCP ≤ 2.5 s, INP ≤ 200 ms, CLS ≤ 0.1; server TTFB and Spring streaming; bundle budgets, images, fonts, hydration, React Compiler; performance budgets in CI |
| 9 | Frontend testing and quality | Vitest 5 for units/components, Playwright 1.66 for E2E and multi-client flows, accessibility checks, contract tests against OpenAPI/GraphQL schemas, visual regression |
| 10 | Frontend observability and error handling | OpenTelemetry browser instrumentation (experimental; logs + traces), RUM-to-backend trace correlation, error boundaries, source maps, user-facing SLOs |
| 11 | Edge, CDN, and frontend deployment | `Cache-Control` semantics (`s-maxage`, `private`, `stale-while-revalidate`, `stale-if-error`), `ETag`/`Vary`, immutable hashed assets, Vercel vs Cloudflare Workers, SSR runtime limits, preview environments |
| 12 | Full-stack integration playbook | BFF vs API gateway vs direct API, API versioning for web clients, webhooks, file upload (presigned URLs), GraphQL/REST client choices, end-to-end tracing across browser → BFF → service |

Research pointers to verify at authoring time: [React versions](https://react.dev/versions),
[React 19.3 release](https://react.dev/blog/2026/09/09/react-19-3), [React 19.3.1 security release](https://github.com/react/react/releases/tag/v19.3.1),
[React Compiler](https://react.dev/blog/2025/10/07/react-compiler-1), [Next.js 16](https://nextjs.org/blog/next-16),
[TypeScript 7.1](https://devblogs.microsoft.com/typescript/announcing-typescript-7-1), [Vite 8](https://vite.dev/blog/announcing-vite8.html),
[RFC 10017 browser-based OAuth](https://www.rfc-editor.org/rfc/rfc10017.html), [WCAG 2.2](https://www.w3.org/TR/WCAG22/),
[WebAuthn Level 3](https://www.w3.org/TR/2026/REC-webauthn-3-20260825), [Core Web Vitals](https://web.dev/articles/vitals),
[MDN Cache-Control](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Cache-Control), [SSE standard](https://html.spec.whatwg.org/multipage/server-sent-events.html).

### Volume 17 — Hyperscale Systems Engineering

Goal: the reader can design and reason about services that serve hundreds of
millions of users: partition data, survive regional failure, control overload, keep
cost per request visible, and defend every decision with numbers.

| # | Chapter | Core content |
|---:|---|---|
| 1 | Scale fundamentals: estimation, capacity, and load testing | Back-of-envelope estimation, NALSD, latency budgets, N+2 capacity, k6/Gatling SLO thresholds in CI, what a laptop test can and cannot prove |
| 2 | Partitioning, sharding, and hot keys | Shard-key selection, uniform vs skewed partitions, social-graph partitioning (TAO), DynamoDB access-pattern modeling, Cassandra wide partitions and tombstones, read replicas, fan-out |
| 3 | Multi-region architecture, consistency, and CRDTs | Active-passive vs active-active, replication lag and LWW conflict windows, CRDTs and vector clocks, DynamoDB global tables, Aurora Global Database, Spanner/TrueTime, CockroachDB survival goals, failover RTO/RPO |
| 4 | CQRS, event sourcing, and projection operations | Command/query split, append-only event log, snapshots, projection rebuild and replay, outbox + log-based CDC (Debezium), schema evolution and compatibility modes, idempotent consumers |
| 5 | Caching at hyperscale | Multi-tier caches, Redis Cluster, leases and recache policies, stampede protection and probabilistic early expiry, cache warming, negative caching, CDN and HTTP cache semantics (RFC 5861), invalidation at scale |
| 6 | Overload engineering: rate limits, load shedding, backpressure | Token bucket/leaky bucket/sliding window, sharded distributed counters, fairness and per-tenant quotas, client-side throttling and priority buckets, LIFO/CoDel queues, adaptive concurrency, graceful degradation, queue backlog control |
| 7 | API gateway, service mesh, eBPF, and global traffic steering | Gateway as policy plane (Kong, Envoy Gateway, Gateway API), auth offload, gateway retries/timeouts vs app resilience, Istio ambient, Linkerd, Cilium kube-proxy-free/eBPF, mTLS, anycast/BGP/DNS steering, edge compute economics |
| 8 | Compute at scale: scheduling, autoscaling, multi-tenancy, isolation | Borg and Kubernetes scheduling, HPA/custom metrics, Karpenter, large-cluster limits, isolation models (silo/pool/bridge), noisy-neighbour control, serverless isolation (Firecracker microVMs, Workers) |
| 9 | Streaming and async at millions of messages per second | Kafka at LinkedIn scale, partition and rebalance semantics, tiered storage, Pulsar overview, stateful Flink jobs and autoscalers, schema registry, Debezium CDC, exactly-once reality check, ordering keys |
| 10 | Storage engines and hyperscale datastores | LSM trees and compaction (leveled vs universal), write/read/space amplification, RocksDB, Bigtable/Spanner model, Cassandra/ScyllaDB at trillions of messages, time-series storage, object storage and tiered storage, KV abstraction layers |
| 11 | Search, vector retrieval, and AI data at scale | Elasticsearch/OpenSearch shard sizing, segment behavior, ANN (HNSW, DiskBBQ, quantization), filter-in-search vs post-filter, hybrid retrieval and reranking for RAG, feature/data freshness basics |
| 12 | Fault isolation, high availability, and disaster recovery | Cell-based architecture, shuffle sharding, bulkheads, control-plane/data-plane separation, chaos engineering discipline, game days, regional failover rehearsal, DR strategies from backup-restore to active-active |
| 13 | Observability at scale | Head vs tail sampling, adaptive sampling, trace-ID sampling, metric cardinality budgets and overflow, OTel Collector topology and backpressure, log retention tiers, observability cost |
| 14 | FinOps and unit economics | Unit metrics (cost per request/tenant/GB/token), showback vs chargeback, Kubernetes cost allocation (OpenCost), rightsizing JVM requests/limits, hidden cost lines (egress, CDN, logs), cost-aware architecture decisions |
| 15 | Hyperscale interview mastery | Timed coding and concurrency drills, machine-coding, NALSD system-design rounds, behavioral rounds mapped to Amazon Leadership Principles, Google attributes, and Meta's rubric; using the flagship project as evidence |

Research pointers to verify at authoring time: [TAO](https://engineering.fb.com/2013/06/25/core-infra/tao-the-power-of-the-graph),
[Scaling Memcache at Facebook](https://www.usenix.org/system/files/conference/nsdi13/nsdi13-final170_update.pdf),
[DynamoDB global tables](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/V2globaltables_HowItWorks.html),
[Spanner paper](https://www.usenix.org/system/files/conference/osdi12/osdi12-final-16.pdf),
[CockroachDB survival goals](https://docs.cockroachlabs.com/docs/stable/multiregion-survival-goals),
[Debezium outbox](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html),
[Cloudflare sometimes I cache](https://blog.cloudflare.com/sometimes-i-cache),
[GitHub rate limiter](https://github.blog/engineering/infrastructure/how-we-scaled-github-api-sharded-replicated-rate-limiter-redis),
[Uber rate limiting](https://www.uber.com/us/en/blog/ubers-rate-limiting-system),
[SRE handling overload](https://sre.google/sre-book/handling-overload),
[Kubernetes autoscaling](https://kubernetes.io/docs/concepts/workloads/autoscaling/horizontal-pod-autoscale),
[AWS fairness in multi-tenant systems](https://aws.amazon.com/builders-library/fairness-in-multi-tenant-systems),
[LinkedIn Kafka at scale](https://engineering.linkedin.com/kafka/running-kafka-scale),
[Kafka tiered storage](https://kafka.apache.org/44/operations/tiered-storage),
[RocksDB tuning guide](https://github.com/facebook/rocksdb/wiki/RocksDB-Tuning-Guide),
[Discord Cassandra/ScyllaDB](https://discord.com/blog/how-discord-stores-trillions-of-messages),
[Elasticsearch shard sizing](https://www.elastic.co/docs/deploy-manage/production-guidance/optimize-performance/size-shards),
[OpenSearch vector search](https://docs.opensearch.org/latest/vector-search/optimizing-storage/disk-based-vector-search),
[AWS cell-based architecture](https://docs.aws.amazon.com/wellarchitected/latest/reducing-scope-of-impact-with-cell-based-architecture/what-is-a-cell-based-architecture.html),
[AWS shuffle sharding](https://aws.amazon.com/builders-library/workload-isolation-using-shuffle-sharding),
[Principles of Chaos](https://principlesofchaos.org/),
[OpenTelemetry sampling](https://opentelemetry.io/docs/concepts/sampling),
[SRE workbook NALSD](https://sre.google/workbook/non-abstract-design),
[FinOps unit economics](https://www.finops.org/framework/capabilities/unit-economics),
[Meta interview prep](https://www.metacareers.com/blog/preparing-for-your-software-engineering-interview-at-meta),
[Amazon SDE interview prep](https://amazon.jobs/content/en/how-we-hire/sde-iii-interview-prep).

### Volume 18 — Platform, Cloud, and Operations

Goal: the reader can run a full-stack service in production: network, compute,
secrets, databases, messaging, observability, incident response, compliance, and
platform self-service.

| # | Chapter | Core content |
|---:|---|---|
| 1 | Cloud networking for backend engineers | VPC/subnets/routes, private egress (NAT vs endpoints), ALB/NLB, DNS/TTL/health checks, TLS rotation, CDN/WAF, PrivateLink, keepalive/timeouts vs Spring server settings, where mesh mTLS ends and LB TLS begins |
| 2 | Linux performance and networking diagnostics | cgroup v2 CPU throttling and memory, file-descriptor limits, `ss`/`conntrack`/ephemeral ports/TIME_WAIT, DNS `ndots` in pods, MTU/PMTUD, tcpdump/mtr/bpftrace, async-profiler and JFR in production |
| 3 | Infrastructure as code and environment management | Terraform 1.17 vs OpenTofu 1.13, Pulumi, Crossplane, remote state and locking, plan review in PRs, drift, promotion of one artifact across environments, ephemeral preview environments, policy as code |
| 4 | GitOps and progressive delivery | Helm 4 and Kustomize, Argo CD 3.7, Argo Rollouts/Flagger canary and blue-green with SLO analysis, sync waves, multi-cluster, secrets in GitOps, rollback determinism, drift |
| 5 | Secrets and workload identity | Vault 2.2, External Secrets Operator 3.0, SOPS, static vs dynamic database credentials, rotation without restart, SPIFFE/SPIRE, short-lived SVIDs, JWKS caching, cloud OIDC federation (no long-lived keys) |
| 6 | JVM runtime in containers and AOT | `UseContainerSupport` defaults, `MaxRAMPercentage` vs `-Xmx` and off-heap room, CPU requests/limits and CFS throttling, `ActiveProcessorCount`, startup and warmup, AOT cache (JEP 483/515/544), GraalVM native images vs JVM trade-offs |
| 7 | Database operations at production scale | Flyway/Liquibase, migration-in-CI vs at-boot, expand/contract zero-downtime DDL (`CONCURRENTLY`, lock timeouts, backfills), PgBouncer transaction pooling, pool sizing, backups/PITR and restore drills, replica routing and failover |
| 8 | Messaging and stream operations | KRaft operations, `acks=all` and `min.insync.replicas`, lag SLOs, DLQ and replay, schema registry policy, rebalancing, tiered storage, broker upgrades, consumer capacity planning |
| 9 | Observability platform and incident response | OTel Collector agent/gateway topology, Prometheus/Grafana/Loki/Tempo, retention and cost, alert routing, on-call hygiene, incident command, blameless postmortems, error-budget policy, runbooks, game days |
| 10 | Platform engineering and the internal developer platform | Backstage 1.58 software catalog, golden-path service templates, self-service vs tickets, portal vs control plane, DORA metrics, platform as a product, measuring adoption |
| 11 | Compliance, privacy, and data governance | GDPR data subject rights, PII classification and retention, audit logging, PCI DSS scope reduction, SOC 2 evidence, encryption/key management, DPIA basics, third-party and sub-processor review, security review checklists |
| 12 | Mobile and multi-client backends | BFF per client, push notification fan-out, offline sync and idempotency, API deprecation for clients that cannot upgrade, device attestation and passkeys, crash-free sessions and mobile SLOs |

Research pointers to verify at authoring time: [Kubernetes releases](https://kubernetes.io/releases),
[Gateway API](https://github.com/kubernetes-sigs/gateway-api/releases), [Istio 1.32](https://istio.io/latest/news/releases/1.32.x/announcing-1.32),
[Helm security release](https://helm.sh/blog/security-release-v4.3.3-v3.22.2), [Argo Rollouts analysis](https://argo-rollouts.readthedocs.io/en/stable/features/analysis),
[OpenTofu releases](https://github.com/opentofu/opentofu/releases), [OpenCost spec](https://opencost.io/docs/specification),
[Vault release notes](https://developer.hashicorp.com/vault/docs/updates/release-notes), [SPIFFE/SPIRE](https://spiffe.io/docs/latest/spiffe-about/overview),
[JEP 483](https://openjdk.org/jeps/483), [JEP 515](https://openjdk.org/jeps/515), [JEP 544](https://openjdk.org/jeps/544),
[PostgreSQL versioning](https://www.postgresql.org/support/versioning), [PgBouncer changelog](https://www.pgbouncer.org/changelog.html),
[Kafka 4.4 upgrade](https://kafka.apache.org/44/getting-started/upgrade), [SRE being on-call](https://sre.google/sre-book/being-on-call),
[SRE error-budget policy](https://sre.google/workbook/error-budget-policy), [Backstage releases](https://github.com/backstage/backstage/releases/tag/v1.58.0).

### Volume 19 — Flagship Project: HoldFast (proposal)

**Pitch:** a multi-tenant ticketing platform where promoters sell finite seat
inventory to thousands of simultaneous buyers; it guarantees exactly one successful
hold per seat, settles every sale through an append-only double-entry ledger, and
streams live availability to a React 19.3.1 seat map. It starts as a Spring Modulith
and is distributed only where measurements demand it.

Why this domain: it forces contention (one hot seat row), correctness (money and
idempotency), multi-tenancy (fairness and isolation), and real-time fan-out
(WebSocket/SSE to the browser) in a single coherent story.

| # | Milestone chapter | Exit criteria | Evidence artifact |
|---:|---|---|---|
| 1 | Project charter and architecture vision | Domain, constraints, SLOs, staged roadmap, risks | Vision doc, ADR-0001 "modular monolith first", SLO draft |
| 2 | M0 — Modular monolith skeleton | 7 modules (`tenancy`, `catalog`, `inventory`, `orders`, `payments`, `ledger`, `notifications`), Modulith `verify()` green, generated C4/module canvas | Architecture diagrams in repo, CI check |
| 3 | M1 — Contention core | Seat hold under concurrent load: exactly one success, rest 409; Postgres locking/conditional update; Testcontainers integration tests | Load-test report, contention design note |
| 4 | M2 — Money correctness | Idempotency keys, outbox, double-entry ledger, invariant tests (Σdebits = Σcredits, no negative balance, replay converges) | ADR-0002, reconciliation tests |
| 5 | M3 — Observability and SLOs | OTLP → Collector → Prometheus/Grafana/Tempo; RED dashboards; k6 thresholds as a CI gate | `SLO.md`, error-budget policy, CI threshold run |
| 6 | M4 — React 19.3.1 seat map | Live availability via WebSocket/SSE, optimistic hold flow, View Transitions, React Compiler, Playwright two-browser conflict test, CWV budget | Deployed URL, demo video, Playwright test |
| 7 | M5 — Extract `inventory` service | Versioned HTTP Service Client, Resilience4j, measured before/after p99 and ops cost | ADR-0003 with numbers |
| 8 | M6 — Event backbone | Domain events to Kafka, idempotent consumers, replay rebuilds projections, lag dashboard, schema evolution policy | Replay transcript, lag dashboard, ADR |
| 9 | M7 — Caching and fairness | Event-driven seat-map cache, cache-stampede test, per-tenant quotas, noisy-neighbour experiment | ADR-0004, fairness chart |
| 10 | M8 — Chaos, region simulation, operations | Five chaos experiments (instance kill, DB latency, poison message, network partition, breaker open), simulated region failover, runbooks, postmortems | Chaos reports, postmortems, "what breaks at 100×" |
| 11 | Portfolio and interview packaging | README (first two minutes), case study, impact stories, 10-minute demo, interview question map | Public sanitized portfolio bundle |

Research pointers: [Spring Modulith fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html),
[Modulith events](https://docs.spring.io/spring-modulith/reference/events.html),
[Spring Boot 4.2 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes),
[AWS SaaS isolation models](https://docs.aws.amazon.com/wellarchitected/latest/saas-lens/silo-pool-and-bridge-models.html),
[k6 thresholds](https://grafana.com/docs/k6/latest/using-k6/thresholds),
[OTel demo architecture](https://opentelemetry.io/docs/demo/architecture),
[Chaos Monkey for Spring Boot](https://github.com/codecentric/chaos-monkey-spring-boot),
[MonolithFirst](https://martinfowler.com/bliki/MonolithFirst.html).

## 3. Gaps to fill in existing volumes

These are additions to existing chapters (or one or two new chapters per volume), not
replacements. They follow the Q6 rule: keep what is good, add best practices with
official sources, no padding.

| Volume | Additions |
|---|---|
| 00 Orientation | Full-stack and hyperscale learning paths; flagship-project track; map of volumes to roles (backend, platform, full-stack) |
| 01 Java 27 | Concurrency drills for interviews; virtual-thread pinning behavior and current limits; JSON/Jackson 3; HTTP client and WebSocket/SSE from Java; memory and CPU tuning for high-throughput services (link to Volume 18 ch. 6) |
| 02 Spring Boot | WebFlux/Reactor vs virtual threads decision; `RestClient`/HTTP Service Clients; WebSocket/SSE endpoints; Jackson 3; API versioning (Boot 4.0) and JSpecify null-safety; Spring Batch for large data jobs; multi-tenancy/RLS with JPA |
| 03 Persistence | Multi-tenancy (discriminator/schema-per-tenant + PostgreSQL RLS); connection pooling and transaction boundaries at scale; read/write splitting; bulk loading and batch performance; zero-downtime schema changes (link to Volume 18 ch. 7) |
| 04 Data stores | PostgreSQL partitioning and logical replication; pgvector and hybrid search; Redis Cluster and Redis Streams; Cassandra/DynamoDB/ClickHouse/time-series overview and selection guide (links to Volume 17 ch. 2, 10, 11) |
| 05 Messaging | Schema registry and Avro/Protobuf; CDC with Debezium; tiered storage and Kafka operations; Pulsar and Flink overview (deep dive in Volume 17 ch. 9) |
| 06 API design | Webhooks (signing, retries, idempotency); async APIs (202 + SSE); GraphQL federation; gRPC ecosystem (health, reflection, load balancing); API gateway contract/rate-limit headers; OpenAPI-generated clients |
| 07 Security | Workload identity (SPIFFE/SPIRE), mTLS, JWKS caching; OAuth2 token exchange/refresh rotation/DPoP; Passkeys/WebAuthn; multi-tenant authorization; compliance map (GDPR/PCI/SOC 2 → Volume 18 ch. 11) |
| 08 Testing | Performance and load testing gates (k6/Gatling); chaos tests; property-based and mutation testing; test-data anonymization; frontend E2E/contract testing (Volume 16 ch. 9) |
| 09 Architecture | Cell-based and multi-tenant architecture; hyperscale architecture drivers; gateway/mesh ownership; architecture fitness functions; cost as an architecture concern |
| 10 Distributed systems | CRDTs and conflict resolution in production; global consistency and multi-region patterns (Volume 17 ch. 3); saga/outbox/CDC production checklist; distributed caching at scale (Volume 17 ch. 5); bulkheads and shuffle sharding |
| 11 Observability & JVM | Sampling and cardinality limits; OTel Collector topology; continuous profiling (JFR streaming, async-profiler) in production; log cost control; incident response process (Volume 18 ch. 9) |
| 12 Build & Delivery | Container JVM runtime tuning; GitOps/progressive delivery; IaC; cloud networking; secrets delivery; platform templates (deep dives in Volume 18; Volume 12 keeps build, supply chain, core delivery) |
| 13 Spring AI | LLM gateway and multi-provider routing; streaming responses; token/cost budgets and rate limits; prompt-injection defenses at application layer; agentic workflows and evaluation at scale; RAG at scale (hybrid search + reranking) |
| 14 Engineering craft | Design docs/RFC process at scale; on-call readiness and postmortems; managing technical debt; review load and ownership (CODEOWNERS) |
| 15 Career | Top-company interview loops (coding, concurrency, machine-coding, NALSD system design, behavioral with published rubrics); CV and portfolio framing of the flagship project; leveling and scope stories |

## 4. Revised curriculum map (proposed)

| Volume | Title | Chapters now | Chapters proposed | Notes |
|---|---|---:|---:|---|
| 00 | Orientation | 4 | 4 | upgrade + new learning paths |
| 01 | Java 27 | 7 | 7 | upgrade |
| 02 | Spring Boot 4.2.1 | 6 | 8 | + reactive vs virtual threads, + HTTP clients/SSE/WebSocket |
| 03 | Persistence | 5 | 6 | + multi-tenancy and pooling at scale |
| 04 | Data stores | 6 | 7 | + partitioning/replication and datastore selection at scale |
| 05 | Messaging & EDA | 5 | 6 | + CDC, schema registry, stream processing |
| 06 | API design | 6 | 7 | + webhooks, async APIs, gateway contract |
| 07 | Security | 6 | 6 | upgrade |
| 08 | Testing | 5 | 6 | + load/chaos/property testing |
| 09 | Architecture | 5 | 5 | upgrade |
| 10 | Distributed systems | 5 | 5 | upgrade |
| 11 | Observability & JVM | 5 | 6 | + sampling/cardinality/continuous profiling |
| 12 | Build & Delivery | 6 | 6 | upgrade |
| 13 | Spring AI | 5 | 6 | + production AI: guardrails, cost, agents |
| 14 | Engineering craft | 5 | 5 | upgrade |
| 15 | Career | 4 | 5 | + top-company interview loops |
| 16 | Modern Frontend (React 19.3.1) | — | 12 | new |
| 17 | Hyperscale Systems Engineering | — | 15 | new |
| 18 | Platform, Cloud, and Operations | — | 12 | new |
| 19 | Flagship Project: HoldFast | — | 11 | new |
| **Total** | | **85** | **144** | +59 chapters; order and final count in `ROADMAP_REORGANIZATION_2026-12.md` |

Version pins to add to `sources/registry/versions.yaml` after verification:
React 19.3.1, TypeScript 7.1.x, Next.js 16.5.x, Vite 8.4.x, Node.js 26.x,
TanStack Query 5.x, Zustand 5.x, Redux Toolkit 2.17.x, Tailwind CSS 4.3.x,
Vitest 5.1.x, Playwright 1.66.x, Kong Gateway 3.17.x, Envoy Gateway 1.10.x,
Istio 1.32.x, Linkerd 2.20, Gateway API 1.7.x, Helm 4.3.x, Kustomize 5.8.x,
Argo CD 3.7.x, Argo Rollouts 1.11.x, Terraform 1.17.x, OpenTofu 1.13.x,
Pulumi 3.283.x, Crossplane 2.5.x, Vault 2.2.x, External Secrets Operator 3.0.x,
SOPS 3.13.x, Flyway 13.15.x, Liquibase 5.0.x, PgBouncer 1.26.x, k6, Gatling,
Prometheus 3.16.x, Grafana 13.x, OpenTelemetry Collector 0.167.x, Backstage 1.58.x.
(All are research pointers checked in Dec 2026; re-verify from official release pages
before recording.)

## 5. Suggested order of work

1. **Now:** finish the rename, the official-docs pipeline, the updated style guide
   and authoring protocol, and the pilot rewrite of `02.ioc-container-and-beans`
   (≥10 official sources, book voice, diagrams where useful). Measure the new word
   count and source depth.
2. **Backbone upgrade:** rewrite existing 85 chapters volume by volume (00 → 15) to
   the book standard, applying the additions in §3 as each volume is rewritten.
   Every chapter is re-verified and its lab stays green.
3. **New volumes:** Volume 16 (frontend), then Volume 18 (platform/ops), then
   Volume 17 (hyperscale), then Volume 19 (flagship) — or build Volume 19 in parallel
   once the pilot chapter and the frontend basics exist, because the flagship supplies
   the integrated example the new volumes refer to.
4. **Career integration:** fold top-company interview preparation and flagship
   portfolio packaging into Volume 15 after the flagship milestones are usable.

This is a multi-session program of work: 61 new chapters and 85 upgraded chapters,
all to the ≥10,000-word book standard (frontend/hyperscale technical chapters) or
≥6,000-word conceptual standard, each with official research packets, labs where
code applies, and independent verification.

## 6. Decisions (resolved 2026-12-28)

Q12–Q15 all answered "ok". Approved: volumes 16–19 with their topic lists, the
flagship domain HoldFast, and the stack scope React 19.3.1 + TypeScript 7 +
Next.js 16.5 (Vite SPA as alternative; mobile stays one chapter).
Version pins are confirmed when each volume starts and only after verifying the
official release pages.

The owner also required a full roadmap reorder **before** any rewrite. The approved
order, chapter placement, tracks, and migration steps are in
`audits/gaps/ROADMAP_REORGANIZATION_2026-12.md`. Section §2 (topic lists), §3
(additions), and §4 (version pins) stay valid; §2 volume numbers, §4 volume
numbers, and §5 work order are read through the roadmap document.
