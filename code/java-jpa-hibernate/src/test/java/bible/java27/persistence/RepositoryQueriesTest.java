package bible.java27.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.criteria.Join;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@DataJpaTest
class RepositoryQueriesTest {

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private BookRepository books;

    @Autowired
    private TestEntityManager entityManager;

    private Author bloch;
    private Author goetz;

    @BeforeEach
    void setUp() {
        bloch = new Author("Joshua Bloch");
        bloch.addBook(new Book("Effective Java", "9780134685991", LocalDate.of(2018, 1, 6)));
        bloch.addBook(new Book("Java Puzzlers", "9780321336781", LocalDate.of(2005, 6, 24)));
        bloch.addBook(new Book("Java Concurrency in Practice", "9780321349606", LocalDate.of(2006, 5, 9)));

        goetz = new Author("Brian Goetz");
        goetz.addBook(new Book("Java Concurrency in Practice", "9780321349606-copy", LocalDate.of(2006, 5, 9)));

        authors.saveAllAndFlush(List.of(bloch, goetz));
        entityManager.clear();
    }

    @Test
    void derivedQueryFindsBooksByAuthorNameIgnoringCase() {
        List<Book> found = books.findByAuthorNameContainingIgnoreCaseOrderByTitleAsc("joshua bloch");

        assertThat(found)
                .extracting(Book::getTitle)
                .containsExactly("Effective Java", "Java Concurrency in Practice", "Java Puzzlers");
    }

    @Test
    void fetchJoinLoadsBooksAndAuthorInOneQuery() {
        List<Book> found = books.findWithAuthorByAuthorId(bloch.getId());

        assertThat(found).hasSize(3);
        assertThat(found)
                .allSatisfy(book -> assertThat(book.getAuthor().getName()).isEqualTo("Joshua Bloch"));
    }

    @Test
    void entityGraphLoadsAuthorForEachBook() {
        List<Book> found = books.findGraphByAuthorIdOrderByTitleAsc(goetz.getId());

        assertThat(found).hasSize(1);
        assertThat(found.getFirst().getAuthor().getName()).isEqualTo("Brian Goetz");
    }

    @Test
    void constructorExpressionReturnsRecordDto() {
        List<BookSummary> summaries = books.findSummariesByAuthorId(goetz.getId());

        assertThat(summaries)
                .containsExactly(new BookSummary(goetz.getBooks().getFirst().getId(),
                        "Java Concurrency in Practice", "Brian Goetz"));
    }

    @Test
    void interfaceProjectionSelectsOnlyTitleAndIsbn() {
        List<BookTitle> titles = books.findTitlesByAuthorIdOrderByTitleAsc(bloch.getId());

        assertThat(titles)
                .extracting(BookTitle::getTitle)
                .containsExactly("Effective Java", "Java Concurrency in Practice", "Java Puzzlers");
        assertThat(titles).allSatisfy(projection -> assertThat(projection.getIsbn()).isNotBlank());
    }

    @Test
    void pageableReturnsContentTotalAndStableSort() {
        Page<Book> page = books.findByAuthorNameContainingIgnoreCase(
                "joshua bloch", PageRequest.of(0, 2, Sort.by("title").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(Book::getTitle)
                .containsExactly("Effective Java", "Java Concurrency in Practice");
    }

    @Test
    void specificationCombinesPredicatesWithCriteriaApi() {
        Specification<Book> byAuthorAndTitle = (root, query, cb) -> {
            Join<Book, Author> author = root.join("author");
            return cb.and(
                    cb.equal(author.get("name"), "Joshua Bloch"),
                    cb.like(cb.lower(root.get("title")), "%java%"));
        };

        List<Book> found = books.findAll(byAuthorAndTitle, Sort.by("title"));

        assertThat(found)
                .extracting(Book::getTitle)
                .containsExactly("Effective Java", "Java Concurrency in Practice", "Java Puzzlers");
    }
}
