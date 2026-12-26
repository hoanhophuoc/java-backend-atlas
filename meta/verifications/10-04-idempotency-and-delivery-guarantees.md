---
chapter: 10.idempotency-and-delivery-guarantees
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Idempotency and Delivery Guarantees

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | RFC 9110: idempotent methods can be repeated after communication failure with the same intended effect; a proxy MUST NOT automatically retry non-idempotent requests; a client SHOULD NOT automatically retry a failed automatic retry. | RFC 9110 | yes |
| 2 | HTTP 429 Too Many Requests may include Retry-After. | RFC 6585 | yes |
| 3 | The `Idempotency-Key` Internet-Draft defines a key header and request fingerprint; duplicate same key and fingerprint returns a consistent response; an in-progress duplicate SHOULD receive 409; reuse with a different payload SHOULD receive 422. | IETF draft-ietf-httpapi-idempotency-key-header | yes |
| 4 | Stripe compares incoming parameters with the original request and errors if different; v1 saves the response once endpoint execution begins and returns it on retries with the same key; v1 removes keys after at least 24 hours. | Stripe API: Idempotent requests | yes |
| 5 | PostgreSQL 19 supports `INSERT ... ON CONFLICT DO NOTHING/DO UPDATE ... RETURNING`. | PostgreSQL 19: INSERT | yes |
| 6 | Spring Kafka 4.2 `KafkaTransactionManager` integrates with Spring transaction support; `KafkaTemplate` and the transaction manager must share one `ProducerFactory`; transaction synchronization with `DataSourceTransactionManager` exists; database commit precedes Kafka commit in chained listener transactions, so redelivery requires an idempotent DB update. | Spring Kafka 4.2: Transactions | yes |
| 7 | `DefaultErrorHandler` supports a recoverer and `BackOff`; `DeadLetterPublishingRecoverer` publishes to another topic; some exceptions are fatal and skip retries. | Spring Kafka 4.2: Handling Exceptions | yes |
| 8 | Kafka delivery semantics are relative to a failure model; the idempotent producer prevents duplicates from producer retries within one session; `read_committed` hides aborted transactional records. | Apache Kafka documentation; packet `05-event-driven-patterns` | yes |
| 9 | Transactional outbox writes state and event in one database transaction and a relay may duplicate; idempotent consumer records processed message IDs. | microservices.io: Transactional Outbox; Idempotent Consumer | yes |
| 10 | Lab `IdempotencyIntegrationTest` (6 tests) verifies first charge/replay/conflict, concurrent same-key requests, MockMvc 201/200/409, and sequential plus concurrent inbox duplicates. | Local `code/java-distributed-systems/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-distributed-systems` — 40 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS. Findings applied: the `Idempotency-Key` header specification is an Internet-Draft, not an RFC, and the chapter and packet label it as a draft; the Spring Kafka caveat about deprecated `ChainedKafkaTransactionManager` is avoided by using `KafkaTransactionManager` plus container `@Transactional`; version-pinned Spring Kafka 4.2 documentation URLs are used. The Stripe 24-hour retention and parameter-conflict behavior and the PostgreSQL/JPA/outbox/inbox claims were confirmed.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
