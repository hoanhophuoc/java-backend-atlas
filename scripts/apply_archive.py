"""Move approved book archive candidates into BOOKS/_Archive. Dry-run by default.

Manifest format (JSON):
{
  "books_root": "/home/phuochoan/BOOKS",
  "archive_dir": "/home/phuochoan/BOOKS/_Archive",
  "approved": false,
  "items": [{"rel_path": "1_Programming/...", "reason": "..."}]
}

Rules:
- Never deletes anything; only moves files.
- Refuses to run with --apply unless `approved` is true.
- Refuses paths that escape books_root or target outside archive_dir.
- Never overwrites an existing archive destination.
"""

from __future__ import annotations

import argparse
import json
import shutil
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_MANIFEST = REPO_ROOT / "audits/books/archive-manifest.json"


def load_manifest(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def plan_moves(manifest: dict) -> list[dict]:
    books_root = Path(manifest["books_root"]).resolve()
    archive_dir = Path(manifest.get("archive_dir", books_root / "_Archive")).resolve()
    actions: list[dict] = []
    for item in manifest.get("items", []):
        rel = item["rel_path"] if isinstance(item, dict) else str(item)
        src = (books_root / rel).resolve()
        dst = (archive_dir / rel).resolve()
        if not src.is_relative_to(books_root):
            actions.append(
                {
                    "src": str(src),
                    "dst": str(dst),
                    "action": "reject",
                    "reason": "path escapes books_root",
                }
            )
            continue
        if not dst.is_relative_to(archive_dir):
            actions.append(
                {
                    "src": str(src),
                    "dst": str(dst),
                    "action": "reject",
                    "reason": "target escapes archive_dir",
                }
            )
            continue
        if not src.exists():
            actions.append(
                {
                    "src": str(src),
                    "dst": str(dst),
                    "action": "skip",
                    "reason": "source missing",
                }
            )
            continue
        if dst.exists():
            actions.append(
                {
                    "src": str(src),
                    "dst": str(dst),
                    "action": "skip",
                    "reason": "destination exists",
                }
            )
            continue
        actions.append(
            {"src": str(src), "dst": str(dst), "action": "move", "reason": ""}
        )
    return actions


def apply_moves(manifest: dict) -> list[dict]:
    actions = plan_moves(manifest)
    for act in actions:
        if act["action"] != "move":
            continue
        src, dst = Path(act["src"]), Path(act["dst"])
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.move(str(src), str(dst))
        act["action"] = "moved"
    return actions


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, default=DEFAULT_MANIFEST)
    parser.add_argument(
        "--apply",
        action="store_true",
        help="Actually move files (requires approved=true)",
    )
    args = parser.parse_args(argv)

    if not args.manifest.exists():
        print(f"ERROR: manifest not found: {args.manifest}", file=sys.stderr)
        return 2
    manifest = load_manifest(args.manifest)
    actions = plan_moves(manifest)

    for act in actions:
        print(
            f"[{act['action']}] {act['src']} -> {act['dst']} {act['reason']}".rstrip()
        )
    counts: dict[str, int] = {}
    for act in actions:
        counts[act["action"]] = counts.get(act["action"], 0) + 1
    print("Plan:", counts)

    if not args.apply:
        print(
            "DRY RUN. Re-run with --apply after setting approved=true in the manifest."
        )
        return 0
    if not manifest.get("approved", False):
        print(
            "REFUSED: manifest approved=false. Get owner approval and set approved=true first.",
            file=sys.stderr,
        )
        return 3
    if counts.get("reject"):
        print("REFUSED: manifest contains rejected paths.", file=sys.stderr)
        return 4
    result = apply_moves(manifest)
    moved = sum(1 for a in result if a["action"] == "moved")
    print(f"Applied. Moved {moved} file(s). Originals were not deleted.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
