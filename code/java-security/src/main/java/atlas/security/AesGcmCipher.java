package atlas.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import org.springframework.stereotype.Component;

@Component
public class AesGcmCipher {

    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private final SecureRandom random = new SecureRandom();

    public record EncryptedPayload(String keyId, String iv, String ciphertext) {
    }

    public EncryptedPayload encrypt(String keyId, SecretKey key, String plaintext)
            throws GeneralSecurityException {
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(keyId.getBytes(StandardCharsets.UTF_8));
        byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        Base64.Encoder base64 = Base64.getEncoder();
        return new EncryptedPayload(keyId, base64.encodeToString(iv), base64.encodeToString(encrypted));
    }

    public String decrypt(EncryptedPayload payload, SecretKey key) throws GeneralSecurityException {
        Base64.Decoder base64 = Base64.getDecoder();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key,
                new GCMParameterSpec(TAG_BITS, base64.decode(payload.iv())));
        cipher.updateAAD(payload.keyId().getBytes(StandardCharsets.UTF_8));
        byte[] plain = cipher.doFinal(base64.decode(payload.ciphertext()));
        return new String(plain, StandardCharsets.UTF_8);
    }

    public String keyIdOf(EncryptedPayload payload) {
        return payload.keyId();
    }
}
