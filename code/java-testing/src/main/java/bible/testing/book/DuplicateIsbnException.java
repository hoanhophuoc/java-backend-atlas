package bible.testing.book;

public class DuplicateIsbnException extends RuntimeException {

    private final String isbn;

    public DuplicateIsbnException(String isbn) {
        super("A book with ISBN " + isbn + " already exists");
        this.isbn = isbn;
    }

    public String isbn() {
        return isbn;
    }
}
