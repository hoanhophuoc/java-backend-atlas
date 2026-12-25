package bible.architecture.catalog;

import java.util.Optional;

public interface CatalogService {

    CatalogBook register(CatalogBook book);

    Optional<CatalogBook> findByIsbn(String isbn);
}
