package atlas.java27;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class Java27FeaturesTest {

    @Test
    void runtimeIsJava27() {
        assertEquals(27, Runtime.version().feature());
    }

    @Test
    void scopedValueIsBoundInsideRunAndUnboundAfter() {
        var seen = new StringBuilder();
        RequestContext.handle("req-42", () -> {
            assertTrue(RequestContext.REQUEST_ID.isBound());
            seen.append(RequestContext.currentRequestId());
        });
        assertEquals("req-42", seen.toString());
        assertFalse(RequestContext.REQUEST_ID.isBound());
        assertEquals("no-request", RequestContext.currentRequestId());
    }

    @Test
    void nestedScopeRestoresOuterBinding() throws Exception {
        assertEquals("outer>inner>outer", ScopedPipeline.nestedVisit());
    }

    @Test
    void callReturnsValueAndMultipleBindingsCompose() throws Exception {
        String result = ScopedPipeline.run("acme", "req-7");
        assertEquals("auth/acme/req-7", result);
    }

    @Test
    void flexibleConstructorValidatesBeforeSuper() {
        AccountIdWithPrefix id = new AccountIdWithPrefix("acct", "acct:123");
        assertEquals("acct", id.prefix());
        assertEquals("acct:123", id.toString());
        assertThrows(IllegalArgumentException.class,
                () -> new AccountIdWithPrefix("acct", "bad:123"));
        assertThrows(IllegalArgumentException.class,
                () -> new AccountIdWithPrefix(" ", "acct:123"));
    }

    @Test
    void hkdfDerivesStableDomainSeparatedKeys() throws Exception {
        byte[] ikm = "master-secret".getBytes();
        byte[] salt = "salt-2026".getBytes();
        SecretKey encryption = HkdfKeys.deriveAesKey(ikm, salt, "encryption".getBytes());
        SecretKey encryptionAgain = HkdfKeys.deriveAesKey(ikm, salt, "encryption".getBytes());
        SecretKey mac = HkdfKeys.deriveAesKey(ikm, salt, "mac".getBytes());
        assertEquals("AES", encryption.getAlgorithm());
        assertEquals(32, encryption.getEncoded().length);
        assertArrayEquals(encryption.getEncoded(), encryptionAgain.getEncoded());
        assertFalse(java.util.Arrays.equals(encryption.getEncoded(), mac.getEncoded()));
    }

    @Test
    void moduleImportExposesJavaBaseTypes() {
        assertEquals(List.of("Ada", "Grace", "Linus"),
                ModuleImportDemo.sortedNames("Grace", "Linus", "Ada"));
    }
}
