---
id: 04.redis-8-caching-patterns
title: Redis 8.12 Caching Patterns
part: 04-data-stores
chapter: 4
level: middle
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  redis: 8.12.2
sources: []
prerequisites: []
related: []
tags:
- redis
- caching
---

# Redis 8.12 Caching Patterns

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** caches reduce latency and DB load, but wrong TTL/invalidation patterns create stale data, stampedes, and outages.
- **Mental model:** cache is a copy with an expiry and an invalidation policy; every cached read must answer “what if missing, stale, or hot?”
- **Learning outcomes:** choose data structures/TTL; implement cache-aside/read-through/write patterns; prevent stampede/penetration; operate Redis safely; test cache behavior.
- **Prerequisites / artifact:** Spring Boot/API basics, concurrency; lab with a Spring Data Redis cache-aside endpoint and failure tests.

## 2. How it works (deep dive)

- Redis fundamentals: single-threaded command execution, memory model, keyspace, expiration/eviction policies, pipelining, Lua scripts, transactions, pub/sub basics.
- Data structures: strings, hashes, lists, sets, sorted sets, streams, bitmaps/HLL, JSON/query features in Redis 8 (verify exact capabilities).
- Caching patterns: cache-aside, read-through, write-through, write-behind, refresh-ahead; TTL/jitter; negative caching; versioned keys.
- Failure modes: cache stampede/breakdown, penetration, avalanche, hot keys, cold start, thundering herd, inconsistent dual writes; mitigations (locking/mutex, probabilistic early expiry, single-flight, rate limits).
- Invalidation: delete-on-write, write-through, events/outbox, versioning, short TTL, cache warmup; consistency trade-offs.
- Distribution/operations: Redis Cluster/slots, replication/failover, persistence RDB/AOF, maxmemory/eviction, latency/blocking commands, monitoring (`INFO`, slowlog), security (ACL/TLS/network).
- Spring Data Redis/Lettuce: template, serializer choice (JSON vs JDK), TTL, transactions/pipelines, connection pooling, error handling.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / redis=8.12.2)

- **Version-pinned setup:** Redis 8.12.2 container/Testcontainers, Spring Boot 4.2.1 Spring Data Redis/Lettuce, JSON serializer; store serializable DTOs.
- **Guided labs:** cache-aside GET with TTL; measure stampede and add single-flight; test Redis outage fallback; verify invalidation on update; inspect eviction/TTL behavior.
- **Best practices:** set TTLs everywhere; avoid unbounded keys; monitor hit ratio/evictions; fail safe (DB fallback) with timeouts; do not use Redis as source of truth for critical data unless designed.
- **Code module (planned):** `code/java-redis-caching/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Redis 8.12.2 data types, modules, eviction, and persistence features.
- Spring Data Redis 4.2.1/Lettuce serializers, caching, and Spring Boot 4.2.1 properties.

## 5. Alternatives and trade-offs

- **Local cache (Caffeine) vs Redis:** local is ultra-fast but per-instance/stale; Redis is shared but adds network/ops.
- **Cache-aside vs write-through:** cache-aside is simple/lenient; write-through keeps cache fresher but couples writes.
- **TTL vs explicit invalidation:** TTL tolerates staleness; invalidation is fresher but complex across services.
- **Redis vs database materialized views:** Redis for ephemeral/hot data; DB for transactional source of truth/reporting.
- **When not to cache:** highly dynamic, strongly consistent, or rarely read data; caching adds complexity and stale-read risk.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Read-heavy reference data | Cache-aside + TTL + jitter | Infinite TTL without invalidation |
| Critical config/secret | Database/config service with controlled cache | Redis as sole source of truth |
| Hot key on single key | Sharded/local near cache or key splitting | One Redis shard for all traffic |
| Redis down | Explicit timeout + DB fallback/circuit breaker | Blocking app threads forever |
| Changing data during writes | Invalidate/update after commit | Delete before commit (race) |

## 7. Production checklist

- [ ] Every cache key has TTL, naming convention, and size bound.
- [ ] Serialization format versioned; no Java native serialization in shared cache.
- [ ] Hit ratio, memory, evictions, latency, and errors monitored.
- [ ] Redis network is private/TLS; ACLs and persistence strategy set.
- [ ] Fallback/outage behavior tested; cache invalidation ordered after successful commit.

## 8. Pitfalls

1. **Cache stampede** — expiry of hot key causes DB spike; use single-flight/lock/jitter/early refresh.
2. **Write-then-delete race** — stale value can be re-cached by concurrent read; use versioning/after-commit invalidation.
3. **Unbounded keys/memory** — OOM/eviction storms; set maxmemory policy and TTLs.
4. **JDK serialization** — brittle across versions/insecure; use explicit JSON/protobuf DTOs.
5. **Using blocking commands on hot path** — `KEYS`/large Lua/huge payloads stall Redis; avoid or bound.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** cache-aside service with Redis Testcontainers, TTL/jitter, stampede protection, invalidation after update, outage fallback test.
- **Evidence required at verification:** Gradle test output, Redis command/memory evidence, and deterministic cache assertions.

## 10. Self-check

1. What is the difference between cache-aside and write-through?
2. How do you prevent a cache stampede on a hot key?
3. Why should invalidation happen after transaction commit?
4. When is a local cache better than Redis?

## 11. Sources

- **Target official sources:** Redis 8.12 docs (data types, expiration/eviction, persistence, cluster, security), Spring Data Redis 4.2.1 and Spring Boot 4.2.1 caching docs.
- **Volume books:** Redis 8 docs primary; SQL/NoSQL/caching references from volume README.
- **Packet plan:** create `sources/excerpts/04-redis-8-caching-patterns.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
