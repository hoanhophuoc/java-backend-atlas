# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
audits/gaps/GAP_ANALYSIS.md, audits/books/BOOKS_AUDIT.md, and
meta/sessions/NEXT-SESSION.md.

Context: Track A (version + bookmark source refresh), Track B (book ratings +
gap audit, new books extracted/indexed), Track C (bookmark triage and cleanup),
Track D steps 1-2 (read-only GitHub stars audit + manual review: 10 proposed
unstar, 34 kept, 0 unresolved; owner approval pending), and Track F (Basic
Memory + global AGENTS) are done. Bookmark repo `Projects/Bookmark` is at local
commit 89cc506 (not pushed). KB registry/report show 2,109 anchors = 2,062 real
bookmarks + 47 suggested. 7 chapters are verified against Boot 4.2.0 /
Framework 7.1.0; 79 outline chapters remain. Owner approved continuing on
phase-0-foundation with local commits (no push), archive moves only via
approved manifest, unstar only via approved manifest.

Tasks this session, in order:
1. Refresh the 7 verified chapters (and code examples) from Boot 4.2.0 /
   Framework 7.1.0 to 4.2.1 / 7.1.1; update frontmatter versions, claims,
   code/build files, meta/coverage-matrix.md; rerun builds and gates.
2. Write the next chapter: book/01-java-25-lts/07-jvm-performance-profiling.md
   (id 01.jvm-performance-profiling) following the chapter workflow: research
   packet, draft, Gradle code + tests, independent verifier, matrix/STATE.
3. Bookmark follow-up: review the 47 _Review/Suggested links (promote/drop);
   when the owner re-imports bookmarks_organized.html into Chrome and exports a
   new dated file, run sync.py + pipeline in Projects/Bookmark and refresh KB
   audit. Never modify raw Chrome exports or /home/phuochoan/BOOKS.
4. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and the
   affected ./gradlew build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
```
