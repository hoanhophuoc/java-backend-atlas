---
id: 00.backend-mental-models
title: Backend Mental Models
part: 00-orientation
chapter: 3
level: middle
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-framework: "7.1.1"
sources:
  - id: spring-framework-7-1
    type: official
    locator: "Spring Framework 7.1.1 reference: IoC, Web MVC, transactions"
    url: "https://docs.spring.io/spring-framework/reference/7.1/index.html"
  - id: spring-boot-4-2-overview
    type: official
    locator: "Spring Boot 4.2.1 reference overview"
    url: "https://docs.spring.io/spring-boot/4.2/reference/index.html"
  - id: openjdk-jep444
    type: official
    locator: "Virtual threads; thread-per-task model"
    url: "https://openjdk.org/jeps/444"
  - id: openjdk-jep491
    type: official
    locator: "Synchronizing virtual threads without pinning"
    url: "https://openjdk.org/jeps/491"
  - id: repo-web-chapter
    type: internal
    locator: "book/02-spring-boot-4-2/04-web-mvc-and-rest.md: request lifecycle and error mapping"
  - id: repo-distributed-volume
    type: internal
    locator: "book/10-distributed-systems/README.md: failure, consistency, and resilience topics"
  - id: research-packet-00-backend-mental-models
    type: internal
    locator: "sources/excerpts/00-backend-mental-models.md"
prerequisites:
  - 00.how-to-use-this-bible
related:
  - 01.virtual-threads
  - 02.web-mvc-and-rest
tags:
  - fundamentals
  - architecture
---

# Backend Mental Models

> **TL;DR.** A backend request crosses a chain of boundaries: client, network edge,
> servlet container, Spring MVC, application and domain code, transactions, databases,
> caches, brokers, and response serialization. Each boundary has state, failure modes,
> and observability needs. Draw the chain before choosing tools; give every hop a
> timeout, an owner of state, and a way to observe failure. Keep dependencies pointing
> inward and keep transactions short.

## 1. Why it matters / mental model

Most production surprises come from a missing part of the model: a request blocked on
a pool, a transaction held open during an HTTP call, a retry that duplicates a write,
or a lazy association touched after the persistence context closes. One shared model
makes these problems visible before they reach production.

```text
client -> DNS/TLS -> proxy -> servlet container -> filters -> Spring MVC
       -> validation -> application service -> domain -> repository/cache
       -> database/broker -> mapper -> HTTP response
```

At each arrow, ask four questions: what state lives here, who owns it, what happens
when this hop is slow or fails, and what signal proves it happened?

## 2. How it works (deep dive)

### 2.1 Request lifecycle

The servlet container accepts the connection, parses HTTP, and dispatches to Spring
MVC's `DispatcherServlet`. Filters and interceptors run before the controller. Spring
binds and validates input, invokes the controller, and converts the return value with
an HTTP message converter. Exceptions flow to `@ControllerAdvice` handlers, which map
domain and validation failures to a stable error contract such as RFC 9457
`ProblemDetail` ([Spring Boot 4.2.1 reference](https://docs.spring.io/spring-boot/4.2/reference/index.html)).

A request also has deadlines. Client timeouts, server timeouts, connection-pool
timeouts, database statement timeouts, and downstream call timeouts interact. A short
client deadline does not cancel server work unless the application propagates
cancellation; an unbounded server call keeps holding resources after the caller left.

### 2.2 Layers and dependency direction

Separate presentation, application, domain, and infrastructure concerns. Presentation
maps HTTP to application calls and back. Application services own use-case
orchestration and transaction boundaries. Domain code holds business rules and
invariants. Infrastructure adapts databases, brokers, and external APIs. Dependencies
point inward: domain code does not import web or persistence frameworks. Packages
alone do not create boundaries; dependency rules, module tests, and review enforce
them.

### 2.3 State ownership and consistency

A service is easiest to reason about when one component owns each write. The database
owns committed relational state; Redis owns disposable cache entries; a broker owns
an append-only event log; an idempotency table owns request deduplication keys. Shared
tables between services create hidden coupling because two teams can change the same
schema and transaction boundary.

Choose consistency per use case. A single database transaction gives atomic updates
inside one service. Across a network or broker, use patterns such as an outbox,
idempotent consumers, and explicit compensation. Read models and caches are copies with
a freshness contract, not second sources of truth.

### 2.4 Concurrency and backpressure

Spring Boot 4.2.1 supports thread-per-request servicing on virtual threads when the
application enables them; a virtual thread is a JDK-managed `Thread` that unmounts
from its carrier while blocked, including inside `synchronized` monitors
([JEP 444](https://openjdk.org/jeps/444), [JEP 491](https://openjdk.org/jeps/491)).
Virtual threads remove the cost of idle platform threads, not the capacity of
databases or downstream services. Protect scarce resources with pools, semaphores,
bounded queues, and timeouts. Measure queueing before adding concurrency.

### 2.5 Failure and observability

Design for partial failure: timeouts on every remote call, bounded retries with
backoff and jitter, circuit breakers for failing dependencies, and idempotency for
retried writes. Propagate correlation and trace context across hops. Emit metrics for
request rate, errors, latency, saturation, and dependency health; log structured
events with identifiers, not secrets; trace sampled requests across services. Health
checks report dependency readiness without hiding a broken state.

### 2.6 Security boundaries

Authentication proves identity; authorization decides access. Trust declines as a
request crosses boundaries: validate input at the application edge, encode output,
parameterize SQL, protect secrets in environment or secret stores, and apply least
privilege to database and broker accounts. Network location is not authentication.

## 3. Modern usage (general engineering)

Sketch a REST "create order" flow on one page. Mark the servlet thread or virtual
thread, the application service, the transaction boundary, the database tables, the
outbox table, and the broker publish. Add one timeout per hop and one failure scenario
per hop. For example: the payment provider stalls for five seconds. Decide whether the
request returns a pending order, the client retries with an idempotency key, and a
worker completes or cancels the order.

Run the related labs: `code/java-web-mvc-and-rest/` for controller, validation, and
error mapping; `code/java-virtual-threads/` for virtual-thread fan-out and bounded
concurrency; `code/java-spring-boot-test-slices/` for slice and PostgreSQL testing.
Each lab builds with its Gradle wrapper on Java 27.

## 4. Latest capabilities in the pinned version (current APIs only)

Java 27 provides virtual threads (JEP 444), monitor unmounting (JEP 491), final scoped
values for request context (JEP 506), structured concurrency preview (JEP 533), G1 as
the default collector in all environments (JEP 523), compact object headers by default
(JEP 534), and JFR in-process redaction (JEP 536). Spring Boot 4.2.1 and Spring
Framework 7.1.1 provide the current request pipeline, declarative validation,
`ProblemDetail` error responses, and test slices used in the labs.

## 5. Alternatives and trade-offs

- **Modular monolith vs microservices:** a monolith keeps transactions and operations
  simple; microservices isolate scaling and teams but add network failure and data
  ownership problems. Start modular; split only with a clear boundary and operational
  payoff.
- **Synchronous request vs asynchronous message:** synchronous calls are simple but
  couple latency and availability; asynchronous messaging decouples them and adds
  eventual consistency, retries, and operational overhead.
- **Shared database vs service-owned data:** a shared database is fast initially but
  couples schemas; ownership enables independent change and requires integration design.
- **Caching vs reading the source:** caches cut latency and load; they add invalidation
  and staleness. Define freshness and failure behavior before adding one.

## 6. Decision guide

| Situation | Prefer | Note |
|---|---|---|
| One team, new service | Modular monolith with explicit boundaries | Avoid premature service split |
| Atomic multi-row update | One database transaction inside one service | Cross-service consistency needs a deliberate design |
| Slow or unreliable downstream | Timeout, bounded retry, circuit breaker, bulkhead | Never retry non-idempotent writes blindly |
| High read load on stable data | Cache with explicit TTL and invalidation | Measure hit rate and stale tolerance |
| Security-sensitive endpoint | Authentication, authorization, input validation, least privilege | Never trust network location or client validation |

## 7. Production checklist

- [ ] Every remote hop has a timeout and a defined failure behavior.
- [ ] Every piece of state has one owner; shared writes are explicit and reviewed.
- [ ] Transactions are short and do not wrap remote calls or user think time.
- [ ] Logs, metrics, and traces carry correlation context; secrets never appear in logs.
- [ ] Retries are bounded, backed off, and paired with idempotency keys.
- [ ] Security boundaries and trust assumptions are written down and tested.

## 8. Pitfalls

1. **Drawing only the happy path.** Timeouts, retries, and partial failure reveal the
   real design boundaries.
2. **Confusing layers with folders.** Class placement without dependency rules does not
   create a boundary.
3. **Hiding shared state.** Multiple writers to one table or cache create invisible
   coupling and race conditions.
4. **Treating synchronous calls as reliable.** Networks fail; apply deadlines and
   fallbacks.
5. **Holding transactions across I/O.** A remote call inside a transaction pins
   connections and locks; keep transactions at the data boundary.

## 9. Verified example

Use the verified labs as a concrete reference model. In
`code/java-web-mvc-and-rest/` (`./gradlew test build`, 13 tests), find the controller,
validation, `ProblemDetail` advice, and status-code tests; match each class to the
request lifecycle in §2.1. In `code/java-virtual-threads/`, inspect how a semaphore
limits concurrent work instead of pooling virtual threads. In
`code/java-spring-boot-test-slices/`, inspect how PostgreSQL Testcontainers tests
replace the database without changing production code.

## 10. Self-check

1. What happens to a request at each layer, and where can it fail?
2. Which component owns each piece of state in your design?
3. Where are the synchronous and asynchronous boundaries, and what consistency do they
   imply?
4. How do you observe a slow dependency across three hops?
5. Why does enabling virtual threads require backpressure on databases and downstream
   services?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework 7.1.1 reference](https://docs.spring.io/spring-framework/reference/7.1/index.html) | official | IoC, MVC, transactions | 2026-12-23 |
| 2 | [Spring Boot 4.2.1 reference](https://docs.spring.io/spring-boot/4.2/reference/index.html) | official | Request handling, configuration | 2026-12-23 |
| 3 | [JEP 444 Virtual Threads](https://openjdk.org/jeps/444) | official | Virtual-thread model | 2026-12-23 |
| 4 | [JEP 491 Synchronizing Virtual Threads](https://openjdk.org/jeps/491) | official | Monitor unmounting | 2026-12-23 |
| 5 | `book/02-spring-boot-4-2/04-web-mvc-and-rest.md` | internal | Verified request pipeline details | 2026-12-23 |
| 6 | `sources/excerpts/00-backend-mental-models.md` | internal | Packet excerpts | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: updated to Java 27 / Boot 4.2.1 coverage.
- 2026-12-23: authored and verified; added request model, state ownership, failure model.
