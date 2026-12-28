package atlas.builddelivery.container;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class DockerfileAudit {

    private static final Pattern SECRET_LINE = Pattern.compile(
            "(?i)^\\s*(ENV|ARG)\\s+.*(SECRET|PASSWORD|TOKEN|ACCESS_KEY|PRIVATE_KEY).*=.*");

    private DockerfileAudit() {
    }

    public static List<String> audit(String dockerfile) {
        List<String> findings = new ArrayList<>();
        List<String> fromImages = new ArrayList<>();
        boolean multiStage = false;
        boolean nonRootUser = false;

        for (String rawLine : dockerfile.split("\\R")) {
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String upper = line.toUpperCase(Locale.ROOT);
            if (upper.startsWith("FROM ")) {
                String[] tokens = line.split("\\s+");
                if (tokens.length >= 2) {
                    fromImages.add(tokens[1].toLowerCase(Locale.ROOT));
                }
            }
            if (upper.startsWith("USER ")) {
                String user = line.substring(5).strip();
                nonRootUser = !user.equals("0") && !user.equalsIgnoreCase("root") && !user.startsWith("0:");
            }
            if (SECRET_LINE.matcher(line).matches()) {
                findings.add("secret-like build argument or environment variable: " + line);
            }
        }

        if (fromImages.size() < 2) {
            findings.add("multi-stage build required");
        } else {
            multiStage = true;
        }
        String lower = dockerfile.toLowerCase(Locale.ROOT);
        if (multiStage && !lower.contains(" as builder")) {
            findings.add("builder stage must be named builder");
        }
        if (!lower.contains("-djarmode=tools") || !lower.contains("extract --layers")) {
            findings.add("extract Spring Boot layers with -Djarmode=tools");
        }
        if (!lower.contains("copy --from=builder")) {
            findings.add("copy extracted layers from the builder stage");
        }
        if (!nonRootUser) {
            findings.add("run the runtime container as a non-root user");
        }
        for (String image : fromImages) {
            if (!image.equals("scratch") && (!image.contains(":") || image.endsWith(":latest"))) {
                findings.add("pin base image by tag or digest: " + image);
            }
        }
        if (!fromImages.isEmpty()) {
            String runtime = fromImages.getLast();
            if (!runtime.contains("27-jre") && !runtime.contains("27-jdk")) {
                findings.add("runtime stage must use Java 27 image");
            }
        }
        if (!dockerfile.contains("ENTRYPOINT [") && !dockerfile.contains("ENTRYPOINT [\"")) {
            findings.add("use exec-form ENTRYPOINT");
        }
        if (!dockerfile.contains("-XX:MaxRAMPercentage=")) {
            findings.add("bound heap with -XX:MaxRAMPercentage");
        }
        if (!dockerfile.contains("-XX:+ExitOnOutOfMemoryError")) {
            findings.add("fail fast with -XX:+ExitOnOutOfMemoryError");
        }
        return findings;
    }
}
