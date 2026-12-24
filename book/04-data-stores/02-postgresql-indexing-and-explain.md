---
id: 04.postgresql-indexing-and-explain
title: Indexing and EXPLAIN Analysis
part: 04-data-stores
chapter: 2
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  postgresql: "19.0"
  java: "27"
  spring-boot: "4.2.1"
  gradle: "9.9.4"
sources:
  - id: postgresql-19-using-explain
    type: official
    locator: "PostgreSQL 19 Documentation: Using EXPLAIN"
    url: "https://www.postgresql.org/docs/19/using-explain.html"
  - id: postgresql-19-create-index
    type: official
    locator: "PostgreSQL 19 Documentation: CREATE INDEX"
    url: "https://www.postgresql.org/docs/19/sql-createindex.html"
  - id: postgresql-19-json-types
    type: official
    locator: "PostgreSQL 19 Documentation: JSON Types (jsonb indexing)"
    url: "https://www.postgresql.org/docs/19/datatype-json.html"
  - id: postgresql-19-analyze
    type: official
    locator: "PostgreSQL 19 Documentation: ANALYZE"
    url: "https://www.postgresql.org/docs/19/sql-analyze.html"
  - id: packet-04-postgresql-indexing-and-explain
    type: internal
    locator: "sources/excerpts/04-postgresql-indexing-and-explain.md"
prerequisites:
  - 04.postgresql-19-essentials
related:
  - 04.postgresql-mvcc-and-vacuum
tags:
  - postgresql
  - sql
  - performance
---

# Indexing and EXPLAIN Analysis

> **TL;DR.** Read plans from actual data, not guesses. `EXPLAIN` shows planner estimates; `EXPLAIN (ANALYZE, BUFFERS)` executes the statement and shows real rows, time, and buffer traffic. Match index shape to predicates and ordering: composite B-tree for equality/range/sort prefixes, partial indexes for small hot subsets, expression indexes for matching expressions, and GIN for JSONB containment. Every index adds write cost.

## 1. Why it matters / mental model

The planner estimates cost from statistics, selectivity, access paths, and join options. A missing index causes sequential scans; a wrong composite order or an expression mismatch leaves a good index unused. The workflow is:

```text
slow query -> EXPLAIN (estimate) -> EXPLAIN (ANALYZE, BUFFERS) -> fix stats/query/index -> verify plan + buffers
```

`EXPLAIN` shows one line per node with planner cost estimates [Using EXPLAIN](https://www.postgresql.org/docs/19/using-explain.html). `ANALYZE` runs the query and adds actual rows/time; `BUFFERS` adds hits, reads, dirtied, and written blocks, and is enabled implicitly by `ANALYZE` [Using EXPLAIN](https://www.postgresql.org/docs/19/using-explain.html).

## 2. How it works (deep dive)

**Statistics:** `ANALYZE` samples table contents and stores statistics in `pg_statistic` for the planner [ANALYZE](https://www.postgresql.org/docs/19/sql-analyze.html). Run it after bulk load or large data changes; stale stats cause bad row estimates and bad join choices.

**Index types:**

- **B-tree:** equality, range, and ordered results; composite indexes help when predicates use leading columns and estimated order matches.
- **GIN:** inverted indexes for composite values such as JSONB containment (`@>`), key existence, and `jsonpath` operators [JSON Types](https://www.postgresql.org/docs/19/datatype-json.html).
- **GiST/BRIN/hash:** available index methods for specialized data and operator classes; choose by operator support and data distribution.

**Index shapes** from `CREATE INDEX` [CREATE INDEX](https://www.postgresql.org/docs/19/sql-createindex.html):

- **Composite:** `(customer_id, status, created_at desc)` supports equality on leading columns plus ordering.
- **Partial:** `WHERE status = 'OPEN'` indexes only the small hot subset.
- **Expression:** `(lower(status), created_at desc)` matches `WHERE lower(status) = 'open'`; a plain index on `status` does not match that expression.
- **Covering:** `INCLUDE (columns)` can enable index-only scans when visibility map conditions are met.
- **Concurrent creation:** `CREATE INDEX CONCURRENTLY` avoids blocking writes on production tables, with trade-offs in duration and failure cleanup.

`EXPLAIN ANALYZE` executes the statement. For writes in production, run it inside `BEGIN; EXPLAIN ANALYZE UPDATE ...; ROLLBACK;` to inspect plans while rolling back transactional table changes; external side effects are outside that rollback [Using EXPLAIN](https://www.postgresql.org/docs/19/using-explain.html). Read actual rows vs estimated rows, loops, `Rows Removed by Filter`, `Buffers`, and `Execution Time`; a plan that looks cheap by cost can still read many buffers.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / PostgreSQL 19.0)

The lab seeds 100,000 `orders` rows and captures JSON plans through `JdbcClient`:

```java
private String explain(String query) {
    return jdbc.sql("explain (format json) " + query)
            .query(String.class)
            .single();
}
```

Composite index for a selective customer/status query:

```sql
create index idx_orders_customer_status_created
on orders (customer_id, status, created_at desc);
analyze orders;
```

Partial, expression, and GIN indexes:

```sql
create index idx_orders_open
on orders (created_at desc) where status = 'OPEN';

create index idx_orders_lower_status_created
on orders (lower(status), created_at desc);

create index idx_orders_payload_gin
on orders using gin (payload);
```

Before creating each index, the lab asserts the JSON plan contains `Seq Scan`; after creation and `ANALYZE`, it asserts the plan uses the named index and no sequential scan. For JSONB, the GIN plan shows `Bitmap Index Scan` on `idx_orders_payload_gin`.

## 4. Latest capabilities in the pinned version (current APIs only)

- PostgreSQL 19.0 planner/executor and `EXPLAIN` options including `ANALYZE`, `BUFFERS`, `FORMAT JSON`, `MEMORY`, `WAL`, and `IO` [EXPLAIN](https://www.postgresql.org/docs/19/using-explain.html).
- `CREATE INDEX` support for expressions, partial predicates, `INCLUDE`, and `CONCURRENTLY` [CREATE INDEX](https://www.postgresql.org/docs/19/sql-createindex.html).
- JSONB GIN operator classes `jsonb_ops` and `jsonb_path_ops` [JSON Types](https://www.postgresql.org/docs/19/datatype-json.html).
- PostgreSQL 19 `pg_plan_advice`/`pg_stash_advice` for targeted planner control [Release Notes](https://www.postgresql.org/docs/release/19.0).

## 5. Alternatives and trade-offs

- **Composite vs separate indexes:** a composite index can serve multiple predicates and ordering but only with matching leading columns; separate indexes may need bitmap combination and more write cost.
- **Partial vs full index:** partial indexes shrink size and write cost for hot subsets but only help queries whose predicate matches the index predicate.
- **Expression index vs query rewrite:** expression indexes match a specific expression; rewriting the query to a searchable normalized form may be simpler and reusable.
- **GIN vs B-tree for JSONB:** GIN handles containment/key operators; B-tree is not a general JSONB search index.
- **Index vs query change:** returning fewer rows, better pagination, or denormalized read models can beat adding indexes.
- **When not to add an index:** small tables, low-selectivity predicates returning most rows, and write-heavy tables where index maintenance dominates.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Equality/range plus order on high-selectivity columns | B-tree, composite order matches predicate and sort | Indexing every column |
| JSONB containment/key search | GIN with the matching operator class | B-tree on whole JSONB |
| Small frequently queried subset | Partial index with matching `WHERE` | Full index when subset is tiny |
| Case-insensitive predicate | Expression index on `lower(col)` or normalized column | `lower(col)` with only a plain column index |
| Production index creation | `CREATE INDEX CONCURRENTLY` when writes must continue | Blocking builds during peak traffic |
| Write-heavy verification | `BEGIN; EXPLAIN ANALYZE ...; ROLLBACK;` | Blind `ANALYZE` of heavy writes in production |

## 7. Production checklist

- [ ] Slow-query monitoring is enabled; plans are reviewed with real data distribution.
- [ ] Indexes match actual predicates and ordering; unused/duplicate indexes are removed.
- [ ] Statistics are fresh after bulk changes; autovacuum analyze thresholds fit workload.
- [ ] Production index builds use `CONCURRENTLY` when blocking is unacceptable.
- [ ] Query changes include before/after plan and buffer evidence.

## 8. Pitfalls

1. **Cost number alone:** estimates can be wrong; compare estimated vs actual rows and buffers.
2. **Wrong composite order:** leading columns must match equality/range usage and sort needs.
3. **Expression mismatch:** `WHERE lower(name) = ...` does not use a plain index on `name`.
4. **Too many indexes:** write amplification, bloat, and maintenance overhead; measure usage.
5. **`EXPLAIN ANALYZE` on production writes:** it executes the statement; wrap in a rolled-back transaction or use plain `EXPLAIN`.
6. **Stale statistics:** bulk loads without `ANALYZE` produce poor join and scan choices.

## 9. Verified example

`code/java-data-stores/` runs against `postgres:19.0-alpine` via Testcontainers on Java 27 / Spring Boot 4.2.1.

- `PostgresIndexingTest` (4 tests, 100,000 `orders` rows):
  - `compositeIndexRemovesSequentialScanForCustomerStatusQuery`: plan moves from `Seq Scan` to `idx_orders_customer_status_created`.
  - `partialIndexServesSmallOpenSubset`: partial index `idx_orders_open` serves 20 `OPEN` rows.
  - `expressionIndexMatchesLowercasePredicate`: expression index serves `lower(status) = 'open'`.
  - `ginIndexSupportsJsonbContainmentQuery`: GIN index serves `payload @> '{"vip": true}'` with `Bitmap Index Scan`.
- Assertions use `EXPLAIN (FORMAT JSON)` before and after `ANALYZE`, plus result checks.

Run:

```bash
cd code/java-data-stores
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. What is the difference between `EXPLAIN` and `EXPLAIN ANALYZE`?
2. Why does composite index column order matter?
3. When is a partial index better than a full index?
4. What index type supports JSONB containment, and why?
5. Why is stale statistics dangerous after a bulk load?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [PostgreSQL 19: Using EXPLAIN](https://www.postgresql.org/docs/19/using-explain.html) | official | `EXPLAIN`, `ANALYZE`, `BUFFERS`, safe write analysis | 2026-12-23 |
| 2 | [PostgreSQL 19: CREATE INDEX](https://www.postgresql.org/docs/19/sql-createindex.html) | official | Expressions, partial, covering, concurrent indexes | 2026-12-23 |
| 3 | [PostgreSQL 19: JSON Types](https://www.postgresql.org/docs/19/datatype-json.html) | official | JSONB GIN operator classes | 2026-12-23 |
| 4 | [PostgreSQL 19: ANALYZE](https://www.postgresql.org/docs/19/sql-analyze.html) | official | Planner statistics | 2026-12-23 |
| 5 | `sources/excerpts/04-postgresql-indexing-and-explain.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
