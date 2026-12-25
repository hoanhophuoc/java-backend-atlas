package bible.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("bookPermission")
public class BookPermission {

    private final BookStore store;

    public BookPermission(BookStore store) {
        this.store = store;
    }

    public boolean canEdit(String id, String tenant, Authentication authentication) {
        return store.findForTenant(id, tenant)
                .map(book -> book.owner().equals(authentication.getName())
                        || authentication.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
                .orElse(false);
    }
}
