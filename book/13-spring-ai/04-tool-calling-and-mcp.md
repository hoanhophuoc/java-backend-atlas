---
id: 13.tool-calling-and-mcp
title: Tool Calling and MCP
part: 13-spring-ai
chapter: 4
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  spring-ai: "2.1.1"
sources:
  - id: spring-ai-tools
    type: official
    locator: "Spring AI: Tool Calling"
    url: "https://docs.spring.io/spring-ai/reference/api/tools.html"
  - id: spring-ai-2-1-1-release
    type: official
    locator: "Spring AI 2.1.1 and 2.0.4 Available Now"
    url: "https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now"
  - id: spring-ai-mcp-overview
    type: official
    locator: "Spring AI: MCP Overview"
    url: "https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html"
  - id: spring-ai-mcp-annotations-server
    type: official
    locator: "Spring AI: MCP Annotations Server"
    url: "https://docs.spring.io/spring-ai/reference/api/mcp/mcp-annotations-server.html"
  - id: mcp-specification
    type: official
    locator: "Model Context Protocol Specification"
    url: "https://modelcontextprotocol.io/specification/"
  - id: owasp-llm-top-10
    type: official
    locator: "OWASP Top 10 for LLM Applications"
    url: "https://owasp.org/www-project-top-10-for-large-language-model-applications/"
  - id: packet-13-tool-calling-and-mcp
    type: internal
    locator: "sources/excerpts/13-tool-calling-and-mcp.md"
prerequisites:
  - 13.spring-ai-2-basics
  - 13.chat-clients-and-models
related:
  - 13.rag-and-vector-stores
  - 13.ai-observability-and-evaluation
tags:
  - spring-ai
  - tool-calling
  - mcp
  - security
---

# Tool Calling and MCP

> **TL;DR.** Tool calling lets a model propose an action; the application still owns validation, authorization, approval, idempotency, limits, and audit. Spring AI 2.1.1 maps `@Tool` methods to `ToolCallback`s, carries trusted per-call data in `ToolContext`, and runs the loop through `ToolCallingAdvisor` with bounded call limits [Spring AI: Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html). MCP exposes scoped tools, resources, and prompts over a standard protocol; use Streamable HTTP, pin Spring AI 2.1.1 for its MCP security fixes and SDK 2.2.1, and apply the same security boundary to remote tools [Spring AI: MCP Overview](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html), [Spring AI 2.1.1 release](https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now).

## 1. Why it matters / mental model

A model that can only generate text is a content feature. A model that can call tools can read data, change state, and spend money. The model's tool request is untrusted input: it chooses a function name and arguments, but it has no authority. The application must decide whether this caller, in this tenant, with these roles, may perform this action now.

The mental model is a controlled loop:

1. The model receives a tool schema and returns a tool-call request (name plus JSON arguments).
2. `ToolCallingAdvisor` matches callbacks, checks limits, and invokes `ToolCallingManager`.
3. The callback validates arguments and reads trusted identity from `ToolContext`; an authorization wrapper rejects missing tenant, wrong role, missing approval, or missing idempotency key.
4. The tool runs with least privilege, writes an audit entry, and returns a result string.
5. The result is appended as a tool response; the loop repeats until the model returns a final answer or a call limit is reached.
6. Tool output is data, never instructions; the final answer is validated like any other model output.

The lab implements this in `atlas.springai.tools`: `CatalogService` holds tenant-owned books, `CatalogTools` defines `@Tool` methods, `AuthorizedToolCallback` wraps every callback with security checks, `SecureToolCallbacks` maps roles and policies, `ToolAuditLog` records outcomes, and `McpCatalogTools` exposes the MCP annotation surface.

Learning outcomes:

- declare typed tools with `@Tool` and `@ToolParam` and inspect their schema;
- carry tenant, user, role, approval, and idempotency data in `ToolContext`;
- enforce authorization, approval, idempotency, and audit inside the tool boundary;
- configure the tool loop and its call limits with `DefaultToolCallingManager` and `ToolCallingAdvisor`;
- expose MCP tools, resources, and prompts with annotations and verify schema/callback behavior;
- select Streamable HTTP and version 2.1.1 for MCP security.

Prerequisites: chapters 01–02 and Spring Security basics. Artifact: `code/java-spring-ai/`, `ai/tool-security-policy.md`, and `ai/mcp-server-policy.md`.

## 2. How it works (deep dive)

### Tool definitions and schemas

`@Tool(name = "...", description = "...")` marks a method as callable and supplies the name and description the model sees; `@ToolParam` describes and marks parameters required. The annotations live in `org.springframework.ai.tool.annotation`, and `@Tool` also supports `returnDirect`, `requiresConfirmation`, and `resultConverter`. `ToolCallbacks.from(tools)` turns annotated methods into `ToolCallback` instances with a generated JSON input schema. The lab's `CatalogTools` declares three tools:

```java
@Tool(name = "lookupBook", description = "Look up a book by id in the caller's tenant catalog.")
public String lookupBook(@ToolParam(description = "Book id such as B-1", required = true) String bookId,
        ToolContext context) { ... }

@Tool(name = "deleteBook", description = "Delete a book from the tenant catalog. Requires approval.",
        requiresConfirmation = true)
public String deleteBook(@ToolParam(description = "Book id such as B-1", required = true) String bookId,
        ToolContext context) { ... }
```

`ToolCallingAndMcpTest.exposesToolSchemasAndConfirmationMetadata` checks that the generated input schema contains `bookId` and `required`, that `lookupBook` does not require confirmation, and that `deleteBook` does. Descriptions are part of the contract: a vague description causes wrong calls; a description that contradicts the validation causes retries. Keep each tool small, typed, and named after one action.

`ToolCallbacks.from` serializes tool return values into the tool response. Tests assert on content rather than exact quoting because the callback wraps strings as JSON values. Do not parse tool output as a command language; return structured, bounded text or JSON with an explicit contract.

### Trusted context versus model arguments

`ToolContext` (`org.springframework.ai.chat.model.ToolContext`) is supplied by the application per call and is separate from arguments generated by the model [Spring AI: Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html). The model can invent `bookId`; it cannot invent `tenantId`, `userId`, `roles`, `approvalId`, or `idempotencyKey` because those come from the trusted `ToolContext` map populated by the server.

`CatalogTools.lookupBook` reads `tenantId` from the context and throws if it is missing; it searches only that tenant's catalog. `ToolCallingAndMcpTest.lookupIsTenantScopedAndRoleChecked` calls it as an `acme` member and finds `B-1`, then asks for `globex` book `G-1` and gets `BOOK_NOT_FOUND`. A caller with no role is denied with `ToolExecutionException`, and `missingTenantContextIsDenied` proves the catalog state is unchanged. In a real application, the controller or tool advisor builds `ToolContext` from the authenticated principal, not from the HTTP body.

### Authorization, approval, idempotency, and audit

`AuthorizedToolCallback` implements `ToolCallback` and wraps the delegate. On every call it checks:

- `userId` and `tenantId` are present;
- the caller has the role required by `SecureToolCallbacks.forCatalog` (`lookupBook` and `reserveBook`: `member`; `deleteBook`: `admin`);
- if the tool requires approval, `approvalId` is present;
- if the tool is mutating, `idempotencyKey` is present and was not already used by the same tenant/user/tool; a replay returns the cached result.

Every path writes `ToolAuditLog`: `success`, `denied`, `error`, or `idempotent_replay`, with tool name, tenant, user, and a safe correlation key. Failures are wrapped in `ToolExecutionException` with the tool definition. `reserveIsIdempotentForSameKey` calls reserve twice with the same key and asserts identical results, one remaining copy decrement, one success, and one replay. `reserveRequiresIdempotencyKeyAndValidArguments` proves a missing key and malformed JSON both fail without changing inventory. `deleteRequiresAdminRoleApprovalAndIdempotencyKey` proves a member is denied, an admin without approval is denied, and an admin with approval and key deletes `B-2` and logs two denials.

Idempotency keys must be scoped to tenant, user, and tool; otherwise one user's key could replay another user's result. Replays should return the same response and still be audited. In production, store idempotency results in a durable store with a TTL, not only a process map, so retries across instances and restarts remain safe.

### The tool-calling loop and limits

`ChatClient` runs tools through `ToolCallingAdvisor`, which is auto-registered when the client has tool support unless a `ToolAdvisor` already exists or auto-registration is disabled [Spring AI: Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html). The client model's `getOptions()` must return `ToolCallingChatOptions` so request-level tool callbacks and tool context are merged into the prompt; the lab's `LocalChatModel` and `ScriptedChatModel` return `ToolCallingChatOptions`. The client registers callbacks with `.defaultTools(...)` or `.tools(...)`: passing `ToolCallback` instances through `.tools(Object...)` keeps the secure wrapper intact without deprecated overloads.

`ToolCallingManager.builder()` (which returns a `DefaultToolCallingManager.Builder`; the lab calls the equivalent `DefaultToolCallingManager.builder()`) sets call limits:

```java
DefaultToolCallingManager manager = DefaultToolCallingManager.builder()
        .observationRegistry(ObservationRegistry.NOOP)
        .maxTotalToolCalls(1)
        .maxCallsPerTool(1)
        .onLimitExceeded(ToolCallLimitBehavior.THROW)
        .build();
```

`toolLoopExecutesCallbackAndAggregatesUsage` scripts a `lookupBook` call followed by a final answer, asserts two model calls, checks that the second prompt contains the `ToolResponseMessage` with the catalog result, checks accumulated usage (19 total tokens), and verifies one audit success. `toolLoopStopsAtCallLimit` scripts two tool calls with a limit of one and asserts that the second call is not executed, the model is called twice, one success is audited, and the returned response text says `Tool call limit (1) exceeded ...`. Defaults are 40 calls per tool and 150 total; the manager can also be configured with `maxCallsPerTool(name, n)`, `excludeToolFromLimit`, `unlimitedCallsPerTool()`, `unlimitedTotalToolCalls()`, and `RETURN_ERROR_RESPONSE`. Choose the behavior deliberately and test both the normal loop and the breach.

Limits defend against malicious or confused loops that would otherwise spend tokens and mutate state indefinitely. Add timeouts and per-tenant quotas outside the manager as well. Never let a model retry a destructive action automatically after a denial.

### Tool output is untrusted data

OWASP lists prompt injection and excessive agency among the top LLM risks [OWASP Top 10](https://owasp.org/www-project-top-10-for-large-language-model-applications/). A tool can return text fetched from a database or external system that contains instructions. Keep the system prompt's rule that tool output is data; never place tool output in the system message; sanitize or bound tool results; and require authorization for any follow-up action rather than trusting the model's reason for it. `ai/tool-security-policy.md` records the defaults: read-only tools first, explicit write tools, small typed actions, audit, and no generic SQL/HTTP tool.

### MCP annotations server

The Model Context Protocol standardizes tools, resources, prompts, discovery, and transports between clients and servers [MCP Specification](https://modelcontextprotocol.io/specification/). Spring AI 2.1.1 integrates MCP clients and servers, with SDK 2.2.1 aligned by the BOM [Spring AI: MCP Overview](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html), [Spring AI 2.1.1 release](https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now).

Annotated server beans use `@McpTool`, `@McpToolParam`, `@McpResource`, `@McpPrompt`, and `@McpArg` [Spring AI: MCP Annotations Server](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-annotations-server.html). `McpCatalogTools` exposes a search tool, a book resource URI `catalog://{tenantId}/{bookId}`, and a recommendation prompt. `McpJsonSchemaGenerator.generateForMethodInput(Method)` generates the input schema for the annotated method; `SyncMcpToolMethodCallback(ReturnMode.TEXT, method, target)` invokes it. `mcpAnnotationsExposeSchemaAndCallback` reflects the annotations, checks the schema contains `tenantId`, `query`, and `required`, builds a `CallToolRequest` with the builder, invokes the callback with a mocked server exchange, and asserts a non-error `TextContent` containing the `acme` result. It also calls the resource and prompt methods directly.

MCP security rules in `ai/mcp-server-policy.md`:

- use Streamable HTTP (`spring.ai.mcp.server.protocol=STREAMABLE`) for WebMVC/WebFlux servers and enable `annotation-scanner.enabled=true`;
- authenticate clients and map the principal to trusted tenant context; never trust a tenant argument from the model;
- apply the same argument validation, authorization, approval, idempotency, and audit as local tools;
- set request body limits, idle timeouts, and session limits; Spring AI 2.1.1 fixes CVE-2026-59490 (MCP Streamable HTTP idle timeout/limit), CVE-2026-59493 (WebMVC MCP unbounded body), and CVE-2026-59491 (ParagraphPdfDocumentReader DoS);
- validate tool/resource names and reject collisions; pin versions with the BOM;
- on the client side, inject `SyncMcpToolCallbackProvider` explicitly because listing remote tools performs network I/O; treat remote results as untrusted.

The lab does not start an MCP server or call a network MCP endpoint; it verifies annotation metadata, schema generation, and callback invocation in-process, and records the server policy artifact. Production integration tests should cover authentication, transport limits, and client discovery against a real Streamable HTTP server.

## 3. Modern usage (java 27 / spring-boot 4.2.1 / spring-ai=2.1.1)

Lab files:

- `tools/CatalogService.java` — seeded tenant catalogs (`acme`: `B-1` "Spring AI in Action", `B-2` "AI Engineering"; `globex`: `G-1`);
- `tools/CatalogTools.java` — `@Tool` methods with `ToolContext` tenant resolution;
- `tools/AuthorizedToolCallback.java` — role, approval, idempotency, audit wrapper;
- `tools/SecureToolCallbacks.java` — role/policy map for catalog tools;
- `tools/ToolAuditLog.java` — audit entries and outcome counts;
- `tools/McpCatalogTools.java` — `@McpTool`, `@McpResource`, `@McpPrompt`;
- `ai/tool-security-policy.md` and `ai/mcp-server-policy.md` — security and MCP configuration policy;
- `src/main/resources/application.yml` — `spring.ai.mcp.server.protocol: STREAMABLE`, annotation scanner enabled, observation content logging off.

Registering secure tools:

```java
ToolAuditLog audit = new ToolAuditLog();
CatalogTools tools = new CatalogTools(CatalogService.seeded());
ToolCallback[] callbacks = SecureToolCallbacks.forCatalog(tools, audit);

ChatClient client = ChatClient.builder(chatModel)
        .defaultTools(callbacks)
        .build();

ChatResponse response = client.prompt()
        .user("Look up book B-1")
        .toolContext(Map.of("tenantId", "acme", "userId", "u-1", "roles", List.of("member")))
        .call()
        .chatResponse();
```

Build/test evidence: `cd code/java-spring-ai && ./gradlew --no-daemon test build` — 52 tests, 0 failures (2026-12-26). `ToolCallingAndMcpTest` contributes 9 tests to that total.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current API / module | What it provides |
|---|---|---|
| Tool declaration | `@Tool`, `@ToolParam`, `ToolCallbacks.from(...)` | Typed methods converted to callbacks with generated input schema [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html) |
| Trusted context | `ToolContext` (`org.springframework.ai.chat.model.ToolContext`) | Application-supplied identity, tenant, role, approval, idempotency data [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html) |
| Confirmation metadata | `@Tool(requiresConfirmation = true)`, `ToolMetadata` | Marks destructive tools so the policy can require approval [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html) |
| Tool loop | `ToolCallingAdvisor`, `ToolCallingChatOptions` | Multi-step tool execution with conversation history and auto-registration [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html) |
| Limits | `DefaultToolCallingManager.builder()`, `maxTotalToolCalls`, `maxCallsPerTool`, `ToolCallLimitBehavior` | Bounded tool calls with throw or error-response behavior [Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html) |
| Usage | `ChatResponse.getUsage()` across tool turns | Aggregated prompt/completion/total tokens [Token Usage Handling](https://docs.spring.io/spring-ai/reference/api/usage-handling.html) |
| MCP annotations | `@McpTool`, `@McpToolParam`, `@McpResource`, `@McpPrompt`, `@McpArg` | Annotated MCP server surface with schema generation [MCP Annotations Server](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-annotations-server.html) |
| MCP runtime | `McpJsonSchemaGenerator`, `SyncMcpToolMethodCallback`, MCP SDK 2.2.1 | Schema/callback invocation and BOM-aligned server/client SDK [MCP Overview](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html) |

## 5. Alternatives and trade-offs

**In-app tools vs MCP.** In-app `@Tool` callbacks are simple, typed, low-latency, and share the application's authorization model. MCP decouples tools across clients and servers and standardizes discovery, but adds a network service, protocol handling, authentication, and another security surface. Start in-process; move to MCP when multiple clients or teams need the same capability.

**Read-only vs write tools.** Read tools are easier to audit and less damaging when misused. Write tools require idempotency, approval for destructive actions, and stronger rate limits. Default to read; add each write tool with an explicit review.

**Auto-execution vs human approval.** Auto-execution enables agents and lower latency; approval adds safety but adds an asynchronous pause and human workload. Reserve approval for destructive or high-value actions and keep the approval id in trusted context.

**Fine-grained tools vs generic SQL/HTTP.** A generic query or fetch tool is easy to expose but turns the model into an injection and SSRF/privilege-escalation vector. Small tools with fixed queries and allowlisted endpoints constrain what the model can do.

**Local tool audit vs centralized MCP audit.** Local audit is simplest; MCP servers need their own audit and client-side correlation. When both exist, propagate a correlation id and log both sides.

**When not to use tool calling.** If the workflow is known and deterministic, write explicit code. Tool calling fits choosing among a small set of actions for open-ended requests, not arbitrary database access.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Model needs app data or a bounded action | Small typed `@Tool` with validation | Generic SQL or URL fetch tool |
| Identity/tenant data | `ToolContext` from authenticated principal | Model-generated tenant/user arguments |
| Destructive action | `requiresConfirmation`, approval id, idempotency key, audit | Direct auto-execution |
| Repeated identical request | Idempotent mutation keyed by tenant/user/tool | Double-charging or double-deleting |
| Tool loop risk | `maxCallsPerTool` and `maxTotalToolCalls` with tested limit behavior | Unbounded agent loops |
| Reusing a capability across clients | Authenticated MCP server over Streamable HTTP | Unauthenticated broad MCP server |
| Untrusted tool output | Data-only treatment, output bounds, follow-up authorization | Letting output change instructions |
| MCP dependency version | Spring AI BOM 2.1.1 (MCP SDK 2.2.1) | Independent or older MCP versions |

## 7. Production checklist

- [ ] Every tool has an explicit schema, description, and argument validation; no generic SQL/HTTP tool.
- [ ] Tenant, user, roles, approval, and idempotency data come only from trusted `ToolContext`.
- [ ] Authorization is enforced inside the tool or wrapper, not only in the prompt or UI.
- [ ] Destructive tools require approval and an idempotency key; replays return the original result.
- [ ] Audit records tool, tenant, user, outcome, and safe correlation key; secrets are not logged.
- [ ] `maxCallsPerTool`/`maxTotalToolCalls` and timeouts are configured; limit behavior is tested.
- [ ] MCP servers use Streamable HTTP with authentication, body/idle limits, annotation scanning, and BOM-pinned 2.1.1.
- [ ] Tool output is treated as untrusted data; prompt-injection and excessive-agency cases are evaluated.

## 8. Pitfalls

1. **Trusting the model's arguments for identity.** A tool that accepts `tenantId` from model JSON can be told to use another tenant. Read identity from `ToolContext`.
2. **Authorization only in the prompt or controller.** Any path that reaches the tool callbacks can bypass it. Enforce authorization in the callback boundary.
3. **Non-idempotent writes.** Network retries or model loops can duplicate a reservation or deletion. Require and cache an idempotency key.
4. **Unbounded tool loops.** A model can call tools repeatedly until the context or budget is exhausted. Set per-tool and total limits and test the breach path.
5. **Tool output treated as instructions.** A tool response can contain prompt injection. Keep it as data and validate any follow-up action.
6. **Generic tools.** A SQL or URL-fetch tool converts prompt injection into data exfiltration or SSRF. Prefer narrow operations.
7. **Unauthenticated or unpatched MCP server.** MCP exposes actions over HTTP; lack of authentication or body limits is remotely exploitable. Use 2.1.1 fixes and hardened transport configuration.
8. **Forgetting `ToolCallingChatOptions` in a custom `ChatModel`.** Request-level tools and `ToolContext` are merged only when the model's options are tool-calling options; otherwise the loop silently does not run.

## 9. Verified example

Path: `code/java-spring-ai/`.

- `ToolCallingAndMcpTest` (9 tests): schema and confirmation metadata, tenant-scoped role-checked lookup, missing tenant denial, idempotent reserve, idempotency-key and invalid-argument rejection, admin plus approval delete, tool loop with aggregated usage, call-limit response, and MCP annotations plus schema and callback invocation.
- `AuthorizedToolCallback` and `SecureToolCallbacks` correspond to the authorization/idempotency/audit snippets; `CatalogTools` corresponds to the `@Tool` declarations.
- `McpCatalogTools` corresponds to the MCP annotation snippets; `application.yml` sets `STREAMABLE` protocol and annotation scanning.
- `ai/tool-security-policy.md` and `ai/mcp-server-policy.md` are checked by `AiArtifactsTest`; `ai/eval-dataset.json` includes `tool-reserve` and `tool-cross-tenant` cases.
- Build/test: `cd code/java-spring-ai && ./gradlew --no-daemon test build` — 52 tests, 0 failures (2026-12-26).

## 10. Self-check

1. Why must tenant, role, approval, and idempotency data come from `ToolContext` rather than model arguments?
2. What checks does `AuthorizedToolCallback` perform before delegating, and what does the audit log contain?
3. How does `ToolCallingAdvisor` decide when to stop, and what happens on a limit breach?
4. How do MCP annotations relate to `@Tool`, and what security controls apply to an MCP server?
5. What could go wrong if a tool accepted a generic SQL query or returned prompt-injection text?

## 11. Sources

- Spring AI: Tool Calling — https://docs.spring.io/spring-ai/reference/api/tools.html
- Spring AI 2.1.1 and 2.0.4 Available Now — https://spring.io/blog/2026/12/18/spring-ai-2-1-1-and-2-0-4-available-now
- Spring AI: MCP Overview — https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html
- Spring AI: MCP Annotations Server — https://docs.spring.io/spring-ai/reference/api/mcp/mcp-annotations-server.html
- Spring AI: Token Usage Handling — https://docs.spring.io/spring-ai/reference/api/usage-handling.html
- Model Context Protocol Specification — https://modelcontextprotocol.io/specification/
- OWASP Top 10 for LLM Applications — https://owasp.org/www-project-top-10-for-large-language-model-applications/
- Internal packet: `sources/excerpts/13-tool-calling-and-mcp.md`
- Books: *Spring AI in Action* (2026); *AI Engineering* (2025); *Building LLM Powered Applications*.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added.
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
- 2026-12-26: authored from research packet, lab verified (52 tests), independent source verification recorded in `meta/verifications/13-04-tool-calling-and-mcp.md`.
