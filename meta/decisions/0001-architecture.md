# ADR 0001 — Architecture: Docs-as-Code Markdown + Git + Generated Site/Search

- **Date:** 2026-12-17
- **Status:** Accepted

## Context

We need a long-lived, version-aware, verifiable knowledge base ("Atlas") covering Java
backend development, expandable later to broader Software Engineering. Requirements:
every page sourced and updateable without duplication; no hallucinated facts; semantic
search comparable to a DB/RAG system; low lock-in; context-safe authoring by agents.

## Options

1. **Docs-as-code Markdown + Git + generated site (Zensical) + hybrid search (qmd).**
2. Obsidian/Logseq vault — good linking, but plugin lock-in and weaker automation.
3. Knowledge graph/vector DB as source of truth (Neo4j/Qdrant + MCP) — strong retrieval
   but creates a second source of truth and stale-index risk.

## Decision

Option 1. Canonical content is Markdown + YAML frontmatter in Git. Zensical builds a
navigable site with search and `llms.txt`. qmd builds a rebuildable local hybrid index
(BM25 + embeddings + LLM reranker) over `book/` and `sources/` and exposes CLI/MCP.
The index is derived and gitignored; losing it costs only a rebuild.

## Consequences

- Positive: diffable, portable, citation-friendly, zero lock-in; retrieval quality
  matches a vector DB because qmd combines lexical + semantic + rerank.
- Negative: heavy batch jobs (PDF parsing/transcription/embedding) run separately on
  free cloud GPU or locally; initial index build takes time/RAM.
- Guardrail: no second source of truth; any future graph/vector DB is generated from
  Markdown, never edited directly.
