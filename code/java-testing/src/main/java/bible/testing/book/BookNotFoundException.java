package bible.testing.book;

public class BookNotFoundException extends RuntimeException {

    private final long bookId;

    public BookNotFoundException(long bookId) {
        super("Book " + bookId + " was not found");
        this.bookId = bookId;
    }

    public long bookId() {
        return bookId;
    }
}
