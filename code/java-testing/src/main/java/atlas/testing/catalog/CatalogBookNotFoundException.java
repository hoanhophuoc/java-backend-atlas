package atlas.testing.catalog;

public class CatalogBookNotFoundException extends RuntimeException {

    private final String isbn;

    public CatalogBookNotFoundException(String isbn) {
        super("Catalog has no book with ISBN " + isbn);
        this.isbn = isbn;
    }

    public String isbn() {
        return isbn;
    }
}
