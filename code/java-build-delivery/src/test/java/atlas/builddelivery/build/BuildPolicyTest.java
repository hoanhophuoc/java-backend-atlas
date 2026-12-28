package atlas.builddelivery.build;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class BuildPolicyTest {

    @Test
    void versionCatalogPinsJava27AndSpringBoot421() throws Exception {
        String toml = Files.readString(Path.of("gradle/libs.versions.toml"));
        Map<String, String> versions = VersionCatalog.section(toml, "versions");
        Map<String, String> plugins = VersionCatalog.section(toml, "plugins");

        assertThat(versions).containsEntry("java", "27").containsEntry("spring-boot", "4.2.1");
        assertThat(BuildPolicy.auditCatalog(versions)).isEmpty();
        assertThat(plugins.get("spring-boot"))
                .contains("id = \"org.springframework.boot\"")
                .contains("version.ref = \"spring-boot\"");
    }

    @Test
    void wrapperIsPinnedWithChecksumAndUrlValidation() throws Exception {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of("gradle/wrapper/gradle-wrapper.properties"))) {
            properties.load(reader);
        }

        assertThat(BuildPolicy.auditWrapper(properties)).isEmpty();
        assertThat(properties.getProperty("distributionUrl")).contains("gradle-9.9.4-bin.zip");
        assertThat(properties.getProperty("distributionSha256Sum")).hasSize(64);
    }

    @Test
    void gradlePropertiesEnableBuildCacheConfigurationCacheAndParallelism() throws Exception {
        Map<String, String> properties = new java.util.LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of("gradle.properties"))) {
            if (!line.isBlank() && !line.startsWith("#")) {
                String[] parts = line.split("=", 2);
                properties.put(parts[0].strip(), parts[1].strip());
            }
        }

        assertThat(BuildPolicy.auditGradleProperties(properties)).isEmpty();
    }

    @Test
    void buildScriptUsesCatalogAliasesAndJava27Toolchain() throws Exception {
        String build = Files.readString(Path.of("build.gradle.kts"));

        assertThat(build)
                .contains("alias(libs.plugins.spring.boot)")
                .contains("JavaLanguageVersion.of(libs.versions.java")
                .contains("implementation(platform(libs.spring.boot.bom))")
                .contains("implementation(libs.spring.boot.webmvc)");
    }

    @Test
    void dependencyAuditRejectsDynamicVersions() {
        assertThat(BuildPolicy.auditDependency("org.springframework.boot:spring-boot-starter-webmvc")).isEmpty();
        assertThat(BuildPolicy.auditDependency("org.example:library:1.2.3")).isEmpty();
        assertThat(BuildPolicy.auditDependency("org.example:library:1.+"))
                .anyMatch(finding -> finding.contains("dynamic"));
        assertThat(BuildPolicy.auditDependency("org.example:library:1.0-SNAPSHOT"))
                .anyMatch(finding -> finding.contains("dynamic"));
        assertThat(BuildPolicy.auditDependency("org.example:library:latest"))
                .anyMatch(finding -> finding.contains("dynamic"));
        assertThat(BuildPolicy.auditDependency("not-a-coordinate"))
                .anyMatch(finding -> finding.contains("invalid coordinate"));
    }

    @Test
    void catalogAuditCatchesWrongVersionsAndWrapperAuditCatchesMissingChecksum() {
        assertThat(BuildPolicy.auditCatalog(Map.of("java", "25", "spring-boot", "4.1.1")))
                .contains("java version must be 27", "spring-boot version must be 4.2.1");
        Properties properties = new Properties();
        properties.setProperty("distributionUrl", "https://services.gradle.org/distributions/gradle-9.9.4-bin.zip");
        properties.setProperty("validateDistributionUrl", "true");
        assertThat(BuildPolicy.auditWrapper(properties)).contains("wrapper must pin distributionSha256Sum");
    }
}
