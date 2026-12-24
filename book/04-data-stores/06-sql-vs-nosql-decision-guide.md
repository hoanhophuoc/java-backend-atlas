---
id: 04.sql-vs-nosql-decision-guide
title: SQL vs NoSQL Decision Guide
part: 04-data-stores
chapter: 6
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  postgresql: "19.0"
  redis: "8.12.2"
  mongodb: "9.0.9"
  java: "27"
  spring-boot: "4.2.1"
sources:
  - id: postgresql-19-json-types
    type: official
    locator: "PostgreSQL 19 Documentation: JSON Types"
    url: "https://www.postgresql.org/docs/19/datatype-json.html"
  - id: mongodb-data-modeling
    type: official
    locator: "MongoDB Database Manual: Data Modeling in MongoDB"
    url: "https://www.mongodb.com/docs/manual/data-modeling/"
  - id: mongodb-transactions
    type: official
    locator: "MongoDB Database Manual: Transactions"
    url: "https://www.mongodb.com/docs/manual/core/transactions/"
  - id: redis-cache-aside
    type: official
    locator: "Redis Docs: Redis cache-aside use case"
    url: "https://redis.io/docs/latest/develop/use-cases/cache-aside"
  - id: redis-eviction
    type: official
    locator: "Redis Docs: Key eviction"
    url: "https://redis.io/docs/latest/develop/reference/eviction/"
  - id: mongodb-indexes
    type: official
    locator: "MongoDB Database Manual: Indexes"
    url: "https://www.mongodb.com/docs/manual/indexes/"
  - id: boot-sql
    type: official
    locator: "Spring Boot 4.2 Reference: SQL Databases"
    url: "https://docs.spring.io/spring-boot/4.2/reference/data/sql.html"
  - id: packet-04-sql-vs-nosql-decision-guide
    type: internal
    locator: "sources/excerpts/04-sql-vs-nosql-decision-guide.md"
prerequisites:
  - 04.postgresql-19-essentials
  - 04.redis-8-caching-patterns
  - 04.mongodb-9-essentials
related:
  - 09.architecture-tradeoffs-and-adrs
tags:
  - databases
  - architecture
---

# SQL vs NoSQL Decision Guide

> **TL;DR.** Choose a data store from requirements, not labels. Start with the simplest store that satisfies consistency, query, scale, and operations needs—usually PostgreSQL when invariants span entities. Add Redis as a TTL-bounded cache in front of a primary database. Choose MongoDB when documents match the access pattern and relational invariants are local or bounded. Every additional store adds sync, failure modes, backups, and on-call cost.

## 1. Why it matters / mental model

Store selection is an architectural decision with long-lived operational cost. The mental model:

```text
access patterns + invariants + consistency + volume + query flexibility + team operations
        -> primary source of truth per dataset
        -> optional derived stores (cache, search, analytics) with explicit sync
```

Ask first: what is the authoritative source of truth for each dataset? Polyglot persistence is valid when each store has a clear role; it is risky when two stores both claim to own the same write model without reconciliation.

## 2. How it works (deep dive)

**Requirements taxonomy:**

- **Entities and relationships:** multi-entity invariants (orders, payments, inventory) favor relational constraints and transactions.
- **Access patterns:** read-by-key, aggregate document reads, range scans, full-text, aggregation, or analytics.
- **Consistency and isolation:** single-object atomicity, read-your-writes, multi-object ACID, or eventual consistency.
- **Volume and latency:** hot working set, write throughput, retention, and p99 latency targets.
- **Operations:** backup/restore, replication, failover, upgrades, monitoring, security, and team familiarity.

**Store families:**

- **Relational (PostgreSQL 19.0):** normalized tables, constraints, joins, SQL, transactions, JSONB for flexible fields, GIN indexes for JSONB containment [PostgreSQL JSON](https://www.postgresql.org/docs/19/datatype-json.html).
- **Document (MongoDB 9.0.9):** access-pattern-shaped documents, flexible schemas with optional validation, aggregation pipelines, replica sets, and multi-document transactions [MongoDB Data Modeling](https://www.mongodb.com/docs/manual/data-modeling/), [Transactions](https://www.mongodb.com/docs/manual/core/transactions/).
- **Key-value/cache (Redis 8.12.2):** TTL-bounded cached values, counters, sessions, ephemeral state, eviction policies [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside), [Eviction](https://redis.io/docs/latest/develop/reference/eviction/).
- **Search, columnar analytics, graph:** specialized engines for relevance/facets, large analytical scans, and highly connected traversals; each adds a synchronization pipeline and separate operations. Use them only when a primary store cannot meet a measured requirement.

**Schema and modeling:** relational normalization protects invariants and reduces duplication; document modeling optimizes for reads of an aggregate. PostgreSQL JSONB gives flexible fields inside SQL, while MongoDB gives document-level access patterns with indexes [MongoDB Indexes](https://www.mongodb.com/docs/manual/indexes/). Both need schema discipline: constraints or validators plus version fields.

**Consistency and transactions:** relational databases provide multi-row ACID transactions. MongoDB provides multi-document transactions with session/read/write concern configuration; every operation in a transaction must pass the session [Transactions](https://www.mongodb.com/docs/manual/core/transactions/). Redis cache is not the source of truth for critical data unless persistence, replication, and failure semantics are explicitly designed; `maxmemory` and eviction policies can discard cached keys [Eviction](https://redis.io/docs/latest/develop/reference/eviction/).

**Polyglot persistence:** keep one authoritative source per dataset and treat other stores as derived views. Use after-commit events or an outbox/CDC pipeline to update caches/search indexes; reconcile and monitor lag. Avoid dual writes from application code without idempotency and reconciliation.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

Spring Boot 4.2.1 connects to PostgreSQL via JDBC/JPA starters and HikariCP with `spring.datasource.*`; Redis via `spring-boot-starter-data-redis` and `spring.data.redis.*`; MongoDB via the Java driver or Spring Data MongoDB [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html). Keep configuration explicit and secrets in environment variables.

The shared lab `code/java-data-stores/` implements one catalog-like slice on all three stores:

- **PostgreSQL 19.0:** typed schema with constraints, JSONB payload, index plans, MVCC and vacuum behavior.
- **Redis 8.12.2:** cache-aside with TTL, invalidation, single-flight, fallback.
- **MongoDB 9.0.9:** validated product documents, index/explain, aggregation, bulk write, transaction.

Use the lab as a decision checklist: model the same requirement, measure query shape and invariants, then choose.

## 4. Latest capabilities in the pinned version (current APIs only)

- PostgreSQL 19.0 constraints, JSONB/GIN indexes, `uuidv7()`, transactional SQL, and new operational tooling [PostgreSQL 19 features](https://www.postgresql.org/docs/release/19.0).
- MongoDB 9.0.9 document validation, indexes, aggregation, replica sets, and multi-document transactions [MongoDB Transactions](https://www.mongodb.com/docs/manual/core/transactions/).
- Redis 8.12.2 TTL/eviction policies and `BLESS` eviction protection [Redis eviction](https://redis.io/docs/latest/develop/reference/eviction/).
- Spring Boot 4.2.1 auto-configuration for JDBC DataSource/HikariCP and Redis [Spring Boot SQL docs](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html).

## 5. Alternatives and trade-offs

- **One relational database vs polyglot:** one store simplifies transactions and operations; polyglot fits distinct workloads but adds synchronization and on-call cost.
- **PostgreSQL JSONB vs MongoDB:** JSONB keeps flexible fields inside relational constraints and joins; MongoDB optimizes document aggregate access and horizontal document scaling.
- **Redis cache vs read replicas:** cache gives low-latency key lookup with staleness; replicas keep SQL semantics with replication lag.
- **Transactions vs eventual consistency:** transactions simplify invariants but limit scale/partitioning; sagas/outbox trade atomicity for availability and compensation.
- **Search engine vs SQL search:** search engines provide relevance, ranking, and facets at the cost of a sync pipeline; SQL text search/simple indexes fit small datasets.
- **When not to add a store:** if the current store meets latency, query, and scale requirements, optimize queries/indexes and operations first.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Multi-entity invariants and ad-hoc SQL reporting | PostgreSQL with constraints and migrations | Splitting invariants across stores without a transaction plan |
| Flexible nested aggregate with document access patterns | MongoDB with bounded documents + validation | Unbounded embedded arrays; relational EAV sprawl |
| Hot read-heavy data with bounded staleness | Redis cache-aside + TTL + invalidation after commit | Redis as source of truth for critical data without durability design |
| Flexible fields inside relational domain | PostgreSQL JSONB + targeted GIN indexes | Separate document store just for one flexible column |
| Full-text relevance/facets at large scale | Search engine fed by outbox/CDC | `LIKE '%term%'` scans on large tables |
| Existing store meets requirements | Optimize and measure first | Adding a new database for novelty |

## 7. Production checklist

- [ ] Each dataset has one documented authoritative source of truth.
- [ ] Consistency, isolation, replication, and failure requirements map to store features.
- [ ] Query performance is validated on realistic data with plans/explain output.
- [ ] Backup/restore, failover, monitoring, and cost model are reviewed.
- [ ] Derived stores use an explicit sync pipeline (outbox/CDC) with lag monitoring and reconciliation.
- [ ] Security, least privilege, TLS, and secrets management cover every store.

## 8. Pitfalls

1. **Choosing by trend or familiarity:** validate with access patterns, invariants, and measured performance.
2. **Assuming schemaless means no schema:** documents drift; use validators, version fields, and migrations.
3. **Ignoring operations cost:** every store adds backups, upgrades, monitoring, security, and on-call.
4. **Dual writes without reconciliation:** inconsistent stores; use after-commit outbox/CDC and idempotent consumers.
5. **Premature sharding/polyglot:** optimize the current store and vertical scale before adding complex distribution.
6. **Cache as source of truth:** Redis eviction/persistence semantics can lose data; keep the primary durable.

## 9. Verified example

`code/java-data-stores/` (Java 27, Spring Boot 4.2.1, Gradle 9.9.4) exercises all three pinned stores with Testcontainers:

- `PostgresEssentialsTest` (4 tests), `PostgresIndexingTest` (4 tests), `PostgresMvccTest` (3 tests): PostgreSQL 19.0 types/constraints/JSONB, EXPLAIN index benefits, MVCC snapshots/vacuum/serializable retry.
- `RedisCachingTest` (5 tests): cache-aside, TTL, invalidation, single-flight, fallback.
- `MongoDbTest` (5 tests): validation, indexes/explain, aggregation, bulk write, replica-set transactions.

Run:

```bash
cd code/java-data-stores
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. Which invariants decide SQL versus document modeling first?
2. When is PostgreSQL JSONB better than a separate document database?
3. What operational costs come with polyglot persistence?
4. Why should derived stores be updated with outbox/CDC rather than application dual writes?
5. When should you avoid adding a new data store?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [PostgreSQL 19: JSON Types](https://www.postgresql.org/docs/19/datatype-json.html) | official | JSONB inside relational constraints | 2026-12-23 |
| 2 | [MongoDB Data Modeling](https://www.mongodb.com/docs/manual/data-modeling/) | official | Document modeling, embed/reference | 2026-12-23 |
| 3 | [MongoDB Transactions](https://www.mongodb.com/docs/manual/core/transactions/) | official | Multi-document transaction semantics | 2026-12-23 |
| 4 | [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside) and [Eviction](https://redis.io/docs/latest/develop/reference/eviction/) | official | Cache role, TTL, eviction | 2026-12-23 |
| 5 | [MongoDB Indexes](https://www.mongodb.com/docs/manual/indexes/) | official | Index cost/query planning | 2026-12-23 |
| 6 | [Spring Boot 4.2: SQL Databases](https://docs.spring.io/spring-boot/4.2/reference/data/sql.html) | official | JDBC/DataSource configuration | 2026-12-23 |
| 7 | `sources/excerpts/04-sql-vs-nosql-decision-guide.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
