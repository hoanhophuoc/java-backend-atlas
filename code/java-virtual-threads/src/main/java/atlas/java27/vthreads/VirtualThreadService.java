package atlas.java27.vthreads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

/** Small examples of virtual threads and scoped values on Java 27. */
public final class VirtualThreadService {

    private VirtualThreadService() {}

    /**
     * Runs every task on its own virtual thread and waits for all results.
     * Closing the executor waits until all submitted tasks finish.
     */
    public static <T> List<T> runAll(List<? extends Callable<T>> tasks) throws Exception {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<T>> futures = new ArrayList<>();
            for (Callable<T> task : tasks) {
                futures.add(executor.submit(task));
            }
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return List.copyOf(results);
        }
    }

    /** Binds REQUEST_ID for the dynamic scope of {@code task}. */
    public static <T> T withRequestId(String requestId, Callable<T> task) throws Exception {
        return ScopedValue.where(RequestContext.REQUEST_ID, requestId).call(task::call);
    }

    /**
     * Limits concurrency with a semaphore instead of pooling virtual threads.
     * Tasks beyond the limit wait without blocking an OS thread.
     */
    public static <T> List<T> runLimited(List<? extends Callable<T>> tasks, int maxConcurrent)
            throws Exception {
        if (maxConcurrent < 1) {
            throw new IllegalArgumentException("maxConcurrent must be >= 1");
        }
        Semaphore permits = new Semaphore(maxConcurrent);
        List<Callable<T>> gated = new ArrayList<>();
        for (Callable<T> task : tasks) {
            gated.add(() -> {
                permits.acquire();
                try {
                    return task.call();
                } finally {
                    permits.release();
                }
            });
        }
        return runAll(gated);
    }

    /** Starts one virtual thread with a stable name. */
    public static Thread startVirtual(String name, Runnable task) {
        return Thread.ofVirtual().name(name).start(task);
    }
}
