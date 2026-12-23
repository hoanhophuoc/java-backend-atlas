# Java Backend Bible

A living, version-aware, source-cited English knowledge base for backend development
with **Java 25 LTS** and **Spring Boot 4.2**, designed to grow into a wider Software
Engineering reference without restructuring.

> Canonical form: Markdown + Git. Generated outputs: static site (Zensical) and
> hybrid search index (qmd). No second source of truth.

## What lives here

| Path | Purpose |
|---|---|
| `book/` | The Bible itself (result). Volumes -> chapters. English Markdown. |
| `sources/` | Provenance: version matrix, official-source catalog, book/bookmark registries, research packets, excerpts. |
| `audits/` | Audit reports and proposals (books, bookmarks, gaps, archive). |
| `code/` | Compile/test-verified Java 25 + Spring Boot 4.2 examples. |
| `cloud/` | Free cloud compute job templates and runbooks (Kaggle, Colab, AWS, Modal). |
| `meta/` | Rules: style guide, frontmatter schema, authoring protocol, update runbook, STATE, session logs, ADRs. |
| `scripts/` | Deterministic tooling: audits, verification, indexing, building. |
| `tests/` | Tests for scripts. |
| `docs/superpowers/` | Design spec and implementation plans. |

## Getting started

```bash
# Verify the knowledge base and run script tests
python3 scripts/verify_kb.py
python3 -m unittest discover -s tests -v

# Hybrid search over book/ and sources/ (qmd, project-local install)
npm install
npx qmd update && npx qmd embed      # index (generated, gitignored)
npx qmd search "virtual threads"
npx qmd query "how do virtual threads behave with synchronized blocks"

# Static site (Zensical, project-local venv)
uv venv .venv && uv pip install --python .venv/bin/python zensical
.venv/bin/zensical build
```

## Rules of engagement

Read `AGENTS.md` before editing. Non-negotiables:

- Every version-sensitive or non-obvious claim cites a source.
- Official docs > curated books > bookmarks/blogs/videos.
- A chapter reaches `status: verified` only after an independent verifier checks every
  claim against the research packet.
- Original books in `/home/phuochoan/BOOKS` and the original bookmark HTML are
  **read-only**. Archive changes happen only through an approved manifest.
- All repository content is English.

## Current phase

Phase 0 (foundation) complete. Book verdicts re-verified against live sources
(`audits/books/BOOK_VERIFICATION.md`), coverage sheet added, and book text extracted
locally for all 104 active in-scope books. Phase 1 is in progress: thirteen chapters are
verified with runnable code (`code/java25-overview/`, `code/java-language-features/`,
`code/java-virtual-threads/`, `code/java-structured-concurrency/`,
`code/java-collections-streams/`, `code/java-jvm-memory-and-gc/`,
`code/java-jvm-performance-profiling/`, `code/spring-boot-4-2-overview/`,
`code/java-ioc-container-and-beans/`, `code/java-auto-configuration-and-starters/`,
`code/java-web-mvc-and-rest/`, `code/java-configuration-and-profiles/`, and
`code/java-spring-boot-test-slices/`);
73 chapters remain `outline`. See `meta/STATE.md`
for live status and `meta/sessions/NEXT-SESSION.md` for the next resume prompt.
