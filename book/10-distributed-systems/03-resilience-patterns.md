---
id: 10.resilience-patterns
title: 'Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads'
part: 10-distributed-systems
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- resilience
- distributed-systems
---

# Resilience: Timeouts, Retries, Circuit Breakers, Bulkheads

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** dependencies fail and get slow; resilience patterns contain damage and preserve core functionality, but misused they hide failures or add latency.
- **Mental model:** isolate (bulkhead) → bound (timeout/budget) → protect (circuit breaker/rate limiter) → degrade (fallback/cache) → recover (retry/backoff/health) with observability throughout.
- **Learning outcomes:** apply timeouts/retries/circuit breakers/bulkheads/rate limiters; design graceful degradation; configure Resilience4j; test resilience with faults.
- **Prerequisites / artifact:** failure modes chapter 01; lab with Resilience4j + fault injection scenarios and metrics.

## 2. How it works (deep dive)

- Timeouts/deadlines and cancellation propagation; connect vs read vs overall; retry safety/idempotency; backoff/jitter/retry budget; hedged requests caveats.
- Circuit breaker: closed/open/half-open, failure rate/slow call thresholds, permitted calls, state metrics/events, per-dependency vs per-operation.
- Bulkhead: thread pool/semaphore isolation, concurrency limits, queue limits, virtual threads implications; isolating critical vs non-critical dependencies.
- Rate limiting/throttling: token bucket/leaky bucket/sliding window, per-tenant/client limits, distributed rate limiting (Redis/consistent hashing), 429/Retry-After.
- Graceful degradation/fallback: cached/stale data, default responses, feature toggles, partial responses, queueing writes for later, avoiding cascading failure; fallback correctness/security risks.
- Load shedding/admission control/backpressure: queue bounds, concurrency limits, priority traffic, health/readiness integration.
- Resilience4j in Spring: annotations/programmatic, configuration properties, registries/metrics/events, integration with WebClient/RestClient/Feign, Boot 4.2.1 compatibility; Spring Retry alternatives.
- Testing/observability: fault injection, deterministic breaker transitions, metric/event alerts, dashboards, SLO-based alerting.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Resilience4j (pinned version verified), Spring Framework 7.1.1 HTTP clients, Micrometer metrics, Testcontainers/MockWebServer/Toxiproxy; Java 27.
- **Guided labs:** Resilience4j timeout+retry+breaker+bulkhead on a flaky dependency; verify state transitions/metrics; rate limiter 429; fallback stale cache; compare failure behavior before/after.
- **Best practices:** explicit timeouts; retries only idempotent transient failures; breakers per dependency; bounded queues; fallback only when semantically safe; monitor breaker/retry/fallback metrics.
- **Code module (planned):** `code/java-resilience/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Timeout, retry, circuit-breaker, bulkhead, and rate-limiter patterns with current Spring Boot 4.2.1 integrations.
- Virtual threads, `RestClient`, and Resilience4j configuration.

## 5. Alternatives and trade-offs

- **Circuit breaker vs retry:** retry handles transient blips; breaker stops sustained failures; together with limits.
- **Bulkhead thread pool vs semaphore:** thread pool isolates blocking calls but costs threads; semaphore is lightweight but doesn't isolate thread starvation fully.
- **Fallback vs fail-fast:** fallback preserves UX/availability but can serve stale/wrong data; fail-fast is honest but less resilient; choose by use case.
- **Rate limiter at app vs gateway/service mesh:** edge limiting is central but coarse; app limiting knows tenants/business rules.
- **When not to add resilience:** local/in-process calls or non-critical paths where complexity exceeds benefit; keep simple timeouts.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Slow dependency | Timeout + deadline propagation | Waiting indefinitely |
| Transient network error | Bounded retry + backoff/jitter | Retrying validation/4xx errors |
| Sustained dependency failure | Circuit breaker + fallback/error | Hammering failing dependency |
| One dependency starves others | Bulkhead/limited concurrency | Shared unbounded pool |
| Abuse/high traffic | Rate limiting + 429/Retry-After | Unlimited per-client load |
| Overload | Load shedding/backpressure | Unbounded queues |

## 7. Production checklist

- [ ] Timeouts/deadlines and retry policies per dependency documented.
- [ ] Breakers/bulkheads/limiters configured, tuned, and tested under faults.
- [ ] Fallbacks are semantically safe, secure, and observable.
- [ ] Metrics/alerts for breaker state, retries, rejections, timeouts, saturation.
- [ ] Load/chaos tests verify degradation and recovery.

## 8. Pitfalls

1. **Retrying all errors** — duplicates/load amplification; classify errors and require idempotency.
2. **Circuit breaker too sensitive/global** — flapping/blocking healthy calls; tune per dependency/window.
3. **Fallback hides outages** — stale/wrong data or silently degraded UX; monitor and limit fallback.
4. **Unbounded queues/pools** — latency/memory collapse; bound with backpressure/shedding.
5. **Resilience config not tested** — thresholds never trigger or trigger always; use fault-injection tests.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Resilience4j decorators around flaky HTTP client; fault-injection tests for timeout/retry/breaker/bulkhead/rate limiter/fallback; metrics assertions and failure comparison.
- **Evidence required at verification:** Gradle test output, breaker metrics/events, and Resilience4j/Spring citations.

## 10. Self-check

1. How do timeout, retry, and circuit breaker differ in purpose?
2. How does a bulkhead prevent one dependency from taking down everything?
3. When is a fallback unsafe?
4. How do you choose rate-limit and load-shedding thresholds?

## 11. Sources

- **Target official sources:** Resilience4j docs (circuit breaker/retry/bulkhead/rate limiter), Spring Boot 4.2.1/Spring Framework 7.1.1 HTTP client and metrics docs, Micrometer docs, Toxiproxy docs.
- **Volume books:** Release It! 2e; Building Microservices 2e; Site Reliability Engineering; Designing Data-Intensive Applications.
- **Packet plan:** create `sources/excerpts/10-resilience-patterns.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
