"""Validate the knowledge base: frontmatter schema, citations, versions, freshness.

Usage:
    python3 scripts/verify_kb.py
    python3 scripts/verify_kb.py --affected java
    python3 scripts/verify_kb.py --max-age-days 180
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from datetime import date
from pathlib import Path

import yaml

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_BOOK = REPO_ROOT / "book"
DEFAULT_VERSIONS = REPO_ROOT / "sources/registry/versions.yaml"
DEFAULT_SOURCES = REPO_ROOT / "sources/registry/official-sources.yaml"

ID_RE = re.compile(r"^[a-z0-9]+(?:[.-][a-z0-9]+)*$")
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
ALLOWED_LEVELS = {"junior", "middle", "senior", "staff"}
ALLOWED_STATUSES = {"outline", "research", "draft", "verified", "stale"}
NAV_FILENAMES = {"README.md", "index.md"}
REQUIRED_FIELDS = (
    "id",
    "title",
    "part",
    "chapter",
    "level",
    "status",
    "verified_at",
    "versions",
    "sources",
    "prerequisites",
    "related",
    "tags",
)


def parse_frontmatter(text: str) -> tuple[dict | None, str]:
    """Return (frontmatter dict, body). Returns (None, text) if no frontmatter."""
    if not text.startswith("---\n"):
        return None, text
    end = text.find("\n---\n", 4)
    if end == -1:
        return None, text
    raw = text[4:end]
    body = text[end + 5 :]
    data = yaml.safe_load(raw)
    if not isinstance(data, dict):
        return None, text
    return data, body


def _is_iso_date(value: object) -> bool:
    if not isinstance(value, str) or not DATE_RE.match(value):
        return False
    try:
        date.fromisoformat(value)
        return True
    except ValueError:
        return False


def load_version_keys(path: Path) -> tuple[set[str], dict[str, dict]]:
    if not path.exists():
        return set(), {}
    data = yaml.safe_load(path.read_text(encoding="utf-8")) or {}
    rows = data.get("versions", [])
    by_key = {r["key"]: r for r in rows if isinstance(r, dict) and r.get("key")}
    return set(by_key), by_key


def load_official_source_ids(path: Path) -> set[str]:
    if not path.exists():
        return set()
    data = yaml.safe_load(path.read_text(encoding="utf-8")) or {}
    return {
        r["id"] for r in data.get("sources", []) if isinstance(r, dict) and r.get("id")
    }


def _validate_source_entry(entry: object, source_ids: set[str]) -> str | None:
    if isinstance(entry, str):
        if not entry.strip():
            return "empty source id"
        if source_ids and entry not in source_ids:
            return f"unknown source id {entry!r}"
        return None
    if isinstance(entry, dict):
        for key in ("id", "type", "locator"):
            if not entry.get(key):
                return f"source object missing {key}"
        return None
    return "source must be an id string or object"


def validate_page(
    path: Path,
    book_dir: Path,
    version_keys: set[str],
    source_ids: set[str],
    today: date,
    max_age_days: int,
) -> list[str]:
    errors: list[str] = []
    rel = path.relative_to(book_dir)
    text = path.read_text(encoding="utf-8")
    try:
        fm, _body = parse_frontmatter(text)
    except yaml.YAMLError as exc:
        return [f"{rel}: invalid YAML frontmatter: {exc}"]
    if fm is None:
        return [f"{rel}: missing or malformed frontmatter"]
    for field in REQUIRED_FIELDS:
        if field not in fm:
            errors.append(f"{rel}: missing field {field}")
    if errors:
        return errors

    cid = fm["id"]
    if not isinstance(cid, str) or not ID_RE.match(cid):
        errors.append(f"{rel}: invalid id {cid!r}")
    if not isinstance(fm["title"], str) or not fm["title"].strip():
        errors.append(f"{rel}: title must be non-empty")
    if fm["part"] != path.parent.name:
        errors.append(f"{rel}: part {fm['part']!r} != directory {path.parent.name!r}")
    if (
        not isinstance(fm["chapter"], int)
        or isinstance(fm["chapter"], bool)
        or fm["chapter"] < 1
    ):
        errors.append(f"{rel}: chapter must be a positive integer")
    if fm["level"] not in ALLOWED_LEVELS:
        errors.append(f"{rel}: invalid level {fm['level']!r}")
    status = fm["status"]
    if status not in ALLOWED_STATUSES:
        errors.append(f"{rel}: invalid status {status!r}")

    verified_at = fm["verified_at"]
    if status in ("verified", "stale"):
        if not _is_iso_date(verified_at):
            errors.append(f"{rel}: status {status} requires ISO verified_at")
        else:
            vdate = date.fromisoformat(verified_at)
            if vdate > today:
                errors.append(f"{rel}: verified_at {verified_at} is in the future")
            elif status == "verified" and (today - vdate).days > max_age_days:
                errors.append(
                    f"{rel}: verified_at {verified_at} is older than {max_age_days} days"
                )
    elif verified_at is not None:
        errors.append(f"{rel}: verified_at must be null when status is {status}")

    versions = fm["versions"]
    if not isinstance(versions, dict):
        errors.append(f"{rel}: versions must be a mapping")
    else:
        for key, value in versions.items():
            if version_keys and key not in version_keys:
                errors.append(f"{rel}: unknown version key {key!r}")
            if not isinstance(value, str) or not value.strip():
                errors.append(f"{rel}: version {key!r} must be a non-empty string")

    sources = fm["sources"]
    if not isinstance(sources, list):
        errors.append(f"{rel}: sources must be a list")
    else:
        if status != "outline" and not sources:
            errors.append(f"{rel}: status {status} requires at least one source")
        for entry in sources:
            problem = _validate_source_entry(entry, source_ids)
            if problem:
                errors.append(f"{rel}: {problem}")

    for field in ("prerequisites", "related"):
        value = fm[field]
        if not isinstance(value, list):
            errors.append(f"{rel}: {field} must be a list")

    tags = fm["tags"]
    if not isinstance(tags, list) or any(
        not isinstance(t, str) or t != t.lower() for t in tags
    ):
        errors.append(f"{rel}: tags must be lowercase strings")

    return errors


def validate_kb(
    book_dir: Path = DEFAULT_BOOK,
    versions_path: Path = DEFAULT_VERSIONS,
    sources_path: Path = DEFAULT_SOURCES,
    today: date | None = None,
    max_age_days: int = 180,
) -> dict:
    today = today or date.today()
    version_keys, _by_key = load_version_keys(versions_path)
    source_ids = load_official_source_ids(sources_path)
    errors: list[str] = []
    pages: list[dict] = []
    seen_ids: dict[str, str] = {}
    seen_chapters: dict[tuple[str, int], str] = {}

    chapter_files = sorted(
        p for p in book_dir.glob("*/*.md") if p.name not in NAV_FILENAMES
    )
    for path in chapter_files:
        rel = str(path.relative_to(book_dir))
        page_errors = validate_page(
            path, book_dir, version_keys, source_ids, today, max_age_days
        )
        errors.extend(page_errors)
        try:
            fm, _ = parse_frontmatter(path.read_text(encoding="utf-8"))
        except yaml.YAMLError:
            fm = None
        if not fm:
            continue
        pages.append({"path": rel, "frontmatter": fm})
        cid = fm.get("id")
        if isinstance(cid, str):
            if cid in seen_ids:
                errors.append(f"{rel}: duplicate id {cid!r} (also {seen_ids[cid]})")
            else:
                seen_ids[cid] = rel
        part, chapter = fm.get("part"), fm.get("chapter")
        if isinstance(part, str) and isinstance(chapter, int):
            key = (part, chapter)
            if key in seen_chapters:
                errors.append(
                    f"{rel}: duplicate chapter {chapter} in {part} (also {seen_chapters[key]})"
                )
            else:
                seen_chapters[key] = rel

    all_ids = set(seen_ids)
    for page in pages:
        rel = page["path"]
        fm = page["frontmatter"]
        for field in ("prerequisites", "related"):
            value = fm.get(field)
            if isinstance(value, list):
                for ref in value:
                    if not isinstance(ref, str) or ref not in all_ids:
                        errors.append(
                            f"{rel}: {field} references unknown chapter {ref!r}"
                        )

    errors.extend(_navigation_count_errors(book_dir, pages))

    return {"errors": errors, "pages": pages, "chapter_count": len(chapter_files)}


def _navigation_count_errors(book_dir: Path, pages: list[dict]) -> list[str]:
    """Check that live counts in navigation pages match the actual KB/registry."""
    errors: list[str] = []
    statuses: dict[str, int] = {}
    for page in pages:
        status = page["frontmatter"].get("status", "unknown")
        statuses[status] = statuses.get(status, 0) + 1

    index = book_dir / "index.md"
    if index.exists():
        match = re.search(
            r"(\d+) chapters are `verified` and (\d+) remain `outline`",
            index.read_text(encoding="utf-8"),
        )
        if match:
            actual = (statuses.get("verified", 0), statuses.get("outline", 0))
            stated = (int(match.group(1)), int(match.group(2)))
            if stated != actual:
                errors.append(
                    f"index.md: states {stated[0]} verified / {stated[1]} outline, "
                    f"actual is {actual[0]} verified / {actual[1]} outline"
                )

    readme = book_dir.parent / "README.md"
    books = book_dir.parent / "sources/registry/books.json"
    if readme.exists() and books.exists():
        match = re.search(
            r"all (\d+) active in-scope books", readme.read_text(encoding="utf-8")
        )
        if match:
            data = json.loads(books.read_text(encoding="utf-8"))
            actual = sum(
                1
                for book in data.get("books", [])
                if book.get("scope") in ("core-backend", "foundational-se")
            )
            if int(match.group(1)) != actual:
                errors.append(
                    f"README.md: states {match.group(1)} active in-scope books, "
                    f"actual is {actual}"
                )
    return errors


def affected_chapters(
    versions_path: Path, book_dir: Path, key: str
) -> tuple[list[str], list[str]]:
    _keys, by_key = load_version_keys(versions_path)
    row = by_key.get(key)
    row_affects = [str(x) for x in (row or {}).get("affects", [])]
    matched: list[str] = []
    for path in sorted(book_dir.glob("*/*.md")):
        if path.name in NAV_FILENAMES:
            continue
        try:
            fm, _ = parse_frontmatter(path.read_text(encoding="utf-8"))
        except yaml.YAMLError:
            continue
        if not fm:
            continue
        versions = fm.get("versions") or {}
        in_versions = isinstance(versions, dict) and key in versions
        in_part = fm.get("part") in row_affects
        in_id = fm.get("id") in row_affects
        if in_versions or in_part or in_id:
            matched.append(str(path.relative_to(book_dir)))
    return matched, row_affects


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--book-dir", type=Path, default=DEFAULT_BOOK)
    parser.add_argument("--versions", type=Path, default=DEFAULT_VERSIONS)
    parser.add_argument("--sources", type=Path, default=DEFAULT_SOURCES)
    parser.add_argument("--max-age-days", type=int, default=180)
    parser.add_argument(
        "--today", default=None, help="Override today's date (YYYY-MM-DD)"
    )
    parser.add_argument(
        "--affected", default=None, help="List chapters affected by a version key"
    )
    args = parser.parse_args(argv)

    if args.affected:
        matched, affects = affected_chapters(
            args.versions, args.book_dir, args.affected
        )
        print(f"Version key: {args.affected}")
        print(f"affects in versions.yaml: {', '.join(affects) or '(none)'}")
        print(f"Chapters: {len(matched)}")
        for rel in matched:
            print(f"  {rel}")
        return 0

    today = date.fromisoformat(args.today) if args.today else date.today()
    if not args.book_dir.exists():
        print(f"ERROR: book directory not found: {args.book_dir}", file=sys.stderr)
        return 2
    result = validate_kb(
        args.book_dir,
        args.versions,
        args.sources,
        today=today,
        max_age_days=args.max_age_days,
    )
    pages = result["pages"]
    statuses: dict[str, int] = {}
    for page in pages:
        status = page["frontmatter"].get("status", "unknown")
        statuses[status] = statuses.get(status, 0) + 1
    print(
        f"KB pages: {result['chapter_count']} chapters | statuses: {statuses} | "
        f"errors: {len(result['errors'])}"
    )
    for err in result["errors"]:
        print(f"ERROR {err}", file=sys.stderr)
    return 0 if not result["errors"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
