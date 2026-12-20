# Java Backend Bible — Design

**Date:** 2026-12-17  
**Status:** Approved for Phase 0 implementation  
**Owner:** phuochoan  
**Location:** `/home/phuochoan/Centralized Knowledge/java-backend-bible/`

## 1. Intent

Build a single, living, version-aware English knowledge base ("the Bible") for backend
development with **Java 25 LTS**, **Spring Boot 4.2**, and the surrounding production
backend ecosystem. It must replace scattered, stale, inconsistent sources with one
curated, cited, verifiable, updatable body of knowledge that can later expand from
Java/Spring backend to the wider Software Engineering field without restructuring.

The user also needs a defensible keep/archive/gap audit of:

- `/home/phuochoan/BOOKS` — 3.8 GB, 1,529 files, 261 PDF/EPUB books.
- `bookmarks_organized_v4.html` — 2,096 unique links across 307 folders.

## 2. Goals

1. Content priority: **latest official documentation and API reference first**, then
   curated books, then bookmarks/blogs/videos.
2. Teach from first principles upward: what it is, why it exists, how it works, what
   alternatives exist, when to use which, modern Java 25 / Spring Boot 4.2 features,
   deprecated/removed features, production practices, security, performance, testing.
3. Every version-specific or non-obvious claim cites a source. No uncited facts.
4. Every chapter has a verifiable state: `outline → research → draft → verified → stale`.
5. Version-aware and updateable: version matrix + coverage matrix let a version bump
   identify exactly which pages need re-verification.
6. Extensible taxonomy: volumes are domain-oriented; adding broader SE topics means
   adding volumes, not rewriting structure.
7. Reproducible retrieval: local hybrid semantic search (BM25 + embeddings + reranker)
   over the book and source excerpts, exposed through CLI and MCP.
8. Full audit ledgers for all 261 books and 2,096 bookmarks with evidence and verdicts,
   plus an archive proposal. No original file is moved or deleted until the user
   approves the specific groups.
9. Heavy batch work (GPU-class PDF parsing, transcription) can move to free cloud
   compute; the canonical knowledge stays local, portable, git-tracked Markdown.

## 3. Non-goals

- No bulk copying of copyrighted book text into the repository. Store metadata,
  excerpts with locators, notes, and links/symlinks to original files instead.
- No knowledge graph database, RAG SaaS, or always-on vector database in Phase 0/1.
- No translation: all deliverables and knowledge content are in English.
- No automatic deletion or bookmark editing without explicit approval.
- No spreading the authoring scope into non-Java/backend fields yet; those books are
  audited for quality/archive only.

## 4. Constraints

- Tech scope: Java 25 LTS, Spring Boot 4.2, Spring Framework 7.1+, backend ecosystem
  (persistence, PostgreSQL 19, Redis 8.12, MongoDB 9, Kafka, messaging, API design,
  security, testing, architecture, distributed systems, observability, JVM
  performance, build/deploy/cloud, Spring AI, engineering craft).
- Ratings/editions/versions must be verified from live sources; numbers in the
  previous blueprint are inputs, not trusted facts.
- Free tooling only. Cloud: Kaggle primary GPU batch; Google Colab/Google AI compute
  units secondary; AWS $200 credits as burst reserve; Modal optional only if a card
  is accepted.
- Uploading copyrighted books to cloud notebooks requires user confirmation.
- No destructive command on `BOOKS/` or the bookmark HTML without explicit approval.
- Context safety: work in small, scoped sessions; state lives in files
  (`meta/STATE.md`, session logs, ledger), never only in chat memory.

## 5. Approaches considered

1. **Docs-as-code vault + generated static site + qmd hybrid search (chosen).**
   Markdown + Git is canonical; Zensical builds a browsable site; qmd indexes `book/`
   and `sources/` for hybrid semantic search and exposes MCP to OpenCode.
   Traceable, diffable, updateable, portable, no lock-in. Retrieval quality matches
   a vector DB because qmd provides BM25 + embeddings + reranker + metadata filters.
2. **Obsidian/Logseq vault.** Nice graph/backlinks, but plugin lock-in and weaker
   automation/verification for a versioned reference; Markdown remains compatible
   with Obsidian anyway.
3. **Knowledge DB/RAG (Neo4j/Qdrant/SurrealDB + MCP).** Powerful semantic search and
   graph queries, but creates a second source of truth, stale index risk, and heavy
   maintenance before content exists. Can be added later as a generated index.

## 6. Architecture

```
java-backend-bible/
  README.md
  AGENTS.md                    # rules for agents working in this repo
  opencode.jsonc               # project MCP (qmd) and conventions
  zensical.toml                # site config
  .qmd/                        # qmd project config (index generated, gitignored)
  sources/                     # SOURCES (provenance)
    registry/                  # versions.yaml, official-sources.yaml, books.yaml, bookmarks.yaml
    books/                     # per-book digests/citations (no full copies), symlinks allowed
    official/                  # snapshots/extracts with URL + version + accessed date
    excerpts/                  # research packets: quoted extracts + locators
    bookmarks/                 # audit data + clean export (after approval)
  book/                        # RESULT: the living book (English Markdown)
    00-orientation/
    01-java-25-lts/
    02-spring-boot-4-2/
    ...
  audits/                      # Phase 0 reports: books, bookmarks, gaps, archive proposals
  code/                        # compile/test-verified Java 25 + Spring Boot 4.2 examples
  cloud/                       # kaggle/, colab/, aws/, modal/ job templates + runbooks
  meta/                        # style guide, schema, protocols, runbooks, STATE, sessions, ADRs
  docs/superpowers/            # design spec and implementation plans
  scripts/                     # audit/extract/crawl/verify/index/build scripts
  tests/                       # tests for scripts
```

### 6.1 Content model

Each chapter is one Markdown file with YAML frontmatter:

```yaml
id: java25.virtual-threads
title: "Virtual Threads in Java 25 LTS"
part: "01-java-25-lts"
level: middle            # junior | middle | senior | staff
status: outline          # outline | research | draft | verified | stale
verified_at: null        # ISO date when status became verified
versions: { java: "25", spring_boot: "4.2.0" }
sources: []              # { id, type: official|book|bookmark, locator, url?, page? }
prerequisites: []
related: []
tags: []
```

Mandatory body sections (adapted for depth): why it matters / mental model, how it
works deeply, modern usage and best practices, what changed or was removed, alternatives
and trade-offs, decision guide, production checklist, pitfalls, verified example,
self-check, sources, changelog.

### 6.2 Anti-hallucination workflow

1. **Research packet first** (`sources/excerpts/<topic>.md`): verbatim extracts with
   URL + version/date or book page locator. No packet, no chapter.
2. **Author only from packet**: inline citations for every version-sensitive or
   non-obvious claim; official docs rank above books above bookmarks.
3. **Independent verifier** checks each claim against the packet; flags uncited or
   drifted claims. Only then `status: verified` with `verified_at`.
4. **Executable evidence**: code examples used in chapters live in `code/` and are
   compiled/tested with the pinned toolchain (Java 25, Spring Boot 4.2.0).
5. **Freshness automation**: `scripts/verify_kb.py` checks frontmatter, citations,
   stale dates, link health; `meta/coverage-matrix.md` maps sources/versions to pages.
6. **Session discipline**: one scoped task per session; `meta/STATE.md` + session log
   + resume prompt are updated; stable IDs and paths.

### 6.3 Retrieval

- **qmd** (`@tobilu/qmd`, MIT, v2.9.0) indexes `book/` and `sources/` collections:
  BM25 FTS5 + local GGUF embeddings + LLM reranker + metadata filters; CLI and MCP
  (`qmd mcp`). Index lives in `.qmd/` and is rebuildable with `qmd update && qmd embed`.
- Agent uses `qmd search`/`qmd query`/`qmd get` or MCP; humans use Zensical search.
- If local CPU retrieval is too slow, qmd can use remote OpenAI-compatible embeddings
  (e.g. FreeLLMAPI) or `--no-rerank`; canonical source never depends on the index.

### 6.4 Books and bookmarks audit

- `scripts/audit_books.py`: inventory all PDF/EPUBs with `pdfinfo` metadata + filename
  parsing; normalize titles/editions; detect duplicates; apply documented verdicts.
- `scripts/audit_bookmarks.py`: parse Netscape HTML tree; classify topic, flag personal
  and `_Review` folders, detect duplicates; optional cached link checks.
- `scripts/check_links.py`: concurrent, cached HTTP status checker (polite, rate-limited).
- Audit outputs: machine-readable CSV/JSONL + human-readable Markdown reports and an
  archive proposal. Moving to `BOOKS/_Archive/` and replacing the bookmark HTML require
  explicit approval; `scripts/apply_archive.py` is dry-run by default.
- In-scope books require coverage sheets mapping chapters to Bible sections; gaps get
  recommendations with verified evidence (rating, edition, year, why).

### 6.5 Cloud heavy compute

- **Kaggle** primary: 30 GPU h/week (may vary), 2× T4 16 GB, ~12 h sessions, phone
  verification; private datasets (up to 200 GB) and outputs; use `Save & Run All` for
  batch. Jobs: MinerU PDF parsing, faster-whisper transcription, batch embeddings.
- **Google Colab / Google AI plan**: since 2026-09-22 paid Google AI plans include
  Colab compute units (Plus 50, Pro 200, etc.); free Colab T4 is variable and stops
  when the browser closes. Use for interactive/ad-hoc runs.
- **AWS Free Tier credits**: $100 signup + up to $100 onboarding, valid up to 6 months;
  usable for SageMaker AI/Studio and other services; verify account plan, credits,
  Region, spend limit first; single-Region constraint; budget alarms; clean up.
- **Modal Starter** (optional): $30/month free credits, recurring, requires payment
  method; good for repeatable GPU batch when card is acceptable.
- **MinerU hosted API**: free ~2,000 pages/day, ≤600 pages/file, ≤200 MB; use only for
  public docs or previews; self-host for copyrighted books.
- Every cloud job writes inputs/outputs through local `sources/` or private storage;
  cloud VMs are ephemeral workers, not the source of truth.

## 7. Phases

- **Phase 0 (this plan):** scaffold, governance/runbooks, scripts + tests, full audit
  ledgers (books, bookmarks), version/source registries, qmd + Zensical setup, cloud
  templates, book outline, state/handoff, git commit.
- **Phase 1:** Java 25 LTS + Spring Boot 4.2 vertical slice (gold-standard chapters with
  research packets, verified citations, compiled examples).
- **Phase 2+:** persistence/JPA/Hibernate 7 → PostgreSQL 19/Redis 8.12/MongoDB 9/SQL →
  Kafka 4/EDA → API design → security → testing → architecture → distributed systems →
  observability/JVM performance → build/containers/cloud → Spring AI + engineering
  craft → career. One volume chunk per session with handoff.
- **Maintenance:** run freshness checks on releases; update affected pages using the
  coverage matrix; keep changelog and decisions.

## 8. Done criteria for Phase 0

- Repo exists with branch, README, AGENTS rules, templates, style guide, protocols,
  cloud/update runbooks, STATE/session log.
- Scripts have passing tests; book inventory covers all 261 PDF/EPUBs with verdict
  states; bookmark audit covers all 2,096 entries.
- Archive proposals exist (no originals touched); gap analysis with initial
  recommendations and verification queue.
- `versions.yaml` and `official-sources.yaml` contain verified entries (with dates and
  verification status for anything pending).
- qmd installed locally with project config and a working lexical/hybrid retrieval
  smoke test; Zensical site config in place and build documented/verified if install
  succeeds.
- Cloud job templates exist; no book uploaded.
