---
id: packet.13.chat-clients-and-models
chapter: 13.chat-clients-and-models
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", spring-ai: "2.1.1" }
status: complete
---

# Research Packet: Chat Clients and Model Configuration

## Official excerpts (accessed 2026-12-26)

- Spring AI: Chat Client — https://docs.spring.io/spring-ai/reference/api/chatclient.html
  - A `ChatClient` is created from a `ChatModel` with `ChatClient.builder(chatModel, observationRegistry, null, null, toolCallingAdvisorBuilder)`; the builder configures default system text, options, advisors, and tools. When a non-null tool-calling-advisor builder is supplied, wire the observation registry into its tool-calling manager; the lab uses the four-argument builder and adds `ToolCallingAdvisor.builder().build()` as a default advisor.
  - `ChatClient.builder(chatModel, registry, ...)` instruments chat client calls with Micrometer `ObservationRegistry`; `.stream()` returns a reactive `Flux` that supports cancellation through the subscription.
  - `ChatClient` calls pass through an advisor chain; custom advisors implement `CallAdvisor` and `StreamAdvisor`, declare `getOrder()`, and compose around `chain.nextCall(request)`.
- Spring AI: Session Memory — https://docs.spring.io/spring-ai/reference/api/session.html
  - Session memory replaces the old chat-memory API with an append-only event log: user messages, tool rounds, and assistant replies are appended as events per session.
  - `SessionService` is backed by a `SessionRepository`; `DefaultSessionService.builder().sessionRepository(InMemorySessionRepository.builder().build()).build()` is the in-memory setup.
  - Compaction appends a boundary/summary event; original events stay in the log for audit while the active view is bounded.
- Spring AI: Session Memory with ChatClient — https://docs.spring.io/spring-ai/reference/api/session/chat-client.html
  - `SessionAdvisors.builder(sessionService).compaction(trigger, strategy).asyncCompaction(false).build()` returns the session advisors; `SessionAdvisors.session(sessionId)` sets the session id per request.
  - Every request through session memory needs a session id; a missing id fails with an `IllegalStateException` that names the `SESSION_ID_CONTEXT_KEY`.
  - `SessionAdvisors.builder(...).compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())` bounds the active context; `TurnCountTrigger` compacts when the turn count exceeds its threshold. The window keeps the last k complete turns and always keeps the newest turn; old events remain in the log.
  - `SessionService.getMessages(sessionId)` returns all message events, `getActiveMessages(sessionId)` returns the compacted active view, and `getEvents(sessionId)` returns the event log.
- Spring AI: Advisors — https://docs.spring.io/spring-ai/reference/api/advisors.html
  - Advisors order by `getOrder()` and share a request/response context; memory advisors should run before the tool-calling loop.
  - `SessionAdvisors` returns ordered advisors suitable for `.defaultAdvisors(...)`; `ToolCallingAdvisor` is auto-registered by `ChatClient` unless a `ToolAdvisor` is already present or the calling advisor is disabled through `ChatClientAttributes.TOOL_CALLING_ADVISOR_AUTO_REGISTER`.
- Spring AI 2.1: Upgrading — https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html
  - The 2.1 line uses the session APIs and `ToolCallingAdvisor`; code should use the 2.1 APIs rather than removed chat-memory classes.
- Spring AI: Guardrails — https://docs.spring.io/spring-ai/reference/resilience/guardrails.html
  - `SafeGuardAdvisor` is a `CallAdvisor`/`StreamAdvisor` that blocks sensitive input and supplies a failure response; it composes with session and tool advisors.
- Spring AI: Observability — https://docs.spring.io/spring-ai/reference/observability/index.html
  - Spring AI emits observations for chat client, advisor, and tool calls through Micrometer; trace/metric cardinality should be controlled.

## Books (in-scope locators)

- *Spring AI in Action* (2026): ChatClient configuration, advisors, conversation memory, streaming, and multi-model setup.
- *AI Engineering* (2025): ch. 2 and ch. 6 on model selection, cost/latency trade-offs, and fallback strategies.
- *Building LLM Powered Applications*: model routing, resilience, token budgets, and provider abstraction trade-offs.

## Lab evidence (`code/java-spring-ai/`, 2026-12-26)

- `ChatClientsAndModelsTest` (9 tests): session history, session isolation, missing session id failure, compaction boundary plus bounded active view, fallback on retryable 429, no fallback on 401, task routing, advisor ordering around the model call, and stream cancellation propagating to the model subscription.
- `ResilientChatModel` wraps a primary and fallback `ChatModel`, routes `TaskKind.CLASSIFY` to the cheap model and `SYNTHESIZE` to the strong model, and only falls back for retryable `ModelUnavailableException` (429/5xx).
- `AiWebIntegrationTest` covers `/api/ai/chat`, session continuity, structured output, guardrail 422, validation 400, and SSE streaming over a real Spring Boot server.
