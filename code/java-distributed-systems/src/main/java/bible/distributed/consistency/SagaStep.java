package bible.distributed.consistency;

public record SagaStep(String name, Runnable action, Runnable compensation) {
}
