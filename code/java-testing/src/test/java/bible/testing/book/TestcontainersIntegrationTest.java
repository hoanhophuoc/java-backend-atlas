package bible.testing.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import bible.testing.PostgresTestConfig;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfig.class)
class TestcontainersIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-12-23T10:15:30Z");

    @Autowired
    private DataSource dataSource;

    @Autowired
    private BookRepository repository;

    @Autowired
    private BookService service;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void connectsToRealPostgresContainer() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            String product = connection.getMetaData().getDatabaseProductName();
            String url = connection.getMetaData().getURL();

            assertThat(product).isEqualTo("PostgreSQL");
            assertThat(url).startsWith("jdbc:postgresql://");
        }
    }

    @Test
    void databaseEnforcesUniqueIsbnConstraint() {
        repository.saveAndFlush(new Book("First", "Author", "9780134685991", 100, NOW));

        assertThatThrownBy(() -> repository.saveAndFlush(
                new Book("Second", "Author", "9780134685991", 120, NOW)))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void persistsAndQueriesBooksThroughRepository() {
        repository.saveAll(List.of(
                new Book("Zeta", "Joshua Bloch", "9780000000001", 100, NOW),
                new Book("Alpha", "Joshua Bloch", "9780000000002", 200, NOW)));
        repository.flush();

        assertThat(repository.findByAuthorIgnoreCaseOrderByTitleAsc("joshua bloch"))
                .extracting(Book::getTitle)
                .containsExactly("Alpha", "Zeta");
        assertThat(repository.findByIsbn("9780000000001"))
                .get()
                .extracting(Book::getPages)
                .isEqualTo(100);
    }

    @Test
    void transactionRollbackLeavesNoRow() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);

        template.executeWithoutResult(status -> {
            repository.save(new Book("Rolled Back", "Author", "9999999999999", 10, NOW));
            assertThat(repository.findByIsbn("9999999999999")).isPresent();
            status.setRollbackOnly();
        });

        assertThat(repository.findByIsbn("9999999999999")).isEmpty();
    }

    @Test
    void serviceCreatePersistsAndRejectsDuplicateIsbn() {
        BookResponse created = service.create(
                new CreateBookRequest("  Effective Java ", " Joshua Bloch ", "9780134685991", 416));

        assertThat(created.id()).isNotNull();
        assertThat(created.title()).isEqualTo("Effective Java");
        assertThat(repository.findByIsbn("9780134685991")).isPresent();
        assertThatThrownBy(() -> service.create(
                new CreateBookRequest("Duplicate", "Someone", "9780134685991", 100)))
                .isInstanceOf(DuplicateIsbnException.class);
        assertThat(repository.count()).isEqualTo(1);
    }
}
