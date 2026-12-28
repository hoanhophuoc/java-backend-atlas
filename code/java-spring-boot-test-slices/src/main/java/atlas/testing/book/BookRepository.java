package atlas.testing.book;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByAuthorIgnoreCaseOrderByTitleAsc(String author);

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);
}
