package atlas.observability.jvm;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.jupiter.api.Test;

class DeadlockDetectorTest {

    @Test
    void reportsEmptyWhenNoThreadsAreDeadlocked() {
        Optional<DeadlockDetector.Deadlock> deadlock = DeadlockDetector.detect();

        assertThat(deadlock).isEmpty();
    }

    @Test
    void detectsTwoThreadsWaitingOnEachOthersLock() throws Exception {
        ReentrantLock first = new ReentrantLock();
        ReentrantLock second = new ReentrantLock();
        CountDownLatch firstHeld = new CountDownLatch(1);
        CountDownLatch secondHeld = new CountDownLatch(1);

        Thread threadA = Thread.ofPlatform().daemon().name("deadlock-a").start(() -> {
            first.lock();
            firstHeld.countDown();
            try {
                secondHeld.await(5, TimeUnit.SECONDS);
                second.lockInterruptibly();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                if (first.isHeldByCurrentThread()) {
                    first.unlock();
                }
            }
        });
        Thread threadB = Thread.ofPlatform().daemon().name("deadlock-b").start(() -> {
            second.lock();
            secondHeld.countDown();
            try {
                firstHeld.await(5, TimeUnit.SECONDS);
                first.lockInterruptibly();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                if (second.isHeldByCurrentThread()) {
                    second.unlock();
                }
            }
        });

        try {
            assertThat(firstHeld.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(secondHeld.await(5, TimeUnit.SECONDS)).isTrue();
            Optional<DeadlockDetector.Deadlock> detected = awaitDeadlock();
            assertThat(detected).isPresent();
            assertThat(detected.get().present()).isTrue();
            assertThat(detected.get().threadIds()).contains(threadA.threadId(), threadB.threadId());
            assertThat(detected.get().threadNames()).contains("deadlock-a", "deadlock-b");
        } finally {
            threadA.interrupt();
            threadB.interrupt();
            threadA.join(5000);
            threadB.join(5000);
        }

        assertThat(awaitNoDeadlock()).isEmpty();
    }

    private static Optional<DeadlockDetector.Deadlock> awaitDeadlock() throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            Optional<DeadlockDetector.Deadlock> detected = DeadlockDetector.detect();
            if (detected.isPresent()) {
                return detected;
            }
            Thread.sleep(25);
        }
        return DeadlockDetector.detect();
    }

    private static Optional<DeadlockDetector.Deadlock> awaitNoDeadlock() throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            Optional<DeadlockDetector.Deadlock> detected = DeadlockDetector.detect();
            if (detected.isEmpty()) {
                return detected;
            }
            Thread.sleep(25);
        }
        return DeadlockDetector.detect();
    }
}
