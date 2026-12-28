package atlas.observability.slo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SloTest {

    @Test
    void computesErrorBudgetForAVerifiedTarget() {
        Slo availability = Slo.ofPercent("catalog-availability", 99.9, 30);

        assertThat(availability.errorBudgetRatio()).isEqualTo(0.001, org.assertj.core.data.Offset.offset(1e-12));
        assertThat(availability.errorBudgetMinutes()).isEqualTo(43.2, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void computesBurnRateRelativeToTheErrorBudget() {
        Slo availability = Slo.ofPercent("catalog-availability", 99.9, 30);

        assertThat(availability.burnRate(0.0144)).isEqualTo(14.4, org.assertj.core.data.Offset.offset(1e-9));
        assertThat(availability.burnRate(0.0)).isZero();
        assertThat(availability.burnRate(1.0)).isEqualTo(1000.0, org.assertj.core.data.Offset.offset(1e-9));
    }

    @Test
    void rejectsInvalidTargetsWindowsAndObservedRatios() {
        assertThatThrownBy(() -> Slo.ofPercent("bad", 100, 30)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Slo("bad", 1.0, 30)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Slo("bad", 0.999, 0)).isInstanceOf(IllegalArgumentException.class);
        Slo slo = Slo.ofPercent("catalog-availability", 99.9, 30);
        assertThatThrownBy(() -> slo.burnRate(-0.1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> slo.burnRate(1.1)).isInstanceOf(IllegalArgumentException.class);
    }
}
