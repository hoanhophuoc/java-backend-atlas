package atlas.springai.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CatalogService {

    public record Book(String id, String tenantId, String title, String author, int availableCopies) {
    }

    private final Map<String, Map<String, Book>> tenants = new LinkedHashMap<>();

    public static CatalogService seeded() {
        CatalogService service = new CatalogService();
        service.put(new Book("B-1", "acme", "Spring AI in Action", "Craig Walls", 2));
        service.put(new Book("B-2", "acme", "AI Engineering", "Chip Huyen", 1));
        service.put(new Book("G-1", "globex", "Globex Pricing Playbook", "Globex", 1));
        return service;
    }

    public synchronized void put(Book book) {
        tenants.computeIfAbsent(book.tenantId(), key -> new LinkedHashMap<>()).put(book.id(), book);
    }

    public synchronized Optional<Book> find(String tenantId, String bookId) {
        return Optional.ofNullable(tenants.getOrDefault(tenantId, Map.of()).get(bookId));
    }

    public synchronized List<Book> search(String tenantId, String keyword) {
        String needle = keyword == null ? "" : keyword.toLowerCase();
        return tenants.getOrDefault(tenantId, Map.of()).values().stream()
                .filter(book -> book.title().toLowerCase().contains(needle))
                .toList();
    }

    public synchronized Book reserve(String tenantId, String bookId) {
        Book book = find(tenantId, bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found in tenant catalog: " + bookId));
        if (book.availableCopies() <= 0) {
            throw new IllegalStateException("No copies available for " + bookId);
        }
        Book updated = new Book(book.id(), book.tenantId(), book.title(), book.author(),
                book.availableCopies() - 1);
        put(updated);
        return updated;
    }

    public synchronized String delete(String tenantId, String bookId) {
        Map<String, Book> catalog = tenants.get(tenantId);
        if (catalog == null || catalog.remove(bookId) == null) {
            return "BOOK_NOT_FOUND";
        }
        return "DELETED:" + bookId;
    }
}
