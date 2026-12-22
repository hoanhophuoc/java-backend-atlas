---
id: 13.rag-and-vector-stores
title: RAG and Vector Stores
part: 13-spring-ai
chapter: 3
level: senior
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  spring-ai: 2.1.1
  postgresql: '19.0'
sources: []
prerequisites: []
related: []
tags:
- spring-ai
- rag
---

# RAG and Vector Stores

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** LLMs don't know private/current data; RAG grounds answers in retrieved context but fails on bad chunking, embeddings, retrieval, or prompt injection.
- **Mental model:** ingest (load → split → embed → store) + query (embed question → retrieve/filter/rerank → build prompt → generate/cite) with evaluation/observability.
- **Learning outcomes:** design ingestion/chunking; use embeddings/vector stores; implement retrieval/filtering/reranking; build RAG advisors; evaluate/guard against injection.
- **Prerequisites / artifact:** chapter 01–02, Spring/JPA; lab with document ingestion into a vector store (PGVector/Testcontainers or in-memory) and RAG query tests.

## 2. How it works (deep dive)

- RAG concepts: retrieval vs fine-tuning, grounding/citations, knowledge freshness/updates/deletes, multi-tenant knowledge isolation.
- Ingestion pipeline: document readers (PDF/HTML/Markdown/DB), metadata, cleaning, chunking strategies (fixed/recursive/semantic/token-aware/overlap), parent-child chunks, dedup/versioning.
- Embeddings: models/dimensions/cost/locality, normalization, batching, caching, model changes/reindexing, similarity metrics (cosine/dot/L2), embedding drift.
- Vector stores: pgvector/PostgreSQL, Redis, Elasticsearch/OpenSearch, Neo4j, Pinecone/managed; schema/index (HNSW/IVF), filters/metadata, hybrid search (BM25+vector), freshness, backup/scale.
- Retrieval: top-k/thresholds, query rewriting/expansion, metadata filtering, hybrid search/reranking (cross-encoder/LLM), diversity, context window/token budget.
- Prompt/answer: context formatting/citations, system instructions, refusal when context insufficient, hallucination controls, source tracking.
- Spring AI: `Document`/`DocumentReader`/`TokenTextSplitter`, `VectorStore`/`SearchRequest`, `EmbeddingModel`, `QuestionAnswerAdvisor`/`RetrievalAugmentationAdvisor`, vector store starters, metadata filters, observation.
- Security/privacy: access control per document/tenant, prompt injection from retrieved content, data leakage in embeddings/logs, PII, deletion/retention/GDPR.
- Evaluation: retrieval metrics (recall/precision/MRR), answer groundedness/faithfulness, eval datasets, manual review, regression tests; observability for retrieval traces/tokens.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-ai=2.0.x)

- **Version-pinned setup:** Boot 4.2.1, Spring AI 2.0.x, PostgreSQL 19 + pgvector via Testcontainers or in-memory/SimpleVectorStore for tests; Java 25.
- **Guided labs:** ingest docs with splitter/metadata into pgvector; filtered retrieval; QuestionAnswerAdvisor/RAG advisor with citations; injection/tenant-isolation test; eval set with retrieval/answer assertions.
- **Best practices:** chunk by semantics/metadata; test retrieval separately from generation; isolate tenants; cite sources; limit context tokens; reindex on embedding model change; evaluate regression set.
- **Code module (planned):** `code/java-rag-vector/` — not written.

## 4. What changed, deprecated, or removed

- Spring AI 2.0 vector store/document/advisor API changes, Boot 4.2 auto-config, pgvector/image versions; verify docs.
- Deprecated readers/splitters/advisor names and embedding model changes; verify current Spring AI docs.
- Jackson 3 metadata serialization and PostgreSQL vector extension version notes.

## 5. Alternatives and trade-offs

- **RAG vs fine-tuning:** RAG updates knowledge/citations cheaper/faster; fine-tuning shapes behavior/style but costly/slower to update.
- **pgvector vs dedicated vector DB:** pgvector keeps ops/data together/transactions; dedicated DB scales vector search/features at extra ops/cost.
- **Dense vs hybrid search:** dense embeddings capture semantics; BM25/keyword catches exact terms; hybrid improves recall at complexity.
- **Fixed vs semantic/parent-child chunking:** fixed is simple; semantic/parent improves context but costs processing/complexity.
- **In-memory vector store vs persistent:** in-memory fits tests/prototypes; production needs persistence/security/scale.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Private/current knowledge Q&A | RAG + citations + access filters | Relying on model memory |
| Existing PostgreSQL | pgvector + metadata indexes | Extra DB without need |
| Exact IDs/codes + semantics | Hybrid search/filters | Vector-only retrieval |
| Multi-tenant documents | Tenant-filtered retrieval + ACL tests | Global index unfiltered |
| Retrieved content untrusted | Injection defenses/prompt structure + output checks | Blindly trusting retrieved text |

## 7. Production checklist

- [ ] Ingestion/chunking/metadata/versioning/reindex plan documented.
- [ ] Retrieval filtering/ACL/tenant isolation enforced and tested.
- [ ] Context token budget/citations/refusal behavior defined.
- [ ] Prompt injection/data leakage/retention/PII controls applied.
- [ ] Retrieval/answer evaluation set and observability/cost tracking in place.

## 8. Pitfalls

1. **Bad chunking** — chunks missing context/too large; tune splitter/overlap/metadata and evaluate.
2. **No access filtering** — retrieval leaks other tenants' docs; filter before prompt.
3. **Ignoring retrieval quality** — blaming LLM when retrieval misses; measure recall/precision.
4. **Prompt injection via documents** — retrieved text manipulates model; delimit/validate/instruction-harden.
5. **Embedding model change without reindex** — garbage similarity; version/reindex embeddings.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** pgvector/Testcontainers ingestion, chunk retrieval/filter test, RAG advisor with citations, tenant isolation/injection test, small eval dataset with retrieval assertions.
- **Evidence required at verification:** Gradle test output, retrieval assertions, and Spring AI/pgvector official docs.

## 10. Self-check

1. What are the stages of a RAG pipeline, and where do failures occur?
2. How do chunking and embeddings affect retrieval quality?
3. When do you use vector, keyword, or hybrid retrieval?
4. How do you secure RAG across tenants and untrusted documents?

## 11. Sources

- **Target official sources:** Spring AI 2.0 RAG/vector store/ETL docs, pgvector README, PostgreSQL 19 docs, OWASP LLM Top 10 (prompt injection/sensitive info).
- **Volume books:** AI Engineering; Building LLM Powered Applications; Spring AI in Action.
- **Packet plan:** create `sources/excerpts/13-rag-and-vector-stores.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
