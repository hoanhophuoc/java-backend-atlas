---
id: 04.mongodb-9-essentials
title: MongoDB 9 Essentials and the Java Driver
part: 04-data-stores
chapter: 5
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  mongodb: "9.0.9"
  mongodb-java-driver: "5.17.0"
  gradle: "9.9.4"
sources:
  - id: mongodb-data-modeling
    type: official
    locator: "MongoDB Database Manual: Data Modeling in MongoDB"
    url: "https://www.mongodb.com/docs/manual/data-modeling/"
  - id: mongodb-schema-validation
    type: official
    locator: "MongoDB Database Manual: Schema Validation"
    url: "https://www.mongodb.com/docs/manual/core/schema-validation/"
  - id: mongodb-indexes
    type: official
    locator: "MongoDB Database Manual: Indexes and Compound Indexes"
    url: "https://www.mongodb.com/docs/manual/indexes/"
  - id: mongodb-ttl-indexes
    type: official
    locator: "MongoDB Database Manual: TTL Indexes"
    url: "https://www.mongodb.com/docs/manual/core/index-ttl/"
  - id: mongodb-aggregation
    type: official
    locator: "MongoDB Database Manual: Aggregation Pipeline"
    url: "https://www.mongodb.com/docs/manual/core/aggregation-pipeline/"
  - id: mongodb-transactions
    type: official
    locator: "MongoDB Database Manual: Transactions"
    url: "https://www.mongodb.com/docs/manual/core/transactions/"
  - id: mongodb-9-release-notes
    type: official
    locator: "MongoDB Database Manual: Release Notes for MongoDB 9.0"
    url: "https://www.mongodb.com/docs/manual/release-notes/9.0"
  - id: mongodb-java-driver-bulk
    type: official
    locator: "MongoDB Java Sync Driver: Bulk Write Operations"
    url: "https://www.mongodb.com/docs/drivers/java/sync/current/usage-examples/bulkWrite/"
  - id: spring-data-mongodb
    type: official
    locator: "Spring Data MongoDB Reference: MongoDB Support"
    url: "https://docs.spring.io/spring-data/mongodb/reference/mongodb.html"
  - id: packet-04-mongodb-9-essentials
    type: internal
    locator: "sources/excerpts/04-mongodb-9-essentials.md"
prerequisites:
  - 04.postgresql-19-essentials
related:
  - 04.sql-vs-nosql-decision-guide
tags:
  - mongodb
  - nosql
---

# MongoDB 9 Essentials and the Java Driver

> **TL;DR.** Model MongoDB documents around access patterns: store data accessed together together, embed bounded 1:few children, and reference unbounded 1:many data. Use schema validation for evolving documents, compound/multikey/TTL indexes for query shapes, aggregation pipelines for in-database transforms, and multi-document transactions only when a single-document atomic write is insufficient. The Java sync driver 5.17.0 passes `ClientSession` to each transaction operation.

## 1. Why it matters / mental model

MongoDB stores JSON-like BSON documents in collections, with flexible schemas and indexes over document fields. The core modeling rule is that data accessed together should be stored together [Data Modeling](https://www.mongodb.com/docs/manual/data-modeling/). Relational habits—normalizing every field, or embedding unbounded arrays—lead to excessive lookups or oversized documents. Model documents for queries, then add validation and indexes to protect those access paths.

## 2. How it works (deep dive)

**Documents and relationships:** related data can be embedded or referenced [Data Modeling](https://www.mongodb.com/docs/manual/data-modeling/). Embed one-to-one and bounded one-to-many data that is read together; reference unbounded or independently updated data. Documents have a maximum BSON size (16 MiB); avoid unbounded arrays that keep growing.

**Schema validation:** MongoDB collections are flexible-schema by default. When a JSON Schema validator is configured on a collection, inserts and updates that violate required fields/types/ranges are rejected by default [Schema Validation](https://www.mongodb.com/docs/manual/core/schema-validation/). Add validators to established collections to prevent drift.

**Indexes:** without an index, MongoDB scans every document; indexes reduce scanned documents but add write cost [Indexes](https://www.mongodb.com/docs/manual/indexes/). Compound indexes support queries on field prefixes and depend on field order; follow the Equality-Sort-Range guideline [Compound Indexes](https://www.mongodb.com/docs/manual/core/indexes/index-types/index-compound/). Multikey indexes index array elements; TTL indexes expire documents using a single date field [TTL Indexes](https://www.mongodb.com/docs/manual/core/index-ttl/).

**Query and aggregation:** `find` supports filters, projections, sort, limit, and skip. Aggregation pipelines chain stages such as `$match`, `$group`, `$sort`, `$project`, and `$lookup`; `$merge`/`$out` can persist results [Aggregation Pipeline](https://www.mongodb.com/docs/manual/core/aggregation-pipeline/). Use range/cursor pagination instead of large `skip` offsets.

**Transactions:** MongoDB supports multi-document ACID transactions; each operation must pass the transaction's `ClientSession` [Transactions](https://www.mongodb.com/docs/manual/core/transactions/). Transactions use transaction-level read/write concern. A `snapshot` or `majority` read concern provides its strongest guarantees only when the transaction commits with `majority` write concern. Use transactions only when multiple documents or collections must change atomically; single-document updates are atomic on their own.

**Driver:** the Java sync driver 5.17.0 uses `MongoClient`, `MongoDatabase`, `MongoCollection`, `Filters`, `Updates`, `Indexes`, `ClientSession`, and `bulkWrite(List<WriteModel>)` [Bulk Write](https://www.mongodb.com/docs/drivers/java/sync/current/usage-examples/bulkWrite/). `BulkWriteOptions.ordered(true)` stops at the first error; `ordered(false)` may execute in any order and continue after errors. Spring Data MongoDB adds `MongoTemplate`, repositories, and transaction support on top [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/mongodb.html).

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / MongoDB 9.0.9)

The lab creates a validated collection, indexes, aggregation, bulk writes, and transactions using the Java sync driver 5.17.0 from `code/java-data-stores/`:

```java
Document schema = new Document("bsonType", "object")
        .append("required", List.of("sku", "category", "price"))
        .append("properties", new Document("sku", new Document("bsonType", "string"))
                .append("category", new Document("bsonType", "string"))
                .append("price", new Document("bsonType", List.of("double", "int", "long", "decimal"))));
database.createCollection("validated_products", new CreateCollectionOptions()
        .validationOptions(new ValidationOptions()
                .validator(new Document("$jsonSchema", schema))));
```

Create query-shaped indexes:

```java
products.createIndex(compoundIndex(ascending("category"), descending("price")),
        new IndexOptions().name("category_price"));
products.createIndex(ascending("tags"), new IndexOptions().name("tags_multikey"));
products.createIndex(ascending("expiresAt"),
        new IndexOptions().name("expires_ttl").expireAfter(0L, TimeUnit.SECONDS));
```

Aggregate and bulk write:

```java
List<Document> results = products.aggregate(List.of(
        match(Filters.eq("category", "db")),
        group("$category", sum("total", "$price"), avg("average", "$price"))))
        .into(new ArrayList<>());

BulkWriteResult result = products.bulkWrite(writes,
        new BulkWriteOptions().ordered(false));
```

Transaction with majority write concern:

```java
try (ClientSession session = client.startSession()) {
    session.startTransaction(TransactionOptions.builder()
            .writeConcern(WriteConcern.MAJORITY).build());
    orders.insertOne(session, new Document("_id", "order-1").append("status", "NEW"));
    outbox.insertOne(session, new Document("_id", "event-1").append("orderId", "order-1"));
    session.commitTransaction();
}
```

Use `mongodb-driver-sync:5.17.0` (declared explicitly in the lab build) with a replica set connection string such as `mongodb://host:27017/?replicaSet=rs0`.

## 4. Latest capabilities in the pinned version (current APIs only)

- MongoDB 9.0.9 server: schemas with JSON Schema validation, compound/multikey/TTL indexes, aggregation pipelines, replica sets, multi-document transactions, and updated `$queryStats` [MongoDB 9.0 release notes](https://www.mongodb.com/docs/manual/release-notes/9.0).
- MongoDB Java sync driver 5.17.0: `ClientSession` transactions with `TransactionOptions`, `bulkWrite`, `ExplainVerbosity`, and client-level `MongoClient.bulkWrite()` for MongoDB 8.0+ [Bulk Write](https://www.mongodb.com/docs/drivers/java/sync/current/usage-examples/bulkWrite/).
- Spring Data MongoDB 5.x support for `MongoTemplate`, repositories, aggregation, and multi-document transactions [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/mongodb.html).
- MongoDB 9 TTL deletion runs in a background task that checks every 60 seconds; expiration is not immediate and can take longer under load [TTL Indexes](https://www.mongodb.com/docs/manual/core/index-ttl/).

## 5. Alternatives and trade-offs

- **Embedding vs referencing:** embedding gives single-read aggregates and atomic single-document updates; referencing avoids unbounded growth and duplicate data but needs lookups.
- **MongoDB vs PostgreSQL:** MongoDB fits flexible documents and access-pattern-oriented aggregates; PostgreSQL provides stronger relational constraints, joins, and SQL. JSONB in PostgreSQL covers some flexible fields inside a relational schema.
- **Single-document atomicity vs transactions:** prefer one document update when the invariant fits one document; multi-document transactions add coordination overhead and require a replica set.
- **Aggregation vs application processing:** pipelines reduce data transfer and run in the database; complex pipelines can be harder to test and optimize.
- **Collection bulkWrite vs client bulkWrite:** collection-level bulk handles one collection; `MongoClient.bulkWrite()` handles multiple collections/databases in one call on MongoDB 8.0+.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Aggregate read/write as one unit | Embed bounded children | Unbounded arrays in one document |
| Unbounded or shared children | Reference IDs + lookup/application join | Deep nesting to avoid joins |
| Multi-document invariant | Transaction on replica set with majority write concern | Assuming transactions on a standalone server |
| Query by equality + sort | Compound index following Equality-Sort-Range | Scanning collections in hot paths |
| Expiring sessions/events | TTL index (single date field); tolerate delay | Expecting immediate deletion |
| Flexible but protected schema | JSON Schema validator + version field | Unvalidated document drift |

## 7. Production checklist

- [ ] Document schema, size bounds, and version fields are documented.
- [ ] Query patterns have supporting indexes; `explain` shows `IXSCAN` for hot queries.
- [ ] Replica set, read/write concern, and read preference are documented.
- [ ] Auth/RBAC/TLS and network isolation are enabled; backups and restores are tested.
- [ ] Bulk writes set ordered/unordered behavior intentionally; batch sizes are bounded.
- [ ] Slow-query profiling/monitoring and connection pool limits are configured.

## 8. Pitfalls

1. **Unbounded embedded arrays:** documents grow toward the BSON size limit and rewrite heavily; reference or bucket.
2. **Wrong compound index order:** index prefixes must match filters and sort; use `explain` to verify.
3. **Large `skip` pagination:** `skip` scans skipped documents; use indexed range/cursor pagination.
4. **Transactions everywhere:** overhead and conflicts; use single-document atomic updates when sufficient.
5. **Ignoring schema validation:** flexible schema drifts; validate types/required fields and version documents.
6. **Expecting immediate TTL deletion:** the background task runs every 60 seconds and can lag; do not rely on exact expiry time.

## 9. Verified example

`code/java-data-stores/` runs MongoDB 9.0.9 as a single-node replica set (`rs0`) via Testcontainers, using Java sync driver 5.17.0 on Java 27 / Spring Boot 4.2.1.

- `MongoDbTest` (5 tests):
  - `schemaValidationRejectsInvalidDocument`: JSON Schema validator rejects a string price with `MongoWriteException` containing `Document failed validation`.
  - `compoundMultikeyAndTtlIndexesSupportDocumentAccessPatterns`: explain plans contain `IXSCAN` for `category_price` and `tags_multikey`; TTL index reports `expireAfterSeconds = 0`.
  - `aggregationPipelineGroupsAndSortsDocuments`: `$match` + `$group` returns total `60.0` and average `30.0`.
  - `bulkWriteCombinesInsertsUpdatesAndReplaces`: 2 inserts and 2 modifications with unordered bulk write.
  - `multiDocumentTransactionCommitsAndAbortsAtomically`: commit writes two collections; abort discards writes.

Run:

```bash
cd code/java-data-stores
./gradlew --no-daemon test build
```

The module passes 21 tests.

## 10. Self-check

1. When do you embed versus reference related documents?
2. How do compound indexes differ from multikey indexes?
3. When do you need a multi-document transaction?
4. Why is `skip` pagination risky on large collections?
5. What does a TTL index guarantee—and not guarantee—about deletion time?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [MongoDB Data Modeling](https://www.mongodb.com/docs/manual/data-modeling/) | official | Access-pattern modeling, embedding/referencing | 2026-12-23 |
| 2 | [MongoDB Schema Validation](https://www.mongodb.com/docs/manual/core/schema-validation/) | official | JSON Schema validators, rejection | 2026-12-23 |
| 3 | [MongoDB Indexes](https://www.mongodb.com/docs/manual/indexes/) and [Compound Indexes](https://www.mongodb.com/docs/manual/core/indexes/index-types/index-compound/) | official | B-tree, compound prefixes, ESR | 2026-12-23 |
| 4 | [MongoDB TTL Indexes](https://www.mongodb.com/docs/manual/core/index-ttl/) | official | TTL single-field rules and 60-second deletion cycle | 2026-12-23 |
| 5 | [MongoDB Aggregation Pipeline](https://www.mongodb.com/docs/manual/core/aggregation-pipeline/) | official | Stages and results | 2026-12-23 |
| 6 | [MongoDB Transactions](https://www.mongodb.com/docs/manual/core/transactions/) | official | Session requirements, read/write concern | 2026-12-23 |
| 7 | [MongoDB Java Sync Bulk Write](https://www.mongodb.com/docs/drivers/java/sync/current/usage-examples/bulkWrite/) | official | `bulkWrite`, unordered writes, client bulk write | 2026-12-23 |
| 8 | [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/mongodb.html) | official | `MongoTemplate`, repositories, transactions | 2026-12-23 |
| 9 | `sources/excerpts/04-mongodb-9-essentials.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: migrated outline to Java 27 / Boot 4.2.1; authored and verified with packet, lab, and verification record.
