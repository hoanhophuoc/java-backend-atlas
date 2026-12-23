---
id: 13.tool-calling-and-mcp
title: Tool Calling and MCP
part: 13-spring-ai
chapter: 4
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
  spring-ai: 2.1.1
sources: []
prerequisites: []
related: []
tags:
- spring-ai
- mcp
---

# Tool Calling and MCP

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** tool calling lets models act on real systems (DB/APIs/workflows); without schema validation/authorization/limits, tools become injection and abuse vectors.
- **Mental model:** model proposes tool call JSON → app validates schema/authorization/policy → executes tool with least privilege/idempotency → returns result → model continues; MCP standardizes tool/resource servers.
- **Learning outcomes:** define typed tools/functions; implement tool execution/security; use Spring AI tool calling and MCP; handle approvals/audit/idempotency; test tool flows.
- **Prerequisites / artifact:** Spring AI basics, security/authz; lab with read/write tools, validation/authorization, MCP client/server or tool-calling tests.

## 2. How it works (deep dive)

- Tool/function calling: tool schema/description/parameters, model decides calls, JSON argument validation, result formatting, multi-step/iteration limits, final answer synthesis.
- Spring AI tool APIs: `@Tool`/`ToolCallback`/`ToolCallbackProvider`/`ToolCallingChatOptions`, ChatClient tools, function beans, tool context/results; error handling when tool fails/invalid args; observability of tool calls.
- MCP (Model Context Protocol): client/server roles, transports (stdio/SSE/streamable HTTP), tools/resources/prompts, discovery, capability negotiation, security boundaries; Spring AI MCP client/server starters.
- Tool security: least privilege/allowlists, per-user/tenant authorization, no secret exposure, prompt injection from tool outputs/untrusted docs, approval for destructive actions, sandboxing, timeouts/quotas, audit logs.
- Reliable execution: argument re-validation, idempotency keys, transaction boundaries, compensating actions, retries/limits, malicious loops/recursion, rate limiting, human-in-the-loop.
- Tool design: small well-described tools, minimal side effects, clear errors/feedback, pagination/limits, structured results, avoid arbitrary SQL/URL fetchers.
- Testing/eval: mock models returning tool calls, tool unit/integration tests, authorization/negative tests, MCP server contract tests, trace tool latency/errors.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-ai=2.1.1)

- **Version-pinned setup:** Boot 4.2.1, Spring AI 2.1.1 tool/MCP modules, Java 27; MCP server/client sample, Testcontainers/mock model; verify module names/versions.
- **Guided labs:** `@Tool` read + write endpoints with schema/validation/authorization; multi-step tool call test; invalid args/denied tool test; MCP client/server tool discovery; approval/idempotency/audit.
- **Best practices:** tools enforce their own authz; validate args; limit tools/steps; read-only by default; approval for destructive ops; audit/log tool calls; isolate MCP servers.
- **Code module (planned):** `code/java-spring-ai-tools-mcp/` — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Spring AI 2.1.1 tool calling and MCP client/server integration with Spring Boot 4.2.1.
- Tool schemas, security boundaries, and tests.

## 5. Alternatives and trade-offs

- **Function calling vs MCP:** in-app tools are simple/typed; MCP decouples/reuses tools across clients but adds server/protocol/security surface.
- **Read-only tools vs write actions:** read tools are lower risk; write/destructive tools need approval/idempotency/guardrails.
- **Auto-execute vs human approval:** auto is fast/agentic; approval adds safety/compliance but friction/latency.
- **Fine-grained tools vs generic SQL/HTTP tool:** fine-grained limits abuse/auditability; generic tools powerful but dangerous.
- **When not to use tool calling:** deterministic known workflow should be explicit code; tool calling fits open-ended choice.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Model needs app data/actions | Typed `@Tool` with authz + validation | Arbitrary SQL/URL execute tool |
| Destructive/financial action | Human approval + idempotency + audit | Direct auto-execution |
| Reusing tools across clients | MCP servers with scoped capabilities | Unauthenticated broad MCP server |
| Untrusted tool/doc output | Treat as data; validate/escape/injection defenses | Trusting output as instructions |
| Multi-step workflows | Iteration/step limits + timeouts | Unbounded agent loops |

## 7. Production checklist

- [ ] Tools have schema validation, per-user authorization, least privilege, allowlists.
- [ ] Destructive actions require approval/idempotency/audit; step/time/cost limits set.
- [ ] MCP servers authenticated/isolated/versioned; transports secured.
- [ ] Tool errors/timeouts/loops handled gracefully.
- [ ] Tool-call traces/metrics/audit and negative security tests in place.

## 8. Pitfalls

1. **Tool trust bypasses app authz** — model calls admin tool as user; enforce authz inside tool.
2. **Arbitrary SQL/HTTP tool** — injection/exfiltration/SSRF; narrow typed tools/allowlists.
3. **Prompt injection via tool results** — data instructs model; treat as untrusted, escape/limit.
4. **Unbounded tool loops** — cost/latency/damage; step/time/budget limits.
5. **No audit/approval for actions** — can't attribute/mitigate damage; log/approve.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned lab:** typed read/write tools with validation/authorization; model fake issuing tool calls; denied/invalid arg/loop-limit tests; MCP tool discovery; audit/idempotency evidence.
- **Evidence required at verification:** Gradle test output, tool-call traces/audit assertions, and Spring AI/MCP official docs.

## 10. Self-check

1. How does a model tool-calling loop work?
2. Which security checks must live inside each tool?
3. What does MCP add over in-app function tools?
4. How do you limit damage from destructive or looping tool calls?

## 11. Sources

- **Target official sources:** Spring AI 2.1.1 tool calling/MCP docs, Model Context Protocol spec/docs, Spring Boot 4.2.1 AI docs, OWASP LLM Top 10 (excessive agency/prompt injection).
- **Volume books:** AI Engineering; Building LLM Powered Applications; Spring AI in Action.
- **Packet plan:** create `sources/excerpts/13-tool-calling-and-mcp.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
