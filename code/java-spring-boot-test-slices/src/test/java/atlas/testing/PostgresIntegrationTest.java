package atlas.testing;

import static org.assertj.core.api.Assertions.assertThat;

import atlas.testing.book.Book;
import atlas.testing.book.BookRepository;
import atlas.testing.book.BookResponse;
import atlas.testing.book.CreateBookRequest;
import java.sql.Connection;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(PostgresIntegrationTest.PostgresTestConfiguration.class)
class PostgresIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class PostgresTestConfiguration {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:19-alpine");
        }
    }

    @Autowired
    private RestTestClient client;

    @Autowired
    private BookRepository repository;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void serviceConnectionPointsApplicationAtPostgresContainer() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:postgresql://");
        }
    }

    @Test
    void createsAndReadsBookOverRealServerAndPostgres() {
        client.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateBookRequest("Effective Java", "Joshua Bloch", "9780134685991", 416))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists(HttpHeaders.LOCATION);

        Book saved = repository.findByIsbn("9780134685991").orElseThrow();
        assertThat(saved.getId()).isNotNull();

        client.get().uri("/api/books/{id}", saved.getId())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody(BookResponse.class)
                .isEqualTo(new BookResponse(
                        saved.getId(), "Effective Java", "Joshua Bloch", "9780134685991", 416));
    }
}
