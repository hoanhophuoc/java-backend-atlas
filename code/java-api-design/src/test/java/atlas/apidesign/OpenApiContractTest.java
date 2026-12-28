package atlas.apidesign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private MockMvc mockMvc;

    @Test
    void checkedInContractIsOpenApi321AndHasCorePaths() throws Exception {
        JsonNode contract = load("/openapi/book-api.yaml");
        assertThat(contract.path("openapi").asString()).isEqualTo("3.2.1");
        assertThat(contract.path("paths").has("/api/books")).isTrue();
        assertThat(contract.path("paths").path("/api/books/{id}").has("get")).isTrue();
        assertThat(contract.at("/components/securitySchemes/bearerAuth").path("scheme").asString())
                .isEqualTo("bearer");
    }

    @Test
    void liveBookResponseValidatesAgainstContractSchema() throws Exception {
        JsonNode contract = load("/openapi/book-api.yaml");
        JsonNode bookSchema = contract.at("/components/schemas/Book");

        MvcResult result = mockMvc.perform(get("/api/books/book-1").header("X-API-Version", "1.1"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode response = JSON.readTree(result.getResponse().getContentAsString());

        assertThat(validationMessages(bookSchema, response)).isEmpty();
    }

    @Test
    void liveValidationProblemValidatesAgainstProblemSchema() throws Exception {
        JsonNode contract = load("/openapi/book-api.yaml");
        JsonNode problemSchema = contract.at("/components/schemas/Problem");

        MvcResult result = mockMvc.perform(post("/api/books")
                        .header("X-API-Version", "1.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "author": "Someone",
                                  "year": 2020,
                                  "isbn": "9780134494166",
                                  "genre": "testing",
                                  "publisher": {"name": "Press", "country": "US"}
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andReturn();
        JsonNode response = JSON.readTree(result.getResponse().getContentAsString());

        assertThat(response.path("status").asInt()).isEqualTo(400);
        assertThat(validationMessages(problemSchema, response)).isEmpty();
    }

    @Test
    void springdocExposesGeneratedApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.paths['/api/books'].get").exists())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.openapi").exists());
    }

    @Test
    void contractGuardAcceptsAdditiveSpecAndRejectsRemovedField() throws Exception {
        JsonNode baseline = load("/openapi/book-api-baseline.yaml");
        JsonNode current = load("/openapi/book-api.yaml");
        JsonNode breaking = load("/openapi/book-api-breaking.yaml");

        assertThat(OpenApiContractGuard.breakingChanges(baseline, current)).isEmpty();
        List<String> changes = OpenApiContractGuard.breakingChanges(baseline, breaking);
        assertThat(changes).contains("Removed property Book.title", "Removed required field Book.title");
    }

    private static List<Error> validationMessages(JsonNode schemaNode, JsonNode instance) {
        SchemaRegistry registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        Schema schema = registry.getSchema(OpenApiContractGuard.toJson(schemaNode));
        return schema.validate(instance);
    }

    private static JsonNode load(String resource) throws Exception {
        try (InputStream input = OpenApiContractTest.class.getResourceAsStream(resource)) {
            return OpenApiContractGuard.load(input);
        }
    }
}
