---
chapter: 13.tool-calling-and-mcp
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Tool Calling and MCP

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | `@Tool`/`@ToolParam`, `ToolCallbacks.from`, `requiresConfirmation`, `ToolContext` in `org.springframework.ai.chat.model` | Spring AI Tool Calling | yes | Annotations live in `org.springframework.ai.tool.annotation`; `@Tool` supports name, description, returnDirect, requiresConfirmation, resultConverter. |
| 2 | `ToolCallingAdvisor` auto-registration unless a `ToolAdvisor` exists; `ToolCallingChatOptions` needed for tool callbacks/context | Spring AI Tool Calling / Advisors | yes with nuance | Exactly one `ToolAdvisor` is allowed; opt out via `AdvisorParams` or property. The `getOptions()` requirement follows from `instanceof ToolCallingChatOptions` checks and provider options; verified by the lab tests. |
| 3 | `DefaultToolCallingManager`/`ToolCallingManager.builder()` limits and limit behavior | Spring AI Tool Calling, `ToolCallLimitBehavior` Javadoc | yes | Documented entry point is `ToolCallingManager.builder()`; defaults 40 per tool/150 total; THROW default. Limit breach returns a response with `toolCallLimitExceeded` finish reason and the limit message. |
| 4 | MCP annotations, scanner, STREAMABLE protocol, schema generator, callback, SDK 2.2.1 | Spring AI MCP Annotations Server / Overview / 2.1.1 release | yes | Property `spring.ai.mcp.server.annotation-scanner.enabled`; unset protocol defaults to deprecated SSE, so `STREAMABLE` is required; callback constructor `(ReturnMode, Method, Object)` confirmed; SDK 2.2.1 confirmed. |
| 5 | 2.1.1 fixes CVE-2026-59490, CVE-2026-59491, CVE-2026-59493 | Spring AI 2.1.1 release blog and advisories | yes | Affected 2.1.0/2.0.0–2.0.3; fixed in 2.1.1 and 2.0.4. |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: Java 27, Spring Boot 4.2.1, Spring AI 2.1.1.
- [x] MCP SDK 2.2.1 is aligned by the Spring AI BOM; chapter warns against independent/older MCP versions.
- [x] No legacy tool API or deprecated MCP transport is recommended; Streamable HTTP is selected explicitly.

## Code checks

- [x] Snippets correspond to `tools/CatalogTools.java`, `tools/AuthorizedToolCallback.java`, `tools/SecureToolCallbacks.java`, `tools/McpCatalogTools.java`, and `application.yml`.
- [x] `ToolCallingAndMcpTest` (9 tests) covers schema/confirmation, tenant-scoped lookup, role denial, missing tenant, idempotent reserve, idempotency/argument validation, admin+approval delete, tool loop usage, call limit, and MCP schema/callback.
- [x] `./gradlew --no-daemon clean test build` — 52 tests, 0 failures.

## Findings

1. [minor, applied] Clarified that `ToolCallingManager.builder()` is the documented entry point (the lab calls the equivalent `DefaultToolCallingManager.builder()`), that defaults are 40 per tool and 150 total, and that the breach returns a `toolCallLimitExceeded` response; also named the `org.springframework.ai.tool.annotation` package.
2. [minor, applied] MCP recovery note: unset protocol defaults to deprecated SSE, so setting `STREAMABLE` is required; packet and chapter reflect the annotation scanner property and 2.1.1 CVE fixes.
3. [minor, noted] The exact "`getOptions()` must return `ToolCallingChatOptions`" rule is an implementation consequence verified in the lab (tests failed with plain `ChatOptions` and passed after returning `ToolCallingChatOptions`) rather than a sentence in the reference docs.

## Verdict

pass — all five claim groups match Spring AI 2.1 tool and MCP documentation plus the 2.1.1 security release; nuances were applied and the lab passes 52 tests.
