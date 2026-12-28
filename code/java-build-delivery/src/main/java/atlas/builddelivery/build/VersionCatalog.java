package atlas.builddelivery.build;

import java.util.LinkedHashMap;
import java.util.Map;

public final class VersionCatalog {

    private VersionCatalog() {
    }

    public static Map<String, String> section(String toml, String section) {
        Map<String, String> values = new LinkedHashMap<>();
        boolean active = false;
        for (String rawLine : toml.split("\\R")) {
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                active = line.equals("[" + section + "]");
                continue;
            }
            if (!active || !line.contains("=")) {
                continue;
            }
            int equals = line.indexOf('=');
            String key = line.substring(0, equals).strip();
            String value = line.substring(equals + 1).strip();
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            values.put(key, value);
        }
        return values;
    }
}
