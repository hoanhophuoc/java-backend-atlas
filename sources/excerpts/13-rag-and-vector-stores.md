---
id: packet.13.rag-and-vector-stores
chapter: 13.rag-and-vector-stores
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", spring-ai: "2.1.1", postgresql: "19.0" }
status: complete
---

# Research Packet: RAG and Vector Stores

## Official excerpts (accessed 2026-12-26)

- Spring AI: Retrieval Augmented Generation — https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
  - RAG builds an augmented prompt from retrieved documents; Spring AI provides `QuestionAnswerAdvisor` and the modular `RetrievalAugmentationAdvisor` with a retriever, document post-processors, and query augmenter.
  - `VectorStoreDocumentRetriever` queries a `VectorStore` with a similarity threshold, top-K, and metadata filter expression; `ContextualQueryAugmenter.builder().allowEmptyContext(false).build()` returns a refusal instruction when no context is found (false is the default, set explicitly as policy).
  - `RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT` is the response metadata key holding the documents used to build the prompt.
- Spring AI: ETL Pipeline — https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html
  - The ETL pipeline reads documents with `DocumentReader` (for example `TextReader`), splits with `TokenTextSplitter`, computes embeddings, and stores documents in a `VectorStore`.
  - `TokenTextSplitter.builder()` exposes `withChunkSize`, `withChunkOverlap`, `withMinChunkSizeChars`, `withMinChunkLengthToEmbed`, `withMaxNumChunks`, and `withKeepSeparator`.
  - `Document` carries text plus metadata; metadata travels with every chunk and is used for filtering and citations.
- Spring AI: Chat Client / Advisors — https://docs.spring.io/spring-ai/reference/api/advisors.html
  - `QuestionAnswerAdvisor` augments a prompt with vector store search results; `RetrievalAugmentationAdvisor` composes retrievers, post-processors, and augmenters as an advisor.
  - `FilterExpressionBuilder` builds portable metadata filters such as `eq("tenant", tenantId)`; vector stores also accept text filter expressions.
- Spring AI: PGvector Vector Store — https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html
  - The PGvector store uses PostgreSQL with the `vector`, `hstore`, and `uuid-ossp` extensions; the schema stores content, embedding, and metadata, and index type accepts `NONE`, `IVFFlat`, or `HNSW` (HNSW on `vector` supports up to 2000 dimensions).
  - Distance type and index options are configured on the store; pin embedding dimensions to the embedding model.
- pgvector — https://github.com/pgvector/pgvector
  - pgvector adds vector types and similarity operators plus HNSW and IVFFlat indexes to PostgreSQL.
- PostgreSQL 19 Documentation — https://www.postgresql.org/docs/19/index.html
  - PostgreSQL 19 documents ordinary tables, indexes, transactions, and extensions; pgvector is installed as an extension. pgvector declares Postgres 15+ support and references PostgreSQL 19 package paths; treat PostgreSQL 19 + pgvector as supported by the shared extension packaging rather than a separately published compatibility matrix.
- OWASP Top 10 for LLM Applications — https://owasp.org/www-project-top-10-for-large-language-model-applications/
  - Prompt injection is untrusted input that can alter model behavior; retrieved documents are an untrusted input channel and need delimiting, filtering, and output checks.

## Books (in-scope locators)

- *Spring AI in Action* (2026): RAG advisor setup, readers/splitters, vector stores, metadata filtering, and evaluation.
- *AI Engineering* (2025): ch. 5 on RAG, chunking, embeddings, retrieval evaluation, and reranking.
- *Building LLM Powered Applications*: ingestion pipelines, vector search trade-offs, and access-controlled retrieval.

## Lab evidence (`code/java-spring-ai/`, 2026-12-26)

- `RagVectorStoreTest` (8 tests): split metadata preservation, invalid overlap rejection, tenant-filtered retrieval, DSL and text filters, injection document filtering, RAG prompt augmentation with source metadata, injected document excluded from the model prompt, and refusal when no allowed context exists.
- `KnowledgeBase` ingests with `TokenTextSplitter.builder()` and searches with `FilterExpressionBuilder().eq("tenant", tenantId)` and `SearchRequest`.
- `RagService` uses `RetrievalAugmentationAdvisor`, `VectorStoreDocumentRetriever`, `PromptInjectionFilter` (`DocumentPostProcessor`), and `ContextualQueryAugmenter.allowEmptyContext(false)`.
- The lab uses `SimpleVectorStore` with `DeterministicEmbeddingModel` for offline tests; production policy points to PostgreSQL 19 + pgvector.
