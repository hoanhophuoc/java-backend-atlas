package bible.java27.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:schema-validation.sql"
})
class SchemaValidationTest {

    @Autowired
    private BookRepository books;

    @Test
    void startsWhenSchemaMatchesEntityMapping() {
        assertThat(books.count()).isZero();
    }
}
