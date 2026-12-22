import json
import sys
import tempfile
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(REPO_ROOT / "scripts"))

from audit_stars import (  # noqa: E402
    apply_review,
    classify_repo,
    duplicate_name_groups,
    load_subjective,
    proposals,
)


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
        r = repo(
            description="PostgreSQL database migration tool", topics=["postgresql"]
        )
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
        records = [
            repo(full_name="a/core"),
            repo(full_name="b/core"),
            repo(full_name="c/uniq"),
        ]
        groups = duplicate_name_groups(records)
        self.assertEqual(groups, {"core": ["a/core", "b/core"]})

    def test_apply_review_merges_objective_and_subjective(self):
        records = [
            repo(full_name="a/forked", fork=True, stars=10),
            repo(full_name="b/stale", stars=500, pushed_at="2024-01-01T00:00:00Z"),
            repo(full_name="c/unreviewed", stars=500, pushed_at="2024-01-01T00:00:00Z"),
            repo(full_name="d/other", stars=50),
        ]
        for r in records:
            r["category"] = classify_repo(r)
        flagged = proposals(records)
        subjective = {
            "reviewed_at": "2026-12-22",
            "repos": [
                {
                    "full_name": "a/forked",
                    "verdict": "keep",
                    "reason": "canonical repo",
                },
                {"full_name": "b/stale", "verdict": "unstar", "reason": "abandoned"},
                {"full_name": "d/other", "verdict": "keep", "reason": "reference"},
            ],
        }
        merged = apply_review(records, flagged, subjective)
        self.assertEqual(
            [x["full_name"] for x in merged["proposed_unstar"]], ["b/stale"]
        )
        self.assertEqual(
            {x["full_name"] for x in merged["keep"]}, {"a/forked", "d/other"}
        )
        self.assertEqual(
            [x["full_name"] for x in merged["unresolved"]], ["c/unreviewed"]
        )
        self.assertEqual(merged["proposed_unstar"][0]["verdict_reason"], "abandoned")
        self.assertEqual(merged["keep"][0]["reviewed_at"], "2026-12-22")

    def test_load_subjective_validates_verdict_and_reason(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "subjective.json"
            self.assertEqual(
                load_subjective(path), {"repos": [], "duplicate_groups": {}}
            )
            path.write_text(
                json.dumps(
                    {"repos": [{"full_name": "a/b", "verdict": "maybe", "reason": "x"}]}
                )
            )
            with self.assertRaises(ValueError):
                load_subjective(path)
            path.write_text(
                json.dumps(
                    {"repos": [{"full_name": "a/b", "verdict": "keep", "reason": ""}]}
                )
            )
            with self.assertRaises(ValueError):
                load_subjective(path)

    def test_committed_review_and_proposal_are_consistent(self):
        subjective = load_subjective(REPO_ROOT / "audits/stars/subjective-review.json")
        proposal = json.loads(
            (REPO_ROOT / "audits/stars/unstar-proposal.json").read_text(
                encoding="utf-8"
            )
        )
        categories = json.loads(
            (REPO_ROOT / "audits/stars/star-categories.json").read_text(
                encoding="utf-8"
            )
        )
        self.assertEqual(subjective["reviewed_at"], "2026-12-22")
        self.assertFalse(proposal["approved"])
        reviewed = {d["full_name"] for d in subjective["repos"]}
        merged = {
            x["full_name"] for x in proposal["proposed_unstar"] + proposal["keep"]
        }
        self.assertEqual(reviewed, merged)
        self.assertEqual(proposal["unresolved"], [])
        self.assertEqual(
            set(subjective["duplicate_groups"]),
            set(categories["duplicate_name_groups"]),
        )
        self.assertEqual(proposal["duplicate_groups"], subjective["duplicate_groups"])


if __name__ == "__main__":
    unittest.main()
