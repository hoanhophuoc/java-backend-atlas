---
chapter: 04.mongodb-9-essentials
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: MongoDB 9 Essentials and the Java Driver

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | MongoDB modeling favors access patterns and accessed-together storage; relationships use embedding or referencing; schema validation is optional/configured. | MongoDB Data Modeling, Schema Validation | yes (validation qualified) |
| 2 | Configured JSON Schema validators reject invalid inserts/updates by default; indexes are B-tree and add write cost; compound index prefixes/order and ESR guideline matter. | Schema Validation, Indexes, Compound Indexes | yes |
| 3 | TTL indexes are single-field date indexes; background deletion runs every 60 seconds and is not immediate. | TTL Indexes | yes (qualified with load caveat) |
| 4 | Multi-document ACID transactions require passing `ClientSession`; transaction-level read/write concern; `snapshot`/`majority` read concern needs majority commit write concern. | Transactions | yes (qualified) |
| 5 | Collection `bulkWrite` supports ordered/unordered; MongoDB 8.0+ supports `MongoClient.bulkWrite()` across collections/databases. | Java Sync Bulk Write docs | yes (ordered/unordered added) |
| 6 | Lab verifies validation rejection, indexes/explain, aggregation, bulk write, and commit/abort transaction on a replica set. | `MongoDbTest` local run | yes |

## Code and gates

- [x] `MongoDbTest`: 5 tests pass against `mongo:9.0.9` single-node replica set (`rs0`) with Java sync driver 5.17.0.
- [x] `./gradlew --no-daemon test build` — 21 tests, 0 failures.
- [x] Repository gates run after bookkeeping update.

## Findings

- Verifier required qualifying schema validation (only when validator configured), TTL delay under load, ordered/unordered bulk semantics, and snapshot/majority read concern requirements. Chapter and packet updated.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
