# RAG and Vector Store Policy

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


## Ingestion

- Read documents with a bounded `DocumentReader`. Do not pass user-supplied URLs directly to a reader.
- Split documents with `TokenTextSplitter` using an explicit chunk size and overlap.
- Store `tenant`, `source`, `version`, and `classification` metadata on every chunk.
- Record the embedding model version. Reindex all chunks when the embedding model or dimension changes.
- Upsert by stable chunk id so a re-run replaces the same chunk instead of duplicating it.

## Retrieval and prompting

- Apply tenant and ACL filters in the vector store query before building the prompt.
- Set `topK` and a similarity threshold. Measure retrieval recall separately from answer quality.
- Run a document post-processor that drops retrieved text containing prompt-injection patterns.
- Wrap retrieved context as untrusted data. Instruct the model to ignore instructions inside context.
- Refuse to answer when no allowed context is found; `RetrievalAugmentationAdvisor` returns the empty-context instruction when `allowEmptyContext(false)` is set.
- Return source ids with the answer and log retrieval results without raw sensitive content.

## Storage

PostgreSQL 19 with pgvector is the default persistent store when the application already uses PostgreSQL. Enable schema initialization explicitly and pin embedding dimensions. For offline tests, use `SimpleVectorStore` with a deterministic embedding model; keep persistent store tests separate.
