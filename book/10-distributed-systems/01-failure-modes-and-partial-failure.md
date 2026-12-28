---
id: 10.failure-modes-and-partial-failure
title: Failure Modes and Partial Failure
part: 10-distributed-systems
chapter: 1
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  resilience4j: "2.4.0"
sources:
  - id: aws-builders-library-challenges-distributed-systems
    type: official
    locator: "AWS Builders Library: Challenges with distributed systems"
    url: "https://aws.amazon.com/builders-library/challenges-with-distributed-systems/"
  - id: aws-builders-library-timeouts-retries-backoff-jitter
    type: official
    locator: "AWS Builders Library: Timeouts, retries, and backoff with jitter"
    url: "https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/"
  - id: azure-architecture-retry-pattern
    type: official
    locator: "Azure Architecture Center: Retry pattern"
    url: "https://learn.microsoft.com/en-us/azure/architecture/patterns/retry"
  - id: azure-architecture-circuit-breaker-pattern
    type: official
    locator: "Azure Architecture Center: Circuit Breaker pattern"
    url: "https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker"
  - id: google-sre-cascading-failures
    type: official
    locator: "Google SRE Book: Addressing Cascading Failures"
    url: "https://sre.google/sre-book/addressing-cascading-failures/"
  - id: google-sre-handling-overload
    type: official
    locator: "Google SRE Book: Handling Overload"
    url: "https://sre.google/sre-book/handling-overload/"
  - id: rfc6585
    type: official
    locator: "RFC 6585: Additional HTTP Status Codes"
    url: "https://www.rfc-editor.org/rfc/rfc6585.html"
  - id: spring-framework-rest-clients
    type: official
    locator: "Spring Framework 7.1.1: REST Clients"
    url: "https://docs.spring.io/spring-framework/reference/integration/rest-clients.html"
  - id: spring-boot-rest-client-reference
    type: official
    locator: "Spring Boot 4.2: REST Clients"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html"
  - id: resilience4j-circuitbreaker-docs
    type: official
    locator: "Resilience4j: CircuitBreaker"
    url: "https://resilience4j.readme.io/docs/circuitbreaker"
  - id: packet-10-failure-modes-and-partial-failure
    type: internal
    locator: "sources/excerpts/10-failure-modes-and-partial-failure.md"
prerequisites: []
related:
  - 10.consistency-models-and-consensus
  - 10.resilience-patterns
tags:
  - distributed-systems
  - failure-modes
  - partial-failure
  - timeouts
  - backoff
---

# Failure Modes and Partial Failure

> **TL;DR.** A distributed call can fail in the middle: the dependency may have processed the request while the caller only sees a timeout or a connection reset. Reliable services treat independent failures, nondeterminism, network fault modes, and unpredictable latency as normal inputs [AWS: Challenges with distributed systems](https://aws.amazon.com/builders-library/challenges-with-distributed-systems/). Bound every remote call with a timeout, classify failures before retrying, use backoff with jitter and a local retry limit, and protect capacity with circuit breakers, bulkheads, and load shedding [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/). The lab proves timeouts against a real slow HTTP server, deterministic retry budgets, exponential backoff with jitter, and retry amplification limits on Java 27 and Spring Boot 4.2.1.

## 1. Why it matters / mental model

A local method call either returns or throws. A remote call adds a third outcome: **unknown**. The server may have applied the change, the response may be lost, and the caller must decide whether repeating the request is safe. AWS names two interrelated problems behind this behavior: independent failures and nondeterminism; network fault modes and UNKNOWN outcomes are regular operating conditions [AWS: Challenges with distributed systems](https://aws.amazon.com/builders-library/challenges-with-distributed-systems/). The same library's retry article covers partial or transient failures and retries that add load during overload [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).

Mental model:

```text
caller ──request──► network ──► dependency
  ▲                                │
  └──response / timeout / reset ◄──┘
        caller knows only its local deadline and the observed error

failure layers:
  request shape      400, 404, 409  -> do not retry automatically
  transient fault    408, 429, 5xx, connection reset -> bounded retry if safe
  dependency degraded  OPEN circuit / saturated bulkhead -> fail fast or fallback
  system overload     queues grow, retries add load -> shed load and bound retries
```

Learning outcomes:

- classify failures into retryable and non-retryable groups before choosing a retry policy;
- measure elapsed time with a monotonic deadline, not wall-clock time;
- bound retries with exponential backoff, jitter, and a retry budget;
- explain how retries and long queues turn a local fault into a cascading failure;
- configure explicit HTTP connect and read timeouts in Spring Boot 4.2.1;
- test partial failure with deterministic tests and a real slow HTTP dependency.

## 2. How it works (deep dive)

**Independent failures and nondeterminism.** Machines, networks, disks, and processes fail independently. A timeout is not proof that the dependency failed; it is proof that the caller did not receive a response before its local deadline. The same request can therefore produce a retryable error after a side effect has already happened. Design every remote boundary around this uncertainty: set a deadline, classify the result, and make the affected operation idempotent when retries are allowed.

**Failure taxonomy.** For backend design, classify failures by what the caller can do next:

| Failure type | Typical signal | Safe caller action |
|---|---|---|
| Request or contract error | HTTP 400, 404, 409, validation error | Return the error; fix the caller |
| Transient dependency fault | HTTP 408, 429, 5xx, connection reset, read timeout | Retry only if the operation is safe and a budget remains |
| Slow dependency | Deadline or read timeout exceeded | Fail fast, use fallback, or probe through a breaker |
| Resource saturation | Bulkhead full, rate limit exceeded, growing queue | Shed load, reject early, or degrade gracefully |
| Partial outage | Some replicas fail while others answer | Route around failed replicas and keep observability |

RFC 6585 defines HTTP 429 for too many requests and allows a `Retry-After` header to tell the client how long to wait [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html). The retry pattern should match the failure type, not retry every exception [Azure: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry).

**Deadlines and monotonic time.** A request budget is best expressed as a deadline: one absolute point on a monotonic clock. `System.nanoTime()` does not jump when the wall clock is adjusted, so remaining time stays correct across NTP or manual clock changes. A timeout is only useful when every layer of the call honors a finite budget; a slow server that answers after the caller has given up wastes work, and the caller may retry and add more load [Google SRE: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/).

**Retries, backoff, jitter, and budget.** A retry is safe only when the request can be repeated without changing the intended effect, or when the operation is idempotent. The AWS guidance is direct: retries can increase load on a system that is already failing because it is approaching overload, and not every request is safe to retry [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/). Three controls work together:

- **Bounded attempts:** stop after a fixed number of attempts or a deadline.
- **Backoff with jitter:** wait longer after each failure and spread the wait so clients do not retry together; Azure describes incremental or exponential delay with a maximum attempt count [Azure: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry).
- **Retry limit / budget:** cap the total retry volume locally. AWS describes limiting retries with a token bucket: calls retry while tokens are available, then retry at a fixed rate when the bucket is empty [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/). Google SRE also describes a per-client retry budget to limit retry amplification [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/).

**Circuit breakers.** A circuit breaker stops calls to a failing dependency so callers fail fast instead of consuming threads and connections. Azure defines three states: Closed passes calls while counting failures, Open fails calls immediately and starts a timeout, and Half-Open lets a limited probe through after the timeout [Azure: Circuit Breaker pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker). Resilience4j implements the same state machine with a count-based or time-based sliding window; when the threshold opens the breaker, calls fail with `CallNotPermittedException` [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker).

**Cascading failure.** Cascading failure happens when one slow or failing dependency consumes shared resources until the caller also fails. Google SRE describes several mechanisms: queues grow and increase latency and memory; work outlives client deadlines; clients retry and add more load; and CPU or memory pressure reduces throughput [Google SRE: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/). The countermeasures are admission control, bounded queues, limited concurrency, early rejection, and load shedding. The overload chapter similarly recommends rejecting over-quota work quickly because early rejection consumes far fewer resources than processing the request [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/).

**Timeouts in Spring HTTP clients.** Spring Framework 7.1.1 provides `RestClient`, a synchronous fluent client configured with a `ClientHttpRequestFactory` such as `SimpleClientHttpRequestFactory` or `JdkClientHttpRequestFactory` [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html). Spring Boot 4.2 supports timeout settings through `HttpClientSettings.withReadTimeout(...)` and builds the factory with `ClientHttpRequestFactoryBuilder.detect().build(settings)` [Spring Boot: REST Clients](https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html). Explicit timeouts turn an unbounded wait into a classified failure the caller can handle.

**Observability for partial failure.** A timeout, a retry, and a rejected call are different events. Track them separately: attempt count, final outcome, retry outcome, circuit state, bulkhead saturation, and latency by dependency. When an incident happens, these signals tell you whether the dependency is slow, the caller is amplifying load, or a local resource pool is exhausted.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1)

The lab's failure-mode classes are small and deterministic:

```text
atlas.distributed.failure
  FailureClassifier.java      retryable vs non-retryable status/exception
  RetryBudget.java            sliding-window retry budget with injected clock
  ExponentialBackoff.java     capped exponential delay plus bounded jitter
  Deadline.java               monotonic deadline based on a LongSupplier
  HttpDependencyClient.java   RestClient with explicit connect/read timeouts
```

`FailureClassifier` centralizes the retry decision so controllers, publishers, and consumers do not invent different rules:

```java
public static Kind classifyStatus(int statusCode) {
    if (statusCode == 408 || statusCode == 429 || statusCode >= 500) {
        return Kind.RETRYABLE;
    }
    return Kind.NON_RETRYABLE;
}

public static boolean isRetryable(Throwable failure) {
    return failure instanceof java.io.IOException;
}
```

A request deadline uses monotonic time and never returns a negative remaining duration:

```java
public static Deadline after(Duration timeout, LongSupplier nanoTime) {
    long now = nanoTime.getAsLong();
    return new Deadline(now + timeout.toNanos(), nanoTime);
}

public Duration remaining() {
    long remaining = deadlineNanos - nanoTime.getAsLong();
    return remaining <= 0 ? Duration.ZERO : Duration.ofNanos(remaining);
}
```

Backoff grows exponentially, caps at a maximum, and adds bounded jitter so retries from many clients spread out:

```java
public Duration delay(int attempt, RandomGenerator random) {
    long exponential = baseMillis;
    for (int i = 1; i < attempt && exponential < maxMillis; i++) {
        exponential = exponential > maxMillis / 2 ? maxMillis : exponential * 2;
    }
    long capped = Math.min(exponential, maxMillis);
    long jitter = (long) (capped * jitterRatio * random.nextDouble());
    return Duration.ofMillis(Math.min(capped + jitter, maxMillis));
}
```

The retry budget uses a sliding window and an injected `LongSupplier` so tests advance time without sleeping:

```java
public synchronized boolean tryAcquire() {
    long now = nanoTime.getAsLong();
    long cutoff = now - windowNanos;
    while (!retryTimes.isEmpty() && retryTimes.peekFirst() <= cutoff) {
        retryTimes.removeFirst();
    }
    if (retryTimes.size() >= maxRetries) {
        return false;
    }
    retryTimes.addLast(now);
    return true;
}
```

`HttpDependencyClient` uses Spring's `RestClient` with a `SimpleClientHttpRequestFactory` that sets both connect and read timeouts [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html):

```java
SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
factory.setConnectTimeout(connectTimeout);
factory.setReadTimeout(readTimeout);
this.client = RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(factory)
        .build();
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Explicit HTTP timeouts | `RestClient` + `SimpleClientHttpRequestFactory.setConnectTimeout/setReadTimeout` | Finite connect and read budgets [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html) |
| Boot HTTP client settings | `HttpClientSettings.withReadTimeout(...)` + `ClientHttpRequestFactoryBuilder.detect().build(settings)` | Consistent request-factory timeout configuration [Spring Boot: REST Clients](https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html) |
| Monotonic deadlines | `System.nanoTime()` / injected `LongSupplier` | Deadline math unaffected by wall-clock changes |
| Jitter source | `java.util.random.RandomGenerator` | Deterministic seeded tests and production randomness |
| Circuit breaker | Resilience4j 2.4.0 `CircuitBreaker` | State machine and sliding window [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker) |
| HTTP rate-limit signal | HTTP 429 + `Retry-After` | Tells clients how long to pause [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html) |

## 5. Alternatives and trade-offs

- **Short timeout vs long timeout:** a short read timeout fails fast and frees caller resources, but may reject slow requests that would have succeeded. A long timeout improves success for slow dependencies but increases resource occupancy and the blast radius of a stalled dependency. Choose the timeout from the dependency SLO and the caller's own request budget.
- **Retry vs fail fast:** retries hide transient faults and improve success rates, but add load during overload and require idempotency for writes [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/). For non-idempotent operations, fail fast or move the retry to a durable workflow with deduplication.
- **Fixed retry delay vs exponential backoff with jitter:** a fixed delay is easy to reason about but synchronizes clients and keeps pressure high; exponential backoff with jitter slows retries and spreads them, at the cost of higher tail latency for the caller.
- **Local retry budget vs no budget:** a budget bounds amplification during an outage and protects the dependency; with no budget every caller retries the full attempt count and multiplies traffic.
- **Circuit breaker vs bulkhead:** a breaker reacts to failure rates and stops calls to a degraded dependency; a bulkhead isolates concurrency so one slow dependency cannot consume every thread. Use both: the breaker decides whether to call, the bulkhead limits how much of the caller is exposed.
- **Fail fast vs graceful degradation:** returning a fallback can keep a user flow alive, but stale or partial data may be unacceptable. Prefer explicit degradation only where the product and data contract allow it [Google SRE: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/).

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Outbound HTTP call | Explicit connect + read timeout and deadline | Default infinite waits |
| 4xx validation/contract error | Return immediately | Retrying the same invalid request |
| 408/429/5xx or connection reset | Bounded retry if safe + backoff/jitter + budget | Unbounded immediate retry loops |
| Write request with side effects | Idempotency key or deduplication before retry | Retrying raw POST blindly |
| Dependency failing repeatedly | Circuit breaker with fallback | Keeping every caller in the wait path |
| Caller near capacity | Bulkhead, bounded queue, load shedding | Unbounded queues and thread growth |
| Slow but healthy dependency | Tune timeout to SLO; consider async work | Cutting timeout below valid p99 latency |

## 7. Production checklist

- [ ] Every HTTP client, database client, and message consumer has an explicit timeout or deadline.
- [ ] Deadlines use monotonic time and are propagated through nested calls.
- [ ] Retry rules classify status codes and exceptions; non-retryable failures stop immediately.
- [ ] Retryable writes are idempotent or deduplicated.
- [ ] Backoff includes jitter and a maximum delay; a retry budget caps amplification.
- [ ] Circuit breakers expose state changes and reject calls with a clear error.
- [ ] Bulkheads and queue limits protect shared pools; overload causes early rejection.
- [ ] Metrics separate original calls, retries, timeouts, circuit rejections, and fallback responses.
- [ ] Fault-injection tests cover slow, failing, and recovering dependencies.
- [ ] Runbooks describe how to raise timeouts safely and how to shed load during an incident.

## 8. Pitfalls

1. **Timeout only on connect:** the connection succeeds, then the read blocks forever. Set a read timeout too [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html).
2. **Retrying every exception:** a 400 or 409 will not improve on retry and wastes capacity; classify failures first [Azure: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry).
3. **Retry storms:** clients that retry at the same interval amplify overload. Add jitter and a budget [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).
4. **Ignoring in-flight work:** a server that finishes work after the caller timed out wastes resources and invites another retry [Google SRE: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/).
5. **Using wall-clock time for deadlines:** clock adjustments can extend or shorten a request timeout unexpectedly; use a monotonic source.
6. **Circuit breaker with no fallback or error contract:** fast failure is good only if callers know how to respond; define the error or fallback path.
7. **Unbounded queues:** queues hide overload until latency and memory explode; bound queues and shed work early [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/).

## 9. Verified example

Path: `code/java-distributed-systems/` — run `./gradlew --no-daemon test build`.

- `FailureModesTest` (5 tests): classifies 408/429/503 as retryable and 400/404/409 as non-retryable; proves `Deadline` decreases and clamps at zero; proves exponential backoff grows from 100 ms to a 1 s cap with jitter bounds; proves the sliding-window budget allows two retries then rejects and resets after the window; proves 20 failing requests produce 22 dependency calls when the budget has two tokens.
- `HttpTimeoutTest` (2 tests): starts a real JDK `HttpServer` with `/fast` and `/slow` (300 ms delay); a `RestClient` with a 50 ms read timeout returns `"ok"` from `/fast` and throws `ResourceAccessException` for `/slow`.
- The whole lab passes 40 tests on Java 27, Spring Boot 4.2.1, Resilience4j 2.4.0, Caffeine 3.3.1, PostgreSQL 19.0, and Redis 8.12.2.

## 10. Self-check

1. Why is a timeout an unknown outcome rather than proof that the dependency did not process the request?
2. Which status codes and exceptions belong in the retryable class, and why?
3. How do exponential backoff, jitter, and a retry budget differ in the problem they solve?
4. What do the circuit breaker states Closed, Open, and Half-Open do?
5. How does a long queue turn a slow dependency into a cascading failure?
6. Where do you configure connect and read timeouts on a Spring `RestClient`?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [AWS Builder Library: Challenges with distributed systems](https://aws.amazon.com/builders-library/challenges-with-distributed-systems/) | official | Independent failures, nondeterminism, network fault modes, UNKNOWN outcomes | 2026-12-23 |
| 2 | [AWS Builder Library: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) | official | Retry amplification, token-bucket budget, jitter | 2026-12-23 |
| 3 | [Azure Architecture Center: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry) | official | Transient failure retry policy | 2026-12-23 |
| 4 | [Azure Architecture Center: Circuit Breaker pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker) | official | Circuit breaker states | 2026-12-23 |
| 5 | [Google SRE Book: Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/) | official | Queue growth, retries, early rejection, load shedding | 2026-12-23 |
| 6 | [Google SRE Book: Handling Overload](https://sre.google/sre-book/handling-overload/) | official | Client-side throttling and early rejection | 2026-12-23 |
| 7 | [RFC 6585: Additional HTTP Status Codes](https://www.rfc-editor.org/rfc/rfc6585.html) | official | HTTP 429 and Retry-After | 2026-12-23 |
| 8 | [Spring Framework 7.1.1: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html) | official | `RestClient` and request factories | 2026-12-23 |
| 9 | [Spring Boot 4.2: REST Clients](https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html) | official | `HttpClientSettings.withReadTimeout` | 2026-12-23 |
| 10 | [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker) | official | Breaker states and sliding window | 2026-12-23 |
| 11 | `sources/excerpts/10-failure-modes-and-partial-failure.md` | internal | Packet excerpts, book locators, lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-distributed-systems/`), and verification record.
