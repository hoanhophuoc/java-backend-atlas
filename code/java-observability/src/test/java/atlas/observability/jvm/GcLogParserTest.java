package atlas.observability.jvm;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class GcLogParserTest {

    private static final String SAMPLE = """
            [0.123s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 24M->4M(128M) 2.345ms
            [0.200s][info][gc,start] GC(1) Pause Young (Normal) (G1 Evacuation Pause)
            [1.234s][info][gc] GC(1) Pause Full (G1 Compaction Pause) 120M->80M(128M) 45.678ms
            [1.500s][info][gc] GC(2) Pause Young (Normal) (G1 Evacuation Pause) 80M->10M(128M) 1.200ms
            [2.000s][info][gc] GC(3) Pause Remark 128M->96M(128M) 0.400ms
            """;

    @Test
    void parsesGcPauseLinesAndIgnoresPhaseStartLines() {
        List<GcLogParser.GcPause> pauses = GcLogParser.parse(SAMPLE);

        assertThat(pauses).containsExactly(
                new GcLogParser.GcPause("Young", Duration.ofNanos(2_345_000)),
                new GcLogParser.GcPause("Full", Duration.ofNanos(45_678_000)),
                new GcLogParser.GcPause("Young", Duration.ofNanos(1_200_000)),
                new GcLogParser.GcPause("Remark", Duration.ofNanos(400_000)));
    }

    @Test
    void summarizesPauseTotalsLongestPauseAndPhases() {
        GcLogParser.GcPauseSummary summary = GcLogParser.summarize(SAMPLE);

        assertThat(summary.pauses()).isEqualTo(4);
        assertThat(summary.totalPause()).isEqualTo(Duration.ofNanos(49_623_000));
        assertThat(summary.longestPause()).isEqualTo(Duration.ofNanos(45_678_000));
        assertThat(summary.youngPauses()).isEqualTo(2);
        assertThat(summary.fullPauses()).isEqualTo(1);
    }

    @Test
    void blankOrUnrelatedLogsHaveNoPauses() {
        assertThat(GcLogParser.parse(null)).isEmpty();
        assertThat(GcLogParser.parse("   ")).isEmpty();
        assertThat(GcLogParser.summarize("[0.100s][info][gc] Using G1").pauses()).isZero();
        assertThat(GcLogParser.summarize("").longestPause()).isEqualTo(Duration.ZERO);
    }
}
