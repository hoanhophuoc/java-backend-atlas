---
id: packet.14.technical-writing-and-adrs
chapter: 14.technical-writing-and-adrs
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", madr: "4.0.0" }
status: complete
---

# Research Packet: Technical Writing, API Docs, and ADRs

## Official excerpts (accessed 2026-12-26)

- Google Technical Writing Courses — https://developers.google.com/tech-writing and https://developers.google.com/tech-writing/overview
  - "Every engineer is also a writer" (landing page). The overview lists Technical Writing One (critical basics), Technical Writing Two (intermediate topics), and a self-study course on writing helpful error messages.
  - Courses cover planning and authoring technical documents, audience awareness, clear sentences and paragraphs, and reviewing for concision.
- MADR: Markdown Architectural Decision Records — https://adr.github.io/madr/
  - "An Architectural Decision (AD) is a justified software design choice that addresses a functional or non-functional requirement of architectural significance. This decision is documented in an Architectural Decision Record (ADR), which details a single AD and its underlying rationale."
  - MADR is "a streamlined template for recording architectural significant decisions in a structured manner"; it is "as easy as possible to a) write down the decisions and b) to version the decisions."
  - MADR 4.0.0 was released 2024-09-17. The recommended layout uses `NNNN-title-with-dashes.md` in a `docs/decisions/` folder and includes optional frontmatter metadata such as `status`, `date`, `decision-makers`, `consulted`, and `informed`.
  - Full template sections: Context and Problem Statement, Decision Drivers, Considered Options, Decision Outcome, Consequences (with Good/Bad bullets), Confirmation, Pros and Cons of the Options, and More Information. Status values include proposed, rejected, accepted, deprecated, and superseded by ADR-NNNN.
  - MADR ships a `template/.markdownlint` configuration for markdownlint to keep ADR formatting consistent.
- ADR overview (adr.github.io) — https://adr.github.io/
  - ADR formats include Nygard's title/status/context/decision/consequences structure and MADR's structured alternatives and consequences.
- Google Cloud Architecture Center: Architecture decision records overview — https://docs.cloud.google.com/architecture/architecture-decision-records
  - ADRs capture "the key options available, the main requirements that drive a decision, and the design decisions themselves." Teams often store them in Markdown close to the codebase so readers can understand the background of a decision and maintain reliable operations.
  - ADRs help with product/technology choices, troubleshooting, and future decision choices/deployments.
- Spring Boot 4.2 reference and Testing documentation — https://docs.spring.io/spring-boot/reference/testing/index.html
  - Documentation belongs next to code; tests and build commands in a README must be reproducible with the pinned toolchain.
- Write the Docs: Docs as Code — https://www.writethedocs.org/guide/docs-as-code/
  - Treat documentation like code: plain-text formats, version control, code review, automated checks, and issue tracking.

## Books (in-scope locators)

- *Docs for Developers*, ch. 1–2 and ch. 6: understand the reader and task, draft with an outline, review for clarity, and maintain docs with owners and feedback loops.
- *Software Engineering at Google*, ch. 10 (Documentation): documentation is part of the product; freshness, ownership, and doc types (reference, conceptual, tutorials, landing pages) matter.
- *On Writing Well*: economy, clarity, and audience-first revision.
- *The Elements of Style*: omit needless words; prefer active voice and concrete language.
- *The Pragmatic Programmer* (2e): treat documentation as part of the deliverable; keep knowledge DRY and close to the code.

## Lab evidence (`code/java-engineering-craft/`, 2026-12-26)

- Worked artifacts: `README.md`, `docs/adr/0001-pricing-seams-and-quality-gate.md`, `docs/runbooks/pricing-quality-gate.md`, `docs/rfc-template.md`, `docs/postmortem-template.md`, `docs/writing-checklist.md`.
- `DocsAndAdrTest` (8 tests): validates the real ADR (status/date/context/options/decision/consequences/no placeholders); rejects incomplete ADRs; validates runbook freshness (`<= 180` days) and diagnosis command block; validates README headings and gradle commands; checks relative Markdown links; tests section parsing.
- `CraftArtifactsTest` walks all Markdown files in the lab and asserts no broken relative links.
- `./gradlew --no-daemon clean test build`: 51 tests, 0 failures.

## Coverage gaps / open questions

- No external link checker or markdownlint CLI runs in tests; link checks cover repository-relative links only. External URLs are listed in the registry and verified separately by the source registry check.
- API reference generation (OpenAPI/Spring REST Docs) is discussed as a docs-as-code choice, not generated in this lab.
