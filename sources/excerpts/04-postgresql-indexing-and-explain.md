---
id: packet.04.postgresql-indexing-and-explain
chapter: 04.postgresql-indexing-and-explain
created: 2026-12-23
updated: 2026-12-23
versions: { postgresql: "19.0", java: "27", spring_boot: "4.2.1" }
status: complete
---

# Research Packet: Indexing and EXPLAIN Analysis

## Official excerpts (accessed 2026-12-23)

- PostgreSQL 19 docs, Using EXPLAIN — https://www.postgresql.org/docs/19/using-explain.html
  - `EXPLAIN` shows the plan tree with planner cost estimates; `ANALYZE` executes the query and shows actual row counts and run times.
  - `BUFFERS` shows buffer hits/reads/dirtied/written; `ANALYZE` implicitly enables `BUFFERS`.
  - `EXPLAIN ANALYZE UPDATE` can be run inside `BEGIN; ... ROLLBACK;` to avoid persisting changes.
- PostgreSQL 19 docs, CREATE INDEX — https://www.postgresql.org/docs/19/sql-createindex.html
  - Supports `USING method`, expressions, `INCLUDE`, partial `WHERE`, `CONCURRENTLY`; indexes improve reads but inappropriate indexes slow writes.
- PostgreSQL 19 docs, JSON Types — https://www.postgresql.org/docs/19/datatype-json.html
  - GIN indexes support `jsonb` key-existence, containment (`@>`), and `jsonpath` operators; `jsonb_path_ops` supports `@>`, `@?`, `@@`.
- PostgreSQL 19 docs, ANALYZE — https://www.postgresql.org/docs/19/sql-analyze.html
  - Collects table statistics into `pg_statistic` for the query planner.

## Lab evidence (`code/java-data-stores/`, 2026-12-23)

- `PostgresIndexingTest` seeds 100,000 `orders` rows and captures `EXPLAIN (FORMAT JSON)` before/after:
  - composite index `(customer_id, status, created_at desc)` replaces sequential scan for a selective customer/status/order query;
  - partial index for `status = 'OPEN'` serves the small open subset;
  - expression index `(lower(status), created_at desc)` matches `lower(status)` predicate;
  - GIN index on `payload` serves `payload @> '{"vip": true}'` with Bitmap Index Scan.

## Open questions

- None blocking.
