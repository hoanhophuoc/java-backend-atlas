import sys
import tempfile
import threading
import unittest
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))

from check_links import classify_http_status, check_url, load_cache, run_check  # noqa: E402


class _Handler(BaseHTTPRequestHandler):
    def do_HEAD(self):  # noqa: N802
        if self.path == "/ok":
            self.send_response(200)
            self.end_headers()
        elif self.path == "/missing":
            self.send_response(404)
            self.end_headers()
        elif self.path == "/nohead":
            self.send_response(405)
            self.end_headers()
        elif self.path == "/blocked":
            self.send_response(403)
            self.end_headers()
        else:
            self.send_response(500)
            self.end_headers()

    def do_GET(self):  # noqa: N802
        if self.path == "/nohead":
            self.send_response(200)
            self.end_headers()
            self.wfile.write(b"ok")
        elif self.path == "/missing":
            self.send_response(404)
            self.end_headers()
        elif self.path == "/blocked":
            self.send_response(403)
            self.end_headers()
        else:
            self.send_response(500)
            self.end_headers()

    def log_message(self, *args):
        pass


class LinkCheckerTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.server = HTTPServer(("127.0.0.1", 0), _Handler)
        cls.port = cls.server.server_address[1]
        cls.thread = threading.Thread(target=cls.server.serve_forever, daemon=True)
        cls.thread.start()
        cls.base = f"http://127.0.0.1:{cls.port}"

    @classmethod
    def tearDownClass(cls):
        cls.server.shutdown()
        cls.server.server_close()

    def test_classify_status(self):
        self.assertEqual(classify_http_status(200), "ok")
        self.assertEqual(classify_http_status(301), "ok")
        self.assertEqual(classify_http_status(404), "dead")
        self.assertEqual(classify_http_status(410), "dead")
        self.assertEqual(classify_http_status(403), "blocked")
        self.assertEqual(classify_http_status(429), "blocked")
        self.assertEqual(classify_http_status(503), "server_error")
        self.assertEqual(classify_http_status(None), "error")

    def test_check_ok(self):
        rec = check_url(self.base + "/ok", timeout=3)
        self.assertEqual(rec["status"], "ok")
        self.assertEqual(rec["http_status"], 200)

    def test_check_dead(self):
        rec = check_url(self.base + "/missing", timeout=3)
        self.assertEqual(rec["status"], "dead")

    def test_head_fallback_to_get(self):
        rec = check_url(self.base + "/nohead", timeout=3)
        self.assertEqual(rec["status"], "ok")

    def test_non_http_skipped(self):
        rec = check_url("mailto:someone@example.com")
        self.assertEqual(rec["status"], "skipped")

    def test_cache_and_dedupe(self):
        with tempfile.TemporaryDirectory() as tmp:
            cache = Path(tmp) / "status.jsonl"
            first = run_check([self.base + "/ok"], cache, timeout=3)
            self.assertEqual(len(first), 1)
            self.assertTrue(cache.exists())
            second = run_check([self.base + "/ok"], cache, timeout=3)
            self.assertEqual(second, [])
            self.assertIn(self.base + "/ok", load_cache(cache))


if __name__ == "__main__":
    unittest.main()
