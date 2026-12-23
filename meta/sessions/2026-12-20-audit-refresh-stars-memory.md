# Session 2026-12-20 — Track A refresh, Track D stars audit, Track F memory

## Done

- **Git baseline:** repo had no commits; created branch `phase-0-foundation`, committed
  baseline (`161637d`), then Track A (`23d8f44`). No push.
- **Track A — versions:** re-verified from primary sources (2026-12-20):
  Java 27 GA is JDK 27.0.1.1 (`https://jdk.java.net/27/`); Spring Boot 4.2.1;
  Spring Framework 7.1.1; Spring Data JPA 4.2.1; Spring Security 7.2.1;
  Spring Kafka 4.2.1; Spring AI 2.1.1 (Maven Central metadata). Gradle 9.9.4 unchanged.
  Verified chapters still target Boot 4.2.0 / Framework 7.1.0 and need a 4.2.1 refresh.
- **Track A — bookmarks:** old `/home/phuochoan/Downloads/Bookmark/` no longer exists.
  Canonical source is now `/home/phuochoan/Projects/Bookmark/bookmarks.html` (latest
  Chrome export 2026-12-20, 2,112 anchors; dated copy `bookmarks_12_20_26.html`).
  Updated `scripts/audit_bookmarks.py`, tests, `audits/README.md`,
  `audits/gaps/GAP_ANALYSIS.md`, `meta/STATE.md`, `AGENTS.md`. Regenerated registry:
  2,112 anchors = 2,047 categorized + 47 `_Review/Suggested` + 18 new `_Review` items;
  237 folders; 253 YouTube and 217 GitHub links. Link-health cache still covers the
  earlier 2,094-anchor export.
- **Track D — GitHub stars (first pass, read-only):** downloaded all 2,381 starred repos
  to local `sources/stars/starred.json` (gitignored). Added `scripts/audit_stars.py` +
  6 tests. Outputs: `audits/stars/STARS_AUDIT.md`, 21 category lists under
  `audits/stars/categories/`, `audits/stars/star-categories.json`,
  `audits/stars/unstar-proposal.json` / `.md`, and `meta/star-guidelines.md`.
  Objective flags: 4 `recommend_unstar` (forks), 30 `review` (9 archived + stale > 2y),
  36 duplicate-name groups. No GitHub state changed.
- **Track F — memory:** installed Basic Memory 0.18.5 (`uv tool install basic-memory`),
  project `central` at `~/.agents/memory` with `user-preferences.md`,
  `java-spring-hub.md`, `tooling.md`; default project configured in
  `~/.basic-memory/config.json`; MCP server added to OpenCode
  (`~/.config/opencode/opencode.jsonc`), Codex (`~/.codex/config.toml`) and Freebuff
  (`~/.agents/mcp.json`). Appended a shared "Personal knowledge hub" section to
  `~/.agents/AGENTS.md` (Codex/Freebuff) and `~/.config/opencode/AGENTS.md`. Backups
  `*.bak-2026-12-20`. Verified MCP server starts and CLI search returns notes.
- **Tools installed + smoke-tested:** Vale 3.32.0 and lychee 0.24.2 via mise (global
  config); markdownlint-cli2 0.25.0 added as devDependency. Configs: `.vale.ini` +
  `.vale/styles/config/vocabularies/Bible/accept.txt` (Vale.Terms off, technical
  vocabulary added), `.markdownlint-cli2.jsonc` (MD013/MD033/MD060 off, MD025
  front-matter title ignored), `lychee.toml`. Smoke checks passed on
  `book/01-java-25-lts/01-java-25-overview.md` (Vale 0 errors, markdownlint 0 issues)
  and `book/00-orientation/README.md` (lychee 5/5 links OK, Vale clean).
  Graphify CLI installed via `uv tool install graphifyy` (also `graphify-mcp`); code
  trial on a 7-file copy of `code/java27-overview/src` produced 51 nodes / 66 edges
  in `graph.json` with no LLM; Markdown/PDF semantic extraction needs a configured
  model backend (Gemini/OpenAI/Claude/DeepSeek/Ollama) or the `/graphify` skill flow.
  Trial artifacts stayed in /tmp and were deleted; repo untouched.

## Open / skipped

- Track D manual review of `other` (11 repos), 36 duplicate-name groups, and 30 review
  candidates; owner must approve any unstar manifest before unstarring.
- 18 new bookmark links in `_Review` not crawled; Track C curation not started.
- Track B book rating/community audit not started.

## Post-session follow-up (same day): library registry reconciliation

- Extended `scripts/audit_books.py` with `inventory_archive()` and an
  `--archived-out` registry. Regenerated `sources/registry/books.json` / `books.csv`
  for the **177 active** books and wrote `sources/registry/books-archived.json` for
  the **87 archived** books (45 `_Archive/off-stack` + 42 historic).
- Updated `tests/test_audit_books.py` (177 active, 87 archived, 45 off-stack, 2 new
  titles present), `audits/books/BOOKS_AUDIT.md`, `archive-proposal.md`,
  `archive-applied.md`, `BOOK_COVERAGE.md` (104 active in-scope), `audits/gaps/GAP_ANALYSIS.md`,
  `audits/README.md`, and `meta/STATE.md`.
- All gates pass after the fix: verify_kb, verify_sources, unittest (all), zensical.
- Full-repo Vale/markdownlint/lychee sweep and a docs-level Graphify run (needs a model
  backend choice) are pending.
