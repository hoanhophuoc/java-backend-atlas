---
id: 15.system-design-interviews
title: System Design Interviews
part: 15-career
chapter: 2
level: senior
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- career
- interviews
---

# System Design Interviews

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** system design interviews test structured reasoning under ambiguity, not memorized architectures; practice improves clarity and trade-off communication.
- **Mental model:** clarify requirements/scale/SLOs → estimate → high-level API/data model → component diagram → deep dive bottlenecks → consistency/failure/security → trade-offs/evolution.
- **Learning outcomes:** run a 45–60 min design interview; estimate capacity; choose components with trade-offs; communicate assumptions; handle interviewer hints; practice common backend designs.
- **Prerequisites / artifact:** chapters on scaling/API/data/messaging/distributed; lab with timed design prompts and rubric self/peer review.
- **Artifact (planned):** design interview framework, estimation cheat sheet, 5 worked designs, rubric/scorecard — not written.

## 2. How it works (deep dive)

- Requirement gathering: functional/non-functional, users/QPS/data size/latency/availability, constraints/out-of-scope, clarifying questions.
- Back-of-envelope estimation: QPS/storage/bandwidth/cache/connections, read/write ratio, growth, peak/headroom; showing assumptions/units.
- Core building blocks: DNS/LB/API gateway/CDN, stateless services, SQL vs NoSQL, indexes/sharding/replication, caching layers, queues/streams, search, object storage, auth/rate limiting, observability.
- Data modeling/API: entities/access patterns, keys/partitions, schema/indexes, idempotency/versioning, pagination; consistency choices.
- Deep dives: hot keys/skew, fan-out feed/timeline, URL shortener/ID generation, rate limiter, chat/presence, notification/queue, payment/idempotency, file upload, search; failure modes/retries/backpressure/DLQ.
- Trade-off communication: compare options, state assumptions, make decision, explain consequences/evolution; avoid buzzword dropping.
- Interview execution: timeboxing, drawing/diagram clarity, listening/hints, checking in, summarizing; behavioral/leadership signals in design.
- Practice/evaluation: timed mock interviews, rubric dimensions (requirements, estimation, design, depth, communication, trade-offs), feedback loops, postmortem of answers.

## 3. Modern usage (general engineering / backend stack context)

- **Version-pinned setup:** no product version; use Java/Spring/PostgreSQL/Kafka/Redis/AWS concepts from this book for examples; confirm scale assumptions in prompts.
- **Guided labs:** 45-min timed designs (URL shortener, feed, chat/notifications, rate limiter, order/payment); estimation drills; peer mock with rubric; record/review diagrams.
- **Best practices:** clarify first; simple baseline then scale; name bottlenecks/trade-offs; state assumptions; draw clear diagrams; leave time for failure/security.
- **Artifact (planned):** framework checklist, estimation sheet, worked designs with diagrams/trade-offs, scorecard — not written.

## 4. What changed, deprecated, or removed

- Update common system design expectations/tooling if interview norms/cloud patterns change.
- Refresh worked designs when pinned stack choices (e.g. Kafka/PostgreSQL/Redis features) change; mark assumptions explicitly.
- Avoid obsolete patterns as default (e.g. unpinned monolith vs microservices debate); present trade-offs.

## 5. Alternatives and trade-offs

- **Monolith vs microservices in design:** start simple/cohesive; split by scaling/team needs; justify either.
- **SQL vs NoSQL:** relational for transactions/joins/strong consistency; NoSQL for scale/access-pattern-specific; mention hybrid/polyglot.
- **Sync vs async flows:** sync simplifies consistency/UX; async decouples/scales but complex/eventual.
- **Cache vs read replicas vs materialized views:** cache for hot reads/staleness tolerance; replicas for read scale; materialized views for query shapes; combine carefully.
- **Managed cloud vs self-hosted in interviews:** managed simplifies operations; self-hosted gives control; state assumptions/cost.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Interview start | Clarify requirements/scale/SLOs + envelope | Jumping to components |
| Read-heavy API | Cache/CDN + replicas + pagination | Caching without invalidation/staleness note |
| Write-heavy/events | Partitioned queue/log + async workers | Sync chain for every step |
| Hot key/skew | Key salting/sharding/aggregation | Naive hash-only partition |
| Reliability deep dive | Timeouts/retries/idempotency/DLQ/DR | “Kafka guarantees exactly once” |

## 7. Production checklist (interview rubric)

- [ ] Requirements/assumptions/out-of-scope confirmed.
- [ ] Estimation with sane numbers/units and read/write ratio.
- [ ] API/data model/partitioning and core diagram clear.
- [ ] Bottlenecks/failure/consistency/security/trade-offs discussed.
- [ ] Communication/time management/summary and follow-up evolution addressed.

## 8. Pitfalls

1. **Skipping requirements** — solves wrong problem; clarify first.
2. **Buzzword architecture without depth** — no bottleneck reasoning; justify choices.
3. **Ignoring scale numbers** — design mismatch; estimate and tie decisions to numbers.
4. **Only happy path** — misses failures/consistency; cover retries/DLQ/idempotency.
5. **Silent thinking/time overrun** — interviewer can't assess; communicate and timebox.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** 3–5 worked system designs (URL shortener, feed/notifications, rate limiter, order/payment) with requirements, estimates, diagrams, trade-offs, failure notes; interview rubric/scorecard.
- **Evidence required at verification:** complete artifacts reviewed against canonical design references and internal consistency checks.

## 10. Self-check

1. What sequence should you follow in a system design interview?
2. How do you estimate QPS/storage/bandwidth quickly?
3. How do you choose between sync calls, queues, and caches?
4. Which failure/consistency points should you always mention?

## 11. Sources

- **Target official sources:** engineering blogs/system design references, AWS/Azure/GCP architecture centers, PostgreSQL/Kafka/Redis docs for component behavior.
- **Volume books:** System Design Interview vols 1–2; Designing Data-Intensive Applications; Building Microservices 2e; Site Reliability Engineering.
- **Packet plan:** create `sources/excerpts/15-system-design-interviews.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
