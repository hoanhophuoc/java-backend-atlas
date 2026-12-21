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

## 2026-12-20 — Owner off-stack move and two new books

- External change observed on disk: **45 books** were moved by the owner into
  `/home/phuochoan/BOOKS/_Archive/off-stack/` (relative paths preserved under
  `off-stack/`); **0 deleted**. The 42 historic archive candidates remain in
  `_Archive/<original path>`. Total under `_Archive`: **87** PDF/EPUB.
- **2 books added** to the active library: `Structure and Interpretation of Computer
  Programs` (Abelson, Sussman, Sussman; 2nd ed., 1996) under
  `2_CS-Fundamentals/Intro-to-CS/` and `Computer Architecture: A Quantitative
  Approach` (Hennessy, Patterson; 7th ed., 2027) under
  `2_CS-Fundamentals/Computer-Systems/`. Both classify as `foundational-se` and
  default to `KEEP`.
- Reconciliation: active library is **177** PDF/EPUB (83 core-backend, 21
  foundational-se, 42 adjacent, 31 personal); `sources/registry/books.json` /
  `books.csv` now hold the 177 active records, and
  `sources/registry/books-archived.json` holds the 87 archived records (45
  `off-stack` + 42 historic). No files in `/home/phuochoan/BOOKS` were touched by
  repository scripts.
