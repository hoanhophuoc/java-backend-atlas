package atlas.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.importer.ImportOption;

@AnalyzeClasses(packages = "atlas.architecture", importOptions = ImportOption.DoNotIncludeTests.class)
class ConsumerBoundaryTest {

    @ArchTest
    static final ArchRule catalogInternalsAreNotAccessedOutsideCatalog = noClasses()
            .that().resideOutsideOfPackage("atlas.architecture.catalog..")
            .should().accessClassesThat().resideInAPackage("atlas.architecture.catalog.internal..");

    @ArchTest
    static final ArchRule orderInternalsAreNotAccessedOutsideOrder = noClasses()
            .that().resideOutsideOfPackage("atlas.architecture.order..")
            .should().accessClassesThat().resideInAPackage("atlas.architecture.order.internal..");

    @ArchTest
    static final ArchRule inventoryInternalsAreNotAccessedOutsideInventory = noClasses()
            .that().resideOutsideOfPackage("atlas.architecture.inventory..")
            .should().accessClassesThat().resideInAPackage("atlas.architecture.inventory.internal..");

    @ArchTest
    static final ArchRule lendingInternalsAreNotAccessedOutsideLending = noClasses()
            .that().resideOutsideOfPackage("atlas.architecture.lending..")
            .should().accessClassesThat().resideInAPackage("atlas.architecture.lending.internal..");
}
