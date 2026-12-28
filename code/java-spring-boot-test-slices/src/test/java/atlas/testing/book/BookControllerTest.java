package atlas.testing.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookService service;

    @Test
    void getExistingBookReturnsJson() throws Exception {
        given(service.get(42L))
                .willReturn(new BookResponse(42L, "Effective Java", "Joshua Bloch", "9780134685991", 416));

        mvc.perform(get("/api/books/42").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.isbn").value("9780134685991"))
                .andExpect(jsonPath("$.pages").value(416));
    }

    @Test
    void listByAuthorDelegatesToService() throws Exception {
        given(service.findByAuthor("Joshua Bloch"))
                .willReturn(List.of(new BookResponse(42L, "Effective Java", "Joshua Bloch", "9780134685991", 416)));

        mvc.perform(get("/api/books").param("author", "Joshua Bloch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }

    @Test
    void createValidBookReturns201AndLocation() throws Exception {
        given(service.create(any(CreateBookRequest.class)))
                .willReturn(new BookResponse(7L, "Effective Java", "Joshua Bloch", "9780134685991", 416));

        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/books/7")))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        ArgumentCaptor<CreateBookRequest> captor = ArgumentCaptor.forClass(CreateBookRequest.class);
        then(service).should().create(captor.capture());
        assertThat(captor.getValue())
                .isEqualTo(new CreateBookRequest("Effective Java", "Joshua Bloch", "9780134685991", 416));
    }

    @Test
    void createInvalidBookReturns400ProblemDetail() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","author":" ","isbn":"123","pages":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("One or more request fields are invalid"))
                .andExpect(jsonPath("$.errors[*].field",
                        containsInAnyOrder("title", "author", "isbn", "pages")));

        then(service).shouldHaveNoInteractions();
    }

    @Test
    void getMissingBookReturns404ProblemDetail() throws Exception {
        given(service.get(999L)).willThrow(new BookNotFoundException(999L));

        mvc.perform(get("/api/books/999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Book not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Book 999 was not found"))
                .andExpect(jsonPath("$.bookId").value(999));
    }

    @Test
    void createDuplicateIsbnReturns409ProblemDetail() throws Exception {
        given(service.create(any(CreateBookRequest.class)))
                .willThrow(new DuplicateIsbnException("9780134685991"));

        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Duplicate ISBN"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.isbn").value("9780134685991"));
    }

    @Test
    void unsupportedAcceptHeaderReturns406() throws Exception {
        given(service.get(42L))
                .willReturn(new BookResponse(42L, "Effective Java", "Joshua Bloch", "9780134685991", 416));

        mvc.perform(get("/api/books/42").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void unsupportedContentTypeReturns415ProblemDetail() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("title=Effective Java"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415));
    }
}
