package atlas.distributed.consistency;

import java.util.List;

public record SagaResult(boolean completed, List<String> executed, List<String> compensated, Throwable failure) {
}
