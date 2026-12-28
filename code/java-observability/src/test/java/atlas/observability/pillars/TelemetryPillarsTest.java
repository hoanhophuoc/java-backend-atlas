package atlas.observability.pillars;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class TelemetryPillarsTest {

    @Test
    void observesWorkAtDifferentTimeScales() {
        TelemetryPillars.Signal metric = TelemetryPillars.signalFor("are requests failing right now?");
        TelemetryPillars.Signal trace = TelemetryPillars.signalFor("which dependency made this request slow?");
        TelemetryPillars.Signal profile = TelemetryPillars.signalFor("which method burns CPU in this service?");
        TelemetryPillars.Signal event = TelemetryPillars.signalFor("what changed before the outage?");

        assertThat(metric).isEqualTo(TelemetryPillars.Signal.METRIC);
        assertThat(trace).isEqualTo(TelemetryPillars.Signal.TRACE);
        assertThat(profile).isEqualTo(TelemetryPillars.Signal.PROFILE);
        assertThat(event).isEqualTo(TelemetryPillars.Signal.DEPLOYMENT_EVENT);
    }

    @Test
    void routesTelemetryByQuestionInsteadOfCollectingEverything() {
        List<TelemetryPillars.Signal> ordered = TelemetryPillars.orderedSignals();

        assertThat(ordered).containsExactly(
                TelemetryPillars.Signal.METRIC,
                TelemetryPillars.Signal.TRACE,
                TelemetryPillars.Signal.LOG,
                TelemetryPillars.Signal.PROFILE,
                TelemetryPillars.Signal.DEPLOYMENT_EVENT);
    }

    @Test
    void sampleRateKeepsFullFidelityForTheErrorTail() {
        TelemetryPillars.SamplingPlan plan = TelemetryPillars.samplingPlan(0.1, 500, Duration.ofMillis(200));

        assertThat(plan.headSampleRatio()).isEqualTo(0.1);
        assertThat(plan.tailErrorStatusFrom()).isEqualTo(500);
        assertThat(plan.slowTraceThreshold()).isEqualTo(Duration.ofMillis(200));
        assertThat(plan.keepsTrace(true, 120, 200)).isTrue();
        assertThat(plan.keepsTrace(false, 120, 200)).isFalse();
    }
}
