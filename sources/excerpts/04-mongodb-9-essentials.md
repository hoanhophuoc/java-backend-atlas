---
id: packet.04.mongodb-9-essentials
chapter: 04.mongodb-9-essentials
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", mongodb: "9.0.9", mongodb_java_driver: "5.17.0" }
status: complete
---

# Research Packet: MongoDB 9 Essentials and the Java Driver

## Official excerpts (accessed 2026-12-23)

- MongoDB Data Modeling — https://www.mongodb.com/docs/manual/data-modeling/
  - MongoDB has a flexible data model; schema validation can enforce a fixed structure.
  - Core principle: data accessed together should be stored together; relationships can be modeled by embedding or referencing.
- MongoDB Schema Validation — https://www.mongodb.com/docs/manual/core/schema-validation/
  - When a JSON Schema validator is configured on a collection, inserts/updates that produce invalid documents are rejected by default.
- MongoDB Indexes — https://www.mongodb.com/docs/manual/indexes/
  - B-tree indexes support equality, range, and sorted results; indexes add write overhead.
- MongoDB Compound Indexes — https://www.mongodb.com/docs/manual/core/indexes/index-types/index-compound/
  - Field order matters; compound indexes support queries on index prefixes and follow the ESR (Equality, Sort, Range) guideline.
- MongoDB TTL Indexes — https://www.mongodb.com/docs/manual/core/index-ttl/
  - Single-field date indexes (or arrays containing dates) with `expireAfterSeconds` remove documents; the background task runs every 60 seconds and does not guarantee immediate deletion.
- MongoDB Aggregation Pipeline — https://www.mongodb.com/docs/manual/core/aggregation-pipeline/
  - Pipeline stages transform documents; `$merge`/`$out` can write results.
- MongoDB Transactions — https://www.mongodb.com/docs/manual/core/transactions/
  - Multi-document ACID transactions; each operation in a transaction must pass the session; transaction-level read/write concern; snapshot/majority semantics.
- MongoDB Release Notes 9.0 — https://www.mongodb.com/docs/manual/release-notes/9.0
  - Updates `$queryStats` output and query settings behavior.
- MongoDB Java Sync Driver 5.17 — https://www.mongodb.com/docs/drivers/java/sync/current/ and Bulk Write docs — https://www.mongodb.com/docs/drivers/java/sync/current/usage-examples/bulkWrite/
  - Collection `bulkWrite(List<WriteModel>)` with ordered/unordered options; MongoDB 8.0+ supports `MongoClient.bulkWrite()` for multi-collection bulk writes.
- Spring Data MongoDB reference — https://docs.spring.io/spring-data/mongodb/reference/mongodb.html
  - Provides `MongoTemplate`, repository interfaces, multi-document transactions, and aggregation support.

## Lab evidence (`code/java-data-stores/`, 2026-12-23)

- `MongoDbTest` against MongoDB 9.0.9 single-node replica set (`rs0`) using Java sync driver 5.17.0:
  - JSON Schema validation rejects invalid price type with `MongoWriteException: Document failed validation`;
  - compound, multikey, and TTL indexes created; explain contains `IXSCAN` with `category_price` and `tags_multikey`; TTL index has `expireAfterSeconds=0`;
  - aggregation groups by category with `$sum`/`$avg`;
  - collection `bulkWrite` mixes insert/update/replace;
  - multi-document transaction commits two collections and aborts atomically.

## Open questions

- None blocking. Sharding, Change Streams, and Atlas-specific search are described in prose; lab uses a single-node replica set.
