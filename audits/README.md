# Audits

Read-only audit outputs for this repository. **No original book or bookmark file is
modified or moved by the audit scripts.**

| Report | Generator | What it answers |
|---|---|---|
| `books/BOOKS_AUDIT.md` | `scripts/audit_books.py` | Inventory and keep/archive verdicts for all 262 PDF/EPUB books |
| `books/archive-proposal.md` | `scripts/audit_books.py` | Proposed archive groups with reasons; nothing moved |
| `books/archive-manifest.json` | manual from audit | Approved-by-owner manifest consumed by `scripts/apply_archive.py` |
| `bookmarks/BOOKMARKS_AUDIT.md` | `scripts/audit_bookmarks.py` | Topic/domain/folder breakdown of 2,095 parsed anchors (2,048 real + 47 suggested) + link health |
| `bookmarks/link-issues.md` | `scripts/diagnose_links.py` | Per-link specific issue for non-OK bookmark links (bot/WAF challenge, DNS, TLS, 404…) |
| `bookmarks/link-issues.json` | `scripts/diagnose_links.py` | Machine-readable diagnosis records behind `link-issues.md` |
| `bookmarks/archive-proposal.md` | `scripts/audit_bookmarks.py` | Personal split, `_Review` queue, dead-link proposals |
| `books/archive-applied.md` | manual | Record of the approved 42-book move to `/home/phuochoan/BOOKS/_Archive` |
| `books/BOOK_VERIFICATION.md` | independent web verification (2026-12-17) | Re-verified 69 non-default book verdicts against live publisher/author sources; gap candidate facts |
| `books/BOOK_COVERAGE.md` | manual/generated | Active in-scope books mapped to Bible volumes |
| `gaps/GAP_ANALYSIS.md` | manual (evidence-linked) | Library gaps, gap-filling recommendations, verification queue |

## Bookmark source

Canonical source is `/home/phuochoan/Downloads/Bookmark/bookmarks_organized.html`
(the owner's bookmark repo, committed and pushed 2026-12-17). That repo owns sync,
classification and its own link recheck; audits here are read-only and never modify
it. Current export: 2,095 anchors = 2,048 real bookmarks + 47 `_Review/Suggested`;
`_Review/Dead links (Archive)` is empty. Earlier confirmed-dead links were deleted
through `deletions.csv` in the owner's repo; the 2026-12-17 crawl still reports
1,932 ok and 163 non-OK links (113 blocked, 32 error, 9 dead, 5 client_error,
4 server_error), with the 9 dead links pending owner action. The old KB copy
`bookmarks_organized_v4.html` is stale; use the Downloads/Bookmark output.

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
