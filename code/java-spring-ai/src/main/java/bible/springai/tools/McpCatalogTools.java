package bible.springai.tools;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

/**
 * MCP annotation surface for the catalog. In production the tenant comes from
 * the authenticated server context, not from an untrusted model argument.
 */
public class McpCatalogTools {

    private final CatalogService catalog;

    public McpCatalogTools(CatalogService catalog) {
        this.catalog = catalog;
    }

    @McpTool(name = "catalog_search", description = "Search books in a tenant catalog by title keyword.")
    public String search(
            @McpToolParam(description = "Tenant id", required = true) String tenantId,
            @McpToolParam(description = "Title keyword", required = true) String query) {
        List<CatalogService.Book> books = catalog.search(tenantId, query);
        return books.stream()
                .map(book -> book.id() + ":" + book.title())
                .reduce((left, right) -> left + "; " + right)
                .orElse("NO_MATCH");
    }

    @McpResource(uri = "catalog://{tenantId}/{bookId}", name = "catalog-book",
            description = "Read a catalog book record by tenant and book id.")
    public String bookResource(String tenantId, String bookId) {
        return catalog.find(tenantId, bookId)
                .map(book -> "%s|%s|%s|copies=%d".formatted(book.id(), book.title(), book.author(),
                        book.availableCopies()))
                .orElse("BOOK_NOT_FOUND");
    }

    @McpPrompt(name = "recommend-book", description = "Build a recommendation prompt for a topic.")
    public GetPromptResult recommend(@McpArg(name = "topic", description = "Topic", required = true) String topic) {
        return GetPromptResult.builder(List.of(
                new PromptMessage(Role.USER, TextContent.builder("Recommend one book about " + topic + ".").build())))
                .description("Recommendation prompt")
                .build();
    }
}
