package atlas.apidesign;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class OpenApiContractGuard {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final YAMLMapper YAML = YAMLMapper.builder().build();
    private static final List<String> PATHS = List.of("/api/books", "/api/books/{id}");
    private static final List<String> METHODS = List.of("get", "post", "put", "delete");
    private static final List<String> STATUS_CODES = List.of("200", "201", "204", "304", "400", "404", "409", "412");
    private static final List<String> BOOK_FIELDS =
            List.of("id", "title", "author", "year", "isbn", "genre", "publisher");

    private OpenApiContractGuard() {
    }

    public static JsonNode load(InputStream input) {
        return YAML.readTree(input);
    }

    public static List<String> breakingChanges(JsonNode baseline, JsonNode candidate) {
        List<String> changes = new ArrayList<>();
        for (String path : PATHS) {
            JsonNode basePath = baseline.at(pointer(path));
            JsonNode candidatePath = candidate.at(pointer(path));
            for (String method : METHODS) {
                JsonNode baseOperation = basePath.get(method);
                if (baseOperation == null) {
                    continue;
                }
                JsonNode candidateOperation = candidatePath.get(method);
                if (candidateOperation == null) {
                    changes.add("Removed operation " + method.toUpperCase() + " " + path);
                    continue;
                }
                for (String code : STATUS_CODES) {
                    if (baseOperation.path("responses").has(code)
                            && !candidateOperation.path("responses").has(code)) {
                        changes.add("Removed response " + code + " for " + method.toUpperCase() + " " + path);
                    }
                }
            }
        }
        JsonNode baseBook = baseline.at("/components/schemas/Book");
        JsonNode candidateBook = candidate.at("/components/schemas/Book");
        for (String field : BOOK_FIELDS) {
            JsonNode baseProperty = baseBook.path("properties").get(field);
            JsonNode candidateProperty = candidateBook.path("properties").get(field);
            if (baseProperty != null && candidateProperty == null) {
                changes.add("Removed property Book." + field);
            } else if (baseProperty != null && !baseProperty.path("type").equals(candidateProperty.path("type"))) {
                changes.add("Changed type of Book." + field);
            }
        }
        for (JsonNode required : baseBook.path("required")) {
            boolean present = false;
            for (JsonNode candidateRequired : candidateBook.path("required")) {
                if (candidateRequired.equals(required)) {
                    present = true;
                }
            }
            if (!present) {
                changes.add("Removed required field Book." + required.asString());
            }
        }
        return changes;
    }

    public static String toJson(JsonNode node) {
        return JSON.writeValueAsString(node);
    }

    private static String pointer(String path) {
        return "/paths/" + path.replace("~", "~0").replace("/", "~1");
    }
}
