# Session 2026-12-21 — Track B Book Ratings + Gap Audit

## Done

- Extracted the two books added 2026-12-20 into local-only text and rebuilt the
  book index:
  - `Structure and Interpretation of Computer Programs` (`bc99872a72dc`, 2e,
    1996): `pdftotext -layout` -> 1,398,954 bytes.
  - `Computer Architecture: A Quantitative Approach` (`650c0703aefa`, 7e, 2027):
    `pdftotext -layout` -> 9,890,866 bytes.
  - `python3 scripts/build_book_index.py` rebuilt 104 active docs in
    `sources/booktexts/` (59,947 pages, 1,729 chapter markers). Original PDFs in
    `/home/phuochoan/BOOKS` were not touched; 117 local extract dirs = 104 active +
    13 kept off-stack archived extracts.
- Harvested Goodreads `book/auto_complete` JSON for all 104 active in-scope books
  (83 core-backend + 21 foundational-se) on 2026-12-21 and wrote the source-backed
  ledger `sources/registry/book-ratings.json` (`verified_at: 2026-12-21`, evidence
  URL per record, matched title/author, notes for edition caveats) plus
  `audits/books/BOOK_RATINGS.md`.
  - Coverage: 102 rated, 1 entry with 0 ratings (`Pro Spring Boot 4`, 247612169),
    1 no Goodreads match (`Testing Spring Boot Applications Demystified`; Leanpub
    page confirms 100% complete, last updated 2026-01-07, so recorded as `n/a`).
  - Mean average rating 4.25, median 4.24, median ratings count 728;
    core-backend mean 4.23 (81/83 rated), foundational-se mean 4.32 (21/21 rated).
  - Flags: 10 thin sample (<25 ratings), 9 below 4.0, 1 no ratings, 1 no match.
  - Candidate selection ranked by highest ratings count among author-overlap +
    title-token matches, so duplicate/zero-rating listings do not win. Edge cases
    recorded with per-record notes: OCP Java SE 21 (4.46 x12, not 0-rating dup),
    Microservices Patterns ("Microservice Patterns" singular, 4.24 x723),
    Spring Security in Action (4.52 x50 over 4.50 x32), Core Java Vol I/II
    (earlier printings without edition ordinal; 4.19 x480 / 3.97 x333 vs 7/11 on
    14th-ed entries), Stratospheric (co-author first-listed, 4.33 x3), Software
    Architecture The Hard Parts (4.24 x955 via dedicated query), Learning Spring
    Boot 4 (3.00 x1).
- Archive/ratings outcome: **0 new archive candidates**; reputation is a signal
  only and all low averages are well-sampled books still useful in their mapping
  or thin-sample 2026 titles. `audits/books/archive-proposal.md` unchanged.
- Re-checked gap candidates from primary sources on 2026-12-21 and updated
  `audits/gaps/GAP_ANALYSIS.md` §3.2:
  - Verified Packt *Learn PostgreSQL, 3rd Ed.* (Nov 2026, 784 pp, PostgreSQL 19,
    ISBN 9781806699377).
  - Watch *Spring Start Here, Second Edition* (Manning MEAP began Jun 2026, last
    updated Oct 2026, ISBN 9781633433861, stated fully updated for Spring
    Framework 7 and Spring Boot 4); replaces 1st ed at GA.
  - Watch *OCP Oracle Certified Professional Java SE 25 Developer Study Guide*
    (Wiley, Feb 2027, 992 pp, ISBN 9781394434275, Exam 1Z0-830).
  - No established-publisher Java 27 or Boot 4.2.1-specific book found; current
    Java 27 listing is independently published with no track record.
- Added `tests/test_book_ratings.py` (3 tests: coverage vs active in-scope books
  and status counts, evidence URL/flag consistency, report anchors).
- Updated `audits/README.md`, `audits/books/BOOK_TEXT_EXTRACTION.md`,
  `meta/STATE.md`, `meta/update-runbook.md` (115 -> 104 extracted in-scope texts),
  and `meta/sessions/NEXT-SESSION.md`.

## Verification

- `python3 scripts/verify_kb.py` — passed.
- `python3 scripts/verify_sources.py` — passed.
- `python3 -m unittest discover -s tests -v` — 66 tests, OK.
- `.venv/bin/zensical build` — passed.
- Goodreads `/search` HTML is blocked (HTTP 202 empty body); autocomplete JSON
  endpoint used instead. Leanpub page fetched (HTTP 200).

## Open / notes

- `.qmd/index.yml` points at the old absolute path
  `/home/phuochoan/Centralized Knowledge/java-backend-bible/...` (path not found),
  so `npx qmd update` skipped all collections; qmd index/embeddings still reflect
  the 2026-12-19 run (244 files, booktexts 115). Needs path fix + `qmd trust` as a
  separate maintenance task; 13 stale `sources/booktexts/*.md` from off-stack
  archived extracts remain locally.
- Branch `phase-0-foundation`; local commits only, no push. Next: Track D step 2
  (read-only unstar proposals), refresh 7 verified chapters to Boot 4.2.1 /
  Framework 7.1.1, then chapter 07.
