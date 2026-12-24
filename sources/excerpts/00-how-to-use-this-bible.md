---
id: packet.00.how-to-use-this-bible
chapter: 00.how-to-use-this-bible
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", gradle: "9.9.4" }
status: complete
---

# Research Packet: How to Use This Bible

## Official and internal excerpts (accessed 2026-12-23)

- `AGENTS.md` — hard rules 1–13: source hierarchy, packet first, independent verification, latest-only, code must run, local commits, English repo files.
- `meta/authoring-protocol.md` — status lifecycle: `outline` → `research` → `draft` → `verified`; `stale` on freshness expiry; packet, code, and verification artifacts.
- `meta/frontmatter-schema.md` — required frontmatter fields and allowed statuses/levels.
- `meta/style-guide.md` — 12-section chapter structure and deeper chapter standard.
- `scripts/verify_kb.py` — checks frontmatter, status/date rules, source presence, counts in `book/index.md`, and links.
- `code/java27-overview/` — Java 27 toolchain; 10 tests, including `Java27PlatformTest` for feature 27, `HttpClient.Version.HTTP_3`, and default G1.
- Gradle 9.9.4 Java plugin documentation (https://docs.gradle.org/9.9.4/userguide/java_plugin.html), accessed 2026-12-23: wrapper and Java toolchain define compile/test runtime.


## Open questions

- None blocking. Claims about repository workflow are backed by the local files and
  gates listed above; runtime claims cite official Java/Spring documentation.
