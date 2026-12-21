---
title: Book Text Extraction Status
date: 2026-12-17
updated: 2026-12-21
---

# Book Text Extraction

Local-only extracted text lives in `sources/books/<id>/extracted/text.txt` (gitignored).

- Active in-scope books extracted: **104** of 104 (83 core-backend + 21 foundational-se).
- Added 2026-12-21: `Structure and Interpretation of Computer Programs` (`bc99872a72dc`,
  SICP 2e, 1996) and `Computer Architecture: A Quantitative Approach` (`650c0703aefa`,
  Hennessy/Patterson 7e, 2027), both extracted with `pdftotext -layout` and indexed by
  `scripts/build_book_index.py` (local-only `sources/booktexts/`).
- 117 local extract directories exist under `sources/books/` (104 active in-scope +
  13 off-stack archived books whose local extracts were kept; archived books are not
  part of the active index).
- Added 2026-12-18: `Compilers` (`7c9200d65495`) extracted with `pdftotext -layout`,
  2,219 pages -> 2,081,291 bytes; original PDF symlinked at
  `sources/books/7c9200d65495/original.pdf`.
- Scanned book `df094931c3c3` (Tài liệu giáo khoa chuyên tin — Quyển 3) was OCR'd locally
  with `pdftoppm` 150 dpi + Tesseract 5 (`vie+eng`, `tessdata_fast` Vietnamese model),
  172 pages -> **301,367 characters** of Vietnamese text. The text has normal OCR noise
  (accents, punctuation); use it for search/locators, then verify quotes against the PDF.
- Original PDFs under `/home/phuochoan/BOOKS` were never modified.
