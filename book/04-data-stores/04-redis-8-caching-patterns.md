---
id: 04.redis-8-caching-patterns
title: Redis 8.12 Caching Patterns
part: 04-data-stores
chapter: 4
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  redis: "8.12.2"
  gradle: "9.9.4"
sources:
  - id: redis-cache-aside
    type: official
    locator: "Redis Docs: Redis cache-aside use case"
    url: "https://redis.io/docs/latest/develop/use-cases/cache-aside"
  - id: redis-8-12-whats-new
    type: official
    locator: "Redis Docs: Redis 8.12 new features"
    url: "https://redis.io/docs/latest/develop/whats-new/8-12/"
  - id: redis-eviction
    type: official
    locator: "Redis Docs: Key eviction"
    url: "https://redis.io/docs/latest/develop/reference/eviction/"
  - id: spring-data-redis-template
    type: official
    locator: "Spring Data Redis Reference: Working with RedisTemplate"
    url: "https://docs.spring.io/spring-data/redis/reference/redis/template.html"
  - id: packet-04-redis-8-caching-patterns
    type: internal
    locator: "sources/excerpts/04-redis-8-caching-patterns.md"
prerequisites: []
related:
  - 04.sql-vs-nosql-decision-guide
tags:
  - redis
  - caching
---

# Redis 8.12 Caching Patterns

> **TL;DR.** Cache-aside is the default pattern: read Redis, fall back to the primary on a miss, write the value back with a TTL, and delete the key after database changes. TTL bounds staleness when invalidation fails; single-flight prevents stampedes; bounded memory and a fallback path keep Redis from becoming a single point of failure. Redis 8.12 adds set-member expiration, compressed bitmaps, sorted-set moves, and `BLESS` eviction protection.

## 1. Why it matters / mental model

A cache is a copy with an expiry and an invalidation rule. Every cached read must answer: what if the key is missing, stale, or hot? Redis's official cache-aside guide describes storing each entity under a key such as `cache:{entity}:{id}` with a TTL, reading Redis first, falling back to the primary on a miss, and invalidating with `DEL` on writes [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside). TTL confines staleness to a known window; invalidation makes fresh writes visible sooner.

## 2. How it works (deep dive)

Redis executes commands on a mostly single-threaded event loop; avoid commands that block the server on hot paths. Keys support expiration; `SET` with `EX`/`PX` sets a TTL, and `TTL` exposes remaining lifetime [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside).

Cache patterns:

- **Cache-aside:** application checks cache, loads from primary on miss, writes back with TTL; writes update the primary then invalidate/update the key.
- **Read-through/write-through:** a cache layer handles loading or writes, coupling the application to cache behavior.
- **Write-behind:** writes are buffered and persisted asynchronously; risks data loss if the cache fails before flush.
- **Refresh-ahead:** refresh hot keys before expiry; adds complexity and background work.

Failure modes and mitigations:

- **Cache stampede:** many requests miss the same hot key at once; collapse loads with in-process single-flight or a distributed Redis lock/Lua script, and add TTL jitter.
- **Cache penetration:** repeated misses for nonexistent keys; use validation, negative caching with short TTL, or a Bloom filter.
- **Avalanche:** many keys expire together; stagger TTLs and keep Redis memory/persistence healthy.
- **Hot key:** one key overloads a shard; use local near-cache or split the key.
- **Dual-write inconsistency:** update the primary and invalidate after commit; version keys or use short TTLs for tolerant data.

Redis 8.12 capabilities [Redis 8.12](https://redis.io/docs/latest/develop/whats-new/8-12/) include set-member expiration (`SEXPIRE`, `SPEXPIRE`, `STTL`, etc.), compressed bitmaps, sorted-set move commands, and `BLESS` keys. `BLESS SET key NO-EVICT` protects keys from eviction; Redis 8.12 eviction docs state writes keep succeeding until `used_memory` would exceed 1.25 times `maxmemory`, after which writes fail with out-of-memory errors [Key eviction](https://redis.io/docs/latest/develop/reference/eviction/).

Memory and eviction: `maxmemory` caps dataset memory and `maxmemory-policy` chooses `noeviction`, `allkeys-lru`, `allkeys-lfu`, `allkeys-lrm`, `allkeys-random`, or the `volatile-lru`/`volatile-lfu`/`volatile-lrm`/`volatile-random`/`volatile-ttl` variants. `volatile-*` policies only evict keys with TTL and behave like `noeviction` if no keys have expiry [Key eviction](https://redis.io/docs/latest/develop/reference/eviction/). Use `allkeys-lru` or `allkeys-lfu` for cache-only instances; separate persistent data from caches.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Redis 8.12.2)

Spring Boot 4.2.1 auto-configures `StringRedisTemplate` through `spring-boot-starter-data-redis` and `spring.data.redis.*` properties. `RedisTemplate` defaults to Java serialization; use `StringRedisSerializer`/JSON serializers for portable values, or `RedisJsonTemplate` for Redis JSON [Spring Data Redis](https://docs.spring.io/spring-data/redis/reference/redis/template.html).

The lab's `CatalogCacheService` uses a small `CacheStore` abstraction with `RedisCacheStore` backed by `StringRedisTemplate`:

```java
public Optional<String> get(String key) {
    return Optional.ofNullable(redis.opsForValue().get(key));
}

public void put(String key, String value, Duration ttl) {
    redis.opsForValue().set(key, value, ttl);
}

public void evict(String key) {
    redis.delete(key);
}
```

`findBySku` implements cache-aside with in-flight single-flight:

```java
Optional<String> cached = cache.get("catalog:" + sku);
if (cached.isPresent()) {
    return cached.get();
}
// one caller loads and writes with TTL; concurrent callers wait for the same future
```

`updateSku` updates the primary and evicts the key after the change. If Redis is unavailable, reads fall back to the source loader and writes still return the primary result; TTL bounds staleness when eviction fails.

Configuration:

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=2s
spring.data.redis.connect-timeout=2s
catalog.cache.ttl=30s
```

## 4. Latest capabilities in the pinned version (current APIs only)

- Redis 8.12.2 set-member expiration (`SEXPIRE`, `SPEXPIRE`, `SEXPIREAT`, `SPEXPIREAT`, `STTL`, `SPTTL`), compressed bitmaps, sorted-set moves (`ZMOVE`, `BZMOVE`, `ZMOVEMEMBER`), and `BLESS` eviction protection [Redis 8.12](https://redis.io/docs/latest/develop/whats-new/8-12/).
- Redis eviction policies including LRU, LFU, LRM, random, and volatile variants [Key eviction](https://redis.io/docs/latest/develop/reference/eviction/).
- Spring Data Redis 4.x `StringRedisTemplate`, serializers, TTL API, and `RedisJsonTemplate` [Spring Data Redis](https://docs.spring.io/spring-data/redis/reference/redis/template.html).
- Spring Boot 4.2.1 Redis auto-configuration with Lettuce client.

## 5. Alternatives and trade-offs

- **Local cache (Caffeine) vs Redis:** local caches are fastest but per-instance and hard to invalidate across nodes; Redis is shared but adds network and operations.
- **Cache-aside vs write-through:** cache-aside is simple and tolerant; write-through keeps cache fresher but couples writes and can fail writes when cache is down.
- **TTL vs explicit invalidation:** TTL tolerates missed invalidations with bounded staleness; invalidation is fresher but requires correct ordering after commit.
- **Redis vs database read replicas:** Redis serves hot key lookups with low latency and custom structures; replicas preserve SQL semantics with replication lag.
- **When not to cache:** strongly consistent reads, data changed every request, or rarely read data; caching adds stale-read and operational risk.
- **Redis as source of truth:** only with persistence, replication, ACL/TLS, backups, and an explicit durability design; default to cache or ephemeral state.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Read-heavy reference data | Cache-aside + TTL + jitter + after-commit invalidation | Infinite TTL |
| Hot key under concurrency | Single-flight or Lua/mutex lock; TTL jitter | Every request loading from DB |
| Redis outage | Short timeouts + fallback to primary | Blocking threads on Redis |
| Shared cache memory | `maxmemory` + `allkeys-lru`/`allkeys-lfu` | Unlimited memory |
| Persistent/session data in same Redis | Separate instances or `BLESS` keys with a clear plan | Mixing cache eviction with critical data |
| Writes | Update primary, then invalidate after commit | Deleting key before commit (race window) |

## 7. Production checklist

- [ ] Every cache key has a naming convention, TTL, and value-size bound.
- [ ] Serialization is explicit JSON/string, not Java native serialization for shared data.
- [ ] Redis connection and command timeouts are short; fallback behavior is tested.
- [ ] Hit ratio, memory, evictions, latency, and errors are monitored.
- [ ] Network is private/TLS-enabled with ACLs; persistence/backup policy matches data value.
- [ ] Eviction `maxmemory` leaves room for replication/persistence buffers when used.

## 8. Pitfalls

1. **Cache stampede:** expiration of a hot key triggers a database spike; use single-flight, locks/Lua, or early refresh.
2. **Invalidate before commit:** a concurrent read can cache the old value after commit; invalidate after a successful commit or use versioned keys.
3. **Unbounded keys:** missing TTLs or huge payloads cause evictions/OOM; enforce TTL and size limits.
4. **Blocking commands:** `KEYS`, huge Lua scripts, or large payloads stall Redis; avoid unbounded scans.
5. **`volatile-*` misconfiguration:** if no keys have TTL, `volatile-*` behaves like `noeviction` and writes fail under memory pressure.
6. **Using Java serialization:** brittle across deployments and unsafe for untrusted input; use explicit string/JSON formats.

## 9. Verified example

`code/java-data-stores/` runs Redis 8.12.2 via Testcontainers with Spring Boot 4.2.1.

- `RedisCachingTest` (5 tests):
  - `cacheAsideLoadsOnceAndServesSecondReadFromRedis`: second read is served from Redis, load count stays `1`, key TTL is positive.
  - `ttlExpiresEntryAndNextReadReloadsFromSource`: 1-second test TTL expires the key; next read reloads (load count `2`).
  - `updateInvalidatesCacheAndNextReadLoadsNewValue`: `updateSku` evicts the key and the next read sees the new value.
  - `singleFlightCollapsesConcurrentMissesForHotKey`: 8 concurrent callers collapse to 1 loader call with a 150 ms loader delay.
  - `fallsBackToSourceWhenRedisReadFails`: a failing `CacheStore` still returns the loader result.

Run:

```bash
cd code/java-data-stores
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. Does cache-aside write the cache before or after the primary?
2. How does single-flight prevent a cache stampede?
3. Why should invalidation happen after transaction commit?
4. What do `maxmemory` and `maxmemory-policy` control?
5. When is a local cache better than Redis?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Redis cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside) | official | Cache-aside flow, TTL, DEL, stampede, TTL monitoring | 2026-12-23 |
| 2 | [Redis 8.12 new features](https://redis.io/docs/latest/develop/whats-new/8-12/) | official | Redis 8.12 commands and BLESS | 2026-12-23 |
| 3 | [Redis key eviction](https://redis.io/docs/latest/develop/reference/eviction/) | official | `maxmemory`, policies, BLESS behavior | 2026-12-23 |
| 4 | [Spring Data Redis: RedisTemplate](https://docs.spring.io/spring-data/redis/reference/redis/template.html) | official | Template, serializers, Redis JSON | 2026-12-23 |
| 5 | `sources/excerpts/04-redis-8-caching-patterns.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
