---
chapter: 13.rag-and-vector-stores
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: RAG and Vector Stores

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | DocumentReader → TokenTextSplitter → VectorStore ETL; splitter builder methods | Spring AI ETL Pipeline | yes | `withChunkSize`, `withChunkOverlap`, `withMinChunkSizeChars`, `withMinChunkLengthToEmbed`, `withMaxNumChunks`, `withKeepSeparator` confirmed; overlap constraint 0 ≤ overlap < chunkSize. |
| 2 | `SearchRequest` top-K/threshold/filter, `FilterExpressionBuilder.eq`, text filter expression | Spring AI PGvector / RAG docs | yes | Both programmatic DSL and text filter forms confirmed. |
| 3 | `RetrievalAugmentationAdvisor` builder with retriever, post-processors, `ContextualQueryAugmenter.allowEmptyContext(false)` | Spring AI RAG reference and builder API | yes with nuance | `allowEmptyContext(false)` is the default; the chapter and packet now state that it is set explicitly as policy. `documentPostProcessors` accepts varargs and list. |
| 4 | `RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT` is response metadata for used documents | Spring AI evaluators example and source | yes | Constant `rag_document_context`; copied from request context to response metadata in `after()`. |
| 5 | pgvector types/operators/indexes; Spring AI PgVectorStore uses extension; PostgreSQL 19 | pgvector README, Spring AI PGvector docs, PostgreSQL 19 docs | yes with caveat | pgvector declares Postgres 15+ and references PostgreSQL 19 package paths; no separate 19 compatibility matrix. PGvector requires `vector`, `hstore`, `uuid-ossp`; HNSW on `vector` supports up to 2000 dimensions. |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1, Spring AI 2.1.1, PostgreSQL 19.0.
- [x] No legacy RAG API is used; current `RetrievalAugmentationAdvisor` and `VectorStoreDocumentRetriever` APIs only.
- [x] pgvector limitations and extension requirements are stated rather than assumed.

## Code checks

- [x] Snippets correspond to `rag/KnowledgeBase.java`, `rag/RagService.java`, `rag/PromptInjectionFilter.java`, and `config/AiConfiguration.java`.
- [x] `RagVectorStoreTest` (8 tests) covers splitting metadata, overlap validation, tenant filtering, DSL/text filters, injection filtering, RAG prompt augmentation, injected exclusion, and empty-context refusal.
- [x] `./gradlew --no-daemon clean test build` — 52 tests, 0 failures.

## Findings

1. [blocking, applied] The cited RAG URL `https://docs.spring.io/spring-ai/reference/rag/index.html` returns 404. Updated the official source registry, packet, and chapter to `https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html`.
2. [minor, applied] Added pgvector extension requirements (`vector`, `hstore`, `uuid-ossp`), HNSW 2000-dimension note, and the PostgreSQL 19 support caveat to the packet and chapter.
3. [minor, applied] Clarified that `allowEmptyContext(false)` is the default and is set explicitly as policy; evaluation testing source note also updated in chapter 05.

## Verdict

pass after URL correction — all five claim groups match Spring AI and pgvector documentation; the broken RAG URL was fixed and the lab passes 52 tests.
