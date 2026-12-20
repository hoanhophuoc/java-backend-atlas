"""Re-check non-OK bookmark links with detailed diagnostics and write a report.

Reads the cached bookmark registry + link status, re-probes every non-ok URL
with curl (browser UA, redirects, timeout), inspects DNS/TLS/headers/body, and
classifies the concrete issue (bot challenge, rate limit, local DNS block,
TLS failure, true 404, etc.).

Usage:
    python3 scripts/diagnose_links.py
    python3 scripts/diagnose_links.py --update-status   # append refined results to cache
"""

from __future__ import annotations

import argparse
import ipaddress
import json
import re
import socket
import subprocess
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import urlparse

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_STATUS = REPO_ROOT / "sources/bookmarks/link-status.jsonl"
DEFAULT_REGISTRY = REPO_ROOT / "sources/registry/bookmarks.json"
DEFAULT_JSON = REPO_ROOT / "audits/bookmarks/link-issues.json"
DEFAULT_MD = REPO_ROOT / "audits/bookmarks/link-issues.md"
UA = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/126.0.0.0 Safari/537.36"
)

TITLE_RE = re.compile(r"<title[^>]*>(.*?)</title>", re.IGNORECASE | re.DOTALL)
BOT_MARKERS = re.compile(
    r"just a moment|checking your browser|human verification|verifying connection|"
    r"verifying you are human|security checkpoint|captcha|challenge-platform|cf-chl|"
    r"__cf_chl|enable javascript and cookies|datadome|px-captcha|perimeterx",
    re.IGNORECASE,
)
CF_CHALLENGE = re.compile(
    r"just a moment|cf-chl|__cf_chl|enable javascript and cookies to continue|"
    r"checking your browser|challenge-platform|attention required!\s*\|\s*cloudflare",
    re.IGNORECASE,
)
WAF_MARKERS = re.compile(
    r"access denied|diamwall|request blocked|aws waf|sorry, you have been blocked",
    re.IGNORECASE,
)
LOGIN_MARKERS = re.compile(
    r"log in to continue|sign in to continue|login required", re.IGNORECASE
)
NOT_FOUND_TITLE = re.compile(r"page not found|404|not found", re.IGNORECASE)

CATEGORY_ORDER = [
    "ok_on_recheck",
    "local_dns_block",
    "dns_not_found",
    "timeout",
    "tls_error",
    "connection_error",
    "bot_challenge",
    "waf_block",
    "auth_required",
    "rate_limited",
    "forbidden_403",
    "bad_request_400",
    "method_not_allowed_405",
    "not_found_404",
    "gone_410",
    "removed_content",
    "server_error_5xx",
    "redirect_problem",
    "other",
]

CATEGORY_LABELS = {
    "ok_on_recheck": "Reachable on recheck (previous check was a false alarm/transient)",
    "local_dns_block": "Local DNS resolves to loopback (network/ISP block) — URL not broken",
    "dns_not_found": "Domain does not resolve in DNS (dead or broken domain)",
    "timeout": "Timeout from this network (slow/unreachable; retry later)",
    "tls_error": "TLS/certificate error (expired, self-signed, chain issue)",
    "connection_error": "Connection error (reset/refused/unreachable)",
    "bot_challenge": "Bot/JS challenge (Cloudflare/captcha/human check) — opens in a browser",
    "waf_block": "WAF/bot block (403/517 Access Denied) — browser may work",
    "auth_required": "HTTP 401 — login/authentication required",
    "rate_limited": "HTTP 429 — rate limited; retry later/browser",
    "forbidden_403": "HTTP 403 without challenge marker — access denied/geo/login",
    "bad_request_400": "HTTP 400 — server rejects this request",
    "method_not_allowed_405": "HTTP 405 — method not allowed for GET",
    "not_found_404": "HTTP 404 — page/repo not found",
    "gone_410": "HTTP 410 — page permanently gone",
    "removed_content": "Content removed (404-style page behind 401 wrapper)",
    "server_error_5xx": "HTTP 5xx — server/origin error (temporary or broken)",
    "redirect_problem": "Redirect problem (loop/too many redirects)",
    "other": "Other",
}

CURL_ERROR_KINDS = {
    6: "dns_not_found",
    7: "connection_error",
    28: "timeout",
    35: "tls_error",
    47: "redirect_problem",
    52: "connection_error",
    55: "connection_error",
    56: "connection_error",
    60: "tls_error",
}

STATUS_MAP = {
    "ok_on_recheck": "ok",
    "local_dns_block": "error",
    "dns_not_found": "error",
    "timeout": "error",
    "tls_error": "error",
    "connection_error": "error",
    "bot_challenge": "blocked",
    "waf_block": "blocked",
    "auth_required": "blocked",
    "rate_limited": "blocked",
    "forbidden_403": "blocked",
    "bad_request_400": "client_error",
    "method_not_allowed_405": "client_error",
    "not_found_404": "dead",
    "gone_410": "dead",
    "removed_content": "dead",
    "server_error_5xx": "server_error",
    "redirect_problem": "error",
    "other": "error",
}


def resolve_host(host: str) -> dict:
    try:
        infos = socket.getaddrinfo(host, 443, type=socket.SOCK_STREAM)
    except socket.gaierror as exc:
        return {"ok": False, "addresses": [], "error": str(exc), "loopback": False}
    addrs = sorted({info[4][0] for info in infos})
    loopback = bool(addrs) and all(ipaddress.ip_address(a).is_loopback for a in addrs)
    return {"ok": True, "addresses": addrs, "error": "", "loopback": loopback}


def public_dns_lookup(host: str, timeout: float = 8.0) -> dict:
    """Resolve via Cloudflare DoH to distinguish local DNS hijack from real NXDOMAIN."""
    cmd = [
        "curl",
        "-sS",
        "--max-time",
        str(timeout),
        "-H",
        "accept: application/dns-json",
        f"https://cloudflare-dns.com/dns-query?name={host}&type=A",
    ]
    try:
        proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout + 5)
        data = json.loads(proc.stdout)
    except Exception as exc:  # noqa: BLE001
        return {"status": "error", "label": f"DoH failed: {exc}", "addresses": []}
    code = data.get("Status")
    label = {0: "NOERROR", 2: "SERVFAIL", 3: "NXDOMAIN"}.get(code, str(code))
    answers = [a.get("data", "") for a in data.get("Answer", []) if a.get("type") == 1]
    return {"status": code, "label": label, "addresses": answers}


def insecure_http_status(url: str, timeout: float = 10.0) -> int | None:
    """Fetch the URL ignoring certificate verification (diagnostic only)."""
    cmd = [
        "curl",
        "-k",
        "-sS",
        "-L",
        "--max-time",
        str(timeout),
        "-A",
        UA,
        "-o",
        "/dev/null",
        "-w",
        "%{http_code}",
        url,
    ]
    try:
        proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout + 5)
    except Exception:  # noqa: BLE001
        return None
    code = proc.stdout.strip()
    return int(code) if code.isdigit() and code != "000" else None


def _extract_title(body: str) -> str:
    m = TITLE_RE.search(body)
    if not m:
        return ""
    return re.sub(r"\s+", " ", m.group(1)).strip()[:160]


def _last_headers(raw: str) -> dict[str, str]:
    blocks = [b for b in re.split(r"\r?\n\r?\n", raw.strip()) if b.strip()]
    if not blocks:
        return {}
    headers: dict[str, str] = {}
    for line in blocks[-1].splitlines()[1:]:
        if ":" in line:
            k, v = line.split(":", 1)
            headers[k.strip().lower()] = v.strip()
    return headers


def parse_curl_meta(stdout: str) -> dict:
    parts = stdout.strip().split("\t")
    if len(parts) < 5:
        return {
            "http_code": None,
            "url_effective": "",
            "content_type": "",
            "num_redirects": 0,
            "time_total": 0.0,
        }
    code, final_url, ctype, redirects, ttime = parts[:5]
    return {
        "http_code": int(code) if code.isdigit() and code != "000" else None,
        "url_effective": final_url,
        "content_type": ctype,
        "num_redirects": int(redirects) if redirects.isdigit() else 0,
        "time_total": float(ttime) if ttime.replace(".", "", 1).isdigit() else 0.0,
    }


def classify(
    curl_rc: int,
    stderr: str,
    meta: dict,
    headers: dict,
    title: str,
    body_probe: str,
    dns: dict,
    *,
    host: str = "",
    insecure_http: int | None = None,
    public_dns: dict | None = None,
) -> tuple[str, str]:
    """Return (category, specific_issue) from diagnostic inputs."""
    code = meta.get("http_code")
    final_url = meta.get("url_effective") or ""
    redirects = meta.get("num_redirects") or 0
    server = headers.get("server", "")
    decoded_err = stderr.strip().replace("\n", " ")[:240]
    probe = f"{title}\n{body_probe[:20000]}"

    def with_extra(issue: str) -> str:
        extra = ""
        if public_dns and public_dns.get("label"):
            addrs = ", ".join(public_dns.get("addresses", [])[:4])
            extra += (
                f" Public DNS (DoH): {public_dns['label']}"
                + (f" -> {addrs}" if addrs else "")
                + "."
            )
        if insecure_http:
            extra += f" Server answers HTTP {insecure_http} when TLS verification is skipped."
        return issue + extra

    if curl_rc != 0 and not (curl_rc == 63 and code):
        if dns and not dns.get("ok"):
            return "dns_not_found", with_extra(
                f"Local DNS failed ({dns.get('error')}); curl exit {curl_rc}: {decoded_err}"
            )
        if dns and dns.get("loopback"):
            addrs = ", ".join(dns.get("addresses", []))
            return "local_dns_block", with_extra(
                f"Local DNS resolves to loopback ({addrs}) in this environment; connection refused "
                f"(curl exit {curl_rc}). Local DNS/hosts/ISP block, not a broken URL."
            )
        if curl_rc == 6:
            return "dns_not_found", with_extra(
                f"Could not resolve host; curl exit 6: {decoded_err}"
            )
        if curl_rc == 28:
            return "timeout", with_extra(
                f"Timed out from this network; curl exit 28: {decoded_err}"
            )
        if curl_rc in (35, 60, 51):
            return "tls_error", with_extra(
                f"TLS/certificate failure; curl exit {curl_rc}: {decoded_err}"
            )
        if curl_rc == 47:
            return "redirect_problem", with_extra(
                f"Too many redirects/redirect loop; curl exit 47: {decoded_err}"
            )
        if curl_rc == 92:
            return "connection_error", with_extra(
                f"HTTP/2 stream reset by server (curl exit 92): {decoded_err}"
            )
        kind = CURL_ERROR_KINDS.get(curl_rc, "connection_error")
        return kind, with_extra(
            f"Curl exit {curl_rc}: {decoded_err or 'connection failed'}"
        )

    if code is None:
        return "other", with_extra(
            f"No HTTP status; curl exit {curl_rc}: {decoded_err}"
        )

    redirect_note = (
        f"; redirected ({redirects}) to {final_url}" if redirects and final_url else ""
    )
    server_note = f"; server={server}" if server else ""
    title_note = f"; title={title!r}" if title else ""

    if 200 <= code < 400:
        if BOT_MARKERS.search(probe):
            return "ok_on_recheck", with_extra(
                f"HTTP {code} returned a browser-check page to scripts{title_note}; reachable in a normal browser{redirect_note}"
            )
        return "ok_on_recheck", with_extra(f"HTTP {code}{redirect_note}{title_note}")

    if code == 401:
        if BOT_MARKERS.search(probe):
            return "bot_challenge", with_extra(
                f"HTTP 401 browser/bot check{title_note}{server_note}"
            )
        if NOT_FOUND_TITLE.search(title):
            return "removed_content", with_extra(
                f"HTTP 401 wrapper with {title_note} — legacy GitBook content removed/moved"
            )
        return "auth_required", with_extra(
            f"HTTP 401 (login/auth required){server_note}{title_note}"
        )

    if code == 403:
        if CF_CHALLENGE.search(probe) or headers.get("cf-mitigated") == "challenge":
            flags = ", ".join(
                x
                for x in [
                    f"cf-mitigated={headers.get('cf-mitigated')}"
                    if headers.get("cf-mitigated")
                    else "",
                    f"cf-ray={headers.get('cf-ray')[:16]}..."
                    if headers.get("cf-ray")
                    else "",
                    f"title={title!r}" if title else "",
                ]
                if x
            )
            return "bot_challenge", with_extra(
                f"HTTP 403 Cloudflare JS/bot challenge ({flags}); opens in a normal browser"
            )
        if LOGIN_MARKERS.search(probe):
            return "auth_required", with_extra(
                f"HTTP 403 login wall{title_note}{server_note}"
            )
        if BOT_MARKERS.search(probe):
            return "bot_challenge", with_extra(
                f"HTTP 403 bot verification page{title_note}{server_note}; opens in a normal browser"
            )
        if (
            WAF_MARKERS.search(probe)
            or "akamai" in server.lower()
            or server.lower()
            in (
                "cloudflare",
                "akamaighost",
                "sucuri/cloudproxy",
                "amazon",
                "cloudfront",
            )
        ):
            return "waf_block", with_extra(
                f"HTTP 403 WAF/edge block{server_note}{title_note}"
            )
        return "forbidden_403", with_extra(
            f"HTTP 403 Forbidden{server_note}{title_note}"
        )

    if code == 404:
        return "not_found_404", with_extra(
            f"HTTP 404 Not Found{redirect_note}{title_note}"
        )
    if code == 410:
        return "gone_410", with_extra(f"HTTP 410 Gone{redirect_note}{title_note}")
    if code == 429:
        if BOT_MARKERS.search(probe):
            return "bot_challenge", with_extra(
                f"HTTP 429 browser/security checkpoint{title_note}{server_note}; opens in a browser"
            )
        ra = headers.get("retry-after", "")
        ra_note = f"; retry-after={ra}" if ra else ""
        return "rate_limited", with_extra(
            f"HTTP 429 Too Many Requests{ra_note}{server_note}{title_note}"
        )
    if code == 400:
        fb = (
            " Facebook rejects automated requests; verify in a normal browser/logged-in session."
            if "facebook.com" in host
            else ""
        )
        return "bad_request_400", with_extra(
            f"HTTP 400 Bad Request{server_note}{title_note}.{fb}"
        )
    if code == 405:
        if BOT_MARKERS.search(probe):
            return "bot_challenge", with_extra(
                f"HTTP 405 + browser verification page{title_note}{server_note}; script request blocked, browser works"
            )
        return "method_not_allowed_405", with_extra(
            f"HTTP 405 Method Not Allowed{server_note}{title_note}"
        )
    if 500 <= code < 600:
        if WAF_MARKERS.search(probe) or "diamwall" in probe.lower():
            return "waf_block", with_extra(
                f"HTTP {code} WAF/anti-bot block page{server_note}{title_note}"
            )
        return "server_error_5xx", with_extra(
            f"HTTP {code} server/origin error{server_note}{title_note}"
        )
    return "other", with_extra(f"HTTP {code}{server_note}{title_note}")


def _target_metadata(url: str, timeout: float, curl_bin: str) -> dict:
    with tempfile.TemporaryDirectory() as tmp:
        tmpdir = Path(tmp)
        headers_file = tmpdir / "headers.txt"
        body_file = tmpdir / "body.bin"
        cmd = [
            curl_bin,
            "-sS",
            "-L",
            "--max-time",
            str(timeout),
            "--connect-timeout",
            str(max(4.0, timeout / 2)),
            "--max-redirs",
            "5",
            "--max-filesize",
            "3000000",
            "-A",
            UA,
            "-H",
            "Accept: text/html,application/xhtml+xml,application/xml;q=0.9,application/json;q=0.8,*/*;q=0.7",
            "-H",
            "Accept-Language: en-US,en;q=0.9",
            "-D",
            str(headers_file),
            "-o",
            str(body_file),
            "-w",
            "%{http_code}\t%{url_effective}\t%{content_type}\t%{num_redirects}\t%{time_total}",
            url,
        ]
        proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout + 10)
        meta = parse_curl_meta(proc.stdout)
        raw_headers = (
            headers_file.read_text(encoding="iso-8859-1", errors="replace")
            if headers_file.exists()
            else ""
        )
        headers = _last_headers(raw_headers)
        body = ""
        if body_file.exists():
            body = body_file.read_bytes()[:65536].decode("utf-8", errors="replace")
        return {
            "rc": proc.returncode,
            "stderr": proc.stderr,
            "meta": meta,
            "headers": headers,
            "title": _extract_title(body),
            "body": body,
        }


def probe_url(url: str, timeout: float = 18.0, curl_bin: str = "curl") -> dict:
    parsed = urlparse(url)
    host = parsed.hostname or ""
    dns = (
        resolve_host(host)
        if host
        else {"ok": False, "addresses": [], "error": "missing host", "loopback": False}
    )
    checked_at = datetime.now(timezone.utc).isoformat(timespec="seconds")
    if dns.get("ok") and dns.get("loopback"):
        pub = public_dns_lookup(host)
        category, issue = classify(
            7,
            "Connection refused (loopback from DNS)",
            {"http_code": None},
            {},
            "",
            "",
            dns,
            host=host,
            public_dns=pub,
        )
        return {
            "url": url,
            "host": host,
            "dns": dns,
            "public_dns": pub,
            "category": category,
            "issue": issue,
            "http_code": None,
            "final_url": "",
            "content_type": "",
            "title": "",
            "server": "",
            "curl_exit": 7,
            "checked_at": checked_at,
        }

    raw = _target_metadata(url, timeout, curl_bin)
    meta, headers = raw["meta"], raw["headers"]
    category, issue = classify(
        raw["rc"],
        raw["stderr"],
        meta,
        headers,
        raw["title"],
        raw["body"],
        dns,
        host=host,
    )

    # Diagnostic extras for the two network-specific categories.
    public_dns = None
    insecure_http = None
    if category in ("dns_not_found", "local_dns_block"):
        public_dns = public_dns_lookup(host) if host else None
    if category == "tls_error":
        insecure_http = insecure_http_status(url, timeout=min(timeout, 10.0))
    if public_dns is not None or insecure_http is not None:
        category, issue = classify(
            raw["rc"],
            raw["stderr"],
            meta,
            headers,
            raw["title"],
            raw["body"],
            dns,
            host=host,
            insecure_http=insecure_http,
            public_dns=public_dns,
        )

    return {
        "url": url,
        "host": host,
        "dns": dns,
        "public_dns": public_dns,
        "category": category,
        "issue": issue,
        "http_code": meta.get("http_code"),
        "final_url": meta.get("url_effective") or "",
        "content_type": meta.get("content_type") or "",
        "title": raw["title"],
        "server": headers.get("server", ""),
        "retry_after": headers.get("retry-after", ""),
        "curl_exit": raw["rc"],
        "checked_at": checked_at,
    }


def load_status(path: Path) -> dict[str, dict]:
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


def load_registry(path: Path) -> dict[str, dict]:
    if not path.exists():
        return {}
    data = json.loads(path.read_text(encoding="utf-8"))
    return {r["url"]: r for r in data.get("bookmarks", []) if r.get("url")}


def to_cache_record(diag: dict) -> dict:
    code = diag.get("http_code")
    category = diag["category"]
    return {
        "url": diag["url"],
        "http_status": code,
        "status": STATUS_MAP.get(category, "error"),
        "error": diag.get("issue", "")[:240]
        if STATUS_MAP.get(category) in ("error", "dead", "server_error")
        else "",
        "issue_category": category,
        "issue": diag.get("issue", ""),
        "checked_at": diag.get("checked_at"),
    }


def render_report(
    diags: list[dict], records: dict[str, dict], old_status: dict[str, dict]
) -> str:
    from collections import Counter

    counts = Counter(d["category"] for d in diags)
    lines = [
        "# Bookmark Link Issues — Detailed Diagnosis",
        "",
        f"Diagnosed: **{len(diags)}** links previously marked non-OK. Each URL was re-probed "
        "server-side with a browser User-Agent and redirects followed; DNS, TLS, response "
        "headers and body/title were inspected (Cloudflare DoH used to confirm public DNS).",
        "",
        "**How to read:** `ok_on_recheck` and `local_dns_block` were checker/network false alarms;",
        "`bot_challenge`, `waf_block` and most `rate_limited` links usually open in a normal browser;",
        "`not_found_404`, `gone_410`, `removed_content`, `dns_not_found` are genuinely broken or",
        "removed URLs; `timeout`, `tls_error`, `connection_error`, `server_error_5xx` need retry",
        "or server-side fix.",
        "",
        "## Summary by specific issue",
        "",
        "| Category | Count | Meaning |",
        "|---|---:|---|",
    ]
    for cat in CATEGORY_ORDER:
        if counts.get(cat):
            lines.append(f"| `{cat}` | {counts[cat]} | {CATEGORY_LABELS[cat]} |")

    for cat in CATEGORY_ORDER:
        group = [d for d in diags if d["category"] == cat]
        if not group:
            continue
        lines += [
            "",
            f"## {CATEGORY_LABELS[cat]} (`{cat}`) — {len(group)}",
            "",
            "| Title | URL | Previous check | Specific issue |",
            "|---|---|---|---|",
        ]
        for d in sorted(group, key=lambda x: x["url"]):
            rec = records.get(d["url"], {})
            old = old_status.get(d["url"], {})
            old_label = f"{old.get('status')} ({old.get('http_status')})"
            title = (rec.get("title") or "").replace("|", "/")[:90]
            issue = d["issue"].replace("|", "/").replace("\n", " ")[:320]
            lines.append(f"| {title} | {d['url']} | {old_label} | {issue} |")
    lines.append("")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--status", type=Path, default=DEFAULT_STATUS)
    parser.add_argument("--registry", type=Path, default=DEFAULT_REGISTRY)
    parser.add_argument("--out-json", type=Path, default=DEFAULT_JSON)
    parser.add_argument("--out-md", type=Path, default=DEFAULT_MD)
    parser.add_argument("--timeout", type=float, default=18.0)
    parser.add_argument("--concurrency", type=int, default=6)
    parser.add_argument("--limit", type=int, default=None)
    parser.add_argument(
        "--only-category",
        default=None,
        help="Re-probe only URLs whose cached status is this",
    )
    parser.add_argument(
        "--update-status",
        action="store_true",
        help="Append refined results to the status cache",
    )
    args = parser.parse_args(argv)

    old_status = load_status(args.status)
    records = load_registry(args.registry)
    targets = [
        url
        for url, rec in old_status.items()
        if rec.get("status") != "ok"
        and (args.only_category is None or rec.get("status") == args.only_category)
    ]
    targets.sort()
    if args.limit is not None:
        targets = targets[: args.limit]
    print(
        f"Non-OK links: {len(targets)} | concurrency={args.concurrency} timeout={args.timeout}s"
    )

    diags: list[dict] = []
    with ThreadPoolExecutor(max_workers=max(1, args.concurrency)) as pool:
        futures = {pool.submit(probe_url, u, args.timeout): u for u in targets}
        for i, fut in enumerate(as_completed(futures), 1):
            try:
                diags.append(fut.result())
            except Exception as exc:  # noqa: BLE001
                u = futures[fut]
                diags.append(
                    {
                        "url": u,
                        "dns": {},
                        "category": "other",
                        "issue": f"diagnose error: {type(exc).__name__}: {exc}",
                        "http_code": None,
                        "final_url": "",
                        "title": "",
                        "curl_exit": None,
                        "checked_at": datetime.now(timezone.utc).isoformat(
                            timespec="seconds"
                        ),
                    }
                )
            if i % 20 == 0 or i == len(targets):
                print(f"  probed {i}/{len(targets)}")

    diags.sort(key=lambda d: (CATEGORY_ORDER.index(d["category"]), d["url"]))
    args.out_json.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "generated_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "count": len(diags),
        "diagnostics": diags,
    }
    args.out_json.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    args.out_md.write_text(render_report(diags, records, old_status), encoding="utf-8")

    if args.update_status:
        with args.status.open("a", encoding="utf-8") as fh:
            for d in diags:
                fh.write(json.dumps(to_cache_record(d), ensure_ascii=False) + "\n")
        print(f"Appended {len(diags)} refined records to {args.status}")

    from collections import Counter

    print("Categories:", dict(Counter(d["category"] for d in diags)))
    print(f"Wrote {args.out_json} and {args.out_md}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
