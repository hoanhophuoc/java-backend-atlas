package atlas.architecture.inventory.internal;

import atlas.architecture.order.OrderPlaced;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class OrderPlacedListener {

    private final StockRepository repository;

    OrderPlacedListener(StockRepository repository) {
        this.repository = repository;
    }

    @ApplicationModuleListener
    void on(OrderPlaced event) {
        StockEntity stock = repository.findByIsbn(event.isbn())
                .orElseThrow(() -> new IllegalStateException("No stock record for ISBN " + event.isbn()));
        stock.reserve(event.quantity());
        repository.save(stock);
    }
}
