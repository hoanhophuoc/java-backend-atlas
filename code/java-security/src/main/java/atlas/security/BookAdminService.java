package atlas.security;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class BookAdminService {

    private final BookService books;

    public BookAdminService(BookService books) {
        this.books = books;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String id, String tenant) {
        books.delete(id, tenant);
    }
}
