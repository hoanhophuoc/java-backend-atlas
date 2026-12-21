# Session 2026-12-21 — Track C Bookmark Triage

## Done

- Synced/triaged the 18 new `_Review` links from the 2026-12-20 export and the 5 new
  `_Review` links from the 2026-12-21 export (`bookmarks_12_21_26.html`, 2,116
  anchors) in the owner's pipeline `/home/phuochoan/Projects/Bookmark/`; raw Chrome
  exports and `/home/phuochoan/BOOKS` were not modified.
- Link check: all 23 new links live (HTTP 200; 3 Wikipedia pages returned 429 to the
  crawler but REST summary API returned 200).
- Applied the owner's archive rule: only 1 off-stack technical video (`C++
  Multithreading & Concurrency`) remains in new leaf `_Review/Archive`. Personal
  links (6 from 20/12 + Ming Dynasty from 21/12) stayed in personal leaves; IELTS
  untouched; the other technical links went to topic leaves. The 21/12 export also
  removed `My beginners roadmap` (ID 3375), which left the tree.
- 21/12 placements: `mhfed/vn-law-check` repo root → `Security & Cryptography /
  Licensing & Regulatory Compliance` (same leaf as its `/tree/main` page ID 399;
  shared URL pin group), `openspec.dev` → `AI & LLM / Coding Agents & Harnesses`,
  `mydramalist.com/6495-ming-dynasty` → `Phim & TV / Phim Trung Quốc (Cổ trang &
  Lịch sử)`, `heartleo/zlib` → `Learning / Books & Reading / Ebook Libraries &
  Repositories`, `doorlessai/explainer-video` → `AI & LLM / Creative & Media Tools`.
- Preserved 47 `_Review/Suggested` export links as suggested leaves (`R_SUGG_ARCH`,
  new `R_SUGG_CLOUD`, new `R_SUGG_DB`) without counting them as real bookmarks; 24
  deleted IDs absent from the export are logged as `DROP_SAVED`.
- Updated pipeline taxonomy/pins/classify/build/audit/verify, docs, and regenerated
  `bookmarks_organized.html`, `assign.csv`, stats, audit CSVs, and `ci_sample/`.
  Pipeline gates pass: `verify.py` 53/53, CI sample 53/53, doc counts 61/61, plus
  `test_one_host_leaf.py`, `test_pin_scope.py`, `audit_docs.py`.
- KB side: `scripts/audit_bookmarks.py` now reads curated
  `/home/phuochoan/Projects/Bookmark/bookmarks_organized.html` by default and reports
  2,116 anchors = 2,068 categorized + 1 archive + 47 suggested (personal 303;
  `_Review` 48). Regenerated `sources/registry/bookmarks.json`,
  `audits/bookmarks/BOOKMARKS_AUDIT.md`, `audits/bookmarks/archive-proposal.md`;
  updated `audits/README.md`, `audits/gaps/GAP_ANALYSIS.md`, `meta/STATE.md`, and
  `NEXT-SESSION.md`.
- Refreshed KB link-health cache on 2026-12-21 with `scripts/check_links.py`: all 22
  new registry links resolved ok (the 23rd new link left the export first); cache
  now covers all 2,116 registry URLs (1,953 ok, 163 non-OK). Regenerated
  `audits/bookmarks/BOOKMARKS_AUDIT.md`.

## Open / skipped

- Raw Chrome exports still have the unsorted `_Review` links until the owner imports
  the curated `bookmarks_organized.html`.
- Changes committed locally; no push.
