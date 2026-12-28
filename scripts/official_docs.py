"""Fetch official documentation pages into a local cache and query them cheaply.

Usage:
    python3 scripts/official_docs.py fetch <source-id|url> [--refresh]
    python3 scripts/official_docs.py sections <source-id|url>
    python3 scripts/official_docs.py search <source-id|url> <pattern> [--context 2] [--max 20]
    python3 scripts/official_docs.py read <source-id|url> <start>-<end>

<source-id> is an id from sources/registry/official-sources.yaml; a full URL also works.
Raw HTML and converted text stay in sources/official-cache/<slug>/ (gitignored).
The CLI prints short, bounded output so a full page never floods the agent context.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import shutil
import subprocess
import sys
from datetime import datetime, timezone
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlparse
from urllib.request import Request, urlopen

import yaml

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_CACHE = REPO_ROOT / "sources/official-cache"
DEFAULT_REGISTRY = REPO_ROOT / "sources/registry/official-sources.yaml"
USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64) java-backend-atlas-docs/1.0"
DEFAULT_MAX_CHARS = 16000

SKIP_TAGS = {"script", "style", "noscript", "svg", "template", "nav", "footer", "header", "title"}
BLOCK_TAGS = {
    "p", "div", "section", "article", "main", "aside", "ul", "ol", "li", "table",
    "tr", "thead", "tbody", "blockquote", "figure", "figcaption", "dl", "dt", "dd",
    "br", "hr", "form", "title",
}
HEADING_TAGS = {"h1": 1, "h2": 2, "h3": 3, "h4": 4, "h5": 5, "h6": 6}


class _TextExtractor(HTMLParser):
    """Small HTML-to-text converter that keeps heading levels and block breaks."""

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.parts: list[str] = []
        self.skip_depth = 0
        self.in_pre = False
        self.heading_level = 0
        self.title = ""

    def handle_starttag(self, tag: str, attrs) -> None:
        if tag in SKIP_TAGS:
            self.skip_depth += 1
            return
        if self.skip_depth:
            return
        if tag == "pre":
            self.in_pre = True
            self.parts.append("\n")
        elif tag in HEADING_TAGS:
            self.heading_level = HEADING_TAGS[tag]
            self.parts.append("\n" + "#" * self.heading_level + " ")
        elif tag in BLOCK_TAGS:
            self.parts.append("\n")

    def handle_endtag(self, tag: str) -> None:
        if tag in SKIP_TAGS:
            if self.skip_depth:
                self.skip_depth -= 1
            return
        if self.skip_depth:
            return
        if tag == "pre":
            self.in_pre = False
            self.parts.append("\n")
        elif tag in HEADING_TAGS:
            self.heading_level = 0
            self.parts.append("\n")
        elif tag in BLOCK_TAGS:
            self.parts.append("\n")

    def handle_data(self, data: str) -> None:
        if self.skip_depth:
            return
        if self.in_pre:
            self.parts.append(data)
            return
        text = re.sub(r"\s+", " ", data)
        if text:
            self.parts.append(text)

    def text(self) -> str:
        raw = "".join(self.parts)
        lines = []
        for line in raw.splitlines():
            line = line.rstrip()
            if line.startswith("#"):
                line = re.sub(r"[ \t]+", " ", line).strip()
            if not line and (not lines or not lines[-1]):
                continue
            lines.append(line)
        return "\n".join(lines).strip() + "\n"


def html_to_text(html: str) -> str:
    """Convert an HTML page into Markdown-ish text with heading lines and line breaks."""
    parser = _TextExtractor()
    parser.feed(html)
    parser.close()
    return parser.text()


def decode_html(raw: bytes) -> str:
    head = raw[:4096].decode("ascii", errors="ignore")
    match = re.search(r"charset=[\"']?([A-Za-z0-9._-]+)", head, re.IGNORECASE)
    encoding = match.group(1) if match else "utf-8"
    return raw.decode(encoding, errors="replace")


def fetch_html(url: str, timeout: int = 30) -> bytes:
    """Fetch a URL with urllib; fall back to curl for sites that block Python clients."""
    parsed = urlparse(url)
    if parsed.scheme == "file":
        return Path(parsed.path).read_bytes()
    req = Request(url, headers={"User-Agent": USER_AGENT, "Accept": "text/html,*/*"})
    try:
        with urlopen(req, timeout=timeout) as resp:
            return resp.read()
    except Exception as exc:  # noqa: BLE001 - try curl before giving up
        if shutil.which("curl"):
            proc = subprocess.run(
                ["curl", "-fsSL", "--max-time", str(timeout), "-A", USER_AGENT, url],
                capture_output=True,
                check=False,
            )
            if proc.returncode == 0 and proc.stdout:
                return proc.stdout
        raise RuntimeError(f"fetch failed for {url}: {exc}") from exc


def load_registry(registry_path: Path) -> dict[str, str]:
    """Return id -> url for official sources."""
    if not registry_path.exists():
        return {}
    data = yaml.safe_load(registry_path.read_text(encoding="utf-8")) or {}
    return {
        row["id"]: row["url"]
        for row in data.get("sources", [])
        if isinstance(row, dict) and row.get("id") and row.get("url")
    }


def resolve_source(ref: str, registry_path: Path) -> tuple[str | None, str]:
    """Resolve a source id or URL into (source_id, url)."""
    if ref.startswith(("https://", "http://", "file://")):
        return None, ref
    registry = load_registry(registry_path)
    if ref not in registry:
        raise ValueError(f"unknown source id: {ref} (not in {registry_path})")
    return ref, registry[ref]


def slug_for(source_id: str | None, url: str) -> str:
    if source_id:
        return re.sub(r"[^a-z0-9._-]+", "-", source_id.lower()).strip("-")
    return "page-" + hashlib.sha1(url.encode("utf-8")).hexdigest()[:10]


def cache_paths(ref: str, cache_dir: Path, registry_path: Path) -> dict:
    source_id, url = resolve_source(ref, registry_path)
    slug = slug_for(source_id, url)
    page_dir = cache_dir / slug
    return {
        "source_id": source_id,
        "url": url,
        "slug": slug,
        "dir": page_dir,
        "html": page_dir / "page.html",
        "txt": page_dir / "page.txt",
        "meta": page_dir / "meta.json",
    }


def ensure_cached(
    ref: str,
    cache_dir: Path = DEFAULT_CACHE,
    registry_path: Path = DEFAULT_REGISTRY,
    refresh: bool = False,
    fetcher=fetch_html,
) -> dict:
    """Return cached page metadata, fetching and converting the page when needed."""
    info = cache_paths(ref, cache_dir, registry_path)
    if info["meta"].exists() and info["txt"].exists() and not refresh:
        meta = json.loads(info["meta"].read_text(encoding="utf-8"))
        meta.update({"dir": info["dir"], "txt": info["txt"], "cached": True})
        return meta
    raw = fetcher(info["url"])
    text = html_to_text(decode_html(raw))
    info["dir"].mkdir(parents=True, exist_ok=True)
    info["html"].write_bytes(raw)
    info["txt"].write_text(text, encoding="utf-8")
    meta = {
        "source_id": info["source_id"],
        "url": info["url"],
        "slug": info["slug"],
        "fetched_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "html_bytes": len(raw),
        "text_chars": len(text),
        "text_sha1": hashlib.sha1(text.encode("utf-8")).hexdigest()[:12],
    }
    info["meta"].write_text(json.dumps(meta, indent=2) + "\n", encoding="utf-8")
    meta.update({"dir": info["dir"], "txt": info["txt"], "cached": False})
    return meta


def find_sections(text: str) -> list[tuple[int, int, str]]:
    """Return (line_number, level, title) for Markdown-ish heading lines."""
    found = []
    for number, line in enumerate(text.splitlines(), start=1):
        match = re.match(r"^(#{1,6})\s+(.+?)\s*$", line)
        if match:
            found.append((number, len(match.group(1)), match.group(2)))
    return found


def slice_lines(text: str, start: int, end: int) -> str:
    lines = text.splitlines()
    start = max(1, start)
    end = min(len(lines), end)
    if start > end:
        return ""
    width = len(str(end))
    return "\n".join(
        f"{number:>{width}}| {lines[number - 1]}" for number in range(start, end + 1)
    )


def search_lines(
    text: str, pattern: str, context: int = 0, max_hits: int = 20, use_regex: bool = False
) -> list[str]:
    """Return formatted matching lines with optional context, line numbers, and counts."""
    flags = 0 if use_regex else re.IGNORECASE
    regex = re.compile(pattern if use_regex else re.escape(pattern), flags)
    lines = text.splitlines()
    hits = [i for i, line in enumerate(lines, start=1) if regex.search(line)]
    out: list[str] = []
    shown: set[int] = set()
    for hit in hits[:max_hits]:
        first = max(1, hit - context)
        last = min(len(lines), hit + context)
        for number in range(first, last + 1):
            if number in shown:
                continue
            shown.add(number)
            line = lines[number - 1]
            if len(line) > 300:
                line = line[:297] + "..."
            marker = ">" if number == hit else " "
            out.append(f"{marker} {number:>5}| {line}")
    footer = f"{len(hits)} match(es); showing {min(len(hits), max_hits)}"
    if len(hits) > max_hits:
        footer += " (raise --max or narrow the pattern)"
    out.append(footer)
    return out


def clip(text: str, max_chars: int = DEFAULT_MAX_CHARS) -> str:
    if max_chars and len(text) > max_chars:
        return text[:max_chars] + f"\n... [clipped at {max_chars} chars; narrow the query]"
    return text


def _cmd_fetch(args: argparse.Namespace) -> int:
    meta = ensure_cached(args.ref, args.cache_dir, args.registry, args.refresh)
    sections = find_sections(meta["txt"].read_text(encoding="utf-8"))
    lines = meta["txt"].read_text(encoding="utf-8").splitlines()
    state = "cached" if meta["cached"] else "fetched"
    print(f"{state} {meta['slug']} <- {meta['url']}")
    print(
        f"text: {len(lines)} lines, {meta['text_chars']} chars, "
        f"fetched_at={meta['fetched_at']}"
    )
    print(f"cache: {meta['dir']}")
    if sections:
        print("sections:")
        for number, level, title in sections[: args.max_sections]:
            print(f"  L{number} H{level} {title[:100]}")
    return 0


def _cmd_sections(args: argparse.Namespace) -> int:
    meta = ensure_cached(args.ref, args.cache_dir, args.registry, args.refresh)
    sections = find_sections(meta["txt"].read_text(encoding="utf-8"))
    print(f"{meta['slug']}: {len(sections)} section heading(s) in {meta['url']}")
    for number, level, title in sections[: args.max_sections]:
        print(f"L{number} H{level} {title}")
    if len(sections) > args.max_sections:
        print(f"... {len(sections) - args.max_sections} more; raise --max-sections")
    return 0


def _cmd_search(args: argparse.Namespace) -> int:
    meta = ensure_cached(args.ref, args.cache_dir, args.registry, args.refresh)
    text = meta["txt"].read_text(encoding="utf-8")
    print(f"{meta['slug']}: search {args.pattern!r} in {meta['url']}")
    print(
        clip(
            "\n".join(
                search_lines(text, args.pattern, args.context, args.max, args.regex)
            ),
            args.max_chars,
        )
    )
    return 0


def _cmd_read(args: argparse.Namespace) -> int:
    meta = ensure_cached(args.ref, args.cache_dir, args.registry, args.refresh)
    match = re.match(r"^(\d+)(?:-(\d+))?$", args.range)
    if not match:
        print("range must be START-END or START", file=sys.stderr)
        return 2
    start = int(match.group(1))
    end = int(match.group(2) or start)
    text = meta["txt"].read_text(encoding="utf-8")
    body = slice_lines(text, start, end)
    if not body:
        print(f"no lines in range {start}-{end}", file=sys.stderr)
        return 1
    print(f"{meta['slug']}: lines {start}-{end} of {len(text.splitlines())}")
    print(clip(body, args.max_chars))
    return 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--cache-dir", type=Path, default=DEFAULT_CACHE)
    parser.add_argument("--registry", type=Path, default=DEFAULT_REGISTRY)
    parser.add_argument(
        "--max-chars", type=int, default=DEFAULT_MAX_CHARS, help="0 disables the cap"
    )
    sub = parser.add_subparsers(dest="command", required=True)

    fetch = sub.add_parser("fetch", help="fetch (or reuse) a cached page and list sections")
    fetch.add_argument("ref")
    fetch.add_argument("--refresh", action="store_true")
    fetch.add_argument("--max-sections", type=int, default=40)
    fetch.set_defaults(func=_cmd_fetch)

    sections = sub.add_parser("sections", help="list heading line numbers")
    sections.add_argument("ref")
    sections.add_argument("--refresh", action="store_true")
    sections.add_argument("--max-sections", type=int, default=80)
    sections.set_defaults(func=_cmd_sections)

    search = sub.add_parser("search", help="search cached text with line numbers")
    search.add_argument("ref")
    search.add_argument("pattern")
    search.add_argument("--context", type=int, default=0)
    search.add_argument("--max", type=int, default=20)
    search.add_argument("--regex", action="store_true")
    search.add_argument("--refresh", action="store_true")
    search.set_defaults(func=_cmd_search)

    read = sub.add_parser("read", help="print a line range from cached text")
    read.add_argument("ref")
    read.add_argument("range")
    read.add_argument("--refresh", action="store_true")
    read.set_defaults(func=_cmd_read)
    return parser


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    try:
        return args.func(args)
    except ValueError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 2
    except RuntimeError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
