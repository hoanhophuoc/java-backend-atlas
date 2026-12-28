package atlas.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularMonolithTest {

    private static final ApplicationModules MODULES = ApplicationModules.of(ArchitectureApplication.class);

    @Test
    void moduleArrangementVerifiesWithoutViolations() {
        MODULES.verify();
        assertThat(MODULES.detectViolations().hasViolations()).isFalse();
    }

    @Test
    void exposesExpectedBusinessModules() {
        assertThat(MODULES.stream().map(module -> module.getBasePackage().getName()))
                .containsExactlyInAnyOrder(
                        "atlas.architecture.catalog",
                        "atlas.architecture.hexagonal",
                        "atlas.architecture.inventory",
                        "atlas.architecture.lending",
                        "atlas.architecture.order");
    }

    @Test
    void inventoryDeclaresItsOnlyAllowedModuleDependency() throws Exception {
        Class<?> packageInfo = Class.forName("atlas.architecture.inventory.package-info");
        org.springframework.modulith.ApplicationModule annotation =
                packageInfo.getAnnotation(org.springframework.modulith.ApplicationModule.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.allowedDependencies()).containsExactly("order");
    }

    @Test
    void eventDependencyIsVisibleInModuleModel() {
        ApplicationModule inventory = MODULES.getModuleByName("inventory").orElseThrow();

        assertThat(inventory.getEventsListenedTo(MODULES))
                .extracting(javaClass -> javaClass.getName())
                .contains("atlas.architecture.order.OrderPlaced");
    }

    @Test
    void generatesPlantUmlComponentDiagramsAndModuleCanvases() throws IOException {
        Path output = Path.of("build/modulith-docs");
        new Documenter(MODULES, Documenter.Options.defaults().withOutputFolder(output.toString()))
                .writeModulesAsPlantUml()
                .writeIndividualModulesAsPlantUml()
                .writeModuleCanvases();

        try (var files = Files.walk(output)) {
            var regularFiles = files.filter(Files::isRegularFile).toList();
            assertThat(regularFiles).isNotEmpty();
            assertThat(regularFiles).anyMatch(path -> path.toString().endsWith(".puml"));
            String allContent = regularFiles.stream().map(ModularMonolithTest::read)
                    .reduce("", (left, right) -> left + "\n" + right);
            assertThat(allContent).contains("catalog").contains("inventory").contains("order")
                    .contains("OrderPlaced");
        }
    }

    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
