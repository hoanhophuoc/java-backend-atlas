---
id: 00.how-to-use-this-atlas
title: How to Use This Atlas
part: 00-orientation
chapter: 1
level: junior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
  gradle: "9.9.4"
sources:
  - id: repo-agents
    type: internal
    locator: "AGENTS.md: hard rules, chapter workflow, quality gates"
  - id: repo-authoring-protocol
    type: internal
    locator: "meta/authoring-protocol.md: packet, draft, verification, bookkeeping"
  - id: repo-style-guide
    type: internal
    locator: "meta/style-guide.md: chapter structure and deeper standard"
  - id: repo-frontmatter
    type: internal
    locator: "meta/frontmatter-schema.md: required fields and allowed values"
  - id: repo-state
    type: internal
    locator: "meta/STATE.md: current verified chapters, labs, and pending work"
  - id: repo-coverage
    type: internal
    locator: "meta/coverage-matrix.md: chapter, versions, packet, status"
  - id: repo-gradle
    type: official
    locator: "Gradle wrapper and Java toolchain in code/*/build.gradle.kts"
    url: "https://docs.gradle.org/9.9.4/userguide/java_plugin.html"
  - id: research-packet-00-how-to-use-this-atlas
    type: internal
    locator: "sources/excerpts/00-how-to-use-this-atlas.md"
prerequisites: []
related:
  - 00.learning-paths
  - 00.source-tiers-and-verification
tags:
  - meta
  - learning
---

# How to Use This Atlas

> **TL;DR.** This Atlas is a working engineering reference for Java 27 and Spring
> Boot 4.2.1. A chapter is trustworthy only when it has `status: verified`, a
> `verified_at` date, cited sources, a research packet, and a verification record.
> Runnable labs live under `code/` and build with the pinned Gradle wrapper and Java 27
> toolchain. Use this chapter to move from a question to a verified answer, run the
> matching lab, and report a defect with evidence.

## 1. Why it matters / mental model

A knowledge base becomes unreliable when it mixes plans, memories, and verified facts.
The repository prevents that mix with one evidence chain:

```text
question -> primary source -> research packet -> draft -> runnable code
         -> independent verification -> verified chapter -> re-verification
```

Each artifact has a job. The **packet** holds short verbatim excerpts, versions,
locators, and access dates. The **chapter** explains the concept and links claims to
sources. The **lab** proves behavior with tests on the pinned toolchain. The
**verification record** states what an independent reviewer checked and which findings
were fixed. `status`, `verified_at`, and the changelog show how fresh the result is.

## 2. How it works (deep dive)

### 2.1 Status lifecycle

`meta/frontmatter-schema.md` and `meta/authoring-protocol.md` define these statuses:

| Status | Meaning | What you can trust |
|---|---|---|
| `outline` | Planned structure and learning goals | The topic plan only; no verified claims |
| `research` | Packet collection in progress | Sources gathered so far |
| `draft` | Chapter prose written, code and verification pending | Draft explanation; verify before use |
| `verified` | Claims checked, code tested, verification recorded | Version-sensitive statements for the pinned stack |
| `stale` | Freshness window passed or source changed | Re-check before relying on details |

Only `verified` pages may support production decisions. Every verified page carries a
non-null ISO `verified_at` date. The gate fails when a verified page is older than the
freshness limit or when a non-outline page has no sources.

### 2.2 Page anatomy

A full chapter has a TL;DR followed by twelve sections: why it matters / mental model,
how it works, modern usage, current capabilities, alternatives and trade-offs,
decision guide, production checklist, pitfalls, verified example, self-check, sources,
and changelog. Every non-obvious or version-sensitive claim has an inline citation.
Code blocks match files under `code/`; the verified-example section names the module,
what each file demonstrates, and the build command.

### 2.3 Reading the evidence around a chapter

- **Frontmatter** gives the chapter id, level, status, date, pinned versions, and
  source list.
- **Sources table** in section 11 maps each source to what it supports and when it was
  checked.
- **Research packet** lives at `sources/excerpts/<chapter>.md` and may be renamed by
  topic; the chapter frontmatter records the exact path.
- **Verification record** lives under `meta/verifications/` and records verifier
  findings and the final verdict.
- **Runnable lab** lives under `code/<module>/`; its `build.gradle.kts` pins the Java
  27 toolchain and dependencies.

### 2.4 Finding current work

Use `meta/STATE.md` for the snapshot and pending items, `meta/coverage-matrix.md` for
chapter-to-versions mapping, each volume's `README.md` and `index.md` for navigation,
and `meta/sessions/NEXT-SESSION.md` for the resume prompt. Do not treat an outline as
a finished chapter; use it to plan study or authoring work.

## 3. Modern usage (general engineering)

Read `AGENTS.md`, `meta/authoring-protocol.md`, and `meta/style-guide.md` before a
contribution. Run the repository gates from the project root:

```bash
python3 scripts/verify_kb.py
python3 scripts/verify_sources.py
python3 -m unittest discover -s tests -v
.venv/bin/zensical build
```

Run a lab with its wrapper, never with a system Gradle or another JDK:

```bash
cd code/java27-overview
./gradlew test build
```

The wrapper reads the Java 27 toolchain from `build.gradle.kts`. Test reports land in
`build/test-results/test/`; inspect the XML to confirm the test count and failures.

**Trace one example.** Open `book/01-java-27/01-java-27-overview.md`, follow its source
table to the OpenJDK JEP pages, read the packet
`sources/excerpts/01-java-27-overview.md`, then run `code/java27-overview`. Compare
`Java27PlatformTest` with the chapter claims about Java 27, HTTP/3, and default G1.

## 4. Latest capabilities in the pinned version (current APIs only)

The repository baseline is Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1, JUnit
6.1.3, Testcontainers 2.0.5, and Gradle 9.9.4. Recent Java capabilities used in
examples include virtual threads (JEP 444), monitor unmounting in `synchronized`
(JEP 491), final scoped values (JEP 506), structured concurrency preview (JEP 533),
G1 as the default collector in all environments (JEP 523), default compact object
headers (JEP 534), JFR in-process redaction (JEP 536), and HTTP/3 in `HttpClient`
(JEP 517). Labs use `./gradlew test build` with `--enable-preview` only where a
verified chapter documents a preview API.

## 5. Alternatives and trade-offs

- **Linear reading vs question-driven lookup:** linear reading builds foundations;
  lookup is faster when prerequisites are already met. Use the learning paths to decide.
- **Read-only use vs contributing:** contribution improves coverage but requires source
  and test discipline.
- **Summary vs packet and code:** summaries read faster; packets and tests provide
  evidence when a decision matters.
- **When not to use this Atlas:** it does not replace security review, legal review,
  vendor support contracts, or production load testing.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| New to Java/Spring backend | Start at `00.learning-paths`, then Java volume | Jumping to distributed systems first |
| Need a pinned-version answer | Verified chapter + packet + source table | Unversioned snippets from blogs |
| Topic is still `outline` | Use the outline as a study plan and read its target sources | Treating planned bullets as verified facts |
| Lab fails | Check Java toolchain, wrapper, and module files | Editing snippets without rerunning tests |
| Source URL changed | Update registry, packet, chapter, then re-verify | Leaving broken citations |

## 7. Production checklist

- [ ] Confirm `status` and `verified_at` before relying on version-sensitive claims.
- [ ] Check versions in `sources/registry/versions.yaml` and the chapter frontmatter.
- [ ] Run the linked lab with `./gradlew test build` before copying code.
- [ ] Keep `/home/phuochoan/BOOKS`, raw bookmark exports, and secrets untouched.
- [ ] Record corrections in the packet, chapter changelog, and verification record.

## 8. Pitfalls

1. **Trusting an outline as verified content.** Outlines are plans; check `status`.
2. **Skipping prerequisites.** Advanced chapters assume Java, Spring, SQL, and HTTP
   foundations; follow the path in `00.learning-paths`.
3. **Copying snippets without running them.** Configuration, dependencies, and preview
   flags matter; run the module and read test output.
4. **Editing raw inputs.** Change `book/`, `sources/`, `meta/`, or `code/` through the
   documented workflow; never edit books or raw bookmark exports.
5. **Ignoring freshness.** A verified page can become stale after a version change or
   source update; check dates and re-verify.

## 9. Verified example

The walkthrough uses `code/java27-overview/` (Java 27 toolchain, JUnit 6.1.3,
`Java27PlatformTest`). Run `./gradlew test build`; the build compiles all sources and
runs 10 tests. The platform test checks `Runtime.version().feature() == 27`, the
presence of `HttpClient.Version.HTTP_3`, and that G1 is the default collector when no
collector flag is passed. The chapter `01-java-27-overview` cites the matching JEPs
and records the same facts in its packet.

## 10. Self-check

1. What do the five chapter statuses guarantee, and which one permits verified claims?
2. Where do you find a chapter's packet, verification record, and runnable lab?
3. Which commands run the repository gates, and which command runs one lab?
4. What should you do when a chapter is marked `stale`?
5. How do you trace a claim from a chapter to primary evidence?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | `AGENTS.md` | internal | Rules, workflow, gates | 2026-12-23 |
| 2 | `meta/authoring-protocol.md` | internal | Packet, draft, verification lifecycle | 2026-12-23 |
| 3 | `meta/style-guide.md` | internal | Chapter structure and depth | 2026-12-23 |
| 4 | `meta/frontmatter-schema.md` | internal | Fields and statuses | 2026-12-23 |
| 5 | `meta/STATE.md` | internal | Current verified snapshot | 2026-12-23 |
| 6 | `meta/coverage-matrix.md` | internal | Chapter-to-version mapping | 2026-12-23 |
| 7 | [Gradle Java plugin](https://docs.gradle.org/9.9.4/userguide/java_plugin.html) | official | Wrapper, toolchain, test task | 2026-12-23 |
| 8 | `sources/excerpts/00-how-to-use-this-atlas.md` | internal | Packet excerpts | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: updated to Java 27 / Boot 4.2.1 coverage.
- 2026-12-23: authored and verified; added packet, sources, walkthrough, and checklist.
