---
id: 14.technical-writing-and-adrs
title: Technical Writing, API Docs, and ADRs
part: 14-engineering-craft
chapter: 3
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  madr: "4.0.0"
sources:
  - id: google-tech-writing
    type: official
    locator: "Google Technical Writing Courses"
    url: "https://developers.google.com/tech-writing/overview"
  - id: madr-docs
    type: official
    locator: "MADR: Markdown Architectural Decision Records"
    url: "https://adr.github.io/madr/"
  - id: architecture-decision-records
    type: official
    locator: "Architectural Decision Records (ADRs)"
    url: "https://adr.github.io/"
  - id: google-cloud-adr
    type: official
    locator: "Google Cloud Architecture Center: Architecture decision records overview"
    url: "https://docs.cloud.google.com/architecture/architecture-decision-records"
  - id: write-the-docs-docs-as-code
    type: official
    locator: "Write the Docs: Docs as Code"
    url: "https://www.writethedocs.org/guide/docs-as-code/"
  - id: spring-boot-testing-docs
    type: official
    locator: "Spring Boot Testing reference"
    url: "https://docs.spring.io/spring-boot/reference/testing/index.html"
  - id: packet-14-technical-writing
    type: internal
    locator: "sources/excerpts/14-technical-writing-and-adrs.md"
prerequisites: []
related:
  - 14.code-review-and-git-workflow
  - 14.refactoring-brownfield-codebases
tags:
  - documentation
  - adr
  - technical-writing
---

# Technical Writing, API Docs, and ADRs

> **TL;DR.** Documentation is an engineering deliverable. Write for a named audience and outcome, put the answer first, use templates for recurring documents (README, ADR, RFC, runbook, postmortem), and keep docs next to code under version control. Google's courses teach clear technical writing [Google Tech Writing](https://developers.google.com/tech-writing/overview); MADR 4.0.0 structures decisions as context, options, outcome, and consequences [MADR](https://adr.github.io/madr/). The lab `code/java-engineering-craft/` ships worked ADR, README, runbook, templates, and validators with 51 tests.

## 1. Why it matters / mental model

Most engineering delays are information delays: the runbook does not explain how to diagnose the alert, the ADR does not say why an alternative was rejected, or the README command fails on a clean machine. Clear technical writing removes that tax. Google's guide states the premise directly: "Every engineer is also a writer" [Google Tech Writing](https://developers.google.com/tech-writing).

Mental model:

1. **Reader and outcome:** who reads this and what decision or action must they take?
2. **Format:** README, ADR, RFC/design doc, runbook, API reference, or postmortem.
3. **Structure:** answer first, then context, details, examples, and links.
4. **Draft and edit:** short sentences, active voice, concrete commands, no filler.
5. **Review and test:** peer review, run commands, check links, verify versions.
6. **Maintain:** owner, last-reviewed date, freshness cadence, archive/supersede stale docs.

Learning outcomes:

- choose the right document type and structure it for its audience;
- write READMEs, ADRs, RFCs, runbooks, and postmortems that are usable at 3 a.m.;
- make technical claims precise with versions, reproducible commands, and sources;
- edit for concision and consistency;
- keep docs fresh via ownership, review, link checks, and superseding decisions.

Prerequisites: Git and basic Spring Boot project experience. Artifacts are in `code/java-engineering-craft/docs/` and `code/java-engineering-craft/README.md`.

## 2. How it works (deep dive)

### Writing principles

**Audience and purpose first.** A runbook reader is under production pressure and needs actions; an ADR reader is a future engineer asking why; an API reference reader needs exact request/response shapes and error codes. Write the outcome at the top (BLUF / inverted pyramid), then support it.

**Short, direct sentences.** Prefer active voice and concrete verbs. "The gate fails when coverage is below 80%" is clearer than "Coverage below 80% will result in the quality gate having failed." Google's Technical Writing courses cover sentence/paragraph clarity, audience, and document planning [Google Tech Writing](https://developers.google.com/tech-writing/overview).

**Show, don't vague.** Replace "configure the tool" with the exact file, property, and command. State the Java 27 / Spring Boot 4.2.1 / Gradle 9.9.4 baseline explicitly; a command without a version can mislead a reader on another toolchain.

**Separate fact, assumption, and unknown.** Cite official docs for version-sensitive claims, mark open questions, and never invent APIs or flags. If a command was not run, say so.

**Precision and terminology.** Pick one term (for example, "quality gate", "new code", "ADR") and use it consistently. Define project-specific terms once and link to the definition.

### Document types and templates

- **README:** what the project is, how to run, how to test, architecture map, decisions, ownership. The lab README must contain `## Run`, `## Test`, `## Architecture`, and `## Decisions`, with a `./gradlew` command block (`ReadmeValidator`).
- **ADR:** one architecturally significant decision: context/problem, drivers, at least two considered options, outcome, consequences (Good/Bad), confirmation. MADR 4.0.0 calls an AD an "justified software design choice" and structures the rationale so decisions are easy to write and version [MADR](https://adr.github.io/madr/).
- **RFC/design doc:** explores a complex feature before implementation: problem, goals/non-goals, options, proposed design, testing/rollout, risks/open questions.
- **Runbook:** operational response: Alert, Diagnosis (with reproducible command block), Mitigation, Escalation, owner, last-reviewed date.
- **API docs:** endpoints, auth, examples, error model, idempotency, versioning; generated from OpenAPI where possible, with hand-written context where clarity matters.
- **Postmortem:** summary, impact, timeline, root cause (trigger vs contributing causes), what went well/poorly, owned action items.

### ADRs in depth

MADR 4.0.0's full template includes Context and Problem Statement, Decision Drivers, Considered Options, Decision Outcome, Consequences with Good/Bad bullets, Confirmation, Pros and Cons of the Options, and More Information [MADR](https://adr.github.io/madr/). Status values include proposed, rejected, accepted, deprecated, and superseded by ADR-NNNN. MADR's recommended layout stores files as `NNNN-title-with-dashes.md` in a `docs/decisions/` folder and ships a `template/.markdownlint` configuration for markdownlint.

Google Cloud's guidance says an ADR captures the key options, requirements, and decisions, and teams often store ADRs in Markdown close to the codebase so readers can understand why a choice was made and troubleshoot later [Google Cloud ADR](https://docs.cloud.google.com/architecture/architecture-decision-records). The lab's `docs/adr/0001-pricing-seams-and-quality-gate.md` follows the pattern:

```markdown
- Status: accepted
- Date: 2026-12-26
- Owner: platform-engineering

## Context and Problem Statement
...
## Considered Options
1. Rewrite the calculator in one change...
2. Extract explicit pricing policies behind interfaces...
3. Keep the legacy method and add only comments...
## Decision Outcome
Chosen option: "Extract explicit pricing policies...", because...
## Consequences
- Good, because each rule can be tested independently.
- Bad, because legacy and new code coexist during migration.
## Confirmation
RefactorCharacterizationTest compares both implementations...
```

`AdrValidator` enforces the essentials: status and ISO date, required sections, at least two options, Good/Bad consequences, and no placeholders (TBD/TODO/template tokens). It does not dictate prose; it prevents empty decision records.

### Precision and reproducibility

Every operational or setup command should be copy-pasteable from the repository root and pinned to versions. Test commands in a clean environment. Links should be repository-relative when pointing at files in the same repo; `MarkdownLinkChecker` resolves relative targets and reports missing files while ignoring `http(s)`, `mailto:`, and anchors.

For version-sensitive statements, cite the official page and note the version checked. For example, the lab states MADR 4.0.0 because the project site lists that release, and Spring Boot 4.2.1 because the build pins it. Avoid screenshots that age quickly; prefer text diagrams or Mermaid when a visual is needed.

### Editing and review

Review docs like code. Read once for structure and audience, once for correctness, once for concision. Cut filler ("it should be noted that"), repeated caveats, and vague qualifiers. Check terminology, heading hierarchy, table alignment, code fencing, and links. Ask a peer who does not know the change to follow the README or runbook; their confusion is a defect report.

`docs/writing-checklist.md` captures the lab's review checklist: audience/action, format, BLUF, short active sentences, exact versions/commands, ADR options/consequences, runbook sections, tested commands, relative links, owner, and freshness.

### Maintenance

Documentation rots when it has no owner. Give every doc an owner and a review cadence; treat docs near code as part of the PR. The lab flags stale runbooks after 180 days and rejects future review dates (`RunbookValidator`). When a decision changes, write a new ADR that supersedes the old one instead of editing history away. Archive obsolete docs with a pointer to the replacement. Automated checks (relative links, markdown lint, required headings, placeholder scan) catch structural rot; only people can catch misleading content.

### AI assistance caution

AI can draft or edit prose, but generated commands, version numbers, and API names may be wrong. Treat AI output as an unverified draft: run commands, check official docs, and never publish invented flags, paths, or facts. The lab's placeholder detector and link checker are small examples of machine-checkable hygiene; human review owns truthfulness.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / madr=4.0.0)

The lab is `code/java-engineering-craft/`. Relevant files:

- `README.md` — working README with Run/Test/Architecture/Decisions and owner;
- `docs/adr/0001-pricing-seams-and-quality-gate.md` — accepted ADR with alternatives and consequences;
- `docs/runbooks/pricing-quality-gate.md` — alert/diagnosis/mitigation/escalation runbook with commands;
- `docs/rfc-template.md`, `docs/postmortem-template.md`, `docs/writing-checklist.md`;
- `src/main/java/bible/craft/docs/` — `MarkdownDocument`, `AdrValidator`, `RunbookValidator`, `ReadmeValidator`, `MarkdownLinkChecker`.

Run the lab:

```bash
cd code/java-engineering-craft
./gradlew --no-daemon clean test build
```

Verified: 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1. `DocsAndAdrTest` (8 tests) validates the real ADR and runbook, rejects incomplete ADRs, checks freshness boundaries (stale after 180 days, future date), requires a command block in Diagnosis, validates the README, and finds broken relative links. `CraftArtifactsTest` walks every Markdown file in the lab and asserts no broken relative links, and checks the RFC/postmortem templates and writing checklist exist.

Useful docs-as-code checks:

```bash
# Run the executable doc validators and link checks
./gradlew --no-daemon test --tests 'bible.craft.docs.*' --tests 'bible.craft.CraftArtifactsTest'
```

The lab checks repository-relative links only; external URLs live in `sources/registry/official-sources.yaml` and are checked by `scripts/verify_sources.py --check-links`.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current setup | What it gives the team |
|---|---|---|
| Technical writing guidance | Google Technical Writing One/Two and error-message course | Audience-first, clear sentences/paragraphs, helpful errors [Google Tech Writing](https://developers.google.com/tech-writing/overview) |
| Decision records | MADR 4.0.0 (2024-09-17 release) | Context, drivers, options, outcome, consequences, confirmation; `NNNN-title-with-dashes.md` [MADR](https://adr.github.io/madr/) |
| ADR practice | ADR overview and Google Cloud guidance | Store decisions in Markdown near code; capture options and rationale [ADR](https://adr.github.io/), [Google Cloud ADR](https://docs.cloud.google.com/architecture/architecture-decision-records) |
| Docs as code | Write the Docs guide | Version control, review, automated checks, issue tracking for docs [Write the Docs](https://www.writethedocs.org/guide/docs-as-code/) |
| Executable checks | `AdrValidator`, `RunbookValidator`, `ReadmeValidator`, `MarkdownLinkChecker` | Prevent empty/stale/placeholder docs and broken links |
| Pinned build | Java 27, Spring Boot 4.2.1, Gradle 9.9.4 | Reproducible commands in README and runbook [Spring Boot Testing](https://docs.spring.io/spring-boot/reference/testing/index.html) |

## 5. Alternatives and trade-offs

**Docs-as-code in the repo vs wiki/Confluence.** Repo docs version with code, go through review, and change in the same PR. Wikis are searchable and easier for non-engineers but drift from code. Choose repo docs for engineering decisions, runbooks, and READMEs; use a wiki only when the audience and editing model genuinely need it.

**ADR vs full design doc/RFC.** An ADR is a short record of a decision and its rationale; an RFC explores a larger design and invites wide feedback. Use an ADR for choosing a policy or technology, and an RFC before a complex multi-component feature. Link them: RFC → ADR → code.

**Checklist vs narrative guide.** A checklist is fast under pressure; a narrative teaches context and failure modes. Pair a short runbook checklist with a linked explanation rather than writing a novel in the alert section.

**Generated API docs vs hand-written docs.** Generated OpenAPI/reference docs stay aligned with the contract but can be verbose and miss operational context. Add a short hand-written guide for auth, errors, and common workflows; validate the contract in tests.

**When not to write a doc.** Ephemeral chat, trivial one-line changes, and self-explanatory PRs need a clear commit and PR description, not a new document. Record durable decisions as ADRs and operational procedures as runbooks.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New repo/service | README with Run/Test/Architecture/Decisions | Undocumented local setup |
| Architecturally significant choice | ADR with context, options, outcome, consequences | Chat-only or meeting-only decision |
| Complex feature design | RFC/design doc + review, then ADR | Surprise giant PR |
| Production alert | Runbook with Alert/Diagnosis/Mitigation/Escalation | Tribal knowledge |
| API change | Contract/OpenAPI + examples/errors + changelog | Stale hand-copied schemas |
| Stale doc | Update or supersede/archive with owner | Leaving misleading docs active |

## 7. Production checklist

- [ ] Every doc names its audience, purpose, and owner; runbooks carry a last-reviewed date.
- [ ] Commands/examples are copy-pasteable, version-referenced, and tested on the pinned toolchain.
- [ ] ADRs include at least two considered options, decision outcome, consequences, and confirmation.
- [ ] Runbooks include alert, diagnosis command block, mitigation, and escalation path.
- [ ] Relative links are checked in CI; external links are checked from the source registry.
- [ ] Terminology and heading structure are consistent; templates exist for recurring doc types.
- [ ] Freshness cadence is defined (the lab flags runbooks stale after 180 days).
- [ ] Superseded decisions link to their replacements instead of being silently rewritten.

## 8. Pitfalls

1. **Writing for the author, not the reader.** A wall of implementation details hides the action. Start with the reader's question and outcome.
2. **Stale commands and versions.** Untested commands and screenshots mislead operators. Run commands in a clean environment and state versions.
3. **No alternatives or consequences in an ADR.** A decision record with only the chosen option cannot be revisited. Record rejected options and the Good/Bad trade-offs.
4. **Missing rollback/escalation in a runbook.** Operators need mitigation and a path to help, not only background.
5. **Placeholder left in production docs.** TBD/TODO/template tokens ship as broken guidance. The lab validators fail on placeholders.
6. **Broken relative links after refactoring.** Docs rot silently when files move. Check links in CI and move docs with the code.
7. **Unverified AI-generated facts.** Invented flags or APIs erode trust. Cite official sources and test every command.

## 9. Verified example

Path: `code/java-engineering-craft/`.

Verified commands and results (2026-12-26):

- `cd code/java-engineering-craft && ./gradlew --no-daemon clean test build` — 51 tests, 0 failures on Java 27, Gradle 9.9.4, Spring Boot 4.2.1.
- `DocsAndAdrTest` (8 tests) validates `docs/adr/0001-pricing-seams-and-quality-gate.md` and `docs/runbooks/pricing-quality-gate.md`, rejects malformed/stale/placeholder docs, validates README, and detects a broken relative link.
- `CraftArtifactsTest` walks all lab Markdown files and asserts no broken relative links; it also checks the RFC/postmortem templates and writing checklist.
- `README.md` links resolve to the ADR, quality policy, Git workflow policy, and dependency upgrade policy.

## 10. Self-check

1. How do audience and purpose change the structure of a README versus a runbook versus an ADR?
2. Which sections and metadata does MADR 4.0.0 use, and what does `AdrValidator` require?
3. What makes a technical command reproducible, and why should the README name the Java/Boot/Gradle versions?
4. How do owner, last-reviewed date, link checks, and superseding prevent docs from going stale?
5. Why is a stale runbook dangerous, and what should happen when the 180-day review date passes?

## 11. Sources

- Google Technical Writing Courses — https://developers.google.com/tech-writing/overview
- MADR: Markdown Architectural Decision Records — https://adr.github.io/madr/
- Architectural Decision Records (ADRs) — https://adr.github.io/
- Google Cloud Architecture Center: Architecture decision records overview — https://docs.cloud.google.com/architecture/architecture-decision-records
- Write the Docs: Docs as Code — https://www.writethedocs.org/guide/docs-as-code/
- Spring Boot Testing reference — https://docs.spring.io/spring-boot/reference/testing/index.html
- Internal packet: `sources/excerpts/14-technical-writing-and-adrs.md`
- Books: *Docs for Developers*; *Software Engineering at Google*; *On Writing Well*; *The Elements of Style*; *The Pragmatic Programmer*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (51 tests), independently verified in `meta/verifications/14-03-technical-writing-and-adrs.md`.
