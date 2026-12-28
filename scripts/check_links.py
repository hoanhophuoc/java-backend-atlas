"""Concurrent, cached link checker for bookmark URLs (stdlib only)."""

from __future__ import annotations

import argparse
import json
import sys
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from common import write_json  # noqa: E402

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_STATUS = REPO_ROOT / "sources/bookmarks/link-status.jsonl"
DEFAULT_REGISTRY = REPO_ROOT / "sources/registry/bookmarks.json"
USER_AGENT = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/126.0 Safari/537.36 java-backend-atlas-linkcheck/1.0"
)


def classify_http_status(code: int | None) -> str:
    """Map HTTP status to a coarse health class."""
    if code is None:
        return "error"
    if 200 <= code < 400:
        return "ok"
    if code in (404, 410):
        return "dead"
    if code in (401, 403, 429, 451):
        return "blocked"
    if 400 <= code < 500:
        return "client_error"
    return "server_error"


def _request(url: str, method: str, timeout: float) -> tuple[int | None, str]:
    req = urllib.request.Request(
        url,
        method=method,
        headers={
            "User-Agent": USER_AGENT,
            "Accept": "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8",
            "Accept-Language": "en-US,en;q=0.8",
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            # drain a tiny amount, close connection
            resp.read(256)
            return resp.status, ""
    except urllib.error.HTTPError as exc:
        code = exc.code
        exc.close()
        return code, ""
    except Exception as exc:  # noqa: BLE001 - network errors of all kinds
        return None, f"{type(exc).__name__}: {exc}"[:200]


def check_url(url: str, timeout: float = 10.0) -> dict:
    """Check a single URL. HEAD first, GET fallback for ambiguous statuses."""
    checked_at = datetime.now(timezone.utc).isoformat(timespec="seconds")
    if not url.lower().startswith(("http://", "https://")):
        return {
            "url": url,
            "http_status": None,
            "status": "skipped",
            "error": "non-http scheme",
            "checked_at": checked_at,
        }
    code, err = _request(url, "HEAD", timeout)
    if code in (400, 403, 405, 406, 501) or code is None:
        code2, err2 = _request(url, "GET", timeout)
        if code2 is not None:
            code, err = code2, err2
    return {
        "url": url,
        "http_status": code,
        "status": classify_http_status(code),
        "error": err,
        "checked_at": checked_at,
    }


def load_cache(path: Path) -> dict[str, dict]:
    cache: dict[str, dict] = {}
    if not path.exists():
        return cache
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line:
            continue
        try:
            rec = json.loads(line)
        except json.JSONDecodeError:
            continue
        if "url" in rec:
            cache[rec["url"]] = rec
    return cache


def run_check(
    urls: list[str],
    cache_path: Path,
    timeout: float = 10.0,
    concurrency: int = 8,
    limit: int | None = None,
    recheck: bool = False,
) -> list[dict]:
    cache = load_cache(cache_path)
    pending = [
        u
        for u in urls
        if recheck
        or u not in cache
        or cache[u].get("status") in (None, "error", "server_error")
    ]
    if limit is not None:
        pending = pending[:limit]
    results: list[dict] = []
    cache_path.parent.mkdir(parents=True, exist_ok=True)
    with cache_path.open("a", encoding="utf-8") as fh:
        with ThreadPoolExecutor(max_workers=concurrency) as pool:
            futures = {pool.submit(check_url, url, timeout): url for url in pending}
            for fut in as_completed(futures):
                rec = fut.result()
                results.append(rec)
                fh.write(json.dumps(rec, ensure_ascii=False) + "\n")
                fh.flush()
                time.sleep(0)  # yield
    return results


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--registry", type=Path, default=DEFAULT_REGISTRY)
    parser.add_argument("--status", type=Path, default=DEFAULT_STATUS)
    parser.add_argument("--timeout", type=float, default=10.0)
    parser.add_argument("--concurrency", type=int, default=8)
    parser.add_argument("--limit", type=int, default=None)
    parser.add_argument("--recheck", action="store_true")
    parser.add_argument("--only-topic", default=None, help="Filter by bookmark topic")
    args = parser.parse_args(argv)

    if not args.registry.exists():
        print(
            f"ERROR: registry not found: {args.registry} (run scripts/audit_bookmarks.py first)",
            file=sys.stderr,
        )
        return 2
    data = json.loads(args.registry.read_text(encoding="utf-8"))
    records = data.get("bookmarks", [])
    if args.only_topic:
        records = [r for r in records if r.get("topic") == args.only_topic]
    urls = [r["url"] for r in records if r.get("url")]

    cache = load_cache(args.status)
    pending = [
        u
        for u in urls
        if args.recheck
        or u not in cache
        or cache[u].get("status") in (None, "error", "server_error")
    ]
    if args.limit is not None:
        pending = pending[: args.limit]
    print(f"URLs: {len(urls)} | cached: {len(cache)} | to check: {len(pending)}")
    if not pending:
        print("Nothing to check.")
        return 0

    results = run_check(
        urls,
        args.status,
        timeout=args.timeout,
        concurrency=max(1, args.concurrency),
        limit=args.limit,
        recheck=args.recheck,
    )
    from collections import Counter

    print("Checked:", len(results), dict(Counter(r["status"] for r in results)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
