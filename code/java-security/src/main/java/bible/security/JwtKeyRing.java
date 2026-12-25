package bible.security;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class JwtKeyRing {

    private final Map<String, SecretKey> keys = new LinkedHashMap<>();
    private final JsonMapper json = JsonMapper.builder().build();
    private volatile String activeKeyId;

    public JwtKeyRing() {
        addKey("sign-2026-01", "lab-signing-key-2026-01-0123456789");
        activeKeyId = "sign-2026-01";
    }

    public synchronized void addKey(String keyId, String secret) {
        if (keys.containsKey(keyId)) {
            throw new IllegalArgumentException("Duplicate signing key id: " + keyId);
        }
        keys.put(keyId, new SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
    }

    public synchronized void activate(String keyId) {
        if (!keys.containsKey(keyId)) {
            throw new IllegalArgumentException("Unknown signing key id: " + keyId);
        }
        activeKeyId = keyId;
    }

    public String activeKeyId() {
        return activeKeyId;
    }

    public String sign(Map<String, Object> claims) {
        return sign(activeKeyId, claims);
    }

    public String sign(String keyId, Map<String, Object> claims) {
        try {
            SecretKey key = requireKey(keyId);
            JWSObject jws = new JWSObject(
                    new JWSHeader.Builder(JWSAlgorithm.HS256).keyID(keyId).build(),
                    new Payload(json.writeValueAsString(claims)));
            jws.sign(new MACSigner(key.getEncoded()));
            return jws.serialize();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot sign token", ex);
        }
    }

    public String verify(String token) {
        try {
            JWSObject jws = JWSObject.parse(token);
            String keyId = jws.getHeader().getKeyID();
            SecretKey key = requireKey(keyId);
            if (!jws.verify(new MACVerifier(key.getEncoded()))) {
                throw new IllegalArgumentException("Invalid token signature");
            }
            return jws.getPayload().toString();
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid token", ex);
        }
    }

    private SecretKey requireKey(String keyId) {
        SecretKey key = keyId == null ? null : keys.get(keyId);
        if (key == null) {
            throw new IllegalArgumentException("Unknown signing key id: " + keyId);
        }
        return key;
    }
}
