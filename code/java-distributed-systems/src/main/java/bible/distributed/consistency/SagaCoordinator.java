package bible.distributed.consistency;

import java.util.ArrayList;
import java.util.List;

/**
 * Forward-recovery saga: run steps in order, and on failure compensate the
 * completed steps in reverse order. Compensations run even if one compensation
 * fails; the failure is attached to the result.
 */
public final class SagaCoordinator {

    private final List<SagaStep> steps;

    public SagaCoordinator(List<SagaStep> steps) {
        this.steps = List.copyOf(steps);
    }

    public SagaResult execute() {
        List<String> executedNames = new ArrayList<>();
        List<SagaStep> executedSteps = new ArrayList<>();
        List<String> compensated = new ArrayList<>();
        Throwable failure = null;
        try {
            for (SagaStep step : steps) {
                step.action().run();
                executedNames.add(step.name());
                executedSteps.add(step);
            }
        } catch (RuntimeException ex) {
            failure = ex;
            for (int i = executedSteps.size() - 1; i >= 0; i--) {
                SagaStep step = executedSteps.get(i);
                try {
                    step.compensation().run();
                    compensated.add(step.name());
                } catch (RuntimeException compensationFailure) {
                    failure.addSuppressed(compensationFailure);
                }
            }
        }
        return new SagaResult(failure == null, List.copyOf(executedNames), List.copyOf(compensated), failure);
    }
}
