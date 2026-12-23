# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
audits/gaps/GAP_ANALYSIS.md, audits/books/BOOKS_AUDIT.md, and
meta/sessions/NEXT-SESSION.md.

Context: As of 2026-12-23 there are 13 verified chapters (73 outline remain).
Chapter 06 `book/02-spring-boot-4-2/06-spring-boot-testing-overview.md`
(`02.spring-boot-testing-overview`, middle) was authored, independently verified,
then refreshed the same day to the owner's latest-only standard: Java 27 toolchain,
current Spring Boot 4.2.1 test modules/APIs, no legacy/deprecated/removed/weakness
commentary, and 30 citations (27 official, two 2026 books, research packet). Its
runnable example `code/java-spring-boot-test-slices/` builds and passes 21
deterministic tests on Java 27, including a Spring-managed `@ServiceConnection`
PostgreSQL container; sources registry has 171 tier-1 entries. `meta/style-guide.md`,
`meta/authoring-protocol.md`, and `meta/templates/chapter.md` now encode the
latest-only rule. Chapter 05 (`02.configuration-and-profiles`, 9-test module
`code/java-configuration-and-profiles/`), chapter 04 (`02.web-mvc-and-rest`),
chapter 03 (`02.auto-configuration-and-starters`), chapter 02
(`02.ioc-container-and-beans`), and chapter 07 (`01.jvm-performance-profiling`) were
verified earlier. Local commits only; no push. The remaining 12 verified chapters,
73 outlines, and code modules still target Java 25 LTS and old "What changed,
deprecated, or removed" section-4 content; migrating them to Java 27/latest-only
needs scoped batches and re-verification. Chapter 07
`02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md` is a Boot 3-to-4 migration
topic and conflicts with the latest-only direction; skip it unless the owner
explicitly asks for it. Track D unstar proposal still needs owner approval; no stars
removed. Bookmark repo `Projects/Bookmark` is at local commit e657c56 (not pushed);
KB registry/report show 2,119 anchors = 2,071 categorized + 1 `_Review/Archive` +
47 `_Review/Suggested`; link health cached (1,990 ok, 129 non-OK, 0 dead). qmd
embed from 2026-12-22 finished exit 0 (4,719 chunks from 67 documents; 4 documents
pending); optional follow-up: run `npx qmd update && npx qmd embed` to index the new
chapter/packet and finish pending chunks. Raw Chrome exports and
`/home/phuochoan/BOOKS` are read-only. Owner approved continuing on
phase-0-foundation with local commits (no push), archive moves only via approved
manifest, unstar only via approved manifest. The deeper chapter standard is active:
core technical chapters 6,000–10,000 prose words; conceptual/craft/career
4,000–8,000; mandatory internals, labs/anchor files, current failure paths,
trade-offs, self-checks, annotated sources, latest-only APIs, no legacy/deprecated/
removed/weakness commentary. See `meta/sessions/2026-12-22-outline-deepening.md`
and `meta/sessions/2026-12-23-spring-boot-testing-overview.md`.

Tasks this session, in order:
1. Decide with the owner whether to migrate the remaining chapters/outlines/code to
   Java 27 and latest-only coverage now, or proceed latest-only for new chapters
   only. If migrating, work in scoped chapters/batches: update packet, chapter,
   verified code/toolchain, run a fresh-context verifier, record verification, update
   coverage/STATE, and commit locally. Do not write the Boot 3-to-4 migration chapter
   unless explicitly requested.
2. Choose the next latest-only chapter from the outline volumes (for example
   `08-testing/02-junit-6-and-assertj.md`, `12-build-delivery/01-gradle-kotlin-dsl.md`,
   or `02-spring-boot-4-2` remaining topics) following the full chapter workflow:
   research packet from current official docs + 2026 in-scope books, draft, runnable
   Gradle module with deterministic tests on Java 27 / Boot 4.2.1, fresh-context
   independent verifier, verification record, bookkeeping update, local commit.
3. Bookmark backlog: review the 47 `_Review/Suggested` links (promote/drop)
   using the curated pipeline and owner-approved rules; if the owner re-imports
   `bookmarks_organized.html` and exports a new raw file, run the Bookmark
   pipeline (`sync.py` + verify) and refresh the KB bookmark audit; never modify raw
   exports or `/home/phuochoan/BOOKS`.
4. Optional: retry the 93 YouTube transcripts rate-limited (HTTP 429) after the
   2026-12-18 IPv4 retry; tier-3 sources only.
5. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and the
   affected ./gradlew build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
```
