package atlas.testing.book;

import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository repository;
    private final Clock clock;

    public BookService(BookRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findByAuthor(String author) {
        List<Book> books = (author == null || author.isBlank())
                ? repository.findAll(Sort.by("title").ascending())
                : repository.findByAuthorIgnoreCaseOrderByTitleAsc(author.trim());
        return books.stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse get(long id) {
        return repository.findById(id)
                .map(BookResponse::from)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    public BookResponse create(CreateBookRequest request) {
        if (repository.existsByIsbn(request.isbn())) {
            throw new DuplicateIsbnException(request.isbn());
        }
        Book saved = repository.save(new Book(
                BookInputRules.normalizeTitle(request.title()),
                BookInputRules.normalizeAuthor(request.author()),
                request.isbn(),
                request.pages(),
                clock.instant()));
        return BookResponse.from(saved);
    }
}
