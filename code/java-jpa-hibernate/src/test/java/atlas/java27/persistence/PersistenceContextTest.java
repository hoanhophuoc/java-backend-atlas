package atlas.java27.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
class PersistenceContextTest {

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private BookRepository books;

    @Autowired
    private TestEntityManager entityManager;

    private Author persistedAuthorWithBook() {
        Author author = new Author("Joshua Bloch");
        author.addBook(new Book("Effective Java", "9780134685991", LocalDate.of(2018, 1, 6)));
        return authors.saveAndFlush(author);
    }

    @Test
    void savesAggregateWithSequenceIdAndVersion() {
        Author author = persistedAuthorWithBook();

        assertThat(author.getId()).isNotNull();
        Book book = author.getBooks().getFirst();
        assertThat(book.getId()).isNotNull();
        assertThat(book.getVersion()).isZero();
        assertThat(book.getIsbn()).isEqualTo("9780134685991");
    }

    @Test
    void dirtyCheckingUpdatesTitleAndIncrementsVersionOnFlush() {
        Author author = persistedAuthorWithBook();
        Book book = author.getBooks().getFirst();

        book.rename("Effective Java, Third Edition");
        entityManager.flush();
        entityManager.clear();

        Book reloaded = books.findById(book.getId()).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("Effective Java, Third Edition");
        assertThat(reloaded.getVersion()).isEqualTo(1);
    }

    @Test
    void orphanRemovalDeletesChildWhenRemovedFromAggregate() {
        Author author = persistedAuthorWithBook();
        Book book = author.getBooks().getFirst();

        author.removeBook(book);
        entityManager.flush();
        entityManager.clear();

        assertThat(books.findById(book.getId())).isEmpty();
        assertThat(authors.findById(author.getId())).isPresent();
    }

    @Test
    void beanValidationRejectsBlankTitleBeforeInsert() {
        Author author = new Author("Invalid Author");
        author.addBook(new Book(" ", "9780000000000", LocalDate.now()));

        assertThatThrownBy(() -> authors.saveAndFlush(author))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
