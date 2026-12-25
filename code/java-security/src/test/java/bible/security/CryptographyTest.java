package bible.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.GeneralSecurityException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.nimbusds.jose.JWSObject;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class CryptographyTest {

    @Test
    void delegatingEncoderUsesCurrentCostAndUpgradesLowerCostHash() {
        PasswordEncoder encoder = PasswordService.newEncoder();
        String lowerCost = PasswordService.encodeLowerCost("correct horse battery staple");
        assertThat(encoder.matches("correct horse battery staple", lowerCost)).isTrue();
        assertThat(PasswordService.needsUpgrade(encoder, lowerCost, "correct horse battery staple")).isTrue();
        assertThat(encoder.matches("wrong", lowerCost)).isFalse();

        String upgraded = encoder.encode("correct horse battery staple");
        assertThat(upgraded).startsWith("{bcrypt}$2a$11$");
        assertThat(encoder.matches("correct horse battery staple", upgraded)).isTrue();
        assertThat(PasswordService.needsUpgrade(encoder, upgraded, "correct horse battery staple")).isFalse();
    }

    @Test
    void pbkdf2EncoderMatchesAndRejectsWrongPassword() {
        var encoder = org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        String hash = encoder.encode("secret-password");
        assertThat(hash).doesNotContain("secret-password");
        assertThat(encoder.matches("secret-password", hash)).isTrue();
        assertThat(encoder.matches("other", hash)).isFalse();
    }

    @Test
    void aesGcmUsesUniqueNoncesAndRoundTrips() throws Exception {
        AesKeyRing keys = new AesKeyRing();
        AesGcmCipher cipher = new AesGcmCipher();
        String plaintext = "card=4111111111111111;tenant=acme";

        var first = cipher.encrypt(keys.activeKeyId(), keys.activeKey(), plaintext);
        var second = cipher.encrypt(keys.activeKeyId(), keys.activeKey(), plaintext);

        assertThat(first.iv()).isNotEqualTo(second.iv());
        assertThat(first.ciphertext()).isNotEqualTo(second.ciphertext());
        assertThat(first.ciphertext()).doesNotContain("4111111111111111");
        assertThat(cipher.decrypt(first, keys.key(first.keyId()))).isEqualTo(plaintext);
        assertThat(cipher.decrypt(second, keys.key(second.keyId()))).isEqualTo(plaintext);
    }

    @Test
    void aesGcmRejectsTamperingAndWrongKeyId() throws Exception {
        AesKeyRing keys = new AesKeyRing();
        AesGcmCipher cipher = new AesGcmCipher();
        var payload = cipher.encrypt(keys.activeKeyId(), keys.activeKey(), "sensitive");

        char last = payload.ciphertext().charAt(payload.ciphertext().length() - 2);
        char replacement = last == 'A' ? 'B' : 'A';
        String tampered = payload.ciphertext().substring(0, payload.ciphertext().length() - 2) + replacement
                + payload.ciphertext().substring(payload.ciphertext().length() - 1);
        var tamperedPayload = new AesGcmCipher.EncryptedPayload(payload.keyId(), payload.iv(), tampered);
        assertThatThrownBy(() -> cipher.decrypt(tamperedPayload, keys.key(payload.keyId())))
                .isInstanceOf(GeneralSecurityException.class);

        var wrongKeyId = new AesGcmCipher.EncryptedPayload("k9", payload.iv(), payload.ciphertext());
        assertThatThrownBy(() -> cipher.decrypt(wrongKeyId, keys.key(payload.keyId())))
                .isInstanceOf(GeneralSecurityException.class);
    }

    @Test
    void aesKeyRingRotatesAndKeepsOldKeyForExistingData() throws Exception {
        AesKeyRing keys = new AesKeyRing();
        AesGcmCipher cipher = new AesGcmCipher();
        var oldPayload = cipher.encrypt(keys.activeKeyId(), keys.activeKey(), "old-data");
        String oldKeyId = keys.activeKeyId();

        keys.rotate("k2");
        assertThat(keys.activeKeyId()).isEqualTo("k2");
        assertThat(keys.hasKey(oldKeyId)).isTrue();
        var newPayload = cipher.encrypt(keys.activeKeyId(), keys.activeKey(), "new-data");

        assertThat(cipher.decrypt(oldPayload, keys.key(oldKeyId))).isEqualTo("old-data");
        assertThat(cipher.decrypt(newPayload, keys.key("k2"))).isEqualTo("new-data");
        assertThatThrownBy(() -> keys.key("k9")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void jwtKeyRingSignsWithKidAndRotatesWithoutBreakingOldTokens() throws Exception {
        JwtKeyRing ring = new JwtKeyRing();
        String oldToken = ring.sign(Map.of("sub", "alice", "tenant", "acme"));
        assertThat(JWSObject.parse(oldToken).getHeader().getKeyID()).isEqualTo("sign-2026-01");

        ring.addKey("sign-2026-02", "lab-signing-key-2026-02-0123456789");
        ring.activate("sign-2026-02");
        String newToken = ring.sign(Map.of("sub", "bob", "tenant", "acme"));
        assertThat(JWSObject.parse(newToken).getHeader().getKeyID()).isEqualTo("sign-2026-02");
        assertThat(ring.verify(oldToken)).contains("\"sub\":\"alice\"");
        assertThat(ring.verify(newToken)).contains("\"sub\":\"bob\"");

        String tampered = oldToken.substring(0, oldToken.length() - 2) + "xx";
        assertThatThrownBy(() -> ring.verify(tampered)).isInstanceOf(IllegalArgumentException.class);
        String unknownKid = ring.sign("sign-2026-01", Map.of("sub", "alice"));
        assertThat(ring.verify(unknownKid)).contains("alice");
    }

    @Test
    void secretMaskerHidesSensitiveValues() {
        SecretMasker masker = new SecretMasker();
        Map<String, String> values = new LinkedHashMap<>();
        values.put("user", "alice");
        values.put("password", "p@ssw0rd");
        values.put("apiKey", "k-123");
        values.put("authorization", "Bearer abc.def.ghi");
        values.put("tenant", "acme");

        Map<String, String> masked = masker.maskAll(values);
        assertThat(masked.get("user")).isEqualTo("alice");
        assertThat(masked.get("tenant")).isEqualTo("acme");
        assertThat(masked.get("password")).isEqualTo("***");
        assertThat(masked.get("apiKey")).isEqualTo("***");
        assertThat(masked.get("authorization")).isEqualTo("***");
    }
}
