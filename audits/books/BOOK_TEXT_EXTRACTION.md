---
title: Book Text Extraction Status
date: 2026-12-17
updated: 2026-12-18
---

# Book Text Extraction

Local-only extracted text lives in `sources/books/<id>/extracted/text.txt` (gitignored).

- In-scope books extracted: **115** of 115 (core-backend + foundational-se), 144.9 MB before OCR.
- Added 2026-12-18: `Compilers` (`7c9200d65495`) extracted with `pdftotext -layout`,
  2,219 pages -> 2,081,291 bytes; original PDF symlinked at
  `sources/books/7c9200d65495/original.pdf`.
- Scanned book `df094931c3c3` (Tài liệu giáo khoa chuyên tin — Quyển 3) was OCR'd locally
  with `pdftoppm` 150 dpi + Tesseract 5 (`vie+eng`, `tessdata_fast` Vietnamese model),
  172 pages -> **301,367 characters** of Vietnamese text. The text has normal OCR noise
  (accents, punctuation); use it for search/locators, then verify quotes against the PDF.
- Original PDFs under `/home/phuochoan/BOOKS` were never modified.
