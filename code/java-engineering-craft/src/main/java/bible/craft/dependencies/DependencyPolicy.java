package bible.craft.dependencies;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Policy checks for direct dependencies: allowed licenses, repositories, pinned versions, conflicts. */
public final class DependencyPolicy {

    public static final Set<String> ALLOWED_LICENSES =
            Set.of("Apache-2.0", "MIT", "BSD-2-Clause", "BSD-3-Clause", "EPL-2.0");
    public static final Set<String> ALLOWED_REPOSITORIES = Set.of("mavenCentral", "gradlePluginPortal");

    public List<String> validate(List<DependencyCoordinate> dependencies) {
        List<String> failures = new ArrayList<>();
        Map<String, String> seenVersions = new HashMap<>();
        for (DependencyCoordinate dependency : dependencies) {
            String coordinate = dependency.group() + ":" + dependency.artifact();
            if (isBlank(dependency.group()) || isBlank(dependency.artifact())) {
                failures.add("dependency coordinate is incomplete: " + coordinate);
                continue;
            }
            if (!dependency.group().matches("[a-z][a-z0-9_]*(\\.[a-z0-9_]+)+")) {
                failures.add(coordinate + ": group must be a lowercase Maven group id");
            }
            if (!dependency.artifact().matches("[a-z0-9][a-z0-9._-]*")) {
                failures.add(coordinate + ": artifact id contains unsupported characters");
            }
            String version = dependency.version();
            if (isBlank(version) || isDynamic(version)) {
                failures.add(coordinate + ": version must be pinned, was '" + version + "'");
            }
            if (!ALLOWED_LICENSES.contains(dependency.license())) {
                failures.add(coordinate + ": license '" + dependency.license() + "' is not on the allowlist");
            }
            if (!ALLOWED_REPOSITORIES.contains(dependency.repository())) {
                failures.add(coordinate + ": repository '" + dependency.repository() + "' is not approved");
            }
            String previous = seenVersions.putIfAbsent(coordinate, version);
            if (previous != null && !previous.equals(version)) {
                failures.add(coordinate + ": conflicting versions " + previous + " and " + version);
            }
        }
        return List.copyOf(failures);
    }

    public boolean isDynamic(String version) {
        String upper = version.toUpperCase(java.util.Locale.ROOT);
        return upper.endsWith("SNAPSHOT") || upper.endsWith("+") || upper.equals("LATEST")
                || upper.equals("RELEASE") || version.contains("[") || version.contains(",");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record DependencyCoordinate(
            String group, String artifact, String version, String license, String repository) {
    }
}
