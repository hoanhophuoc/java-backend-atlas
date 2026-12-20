import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parent.parent / "scripts"
sys.path.insert(0, str(SCRIPTS))

from apply_archive import apply_moves, plan_moves  # noqa: E402


class ApplyArchiveTests(unittest.TestCase):
    def _setup(self, tmp: Path, approved: bool):
        books = tmp / "BOOKS"
        (books / "1_Programming" / "Java").mkdir(parents=True)
        (books / "1_Programming" / "Java" / "old.pdf").write_bytes(b"%PDF-1.4 old")
        manifest = {
            "books_root": str(books),
            "archive_dir": str(books / "_Archive"),
            "approved": approved,
            "items": [{"rel_path": "1_Programming/Java/old.pdf", "reason": "test"}],
        }
        mpath = tmp / "manifest.json"
        mpath.write_text(json.dumps(manifest), encoding="utf-8")
        return books, mpath

    def test_plan_preview(self):
        with tempfile.TemporaryDirectory() as tmp:
            books, _ = self._setup(Path(tmp), approved=False)
            manifest = json.loads((Path(tmp) / "manifest.json").read_text())
            acts = plan_moves(manifest)
            self.assertEqual(len(acts), 1)
            self.assertEqual(acts[0]["action"], "move")
            self.assertTrue((books / "1_Programming/Java/old.pdf").exists())

    def test_apply_moves_and_never_overwrites(self):
        with tempfile.TemporaryDirectory() as tmp:
            books, _ = self._setup(Path(tmp), approved=True)
            manifest = json.loads((Path(tmp) / "manifest.json").read_text())
            acts = apply_moves(manifest)
            self.assertEqual(acts[0]["action"], "moved")
            self.assertFalse((books / "1_Programming/Java/old.pdf").exists())
            archived = books / "_Archive/1_Programming/Java/old.pdf"
            self.assertTrue(archived.exists())
            self.assertEqual(archived.read_bytes(), b"%PDF-1.4 old")
            # running again skips (source gone, destination exists)
            again = plan_moves(manifest)
            self.assertEqual(again[0]["action"], "skip")

    def test_rejects_traversal(self):
        with tempfile.TemporaryDirectory() as tmp:
            books, mpath = self._setup(Path(tmp), approved=True)
            manifest = json.loads(mpath.read_text())
            manifest["items"].append({"rel_path": "../outside.pdf", "reason": "bad"})
            acts = plan_moves(manifest)
            bad = [a for a in acts if "outside" in a["src"]]
            self.assertEqual(bad[0]["action"], "reject")

    def test_cli_refuses_unapproved(self):
        with tempfile.TemporaryDirectory() as tmp:
            books, mpath = self._setup(Path(tmp), approved=False)
            proc = subprocess.run(
                [
                    sys.executable,
                    str(SCRIPTS / "apply_archive.py"),
                    "--manifest",
                    str(mpath),
                    "--apply",
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(proc.returncode, 3)
            self.assertTrue((books / "1_Programming/Java/old.pdf").exists())

    def test_cli_dry_run_default(self):
        with tempfile.TemporaryDirectory() as tmp:
            books, mpath = self._setup(Path(tmp), approved=True)
            proc = subprocess.run(
                [
                    sys.executable,
                    str(SCRIPTS / "apply_archive.py"),
                    "--manifest",
                    str(mpath),
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(proc.returncode, 0)
            self.assertIn("DRY RUN", proc.stdout)
            self.assertTrue((books / "1_Programming/Java/old.pdf").exists())


if __name__ == "__main__":
    unittest.main()
