---
chapter: 13.chat-clients-and-models
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Chat Clients and Model Configuration

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Session memory uses `SessionService` + `SessionRepository`; `DefaultSessionService.builder().sessionRepository(InMemorySessionRepository.builder().build()).build()`; append-only log with `getMessages`/`getEvents`/`getActiveMessages` | Spring AI Session Memory | yes | Builder snippet matches docs; in-memory repository is documented for tests/demos. |
| 2 | `SessionAdvisors` compaction builder, per-request `session(id)`, missing id throws `IllegalStateException` naming `SESSION_ID_CONTEXT_KEY` | Spring AI Session Memory with ChatClient; SessionContexts source | yes | `compaction(trigger, strategy)` and `asyncCompaction(false)` exist; trigger and strategy must be set together. Exception text confirmed from source. |
| 3 | `TurnCountTrigger(n)` fires when `currentTurnCount > maxTurns`; `WindowCompactionStrategy.lastTurns(k)` bounds active view; old events remain | Spring AI Session Compaction; TurnCountTrigger source | yes with nuance | Window keeps last k complete turns and always keeps the newest turn; covered events stay in the log. |
| 4 | Advisors use `getOrder()` and `chain.nextCall`; `ToolCallingAdvisor` auto-registers unless a `ToolAdvisor` exists | Spring AI Advisors / Tool Calling | yes | Exactly one `ToolAdvisor` is allowed; opt out via `AdvisorParams` or property. |
| 5 | Five-argument `ChatClient.builder(model, registry, conventions, toolCallingAdvisorBuilder)` exists | ChatClient/DefaultChatClientBuilder API | yes with caveat | When the tool advisor builder is non-null, its `ToolCallingManager` does not automatically receive the observation registry. The lab uses the four-argument builder and adds `ToolCallingAdvisor.builder().build()` as a default advisor. |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1, Spring AI 2.1.1.
- [x] No legacy chat-memory API is used; session APIs and `ToolCallingAdvisor` are the current 2.1 path.
- [x] Streaming and advisor APIs match Spring AI 2.1.

## Code checks

- [x] Snippets correspond to `chat/ResilientChatModel.java`, `config/AiConfiguration.java`, and `chat/AiChatService.java`.
- [x] `ChatClientsAndModelsTest` (9 tests) covers history, isolation, missing id, compaction, fallback, no-fallback on 401, routing, advisor order, and cancellation.
- [x] `AiWebIntegrationTest` covers session continuity and SSE streaming over the running server.
- [x] `./gradlew --no-daemon clean test build` — 52 tests, 0 failures.

## Findings

1. [minor, applied] Clarified the five-argument builder caveat and that the lab uses the four-argument builder plus a default `ToolCallingAdvisor`, keeping registry wiring explicit.
2. [minor, applied] Clarified that `WindowCompactionStrategy` keeps the last complete turns and always keeps the newest turn, and that `asyncCompaction(false)` is an explicit test setting.
3. [minor, noted] The exact missing-session-id exception text is verified from source and a test rather than prose on the docs page; the chapter cites the behavior and the error names `SESSION_ID_CONTEXT_KEY`.

## Verdict

pass — all five claim groups match the Spring AI 2.1 session, advisor, and client documentation; caveats were applied and the lab passes 52 tests.
