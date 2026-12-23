# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
audits/gaps/GAP_ANALYSIS.md, audits/books/BOOKS_AUDIT.md, and
meta/sessions/NEXT-SESSION.md.

Context: As of 2026-12-23 there are 13 verified chapters (73 outline remain).
Chapter 06 `book/02-spring-boot-4-2/06-spring-boot-testing-overview.md`
(`02.spring-boot-testing-overview`, middle) was authored and independently verified
with research packet `sources/excerpts/02-spring-boot-testing-overview.md`,
verification record `meta/verifications/06-spring-boot-testing-overview.md`, and
runnable example `code/java-spring-boot-test-slices/` (21 deterministic tests
including a Spring-managed `@ServiceConnection` PostgreSQL container; Boot 4.2.1 BOM
resolving Spring Framework 7.1.1, JUnit 6.1.3, Testcontainers 2.0.5; Temurin 25).
Chapter 05 (`02.configuration-and-profiles`, 9-test module
`code/java-configuration-and-profiles/`), chapter 04 (`02.web-mvc-and-rest`),
chapter 03 (`02.auto-configuration-and-starters`), chapter 02
(`02.ioc-container-and-beans`), and chapter 07 (`01.jvm-performance-profiling`) were
verified earlier. The outline deepening work was committed as `5740fab`; chapter 06
is committed on top (local only, no push). Official sources registry now has 169
tier-1 entries (24 added for chapter 06: 23 testing/Testcontainers/JUnit/Boot 4.2
sources plus the Maven Central `spring-boot-dependencies-4.2.1.pom`). All gates
pass; all 13 Gradle modules build. Track A/D/F and Track B/C from the earlier
roadmap are done; Track D unstar proposal still needs owner approval; no stars
removed. Bookmark repo `Projects/Bookmark` is at local commit e657c56 (not pushed).
The 2026-12-22 export `Projects/Bookmark/bookmarks_12_22_26.html` has been synced
(2,121 anchors: 2,074 real + 47 suggested; 10 new `_Review` links pinned; 4 prior
items left export; deletion-list IDs 1184/83 still in raw export and dropped at
build). KB registry/report show 2,119 anchors = 2,072 real bookmarks + 47
`_Review/Suggested`; link health 2,119/2,119 cached (1,990 ok, 129 non-OK, 0 dead).
qmd embed from 2026-12-22 finished exit 0 (4,719 chunks from 67 documents; 37 chunks
failed due LLM session expiry; 4 documents pending; 235 files indexed, 73,227 vectors,
610.5 MB); optional follow-up: run `npx qmd update && npx qmd embed` to index the new
chapter/packet and finish pending chunks. Raw Chrome exports and
`/home/phuochoan/BOOKS` are read-only. Owner approved continuing on
phase-0-foundation with local commits (no push), archive moves only via approved
manifest, unstar only via approved manifest. The deeper chapter standard is active:
core technical chapters 6,000–10,000 prose words; conceptual/craft/career
4,000–8,000; mandatory internals, labs/anchor files, failure paths, trade-offs,
self-checks, annotated sources. See `meta/sessions/2026-12-22-outline-deepening.md`.

Tasks this session, in order:
1. Write the next chapter: `book/02-spring-boot-4-2/07-migration-spring-boot-3-to-4.md`
   (id `02.migration-spring-boot-3-to-4`, senior) following the full chapter workflow
   and the deeper standard/outline: research packet from Boot 4.0/4.2 migration and
   release notes + Framework 7.1 docs + in-scope books, draft, runnable Gradle module
   with deterministic tests, fresh-context independent verifier, verification record,
   coverage matrix/STATE update, local commit. Then continue the remaining outline
   volumes.
2. Bookmark backlog: review the 47 `_Review/Suggested` links (promote/drop)
   using the curated pipeline and owner-approved rules; if the owner re-imports
   `bookmarks_organized.html` and exports a new raw file, run the Bookmark
   pipeline (`sync.py` + verify) and refresh the KB bookmark audit; never
   modify raw exports or `/home/phuochoan/BOOKS`.
3. Optional: retry the 93 YouTube transcripts rate-limited (HTTP 429) after the
   2026-12-18 IPv4 retry; tier-3 sources only.
4. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and the
   affected ./gradlew build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
```
