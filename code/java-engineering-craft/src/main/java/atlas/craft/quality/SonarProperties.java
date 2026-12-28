package atlas.craft.quality;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Parses and validates scanner configuration used in CI. */
public final class SonarProperties {

    private final Map<String, String> values;

    private SonarProperties(Map<String, String> values) {
        this.values = Map.copyOf(values);
    }

    public static SonarProperties load(Path path) throws IOException {
        Map<String, String> values = new HashMap<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int equals = trimmed.indexOf('=');
            if (equals <= 0) {
                throw new IllegalArgumentException("Invalid property line: " + line);
            }
            values.put(trimmed.substring(0, equals).trim(), trimmed.substring(equals + 1).trim());
        }
        return new SonarProperties(values);
    }

    public String get(String key) {
        return values.get(key);
    }

    public List<String> validateForCi() {
        List<String> failures = new ArrayList<>();
        required(failures, "sonar.projectKey");
        required(failures, "sonar.sources");
        required(failures, "sonar.java.binaries");
        required(failures, "sonar.coverage.jacoco.xmlReportPaths");
        if (!"true".equals(values.get("sonar.qualitygate.wait"))) {
            failures.add("sonar.qualitygate.wait must be true so CI blocks on the quality gate");
        }
        return List.copyOf(failures);
    }

    private void required(List<String> failures, String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            failures.add(key + " is required");
        }
    }
}
