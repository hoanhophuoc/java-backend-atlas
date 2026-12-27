# Session: Volume 13 Spring AI verification batch

Date: 2026-12-26
Branch: `phase-0-foundation`
Scope: Volume 13 Spring AI chapters 01–05, shared lab, packets, independent verification, bookkeeping, local commit.

## Completed

- Lab: new `code/java-spring-ai/` Gradle module on Java 27, Spring Boot 4.2.1, Spring AI 2.1.1, Spring Web MVC, Actuator, Validation, and MCP annotations.
  - `support`: `LocalChatModel` (offline deterministic chat, streaming, structured JSON, usage metadata), `DeterministicEmbeddingModel` (32-dimensional normalized hash embeddings).
  - `chat`: `AiChatService` (session chat, structured output with `validateSchema`, streaming, usage recording), `BookRecommendation`, `StructuredOutputValidator`, `ResilientChatModel` (task router and retryable fallback), `ModelUnavailableException`.
  - `rag`: `KnowledgeBase` (token splitting, metadata, tenant filter), `PromptInjectionFilter` (`DocumentPostProcessor`), `RagService` (`RetrievalAugmentationAdvisor`, `VectorStoreDocumentRetriever`, `ContextualQueryAugmenter.allowEmptyContext(false)`, `DOCUMENT_CONTEXT` citations).
  - `tools`: `CatalogService` (tenant catalogs), `CatalogTools` (`@Tool`, `ToolContext`), `AuthorizedToolCallback` (role, approval, idempotency, audit), `SecureToolCallbacks`, `ToolAuditLog`, `McpCatalogTools` (`@McpTool`, `@McpResource`, `@McpPrompt`).
  - `eval`: `AiUsageLedger` (pricing, cost, budget), `PromptRedactor`, `EvaluationHarness` (dataset checks, pass rate, retrieval recall, regression gate).
  - `config`/`web`: `AiConfiguration`, `AiController` (`/api/ai/chat`, `/api/ai/structured`, `/api/ai/stream`), `AiExceptionHandler` (422 guardrail, 429 budget, 400 validation Problem Details).
  - Artifacts: `ai/prompt-catalog.md`, `ai/model-routing-policy.md`, `ai/rag-policy.md`, `ai/tool-security-policy.md`, `ai/evaluation-policy.md`, `ai/observability-policy.md`, `ai/mcp-server-policy.md`, `ai/eval-dataset.json`; `src/main/resources/application.yml` privacy defaults; `knowledge/catalog.md`.
  - Tests (52 total): `AiBasicsTest` (8), `ChatClientsAndModelsTest` (9), `RagVectorStoreTest` (8), `ToolCallingAndMcpTest` (9), `AiObservabilityAndEvaluationTest` (9), `AiWebIntegrationTest` (6), `AiArtifactsTest` (3).
  - `./gradlew --no-daemon clean test build` passed (52 tests, 0 failures); `-Xlint:deprecation` clean after using current constructors/builders.
- Packets: `sources/excerpts/13-spring-ai-2-basics.md`, `13-chat-clients-and-models.md`, `13-rag-and-vector-stores.md`, `13-tool-calling-and-mcp.md`, `13-ai-observability-and-evaluation.md`.
- Chapters verified (2026-12-26): `book/13-spring-ai/01`–`05`; README and index updated.
- Verification records: `meta/verifications/13-*.md`.
- Independent fresh-context `researcher-web` checks returned PASS for all five chapters. Applied corrections:
  - RAG URL corrected from `rag/index.html` (404) to `api/retrieval-augmented-generation.html` in registry, packet, and chapter.
  - Replaced the non-existent Micrometer GenAI URL with OpenTelemetry GenAI Semantic Conventions; noted Spring AI defines/emits `gen_ai.client.token.usage`.
  - Corrected `gen_ai.system` attribution (chat client only; vector store uses `db.system`), `TestObservationRegistry` provenance (`micrometer-observation-test`), and `spring-ai-test` module citation.
  - Clarified `SafeGuardAdvisor` scans every message, `entity()` throws while `responseEntity()` returns null on refusal, schema validation retries up to three attempts, typed output is blocking-only.
  - Clarified `WindowCompactionStrategy` keeps the latest complete turns and always keeps the newest turn; five-argument `ChatClient.builder` manager/registry caveat.
  - Added pgvector extension requirements (`vector`, `hstore`, `uuid-ossp`) and HNSW 2000-dimension note; noted PostgreSQL 19 support caveat.
  - Clarified `ToolCallingManager.builder()` documented entry point, defaults 40/150, limit response finish reason, and `org.springframework.ai.tool.annotation` package.
- Version registry: Spring AI 2.1.1 `verified_at` refreshed to 2026-12-26. Official sources extended to 444 entries with 25 Volume 13 Spring AI/MCP/OWASP/pgvector/OTel entries.
- Bookkeeping: `book/index.md` (76 verified / 9 outline), `book/13-spring-ai/README.md`, `book/13-spring-ai/index.md`, `meta/coverage-matrix.md`, `meta/STATE.md`, `meta/sessions/NEXT-SESSION.md`, `README.md`.

## Gates observed

- `python3 scripts/verify_kb.py`: 85 chapters, 76 verified / 9 outline, 0 errors.
- `python3 scripts/verify_sources.py`: 52 version rows, 444 official sources valid.
- `python3 -m unittest discover -s tests -v`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `cd code/java-spring-ai && ./gradlew --no-daemon test build`: 52 tests, 0 failures.
- `git diff --check`: OK.

## Notes

- The lab runs fully offline: `LocalChatModel` and `DeterministicEmbeddingModel` need no API keys; `SimpleVectorStore` replaces PostgreSQL for tests. No Docker, K8s, AWS, or paid model calls were used.
- PostgreSQL 19 + pgvector is covered by official documentation and policy artifacts; the lab does not start a database or MCP HTTP server.
- MCP integration tests verify annotation metadata, schema generation, and `SyncMcpToolMethodCallback` invocation in-process.
- Next batch: remaining 9 outlines.
