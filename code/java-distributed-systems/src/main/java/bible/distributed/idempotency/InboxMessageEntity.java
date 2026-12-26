package bible.distributed.idempotency;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "inbox_messages")
public class InboxMessageEntity {

    @Id
    private String messageId;

    private long amount;

    private Instant processedAt;

    protected InboxMessageEntity() {
    }

    public InboxMessageEntity(String messageId, long amount, Instant processedAt) {
        this.messageId = messageId;
        this.amount = amount;
        this.processedAt = processedAt;
    }

    public String getMessageId() {
        return messageId;
    }

    public long getAmount() {
        return amount;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
