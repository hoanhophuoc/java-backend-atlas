# Data Stores — Volume README

Books: PostgreSQL 14 Internals, Just Use Postgres (2026), SQL Performance Explained, High Performance MySQL, Relevant Search, Elasticsearch in Action 2e, SQL Antipatterns. PG 19, Redis 8.12, MongoDB 9: official docs.

Site overview: [`index.md`](index.md)

## Chapters

| # | Chapter | ID | Level | Status |
|---:|---|---|---|---|
| 1 | [PostgreSQL 19 Essentials and New Features](01-postgresql-19-essentials.md) | `04.postgresql-19-essentials` | middle | verified |
| 2 | [Indexing and EXPLAIN Analysis](02-postgresql-indexing-and-explain.md) | `04.postgresql-indexing-and-explain` | senior | verified |
| 3 | [Transactions, MVCC, and Vacuum](03-postgresql-mvcc-and-vacuum.md) | `04.postgresql-mvcc-and-vacuum` | senior | verified |
| 4 | [Redis 8.12 Caching Patterns](04-redis-8-caching-patterns.md) | `04.redis-8-caching-patterns` | middle | verified |
| 5 | [MongoDB 9 Essentials and the Java Driver](05-mongodb-9-essentials.md) | `04.mongodb-9-essentials` | middle | verified |
| 6 | [SQL vs NoSQL Decision Guide](06-sql-vs-nosql-decision-guide.md) | `04.sql-vs-nosql-decision-guide` | senior | verified |

Lab: [`code/java-data-stores/`](../../code/java-data-stores/) — Java 27, Spring Boot 4.2.1, PostgreSQL 19.0, Redis 8.12.2, MongoDB 9.0.9 via Testcontainers; 21 tests.

Authoring workflow: `meta/authoring-protocol.md`. Live status: `meta/STATE.md`.
