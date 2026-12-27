# Worked System Designs

Each design follows the 45-minute framework: requirements, SLOs, estimates, API and data model,
diagram, deep dive, failures, security, trade-offs, and evolution. The numbers are assumptions for
practice; verify them with your own product context. Design principles are anchored in Azure
Architecture Center (<https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/>),
AWS Well-Architected (<https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html>),
and Google SRE handling overload (<https://sre.google/sre-book/handling-overload/>).

## 1. URL shortener

**Requirements.** Create a short URL, redirect to the long URL, optional custom alias, click count
analytics. Availability SLO 99.9% for redirects; redirect p99 under 100 ms in-region; analytics can
be eventually consistent. Out of scope: malware scanning policy details, billing.

**Estimates (see cheat sheet).** 10M DAU, 2 req/user/day, peak 3x, 90% reads, 500 B/write, 5 years,
replication 3: 231.5 average QPS, 694.4 peak QPS, 625 read QPS, 69.4 write QPS, 4.98 TiB replicated.

**API and data model.**

```text
POST /v1/urls  {"longUrl":"https://...","customAlias":"promo"}
  -> 201 {"shortUrl":"https://sho.rt/promo"}
GET /{code} -> 301 Location: longUrl (or 404, 410)
GET /v1/urls/{code}/stats -> {"clicks": 1234, "asOf": "..."}

url_mapping(code PK, long_url, owner_id, created_at, expires_at, status)
click_event(code, occurred_at, region, referrer, idempotency_key)
```

**Diagram.** Client -> API gateway/rate limit -> stateless redirect service -> cache -> URL database
(primary + read replicas). Creation writes primary; click events go to a queue -> analytics worker
-> time-series store. Metrics/logs/traces at every tier.

**Deep dive.** Cache hot codes with TTL and negative caching for missing codes. Generate codes with
base62 range allocation from a lease service to avoid a global counter on the redirect path. Use
hash rings or sharding by code when writes exceed one primary. Analytics samples or batches events;
click counts are approximate. Index `(owner_id, created_at)` for dashboards.

**Failures and consistency.** Redirect is read-mostly and best-effort: timeout cache calls quickly and
fall back to primary with bounded concurrency. Retry idempotent reads with jitter; cap retries so
overload does not cascade. Creation accepts an idempotency key so client retries do not duplicate
aliases. If the primary is unavailable, reject writes with 503 and a retry hint; keep redirects
serving from replicas/cache. Dead-letter analytics events after bounded attempts.

**Security.** Validate long URLs and custom aliases, block dangerous schemes, require auth for
creation, rate-limit per key and IP, redact tokens in logs, and serve redirects with response
headers that prevent unsafe framing. Treat analytics events as untrusted input.

**Trade-offs.** Hash vs base62 counter vs range allocation: hash allows collisions and rehash; a
single counter is a bottleneck; range allocation is simple and scalable but leaks approximate
volume if ranges are predictable. SQL primary/replica vs NoSQL: SQL gives clean alias uniqueness and
expiry queries; NoSQL scales simpler at very high write rates. Caching improves latency but introduces
stale mappings if aliases can change; make mappings immutable or invalidate explicitly.

**Evolution.** Add a separate analytics pipeline if click traffic dominates; add multi-region active
reads with replicated storage; add alias reservation and expiration cleanup jobs; add a abuse
scoring service off the write path.

## 2. Notification fan-out

**Requirements.** On an event (order shipped, mention, digest), deliver in-app and email
notifications. Accept an event once, return 202, deliver at least once with deduplication. Per-user
ordering for in-app inbox; email can be batched. SLO: 99.9% of accepted events delivered within
5 minutes; user can mute channels.

**Estimates.** 2M DAU, 5 events/user/day, fan-out 3, 300 B/notification, 90-day history,
replication 2: 10M requests/day, 115.7 average QPS, 463 peak QPS, 1.62e12 bytes = 1,508.6 GiB.

**API and data model.**

```text
POST /v1/events  {"eventId":"evt-1","type":"order.shipped","recipientId":"u1","payload":{...}}
  -> 202 {"accepted":true}
GET /v1/notifications?cursor=... -> inbox page
PATCH /v1/preferences {userId, channels:{inapp:true,email:false}}

notification(event_id PK, recipient_id, channel, body, status, dedupe_key UNIQUE, created_at)
delivery_attempt(notification_id, attempt, provider, status, error_code, next_attempt_at)
preference(user_id PK, channels_json, quiet_hours)
outbox(id PK, aggregate_id, payload, published_at)
```

**Diagram.** Producer service -> outbox in its database -> publisher -> event topic (keyed by
recipient ID) -> fan-out workers -> preference check -> in-app store and email queue -> provider.
Workers write delivery attempts and dead-letter topic; scheduler retries due attempts.

**Deep dive.** Partition the event topic by recipient ID to keep one user's events ordered. Use an
outbox so the business transaction and event publication stay consistent. Workers deduplicate with a
unique `dedupe_key`; retries are at least once, delivery providers may also duplicate, so in-app
writes are idempotent. Batch email per user and enforce quiet hours. Cap fan-out width per event.

**Failures and consistency.** Provider timeouts trigger bounded exponential backoff with jitter.
Repeated failures go to a DLQ with alerting and a replay runbook. If the preference service is down,
fail closed for marketing and fail open for critical transactional messages if policy allows; record
the decision. Poison messages are isolated after max attempts. A backlog alert uses consumer lag and
age of oldest unprocessed event, not only CPU.

**Security.** Authenticate event producers with service identity, authorize recipient access, sign
webhooks, sanitize template variables, never log message bodies with PII, encrypt secrets and tokens,
and validate redirect links. Rate-limit events per producer and recipient.

**Trade-offs.** Push fan-out at event time makes reads fast but writes multiply; pull fan-out at
read time saves writes but slows inbox reads. Per-recipient partition preserves order but can hot-key
celebrities or large organizations; split by recipient plus channel or use a dedicated queue.
At-least-once plus idempotency is simpler than distributed exactly-once. A single provider is
simpler; a provider abstraction adds failover complexity but avoids a single point of failure.

**Evolution.** Add digest aggregation and priority lanes. Add a preference cache with invalidation.
Create per-channel workers when provider limits differ. Add event schema versioning and replay tests.

## 3. Order and payment idempotency

**Requirements.** Client submits an order with a payment; a duplicate submit or retry must not
charge twice. Strong consistency for payment state and order state; payment provider call is
external and may time out. SLO: 99.95% of payment attempts return a definitive state within 2
seconds after provider response; reconciler resolves unknown states within 15 minutes.

**Estimates.** 1M orders/day, peak factor 4, 3 writes per order, 2 KB per order record, 7-year
retention, replication 2: 11.6 average QPS, 46.3 peak QPS; storage = 3M * 2 KB * 365 * 7 * 2 =
30.7e12 bytes = 27.9 TiB (includes payment audit records; exclude cold archives if policy allows).

**API and data model.**

```text
POST /v1/orders  Idempotency-Key: 550e8400-...
  {"items":[...], "paymentMethodId":"pm_123", "amount":{...}}
  -> 201 {"orderId":"o_1","status":"PENDING_PAYMENT"}
  -> 200 same body for a replay with the same key and request hash
  -> 409 if the same key is reused with a different payload

order(id PK, customer_id, status, amount, currency, idempotency_key UNIQUE, request_hash, version)
payment(id PK, order_id, provider_ref UNIQUE, amount, status, attempt, updated_at)
outbox / payment_command(id PK, order_id, state, retry_count, next_attempt_at)
```

**Diagram.** Client -> order API -> order database (transaction: insert order + payment command) ->
payment worker -> provider. Provider webhook -> verified callback endpoint -> update payment and order
in a transaction -> outbox -> notification. Reconciler polls provider for unknown states. All state
changes are versioned and audited.

**Deep dive.** Enforce the idempotency key uniqueness in the database, not in application memory.
Store the request hash and return the original response on replay. Record payment state transitions
with compare-and-set (`version`) so concurrent callbacks and workers cannot move a payment backward.
A worker crash after provider charge but before local update is the key risk: reconciler queries the
provider using our idempotency key before retrying. Keep timeouts below provider client timeout and
never retry a charge blindly without idempotency.

**Failures and consistency.** Order and payment state are strongly consistent inside one database;
external provider is eventually reconciled. On timeout, mark payment `UNKNOWN`, do not charge again,
schedule reconciliation, and tell the client "processing" rather than "failed". Webhooks are verified
and deduplicated by event ID. Outbox publishes notifications after commit. Dead-letter failed
commands after bounded retries with an operator replay path.

**Security.** Use least-privilege provider keys in a secret manager, rotate keys, verify webhook
signatures, never store card data (use provider tokens), restrict order access by customer, log
payment IDs without sensitive fields, and rate-limit checkout attempts. Audit every state change.

**Trade-offs.** Synchronous provider call in the request gives immediate confirmation but couples
checkout latency to a third party; async worker returns faster but needs a status UI. Database
idempotency table vs distributed lock: the database uniqueness constraint survives crashes and
network partitions; locks expire and are harder to reason about. Eventual reconciliation adds
operational work but is necessary because distributed transactions across a provider are not
available. Storing request/response history simplifies audits but increases storage and PII scope.

**Evolution.** Add payment provider failover with provider-specific idempotency keys. Add ledger
projections for reconciliation dashboards. Archive old orders while keeping audit indexes. Add
contract tests for provider webhooks and chaos tests for worker crashes mid-charge.

Related: [`CapacityEstimator.java`](../src/main/java/bible/career/interview/CapacityEstimator.java),
[`DesignAnswer.java`](../src/main/java/bible/career/interview/DesignAnswer.java)
