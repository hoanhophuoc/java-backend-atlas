---
id: 13.chat-clients-and-models
title: Chat Clients and Model Configuration
part: 13-spring-ai
chapter: 2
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
---

# Chat Clients and Model Configuration

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** model choice/configuration changes cost, latency, quality, and failure modes; chat clients must manage conversations, streaming, and multi-model routing cleanly.
- **Mental model:** ChatClient facade + model provider adapters + options/policies; conversation state via ChatMemory/advisors; route/fallback by task/cost/latency.
- **Learning outcomes:** configure multiple models/providers; design chat memory/conversation windows; use advisors/tool context; stream responses; implement fallback/model routing; handle provider errors/quotas.
- **Prerequisites / artifact:** chapter 01; lab with two model configs/fallback, conversation memory, advisor, and streaming endpoint.

## 2. How it works (deep dive)

- Chat model integration: provider starters/config, `ChatModel` implementations, model options (temperature/top_p/max tokens/stop/response format), timeout/retry, rate limits, usage metadata/token accounting.
- ChatClient/advisors: default system prompt, advisor chain (memory, RAG, logging, safe guardrails), `QuestionAnswerAdvisor` intro, advisor ordering/context propagation, ChatClient customizers.
- Conversation memory: `ChatMemory` implementations (in-memory/JDBC/Redis), message window/limit, trimming/summarization, persistence per user/session, multi-tenant isolation/privacy.
- Streaming/SSE: `stream()`/Flux, cancellation/backpressure, error mid-stream, UI integration, timeouts.
- Model routing/fallbacks: multiple ChatModel beans/qualifiers, task-based selection, fallback on outage/rate-limit, cost caps, A/B/experimentation; avoiding prompt divergence.
- Provider specifics: request parameters, structured output support, image/multimodal options, tool calling, safety filters/content policy, model deprecations.
- Reliability/cost/observability: token budgets/truncation, caching repeated prompts, batching, retry-after handling, metrics/traces/token usage, request IDs, logging redaction.
- Testing: fake models/qualifiers, WireMock provider endpoints, conversation/memory tests, streaming/error tests.

## 3. Modern usage (java 25 / spring-boot 4.2.1 / spring-ai=2.0.x)

- **Version-pinned setup:** Boot 4.2.1, Spring AI 2.0.x, Java 25; two provider configs or fake models; Testcontainers/Redis JDBC memory option; WireMock for provider tests.
- **Guided labs:** multi-provider ChatClient with qualifier/fallback; persistent conversation memory/window test; advisor logging/guardrail; SSE streaming endpoint + cancellation test; token usage/cost metric.
- **Best practices:** keep provider/model config external; isolate memory per tenant/user; bounded history; handle rate limits/fallback; stream cancel; redact logs; test with mocks.
- **Code module (planned):** `code/java-chat-clients-models/` — not written.

## 4. What changed, deprecated, or removed

- Spring AI 2.0 advisor/memory/ChatClient/model API changes, provider starter updates, Boot 4.2 observability integration; verify docs.
- Model/provider deprecations/retirements and API parameter changes; verify current provider docs.
- Deprecated memory implementations/options in Spring AI 2.0.

## 5. Alternatives and trade-offs

- **Single model vs multi-model routing:** single is simpler/cheaper to operate; routing/fallback improves resilience/cost but adds config/testing complexity.
- **Server-side memory vs client-carried history:** server memory enables continuity but adds storage/privacy/consistency; client history is stateless but grows payload/risks tampering.
- **Summarized vs windowed memory:** summary retains long context at LLM cost/error risk; window is simple/cheap but loses old context.
- **Streaming vs blocking:** streaming improves UX but harder errors/observability; choose based on interaction.
- **Spring AI advisor vs prompt string:** advisors compose/reuse behavior; direct prompt strings are simpler/explicit.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Conversation continuity | ChatMemory per user/session with bounds | Unbounded context/global memory |
| Provider outage/rate limit | Fallback model + circuit breaker | Hard failure/no retry budget |
| Cost-sensitive tasks | Task-based model routing/caps | Largest model everywhere |
| Chat UI stream | SSE/Flux + cancellation | Blocking full response |
| Cross-cutting prompt context | Advisors/guardrails | Duplicated prompt construction |

## 7. Production checklist

- [ ] Model/provider config, keys, timeouts, retries/fallbacks documented.
- [ ] Memory scoped per tenant/user, bounded, stored/expired safely.
- [ ] Token/cost usage and rate-limit metrics monitored.
- [ ] Streaming cancellation/errors handled; provider failures degrade gracefully.
- [ ] Prompt/response logging redacted; tests use fake models.

## 8. Pitfalls

1. **Shared/global chat memory** — cross-user data leak; scope keys by tenant/user/session.
2. **Unbounded history/token growth** — cost/latency explosion; window/summarize/cap tokens.
3. **Ignoring provider quotas/429s** — cascading failures; backoff/fallback/queue.
4. **Fallbacks with different behavior** — inconsistent outputs/tool support; test and document.
5. **Streaming errors/leaks** — half-responses/cancellation mishandled; handle errors and cleanup.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** multi-model ChatClient/fallback test; JDBC/Redis memory per-user test; advisor chain; SSE stream/cancel test; token metrics and provider error handling.
- **Evidence required at verification:** Gradle test output, memory/streaming assertions, and Spring AI/provider docs.

## 10. Self-check

1. How do you configure and select multiple ChatModel providers?
2. How should chat memory be scoped and bounded?
3. What is the role of advisors in ChatClient?
4. How do you make model calls resilient to outages and rate limits?

## 11. Sources

- **Target official sources:** Spring AI 2.0 ChatClient/advisors/chat memory docs, Spring Boot 4.2 AI docs, provider model/parameters/rate-limit docs, Micrometer/OTel docs.
- **Volume books:** AI Engineering; Spring AI in Action; Building LLM Powered Applications.
- **Packet plan:** create `sources/excerpts/13-chat-clients-and-models.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
