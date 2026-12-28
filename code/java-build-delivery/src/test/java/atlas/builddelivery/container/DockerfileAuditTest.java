package atlas.builddelivery.container;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class DockerfileAuditTest {

    @Test
    void labDockerfilePassesHardeningAudit() throws Exception {
        String dockerfile = Files.readString(Path.of("delivery/Dockerfile"));

        assertThat(DockerfileAudit.audit(dockerfile)).isEmpty();
        assertThat(dockerfile)
                .contains("FROM eclipse-temurin:27-jdk-resolute AS builder")
                .contains("-Djarmode=tools")
                .contains("--layers")
                .contains("USER 10001:10001")
                .contains("ENTRYPOINT [\"java\", \"-jar\", \"application.jar\"]")
                .contains("-XX:MaxRAMPercentage=75")
                .contains("-XX:+ExitOnOutOfMemoryError");
    }

    @Test
    void dockerignoreExcludesSecretsAndBuildNoiseButKeepsBootJar() throws Exception {
        String ignore = Files.readString(Path.of("delivery/.dockerignore"));

        assertThat(ignore)
                .contains(".git")
                .contains(".env")
                .contains(".gradle")
                .contains("delivery")
                .doesNotContain("build/libs");
    }

    @Test
    void auditRejectsRootLatestSecretsAndUnlayeredBuilds() {
        String insecure = """
                FROM eclipse-temurin:27-jdk:latest
                ARG JWT_SECRET=change-me
                ENV DB_PASSWORD=secret
                USER root
                ENTRYPOINT ["java", "-jar", "app.jar"]
                """;

        assertThat(DockerfileAudit.audit(insecure))
                .contains("multi-stage build required")
                .anyMatch(finding -> finding.contains("secret-like"))
                .anyMatch(finding -> finding.contains("non-root"))
                .anyMatch(finding -> finding.contains("pin base image"))
                .anyMatch(finding -> finding.contains("MaxRAMPercentage"));
    }

    @Test
    void heapPercentageLeavesHeadroomInsideContainerLimit() {
        ContainerMemoryPlan plan = ContainerMemoryPlan.of(768, 75);

        assertThat(plan.heapMiB()).isEqualTo(576);
        assertThat(plan.headroomMiB()).isEqualTo(192);
        assertThat(ContainerMemoryPlan.validate(768, 75)).isEmpty();
    }

    @Test
    void heapPercentageValidationRejectsAggressiveSettings() {
        assertThat(ContainerMemoryPlan.validate(512, 90))
                .anyMatch(finding -> finding.contains("headroom"));
        assertThat(ContainerMemoryPlan.validate(256, 90))
                .anyMatch(finding -> finding.contains("headroom"));
        assertThatThrownBy(() -> ContainerMemoryPlan.of(256, 95))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ContainerMemoryPlan.of(0, 75))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
