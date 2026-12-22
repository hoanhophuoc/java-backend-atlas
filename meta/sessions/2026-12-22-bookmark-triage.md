# Session 2026-12-22 — Bookmark Triage for 22/12 Export

## Done

- Ran the owner's pipeline in `/home/phuochoan/Projects/Bookmark/` on the
  2026-12-22 raw export (`bookmarks_12_22_26.html`, read-only): 2,121 anchors =
  2,074 real + 47 `_Review/Suggested`; `sync.py` matched 2,111 old IDs, added 10
  new links, and recorded 4 prior items (IDs 531, 600, 1164, 1637) leaving the
  export. Deletion-list IDs 1184 and 83 remain in the raw export and are dropped
  at build (output 2,072 real + 47 suggested = 2,119 anchors).
- Pinned all 10 new `_Review` links in `classify_pins.py`: seven spec-driven
  development videos (OpenSpec, GitHub Spec Kit, Spring I/O 26, AI Native DevCon,
  and SDD explainers) -> `AI & LLM / Coding Agents & Harnesses`;
  `1password.com` -> `9. Cá nhân / Tiện ích / Bảo mật tài khoản & Xác thực`;
  `bestbuy.com` -> `9. Cá nhân / Đời sống / Mua sắm & Du lịch`;
  `claude.com/contact-sales/claude-for-oss` -> `AI & LLM / Conversational
  Assistants`. 1Password, Claude and the seven videos returned HTTP 200; Best Buy
  timed out from this machine (Akamai) but its country-selector page answered via
  the web reader. `_Suggested` stays 47; `_Review/Archive` stays 1 (C++ concurrency
  video); `_Review/Dead links (Archive)` empty.
- Regenerated curated tree, docs, audit CSVs and CI sample in the Bookmark repo;
  gates passed: `classify.py` (2,119 rows, 237 leaves, 0 unmapped/uncategorized),
  `build.py` (`output_bookmarks: 2072`, `dropped: 31`, `titles_repaired: 7`),
  `audit_docs.py`, `check.py` (9/9), `verify.py` (53/53), CI sample `verify.py`
  (53/53), `test_doc_counts.py` (61 numbers, 0 wrong), `test_one_host_leaf.py`,
  `test_pin_scope.py`, `test_source_pick.py`, `test_pre_import_check.py`,
  `pre_import_check.py bookmarks_organized.html bookmarks_12_22_26.html`
  (expected differences only: IDs 1184/83 dropped, 7 titles repaired).
- Committed locally in `Projects/Bookmark`: `e657c56 Triage 10 new _Review
  bookmarks and refresh curated tree` (not pushed).
- KB side: ran `scripts/audit_bookmarks.py`, `scripts/check_links.py` (all 2,119
  URLs cached), `scripts/diagnose_links.py --update-status` (129 non-OK, 0 dead),
  and `scripts/audit_bookmarks.py` again. Regenerated
  `sources/registry/bookmarks.json`, `audits/bookmarks/BOOKMARKS_AUDIT.md`,
  `audits/bookmarks/archive-proposal.md`, `audits/bookmarks/link-issues.md` and
  `.json`. Updated `tests/test_audit_bookmarks.py`, `audits/README.md`,
  `audits/gaps/GAP_ANALYSIS.md`, `meta/STATE.md`, and `NEXT-SESSION.md`.
- Current KB counts: 2,119 anchors = 2,072 real (2,071 categorized + 1 archive) +
  47 suggested; 237 folders; personal 304; topics `architecture-cs` 466,
  `other-languages` 351, `personal` 304, `dev-tools` 229, `java-spring` 217,
  `devops-cloud` 210, `learning` 119, `career` 106, `database` 69, `review` 48.
  Link health: 1,990 ok, 129 non-OK = 96 blocked (71 bot challenges, 23 WAF blocks,
  1 auth required, 1 rate limited), 30 error (19 local DNS blocks, 9 connection
  errors, 2 TLS), 3 client_error (400); `link-issues.md` has all 129 diagnosed
  entries.

## Verification

- Bookmark repo: `python3 check.py` 9/9; `(cd ci_sample && PYTHONPATH=.. python3
  ../verify.py)` 53 passed; `python3 pre_import_check.py` expected only;
  `git diff --check` clean.
- KB repo gates: `python3 scripts/verify_kb.py`,
  `python3 scripts/verify_sources.py`,
  `python3 -m unittest discover -s tests -v`, `.venv/bin/zensical build`,
  `git diff --check`.

## Open / notes

- 47 `_Review/Suggested` remain for owner triage; 129 non-OK link statuses are
  expected bot/WAF/DNS/local network issues rather than confirmed dead links.
- Raw Chrome export still has deletion-list IDs 1184 and 83 until the owner
  re-imports `bookmarks_organized.html`; never edit raw exports.
- Next chapter: `book/02-spring-boot-4-2/02-ioc-container-and-beans.md`.
- Local commits only; no push.
