package bible.testing.book;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BookRepositoryTest {

    @Autowired
    private BookRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @Order(1)
    void savesBookInsideTestMethodTransaction() {
        repository.saveAndFlush(new Book("Rollback Probe", "Probe Author", "9999999999999", 10));

        assertThat(repository.findByIsbn("9999999999999")).isPresent();
    }

    @Test
    @Order(2)
    void rollsBackPreviousTestMethodTransaction() {
        assertThat(repository.findByIsbn("9999999999999")).isEmpty();
    }

    @Test
    void findsBooksByAuthorIgnoringCaseOrderedByTitle() {
        repository.saveAll(List.of(
                new Book("Zeta", "Joshua Bloch", "9780000000001", 100),
                new Book("Alpha", "Joshua Bloch", "9780000000002", 200),
                new Book("Other", "Brian Goetz", "9780000000003", 300)));
        repository.flush();

        assertThat(repository.findByAuthorIgnoreCaseOrderByTitleAsc("joshua bloch"))
                .extracting(Book::getTitle)
                .containsExactly("Alpha", "Zeta");
        assertThat(repository.existsByIsbn("9780000000002")).isTrue();
    }

    @Test
    void testEntityManagerPersistsAndFlushesBook() {
        entityManager.persist(new Book("Clean Code", "Robert C. Martin", "9780000000004", 464));
        entityManager.flush();
        entityManager.clear();

        assertThat(repository.findByIsbn("9780000000004"))
                .get()
                .extracting(Book::getTitle)
                .isEqualTo("Clean Code");
    }
}
