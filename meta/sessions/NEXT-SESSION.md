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
Baseline commits 161637d and 23d8f44 on branch phase-0-foundation (no push).

Tasks this session, in order:
1. Finish approved tools setup: install Vale and lychee via mise (user already
   approved), add markdownlint-cli2 as a devDependency or run via npx, add configs
   (vale.ini, .markdownlint-cli2.jsonc), run smoke checks on a small subset of book/
   and record results. Install graphifyy with uv tool and run a small trial on a sample
   (e.g. code/java25-overview/ or a few book files); if it needs a paid model or
   Claude Code-only flow, record that and stop; do not upload the repo.
2. Track D step 2 (read-only): review audits/stars/STARS_AUDIT.md, other category,
   36 duplicate-name groups, and unstar-proposal; add subjective cleanup proposals
   (superseded/duplicate/obsolete tools) with reasons into the proposal JSON/MD.
   Do NOT unstar anything; wait for owner approval.
3. Track B: deepen the book audit with rating/reputation evidence for in-scope books
   (Goodreads/Amazon/publisher/author sources, verified 2026-12-20), add rating
   columns to the ledger if useful, propose additional archive candidates via a
   manifest (never delete originals), and verify missing-book recommendations for
   Java 27 / Spring Boot 4.2.1 / backend gaps from primary sources.
4. Track C (after B): curate bookmarks from /home/phuochoan/Projects/Bookmark/bookmarks.html
   (2,112 anchors): triage 18 new _Review items, verify links for new items, apply the
   owner's archive rule for off-stack technical links only, regenerate audit and tests.
5. Update meta/STATE.md, coverage matrix, session log, NEXT-SESSION; run
   `python3 scripts/verify_kb.py`, `python3 scripts/verify_sources.py`,
   `python3 -m unittest discover -s tests -v`, and `.venv/bin/zensical build`.
   Commit on phase-0-foundation (no push unless asked).

Never modify /home/phuochoan/BOOKS or /home/phuochoan/Projects/Bookmark/bookmarks.html.
Reply to the owner in Vietnamese. Keep repo files in English.
```
