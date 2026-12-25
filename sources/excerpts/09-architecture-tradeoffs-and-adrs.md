---
id: packet.09.architecture-tradeoffs-and-adrs
chapter: 09.architecture-tradeoffs-and-adrs
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-boot: "4.2.1", spring-modulith: "2.2.0", archunit: "1.5.1" }
status: complete
---

# Research Packet: Architecture Trade-offs and ADRs

## Official excerpts (accessed 2026-12-23)

- Architectural Decision Records (ADR GitHub Organization) — https://adr.github.io/
  - An architectural decision is a justified decision on a significant aspect of software architecture; an ADR captures the decision, its context, and its consequences.
  - ADR collections form a decision log and templates provide a consistent structure for status, context, options, outcome, and consequences.
- Markdown Architectural Decision Records (MADR) — https://adr.github.io/madr/
  - MADR template sections include `Context and Problem Statement`, `Decision Drivers`, `Considered Options`, `Decision Outcome`, `Consequences`, `Confirmation` (MADR 4.0; MADR 3.0 used `Validation`), `Pros and Cons of the Options`, and `More Information`; `Status` is an optional YAML front-matter field in MADR.
  - MADR 3.0 merged positive and negative consequences into one `Consequences` section; the template uses curly-brace placeholders and links related ADRs. The lab keeps an explicit `## Status` heading for readability and a `Superseded by [ADR-0004](...)` link in ADR-0002.
  - The MADR example records `Chosen option: "..."` to make the selected option explicit among the considered options.
- AWS Prescriptive Guidance: Architectural decision record process — https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/adr-process.html
  - An ADR describes a significant architecture choice, its context, and consequences; ADRs have states and form a decision log reviewed over time.
- Spring Modulith 2.2 Reference: Verification — https://docs.spring.io/spring-modulith/reference/verification.html
  - `ApplicationModules.verify()` makes architecture rules executable; `detectViolations()` supports reporting violations in tests.
- ArchUnit User Guide — https://www.archunit.org/userguide/html/000_Index.html
  - ArchUnit rules check architecture layering, package dependencies, and cycles in JUnit tests; architecture tests are executable fitness functions.
- Spring Modulith 2.2 Reference: Documentation — https://docs.spring.io/spring-modulith/reference/documentation.html
  - `Documenter` generates module diagrams and canvases from the verified application module model so architecture documentation stays synchronized with code.
- Spring Modulith BOM Maven metadata — https://repo1.maven.org/maven2/org/springframework/modulith/spring-modulith-bom/maven-metadata.xml
  - Latest release listed is 2.2.0; the lab resolves Spring Modulith 2.2.0.

## Books (in-scope locators)

- *Fundamentals of Software Architecture 2e*: architecture characteristics, trade-off analysis, and identifying decisions worth recording.
- *Software Architecture: The Hard Parts*: decision records, coupling trade-offs, and architecture fitness functions.
- *Balancing Coupling in Software Design*: coupling dimensions and balancing cost/benefit.
- *Building Microservices 2e*: trade-offs of independent deployability, data ownership, and synchronous/asynchronous communication.

## Lab evidence (`code/java-architecture/`, 2026-12-23)

- ADR set under `architecture/adr/`: MADR-style `0001-modular-monolith-with-spring-modulith.md`, `0002-in-process-domain-events.md` (Superseded by ADR-0004), `0003-database-per-module.md`, and `0004-transactional-event-publication-registry.md`; index records statuses and links.
- Artifacts: `architecture/trade-off-matrix.md` (decision options, reversibility, quality-attribute scenarios QA-01–QA-04), `architecture/review-checklist.md` (10 checklist items), `architecture/service-boundary-canvas.md`.
- `ArchitectureArtifactsTest` (5 tests): MADR sections/options/status lifecycle per ADR; superseded ADR links replacement and index; matrix covers three decisions and four quality scenarios; review checklist has concrete fitness checks; canvas defines ownership, events, extraction triggers, failure modes, and decomposition plan.
- Executable fitness functions: `ModularMonolithTest`, `ModulithViolationTest`, `ConsumerBoundaryTest`, `HexagonalArchitectureTest`.
- Whole lab: `./gradlew --no-daemon test build` passes 41 tests on Java 27 / Spring Boot 4.2.1 / Spring Modulith 2.2.0 / ArchUnit 1.5.1.
