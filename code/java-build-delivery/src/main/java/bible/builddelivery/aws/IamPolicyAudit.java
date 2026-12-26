package bible.builddelivery.aws;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class IamPolicyAudit {

    private IamPolicyAudit() {
    }

    public static List<String> audit(Map<String, Object> policy) {
        List<String> findings = new ArrayList<>();
        List<Map<String, Object>> statements = statements(policy.get("Statement"));
        if (statements.isEmpty()) {
            findings.add("policy must contain at least one statement");
        }
        for (Map<String, Object> statement : statements) {
            if (!"Allow".equals(statement.get("Effect"))) {
                continue;
            }
            String sid = String.valueOf(statement.getOrDefault("Sid", "unnamed"));
            for (String action : values(statement.get("Action"))) {
                if (action.equals("*") || action.contains("*")) {
                    findings.add(sid + ": wildcard action is forbidden: " + action);
                }
            }
            for (String resource : values(statement.get("Resource"))) {
                if (resource.equals("*")) {
                    findings.add(sid + ": wildcard resource is forbidden");
                }
                if (resource.startsWith("arn:aws:*")) {
                    findings.add(sid + ": service wildcard resource is forbidden: " + resource);
                }
            }
            if (statement.containsKey("NotAction") || statement.containsKey("NotResource")) {
                findings.add(sid + ": NotAction and NotResource are not allowed in application policies");
            }
        }
        return findings;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> statements(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().filter(Map.class::isInstance).map(item -> (Map<String, Object>) item).toList();
    }

    private static List<String> values(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return value == null ? List.of() : List.of(String.valueOf(value));
    }
}
