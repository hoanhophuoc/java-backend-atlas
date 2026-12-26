---
id: 10.resilience-patterns
title: "Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads"
part: 10-distributed-systems
chapter: 3
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
  resilience4j: "2.4.0"
sources:
  - id: resilience4j-circuitbreaker-docs
    type: official
    locator: "Resilience4j: CircuitBreaker"
    url: "https://resilience4j.readme.io/docs/circuitbreaker"
  - id: resilience4j-retry-docs
    type: official
    locator: "Resilience4j: Retry"
    url: "https://resilience4j.readme.io/docs/retry"
  - id: resilience4j-bulkhead-docs
    type: official
    locator: "Resilience4j: Bulkhead"
    url: "https://resilience4j.readme.io/docs/bulkhead"
  - id: resilience4j-ratelimiter-docs
    type: official
    locator: "Resilience4j: RateLimiter"
    url: "https://resilience4j.readme.io/docs/ratelimiter"
  - id: resilience4j-timelimiter-docs
    type: official
    locator: "Resilience4j: TimeLimiter"
    url: "https://resilience4j.readme.io/docs/timeout"
  - id: resilience4j-maven-metadata
    type: official
    locator: "Resilience4j core Maven metadata"
    url: "https://repo1.maven.org/maven2/io/github/resilience4j/resilience4j-core/maven-metadata.xml"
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
  - id: packet-10-resilience-patterns
    type: internal
    locator: "sources/excerpts/10-resilience-patterns.md"
prerequisites:
  - 10.failure-modes-and-partial-failure
related:
  - 10.idempotency-and-delivery-guarantees
  - 10.distributed-caching
tags:
  - distributed-systems
  - resilience
  - resilience4j
  - retry
  - circuit-breaker
  - bulkhead
  - rate-limiting
---

# Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads

> **TL;DR.** Resilience patterns limit how a dependency failure spreads into the caller. Give every remote call a timeout; retry only classified transient failures with exponential backoff, jitter, and a budget; stop calling a failing dependency with a circuit breaker; isolate concurrency with a bulkhead; and reject overload early with a rate limiter or load shedding. Resilience4j 2.4.0 provides explicit core modules for these patterns [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker). The lab verifies retry, circuit breaker states, half-open recovery, bulkhead rejection, rate limiting, timeouts, fallback, and real HTTP read timeouts on Java 27 and Spring Boot 4.2.1.

## 1. Why it matters / mental model

A resilient caller does not wait forever, does not retry blindly, and does not let one slow dependency consume all of its resources. These goals are different, so they need different controls:

```text
                   ┌───────────── caller request ─────────────┐
                   │ TimeLimiter / HTTP timeout bounds wait   │
                   │ RateLimiter bounds requests per cycle    │
                   │ Bulkhead bounds concurrent calls         │
                   │ Retry repeats transient failures         │
                   │ CircuitBreaker stops calls when failing  │
                   └───────────────────┬──────────────────────┘
                                       ▼
                                  dependency
```

A retry improves the chance of success on a transient fault, but adds load to a dependency that may already be overloaded [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/). A circuit breaker improves failure speed but returns an error or fallback instead of a real answer. A bulkhead protects the caller's thread and connection pools at the cost of rejecting excess concurrency. A rate limiter protects a dependency's capacity and tells clients to slow down, using HTTP 429 with `Retry-After` when the limit is exposed over HTTP [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html).

Learning outcomes:

- configure retry attempts, wait intervals, and exception classification with Resilience4j 2.4.0;
- explain Closed, Open, and Half-Open circuit breaker behavior and sliding windows;
- isolate concurrency with semaphore or thread-pool bulkheads;
- apply per-period rate limits and return a clear quota error;
- bound slow calls with `TimeLimiter` and explicit HTTP read timeouts;
- compose decorators in a deliberate order and provide a safe fallback;
- test each pattern deterministically.

## 2. How it works (deep dive)

**Retry.** `RetryConfig` controls `maxAttempts` (default 3), the wait interval (default 500 ms), and which exceptions are retried or ignored [Resilience4j: Retry](https://resilience4j.readme.io/docs/retry). Interval functions include fixed waits, exponential backoff via `IntervalFunction.ofExponentialBackoff()`, and randomized intervals. Retry only failures that can improve on a new attempt: Azure recommends matching the retry policy to the failure type and stopping after a maximum number of attempts [Azure: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry). Do not retry validation errors, authorization failures, or non-idempotent writes without deduplication.

**Circuit breaker.** Resilience4j implements CLOSED, OPEN, and HALF_OPEN states (plus METRICS_ONLY, DISABLED, and FORCED_OPEN). In CLOSED, calls pass and outcomes are stored in a count-based sliding window of the last N calls or a time-based window of the last N seconds. When the failure rate or slow-call rate reaches the threshold, the breaker moves to OPEN. OPEN calls fail immediately with `CallNotPermittedException`. After the wait duration, HALF_OPEN permits a configured number of probe calls so the caller can discover recovery [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker). Azure describes the same Closed, Open, and Half-Open behavior and notes that the Open state starts a timeout before a probe is allowed [Azure: Circuit Breaker pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker).

**Bulkhead.** A semaphore bulkhead allows at most `maxConcurrentCalls` executions to enter at once; additional callers wait up to `maxWaitDuration` or are rejected. A fixed-thread-pool bulkhead runs calls on a bounded queue and fixed pool, isolating blocking work from the caller's threads [Resilience4j: Bulkhead](https://resilience4j.readme.io/docs/bulkhead). With `maxWaitDuration` set to zero, a saturated bulkhead rejects immediately, which is the right default for interactive calls: the caller fails fast instead of queueing behind a slow dependency. The lab asserts the rejection is `BulkheadFullException` in Resilience4j 2.4.0.

**Rate limiter.** A Resilience4j rate limiter refreshes permissions every `limitRefreshPeriod` up to `limitForPeriod`; `timeoutDuration` controls how long a caller waits for a permission before receiving `RequestNotPermitted` [Resilience4j: RateLimiter](https://resilience4j.readme.io/docs/ratelimiter). Use a rate limiter to protect a dependency or enforce a tenant quota. At the HTTP boundary, translate a rejected request into HTTP 429 and include `Retry-After` when the client should wait [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html).

**Time limiter and timeouts.** `TimeLimiterConfig` sets `timeoutDuration` and `cancelRunningFuture`; `executeFutureSupplier` and completion-stage decoration apply the deadline to a future or completion stage [Resilience4j: TimeLimiter](https://resilience4j.readme.io/docs/timeout). The lab calls `executeFutureSupplier` with an executor that submits the task. For HTTP calls, configure timeouts at the client layer too. Spring Framework 7.1.1's `RestClient` uses a `ClientHttpRequestFactory`; `SimpleClientHttpRequestFactory` has connect and read timeout setters [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html). Spring Boot 4.2 exposes `HttpClientSettings.withReadTimeout(...)` and builds a request factory with `ClientHttpRequestFactoryBuilder.detect().build(settings)` [Spring Boot: REST Clients](https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html).

**Composition order.** Order decorators by the question each one answers. A common order puts the circuit breaker closest to the dependency so the breaker observes raw dependency outcomes, then retry outside it so each attempt is gated by the breaker. Rate limiting and bulkheads are caller-side admission controls and can sit outside retry when the goal is to bound total attempts, or inside when each attempt needs concurrency isolation. Timeouts wrap the actual call. The important rule is to write the order explicitly and test it: an open breaker must not be retried into a loop of `CallNotPermittedException`.

**Fallback and degradation.** A fallback must preserve the API contract. Returning cached data, a default, or a clear `503`/`429` error is valid only when the caller can act on it. Google SRE's overload guidance emphasizes failing early and cheaply so the service preserves capacity for work it can still complete [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/). Fallbacks that silently return incorrect business data are worse than a clear error.

**Observability.** Emit metrics for attempts, successes, failures, retry outcomes, circuit state transitions, rejected calls, bulkhead saturation, rate-limiter rejections, and fallback use. Separate original client requests from retry attempts so an incident review can distinguish "dependency slow" from "retry storm".

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Resilience4j 2.4.0)

The lab keeps Resilience4j explicit and uses the 2.4.0 core modules (version verified from Maven metadata; the documentation pages are not version-labelled 2.4.0) instead of hiding policy in annotations:

```text
bible.distributed.resilience
  ResilienceDecorators.java     retry, circuitBreaker, bulkhead, rateLimiter, timeLimiter
  ResilienceConfig.java         catalogCircuitBreaker, catalogRetry, catalogTimeLimiter beans
  ResilientCatalogClient.java   breaker + retry + fallback composition
```

Decorators are small wrappers around Resilience4j's static helpers:

```java
public static <T> Supplier<T> retry(Retry retry, Supplier<T> call) {
    return Retry.decorateSupplier(retry, call);
}

public static <T> Supplier<T> circuitBreaker(CircuitBreaker breaker, Supplier<T> call) {
    return CircuitBreaker.decorateSupplier(breaker, call);
}

public static <T> T withTimeLimiter(TimeLimiter timeLimiter, ExecutorService executor, Callable<T> call)
        throws Exception {
    return timeLimiter.executeFutureSupplier(() -> executor.submit(call));
}
```

The catalog client puts retry outside the circuit breaker, ignores `CallNotPermittedException` during retry, and returns a fallback when the guarded call fails:

```java
public String fetch(Supplier<String> remote, Supplier<String> fallback) {
    Supplier<String> guarded = ResilienceDecorators.retry(
            retry, ResilienceDecorators.circuitBreaker(circuitBreaker, remote));
    try {
        return guarded.get();
    } catch (RuntimeException failure) {
        return fallback.get();
    }
}
```

The Spring configuration defines the breaker, retry, and time-limiter beans with explicit thresholds and short test-friendly durations:

```java
@Bean
CircuitBreaker catalogCircuitBreaker() {
    return CircuitBreaker.of("catalog-dependency", CircuitBreakerConfig.custom()
            .failureRateThreshold(50)
            .slidingWindowSize(4)
            .minimumNumberOfCalls(4)
            .waitDurationInOpenState(Duration.ofMillis(50))
            .permittedNumberOfCallsInHalfOpenState(1)
            .build());
}

@Bean
Retry catalogRetry() {
    return Retry.of("catalog-dependency", RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofMillis(5))
            .retryExceptions(IOException.class, IllegalStateException.class)
            .ignoreExceptions(CallNotPermittedException.class, IllegalArgumentException.class)
            .build());
}
```

HTTP timeouts are configured on the request factory as shown in Chapter 1:

```java
SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
factory.setConnectTimeout(connectTimeout);
factory.setReadTimeout(readTimeout);
RestClient client = RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(factory)
        .build();
```

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / pattern | What it provides |
|---|---|---|
| Retry policy | Resilience4j 2.4.0 module `RetryConfig` + `Retry.decorateSupplier` | Bounded attempts, exception classification, interval functions [Resilience4j: Retry](https://resilience4j.readme.io/docs/retry) |
| Circuit breaker | `CircuitBreakerConfig` count/time sliding window | Open/Half-Open state machine with `CallNotPermittedException` [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker) |
| Bulkhead | `SemaphoreBulkhead` / `FixedThreadPoolBulkhead` | Bounded concurrent execution [Resilience4j: Bulkhead](https://resilience4j.readme.io/docs/bulkhead) |
| Rate limiter | `RateLimiterConfig.limitForPeriod/limitRefreshPeriod` | Quota enforcement with `RequestNotPermitted` [Resilience4j: RateLimiter](https://resilience4j.readme.io/docs/ratelimiter) |
| Time limiter | `TimeLimiterConfig.timeoutDuration/cancelRunningFuture` | Timeout for `Future`/`CompletionStage` [Resilience4j: TimeLimiter](https://resilience4j.readme.io/docs/timeout) |
| HTTP timeout | `SimpleClientHttpRequestFactory` or Boot `HttpClientSettings.withReadTimeout` | Finite connect and read wait [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html) |
| Version pin | Resilience4j 2.4.0 core modules | Same version across breaker, retry, bulkhead, rate limiter, time limiter [Maven metadata](https://repo1.maven.org/maven2/io/github/resilience4j/resilience4j-core/maven-metadata.xml) |

## 5. Alternatives and trade-offs

- **Resilience4j decorators vs annotations:** explicit decorators make order, configuration, and fallback visible in code and easy to unit test. Annotations reduce boilerplate in larger services but hide ordering and make edge cases less obvious. The lab uses explicit decorators; annotations are fine when the composition is standardized.
- **Retry outside vs inside breaker:** retry outside the breaker retries each breaker decision and can trip the breaker after repeated failures; retry inside the breaker retries a single breaker record and may let a dependency fail more quietly. Choose deliberately and test how `CallNotPermittedException` is handled.
- **Semaphore bulkhead vs thread-pool bulkhead:** semaphore bulkheads work across blocking and non-blocking I/O models and preserve the caller thread; fixed thread pools isolate blocking calls but add queueing and thread management. Use a semaphore for outbound HTTP with virtual threads or async clients; use a bounded pool when you must isolate blocking work.
- **Rate limiter vs load shedding:** rate limiting enforces a steady quota; load shedding drops work when capacity is exhausted regardless of quota [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/). Combine them: per-tenant quotas plus server-side shed when latency or queue depth crosses a threshold.
- **Circuit breaker vs timeout:** a timeout bounds one call; a breaker learns from multiple outcomes and stops calls during a longer outage. A short timeout can trip a breaker faster, while a long timeout with a breaker protects resources after enough failures are observed.
- **Fixed fallback vs adaptive degradation:** a fixed cached response is predictable but can be stale; adaptive degradation serves cheaper results when overloaded [Google SRE: Handling Overload](https://sre.google/sre-book/handling-overload/). Both need explicit metrics and user-facing contracts.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Transient timeout on safe read | Retry 2-3 times with backoff + jitter + budget | Unbounded retries |
| Non-idempotent write failure | Idempotency key or do not retry | Blind POST retry |
| Dependency fails repeatedly | Circuit breaker with error/fallback | Waiting on every request |
| One dependency saturates caller | Bulkhead with bounded concurrency | Shared unbounded pool |
| Tenant exceeds quota | Rate limiter + HTTP 429 `Retry-After` | Silent slowdown of all tenants |
| Slow dependency call | TimeLimiter and HTTP read timeout | Waiting indefinitely |
| Overload at server | Load shedding and early rejection | Growing unbounded queues |
| Circuit open | Clear 503/fallback with metrics | Retrying `CallNotPermittedException` |

## 7. Production checklist

- [ ] Timeouts cover connect, read, and total request budget.
- [ ] Retry configuration lists retryable and ignored exception types explicitly.
- [ ] Backoff includes jitter and a maximum delay; a retry budget caps retry volume.
- [ ] Circuit breakers have thresholds, wait durations, and half-open probe counts tuned to the dependency.
- [ ] Bulkheads bound concurrency per dependency; saturation rejects or degrades predictably.
- [ ] Rate limits map to HTTP 429 and `Retry-After` where clients consume an API.
- [ ] Decorator order is documented and covered by tests.
- [ ] Fallbacks are contract-safe and never hide corrupt data.
- [ ] Metrics expose state changes, rejections, timeouts, retries, and fallback counts.
- [ ] Fault-injection tests exercise slow calls, transient failures, sustained failures, and recovery.

## 8. Pitfalls

1. **Retrying inside the circuit breaker:** a retry loop around a single breaker call can hide multiple failed attempts from the breaker's window. Keep retry and breaker order explicit and test it.
2. **Retrying `CallNotPermittedException`:** when the breaker is open, retrying adds load without contacting the dependency. Ignore the exception in the retry policy and fail fast or use fallback [Resilience4j: Retry](https://resilience4j.readme.io/docs/retry).
3. **Zero wait duration plus synchronous callers:** retries with no delay hammer a failing dependency; use backoff with jitter [AWS: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).
4. **Bulkhead with unbounded wait:** a large `maxWaitDuration` turns rejection into a long queue that holds caller threads. Bound wait time and queue size [Resilience4j: Bulkhead](https://resilience4j.readme.io/docs/bulkhead).
5. **Rate limiter with no client contract:** returning a generic 500 instead of 429/`Retry-After` prevents clients from backing off correctly [RFC 6585](https://www.rfc-editor.org/rfc/rfc6585.html).
6. **Timeout only at one layer:** a `TimeLimiter` without an HTTP read timeout leaves the underlying socket alive; set timeouts at the transport layer too [Spring Framework: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html).
7. **Closing the breaker too eagerly:** half-open should permit a small number of probes; permitting all traffic at once can re-open immediately or overload a recovering dependency [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker).
8. **Fallback that changes semantics:** returning an empty success response when data is unavailable can cause downstream corruption; prefer an explicit error or documented degraded response.

## 9. Verified example

Path: `code/java-distributed-systems/` — run `./gradlew --no-daemon test build`.

- `ResiliencePatternsTest` (8 tests): retry succeeds on the third attempt after two transient `IllegalStateException`s; non-retryable `IllegalArgumentException` stops after one attempt; circuit breaker opens after two failures in a two-call window and rejects the third call with `CallNotPermittedException`; half-open probe returns success and closes the breaker; semaphore bulkhead rejects a second concurrent call while the first is blocked; rate limiter permits two calls and rejects the third with `RequestNotPermitted`; `TimeLimiter` returns `"fast"` and throws `TimeoutException` for a 300 ms call under a 30 ms budget; `ResilientCatalogClient` returns fallback while the breaker opens and makes only two remote calls.
- `HttpTimeoutTest` (2 tests): a 300 ms slow endpoint exceeds a 50 ms `RestClient` read timeout and throws `ResourceAccessException`; a fast endpoint returns `"ok"`.
- The module uses Resilience4j 2.4.0 core modules and passes 40 tests in total.

## 10. Self-check

1. Which failures should a retry policy retry, and which should it ignore?
2. What triggers the transition from CLOSED to OPEN, and what happens during HALF_OPEN?
3. When should you choose a semaphore bulkhead instead of a fixed-thread-pool bulkhead?
4. How does a rate limiter differ from a load shedder?
5. How do `TimeLimiter` and HTTP read timeout complement each other?
6. Why should `CallNotPermittedException` be ignored by a retry policy?
7. What makes a fallback contract-safe?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Resilience4j: CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker) | official | States, sliding windows, half-open probes | 2026-12-23 |
| 2 | [Resilience4j: Retry](https://resilience4j.readme.io/docs/retry) | official | Attempts, intervals, exception filters | 2026-12-23 |
| 3 | [Resilience4j: Bulkhead](https://resilience4j.readme.io/docs/bulkhead) | official | Semaphore and thread-pool bulkheads | 2026-12-23 |
| 4 | [Resilience4j: RateLimiter](https://resilience4j.readme.io/docs/ratelimiter) | official | Permissions, refresh period, timeout | 2026-12-23 |
| 5 | [Resilience4j: TimeLimiter](https://resilience4j.readme.io/docs/timeout) | official | Timeout config and future decoration | 2026-12-23 |
| 6 | [Resilience4j core Maven metadata](https://repo1.maven.org/maven2/io/github/resilience4j/resilience4j-core/maven-metadata.xml) | official | 2.4.0 latest release | 2026-12-23 |
| 7 | [AWS Builder Library: Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) | official | Retry budget and jitter | 2026-12-23 |
| 8 | [Azure Architecture Center: Retry pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/retry) | official | Transient failure policy | 2026-12-23 |
| 9 | [Azure Architecture Center: Circuit Breaker pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker) | official | Breaker states | 2026-12-23 |
| 10 | [Google SRE Book: Handling Overload](https://sre.google/sre-book/handling-overload/) | official | Early rejection and load shedding | 2026-12-23 |
| 11 | [RFC 6585: Additional HTTP Status Codes](https://www.rfc-editor.org/rfc/rfc6585.html) | official | HTTP 429 and Retry-After | 2026-12-23 |
| 12 | [Spring Framework 7.1.1: REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html) | official | `RestClient` request factory timeouts | 2026-12-23 |
| 13 | [Spring Boot 4.2: REST Clients](https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html) | official | `HttpClientSettings.withReadTimeout` | 2026-12-23 |
| 14 | `sources/excerpts/10-resilience-patterns.md` | internal | Packet excerpts, book locators, lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-distributed-systems/`), and verification record.
