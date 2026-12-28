package atlas.java27.structured;

import atlas.java27.scoped.RequestContext;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.ThreadFactory;

/**
 * Structured fan-out examples using the JEP 533 preview API in Java 27.
 * Requires --enable-preview at compile time and on the runtime JVM.
 */
public final class StructuredFanOut {

    private StructuredFanOut() {}

    /** Default {@code open()} policy: waits for all subtasks, fails if any fails. */
    public static List<String> fetchAllWithDefaultJoin(List<Callable<String>> tasks)
            throws InterruptedException, ExecutionException {
        try (var scope = StructuredTaskScope.<String>open()) {
            List<Subtask<String>> subtasks = new ArrayList<>();
            for (Callable<String> task : tasks) {
                subtasks.add(scope.fork(task));
            }
            scope.join();
            return subtasks.stream().map(Subtask::get).toList();
        }
    }

    /** Collects the results of all subtasks; any failure cancels the scope. */
    public static List<String> fetchAll(List<Callable<String>> tasks)
            throws InterruptedException, ExecutionException {
        try (var scope = StructuredTaskScope.open(Joiner.<String>allSuccessfulOrThrow())) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Returns the first successful result and cancels the remaining subtasks. */
    public static String firstSuccess(List<Callable<String>> tasks)
            throws InterruptedException, ExecutionException {
        try (var scope = StructuredTaskScope.open(Joiner.<String>anySuccessfulOrThrow())) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Custom joiner: keeps successful results and ignores failed subtasks. */
    public static List<String> collectSuccesses(List<Callable<String>> tasks)
            throws InterruptedException, ExecutionException {
        try (var scope = StructuredTaskScope.<String, List<String>, ExecutionException>open(
                new CollectingJoiner<String>())) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Configures a named scope, a named virtual-thread factory, and a timeout. */
    public static List<String> allSuccessfulWithTimeout(List<Callable<String>> tasks, Duration timeout)
            throws InterruptedException, ExecutionException {
        ThreadFactory factory = Thread.ofVirtual().name("fanout-", 0).factory();
        try (var scope = StructuredTaskScope.open(
                Joiner.<String>allSuccessfulOrThrow(),
                cf -> cf.withName("fanout")
                        .withThreadFactory(factory)
                        .withTimeout(timeout))) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Forks subtasks while a request id is bound; the scope inherits the binding. */
    public static List<String> fetchAllWithRequestContext(
            String requestId, List<Callable<String>> tasks) throws Exception {
        return RequestContext.<List<String>, Exception>withRequestId(
                requestId, () -> fetchAll(tasks));
    }

    private static final class CollectingJoiner<T>
            implements Joiner<T, List<T>, ExecutionException> {

        private final Queue<T> results = new ConcurrentLinkedQueue<>();

        @Override
        public boolean onComplete(Subtask<T> subtask) {
            if (subtask.state() == Subtask.State.SUCCESS) {
                results.add(subtask.get());
            }
            return false;
        }

        @Override
        public List<T> result() {
            return List.copyOf(results);
        }

        @Override
        public List<T> timeout() {
            throw new CompletionException(new StructuredTaskScope.CancelledByTimeoutException());
        }
    }
}
