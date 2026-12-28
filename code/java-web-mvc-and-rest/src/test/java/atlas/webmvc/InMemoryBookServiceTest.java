package atlas.webmvc;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InMemoryBookServiceTest {

    private final InMemoryBookService service = new InMemoryBookService();

    @Test
    void createsFindsFiltersAndDeletesBooks() {
        Book first = service.create(
                new CreateBookRequest(" Effective Java ", "Joshua Bloch", 2018, "9780134685991"));
        Book second = service.create(
                new CreateBookRequest("Clean Code", "Robert C. Martin", 2008, "9780132350884"));

        assertThat(first.id()).isEqualTo("book-1");
        assertThat(first.title()).isEqualTo("Effective Java");
        assertThat(service.findById("book-1")).contains(first);
        assertThat(service.findAll(null)).containsExactly(first, second);
        assertThat(service.findAll("robert c. martin")).containsExactly(second);

        assertThat(service.deleteById("book-1")).isTrue();
        assertThat(service.deleteById("book-1")).isFalse();
        assertThat(service.findById("book-1")).isEmpty();
    }
}
