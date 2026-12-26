---
id: packet.10.resilience-patterns
chapter: 10.resilience-patterns
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", resilience4j: "2.4.0" }
status: complete
---

# Research Packet: Resilience Patterns

## Official excerpts (accessed 2026-12-23)

- Resilience4j: CircuitBreaker — https://resilience4j.readme.io/docs/circuitbreaker
  - The CircuitBreaker is a finite state machine with CLOSED, OPEN, and HALF_OPEN states (plus special states METRICS_ONLY, DISABLED, FORCED_OPEN).
  - A count-based sliding window aggregates the last N calls; a time-based window aggregates calls from the last N seconds.
  - The breaker moves from CLOSED to OPEN when the failure rate or slow-call rate reaches the configured threshold; OPEN calls fail with `CallNotPermittedException`; after the wait duration, HALF_OPEN permits a configured number of probe calls.
- Resilience4j: Retry — https://resilience4j.readme.io/docs/retry
  - `RetryConfig` defaults include `maxAttempts` 3, `waitDuration` 500 ms, and `intervalFunction`; retry exceptions and ignored exceptions can be configured by type.
  - Interval functions include fixed wait, exponential backoff (`IntervalFunction.ofExponentialBackoff()`), and randomized intervals.
- Resilience4j: Bulkhead — https://resilience4j.readme.io/docs/bulkhead
  - A `SemaphoreBulkhead` limits concurrent executions with a semaphore; a `FixedThreadPoolBulkhead` uses a bounded queue and a fixed thread pool.
  - Config defaults include `maxConcurrentCalls` 25 and `maxWaitDuration` 0; a saturated bulkhead rejects calls when no wait time is allowed, and the lab asserts the rejection is `BulkheadFullException`.
- Resilience4j: RateLimiter — https://resilience4j.readme.io/docs/ratelimiter
  - The RateLimiter refreshes permissions every `limitRefreshPeriod` up to `limitForPeriod`; `timeoutDuration` controls how long a caller waits for a permission.
  - A caller that cannot get a permission within the timeout receives `RequestNotPermitted`.
- Resilience4j: TimeLimiter — https://resilience4j.readme.io/docs/timeout
  - `TimeLimiterConfig` sets `timeoutDuration` and `cancelRunningFuture`; `executeFutureSupplier` and completion-stage decoration apply the timeout to a future or completion stage; the lab calls `executeFutureSupplier`.
- Resilience4j Maven metadata — https://repo1.maven.org/maven2/io/github/resilience4j/resilience4j-core/maven-metadata.xml
  - Maven Central lists 2.4.0 as the latest release; the lab uses the 2.4.0 `resilience4j-retry`, `resilience4j-circuitbreaker`, `resilience4j-bulkhead`, `resilience4j-ratelimiter`, and `resilience4j-timelimiter` modules. The readme.io documentation pages are not labelled 2.4.0, so the version evidence is the Maven metadata and the compiled/tested lab.
- AWS Builders Library: Timeouts, retries, and backoff with jitter — https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/
  - Retries can amplify overload; limit retries with a local token-bucket budget and use backoff with jitter to avoid synchronized retries.
- Azure Architecture Center: Retry pattern — https://learn.microsoft.com/en-us/azure/architecture/patterns/retry
  - Retry only transient failures, with a maximum attempt count and incremental or exponential delay; retry policy should match the failure type.
- Azure Architecture Center: Circuit Breaker pattern — https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker
  - Closed counts failures and passes calls; Open fails fast and starts a timer; Half-Open allows a limited probe after the timer expires.
- Google SRE Book: Handling Overload — https://sre.google/sre-book/handling-overload/
  - Rejecting over-quota work quickly (client-side throttling) consumes far fewer resources than processing it; overload handling includes load shedding.
- RFC 6585: Additional HTTP Status Codes — https://www.rfc-editor.org/rfc/rfc6585.html
  - HTTP 429 Too Many Requests may carry a `Retry-After` header that tells the client how long to wait before retrying.
- Spring Framework 7.1.1: REST Clients — https://docs.spring.io/spring-framework/reference/integration/rest-clients.html
  - `RestClient` uses a `ClientHttpRequestFactory`; `SimpleClientHttpRequestFactory` is available as a simple default and supports connect/read timeouts.
- Spring Boot 4.2: REST Clients — https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html
  - Boot's `HttpClientSettings` supports `withReadTimeout(Duration)` and builds a request factory through `ClientHttpRequestFactoryBuilder.detect().build(settings)`.

## Books (in-scope locators)

- *Release It!* 2e: Circuit Breaker, Bulkhead, timeout, fail-fast, and stability antipatterns.
- *Site Reliability Engineering*: handling overload, client-side throttling, load shedding, and graceful degradation.
- *Understanding Distributed Systems* 2e: retries, timeouts, backoff, idempotency, and failure isolation.

## Lab evidence (`code/java-distributed-systems/`, 2026-12-23)

- `resilience.ResiliencePatternsTest` (8 tests): retry succeeds after transient failures; non-retryable exception stops retry; circuit breaker opens after threshold and rejects with `CallNotPermittedException`; half-open probe closes breaker; bulkhead rejects a second concurrent call with `BulkheadFullException`; rate limiter permits two calls and rejects the third with `RequestNotPermitted`; `TimeLimiter` times out a 300 ms call with a 30 ms budget; `ResilientCatalogClient` uses a fallback when the circuit is open.
- `failure.HttpTimeoutTest` (2 tests): real `HttpServer` slow endpoint exceeds the 50 ms `RestClient` read timeout and raises `ResourceAccessException`; fast endpoint succeeds.
- Lab configuration: Resilience4j 2.4.0 core modules with explicit decorators in `ResilienceDecorators`; `ResilienceConfig` defines catalog breaker, retry, and time limiter beans.
