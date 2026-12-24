package bible.apidesign;

public record Book(
        String id,
        String title,
        String author,
        int year,
        String isbn,
        String genre,
        String publisher,
        long version) {

    public Book withVersion(long nextVersion) {
        return new Book(id, title, author, year, isbn, genre, publisher, nextVersion);
    }
}
