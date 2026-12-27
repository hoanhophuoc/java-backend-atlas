---
id: 13.chat-clients-and-models
title: Chat Clients and Model Configuration
part: 13-spring-ai
chapter: 2
level: middle
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-ai: "2.1.1"
sources:
  - id: spring-ai-chatclient
    type: official
    locator: "Spring AI: Chat Client"
    url: "https://docs.spring.io/spring-ai/reference/api/chatclient.html"
  - id: spring-ai-session
    type: official
    locator: "Spring AI: Session Memory"
    url: "https://docs.spring.io/spring-ai/reference/api/session.html"
  - id: spring-ai-session-chat-client
    type: official
    locator: "Spring AI: Session Memory with ChatClient"
    url: "https://docs.spring.io/spring-ai/reference/api/session/chat-client.html"
  - id: spring-ai-advisors
    type: official
    locator: "Spring AI: Advisors"
    url: "https://docs.spring.io/spring-ai/reference/api/advisors.html"
  - id: spring-ai-upgrade-2-1
    type: official
    locator: "Spring AI: Upgrading to 2.1"
    url: "https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html"
  - id: spring-ai-guardrails
    type: official
    locator: "Spring AI: Guardrails"
    url: "https://docs.spring.io/spring-ai/reference/resilience/guardrails.html"
  - id: spring-ai-observability
    type: official
    locator: "Spring AI: Observability"
    url: "https://docs.spring.io/spring-ai/reference/observability/index.html"
  - id: packet-13-chat-clients-and-models
    type: internal
    locator: "sources/excerpts/13-chat-clients-and-models.md"
prerequisites:
  - 13.spring-ai-2-basics
related:
  - 13.tool-calling-and-mcp
tags:
  - spring-ai
  - sessions
  - advisors
  - streaming
  - model-routing
---

# Chat Clients and Model Configuration

> **TL;DR.** Configure `ChatClient` once, then treat every request as a composition of options, advisors, and context. In Spring AI 2.1.1, conversation state is an append-only session event log managed by `SessionService` and `SessionAdvisors`, with explicit compaction bounds [Spring AI: Session Memory](https://docs.spring.io/spring-ai/reference/api/session.html), [Spring AI: Session Memory with ChatClient](https://docs.spring.io/spring-ai/reference/api/session/chat-client.html). Wrap provider calls in a `ResilientChatModel` that routes by task and falls back only on retryable failures; test ordering, isolation, compaction, fallback, and stream cancellation with scripted models.

## 1. Why it matters / mental model

A chat feature is a stateful, failure-prone distributed interaction. A model can be slow, rate-limited, or unavailable; a conversation can grow beyond the context window; two tenants must never see each other's history; and a stream must stop when the user disconnects. If those concerns are implemented ad hoc in controllers, every new endpoint repeats a slightly different version of the same bugs.

The mental model separates three layers:

1. **Model layer:** one or more `ChatModel` beans (primary, fallback, cheap, strong) share the same contract.
2. **Client layer:** `ChatClient` holds default system text, options, advisors, and tools; session memory stores the conversation event log; guardrails and tool advisors run in order.
3. **Request layer:** each call adds messages, options, a session id, and a tool context; the response carries content, metadata, and `Usage`.

The lab's `AiConfiguration` wires these layers explicitly: `ChatModel`, `EmbeddingModel`, `SessionService`, `ChatClient`, `RagService`, tools, and usage tracking are separate beans. That makes each policy replaceable and testable. `ResilientChatModel` lives between `ChatClient` and providers; `SessionAdvisors` and `SafeGuardAdvisor` live in the client chain; `AiChatService` is the application boundary.

Learning outcomes:

- configure `ChatClient` defaults and an observation registry;
- create and scope session memory per session/tenant and compact it with turn triggers;
- order advisors and verify their execution around the model call;
- route tasks to different models and implement bounded fallback;
- expose a streaming SSE endpoint and test cancellation;
- track usage and avoid provider calls for invalid or refused requests.

Prerequisites: chapter 01. Artifact: `code/java-spring-ai/` and its `ChatClientsAndModelsTest`, `AiWebIntegrationTest`, and `ai/model-routing-policy.md`.

## 2. How it works (deep dive)

### Building clients and configuring options

`ChatClient.builder(chatModel, observationRegistry, null, null, toolCallingAdvisorBuilder)` creates a builder whose calls emit Micrometer observations; the builder accepts default system text, a default `ChatOptions` builder, default advisors, default tools, and a default tool context [Spring AI: Chat Client](https://docs.spring.io/spring-ai/reference/api/chatclient.html). When a non-null tool-calling-advisor builder is passed, its `ToolCallingManager` does not inherit the registry, so wire the registry into that manager explicitly; the lab uses the four-argument builder and adds `ToolCallingAdvisor.builder().build()` as a default advisor. The lab configures defaults once:

```java
return ChatClient.builder(chatModel, registry, null, null)
        .defaultSystem("You are a concise assistant...")
        .defaultOptions(ChatOptions.builder().model("local-balanced").temperature(0.2).maxTokens(600))
        .defaultAdvisors(sessionAdvisors)
        .defaultAdvisors(safeGuard)
        .defaultAdvisors(ToolCallingAdvisor.builder().build())
        .build();
```

The `RagService` builds a second client with a different system prompt so RAG callers cannot accidentally inherit chat-only defaults. Model names, temperature, and token limits are configuration; changing them changes cost, latency, and behavior and should be covered by the evaluation gate in chapter 05.

### Session memory as an event log

Spring AI 2.1 models conversational memory as an append-only event log per session [Spring AI: Session Memory](https://docs.spring.io/spring-ai/reference/api/session.html). `SessionService` stores events in a `SessionRepository`; the in-memory setup is:

```java
SessionService sessions = DefaultSessionService.builder()
        .sessionRepository(InMemorySessionRepository.builder().build())
        .build();
```

Each turn appends user and assistant messages; tool rounds append additional events. `getMessages(sessionId)` returns all message events, `getEvents(sessionId)` returns the full log, and `getActiveMessages(sessionId)` returns the effective context after compaction. The in-memory repository fits tests and single-instance prototypes; production repositories supply persistence, expiry, and multi-instance access.

`SessionAdvisors` connects the service to `ChatClient`:

```java
List<Advisor> sessionAdvisors = SessionAdvisors.builder(sessions)
        .compaction(new TurnCountTrigger(20),
                WindowCompactionStrategy.builder().lastTurns(10).build())
        .build();
```

A request opts in with `.advisors(SessionAdvisors.session(sessionId))`. Every request through session memory needs a session id; a missing id fails fast with an `IllegalStateException` that names the session id context key [Spring AI: Session Memory with ChatClient](https://docs.spring.io/spring-ai/reference/api/session/chat-client.html). `ChatClientsAndModelsTest.missingSessionIdFailsFast` proves the model is never called when the id is absent.

Sessions are isolated by id. `sessionsAreIsolatedBySessionId` runs two sessions through the same client and asserts that the second prompt contains no text from the first. In a multi-tenant service, derive the session id from tenant and user identity (for example a namespaced UUID), never from an untrusted body alone; otherwise one caller can read another caller's history by guessing an id.

### Compaction and active view

`TurnCountTrigger(n)` triggers compaction when the current turn count is greater than `n`; `WindowCompactionStrategy.lastTurns(k)` keeps the last k complete turns and always keeps the newest turn even if it alone exceeds the window. Compaction appends a boundary/summary event to the log. Old events remain for audit, while `getActiveMessages` returns the bounded view [Spring AI: Session Memory](https://docs.spring.io/spring-ai/reference/api/session.html).

`ChatClientsAndModelsTest.compactionAppendsBoundaryAndBoundsActiveView` builds advisors with `asyncCompaction(false)`, `TurnCountTrigger(2)`, and `lastTurns(1)`, runs three turns, and asserts that the log still has six message events, contains a compaction event, and the active view is smaller than six. The test deliberately disables async compaction to remove timing nondeterminism; production may enable async compaction to keep latency down, provided compaction failures are observed and the log remains the source of truth.

Compaction bounds cost and latency, but it also loses detail. Keep the event log for audit, capture compaction summaries in traces, and run evaluation cases that ask about early turns so a compaction strategy cannot silently drop required facts.

### Advisor ordering

Advisors implement `CallAdvisor`/`StreamAdvisor`, expose `getName()` and `getOrder()`, and call `chain.nextCall(request)` around the model call [Spring AI: Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html). Lower order runs earlier on the request and later on the response. The test `customAdvisorsRunInOrderAroundTheModelCall` registers two recording advisors with orders 10 and 20 and asserts `before:first, before:second, after:second, after:first`.

Memory must be loaded before the tool loop so the model sees the conversation; guardrails should run before expensive model work; tool-calling is a `ToolAdvisor` and the client auto-registers `ToolCallingAdvisor` unless one is already present or auto-registration is disabled [Spring AI: Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html). In the lab, the client explicitly includes `ToolCallingAdvisor.builder().build()` so tests and the pre-built client share the same chain. `AiConfiguration` also applies `SafeGuardAdvisor` with sensitive words and `SessionAdvisors` by default.

### Streaming and cancellation

`.stream().content()` returns `Flux<String>`. Cancelling the subscription (for example taking the first chunk) must cancel the upstream model subscription. `ChatClientsAndModelsTest.streamCancellationPropagatesToModelSubscription` scripts chunks and verifies `ScriptedChatModel.cancelled()` is true after `.take(1)`. The web endpoint `/api/ai/stream` returns `text/event-stream`; the browser or HTTP client consumes SSE and can disconnect at any time.

Streaming has different failure semantics from blocking calls. A model failure can occur after chunks were emitted, so the server cannot retract them; define whether the client shows a partial answer or an error. Token usage is also emitted per chunk; the lab's main usage ledger records blocking calls, and production should accumulate stream usage in an advisor or at the end of the stream.

### Model routing and fallback

`ResilientChatModel` wraps a primary and fallback model behind the `ChatModel` contract and routes by `TaskKind`:

```java
ResilientChatModel.ModelRouter router = new ResilientChatModel.ModelRouter(cheap, strong);
ChatModel model = router.forTask(ResilientChatModel.TaskKind.CLASSIFY);
```

`CLASSIFY` uses the cheap model; `SYNTHESIZE` uses the strong model. The wrapper catches failures and asks a predicate whether to fall back. `ModelUnavailableException` carries an HTTP status; `retryable()` is true for 429 and 5xx. `primaryFailureFallsBackToSecondaryModel` scripts a 429 on the primary and asserts the fallback answers. `authenticationFailureDoesNotFallBack` scripts a 401 and asserts the exception propagates with zero fallback calls: retrying an invalid key just hides a configuration error and adds cost.

The fallback model must support the same contract. If the primary supports structured output or tool calls and the fallback does not, a request that works normally will fail only during an outage. Include fallback models in the evaluation dataset from chapter 05, keep prompt contracts model-neutral, and record which model actually answered.

### Provider errors, rate limits, and usage

Rate limits, timeouts, and outages are normal provider behavior. Bound retries with timeouts and a small attempt count; respect `Retry-After` when a provider supplies it; route repeated retryable failures to fallback; and surface a clear error when all candidates fail. Do not retry validation errors, authentication errors, or guardrail refusals.

`AiChatService` records `Usage` for chat and structured calls through `AiUsageLedger`, keyed by tenant, feature, and model. Chapter 05 turns those records into per-tenant cost and budget enforcement. `AiChatService.structured` also uses a short-lived session id so a schema-validation retry does not leak prior user conversations into an unrelated extraction call.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-ai=2.1.1)

Relevant lab files:

- `config/AiConfiguration.java` — client defaults, `SessionAdvisors` compaction (`TurnCountTrigger(20)`, last 10 turns), `SafeGuardAdvisor`, `ToolCallingAdvisor`, `AiChatService`, `RagService`;
- `chat/AiChatService.java` — `chat(tenantId, sessionId, message)`, `structured(tenantId, message)`, `stream(sessionId, message)`; usage recorded per feature;
- `chat/ResilientChatModel.java` and `chat/ModelUnavailableException.java` — task router and fallback predicate;
- `web/AiController.java` — `POST /api/ai/chat`, `POST /api/ai/structured`, `GET /api/ai/stream`;
- `ai/model-routing-policy.md` — routing tiers, fallback rule, budget rule.

Example session request sequence:

```bash
curl -s -X POST http://localhost:8080/api/ai/chat -H 'Content-Type: application/json' \
  -d '{"message":"first question","sessionId":"web-session-1","tenantId":"acme"}'
curl -s -X POST http://localhost:8080/api/ai/chat -H 'Content-Type: application/json' \
  -d '{"message":"second question","sessionId":"web-session-1","tenantId":"acme"}'
curl -N 'http://localhost:8080/api/ai/stream?message=Hello&sessionId=s-1'
```

`AiWebIntegrationTest` starts a real server and verifies session continuity, structured output, HTTP 422 guardrail refusal, HTTP 400 validation failure, and SSE output from these endpoints. `ChatClientsAndModelsTest` supplies the unit evidence for history isolation, compaction, ordering, routing, fallback, and cancellation.

Production wiring uses a persistent `SessionRepository` (for example a database-backed repository), a real provider `ChatModel` for primary and fallback, and an observation registry backed by Micrometer Tracing. Keep `spring.ai.chat.client.observations.log-prompt=false` and `log-completion=false` unless an approved debug session needs content capture [Spring AI: Observability](https://docs.spring.io/spring-ai/reference/observability/index.html).

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Session memory | `SessionService`, `DefaultSessionService`, `SessionRepository` | Append-only event log with message, active, and full event views [Session Memory](https://docs.spring.io/spring-ai/reference/api/session.html) |
| Session advisors | `SessionAdvisors.builder(...)`, `SessionAdvisors.session(id)` | Per-request session binding plus compaction and streaming support [Session Memory with ChatClient](https://docs.spring.io/spring-ai/reference/api/session/chat-client.html) |
| Compaction | `TurnCountTrigger`, `WindowCompactionStrategy`, `CompactionTrigger` | Bounded active context with audit-preserving log [Session Memory](https://docs.spring.io/spring-ai/reference/api/session.html) |
| Advisor chain | `CallAdvisor`, `StreamAdvisor`, `getOrder()`, `ChatClient.builder(model, registry, ...)` | Ordered cross-cutting behavior and observation instrumentation [Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html) |
| Tool advisor | `ToolCallingAdvisor` auto-registration | Tool loop in the advisor chain unless a `ToolAdvisor` is present [Advisors](https://docs.spring.io/spring-ai/reference/api/advisors.html) |
| Guardrails | `SafeGuardAdvisor` as an advisor | Sensitive-word refusal composable with sessions and tools [Guardrails](https://docs.spring.io/spring-ai/reference/resilience/guardrails.html) |
| Streaming | `Flux<String>` from `.stream().content()` | Cancellation-aware streaming and SSE endpoints [Chat Client](https://docs.spring.io/spring-ai/reference/api/chatclient.html) |
| Usage | `Usage` on `ChatResponse` | Per-tenant, per-feature cost and budget input [Token Usage](https://docs.spring.io/spring-ai/reference/api/usage-handling.html) |

## 5. Alternatives and trade-offs

**Single model vs multi-model routing.** One model is simpler to operate and evaluate. Routing by task and adding a fallback improves cost and resilience, but every candidate model needs contract tests and belongs in the evaluation set. Start with one primary and one fallback; add finer routing only when cost data justifies it.

**Server-side session memory vs client-carried history.** Server-side sessions enable continuity and compaction, but require storage, expiry, access control, and privacy review. Client-carried history keeps the server stateless but grows each request, is tamperable, and moves compaction to the untrusted client. For authenticated multi-tenant backends, keep session state on the server and scope it by tenant and principal.

**Window compaction vs summarization.** A window strategy is deterministic, cheap, and easy to test; it forgets old turns. Summarization retains more context but spends model tokens and can introduce summary errors. The lab's `WindowCompactionStrategy` is the baseline; measure whether summaries improve the evaluation set before paying for them.

**In-memory vs persistent session repository.** In-memory is ideal for tests and single-instance demos. A persistent repository is required when multiple instances serve the same user or sessions must survive restarts; it also needs TTL cleanup and tenant-aware queries.

**Blocking vs streaming.** Blocking is easier to validate, retry, and bill. Streaming improves UX for long answers but needs cancellation tests and partial-failure policy. Expose streaming only where a human is waiting.

**Custom fallback wrapper vs provider SDK retries.** Provider SDKs often retry within one vendor. A `ChatModel` fallback wrapper adds cross-provider availability and keeps the retry policy in one place; avoid stacking unbounded SDK retries under it.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Multi-turn chat | Server-side session memory keyed by tenant + principal | Global or user-typed session ids |
| Long conversation | Compaction trigger plus bounded active window | Letting history grow to the model limit |
| Cross-cutting prompt behavior | Ordered advisors | Duplicating prompt assembly in each service |
| Provider 429/5xx | Bounded retry or retryable fallback | Falling back on 401/400 |
| Cost-sensitive classification | Cheap model via task router | Sending every request to the largest model |
| User-visible long answer | SSE stream with cancellation | Blocking full generation in a synchronous request |
| Multiple app instances | Persistent `SessionRepository` | Process-local memory with no shared state |
| Prompt/model change | Evaluation gate before release (chapter 05) | Deploying on intuition |

## 7. Production checklist

- [ ] Model names, provider settings, timeouts, and fallback candidates are external configuration.
- [ ] Session ids are unguessable and scoped to tenant and principal; missing id is rejected before any model call.
- [ ] Compaction trigger and window are configured; the event log is retained and queryable for audit.
- [ ] Advisor order is documented and tested around the model call.
- [ ] Only retryable failures trigger fallback; authentication and validation failures fail fast.
- [ ] Stream cancellation and mid-stream errors are handled and tested.
- [ ] Token usage is recorded per tenant, feature, and model; budget enforcement exists.
- [ ] Prompt/completion logging is off by default; observations carry low-cardinality keys.

## 8. Pitfalls

1. **Session id from an untrusted body without tenant binding.** A caller can read another user's history. Namespace or derive session ids from authenticated identity and check ownership.
2. **Missing session id at runtime.** A default session advisor turns an omitted id into a 500. Require the id in the request contract and test the failure path.
3. **No compaction.** Every turn appends to the prompt until the context limit or cost budget fails. Configure a turn trigger and test the active view.
4. **Async compaction mistaken for synchronous.** Tests that read the active view immediately can race with background compaction. Make compaction mode explicit and observable.
5. **Falling back on every error.** A 401 or invalid request will fail on every model and waste calls. Check `retryable()` and fail fast for configuration errors.
6. **Different model behavior on fallback.** A fallback without tool support or structured output breaks only during outages. Test the fallback model with the same contracts.
7. **Advisors in the wrong order.** A guardrail after model work, or memory after tool calls, changes semantics and cost. Test order explicitly.
8. **Stream leaks.** Closing the HTTP response must cancel the upstream subscription. Test cancellation with a flag on the model.

## 9. Verified example

Path: `code/java-spring-ai/`.

Extends the chapter 01 lab with session, advisor, routing, and streaming scenarios:

- `ChatClientsAndModelsTest` (9 tests): history persists, sessions isolate, missing session id fails fast, compaction bounds the active view while keeping six message events plus a compaction event, retryable 429 falls back, 401 does not fall back, `ModelRouter` maps `CLASSIFY` to the cheap model and `SYNTHESIZE` to the strong model, custom advisors run in order, and stream cancellation reaches the model.
- `AiWebIntegrationTest.chatMaintainsSessionAcrossRequests` posts two requests with `sessionId` and verifies the same session id is echoed; `streamEndpointReturnsSseChunks` verifies `text/event-stream` chunks from the real server.
- `AiConfiguration.chatClient` builds the default client with `SessionAdvisors` (`TurnCountTrigger(20)`, `WindowCompactionStrategy.lastTurns(10)`), `SafeGuardAdvisor`, and `ToolCallingAdvisor`; `RagService` uses a separate prompt contract.
- `ai/model-routing-policy.md` records the routing tiers, retryable fallback rule, and per-tenant budget behavior.

Build/test evidence: `cd code/java-spring-ai && ./gradlew --no-daemon test build` — 52 tests, 0 failures (2026-12-26).

## 10. Self-check

1. How does `SessionAdvisors.session(id)` bind a request to a session, and why should session ids be tenant-bound?
2. What is the difference between `getMessages`, `getEvents`, and `getActiveMessages` after compaction?
3. Where in the advisor order do session memory, guardrails, and the tool loop belong?
4. Which failures should fall back to another model, and which should fail immediately?
5. How would you verify stream cancellation and fallback behavior without a live provider?

## 11. Sources

- Spring AI: Chat Client — https://docs.spring.io/spring-ai/reference/api/chatclient.html
- Spring AI: Session Memory — https://docs.spring.io/spring-ai/reference/api/session.html
- Spring AI: Session Memory with ChatClient — https://docs.spring.io/spring-ai/reference/api/session/chat-client.html
- Spring AI: Advisors — https://docs.spring.io/spring-ai/reference/api/advisors.html
- Spring AI: Upgrading to 2.1 — https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html
- Spring AI: Guardrails — https://docs.spring.io/spring-ai/reference/resilience/guardrails.html
- Spring AI: Observability — https://docs.spring.io/spring-ai/reference/observability/index.html
- Internal packet: `sources/excerpts/13-chat-clients-and-models.md`
- Books: *Spring AI in Action* (2026); *AI Engineering* (2025); *Building LLM Powered Applications*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (52 tests), independent source verification recorded in `meta/verifications/13-02-chat-clients-and-models.md`.
