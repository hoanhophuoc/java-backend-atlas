package bible.security;

import java.security.GeneralSecurityException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

@Component
public class AesKeyRing {

    private final Map<String, SecretKey> keys = new ConcurrentHashMap<>();
    private volatile String activeKeyId;

    public AesKeyRing() throws GeneralSecurityException {
        rotate("k1");
    }

    public synchronized String rotate(String newKeyId) throws GeneralSecurityException {
        if (keys.containsKey(newKeyId)) {
            throw new IllegalArgumentException("Duplicate key id: " + newKeyId);
        }
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        keys.put(newKeyId, generator.generateKey());
        activeKeyId = newKeyId;
        return newKeyId;
    }

    public SecretKey activeKey() {
        return key(activeKeyId);
    }

    public String activeKeyId() {
        return activeKeyId;
    }

    public SecretKey key(String keyId) {
        SecretKey key = keys.get(keyId);
        if (key == null) {
            throw new IllegalArgumentException("Unknown key id: " + keyId);
        }
        return key;
    }

    public boolean hasKey(String keyId) {
        return keys.containsKey(keyId);
    }
}
