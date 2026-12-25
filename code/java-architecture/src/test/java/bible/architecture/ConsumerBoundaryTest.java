package bible.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.core.importer.ImportOption;

@AnalyzeClasses(packages = "bible.architecture", importOptions = ImportOption.DoNotIncludeTests.class)
class ConsumerBoundaryTest {

    @ArchTest
    static final ArchRule catalogInternalsAreNotAccessedOutsideCatalog = noClasses()
            .that().resideOutsideOfPackage("bible.architecture.catalog..")
            .should().accessClassesThat().resideInAPackage("bible.architecture.catalog.internal..");

    @ArchTest
    static final ArchRule orderInternalsAreNotAccessedOutsideOrder = noClasses()
            .that().resideOutsideOfPackage("bible.architecture.order..")
            .should().accessClassesThat().resideInAPackage("bible.architecture.order.internal..");

    @ArchTest
    static final ArchRule inventoryInternalsAreNotAccessedOutsideInventory = noClasses()
            .that().resideOutsideOfPackage("bible.architecture.inventory..")
            .should().accessClassesThat().resideInAPackage("bible.architecture.inventory.internal..");

    @ArchTest
    static final ArchRule lendingInternalsAreNotAccessedOutsideLending = noClasses()
            .that().resideOutsideOfPackage("bible.architecture.lending..")
            .should().accessClassesThat().resideInAPackage("bible.architecture.lending.internal..");
}
