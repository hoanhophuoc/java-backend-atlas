import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))

from audit_bookmarks import (  # noqa: E402
    build_registry,
    classify_topic,
    parse_bookmarks,
)

SAMPLE = """<!DOCTYPE NETSCAPE-Bookmark-file-1>
<DL><p>
    <DT><H3 ADD_DATE="1" PERSONAL_TOOLBAR_FOLDER="true">Bookmarks bar</H3>
    <DL><p>
        <DT><H3 ADD_DATE="2">Java &amp; Spring Boot</H3>
        <DL><p>
            <DT><A HREF="https://spring.io/projects/spring-boot" ADD_DATE="1700000000" ICON="data:image/png;base64,AAAA">Spring Boot</A>
            <DT><H3 ADD_DATE="3">Testing</H3>
            <DL><p>
                <DT><A HREF="https://junit.org/" ADD_DATE="1700000001">JUnit 5</A>
            </DL><p>
        </DL><p>
        <DT><H3 ADD_DATE="4">_Review</H3>
        <DL><p>
            <DT><A HREF="https://example.com/x" ADD_DATE="1700000002">Example &amp; Co</A>
        </DL><p>
        <DT><H3 ADD_DATE="5">Cá nhân (Life &amp; Media)</H3>
        <DL><p>
            <DT><A HREF="https://youtube.com/watch?v=1" ADD_DATE="1700000003">Music</A>
        </DL><p>
    </DL><p>
</DL><p>
"""


class BookmarkParserTests(unittest.TestCase):
    def _parse(self, html: str):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "b.html"
            p.write_text(html, encoding="utf-8")
            return parse_bookmarks(p)

    def test_folder_stack_and_root_strip(self):
        links = self._parse(SAMPLE)
        self.assertEqual(len(links), 4)
        by_url = {l["url"]: l for l in links}
        self.assertEqual(
            by_url["https://spring.io/projects/spring-boot"]["folder"],
            "Java & Spring Boot",
        )
        self.assertEqual(
            by_url["https://junit.org/"]["folder"], "Java & Spring Boot/Testing"
        )
        self.assertEqual(by_url["https://example.com/x"]["top_folder"], "_Review")
        self.assertEqual(by_url["https://youtube.com/watch?v=1"]["title"], "Music")

    def test_entities_decoded(self):
        links = self._parse(SAMPLE)
        titles = {l["title"] for l in links}
        self.assertIn("Example & Co", titles)

    def test_classify_topics(self):
        self.assertEqual(classify_topic("Java & Spring Boot"), "java-spring")
        self.assertEqual(classify_topic("_Review"), "review")
        self.assertEqual(classify_topic("Cá nhân (Life & Media)"), "personal")
        self.assertEqual(classify_topic("Unknown"), "uncategorized")

    def test_build_registry_fields(self):
        records = build_registry(self._parse(SAMPLE))
        r = next(x for x in records if x["url"] == "https://youtube.com/watch?v=1")
        self.assertTrue(r["is_personal"])
        self.assertTrue(r["is_youtube"])
        self.assertEqual(r["domain"], "youtube.com")
        r2 = next(x for x in records if x["url"] == "https://junit.org/")
        self.assertEqual(r2["subfolder"], "Testing")
        self.assertEqual(r2["topic"], "java-spring")
        self.assertEqual(r2["added"], "2023-11-14")

    def test_real_export_counts(self):
        real = Path("/home/phuochoan/Projects/Bookmark/bookmarks_organized.html")
        if not real.exists():
            self.skipTest("curated bookmark export not present")
        links = parse_bookmarks(real)
        self.assertEqual(len(links), 2109)
        self.assertEqual(len({l["url"] for l in links}), 2109)
        self.assertEqual(sum(1 for l in links if l["top_folder"] == "_Review"), 48)
        records = build_registry(links)
        self.assertEqual(sum(1 for r in records if r["is_suggested"]), 47)
        self.assertEqual(sum(1 for r in records if r["is_dead_archive"]), 0)
        self.assertEqual(sum(1 for r in records if not r["is_suggested"]), 2062)


if __name__ == "__main__":
    unittest.main()
