package atlas.springai.tools;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.execution.ToolExecutionException;
import org.springframework.ai.tool.metadata.ToolMetadata;

/**
 * Security wrapper for a ToolCallback. It checks identity, role, approval, and
 * idempotency from the trusted ToolContext before delegating the call.
 */
public class AuthorizedToolCallback implements ToolCallback {

    private final ToolCallback delegate;
    private final String requiredRole;
    private final boolean approvalRequired;
    private final boolean mutating;
    private final ToolAuditLog auditLog;
    private final Map<String, String> idempotentResults = new ConcurrentHashMap<>();

    public AuthorizedToolCallback(ToolCallback delegate, String requiredRole,
            boolean approvalRequired, boolean mutating, ToolAuditLog auditLog) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.requiredRole = requiredRole;
        this.approvalRequired = approvalRequired;
        this.mutating = mutating;
        this.auditLog = Objects.requireNonNull(auditLog, "auditLog");
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public String call(String toolInput) {
        return call(toolInput, new ToolContext(Map.of()));
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {
        String toolName = getToolDefinition().name();
        Map<String, Object> context = toolContext == null ? Map.of() : toolContext.getContext();
        String userId = stringValue(context, "userId");
        String tenantId = stringValue(context, "tenantId");
        try {
            require(userId, "userId is required");
            require(tenantId, "tenantId is required");
            if (!hasRole(context, requiredRole)) {
                throw new SecurityException("Role " + requiredRole + " is required");
            }
            if (approvalRequired && isBlank(stringValue(context, "approvalId"))) {
                throw new SecurityException("Approval id is required for " + toolName);
            }
            if (mutating) {
                String idempotencyKey = stringValue(context, "idempotencyKey");
                require(idempotencyKey, "idempotencyKey is required for " + toolName);
                String cacheKey = tenantId + "|" + userId + "|" + toolName + "|" + idempotencyKey;
                String previous = idempotentResults.get(cacheKey);
                if (previous != null) {
                    auditLog.record(toolName, tenantId, userId, "idempotent_replay", "key=" + idempotencyKey);
                    return previous;
                }
                String result = delegate.call(toolInput, toolContext);
                idempotentResults.put(cacheKey, result);
                auditLog.record(toolName, tenantId, userId, "success", "key=" + idempotencyKey);
                return result;
            }
            String result = delegate.call(toolInput, toolContext);
            auditLog.record(toolName, tenantId, userId, "success", "read");
            return result;
        }
        catch (SecurityException | IllegalArgumentException ex) {
            auditLog.record(toolName, tenantId, userId, "denied", ex.getMessage());
            throw new ToolExecutionException(getToolDefinition(), ex);
        }
        catch (ToolExecutionException ex) {
            auditLog.record(toolName, tenantId, userId, "denied", ex.getMessage());
            throw ex;
        }
        catch (RuntimeException ex) {
            auditLog.record(toolName, tenantId, userId, "error", ex.getClass().getSimpleName());
            throw new ToolExecutionException(getToolDefinition(), ex);
        }
    }

    private static String stringValue(Map<String, Object> context, String key) {
        Object value = context.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static void require(String value, String message) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(message);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean hasRole(Map<String, Object> context, String role) {
        Object roles = context.get("roles");
        if (roles instanceof Collection<?> collection) {
            return collection.stream().map(String::valueOf).anyMatch(role::equals);
        }
        if (roles instanceof String value) {
            return Arrays.stream(value.split(",")).map(String::trim).anyMatch(role::equals);
        }
        return false;
    }
}
