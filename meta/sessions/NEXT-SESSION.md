# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, audits/gaps/GAP_ANALYSIS.md,
audits/books/BOOKS_AUDIT.md, and meta/sessions/NEXT-SESSION.md.

Context: As of 2026-12-23 the latest-only migration is complete for all 13 verified
chapters, 72 outlines, and 13 runnable labs: Java 27, Spring Boot 4.2.1, Spring
Framework 7.1.1, JUnit 6.1.3, Testcontainers 2.0.5, Gradle 9.9.4. All 13 labs build
and test on Temurin 27.0.1.1 (119 tests total). `meta/style-guide.md`,
`meta/authoring-protocol.md`, `meta/templates/chapter.md`, and AGENTS.md encode the
latest-only rule. Verified chapters: 7 in `book/01-java-27/`, chapters 01-06 in
`book/02-spring-boot-4-2/`. The excluded outline
`book/02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md` is intentionally
untouched; skip it unless the owner explicitly asks. 73 outlines remain to author to
the deeper standard (core technical 6,000-10,000 prose words; conceptual/craft/career
4,000-8,000; internals, runnable labs, current failure paths, trade-offs, self-checks,
annotated sources, current APIs only). Local commits only; no push. Track D unstar
proposal still needs owner approval; no stars removed. Bookmark repo
`Projects/Bookmark` at local commit e657c56 (not pushed). Raw Chrome exports and
`/home/phuochoan/BOOKS` are read-only. See
`meta/sessions/2026-12-23-latest-only-migration.md`.

Tasks this session, in order:
1. Choose the next outline chapter from the remaining 73 (for example
   `08-testing/02-junit-6-and-assertj.md`, `12-build-delivery/01-gradle-kotlin-dsl.md`,
   or a remaining Spring Boot 4.2.1 topic) and follow the full chapter workflow:
   research packet from current official docs + 2026 in-scope books, draft to the
   deeper standard, runnable Gradle module with deterministic tests on Java 27 /
   Boot 4.2.1, fresh-context verifier, verification record, bookkeeping update, local
   commit.
2. Keep all verified content latest-only: Java 27, Spring Boot 4.2.1, Spring
   Framework 7.1.1, current APIs; no old/deprecated/removed/weakness commentary.
3. Bookmark backlog: review the 47 `_Review/Suggested` links using the curated
   pipeline and owner-approved rules; never modify raw exports.
4. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and affected
   ./gradlew test build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
```
