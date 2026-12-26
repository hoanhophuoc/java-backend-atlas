---
id: 10.distributed-caching
title: Distributed Caching and Invalidation
part: 10-distributed-systems
chapter: 5
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  caffeine: "3.3.1"
  redis: "8.12.2"
sources:
  - id: spring-framework-cache-abstraction
    type: official
    locator: "Spring Framework 7.1.1: Cache Abstraction"
    url: "https://docs.spring.io/spring-framework/reference/integration/cache.html"
  - id: spring-framework-cache-annotations
    type: official
    locator: "Spring Framework 7.1.1: Declarative Annotation-based Caching"
    url: "https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html"
  - id: spring-boot-caching-reference
    type: official
    locator: "Spring Boot 4.2: Caching"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/caching.html"
  - id: caffeine-wiki-eviction
    type: official
    locator: "Caffeine Wiki: Eviction"
    url: "https://github.com/ben-manes/caffeine/wiki/Eviction"
  - id: caffeine-wiki-population
    type: official
    locator: "Caffeine Wiki: Population"
    url: "https://github.com/ben-manes/caffeine/wiki/Population"
  - id: caffeine-wiki-statistics
    type: official
    locator: "Caffeine Wiki: Statistics"
    url: "https://github.com/ben-manes/caffeine/wiki/Statistics"
  - id: caffeine-maven-metadata
    type: official
    locator: "Caffeine Maven metadata"
    url: "https://repo1.maven.org/maven2/com/github/ben-manes/caffeine/caffeine/maven-metadata.xml"
  - id: spring-data-redis-template
    type: official
    locator: "Spring Data Redis: Working with Objects through RedisTemplate"
    url: "https://docs.spring.io/spring-data/redis/reference/redis/template.html"
  - id: redis-key-eviction
    type: official
    locator: "Redis Docs: Key eviction"
    url: "https://redis.io/docs/latest/develop/reference/eviction/"
  - id: redis-cache-aside
    type: official
    locator: "Redis Docs: Cache-aside use case"
    url: "https://redis.io/docs/latest/develop/use-cases/cache-aside"
  - id: rfc9111
    type: official
    locator: "RFC 9111: HTTP Caching"
    url: "https://www.rfc-editor.org/rfc/rfc9111.html"
  - id: packet-10-distributed-caching
    type: internal
    locator: "sources/excerpts/10-distributed-caching.md"
prerequisites:
  - 10.failure-modes-and-partial-failure
related:
  - 04.redis-8-caching-patterns
  - 10.resilience-patterns
tags:
  - distributed-systems
  - caching
  - redis
  - caffeine
  - invalidation
  - cache-aside
---

# Distributed Caching and Invalidation

> **TL;DR.** A cache shortens reads and protects the source of truth, but it also creates stale-data, stampede, and failure-mode problems. Use cache-aside with bounded TTLs plus jitter, collapse concurrent misses for the same key with single-flight, cache misses briefly as negative entries, invalidate after the database transaction commits, and fall back to the source when Redis is unavailable. Caffeine 3.3.1 handles in-process caching and statistics [Caffeine Wiki: Statistics](https://github.com/ben-manes/caffeine/wiki/Statistics); Redis 8.12.2 provides the shared cache with TTL and eviction policies [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/). The lab verifies local hits, Redis reads by a fresh instance, TTL jitter, after-commit invalidation, `@Cacheable`, single-flight, negative caching, and Redis-outage fallback on Java 27 and Spring Boot 4.2.1.

## 1. Why it matters / mental model

A cache is a second copy of data with its own lifecycle. Every cached value has three questions: how fresh must it be, how long may it live, and what happens when the cache is unavailable? Without answers, a cache turns into a source of stale reads, thundering herds, and failed requests when Redis has a bad minute.

```text
read path:
  request ──► Caffeine local cache ──hit──► return
                    │ miss
                    ▼
              Redis shared cache ──hit──► populate local ──► return
                    │ miss
                    ▼
           single-flight per key (one loader call for concurrent misses)
                    │
                    ├─ found: store with TTL + jitter in local and Redis
                    └─ missing: short negative TTL in local and Redis

write path:
  database transaction ──► update row + commit ──► invalidate local + Redis (after commit)
```

Learning outcomes:

- lay out local (in-process) and distributed (Redis) cache layers and their consistency roles;
- apply cache-aside reads, TTLs with jitter, and negative caching;
- collapse concurrent misses for one key with single-flight loading;
- invalidate local and shared caches after a committed write and reason about races;
- handle cache stampede, penetration, hot keys, and eviction;
- degrade safely when Redis is unavailable or partitioned;
- apply HTTP caching rules for `Cache-Control`, `ETag`, and `Vary`;
- instrument hit rate, load latency, evictions, and Redis health.

## 2. How it works (deep dive)

**Cache layers.** A local cache lives inside the JVM (Caffeine), avoids network hops, and is lost on restart. A shared cache (Redis) is reachable by all instances, survives one instance restarting, and adds a network round trip. A common design is two-level cache-aside: read local first, then Redis, then the database; write the value back into both layers on a miss. This reduces latency and Redis traffic while keeping data shared across instances.

**Cache-aside.** Redis describes cache-aside as checking the cache first, loading from the primary on a miss, then writing the value back with a TTL; writes update the primary and invalidate the cached key [Redis: Cache-aside use case](https://redis.io/docs/latest/develop/use-cases/cache-aside). The database remains the source of truth; the cache is disposable and can be rebuilt.

**TTL and jitter.** A TTL bounds staleness and lets Redis reclaim memory. If many keys share the same TTL or expire together, the next requests create a burst of database loads. Add a small random jitter to the TTL so related keys expire at different times. In the lab, the base TTL is 2000 ms and jitter adds up to 20%, so Redis sees a TTL between 2000 and 2400 ms, with the test allowing scheduling slack up to 2600 ms.

**Negative caching.** A miss for a nonexistent key can hit the database on every request (cache penetration). Cache a short-lived "missing" marker for a much smaller TTL than positive values. The lab stores `__missing__` with a 300 ms negative TTL in Redis and a local marker; repeated misses return empty without calling the source. Keep negative TTLs short so new rows become visible quickly.

**Stampede and single-flight.** Cache stampede occurs when a popular key expires and many concurrent requests all load from the source. In a single JVM, a per-key in-flight `CompletableFuture` map lets one caller load while others wait on the same future. Across instances, use a distributed lock or a Lua script, or serve stale-while-revalidate if the product allows it [Redis: Cache-aside use case](https://redis.io/docs/latest/develop/use-cases/cache-aside). Single-flight must remove the future when the load completes or fails so a failed load does not poison later callers; the lab's `whenComplete` removal covers both paths.

**Invalidation and races.** On update, write the database first and then invalidate the cache. Invalidating before commit creates a race: a concurrent reader can reload the old value after the invalidation but before the commit and cache it again. Registering eviction in the transaction's `afterCommit` callback reduces that window. Even after-commit invalidation is not a proof of linearizability: a reader that loaded the pre-commit value just before commit can still write it to the cache just after eviction. TTL bounds that stale entry, and versioned values or versioned keys make merges safer.

**Versioned values and keys.** Storing the entity version in the cached payload (`version|name`) lets readers detect an older cached copy. A versioned key includes the version (for example `catalog:p1:v3`), so a new version writes a fresh key instead of overwriting the old one; old keys expire by TTL. This avoids an update/read race on the same key at the cost of extra keys and cleanup.

**Eviction and hot keys.** Redis `maxmemory` sets the memory limit for cached data; eviction policies include LRU and LFU variants, and Redis's LRU is an approximation based on sampling keys [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/). Choose a policy that matches the access pattern: LRU for recency-heavy traffic, LFU for stable hot keys. Use TTLs on all cache entries, monitor eviction counts, and protect truly hot keys from cold data eviction by sizing memory and salting or splitting keys when one key becomes a bottleneck. Caffeine offers `maximumSize`, `expireAfterWrite`, and `expireAfterAccess` for local bounds [Caffeine Wiki: Eviction](https://github.com/ben-manes/caffeine/wiki/Eviction).

**Failure and partition.** Redis can be slow, restart, fail over, or become unreachable from one instance. Treat cache reads and writes as best effort: catch store exceptions, serve from local cache if possible, otherwise load from the source, and record the fallback. Never let a cache outage make an otherwise healthy read fail. After Redis recovers, normal cache-aside traffic rewrites keys; no warm-up is required.

**Spring Cache and Caffeine.** Spring's cache abstraction uses `Cache` and `CacheManager` and does not provide a store itself [Spring Framework: Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html). Declarative annotations include `@Cacheable` (populate), `@CacheEvict` (evict), `@CachePut` (update), and `@Caching`, with `condition`/`unless` expressions [Spring Framework: Annotation-based Caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html). Spring Boot auto-configures a `CacheManager`, supports Redis and Caffeine, and configures Caffeine with `spring.cache.cache-names` and `spring.cache.caffeine.spec` such as `maximumSize=500,expireAfterAccess=600s`; Redis TTLs are configured through `RedisCacheConfiguration.defaultCacheConfig().entryTtl(...)` [Spring Boot: Caching](https://docs.spring.io/spring-boot/4.2/reference/io/caching.html). Caffeine builds `LoadingCache` instances with a `CacheLoader` and exposes `recordStats()`, `Cache.stats()`, `hitRate()`, `evictionCount()`, and `averageLoadPenalty()` [Caffeine Wiki: Population](https://github.com/ben-manes/caffeine/wiki/Population) [Caffeine Wiki: Statistics](https://github.com/ben-manes/caffeine/wiki/Statistics).

**HTTP caching.** At the HTTP boundary, RFC 9111 defines `Cache-Control`, freshness lifetime calculation, stale-response rules, validation with `ETag`, and the `Vary` header for cache keys [RFC 9111](https://www.rfc-editor.org/rfc/rfc9111.html). HTTP caches also invalidate stored responses when a non-error response to an unsafe request passes through the cache. Keep HTTP caching and application caching aligned: an API response marked `private` belongs only in the client or browser cache, not a shared proxy; responses that depend on a tenant header need `Vary` or must be uncacheable.

**Metrics.** Track local cache hits, misses, load time, and evictions with Caffeine `CacheStats` [Caffeine Wiki: Statistics](https://github.com/ben-manes/caffeine/wiki/Statistics). Track Redis latency, errors, hit ratio, memory usage, and evicted keys. Watch the source load rate as the primary capacity signal: a cache that hides the source behind low hit rates will fail when the cache restarts.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Caffeine 3.3.1 / Redis 8.12.2)

The lab's caching package has explicit layers and a Spring Cache annotation path:

```text
bible.distributed.caching
  ProductEntity / ProductRepository      PostgreSQL source of truth with @Version
  ProductView                            id, name, version
  CatalogSource / JpaCatalogSource       source abstraction and JPA adapter
  CatalogCacheStore / RedisCatalogCacheStore   shared cache adapter around StringRedisTemplate
  CatalogCacheService                    two-level cache-aside, single flight, negative cache, TTL jitter
  CacheConfig / LocalCatalogQueryService @EnableCaching + CaffeineCacheManager + @Cacheable
```

`CatalogCacheService` reads local first, then Redis, then loads through a per-key future:

```java
public Optional<ProductView> find(String id) {
    String key = cacheKey(id);
    String localValue = local.getIfPresent(key);
    if (localValue != null) {
        return decode(localValue, id);
    }
    Optional<String> distributed = readDistributed(key);
    if (distributed.isPresent()) {
        String value = distributed.get();
        local.put(key, value);
        return decode(value, id);
    }
    CompletableFuture<Optional<ProductView>> future = inFlight.computeIfAbsent(id, missingId -> {
        CompletableFuture<Optional<ProductView>> created =
                CompletableFuture.supplyAsync(() -> load(missingId, key));
        created.whenComplete((result, failure) -> inFlight.remove(missingId, created));
        return created;
    });
    try {
        return future.get(5, TimeUnit.SECONDS);
    } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("interrupted while loading catalog item " + id, ex);
    } catch (ExecutionException ex) {
        if (ex.getCause() instanceof RuntimeException runtime) {
            throw runtime;
        }
        throw new IllegalStateException("catalog load failed for " + id, ex.getCause());
    } catch (java.util.concurrent.TimeoutException ex) {
        throw new IllegalStateException("catalog load timed out for " + id, ex);
    }
}
```

The loader stores either a positive value with TTL plus jitter or a short negative marker:

```java
private Optional<ProductView> load(String id, String key) {
    Optional<ProductView> found = source.find(id);
    if (found.isEmpty()) {
        local.put(key, MISSING);
        writeDistributed(key, MISSING, negativeTtlMillis);
        return Optional.empty();
    }
    ProductView view = found.get();
    String encoded = encode(view);
    local.put(key, encoded);
    long jitter = ThreadLocalRandom.current().nextLong(0, (long) (ttlMillis * MAX_JITTER_RATIO) + 1);
    writeDistributed(key, encoded, ttlMillis + jitter);
    return Optional.of(view);
}
```

Updates invalidate local immediately and shared cache after the transaction commits:

```java
@Transactional
public ProductView update(String id, String name) {
    if (name == null || name.isBlank()) {
        throw new IllegalArgumentException("name must not be blank");
    }
    ProductView updated = source.update(id, name);
    local.invalidate(cacheKey(id));
    evictAfterCommit(id);
    return updated;
}

private void evictAfterCommit(String id) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                evictDistributed(id);
            }
        });
    } else {
        evictDistributed(id);
    }
}
```

Redis access goes through a `StringRedisTemplate` adapter, which uses `StringRedisSerializer` so keys and values are human-readable [Spring Data Redis: RedisTemplate](https://docs.spring.io/spring-data/redis/reference/redis/template.html):

```java
@Override
public void put(String key, String value, Duration ttl) {
    redis.opsForValue().set(key, value, ttl);
}
```

A local Spring Cache path uses `@Cacheable` with a Caffeine manager:

```java
@Bean
CacheManager cacheManager() {
    CaffeineCacheManager manager = new CaffeineCacheManager();
    manager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(Duration.ofMinutes(5))
            .recordStats());
    return manager;
}

@Cacheable(cacheNames = "catalogLocal", key = "#id")
public Optional<ProductView> find(String id) {
    return products.findById(id)
            .map(product -> new ProductView(product.getId(), product.getName(), product.getVersion()));
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Spring cache annotations | `@Cacheable`, `@CacheEvict`, `@CachePut`, `@Caching` | Declarative population, eviction, and update [Spring Framework: Annotation-based Caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html) |
| Boot cache configuration | `spring.cache.cache-names`, `spring.cache.caffeine.spec`, `RedisCacheConfiguration.entryTtl` | Provider configuration through properties/customizers [Spring Boot: Caching](https://docs.spring.io/spring-boot/4.2/reference/io/caching.html) |
| Caffeine local cache | `maximumSize`, `expireAfterWrite`, `recordStats` | Bounded in-process cache and `CacheStats` [Caffeine Wiki: Eviction](https://github.com/ben-manes/caffeine/wiki/Eviction) [Statistics](https://github.com/ben-manes/caffeine/wiki/Statistics) |
| Caffeine version | 3.3.1 on Maven Central | Current release used by the lab [Caffeine Maven metadata](https://repo1.maven.org/maven2/com/github/ben-manes/caffeine/caffeine/maven-metadata.xml) |
| Redis template | `StringRedisTemplate.opsForValue().set(key, value, ttl)` | Human-readable keys/values with TTL [Spring Data Redis: RedisTemplate](https://docs.spring.io/spring-data/redis/reference/redis/template.html) |
| Redis eviction | `maxmemory`, LRU/LFU policies, TTL | Memory bounds and stale-entry expiry [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/) |
| Single-flight | `ConcurrentHashMap<String, CompletableFuture<...>>` | One loader call for concurrent misses in one JVM |
| HTTP caching | `Cache-Control`, `ETag`, `Vary` | Standard freshness, validation, and cache-key rules [RFC 9111](https://www.rfc-editor.org/rfc/rfc9111.html) |

## 5. Alternatives and trade-offs

- **Local cache vs shared Redis cache:** Caffeine is fast and avoids network calls but is per instance and disappears on restart; Redis is shared and durable across instances but adds latency, a failure dependency, and serialization cost. Two-level caching uses both and accepts the invalidation complexity.
- **Cache-aside vs read-through/write-through:** cache-aside keeps cache logic in the application and only loads on demand; read-through and write-through hide cache policy behind a cache abstraction but need careful implementation for TTL, eviction, and write errors. Cache-aside is the common default for Redis with a relational database [Redis: Cache-aside use case](https://redis.io/docs/latest/develop/use-cases/cache-aside).
- **TTL-only invalidation vs explicit invalidation:** TTL-only is simple and robust but can serve stale data up to the TTL; explicit invalidation reduces staleness but adds a write-path dependency and race windows. Use both: explicit invalidation on writes and a TTL as a safety bound.
- **Delete on write vs write-through on write:** deleting the cache key lets the next read load the current value; writing the new value directly requires the writer to know every cache representation and creates ordering races with concurrent readers. Delete-after-commit with TTL is simpler; versioned values help when cache-aside races occur.
- **Negative caching vs no negative cache:** negative caching protects the database from repeated misses for nonexistent keys, but delays visibility of newly created rows by the negative TTL. Keep the negative TTL short and evict the negative marker when a create succeeds.
- **Single-flight local vs distributed lock:** local single-flight is cheap and sufficient for one instance; a distributed lock or Lua script protects across instances but adds Redis lock complexity and failure handling. Start with local single-flight and add distributed coordination only when cross-instance load proves it is needed.
- **LRU vs LFU eviction:** LRU favors recent traffic and adapts to changing hot sets; LFU favors frequently accessed keys and protects stable hot keys from scans. Pick based on traffic shape and monitor evicted keys [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/).

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Read-heavy, tolerant of short staleness | Cache-aside + TTL + jitter | Infinite TTL without invalidation |
| Must read own write immediately | Database read, versioned response, or primary read | Random replica/cache read |
| Repeated misses for missing ID | Short negative cache | Negative cache with long TTL |
| Popular key expiring under load | Single-flight, stale-while-revalidate, or distributed lock | All callers loading at once |
| Update/delete path | Update DB, then evict local + shared after commit | Evicting before commit only |
| Redis unavailable | Serve local/source and record fallback | Failing reads because cache is down |
| Provider API response | `Cache-Control`, `ETag`, `Vary` per RFC 9111 | Shared caching of private tenant data |
| Cache memory pressure | `maxmemory` + appropriate eviction policy + TTL | No bound on memory or expired keys |

## 7. Production checklist

- [ ] Every cache entry has a TTL; related keys add jitter.
- [ ] Local cache has a maximum size and time-based expiry.
- [ ] Negative caching uses a short TTL and is cleared when the entity is created.
- [ ] Concurrent misses for hot keys collapse with single-flight or distributed coordination.
- [ ] Updates mutate the source of truth, then invalidate local and shared caches after commit.
- [ ] Cache reads/writes treat Redis failures as best effort and fall back to the source.
- [ ] Redis `maxmemory` and eviction policy match the workload; eviction and memory are monitored.
- [ ] HTTP cache headers use `Cache-Control`, `ETag`, and `Vary` correctly; private data is not cached by shared proxies.
- [ ] Metrics show local hit rate, Redis hit rate/errors/latency, source load rate, and evictions.
- [ ] Load tests cover cache restart, Redis failover, hot-key expiry, and cold-start warm-up.

## 8. Pitfalls

1. **No TTL:** stale data lives forever and Redis memory grows without recovery; set TTLs on every entry [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/).
2. **Synchronized expiry:** identical TTLs expire together and trigger a stampede; add jitter.
3. **Invalidating before commit:** a reader can reload and cache the old value before the transaction commits; invalidate after commit.
4. **Cache outage breaks reads:** an unhandled Redis exception makes a healthy service unavailable; catch store failures and fall back [Redis: Cache-aside use case](https://redis.io/docs/latest/develop/use-cases/cache-aside).
5. **Unbounded local cache:** Caffeine without `maximumSize` or expiry grows with cardinality; bound both size and time [Caffeine Wiki: Eviction](https://github.com/ben-manes/caffeine/wiki/Eviction).
6. **Broken single-flight cleanup:** a failed load that stays in the in-flight map causes every later caller to see the same failure; remove the future in `whenComplete`.
7. **Negative cache hiding new data:** a long negative TTL makes newly created rows invisible; keep it short and evict on create.
8. **Caching private HTTP responses in shared caches:** missing `private` or `Vary` headers can leak tenant data or serve the wrong representation [RFC 9111](https://www.rfc-editor.org/rfc/rfc9111.html).
9. **Silent network serialization:** using a default serializer can make Redis values unreadable or tied to Java class versions; choose an explicit serializer such as `StringRedisSerializer` for string caches [Spring Data Redis: RedisTemplate](https://docs.spring.io/spring-data/redis/reference/redis/template.html).

## 9. Verified example

Path: `code/java-distributed-systems/` — run `./gradlew --no-daemon test build`.

- `CachingIntegrationTest` (5 tests, PostgreSQL 19.0 and Redis 8.12.2 via Testcontainers): a local Caffeine hit serves a second read after the Redis key is deleted; a miss writes `"0|Distributed Systems"` to Redis with a TTL between 1500 and 2600 ms for a 2000 ms base TTL plus up to 20% jitter; a fresh `CatalogCacheService` with an empty local cache reads the value from Redis; `update` increments the JPA `@Version` to 1, evicts local and Redis after commit, and the next read reloads `"1|New Name"`; `@Cacheable("catalogLocal")` serves a repeated read from Caffeine after the database row is deleted.
- `CatalogCacheUnitTest` (4 tests): 8 concurrent misses for one hot key collapse into 1 source load and 1 store write; a missing key uses a 100 ms negative TTL and the `__missing__` marker; a failing Redis store falls back to source and local cache and keeps serving after an update; a failed load is removed from the in-flight map so the next call retries.
- Classes: `CatalogCacheService`, `RedisCatalogCacheStore`, `JpaCatalogSource`, `CacheConfig`, `LocalCatalogQueryService`; the module passes 40 tests in total.

## 10. Self-check

1. Why does a local cache hit avoid Redis, and what does that imply for invalidation?
2. What problem does TTL jitter solve?
3. How does single-flight stop a cache stampede in one JVM, and what removes a failed future?
4. Why should cache eviction happen after the database transaction commits?
5. How does negative caching protect the source, and what is its main risk?
6. What does the app do when Redis is unavailable?
7. Which HTTP headers control shared cache freshness, validation, and cache keys?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1.1: Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html) | official | `Cache` and `CacheManager` abstraction | 2026-12-23 |
| 2 | [Spring Framework 7.1.1: Annotation-based Caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html) | official | `@Cacheable`, `@CacheEvict`, `@CachePut` | 2026-12-23 |
| 3 | [Spring Boot 4.2: Caching](https://docs.spring.io/spring-boot/4.2/reference/io/caching.html) | official | Auto-configured cache manager, Caffeine/Redis settings | 2026-12-23 |
| 4 | [Caffeine Wiki: Eviction](https://github.com/ben-manes/caffeine/wiki/Eviction) | official | Size and time eviction | 2026-12-23 |
| 5 | [Caffeine Wiki: Population](https://github.com/ben-manes/caffeine/wiki/Population) | official | `LoadingCache` and `CacheLoader` | 2026-12-23 |
| 6 | [Caffeine Wiki: Statistics](https://github.com/ben-manes/caffeine/wiki/Statistics) | official | `recordStats`, `CacheStats` metrics | 2026-12-23 |
| 7 | [Caffeine Maven metadata](https://repo1.maven.org/maven2/com/github/ben-manes/caffeine/caffeine/maven-metadata.xml) | official | Caffeine 3.3.1 | 2026-12-23 |
| 8 | [Spring Data Redis: RedisTemplate](https://docs.spring.io/spring-data/redis/reference/redis/template.html) | official | `StringRedisTemplate` / serializer behavior | 2026-12-23 |
| 9 | [Redis Docs: Key eviction](https://redis.io/docs/latest/develop/reference/eviction/) | official | `maxmemory`, LRU/LFU policies | 2026-12-23 |
| 10 | [Redis Docs: Cache-aside use case](https://redis.io/docs/latest/develop/use-cases/cache-aside) | official | Cache-aside flow, TTL, invalidation, stampede | 2026-12-23 |
| 11 | [RFC 9111: HTTP Caching](https://www.rfc-editor.org/rfc/rfc9111.html) | official | `Cache-Control`, freshness, `ETag`, `Vary`, invalidation | 2026-12-23 |
| 12 | `sources/excerpts/10-distributed-caching.md` | internal | Packet excerpts, book locators, lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-distributed-systems/`), and verification record.
