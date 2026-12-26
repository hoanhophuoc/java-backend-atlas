package bible.distributed.consistency;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SagaTest {

    @Test
    void executesAllStepsInOrderOnSuccess() {
        List<String> events = new ArrayList<>();
        SagaCoordinator saga = new SagaCoordinator(List.of(
                new SagaStep("reserve", () -> events.add("reserve"), () -> events.add("cancel-reserve")),
                new SagaStep("charge", () -> events.add("charge"), () -> events.add("refund")),
                new SagaStep("ship", () -> events.add("ship"), () -> events.add("unship"))));

        SagaResult result = saga.execute();

        assertThat(result.completed()).isTrue();
        assertThat(result.executed()).containsExactly("reserve", "charge", "ship");
        assertThat(result.compensated()).isEmpty();
        assertThat(events).containsExactly("reserve", "charge", "ship");
    }

    @Test
    void compensatesCompletedStepsInReverseOrderOnFailure() {
        List<String> events = new ArrayList<>();
        SagaCoordinator saga = new SagaCoordinator(List.of(
                new SagaStep("reserve", () -> events.add("reserve"), () -> events.add("cancel-reserve")),
                new SagaStep("charge", () -> events.add("charge"), () -> events.add("refund")),
                new SagaStep("ship", () -> {
                    events.add("ship");
                    throw new IllegalStateException("carrier unavailable");
                }, () -> events.add("unship"))));

        SagaResult result = saga.execute();

        assertThat(result.completed()).isFalse();
        assertThat(result.failure()).hasMessage("carrier unavailable");
        assertThat(result.executed()).containsExactly("reserve", "charge");
        assertThat(result.compensated()).containsExactly("charge", "reserve");
        assertThat(events).containsExactly("reserve", "charge", "ship", "refund", "cancel-reserve");
    }

    @Test
    void failedCompensationDoesNotStopRemainingCompensations() {
        List<String> events = new ArrayList<>();
        SagaCoordinator saga = new SagaCoordinator(List.of(
                new SagaStep("reserve", () -> events.add("reserve"), () -> events.add("cancel-reserve")),
                new SagaStep("charge", () -> events.add("charge"), () -> {
                    events.add("refund");
                    throw new IllegalStateException("refund failed");
                }),
                new SagaStep("ship", () -> {
                    throw new IllegalStateException("ship failed");
                }, () -> events.add("unship"))));

        SagaResult result = saga.execute();

        assertThat(result.completed()).isFalse();
        assertThat(result.compensated()).containsExactly("reserve");
        assertThat(result.failure().getSuppressed()).hasSize(1);
        assertThat(events).containsExactly("reserve", "charge", "refund", "cancel-reserve");
    }
}
