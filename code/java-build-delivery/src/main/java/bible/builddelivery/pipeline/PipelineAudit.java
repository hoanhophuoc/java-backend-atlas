package bible.builddelivery.pipeline;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PipelineAudit {

    private static final Pattern USES = Pattern.compile("(?m)^\\s*-?\\s*uses:\\s*(\\S+)");
    private static final Pattern PINNED = Pattern.compile("^[^@\\s]+@[0-9a-f]{40}$");

    private PipelineAudit() {
    }

    public static List<String> audit(String yaml) {
        List<String> findings = new ArrayList<>();
        Matcher matcher = USES.matcher(yaml);
        while (matcher.find()) {
            String reference = matcher.group(1);
            if (!PINNED.matcher(reference).matches()) {
                findings.add("action must be pinned to a full commit SHA: " + reference);
            }
        }
        require(yaml, "pull_request", "pull_request trigger", findings);
        require(yaml, "push:", "push trigger", findings);
        require(yaml, "contents: read", "least-privilege contents permission", findings);
        require(yaml, "id-token: write", "OIDC id-token permission", findings);
        require(yaml, "role-to-assume", "cloud OIDC role assumption", findings);
        require(yaml, "cosign sign", "artifact signing", findings);
        require(yaml, "cosign verify", "signature verification", findings);
        require(yaml, "attest-build-provenance", "build provenance attestation", findings);
        require(yaml, "sbom: true", "SBOM generation", findings);
        require(yaml, "provenance: mode=max", "maximum provenance", findings);
        require(yaml, "outputs.digest", "digest-based promotion", findings);
        require(yaml, "needs: verify", "build depends on verification", findings);
        require(yaml, "environment: production", "production approval environment", findings);
        if (yaml.contains("AWS_SECRET_ACCESS_KEY") || yaml.contains("AWS_ACCESS_KEY_ID")) {
            findings.add("long-lived AWS access keys are forbidden in CI");
        }
        if (yaml.contains(":latest")) {
            findings.add("mutable latest tag is forbidden");
        }
        return findings;
    }

    private static void require(String yaml, String token, String description, List<String> findings) {
        if (!yaml.contains(token)) {
            findings.add("missing " + description + " (" + token + ")");
        }
    }
}
