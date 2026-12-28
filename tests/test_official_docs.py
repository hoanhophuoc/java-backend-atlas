"""Tests for the official-docs fetch/extract/query pipeline (no network)."""

from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parent.parent / "scripts"
sys.path.insert(0, str(SCRIPTS))

import official_docs as od  # noqa: E402

FIXTURE = """<!doctype html>
<html><head><title>Spring Reference</title>
<style>body { color: red; }</style></head>
<body>
<nav><a href="/">Home</a></nav>
<header>Site header</header>
<main>
<h1>Spring Framework Reference</h1>
<p>Intro paragraph with &amp; entity and <code>@Bean</code>.</p>
<h2>Configuration</h2>
<script>alert('noise')</script>
<ul><li>First item</li><li>Second item</li></ul>
<h3>Details</h3>
<pre>line one
line two</pre>
<p>Final paragraph.</p>
</main>
<footer>Footer noise</footer>
</body></html>
"""


class HtmlToTextTests(unittest.TestCase):
    def test_extract_drops_noise_and_keeps_structure(self) -> None:
        text = od.html_to_text(FIXTURE)
        self.assertIn("# Spring Framework Reference", text)
        self.assertIn("## Configuration", text)
        self.assertIn("### Details", text)
        self.assertIn("Intro paragraph with & entity and @Bean.", text)
        self.assertIn("line one", text)
        self.assertIn("line two", text)
        self.assertNotIn("alert", text)
        self.assertNotIn("Site header", text)
        self.assertNotIn("Footer noise", text)
        self.assertNotIn("Home", text)
        self.assertNotIn("color: red", text)

    def test_sections_report_levels_and_lines(self) -> None:
        text = od.html_to_text(FIXTURE)
        sections = od.find_sections(text)
        titles = [(level, title) for _, level, title in sections]
        self.assertEqual(
            titles,
            [
                (1, "Spring Framework Reference"),
                (2, "Configuration"),
                (3, "Details"),
            ],
        )
        h1_line = sections[0][0]
        self.assertEqual(text.splitlines()[h1_line - 1], "# Spring Framework Reference")


class QueryTests(unittest.TestCase):
    TEXT = "\n".join(
        [
            "# Title",
            "first line",
            "The Bean lifecycle has phases",
            "unrelated",
            "bean scope rules",
            "last line",
        ]
    )

    def test_search_is_case_insensitive_literal_with_context(self) -> None:
        out = "\n".join(od.search_lines(self.TEXT, "bean", context=1, max_hits=5))
        self.assertIn("3| The Bean lifecycle has phases", out)
        self.assertIn("2| first line", out)
        self.assertIn("5| bean scope rules", out)
        self.assertIn("2 match(es); showing 2", out)

    def test_search_regex_and_cap(self) -> None:
        out = "\n".join(
            od.search_lines(self.TEXT, r"^bean\b", use_regex=True, max_hits=1)
        )
        self.assertIn("1 match(es); showing 1", out)
        self.assertIn("5| bean scope rules", out)

    def test_slice_lines_numbers_and_clamps(self) -> None:
        out = od.slice_lines(self.TEXT, 2, 3)
        self.assertEqual(out, "2| first line\n3| The Bean lifecycle has phases")
        self.assertEqual(od.slice_lines(self.TEXT, 99, 120), "")
        self.assertEqual(od.slice_lines(self.TEXT, 1, 999).count("\n"), 5)

    def test_clip_caps_output(self) -> None:
        self.assertEqual(od.clip("abcdef", 4).splitlines()[0], "abcd")
        self.assertIn("clipped at 4", od.clip("abcdef", 4))


class CacheTests(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        self.cache = self.root / "cache"
        self.registry = self.root / "official-sources.yaml"
        self.page = self.root / "page.html"
        self.page.write_text(FIXTURE, encoding="utf-8")
        self.registry.write_text(
            "sources:\n  - id: spring-ref\n"
            f"    url: {self.page.as_uri()}\n",
            encoding="utf-8",
        )
        self.calls = 0

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def fetcher(self, url: str) -> bytes:
        self.calls += 1
        return FIXTURE.encode("utf-8")

    def test_resolve_id_and_url(self) -> None:
        self.assertEqual(
            od.resolve_source("spring-ref", self.registry),
            ("spring-ref", self.page.as_uri()),
        )
        self.assertEqual(
            od.resolve_source("https://example.org/x", self.registry),
            (None, "https://example.org/x"),
        )
        with self.assertRaises(ValueError):
            od.resolve_source("missing-id", self.registry)

    def test_fetch_caches_and_refresh_refetches(self) -> None:
        meta = od.ensure_cached(
            "spring-ref", self.cache, self.registry, fetcher=self.fetcher
        )
        self.assertFalse(meta["cached"])
        self.assertEqual(meta["slug"], "spring-ref")
        self.assertTrue(meta["txt"].exists())
        self.assertEqual(self.calls, 1)
        text = meta["txt"].read_text(encoding="utf-8")
        self.assertIn("# Spring Framework Reference", text)

        again = od.ensure_cached(
            "spring-ref", self.cache, self.registry, fetcher=self.fetcher
        )
        self.assertTrue(again["cached"])
        self.assertEqual(self.calls, 1)

        od.ensure_cached(
            "spring-ref", self.cache, self.registry, refresh=True, fetcher=self.fetcher
        )
        self.assertEqual(self.calls, 2)

    def test_cli_search_and_read(self) -> None:
        import contextlib
        import io

        base = [
            "--cache-dir", str(self.cache),
            "--registry", str(self.registry),
        ]
        search_out = io.StringIO()
        with contextlib.redirect_stdout(search_out):
            code = od.main(base + ["search", "spring-ref", "Final paragraph"])
        self.assertEqual(code, 0)
        self.assertIn("Final paragraph.", search_out.getvalue())

        read_out = io.StringIO()
        with contextlib.redirect_stdout(read_out):
            code = od.main(base + ["read", "spring-ref", "1-2"])
        self.assertEqual(code, 0)
        self.assertIn("1| # Spring Framework Reference", read_out.getvalue())

        self.assertEqual(od.main(base + ["read", "spring-ref", "bad"]), 2)


if __name__ == "__main__":
    unittest.main()
