# Phase 0 Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Establish the `java-backend-bible` repository, governance, tested audit tooling, complete book/bookmark audit ledgers and archive proposals, verified source registries, local hybrid search/site setup, cloud runbooks, and an initial book outline without touching original books/bookmarks.

**Architecture:** Docs-as-code Markdown + Git as canonical source of truth; Python 3.14 stdlib scripts for deterministic audits; qmd for local hybrid retrieval; Zensical for browsing; cloud compute as ephemeral batch workers. All claims and version facts carry sources and verification dates.

**Tech Stack:** Python 3.14 stdlib + unittest, Node 26 + npm (`@tobilu/qmd` 2.9.0), `uv` (Zensical optional), git, existing pdftotext/pdfinfo/pandoc/sqlite3, Markdown/YAML.

**Spec:** `docs/superpowers/specs/2026-12-17-java-backend-bible-design.md`

## Global Constraints

- All repository content/docs in English; chat with owner in Vietnamese.
- Never move/delete files in `/home/phuochoan/BOOKS` or modify `/home/phuochoan/Centralized Knowledge/bookmarks_organized_v4.html` in Phase 0.
- Never upload book files to any cloud service in Phase 0.
- Do not install global npm/pip tools; use project-local `node_modules` / `uv` env.
- Do not rewrite or delete existing blueprint/books; reference them by path.
- Verify every command result before claiming done.

## Review Focus

- Audit counts must match reality: 261 PDF/EPUB files, 2,096 bookmark links, 2,096 unique URLs.
- Malformed bookmark HTML/folders must not crash the parser or lose links.
- Duplicate/edge filenames, missing libraries/tools (pdfinfo absent) must degrade gracefully.
- Secrets/tokens must never be written to disk.
- No generated file should overwrite source registries or original bookmarks.

---

### Task 1: Repository scaffold, governance, templates, git

**Files:**
- Create: `README.md`, `.gitignore`, `AGENTS.md`, `meta/style-guide.md`, `meta/frontmatter-schema.md`, `meta/authoring-protocol.md`, `meta/update-runbook.md`, `meta/STATE.md`, `meta/sessions/2026-12-17-phase-0.md`, `meta/decisions/0001-architecture.md`, `meta/templates/chapter.md`, `meta/templates/research-packet.md`, `meta/templates/verification.md`, `book/README.md`
- Dirs: `sources/registry`, `sources/books`, `sources/official`, `sources/excerpts`, `sources/bookmarks`, `audits/books`, `audits/bookmarks`, `audits/gaps`, `code`, `cloud/{kaggle,colab,aws,modal}`, `scripts`, `tests`, `book/*`

**Steps:**
- [ ] `git init -b phase-0-foundation` in `java-backend-bible/`.
- [ ] Write governance/docs/templates listed above.
- [ ] Verify directory tree and markdown files exist; `git status` shows expected files only.

### Task 2: Book inventory and audit script (TDD)

**Files:**
- Create: `scripts/common.py`, `scripts/audit_books.py`, `tests/test_audit_books.py`

**Interfaces:**
- `parse_book_filename(filename: str) -> dict` → `{title, authors, edition, year}`
- `inventory(root: Path) -> list[dict]` → one record per `.pdf`/`.epub` with path, format, size, pages (pdfinfo if available), fields, `in_scope`, `verdict`.
- CLI: `python3 scripts/audit_books.py --books-root /home/phuochoan/BOOKS --out sources/registry/books.json --csv sources/registry/books.csv --md audits/books/BOOKS_AUDIT.md`.
- Verdict map seeded from `BOOKS_MASTER_AUDIT_AND_BLUEPRINT.md` archive candidates (explicit list in script) plus `in_scope` classification; unknown/pending = `VERIFY`; never silently claim more than known.

**Steps:**
- [ ] Write failing tests: filename parsing (edition/year), extension filter, missing root error, 261-file inventory on real path, bookmark counts not involved.
- [ ] Run tests (fail), implement, run tests (pass).
- [ ] Run full inventory over `/home/phuochoan/BOOKS`; verify 261 records and no `.md`/code files included.

### Task 3: Bookmark parser, classifier, and link checker (TDD)

**Files:**
- Create: `scripts/audit_bookmarks.py`, `scripts/check_links.py`, `tests/test_audit_bookmarks.py`

**Interfaces:**
- `parse_bookmarks(path) -> list[dict]` with folder path, title, url, add_date; must yield 2,096 records and 2,096 unique URLs.
- Topic classification from folder path + heuristics: `java-spring`, `database`, `devops-cloud`, `architecture-cs`, `career`, `other-languages`, `learning`, `personal`, `review`, `uncategorized`.
- Link checker: concurrency ≤8, timeout 10 s, cache `sources/bookmarks/link-status.jsonl`; default dry-run/limit option; never treats 405/429 as dead.
- CLI outputs: `sources/registry/bookmarks.json`, `audits/bookmarks/BOOKMARKS_AUDIT.md`, `audits/bookmarks/archive-proposal.md`.

**Steps:**
- [ ] Write failing tests using synthetic Netscape HTML + real file count assertions.
- [ ] Implement + pass tests.
- [ ] Run audit; verify 2,096 links, folder counts, personal list separated, `_Review` counted.
- [ ] Start link check in background with cache; record partial progress in audit report (do not block on 2k network calls).

### Task 4: Archive/gap proposals and apply script

**Files:**
- Create: `scripts/apply_archive.py` (dry-run default), `audits/books/archive-proposal.md`, `audits/gaps/GAP_ANALYSIS.md`, `audits/README.md`

**Steps:**
- [ ] Generate book archive proposal from verdict map + blueprint; include evidence level and unresolved verification queue.
- [ ] Gap analysis: candidate missing topics with initial book/resource recommendations and explicit `verification: pending` where web evidence not yet checked.
- [ ] `apply_archive.py` moves only from an approved manifest, refuses target outside `_Archive`, dry-run prints plan; test with temp dirs.
- [ ] Run tests.

### Task 5: Version matrix and official source catalog

**Files:**
- Create: `sources/registry/versions.yaml`, `sources/registry/official-sources.yaml`, `scripts/verify_sources.py`, `tests/test_verify_sources.py`

**Steps:**
- [ ] Record only verified facts (Java 25 LTS/Java 27, Spring Boot 4.2.0, Spring Framework 7.1+, PostgreSQL 19, Redis 8.12.2, MongoDB 9.0.9, Zensical 0.1.6, qmd 2.9.0) with `verified_at: 2026-12-17` and source URLs; pending tool versions marked `unverified` with empty values (no guessing).
- [ ] Official catalog: canonical URLs for Java, Spring Boot/Framework/Data/Security, Hibernate, JUnit, Testcontainers, PostgreSQL, Redis, MongoDB, Kafka, Docker, Kubernetes, Gradle/Maven, Micrometer/OpenTelemetry, OWASP/Zalando API guidelines; include `verified_at` and check status script.
- [ ] Script verifies YAML schema and optionally HTTP checks URLs; tests cover invalid rows.

### Task 6: qmd setup and Zensical site config

**Files:**
- Create/Modify: `package.json`, `.qmd/index.yml`, `opencode.jsonc`, `zensical.toml`, `book/index.md`, `scripts/kb_search.sh` (wrapper)
- Modify: `.gitignore`

**Steps:**
- [ ] `npm install --save-exact @tobilu/qmd@2.9.0` locally (no `-g`); verify `npx qmd --help`.
- [ ] Configure project-local `.qmd/index.yml` collections `book` (`book/**/*.md`) and `sources` (`sources/excerpts/**/*.md`, `sources/official/**/*.md`); run `npx qmd update`; smoke test `npx qmd search "Java 25 LTS" --json`.
- [ ] Install Zensical locally with `uv` (e.g. `uv tool` is global — avoid; use `uv venv .venv` + `uv pip install zensical`); write `zensical.toml`; build site to `.site/` or verify documented command; if install fails, record blocker and keep config.
- [ ] Add project `opencode.jsonc` with qmd MCP (stdio) and verify `opencode mcp list` from repo (or document if unavailable).

### Task 7: Cloud runbooks and job templates

**Files:**
- Create: `cloud/README.md`, `cloud/kaggle/README.md`, `cloud/kaggle/book_extract.ipynb` (or `.py` + notebook), `cloud/kaggle/transcribe.py`, `cloud/kaggle/embed.py`, `cloud/colab/README.md`, `cloud/aws/README.md`, `cloud/modal/README.md`, `meta/cloud-runbook.md`

**Steps:**
- [ ] Document verified quotas/limits/dates and privacy rules; no secrets; no uploads.
- [ ] Write Kaggle scripts for MinerU extraction, faster-whisper transcription, embedding batches with configurable inputs/outputs under `/kaggle/working`.
- [ ] Note AWS checks to run before use (`aws freetier get-account-plan-state`, region, budget alarm) and single-region constraint.
- [ ] Verify Python syntax (`python3 -m py_compile`) and JSON validity of notebook.

### Task 8: Initial book outline, verification, commit

**Files:**
- Create: volume README stubs and chapter outline files with frontmatter `status: outline`; `book/README.md`; `meta/coverage-matrix.md`; `scripts/verify_kb.py`; `tests/test_verify_kb.py`
- Modify: `meta/STATE.md`, `meta/sessions/2026-12-17-phase-0.md`, `README.md`

**Steps:**
- [ ] Create full volume outline (16 volumes from design) with chapter stubs (no fake content; each says `status: outline`).
- [ ] `verify_kb.py` checks frontmatter fields, status, citations for non-outline pages, stale `verified_at`; tests pass.
- [ ] Run all tests + `verify_kb.py`; inspect audit counts; update STATE/session log; write resume prompt.
- [ ] Final `git add` + conventional commits on branch; report branch, commits, verification commands/results, skipped items/risks.
