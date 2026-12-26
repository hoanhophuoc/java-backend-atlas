package bible.builddelivery.aws;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AwsLogicTest {

    @Test
    void computeAdvisorMatchesWorkloadShape() {
        assertThat(AwsComputeAdvisor.recommend(new AwsComputeAdvisor.WorkloadProfile(
                true, false, true, true, false))).isEqualTo(AwsComputeAdvisor.AwsCompute.EKS);
        assertThat(AwsComputeAdvisor.recommend(new AwsComputeAdvisor.WorkloadProfile(
                false, true, false, false, false))).isEqualTo(AwsComputeAdvisor.AwsCompute.LAMBDA);
        assertThat(AwsComputeAdvisor.recommend(new AwsComputeAdvisor.WorkloadProfile(
                false, false, true, true, true))).isEqualTo(AwsComputeAdvisor.AwsCompute.EC2);
        assertThat(AwsComputeAdvisor.recommend(new AwsComputeAdvisor.WorkloadProfile(
                false, true, true, true, false))).isEqualTo(AwsComputeAdvisor.AwsCompute.ECS_FARGATE);
    }

    @Test
    void iamAuditRejectsWildcardsAndNotAction() {
        Map<String, Object> policy = Map.of("Statement", List.of(
                Map.of("Sid", "TooBroad", "Effect", "Allow", "Action", "*", "Resource", "*"),
                Map.of("Sid", "ServiceWildcard", "Effect", "Allow", "Action", "sqs:*",
                        "Resource", "arn:aws:sqs:eu-west-1:111122223333:catalog-events"),
                Map.of("Sid", "NotAction", "Effect", "Allow", "NotAction", "iam:DeleteUser", "Resource", "*")));

        assertThat(IamPolicyAudit.audit(policy))
                .contains("TooBroad: wildcard action is forbidden: *")
                .contains("TooBroad: wildcard resource is forbidden")
                .contains("ServiceWildcard: wildcard action is forbidden: sqs:*")
                .contains("NotAction: NotAction and NotResource are not allowed in application policies");
    }

    @Test
    void costModelCalculatesTotalSharesAndLargestDriver() {
        AwsCostModel model = new AwsCostModel(List.of(
                new AwsCostModel.CostLine("Fargate compute", 3, 200),
                new AwsCostModel.CostLine("RDS Multi-AZ", 1, 300),
                new AwsCostModel.CostLine("NAT gateway", 500, 0.1)));

        assertThat(model.total()).isEqualTo(950.0);
        assertThat(model.share("NAT gateway")).isEqualTo(0.05);
        assertThat(model.share("Missing")).isZero();
        assertThat(model.largestDriver()).get().extracting(AwsCostModel.CostLine::name).isEqualTo("Fargate compute");
        assertThat(model.driversAbove(150)).extracting(AwsCostModel.CostLine::name)
                .containsExactly("Fargate compute", "RDS Multi-AZ");
    }

    @Test
    void adrValidationReportsMissingSections() {
        assertThat(AdrDocument.validate("# ADR\n\n## Status\n\nAccepted\n"))
                .containsExactly("## Context", "## Decision", "## Consequences");
    }
}
