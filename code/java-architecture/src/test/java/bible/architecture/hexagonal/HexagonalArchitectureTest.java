package bible.architecture.hexagonal;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "bible.architecture.hexagonal", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainIsFrameworkFree = classes()
            .that().resideInAPackage("..hexagonal.domain..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.domain..", "java..");

    @ArchTest
    static final ArchRule applicationDependsOnlyOnDomainAndJava = classes()
            .that().resideInAPackage("..hexagonal.application..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.application..", "..hexagonal.domain..", "java..");

    @ArchTest
    static final ArchRule domainDoesNotUseSpringOrPersistence = noClasses()
            .that().resideInAPackage("..hexagonal.domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "tools.jackson..");

    @ArchTest
    static final ArchRule inboundAdapterDependsInward = classes()
            .that().resideInAPackage("..hexagonal.adapter.in.web..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.adapter.in.web..", "..hexagonal.application..",
                    "..hexagonal.domain..", "java..", "org.springframework..", "jakarta..", "tools.jackson..");

    @ArchTest
    static final ArchRule outboundAdapterDependsInward = classes()
            .that().resideInAPackage("..hexagonal.adapter.out.memory..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..hexagonal.adapter.out.memory..", "..hexagonal.application..",
                    "..hexagonal.domain..", "java..");

    @ArchTest
    static final ArchRule domainIsNotAccessedByOutboundAdapterDirectlyFromWeb = noClasses()
            .that().resideInAPackage("..hexagonal.adapter.out.memory..")
            .should().dependOnClassesThat()
            .resideInAPackage("..hexagonal.adapter.in.web..");
}
