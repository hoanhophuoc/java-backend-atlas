package atlas.architecture.catalog.internal;

import atlas.architecture.catalog.CatalogBook;
import atlas.architecture.catalog.CatalogService;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class JpaCatalogService implements CatalogService {

    private final CatalogRepository repository;

    JpaCatalogService(CatalogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public CatalogBook register(CatalogBook book) {
        if (book.isbn() == null || !book.isbn().matches("[0-9]{13}")) {
            throw new IllegalArgumentException("ISBN must contain 13 digits");
        }
        if (book.title() == null || book.title().isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        return repository.save(new CatalogEntity(book.isbn(), book.title().trim(), book.pages())).toDomain();
    }

    @Override
    public Optional<CatalogBook> findByIsbn(String isbn) {
        return repository.findByIsbn(isbn).map(CatalogEntity::toDomain);
    }
}
