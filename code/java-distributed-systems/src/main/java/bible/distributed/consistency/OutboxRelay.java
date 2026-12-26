package bible.distributed.consistency;

import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Relays unpublished outbox rows one transaction per row, so a publish failure
 * leaves only that row pending for the next poll.
 */
@Service
public class OutboxRelay {

    private final OutboxEventRepository outbox;
    private final TransactionTemplate transactions;
    private final Clock clock;

    public OutboxRelay(OutboxEventRepository outbox, PlatformTransactionManager transactionManager, Clock clock) {
        this.outbox = outbox;
        this.transactions = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    public OutboxRelayResult relayOnce(OutboxPublisher publisher) {
        List<OutboxEventEntity> pending = outbox.findByPublishedAtIsNullOrderByCreatedAtAsc();
        int published = 0;
        int failed = 0;
        for (OutboxEventEntity candidate : pending) {
            try {
                Boolean rowPublished = transactions.execute(status -> {
                    OutboxEventEntity event = outbox.findById(candidate.getId()).orElseThrow();
                    publisher.publish(event);
                    event.markPublished(clock.instant());
                    outbox.save(event);
                    return true;
                });
                if (Boolean.TRUE.equals(rowPublished)) {
                    published++;
                }
            } catch (RuntimeException ex) {
                failed++;
            }
        }
        return new OutboxRelayResult(published, failed);
    }
}
