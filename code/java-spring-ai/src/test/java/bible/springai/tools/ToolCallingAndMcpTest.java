package bible.springai.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.method.tool.ReturnMode;
import org.springframework.ai.mcp.annotation.method.tool.SyncMcpToolMethodCallback;
import org.springframework.ai.mcp.annotation.method.tool.utils.McpJsonSchemaGenerator;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallLimitBehavior;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.execution.ToolExecutionException;

import bible.springai.support.ScriptedChatModel;

import io.micrometer.observation.ObservationRegistry;
import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema;

class ToolCallingAndMcpTest {

    private final CatalogService catalog = CatalogService.seeded();
    private final CatalogTools tools = new CatalogTools(catalog);
    private final ToolAuditLog audit = new ToolAuditLog();
    private final Map<String, ToolCallback> callbacks = Arrays.stream(
                    SecureToolCallbacks.forCatalog(tools, audit))
            .collect(Collectors.toMap(callback -> callback.getToolDefinition().name(), Function.identity()));

    private Map<String, Object> memberContext(String tenant, String... extra) {
        return Map.of("tenantId", tenant, "userId", "u-1", "roles", List.of("member"));
    }

    private Map<String, Object> adminContext(String tenant, String idempotencyKey, String approvalId) {
        return Map.of("tenantId", tenant, "userId", "admin-1", "roles", List.of("admin"),
                "idempotencyKey", idempotencyKey, "approvalId", approvalId);
    }

    @Test
    void exposesToolSchemasAndConfirmationMetadata() {
        ToolCallback lookup = callbacks.get("lookupBook");
        ToolCallback delete = callbacks.get("deleteBook");

        assertThat(lookup.getToolDefinition().inputSchema())
                .contains("bookId")
                .contains("required");
        assertThat(lookup.getToolMetadata().requiresConfirmation()).isFalse();
        assertThat(delete.getToolMetadata().requiresConfirmation()).isTrue();
    }

    @Test
    void lookupIsTenantScopedAndRoleChecked() {
        Map<String, Object> member = memberContext("acme");
        String found = callbacks.get("lookupBook").call("{\"bookId\":\"B-1\"}", new ToolContext(member));
        String crossTenant = callbacks.get("lookupBook").call("{\"bookId\":\"G-1\"}", new ToolContext(member));

        assertThat(found).contains("Spring AI in Action");
        assertThat(crossTenant).contains("BOOK_NOT_FOUND");
        assertThat(audit.count("success")).isEqualTo(2);

        Map<String, Object> noRole = Map.of("tenantId", "acme", "userId", "u-2");
        assertThatThrownBy(() -> callbacks.get("lookupBook").call("{\"bookId\":\"B-1\"}",
                new ToolContext(noRole)))
                .isInstanceOf(ToolExecutionException.class);
        assertThat(audit.count("denied")).isEqualTo(1);
    }

    @Test
    void missingTenantContextIsDenied() {
        assertThatThrownBy(() -> callbacks.get("lookupBook").call("{\"bookId\":\"B-1\"}",
                new ToolContext(Map.of("userId", "u-1", "roles", List.of("member")))))
                .isInstanceOf(ToolExecutionException.class);
        assertThat(catalog.find("acme", "B-1")).get().extracting(CatalogService.Book::availableCopies).isEqualTo(2);
    }

    @Test
    void reserveIsIdempotentForSameKey() {
        Map<String, Object> context = Map.of("tenantId", "acme", "userId", "u-1",
                "roles", List.of("member"), "idempotencyKey", "reserve-1");
        ToolCallback reserve = callbacks.get("reserveBook");

        String first = reserve.call("{\"bookId\":\"B-1\"}", new ToolContext(context));
        String replay = reserve.call("{\"bookId\":\"B-1\"}", new ToolContext(context));

        assertThat(first).contains("RESERVED:B-1").contains("remaining=1");
        assertThat(replay).isEqualTo(first);
        assertThat(catalog.find("acme", "B-1")).get().extracting(CatalogService.Book::availableCopies).isEqualTo(1);
        assertThat(audit.count("success")).isEqualTo(1);
        assertThat(audit.count("idempotent_replay")).isEqualTo(1);
    }

    @Test
    void reserveRequiresIdempotencyKeyAndValidArguments() {
        Map<String, Object> noKey = Map.of("tenantId", "acme", "userId", "u-1",
                "roles", List.of("member"));
        assertThatThrownBy(() -> callbacks.get("reserveBook").call("{\"bookId\":\"B-1\"}",
                new ToolContext(noKey)))
                .isInstanceOf(ToolExecutionException.class);

        Map<String, Object> withKey = Map.of("tenantId", "acme", "userId", "u-1",
                "roles", List.of("member"), "idempotencyKey", "bad-args");
        assertThatThrownBy(() -> callbacks.get("reserveBook").call("{\"bookId\":",
                new ToolContext(withKey)))
                .isInstanceOf(ToolExecutionException.class);
        assertThat(catalog.find("acme", "B-1")).get().extracting(CatalogService.Book::availableCopies).isEqualTo(2);
    }

    @Test
    void deleteRequiresAdminRoleApprovalAndIdempotencyKey() {
        ToolCallback delete = callbacks.get("deleteBook");
        Map<String, Object> member = Map.of("tenantId", "acme", "userId", "u-1",
                "roles", List.of("member"), "idempotencyKey", "del-1", "approvalId", "approved-1");
        assertThatThrownBy(() -> delete.call("{\"bookId\":\"B-2\"}", new ToolContext(member)))
                .isInstanceOf(ToolExecutionException.class);

        Map<String, Object> adminNoApproval = Map.of("tenantId", "acme", "userId", "admin-1",
                "roles", List.of("admin"), "idempotencyKey", "del-2");
        assertThatThrownBy(() -> delete.call("{\"bookId\":\"B-2\"}", new ToolContext(adminNoApproval)))
                .isInstanceOf(ToolExecutionException.class);

        String result = delete.call("{\"bookId\":\"B-2\"}",
                new ToolContext(adminContext("acme", "del-3", "approved-2")));
        assertThat(result).contains("DELETED:B-2");
        assertThat(catalog.find("acme", "B-2")).isEmpty();
        assertThat(audit.count("denied")).isEqualTo(2);
    }

    @Test
    void toolLoopExecutesCallbackAndAggregatesUsage() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenToolCall("call-1", "lookupBook", "{\"bookId\":\"B-1\"}", 6, 2)
                .thenRespond("B-1 is Spring AI in Action.", 7, 4);
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(ToolCallingAdvisor.builder().build())
                .defaultTools(callbacks.values().toArray())
                .build();

        ChatResponse response = client.prompt()
                .user("Look up book B-1")
                .toolContext(memberContext("acme"))
                .call()
                .chatResponse();

        assertThat(response.getResult().getOutput().getText()).contains("Spring AI in Action");
        assertThat(model.callCount()).isEqualTo(2);
        assertThat(model.prompts().get(1).getInstructions())
                .anySatisfy(message -> assertThat(message).isInstanceOf(ToolResponseMessage.class)
                        .satisfies(toolMessage -> assertThat(toolMessage.toString()).contains("Spring AI in Action")));
        assertThat(response.getMetadata().getUsage().getTotalTokens()).isEqualTo(19);
        assertThat(audit.count("success")).isEqualTo(1);
    }

    @Test
    void toolLoopStopsAtCallLimit() {
        ScriptedChatModel model = new ScriptedChatModel()
                .thenToolCall("call-1", "lookupBook", "{\"bookId\":\"B-1\"}")
                .thenToolCall("call-2", "lookupBook", "{\"bookId\":\"B-2\"}");
        DefaultToolCallingManager manager = DefaultToolCallingManager.builder()
                .observationRegistry(ObservationRegistry.NOOP)
                .maxTotalToolCalls(1)
                .maxCallsPerTool(1)
                .onLimitExceeded(ToolCallLimitBehavior.THROW)
                .build();
        ChatClient client = ChatClient.builder(model)
                .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(manager).build())
                .defaultTools(callbacks.get("lookupBook"))
                .build();

        ChatResponse limitResponse = client.prompt()
                .user("Look up books")
                .toolContext(memberContext("acme"))
                .call()
                .chatResponse();

        assertThat(limitResponse.getResult().getOutput().getText()).contains("Tool call limit");
        assertThat(model.callCount()).isEqualTo(2);
        assertThat(audit.count("success")).isEqualTo(1);
    }

    @Test
    void mcpAnnotationsExposeSchemaAndCallback() throws Exception {
        Method search = Arrays.stream(McpCatalogTools.class.getDeclaredMethods())
                .filter(method -> method.getName().equals("search"))
                .findFirst()
                .orElseThrow();
        Method bookResource = Arrays.stream(McpCatalogTools.class.getDeclaredMethods())
                .filter(method -> method.getName().equals("bookResource"))
                .findFirst()
                .orElseThrow();
        Method recommend = Arrays.stream(McpCatalogTools.class.getDeclaredMethods())
                .filter(method -> method.getName().equals("recommend"))
                .findFirst()
                .orElseThrow();

        assertThat(search.getAnnotation(McpTool.class).name()).isEqualTo("catalog_search");
        assertThat(bookResource.getAnnotation(McpResource.class).uri()).isEqualTo("catalog://{tenantId}/{bookId}");
        assertThat(recommend.getAnnotation(McpPrompt.class).name()).isEqualTo("recommend-book");

        String schema = McpJsonSchemaGenerator.generateForMethodInput(search);
        assertThat(schema).contains("tenantId").contains("query").contains("required");

        McpCatalogTools mcpTools = new McpCatalogTools(catalog);
        SyncMcpToolMethodCallback callback = new SyncMcpToolMethodCallback(ReturnMode.TEXT, search, mcpTools);
        McpSchema.CallToolRequest request = McpSchema.CallToolRequest.builder("catalog_search")
                .arguments(Map.of("tenantId", "acme", "query", "Spring"))
                .build();
        McpSchema.CallToolResult result = callback.apply(mock(McpSyncServerExchange.class), request);

        assertThat(result.isError()).isNotEqualTo(Boolean.TRUE);
        assertThat(((McpSchema.TextContent) result.content().getFirst()).text()).contains("B-1:Spring AI in Action");
        assertThat(mcpTools.bookResource("acme", "B-1")).contains("Spring AI in Action");
        assertThat(mcpTools.recommend("Spring AI").messages()).isNotEmpty();
    }
}
