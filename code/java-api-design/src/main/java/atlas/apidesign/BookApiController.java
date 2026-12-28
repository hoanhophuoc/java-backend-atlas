package atlas.apidesign;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/books")
public class BookApiController {

    private final BookCatalog catalog;
    private final Map<String, StoredCreation> idempotentCreations = new ConcurrentHashMap<>();

    public BookApiController(BookCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping(version = "1.0")
    List<BookV1> listV1() {
        return catalog.all().stream().map(BookV1::from).toList();
    }

    @GetMapping(version = "1.1")
    BookPageResponse list(
            @RequestParam(defaultValue = "20") @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(50) int limit,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String sort) {
        BookCatalog.PageSlice slice = catalog.page(limit, cursor, genre, sort);
        return new BookPageResponse(slice.items().stream().map(BookResponse::from).toList(), slice.nextCursor());
    }

    @GetMapping(value = "/{id}", version = "1.0", produces = MediaType.APPLICATION_JSON_VALUE)
    BookV1 getV1(@PathVariable String id) {
        return catalog.findById(id).map(BookV1::from).orElseThrow(() -> new BookNotFoundException(id));
    }

    @GetMapping(value = "/{id}", version = "1.1", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<BookResponse> get(@PathVariable String id,
            @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        Book book = catalog.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        String etag = BookCatalog.etag(book);
        if (etag.equals(ifNoneMatch)) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag).build();
        }
        return ResponseEntity.ok().eTag(etag).body(BookResponse.from(book));
    }

    @GetMapping(value = "/{id}/citation", version = "1.1", produces = MediaType.TEXT_PLAIN_VALUE)
    String citation(@PathVariable String id) {
        Book book = catalog.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        return book.author() + ". " + book.title() + " (" + book.year() + ").";
    }

    @PostMapping(version = "1.1", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        if (idempotencyKey != null) {
            StoredCreation existing = idempotentCreations.get(idempotencyKey);
            if (existing != null) {
                return ResponseEntity.created(existing.location()).body(BookResponse.from(existing.book()));
            }
        }
        Book created = catalog.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        if (idempotencyKey != null) {
            idempotentCreations.put(idempotencyKey, new StoredCreation(location, created));
        }
        return ResponseEntity.created(location).body(BookResponse.from(created));
    }

    @PutMapping(value = "/{id}", version = "1.1", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> update(@PathVariable String id,
            @Valid @RequestBody UpdateBookRequest request,
            @RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch) {
        Book updated = catalog.update(id, request, ifMatch);
        return ResponseEntity.noContent().eTag(BookCatalog.etag(updated)).build();
    }

    @DeleteMapping(value = "/{id}", version = "1.1")
    ResponseEntity<Void> delete(@PathVariable String id) {
        catalog.delete(id);
        return ResponseEntity.noContent().build();
    }

    private record StoredCreation(URI location, Book book) {
    }
}
