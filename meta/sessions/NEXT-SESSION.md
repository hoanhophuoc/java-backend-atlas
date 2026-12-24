# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, audits/gaps/GAP_ANALYSIS.md,
audits/books/BOOKS_AUDIT.md, and meta/sessions/NEXT-SESSION.md.

Context: As of 2026-12-23 the latest-only migration is complete for 39 verified
chapters, 46 outlines, and 17 runnable labs: Java 27, Spring Boot 4.2.1, Spring
Framework 7.1.1, Spring Data JPA 4.2.1, Hibernate ORM 7.4.18.Final, PostgreSQL 19.0,
Redis 8.12.2, MongoDB 9.0.9, MongoDB Java driver 5.17.0, Kafka 4.4.0, Kafka Streams
4.4.0, Spring AMQP 4.2.1, RabbitMQ 4.4.2, AWS SDK SQS 2.61.7, JUnit 6.1.3,
Testcontainers 2.0.5, Gradle 9.9.4. All 16 labs build and test on Temurin 27.0.1.1
(205 tests total).
Volume 03 Persistence chapters 01–05 use `code/java-jpa-hibernate/` (24 tests).
Volume 04 Data Stores chapters 01–06 are verified with `code/java-data-stores/`
(21 tests) and packets `sources/excerpts/04-*.md`; verification records are in
`meta/verifications/04-*.md`. Volume 05 Messaging & EDA chapters 01–05 are verified
with `code/java-messaging-eda/` (21 tests) and packets `sources/excerpts/05-*.md`;
verification records are in `meta/verifications/05-*.md`. Volume 06 API Design chapters
01–06 are verified with `code/java-api-design/` (28 tests) and packets
`sources/excerpts/06-*.md`; verification records are in `meta/verifications/06-*.md`. `meta/style-guide.md`, `meta/authoring-protocol.md`,
`meta/templates/chapter.md`, and AGENTS.md encode the latest-only rule. Verified
chapters: 7 in `book/01-java-27/`, chapters 01–06 in `book/02-spring-boot-4-2/`,
four orientation chapters in `book/00-orientation/`, chapters 01–05 in
`book/03-persistence/`, chapters 01–06 in `book/04-data-stores/`, chapters 01–05
in `book/05-messaging-eda/`, and chapters 01–06 in `book/06-api-design/`. The Boot 3-to-4 migration outline was deleted. 46 outlines remain to author to the deeper standard
(core technical 6,000-10,000 prose words; conceptual/craft/career 4,000-8,000;
internals, runnable labs, current failure paths, trade-offs, self-checks, annotated
sources, current APIs only). Local commits only; no push. Track D unstar proposal
still needs owner approval; no stars removed. Bookmark repo `Projects/Bookmark` at
local commit e657c56 (not pushed). Raw Chrome exports and `/home/phuochoan/BOOKS`
are read-only. See `meta/sessions/2026-12-23-api-design-batch.md`.

Tasks this session, in order:
1. Choose the next outline chapter from the remaining 46 (likely Volume 07
   Security, or a remaining topic)
   and follow the full chapter workflow: research packet from current official docs
   + 2026 in-scope books, draft to the deeper standard, runnable Gradle module with
   deterministic tests on Java 27 / Boot 4.2.1, fresh-context verifier, verification
   record, bookkeeping update, local commit.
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
