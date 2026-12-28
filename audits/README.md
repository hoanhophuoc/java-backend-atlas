# Audits

Read-only audit outputs for this repository. **No original book or bookmark file is
modified or moved by the audit scripts.**

| Report | Generator | What it answers |
|---|---|---|
| `books/BOOKS_AUDIT.md` | `scripts/audit_books.py` | Inventory and verdicts for the 177 active PDF/EPUB books (87 archived under `_Archive` reported separately) |
| `books/archive-proposal.md` | `scripts/audit_books.py` | Proposed archive groups with reasons; nothing moved |
| `books/archive-manifest.json` | manual from audit | Approved-by-owner manifest consumed by `scripts/apply_archive.py` |
| `bookmarks/BOOKMARKS_AUDIT.md` | `scripts/audit_bookmarks.py` | Topic/domain/folder breakdown of 2,119 parsed anchors (2,104 categorized + 1 archive + 14 suggested) + link health |
| `bookmarks/link-issues.md` | `scripts/diagnose_links.py` | Per-link specific issue for non-OK bookmark links (bot/WAF challenge, DNS, TLS, 404…) |
| `bookmarks/link-issues.json` | `scripts/diagnose_links.py` | Machine-readable diagnosis records behind `link-issues.md` |
| `bookmarks/archive-proposal.md` | `scripts/audit_bookmarks.py` | Personal split, `_Review` queue, dead-link proposals |
| `books/archive-applied.md` | manual | Record of the approved 42-book move (2026-12-17) and the observed 45-book off-stack move (2026-12-20) to `/home/phuochoan/BOOKS/_Archive` |
| `sources/registry/books-archived.json` | `scripts/audit_books.py` | Inventory of the 87 PDF/EPUB books under `_Archive` (45 off-stack + 42 historic), not counted as active |
| `books/BOOK_VERIFICATION.md` | independent web verification (2026-12-17) | Re-verified 69 non-default book verdicts against live publisher/author sources; gap candidate facts |
| `books/BOOK_COVERAGE.md` | manual/generated | Active in-scope books mapped to Atlas volumes |
| `books/BOOK_RATINGS.md` | Goodreads `book/auto_complete` snapshot (2026-12-21) | Active in-scope book reputation: Goodreads average rating, ratings count, evidence URLs, thin/low flags; `sources/registry/book-ratings.json` is the ledger |
| `gaps/GAP_ANALYSIS.md` | manual (evidence-linked) | Library gaps, gap-filling recommendations, verification queue |

## Bookmark source

Canonical raw Chrome exports are read-only: the last export synced into the
curated pipeline was `/home/phuochoan/Projects/Bookmark/bookmarks_12_22_26.html`
(2026-12-22; post-import Chrome export with 2,121 anchors = 2,074 real + 47
`_Review/Suggested`); older `bookmarks.html` (2026-12-20) and dated copies are
untouched. A newer raw export `/home/phuochoan/Projects/Bookmark/bookmarks_12_28_26.html`
(2,285 anchors) appeared on 2026-12-28 and was not modified or synced in this
session. The 2026-12-22 sync matched 2,111 old IDs, added 10 new links, and saw 4
prior items (IDs 531, 600, 1164, 1637) leave the export. The pipeline in
`/home/phuochoan/Projects/Bookmark/` owns sync, classification, build and its own
link recheck; audits here are read-only and never modify it. KB registry/report read
the curated pipeline output `/home/phuochoan/Projects/Bookmark/bookmarks_organized.html`
(read-only; pipeline repo commit `65beaf0`). Current curated output (2026-12-28):
**2,119 anchors = 2,105 real bookmarks (2,104 categorized + 1 `_Review/Archive`) +
14 `_Review/Suggested` candidates**; 237 folders; personal 304; `_Review/Archive`
holds 1 off-stack technical link (C++ concurrency) and `_Review/Dead links (Archive)`
is empty. The 2026-12-28 triage approved 33 of the 47 `_Review/Suggested` links and
pinned them by exact URL to existing topic leaves; the 14 links with no matching
leaf stay in `_Review/Suggested` (Airflow, ClickHouse, CNCF Curriculum, dbt, DuckDB,
Made With ML, Azure Architecture Center, Cloudflare Developers, Google Cloud,
Istio, Terraform, Elasticsearch, Neo4j, SQLite). The 10 new `_Review` links from
2026-12-22 were pinned earlier: seven spec-driven development videos to
`AI & LLM / Coding Agents & Harnesses`, 1Password to personal account security,
Best Buy to personal shopping, and Claude for Open Source to
`AI & LLM / Conversational Assistants`. Dead personal 404 bookmark ID 312, four
broken links (IDs 531, 600, 1164, 1637), and browser-confirmed stale links ID 1184
(Cloudflare 524 timeout) and ID 83 (IELTS PDF redirect) were removed via the
Bookmark pipeline `deletions.csv`; the raw export still contains IDs 1184 and 83
until the owner re-imports `bookmarks_organized.html`. The link-health cache covers
all 2,119 registry URLs: **1,990 ok, 129 non-OK** (96 blocked, 30 error, 3
client_error, 0 server_error, 0 dead). Diagnosed causes for all 129 non-OK links:
71 bot challenges, 23 WAF blocks, 1 authentication required, 1 rate limited, 19
local DNS blocks, 9 connection errors, 2 TLS/certificate errors, 3 HTTP 400
rejections; `link-issues.md`/`.json` hold all 129 entries. The link-health cache
was refreshed on 2026-12-22 for the new export. The older copy
`bookmarks_organized_v4.html` is stale; use the `Projects/Bookmark` export and the
owner's pipeline output.

## Ground rules

- `verdict_basis: blueprint-2026-12-16` means the verdict is seeded from
  `/home/phuochoan/BOOKS/BOOKS_MASTER_AUDIT_AND_BLUEPRINT.md` and is **not yet
  independently re-verified** (`verify_status: pending`). Ratings/edition claims must
  be checked before using them as purchasing advice.
- To apply the archive proposal: review the proposal, edit
  `audits/books/archive-manifest.json` (drop items you want to keep), set
  `"approved": true`, then run:

```bash
python3 scripts/apply_archive.py            # dry run (always first)
python3 scripts/apply_archive.py --apply    # moves into BOOKS/_Archive, never deletes
```

- Bookmark link health is cached in `sources/bookmarks/link-status.jsonl`
  (gitignored). Re-run `python3 scripts/check_links.py` to fill/refresh it, then
  `python3 scripts/diagnose_links.py --update-status` for specific non-OK causes
  (bot/WAF challenge, local DNS loopback, TLS, timeout, dead) and
  `python3 scripts/audit_bookmarks.py` to refresh the reports.
