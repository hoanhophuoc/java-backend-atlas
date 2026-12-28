# Next Session — Resume Prompt

Current state: **85 verified / 0 outline chapters, 26 labs, 638 lab tests,
55 version rows, 493 official sources**. Latest batch: Volume 15 Career
completed at local commit (not pushed). Review fixes and lab cuts are recorded in
`meta/sessions/2026-12-28-career-review-fixes.md` and
`meta/sessions/2026-12-28-career-lab-cuts.md`; the original batch log is
`meta/sessions/2026-12-26-career-batch.md`.

You are working in `/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`
on branch `phase-0-foundation`, after a clean local commit. Raw Chrome exports and
`/home/phuochoan/BOOKS` are read-only.

Tasks this session, in order:
1. All 85 planned chapters are now verified and no outlines remain. Check for version
   bumps or broken sources that require the update workflow in `meta/authoring-protocol.md`;
   keep verified content latest-only (Java 27, Spring Boot 4.2.1, Spring Framework 7.1.1,
   Spring AI 2.1.1, current APIs).
2. Bookmark backlog: the 47 `_Review/Suggested` links were triaged on 2026-12-28
   (33 approved and pinned to existing topic leaves; 14 left with no matching leaf).
   A newer raw Chrome export `bookmarks_12_28_26.html` (2,285 anchors) appeared that day
   and was not synced; review/sync it with the curated pipeline only after owner
   direction, and never modify raw exports.
3. Review whether to add new volumes/chapters; only do so with owner direction and the
   full packet -> draft -> lab -> independent verifier -> verification record workflow.
4. Update `meta/STATE.md`, `meta/coverage-matrix.md`, session log, NEXT-SESSION; run
   `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
   `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`, and
   affected `./gradlew --no-daemon test build`; commit locally (no push unless asked).

Never modify `/home/phuochoan/BOOKS` or the raw Chrome bookmark exports.
Never unstar without owner approval of a manifest.
Reply to the owner in Vietnamese. Keep repo files in English.
