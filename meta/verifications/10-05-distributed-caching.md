---
chapter: 10.distributed-caching
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Distributed Caching and Invalidation

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Spring cache annotations `@Cacheable` (populate), `@CacheEvict` (evict), `@CachePut` (update), and `@Caching` (group), with `condition`/`unless` expressions. | Spring Framework 7.1.1: Annotation-based Caching | yes |
| 2 | Spring Boot auto-configures a `CacheManager`, supports Redis and Caffeine, configures `spring.cache.cache-names`, uses `spring.cache.caffeine.spec=maximumSize=500,expireAfterAccess=600s` in its example, and configures Redis TTL with `RedisCacheConfiguration.defaultCacheConfig().entryTtl(...)`. | Spring Boot 4.2: Caching | yes |
| 3 | Caffeine wiki documents `maximumSize`, `expireAfterWrite`/`expireAfterAccess`, `LoadingCache`/`CacheLoader`/`getAll`, `recordStats()`, and `CacheStats` (`hitRate`, `evictionCount`, `averageLoadPenalty`). | Caffeine Wiki: Eviction, Population, Statistics | yes |
| 4 | Caffeine 3.3.1 is the latest Maven Central release; the lab uses 3.3.1. | Caffeine Maven metadata; build file | yes |
| 5 | `StringRedisTemplate` uses `StringRedisSerializer`, making keys and values human-readable. | Spring Data Redis: RedisTemplate | yes |
| 6 | Redis `maxmemory` bounds cache memory; eviction policies include LRU and LFU variants; Redis approximates LRU by sampling keys. | Redis Docs: Key eviction | yes |
| 7 | Cache-aside reads cache first, loads the primary on a miss, writes back with a TTL, and invalidates on update; stampede mitigation includes Lua/mutex or other coordination. | Redis Docs: Cache-aside use case | yes |
| 8 | RFC 9111 defines `Cache-Control`, freshness lifetime, stale rules, `ETag` validation, `Vary` cache keys, and invalidation on non-error responses to unsafe requests. | RFC 9111: HTTP Caching | yes |
| 9 | Lab `CachingIntegrationTest` (5 tests) and `CatalogCacheUnitTest` (4 tests) cover local hit, Redis miss with TTL jitter, fresh-instance Redis read, after-commit invalidation, `@Cacheable`, single-flight, negative cache, Redis failure fallback, and failed-load cleanup. | Local `code/java-distributed-systems/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-distributed-systems` — 40 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS. No factual corrections were required. The verifier noted that newer Redis releases add more eviction policies beyond LRU/LFU; the chapter says policies "include LRU and LFU variants," which remains accurate. The Spring Data Redis serializer behavior, Caffeine statistics API, RFC 9111 validation/Vary/invalidation rules, and cache-aside use-case statements were confirmed against official pages.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
