package bible.webmvc;

import java.util.List;
import java.util.Optional;

public interface BookService {

    List<Book> findAll(String author);

    Optional<Book> findById(String id);

    Book create(CreateBookRequest request);

    boolean deleteById(String id);
}
