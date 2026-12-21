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
- **Tools research:** Graphify confirmed on GitHub (Apache-2.0, 162,964 stars, active
  2026-12-18; PyPI `graphifyy`; Claude Code skill, docs pass can use a model). Vale
  (mise 3.32.0), lychee (mise 0.24.2), markdownlint-cli2 (npm 0.25.0) available.
  Installation/config deferred to the next session.

## Open / skipped

- Track D manual review of `other` (11 repos), 36 duplicate-name groups, and 30 review
  candidates; owner must approve any unstar manifest before unstarring.
- 18 new bookmark links in `_Review` not crawled; Track C curation not started.
- Track B book rating/community audit not started.
- Tools install + smoke run (Vale, markdownlint-cli2, lychee, Graphify trial) pending.
