package bible.builddelivery.nativeimage;

import static org.assertj.core.api.Assertions.assertThat;

import bible.builddelivery.DeliveryContract;
import bible.builddelivery.DeliveryRuntimeHints;
import bible.builddelivery.DeliveryStatus;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

class NativeImageHintsTest {

    private final RuntimeHints hints = registeredHints();

    @Test
    void registersReflectionHintsForJsonRecord() {
        assertThat(RuntimeHintsPredicates.reflection().onType(DeliveryStatus.class)).accepts(hints);
    }

    @Test
    void registersNativeConfigResourceAndDeliveryProxy() {
        assertThat(RuntimeHintsPredicates.resource().forResource("delivery/native-config.properties")).accepts(hints);
        assertThat(RuntimeHintsPredicates.proxies().forInterfaces(DeliveryContract.class)).accepts(hints);
    }

    @Test
    void nativeAdvisorChoosesNativeOnlyForColdStartOrCliWorkloads() {
        assertThat(NativeImageAdvisor.recommend(new NativeImageAdvisor.NativeWorkload(
                true, true, false, false, false, false))).isEqualTo(NativeImageAdvisor.RuntimeChoice.NATIVE_IMAGE);
        assertThat(NativeImageAdvisor.recommend(new NativeImageAdvisor.NativeWorkload(
                false, false, true, false, false, false))).isEqualTo(NativeImageAdvisor.RuntimeChoice.NATIVE_IMAGE);
        assertThat(NativeImageAdvisor.recommend(new NativeImageAdvisor.NativeWorkload(
                true, true, false, true, false, true))).isEqualTo(NativeImageAdvisor.RuntimeChoice.JVM);
        assertThat(NativeImageAdvisor.recommend(new NativeImageAdvisor.NativeWorkload(
                true, true, false, false, true, true))).isEqualTo(NativeImageAdvisor.RuntimeChoice.JVM);
        assertThat(NativeImageAdvisor.recommend(new NativeImageAdvisor.NativeWorkload(
                false, false, false, false, false, true))).isEqualTo(NativeImageAdvisor.RuntimeChoice.JVM);
    }

    @Test
    void decisionArtifactDocumentsClosedWorldGraalVm25AndJvmTradeoff() throws Exception {
        String decision = Files.readString(Path.of("delivery/native/decision.md"));

        assertThat(NativeImageAdvisor.readinessChecks()).hasSize(6);
        assertThat(decision)
                .contains("GraalVM 25 or above")
                .contains("closed-world assumption")
                .contains("RuntimeHintsRegistrar")
                .contains("RuntimeHintsPredicates")
                .contains("nativeTest")
                .contains("JIT peak throughput")
                .contains("no GraalVM");
    }

    private static RuntimeHints registeredHints() {
        RuntimeHints hints = new RuntimeHints();
        new DeliveryRuntimeHints().registerHints(hints, NativeImageHintsTest.class.getClassLoader());
        return hints;
    }
}
