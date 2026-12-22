# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
audits/gaps/GAP_ANALYSIS.md, audits/books/BOOKS_AUDIT.md, and
meta/sessions/NEXT-SESSION.md.

Context: As of 2026-12-22 there are 10 verified chapters (76 outline remain):
chapter 03 `book/02-spring-boot-4-2/03-auto-configuration-and-starters.md`
(`02.auto-configuration-and-starters`, middle) was authored and independently
verified with research packet `sources/excerpts/03-auto-configuration-and-starters.md`,
verification record `meta/verifications/03-auto-configuration-and-starters.md`,
and runnable example `code/java-auto-configuration-and-starters/` (9 deterministic
tests, Boot 4.2.1 BOM resolving Spring Framework 7.1.1, Temurin 25.0.5.1).
Chapter 02 (`02.ioc-container-and-beans`) and chapter 07
(`01.jvm-performance-profiling`) were verified earlier the same day.
Official sources registry now has 122 tier-1 entries (10 added for chapter 03:
auto-configuration reference/Javadoc, condition annotations, migration guide,
release notes, application properties). All gates pass; all 10 Gradle modules
build. Track A/D/F and Track B/C from the earlier roadmap are done; Track D
unstar proposal still needs owner approval; no stars removed. Bookmark repo
`Projects/Bookmark` is at local commit e657c56 (not pushed). The 2026-12-22
export `Projects/Bookmark/bookmarks_12_22_26.html` has been synced (2,121
anchors: 2,074 real + 47 suggested; 10 new `_Review` links pinned; 4 prior items
left export; deletion-list IDs 1184/83 still in raw export and dropped at
build). KB registry/report show 2,119 anchors = 2,072 real bookmarks + 47
`_Review/Suggested`; link health 2,119/2,119 cached (1,990 ok, 129 non-OK,
0 dead). Raw Chrome exports and `/home/phuochoan/BOOKS` are read-only. Owner
approved continuing on phase-0-foundation with local commits (no push),
archive moves only via approved manifest, unstar only via approved manifest.

Tasks this session, in order:
1. Write the next chapter: `book/02-spring-boot-4-2/04-web-mvc-and-rest.md`
   (id `02.web-mvc-and-rest`, middle) following the full chapter workflow:
   research packet from official Spring Framework 7.1 / Spring Boot 4.2 docs
   + in-scope books, draft, runnable Gradle module with deterministic tests,
   fresh-context independent verifier, verification record, coverage
   matrix/STATE update, local commit. Then continue the remaining volume 02
   Spring chapters and other outline volumes.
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
