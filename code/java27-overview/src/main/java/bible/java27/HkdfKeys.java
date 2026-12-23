package bible.java25;

import java.security.GeneralSecurityException;
import java.security.spec.AlgorithmParameterSpec;
import javax.crypto.KDF;
import javax.crypto.SecretKey;
import javax.crypto.spec.HKDFParameterSpec;

/**
 * Derives domain-separated AES keys with the final Key Derivation Function API
 * (JEP 510) and HKDF-SHA256.
 */
public final class HkdfKeys {

    private HkdfKeys() {
    }

    public static SecretKey deriveAesKey(byte[] initialKeyMaterial, byte[] salt, byte[] info)
            throws GeneralSecurityException {
        KDF hkdf = KDF.getInstance("HKDF-SHA256");
        AlgorithmParameterSpec params = HKDFParameterSpec.ofExtract()
                .addIKM(initialKeyMaterial)
                .addSalt(salt)
                .thenExpand(info, 32);
        return hkdf.deriveKey("AES", params);
    }
}
