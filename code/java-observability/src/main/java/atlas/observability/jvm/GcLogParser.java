package atlas.observability.jvm;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GcLogParser {

    private static final Pattern PAUSE = Pattern.compile(
            "GC\\(\\d+\\)\\s+Pause\\s+(Young|Full|Remark|Cleanup)\\b.*?\\s(\\d+(?:\\.\\d+)?)ms\\s*$");

    public record GcPause(String phase, Duration duration) {
    }

    public record GcPauseSummary(int pauses, Duration totalPause, Duration longestPause, int youngPauses, int fullPauses) {

        public static GcPauseSummary of(List<GcPause> pauses) {
            long totalNanos = 0;
            long longestNanos = 0;
            int young = 0;
            int full = 0;
            for (GcPause pause : pauses) {
                long nanos = pause.duration().toNanos();
                totalNanos += nanos;
                longestNanos = Math.max(longestNanos, nanos);
                if ("Young".equals(pause.phase())) {
                    young++;
                } else if ("Full".equals(pause.phase())) {
                    full++;
                }
            }
            return new GcPauseSummary(
                    pauses.size(),
                    Duration.ofNanos(totalNanos),
                    Duration.ofNanos(longestNanos),
                    young,
                    full);
        }
    }

    private GcLogParser() {
    }

    public static List<GcPause> parse(String gcLog) {
        if (gcLog == null || gcLog.isBlank()) {
            return List.of();
        }
        List<GcPause> pauses = new ArrayList<>();
        for (String line : gcLog.split("\\R")) {
            Matcher matcher = PAUSE.matcher(line);
            while (matcher.find()) {
                pauses.add(new GcPause(
                        matcher.group(1),
                        Duration.ofNanos(Math.round(Double.parseDouble(matcher.group(2)) * 1_000_000.0))));
            }
        }
        return List.copyOf(pauses);
    }

    public static GcPauseSummary summarize(String gcLog) {
        return GcPauseSummary.of(parse(gcLog));
    }
}
