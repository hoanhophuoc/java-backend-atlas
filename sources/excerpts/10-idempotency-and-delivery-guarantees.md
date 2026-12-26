---
id: packet.10.idempotency-and-delivery-guarantees
chapter: 10.idempotency-and-delivery-guarantees
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", spring-kafka: "4.2.1", postgresql: "19.0" }
status: complete
---

# Research Packet: Idempotency and Delivery Guarantees

## Official excerpts (accessed 2026-12-23)

- RFC 9110: HTTP Semantics — https://www.rfc-editor.org/rfc/rfc9110.html
  - Idempotent methods are distinguished because a request can be repeated automatically if a communication failure occurs before the client reads the response; repeating the request has the same intended effect, though the response may differ.
  - A proxy MUST NOT automatically retry non-idempotent requests; a client SHOULD NOT automatically retry a failed automatic retry.
- RFC 6585: Additional HTTP Status Codes — https://www.rfc-editor.org/rfc/rfc6585.html
  - HTTP 429 Too Many Requests may include `Retry-After` to indicate how long to wait before a new request.
- IETF draft-ietf-httpapi-idempotency-key-header: The Idempotency-Key HTTP Header Field — https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/
  - The draft defines an `Idempotency-Key` request header and an idempotency fingerprint of the request payload.
  - A duplicate request with the same key and fingerprint should receive a response consistent with the original completed request.
  - If the original request is still in progress, the resource SHOULD reply with HTTP 409; if the key is reused with a different payload/fingerprint, the resource SHOULD reply with HTTP 422.
- Stripe API: Idempotent requests — https://docs.stripe.com/api/idempotent_requests
  - Clients send an `Idempotency-Key` header; the idempotency layer compares incoming parameters with the original request and errors if they differ.
  - Stripe saves the response after endpoint execution begins; retries with the same key return the saved response, and API v1 removes keys after they are at least 24 hours old.
- PostgreSQL 19: INSERT — https://www.postgresql.org/docs/19/sql-insert.html
  - `INSERT ... ON CONFLICT DO NOTHING` or `DO UPDATE SET ...` handles uniqueness conflicts atomically; `RETURNING` returns affected rows.
- Spring Kafka 4.2: Transactions — https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html
  - `KafkaTransactionManager` integrates Kafka transactions with Spring's `@Transactional` and `TransactionTemplate`; `KafkaTemplate` and the transaction manager must share the same `ProducerFactory`.
  - Spring Kafka documents transaction synchronization with other transaction managers, such as a `DataSourceTransactionManager`, when sending records and updating a database in one method; because Kafka and the database are separate systems, the consumer side must still handle redelivery idempotently.
- Spring Kafka 4.2: Handling Exceptions — https://docs.spring.io/spring-kafka/reference/4.2/kafka/annotation-error-handling.html
  - `DefaultErrorHandler` supports a recoverer and a `BackOff`; `DeadLetterPublishingRecoverer` publishes failed records to another topic, and some exceptions are treated as fatal so retries are skipped.
- Spring Kafka 4.2: Transactions (chained container transactions) — https://docs.spring.io/spring-kafka/reference/4.2/kafka/transactions.html
  - When database and Kafka transactions are chained, the database commit occurs before the Kafka commit; if the Kafka commit fails, the record can be redelivered and the database update must be idempotent (also recorded in packet `05-event-driven-patterns`).
- Microservices.io: Transactional Outbox — https://microservices.io/patterns/data/transactional-outbox.html
  - Business state and the outbox event are written in the same database transaction. A relay publishes events later; the relay may publish and fail before recording success, so duplicates remain possible.
- Microservices.io: Idempotent Consumer — https://microservices.io/patterns/communication-style/idempotent-consumer.html
  - A consumer records processed message IDs and discards repeats; repeated processing must have the same effect as one processing.
- Apache Kafka 4.4 documentation — https://kafka.apache.org/documentation/ and packet `05-event-driven-patterns`
  - Kafka's design defines at-most-once, at-least-once, and exactly-once delivery semantics relative to a failure model; the idempotent producer prevents duplicates from producer retries within a producer session, while `isolation.level=read_committed` hides aborted transactional records from consumers.

## Books (in-scope locators)

- *Designing Data-Intensive Applications* 2e: exactly-once semantics, idempotence, transactions, and delivery guarantees.
- *Microservices Patterns*: transactional outbox, idempotent consumer, and sagas.
- *Understanding Distributed Systems* 2e: retries, idempotency, and at-least-once delivery.
- *Release It!* 2e: retries, timeouts, and safe failure behavior.

## Lab evidence (`code/java-distributed-systems/`, 2026-12-23)

- `idempotency.IdempotencyIntegrationTest` (6 tests, PostgreSQL 19.0 via Testcontainers):
  - payment and idempotency record commit together; replay returns the stored response with one payment row; same key with a different fingerprint raises `IdempotencyConflictException`;
  - two concurrent calls with the same key create one payment and both receive the same response;
  - standalone MockMvc asserts HTTP 201 on first POST, 200 on replay, and 409 `ProblemDetail` for a mismatched payload;
  - inbox consumes a sequential duplicate once and two concurrent deliveries of the same message ID only once.
- Classes: `PaymentService` (transactional insert of payment plus key), `IdempotentPaymentGateway` (catch unique violation and replay in a new transaction), `PaymentController` (computes a SHA-256 fingerprint of amount and currency), `ApiExceptionHandler` (ProblemDetail), `InboxMessageHandler` (transactional insert with unique message ID).
- The lab uses PostgreSQL 19.0 and Spring Boot 4.2.1; the full module passes 40 tests.
