package bible.java27.persistence;

import java.io.IOException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookstoreService {

    private final AuthorRepository authors;
    private final BookRepository books;

    public BookstoreService(AuthorRepository authors, BookRepository books) {
        this.authors = authors;
        this.books = books;
    }

    @Transactional
    public Long createAuthorWithBooks(String authorName, List<NewBook> drafts) {
        Author author = new Author(authorName);
        for (NewBook draft : drafts) {
            author.addBook(new Book(draft.title(), draft.isbn(), draft.publishedOn()));
        }
        return authors.save(author).getId();
    }

    @Transactional
    public void renameBook(Long bookId, String title) {
        Book book = books.findById(bookId).orElseThrow();
        book.rename(title);
    }

    @Transactional(readOnly = true)
    public List<BookSummary> summariesForAuthor(Long authorId) {
        return books.findSummariesByAuthorId(authorId);
    }

    @Transactional
    public void createThenFailUnchecked(String authorName) {
        authors.saveAndFlush(new Author(authorName));
        throw new IllegalStateException("unchecked failure rolls back");
    }

    @Transactional
    public void createThenFailChecked(String authorName) throws IOException {
        authors.saveAndFlush(new Author(authorName));
        throw new IOException("checked failure commits by default");
    }

    @Transactional
    public void renameWithPessimisticLock(Long bookId, String title) {
        Book book = books.findByIdForUpdate(bookId).orElseThrow();
        book.rename(title);
    }
}
