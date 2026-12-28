package atlas.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import atlas.archsample.ArchSampleApplication;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;

class ModulithViolationTest {

    @Test
    void detectsInternalAccessAndCycleInIllegalFixture() {
        ApplicationModules fixture = ApplicationModules.of(ArchSampleApplication.class, (ImportOption) location -> true);

        Violations violations = fixture.detectViolations();

        assertThat(violations.hasViolations()).isTrue();
        assertThat(violations.getMessages())
                .anySatisfy(message -> assertThat(message).contains("Cycle detected"))
                .anySatisfy(message -> assertThat(message).contains("non-exposed type"));
    }

    @Test
    void verifyThrowsForIllegalFixture() {
        ApplicationModules fixture = ApplicationModules.of(ArchSampleApplication.class, (ImportOption) location -> true);

        assertThatThrownBy(fixture::verify).isInstanceOf(Violations.class);
    }
}
