package bible.architecture.inventory.internal;

import bible.architecture.inventory.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class JpaInventoryService implements InventoryService {

    private final StockRepository repository;

    JpaInventoryService(StockRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void receive(String isbn, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        StockEntity stock = repository.findByIsbn(isbn)
                .orElseGet(() -> new StockEntity(isbn, 0));
        stock.add(quantity);
        repository.save(stock);
    }

    @Override
    public int stockFor(String isbn) {
        return repository.findByIsbn(isbn).map(StockEntity::getQuantity).orElse(0);
    }
}
