package atlas.testing.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import atlas.testing.PostgresTestConfig;
import atlas.testing.book.BookRepository;
import atlas.testing.book.BookResponse;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresTestConfig.class)
class E2eSmokeTest {

    @Autowired
    private RestTestClient client;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void criticalJourneyCreatesReadsListsAndRejectsDuplicateAndMissing() {
        RestTestClient.ResponseSpec create = client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists(HttpHeaders.LOCATION);
        URI location = create.returnResult().getResponseHeaders().getLocation();
        assertThat(location).isNotNull();
        create.expectBody(BookResponse.class).value(body -> {
            assertThat(body.id()).isNotNull();
            assertThat(body.title()).isEqualTo("Effective Java");
            assertThat(body.createdAt()).isNotNull();
        });

        client.get().uri(location)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BookResponse.class)
                .value(body -> assertThat(body.isbn()).isEqualTo("9780134685991"));

        client.get().uri("/api/books?author={author}", "Joshua Bloch")
                .exchange()
                .expectStatus().isOk()
                .expectBody(BookResponse[].class)
                .value(books -> assertThat(books).extracting(BookResponse::title)
                        .containsExactly("Effective Java"));

        client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title":"Duplicate","author":"Someone","isbn":"9780134685991","pages":100}
                        """)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT);

        client.get().uri("/api/books/999999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void validationFailureReturnsSafeProblemDetail() {
        client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title":"","author":" ","isbn":"123","pages":0}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains("\"title\":\"Validation failed\"")
                        .contains("\"status\":400")
                        .doesNotContain("Exception"));
        assertThat(repository.count()).isZero();
    }

    @Test
    void catalogProviderEndpointMatchesContractShape() {
        client.get().uri("/internal/catalog/9780134685991")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains("\"isbn\":\"9780134685991\"")
                        .contains("\"title\":\"Effective Java\"")
                        .contains("\"pages\":416"));

        client.get().uri("/internal/catalog/0000000000000")
                .exchange()
                .expectStatus().isNotFound();
    }
}
