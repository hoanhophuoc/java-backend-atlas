package atlas.testing.contract;

import static org.assertj.core.api.Assertions.assertThat;

import atlas.testing.catalog.CatalogBook;
import atlas.testing.catalog.CatalogController;
import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class ContractTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final SchemaRegistry REGISTRY =
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);

    @Test
    void checkedInConsumerContractNamesConsumerProviderAndInteraction() throws Exception {
        JsonNode contract = load("/contracts/catalog-book-interaction.json");

        assertThat(contract.path("consumer").asString()).isEqualTo("book-api");
        assertThat(contract.path("provider").asString()).isEqualTo("catalog-service");
        assertThat(contract.at("/request/method").asString()).isEqualTo("GET");
        assertThat(contract.at("/request/path").asString())
                .isEqualTo("/internal/catalog/9780134685991");
        assertThat(contract.at("/response/status").asInt()).isEqualTo(200);
    }

    @Test
    void consumerExpectationMatchesResponseSchema() throws Exception {
        JsonNode contract = load("/contracts/catalog-book-interaction.json");
        JsonNode body = contract.at("/response/body");

        assertThat(validationMessages(schema(), body)).isEmpty();
    }

    @Test
    void providerResponseSatisfiesConsumerContractAndSchema() throws Exception {
        JsonNode contract = load("/contracts/catalog-book-interaction.json");
        String isbn = contract.at("/response/body/isbn").asString();
        CatalogBook response = new CatalogController().get(isbn);
        JsonNode responseJson = JSON.readTree(JSON.writeValueAsString(response));

        assertThat(validationMessages(schema(), responseJson)).isEmpty();
        assertThat(responseJson).isEqualTo(contract.at("/response/body"));
    }

    @Test
    void schemaRejectsDriftInRequiredFieldsTypesAndUnknownFields() throws Exception {
        JsonNode missingTitle = JSON.readTree("""
                {"isbn":"9780134685991","pages":416}
                """);
        JsonNode invalidIsbnAndPages = JSON.readTree("""
                {"isbn":"123","title":"Effective Java","pages":0}
                """);
        JsonNode extraField = JSON.readTree("""
                {"isbn":"9780134685991","title":"Effective Java","pages":416,"internalCost":10}
                """);

        assertThat(validationMessages(schema(), missingTitle)).isNotEmpty();
        assertThat(validationMessages(schema(), invalidIsbnAndPages)).isNotEmpty();
        assertThat(validationMessages(schema(), extraField)).isNotEmpty();
    }

    @Test
    void additiveProviderFieldIsRejectedUntilContractChanges() throws Exception {
        JsonNode extended = JSON.readTree("""
                {"isbn":"9780134685991","title":"Effective Java","pages":416,"edition":"4e"}
                """);

        List<Error> errors = validationMessages(schema(), extended);

        assertThat(errors).isNotEmpty();
        assertThat(errors).anyMatch(error -> error.getMessage().contains("additional properties")
                || error.getMessage().contains("edition"));
    }

    private static Schema schema() throws Exception {
        return REGISTRY.getSchema(JSON.writeValueAsString(load("/contracts/catalog-book-response.schema.json")));
    }

    private static List<Error> validationMessages(Schema schema, JsonNode instance) {
        return schema.validate(instance);
    }

    private static JsonNode load(String resource) throws Exception {
        try (InputStream input = ContractTest.class.getResourceAsStream(resource)) {
            return JSON.readTree(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }
}
