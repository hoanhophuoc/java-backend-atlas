package bible.java27.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    List<Author> findAllByOrderByNameAsc();

    @Query("select distinct a from Author a left join fetch a.books where a.id = :id")
    Optional<Author> findWithBooks(@Param("id") Long id);

    @EntityGraph(attributePaths = "books")
    @Query("select a from Author a where a.id = :id")
    Optional<Author> findWithBooksGraph(@Param("id") Long id);
}
