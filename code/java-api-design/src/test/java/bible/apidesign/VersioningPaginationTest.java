package bible.apidesign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class VersioningPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void version10RetainsOldShapeAndSendsDeprecationHeaders() throws Exception {
        mockMvc.perform(get("/api/books/book-1").header("X-API-Version", "1.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("book-1"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.isbn").doesNotExist())
                .andExpect(header().exists("Deprecation"))
                .andExpect(header().exists("Sunset"))
                .andExpect(header().string("Link", org.hamcrest.Matchers.containsString("deprecation")));

        mockMvc.perform(get("/api/books").header("X-API-Version", "1.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("book-1"))
                .andExpect(jsonPath("$[0].isbn").doesNotExist());
    }

    @Test
    void version11ReturnsFullRepresentationAndEtag() throws Exception {
        mockMvc.perform(get("/api/books/book-1").header("X-API-Version", "1.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("book-1"))
                .andExpect(jsonPath("$.isbn").value("9780134685991"))
                .andExpect(jsonPath("$.genre").value("java"))
                .andExpect(jsonPath("$.publisher").value("Addison-Wesley"))
                .andExpect(header().string(HttpHeaders.ETAG, "\"book-1-v1\""));
    }

    @Test
    void missingAndUnsupportedVersionsReturn400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/books/book-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        mockMvc.perform(get("/api/books/book-1").header("X-API-Version", "9.9"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void cursorPaginationWalksStableOrdering() throws Exception {
        MvcResult first = mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("genre", "craft")
                        .param("sort", "title")
                        .param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.nextCursor").isString())
                .andReturn();
        String cursor = JsonPath.read(first.getResponse().getContentAsString(), "$.nextCursor");

        mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("genre", "craft")
                        .param("sort", "title")
                        .param("limit", "1")
                        .param("cursor", cursor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Software Engineering at Google"))
                .andExpect(jsonPath("$.nextCursor").doesNotExist());
    }

    @Test
    void sortAndGenreFiltersAreAllowlisted() throws Exception {
        mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("genre", "architecture")
                        .param("sort", "year")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("book-4"))
                .andExpect(jsonPath("$.items[0].year").value(2017));

        MvcResult badSort = mockMvc.perform(get("/api/books")
                        .header("X-API-Version", "1.1")
                        .param("sort", "isbn"))
                .andExpect(status().isBadRequest())
                .andReturn();
        assertThat(badSort.getResponse().getContentAsString()).contains("invalid-query");
    }
}
