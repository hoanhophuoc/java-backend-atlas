---
id: packet.10.distributed-caching
chapter: 10.distributed-caching
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", caffeine: "3.3.1", redis: "8.12.2" }
status: complete
---

# Research Packet: Distributed Caching and Invalidation

## Official excerpts (accessed 2026-12-23)

- Spring Framework 7.1.1: Cache Abstraction — https://docs.spring.io/spring-framework/reference/integration/cache.html
  - Spring's cache abstraction applies caching to Java methods through the `Cache` and `CacheManager` interfaces; it does not provide an actual store and integrates with cache providers.
- Spring Framework 7.1.1: Declarative Annotation-based Caching — https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html
  - `@Cacheable` triggers cache population; `@CacheEvict` triggers eviction; `@CachePut` updates the cache without interfering with method execution; `@Caching` regroups multiple operations.
  - Caching can be conditional with `condition` and `unless` SpEL expressions.
- Spring Boot 4.2: Caching — https://docs.spring.io/spring-boot/4.2/reference/io/caching.html
  - Boot auto-configures a `CacheManager` (or uses a user-defined bean); supported providers include Redis and Caffeine, and `spring.cache.type` can force a provider.
  - `spring.cache.cache-names` and `spring.cache.caffeine.spec=maximumSize=500,expireAfterAccess=600s` configure Caffeine caches; `RedisCacheConfiguration.defaultCacheConfig().entryTtl(...)` configures Redis cache TTLs.
- Caffeine Wiki: Eviction — https://github.com/ben-manes/caffeine/wiki/Eviction
  - Caffeine builds caches with `maximumSize(...)` for size-based eviction and `expireAfterWrite(...)` / `expireAfterAccess(...)` for time-based eviction.
- Caffeine Wiki: Population — https://github.com/ben-manes/caffeine/wiki/Population
  - A `LoadingCache` is a `Cache` with an attached `CacheLoader`; `getAll(keys)` supports bulk lookup and uses the loader for absent keys.
- Caffeine Wiki: Statistics — https://github.com/ben-manes/caffeine/wiki/Statistics
  - `Caffeine.newBuilder().recordStats()` enables statistics; `Cache.stats()` returns `CacheStats` with `hitRate()`, `evictionCount()`, and `averageLoadPenalty()`.
- Caffeine Maven metadata — https://repo1.maven.org/maven2/com/github/ben-manes/caffeine/caffeine/maven-metadata.xml
  - Maven Central lists 3.3.1 as the latest release; the lab uses Caffeine 3.3.1.
- Spring Data Redis: Working with Objects through RedisTemplate — https://docs.spring.io/spring-data/redis/reference/redis/template.html
  - `StringRedisTemplate` is bound to String keys and values and uses `StringRedisSerializer` underneath, so stored keys and values are human-readable.
- Redis Docs: Key eviction — https://redis.io/docs/latest/develop/reference/eviction/
  - `maxmemory` specifies the maximum memory for cached data; eviction policies include LRU and LFU variants; Redis uses an approximation of LRU by sampling keys rather than exact LRU computation.
  - Redis keys can expire through TTL; Spring Data Redis `opsForValue().set(key, value, ttl)` stores a value with a timeout.
- RFC 9111: HTTP Caching — https://www.rfc-editor.org/rfc/rfc9111.html
  - HTTP caches use `Cache-Control` request and response directives, calculate freshness lifetime, serve stale responses only under allowed conditions, validate with `ETag`/validators, and key stored responses with `Vary`.
  - Stored responses are invalidated when a non-error response to an unsafe request passes through the cache (Section 4.4).
- Redis Docs and packet `04-redis-8-caching-patterns`: Redis cache-aside use case — https://redis.io/docs/latest/develop/use-cases/cache-aside
  - Cache-aside reads Redis first, loads from the primary on a miss, then writes back with a TTL; invalidation deletes the key on update; cache stampede under concurrent misses is mitigated with a mutex/Lua script or single-flight refresh.

## Books (in-scope locators)

- *Designing Data-Intensive Applications* 2e: caching, materialized views, invalidation, and consistency trade-offs.
- *Understanding Distributed Systems* 2e: caching layers, CDNs, cache coherence, and failure fallbacks.
- *Release It!* 2e: cache failure modes, stale data, and protecting the origin.
- *Redis in Action* / Redis official docs: cache-aside, TTL, eviction, and single-flight patterns.

## Lab evidence (`code/java-distributed-systems/`, 2026-12-23)

- `caching.CachingIntegrationTest` (5 tests, PostgreSQL 19.0 and Redis 8.12.2 via Testcontainers):
  - a Caffeine local hit serves the second read even after the Redis entry is deleted; cache stats record a hit;
  - a miss loads from JPA, stores `"0|name"` in Redis, and sets a TTL between 1500 and 2600 ms when base TTL is 2000 ms plus up to 20% jitter;
  - a fresh `CatalogCacheService` instance with an empty local cache reads the value from Redis;
  - `update` increments the JPA `@Version` to 1, invalidates local and Redis entries (after transaction commit), and the next read reloads `"1|New Name"`;
  - `@Cacheable("catalogLocal")` on `LocalCatalogQueryService` serves a repeated read from Caffeine after the database row is deleted.
- `caching.CatalogCacheUnitTest` (4 tests): 8 concurrent misses for one hot key collapse to one source load and one store write; negative caching uses the 100 ms negative TTL and `__missing__` marker; a failing Redis store falls back to source and local cache and keeps serving after update; a failed load is removed from the in-flight map so the next call retries.
- Lab classes: `CatalogCacheService` (two-level cache-aside with single flight, negative cache, TTL jitter, after-commit eviction), `RedisCatalogCacheStore` (`StringRedisTemplate` with TTL), `CatalogCacheStore`, `JpaCatalogSource`, `CacheConfig` (`CaffeineCacheManager`).
