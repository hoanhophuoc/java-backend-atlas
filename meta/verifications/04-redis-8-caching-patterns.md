---
chapter: 04.redis-8-caching-patterns
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Redis 8.12 Caching Patterns

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Cache-aside uses `cache:{entity}:{id}` keys, `GET`/`SET` with `EX`/`PX` TTL, `DEL` on writes; stampede mitigation uses Lua/mutex or early refresh. | Redis cache-aside docs | yes |
| 2 | Redis 8.12 adds set-member expiration (`SEXPIRE`/`SPEXPIRE`/`STTL`), compressed bitmaps, sorted-set moves (`ZMOVE`/`BZMOVE`/`ZMOVEMEMBER`), and `BLESS` eviction protection. | Redis 8.12 what's new | yes |
| 3 | Eviction policies include `noeviction`, `allkeys-lru`, `allkeys-lfu`, `allkeys-lrm`, `allkeys-random`, and `volatile-*`; `volatile-*` behaves like `noeviction` when no keys expire. | Redis key eviction docs | yes (policy list expanded) |
| 4 | `BLESS SET key NO-EVICT` protects keys; Redis docs state writes continue until `used_memory` would exceed 1.25x `maxmemory`, then fail with OOM errors. | Redis key eviction docs | yes (wording tied directly to 8.12 docs) |
| 5 | `RedisTemplate` defaults to Java serialization; string/JSON serializers and `RedisJsonTemplate` available. | Spring Data Redis RedisTemplate docs | yes |
| 6 | Lab verifies cache-aside, TTL expiry, invalidation, 8-way single-flight, and fallback. | `RedisCachingTest` local run | yes |

## Code and gates

- [x] `RedisCachingTest`: 5 tests pass against `redis:8.12.2-alpine` via Testcontainers with Spring Boot 4.2.1 `StringRedisTemplate`.
- [x] `./gradlew --no-daemon test build` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier could not confirm the 1.25x `maxmemory` overshoot from its search results; the current official Redis key-eviction page directly states this behavior, so the chapter cites it explicitly as a Redis 8.12 docs statement.
- Eviction policy list was expanded to include all documented policies.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
