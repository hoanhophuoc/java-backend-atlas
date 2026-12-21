"""Inventory and audit all PDF/EPUB books under a root directory."""

from __future__ import annotations

import argparse
import csv
import json
import sys
from collections import Counter, defaultdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from common import (  # noqa: E402
    BOOK_EXTS,
    normalize_title,
    parse_book_filename,
    run,
    stable_id,
    write_json,
    write_text,
)

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_VERDICTS = REPO_ROOT / "sources" / "registry" / "book-verdicts.json"

CORE_PREFIXES = (
    "1_Programming/Java/",
    "2_CS-Fundamentals/Databases/",
    "3_Software-Engineering/",
)
FOUNDATION_PREFIXES = (
    "2_CS-Fundamentals/Operating-Systems/",
    "2_CS-Fundamentals/Networking/",
    "2_CS-Fundamentals/Computer-Systems/",
    "2_CS-Fundamentals/DSA/",
    "2_CS-Fundamentals/Compilers/",
    "2_CS-Fundamentals/Intro-to-CS/",
)
PERSONAL_PREFIXES = ("8_Non-Technical/", "9_Personal-Docs/")


def classify_scope(rel_path: str) -> str:
    if rel_path.startswith(CORE_PREFIXES):
        return "core-backend"
    if rel_path.startswith(FOUNDATION_PREFIXES):
        return "foundational-se"
    if rel_path.startswith(PERSONAL_PREFIXES):
        return "personal"
    return "adjacent"


def load_verdicts(path: Path = DEFAULT_VERDICTS) -> list[dict]:
    data = json.loads(path.read_text(encoding="utf-8"))
    return data.get("verdicts", [])


def apply_verdict(rel_path: str, scope: str, rules: list[dict]) -> tuple[str, str, str]:
    for rule in rules:
        if rule["match"] in rel_path:
            basis = (
                f"verified-{rule['verified_at']}"
                if rule.get("verified_at")
                else "blueprint-2026-12-16"
            )
            return rule["verdict"], rule.get("reason", ""), basis
    if scope == "personal":
        return "PRESERVE", "Personal/non-technical; outside archive scope.", "default"
    return "KEEP", "", "default"


def pdf_pages(path: Path) -> int | None:
    code, out, _ = run(["pdfinfo", str(path)], timeout=20)
    if code != 0:
        return None
    for line in out.splitlines():
        if line.startswith("Pages:"):
            try:
                return int(line.split(":", 1)[1].strip())
            except ValueError:
                return None
    return None


def inventory(
    root: Path,
    verdict_rules: list[dict] | None = None,
    read_pages: bool = True,
) -> list[dict]:
    if not root.exists():
        raise FileNotFoundError(f"Books root not found: {root}")
    rules = verdict_rules if verdict_rules is not None else load_verdicts()
    records: list[dict] = []
    for path in sorted(root.rglob("*")):
        if not path.is_file() or path.suffix.lower() not in BOOK_EXTS:
            continue
        rel = path.relative_to(root).as_posix()
        if rel.split("/", 1)[0] == "_Archive":
            continue
        parsed = parse_book_filename(path.name)
        scope = classify_scope(rel)
        verdict, reason, basis = apply_verdict(rel, scope, rules)
        pages = None
        if read_pages and parsed["format"] == "pdf":
            pages = pdf_pages(path)
        records.append(
            {
                "id": stable_id(rel),
                "rel_path": rel,
                "filename": path.name,
                "format": parsed["format"],
                "size_bytes": path.stat().st_size,
                "pages": pages,
                "title": parsed["title"],
                "subtitle": parsed["subtitle"],
                "authors": parsed["authors"],
                "edition": parsed["edition"],
                "year": parsed["year"],
                "norm_title": normalize_title(parsed["title"]),
                "scope": scope,
                "verdict": verdict,
                "verdict_reason": reason,
                "verdict_basis": basis,
                "verify_status": (
                    "verified"
                    if basis.startswith("verified-")
                    else ("pending" if basis != "default" else "n/a")
                ),
            }
        )
    # duplicate groups: same normalized title (across editions)
    by_title: dict[str, list[str]] = defaultdict(list)
    for rec in records:
        by_title[rec["norm_title"]].append(rec["id"])
    dup_index: dict[str, list[str]] = {}
    for rec in records:
        group = by_title[rec["norm_title"]]
        if len(group) > 1:
            dup_index[rec["id"]] = [i for i in group if i != rec["id"]]
    for rec in records:
        rec["same_title_ids"] = dup_index.get(rec["id"], [])
    return records


def inventory_archive(root: Path, read_pages: bool = False) -> list[dict]:
    """Inventory PDF/EPUB files kept under `root/_Archive` (never counted as active)."""
    archive_root = root / "_Archive"
    if not archive_root.exists():
        return []
    records: list[dict] = []
    for path in sorted(archive_root.rglob("*")):
        if not path.is_file() or path.suffix.lower() not in BOOK_EXTS:
            continue
        rel = path.relative_to(root).as_posix()
        parsed = parse_book_filename(path.name)
        inner = path.relative_to(archive_root).as_posix()
        group = "off-stack" if inner.startswith("off-stack/") else "archive-2026-12-17"
        records.append(
            {
                "id": stable_id(rel),
                "archive_path": rel,
                "archive_group": group,
                "original_rel_path": inner[len("off-stack/"):] if group == "off-stack" else inner,
                "filename": path.name,
                "format": parsed["format"],
                "size_bytes": path.stat().st_size,
                "pages": pdf_pages(path) if read_pages and parsed["format"] == "pdf" else None,
                "title": parsed["title"],
                "authors": parsed["authors"],
                "edition": parsed["edition"],
                "year": parsed["year"],
            }
        )
    return records


def _fmt_authors(authors: list[str]) -> str:
    return ", ".join(authors) if authors else "—"


def render_markdown(
    records: list[dict],
    root: Path,
    archived_count: int = 0,
    off_stack_count: int = 0,
) -> str:
    total = len(records)
    by_scope = Counter(r["scope"] for r in records)
    by_verdict = Counter(r["verdict"] for r in records)
    total_pages = sum(r["pages"] or 0 for r in records)
    total_size = sum(r["size_bytes"] for r in records)
    dup_groups = [r for r in records if r["same_title_ids"]]

    lines = [
        "# BOOKS Audit Report",
        "",
        f"- Root: `{root}`",
        f"- Generated by: `scripts/audit_books.py`",
        f"- Active books (PDF/EPUB, `_Archive` excluded): **{total}**",
        f"- Archived under `_Archive` (not counted): **{archived_count}** "
        f"({off_stack_count} in `_Archive/off-stack`, {archived_count - off_stack_count} in `_Archive/<original path>`)",
        f"- Total size of active books: **{total_size / (1024**3):.2f} GiB**",
        f"- Pages of active PDFs (with `pdfinfo`): **{total_pages:,}**",
        "",
        "## Verdict summary",
        "",
        "| Verdict | Count | Meaning |",
        "|---|---:|---|",
        "| KEEP | {} | Retain in library |".format(by_verdict["KEEP"]),
        "| KEEP_CLASSIC | {} | Retain as classic; pair with modern source |".format(
            by_verdict["KEEP_CLASSIC"]
        ),
        "| KEEP_WITH_CAVEATS | {} | Retain with noted caveats |".format(
            by_verdict["KEEP_WITH_CAVEATS"]
        ),
        "| ARCHIVE_CANDIDATE | {} | Move to `_Archive` (owner approval required) |".format(
            by_verdict["ARCHIVE_CANDIDATE"]
        ),
        "| PRESERVE | {} | Personal/non-technical; untouched |".format(
            by_verdict["PRESERVE"]
        ),
        "",
        "## Scope summary",
        "",
        "| Scope | Count |",
        "|---|---:|",
    ]
    for scope in ("core-backend", "foundational-se", "adjacent", "personal"):
        lines.append(f"| {scope} | {by_scope.get(scope, 0)} |")

    verified = sum(1 for r in records if r["verify_status"] == "verified")
    pending = sum(1 for r in records if r["verify_status"] == "pending")
    lines += [
        "",
        "> **Verification status:** verdicts seeded from "
        "`/home/phuochoan/BOOKS/BOOKS_MASTER_AUDIT_AND_BLUEPRINT.md` (2026-12-16). "
        "Independent checks are recorded in `audits/books/BOOK_VERIFICATION.md` and "
        "`BOOK_VERIFICATION_EXTENDED.md`. This inventory has "
        f"**{verified} verified**, **{pending} pending**, and "
        f"**{total - verified - pending} default (`n/a`)** verdicts.",
        "",
        "## Archive candidates (requires owner approval before move)",
        "",
        "| # | Title | Authors | Edition | Year | Scope | Reason |",
        "|---:|---|---|---|---|---|---|",
    ]
    candidates = [r for r in records if r["verdict"] == "ARCHIVE_CANDIDATE"]
    if not candidates:
        lines += [
            "_None active._ Previous approved moves (42 on 2026-12-17) and the owner's",
            "45 off-stack moves (2026-12-20) live under `_Archive`; see",
            "`audits/books/archive-applied.md` and `sources/registry/books-archived.json`.",
        ]
    for idx, rec in enumerate(candidates, 1):
        lines.append(
            "| {idx} | {title} | {authors} | {ed} | {yr} | {scope} | {reason} |".format(
                idx=idx,
                title=rec["title"].replace("|", "\\|"),
                authors=_fmt_authors(rec["authors"]).replace("|", "\\|"),
                ed=rec["edition"] or "—",
                yr=rec["year"] or "—",
                scope=rec["scope"],
                reason=rec["verdict_reason"].replace("|", "\\|"),
            )
        )

    lines += [
        "",
        "## All books",
        "",
        "| Title | Authors | Ed. | Year | Pages | Scope | Verdict | Path |",
        "|---|---|---|---:|---:|---|---|---|",
    ]
    for rec in sorted(records, key=lambda r: r["rel_path"].lower()):
        lines.append(
            "| {title} | {authors} | {ed} | {yr} | {pages} | {scope} | {verdict} | `{path}` |".format(
                title=rec["title"].replace("|", "\\|"),
                authors=_fmt_authors(rec["authors"]).replace("|", "\\|"),
                ed=rec["edition"] or "—",
                yr=rec["year"] or "—",
                pages=rec["pages"] or "—",
                scope=rec["scope"],
                verdict=rec["verdict"],
                path=rec["rel_path"],
            )
        )

    if dup_groups:
        lines += ["", "## Same-title groups (possible editions/duplicates)", ""]
        seen: set[str] = set()
        for rec in dup_groups:
            key = rec["norm_title"]
            if key in seen:
                continue
            seen.add(key)
            group = [r for r in records if r["norm_title"] == key]
            lines.append(
                f"- **{rec['title']}**: "
                + "; ".join(f"{g['rel_path']} [{g['verdict']}]" for g in group)
            )

    lines.append("")
    return "\n".join(lines)


def render_proposal(records: list[dict]) -> str:
    candidates = [r for r in records if r["verdict"] == "ARCHIVE_CANDIDATE"]
    core = [r for r in candidates if r["scope"] == "core-backend"]
    foundation = [r for r in candidates if r["scope"] == "foundational-se"]
    adjacent = [r for r in candidates if r["scope"] == "adjacent"]
    lines = [
        "# Book Archive Proposal (DRAFT — requires explicit approval)",
        "",
        "Generated by `scripts/audit_books.py`. This script only writes the proposal; it does not move files.",
        "",
        f"- Candidate count: **{len(candidates)}** (suggested minimum: core + clear supersessions)",
        "- Target: `/home/phuochoan/BOOKS/_Archive/<original relative path>` (move, never delete)",
        "- Apply tool: `python3 scripts/apply_archive.py --manifest audits/books/archive-manifest.json` (dry-run by default; add `--apply` after approval)",
        "",
        "## Review checklist before approval",
        "",
        "- [ ] Confirm each core-backend candidate against its replacement book (edition/year).",
        "- [ ] Confirm optional/niche candidates (marked 'optional archive') — keep if you still want them.",
        "- [ ] Verify each candidate against live publisher/author sources (see `BOOK_VERIFICATION.md`).",
        "- [ ] Approve by writing the approved paths into `audits/books/archive-manifest.json`.",
        "",
        "## Core-backend candidates",
        "",
    ]

    def section(items: list[dict]) -> None:
        if not items:
            lines.append("_None._")
        for r in items:
            lines.append(f"- `{r['rel_path']}` — {r['verdict_reason']}")
        lines.append("")

    lines.append("### Core backend / databases / SE")
    section(core)
    lines.append("### Foundational SE")
    section(foundation)
    lines.append("### Adjacent (other languages, AI, English, career)")
    section(adjacent)
    return "\n".join(lines)


def write_csv(path: Path, records: list[dict]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    fields = [
        "id",
        "rel_path",
        "format",
        "size_bytes",
        "pages",
        "title",
        "subtitle",
        "authors",
        "edition",
        "year",
        "scope",
        "verdict",
        "verdict_reason",
        "verdict_basis",
        "verify_status",
    ]
    with path.open("w", encoding="utf-8", newline="") as fh:
        writer = csv.DictWriter(fh, fieldnames=fields, extrasaction="ignore")
        writer.writeheader()
        for rec in records:
            row = dict(rec)
            row["authors"] = ", ".join(rec["authors"])
            writer.writerow(row)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--books-root", type=Path, default=Path("/home/phuochoan/BOOKS")
    )
    parser.add_argument("--verdicts", type=Path, default=DEFAULT_VERDICTS)
    parser.add_argument(
        "--out", type=Path, default=REPO_ROOT / "sources/registry/books.json"
    )
    parser.add_argument(
        "--csv", type=Path, default=REPO_ROOT / "sources/registry/books.csv"
    )
    parser.add_argument(
        "--md", type=Path, default=REPO_ROOT / "audits/books/BOOKS_AUDIT.md"
    )
    parser.add_argument(
        "--proposal", type=Path, default=REPO_ROOT / "audits/books/archive-proposal.md"
    )
    parser.add_argument(
        "--archived-out",
        type=Path,
        default=REPO_ROOT / "sources/registry/books-archived.json",
    )
    parser.add_argument(
        "--no-pages", action="store_true", help="Skip pdfinfo page counting"
    )
    args = parser.parse_args(argv)

    if not args.books_root.exists():
        print(f"ERROR: books root not found: {args.books_root}", file=sys.stderr)
        return 2
    rules = load_verdicts(args.verdicts) if args.verdicts.exists() else []
    records = inventory(args.books_root, rules, read_pages=not args.no_pages)
    archived = inventory_archive(args.books_root, read_pages=False)
    off_stack = sum(1 for r in archived if r["archive_group"] == "off-stack")
    write_json(
        args.out,
        {"root": str(args.books_root), "count": len(records), "books": records},
    )
    write_csv(args.csv, records)
    write_json(
        args.archived_out,
        {
            "root": str(args.books_root),
            "archive_dir": str(args.books_root / "_Archive"),
            "count": len(archived),
            "off_stack_count": off_stack,
            "books": archived,
        },
    )
    write_text(
        args.md,
        render_markdown(records, args.books_root, len(archived), off_stack),
    )
    write_text(args.proposal, render_proposal(records))
    verdicts = Counter(r["verdict"] for r in records)
    scopes = Counter(r["scope"] for r in records)
    print(f"Active books inventoried: {len(records)}")
    print(f"Archived under _Archive: {len(archived)} (off-stack {off_stack})")
    print("Scopes:", dict(scopes))
    print("Verdicts:", dict(verdicts))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
