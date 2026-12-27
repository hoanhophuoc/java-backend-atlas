---
id: packet.13.spring-ai-2-basics
chapter: 13.spring-ai-2-basics
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", spring-ai: "2.1.1" }
status: complete
---

# Research Packet: Spring AI 2.1 Fundamentals

## Official excerpts (accessed 2026-12-26)

- Spring AI 2.1: Project Setup — https://docs.spring.io/spring-ai/reference/get-started/project-setup.html
  - Spring AI 2.1.x builds on Spring Boot 4.2.x; the BOM `org.springframework.ai:spring-ai-bom:2.1.1` aligns the Spring AI modules and the MCP SDK.
  - Add `spring-ai-client-chat`, `spring-ai-rag`, `spring-ai-vector-store-advisor`, `spring-ai-session`, `spring-ai-session-advisor`, `spring-ai-mcp-annotations`, and `spring-ai-test` as needed; `spring-ai-starter-model-*` starters select a provider.
- Spring AI 2.1.1 and 2.0.4 Available Now — https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now
  - Spring AI 2.1.1 is built on Spring Boot 4.2.1 and includes MCP SDK 2.2.1, Anthropic SDK 3.18.0, and Google GenAI SDK 2.7.0.
  - 2.1.1 fixes CVE-2026-59490 (MCP Streamable HTTP idle timeout/limit), CVE-2026-59491 (ParagraphPdfDocumentReader DoS), and CVE-2026-59493 (WebMVC MCP unbounded body).
  - Upgrade to 2.1.1 for these fixes; pin the BOM rather than individual module versions.
- Spring AI: Chat Client — https://docs.spring.io/spring-ai/reference/api/chatclient.html
  - `ChatClient` provides a fluent API over `ChatModel`: `prompt().system(...).user(...).call()` for blocking calls and `.stream().content()` for `Flux<String>` streaming.
  - Default system text, options, advisors, and tools can be set on the builder; per-request prompts add templated system/user messages and parameters.
  - Advisors compose cross-cutting behavior around model calls and are ordered by advisor order.
- Spring AI: Structured Output — https://docs.spring.io/spring-ai/reference/api/structured-output.html
  - `.call().entity(Class<T>)` converts the model response to a typed object using the generated JSON schema and a converter; Bean Validation annotations are checked when validation is configured. Typed output is available on blocking `call()`, not on `stream()`.
  - `entity(Class<T>, spec -> spec.validateSchema())` enables schema validation and retries with validation feedback when the model output does not match the schema (up to three attempts by default).
  - `responseEntity(Class<T>, ...)` returns both the `ChatResponse` and the mapped entity so callers can inspect usage and metadata.
- Spring AI: Guardrails — https://docs.spring.io/spring-ai/reference/resilience/guardrails.html
  - `SafeGuardAdvisor` checks every message (including system text and history) case-insensitively for configured sensitive words and returns the configured failure response; `GuardrailRefusal.isRefusal` identifies a refusal, `entity(...)` throws `GuardrailRefusalException` on refusal, and `responseEntity(...)` returns a null entity that callers must check.
- Spring AI: Token Usage Handling — https://docs.spring.io/spring-ai/reference/api/usage-handling.html
  - `ChatResponse.getMetadata().getUsage()` exposes `Usage` with prompt tokens, completion tokens, and total tokens; usage is available on blocking responses and aggregated for tool-calling turns.
- Spring AI: Evaluation Testing — https://docs.spring.io/spring-ai/reference/api/testing.html
  - The evaluation testing page documents `Evaluator`, `RelevancyEvaluator`, and `FactCheckingEvaluator`; those classes live in `spring-ai-client-chat`.
- Spring AI Test module — https://github.com/spring-projects/spring-ai/blob/main/spring-ai-test/README.md
  - The `spring-ai-test` artifact provides test utilities such as vector-store and session-repository contract test support; applications can inject a custom `ChatModel` to test prompts, structured output, and streaming deterministically without calling a provider. Micrometer `TestObservationRegistry` (from `micrometer-observation-test`) verifies observations.

## Books (in-scope locators)

- *Spring AI in Action* (2026): ChatClient fundamentals, prompt templates, structured output, and test doubles for models.
- *AI Engineering* (2025): ch. 1–2 on model abstractions and evaluation-driven development; ch. 4 on prompt engineering and structured outputs.
- *Building LLM Powered Applications*: chapter-level guidance on prompt contracts, validation, and prompt-injection boundaries.

## Lab evidence (`code/java-spring-ai/`, 2026-12-26)

- `AiBasicsTest` (8 tests): system/user prompt templates and prompt capture, entity mapping, `validateSchema` retry after malformed JSON, Bean Validation rejection, streaming chunks, `SafeGuardAdvisor` refusal before model call, `GuardrailRefusalException` on entity requests, and `Usage` metadata.
- `LocalChatModel` is an offline deterministic model; `ScriptedChatModel` scripts responses in tests; neither calls a paid provider.
- `./gradlew --no-daemon test build` passes with 52 tests and no deprecation warnings under `-Xlint:deprecation`.
