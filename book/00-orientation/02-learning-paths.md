---
id: 00.learning-paths
title: "Learning Paths: Junior to Staff"
part: 00-orientation
chapter: 2
level: junior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  gradle: "9.9.4"
sources:
  - id: repo-state
    type: internal
    locator: "meta/STATE.md: verified chapters and lab modules"
  - id: repo-coverage
    type: internal
    locator: "meta/coverage-matrix.md: volume and chapter graph"
  - id: repo-agents
    type: internal
    locator: "AGENTS.md: source and verification rules"
  - id: openjdk-java-27
    type: official
    locator: "JDK 27 feature release; GA 2026-09-15"
    url: "https://openjdk.org/projects/jdk/27/"
  - id: spring-boot-4-2-overview
    type: official
    locator: "Spring Boot 4.2.1 reference overview"
    url: "https://docs.spring.io/spring-boot/4.2/reference/index.html"
  - id: spring-framework-7-1
    type: official
    locator: "Spring Framework 7.1.1 reference"
    url: "https://docs.spring.io/spring-framework/reference/7.1/index.html"
  - id: research-packet-00-learning-paths
    type: internal
    locator: "sources/excerpts/00-learning-paths.md"
prerequisites:
  - 00.how-to-use-this-bible
related:
  - 00.backend-mental-models
  - 00.source-tiers-and-verification
tags:
  - career
  - learning
---

# Learning Paths: Junior to Staff

> **TL;DR.** Grow through layers: Java 27 core, Spring Boot 4.2.1 runtime, web and
> data access, testing and security, architecture and distributed systems, then
> delivery and leadership. Each layer ends with a runnable project, tests, and a short
> design note. Read verified chapters, run the matching lab, then teach the result
> back. Adjust the plan for the learner's gaps and the repository's current chapter
> status.

## 1. Why it matters / mental model

Backend skill is a graph, not a flat list. A learner who studies Kafka before
transactions, or Spring Security before HTTP and servlet request flow, collects
vocabulary without a working model. The path in this Bible follows dependencies:

```text
Java 27 language + concurrency + JVM
  -> Spring Framework 7.1.1 / Spring Boot 4.2.1 runtime
  -> persistence + web APIs + validation
  -> testing + security + observability
  -> architecture + distributed systems + data stores/messaging
  -> build/delivery + engineering craft + career impact
```

Role growth changes scope, autonomy, and impact. A junior completes well-scoped tasks
with guidance. A middle engineer owns a feature end to end, including tests and
production checks. A senior engineer owns system boundaries, trade-offs, and failure
behavior. A staff engineer multiplies other engineers through architecture, standards,
and cross-team decisions. Every level still depends on correct code and evidence.

## 2. How it works (deep dive)

### 2.1 Layer outcomes

| Layer | Book volumes | Exit evidence |
|---|---|---|
| Java platform | 01 Java 27 | Read and modify Java 27 code; explain virtual threads, scoped values, memory, GC, and profiling from labs |
| Spring runtime | 02 Spring Boot 4.2.1 | Build a Boot 4.2.1 service with IoC, auto-configuration, MVC, configuration, and test slices |
| Data | 03 Persistence, 04 Data stores | Model entities and SQL; choose SQL vs NoSQL; write repository and Testcontainers tests |
| Interfaces and security | 05 Messaging, 06 API design, 07 Security | Design an API contract, handle events, secure endpoints, and manage secrets |
| Quality and scale | 08 Testing, 09 Architecture, 10 Distributed systems | Add a test strategy, ADRs, failure handling, and an observability plan |
| Operations and delivery | 11 Observability, 12 Build/delivery | Build a pipeline with reproducible builds, metrics, logs, traces, and health checks |
| AI and craft | 13 Spring AI, 14 Engineering craft, 15 Career | Integrate current Spring AI 2.1.1 APIs; review code and write clear design notes |

Volume chapters that are still `outline` are study plans, not verified facts. Use their
learning goals to pick primary sources, then return when the chapter is verified.

### 2.2 The project ladder

1. **API starter:** Spring Boot 4.2.1 service with a controller, validation, and
   `@WebMvcTest` / MockMvc tests. Lab reference: `code/java-web-mvc-and-rest/`.
2. **Persistent service:** add a database, transactions, migrations, repository tests,
   and Testcontainers PostgreSQL. Lab reference: `code/java-jpa-hibernate/` when
   authored; `code/java-spring-boot-test-slices/` shows the testing pattern.
3. **Hardened service:** authentication, authorization, configuration profiles,
   structured logging, health checks, and metrics.
4. **Modular system:** split modules by business boundary; add async messaging and
   an outbox only where the boundary justifies it.
5. **Distributed system:** add timeouts, retries with backoff, idempotency, backpressure,
   and correlated traces; measure before tuning.

Each project needs a README with run commands, a test report, and a short design note
that lists assumptions, trade-offs, and known limits.

### 2.3 Study loop

For each chapter: read the TL;DR and conceptual sections; open the packet and primary
source links; run the lab; change one input and observe the test; write a five-line
note in your own words; explain it to a peer or record a short talk. This loop turns
reading into recall, debugging skill, and communication evidence.

## 3. Modern usage (general engineering)

**Junior (12 weeks).** Weeks 1–3: Java 27 chapters 01–05 and their labs. Weeks 4–6:
Spring chapters 01–05 and labs. Weeks 7–9: persistence and PostgreSQL with one schema
and repository test suite. Weeks 10–12: build a REST API with validation, error
handling, tests, and a README.

**Middle (12–16 weeks).** Add API design, ProblemDetail, API versioning, security,
test slices, Testcontainers, observability, and CI. Deliver one service with a
documented test pyramid, secured endpoints, and dashboards or local observability.

**Senior (12–16 weeks).** Add architecture trade-offs, ADRs, distributed failure
modes, messaging, caching, delivery pipelines, performance profiling, and incident
runbooks. Deliver a design review and a failure-injection exercise.

**Staff track (ongoing).** Practice architecture decision records, SLOs, cost and
operability trade-offs, mentoring, code review, and technical writing. Deliver a
cross-team design with measurable success criteria.

## 4. Latest capabilities in the pinned version (current APIs only)

The labs use Java 27 (virtual threads, scoped values, structured concurrency preview,
G1 default, compact object headers default), Spring Framework 7.1.1, Spring Boot
4.2.1, JUnit 6.1.3, Testcontainers 2.0.5, Gradle 9.9.4, and current Jackson 3.
Build every project with the Gradle wrapper and the Java 27 toolchain declared in
`build.gradle.kts`.

## 5. Alternatives and trade-offs

- **Depth-first vs breadth-first:** depth builds confidence; breadth builds a map.
  Alternate: one deep project, then one week of survey reading.
- **Book-first vs project-first:** books give structure; projects expose gaps. Pair
  each chapter with a lab and a small extension.
- **Specialist vs generalist:** both need Java, Spring, data, testing, and security
  foundations; specialize after the shared layer.
- **Rigid timeline vs gap-driven plan:** a fixed plan gives momentum; diagnose gaps
  and skip what the learner already demonstrates.

## 6. Decision guide

| Learner situation | Start with | Next outcome | Avoid |
|---|---|---|---|
| Basic Java syntax only | Java volume 01 + labs | Small CLI/API project | Distributed systems first |
| Can build CRUD, weak tests | 02 Spring chapters 05–06, 08 Testing | Test pyramid for one service | Learning tools without tests |
| Comfortable with Boot, no production experience | 07 Security, 11 Observability, 12 Delivery | Hardened deployed service | Skipping failure behavior |
| Senior aiming at staff | 09 Architecture, 10 Distributed systems, 14 Craft, 15 Career | Cross-team design + mentoring artifact | Equating tool trivia with impact |

## 7. Production checklist

- [ ] Every phase ends with a runnable project, test report, and short design note.
- [ ] Each phase has a measurable definition of done.
- [ ] Prerequisites are checked with self-checks, not assumed from job title.
- [ ] Outline chapters are used as study plans, not as verified references.
- [ ] Review the plan monthly against `meta/STATE.md` and verified chapters.

## 8. Pitfalls

1. **Collecting chapters instead of finishing projects.** Finish one artifact per phase.
2. **Skipping Java and concurrency foundations.** Spring abstractions hide thread,
   transaction, and memory behavior.
3. **Following a fixed timeline blindly.** Adjust for evidence of skill.
4. **Using outline pages as truth.** Check `status: verified` and `verified_at`.
5. **Learning tools outside a project.** A tool learned without a deadline, failure, or
   test fades quickly.

## 9. Verified example

Map a 12-week middle plan to existing verified material: Java chapters 01–07 with
labs `code/java27-overview/` through `code/java-jvm-performance-profiling/`; Spring
chapters 01–06 with labs `code/spring-boot-4-2-overview/` through
`code/java-spring-boot-test-slices/`; then build a capstone API using the persistence
and API-design volumes. The capstone acceptance criteria mirror this chapter's
checklist: runnable build, passing tests, design note, and a failure-mode review.

## 10. Self-check

1. What are the prerequisite layers from Java core to production delivery?
2. Which chapters and labs fit a middle engineer's first 12 weeks?
3. What evidence proves a learner completed a phase?
4. How should a learner use a chapter that is still `outline`?
5. Which project outcomes distinguish senior from staff impact?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | `meta/STATE.md` | internal | Verified chapters, labs, snapshot | 2026-12-23 |
| 2 | `meta/coverage-matrix.md` | internal | Volume graph and statuses | 2026-12-23 |
| 3 | `AGENTS.md` | internal | Rules and workflow | 2026-12-23 |
| 4 | [OpenJDK JDK 27](https://openjdk.org/projects/jdk/27/) | official | Java 27 baseline | 2026-12-23 |
| 5 | [Spring Boot 4.2.1 reference](https://docs.spring.io/spring-boot/4.2/reference/index.html) | official | Boot baseline | 2026-12-23 |
| 6 | [Spring Framework 7.1 reference](https://docs.spring.io/spring-framework/reference/7.1/index.html) | official | Framework baseline | 2026-12-23 |
| 7 | `sources/excerpts/00-learning-paths.md` | internal | Packet excerpts | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: updated to Java 27 / Boot 4.2.1 coverage.
- 2026-12-23: authored and verified; added layered paths, project ladder, and checklists.
