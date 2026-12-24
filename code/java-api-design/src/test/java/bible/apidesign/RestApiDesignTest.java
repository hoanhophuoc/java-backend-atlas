package bible.apidesign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class RestApiDesignTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createReturns201WithLocationAndBody() throws Exception {
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(validCreateBody("Rest Design Book", "978013449416")))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, org.hamcrest.Matchers.containsString("/api/books/book-")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Rest Design Book"))
                .andExpect(jsonPath("$.publisher").value("Addison-Wesley"));
    }

    @Test
    void idempotencyKeyReturnsTheSameCreatedBook() throws Exception {
        String body = validCreateBody("Idempotent Book", "978013449417");
        MvcResult first = mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .header("Idempotency-Key", "create-idem-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String firstBody = first.getResponse().getContentAsString();
        String location = first.getResponse().getHeader(HttpHeaders.LOCATION);

        MvcResult second = mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .header("Idempotency-Key", "create-idem-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        assertThat(second.getResponse().getContentAsString()).isEqualTo(firstBody);
        assertThat(second.getResponse().getHeader(HttpHeaders.LOCATION)).isEqualTo(location);
    }

    @Test
    void etagAndIfMatchProtectUpdates() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateBody("Versioned Book", "978013449418")))
                .andExpect(status().isCreated())
                .andReturn();
        String location = created.getResponse().getHeader(HttpHeaders.LOCATION);
        String id = location.substring(location.lastIndexOf('/') + 1);

        MvcResult fetched = mockMvc.perform(get("/api/books/{id}", id)
                        .header("X-API-Version", "1.1"))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andReturn();
        String etag = fetched.getResponse().getHeader(HttpHeaders.ETAG);

        mockMvc.perform(get("/api/books/{id}", id)
                        .header("X-API-Version", "1.1")
                        .header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified());

        mockMvc.perform(put("/api/books/{id}", id)
                        .header("X-API-Version", "1.1")
                        .header(HttpHeaders.IF_MATCH, "\"wrong\"")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Changed","year":2021,"genre":"testing"}
                                """))
                .andExpect(status().isPreconditionFailed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/precondition-failed"));

        mockMvc.perform(put("/api/books/{id}", id)
                        .header("X-API-Version", "1.1")
                        .header(HttpHeaders.IF_MATCH, etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Changed","year":2021,"genre":"testing"}
                                """))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.ETAG, org.hamcrest.Matchers.not(etag)));

        mockMvc.perform(get("/api/books/{id}", id)
                        .header("X-API-Version", "1.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Changed"))
                .andExpect(jsonPath("$.year").value(2021));
    }

    @Test
    void deleteReturns204AndSecondDeleteReturns404() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateBody("Temporary Book", "978013449419")))
                .andExpect(status().isCreated())
                .andReturn();
        String id = created.getResponse().getHeader(HttpHeaders.LOCATION);
        id = id.substring(id.lastIndexOf('/') + 1);

        mockMvc.perform(delete("/api/books/{id}", id).header("X-API-Version", "1.1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(delete("/api/books/{id}", id).header("X-API-Version", "1.1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/book-not-found"));
    }

    private static String validCreateBody(String title, String base12) {
        return """
                {
                  "title": "%s",
                  "author": "Joshua Bloch",
                  "year": 2026,
                  "isbn": "%s",
                  "genre": "testing",
                  "publisher": {"name": "Addison-Wesley", "country": "US"}
                }
                """.formatted(title, isbn13(base12));
    }
    private static String isbn13(String base12) {
        int total = 0;
        for (int i = 0; i < 12; i++) {
            int digit = base12.charAt(i) - '0';
            total += (i % 2 == 0) ? digit : digit * 3;
        }
        return base12 + ((10 - (total % 10)) % 10);
    }
}
