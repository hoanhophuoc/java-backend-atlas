package bible.architecture.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest
class CatalogModuleIntegrationTest {

    @Autowired
    private CatalogService catalog;

    @Test
    void registersAndFindsBookThroughPublicApi() {
        CatalogBook saved = catalog.register(new CatalogBook("9780000000401", " Domain-Driven Design ", 560));

        assertThat(saved.title()).isEqualTo("Domain-Driven Design");
        assertThat(catalog.findByIsbn("9780000000401")).contains(saved);
    }

    @Test
    void rejectsInvalidCatalogInput() {
        assertThatThrownBy(() -> catalog.register(new CatalogBook("123", "Title", 100)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("13 digits");
        assertThatThrownBy(() -> catalog.register(new CatalogBook("9780000000402", " ", 100)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title");
    }
}
