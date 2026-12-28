package atlas.springai;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class AiArtifactsTest {

    private final Path aiDir = Path.of("ai");

    @Test
    void requiredPolicyArtifactsExistAndCoverLatestPractices() throws Exception {
        List<String> files = List.of(
                "prompt-catalog.md",
                "model-routing-policy.md",
                "rag-policy.md",
                "tool-security-policy.md",
                "evaluation-policy.md",
                "observability-policy.md",
                "mcp-server-policy.md");
        for (String file : files) {
            assertThat(aiDir.resolve(file)).exists().isNotEmptyFile();
            String content = Files.readString(aiDir.resolve(file));
            assertThat(content).contains("Spring AI 2.1").contains("tenant");
        }

        assertThat(Files.readString(aiDir.resolve("prompt-catalog.md")))
                .contains("validateSchema").contains("Untrusted");
        assertThat(Files.readString(aiDir.resolve("rag-policy.md")))
                .contains("allowEmptyContext").contains("PostgreSQL 19").contains("pgvector");
        assertThat(Files.readString(aiDir.resolve("tool-security-policy.md")))
                .contains("ToolContext").contains("idempotencyKey").contains("approval");
        assertThat(Files.readString(aiDir.resolve("observability-policy.md")))
                .contains("log-prompt=false").contains("log-completion=false")
                .contains("db.vector.client.operation").contains("gen_ai.client.token.usage");
        assertThat(Files.readString(aiDir.resolve("mcp-server-policy.md")))
                .contains("spring.ai.mcp.server.protocol=STREAMABLE")
                .contains("2.1.1");
    }

    @Test
    void evaluationDatasetIsValidJsonWithRequiredShape() throws Exception {
        String json = Files.readString(aiDir.resolve("eval-dataset.json"));
        assertThat(json).contains("\"cases\"").contains("\"promptVersion\"").contains("\"expectedSourceIds\"");
        assertThat(json).contains("\"id\": \"chat-basic\"").contains("\"id\": \"rag-tenant-isolation\"");
    }

    @Test
    void catalogKnowledgeSampleExists() throws Exception {
        String sample = Files.readString(Path.of("src", "main", "resources", "knowledge", "catalog.md"));
        assertThat(sample)
                .contains("Spring AI session memory")
                .contains("compaction")
                .contains("Tenant metadata");
    }
}
