package atlas.architecture.catalog.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface CatalogRepository extends JpaRepository<CatalogEntity, Long> {

    Optional<CatalogEntity> findByIsbn(String isbn);
}
