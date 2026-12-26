---
chapter: 10.resilience-patterns
verifier: independent researcher-web source check (fresh context)
date: 2026-12-23
result: pass
---

# Verification: Resilience

## Claims checked

| # | Claim | Source | Match? |
|---|---|---|---|
| 1 | CircuitBreaker has CLOSED/OPEN/HALF_OPEN states, count-based and time-based sliding windows, failure/slow-call thresholds, `CallNotPermittedException`, wait duration, and half-open permitted calls. | Resilience4j: CircuitBreaker | yes |
| 2 | Retry defaults include `maxAttempts` 3 and `waitDuration` 500 ms; exception filters and exponential/random interval functions exist. | Resilience4j: Retry | yes |
| 3 | Bulkhead offers `SemaphoreBulkhead` and `FixedThreadPoolBulkhead`; defaults include `maxConcurrentCalls` 25 and `maxWaitDuration` 0; saturated calls are rejected. | Resilience4j: Bulkhead | yes |
| 4 | RateLimiter refreshes permissions each `limitRefreshPeriod` up to `limitForPeriod`; `timeoutDuration` bounds waiting and rejection raises `RequestNotPermitted`. | Resilience4j: RateLimiter | yes |
| 5 | TimeLimiter sets `timeoutDuration` and `cancelRunningFuture`; `executeFutureSupplier` and completion-stage decoration apply the timeout. | Resilience4j: TimeLimiter | yes |
| 6 | Resilience4j core 2.4.0 is the latest Maven Central release; the lab uses 2.4.0 core modules. | Maven metadata; local Gradle build | yes |
| 7 | Retries can amplify overload; a token-bucket limit and backoff with jitter reduce retry storms. | AWS Builders Library: Timeouts, retries, and backoff with jitter | yes |
| 8 | Retry handles transient failures with a maximum attempt count; circuit breaker uses Closed/Open/Half-Open; early rejection protects capacity; HTTP 429 may include Retry-After. | Azure Retry/Circuit Breaker patterns; Google SRE Handling Overload; RFC 6585 | yes |
| 9 | `RestClient` uses a `ClientHttpRequestFactory`; `SimpleClientHttpRequestFactory` supports timeouts; Boot 4.2 `HttpClientSettings.withReadTimeout` builds a factory via `ClientHttpRequestFactoryBuilder`. | Spring Framework REST Clients; Spring Boot REST Clients | yes |
| 10 | Lab `ResiliencePatternsTest` (8 tests) covers retry, non-retryable stop, breaker open, half-open close, bulkhead rejection, rate limit rejection, time limit timeout, and fallback; `HttpTimeoutTest` covers real read timeout. | Local `code/java-distributed-systems/` build | yes |

## Code and gates

- [x] `./gradlew --no-daemon test build` in `code/java-distributed-systems` — 40 tests, 0 failures.
- [x] All cited URLs returned HTTP 200 on 2026-12-23 verification pass.
- [x] Repository gates run after bookkeeping update.

## Findings

Independent fresh-context verifier returned PASS. Findings applied: the readme.io documentation pages are not version-labelled 2.4.0, so version evidence is the Maven metadata and the compiled lab; `BulkheadFullException` is not named on the bulkhead documentation page, so the chapter attributes that assertion to the lab/API; the TimeLimiter page says it can decorate a CompletionStage without printing the method name `decorateCompletionStage`, so the wording now describes completion-stage decoration and names `executeFutureSupplier` as the method used by the lab. No deprecated `ChainedKafkaTransactionManager` reference is used.

## Verdict

pass — chapter is authored from current-only evidence and marked `verified` with `verified_at: 2026-12-23`.
