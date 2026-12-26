package bible.builddelivery.pipeline;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class PipelineSecurityTest {

    private static final Pattern USES = Pattern.compile("(?m)^\\s*-?\\s*uses:\\s*(\\S+)");

    @Test
    void ciWorkflowPassesSupplyChainPolicy() throws Exception {
        String yaml = Files.readString(Path.of("delivery/pipeline/ci.yml"));

        assertThat(PipelineAudit.audit(yaml)).isEmpty();
    }

    @Test
    void everyWorkflowActionIsPinnedToAFullCommitSha() throws Exception {
        String yaml = Files.readString(Path.of("delivery/pipeline/ci.yml"));
        Matcher matcher = USES.matcher(yaml);
        int count = 0;
        while (matcher.find()) {
            count++;
            assertThat(matcher.group(1)).matches("[^@\\s]+@[0-9a-f]{40}");
        }

        assertThat(count).isGreaterThanOrEqualTo(8);
        assertThat(yaml)
                .contains("actions/checkout@")
                .contains("actions/setup-java@")
                .contains("gradle/actions/setup-gradle@")
                .contains("docker/setup-buildx-action@")
                .contains("docker/build-push-action@")
                .contains("sigstore/cosign-installer@")
                .contains("actions/attest-build-provenance@")
                .contains("aws-actions/configure-aws-credentials@")
                .contains("role-to-assume")
                .doesNotContain("AWS_SECRET_ACCESS_KEY")
                .doesNotContain("AWS_ACCESS_KEY_ID");
    }

    @Test
    void workflowSeparatesVerifyImageAndProductionDeployJobs() throws Exception {
        String yaml = Files.readString(Path.of("delivery/pipeline/ci.yml"));
        String policy = Files.readString(Path.of("delivery/pipeline/supply-chain-policy.md"));

        assertThat(yaml)
                .contains("  verify:")
                .contains("  image:")
                .contains("    needs: verify")
                .contains("  deploy:")
                .contains("    needs: image")
                .contains("    environment: production")
                .contains("    outputs:")
                .contains("outputs.digest")
                .contains("sbom: true")
                .contains("provenance: mode=max")
                .contains("cosign sign --yes")
                .contains("cosign verify");
        assertThat(policy)
                .contains("SBOM")
                .contains("Cosign keyless signing")
                .contains("OIDC")
                .contains("expand-contract")
                .contains("change fail rate");
    }

    @Test
    void auditReportsInsecureWorkflowPatterns() {
        String insecure = """
                on: push
                jobs:
                  build:
                    steps:
                      - uses: actions/checkout@v4
                      - run: echo ${{ secrets.AWS_SECRET_ACCESS_KEY }}
                      - uses: docker/build-push-action@main
                """;

        assertThat(PipelineAudit.audit(insecure))
                .anyMatch(finding -> finding.contains("full commit SHA: actions/checkout@v4"))
                .anyMatch(finding -> finding.contains("full commit SHA: docker/build-push-action@main"))
                .contains("long-lived AWS access keys are forbidden in CI")
                .contains("missing pull_request trigger (pull_request)")
                .contains("missing SBOM generation (sbom: true)");
    }
}
