package bible.builddelivery.aws;

public final class AwsComputeAdvisor {

    private AwsComputeAdvisor() {
    }

    public record WorkloadProfile(
            boolean needsKubernetesApi,
            boolean eventDriven,
            boolean longRunning,
            boolean highThroughputJvm,
            boolean needsSpecializedCompute) {
    }

    public enum AwsCompute {
        ECS_FARGATE,
        EKS,
        LAMBDA,
        EC2
    }

    public static AwsCompute recommend(WorkloadProfile profile) {
        if (profile.needsKubernetesApi()) {
            return AwsCompute.EKS;
        }
        if (profile.eventDriven() && !profile.longRunning() && !profile.highThroughputJvm()) {
            return AwsCompute.LAMBDA;
        }
        if (profile.needsSpecializedCompute()) {
            return AwsCompute.EC2;
        }
        return AwsCompute.ECS_FARGATE;
    }
}
