package bible.testing.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClientResponseException;

@RestClientTest(CatalogClient.class)
class CatalogClientSliceTest {

    @Autowired
    private CatalogClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void fetchesCatalogBook() {
        server.expect(requestTo("http://localhost:8081/internal/catalog/9780134685991"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
                .andRespond(withSuccess("""
                        {"isbn":"9780134685991","title":"Effective Java","pages":416}
                        """, MediaType.APPLICATION_JSON));

        CatalogBook book = client.fetch("9780134685991");

        assertThat(book).isEqualTo(new CatalogBook("9780134685991", "Effective Java", 416));
        server.verify();
    }

    @Test
    void propagatesNotFoundFromRemoteCatalog() {
        server.expect(requestTo("http://localhost:8081/internal/catalog/0000000000000"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.fetch("0000000000000"))
                .isInstanceOf(RestClientResponseException.class)
                .satisfies(error -> assertThat(((RestClientResponseException) error).getStatusCode().value())
                        .isEqualTo(404));
        server.verify();
    }
}
