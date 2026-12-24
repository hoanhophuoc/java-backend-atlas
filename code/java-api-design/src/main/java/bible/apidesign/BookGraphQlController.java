package bible.apidesign;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class BookGraphQlController {

    private final BookCatalog catalog;
    private final AtomicInteger authorBatchCalls = new AtomicInteger();

    public BookGraphQlController(BookCatalog catalog) {
        this.catalog = catalog;
    }

    @QueryMapping
    BookNode book(@Argument String id) {
        return catalog.findById(id).map(this::toNode).orElse(null);
    }

    @QueryMapping
    List<BookNode> books() {
        return catalog.all().stream().map(this::toNode).toList();
    }

    @BatchMapping(typeName = "Book", field = "author")
    Map<BookNode, Author> author(List<BookNode> books) {
        authorBatchCalls.incrementAndGet();
        return books.stream().collect(Collectors.toMap(Function.identity(),
                node -> catalog.findAuthor(node.authorId())
                        .orElseThrow(() -> new IllegalStateException("Unknown author " + node.authorId()))));
    }

    public int authorBatchCalls() {
        return authorBatchCalls.get();
    }

    private BookNode toNode(Book book) {
        return new BookNode(book.id(), book.title(), catalog.authorIdFor(book.author()));
    }

    public record BookNode(String id, String title, String authorId) {
    }
}
