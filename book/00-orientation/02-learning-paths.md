---
id: 00.learning-paths
title: 'Learning Paths: Junior to Staff'
part: 00-orientation
chapter: 2
level: junior
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- career
- learning
---

# Learning Paths: Junior to Staff

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** a clear path prevents gaps between language basics, Spring fundamentals, persistence, APIs, security, and production operations.
- **Mental model:** layered skill graph — Java core → Spring runtime → web/data → testing/security → architecture/distributed systems → delivery/career; each layer has a project outcome.
- **Learning outcomes:** pick a path for junior, middle, senior, or staff; map prerequisites; produce evidence of skill through runnable projects and design documents.
- **Prerequisites / artifact:** none; produce a personal 90-day plan and one capstone project brief.

## 2. How it works (deep dive)

- Role expectations: what changes from junior to middle, senior, and staff in scope, autonomy, quality, communication, and impact.
- Prerequisite graph across volumes 01–15; which chapters are core, which are electives, and where alternatives overlap.
- Project ladder: small CLI/API → Spring Boot service with persistence/security/tests → modular monolith → distributed system with observability and delivery pipeline.
- Study method: read a verified chapter, read the packet/primary source, run the lab, write a short note, then teach it back.
- How to use outline chapters before they are verified: study plan and reading list, not evidence.
- Portfolio alignment: map each project outcome to a chapter and to an interview/story.

## 3. Modern usage (general engineering)

- **Version-pinned setup:** start with Java 27 LTS and Spring Boot 4.2.1 modules already in `code/`; keep a single local JDK/toolchain file.
- **Guided labs:** build a 12-week junior plan; build a 16-week middle/senior plan; review a capstone architecture against a checklist.
- **Best practices:** one active project per phase; revisit fundamentals; track reading with status and verification dates.
- **Artifact (planned):** learning-path matrix and capstone rubric — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current reading paths for Java 27 and Spring Boot 4.2.1 based on the verified chapter graph.
- Version-pinned setup guidance using the Java 27 modules in `code/`.

## 5. Alternatives and trade-offs

- **Depth-first vs breadth-first:** depth builds confidence; breadth builds mental maps; alternate by phase.
- **Book-first vs project-first:** books give structure; projects expose gaps; run them together.
- **Specialist vs generalist path:** both need Java/Spring foundations; diverge after persistence/API/testing.
- **When not to follow a rigid path:** experienced engineers can start from diagnostic self-checks and fill only gaps.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Junior with basic Java | Java volume + Spring Boot chapters 1–4 + one REST project | Distributed systems or staff-level architecture first |
| Middle engineer | Persistence, API design, testing, security, observability | Reading only theory without a deployed lab |
| Senior engineer | Architecture, distributed systems, delivery, operations | Skipping fundamentals that explain failures |
| Staff-track engineer | Architecture trade-offs, SLOs, system design, mentoring/career | Treating tool knowledge as equal to impact |

## 7. Production checklist

- [ ] Every path ends with a runnable project, tests, and a short design note.
- [ ] Each phase has a measurable definition of done.
- [ ] Prerequisites are satisfied before advanced modules.
- [ ] Review the plan monthly against verified chapters and gaps.

## 8. Pitfalls

1. **Collecting chapters instead of finishing projects** — reading without labs creates shallow knowledge; finish one artifact per phase.
2. **Skipping Java/concurrency foundations** — Spring abstractions hide problems that later appear as performance or correctness bugs.
3. **Following a fixed timeline blindly** — adjust for prior experience and measured gaps.
4. **Using outline pages as study truth** — outline items are goals, not verified facts.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** a sample learning plan mapped to volumes/chapters and a capstone rubric with observable acceptance criteria.
- **Evidence required at verification:** reviewed plan template, project checklist, and links to existing verified modules.

## 10. Self-check

1. What are the prerequisite layers from Java core to production delivery?
2. Which chapters and projects would you choose for a middle backend engineer in 12 weeks?
3. What evidence proves a learner completed a phase?
4. How do you adjust a path when a chapter is still outline-only?

## 11. Sources

- **Target official sources:** roadmap sources from Java/Spring official documentation and role/career references used by the volume books.
- **Volume books:** career and engineering books listed in volume READMEs (for example Software Engineer's Guidebook, Staff Engineer, Pragmatic Programmer).
- **Packet plan:** create `sources/excerpts/00-learning-paths.md` with locators before drafting claims.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
