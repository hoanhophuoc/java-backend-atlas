package bible.security;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookStore store;

    public BookService(BookStore store) {
        this.store = store;
    }

    public List<Book> list(String tenant) {
        return store.findByTenant(tenant);
    }

    public Book find(String id, String tenant) {
        return store.findForTenant(id, tenant)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(String title, Jwt jwt) {
        String tenant = jwt.getClaimAsString("tenant");
        if (tenant == null || tenant.isBlank()) {
            throw new AccessDeniedException("Missing tenant claim");
        }
        return store.create(title, jwt.getSubject(), tenant);
    }

    @PreAuthorize("@bookPermission.canEdit(#id, #tenant, authentication)")
    public Book rename(String id, String title, String tenant) {
        Book existing = find(id, tenant);
        return store.save(new Book(existing.id(), title, existing.owner(), existing.tenant()));
    }

    public void delete(String id, String tenant) {
        Book existing = find(id, tenant);
        store.delete(existing.id());
    }
}
