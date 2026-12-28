package atlas.builddelivery.build;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

public final class BuildPolicy {

    public static final String GRADLE_VERSION = "9.9.4";
    public static final String BOOT_VERSION = "4.2.1";
    public static final int JAVA_VERSION = 27;

    private static final Pattern DYNAMIC = Pattern.compile("(?i).*(\\+|\\[|snapshot|latest|\\*).*");

    private BuildPolicy() {
    }

    public static boolean isDynamicVersion(String version) {
        return version == null || version.isBlank() || DYNAMIC.matcher(version).matches();
    }

    public static List<String> auditCatalog(Map<String, String> versions) {
        List<String> findings = new ArrayList<>();
        if (!String.valueOf(JAVA_VERSION).equals(versions.get("java"))) {
            findings.add("java version must be " + JAVA_VERSION);
        }
        if (!BOOT_VERSION.equals(versions.get("spring-boot"))) {
            findings.add("spring-boot version must be " + BOOT_VERSION);
        }
        versions.forEach((key, value) -> {
            if (isDynamicVersion(value)) {
                findings.add("dynamic version for " + key + ": " + value);
            }
        });
        return findings;
    }

    public static List<String> auditWrapper(Properties properties) {
        List<String> findings = new ArrayList<>();
        String url = properties.getProperty("distributionUrl", "");
        if (!url.contains("gradle-" + GRADLE_VERSION + "-bin.zip")) {
            findings.add("wrapper must pin Gradle " + GRADLE_VERSION);
        }
        String checksum = properties.getProperty("distributionSha256Sum", "");
        if (!checksum.matches("[0-9a-f]{64}")) {
            findings.add("wrapper must pin distributionSha256Sum");
        }
        if (!"true".equals(properties.getProperty("validateDistributionUrl"))) {
            findings.add("validateDistributionUrl must be true");
        }
        return findings;
    }

    public static List<String> auditGradleProperties(Map<String, String> properties) {
        List<String> findings = new ArrayList<>();
        if (!"true".equals(properties.get("org.gradle.caching"))) {
            findings.add("org.gradle.caching must be true");
        }
        if (!"true".equals(properties.get("org.gradle.configuration-cache"))) {
            findings.add("org.gradle.configuration-cache must be true");
        }
        if (!"true".equals(properties.get("org.gradle.parallel"))) {
            findings.add("org.gradle.parallel must be true");
        }
        return findings;
    }

    public static List<String> auditDependency(String coordinate) {
        List<String> findings = new ArrayList<>();
        String[] parts = coordinate.split(":");
        if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
            return List.of("invalid coordinate: " + coordinate);
        }
        if (coordinate.contains("+") || coordinate.contains("@")) {
            findings.add("dynamic coordinate: " + coordinate);
        }
        if (parts.length >= 3 && isDynamicVersion(parts[2])) {
            findings.add("dynamic version: " + coordinate);
        }
        return findings;
    }
}
