---
id: packet.13.tool-calling-and-mcp
chapter: 13.tool-calling-and-mcp
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", spring-ai: "2.1.1" }
status: complete
---

# Research Packet: Tool Calling and MCP

## Official excerpts (accessed 2026-12-26)

- Spring AI: Tool Calling — https://docs.spring.io/spring-ai/reference/api/tools.html
  - Tools are declared with `@Tool` and `@ToolParam` (in `org.springframework.ai.tool.annotation`); `ToolCallbacks.from(tools)` converts annotated objects into `ToolCallback` instances; `@Tool` supports `name`, `description`, `returnDirect`, `requiresConfirmation`, and `resultConverter`.
  - `ToolContext` (`org.springframework.ai.chat.model.ToolContext`) carries trusted per-call context separate from model-supplied arguments; tool methods can accept a `ToolContext` parameter.
  - `ChatClient` auto-registers a `ToolCallingAdvisor`; the tool loop sends model tool calls to `ToolCallingManager`, appends tool results, and continues until a final answer or a limit is reached. `ChatModel.getOptions()` must return `ToolCallingChatOptions` for request-level tool callbacks and context to be merged.
  - `ToolCallingManager.builder()` (returning `DefaultToolCallingManager.Builder`) configures `maxCallsPerTool`, `maxTotalToolCalls`, and `onLimitExceeded(ToolCallLimitBehavior.THROW | RETURN_ERROR_RESPONSE)`; defaults are 40 calls per tool and 150 total. On a limit breach the advisor returns a final response with a tool-call-limit message (finish reason `toolCallLimitExceeded`) instead of executing more calls.
  - Responses aggregate token usage across model turns; tool methods can accept `ToolContext` and `@ToolParam` metadata.
- Spring AI: MCP Overview — https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html
  - Spring AI integrates MCP clients and servers through boot starters; MCP servers expose tools, resources, and prompts; clients discover and invoke them over STDIO or Streamable HTTP transports.
  - Server and client SDK versions are aligned by the Spring AI BOM; Spring AI 2.1.1 includes MCP SDK 2.2.1 and fixes MCP HTTP denial-of-service CVEs.
- Spring AI: MCP Annotations Server — https://docs.spring.io/spring-ai/reference/api/mcp/mcp-annotations-server.html
  - Annotated server beans use `@McpTool`, `@McpToolParam`, `@McpResource`, `@McpPrompt`, and `@McpArg`; annotation scanning is enabled with `spring.ai.mcp.server.annotation-scanner.enabled=true`.
  - `McpJsonSchemaGenerator.generateForMethodInput(Method)` generates the input schema for an annotated tool method; `SyncMcpToolMethodCallback(ReturnMode.TEXT, method, target)` invokes it for a `CallToolRequest` and returns a `CallToolResult`.
  - `spring.ai.mcp.server.protocol=STREAMABLE` selects Streamable HTTP for the WebMVC server.
- Spring AI 2.1.1 release — https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now
  - 2.1.1 fixes CVE-2026-59490 (MCP Streamable HTTP idle timeout/limit), CVE-2026-59491 (ParagraphPdfDocumentReader DoS), and CVE-2026-59493 (WebMVC MCP unbounded body); it bundles MCP SDK 2.2.1.
- Model Context Protocol Specification — https://modelcontextprotocol.io/specification/
  - MCP defines client/server roles, tools, resources, prompts, transports, and lifecycle/authorization expectations; servers should authenticate clients and validate request arguments.
- OWASP Top 10 for LLM Applications — https://owasp.org/www-project-top-10-for-large-language-model-applications/
  - Prompt injection and excessive agency are key LLM risks; tool output is untrusted and tools must enforce least privilege, approval, and limits.

## Books (in-scope locators)

- *Spring AI in Action* (2026): tool calling, `@Tool` methods, tool context, MCP server/client integration, and security boundaries.
- *AI Engineering* (2025): ch. 6 on agentic systems, tool use, evaluation, and guardrails.
- *Building LLM Powered Applications*: tool design, authorization, audit, and safe automation patterns.

## Lab evidence (`code/java-spring-ai/`, 2026-12-26)

- `ToolCallingAndMcpTest` (9 tests): `@Tool` schema and confirmation metadata, tenant-scoped lookup with role check, missing tenant denial, idempotent reserve, required idempotency key and invalid argument rejection, admin plus approval for delete, tool loop with aggregated usage, call limit enforcement, and MCP annotation schema plus callback invocation.
- `AuthorizedToolCallback` validates `ToolContext` identity/tenant/role/approval/idempotency before delegating; `ToolAuditLog` records success, denial, error, and idempotent replay.
- `McpCatalogTools` exposes `@McpTool`, `@McpResource`, and `@McpPrompt`; `McpJsonSchemaGenerator` and `SyncMcpToolMethodCallback` are tested.
- `ai/tool-security-policy.md` and `ai/mcp-server-policy.md` define the security defaults.
