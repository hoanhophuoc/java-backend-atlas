package bible.java27.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class FetchPerformanceTest {

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private BookRepository books;

    @Autowired
    private TestEntityManager entityManager;

    private Long firstAuthorId;

    @BeforeEach
    void setUp() {
        for (int i = 1; i <= 3; i++) {
            Author author = new Author("Author " + i);
            author.addBook(new Book("Book " + i + "A", "978000000001" + i, LocalDate.of(2020, 1, i)));
            author.addBook(new Book("Book " + i + "B", "978000000002" + i, LocalDate.of(2020, 2, i)));
            authors.save(author);
        }
        authors.flush();
        firstAuthorId = authors.findAllByOrderByNameAsc().getFirst().getId();
        entityManager.clear();
    }

    private Statistics statistics() {
        return entityManager.getEntityManager()
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
    }

    @Test
    void lazyCollectionAccessProducesNPlusOneQueries() {
        Statistics stats = statistics();
        stats.clear();

        List<Author> all = authors.findAllByOrderByNameAsc();
        int sizes = all.stream().mapToInt(author -> author.getBooks().size()).sum();

        assertThat(sizes).isEqualTo(6);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(4);
    }

    @Test
    void joinFetchAvoidsNPlusOneQueries() {
        Statistics stats = statistics();
        stats.clear();

        Author author = authors.findWithBooks(firstAuthorId).orElseThrow();

        assertThat(author.getBooks()).hasSize(2);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void entityGraphLoadsBooksWithAuthorQuery() {
        Statistics stats = statistics();
        stats.clear();

        Author author = authors.findWithBooksGraph(firstAuthorId).orElseThrow();

        assertThat(author.getBooks()).hasSize(2);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void dtoProjectionDoesNotLoadManagedEntities() {
        Statistics stats = statistics();
        stats.clear();

        List<BookSummary> summaries = books.findSummariesByAuthorId(firstAuthorId);

        assertThat(summaries).hasSize(2);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
        assertThat(stats.getEntityLoadCount()).isZero();
    }

    @Test
    void entityGraphLoadsAuthorWithBookQuery() {
        Statistics stats = statistics();
        stats.clear();

        List<Book> found = books.findGraphByAuthorIdOrderByTitleAsc(firstAuthorId);
        String authorName = found.getFirst().getAuthor().getName();

        assertThat(authorName).isEqualTo("Author 1");
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }
}
