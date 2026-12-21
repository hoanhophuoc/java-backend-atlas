import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))

from audit_stars import classify_repo, duplicate_name_groups, proposals  # noqa: E402


def repo(**kw):
    base = {
        "full_name": "owner/name",
        "html_url": "https://github.com/owner/name",
        "description": "",
        "language": None,
        "stars": 1000,
        "created_at": "2020-01-01T00:00:00Z",
        "pushed_at": "2026-12-01T00:00:00Z",
        "archived": False,
        "fork": False,
        "topics": [],
    }
    base.update(kw)
    return base


class StarAuditTests(unittest.TestCase):
    def test_classify_java_spring(self):
        r = repo(description="Spring Boot backend toolkit", topics=["spring-boot"])
        self.assertEqual(classify_repo(r), "java-jvm-backend")

    def test_classify_ai_agents(self):
        r = repo(description="LLM agent server with MCP support", topics=["llm"])
        self.assertEqual(classify_repo(r), "ai-ml")

    def test_classify_language_fallback(self):
        r = repo(description="", language="Go")
        self.assertEqual(classify_repo(r), "go")

    def test_scores_best_category(self):
        r = repo(description="PostgreSQL database migration tool", topics=["postgresql"])
        self.assertIn(classify_repo(r), {"databases-data", "dev-tools-cli"})

    def test_proposals_flag_fork_and_low_star(self):
        records = [
            repo(full_name="a/forked", fork=True, stars=10),
            repo(full_name="b/old", stars=10, created_at="2020-01-01T00:00:00Z"),
            repo(full_name="c/new", stars=10, created_at="2026-06-01T00:00:00Z"),
            repo(full_name="d/fine", stars=5000),
        ]
        flagged = proposals(records)
        names = {x["full_name"]: x["action"] for x in flagged}
        self.assertEqual(names["a/forked"], "recommend_unstar")
        self.assertEqual(names["b/old"], "recommend_unstar")
        self.assertNotIn("c/new", names)
        self.assertNotIn("d/fine", names)

    def test_duplicate_name_groups(self):
        records = [repo(full_name="a/core"), repo(full_name="b/core"), repo(full_name="c/uniq")]
        groups = duplicate_name_groups(records)
        self.assertEqual(groups, {"core": ["a/core", "b/core"]})


if __name__ == "__main__":
    unittest.main()
