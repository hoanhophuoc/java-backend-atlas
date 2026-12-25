package bible.testing.book;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

@JsonTest
class BookJsonSliceTest {

    @Autowired
    private JacksonTester<BookResponse> bookJson;

    @Autowired
    private JacksonTester<CreateBookRequest> requestJson;

    @Test
    void serializesBookResponseWithExpectedFields() throws Exception {
        BookResponse book = new BookResponse(
                42L, "Effective Java", "Joshua Bloch", "9780134685991", 416,
                Instant.parse("2026-12-23T10:15:30Z"));

        assertThat(bookJson.write(book))
                .hasJsonPathNumberValue("@.id", 42)
                .hasJsonPathStringValue("@.title", "Effective Java")
                .hasJsonPathStringValue("@.author", "Joshua Bloch")
                .hasJsonPathStringValue("@.isbn", "9780134685991")
                .hasJsonPathNumberValue("@.pages", 416)
                .hasJsonPathStringValue("@.createdAt");
    }

    @Test
    void deserializesCreateBookRequest() throws Exception {
        String content = """
                {"title":"Effective Java","author":"Joshua Bloch","isbn":"9780134685991","pages":416}
                """;

        assertThat(requestJson.parse(content))
                .isEqualTo(new CreateBookRequest("Effective Java", "Joshua Bloch", "9780134685991", 416));
        assertThat(requestJson.parseObject(content).title()).isEqualTo("Effective Java");
    }

    @Test
    void roundTripsBookResponse() throws Exception {
        BookResponse book = new BookResponse(
                7L, "Clean Code", "Robert C. Martin", "9780132350884", 464,
                Instant.parse("2026-12-23T10:15:30Z"));

        String serialized = bookJson.write(book).getJson();

        assertThat(bookJson.parse(serialized)).isEqualTo(book);
    }
}
