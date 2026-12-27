package bible.craft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bible.craft.docs.MarkdownLinkChecker;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class CraftArtifactsTest {

    @Test
    void qualityGateArtifactMatchesPolicyThresholds() throws Exception {
        JsonNode gate = JsonMapper.builder().build()
                .readTree(Files.readString(Path.of("quality", "sonar-quality-gate.json")));
        assertEquals("craft-new-code", gate.get("name").asString());
        assertEquals(4, gate.get("conditions").size());
        assertEquals("new_issues", gate.get("conditions").get(0).get("metric").asString());
        assertEquals(80, gate.get("conditions").get(2).get("threshold").asInt());
        assertEquals(3, gate.get("conditions").get(3).get("threshold").asInt());
        assertTrue(gate.get("smallChangeFudgeFactor").get("enabled").asBoolean());
    }

    @Test
    void sbomArtifactParsesAsCycloneDx17WithComponents() throws Exception {
        JsonNode sbom = JsonMapper.builder().build()
                .readTree(Files.readString(Path.of("dependencies", "sbom.json")));
        assertEquals("CycloneDX", sbom.get("bomFormat").asString());
        assertEquals("1.7", sbom.get("specVersion").asString());
        assertEquals("java-engineering-craft", sbom.get("metadata").get("component").get("name").asString());
        assertTrue(sbom.get("components").size() >= 4);
        for (JsonNode component : sbom.get("components")) {
            assertTrue(component.get("purl").asString().startsWith("pkg:maven/"));
            assertFalse(component.get("licenses").isEmpty());
        }
    }

    @Test
    void allMarkdownArtifactsHaveNoBrokenRelativeLinksOrPlaceholders() throws Exception {
        MarkdownLinkChecker checker = new MarkdownLinkChecker();
        try (Stream<Path> files = Files.walk(Path.of("."))) {
            List<Path> markdown = files
                    .filter(path -> path.toString().endsWith(".md"))
                    .filter(path -> !path.toString().startsWith("./build"))
                    .filter(path -> !path.toString().startsWith("./.gradle"))
                    .filter(Files::isRegularFile)
                    .toList();
            assertTrue(markdown.size() >= 9);
            for (Path path : markdown) {
                List<String> broken = checker.brokenLinks(path);
                assertTrue(broken.isEmpty(), path + " has broken links: " + broken);
            }
        }
    }

    @Test
    void reviewAndDependencyArtifactsCoverRequiredTopics() throws Exception {
        String template = Files.readString(Path.of("review", "pull_request_template.md"));
        for (String section : List.of("## Problem", "## Change", "## Tests", "## Risk", "## Rollback")) {
            assertTrue(template.contains(section), "PR template missing " + section);
        }
        String workflow = Files.readString(Path.of("review", "git-workflow-policy.md"));
        assertTrue(workflow.contains("trunk-based"));
        assertTrue(workflow.contains("Conventional Commits"));
        assertTrue(workflow.contains("force push"));
        String upgrade = Files.readString(Path.of("dependencies", "upgrade-policy.md"));
        assertTrue(upgrade.contains("CycloneDX 1.7"));
        assertTrue(upgrade.contains("verification-metadata.xml"));
        String license = Files.readString(Path.of("dependencies", "license-policy.md"));
        assertTrue(license.contains("Apache-2.0"));
        assertTrue(license.contains("AGPL"));
    }

    @Test
    void chapterDirectoriesContainExpectedArtifacts() throws Exception {
        assertTrue(Files.exists(Path.of("quality", "quality-policy.md")));
        assertTrue(Files.exists(Path.of("quality", "suppressions.md")));
        assertTrue(Files.exists(Path.of("docs", "rfc-template.md")));
        assertTrue(Files.exists(Path.of("docs", "postmortem-template.md")));
        assertTrue(Files.exists(Path.of("docs", "writing-checklist.md")));
        assertTrue(Files.exists(Path.of("refactor", "characterization-plan.md")));
        assertTrue(Files.exists(Path.of("refactor", "strangler-plan.md")));
        assertTrue(Files.exists(Path.of("dependencies", "triage-table.md")));
        assertTrue(Files.exists(Path.of("review", "review-checklist.md")));
    }
}
