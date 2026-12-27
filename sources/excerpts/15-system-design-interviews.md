---
id: packet.15.system-design-interviews
chapter: 15.system-design-interviews
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", gradle: "9.9.4", spring-boot: "4.2.1", postgresql: "19.0", kafka: "4.4.0" }
status: complete
---

# Research Packet: System Design Interviews

## Official excerpts (accessed 2026-12-26)

- AWS Well-Architected Framework: Definitions — https://docs.aws.amazon.com/wellarchitected/latest/framework/definitions.html
  - Six pillars: operational excellence, security, reliability, performance efficiency, cost optimization, sustainability.
  - "Best practice: Approaches, processes, and methods that have been shown to lead to good outcomes."
  - "Availability: A measurement of a system's ability to provide its designed functionality at a given point in time. Highly available systems can withstand some measure of degradation while still remaining available."
  - "When architecting workloads, you make trade-offs between pillars based on your business context. These business decisions can drive your engineering priorities."
  - Risks are rated high, medium, or low; high-risk practices are foundational must-do practices within a pillar.
- AWS Well-Architected Framework: General design principles — https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html
  - "Stop guessing your capacity needs": cloud capacity can scale in and out automatically.
  - "Test systems at production scale": create a production-scale test environment on demand and decommission it after testing.
  - "Automate with architectural experimentation in mind": automation lowers the risk of design changes and helps systems evolve.
  - "Drive architectures using data": collect data on how architectural choices affect workload behavior and make fact-based decisions.
- Azure Architecture Center: Design principles for Azure applications — https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/
  - Core: design for self-healing; make all things redundant; minimize coordination; design to scale out; partition around limits.
  - Operational: design for operations; use managed services; use an identity service.
  - Strategic: design for evolution; build for the needs of business; perform failure mode analysis for services.
  - "Design for self-healing": failures are inevitable in distributed systems; use retry logic, health endpoint monitoring, circuit breakers, and bulkhead patterns.
  - "Minimize coordination": decoupled components that communicate asynchronously, eventual consistency where appropriate, domain events.
  - "Partition around limits": partition data horizontally, vertically, or functionally; design partition keys to avoid hotspots.
- Google SRE Book: Service Level Objectives — https://sre.google/sre-book/service-level-objectives/
  - SLI is a carefully defined quantitative measure of some aspect of the service provided; common SLIs include request latency, error rate, and throughput.
  - SLO is a target value or range for a service level measured by an SLI, e.g. `SLI ≤ target` or `lower bound ≤ SLI ≤ upper bound`.
  - "It's both unrealistic and undesirable to insist that SLOs will be met 100% of the time"; allow an error budget and track it.
  - "Choose just enough SLOs to provide good coverage of your system's attributes. Defend the SLOs you pick."
  - "Perfection can wait": refine SLO definitions and targets as you learn about system behavior.
  - SLAs are contracts with consequences; SRE helps avoid triggering them and define measurable SLIs.
- Google SRE Book: Handling Overload — https://sre.google/sre-book/handling-overload/
  - "No matter how efficient your load balancing policy, eventually some part of your system will become overloaded. Gracefully handling overload conditions is fundamental to running a reliable serving system."
  - Criticality values: `CRITICAL_PLUS`, `CRITICAL`, `SHEDDABLE_PLUS`, `SHEDDABLE`; overloaded tasks reject lower criticalities sooner.
  - Per-request retry budget of up to three attempts; per-client retry budget of 10% retry ratio.
  - "A backend task provisioned to serve a certain traffic rate should continue to serve traffic at that rate without any significant impact on latency, regardless of how much excess traffic is thrown at the task."
- Google re:Work: A guide to structured interviewing for better hiring practices — https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices
  - Four aspects: vetted role-relevant questions; comprehensive feedback notes; standardized rubrics; interviewer training and calibration.
  - Google often documents with illustrative examples what a poor, borderline, solid, and outstanding answer covers for each attribute.
  - Behavioral questions test past behavior; hypothetical questions assess novel situations; predetermined follow-ups elicit depth.
  - Role-related knowledge, problem solving, and leadership are example attributes; interviewers may judge analytical thought process rather than a single correct answer.
- PostgreSQL 19 Release Notes — https://www.postgresql.org/docs/19/release-19.html
  - Release date 2026-11-19.
  - New `REPACK` command reclaims disk space and reorganizes table contents; `REPACK (CONCURRENTLY)` allows repacking without blocking reads and writes.
  - Support for read-your-writes consistency on standbys via the new `WAIT` command; logical replication of sequence values.
  - `pg_plan_advice` and `pg_stash_advice` extensions for planner advice.
- Apache Kafka 4.4.0 Release Announcement — https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement
  - Released 2026-10-22; 25 KIPs and 963 commits since 4.3.0.
  - KIP-1191: share groups support dead-letter queues; records released beyond max delivery count or rejected by share consumer become eligible for the DLQ once `share.version` is upgraded to 2.
  - Kafka 4.4 includes tiered storage, Streams, and Connect changes; share groups support dead-letter queues (KIP-1191).

## Books (in-scope locators)

- *Designing Data-Intensive Applications* (Martin Kleppmann), ch. 1 ("Reliable, Scalable, and Maintainable Applications"), ch. 5 ("Replication"), ch. 7 ("Transactions"), ch. 8 ("The Trouble with Distributed Systems"): reliability/scalability trade-offs, replication lag, isolation, partial failure.
- *System Design Interview – An Insider's Guide* (Alex Xu), ch. 1 ("Scale from Zero to Millions of Users"), ch. 3 ("A Framework for System Design Interviews"), ch. 8 ("Design a URL Shortener"), ch. 10 ("Design a Notification System"): interview sequence, capacity estimation, URL shortener and notification designs.
- *Site Reliability Engineering* (Google), "Embracing Risk" and "Service Level Objectives": error budgets and reliability targets.
- *Building Microservices* (2e), chapters on decomposition, communication, and resilience: sync vs async, service boundaries, failure isolation (paraphrase; use current chapter numbering).

## Lab evidence (`code/java-career/`, 2026-12-26)

- `src/main/java/bible/career/interview/`: `CapacityEstimator`, `CapacityPlan`, `DesignAnswer`, `DesignAnswerValidator`, `Dimension`, `Rating`, `HiringRecommendation`, `InterviewScorecard`, `ScorecardValidator`.
- `interview/framework.md`, `interview/estimation-cheatsheet.md`, `interview/scorecard.md`, `interview/worked-designs.md` (URL shortener, notification fan-out, order/payment idempotency).
- `SystemDesignInterviewTest` (10 tests): URL shortener estimate (231.48 average QPS, 694.44 peak QPS, 625.0 read QPS, 5,099.0 GiB = 4.98 TiB replicated storage), invalid input rejection, write-only traffic, storage unit formatting, missing design sections, complete design answer, scorecard coverage/evidence, STRONG_HIRE consistency, POOR/HIRE conflict, calibrated NO_HIRE flag.
- `./gradlew --no-daemon clean test build`: 47 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.

## Coverage gaps / open questions

- Estimates are deterministic teaching formulas, not load-test measurements; the chapter says so and asks readers to validate assumptions.
- No live database, Kafka, or cloud cluster is provisioned; component behavior is described from official docs and release notes.
- Worked designs are simplified interview scenarios, not production reference architectures.
