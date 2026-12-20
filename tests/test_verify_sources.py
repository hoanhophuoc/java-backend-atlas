import sys
import unittest
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parent.parent / "scripts"
sys.path.insert(0, str(SCRIPTS))

import yaml  # noqa: E402

from verify_sources import (  # noqa: E402
    validate_sources,
    validate_versions,
)


def _versions(rows):
    return {"versions": rows}


def _sources(rows):
    return {"sources": rows}


GOOD_VERSION = {
    "key": "java",
    "name": "Java",
    "current_lts": "25",
    "verified_at": "2026-12-17",
    "source_url": "https://openjdk.org/projects/jdk/25/",
}

GOOD_SOURCE = {
    "id": "x",
    "name": "X",
    "url": "https://example.org/x",
    "topic": "java",
    "tier": 1,
    "verified_at": "2026-12-17",
    "status": "verified",
}


class ValidateVersionsTests(unittest.TestCase):
    def test_good_row(self):
        self.assertEqual(validate_versions(_versions([GOOD_VERSION])), [])

    def test_missing_key_duplicate_and_bad_date(self):
        bad = dict(GOOD_VERSION, key="")
        errors = validate_versions(_versions([bad]))
        self.assertTrue(any("missing key" in e for e in errors))
        errors = validate_versions(_versions([GOOD_VERSION, dict(GOOD_VERSION)]))
        self.assertTrue(any("duplicate" in e for e in errors))
        errors = validate_versions(
            _versions([dict(GOOD_VERSION, verified_at="2026-13-40")])
        )
        self.assertTrue(any("verified_at" in e for e in errors))

    def test_pending_row_allows_no_version(self):
        row = {
            "key": "maven",
            "name": "Maven",
            "current": None,
            "status": "unverified",
            "verified_at": None,
            "source_url": "https://maven.apache.org/",
        }
        self.assertEqual(validate_versions(_versions([row])), [])

    def test_invalid_version_format(self):
        errors = validate_versions(
            _versions([dict(GOOD_VERSION, current_lts="latest")])
        )
        self.assertTrue(any("invalid current_lts" in e for e in errors))

    def test_bad_url(self):
        errors = validate_versions(
            _versions([dict(GOOD_VERSION, source_url="ftp://x")])
        )
        self.assertTrue(any("source_url" in e for e in errors))


class ValidateSourcesTests(unittest.TestCase):
    def test_good_source(self):
        self.assertEqual(validate_sources(_sources([GOOD_SOURCE])), [])

    def test_bad_url_and_tier(self):
        errors = validate_sources(
            _sources([dict(GOOD_SOURCE, url="http://insecure.example")])
        )
        self.assertTrue(any("https" in e for e in errors))
        errors = validate_sources(_sources([dict(GOOD_SOURCE, tier=3)]))
        self.assertTrue(any("tier" in e for e in errors))

    def test_duplicate_ids(self):
        errors = validate_sources(_sources([GOOD_SOURCE, dict(GOOD_SOURCE)]))
        self.assertTrue(any("duplicate" in e for e in errors))

    def test_real_registries_are_valid(self):
        root = Path(__file__).resolve().parent.parent
        versions = yaml.safe_load(
            (root / "sources/registry/versions.yaml").read_text(encoding="utf-8")
        )
        sources = yaml.safe_load(
            (root / "sources/registry/official-sources.yaml").read_text(
                encoding="utf-8"
            )
        )
        self.assertEqual(validate_versions(versions), [])
        self.assertEqual(validate_sources(sources), [])


if __name__ == "__main__":
    unittest.main()
