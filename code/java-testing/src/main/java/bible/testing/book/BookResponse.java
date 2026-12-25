package bible.testing.book;

import java.time.Instant;

public record BookResponse(Long id, String title, String author, String isbn, int pages, Instant createdAt) {

    static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPages(),
                book.getCreatedAt());
    }
}
