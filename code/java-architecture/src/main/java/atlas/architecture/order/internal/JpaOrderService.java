package atlas.architecture.order.internal;

import atlas.architecture.order.OrderPlaced;
import atlas.architecture.order.OrderService;
import atlas.architecture.order.OrderView;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class JpaOrderService implements OrderService {

    private final OrderRepository repository;
    private final ApplicationEventPublisher events;

    JpaOrderService(OrderRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Override
    @Transactional
    public OrderView place(String isbn, int quantity) {
        if (isbn == null || !isbn.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("ISBN must contain 13 digits");
        }
        if (quantity < 1 || quantity > 100) {
            throw new IllegalArgumentException("Quantity must be between 1 and 100");
        }
        OrderEntity saved = repository.save(new OrderEntity(isbn, quantity));
        events.publishEvent(new OrderPlaced("order-" + saved.getId(), isbn, quantity));
        return saved.toView();
    }

    @Override
    public List<OrderView> findAll() {
        return repository.findAll(Sort.by("id").ascending()).stream().map(OrderEntity::toView).toList();
    }

    @Override
    public Optional<OrderView> findById(long id) {
        return repository.findById(id).map(OrderEntity::toView);
    }
}
