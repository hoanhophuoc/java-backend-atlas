---
batch: outlines-latest-only
date: 2026-12-23
verifier: fresh-context source audit + independent researcher-web check
result: pass
---

# Verification: 72 Outline Chapters Migrated to Latest-Only

## Scope

All 72 outline chapters outside the excluded Boot 3-to-4 migration topic were migrated
to the pinned stack: Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1, Spring Modulith
2.2.0, Spring Cloud 2026.0.1, Spring AI 2.1.1. `book/02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md`
was intentionally left unchanged per owner direction and remains an outline.

## Changes checked

- Frontmatter `java: "27"` and current version pins across outlines; tags use `java27`.
- Section 4 heading in each outline is `## 4. Latest capabilities in the pinned version (current APIs only)`
  with current-topic capability bullets.
- Two off-standard outlines were renamed and their IDs updated in navigation and
  coverage: `03.hibernate-7-query-and-schema-validation` and
  `14.refactoring-brownfield-codebases`.
- Current API wording only in outline scope; remaining matches for "removed" are domain
  terms (entity lifecycle state, orphan removal, removed fields in diff checks) or book
  titles in the library (Working Effectively with Legacy Code).

## Gates

- `python3 scripts/verify_kb.py` -> 86 pages, 13 verified / 73 outline, 0 errors.
- `python3 scripts/verify_sources.py` -> 22 version rows, 171 official sources valid.
- Independent researcher-web check confirmed JDK 27/JEP and Spring Boot 4.2.1 baseline
  claims; resulting wording fixes applied to chapters 04 and 05.

## Result

pass — outlines are aligned to latest-only Java 27 / Boot 4.2.1 wording, with the
excluded migration chapter untouched.
