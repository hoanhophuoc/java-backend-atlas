package bible.observability.pillars;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

public final class TelemetryPillars {

    public enum Signal {
        METRIC,
        TRACE,
        LOG,
        PROFILE,
        DEPLOYMENT_EVENT
    }

    public record SamplingPlan(double headSampleRatio, int tailErrorStatusFrom, Duration slowTraceThreshold) {

        public SamplingPlan {
            if (headSampleRatio < 0 || headSampleRatio > 1) {
                throw new IllegalArgumentException("headSampleRatio must be in [0, 1]");
            }
            if (tailErrorStatusFrom < 100 || tailErrorStatusFrom > 599) {
                throw new IllegalArgumentException("tailErrorStatusFrom must be an HTTP status");
            }
            if (slowTraceThreshold == null || slowTraceThreshold.isNegative()) {
                throw new IllegalArgumentException("slowTraceThreshold must not be negative");
            }
        }

        public boolean keepsTrace(boolean error, long latencyMillis, int status) {
            return error || latencyMillis >= slowTraceThreshold.toMillis() || status >= tailErrorStatusFrom;
        }
    }

    private TelemetryPillars() {
    }

    public static List<Signal> orderedSignals() {
        return List.of(Signal.METRIC, Signal.TRACE, Signal.LOG, Signal.PROFILE, Signal.DEPLOYMENT_EVENT);
    }

    public static Signal signalFor(String question) {
        String lower = question == null ? "" : question.toLowerCase(Locale.ROOT);
        if (lower.contains("failing") || lower.contains("error rate") || lower.contains("right now")
                || lower.matches(".*\\bslo\\b.*") || lower.contains("burn rate")) {
            return Signal.METRIC;
        }
        if (lower.contains("slow") || lower.contains("dependency") || lower.contains("this request")) {
            return Signal.TRACE;
        }
        if (lower.contains("cpu") || lower.contains("method") || lower.contains("profile")
                || lower.contains("allocat")) {
            return Signal.PROFILE;
        }
        if (lower.contains("changed") || lower.contains("deploy") || lower.contains("release")
                || lower.contains("before")) {
            return Signal.DEPLOYMENT_EVENT;
        }
        return Signal.LOG;
    }

    public static SamplingPlan samplingPlan(double headSampleRatio, int tailErrorStatusFrom, Duration slowTraceThreshold) {
        return new SamplingPlan(headSampleRatio, tailErrorStatusFrom, slowTraceThreshold);
    }
}
