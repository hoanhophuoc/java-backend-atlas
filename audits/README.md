# Audits

Read-only audit outputs for this repository. **No original book or bookmark file is
modified or moved by the audit scripts.**

| Report | Generator | What it answers |
|---|---|---|
| `books/BOOKS_AUDIT.md` | `scripts/audit_books.py` | Inventory and verdicts for the 177 active PDF/EPUB books (87 archived under `_Archive` reported separately) |
| `books/archive-proposal.md` | `scripts/audit_books.py` | Proposed archive groups with reasons; nothing moved |
| `books/archive-manifest.json` | manual from audit | Approved-by-owner manifest consumed by `scripts/apply_archive.py` |
| `bookmarks/BOOKMARKS_AUDIT.md` | `scripts/audit_bookmarks.py` | Topic/domain/folder breakdown of 2,116 parsed anchors (2,068 categorized + 1 archive + 47 suggested) + link health |
| `bookmarks/link-issues.md` | `scripts/diagnose_links.py` | Per-link specific issue for non-OK bookmark links (bot/WAF challenge, DNS, TLS, 404…) |
| `bookmarks/link-issues.json` | `scripts/diagnose_links.py` | Machine-readable diagnosis records behind `link-issues.md` |
| `bookmarks/archive-proposal.md` | `scripts/audit_bookmarks.py` | Personal split, `_Review` queue, dead-link proposals |
| `books/archive-applied.md` | manual | Record of the approved 42-book move (2026-12-17) and the observed 45-book off-stack move (2026-12-20) to `/home/phuochoan/BOOKS/_Archive` |
| `sources/registry/books-archived.json` | `scripts/audit_books.py` | Inventory of the 87 PDF/EPUB books under `_Archive` (45 off-stack + 42 historic), not counted as active |
| `books/BOOK_VERIFICATION.md` | independent web verification (2026-12-17) | Re-verified 69 non-default book verdicts against live publisher/author sources; gap candidate facts |
| `books/BOOK_COVERAGE.md` | manual/generated | Active in-scope books mapped to Bible volumes |
| `gaps/GAP_ANALYSIS.md` | manual (evidence-linked) | Library gaps, gap-filling recommendations, verification queue |

## Bookmark source

Canonical raw Chrome exports are read-only: the latest synced export is
`/home/phuochoan/Projects/Bookmark/bookmarks_12_21_26.html` (2026-12-21, 2,116 anchors
= 22 `_Review` links + 47 `_Review/Suggested`); older `bookmarks.html` (2026-12-20)
and dated copies are untouched. The pipeline in `/home/phuochoan/Projects/Bookmark/`
owns sync, classification, build and its own link recheck; audits here are read-only
and never modify it. KB registry/report read the curated pipeline output
`/home/phuochoan/Projects/Bookmark/bookmarks_organized.html` (read-only). Current
curated output (2026-12-21 export update): 2,116 anchors = 2,069 real bookmarks
(2,068 categorized + 1 `_Review/Archive`) + 47 `_Review/Suggested` candidates;
personal 303; `_Review/Archive` holds 1 off-stack technical link (C++ concurrency)
and `_Review/Dead links (Archive)` is empty. The raw export still has the unsorted
`_Review` links until the owner imports the curated output. The link-health cache
covered all 2,116 registry URLs after a 2026-12-21 refresh for the 22 new links
(all ok); the same day `scripts/diagnose_links.py --update-status` re-probed the 163
non-OK URLs and brought the cache to **1,981 ok, 135 non-OK** (96 blocked, 32 error,
3 client_error, 3 server_error, 1 dead 404); 28 links passed on recheck. The 23rd new
link (`My beginners roadmap`) left the export before the refresh.
The older copy `bookmarks_organized_v4.html` is stale; use the `Projects/Bookmark`
export and the owner's pipeline output.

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
