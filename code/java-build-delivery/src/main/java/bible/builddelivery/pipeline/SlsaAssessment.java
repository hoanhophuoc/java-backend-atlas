package bible.builddelivery.pipeline;

import java.util.ArrayList;
import java.util.List;

public record SlsaAssessment(
        boolean provenanceGenerated,
        boolean hostedBuildPlatform,
        boolean signedProvenance,
        boolean hardenedIsolation,
        boolean signingSecretsIsolated) {

    public int buildLevel() {
        if (!provenanceGenerated) {
            return 0;
        }
        if (!hostedBuildPlatform) {
            return 1;
        }
        if (!signedProvenance) {
            return 1;
        }
        if (!hardenedIsolation || !signingSecretsIsolated) {
            return 2;
        }
        return 3;
    }

    public List<String> gaps() {
        List<String> gaps = new ArrayList<>();
        if (!provenanceGenerated) {
            gaps.add("generate provenance (Build L1)");
        }
        if (!hostedBuildPlatform) {
            gaps.add("run builds on a hosted build platform (Build L2)");
        }
        if (!signedProvenance) {
            gaps.add("sign provenance (Build L2)");
        }
        if (!hardenedIsolation) {
            gaps.add("isolate build runs from each other (Build L3)");
        }
        if (!signingSecretsIsolated) {
            gaps.add("keep provenance signing secrets away from user build steps (Build L3)");
        }
        return gaps;
    }
}
