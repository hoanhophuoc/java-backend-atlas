"""Parse and audit the Netscape bookmark export."""

from __future__ import annotations

import argparse
import json
import sys
from collections import Counter
from datetime import datetime, timezone
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlparse

sys.path.insert(0, str(Path(__file__).resolve().parent))
from common import stable_id, write_json, write_text  # noqa: E402

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_SOURCE = Path(
    "/home/phuochoan/Projects/Bookmark/bookmarks_organized.html"
)

TOPIC_BY_FOLDER = {
    "Java & Spring Boot": "java-spring",
    "Architecture & CS": "architecture-cs",
    "Other Languages": "other-languages",
    "Cá nhân (Life & Media)": "personal",
    "Dev Tools & Repos": "dev-tools",
    "Cloud & DevOps": "devops-cloud",
    "Learning": "learning",
    "Career & Interview": "career",
    "Database & Storage": "database",
    "_Review": "review",
}


class _BookmarkParser(HTMLParser):
    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.stack: list[str | None] = []
        self.pending: str | None = None
        self._h3: list[str] | None = None
        self._a: tuple[dict, list[str]] | None = None
        self.folders: list[str] = []
        self.links: list[dict] = []

    def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
        if tag == "h3":
            self._h3 = []
        elif tag == "dl":
            self.stack.append(self.pending)
            if self.pending is not None:
                self.folders.append(self.pending)
            self.pending = None
        elif tag == "a":
            self._a = (dict(attrs), [])

    def handle_endtag(self, tag: str) -> None:
        if tag == "h3" and self._h3 is not None:
            self.pending = "".join(self._h3).strip()
            self._h3 = None
        elif tag == "dl":
            if self.stack:
                self.stack.pop()
        elif tag == "a" and self._a is not None:
            attrs, text = self._a
            href = (attrs.get("href") or "").strip()
            folder = [f for f in self.stack if f]
            # drop the toolbar root ("Bookmarks bar") from the folder path
            if folder and folder[0] not in TOPIC_BY_FOLDER and len(folder) > 1:
                folder = folder[1:]
            self.links.append(
                {
                    "url": href,
                    "title": "".join(text).strip(),
                    "add_date": attrs.get("add_date"),
                    "folder": "/".join(folder),
                    "top_folder": folder[0] if folder else "",
                }
            )
            self._a = None

    def handle_data(self, data: str) -> None:
        if self._h3 is not None:
            self._h3.append(data)
        if self._a is not None:
            self._a[1].append(data)


def parse_bookmarks(path: Path) -> list[dict]:
    parser = _BookmarkParser()
    parser.feed(path.read_text(encoding="utf-8", errors="replace"))
    parser.close()
    return parser.links


def classify_topic(top_folder: str) -> str:
    return TOPIC_BY_FOLDER.get(top_folder, "uncategorized")


def _iso_date(epoch: str | None) -> str | None:
    if not epoch:
        return None
    try:
        return datetime.fromtimestamp(int(epoch), tz=timezone.utc).date().isoformat()
    except (ValueError, OSError, OverflowError):
        return None


def build_registry(links: list[dict]) -> list[dict]:
    records: list[dict] = []
    for link in links:
        url = link["url"]
        parsed = urlparse(url)
        domain = parsed.netloc.lower()
        topic = classify_topic(link["top_folder"])
        folder = link["folder"]
        subfolder = folder.split("/")[1] if folder.count("/") >= 1 else ""
        records.append(
            {
                "id": stable_id(url),
                "url": url,
                "title": link["title"],
                "domain": domain,
                "scheme": parsed.scheme,
                "folder": folder,
                "top_folder": link["top_folder"],
                "subfolder": subfolder,
                "topic": topic,
                "added": _iso_date(link.get("add_date")),
                "is_personal": topic == "personal",
                "is_review": topic == "review",
                "is_suggested": folder.startswith("_Review/Suggested"),
                "is_dead_archive": folder.startswith("_Review/Dead links"),
                "is_youtube": "youtube.com" in domain or domain == "youtu.be",
                "is_github": domain in {"github.com", "gist.github.com"},
            }
        )
    return records


def render_audit(
    records: list[dict],
    link_status: dict[str, dict] | None = None,
    source: Path | str | None = None,
) -> str:
    total = len(records)
    by_topic = Counter(r["topic"] for r in records)
    by_domain = Counter(r["domain"] for r in records)
    unique_urls = len({r["url"] for r in records})
    unique_titles = len(
        {r["title"].strip().lower() for r in records if r["title"].strip()}
    )
    personal = sum(1 for r in records if r["is_personal"])
    review = sum(1 for r in records if r["is_review"])
    suggested = sum(1 for r in records if r["is_suggested"])
    archive = sum(1 for r in records if r["folder"].startswith("_Review/Archive"))
    dead_archive = sum(1 for r in records if r["is_dead_archive"])
    real = total - suggested
    youtube = sum(1 for r in records if r["is_youtube"])
    github = sum(1 for r in records if r["is_github"])
    folders = len({r["folder"] for r in records})

    source_path = source or DEFAULT_SOURCE
    lines = [
        "# Bookmarks Audit Report",
        "",
        f"- Source: `{source_path}` (read-only curated pipeline output; the owner's "
        "bookmark repo in `Projects/Bookmark` owns sync, classification and link status; "
        "the original Chrome export is never modified by this repository)",
        f"- Parsed anchors: **{total}** = **{real}** real bookmarks + **{suggested}** `_Review/Suggested` candidates",
        f"- Unique URLs: **{unique_urls}** | unique titles: {unique_titles}",
        f"- Folders used: **{folders}**",
        f"- Personal links (`Cá nhân (Life & Media)`): **{personal}** | `_Review`: **{review}** "
        f"(suggested {suggested} + archive {archive} + dead archive {dead_archive})",
        f"- YouTube links: {youtube} | GitHub links: {github}",
        "",
        "## By topic",
        "",
        "| Topic | Links | Share |",
        "|---|---:|---:|",
    ]
    for topic, count in by_topic.most_common():
        lines.append(f"| {topic} | {count} | {count / total:.1%} |")

    lines += [
        "",
        "## Top 25 domains",
        "",
        "| Domain | Links |",
        "|---|---:|",
    ]
    for domain, count in by_domain.most_common(25):
        lines.append(f"| {domain} | {count} |")

    lines += ["", "## Top subfolders (2-level)", "", "| Folder | Links |", "|---|---:|"]
    for folder, count in Counter(r["folder"] for r in records).most_common(30):
        lines.append(f"| {folder} | {count} |")

    lines += [
        "",
        "## Topic notes",
        "",
        "- `java-spring` and `database` feed the Atlas directly as tier-3 supplementary sources.",
        "- `architecture-cs`, `devops-cloud`, `dev-tools` are in scope as supporting material.",
        "- `other-languages`, `learning`, `career` are adjacent; audited but not part of the Java/backend Atlas.",
        "- `personal` links are excluded from the Atlas; `_Review` is the owner's triage queue.",
        "- Source-of-truth hierarchy: official docs > books > bookmarks/blogs/videos. A bookmark is never "
        "treated as authoritative when an official source exists.",
        "",
    ]

    if link_status:
        status_counts = Counter(
            v.get("status", "unknown") for v in link_status.values()
        )
        lines += [
            "## Link health (cached)",
            "",
            f"- Checked URLs: **{len(link_status)}** of {unique_urls}",
            "- Per-link specific issues: `audits/bookmarks/link-issues.md` "
            "(`scripts/diagnose_links.py`; bot/WAF challenges, local DNS block, TLS, 404…).",
            "| Status class | Count |",
            "|---|---:|",
        ]
        for key, count in sorted(status_counts.items()):
            lines.append(f"| {key} | {count} |")
        non_ok = [
            r
            for r in records
            if (link_status.get(r["url"]) or {}).get("status", "ok") != "ok"
        ]
        if non_ok:
            lines += [
                "",
                f"### Non-OK links ({len(non_ok)}; first 100) — full detail in `link-issues.md`",
                "",
                "| Title | URL | Status | Specific issue |",
                "|---|---|---|---|",
            ]
            for r in non_ok[:100]:
                st = link_status[r["url"]]
                issue = (st.get("issue_category") or st.get("status") or "").replace(
                    "|", "/"
                )
                lines.append(
                    f"| {r['title'][:80].replace('|', '/')} | {r['url']} | {st.get('status')} ({st.get('http_status')}) | {issue} |"
                )
        lines.append("")
    else:
        lines += [
            "## Link health",
            "",
            "_Not checked yet._ Run `python3 scripts/check_links.py` (writes cached status to "
            "`sources/bookmarks/link-status.jsonl`, gitignored), then re-run this audit.",
            "",
        ]
    return "\n".join(lines)


def render_proposal(
    records: list[dict], link_status: dict[str, dict] | None = None
) -> str:
    personal = [r for r in records if r["is_personal"]]
    review = [r for r in records if r["is_review"]]
    suggested = sum(1 for r in records if r["is_suggested"])
    archive = sum(1 for r in records if r["folder"].startswith("_Review/Archive"))
    dead_archive = sum(1 for r in records if r["is_dead_archive"])
    dead = []
    if link_status:
        dead = [
            r
            for r in records
            if (link_status.get(r["url"]) or {}).get("status") in {"dead", "error"}
        ]
    lines = [
        "# Bookmark Cleanup Proposal (DRAFT — requires explicit approval)",
        "",
        "The canonical `/home/phuochoan/Projects/Bookmark/bookmarks.html` is **never modified** by this repository.",
        "This proposal lists groups that could be split/cleaned into a new export after approval.",
        "",
        f"## 1. Personal links to move out of the technical export ({len(personal)})",
        "",
        "Folder: `Cá nhân (Life & Media)`. Keep in a separate personal export; exclude from the Atlas index.",
        "",
        f"## 2. `_Review` triage queue ({len(review)})",
        "",
        f"Contains {suggested} `_Suggested` candidates (not imported), {archive} off-stack "
        f"technical links in `_Review/Archive`, and {dead_archive} quarantined dead links.",
        "Owner decides keep/delete/recategorize; nothing done automatically.",
        "",
    ]
    for r in review[:200]:
        lines.append(f"- {r['title'][:100]} — {r['url']}")
    lines += [
        "",
        f"## 3. Dead or errored links ({len(dead)})",
        "",
        "Only populated after `python3 scripts/check_links.py` has checked links.",
        "",
    ]
    for r in dead[:200]:
        st = link_status[r["url"]] if link_status else {}
        lines.append(f"- [{st.get('http_status')}] {r['title'][:100]} — {r['url']}")
    lines += [
        "",
        "## 4. Duplicate / near-duplicate checks",
        "",
        "- Duplicate URLs in source: "
        + str(len(records) - len({r["url"] for r in records})),
        "- Exact duplicate titles (case-insensitive): "
        + str(
            len(records)
            - len({r["title"].strip().lower() for r in records if r["title"].strip()})
        ),
        "",
        "## Approval workflow",
        "",
        "1. Review this file and `audits/bookmarks/BOOKMARKS_AUDIT.md`.",
        "2. Choose what to move/delete (personal split, `_Review` resolution, dead links).",
        "3. On approval, generate a new `bookmarks_clean.html` (new file; original untouched).",
        "",
    ]
    return "\n".join(lines)


def load_link_status(path: Path) -> dict[str, dict]:
    status: dict[str, dict] = {}
    if not path.exists():
        return status
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line:
            continue
        try:
            rec = json.loads(line)
        except json.JSONDecodeError:
            continue
        if "url" in rec:
            status[rec["url"]] = rec
    return status


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=DEFAULT_SOURCE)
    parser.add_argument(
        "--out", type=Path, default=REPO_ROOT / "sources/registry/bookmarks.json"
    )
    parser.add_argument(
        "--md", type=Path, default=REPO_ROOT / "audits/bookmarks/BOOKMARKS_AUDIT.md"
    )
    parser.add_argument(
        "--proposal",
        type=Path,
        default=REPO_ROOT / "audits/bookmarks/archive-proposal.md",
    )
    parser.add_argument(
        "--link-status",
        type=Path,
        default=REPO_ROOT / "sources/bookmarks/link-status.jsonl",
    )
    args = parser.parse_args(argv)

    if not args.source.exists():
        print(f"ERROR: bookmark file not found: {args.source}", file=sys.stderr)
        return 2
    links = parse_bookmarks(args.source)
    records = build_registry(links)
    status = load_link_status(args.link_status)
    write_json(
        args.out,
        {"source": str(args.source), "count": len(records), "bookmarks": records},
    )
    write_text(args.md, render_audit(records, status, args.source))
    write_text(args.proposal, render_proposal(records, status))
    print(
        f"Bookmarks parsed: {len(records)} | unique URLs: {len({r['url'] for r in records})}"
    )
    print("Topics:", dict(Counter(r["topic"] for r in records)))
    print(f"Link status cached: {len(status)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
