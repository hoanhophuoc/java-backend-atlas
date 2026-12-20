# Archive Applied — 2026-12-17

Owner reviewed `audits/books/archive-proposal.md` and approved the manifest
(`audits/books/archive-manifest.json`, `approved: true`, `approved_at: 2026-12-17`).

## Result

- Command: `python3 scripts/apply_archive.py --apply`
- Moved: **42 files** (PDF/EPUB) from `/home/phuochoan/BOOKS/<rel_path>` to
  `/home/phuochoan/BOOKS/_Archive/<rel_path>` (relative paths preserved).
- Deleted: 0. Originals are recoverable by moving them back; no overwrite occurred.
- Active library after move: **219** PDF/EPUB (was 261; 220 after the Compilers PDF was added and moved to `2_CS-Fundamentals/Compilers/` on 2026-12-18).
- Archived library: **42** PDF/EPUB under `/home/phuochoan/BOOKS/_Archive/`.

## Ledger note

- `sources/registry/books.json` / `books.csv` and `audits/books/BOOKS_AUDIT.md`
  started as the pre-move full-library ledger (261 records); they now have 262
  records after the Compilers PDF was added, renamed, and moved to
  `2_CS-Fundamentals/Compilers/` on 2026-12-18.
- `scripts/audit_books.py` now skips the `_Archive/` directory, so re-running it
  audits the active 220 books.
- Re-running `scripts/apply_archive.py` now reports 42 `skip` (destination exists).
