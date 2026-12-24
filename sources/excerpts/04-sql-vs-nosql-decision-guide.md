---
id: packet.04.sql-vs-nosql-decision-guide
chapter: 04.sql-vs-nosql-decision-guide
created: 2026-12-23
updated: 2026-12-23
versions: { postgresql: "19.0", redis: "8.12.2", mongodb: "9.0.9", java: "27", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: SQL vs NoSQL Decision Guide

## Official excerpts (accessed 2026-12-23)

- PostgreSQL 19 JSON Types — https://www.postgresql.org/docs/19/datatype-json.html
  - `jsonb` supports containment queries and GIN indexes inside a relational database; JSON types coexist with SQL constraints/transactions.
- MongoDB Data Modeling — https://www.mongodb.com/docs/manual/data-modeling/
  - Flexible schema and access-pattern-driven modeling; embed vs reference decision; schema validation available.
- MongoDB Transactions — https://www.mongodb.com/docs/manual/core/transactions/
  - Multi-document transactions use configured read/write concern; each operation must pass the session; transactions have overhead and consistency trade-offs.
- Redis cache-aside use case — https://redis.io/docs/latest/develop/use-cases/cache-aside
  - Redis is used as a TTL-bounded cache in front of a primary database; cache stampede and invalidation are core design concerns.
- Redis eviction docs — https://redis.io/docs/latest/develop/reference/eviction/
  - `maxmemory` and eviction policies manage cache capacity; `noeviction` returns errors on writes when full.
- MongoDB indexes docs — https://www.mongodb.com/docs/manual/indexes/
  - Indexes reduce scanned documents but add write cost; plan queries and measure.
- Spring Boot 4.2 SQL Databases — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - Spring Boot configures JDBC/JPA DataSource and HikariCP; SQL and document/cache stores can be integrated through their starters/drivers.

## Lab evidence (`code/java-data-stores/`, 2026-12-23)

- Same lab holds a catalog-style slice on PostgreSQL 19 (`PostgresEssentialsTest` JSONB/constraints; `PostgresIndexingTest` EXPLAIN index evidence; `PostgresMvccTest` isolation/vacuum), Redis 8.12.2 (`RedisCachingTest` cache-aside/TTL/single-flight), and MongoDB 9.0.9 (`MongoDbTest` schema validation/indexes/aggregation/bulk/transactions). 21 tests pass.

## Open questions

- None blocking. Search engines, columnar analytics, and graph databases are covered as decision-guide alternatives from general data-store characteristics; no lab module for those stores in this volume.
