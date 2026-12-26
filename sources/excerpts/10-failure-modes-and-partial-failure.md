---
id: packet.10.failure-modes-and-partial-failure
chapter: 10.failure-modes-and-partial-failure
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Failure Modes and Partial Failure

## Official excerpts (accessed 2026-12-23)

- AWS Builders Library: Challenges with distributed systems — https://aws.amazon.com/builders-library/challenges-with-distributed-systems/
  - Distributed systems have two interrelated problems: independent failures and nondeterminism. Network fault modes and UNKNOWN or unpredictable outcomes are normal operating conditions, not rare edge cases; designs must handle them explicitly.
- AWS Builders Library: Timeouts, retries, and backoff with jitter — https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/
  - Retries can increase load on a system that is already failing because it is approaching overload; not every request is safe to retry. The article also covers partial or transient failures.
  - AWS limits retries locally with a token bucket: calls can retry while tokens exist, then retry at a fixed rate after the bucket is exhausted. Google SRE also describes a per-client retry budget.
  - Backoff with jitter spreads retries so clients do not retry in lockstep, and timeouts bound how long a caller waits for a dependency.
- Azure Architecture Center: Retry pattern — https://learn.microsoft.com/en-us/azure/architecture/patterns/retry
  - The retry pattern handles transient failures by retrying a failed operation transparently, using a retry policy that matches the failure type.
  - Retry delays can be incremental or exponential, and retries stop after a configured maximum number of attempts.
- Azure Architecture Center: Circuit Breaker pattern — https://learn.microsoft.com/en-us/azure/architecture/patterns/circuit-breaker
  - The circuit breaker states are Closed (calls pass while failures are counted), Open (calls fail immediately and a timeout starts), and Half-Open (a limited probe is allowed after the timeout).
- Google SRE Book: Addressing Cascading Failures — https://sre.google/sre-book/addressing-cascading-failures/
  - Excessively long queues increase latency and memory; when work outlives client deadlines, the server wastes effort and clients may retry, creating more overload.
  - Overloaded servers should fail early and cheaply, and use load shedding and graceful degradation to protect capacity.
- Google SRE Book: Handling Overload — https://sre.google/sre-book/handling-overload/
  - Client-side throttling rejects requests quickly when a caller is over quota; rejecting early consumes far fewer resources than processing the request.
  - Overload handling includes server-side rejection and load shedding so the service keeps serving what it can.
- RFC 6585: Additional HTTP Status Codes — https://www.rfc-editor.org/rfc/rfc6585.html
  - HTTP 429 Too Many Requests indicates the client sent too many requests; the response MAY include Retry-After to say how long to wait before a new request.
- Spring Framework 7.1.1: REST Clients — https://docs.spring.io/spring-framework/reference/integration/rest-clients.html
  - `RestClient` is the synchronous fluent HTTP client; callers configure a `ClientHttpRequestFactory` such as `SimpleClientHttpRequestFactory` or `JdkClientHttpRequestFactory`.
- Spring Boot 4.2: REST Clients — https://docs.spring.io/spring-boot/4.2/reference/io/rest-client.html
  - Boot's HTTP client settings include `withReadTimeout(...)`; the reference builds a request factory with `ClientHttpRequestFactoryBuilder.detect().build(settings)` and applies it to `RestClient.Builder`.
- Resilience4j: CircuitBreaker — https://resilience4j.readme.io/docs/circuitbreaker
  - The CircuitBreaker is a finite state machine with CLOSED, OPEN, and HALF_OPEN states; it aggregates outcomes in a count-based or time-based sliding window and rejects calls with `CallNotPermittedException` when OPEN.

## Books (in-scope locators)

- *Designing Data-Intensive Applications* 2e: partial failure, unreliable networks, clocks and ordering, CAP/PACELC, replication and consensus.
- *Release It!* 2e: stability patterns such as timeouts, circuit breakers, bulkheads, and load shedding; stability antipatterns such as retry storms and cascading failure.
- *Understanding Distributed Systems* 2e: failure models, timeouts, retries, idempotency, and distributed system trade-offs.
- *Site Reliability Engineering*: overload handling, cascading failures, and graceful degradation (also online at sre.google).

## Lab evidence (`code/java-distributed-systems/`, 2026-12-23)

- `failure.FailureModesTest` (5 tests): retryable status/exception classification; monotonic `Deadline` remaining time; exponential backoff cap and jitter bounds; sliding-window `RetryBudget`; retry amplification limited to client requests plus budget tokens.
- `failure.HttpTimeoutTest` (2 tests): a real JDK `HttpServer` serves `/fast` and delays `/slow` by 300 ms; `HttpDependencyClient` uses a `RestClient` with 50 ms read timeout, returns `"ok"` for `/fast`, and throws `ResourceAccessException` for `/slow`.
- The module includes `java-distributed-systems` on Java 27 and Spring Boot 4.2.1; the full lab passes 40 tests.
