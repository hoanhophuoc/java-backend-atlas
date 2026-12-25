package bible.security;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class UrlSafetyValidator {

    private static final Set<String> ALLOWED_HOSTS = Set.of("api.example.com", "cdn.example.com");

    public URI validate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("URL must not be blank");
        }
        URI uri;
        try {
            uri = new URI(value.trim());
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException("URL syntax is invalid");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Only https URLs are allowed");
        }
        if (uri.getUserInfo() != null || uri.getHost() == null) {
            throw new IllegalArgumentException("URL host is invalid");
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (!ALLOWED_HOSTS.contains(host)) {
            throw new IllegalArgumentException("Host is not allowlisted: " + host);
        }
        return uri;
    }
}
