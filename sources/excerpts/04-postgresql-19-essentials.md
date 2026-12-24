---
id: packet.04.postgresql-19-essentials
chapter: 04.postgresql-19-essentials
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", postgresql: "19.0", gradle: "9.9.4" }
status: complete
---

# Research Packet: PostgreSQL 19 Essentials and New Features

## Official excerpts (accessed 2026-12-23)

- PostgreSQL 19.0 release notes — https://www.postgresql.org/docs/release/19.0 (release date 2026-11-19)
  - New `REPACK` command reclaims disk space and reorganizes table contents; `REPACK (CONCURRENTLY)` avoids blocking reads and writes.
  - `pg_plan_advice` extension controls planner decisions; `pg_stash_advice` applies plan advice automatically.
  - Logical replication of sequence values, `WAIT` command for read-your-writes on standbys, parallel autovacuum of table indexes, and autovacuum prioritization scoring.
  - New monitoring views include `pg_stat_lock`, `pg_stat_recovery`, and `pg_stat_autovacuum_scores`.
- PostgreSQL 19 docs, JSON Types — https://www.postgresql.org/docs/19/datatype-json.html
  - PostgreSQL offers `json` and `jsonb`; `jsonb` does not preserve whitespace/key order/duplicate keys and supports containment (`@>`) and GIN indexes.
- PostgreSQL 19 docs, UUID Type — https://www.postgresql.org/docs/19/datatype-uuid.html
  - `uuid` stores RFC 9562 UUIDs; PostgreSQL provides native generation for UUIDv4 and UUIDv7.
- Spring Boot 4.2 reference, SQL Databases — https://docs.spring.io/spring-boot/4.2/reference/data/sql.html
  - `spring-boot-starter-jdbc`/`data-jpa` include HikariCP; `spring.datasource.*` configures connections and `spring.datasource.hikari.*` tunes the pool.
- Lab evidence (`code/java-data-stores/`, 2026-12-23): PostgreSQL 19.0 container reports version 19, Hikari pool max size 4, identity column, `uuidv7()`, JSONB containment, timestamptz round-trip, unique/check constraints, rollback.

## Open questions

- None blocking. PostgreSQL 19 features not exercised by the lab (REPACK, pg_plan_advice) are cited from release notes as current capabilities.
