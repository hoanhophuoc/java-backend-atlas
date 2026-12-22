import sys
import tempfile
import unittest
from datetime import date
from pathlib import Path

import yaml

SCRIPTS = Path(__file__).resolve().parent.parent / "scripts"
sys.path.insert(0, str(SCRIPTS))

from verify_kb import (  # noqa: E402
    affected_chapters,
    parse_frontmatter,
    validate_kb,
)

TODAY = date(2026, 12, 22)


def _versions(tmp: Path) -> Path:
    p = tmp / "versions.yaml"
    p.write_text(
        yaml.safe_dump(
            {
                "versions": [
                    {
                        "key": "java",
                        "name": "Java",
                        "current_lts": "25",
                        "verified_at": "2026-12-17",
                        "source_url": "https://openjdk.org/projects/jdk/25/",
                        "affects": ["01-java"],
                    },
                    {
                        "key": "spring-boot",
                        "name": "Spring Boot",
                        "current": "4.2.0",
                        "verified_at": "2026-12-17",
                        "source_url": "https://docs.spring.io/spring-boot/",
                        "affects": ["02-spring"],
                    },
                ]
            }
        ),
        encoding="utf-8",
    )
    return p


def _sources(tmp: Path) -> Path:
    p = tmp / "sources.yaml"
    p.write_text(
        yaml.safe_dump(
            {
                "sources": [
                    {
                        "id": "openjdk-jdk25",
                        "name": "JDK 25",
                        "url": "https://openjdk.org/projects/jdk/25/",
                        "topic": "java",
                        "tier": 1,
                        "verified_at": "2026-12-17",
                        "status": "verified",
                    }
                ]
            }
        ),
        encoding="utf-8",
    )
    return p


def _page(
    book: Path,
    rel: str,
    *,
    cid: str,
    part: str | None = None,
    chapter: int = 1,
    status: str = "outline",
    verified_at: str | None = None,
    versions: dict | None = None,
    sources: list | None = None,
    prerequisites: list | None = None,
    related: list | None = None,
    tags: list | None = None,
    level: str = "middle",
) -> Path:
    part = part or Path(rel).parent.name
    fm = {
        "id": cid,
        "title": "Test Chapter",
        "part": part,
        "chapter": chapter,
        "level": level,
        "status": status,
        "verified_at": verified_at,
        "versions": versions if versions is not None else {"java": "25"},
        "sources": sources if sources is not None else [],
        "prerequisites": prerequisites or [],
        "related": related or [],
        "tags": tags if tags is not None else ["test"],
    }
    p = book / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(
        f"---\n{yaml.safe_dump(fm, sort_keys=False).strip()}\n---\n\n# Test\n",
        encoding="utf-8",
    )
    return p


class VerifyKbTests(unittest.TestCase):
    def _run(self, book, versions, sources):
        return validate_kb(book, versions, sources, today=TODAY, max_age_days=180)

    def test_valid_kb_passes(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(
                book,
                "01-java/01-a.md",
                cid="01.a",
                status="verified",
                verified_at="2026-12-01",
                sources=["openjdk-jdk25"],
            )
            _page(
                book, "01-java/02-b.md", cid="01.b", chapter=2, prerequisites=["01.a"]
            )
            res = self._run(book, _versions(tmp), _sources(tmp))
            self.assertEqual(res["errors"], [])
            self.assertEqual(res["chapter_count"], 2)

    def test_parse_frontmatter(self):
        fm, body = parse_frontmatter("---\nid: x\n---\nbody\n")
        self.assertEqual(fm, {"id": "x"})
        self.assertEqual(body, "body\n")
        fm2, body2 = parse_frontmatter("no frontmatter")
        self.assertIsNone(fm2)
        self.assertEqual(body2, "no frontmatter")

    def test_missing_frontmatter_and_fields(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            (book / "01-java").mkdir(parents=True)
            (book / "01-java/01-bad.md").write_text(
                "# No frontmatter\n", encoding="utf-8"
            )
            _page(book, "01-java/02-two.md", cid="01.two", chapter=2)
            p = book / "01-java/02-two.md"
            p.write_text(
                p.read_text(encoding="utf-8").replace("level: middle\n", ""),
                encoding="utf-8",
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            self.assertTrue(
                any("01-bad.md" in e and "frontmatter" in e for e in errors)
            )
            self.assertTrue(
                any("02-two.md" in e and "missing field level" in e for e in errors)
            )

    def test_part_mismatch_and_bad_values(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(
                book,
                "01-java/01-a.md",
                cid="Bad ID!",
                part="wrong",
                level="wizard",
                status="published",
                versions={"rust": "1"},
                tags=["UPPER"],
                chapter=0,
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            joined = "\n".join(errors)
            self.assertIn("invalid id", joined)
            self.assertIn("!= directory", joined)
            self.assertIn("invalid level", joined)
            self.assertIn("invalid status", joined)
            self.assertIn("unknown version key", joined)
            self.assertIn("tags must be lowercase", joined)
            self.assertIn("positive integer", joined)

    def test_non_outline_requires_sources_and_valid_source_ids(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(book, "01-java/01-a.md", cid="01.a", status="draft")
            _page(
                book,
                "01-java/02-b.md",
                cid="01.b",
                chapter=2,
                status="draft",
                sources=["does-not-exist"],
            )
            _page(
                book,
                "01-java/03-c.md",
                cid="01.c",
                chapter=3,
                status="draft",
                sources=[{"id": "book-1", "type": "book", "locator": "ch. 2 p. 15"}],
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            joined = "\n".join(errors)
            self.assertIn("requires at least one source", joined)
            self.assertIn("unknown source id 'does-not-exist'", joined)
            self.assertNotIn("03-c.md", joined)

    def test_verified_at_rules(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(
                book,
                "01-java/01-a.md",
                cid="01.a",
                status="verified",
                verified_at=None,
                sources=["openjdk-jdk25"],
            )
            _page(
                book,
                "01-java/02-b.md",
                cid="01.b",
                chapter=2,
                status="outline",
                verified_at="2026-12-01",
            )
            _page(
                book,
                "01-java/03-c.md",
                cid="01.c",
                chapter=3,
                status="verified",
                verified_at="2026-12-25",
                sources=["openjdk-jdk25"],
            )
            _page(
                book,
                "01-java/04-d.md",
                cid="01.d",
                chapter=4,
                status="verified",
                verified_at="2025-01-01",
                sources=["openjdk-jdk25"],
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            joined = "\n".join(errors)
            self.assertIn("requires ISO verified_at", joined)
            self.assertIn("must be null when status is outline", joined)
            self.assertIn("in the future", joined)
            self.assertIn("older than 180 days", joined)

    def test_duplicate_ids_and_chapters(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(book, "01-java/01-a.md", cid="01.a", chapter=1)
            _page(book, "01-java/02-b.md", cid="01.a", chapter=1)
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            joined = "\n".join(errors)
            self.assertIn("duplicate id", joined)
            self.assertIn("duplicate chapter", joined)

    def test_unknown_prerequisite_or_related_ref(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(
                book,
                "01-java/01-a.md",
                cid="01.a",
                prerequisites=["99.missing"],
                related=["01.a"],
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            self.assertTrue(
                any("prerequisites references unknown chapter" in e for e in errors)
            )
            self.assertFalse(any("related" in e for e in errors))

    def test_nav_pages_ignored(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            (book / "01-java").mkdir(parents=True)
            (book / "01-java/index.md").write_text("# Index\n", encoding="utf-8")
            (book / "01-java/README.md").write_text("# Readme\n", encoding="utf-8")
            _page(book, "01-java/01-a.md", cid="01.a")
            res = self._run(book, _versions(tmp), _sources(tmp))
            self.assertEqual(res["errors"], [])
            self.assertEqual(res["chapter_count"], 1)

    def test_affected_chapters(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(book, "01-java/01-a.md", cid="01.a", versions={"java": "25"})
            _page(
                book, "02-spring/01-b.md", cid="02.b", versions={"spring-boot": "4.2.0"}
            )
            matched, affects = affected_chapters(_versions(tmp), book, "java")
            self.assertIn("01-java/01-a.md", matched)
            self.assertEqual(affects, ["01-java"])
            matched2, _ = affected_chapters(_versions(tmp), book, "java")
            self.assertEqual(len(matched2), 1)

    def test_navigation_count_mismatch(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            book = tmp / "book"
            _page(
                book,
                "01-java/01-a.md",
                cid="01.a",
                status="verified",
                verified_at="2026-12-01",
                sources=["openjdk-jdk25"],
            )
            _page(book, "01-java/02-b.md", cid="01.b", chapter=2)
            (book / "index.md").write_text(
                "5 chapters are `verified` and 81 remain `outline`.\n", encoding="utf-8"
            )
            (tmp / "README.md").write_text(
                "locally for all 115 active in-scope books.\n", encoding="utf-8"
            )
            reg = tmp / "sources/registry"
            reg.mkdir(parents=True)
            (reg / "books.json").write_text(
                '{"books": [{"scope": "core-backend"}, {"scope": "adjacent"}]}',
                encoding="utf-8",
            )
            errors = self._run(book, _versions(tmp), _sources(tmp))["errors"]
            joined = "\n".join(errors)
            self.assertIn("index.md: states 5 verified / 81 outline", joined)
            self.assertIn("README.md: states 115 active in-scope books", joined)

    def test_real_kb_is_valid(self):
        root = Path(__file__).resolve().parent.parent
        res = validate_kb(
            root / "book",
            root / "sources/registry/versions.yaml",
            root / "sources/registry/official-sources.yaml",
            today=TODAY,
        )
        self.assertEqual(res["errors"], [])
        self.assertEqual(res["chapter_count"], 86)


if __name__ == "__main__":
    unittest.main()
