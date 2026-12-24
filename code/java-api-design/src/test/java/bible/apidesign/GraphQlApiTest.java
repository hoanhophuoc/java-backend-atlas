package bible.apidesign;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GraphQlApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private BookGraphQlController controller;

    @Test
    void queryReturnsSelectedFieldsAndBatchesAuthorsOnce() {
        int before = controller.authorBatchCalls();
        HttpGraphQlTester tester = tester();
        tester.document("""
                        {
                          books {
                            id
                            title
                            author { name }
                          }
                        }
                        """)
                .execute()
                .path("books[0].title").entity(String.class).isEqualTo("Effective Java")
                .path("books[0].author.name").entity(String.class).isEqualTo("Joshua Bloch")
                .path("books[3].author.name").entity(String.class).isEqualTo("Martin Kleppmann");

        assertThat(controller.authorBatchCalls()).isEqualTo(before + 1);
    }

    @Test
    void queryWithVariableFetchesSingleBook() {
        HttpGraphQlTester tester = tester();
        tester.document("""
                        query Book($id: ID!) {
                          book(id: $id) {
                            title
                            author { name }
                          }
                        }
                        """)
                .variable("id", "book-2")
                .execute()
                .path("book.title").entity(String.class).isEqualTo("Clean Code")
                .path("book.author.name").entity(String.class).isEqualTo("Robert C. Martin");
    }
    private HttpGraphQlTester tester() {
        WebTestClient.Builder clientBuilder = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql");
        return HttpGraphQlTester.builder(clientBuilder)
                .headers(headers -> headers.set("X-API-Version", "1.1"))
                .build();
    }
}
