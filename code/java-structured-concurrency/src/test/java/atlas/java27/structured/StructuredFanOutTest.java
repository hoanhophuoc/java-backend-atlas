package atlas.java27.structured;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atlas.java27.scoped.RequestContext;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(15)
class StructuredFanOutTest {

    @Test
    void defaultScopeJoinsThenReadsSubtaskResultsFromVirtualThreads() throws Exception {
        List<Callable<String>> tasks = IntStream.range(0, 3)
                .mapToObj(i -> (Callable<String>) () -> Thread.currentThread().isVirtual() + ":" + i)
                .toList();

        List<String> results = StructuredFanOut.fetchAllWithDefaultJoin(tasks);

        assertEquals(3, results.size());
        assertEquals(Set.of("true:0", "true:1", "true:2"), Set.copyOf(results));
    }

    @Test
    void failureCancelsSiblingsAndThrowsFailedExceptionWithCause() throws Exception {
        CountDownLatch siblingStarted = new CountDownLatch(1);
        CountDownLatch siblingDone = new CountDownLatch(1);
        AtomicBoolean siblingInterrupted = new AtomicBoolean(false);

        List<Callable<String>> tasks = List.of(
                () -> {
                    assertTrue(siblingStarted.await(5, TimeUnit.SECONDS));
                    throw new IllegalStateException("boom");
                },
                () -> {
                    siblingStarted.countDown();
                    try {
                        Thread.sleep(Duration.ofSeconds(30));
                        return "slow";
                    } catch (InterruptedException e) {
                        siblingInterrupted.set(true);
                        throw e;
                    } finally {
                        siblingDone.countDown();
                    }
                });

        var error = assertThrows(
                ExecutionException.class,
                () -> StructuredFanOut.fetchAll(tasks));

        assertInstanceOf(IllegalStateException.class, error.getCause());
        assertEquals("boom", error.getCause().getMessage());
        assertTrue(siblingDone.await(5, TimeUnit.SECONDS));
        assertTrue(siblingInterrupted.get());
    }

    @Test
    void firstSuccessCancelsRemainingSubtasks() throws Exception {
        CountDownLatch loserStarted = new CountDownLatch(1);
        AtomicBoolean loserInterrupted = new AtomicBoolean(false);

        List<Callable<String>> tasks = List.of(
                () -> {
                    assertTrue(loserStarted.await(5, TimeUnit.SECONDS));
                    return "winner";
                },
                () -> {
                    loserStarted.countDown();
                    try {
                        Thread.sleep(Duration.ofSeconds(30));
                        return "loser";
                    } catch (InterruptedException e) {
                        loserInterrupted.set(true);
                        throw e;
                    }
                });

        String result = StructuredFanOut.firstSuccess(tasks);

        assertEquals("winner", result);
        assertTrue(loserInterrupted.get());
    }

    @Test
    void firstSuccessThrowsFailedExceptionWhenAllSubtasksFail() {
        List<Callable<String>> tasks = List.of(
                () -> {
                    throw new IOException("a");
                },
                () -> {
                    throw new IOException("b");
                });

        var error = assertThrows(
                ExecutionException.class,
                () -> StructuredFanOut.firstSuccess(tasks));

        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void collectingJoinerKeepsSuccessesAndIgnoresFailures() throws Exception {
        List<Callable<String>> tasks = List.of(
                () -> "ok-1",
                () -> {
                    throw new IllegalStateException("bad");
                },
                () -> "ok-2");

        List<String> results = StructuredFanOut.collectSuccesses(tasks);

        assertEquals(2, results.size());
        assertEquals(Set.of("ok-1", "ok-2"), Set.copyOf(results));
    }

    @Test
    void configuredScopeUsesNamedVirtualThreadFactory() throws Exception {
        List<String> names = StructuredFanOut.allSuccessfulWithTimeout(
                List.of(
                        () -> Thread.currentThread().getName(),
                        () -> Thread.currentThread().getName()),
                Duration.ofSeconds(5));

        assertEquals(2, names.size());
        assertTrue(names.stream().allMatch(name -> name.startsWith("fanout-")));
    }

    @Test
    void timeoutCancelsScopeAndThrowsTimeoutException() {
        AtomicBoolean interrupted = new AtomicBoolean(false);
        List<Callable<String>> tasks = List.of(() -> {
            try {
                Thread.sleep(Duration.ofSeconds(30));
                return "never";
            } catch (InterruptedException e) {
                interrupted.set(true);
                throw e;
            }
        });

        var error = assertThrows(
                ExecutionException.class,
                () -> StructuredFanOut.allSuccessfulWithTimeout(tasks, Duration.ofMillis(50)));
        assertInstanceOf(StructuredTaskScope.CancelledByTimeoutException.class, error.getCause());
        assertTrue(interrupted.get());
    }

    @Test
    void scopedValueIsInheritedByForkedSubtasks() throws Exception {
        List<Callable<String>> tasks = List.of(
                () -> RequestContext.currentRequestId() + "-a",
                () -> RequestContext.currentRequestId() + "-b");

        List<String> results = StructuredFanOut.fetchAllWithRequestContext("req-42", tasks);

        assertEquals(2, results.size());
        assertEquals(Set.of("req-42-a", "req-42-b"), Set.copyOf(results));
        assertEquals("none", RequestContext.currentRequestId());
    }
}
