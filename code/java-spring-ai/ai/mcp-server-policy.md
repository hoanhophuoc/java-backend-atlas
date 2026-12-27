# MCP Server Configuration Policy

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


Spring AI 2.1 supports STDIO, Streamable HTTP, stateless Streamable HTTP, and modern MCP revisions. Use `spring-ai-starter-mcp-server-webmvc` for a servlet server or `spring-ai-starter-mcp-server` for STDIO.

## Server rules

- Set `spring.ai.mcp.server.protocol=STREAMABLE` for the WebMVC server.
- Enable annotation scanning and expose only annotated `@McpTool`, `@McpResource`, and `@McpPrompt` beans.
- Authenticate and authorize every MCP client. Map the authenticated principal to a trusted tenant context; never trust a tenant supplied by the model.
- Apply argument validation, approval, idempotency, and audit rules from `tool-security-policy.md`.
- Set request body limits, idle timeouts, and session limits. Spring AI 2.1.1 fixes MCP HTTP DoS CVEs; do not run an older 2.1.x patch.
- Validate tool names and schemas at startup with `McpJsonSchemaGenerator`. Keep MCP server and client SDK versions inside the Spring AI 2.1.1 BOM.

## Client rules

- Inject `SyncMcpToolCallbackProvider` explicitly into `ChatClient.defaultTools` or per-call `.tools`; MCP providers are not auto-registered because listing tools performs network I/O.
- Filter and namespace remote tools. Reject name collisions with local tools.
- Treat remote tool output as untrusted data.
