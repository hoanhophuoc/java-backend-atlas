---
id: 04.sql-vs-nosql-decision-guide
title: SQL vs NoSQL Decision Guide
part: 04-data-stores
chapter: 6
level: senior
status: outline
verified_at: null
versions:
  postgresql: '19.0'
  redis: 8.12.2
  mongodb: 9.0.9
sources: []
prerequisites: []
related: []
tags:
- databases
- architecture
---

# SQL vs NoSQL Decision Guide

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** choosing a data store is an architectural commitment; teams over-select NoSQL for flexibility or SQL for familiarity without checking access patterns and operational cost.
- **Mental model:** data store choice follows data shape, query patterns, consistency/transaction needs, scale, and team operations; polyglot persistence adds cost and failure modes.
- **Learning outcomes:** run a decision matrix; compare relational/document/key-value/search/analytics stores; plan migrations; avoid anti-patterns.
- **Prerequisites / artifact:** chapters 01–05 overview, CAP/consistency basics; produce a documented data-store decision record for a case study.

## 2. How it works (deep dive)

- Requirements taxonomy: entities/relationships, read/write patterns, query flexibility, volume/velocity, latency, consistency/isolation, transactions, retention, analytics, geo/search, compliance.
- Store families: relational (PostgreSQL), document (MongoDB), key-value/cache (Redis), search (Elasticsearch/OpenSearch), columnar/analytics, graph; strengths/weaknesses per family.
- Schema/modeling trade-offs: normalization vs denormalization, aggregates, document boundaries, join cost, migrations/schema evolution.
- Consistency/transactions: ACID vs BASE/eventual, single-object vs multi-object atomicity, read-your-writes, distributed transactions/sagas.
- Scaling and operations: vertical vs horizontal, replication/sharding, operational skills, backup/restore, monitoring, cost model.
- Polyglot persistence: dual writes/outbox/CDC, synchronization, consistency, operational ownership; when one store is enough.
- Migration patterns: strangler, dual-write + reconciliation, CDC, backfill/validation, cutover/rollback.
- Worked case studies: transactional commerce, content/catalog, session/cache, search, event/audit logs.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / postgresql=19.0 / redis=8.12.2 / mongodb=9.0.9)

- **Version-pinned setup:** Spring Boot 4.2.1 data access; PostgreSQL 19, Redis 8.12.2, MongoDB 9 via Testcontainers for labs; Java 25 toolchain.
- **Guided labs:** build the same catalog/order slice on PostgreSQL and MongoDB; measure query/transaction behavior; write an ADR-style decision record with evidence.
- **Best practices:** choose the simplest store that meets requirements; prove with query plans/benchmarks; keep source-of-truth clear; document migration and ownership.
- **Artifact (planned):** decision matrix, ADR template, and migration checklist — not written.

## 4. What changed, deprecated, or removed

- Update comparisons when pinned versions add capabilities (JSONB/SQL features, MongoDB transactions/search, Redis modules).
- Note features removed/deprecated or changed licensing/operations in the pinned versions.
- Keep decision criteria stable; refresh concrete feature claims from official docs.

## 5. Alternatives and trade-offs

- **One relational database vs polyglot:** one store simplifies operations/transactions; polyglot fits diverse workloads but adds sync/ops complexity.
- **Document store vs relational JSONB:** JSONB gives flexible fields inside relational guarantees; document stores scale document access patterns.
- **Cache/Redis vs DB read replicas:** cache cuts latency but risks staleness; replicas preserve query semantics with lag.
- **Search engine vs SQL search:** search engine gives relevance/facets at sync/ops cost; SQL is simpler for small data.
- **When not to add a new store:** if current store satisfies latency/scale/query needs, avoid a second source of truth.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Multi-entity transactions/invariants | Relational DB (PostgreSQL) | Document store with cross-doc transactions by default |
| Flexible nested aggregate, high write scale | Document DB with bounded documents | Relational EAV sprawl |
| Ephemeral hot data/session | Redis/cache | Redis as only durable source |
| Full-text/relevance/facets | Search engine + sync pipeline | `LIKE '%...%'` on large SQL tables |
| Existing store meets needs | Stay and optimize | New database just for novelty |

## 7. Production checklist

- [ ] One authoritative source of truth per dataset is documented.
- [ ] Consistency/transaction/replication requirements mapped to store features.
- [ ] Query performance validated on realistic data/plans.
- [ ] Backup/restore, failover, monitoring, and cost model reviewed.
- [ ] Migration/cutover/rollback plan tested; dual writes reconciled.

## 8. Pitfalls

1. **Choosing by hype or résumé** — store mismatch shows up under real queries; validate with workload.
2. **Assuming schemaless means no schema** — documents evolve and need validation/versioning.
3. **Ignoring operations cost** — every store adds backups, upgrades, security, monitoring, on-call.
4. **Dual writes without reconciliation** — inconsistent stores; use outbox/CDC and validation.
5. **Premature sharding/polyglot** — complexity before measured bottleneck; optimize and vertical-scale first where possible.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** comparative lab with one service slice implemented on PostgreSQL and MongoDB, plus a decision-record template and migration checklist.
- **Evidence required at verification:** runnable tests/queries on both stores, measured evidence, and official documentation for each capability claim.

## 10. Self-check

1. Which access-pattern and consistency questions decide SQL vs NoSQL first?
2. When is JSONB in PostgreSQL better than a separate document database?
3. What operational costs come with polyglot persistence?
4. How do you migrate data between stores safely?

## 11. Sources

- **Target official sources:** PostgreSQL 19, MongoDB 9, Redis 8.12 official docs; Spring Boot 4.2 data access docs.
- **Volume books:** Just Use Postgres (2026); SQL Antipatterns; Designing Web APIs/API Design Patterns for API data contracts.
- **Packet plan:** create `sources/excerpts/04-sql-vs-nosql-decision-guide.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
