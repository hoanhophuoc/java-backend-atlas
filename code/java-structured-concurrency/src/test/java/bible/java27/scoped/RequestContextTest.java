package bible.java25.scoped;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class RequestContextTest {

    @Test
    void chainedBindingIsVisibleOnlyInsideCallAndNestedRebindingRestoresOuter() throws Exception {
        assertEquals("none", RequestContext.currentRequestId());
        assertEquals("none", RequestContext.currentTenantId());

        String outer = RequestContext.withContext("req-1", "tenant-a", () -> {
            assertEquals("req-1", RequestContext.currentRequestId());
            assertEquals("tenant-a", RequestContext.currentTenantId());

            String inner = RequestContext.withRequestId(
                    "req-2",
                    () -> RequestContext.currentRequestId() + "/" + RequestContext.currentTenantId());
            assertEquals("req-2/tenant-a", inner);

            return RequestContext.currentRequestId() + "/" + RequestContext.currentTenantId();
        });

        assertEquals("req-1/tenant-a", outer);
        assertEquals("none", RequestContext.currentRequestId());
        assertEquals("none", RequestContext.currentTenantId());
    }

    @Test
    void scopedValueContractOnUnboundAndNullBinding() {
        ScopedValue<String> key = ScopedValue.newInstance();
        assertFalse(key.isBound());
        assertThrows(NoSuchElementException.class, key::get);
        assertThrows(NullPointerException.class, () -> key.orElse(null));

        String boundNull = ScopedValue.where(key, null).call(() -> {
            assertTrue(key.isBound());
            assertNull(key.get());
            return key.orElse("fallback");
        });

        assertNull(boundNull);
        assertFalse(key.isBound());
    }

    @Test
    void plainVirtualThreadDoesNotInheritScopedValue() throws Exception {
        AtomicReference<String> childRequestId = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        RequestContext.withRequestId("req-1", () -> {
            assertEquals("req-1", RequestContext.currentRequestId());
            Thread.ofVirtual().start(() -> {
                childRequestId.set(RequestContext.currentRequestId());
                done.countDown();
            });
            assertTrue(done.await(5, TimeUnit.SECONDS));
            return null;
        });

        assertEquals("none", childRequestId.get());
    }
}
