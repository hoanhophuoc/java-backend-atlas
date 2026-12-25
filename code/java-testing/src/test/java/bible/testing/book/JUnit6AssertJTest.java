package bible.testing.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

class JUnit6AssertJTest {

    @ParameterizedTest(name = "{index}: {0} is valid={1}")
    @CsvSource({
            "9780134685991, true",
            "9780132350884, true",
            "9780134685990, false",
            "1234567890123, false"
    })
    void parameterizedCsvSourceChecksIsbnValidity(String isbn, boolean expected) {
        assertThat(IsbnValidator.isValid(isbn)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "978013468599X", "978-0134685991"})
    void valueSourceRejectsMalformedIsbn(String isbn) {
        assertThat(IsbnValidator.isValid(isbn)).isFalse();
    }

    @ParameterizedTest(name = "{index}: pages={0} valid={1}")
    @MethodSource("pageBoundaries")
    void methodSourceChecksPageBoundaries(int pages, boolean expected) {
        assertThat(BookInputRules.isValidPages(pages)).isEqualTo(expected);
    }

    static Stream<Arguments> pageBoundaries() {
        return Stream.of(
                Arguments.of(-1, false),
                Arguments.of(0, false),
                Arguments.of(1, true),
                Arguments.of(5000, true),
                Arguments.of(5001, false));
    }

    @TestFactory
    Stream<org.junit.jupiter.api.DynamicTest> dynamicTestsForNormalization() {
        return Stream.of("  Effective Java  ", "Clean Code", "  ")
                .map(raw -> org.junit.jupiter.api.DynamicTest.dynamicTest(
                        "normalize [" + raw + "]",
                        () -> assertThat(BookInputRules.normalizeTitle(raw)).doesNotStartWith(" ")
                                .doesNotEndWith(" ")));
    }

    @Nested
    @DisplayName("AssertJ soft assertions")
    class SoftAssertions {

        @Test
        void reportsAllMismatchedFieldsTogether() {
            BookResponse response = new BookResponse(
                    7L, "Effective Java", "Joshua Bloch", "9780134685991", 416,
                    Instant.parse("2026-12-23T10:15:30Z"));

            assertSoftly(softly -> {
                softly.assertThat(response.title()).isEqualTo("Effective Java");
                softly.assertThat(response.pages()).isGreaterThan(400);
                softly.assertThat(response.isbn()).hasSize(13);
                softly.assertThat(response.author()).contains("Bloch");
            });
        }
    }

    @Test
    void extractingAndTupleReadableCollections() {
        List<BookResponse> books = List.of(
                response(1L, "Clean Code", "Robert C. Martin", "9780132350884", 464),
                response(2L, "Effective Java", "Joshua Bloch", "9780134685991", 416));

        assertThat(books)
                .extracting(BookResponse::title)
                .containsExactly("Clean Code", "Effective Java");
        assertThat(books)
                .extracting(BookResponse::title, BookResponse::author)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Clean Code", "Robert C. Martin"),
                        org.assertj.core.groups.Tuple.tuple("Effective Java", "Joshua Bloch"));
    }

    @Test
    void exceptionAssertionChecksTypeAndMessage() {
        BookNotFoundException error = new BookNotFoundException(99L);

        assertThatThrownBy(() -> {
            throw error;
        })
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book 99 was not found");
        assertAll("message parts",
                () -> assertTrue(error.getMessage().contains("99")),
                () -> assertEquals(99L, error.bookId()));
    }

    @Test
    void tempDirIsIsolatedPerTest(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("report.txt");
        Files.writeString(file, "passing");

        assertThat(file).exists().hasContent("passing");
        assertThat(tempDir.getFileName().toString()).startsWith("junit-");
    }

    @Test
    @ExtendWith(IsbnFixtureResolver.class)
    void customExtensionResolvesIsbnFixture(IsbnFixture fixture) {
        assertThat(IsbnValidator.isValid(fixture.value())).isTrue();
        assertThat(IsbnValidator.isValid(fixture.checksumDigit())).isTrue();
    }

    @Test
    void mockitoVerifiesBoundaryInteractionAndCapturesArguments() {
        BookRepository repository = mock(BookRepository.class);
        Clock fixed = Clock.fixed(Instant.parse("2026-12-23T10:15:30Z"), ZoneOffset.UTC);
        Book saved = new Book("Effective Java", "Joshua Bloch", "9780134685991", 416, fixed.instant());
        ReflectionTestUtils.setField(saved, "id", 7L);
        given(repository.existsByIsbn("9780134685991")).willReturn(false);
        given(repository.save(any(Book.class))).willReturn(saved);
        BookService service = new BookService(repository, fixed);

        BookResponse created = service.create(
                new CreateBookRequest("  Effective Java ", " Joshua Bloch ", "9780134685991", 416));

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(captor.capture());
        assertThat(created.id()).isEqualTo(7L);
        assertThat(created.createdAt()).isEqualTo(fixed.instant());
        assertThat(captor.getValue().getTitle()).isEqualTo("Effective Java");
        assertThat(captor.getValue().getAuthor()).isEqualTo("Joshua Bloch");
    }

    @Test
    void mockitoStubbingDuplicateIsbnSkipsSave() {
        BookRepository repository = mock(BookRepository.class);
        given(repository.existsByIsbn("9780134685991")).willReturn(true);
        BookService service = new BookService(repository, Clock.systemUTC());

        assertThatThrownBy(() -> service.create(
                new CreateBookRequest("Effective Java", "Joshua Bloch", "9780134685991", 416)))
                .isInstanceOf(DuplicateIsbnException.class)
                .hasMessageContaining("9780134685991");
    }

    record IsbnFixture(String value) {
        String checksumDigit() {
            return value;
        }
    }

    static class IsbnFixtureResolver implements ParameterResolver {
        @Override
        public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
            return parameterContext.getParameter().getType() == IsbnFixture.class;
        }

        @Override
        public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
            return new IsbnFixture("9780134685991");
        }
    }

    private static BookResponse response(long id, String title, String author, String isbn, int pages) {
        return new BookResponse(id, title, author, isbn, pages, Instant.parse("2026-12-23T10:15:30Z"));
    }
}
