package atlas.java27.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

@SpringBootTest
class TransactionAndLockingTest {

    @Autowired
    private BookstoreService service;

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private BookRepository books;

    @BeforeEach
    void cleanDatabase() {
        books.deleteAll();
        authors.deleteAll();
    }

    private Long savedBookId(String title) {
        Long authorId = service.createAuthorWithBooks("Transactional Author", List.of(
                new NewBook(title, "9780000000001", LocalDate.of(2020, 1, 1))));
        return books.findAll().getFirst().getId();
    }

    @Test
    void dirtyCheckingFlushesUpdateOnCommit() {
        Long bookId = savedBookId("Old Title");

        service.renameBook(bookId, "New Title");

        Book reloaded = books.findById(bookId).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("New Title");
        assertThat(reloaded.getVersion()).isEqualTo(1);
    }

    @Test
    void uncheckedExceptionRollsBackTransaction() {
        assertThatThrownBy(() -> service.createThenFailUnchecked("Rolled Back"))
                .isInstanceOf(IllegalStateException.class);

        assertThat(authors.findAllByOrderByNameAsc())
                .noneMatch(author -> author.getName().equals("Rolled Back"));
    }

    @Test
    void checkedExceptionCommitsUnlessRollbackRuleIsSet() {
        assertThatThrownBy(() -> service.createThenFailChecked("Committed On Checked"))
                .isInstanceOf(IOException.class);

        assertThat(authors.findAllByOrderByNameAsc())
                .anyMatch(author -> author.getName().equals("Committed On Checked"));
    }

    @Test
    void staleVersionFailsOptimisticLock() {
        Long bookId = savedBookId("Concurrent Title");
        Book firstCopy = books.findById(bookId).orElseThrow();
        Book staleCopy = books.findById(bookId).orElseThrow();

        firstCopy.rename("First Commit");
        books.saveAndFlush(firstCopy);

        staleCopy.rename("Stale Commit");
        assertThatThrownBy(() -> books.saveAndFlush(staleCopy))
                .isInstanceOf(OptimisticLockingFailureException.class);

        Book reloaded = books.findById(bookId).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("First Commit");
        assertThat(reloaded.getVersion()).isEqualTo(1);
    }

    @Test
    void pessimisticWriteLockSerializesUpdateInsideTransaction() {
        Long bookId = savedBookId("Locked Title");

        service.renameWithPessimisticLock(bookId, "Locked Update");

        Book reloaded = books.findById(bookId).orElseThrow();
        assertThat(reloaded.getTitle()).isEqualTo("Locked Update");
        assertThat(reloaded.getVersion()).isEqualTo(1);
    }

    @Test
    void readOnlyTransactionalServiceReturnsDtoProjection() {
        Long authorId = service.createAuthorWithBooks("Projection Author", List.of(
                new NewBook("Projected Book", "9780000000002", LocalDate.of(2021, 2, 2))));

        List<BookSummary> summaries = service.summariesForAuthor(authorId);

        assertThat(summaries).containsExactly(
                new BookSummary(books.findAll().getFirst().getId(), "Projected Book", "Projection Author"));
    }
}
