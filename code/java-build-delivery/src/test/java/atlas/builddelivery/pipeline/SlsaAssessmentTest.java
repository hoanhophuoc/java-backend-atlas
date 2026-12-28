package atlas.builddelivery.pipeline;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SlsaAssessmentTest {

    @Test
    void mapsFactsToSlsaBuildLevels() {
        assertThat(new SlsaAssessment(false, false, false, false, false).buildLevel()).isZero();
        assertThat(new SlsaAssessment(true, false, false, false, false).buildLevel()).isEqualTo(1);
        assertThat(new SlsaAssessment(true, true, false, false, false).buildLevel()).isEqualTo(1);
        assertThat(new SlsaAssessment(true, true, true, false, false).buildLevel()).isEqualTo(2);
        assertThat(new SlsaAssessment(true, true, true, true, false).buildLevel()).isEqualTo(2);
        assertThat(new SlsaAssessment(true, true, true, true, true).buildLevel()).isEqualTo(3);
    }

    @Test
    void reportsGapsNeededForNextLevel() {
        SlsaAssessment assessment = new SlsaAssessment(true, true, true, false, false);

        assertThat(assessment.gaps())
                .containsExactly(
                        "isolate build runs from each other (Build L3)",
                        "keep provenance signing secrets away from user build steps (Build L3)");
        assertThat(new SlsaAssessment(true, true, true, true, true).gaps()).isEmpty();
    }
}
