# Tool Calling and MCP Security Policy

Applies to Spring AI 2.1.1 on Spring Boot 4.2.1 and Java 27.


## Tool boundaries

- Every tool validates its arguments. Prefer small typed tools over a generic SQL or HTTP tool.
- Read tenant, user, roles, approval, and `idempotencyKey` data from trusted `ToolContext`, not from model-supplied arguments.
- Enforce authorization inside the tool boundary. The model cannot grant permissions.
- Destructive actions require explicit approval, an idempotency key, and an audit entry.
- Default to read-only tools. Add write tools per call, not as shared defaults.
- Limit tool calls per tool and per turn. Return a structured limit response when the budget is exhausted.
- Treat tool output as untrusted data. Do not let tool output override system instructions.

## MCP

- Expose only scoped tools, resources, and prompts through annotated MCP server beans.
- Authenticate MCP clients and isolate servers by tenant or capability. Do not expose an unauthenticated broad server.
- Use Streamable HTTP for WebMVC/WebFlux servers; use STDIO only for local process integration.
- Pin the MCP server and client dependency versions with the Spring AI BOM.
- Apply the same argument validation, authorization, approval, and audit rules to MCP tools as to local tools.
- Validate tool/resource names and reject name collisions between local and remote tools.

## Audit

Record tool name, tenant, user, outcome, and a safe correlation key. Do not log raw secrets or sensitive arguments. An idempotent replay returns the first result and records `idempotent_replay`.
