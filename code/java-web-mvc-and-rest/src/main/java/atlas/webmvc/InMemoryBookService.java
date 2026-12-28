package atlas.webmvc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class InMemoryBookService implements BookService {

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public synchronized List<Book> findAll(String author) {
        if (author == null || author.isBlank()) {
            return new ArrayList<>(books.values());
        }
        return books.values().stream()
                .filter((book) -> book.author().equalsIgnoreCase(author))
                .toList();
    }

    @Override
    public synchronized Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public synchronized Book create(CreateBookRequest request) {
        String id = "book-" + sequence.incrementAndGet();
        Book book = new Book(id, request.title().strip(), request.author().strip(),
                request.year(), request.isbn());
        books.put(id, book);
        return book;
    }

    @Override
    public synchronized boolean deleteById(String id) {
        return books.remove(id) != null;
    }
}
