package bible.testing.catalog;

import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(
            RestClient.Builder builder,
            @Value("${app.catalog.base-url:http://localhost:8081}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public CatalogBook fetch(String isbn) {
        CatalogBook book = restClient.get()
                .uri("/catalog/{isbn}", isbn)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(CatalogBook.class);
        return Objects.requireNonNull(book, "catalog returned an empty body");
    }

    public record CatalogBook(String isbn, String title) {
    }
}
