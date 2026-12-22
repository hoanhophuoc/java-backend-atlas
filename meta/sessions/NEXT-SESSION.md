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
Memory + global AGENTS) are done. The 7 verified chapters were refreshed on
2026-12-22: the version-pinned chapters (`01-java-25-overview`,
`02-spring-7-1-boot-4-2-overview`) and `code/spring-boot-4-2-overview` now pin
Spring Boot 4.2.1 / Spring Framework 7.1.1; source packets and registries
updated; independent verifier passed; all gates pass. 79 outline chapters
remain. Bookmark repo `Projects/Bookmark` is at local commit 89cc506 (not
pushed). KB registry/report show 2,109 anchors = 2,062 real bookmarks + 47
suggested. Owner approved continuing on phase-0-foundation with local commits
(no push), archive moves only via approved manifest, unstar only via approved
manifest.

Tasks this session, in order:
1. Write the next chapter: book/01-java-25-lts/07-jvm-performance-profiling.md
   (id 01.jvm-performance-profiling) following the chapter workflow: research
   packet from official JDK/JEP/JFR/JMH docs + in-scope books (Java Performance
   2e, Troubleshooting Java 2e, Optimizing Cloud Native Java 2e), draft, Gradle
   code + deterministic tests, fresh-context independent verifier,
   matrix/STATE update. Then continue the remaining volume 01/02 chapters.
2. Bookmark follow-up: review the 47 _Review/Suggested links (promote/drop);
   when the owner re-imports bookmarks_organized.html into Chrome and exports a
   new dated file, run sync.py + pipeline in Projects/Bookmark and refresh KB
   audit. Never modify raw Chrome exports or /home/phuochoan/BOOKS.
3. Optional: retry 93 YouTube transcripts rate-limited (HTTP 429) after the
   2026-12-18 IPv4 retry; tier-3 sources only.
4. Update meta/STATE.md, meta/coverage-matrix.md, session log, NEXT-SESSION; run
   python3 scripts/verify_kb.py, python3 scripts/verify_sources.py,
   python3 -m unittest discover -s tests -v, .venv/bin/zensical build, and the
   affected ./gradlew build; commit locally (no push unless asked).

Never modify /home/phuochoan/BOOKS or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
```
