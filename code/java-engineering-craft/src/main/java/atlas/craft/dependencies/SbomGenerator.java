package atlas.craft.dependencies;

import java.util.ArrayList;
import java.util.List;

/** Builds a deterministic CycloneDX 1.7 JSON document for the lab component inventory. */
public final class SbomGenerator {

    public String generate(String application, String version, List<SbomComponent> components) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"bomFormat\": \"CycloneDX\",\n");
        json.append("  \"specVersion\": \"1.7\",\n");
        json.append("  \"version\": 1,\n");
        json.append("  \"metadata\": {\n");
        json.append("    \"component\": {\n");
        json.append("      \"type\": \"application\",\n");
        json.append("      \"name\": \"").append(escape(application)).append("\",\n");
        json.append("      \"version\": \"").append(escape(version)).append("\"\n");
        json.append("    }\n");
        json.append("  },\n");
        json.append("  \"components\": [\n");
        for (int index = 0; index < components.size(); index++) {
            SbomComponent component = components.get(index);
            json.append("    {\n");
            json.append("      \"type\": \"library\",\n");
            json.append("      \"group\": \"").append(escape(component.group())).append("\",\n");
            json.append("      \"name\": \"").append(escape(component.artifact())).append("\",\n");
            json.append("      \"version\": \"").append(escape(component.version())).append("\",\n");
            json.append("      \"purl\": \"pkg:maven/").append(escape(component.group())).append("/")
                    .append(escape(component.artifact())).append("@").append(escape(component.version())).append("\",\n");
            json.append("      \"licenses\": [ { \"license\": { \"id\": \"")
                    .append(escape(component.license())).append("\" } } ]\n");
            json.append("    }").append(index + 1 < components.size() ? "," : "").append("\n");
        }
        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    public List<String> requiredFields(String json) {
        List<String> missing = new ArrayList<>();
        if (!json.matches("(?s).*\"bomFormat\"\\s*:\\s*\"CycloneDX\".*")) {
            missing.add("bomFormat");
        }
        if (!json.matches("(?s).*\"specVersion\"\\s*:\\s*\"1\\.7\".*")) {
            missing.add("specVersion 1.7");
        }
        if (!json.matches("(?s).*\"metadata\"\\s*:.*\"component\".*")) {
            missing.add("metadata.component");
        }
        if (!json.matches("(?s).*\"components\"\\s*:\\s*\\[.*")) {
            missing.add("components");
        }
        if (!json.contains("pkg:maven/")) {
            missing.add("component purls");
        }
        return List.copyOf(missing);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    public record SbomComponent(String group, String artifact, String version, String license) {
    }
}
