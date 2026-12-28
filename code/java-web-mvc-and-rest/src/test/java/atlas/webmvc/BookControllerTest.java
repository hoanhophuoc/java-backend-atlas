package atlas.webmvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    private static final Book EFFECTIVE_JAVA =
            new Book("book-1", "Effective Java", "Joshua Bloch", 2018, "9780134685991");

    @Test
    void listReturnsJsonArray() throws Exception {
        when(bookService.findAll(null)).thenReturn(List.of(
                EFFECTIVE_JAVA,
                new Book("book-2", "Clean Code", "Robert C. Martin", 2008, "9780132350884")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("book-1"))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }

    @Test
    void listBindsOptionalAuthorRequestParam() throws Exception {
        when(bookService.findAll("Martin")).thenReturn(List.of(
                new Book("book-2", "Clean Code", "Robert C. Martin", 2008, "9780132350884")));

        mockMvc.perform(get("/api/books").param("author", "Martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Robert C. Martin"));

        verify(bookService).findAll("Martin");
    }

    @Test
    void getReturnsBookJson() throws Exception {
        when(bookService.findById("book-1")).thenReturn(Optional.of(EFFECTIVE_JAVA));

        mockMvc.perform(get("/api/books/book-1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("book-1"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.year").value(2018));
    }

    @Test
    void citationProducesPlainText() throws Exception {
        when(bookService.findById("book-1")).thenReturn(Optional.of(EFFECTIVE_JAVA));

        mockMvc.perform(get("/api/books/book-1/citation")
                        .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Joshua Bloch. Effective Java (2018)."));
    }

    @Test
    void citationRejectsJsonOnlyAcceptHeaderWith406() throws Exception {
        mockMvc.perform(get("/api/books/book-1/citation")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void getUnknownBookReturns404ProblemDetail() throws Exception {
        when(bookService.findById("book-404")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/book-404"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/book-not-found"))
                .andExpect(jsonPath("$.title").value("Book not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Book book-404 was not found"))
                .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    void createReturns201WithLocationAndBody() throws Exception {
        when(bookService.create(any(CreateBookRequest.class))).thenReturn(EFFECTIVE_JAVA);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Effective Java",
                                  "author": "Joshua Bloch",
                                  "year": 2018,
                                  "isbn": "9780134685991"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION,
                        "http://localhost/api/books/book-1"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("book-1"))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        ArgumentCaptor<CreateBookRequest> captor = ArgumentCaptor.forClass(CreateBookRequest.class);
        verify(bookService).create(captor.capture());
        assertThat(captor.getValue()).isEqualTo(
                new CreateBookRequest("Effective Java", "Joshua Bloch", 2018, "9780134685991"));
    }

    @Test
    void createWithInvalidBodyReturns400ValidationProblemDetail() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "author": "Joshua Bloch",
                                  "year": 2018,
                                  "isbn": "9780134685991"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("title must not be blank"));

        verifyNoInteractions(bookService);
    }

    @Test
    void createWithMalformedJsonReturns400ProblemDetailFromBoot() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"title\": "))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"));

        verifyNoInteractions(bookService);
    }

    @Test
    void createWithUnsupportedMediaTypeReturns415() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("title=Effective+Java"))
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(bookService);
    }

    @Test
    void deleteReturns204NoContent() throws Exception {
        when(bookService.deleteById("book-1")).thenReturn(true);

        mockMvc.perform(delete("/api/books/book-1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).deleteById("book-1");
    }

    @Test
    void deleteUnknownBookReturns404ProblemDetail() throws Exception {
        when(bookService.deleteById("book-404")).thenReturn(false);

        mockMvc.perform(delete("/api/books/book-404"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Book book-404 was not found"));
    }
}
