package bible.distributed.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxMessageRepository extends JpaRepository<InboxMessageEntity, String> {
}
