package atlas.apidesign;

public record BookResponse(
        String id,
        String title,
        String author,
        int year,
        String isbn,
        String genre,
        String publisher) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.id(), book.title(), book.author(), book.year(),
                book.isbn(), book.genre(), book.publisher());
    }
}
