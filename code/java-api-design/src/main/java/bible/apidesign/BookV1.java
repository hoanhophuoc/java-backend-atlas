package bible.apidesign;

public record BookV1(String id, String title, String author, int year) {

    public static BookV1 from(Book book) {
        return new BookV1(book.id(), book.title(), book.author(), book.year());
    }
}
