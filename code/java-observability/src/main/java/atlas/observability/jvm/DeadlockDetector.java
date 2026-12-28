package atlas.observability.jvm;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class DeadlockDetector {

    public record Deadlock(List<Long> threadIds, List<String> threadNames) {

        public boolean present() {
            return !threadIds.isEmpty();
        }
    }

    private DeadlockDetector() {
    }

    public static Optional<Deadlock> detect() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] deadlocked = bean.findDeadlockedThreads();
        if (deadlocked == null || deadlocked.length == 0) {
            return Optional.empty();
        }
        ThreadInfo[] infos = bean.getThreadInfo(deadlocked, true, true);
        List<Long> ids = Arrays.stream(infos).filter(info -> info != null).map(ThreadInfo::getThreadId).toList();
        List<String> names = Arrays.stream(infos).filter(info -> info != null).map(ThreadInfo::getThreadName).toList();
        if (ids.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Deadlock(ids, names));
    }
}
