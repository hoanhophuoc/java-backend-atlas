---
id: 13.spring-ai-2-basics
title: Spring AI 2.1 Fundamentals
part: 13-spring-ai
chapter: 1
level: middle
status: outline
verified_at: null
versions:
  java: '25'
  spring-boot: 4.2.1
  spring-ai: 2.1.1
sources: []
prerequisites: []
related: []
tags:
- spring-ai
- ai
---

# Spring AI 2.1 Fundamentals

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** integrating LLMs is more than an HTTP call: retries, model abstraction, token/cost, prompts, structured outputs, and safety affect reliability and product quality.
- **Mental model:** Spring AI abstractions (ChatClient/ChatModel/EmbeddingModel) → model provider adapter → prompt/options/advisors → structured output/tools → observability/evaluation/guardrails.
- **Learning outcomes:** create ChatClient/model beans; configure providers/retries/timeouts; use prompts/options/structured output; handle errors/tokens; test with mocked models.
- **Prerequisites / artifact:** Spring Boot, HTTP/JSON; lab with ChatClient against a test/mocked model, structured output, prompt template, and error/timeout handling.

## 2. How it works (deep dive)

- Spring AI core: `ChatModel`/`ChatClient`, `EmbeddingModel`, `Prompt`, messages/roles, options (model/temperature/max tokens), streaming vs blocking, advisors, model providers/starters.
- ChatClient API: fluent prompts, system/user messages, templating, params, entity mapping (`entity(Class)`) with converters/Bean Output Converter, streaming `Flux`, advisors (memory/RAG/logging).
- Configuration: model names/base URLs/api keys, retries/timeouts, HTTP client/proxy, observability, token counting/usage; environment/secret handling; provider-specific options.
- Prompt design: instructions/context/examples, role separation, injection risks, prompt templates/versions; testability.
- Structured output/function calling basics: JSON schema/Bean conversion, validation/retry on invalid output; tool-calling intro linking chapter 04.
- Reliability/cost: latency/timeouts/rate limits/retries, fallback models, token budgets/truncation, streaming UX, caching, batching embeddings, model routing.
- Safety: prompt injection, data leakage, output validation/sanitization, PII/redaction, human-in-the-loop, content policies.
- Testing: fake/stub ChatModel, WireMock/Testcontainers Ollama or mock server, deterministic assertions on prompts/outputs, contract/eval tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-ai=2.0.x)

- **Version-pinned setup:** Boot 4.2.1, Spring AI 2.0.x (verify exact), Java 25; provider starter + local/mock model (Ollama/Testcontainers or WireMock) for tests.
- **Guided labs:** ChatClient chat/stream; prompt template + system message; structured entity output with validation; timeout/retry/rate-limit error handling; fake-model unit/slice tests.
- **Best practices:** wrap provider behind ChatClient; externalize prompts/options; timeouts/token limits; validate structured output; keep secrets out of prompts/logs; test with fakes.
- **Code module (planned):** `code/java-spring-ai-basics/` — not written.

## 4. What changed, deprecated, or removed

- Spring AI 2.0 Boot 4/Spring Framework 7/Jackson 3 compatibility, package/artifact changes, ChatClient API updates; verify official docs/upgrade notes.
- Provider starter versions/model defaults/retired models; verify current model catalog at research time.
- Deprecated advisors/options/APIs in Spring AI 2.0.

## 5. Alternatives and trade-offs

- **Spring AI vs LangChain4j vs direct provider SDK:** Spring AI integrates with Spring Boot/advisors/observability; LangChain4j has broader chains/agents; direct SDK gives provider features but less abstraction.
- **ChatClient vs ChatModel:** ChatClient fluent/high-level with advisors/structured output; ChatModel low-level simpler; prefer ChatClient.
- **Streaming vs blocking:** streaming improves perceived latency but complicates error handling/retries/cancellation; blocking simpler for jobs.
- **Managed model API vs local model:** cloud gives quality/scale but cost/data compliance/latency; local gives privacy/control but hardware/quality trade-offs.
- **When not to use LLM:** deterministic rules/SQL/search may be cheaper/faster/more reliable; use LLM only where language/generation adds value.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Chat feature in Boot app | ChatClient + model starter | Direct provider HTTP calls scattered |
| Structured API output | Entity/schema converter + validation | Parsing free-text LLM output manually |
| User-facing chat latency | Streaming + bounded tokens | Waiting for full long response |
| Provider outage/limits | Retry/timeout/fallback model | Unbounded retries |
| Testing AI logic | Fake ChatModel/WireMock | Live paid model calls in unit tests |

## 7. Production checklist

- [ ] Provider keys/model config/secrets externalized; no secrets in prompts/logs.
- [ ] Timeouts/retries/token limits/fallbacks and rate-limit handling configured.
- [ ] Output validation/sanitization/PII handling defined.
- [ ] Prompt/response observability and cost tracking in place.
- [ ] Tests use fakes/eval sets; model/provider changes versioned.

## 8. Pitfalls

1. **Unbounded tokens/retries/timeouts** — cost/latency spikes; set limits and cancellation.
2. **Trusting LLM free text** — invalid/unsafe output; validate/schema/allowlists.
3. **Secrets/PII in prompts/logs** — leak/compliance risk; redact/avoid logging raw prompts.
4. **Live model calls in unit tests** — flaky/expensive; use fakes/WireMock.
5. **Hard-coding model/prompt everywhere** — switching/testing hard; centralize config/version prompts.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** ChatClient with fake/mock provider; prompt template/structured output + validation; streaming test; timeout/error handling; token usage/redaction checks.
- **Evidence required at verification:** Gradle test output, request/response assertions, and Spring AI 2.0 official citations.

## 10. Self-check

1. What roles do ChatModel, ChatClient, and advisors play?
2. How do you get validated structured output from an LLM?
3. Which reliability limits are essential around model calls?
4. How do you test AI logic without calling a paid model?

## 11. Sources

- **Target official sources:** Spring AI 2.0 reference/Javadoc/release notes (ChatClient, models, structured output, observability/testing), Spring Boot 4.2 AI docs, provider API docs.
- **Volume books:** AI Engineering; Spring AI in Action; Building LLM Powered Applications.
- **Packet plan:** create `sources/excerpts/13-spring-ai-2-basics.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
