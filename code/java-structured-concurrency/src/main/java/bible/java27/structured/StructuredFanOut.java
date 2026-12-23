package bible.java25.structured;

import bible.java25.scoped.RequestContext;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.ThreadFactory;

/**
 * Structured fan-out examples using the JEP 505 preview API in Java 25.
 * Requires --enable-preview at compile time and on the runtime JVM.
 */
public final class StructuredFanOut {

    private StructuredFanOut() {}

    /** Default {@code open()} policy: waits for all subtasks, fails if any fails. */
    public static List<String> fetchAllWithDefaultJoin(List<Callable<String>> tasks)
            throws InterruptedException {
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
    public static List<String> fetchAll(List<Callable<String>> tasks) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(Joiner.<String>allSuccessfulOrThrow())) {
            tasks.forEach(scope::fork);
            return scope.join().map(Subtask::get).toList();
        }
    }

    /** Returns the first successful result and cancels the remaining subtasks. */
    public static String firstSuccess(List<Callable<String>> tasks) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(Joiner.<String>anySuccessfulResultOrThrow())) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Custom joiner: keeps successful results and ignores failed subtasks. */
    public static List<String> collectSuccesses(List<Callable<String>> tasks)
            throws InterruptedException {
        try (var scope = StructuredTaskScope.open(new CollectingJoiner<String>())) {
            tasks.forEach(scope::fork);
            return scope.join();
        }
    }

    /** Configures a named scope, a named virtual-thread factory, and a timeout. */
    public static List<String> allSuccessfulWithTimeout(List<Callable<String>> tasks, Duration timeout)
            throws InterruptedException {
        ThreadFactory factory = Thread.ofVirtual().name("fanout-", 0).factory();
        try (var scope = StructuredTaskScope.open(
                Joiner.<String>allSuccessfulOrThrow(),
                cf -> cf.withName("fanout")
                        .withThreadFactory(factory)
                        .withTimeout(timeout))) {
            tasks.forEach(scope::fork);
            return scope.join().map(Subtask::get).toList();
        }
    }

    /** Forks subtasks while a request id is bound; the scope inherits the binding. */
    public static List<String> fetchAllWithRequestContext(
            String requestId, List<Callable<String>> tasks) throws InterruptedException {
        return RequestContext.withRequestId(requestId, () -> fetchAll(tasks));
    }

    private static final class CollectingJoiner<T> implements Joiner<T, List<T>> {

        private final Queue<T> results = new ConcurrentLinkedQueue<>();

        @Override
        public boolean onComplete(Subtask<? extends T> subtask) {
            if (subtask.state() == Subtask.State.SUCCESS) {
                results.add(subtask.get());
            }
            return false;
        }

        @Override
        public List<T> result() {
            return List.copyOf(results);
        }
    }
}
