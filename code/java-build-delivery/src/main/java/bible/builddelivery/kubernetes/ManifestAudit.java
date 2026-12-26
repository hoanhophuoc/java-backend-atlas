package bible.builddelivery.kubernetes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ManifestAudit {

    private ManifestAudit() {
    }

    public static List<String> auditDeployment(Map<String, Object> deployment) {
        List<String> findings = new ArrayList<>();
        Map<String, Object> spec = map(deployment.get("spec"));
        if (number(spec.get("replicas")) < 2) {
            findings.add("replicas must be at least 2");
        }
        Map<String, Object> strategy = map(spec.get("strategy"));
        if (!"RollingUpdate".equals(strategy.get("type"))) {
            findings.add("Deployment must use RollingUpdate");
        }
        Map<String, Object> rolling = map(strategy.get("rollingUpdate"));
        if (rolling.isEmpty() || number(rolling.get("maxUnavailable")) != 0) {
            findings.add("rolling update must set maxUnavailable to 0");
        }
        Map<String, Object> template = map(spec.get("template"));
        Map<String, Object> podSpec = map(template.get("spec"));
        Map<String, Object> podSecurity = map(podSpec.get("securityContext"));
        if (!Boolean.TRUE.equals(podSecurity.get("runAsNonRoot"))) {
            findings.add("pod securityContext.runAsNonRoot must be true");
        }
        if (!"RuntimeDefault".equals(map(podSecurity.get("seccompProfile")).get("type"))) {
            findings.add("seccompProfile.type must be RuntimeDefault");
        }
        if (number(podSpec.get("terminationGracePeriodSeconds")) < 30) {
            findings.add("terminationGracePeriodSeconds must allow graceful drain");
        }
        List<Map<String, Object>> containers = maps(podSpec.get("containers"));
        if (containers.isEmpty()) {
            findings.add("Deployment must define a container");
            return findings;
        }
        Map<String, Object> container = containers.getFirst();
        String image = String.valueOf(container.get("image"));
        if (!image.contains("@sha256:")) {
            findings.add("container image must be pinned by digest");
        }
        if (container.get("startupProbe") == null) {
            findings.add("startupProbe is required");
        }
        if (container.get("readinessProbe") == null) {
            findings.add("readinessProbe is required");
        }
        if (container.get("livenessProbe") == null) {
            findings.add("livenessProbe is required");
        }
        if (map(container.get("lifecycle")).get("preStop") == null) {
            findings.add("preStop hook is required for zero-downtime drain");
        }
        Map<String, Object> resources = map(container.get("resources"));
        Map<String, Object> requests = map(resources.get("requests"));
        Map<String, Object> limits = map(resources.get("limits"));
        if (requests.get("cpu") == null || requests.get("memory") == null) {
            findings.add("resources.requests cpu and memory are required");
        }
        if (limits.get("cpu") == null || limits.get("memory") == null) {
            findings.add("resources.limits cpu and memory are required");
        }
        Map<String, Object> security = map(container.get("securityContext"));
        if (!Boolean.TRUE.equals(security.get("runAsNonRoot"))) {
            findings.add("container securityContext.runAsNonRoot must be true");
        }
        if (!Boolean.FALSE.equals(security.get("allowPrivilegeEscalation"))) {
            findings.add("allowPrivilegeEscalation must be false");
        }
        if (!Boolean.TRUE.equals(security.get("readOnlyRootFilesystem"))) {
            findings.add("readOnlyRootFilesystem must be true");
        }
        List<String> drops = strings(map(security.get("capabilities")).get("drop"));
        if (!drops.contains("ALL")) {
            findings.add("capabilities.drop must contain ALL");
        }
        return findings;
    }

    public static boolean selectorMatches(Map<String, Object> resource, Map<String, String> labels) {
        Map<String, Object> matchLabels = map(map(map(resource.get("spec")).get("selector")).get("matchLabels"));
        return matchLabels.entrySet().stream()
                .allMatch(entry -> String.valueOf(entry.getValue()).equals(labels.get(String.valueOf(entry.getKey()))));
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> map(Object value) {
        return value instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> maps(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().filter(Map.class::isInstance).map(item -> (Map<String, Object>) item).toList();
    }

    @SuppressWarnings("unchecked")
    public static List<String> strings(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream().map(String::valueOf).toList();
    }

    public static long number(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }
}
