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

@DataJpaTest(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "spring.jpa.properties.hibernate.default_batch_fetch_size=10"
})
class BatchFetchTest {

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        for (int i = 1; i <= 3; i++) {
            Author author = new Author("Batch Author " + i);
            author.addBook(new Book("Batch Book " + i, "978000000003" + i, LocalDate.of(2020, 3, i)));
            authors.save(author);
        }
        authors.flush();
        entityManager.clear();
    }

    @Test
    void defaultBatchFetchSizeLoadsCollectionsInBatches() {
        Statistics stats = entityManager.getEntityManager()
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        stats.clear();

        List<Author> all = authors.findAllByOrderByNameAsc();
        int sizes = all.stream().mapToInt(author -> author.getBooks().size()).sum();

        assertThat(sizes).isEqualTo(3);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(2);
    }
}
