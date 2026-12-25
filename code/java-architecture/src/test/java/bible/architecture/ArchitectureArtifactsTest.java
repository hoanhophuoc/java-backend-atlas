package bible.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ArchitectureArtifactsTest {

    private static final Path ARCH = Path.of("architecture");

    @Test
    void adrFilesFollowMadrStructureAndLifecycle() throws IOException {
        List<Path> adrs = adrFiles();
        assertThat(adrs).hasSizeGreaterThanOrEqualTo(4);

        for (Path adr : adrs) {
            String content = Files.readString(adr);
            assertThat(content)
                    .as("required MADR sections in %s", adr)
                    .contains("# ADR-")
                    .contains("## Status")
                    .contains("## Context and Problem Statement")
                    .contains("## Decision Drivers")
                    .contains("## Considered Options")
                    .contains("## Decision Outcome")
                    .contains("### Consequences")
                    .contains("## Confirmation")
                    .contains("## Pros and Cons of the Options");
            assertThat(content).contains("Good, because").contains("Bad, because");
            String options = section(content, "## Considered Options", "## Decision Outcome");
            assertThat(options.lines().filter(line -> line.startsWith("- ")).count())
                    .as("at least two options in %s", adr)
                    .isGreaterThanOrEqualTo(2);
            String status = section(content, "## Status", "## Context");
            assertThat(status).containsAnyOf("Accepted", "Superseded by");
        }
    }

    @Test
    void supersededDecisionLinksReplacementAndIndexRecordsStatus() throws IOException {
        String superseded = Files.readString(ARCH.resolve("adr/0002-in-process-domain-events.md"));
        String replacement = Files.readString(ARCH.resolve("adr/0004-transactional-event-publication-registry.md"));
        String index = Files.readString(ARCH.resolve("adr/README.md"));

        assertThat(superseded).contains(
                "Superseded by [ADR-0004](0004-transactional-event-publication-registry.md)");
        assertThat(replacement).contains("ADR-0002");
        assertThat(index).contains("ADR-0002").contains("Superseded by ADR-0004")
                .contains("ADR-0001").contains("ADR-0003").contains("ADR-0004");
    }

    @Test
    void tradeOffMatrixCoversDecisionsAndQualityAttributeScenarios() throws IOException {
        String matrix = Files.readString(ARCH.resolve("trade-off-matrix.md"));

        assertThat(matrix)
                .contains("| Deployment shape |")
                .contains("| Cross-module events |")
                .contains("| Data ownership |")
                .contains("| QA-01 |")
                .contains("| QA-02 |")
                .contains("| QA-03 |")
                .contains("| QA-04 |")
                .contains("Reversibility");
    }

    @Test
    void reviewChecklistHasConcreteFitnessChecks() throws IOException {
        String checklist = Files.readString(ARCH.resolve("review-checklist.md"));
        long items = checklist.lines().filter(line -> line.startsWith("- [ ]")).count();

        assertThat(items).isGreaterThanOrEqualTo(8);
        assertThat(checklist).contains("Module verification").contains("ADRs")
                .contains("fitness check").contains("Event publication");
    }

    @Test
    void serviceBoundaryCanvasDefinesOwnershipEventsAndExtractionPlan() throws IOException {
        String canvas = Files.readString(ARCH.resolve("service-boundary-canvas.md"));

        assertThat(canvas)
                .contains("catalog_books")
                .contains("inventory_stock")
                .contains("`OrderPlaced`")
                .contains("No module reads another module's tables")
                .contains("## Interaction design")
                .contains("## Extraction triggers")
                .contains("## Failure modes and operations")
                .contains("## Decomposition plan")
                .contains("idempotent")
                .contains("strangler");
    }

    private static List<Path> adrFiles() throws IOException {
        try (Stream<Path> paths = Files.list(ARCH.resolve("adr"))) {
            return paths.filter(path -> path.getFileName().toString().matches("\\d{4}-.*\\.md"))
                    .sorted().toList();
        }
    }

    private static String section(String content, String startHeading, String nextHeading) {
        int start = content.indexOf(startHeading);
        assertThat(start).as("heading %s", startHeading).isGreaterThanOrEqualTo(0);
        int end = content.indexOf(nextHeading, start + startHeading.length());
        return end == -1 ? content.substring(start) : content.substring(start, end);
    }
}
