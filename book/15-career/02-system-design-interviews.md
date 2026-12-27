---
id: 15.system-design-interviews
title: System Design Interviews
part: 15-career
chapter: 2
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  gradle: "9.9.4"
  spring-boot: "4.2.1"
  postgresql: "19.0"
  kafka: "4.4.0"
sources:
  - id: aws-well-architected-definitions
    type: official
    locator: "AWS Well-Architected Framework: Definitions"
    url: "https://docs.aws.amazon.com/wellarchitected/latest/framework/definitions.html"
  - id: aws-well-architected-design-principles
    type: official
    locator: "AWS Well-Architected Framework: General design principles"
    url: "https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html"
  - id: azure-design-principles
    type: official
    locator: "Azure Architecture Center: Design principles for Azure applications"
    url: "https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/"
  - id: google-sre-slo
    type: official
    locator: "Google SRE Book: Service Level Objectives"
    url: "https://sre.google/sre-book/service-level-objectives/"
  - id: google-sre-handling-overload
    type: official
    locator: "Google SRE Book: Handling Overload"
    url: "https://sre.google/sre-book/handling-overload/"
  - id: google-rework-structured-interviewing
    type: official
    locator: "Google re:Work: A guide to structured interviewing for better hiring practices"
    url: "https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices"
  - id: postgresql-19-release-notes
    type: official
    locator: "PostgreSQL 19 Release Notes"
    url: "https://www.postgresql.org/docs/19/release-19.html"
  - id: kafka-4-4-announcement
    type: official
    locator: "Apache Kafka 4.4.0 Release Announcement"
    url: "https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement"
  - id: packet-15-system-design-interviews
    type: internal
    locator: "sources/excerpts/15-system-design-interviews.md"
prerequisites:
  - 15.engineering-levels
related:
  - 15.portfolio-and-communication
  - 09.architecture-tradeoffs-and-adrs
tags:
  - career
  - interviews
  - system-design
---

# System Design Interviews

> **TL;DR.** A system design interview tests structured reasoning under ambiguity, not memorized
> architectures. Use a repeatable sequence: clarify requirements and SLOs, estimate capacity, sketch
> API and data model, draw components, deep-dive bottlenecks, cover failure/consistency and
> security, compare trade-offs, and summarize evolution. Google re:Work's structured-interview
> guidance calls for consistent role-relevant questions, detailed notes, and rubrics anchored with
> poor/borderline/solid/outstanding examples
> [Google re:Work](https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices).
> The lab `code/java-career/` models capacity estimation, answer completeness, worked designs, and
> scorecard consistency on Java 27 / Spring Boot 4.2.1 (47 tests).

## 1. Why it matters / mental model

System design interviews are used for senior and staff roles because writing code is no longer the
whole job. The interviewer wants to see whether you can turn an ambiguous problem into a shared
design: what the system must do, how much load it must carry, which data must be consistent, how it
fails, and what you would change as it grows. Strong candidates do not guess a "correct" stack;
they reason aloud, state assumptions, and choose with trade-offs.

The mental model is a timeboxed loop:

```text
Clarify requirements + SLOs
        |
        v
Estimate traffic, storage, read/write split, headroom
        |
        v
Sketch API + data model + partition key
        |
        v
Draw component diagram and trace a request
        |
        v
Deep dive bottlenecks, consistency, failure, overload, security
        |
        v
Compare options, choose, summarize risks + evolution
```

Use 45 minutes as the default practice timebox:

| Time | Phase | Output |
|---|---|---|
| 0-5 min | Clarify | Functional/non-functional requirements, scope, assumptions |
| 5-10 min | Estimate | Average/peak QPS, read/write split, storage, headroom |
| 10-20 min | High-level design | API, data model, partition key, diagram |
| 20-35 min | Deep dive | Hot keys, indexes, cache, queue, consistency, retries |
| 35-42 min | Failure, security, trade-offs | Timeouts, idempotency, backpressure, auth, two options |
| 42-45 min | Summary | Decisions, open risks, evolution |

Learning outcomes:

- run a 45-minute design answer with explicit requirements, assumptions, and SLOs;
- compute back-of-the-envelope QPS, peak, read/write split, storage, and headroom with correct units;
- choose data stores, caches, queues, and consistency models with justified trade-offs;
- explain failure handling, overload behavior, security, and evolution;
- score a practice answer with an anchored rubric and use the feedback to improve.

Prerequisites: API, database, messaging, and distributed-systems chapters (especially reliability,
consistency, idempotency, and caching). The lab artifacts live in `code/java-career/interview/`.

## 2. How it works (deep dive)

### Clarify requirements and define SLOs

Do not start with components. Ask who the users are, the top user journeys, and what success looks
like. Separate:

- **Functional requirements:** create a short link, redirect, show stats.
- **Non-functional requirements:** latency target, availability, durability, consistency, security,
  compliance, cost.
- **Scope and assumptions:** region, traffic assumptions, what is out of scope.

Turn vague quality words into measurable **service level indicators (SLIs)** and **service level
objectives (SLOs)**. Google SRE defines an SLI as a careful quantitative measure such as request
latency, error rate, or throughput, and an SLO as a target value or range for that measure
[Google SRE SLO](https://sre.google/sre-book/service-level-objectives/). A useful opening sentence
is: "For redirects, p99 latency under 100 ms in-region and 99.9% availability; click analytics can
be eventually consistent." That single sentence drives caching, replication, and queue decisions.

Google SRE also notes that 100% SLOs are unrealistic and undesirable; allow an error budget and
track it [Google SRE SLO](https://sre.google/sre-book/service-level-objectives/). In an interview,
mentioning an error budget shows you understand that reliability is a product trade-off, not a
binary.

### Back-of-the-envelope estimation

Use formulas, show units, and round. The lab's `CapacityEstimator` models:

```text
requests_per_day = daily_active_users * requests_per_user_per_day
average_qps      = requests_per_day / 86,400
peak_qps         = average_qps * peak_factor
read_qps         = peak_qps * read_percent / 100
write_qps        = peak_qps * (100 - read_percent) / 100
storage_bytes    = requests_per_day * write_fraction * bytes_per_write
                   * 365 * retention_years * replication_factor
headroom_qps     = peak_qps * 2
```

Worked URL shortener example: 10M DAU, 2 requests per user per day, peak factor 3, 90% reads,
500 bytes per stored record, 5-year retention, replication factor 3:

- requests/day = 20,000,000
- average QPS = 20,000,000 / 86,400 = 231.5 QPS
- peak QPS = 231.5 × 3 = 694.4 QPS
- headroom = 694.4 × 2 = 1,388.9 QPS
- read QPS = 625.0; write QPS = 69.4
- storage = 2,000,000 × 500 × 365 × 5 × 3 = 5.475e12 bytes = 5,099.0 GiB ≈ 4.98 TiB

Read and write QPS are split from peak QPS before the 2x headroom factor; headroom is additional
capacity above peak. The read:write ratio is 9:1, so cache hot redirects and keep the redirect path stateless. Writes
are small enough for one primary and replicas at this scale; plan sharding by code if writes grow
10x. The lab asserts exactly these values in `SystemDesignInterviewTest`.

Estimation is not about being right to three decimal places. It is about making assumptions visible
so the interviewer can challenge them. AWS Well-Architected's general design principles advise
driving architecture with data, testing at production scale, and not guessing capacity when
automation can scale [AWS design principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html).

### Core building blocks

A typical backend design uses a small set of building blocks:

| Layer | Options | Main decision |
|---|---|---|
| Edge | Load balancer, API gateway, CDN | TLS, routing, rate limits, static caching |
| App | Stateless Java 27 / Spring Boot 4.2.1 services | Horizontal scaling, timeouts, health checks |
| Data | PostgreSQL 19, Redis, MongoDB, object store | Access patterns, transactions, consistency, partition key |
| Async | Kafka 4.4 or queue, workers, DLQ | Decoupling, retries, ordering, delivery semantics |
| Observability | Metrics, logs, traces, alerts | SLO monitoring and incident response |
| Security | Identity provider, OAuth2/OIDC, WAF, secrets | Authn/authz, abuse prevention, least privilege |

Do not name every product. Pick the two or three that matter and explain why. Azure's design
principles suggest designing for self-healing, redundancy, minimal coordination, scale-out, and
partitioning around limits [Azure design principles](https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/).
Use those principles as prompts in the deep dive.

### API and data model

Write the main endpoints and the record that stores each entity. For a URL shortener:

```text
POST /v1/urls {"longUrl": "https://...", "customAlias": "promo"}
GET /{code} -> 301 Location: longUrl
url_mapping(code PK, long_url, owner_id, created_at, expires_at, status)
```

Name the partition key and unique constraints. Explain idempotency for creation: a client retry
must not create a duplicate alias. Decide whether redirects are cacheable and how invalidation
works. If the mapping is immutable, cache TTL can be long; if aliases can change, invalidate
explicitly.

### Deep dives that reveal senior judgment

Strong answers spend most of their time on two or three bottlenecks:

- **Hot keys and skew:** a celebrity user or huge tenant overwhelms one partition. Split by key,
  salt the key, aggregate writes, or isolate large tenants.
- **Read/write amplification:** fan-out notifications multiply writes; feed generation multiplies
  reads. Match the work to the user journey and push expensive work async.
- **Consistency and delivery:** at-least-once delivery plus idempotency is usually simpler than
  distributed exactly-once. Define the dedupe key and the transaction boundary.
- **Caching:** cache hot data with TTL and negative caching; explain stale reads and invalidation.
  Compare cache vs read replicas vs materialized views.
- **Partitioning and indexes:** design keys from access patterns; avoid hot partitions; verify with
  query plans. PostgreSQL 19 adds `REPACK (CONCURRENTLY)` and `WAIT` for read-your-writes on
  standbys [PostgreSQL 19 release notes](https://www.postgresql.org/docs/19/release-19.html).
- **Async and backpressure:** choose a queue or log when work can decouple; name ordering,
  partition key, retry budget, dead-letter handling, and consumer lag alerting. Kafka 4.4 share
  groups support dead-letter queues for records beyond max delivery count or rejected by a share
  consumer [Kafka 4.4](https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement).

### Failure, overload, and consistency

Distributed systems fail partially. Azure's first core principle is design for self-healing, using
retries, health checks, circuit breakers, and bulkheads [Azure design principles](https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/).
Cover the failure path for each critical dependency:

- **Timeouts:** bound every remote call; do not let one slow dependency consume all threads.
- **Retries:** retry only safe or idempotent operations, with exponential backoff and jitter.
- **Overload:** protect the service with concurrency limits, load shedding, and priority. Google
  SRE describes overload as inevitable and recommends rejecting lower-criticality work first,
  limiting retries per request and per client, and preserving throughput for critical traffic
  [Google SRE overload](https://sre.google/sre-book/handling-overload/).
- **Consistency:** state which reads need strong consistency and which can be eventual. Use
  transactions or idempotency keys for money and state transitions.
- **Recovery:** backups, replay from a log, dead-letter topics, and a reconciler for unknown
  external states.

Name the failure mode, the user impact, the detection signal, and the mitigation. "Kafka retries"
is not a failure analysis; "consumer retries with backoff, caps attempts, sends poison messages to a
DLQ, and alerts on oldest message age" is.

### Security

Security is not an extra phase. Walk the trust boundaries:

- authenticate users and services; authorize every resource access;
- validate input at the boundary and encode output;
- rate-limit per identity and IP; protect against abuse and enumeration;
- store secrets in a secret manager, rotate keys, and never log tokens or PII;
- sign webhooks and verify signatures; use least-privilege database and cloud roles;
- keep dependencies patched and track advisories.

### Trade-off communication and scoring

Compare at least two viable options against requirements. A good comparison includes what would
change your mind. Example: "A single SQL primary handles the write rate now; if write QPS grows 10x,
shard by short code. That adds cross-shard uniqueness work, which range allocation avoids."

Google re:Work notes that structured interviews use standardized rubrics with illustrative anchors
for poor, borderline, solid, and outstanding answers, detailed notes, and trained/calibrated
interviewers [Google re:Work](https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices).
The lab scorecard uses seven dimensions: requirements, estimation, design, depth, reliability,
communication, and trade-offs. `ScorecardValidator` requires every dimension to have a rating and
evidence note, flags `POOR` with anything other than `NO_HIRE`, requires all `SOLID`-or-better for
`STRONG_HIRE`, and flags an all-`SOLID` scorecard marked `NO_HIRE` for recalibration.

### Interview execution and practice

- Narrate assumptions; silence hides the reasoning the interviewer needs to score.
- Check in at phase boundaries and when the interviewer gives a hint.
- Draw a clean diagram with arrows and request paths; label data stores and queues.
- Keep two minutes at the end to summarize decisions, open risks, and evolution.
- Practice with a timer and a peer. Write the answer, get a score, and note one habit to change.
- Review three worked designs (`interview/worked-designs.md`) and then solve a new prompt cold.

### Common pitfalls

- Starting with components before requirements.
- Drawing boxes with no API, data model, or request flow.
- Skipping numbers or using inconsistent units.
- Ignoring failure, consistency, and security.
- Claiming exactly-once delivery without an idempotency mechanism.
- Silent thinking or running out of time without a summary.
- Treating one architecture as universally best.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / postgresql 19 / kafka 4.4)

The working lab is `code/java-career/`. The interview package provides:

- `CapacityEstimator` / `CapacityPlan` — deterministic QPS, read/write, storage, headroom model;
- `DesignAnswer` / `DesignAnswerValidator` — completeness check for the 45-minute framework;
- `InterviewScorecard`, `Dimension`, `Rating`, `HiringRecommendation`, `ScorecardValidator` —
  anchored rubric and consistency rules;
- `interview/framework.md`, `interview/estimation-cheatsheet.md`, `interview/scorecard.md`, and
  `interview/worked-designs.md` (URL shortener, notification fan-out, order/payment idempotency).

Run the lab:

```bash
cd code/java-career
./gradlew --no-daemon clean test build
```

The verified run executes 47 tests with 0 failures on Java 27, Gradle 9.9.4, and Spring Boot
4.2.1. `SystemDesignInterviewTest` (10 tests) proves the URL shortener estimate (231.48 average QPS,
694.44 peak QPS, 625.0 read QPS, 4.98 TiB replicated storage), rejects invalid estimator inputs,
handles write-only traffic, formats storage units, detects missing design sections, accepts a
complete answer, enforces scorecard coverage/evidence, and catches `STRONG_HIRE`, `POOR`, `HIRE`,
and `NO_HIRE` inconsistencies. `CareerArtifactsTest` verifies the framework, estimates, scorecard
anchors, worked designs, and relative links.

Use the lab like a mock interview workbook:

1. Pick a prompt (URL shortener, notification fan-out, order/payment).
2. Set a 45-minute timer and write the answer in the `DesignAnswer` sections.
3. Run the completeness check mentally or through a small Java test, then have a peer score with
   the rubric.
4. Compare with `interview/worked-designs.md`; note one missed failure mode or trade-off.
5. Repeat with a different prompt and track rubric scores over time.

The lab does not call a live database, Kafka cluster, or cloud account. PostgreSQL 19 and Kafka 4.4
behavior in the chapter comes from their official documentation and release notes; the designs are
interview practice, not production reference architectures.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | Interview relevance |
|---|---|---|
| Java 27 | Records, sealed types, pattern matching, virtual threads | Model estimates, answers, and ratings concisely; discuss concurrency options |
| Spring Boot 4.2.1 | Current Boot 4.2 maintenance release; Web MVC, Actuator | Build realistic Java backend examples and observability discussions |
| PostgreSQL 19 | `REPACK (CONCURRENTLY)`, `WAIT` for standby read-your-writes, logical sequence replication, planner advice extensions | Current data-store capabilities to reference accurately [PostgreSQL 19](https://www.postgresql.org/docs/19/release-19.html) |
| Kafka 4.4.0 | Share-group DLQ (KIP-1191), transactional state stores (KIP-892), IQv2 header queries | Current async design capabilities and failure handling [Kafka 4.4](https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement) |
| SLO/error budget | SLI, SLO, error budget, overload criticality | Frame non-functional requirements and reliability trade-offs [Google SRE SLO](https://sre.google/sre-book/service-level-objectives/) |
| Structured scorecard | Seven dimensions, four rating anchors, consistency rules | Practice with the same rubric across candidates and mock interviews |

## 5. Alternatives and trade-offs

**Monolith vs microservices in an interview.** Start with a cohesive modular service and split only
when scaling, team boundaries, or independent deployment justify the operational cost. Interviewers
care about your justification, not whether you say "microservices."

**SQL vs NoSQL.** Relational databases fit transactions, joins, uniqueness constraints, and strong
consistency. NoSQL fits access-pattern-specific scale, flexible documents, or huge key-value
workloads. Many real designs are polyglot: PostgreSQL for core records, Redis for hot reads, Kafka
for events. State why each store exists.

**Synchronous vs asynchronous flows.** Sync calls simplify consistency and user feedback but couple
latency and failure. Async queues decouple and absorb spikes but add eventual consistency,
retries, ordering, and DLQ operations. Use async for side effects and fan-out; keep the critical
user response sync where needed.

**Cache vs read replica vs materialized view.** Cache gives low-latency hot reads with invalidation
and staleness risk; replicas scale reads with replication lag; materialized views optimize a query
shape at refresh cost. Combine carefully and name the staleness budget.

**Managed services vs self-hosted.** Managed services reduce operational burden and add built-in
scaling/backups; self-hosted gives control and can reduce cost at scale. In an interview, state the
assumptions and the team's operational capacity.

**Two strong vs one perfect design.** Comparing two viable designs with explicit trade-offs scores
better than presenting one design as universally best. Interviewers want to see judgment and
adaptability.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Interview start | Clarify requirements, SLOs, scope, assumptions | Jumping to technology names |
| Read-heavy API | Cache/CDN + replicas + pagination; name staleness | Caching without invalidation or TTL discussion |
| Write-heavy or fan-out | Partitioned queue/log + async workers + DLQ | Synchronous chain for every side effect |
| Hot key or skew | Key salting, sharding, aggregation, tenant isolation | Naive hash-only partition |
| Money or state transitions | Transactions + idempotency keys + reconciler | Blind retries on timeout |
| Overload | Bounded queues, concurrency limits, priority shedding | Unlimited retries and unbounded threads |
| Reliability deep dive | SLO, error budget, timeouts, backoff, DLQ, recovery | "Kafka guarantees exactly once" |
| Scorecard decision | Evidence note per dimension, calibrated anchors | Gut-feel rating with no notes |

## 7. Production checklist (interview rubric)

- [ ] Functional requirements, non-functional requirements/SLOs, scope, and assumptions confirmed.
- [ ] Estimation shows QPS average/peak, read/write split, storage, retention, replication, and
  headroom with units.
- [ ] API outline, data model, partition key, and component diagram trace a request end to end.
- [ ] Deep dive covers bottlenecks, hot keys, indexing, caching, async, and consistency.
- [ ] Failure analysis covers timeouts, retries, idempotency, overload, DLQ, and recovery.
- [ ] Security covers identity, authorization, validation, rate limits, secrets, and abuse.
- [ ] At least two viable options are compared against requirements and trade-offs.
- [ ] Time is managed; assumptions are spoken; summary states decisions, risks, and evolution.

## 8. Pitfalls

1. **Skipping requirements.** The team solves the wrong problem. Spend the first five minutes
   clarifying users, journeys, SLOs, and scope.
2. **Buzzword architecture without depth.** Naming Kafka, Redis, and Kubernetes proves nothing.
   Explain the request path, bottleneck, and failure handling.
3. **Ignoring scale numbers.** A design without traffic assumptions cannot be evaluated. Estimate
   QPS, peak, split, and storage, and tie choices to those numbers.
4. **Happy-path only.** Systems fail partially. Cover timeouts, retries, duplicates, consistency,
   DLQ, and recovery before the interviewer asks.
5. **Overload blindness.** Retries can amplify a brownout. Bound retries, set concurrency limits,
   and shed low-criticality work.
6. **Silent thinking or time overrun.** The interviewer must hear your reasoning. Narrate
   assumptions, check in at phase boundaries, and leave time to summarize.
7. **Unsupported claims about delivery semantics.** "Exactly once" is a property of an end-to-end
   design with idempotency, not a broker slogan. State the dedupe key and transaction boundary.

## 9. Verified example

Path: `code/java-career/`.

Verified commands and results (2026-12-26):

- `cd code/java-career && ./gradlew --no-daemon clean test build` — 47 tests, 0 failures on
  Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `SystemDesignInterviewTest` (10 tests) verifies the capacity model, invalid input rejection,
  write-only traffic, unit formatting, design completeness, and scorecard consistency rules.
- `interview/framework.md` provides the 45-minute timeboxed sequence and deep-dive prompts.
- `interview/estimation-cheatsheet.md` reproduces the URL shortener and notification fan-out
  calculations with formulas and sanity checks.
- `interview/scorecard.md` contains four anchors across seven dimensions, scoring rules, and a
  worked senior candidate summary.
- `interview/worked-designs.md` contains three complete designs: URL shortener, notification
  fan-out, and order/payment idempotency.
- `CareerArtifactsTest` checks artifact headings, numbers, rubric anchors, worked designs, and
  relative links.

## 10. Self-check

1. What sequence should you follow in a 45-minute system design interview, and what does each phase
   produce?
2. How do you estimate average QPS, peak QPS, read/write QPS, storage, and headroom, and which
   assumptions must be stated?
3. How do you choose between a synchronous call, a queue, a cache, and a read replica?
4. What failure, consistency, overload, and security points should every design cover?
5. Why does the lab scorecard reject `STRONG_HIRE` when one dimension is `BORDERLINE`, and why does
   it flag all-`SOLID` with `NO_HIRE`?

## 11. Sources

- AWS Well-Architected Framework: Definitions — https://docs.aws.amazon.com/wellarchitected/latest/framework/definitions.html
- AWS Well-Architected Framework: General design principles — https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html
- Azure Architecture Center: Design principles for Azure applications — https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/
- Google SRE Book: Service Level Objectives — https://sre.google/sre-book/service-level-objectives/
- Google SRE Book: Handling Overload — https://sre.google/sre-book/handling-overload/
- Google re:Work: A guide to structured interviewing for better hiring practices — https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices
- PostgreSQL 19 Release Notes — https://www.postgresql.org/docs/19/release-19.html
- Apache Kafka 4.4.0 Release Announcement — https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement
- Internal packet: `sources/excerpts/15-system-design-interviews.md`
- Books: *Designing Data-Intensive Applications* (Kleppmann), ch. 1, 5, 7, 8;
  *System Design Interview – An Insider's Guide* (Alex Xu), ch. 1, 3, 8, 10;
  *Site Reliability Engineering* (Google); *Building Microservices* (2e).

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (47 tests), independently verified in
  `meta/verifications/15-02-system-design-interviews.md`.
