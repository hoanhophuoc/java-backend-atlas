package bible.springai.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class CatalogTools {

    private final CatalogService catalog;

    public CatalogTools(CatalogService catalog) {
        this.catalog = catalog;
    }

    @Tool(name = "lookupBook", description = "Look up a book by id in the caller's tenant catalog.")
    public String lookupBook(
            @ToolParam(description = "Book id such as B-1", required = true) String bookId,
            ToolContext context) {
        String tenant = tenant(context);
        return catalog.find(tenant, bookId)
                .map(book -> "%s|%s|%s|copies=%d".formatted(book.id(), book.title(), book.author(),
                        book.availableCopies()))
                .orElse("BOOK_NOT_FOUND");
    }

    @Tool(name = "reserveBook", description = "Reserve one available copy of a book for the caller.")
    public String reserveBook(
            @ToolParam(description = "Book id such as B-1", required = true) String bookId,
            ToolContext context) {
        String tenant = tenant(context);
        CatalogService.Book book = catalog.reserve(tenant, bookId);
        return "RESERVED:%s:%s:remaining=%d".formatted(book.id(), book.title(), book.availableCopies());
    }

    @Tool(name = "deleteBook", description = "Delete a book from the tenant catalog. Requires approval.",
            requiresConfirmation = true)
    public String deleteBook(
            @ToolParam(description = "Book id such as B-1", required = true) String bookId,
            ToolContext context) {
        return catalog.delete(tenant(context), bookId);
    }

    private String tenant(ToolContext context) {
        if (context == null) {
            throw new IllegalArgumentException("ToolContext is required");
        }
        Object tenant = context.getContext().get("tenantId");
        if (!(tenant instanceof String value) || value.isBlank()) {
            throw new IllegalArgumentException("tenantId is required");
        }
        return value;
    }
}
