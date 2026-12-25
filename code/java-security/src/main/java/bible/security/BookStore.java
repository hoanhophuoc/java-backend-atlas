package bible.security;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

@Component
public class BookStore {

    private final Map<String, Book> books = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(10);

    public BookStore() {
        books.put("b1", new Book("b1", "Effective Java", "alice", "acme"));
        books.put("b2", new Book("b2", "Clean Code", "bob", "acme"));
        books.put("b3", new Book("b3", "Designing Data-Intensive Applications", "carol", "globex"));
        books.put("b4", new Book("b4", "Domain-Driven Design", "alice", "acme"));
    }

    public List<Book> findByTenant(String tenant) {
        return books.values().stream()
                .filter(book -> book.tenant().equals(tenant))
                .sorted((left, right) -> left.id().compareTo(right.id()))
                .toList();
    }

    public Optional<Book> findForTenant(String id, String tenant) {
        return Optional.ofNullable(books.get(id))
                .filter(book -> book.tenant().equals(tenant));
    }

    public Optional<Book> find(String id) {
        return Optional.ofNullable(books.get(id));
    }

    public Book save(Book book) {
        books.put(book.id(), book);
        return book;
    }

    public Book create(String title, String owner, String tenant) {
        String id = "book-" + sequence.incrementAndGet();
        return save(new Book(id, title, owner, tenant));
    }

    public void delete(String id) {
        books.remove(id);
    }
}
