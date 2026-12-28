package atlas.testing.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.transaction.TestTransaction;

@DataJpaTest
class BookRepositorySliceTest {

    private static final Instant NOW = Instant.parse("2026-12-23T10:15:30Z");

    @Autowired
    private BookRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesAndFindsByIsbn() {
        repository.saveAndFlush(new Book("Effective Java", "Joshua Bloch", "9780134685991", 416, NOW));

        assertThat(repository.findByIsbn("9780134685991"))
                .get()
                .extracting(Book::getTitle, Book::getPages)
                .containsExactly("Effective Java", 416);
        assertThat(repository.existsByIsbn("9780134685991")).isTrue();
    }

    @Test
    void findsByAuthorIgnoringCaseOrderedByTitle() {
        repository.saveAll(List.of(
                new Book("Zeta", "Joshua Bloch", "9780000000001", 100, NOW),
                new Book("Alpha", "Joshua Bloch", "9780000000002", 200, NOW),
                new Book("Other", "Brian Goetz", "9780000000003", 300, NOW)));
        repository.flush();

        assertThat(repository.findByAuthorIgnoreCaseOrderByTitleAsc("joshua bloch"))
                .extracting(Book::getTitle)
                .containsExactly("Alpha", "Zeta");
    }

    @Test
    void uniqueIsbnConstraintIsEnforcedOnFlush() {
        repository.saveAndFlush(new Book("First", "Author", "9780134685991", 100, NOW));

        assertThatThrownBy(() -> repository.saveAndFlush(
                new Book("Second", "Author", "9780134685991", 120, NOW)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void testManagedTransactionRollsBackAfterTestTransactionEnds() {
        repository.saveAndFlush(new Book("Rollback Probe", "Probe", "9999999999999", 10, NOW));
        assertThat(repository.findByIsbn("9999999999999")).isPresent();

        TestTransaction.end();

        assertThat(repository.findByIsbn("9999999999999")).isEmpty();
    }
}
