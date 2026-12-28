"""Shared helpers for java-backend-atlas scripts (stdlib only)."""

from __future__ import annotations

import hashlib
import json
import re
import subprocess
from pathlib import Path

BOOK_EXTS = {".pdf", ".epub"}

EDITION_RE = re.compile(
    r"\b(?P<num>\d+)(?:st|nd|rd|th)\s+(?:(?:Anniversary|Global)\s+)?(?:Edition|Ed\.?)\b",
    re.IGNORECASE,
)
YEAR_RE = re.compile(r"\((?P<year>(?:19|20)\d{2})\)\s*$")

_BAD_AUTHOR_WORDS = re.compile(
    r"\b(?:Edition|Anniversary|Volume|Vol\.?|Part|Book|Guide|Handbook|Introduction|"
    r"Concepts|Algorithms|Programming|Approach|Systems|Principles|Patterns|"
    r"Applications|Reference|Cookbook|Complete|Essentials|Fundamentals|"
    r"Practical|Modern|Learning|Design|Architecture|Engineering|Development)\b",
    re.IGNORECASE,
)


def run(cmd: list[str], timeout: int = 30) -> tuple[int, str, str]:
    """Run a command, returning (returncode, stdout, stderr); never raises."""
    try:
        proc = subprocess.run(
            cmd, capture_output=True, text=True, timeout=timeout, check=False
        )
        return proc.returncode, proc.stdout, proc.stderr
    except (FileNotFoundError, subprocess.TimeoutExpired) as exc:
        return 127, "", str(exc)


def _ordinal_suffix(num: str) -> str:
    n = int(num)
    if 10 <= n % 100 <= 20:
        return "th"
    return {1: "st", 2: "nd", 3: "rd"}.get(n % 10, "th")


def _looks_like_authors(text: str) -> bool:
    """Heuristic: comma-separated capitalized person names, not a subtitle."""
    t = text.strip()
    if not t or len(t) > 160 or _BAD_AUTHOR_WORDS.search(t):
        return False
    names = [n.strip() for n in t.split(",") if n.strip()]
    if not names:
        return False
    good = 0
    for name in names:
        words = [w for w in name.replace(".", " ").split() if w[:1].isalpha()]
        if not words or len(words) > 5:
            continue
        if all(w[:1].isupper() for w in words):
            good += 1
    return good >= max(1, (len(names) + 1) // 2)


def parse_book_filename(filename: str) -> dict:
    """Parse `<Title> - [<Subtitle> - ]<Authors> - <Nth Edition> (<Year>).<ext>`.

    Returns dict with title, authors (list), edition (e.g. "3rd"|None), year (int|None),
    format (pdf|epub). Tolerant of missing fields; never raises.
    """
    path = Path(filename)
    fmt = path.suffix.lower().lstrip(".")
    stem = path.stem.strip()

    year = None
    ym = YEAR_RE.search(stem)
    if ym:
        year = int(ym.group("year"))
        stem = stem[: ym.start()].strip()

    edition = None
    em = EDITION_RE.search(stem)
    if em:
        edition = f"{em.group('num')}{_ordinal_suffix(em.group('num'))}"
        stem = (stem[: em.start()] + stem[em.end() :]).strip(" -,;")

    parts = [p.strip() for p in stem.split(" - ") if p.strip()]
    title = stem
    subtitle = None
    authors: list[str] = []
    if len(parts) >= 2:
        last = parts[-1]
        if _looks_like_authors(last):
            authors = [a.strip() for a in last.split(",") if a.strip()]
            title = parts[0]
            if len(parts) > 2:
                subtitle = " - ".join(parts[1:-1])
        else:
            title = parts[0]
            subtitle = " - ".join(parts[1:])
    return {
        "title": title,
        "subtitle": subtitle,
        "authors": authors,
        "edition": edition,
        "year": year,
        "format": fmt,
    }


def normalize_title(title: str) -> str:
    t = title.lower()
    t = re.sub(r"[^\w\s]", " ", t, flags=re.UNICODE)
    return re.sub(r"\s+", " ", t).strip()


def stable_id(*parts: str) -> str:
    return hashlib.sha1("|".join(parts).encode("utf-8")).hexdigest()[:12]


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )


def write_text(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")
