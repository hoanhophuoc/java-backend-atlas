# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
audits/gaps/GAP_ANALYSIS.md, audits/books/BOOKS_AUDIT.md, and
meta/sessions/NEXT-SESSION.md.

Context: Track A (version + bookmark source refresh), Track C (bookmark triage
and cleanup), Track D first pass (read-only GitHub stars audit), and Track F
(Basic Memory + global AGENTS) are done. Bookmark repo `Projects/Bookmark` is
at local commit 89cc506 (not pushed). KB registry/report show 2,109 anchors =
2,062 real bookmarks + 47 suggested after removing IDs 312, 531, 600, 1164,
1637, 1184, 83 via deletions.csv; link health 2,109/2,109 cached (1,981 ok,
128 non-OK, 0 dead). 7 chapters are verified against Boot 4.2.0 / Framework
7.1.0; 79 outline chapters remain. Owner approved continuing on
phase-0-foundation with local commits (no push), archive moves only via
approved manifest, unstar only via approved manifest.

Tasks this session, in order:
1. Track B (book quality audit): build source-backed rating/reputation evidence
   for in-scope books (Goodreads rating + ratings count, Amazon/publisher/author,
   community recognition, edition currency; record URL + verified_at; n/a where
   no public data), add the data/report to audits/books, propose extra archive
   candidates via manifest only, verify missing-book/gap recommendations for Java
   27 / Spring Boot 4.2.1 / backend from primary sources, and extract/index the
   2 new books (SICP 2e, Computer Architecture 7e) if used as sources.
2. Track D step 2 (read-only): review audits/stars/STARS_AUDIT.md, other
   category, 36 duplicate-name groups, 30 review candidates, 4 fork proposals;
   add subjective cleanup proposals with reasons to unstar-proposal.json/md.
   Do NOT unstar; wait for owner approval.
3. Refresh the 7 verified chapters (and code examples) from Boot 4.2.0 /
   Framework 7.1.0 to 4.2.1 / 7.1.1; update frontmatter versions, claims,
   code/build files, meta/coverage-matrix.md; rerun builds and gates.
4. Write the next chapter: book/01-java-25-lts/07-jvm-performance-profiling.md
   (id 01.jvm-performance-profiling) following the chapter workflow: research
   packet, draft, Gradle code + tests, independent verifier, matrix/STATE.
5. Bookmark follow-up: review the 47 _Review/Suggested links (promote/drop);
   when the owner re-imports bookmarks_organized.html into Chrome and exports a
   new dated file, run sync.py + pipeline in Projects/Bookmark and refresh KB
   audit. Never modify raw Chrome exports or /home/phuochoan/BOOKS.
6. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and the
   affected ./gradlew build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Reply to the owner in Vietnamese. Keep repo files in English.
```
