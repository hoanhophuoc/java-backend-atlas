# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Projects/Learning-Java-Spring Boot-Backend`:

```text
Read AGENTS.md, meta/STATE.md, meta/star-guidelines.md,
meta/sessions/2026-12-20-audit-refresh-stars-memory.md, and meta/sessions/NEXT-SESSION.md.

Context: 2026-12-20 session finished Track A (version + bookmark source refresh),
first pass of Track D (GitHub stars audit, read-only), and Track F (Basic Memory +
global AGENTS). Owner decisions: order A -> D -> F first, then B -> C. Unstar only
with an approved manifest (currently only proposals). Bookmarks: move only off-stack
technical links to Archive; leave personal/IELTS/non-programming untouched.
Baseline commit `e8d874d` on branch phase-0-foundation, plus the 2026-12-21
bookmark audit refresh commit (no push).

Done already: Track A refresh, book registry reconciled (177 active + 87 archived),
tools installed/smoke-tested (Vale, lychee, markdownlint-cli2, graphifyy), Track F
memory configured, Track C bookmark triage done 2026-12-21 (23 new `_Review`
items across the 20/12 and 21/12 exports; 1 off-stack archived; see
`meta/sessions/2026-12-21-bookmark-triage.md`), bookmark link diagnosis
refreshed 2026-12-21, dead 404 bookmark ID 312 and four broken links (IDs 531,
600, 1164, 1637) removed via `deletions.csv` (Bookmark commits `4db7ea4` and
`7c12552`; 2,111 cached: 1,981 ok, 130 non-OK, 0 dead; see
`meta/sessions/2026-12-21-bookmark-four-link-cleanup.md`). All gates pass.

Tasks this session, in order:
1. Track D step 2 (read-only): review audits/stars/STARS_AUDIT.md, other category,
   36 duplicate-name groups, and unstar-proposal; add subjective cleanup proposals
   (superseded/duplicate/obsolete tools) with reasons into the proposal JSON/MD.
   Do NOT unstar anything; wait for owner approval.
2. Track B: deepen the book audit with rating/reputation evidence for in-scope books
   (Goodreads/Amazon/publisher/author sources, verified 2026-12-20), add rating
   columns to the ledger if useful, propose additional archive candidates via a
   manifest (never delete originals), and verify missing-book recommendations for
   Java 27 / Spring Boot 4.2.1 / backend gaps from primary sources. Extract text for
   the 2 new books (SICP 2e, Computer Architecture 7e) if they are used as sources.
3. Bookmark follow-up: owner imports curated `/home/phuochoan/Projects/Bookmark/bookmarks_organized.html`
   before the next Chrome export; KB link-health cache refreshed 2026-12-21 for all
   2,111 registry URLs (1,981 ok, 130 non-OK; 0 dead). Pipeline repo local commits
   `170ed19`, `02d6dce`, `4db7ea4`, and `7c12552` are not pushed.
4. Update meta/STATE.md, coverage matrix, session log, NEXT-SESSION; run
   `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
   `python3 -m unittest discover -s tests -v`, and `.venv/bin/zensical build`.
   Commit on phase-0-foundation (no push unless asked).

Never modify /home/phuochoan/BOOKS or /home/phuochoan/Projects/Bookmark/bookmarks.html.
Reply to the owner in Vietnamese. Keep repo files in English.
```
