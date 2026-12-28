package atlas.java27.persistence;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    List<Book> findByAuthorNameContainingIgnoreCaseOrderByTitleAsc(String namePart);

    List<BookTitle> findTitlesByAuthorIdOrderByTitleAsc(Long authorId);

    Page<Book> findByAuthorNameContainingIgnoreCase(String namePart, Pageable pageable);

    @Query("select b from Book b join fetch b.author where b.author.id = :authorId order by b.title")
    List<Book> findWithAuthorByAuthorId(@Param("authorId") Long authorId);

    @EntityGraph(attributePaths = "author")
    List<Book> findGraphByAuthorIdOrderByTitleAsc(Long authorId);

    @Query("select new atlas.java27.persistence.BookSummary(b.id, b.title, b.author.name) "
            + "from Book b where b.author.id = :authorId order by b.title")
    List<BookSummary> findSummariesByAuthorId(@Param("authorId") Long authorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);
}
