package atlas.apidesign;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationBoundaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void blankAndOversizedFieldsProduceValidationProblemDetail() throws Exception {
        String longTitle = "x".repeat(121);
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "author": " ",
                                  "year": 2020,
                                  "isbn": "123",
                                  "genre": "testing",
                                  "publisher": {"name": "", "country": "US"}
                                }
                                """.formatted(longTitle)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/validation-failed"))
                .andExpect(jsonPath("$.errors[*].field", org.hamcrest.Matchers.hasItems(
                        "title", "author", "isbn", "publisher.name")))
                .andExpect(content().string(not(containsString("123"))));
    }

    @Test
    void classLevelIsbnChecksumValidatorReportsFieldError() throws Exception {
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Checksum Book",
                                  "author": "Joshua Bloch",
                                  "year": 2020,
                                  "isbn": "9780134494160",
                                  "genre": "testing",
                                  "publisher": {"name": "Addison-Wesley", "country": "US"}
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("isbn"))
                .andExpect(jsonPath("$.errors[0].message").value("isbn must have a valid ISBN-13 checksum"));
    }

    @Test
    void methodParameterValidationUsesHandlerMethodValidationExceptionMapping() throws Exception {
        mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("limit", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
    }

    @Test
    void invalidSortAndCursorAreRejectedByServiceValidation() throws Exception {
        mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("sort", "isbn;drop"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://example.com/problems/invalid-query"));

        mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("cursor", "not-a-cursor"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://example.com/problems/invalid-query"));
    }
}
