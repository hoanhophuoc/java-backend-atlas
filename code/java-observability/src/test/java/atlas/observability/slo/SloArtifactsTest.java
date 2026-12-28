package atlas.observability.slo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

class SloArtifactsTest {

    @Test
    void prometheusRulesContainMultiwindowBurnRateAlerts() throws Exception {
        String yaml = Files.readString(Path.of("observability/prometheus/catalog-slo-rules.yml"));
        Map<String, Object> root = new Yaml().load(yaml);
        List<Map<String, Object>> groups = mapList(root.get("groups"));
        List<Map<String, Object>> rules = mapList(groups.getFirst().get("rules"));

        assertThat(rules).hasSize(3);
        assertThat(rules.stream().map(rule -> String.valueOf(rule.get("alert"))).toList())
                .containsExactly("CatalogApiFastBurn", "CatalogApiMediumBurn", "CatalogApiSlowBurn");
        assertThat(rules.stream()
                        .map(rule -> String.valueOf(map(rule.get("labels")).get("severity")))
                        .toList())
                .containsExactly("page", "page", "ticket");
        assertThat(rules.getFirst().get("expr").toString())
                .contains("[1h]")
                .contains("[5m]")
                .contains("14.4 * 0.001");
        assertThat(rules.get(1).get("expr").toString())
                .contains("[6h]")
                .contains("[30m]")
                .contains("6 * 0.001");
        assertThat(rules.get(2).get("expr").toString())
                .contains("[3d]")
                .contains("[6h]")
                .contains("1 * 0.001");
    }

    @Test
    void runbookAndPostmortemArtifactsHaveRequiredSections() throws Exception {
        String runbook = Files.readString(Path.of("observability/runbooks/catalog-api.md"));
        String postmortem = Files.readString(Path.of("observability/postmortem-template.md"));
        String slo = Files.readString(Path.of("observability/slo/catalog-api.md"));

        assertThat(RunbookValidator.validateRunbook(runbook)).isEmpty();
        assertThat(RunbookValidator.validatePostmortem(postmortem)).isEmpty();
        assertThat(slo)
                .contains("99.9%")
                .contains("30 days")
                .contains("Burn rate")
                .contains("catalog-slo-rules.yml");
    }

    @Test
    void collectorArtifactDeclaresAllThreeSignalPipelines() throws Exception {
        String yaml = Files.readString(Path.of("observability/collector/otel-collector.yaml"));
        Map<String, Object> root = new Yaml().load(yaml);
        Map<String, Object> service = map(root.get("service"));
        Map<String, Object> pipelines = map(service.get("pipelines"));

        assertThat(pipelines).containsKeys("traces", "metrics", "logs");
        for (String signal : List.of("traces", "metrics", "logs")) {
            Map<String, Object> pipeline = map(pipelines.get(signal));
            assertThat(stringList(pipeline.get("receivers"))).containsExactly("otlp");
            assertThat(stringList(pipeline.get("processors"))).containsExactly("memory_limiter", "batch");
            assertThat(stringList(pipeline.get("exporters"))).containsExactly("debug");
        }
        assertThat(map(root.get("receivers"))).containsKey("otlp");
    }

    @Test
    void runbookValidatorReportsMissingSections() {
        assertThat(RunbookValidator.validateRunbook("# Runbook\n\n## Trigger\n\n## Mitigation\n"))
                .contains("## Impact", "## Diagnosis", "## Escalation", "## Verification");
        assertThat(RunbookValidator.validatePostmortem("## Summary\n")).contains("## Action Items");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> mapList(Object value) {
        return (List<Map<String, Object>>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<String> stringList(Object value) {
        return (List<String>) value;
    }
}
