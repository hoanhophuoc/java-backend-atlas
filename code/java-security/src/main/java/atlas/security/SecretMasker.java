package atlas.security;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class SecretMasker {

    private static final Set<String> SENSITIVE_PARTS =
            Set.of("password", "secret", "token", "key", "authorization", "credential");

    public String mask(String name, String value) {
        if (value == null) {
            return null;
        }
        String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
        boolean sensitive = SENSITIVE_PARTS.stream().anyMatch(lower::contains);
        return sensitive ? "***" : value;
    }

    public Map<String, String> maskAll(Map<String, String> values) {
        Map<String, String> masked = new LinkedHashMap<>();
        values.forEach((key, value) -> masked.put(key, mask(key, value)));
        return masked;
    }
}
