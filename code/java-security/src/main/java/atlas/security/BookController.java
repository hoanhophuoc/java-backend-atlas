package atlas.security;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BookController {

    private final BookService books;
    private final BookAdminService adminService;

    public BookController(BookService books, BookAdminService adminService) {
        this.books = books;
        this.adminService = adminService;
    }

    @GetMapping("/public/ping")
    Map<String, String> ping() {
        return Map.of("status", "ok");
    }

    @GetMapping("/public/boom")
    Map<String, String> boom() {
        throw new IllegalStateException("secret internal detail");
    }

    @GetMapping("/tenant/me")
    Map<String, Object> me(Authentication authentication) {
        Jwt jwt = jwt(authentication);
        return Map.of(
                "subject", jwt.getSubject(),
                "tenant", jwt.getClaimAsString("tenant"),
                "authorities", authentication.getAuthorities().stream()
                        .map(Object::toString).sorted().toList());
    }

    @GetMapping("/books")
    List<Book> list(Authentication authentication) {
        return books.list(tenant(authentication));
    }

    @GetMapping("/books/{id}")
    Book get(@PathVariable String id, Authentication authentication) {
        return books.find(id, tenant(authentication));
    }

    @PostMapping("/books")
    ResponseEntity<Book> create(@Valid @RequestBody CreateBookRequest request,
            Authentication authentication) {
        Book created = books.create(request.title().trim(), jwt(authentication));
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    @PutMapping("/books/{id}")
    Book rename(@PathVariable String id, @Valid @RequestBody UpdateBookRequest request,
            Authentication authentication) {
        String tenant = tenant(authentication);
        books.find(id, tenant);
        return books.rename(id, request.title().trim(), tenant);
    }

    @DeleteMapping("/books/{id}")
    ResponseEntity<Void> delete(@PathVariable String id, Authentication authentication) {
        adminService.delete(id, tenant(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/reports")
    Map<String, String> reports() {
        return Map.of("report", "monthly");
    }

    @GetMapping("/export/books")
    List<Book> export(Authentication authentication) {
        return books.list(tenant(authentication));
    }

    private static Jwt jwt(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken token) {
            return token.getToken();
        }
        throw new org.springframework.security.access.AccessDeniedException("JWT required");
    }

    private static String tenant(Authentication authentication) {
        String tenant = jwt(authentication).getClaimAsString("tenant");
        if (tenant == null || tenant.isBlank()) {
            throw new org.springframework.security.access.AccessDeniedException("Missing tenant claim");
        }
        return tenant;
    }
}
