package atlas.testing.catalog;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/catalog")
public class CatalogController {

    private static final Map<String, CatalogBook> CATALOG = Map.of(
            "9780134685991", new CatalogBook("9780134685991", "Effective Java", 416),
            "9780132350884", new CatalogBook("9780132350884", "Clean Code", 464));

    @GetMapping("/{isbn}")
    public CatalogBook get(@PathVariable String isbn) {
        CatalogBook book = CATALOG.get(isbn);
        if (book == null) {
            throw new CatalogBookNotFoundException(isbn);
        }
        return book;
    }
}
