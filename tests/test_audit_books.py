import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))

from common import normalize_title, parse_book_filename  # noqa: E402
from audit_books import (  # noqa: E402
    apply_verdict,
    classify_scope,
    inventory,
    inventory_archive,
    load_verdicts,
)

REAL_BOOKS = Path("/home/phuochoan/BOOKS")


class ParseBookFilenameTests(unittest.TestCase):
    def test_title_subtitle_author_edition_year(self):
        r = parse_book_filename(
            "Core Java, Volume I - Fundamentals - Cay S. Horstmann - 14th Edition (2026).pdf"
        )
        self.assertEqual(r["title"], "Core Java, Volume I")
        self.assertEqual(r["subtitle"], "Fundamentals")
        self.assertEqual(r["authors"], ["Cay S. Horstmann"])
        self.assertEqual(r["edition"], "14th")
        self.assertEqual(r["year"], 2026)
        self.assertEqual(r["format"], "pdf")

    def test_title_author_edition_year(self):
        r = parse_book_filename(
            "Effective Java - Joshua Bloch - 3rd Edition (2018).pdf"
        )
        self.assertEqual(r["title"], "Effective Java")
        self.assertEqual(r["authors"], ["Joshua Bloch"])
        self.assertEqual(r["edition"], "3rd")
        self.assertEqual(r["year"], 2018)

    def test_anniversary_edition(self):
        r = parse_book_filename(
            "The Pragmatic Programmer - Your Journey to Mastery - Dave Thomas, Andy Hunt - 20th Anniversary Edition (2020).pdf"
        )
        self.assertEqual(r["title"], "The Pragmatic Programmer")
        self.assertEqual(r["subtitle"], "Your Journey to Mastery")
        self.assertEqual(r["authors"], ["Dave Thomas", "Andy Hunt"])
        self.assertEqual(r["edition"], "20th")
        self.assertEqual(r["year"], 2020)

    def test_global_edition(self):
        r = parse_book_filename(
            "Computer Systems - A Programmer's Perspective - Randal E. Bryant, David R. O'Hallaron - 3rd Global Edition (2016).pdf"
        )
        self.assertEqual(r["edition"], "3rd")
        self.assertEqual(r["authors"], ["Randal E. Bryant", "David R. O'Hallaron"])

    def test_no_edition_year_author(self):
        r = parse_book_filename(
            "Java Concurrency in Practice - Brian Goetz, Tim Peierls, Joshua Bloch, Joseph Bowbeer, David Holmes, Doug Lea (2006).pdf"
        )
        self.assertEqual(r["title"], "Java Concurrency in Practice")
        self.assertIsNone(r["edition"])
        self.assertEqual(r["year"], 2006)
        self.assertEqual(len(r["authors"]), 6)

    def test_epub(self):
        r = parse_book_filename(
            "Refactoring - Improving the Design of Existing Code - Martin Fowler - 2nd Edition (2019).epub"
        )
        self.assertEqual(r["format"], "epub")
        self.assertEqual(r["authors"], ["Martin Fowler"])
        self.assertEqual(r["edition"], "2nd")

    def test_minimal_no_metadata(self):
        r = parse_book_filename("Prompting Best Practices.pdf")
        self.assertEqual(r["title"], "Prompting Best Practices")
        self.assertEqual(r["authors"], [])
        self.assertIsNone(r["year"])
        self.assertIsNone(r["edition"])

    def test_two_part_author(self):
        r = parse_book_filename("API Design Patterns - JJ Geewax (2021).pdf")
        self.assertEqual(r["title"], "API Design Patterns")
        self.assertEqual(r["authors"], ["JJ Geewax"])
        self.assertEqual(r["year"], 2021)

    def test_two_part_subtitle_not_author(self):
        r = parse_book_filename(
            "IELTS 21 Academic - Student's Book with Answers (2026).pdf"
        )
        self.assertEqual(r["title"], "IELTS 21 Academic")
        self.assertEqual(r["authors"], [])
        self.assertEqual(r["subtitle"], "Student's Book with Answers")

    def test_normalize_title(self):
        self.assertEqual(
            normalize_title("Java: A Beginner's Guide!"), "java a beginner s guide"
        )


class ScopeAndVerdictTests(unittest.TestCase):
    def test_scopes(self):
        self.assertEqual(
            classify_scope("1_Programming/Java/Core-and-Idioms/X.pdf"), "core-backend"
        )
        self.assertEqual(
            classify_scope("2_CS-Fundamentals/Operating-Systems/X.pdf"),
            "foundational-se",
        )
        self.assertEqual(classify_scope("1_Programming/Go/X.pdf"), "adjacent")
        self.assertEqual(classify_scope("8_Non-Technical/X.pdf"), "personal")

    def test_archive_candidate_rule(self):
        rules = load_verdicts()
        path = "1_Programming/Java/Core-and-Idioms/Java - A Beginner's Guide - Herbert Schildt - 9th Edition (2022).pdf"
        verdict, reason, basis = apply_verdict(path, "core-backend", rules)
        self.assertEqual(verdict, "ARCHIVE_CANDIDATE")
        self.assertEqual(basis, "verified-2026-12-17")
        self.assertIn("Superseded", reason)

    def test_defaults(self):
        verdict, _, basis = apply_verdict(
            "1_Programming/Java/Core-and-Idioms/Effective Java.pdf", "core-backend", []
        )
        self.assertEqual(verdict, "KEEP")
        self.assertEqual(basis, "default")
        verdict, _, _ = apply_verdict("8_Non-Technical/Fiction/X.pdf", "personal", [])
        self.assertEqual(verdict, "PRESERVE")


class InventoryTests(unittest.TestCase):
    def test_missing_root_raises(self):
        with self.assertRaises(FileNotFoundError):
            inventory(Path("/nonexistent/books-root-xyz"), [])

    def test_temp_inventory_filters_extensions(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "Java").mkdir()
            (
                root / "Java" / "Effective Java - Joshua Bloch - 3rd Edition (2018).pdf"
            ).write_bytes(b"%PDF")
            (root / "Java" / "notes.md").write_text("ignore me")
            (root / "Java" / "cover.jpg").write_bytes(b"x")
            records = inventory(root, [], read_pages=False)
            self.assertEqual(len(records), 1)
            self.assertEqual(records[0]["title"], "Effective Java")
            self.assertEqual(records[0]["scope"], "adjacent")

    def test_temp_inventory_skips_archive_dir(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            active = root / "Java"
            archive = root / "_Archive" / "Java"
            active.mkdir(parents=True)
            archive.mkdir(parents=True)
            (
                active / "Effective Java - Joshua Bloch - 3rd Edition (2018).pdf"
            ).write_bytes(b"%PDF")
            (archive / "Old Java - Someone - 1st Edition (2000).pdf").write_bytes(
                b"%PDF"
            )
            records = inventory(root, [], read_pages=False)
            self.assertEqual(
                [r["rel_path"] for r in records],
                ["Java/Effective Java - Joshua Bloch - 3rd Edition (2018).pdf"],
            )

    @unittest.skipUnless(REAL_BOOKS.exists(), "real BOOKS library not present")
    def test_real_library_counts_active_books(self):
        records = inventory(REAL_BOOKS, load_verdicts(), read_pages=False)
        self.assertEqual(len(records), 177)
        archived = inventory_archive(REAL_BOOKS)
        self.assertEqual(len(archived), 87)
        self.assertEqual(sum(1 for r in archived if r["archive_group"] == "off-stack"), 45)
        titles = {r["title"] for r in records}
        self.assertIn("Structure and Interpretation of Computer Programs", titles)
        self.assertIn("Computer Architecture", titles)
        compilers = [
            r
            for r in records
            if r["rel_path"].startswith("2_CS-Fundamentals/Compilers/")
        ]
        self.assertEqual(len(compilers), 2)
        self.assertTrue(all(r["scope"] == "foundational-se" for r in compilers))
        self.assertEqual(sum(1 for r in records if r["format"] == "epub"), 7)
        self.assertTrue(all(r["rel_path"].endswith((".pdf", ".epub")) for r in records))
        self.assertFalse(any(r["rel_path"].startswith("_Archive/") for r in records))
        self.assertTrue(
            all(r["verdict"] == "PRESERVE" for r in records if r["scope"] == "personal")
        )


if __name__ == "__main__":
    unittest.main()
