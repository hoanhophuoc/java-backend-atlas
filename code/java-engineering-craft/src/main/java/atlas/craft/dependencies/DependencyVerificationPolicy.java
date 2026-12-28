package atlas.craft.dependencies;

import java.util.ArrayList;
import java.util.List;

/** Checks that Gradle verification metadata exists and pins artifacts with checksums or signatures. */
public final class DependencyVerificationPolicy {

    public List<String> validate(String verificationMetadataXml) {
        List<String> failures = new ArrayList<>();
        if (verificationMetadataXml == null || verificationMetadataXml.isBlank()) {
            failures.add("verification metadata is empty");
            return List.copyOf(failures);
        }
        if (!verificationMetadataXml.contains("<verification-metadata")) {
            failures.add("missing <verification-metadata> root element");
        }
        if (!verificationMetadataXml.contains("<components")) {
            failures.add("missing <components> section");
        }
        if (!verificationMetadataXml.contains("<component")) {
            failures.add("no verified components recorded");
        }
        if (!verificationMetadataXml.contains("sha256") && !verificationMetadataXml.contains("pgp")) {
            failures.add("verification metadata must contain sha256 checksums or pgp signatures");
        }
        return List.copyOf(failures);
    }
}
