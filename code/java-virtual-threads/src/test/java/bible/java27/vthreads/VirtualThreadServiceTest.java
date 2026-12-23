package bible.java27.vthreads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class VirtualThreadServiceTest {

    @Test
    void runsManyBlockingTasksOnVirtualThreads() throws Exception {
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 1_000; i++) {
            tasks.add(() -> {
                Thread.sleep(Duration.ofMillis(1));
                return Thread.currentThread().isVirtual();
            });
        }

        List<Boolean> results = VirtualThreadService.runAll(tasks);

        assertEquals(1_000, results.size());
        assertTrue(results.stream().allMatch(Boolean::booleanValue));
    }

    @Test
    void startedVirtualThreadIsNamedVirtualAndDaemon() throws Exception {
        AtomicReference<Thread> seen = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);

        Thread thread = VirtualThreadService.startVirtual("worker-0", () -> {
            seen.set(Thread.currentThread());
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
        thread.join();

        assertTrue(seen.get().isVirtual());
        assertTrue(seen.get().isDaemon());
        assertEquals("worker-0", seen.get().getName());
    }

    @Test
    void scopedValueIsBoundOnlyInsideTheCall() throws Exception {
        assertEquals("none", RequestContext.currentRequestId());
        assertEquals("fallback", RequestContext.REQUEST_ID.orElse("fallback"));
        assertThrows(NoSuchElementException.class, () -> RequestContext.REQUEST_ID.get());

        String bound = VirtualThreadService.withRequestId(
                "req-42", () -> RequestContext.currentRequestId());

        assertEquals("req-42", bound);
        assertEquals("none", RequestContext.currentRequestId());
    }

    @Test
    void nestedScopedValueBindingRestoresOuterValue() throws Exception {
        String outer = VirtualThreadService.withRequestId("outer", () -> {
            String inner = VirtualThreadService.withRequestId(
                    "inner", () -> RequestContext.currentRequestId());
            assertEquals("inner", inner);
            return RequestContext.currentRequestId();
        });

        assertEquals("outer", outer);
    }

    @Test
    void plainVirtualThreadDoesNotInheritScopedValue() throws Exception {
        AtomicReference<String> childValue = new AtomicReference<>();

        String parent = VirtualThreadService.withRequestId("req-9", () -> {
            Thread child = VirtualThreadService.startVirtual(
                    "child", () -> childValue.set(RequestContext.currentRequestId()));
            try {
                child.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            return RequestContext.currentRequestId();
        });

        assertEquals("req-9", parent);
        assertEquals("none", childValue.get());
    }

    @Test
    void semaphoreLimitsConcurrencyWithoutPoolingVirtualThreads() throws Exception {
        int limit = 3;
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxActive = new AtomicInteger();
        CountDownLatch limitReached = new CountDownLatch(limit);
        CountDownLatch release = new CountDownLatch(1);

        List<Callable<Integer>> tasks = IntStream.range(0, 6)
                .mapToObj(i -> (Callable<Integer>) () -> {
                    int now = active.incrementAndGet();
                    maxActive.accumulateAndGet(now, Math::max);
                    limitReached.countDown();
                    try {
                        release.await(5, TimeUnit.SECONDS);
                        return i;
                    } finally {
                        active.decrementAndGet();
                    }
                })
                .toList();

        ExecutorService caller = Executors.newSingleThreadExecutor();
        try {
            Future<List<Integer>> result = caller.submit(
                    () -> VirtualThreadService.runLimited(tasks, limit));

            assertTrue(limitReached.await(5, TimeUnit.SECONDS));
            assertEquals(limit, maxActive.get());
            release.countDown();

            assertEquals(List.of(0, 1, 2, 3, 4, 5), result.get(5, TimeUnit.SECONDS));
            assertEquals(limit, maxActive.get());
        } finally {
            release.countDown();
            caller.shutdownNow();
        }
    }
}
