package atlas.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

public final class TestTokens {

    public static final String ISSUER = "https://identity.example.test";
    public static final String AUDIENCE = "book-api";
    public static final String SECRET = "lab-only-hmac-secret-0123456789abcdef";

    private TestTokens() {
    }

    public static SecretKey key() {
        return key(SECRET);
    }

    public static SecretKey key(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    public static String token(String subject, String tenant, List<String> roles, String scope) {
        return token(subject, tenant, roles, scope, ISSUER, AUDIENCE, Instant.now(), Instant.now().plusSeconds(3600), key());
    }

    public static String expiredToken(String subject, String tenant) {
        return token(subject, tenant, List.of("USER"), "books.read", ISSUER, AUDIENCE,
                Instant.now().minusSeconds(7200), Instant.now().minusSeconds(3600), key());
    }

    public static String wrongIssuerToken(String subject, String tenant) {
        return token(subject, tenant, List.of("USER"), "books.read", "https://evil.example.test", AUDIENCE,
                Instant.now(), Instant.now().plusSeconds(3600), key());
    }

    public static String wrongAudienceToken(String subject, String tenant) {
        return token(subject, tenant, List.of("USER"), "books.read", ISSUER, "another-api",
                Instant.now(), Instant.now().plusSeconds(3600), key());
    }

    public static String wrongKeyToken(String subject, String tenant) {
        return token(subject, tenant, List.of("USER"), "books.read", ISSUER, AUDIENCE,
                Instant.now(), Instant.now().plusSeconds(3600), key("another-secret-0123456789abcdefghij"));
    }

    public static String token(String subject, String tenant, List<String> roles, String scope,
            String issuer, String audience, Instant issuedAt, Instant expiresAt, SecretKey key) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(subject)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("tenant", tenant)
                .claim("roles", roles)
                .claim("scope", scope);
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    public static String bearer(String token) {
        return "Bearer " + token;
    }

    public static Map<String, Object> claims(String subject, String tenant) {
        return Map.of("sub", subject, "tenant", tenant);
    }
}
