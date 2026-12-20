"""Validate version/source registries and optionally check source URLs."""

from __future__ import annotations

import argparse
import re
import sys
from concurrent.futures import ThreadPoolExecutor
from datetime import date
from pathlib import Path
from urllib.parse import urlparse

import yaml

sys.path.insert(0, str(Path(__file__).resolve().parent))
from check_links import check_url, classify_http_status  # noqa: E402

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_VERSIONS = REPO_ROOT / "sources/registry/versions.yaml"
DEFAULT_SOURCES = REPO_ROOT / "sources/registry/official-sources.yaml"

DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
VERSION_RE = re.compile(r"^\d+(?:\.\d+)*(?:[.\-+][A-Za-z0-9._-]+)?$")


def _is_iso_date(value) -> bool:
    if not isinstance(value, str) or not DATE_RE.match(value):
        return False
    try:
        date.fromisoformat(value)
        return True
    except ValueError:
        return False


def validate_versions(data: dict) -> list[str]:
    errors: list[str] = []
    if not isinstance(data, dict):
        return ["versions file must be a mapping"]
    versions = data.get("versions")
    if not isinstance(versions, list) or not versions:
        return ["versions: missing or empty list"]
    seen: set[str] = set()
    for i, row in enumerate(versions):
        where = f"versions[{i}]"
        if not isinstance(row, dict):
            errors.append(f"{where}: not a mapping")
            continue
        key = row.get("key")
        if not key or not isinstance(key, str):
            errors.append(f"{where}: missing key")
        elif key in seen:
            errors.append(f"{where}: duplicate key {key}")
        else:
            seen.add(key)
        if not row.get("name"):
            errors.append(f"{where}: missing name")
        url = row.get("source_url", "")
        if not isinstance(url, str) or not (
            url.startswith("https://")
            or url.startswith("http://")
            or url.startswith("local:")
        ):
            errors.append(f"{where}: invalid source_url")
        status = row.get("status", "verified")
        if status not in ("verified", "pending", "unverified"):
            errors.append(f"{where}: invalid status {status!r}")
        if status == "verified":
            value = row.get("current")
            if value is None and row.get("current_lts") is None:
                errors.append(f"{where}: verified row needs current or current_lts")
            for field in ("current", "current_lts", "latest_non_lts"):
                v = row.get(field)
                if v is not None and (
                    not isinstance(v, str) or not VERSION_RE.match(v)
                ):
                    errors.append(f"{where}: invalid {field} value {v!r}")
            if not _is_iso_date(row.get("verified_at")):
                errors.append(f"{where}: verified row needs ISO verified_at")
    return errors


def validate_sources(data: dict) -> list[str]:
    errors: list[str] = []
    if not isinstance(data, dict):
        return ["sources file must be a mapping"]
    sources = data.get("sources")
    if not isinstance(sources, list) or not sources:
        return ["sources: missing or empty list"]
    seen: set[str] = set()
    for i, row in enumerate(sources):
        where = f"sources[{i}]"
        if not isinstance(row, dict):
            errors.append(f"{where}: not a mapping")
            continue
        sid = row.get("id")
        if not sid or not isinstance(sid, str):
            errors.append(f"{where}: missing id")
        elif sid in seen:
            errors.append(f"{where}: duplicate id {sid}")
        else:
            seen.add(sid)
        for field in ("name", "topic"):
            if not row.get(field):
                errors.append(f"{where}: missing {field}")
        url = row.get("url", "")
        parsed = urlparse(url) if isinstance(url, str) else None
        if not parsed or parsed.scheme != "https" or not parsed.netloc:
            errors.append(f"{where}: url must be https")
        if row.get("tier") != 1:
            errors.append(f"{where}: tier must be 1 for official sources")
        if row.get("status") not in ("verified", "pending"):
            errors.append(f"{where}: invalid status {row.get('status')!r}")
        if not _is_iso_date(row.get("verified_at")):
            errors.append(f"{where}: verified_at must be ISO date")
    return errors


def check_urls(
    sources: list[dict], timeout: float = 10.0, concurrency: int = 4
) -> list[dict]:
    urls = [
        s["url"]
        for s in sources
        if isinstance(s.get("url"), str) and s["url"].startswith("http")
    ]
    results: list[dict] = []
    with ThreadPoolExecutor(max_workers=concurrency) as pool:
        for rec in pool.map(lambda u: check_url(u, timeout), urls):
            rec["status_class"] = classify_http_status(rec.get("http_status"))
            results.append(rec)
    return results


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--versions", type=Path, default=DEFAULT_VERSIONS)
    parser.add_argument("--sources", type=Path, default=DEFAULT_SOURCES)
    parser.add_argument("--check-links", action="store_true")
    parser.add_argument("--timeout", type=float, default=10.0)
    args = parser.parse_args(argv)

    errors: list[str] = []
    version_data = None
    source_data = None
    if args.versions.exists():
        version_data = yaml.safe_load(args.versions.read_text(encoding="utf-8"))
        errors += [f"versions.yaml: {e}" for e in validate_versions(version_data)]
    else:
        errors.append(f"missing versions file: {args.versions}")
    if args.sources.exists():
        source_data = yaml.safe_load(args.sources.read_text(encoding="utf-8"))
        errors += [f"official-sources.yaml: {e}" for e in validate_sources(source_data)]
    else:
        errors.append(f"missing sources file: {args.sources}")

    if errors:
        for err in errors:
            print(f"ERROR {err}", file=sys.stderr)
        return 1
    print(
        f"Registries valid: {len(version_data['versions'])} version rows, "
        f"{len(source_data['sources'])} official sources"
    )

    if args.check_links:
        results = check_urls(source_data["sources"], timeout=args.timeout)
        bad = 0
        for rec in results:
            flag = (
                "OK"
                if rec["http_status"] and 200 <= rec["http_status"] < 400
                else "CHECK"
            )
            if flag == "CHECK":
                bad += 1
            print(f"[{flag}] {rec['http_status']} {rec['url']}")
        print(f"Link check: {len(results)} checked, {bad} need attention")
        return 0 if bad == 0 else 5
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
