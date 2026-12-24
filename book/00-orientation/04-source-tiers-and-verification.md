---
id: 00.source-tiers-and-verification
title: Source Tiers and the Verification Workflow
part: 00-orientation
chapter: 4
level: junior
status: verified
verified_at: "2026-12-23"
versions:
  java: "27"
  spring-boot: "4.2.1"
sources:
  - id: repo-agents
    type: internal
    locator: "AGENTS.md: source hierarchy, hard rules, quality gates"
  - id: repo-authoring-protocol
    type: internal
    locator: "meta/authoring-protocol.md: research packet, draft, verification, freshness"
  - id: repo-frontmatter
    type: internal
    locator: "meta/frontmatter-schema.md: status, verified_at, sources"
  - id: repo-templates
    type: internal
    locator: "meta/templates/research-packet.md; meta/templates/verification.md"
  - id: repo-scripts
    type: internal
    locator: "scripts/verify_kb.py; scripts/verify_sources.py"
  - id: openjdk-jep523
    type: official
    locator: "Official JEP example: G1 default in all environments"
    url: "https://openjdk.org/jeps/523"
  - id: spring-boot-4-2-reference
    type: official
    locator: "Spring Boot 4.2.1 reference"
    url: "https://docs.spring.io/spring-boot/4.2/reference/index.html"
  - id: research-packet-00-source-tiers-and-verification
    type: internal
    locator: "sources/excerpts/00-source-tiers-and-verification.md"
prerequisites:
  - 00.how-to-use-this-bible
related:
  - 00.how-to-use-this-bible
  - 00.backend-mental-models
tags:
  - meta
  - research
---

# Source Tiers and the Verification Workflow

> **TL;DR.** Trust comes from traceable evidence. Rank sources by tier: official docs,
> API reference, JEPs, and release notes first; curated books second; bookmarks,
> blogs, and videos last. Write a research packet with short verbatim excerpts and
> locators before drafting. Prove code behavior with tests on the pinned toolchain.
> A fresh-context verifier checks claims against the packet and live sources before
> `status: verified`. Record `verified_at` and re-verify when versions or sources move.

## 1. Why it matters / mental model

An answer can be plausible, well written, and wrong for the pinned version. Version
numbers, default flags, API signatures, and dependency behavior change; memory and
blog posts drift. This Bible treats knowledge as an evidence pipeline:

```text
question -> primary sources -> research packet -> draft
         -> runnable code + tests -> independent verification
         -> verified chapter -> re-verification when sources/versions change
```

The pipeline makes each claim inspectable. A reader can open the inline source, find
the short excerpt in the packet, run the lab, and read what the verifier checked.

## 2. How it works (deep dive)

### 2.1 Source tiers and conflict rule

1. **Official:** vendor documentation, API Javadoc, specifications, JEPs, release
   notes, and repository metadata from the project. Official sources win on conflict.
2. **Curated books:** in-scope published books add explanation and design guidance;
   use PDF page locators and treat version-sensitive details as secondary to official
   docs.
3. **Community:** bookmarks, blogs, talks, and videos are discovery aids. Do not use
   them as the sole authority for a version-sensitive claim.

If an official page and a book disagree, follow the official page and record the
conflict in the packet. If a claim lacks a source, mark it pending or leave it out.

### 2.2 Packet entries

A useful packet entry has the source id, URL, exact version or JEP number, access date,
locator (section, heading, or PDF page), and a short verbatim excerpt. For example,
an entry for JEP 523 records the URL `https://openjdk.org/jeps/523`, the release line,
the access date, and the sentence that makes G1 the default in all environments. Keep
quotes short; never copy whole chapters or books into git.

For book entries, record edition, year, chapter, and PDF page. For internal sources,
record the repository path and section. Separate verified facts from open questions.

### 2.3 Freshness lifecycle

`verified_at` is an ISO date. A verified chapter becomes `stale` when the date exceeds
the freshness limit or when a pinned version, source URL, or API changes. The
re-verification path is: update the packet, re-check live sources, update chapter and
code, run gates, record the new verification, bump `verified_at`, and add a changelog
entry. Version pins come from `sources/registry/versions.yaml`, never memory.

### 2.4 Runnable evidence

A technical chapter names a module under `code/`, pins its toolchain and dependencies
in `build.gradle.kts`, and uses the repository Gradle wrapper. Tests assert behavior
deterministically; snippets in the chapter mirror real files. A build and test report
is evidence that the code compiles and runs on Java 27 with Spring Boot 4.2.1.

### 2.5 Independent verification

The verifier starts with fresh context, reads the packet, chapter, and code evidence,
and checks each claim against live primary sources. The verification record lists
claims checked, matches and mismatches, code-check output, findings, and a verdict.
Blocking findings are fixed and re-checked before `status: verified`. The verifier can
fail a chapter; the goal is a correct record, not a rubber stamp.

## 3. Modern usage (general engineering)

Run the mechanical gates from the repository root:

```bash
python3 scripts/verify_kb.py
python3 scripts/verify_sources.py
python3 -m unittest discover -s tests -v
.venv/bin/zensical build
```

`verify_kb.py` validates frontmatter, status/date rules, source presence for
non-outline chapters, navigation counts, and links between sections. `verify_sources.py`
validates the version matrix and official source registry. Unit tests cover the
validator logic; the site build checks page assembly.

**Mini exercise.** Pick a claim from a verified chapter, such as "Java 27 selects G1
by default when no collector flag is given." Find the inline JEP 523 citation, open
the packet excerpt, open the live JEP page, then run
`cd code/java-jvm-memory-and-gc && ./gradlew test build` and read
`defaultCollectorIsG1InAllEnvironments` in the test report. Write one packet entry and
one verification note in your own words.

## 4. Latest capabilities in the pinned version (current APIs only)

Current verified chapters are pinned to Java 27, Spring Framework 7.1.1, Spring Boot
4.2.1, JUnit 6.1.3, Testcontainers 2.0.5, and Gradle 9.9.4. Official sources include
the JDK 27 JEP pages (for example JEP 523 G1 default, JEP 534 compact object headers
default, JEP 536 JFR in-process redaction) and the Spring Boot 4.2.1 reference. Check
the version registry and source registry for the current dates before citing.

## 5. Alternatives and trade-offs

- **Full pipeline vs personal notes:** the full pipeline costs time but supports a
  long-lived reference; personal notes suit scratch work.
- **Live checks vs cached extracts:** live checks catch drift; cached extracts work
  offline but can age. Refresh before verification.
- **Breadth vs focused sources:** breadth reveals conflicts; focus keeps chapters
  readable. Choose the minimum authoritative set.
- **When not to claim verified:** if only a blog supports the claim, or the source is
  unavailable, leave the claim pending or omit it.

## 6. Decision guide

| Situation | Prefer | Avoid |
|---|---|---|
| Version-sensitive API behavior | Official reference, Javadoc, JEP, release notes | Blog or memory |
| Design explanation | Curated book with page locator plus official docs | Treating a book as live version truth |
| Conflicting sources | Higher tier wins; record conflict in packet | Blending both silently |
| Source URL moved | Fix registry, packet, chapter; re-verify | Broken citations |
| Mechanical gate fails | Fix the reported file and rerun the same gate | Disabling the check |

## 7. Production checklist

- [ ] Every version-sensitive claim has an inline citation and packet excerpt.
- [ ] No placeholder URLs or invented page numbers.
- [ ] Verified chapters carry a valid `verified_at`; pages older than the freshness
      window are re-verified or marked stale.
- [ ] Code module builds with the wrapper and pinned Java 27 toolchain; snippets match
      files.
- [ ] Verification record exists and lists findings plus verdict before `verified`.
- [ ] `verify_kb.py`, `verify_sources.py`, and unit tests pass after edits.

## 8. Pitfalls

1. **Writing from memory first.** Plausible claims hide missing evidence; collect the
   packet first.
2. **Citing the wrong version page.** Record exact version URLs and access dates.
3. **Inventing page numbers or placeholder links.** Fake precision destroys trust.
4. **Giving the verifier no context.** Provide claims, packet, and code evidence.
5. **Never revisiting verified pages.** Version drift turns correct pages into traps;
   follow the freshness lifecycle.
6. **Skipping code checks.** A chapter claim about runtime behavior needs a passing test
   on the pinned toolchain.

## 9. Verified example

Trace the claim "G1 is the default collector in all environments on Java 27" through
the pipeline: official source JEP 523; packet
`sources/excerpts/01-java-27-overview.md`; chapter
`book/01-java-27/01-java-27-overview.md`; lab `code/java-jvm-memory-and-gc/`, where
`MemoryFactsTest.defaultCollectorIsG1InAllEnvironments` asserts G1 collector names and
`./gradlew test build` passes on Java 27. The verification record
`meta/verifications/06-jvm-memory-and-gc.md` records the check and wording fixes.

## 10. Self-check

1. Which source tier wins when an official page conflicts with a book?
2. What must a packet entry contain for an official page and for a book?
3. What does an independent verifier check before a chapter becomes `verified`?
4. When does a verified chapter become stale, and what is the re-verification path?
5. Which gates run before a commit, and what does each validate?

## 11. Sources

| # | Source | Type | Used for | Verified |
|---|---|---|---|---|
| 1 | `AGENTS.md` | internal | Source hierarchy, rules, gates | 2026-12-23 |
| 2 | `meta/authoring-protocol.md` | internal | Packet, verification, freshness | 2026-12-23 |
| 3 | `meta/frontmatter-schema.md` | internal | Status and date validation | 2026-12-23 |
| 4 | `meta/templates/research-packet.md` | internal | Packet structure | 2026-12-23 |
| 5 | `meta/templates/verification.md` | internal | Verification record | 2026-12-23 |
| 6 | [JEP 523 G1 Default](https://openjdk.org/jeps/523) | official | Worked claim example | 2026-12-23 |
| 7 | [Spring Boot 4.2.1 reference](https://docs.spring.io/spring-boot/4.2/reference/index.html) | official | Current stack reference | 2026-12-23 |
| 8 | `sources/excerpts/00-source-tiers-and-verification.md` | internal | Packet excerpts | 2026-12-23 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed outline added.
- 2026-12-23: updated to Java 27 / Boot 4.2.1 coverage.
- 2026-12-23: authored and verified; added source tiers, packet format, gates, and example.
