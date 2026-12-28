package atlas.builddelivery.aws;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

class AwsArtifactsTest {

    @Test
    void architectureCoversComputeDataMessagingSecurityAndReliability() throws Exception {
        String architecture = Files.readString(Path.of("delivery/aws/architecture.md"));

        assertThat(architecture)
                .contains("ECS on Fargate")
                .contains("Amazon EKS")
                .contains("AWS Lambda")
                .contains("Amazon RDS for PostgreSQL")
                .contains("Aurora PostgreSQL")
                .contains("SQS")
                .contains("EventBridge")
                .contains("S3")
                .contains("Secrets Manager")
                .contains("KMS")
                .contains("VPC endpoints")
                .contains("No AWS resources are created");
    }

    @Test
    void iamPolicyArtifactIsValidJsonAndPassesLeastPrivilegeAudit() throws Exception {
        String json = Files.readString(Path.of("delivery/aws/iam-policy.json"));
        @SuppressWarnings("unchecked")
        Map<String, Object> policy = (Map<String, Object>) new Yaml().load(json);

        assertThat(IamPolicyAudit.audit(policy)).isEmpty();
        assertThat(json).contains("sqs:SendMessage").contains("secretsmanager:GetSecretValue").doesNotContain("\"*\"");
    }

    @Test
    void costModelCoversCostDriversAndGuardrails() throws Exception {
        String cost = Files.readString(Path.of("delivery/aws/cost-model.md"));

        assertThat(cost)
                .contains("usage x unit price")
                .contains("NAT gateway")
                .contains("VPC endpoints")
                .contains("Data transfer")
                .contains("Observability")
                .contains("AWS Budgets")
                .contains("unit cost per request");
    }

    @Test
    void portabilityAdrHasRequiredSectionsAndDecision() throws Exception {
        String adr = Files.readString(Path.of("delivery/aws/portability-adr.md"));

        assertThat(AdrDocument.validate(adr)).isEmpty();
        assertThat(adr)
                .contains("# ADR-001")
                .contains("## Status")
                .contains("## Context")
                .contains("## Decision")
                .contains("## Consequences")
                .contains("AWS SDK v2")
                .contains("OpenTelemetry");
    }
}
