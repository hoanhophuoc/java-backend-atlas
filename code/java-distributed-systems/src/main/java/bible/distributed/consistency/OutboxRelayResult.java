package bible.distributed.consistency;

public record OutboxRelayResult(int published, int failed) {
}
