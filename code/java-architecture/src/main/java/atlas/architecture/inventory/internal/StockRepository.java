package atlas.architecture.inventory.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface StockRepository extends JpaRepository<StockEntity, Long> {

    Optional<StockEntity> findByIsbn(String isbn);
}
