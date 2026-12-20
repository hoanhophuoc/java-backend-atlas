"""Build local-only qmd markdown files from extracted book text with page/chapter locators.

Output goes to `sources/booktexts/<book-id>.md` and is gitignored (copyrighted full text).
Each PDF page gets a `## Page N` marker. Detected chapter headings get a
`## Chapter: ...` marker. EPUB files (no fixed pages) get `## Section N` and chapter
markers instead.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_OUT = REPO_ROOT / "sources/booktexts"
DEFAULT_BOOKS = REPO_ROOT / "sources/registry/books.json"

CHAPTER_RE = re.compile(
    r"^(?P<label>(?:Chapter|CHAPTER|Chương|CHƯƠNG|Part|PART)\s+"
    r"(?:\d{1,3}|[IVXLC]{1,6}|[A-Z][A-Za-z]+))\b(?P<rest>.*)$"
)


def clean_text(text: str) -> str:
    text = text.replace("\x00", "")
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    lines = [line.rstrip() for line in text.split("\n")]
    return "\n".join(lines)


def chapter_label(line: str) -> str | None:
    stripped = line.strip()
    if not stripped or len(stripped) > 120:
        return None
    if stripped.count(".") >= 3 or "...." in stripped:
        return None
    if re.search(r"\s\d{1,4}$", stripped) and stripped[-1:].isdigit():
        # Avoid table-of-contents lines ending with a page number.
        if re.search(r"\.{2,}", stripped) or re.search(r"\s\d{1,4}$", stripped):
            return None
    match = CHAPTER_RE.match(stripped)
    if not match:
        return None
    rest = match.group("rest").strip()
    if rest and not re.match(r"^[:.\-–—]?\s*\S", rest):
        return None
    return stripped


def build_pdf_markdown(meta: dict, text: str) -> str:
    raw_pages = clean_text(text).split("\f")
    if raw_pages and not raw_pages[0].strip():
        raw_pages = raw_pages[1:]
    while raw_pages and not raw_pages[-1].strip():
        raw_pages = raw_pages[:-1]
    seen_chapters: set[str] = set()
    out: list[str] = []
    for page_no, page in enumerate(raw_pages, 1):
        out.append(f"\n## Page {page_no}\n")
        for line in page.split("\n"):
            label = chapter_label(line)
            if label:
                key = re.sub(r"\s+", " ", label).lower()
                if key not in seen_chapters:
                    seen_chapters.add(key)
                    out.append(f"\n## Chapter: {label}\n")
            out.append(line)
    return "\n".join(out)


def build_epub_markdown(meta: dict, text: str) -> str:
    seen_chapters: set[str] = set()
    out: list[str] = []
    section = 1
    line_count = 0
    for line in clean_text(text).split("\n"):
        label = chapter_label(line)
        if label:
            key = re.sub(r"\s+", " ", label).lower()
            if key not in seen_chapters:
                seen_chapters.add(key)
                out.append(f"\n## Chapter: {label}\n")
        if line_count == 0:
            out.append(f"\n## Section {section}\n")
        out.append(line)
        line_count += 1
        if line_count >= 200:
            section += 1
            line_count = 0
    return "\n".join(out)


def render(meta: dict, body: str) -> str:
    authors = ", ".join(meta.get("authors") or []) or "unknown"
    edition = meta.get("edition") or "unknown edition"
    year = meta.get("year") or "unknown year"
    header = [
        f"# {meta['title']}",
        "",
        f"- Book ID: `{meta['id']}`",
        f"- Authors: {authors}",
        f"- Edition / year: {edition} / {year}",
        f"- Scope: {meta.get('scope')}",
        f"- Format: {meta.get('format')}",
        f"- Source file: `{meta.get('filename')}`",
        "- Locators: `## Page N` = PDF page number; `## Chapter: ...` = detected chapter "
        "heading; `## Section N` = ~200-line block for EPUB; qmd `get` shows line numbers.",
        "",
    ]
    return "\n".join(header) + "\n" + body.strip() + "\n"


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--books", type=Path, default=DEFAULT_BOOKS)
    parser.add_argument("--out", type=Path, default=DEFAULT_OUT)
    args = parser.parse_args(argv)

    data = json.loads(args.books.read_text(encoding="utf-8"))
    args.out.mkdir(parents=True, exist_ok=True)
    built = skipped = 0
    total_chars = 0
    total_pages = 0
    total_chapters = 0
    for meta in data["books"]:
        if meta.get("scope") not in ("core-backend", "foundational-se"):
            continue
        src = REPO_ROOT / "sources/books" / meta["id"] / "extracted/text.txt"
        if not src.exists():
            skipped += 1
            continue
        text = src.read_text(encoding="utf-8", errors="replace")
        if meta.get("format") == "epub":
            body = build_epub_markdown(meta, text)
        else:
            body = build_pdf_markdown(meta, text)
        doc = render(meta, body)
        dest = args.out / f"{meta['id']}.md"
        dest.write_text(doc, encoding="utf-8")
        built += 1
        total_chars += len(doc)
        total_pages += doc.count("\n## Page ")
        total_chapters += doc.count("\n## Chapter: ")
    print(
        f"Built {built} book docs ({skipped} skipped archived/missing), "
        f"{total_pages} pages, {total_chapters} chapter markers, {total_chars:,} chars -> {args.out}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
