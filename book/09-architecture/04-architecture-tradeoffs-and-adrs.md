---
id: 09.architecture-tradeoffs-and-adrs
title: Architecture Trade-offs and ADRs
part: 09-architecture
chapter: 4
level: senior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-modulith: "2.2.0"
  archunit: "1.5.1"
sources:
  - id: architecture-decision-records
    type: official
    locator: "Architectural Decision Records (ADRs)"
    url: "https://adr.github.io/"
  - id: madr-docs
    type: official
    locator: "Markdown Architectural Decision Records (MADR)"
    url: "https://adr.github.io/madr/"
  - id: aws-prescriptive-guidance-adr-process
    type: official
    locator: "AWS Prescriptive Guidance: Architectural decision record process"
    url: "https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/adr-process.html"
  - id: spring-modulith-2-2-verification
    type: official
    locator: "Spring Modulith 2.2 Reference: Verifying Application Module Structure"
    url: "https://docs.spring.io/spring-modulith/reference/verification.html"
  - id: spring-modulith-2-2-documentation
    type: official
    locator: "Spring Modulith 2.2 Reference: Documenting Application Modules"
    url: "https://docs.spring.io/spring-modulith/reference/documentation.html"
  - id: archunit-userguide
    type: official
    locator: "ArchUnit User Guide"
    url: "https://www.archunit.org/userguide/html/000_Index.html"
  - id: packet-09-architecture-tradeoffs-and-adrs
    type: internal
    locator: "sources/excerpts/09-architecture-tradeoffs-and-adrs.md"
prerequisites:
  - 09.modular-monolith-and-spring-modulith
related:
  - 09.hexagonal-and-clean-architecture
  - 09.microservices-boundaries
  - 08.testing-strategy
tags:
  - architecture
  - adr
  - trade-offs
  - fitness-functions
---

# Architecture Trade-offs and ADRs

> **TL;DR.** Architecture is the set of decisions that are expensive to reverse, so record the significant ones as Architectural Decision Records with context, drivers, at least two considered options, outcome, consequences, and confirmation. Use a trade-off matrix and quality-attribute scenarios to compare options, keep superseded ADRs linked to their replacements, and turn important decisions into executable fitness functions with Spring Modulith verification, ArchUnit, and artifact tests.

## 1. Why it matters / mental model

Every architecture choice buys something and costs something: a modular monolith buys simple deployment and local transactions at the cost of shared runtime; a broker buys decoupling at the cost of delivery semantics and operations. When the reasoning is not recorded, teams re-litigate the same debate, forget why a constraint exists, and repeat expensive migrations. An ADR captures the decision, its context, and its consequences so future maintainers understand both the choice and its trade-offs.

The ADR community defines an Architectural Decision as a justified decision on a significant aspect of software architecture; the ADR records the decision, its context, and its consequences, and the collection forms a decision log [adr.github.io](https://adr.github.io/). MADR is a Markdown template for ADRs with sections for context and problem statement, decision drivers, considered options, decision outcome, consequences, confirmation, pros and cons, and more information [MADR](https://adr.github.io/madr/). AWS Prescriptive Guidance describes ADRs as records of significant choices with states and a lifecycle, used for review and decision history [AWS ADR process](https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/adr-process.html).

Mental model:

```text
Quality attribute scenario -> options -> trade-off analysis -> decision
  (stimulus, environment, response, measure)
        |
        v
  ADR: Status | Context | Drivers | Options | Outcome | Consequences | Confirmation
        |
        v
  executable fitness function (Modulith verify, ArchUnit rule, artifact test, metric/benchmark)
        |
        v
  review + supersede (link old ADR -> new ADR, keep history)
```

Learning outcomes:

- identify decisions worth recording and state their context and drivers;
- compare at least two options across quality attributes, cost, and reversibility;
- write MADR-style ADRs with clear status, outcome, consequences, and confirmation;
- maintain a decision log with superseded links instead of rewriting history;
- connect decisions to executable fitness functions;
- test architecture artifacts for required structure and consistency.

## 2. How it works (deep dive)

**Quality attributes and scenarios.** Architecture decisions are driven by quality attributes: maintainability, reliability, performance, security, operability, cost, and delivery speed. Make them concrete with scenarios: stimulus, environment, response, and measurable response. "Add a dependency between modules" → "CI rejects it in seconds with a clear violation message". "Inventory listener fails after order commit" → "the publication remains recoverable and can be resubmitted". Concrete scenarios let options be compared and verified.

**Trade-off analysis.** A decision almost never dominates on every dimension. Compare options on the attributes that matter, identify the dominant trade-off, and state reversibility: can the decision be changed later at low cost? A trade-off matrix lists options against criteria and records the chosen option and why. Quantify where possible (latency budget, operational cost, migration effort) and make assumptions explicit.

**ADR structure.** The MADR template provides [MADR](https://adr.github.io/madr/):

- `Status` — current state (for example Accepted, Superseded by ADR-NNNN); MADR supports an optional YAML front-matter `status:` field, while the lab uses an explicit `## Status` heading for readability;
- `Context and Problem Statement` — forces, constraints, and the question;
- `Decision Drivers` — criteria used to choose;
- `Considered Options` — at least two realistic options;
- `Decision Outcome` — the chosen option and rationale;
- `Consequences` — positive and negative results;
- `Confirmation` — how the decision is verified (fitness function, test, review);
- `Pros and Cons of the Options` — per-option trade-offs;
- `More Information` — links and references.

MADR 3.0 merged positive and negative consequences into one `Consequences` section; `Confirmation` is the MADR 4.0 heading (MADR 3.0 used `Validation`), and MADR supports an optional `Status` YAML front-matter field. The template's example records `Chosen option: "..."` to make the selection explicit [MADR](https://adr.github.io/madr/).

**Status and superseding.** ADRs are append-only history. When a decision changes, write a new ADR and mark the old one `Superseded by [ADR-NNNN](...)` with a link; update the ADR index to show both. This preserves the context of the original choice and explains the transition. The lab's ADR-0002 (plain in-process events) is superseded by ADR-0004 (transactional event publication registry), and both remain readable and linked.

**Decision log and index.** Keep ADRs in a predictable folder with a README index listing each ADR, title, and status. Give files stable names (`NNNN-kebab-title.md`). Review the index in architecture reviews and link ADRs from chapters, code comments, and service canvases.

**Executable fitness functions.** A decision that is not checked erodes. Architecture fitness functions turn decisions into automated checks:

- Spring Modulith `ApplicationModules.verify()` checks module boundaries, cycles, and allowed dependencies [Spring Modulith Verification](https://docs.spring.io/spring-modulith/reference/verification.html);
- ArchUnit rules check layering, onion architecture, and package dependencies [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html);
- `Documenter` generates diagrams/canvases from the verified module model to keep documentation aligned [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/reference/documentation.html);
- artifact tests read ADRs, matrices, and canvases and fail when required sections, links, or quality scenarios are missing.

Fitness functions should be fast, deterministic, and run in pull-request CI. A metric or benchmark can be a fitness function when the quality attribute is performance or reliability.

**Review cadence.** Review ADRs when triggers occur: a new quality requirement, repeated incidents, a technology constraint, a team boundary change, or a planned extraction. Do not rewrite accepted ADRs to match current reality; supersede them.

## 3. Modern usage (Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1)

The lab keeps architecture decisions and trade-off artifacts under `code/java-architecture/architecture/`:

```text
architecture/
  adr/
    README.md
    0001-modular-monolith-with-spring-modulith.md
    0002-in-process-domain-events.md              (Superseded by ADR-0004)
    0003-database-per-module.md
    0004-transactional-event-publication-registry.md
  trade-off-matrix.md
  review-checklist.md
  service-boundary-canvas.md
```

`0004-transactional-event-publication-registry.md` follows the MADR structure:

```markdown
# ADR-0004: Transactional event publication registry

## Status

Accepted

## Context and Problem Statement

`OrderPlaced` is published inside the order transaction and consumed
asynchronously by inventory. If the inventory listener fails after the order
commits, how should the modular monolith deliver cross-module events reliably
without adding a broker?

## Decision Drivers

- Record every event publication in the same transaction as the business change.
- Mark publications complete only after the listener transaction succeeds.
- Allow failed publications to be inspected and resubmitted.

## Considered Options

- In-process events with no publication log (superseded ADR-0002).
- Transactional event publication registry via `spring-modulith-starter-jpa`.
- Message broker with an outbox from day one.

## Decision Outcome

Chosen option: "Transactional event publication registry", because ...

### Consequences

- Good, because a committed order with a failed inventory update leaves a durable entry.
- Bad, because the publication table adds cleanup work.

## Confirmation

`ModuleEventsRegistryTest` asserts that `OrderPlaced` appears as a completed
`EventPublication` and that inventory stock changes.

## Pros and Cons of the Options
...
```

The superseded decision remains with a link to its replacement [MADR](https://adr.github.io/madr/):

```markdown
## Status

Superseded by [ADR-0004](0004-transactional-event-publication-registry.md)
```

The trade-off matrix compares deployment shape, cross-module events, and data ownership, records the chosen option and reversibility, and maps quality scenarios `QA-01`–`QA-04` to concrete checks such as `ModularMonolithTest`, `ModuleEventsRegistryTest`, and `HexagonalArchitectureTest`.

Artifact checks are ordinary JUnit tests. For example, `ArchitectureArtifactsTest` verifies each ADR has required MADR sections, at least two options, good/bad consequences, and an accepted/superseded status; that the superseded ADR links its replacement; that the trade-off matrix contains the decisions and QA rows; that the review checklist has concrete items; and that the service canvas defines ownership, events, extraction triggers, and failure modes.

Executable fitness functions complement the documents:

```java
// Spring Modulith module boundaries
ApplicationModules.of(ArchitectureApplication.class).verify();

// ArchUnit inner-layer rule for the hexagonal module
classes().that().resideInAPackage("..hexagonal.domain..")
        .should().onlyDependOnClassesThat()
        .resideInAnyPackage("..hexagonal.domain..", "java..");
```

The lab uses `com.tngtech.archunit:archunit-junit5:1.5.1` and Spring Modulith 2.2.0; the matrix and ADR artifacts are checked by `ArchitectureArtifactsTest` (5 tests), while module boundaries are checked by `ModularMonolithTest`, `ModulithViolationTest`, `ConsumerBoundaryTest`, and `HexagonalArchitectureTest`.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / artifact | What it provides |
|---|---|---|
| ADR format | MADR Markdown template | Status, context, drivers, options, outcome, consequences, confirmation [MADR](https://adr.github.io/madr/) |
| Decision log | ADR folder + README index | Discoverable decisions and statuses [adr.github.io](https://adr.github.io/) |
| Superseding | `Superseded by [ADR-NNNN](...)` link | Append-only decision history |
| Trade-off matrix | Markdown table + quality scenarios | Options compared on attributes and reversibility |
| Module fitness | Spring Modulith `verify()`, `detectViolations()` | Boundary and cycle enforcement [Modulith Verification](https://docs.spring.io/spring-modulith/reference/verification.html) |
| Architecture rules | ArchUnit 1.5.1 `@AnalyzeClasses`, `@ArchTest` | Layer/onion/package rules in JUnit [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html) |
| Generated docs | Spring Modulith `Documenter` | Module diagrams/canvases from code [Modulith Documentation](https://docs.spring.io/spring-modulith/reference/documentation.html) |
| Artifact tests | JUnit `ArchitectureArtifactsTest` | Validates ADR structure, links, matrix, checklist, canvas |

## 5. Alternatives and trade-offs

- **ADR vs informal wiki/chat discussion:** an ADR keeps context, options, and consequences with the code and is reviewable; chat/wiki notes are searchable but unstructured and hard to link to decisions. Use ADRs for significant decisions and link them from design docs.
- **MADR vs lightweight Nygard ADR:** MADR captures drivers, options, pros/cons, and confirmation, which improves review quality; a lightweight template is faster for small decisions. Use MADR for cross-team or costly decisions and a shorter template for trivial ones, keeping status links consistent.
- **Append-only superseding vs editing decisions:** append-only preserves why the original choice made sense and prevents hindsight bias; editing loses history and confuses readers of old commits. Supersede with a link instead of rewriting accepted ADRs.
- **Documented decision vs automated fitness function:** documents communicate context and options; fitness functions prevent drift. A decision without a check erodes; a check without a decision lacks rationale. Pair each important decision with at least one check or review step.
- **ArchUnit vs custom artifact tests:** ArchUnit checks code dependencies and patterns; artifact tests check ADR structure, links, and documentation completeness. Both are cheap and complementary.
- **Metrics/benchmarks vs static rules:** static rules are fast and deterministic; performance/reliability decisions need runtime measurement, load tests, or SLO monitoring. Use static checks for structure and runtime checks for quality attributes that cannot be proven statically.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Choice is costly to reverse or affects multiple teams | MADR-style ADR with two or more options | Recording only the final answer without context |
| Decision changes later | New ADR + `Superseded by` link + index update | Editing the accepted ADR to hide history |
| Comparing deployment/data/event options | Trade-off matrix with quality scenarios | Prose that omits costs and reversibility |
| Module boundary decision | Spring Modulith `verify()` + explicit dependencies | Architecture diagrams only |
| Inner-layer dependency decision | ArchUnit rule in CI | Code review reminders only |
| Need to keep docs aligned with code | Spring Modulith `Documenter` in a test | Hand-maintained diagrams |
| Need to check ADR completeness | Artifact test over `architecture/adr/*.md` | Relying on template discipline |
| Performance/reliability trade-off | Benchmark/load test or SLO | A static rule that only checks structure |

## 7. Production checklist

- [ ] Significant decisions are recorded as ADRs with context, drivers, options, outcome, consequences, and confirmation.
- [ ] Each ADR considers at least two realistic options and states the trade-off.
- [ ] ADR status is current; superseded ADRs link to their replacement and stay readable.
- [ ] The ADR index lists every decision with title and status.
- [ ] Trade-off matrices map decisions to quality attributes, reversibility, and checks.
- [ ] Each quality-attribute scenario has an automated fitness check or named manual review.
- [ ] Module and layer rules run in CI with Spring Modulith and ArchUnit.
- [ ] Generated module docs are checked into review or generated during CI.
- [ ] Architecture review triggers and owners are defined (`architecture/review-checklist.md`).
- [ ] Reviews revisit decisions when requirements, incidents, or team boundaries change.

## 8. Pitfalls

1. **ADR without options:** a record that documents only the chosen solution cannot show why alternatives were rejected. Always list at least two options and their trade-offs.
2. **Rewriting accepted ADRs:** editing an old ADR to match a new decision destroys history and misleads readers. Supersede and link.
3. **Consequences omitted:** listing only benefits hides operational cost and migration work. Record both positive and negative consequences.
4. **No confirmation:** a decision with no fitness function or review step drifts silently. State how it is verified.
5. **Fitness functions too slow or flaky:** architecture checks belong in fast pull-request tests; move performance/load checks to dedicated stages.
6. **Documentation disconnected from code:** hand-written diagrams diverge from modules. Generate them from the verified module model.
7. **Too many ADRs:** recording every small choice creates noise. Reserve ADRs for significant, costly-to-reverse decisions.

## 9. Verified example

Path: `code/java-architecture/` — run `./gradlew --no-daemon test build`.

- Four MADR-style ADRs under `architecture/adr/` plus an index: `0001` modular monolith with Spring Modulith, `0002` in-process events (Superseded by ADR-0004), `0003` module-owned tables, `0004` transactional event publication registry.
- `ArchitectureArtifactsTest` (5 tests): required MADR sections/options/status in each ADR; superseded link and index status; trade-off matrix decisions and QA-01–QA-04; review checklist items; service boundary canvas sections and ownership/events/extraction/failure-mode content.
- `architecture/trade-off-matrix.md`, `architecture/review-checklist.md`, and `architecture/service-boundary-canvas.md` are checked as executable artifacts.
- Fitness functions: `ModularMonolithTest`, `ModulithViolationTest`, `ConsumerBoundaryTest`, and `HexagonalArchitectureTest` verify module and layer decisions.
- The full lab passes 41 tests on Java 27, Spring Boot 4.2.1, Spring Modulith 2.2.0, and ArchUnit 1.5.1.

## 10. Self-check

1. What makes an architecture decision significant enough for an ADR?
2. Which sections does MADR require, and why include both options and consequences?
3. How do you supersede an ADR without losing its history?
4. What is a fitness function, and how do Spring Modulith and ArchUnit implement it?
5. Why pair architecture documents with artifact tests?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | [Architectural Decision Records (ADRs)](https://adr.github.io/) | official | ADR definition, decision log | 2026-12-23 |
| 2 | [Markdown Architectural Decision Records (MADR)](https://adr.github.io/madr/) | official | MADR template sections, status, confirmation | 2026-12-23 |
| 3 | [AWS Prescriptive Guidance: ADR process](https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/adr-process.html) | official | ADR contents, states, lifecycle | 2026-12-23 |
| 4 | [Spring Modulith 2.2: Verifying Application Module Structure](https://docs.spring.io/spring-modulith/reference/verification.html) | official | Module fitness function | 2026-12-23 |
| 5 | [Spring Modulith 2.2: Documenting Application Modules](https://docs.spring.io/spring-modulith/reference/documentation.html) | official | Generated architecture documentation | 2026-12-23 |
| 6 | [ArchUnit User Guide](https://www.archunit.org/userguide/html/000_Index.html) | official | Architecture tests as fitness functions | 2026-12-23 |
| 7 | `sources/excerpts/09-architecture-tradeoffs-and-adrs.md` | internal | Packet excerpts and lab evidence | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-23: authored and verified with packet, lab (`code/java-architecture/`), and verification record.
