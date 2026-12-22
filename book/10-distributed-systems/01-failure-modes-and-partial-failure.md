---
id: 10.failure-modes-and-partial-failure
title: Failure Modes and Partial Failure
part: 10-distributed-systems
chapter: 1
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- distributed-systems
---

# Failure Modes and Partial Failure

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** networks, clocks, disks, and processes fail independently; distributed systems must work with incomplete knowledge and partial failure.
- **Mental model:** fallacies of distributed computing + failure detector/timeout model + consistency/availability trade-offs (CAP/PACELC) + retry/idempotency/observability as core design.
- **Learning outcomes:** classify failure modes; reason about timeouts/retries/timeouts budgets; apply CAP/PACELC; design for partial failure and test with fault injection.
- **Prerequisites / artifact:** HTTP/network basics, messaging; lab with fault-injection scenarios (timeout/retry/duplicate/partition) and failure-mode diagram.

## 2. How it works (deep dive)

- Fallacies of distributed computing: network reliable, latency zero, bandwidth infinite, secure, topology stable, single admin, transport cost zero, homogeneous network.
- Failure taxonomy: crash-stop/crash-recovery, omission, timing, Byzantine/authorization; gray failures, slow responses, partial outages.
- Time/order: clocks (wall vs monotonic), skew/drift, causality/vector clocks, ordering/duplicate delivery, exactly-once impossibility vs idempotency.
- Consistency/availability: CAP, PACELC, linearizability vs eventual consistency, quorum reads/writes, consensus (Raft/Paxos concepts), split brain/fencing tokens.
- Failure handling building blocks: timeouts, retries + backoff + jitter, retry budgets, circuit breakers, bulkheads, load shedding, idempotency keys, dead-letter/poison handling.
- Cascading failure/metastable failure: retry storms, queue buildup, thread pool exhaustion, shared resources; admission control/backpressure.
- Testing/reasoning: chaos experiments, Toxiproxy/fault-injection, deterministic simulation/property tests, postmortems/drill scenarios.
- Observability for partial failure: correlation IDs, retries/errors metrics, traces with delays, SLOs/timeouts.

## 3. Modern usage (java 25 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring MVC/WebClient, Resilience4j (version verified) or Spring retry/HTTP client timeouts, Testcontainers + Toxiproxy for fault injection; Java 25.
- **Guided labs:** simulate slow/duplicate/partitioned dependency; apply timeout+retry+idempotency+circuit breaker; show retry storm with/without jitter/budget; verify behavior and metrics.
- **Best practices:** explicit timeouts everywhere; retries only idempotent/classified errors; backoff+jitter+budget; bulkheads/backpressure; test failures; alert on saturation/retries.
- **Code module (planned):** `code/java-failure-modes/` — not written.

## 4. What changed, deprecated, or removed

- Spring Framework 7.1/HTTP client timeout/retry defaults, Resilience4j/Spring Retry versions and Boot 4 compatibility; verify pinned docs.
- Virtual threads/JDK 25 networking/concurrency effects on timeouts/thread pools; verify behavior.
- Deprecated client/resilience APIs in pinned line.

## 5. Alternatives and trade-offs

- **Timeouts vs fail-fast vs waiting:** short timeout limits resource use but may fail slow-but-valid calls; choose by SLO and observe.
- **Retries vs no retries:** retries mask transient faults but amplify load; use idempotency, jitter, budgets, only safe errors.
- **Circuit breaker vs bulkhead vs load shedding:** breaker stops calls to failing dependency; bulkhead isolates resources; shedding protects capacity; combine based on failure mode.
- **Strong vs eventual consistency:** strong simplifies reasoning but reduces availability/latency; eventual scales but needs conflict/read-your-writes design.
- **When to avoid distributed design:** keep local transactions/calls where availability/scale needs don't justify distribution.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Remote call | Explicit timeout + error classification | Infinite waits/default timeouts |
| Transient failure on idempotent call | Bounded retry + backoff/jitter | Unbounded immediate retry loops |
| Dependent service degraded | Circuit breaker + fallback/cached response | Cascading retry storm |
| Overload risk | Bulkhead/limited concurrency/load shedding | Unbounded queues/threads |
| Duplicate delivery possible | Idempotency key/dedup store | Assuming exactly-once |

## 7. Production checklist

- [ ] Timeouts/deadlines set on every client and propagated.
- [ ] Retry policy (errors, attempts, backoff, jitter, budget, idempotency) documented/tested.
- [ ] Circuit breakers/bulkheads/load shedding thresholds tuned and monitored.
- [ ] Fault-injection/chaos tests cover slow/failed/duplicate/partition cases.
- [ ] Metrics/logs/traces show retries, timeouts, saturation, and partial failures.

## 8. Pitfalls

1. **Infinite/default timeouts** — resource exhaustion/cascades; set connect/read/overall timeouts.
2. **Retry storms without backoff/jitter/budget** — amplifies outage; cap and budget retries.
3. **Retrying non-idempotent writes** — duplicate side effects; idempotency keys/state checks.
4. **Ignoring slow responses (gray failure)** — timeouts/breakers only for errors; include latency/delay injection.
5. **Assuming clocks are synchronized/ordered** — ordering/TTL bugs; use monotonic time/logical ordering.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** Toxiproxy/MockWebServer latency/failure scenarios; timeout+retry+jitter+circuit breaker test; duplicate request idempotency test; retry-storm metrics comparison.
- **Evidence required at verification:** Gradle test output, fault-injection logs/metrics, and official references.

## 10. Self-check

1. What is partial failure, and why is it different from a local crash?
2. How do timeouts and retries interact, and what is a retry budget?
3. When is eventual consistency the right choice?
4. How do you prevent a retry storm from amplifying an outage?

## 11. Sources

- **Target official sources:** RFC/HTTP semantics for retries/idempotency, Resilience4j docs, Spring Framework 7.1 HTTP client docs, Toxiproxy docs, AWS architecture/failure-mode references.
- **Volume books:** Designing Data-Intensive Applications; Release It! 2e; Building Microservices 2e; Site Reliability Engineering.
- **Packet plan:** create `sources/excerpts/10-failure-modes-and-partial-failure.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
