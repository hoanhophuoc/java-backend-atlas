package bible.distributed.consistency;

import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderPlacementService {

    private final OrderRepository orders;
    private final OutboxEventRepository outbox;
    private final Clock clock;

    public OrderPlacementService(OrderRepository orders, OutboxEventRepository outbox, Clock clock) {
        this.orders = orders;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public OrderEntity place(String isbn, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        OrderEntity order = orders.saveAndFlush(new OrderEntity(isbn, quantity));
        String payload = "order:" + order.getId() + ":" + isbn + ":" + quantity;
        outbox.save(new OutboxEventEntity(
                String.valueOf(order.getId()), "OrderPlaced", payload, clock.instant()));
        return order;
    }
}
