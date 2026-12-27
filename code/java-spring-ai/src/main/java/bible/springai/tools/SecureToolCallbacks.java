package bible.springai.tools;

import java.util.Arrays;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;

public final class SecureToolCallbacks {

    private SecureToolCallbacks() {
    }

    public static ToolCallback[] forCatalog(CatalogTools tools, ToolAuditLog auditLog) {
        ToolCallback[] raw = ToolCallbacks.from(tools);
        return Arrays.stream(raw).map(callback -> {
            String name = callback.getToolDefinition().name();
            return switch (name) {
                case "lookupBook" -> new AuthorizedToolCallback(callback, "member", false, false, auditLog);
                case "reserveBook" -> new AuthorizedToolCallback(callback, "member", false, true, auditLog);
                case "deleteBook" -> new AuthorizedToolCallback(callback, "admin", true, true, auditLog);
                default -> new AuthorizedToolCallback(callback, "admin", true, true, auditLog);
            };
        }).toArray(ToolCallback[]::new);
    }
}
