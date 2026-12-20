import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))

from diagnose_links import (  # noqa: E402
    _extract_title,
    classify,
    parse_curl_meta,
    to_cache_record,
)

DNS_OK = {"ok": True, "addresses": ["1.2.3.4"], "error": "", "loopback": False}


def meta(code: int) -> dict:
    return {
        "http_code": code,
        "url_effective": "https://example.org/final",
        "content_type": "text/html",
        "num_redirects": 0,
        "time_total": 0.2,
    }


class DiagnoseLinksTests(unittest.TestCase):
    def test_cloudflare_challenge_is_bot_challenge(self):
        cat, _ = classify(
            0,
            "",
            meta(403),
            {"server": "cloudflare", "cf-mitigated": "challenge"},
            "Just a moment...",
            "<html>challenge-platform enable javascript and cookies</html>",
            DNS_OK,
        )
        self.assertEqual(cat, "bot_challenge")
        self.assertEqual(
            to_cache_record({"url": "https://x", "category": cat, "issue": "x"})[
                "status"
            ],
            "blocked",
        )

    def test_gitbook_401_not_found_is_removed_content(self):
        cat, _ = classify(
            0,
            "",
            meta(401),
            {"server": "envoy"},
            "Page Not Found",
            "<html>page not found</html>",
            DNS_OK,
        )
        self.assertEqual(cat, "removed_content")
        self.assertEqual(
            to_cache_record({"url": "https://x", "category": cat, "issue": "x"})[
                "status"
            ],
            "dead",
        )

    def test_local_dns_loopback_is_not_url_broken(self):
        dns = {"ok": True, "addresses": ["127.0.0.1"], "error": "", "loopback": True}
        cat, issue = classify(
            7,
            "connection refused",
            {"http_code": None},
            {},
            "",
            "",
            dns,
            host="example.org",
            public_dns={"label": "NOERROR", "addresses": ["93.184.216.34"]},
        )
        self.assertEqual(cat, "local_dns_block")
        self.assertIn("NOERROR", issue)

    def test_404_is_dead_and_parse_helpers(self):
        cat, _ = classify(0, "", meta(404), {}, "404 Not Found", "", DNS_OK)
        self.assertEqual(cat, "not_found_404")
        self.assertEqual(
            parse_curl_meta("200\thttps://a/b\ttext/html\t2\t0.5"),
            {
                "http_code": 200,
                "url_effective": "https://a/b",
                "content_type": "text/html",
                "num_redirects": 2,
                "time_total": 0.5,
            },
        )
        self.assertEqual(_extract_title("<title> A &amp; B </title>"), "A &amp; B")


if __name__ == "__main__":
    unittest.main()
