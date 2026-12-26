---
id: 10.idempotency-and-delivery-guarantees
title: Idempotency and Delivery Guarantees
part: 10-distributed-systems
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-kafka: "4.2.1"
  kafka-clients: "4.4.0"
  postgresql: "19.0"
sources:
  - id: rfc9110
    type: official
    locator: "RFC 9110: HTTP Semantics"
    url: "https://www.rfc-editor.org/rfc/rfc9110.html"
  - id: rfc6585
    type: official
    locator: "RFC 6585: Additional HTTP Status Codes"
    url: "https://www.rfc-editor.org/rfc/rfc6585.html"
  - id: ietf-httpapi-idempotency-key-header
    type: official
    locator: "IETF draft-ietf-httpapi-idempotency-key-header: The Idempotency-Key HTTP Header Field"
    url: "https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/"
  - id: stripe-idempotent-requests
    type: official
    locator: "Stripe API: Idempotent requests"
    url: "https://docs.stripe.com/api/idempotent_requests"
  - id: postgresql-19-sql-insert
    type: official
    locator: "PostgreSQL 19: INSERT"
    url: "https://www.postgresql.org/docs/19/sql-insert.html"
  - id: spring-kafka-4-2-transactions
    type: official
    locator: "Spring Kafka 4.2: Transactions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html"
  - id: spring-kafka-4-2-annotation-error-handling
    type: official
    locator: "Spring Kafka 4.2: Handling Exceptions"
    url: "https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html"
  - id: kafka-docs
    type: official
    locator: "Apache Kafka Documentation"
    url: "https://kafka.apache.org/documentation/"
  - id: spring-kafka-docs
    type: official
    locator: "Spring for Apache Kafka Reference Documentation"
    url: "https://docs.spring.io/spring-kafka/reference/index.html"
  - id: microservices-io-transactional-outbox
    type: official
    locator: "microservices.io: Pattern: Transactional Outbox"
    url: "https://microservices.io/patterns/data/transactional-outbox.html"
  - id: microservices-io-idempotent-consumer
    type: official
    locator: "microservices.io: Pattern: Idempotent Consumer"
    url: "https://microservices.io/patterns/communication-style/idempotent-consumer.html"
  - id: packet-10-idempotency-and-delivery-guarantees
    type: internal
    locator: "sources/excerpts/10-idempotency-and-delivery-guarantees.md"
prerequisites:
  - 10.failure-modes-and-partial-failure
  - 10.consistency-models-and-consensus
related:
  - 10.resilience-patterns
  - 05.spring-kafka
tags:
  - distributed-systems
  - idempotency
  - delivery-guarantees
  - outbox
  - inbox
  - kafka
  - postgresql
---

# Idempotency and Delivery Guarantees

> **TL;DR.** At-least-once delivery and network retries mean a request or message can arrive more than once. HTTP defines idempotent methods so a request can be repeated after a communication failure [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html); for non-idempotent operations, clients send an `Idempotency-Key` and the server stores the response keyed by that value plus a request fingerprint [IETF Idempotency-Key draft](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/). On the database side, a primary key or unique constraint plus one transaction makes deduplication race-free; for events, the transactional outbox writes state and event together and the consumer inbox records message IDs [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html). The lab verifies HTTP replay and conflict responses, concurrent same-key payment requests, and sequential plus concurrent inbox deduplication on PostgreSQL 19.0.

## 1. Why it matters / mental model

The caller of a remote operation cannot distinguish "the operation never ran" from "the operation ran but the response was lost". RFC 9110 explains that idempotent methods are distinguished because a request can be repeated automatically after a communication failure before the client reads the response; repeating the request has the same intended effect, though the response can differ [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html). For `POST` payments and message consumers, the system must create that same-effect guarantee explicitly.

```text
HTTP write:
  client ── POST /payments (Idempotency-Key: k1) ──► server
                                                  │
                        first request:           ├─ open tx
                          insert payment k1       ├─ insert payment row
                          insert key record k1    ├─ insert stored response for k1
                          commit                  └─ return 201
                        retry k1:                ── read stored response ──► 200
                        same k1, different body  ── conflict ──► 409/422

message delivery:
  producer ── event id m1 ──► broker ──► consumer
                                         ├─ insert inbox row m1 (PK)
                                         ├─ apply business effect (same tx)
                                         └─ commit; duplicate m1 ignored
```

Learning outcomes:

- distinguish at-most-once, at-least-once, and exactly-once claims and their failure assumptions;
- design an HTTP idempotency layer with key storage, request fingerprint, replay, and conflict handling;
- handle concurrent duplicate requests through database constraints and transaction boundaries;
- implement an idempotent consumer inbox with a primary key on message ID;
- explain Kafka producer idempotence, transactions, and `read_committed` limits;
- combine outbox, inbox, retries, and reconciliation for effectively-once business behavior.

## 2. How it works (deep dive)

**Delivery semantics.** Delivery guarantees are always relative to a failure model. At-most-once may lose a message and never redelivers it; at-least-once never loses a message but may redeliver it; exactly-once promises processing once and only once under stated assumptions [Apache Kafka documentation](https://kafka.apache.org/documentation/). Kafka's idempotent producer prevents duplicate records caused by producer retries within a single producer session, and consumers configured with `isolation.level=read_committed` hide aborted transactional records and read up to the last stable offset. These mechanisms do not make an arbitrary database write and a Kafka send one atomic operation; application-level idempotency is still needed at the boundary.

**HTTP idempotency.** RFC 9110 defines safe and idempotent method properties and warns that proxies must not automatically retry non-idempotent requests and clients should not automatically retry a failed automatic retry [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html). For a non-idempotent action such as charging a card, the IETF `Idempotency-Key` draft defines a request header and an idempotency fingerprint of the request payload [IETF Idempotency-Key draft](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/). The resource behavior is:

- first request with a key: process normally and store the result;
- duplicate request with the same key and fingerprint after completion: return a response consistent with the completed request;
- concurrent request while the original is still in progress: reply HTTP 409;
- same key with a different fingerprint: reply HTTP 422 (or another explicit conflict error in a specific API design).

Stripe documents a production form of this pattern: the idempotency layer compares incoming parameters with the original request and errors if they differ; retries with the same key return the saved response, and API v1 removes keys after they are at least 24 hours old [Stripe: Idempotent requests](https://docs.stripe.com/api/idempotent_requests). The draft's 409/422 responses complement the lab's 409 conflict handling; the key design point is to store a fingerprint and never apply a different payload under the same key.

**Database-backed idempotency.** The only race-free deduplication is enforced by the database. Two layers work together:

1. A **key table** whose primary key is the idempotency key, storing the request fingerprint and the response fields.
2. A **unique business key** (for payments, `payments.idempotency_key`) so even a coding bug cannot insert two payments for one key.

The first transaction inserts the business row and the key record together; if either fails, both roll back. Under concurrent duplicates, one transaction wins and commits; the other receives a unique constraint violation. The gateway catches that violation and replays the stored response in a new transaction. Without the unique constraint, two transactions could both pass an `existsById` check and both charge.

PostgreSQL's `INSERT ... ON CONFLICT` is another tool for deduplication tables: `DO NOTHING` ignores a conflicting insert, and `DO UPDATE` upserts; `RETURNING` returns the affected row [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html). It is useful for inbox claims and counters; a JPA entity with a primary key also raises a constraint violation that the service can translate to a replay.

**Stored response and fingerprint.** Store enough to replay the exact external result: status code or equivalent, resource ID, amount/result fields, and creation time. Keep a fingerprint of the canonical request payload (for example SHA-256 over method, path, and canonical body). If the fingerprint differs, fail with a conflict instead of silently returning the old result; this protects against client bugs and key reuse. Retention must outlive the client's retry window; Stripe's 24-hour example is a concrete policy [Stripe: Idempotent requests](https://docs.stripe.com/api/idempotent_requests). After expiry, a reused key is treated as a new request, so clients must not reuse keys for different operations.

**Concurrent request race.** Two callers can arrive at the same instant with the same key. Holding a transaction open while calling an external payment provider is risky; a better design separates the idempotency reservation from the side effect or uses the database transaction around local state and a driver-specific state machine. In the lab, the side effect is a local `payments` insert, so the insert and the key record are one transaction. The loser catches `DataIntegrityViolationException` and reads the committed response. In a real payment flow, store a `PENDING` key record first, perform the provider call, then update to `COMPLETED` with the provider response; a retry that sees `PENDING` returns 409 until it completes, and reconciliation resolves stale `PENDING` rows.

**Message idempotency with an inbox.** At-least-once brokers and outbox relays can deliver the same event twice. An idempotent consumer records each processed message ID in an inbox table and discards repeats; repeated processing must have the same effect as one processing [microservices.io: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html). The inbox insert and the business side effect commit in one transaction. A duplicate delivery hits the primary key, returns without repeating the effect, and the consumer acknowledges the message. With Kafka, the listener container's acknowledgment mode and error handler interact with redelivery; Spring Kafka's `DefaultErrorHandler` supports a `BackOff` and a `DeadLetterPublishingRecoverer`, and some exceptions are treated as fatal so retries are skipped [Spring Kafka 4.2: Handling Exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html).

**Transactional outbox and relay.** The transactional outbox writes business state and an event row in the same local transaction; a relay or CDC process publishes events later [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html). The relay may publish and fail before marking the row published, so duplicates are possible; consumers need the inbox. Keep the outbox event ID stable across retries so consumers can deduplicate by event ID. A relay that marks published before the broker acknowledges can lose events; marking after the send acknowledges the risk of duplication instead, which is the safer at-least-once choice.

**Kafka transactions and their limits.** Spring Kafka 4.2 provides `KafkaTransactionManager`, listener container transactions, and transaction synchronization with other transaction managers; `KafkaTemplate` and the transaction manager must share the same `ProducerFactory` [Spring Kafka 4.2: Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html). Kafka transactions make multiple topic/partition writes atomic within Kafka, and `read_committed` consumers hide aborted records. They do not atomically commit a relational database update and a Kafka send. Spring Kafka documents chaining database and Kafka transactions for listener containers; the database commit occurs before the Kafka commit, so if the Kafka commit fails the record can be redelivered and the database update must be idempotent. The outbox pattern avoids the ordering gap by making the database the source of truth for pending events.

**Retry, reconciliation, and observability.** Idempotency and retries are a pair: retries create duplicates, and idempotency absorbs them. Add reconciliation for stale `PENDING` keys and for outbox rows that remain unpublished beyond an alert threshold. Metrics should count replay hits, fingerprint conflicts, inbox duplicates, outbox publish failures, and consumer redeliveries. Logs should include the idempotency key or message ID so support can trace one business operation across attempts.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / PostgreSQL 19.0)

The lab's idempotency package models HTTP and message deduplication with real PostgreSQL constraints:

```text
bible.distributed.idempotency
  IdempotencyKeyEntity / IdempotencyKeyRepository   PK on idempotency_key
  PaymentEntity / PaymentRepository                  unique idempotency_key
  PaymentService.java         @Transactional charge or replay
  IdempotentPaymentGateway.java catch duplicate key and replay
  PaymentController.java      Idempotency-Key header + SHA-256 fingerprint
  ApiExceptionHandler.java    409 ProblemDetail on conflict
  InboxMessageEntity / InboxMessageRepository        PK on message_id
  InboxMessageHandler.java    transactional inbox claim
```

The payment service writes the payment and key record in one transaction:

```java
@Transactional
public PaymentResult charge(String idempotencyKey, String requestHash, long amount) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
        throw new IllegalArgumentException("Idempotency-Key must not be blank");
    }
    if (amount <= 0) {
        throw new IllegalArgumentException("amount must be positive");
    }
    Optional<IdempotencyKeyEntity> existing = keys.findById(idempotencyKey);
    if (existing.isPresent()) {
        return replay(existing.get(), requestHash);
    }
    PaymentEntity payment = payments.saveAndFlush(new PaymentEntity(idempotencyKey, amount));
    PaymentResponse response = new PaymentResponse(payment.getId(), amount, "CHARGED");
    keys.saveAndFlush(new IdempotencyKeyEntity(
            idempotencyKey, requestHash, response.paymentId(), response.amount(), response.status(),
            clock.instant()));
    return new PaymentResult(response, false);
}
```

The gateway catches the unique constraint violation from a concurrent duplicate and reads the committed record in a new transaction:

```java
@Override
public PaymentResult charge(String idempotencyKey, String requestHash, long amount) {
    try {
        return payments.charge(idempotencyKey, requestHash, amount);
    } catch (DataIntegrityViolationException duplicateKey) {
        return payments.replay(idempotencyKey, requestHash);
    }
}
```

The replayed response must match the fingerprint; otherwise the request is rejected:

```java
private PaymentResult replay(IdempotencyKeyEntity existing, String requestHash) {
    if (!existing.getRequestHash().equals(requestHash)) {
        throw new IdempotencyConflictException(existing.getIdempotencyKey());
    }
    PaymentResponse response = new PaymentResponse(
            existing.getPaymentId(), existing.getAmount(), existing.getStatus());
    return new PaymentResult(response, true);
}
```

The controller reads the header, computes a SHA-256 fingerprint of amount and currency, and returns 201 for a new charge or 200 for a replay:

```java
@PostMapping
public ResponseEntity<PaymentResponse> charge(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody PaymentRequest request) {
    String fingerprint = fingerprint(request.amount(), request.currency());
    PaymentResult result = payments.charge(idempotencyKey, fingerprint, request.amount());
    return ResponseEntity.status(result.replayed() ? HttpStatus.OK : HttpStatus.CREATED)
            .body(result.response());
}
```

The consumer inbox claims a message ID inside one transaction and treats a duplicate as `false`:

```java
public boolean handle(String messageId, long amount) {
    try {
        Boolean result = transactions.execute(status -> {
            if (inbox.existsById(messageId)) {
                return false;
            }
            inbox.saveAndFlush(new InboxMessageEntity(messageId, amount, clock.instant()));
            return true;
        });
        return Boolean.TRUE.equals(result);
    } catch (DataIntegrityViolationException duplicateDelivery) {
        return false;
    }
}
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| HTTP idempotency | `Idempotency-Key` header + stored response + request fingerprint | Safe client retries and conflict detection [IETF Idempotency-Key draft](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/) |
| Concurrent dedupe | PostgreSQL primary/unique constraint + transaction rollback | One winner, replay for the loser |
| Upsert/dedupe SQL | `INSERT ... ON CONFLICT DO NOTHING/DO UPDATE ... RETURNING` | Atomic conflict handling [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html) |
| Problem responses | `ProblemDetail` 409 for key conflict | Stable error contract for clients |
| Kafka transactions | Spring Kafka 4.2 `KafkaTransactionManager` | Atomic Kafka writes; database sync caveats [Spring Kafka 4.2: Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html) |
| Consumer error handling | `DefaultErrorHandler`, `BackOff`, `DeadLetterPublishingRecoverer` | Bounded retries and DLT routing [Spring Kafka 4.2: Handling Exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html) |
| Outbox + inbox | Local transaction + relay + message ID dedupe | At-least-once transport with effectively-once effects [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) |
| Version pin | Spring Kafka 4.2.1 / Kafka clients 4.4.0 | Compatible Kafka transaction and error-handler APIs |

## 5. Alternatives and trade-offs

- **Database-backed idempotency vs in-memory cache:** a database unique constraint survives restarts, works across instances, and is race-safe; an in-memory map is fast but loses state on restart and is not shared across nodes. Use a distributed store or database for durable idempotency.
- **Unique constraint vs check-then-insert:** a unique constraint makes duplicate inserts impossible and gives a single winner; a check-then-insert has a race window unless a transaction serializes or locks. Prefer the constraint even when an existence check is present.
- **HTTP 409 vs 422 for conflicts:** the IETF draft suggests 409 while a request with the same key is in progress and 422 when the key is reused with a different payload [IETF Idempotency-Key draft](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/). Some APIs use 409 for both; document the choice and include a problem type. Stripe errors when parameters differ from the original request [Stripe: Idempotent requests](https://docs.stripe.com/api/idempotent_requests).
- **Synchronous idempotency vs asynchronous reservation:** inserting the key and performing the side effect in one transaction is simple when everything is local. For external side effects, reserve `PENDING`, call the provider, update to `COMPLETED`, and return 409 for in-flight retries; this avoids holding a long database transaction.
- **Outbox vs chained Kafka/DB transactions:** Kafka transactions plus a database transaction manager can coordinate commits within one JVM, but the commits are not simultaneous; Spring Kafka documents that the database commits before Kafka and a redelivery must be idempotent [Spring Kafka 4.2: Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html). The outbox makes the database the durable queue and works across services.
- **Kafka idempotent producer vs consumer deduplication:** the idempotent producer removes duplicates from retries within one producer session; it does not deduplicate across producer restarts, outbox relays, or consumer reprocessing. Consumer inbox deduplication is still required for business effects.
- **TTL retention vs permanent key table:** TTL keeps the table bounded but lets a key become new after expiry; permanent records simplify audit but grow without bound. Choose a retention period longer than the maximum client retry window and document it.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Retrying safe GET/PUT/DELETE | HTTP idempotent method semantics | Retrying POST without a key |
| Client retries a create/charge | `Idempotency-Key` + fingerprint + stored response | Re-running the side effect blindly |
| Same key, different payload | 422 or explicit conflict error | Returning the original success silently |
| Concurrent duplicate request | Unique constraint + catch violation/replay, or 409 while PENDING | Check-then-insert race |
| At-least-once message consumer | Inbox table keyed by message ID | Assuming broker delivers once |
| Database change plus event publish | Transactional outbox + relay | Publishing before DB commit |
| Kafka-to-DB listener | Idempotent DB update + transaction ordering | Assuming Kafka and DB commit atomically |
| Stale idempotency or outbox rows | Reconciliation job + alerting | Leaving PENDING rows forever |

## 7. Production checklist

- [ ] Every retryable write operation has an idempotency key or natural unique business key.
- [ ] Request fingerprint is stored with the idempotency result and checked on replay.
- [ ] Unique constraints exist on idempotency keys, business keys, and inbox message IDs.
- [ ] Idempotency key retention exceeds the maximum client retry window.
- [ ] Concurrent duplicate tests prove one side effect and identical responses.
- [ ] Inbox insert and business side effect commit in the same transaction.
- [ ] Outbox rows and business state commit in the same transaction; the relay records publish state after the send.
- [ ] Kafka transactions use one `ProducerFactory` for template and transaction manager; database idempotency covers chained commits.
- [ ] Metric and log fields include idempotency key, message ID, replay count, and conflict count.
- [ ] Reconciliation covers stale `PENDING` keys, unpublished outbox rows, and dead-lettered messages.

## 8. Pitfalls

1. **Storing the response before the transaction commits:** a crash can leave a stored success for a rolled-back payment. Commit the business row and key record in one transaction.
2. **No fingerprint check:** reusing a key with a different amount returns the old success and hides a client bug [Stripe: Idempotent requests](https://docs.stripe.com/api/idempotent_requests).
3. **In-memory dedupe:** restarting the service or routing to another instance loses the record and repeats the side effect.
4. **Check-then-insert without a unique constraint:** two concurrent requests both see "not found" and both process; let the database arbitrate.
5. **Holding a transaction while calling an external provider:** long locks and connection pool exhaustion follow; use a PENDING state or a short reservation transaction.
6. **Inbox insert outside the business transaction:** the inbox commits and the business effect fails, so a retry is skipped and the effect is lost. Keep them atomic.
7. **Assuming Kafka exactly-once covers the database:** Kafka transactions do not atomically commit an external database update; consume idempotently [Spring Kafka 4.2: Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html).
8. **Retrying non-idempotent requests automatically:** RFC 9110 says proxies must not automatically retry non-idempotent requests [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html).
9. **Unbounded key table:** keys grow forever without retention; set a TTL or archive policy aligned with the retry window.

## 9. Verified example

Path: `code/java-distributed-systems/` — run `./gradlew --no-daemon test build`.

- `IdempotencyIntegrationTest` (6 tests, PostgreSQL 19.0 via Testcontainers): first charge persists one payment and one key record; replay returns the same response with `replayed=true` and one payment; same key with a different fingerprint raises `IdempotencyConflictException`; two concurrent same-key charges create one payment and both callers receive the same response; MockMvc POST returns 201, then 200 on replay, then 409 `ProblemDetail` for a mismatched payload; inbox sequential duplicate returns `false` and two concurrent duplicates produce exactly one `true` with two stored messages in total.
- `PaymentController` computes a SHA-256 fingerprint from amount and uppercase currency; `IdempotencyKeyEntity` and `PaymentEntity` enforce database constraints; `InboxMessageHandler` uses `TransactionTemplate` and catches duplicate-key violations.
- The lab follows the packet's book locators for DDIA 2e, *Microservices Patterns*, *Understanding Distributed Systems* 2e, and *Release It!* 2e, and passes 40 tests in total.

## 10. Self-check

1. Why can a caller not tell "not processed" from "processed but response lost"?
2. What does the IETF `Idempotency-Key` draft recommend for in-progress duplicates and different fingerprints?
3. Why is a database unique constraint necessary even when the code checks for an existing key?
4. How does an inbox table deduplicate concurrent message deliveries?
5. What does Kafka's idempotent producer cover, and what does it not cover?
6. Why can a database update and a Kafka send not be committed atomically with one local transaction?
7. What should a reconciliation job check for idempotency keys and outbox rows?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [RFC 9110: HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110.html) | official | Idempotent methods and automatic retries | 2026-12-23 |
| 2 | [RFC 6585: Additional HTTP Status Codes](https://www.rfc-editor.org/rfc/rfc6585.html) | official | HTTP 429 and Retry-After | 2026-12-23 |
| 3 | [IETF draft: Idempotency-Key HTTP Header Field](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/) | official | Header, fingerprint, replay, 409/422 | 2026-12-23 |
| 4 | [Stripe API: Idempotent requests](https://docs.stripe.com/api/idempotent_requests) | official | Parameter comparison, saved responses, 24-hour retention | 2026-12-23 |
| 5 | [PostgreSQL 19: INSERT](https://www.postgresql.org/docs/19/sql-insert.html) | official | `ON CONFLICT` and `RETURNING` | 2026-12-23 |
| 6 | [Spring Kafka 4.2: Transactions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html) | official | `KafkaTransactionManager`, producer factory sharing, chained commits | 2026-12-23 |
| 7 | [Spring Kafka 4.2: Handling Exceptions](https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html) | official | Error handler, backoff, dead-letter recoverer, fatal exceptions | 2026-12-23 |
| 8 | [Apache Kafka Documentation](https://kafka.apache.org/documentation/) | official | Delivery semantics and transactions | 2026-12-23 |
| 9 | [Spring for Apache Kafka Reference](https://docs.spring.io/spring-kafka/reference/index.html) | official | Spring Kafka transaction and listener support | 2026-12-23 |
| 10 | [microservices.io: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) | official | State + event commit and duplicate relay risk | 2026-12-23 |
| 11 | [microservices.io: Idempotent Consumer](https://microservices.io/patterns/communication-style/idempotent-consumer.html) | official | Message ID deduplication | 2026-12-23 |
| 12 | `sources/excerpts/10-idempotency-and-delivery-guarantees.md` | internal | Packet excerpts, book locators, lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-distributed-systems/`), and verification record.
