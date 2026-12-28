package atlas.distributed.consistency;

@FunctionalInterface
public interface OutboxPublisher {

    void publish(OutboxEventEntity event);
}
