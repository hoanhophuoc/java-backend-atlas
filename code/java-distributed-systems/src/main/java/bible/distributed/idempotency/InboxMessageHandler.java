package bible.distributed.idempotency;

import java.time.Clock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Consumer inbox: insert the message id and apply the side effect in one
 * transaction. A duplicate delivery, sequential or concurrent, returns false.
 */
@Service
public class InboxMessageHandler {

    private final InboxMessageRepository inbox;
    private final TransactionTemplate transactions;
    private final Clock clock;

    public InboxMessageHandler(InboxMessageRepository inbox, PlatformTransactionManager transactionManager, Clock clock) {
        this.inbox = inbox;
        this.transactions = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    public boolean handle(String messageId, long amount) {
        try {
            Boolean result = transactions.execute(status -> {
                if (inbox.existsById(messageId)) {
                    return false;
                }
                inbox.saveAndFlush(new InboxMessageEntity(messageId, amount, clock.instant()));
                return true;
            });
            return Boolean.TRUE.equals(result);
        } catch (DataIntegrityViolationException duplicateDelivery) {
            return false;
        }
    }
}
