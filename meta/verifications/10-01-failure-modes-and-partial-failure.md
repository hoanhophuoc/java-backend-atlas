---
chapter: 10.failure-modes-and-partial-failure
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Failure Modes and Partial Failure

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | Distributed systems have independent failures and nondeterminism; network fault modes and UNKNOWN/unpredictable outcomes are normal conditions. | AWS Builders Library: Challenges with distributed systems | yes |
| 2 | Retries can increase load during overload; not every request is safe to retry; AWS limits retries locally with a token bucket (retry while tokens exist, then fixed rate); backoff with jitter spreads retries. | AWS Builders Library: Timeouts, retries, and backoff with jitter | yes |
| 3 | Retry handles transient failures with incremental or exponential delay and stops after a maximum number of attempts. | Azure Architecture Center: Retry pattern | yes |
| 4 | Circuit breaker has Closed, Open, and Half-Open states; Open fails immediately and starts a timeout before a probe. | Azure Architecture Center: Circuit Breaker pattern | yes |
| 5 | Long queues, work outliving client deadlines, retries, and early rejection/load shedding drive cascading failure; client-side throttling rejects over-quota work cheaply. | Google SRE: Addressing Cascading Failures; Handling Overload | yes |
| 6 | HTTP 429 Too Many Requests MAY include Retry-After. | RFC 6585 | yes |
| 7 | `RestClient` uses a `ClientHttpRequestFactory` such as `SimpleClientHttpRequestFactory`; Boot 4.2 supports `HttpClientSettings.withReadTimeout` and `ClientHttpRequestFactoryBuilder.detect().build(settings)`. | Spring Framework 7.1.1 REST Clients; Spring Boot 4.2 REST Clients | yes |
| 8 | Resilience4j CircuitBreaker uses CLOSED/OPEN/HALF_OPEN with a count/time sliding window and `CallNotPermittedException`; Maven Central lists 2.4.0. | Resilience4j CircuitBreaker docs; Maven metadata | yes |
| 9 | Lab has `FailureModesTest` (5 tests) and `HttpTimeoutTest` (2 tests), including a real `HttpServer` slow endpoint and 50 ms read timeout, in a 40-test module on Java 27 / Boot 4.2.1. | Local `code/java-distributed-systems/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-distributed-systems` — 40 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS. Findings applied: the phrase "partial or transient failures" belongs to the AWS timeouts/retries article, not the challenges article, so the attribution was corrected; the AWS mechanism is a token-bucket retry limit, while the per-client retry budget is described by Google SRE, so the chapter now separates the two and cites Google SRE for retry budgets. Version evidence for Resilience4j is the Maven metadata and compiled lab; readme.io pages are not labelled 2.4.0.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
