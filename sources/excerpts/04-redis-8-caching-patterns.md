---
id: packet.04.redis-8-caching-patterns
chapter: 04.redis-8-caching-patterns
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", redis: "8.12.2" }
status: complete
---

# Research Packet: Redis 8.12 Caching Patterns

## Official excerpts (accessed 2026-12-23)

- Redis cache-aside use case — https://redis.io/docs/latest/develop/use-cases/cache-aside
  - Cache-aside stores each entity under a key such as `cache:{entity}:{id}` with a TTL; reads check Redis, fall back to the primary on a miss, then write back.
  - `GET`/`SET` with `EX`/`PX` TTL bound staleness; `DEL` on write invalidates. Hashes and Redis JSON support structured/partial updates.
  - Cache stampede happens when a popular key expires under high concurrency; mitigations include Lua scripts/mutexes or probabilistic early refresh.
  - `TTL` monitors remaining staleness.
- Redis 8.12 release docs — https://redis.io/docs/latest/develop/whats-new/8-12/
  - Adds compressed bitmaps, set member expiration (`SEXPIRE`, `SPEXPIRE`, `STTL`, etc.), sorted-set moves (`ZMOVE`, `BZMOVE`), and `BLESS` eviction protection.
- Redis key eviction docs — https://redis.io/docs/latest/develop/reference/eviction/
  - `maxmemory` sets cache memory limit; `maxmemory-policy` selects `noeviction`, `allkeys-lru`, `allkeys-lfu`, `volatile-*`, and others.
  - Redis 8.12 `BLESS SET key NO-EVICT` protects keys from eviction; writes continue until memory exceeds 1.25x `maxmemory` before out-of-memory errors.
- Spring Data Redis reference, RedisTemplate — https://docs.spring.io/spring-data/redis/reference/redis/template.html
  - `RedisTemplate` defaults to Java serialization; `StringRedisSerializer` and JSON serializers are available. `RedisJsonTemplate` supports Redis JSON.
- Spring Boot 4.2 reference, NoSQL/Redis auto-configuration — Spring Data Redis via `spring-boot-starter-data-redis` with `spring.data.redis.*` properties.

## Lab evidence (`code/java-data-stores/`, 2026-12-23)

- `RedisCachingTest` against Redis 8.12.2:
  - cache-aside loads once and serves second read from Redis with positive TTL;
  - 1-second TTL expires entry and next read reloads (load count 2);
  - `updateSku` evicts key and next read loads new value;
  - 8 concurrent misses for one hot key collapse to 1 load via in-flight single-flight;
  - failing cache store falls back to the source loader.
- Spring Boot 4.2.1 auto-configures `StringRedisTemplate`; `RedisCacheStore` uses `opsForValue().set(key, value, ttl)`.

## Open questions

- None blocking. Distributed single-flight/Lua locking and Redis Cluster failover are described in prose; lab tests single-instance Redis.
