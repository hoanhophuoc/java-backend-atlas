---
id: 10.distributed-caching
title: Distributed Caching and Invalidation
part: 10-distributed-systems
chapter: 5
level: senior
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
- caching
- redis
---

# Distributed Caching and Invalidation

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** caching reduces latency/load but introduces staleness, invalidation, stampede, and consistency bugs that are hard to debug.
- **Mental model:** cache = faster copy with a lifetime/invalidation contract; choose cache layers/keying/TTL/invalidation by read/write ratio and staleness tolerance.
- **Learning outcomes:** choose cache layers/patterns; design keys/TTL/invalidation; prevent stampedes/penetration; use Redis/Spring Cache/Caffeine; test cache behavior/observability.
- **Prerequisites / artifact:** HTTP/DB basics, consistency chapter; lab with local + distributed cache, cache-aside/read-through, invalidation and stampede tests.

## 2. How it works (deep dive)

- Cache layers: browser/CDN/HTTP cache, reverse proxy, application local (Caffeine), distributed (Redis/Valkey/Memcached), database buffer cache; each scope/invalidation.
- Patterns: cache-aside/lazy loading, read-through, write-through, write-behind, refresh-ahead; negative caching.
- Key design/namespacing/versioning/TTL/jitter; serialization and schema evolution; value size limits.
- Invalidation/consistency: TTL vs event-driven invalidation, cache-aside race, double-delete/versioned keys, transactional outbox invalidation, read-your-writes caveats; stale-while-revalidate.
- Failure modes: stampede/thundering herd, cache penetration (missing keys/attack), hot keys, eviction storms, Redis failover/cluster, network partition, split-brain; local vs distributed consistency.
- Spring support: Spring Cache abstraction (`@Cacheable`/`@CachePut`/`@CacheEvict`), cache managers (Caffeine/Redis), key generators/conditioning, transaction-aware caching; Spring Data Redis/Lettuce config.
- Redis/Valkey specifics: data types/Lua scripts, expiry/eviction policies, persistence/replication/HA, cluster slots, Lua atomicity, rate limiting/locks caveats.
- HTTP/CDN caching: Cache-Control/ETag/Vary, TTL/invalidation/purge, per-user caching risks.
- Testing/metrics: hit/miss ratio, latency, eviction/expiry, stampede/failure injection; Testcontainers Redis; cache-aside correctness tests.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1 Spring Cache, Caffeine, Spring Data Redis/Lettuce, Testcontainers Redis; Java 27; virtual threads implications.
- **Guided labs:** `@Cacheable` local + Redis; TTL/jitter and invalidation on update; stampede protection (single-flight/lock); negative cache; Redis container test; cache metrics.
- **Best practices:** cache only measured hot reads; key includes tenant/version; TTL+jitter; invalidate deliberately; bound memory/evictions; handle Redis outage gracefully; observe hit ratio.
- **Code module (planned):** `code/java-distributed-caching/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Distributed caching with Redis 8.12.2, Spring Cache, and Spring Data Redis 4.2.1.
- Invalidation, TTLs, stampede protection, consistency, and observability.

## 5. Alternatives and trade-offs

- **Local vs distributed cache:** local is fastest/no network but per-instance stale/inconsistent; distributed is shared but network/serialization/HA cost.
- **TTL-only vs explicit invalidation:** TTL is simple but stale until expiry; invalidation is fresher but complex/race-prone.
- **Cache-aside vs write-through/behind:** cache-aside is simple/controlled; write-through keeps cache fresh at write cost; write-behind risks data loss.
- **Redis vs Memcached:** Redis has data structures/persistence/HA/scripts; Memcached is simple multi-threaded cache.
- **When not to cache:** strong consistency reads, low-latency writes with immediate visibility, or unmeasured hotspots; premature caching adds bugs.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Hot read, stale tolerant | Cache-aside + TTL/jitter | Caching without invalidation plan |
| Must reflect own writes | Versioned keys/invalidate on commit or bypass cache | TTL-only for instant visibility |
| Thundering herd risk | Single-flight/lock/refresh-ahead | Many simultaneous cache misses |
| Repeated missing keys | Negative cache + rate limits | DB hammering by bad keys |
| Redis outage | Local fallback/timeouts/bounded behavior | Assuming cache always available |

## 7. Production checklist

- [ ] Cache keys/TTL/jitter/invalidation/versioning documented.
- [ ] Stampede/penetration/hot-key/failure scenarios mitigated and tested.
- [ ] Memory/eviction limits and Redis HA/failover configured.
- [ ] Cache serialization/schema evolution and sensitive-data rules defined.
- [ ] Hit ratio/latency/error/eviction metrics monitored and alerted.

## 8. Pitfalls

1. **Stale data after update** — missing/incomplete invalidation; invalidate after commit/version keys.
2. **Cache-aside race** — old value re-populated after invalidation; double-delete/version/TTL.
3. **Cache stampede** — expiry causes DB spike; jitter/single-flight/refresh-ahead.
4. **Caching per-user data under shared key** — data leak; key includes user/tenant/authorization scope.
5. **Unbounded cache/no metrics** — memory pressure/evictions without insight; bound and monitor.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Caffeine + Redis cache-aside endpoint; update invalidation test; stampede concurrency test; per-tenant key test; metrics/eviction evidence; Redis Testcontainers tests.
- **Evidence required at verification:** Gradle test output, cache metrics/tests, and Spring/Redis official citations.

## 10. Self-check

1. What cached data belongs in local vs distributed cache?
2. How do you keep cache consistent after writes?
3. What is a cache stampede, and how do you prevent it?
4. Which metrics tell you if a cache helps?

## 11. Sources

- **Target official sources:** Spring Framework 7.1.1 Cache abstraction docs, Spring Data Redis docs, Caffeine docs, Redis/Valkey docs, HTTP caching RFC 9111, Boot 4.2.1 cache docs.
- **Volume books:** Designing Data-Intensive Applications; High Performance Browser Networking; Site Reliability Engineering; Release It! 2e.
- **Packet plan:** create `sources/excerpts/10-distributed-caching.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
