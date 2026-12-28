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
class ProblemDetailTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void customNotFoundUsesProblemDetailWithoutInstance() throws Exception {
        mockMvc.perform(get("/api/books/missing").header("X-API-Version", "1.1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/book-not-found"))
                .andExpect(jsonPath("$.title").value("Book not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Book missing was not found"))
                .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    void duplicateIsbnMapsToConflictProblemDetail() throws Exception {
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Duplicate",
                                  "author": "Someone",
                                  "year": 2020,
                                  "isbn": "9780134685991",
                                  "genre": "testing",
                                  "publisher": {"name": "Press", "country": "US"}
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/book-conflict"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void malformedJsonUsesBootProblemDetailsHandler() throws Exception {
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": "))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    void unsupportedMediaTypeAndNotAcceptableReturnStandardStatuses() throws Exception {
        mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("title=Effective+Java"))
                .andExpect(status().isUnsupportedMediaType());

        mockMvc.perform(get("/api/books/book-1/citation")
                        .header("X-API-Version", "1.1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void unhandledExceptionRendersGeneric500WithoutInternalMessage() throws Exception {
        mockMvc.perform(get("/api/system/boom").header("X-API-Version", "1.1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(content().string(not(containsString("secret internal detail"))));
    }
}
