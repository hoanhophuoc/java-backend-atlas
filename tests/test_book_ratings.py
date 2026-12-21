import json
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
LEDGER = REPO_ROOT / "sources/registry/book-ratings.json"
BOOKS = REPO_ROOT / "sources/registry/books.json"
REPORT = REPO_ROOT / "audits/books/BOOK_RATINGS.md"


class BookRatingsLedgerTests(unittest.TestCase):
    def setUp(self):
        self.ledger = json.loads(LEDGER.read_text(encoding="utf-8"))
        self.books = json.loads(BOOKS.read_text(encoding="utf-8"))["books"]

    def test_covers_every_active_in_scope_book(self):
        in_scope = {
            b["id"]
            for b in self.books
            if b["scope"] in ("core-backend", "foundational-se")
        }
        rows = {r["id"]: r for r in self.ledger["books"]}
        self.assertEqual(set(rows), in_scope)
        self.assertEqual(self.ledger["count"], len(in_scope))
        self.assertEqual(
            self.ledger["rated_count"]
            + self.ledger["no_ratings_count"]
            + self.ledger["no_match_count"],
            len(in_scope),
        )

    def test_each_record_has_evidence_and_consistent_flags(self):
        for row in self.ledger["books"]:
            self.assertEqual(row["verified_at"], "2026-12-21")
            gr = row["goodreads"]
            if gr is None:
                self.assertEqual(row["status"], "no_match")
                self.assertIn("no_goodreads_match", row["flags"])
                self.assertTrue(row["note"])
                continue
            self.assertEqual(
                gr["url"],
                f"https://www.goodreads.com/book/show/{gr['book_id']}",
            )
            self.assertGreaterEqual(gr["average_rating"], 0.0)
            self.assertLessEqual(gr["average_rating"], 5.0)
            self.assertGreaterEqual(gr["ratings_count"], 0)
            if gr["ratings_count"] == 0:
                self.assertEqual(row["status"], "no_ratings")
                self.assertIn("no_ratings", row["flags"])
            else:
                self.assertEqual(row["status"], "rated")
                self.assertEqual(
                    "thin_sample" in row["flags"], gr["ratings_count"] < 25
                )
                self.assertEqual(
                    "below_4_0" in row["flags"], gr["average_rating"] < 4.0
                )

    def test_report_exists(self):
        text = REPORT.read_text(encoding="utf-8")
        self.assertIn("Active in-scope books covered: **104**", text)
        self.assertIn("Archive candidates proposed this pass: 0", text)


if __name__ == "__main__":
    unittest.main()
