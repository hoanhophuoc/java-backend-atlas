package bible.apidesign;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class BookCatalog {

    private final Map<String, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(10);
    private final Map<String, Author> authors = Map.of(
            "author-bloch", new Author("author-bloch", "Joshua Bloch"),
            "author-martin", new Author("author-martin", "Robert C. Martin"),
            "author-winters", new Author("author-winters", "Titus Winters"),
            "author-kleppmann", new Author("author-kleppmann", "Martin Kleppmann"));

    public BookCatalog() {
        put(new Book("book-1", "Effective Java", "Joshua Bloch", 2018, "9780134685991", "java", "Addison-Wesley", 1));
        put(new Book("book-2", "Clean Code", "Robert C. Martin", 2008, "9780132350884", "craft", "Prentice Hall", 1));
        put(new Book("book-3", "Software Engineering at Google", "Titus Winters", 2020, "9781492082798", "craft", "O'Reilly", 1));
        put(new Book("book-4", "Designing Data-Intensive Applications", "Martin Kleppmann", 2017, "9781449373320", "architecture", "O'Reilly", 1));
    }

    private void put(Book book) {
        books.put(book.id(), book);
    }

    public Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    public List<Book> all() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::id))
                .toList();
    }

    public PageSlice page(int limit, String cursor, String genre, String sort) {
        Comparator<Book> comparator = switch (sort == null ? "title" : sort) {
            case "title" -> Comparator.comparing(Book::title).thenComparing(Book::id);
            case "year" -> Comparator.comparingInt(Book::year).thenComparing(Book::id);
            case "author" -> Comparator.comparing(Book::author).thenComparing(Book::id);
            default -> throw new InvalidQueryException("Unsupported sort field: " + sort);
        };
        List<Book> filtered = new ArrayList<>(books.values().stream()
                .filter(book -> genre == null || book.genre().equals(genre))
                .toList());
        filtered.sort(comparator);
        int start = 0;
        if (cursor != null && !cursor.isBlank()) {
            String decoded = decodeCursor(cursor);
            Optional<Book> anchor = filtered.stream()
                    .filter(book -> cursorKey(book, sort == null ? "title" : sort).equals(decoded))
                    .findFirst();
            if (anchor.isEmpty()) {
                throw new InvalidQueryException("Cursor does not match the current ordering");
            }
            start = filtered.indexOf(anchor.get()) + 1;
        }
        int end = Math.min(filtered.size(), start + limit);
        String next = end < filtered.size() && end > start
                ? encodeCursor(cursorKey(filtered.get(end - 1), sort == null ? "title" : sort))
                : null;
        return new PageSlice(filtered.subList(Math.min(start, filtered.size()), end), next);
    }

    private String cursorKey(Book book, String sort) {
        String value = switch (sort) {
            case "title" -> book.title();
            case "year" -> Integer.toString(book.year());
            case "author" -> book.author();
            default -> throw new InvalidQueryException("Unsupported sort field: " + sort);
        };
        return sort + "|" + value + "|" + book.id();
    }

    private String encodeCursor(String key) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(key.getBytes(StandardCharsets.UTF_8));
    }

    private String decodeCursor(String cursor) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(cursor);
            String value = new String(decoded, StandardCharsets.UTF_8);
            if (value.isBlank() || !value.contains("|")) {
                throw new InvalidQueryException("Invalid pagination cursor");
            }
            return value;
        } catch (IllegalArgumentException ex) {
            throw new InvalidQueryException("Invalid pagination cursor");
        }
    }

    public Book create(CreateBookRequest request) {
        if (books.values().stream().anyMatch(book -> book.isbn().equals(request.isbn()))) {
            throw new BookConflictException("A book with ISBN " + request.isbn() + " already exists");
        }
        String id = "book-" + idSequence.incrementAndGet();
        Book created = new Book(id, request.title(), request.author(), request.year(),
                request.isbn(), request.genre(), request.publisher().name(), 1);
        books.put(id, created);
        return created;
    }

    public Book update(String id, UpdateBookRequest request, String ifMatch) {
        Book current = findById(id).orElseThrow(() -> new BookNotFoundException(id));
        String currentEtag = etag(current);
        if (ifMatch == null || !ifMatch.equals(currentEtag)) {
            throw new PreconditionFailedException("If-Match header does not match current ETag " + currentEtag);
        }
        Book updated = new Book(current.id(), request.title(), current.author(), request.year(),
                current.isbn(), request.genre(), current.publisher(), current.version() + 1);
        books.put(id, updated);
        return updated;
    }

    public void delete(String id) {
        if (books.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }

    public Optional<Author> findAuthor(String authorId) {
        return Optional.ofNullable(authors.get(authorId));
    }

    public String authorIdFor(String authorName) {
        return authors.values().stream()
                .filter(author -> author.name().equals(authorName))
                .map(Author::id)
                .findFirst()
                .orElse("author-unknown");
    }

    public static String etag(Book book) {
        return "\"" + book.id() + "-v" + book.version() + "\"";
    }

    public record PageSlice(List<Book> items, String nextCursor) {
    }
}
