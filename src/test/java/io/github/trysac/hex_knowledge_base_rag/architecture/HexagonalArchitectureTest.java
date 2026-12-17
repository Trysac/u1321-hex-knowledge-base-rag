package io.github.trysac.hex_knowledge_base_rag.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * ArchUnit tests of the hexagonal layer rules. The rules govern the production classes: test
 * classes may use JUnit and other test dependencies.
 */
@AnalyzeClasses(
    packages = "io.github.trysac.hex_knowledge_base_rag",
    importOptions = HexagonalArchitectureTest.ProductionClassesOnly.class)
class HexagonalArchitectureTest {

  /** Skips test classes wherever the build directory lives (it may not be named target). */
  static final class ProductionClassesOnly implements ImportOption {
    @Override
    public boolean includes(Location location) {
      return !location.contains("/test-classes/");
    }
  }

  private static final ArchRule DOMAIN_IS_FREE_OF_FRAMEWORKS =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "dev.langchain4j..",
              "org.springframework..",
              "org.postgresql..",
              "org.testcontainers..",
              "jakarta..",
              "javax..",
              "..adapters..",
              "..application..",
              "..bootstrap..");

  @ArchTest
  static void domainIsFreeOfFrameworks(JavaClasses classes) {
    DOMAIN_IS_FREE_OF_FRAMEWORKS.check(classes);
  }

  private static final ArchRule APPLICATION_ONLY_DEPENDS_ON_DOMAIN =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "dev.langchain4j..",
              "org.springframework..",
              "org.postgresql..",
              "org.testcontainers..",
              "..adapters..",
              "..bootstrap..");

  @ArchTest
  static void applicationOnlyDependsOnDomain(JavaClasses classes) {
    APPLICATION_ONLY_DEPENDS_ON_DOMAIN.check(classes);
  }

  private static final ArchRule PORTS_ARE_INTERFACES =
      classes().that().resideInAPackage("..application.port..").should().beInterfaces();

  @ArchTest
  static void portsAreInterfaces(JavaClasses classes) {
    PORTS_ARE_INTERFACES.check(classes);
  }

  private static final ArchRule DOMAIN_AND_APPLICATION_NEVER_CALL_ADAPTERS =
      noClasses()
          .that()
          .resideInAnyPackage("..domain..", "..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters..", "..bootstrap..");

  @ArchTest
  static void domainAndApplicationNeverCallAdapters(JavaClasses classes) {
    DOMAIN_AND_APPLICATION_NEVER_CALL_ADAPTERS.check(classes);
  }

  private static final ArchRule DOMAIN_ONLY_IMPORTS_THE_JDK_AND_ITS_PACKAGE =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideOutsideOfPackages("java..", "io.github.trysac.hex_knowledge_base_rag..");

  @ArchTest
  static void domainOnlyImportsTheJdkAndItsPackage(JavaClasses classes) {
    DOMAIN_ONLY_IMPORTS_THE_JDK_AND_ITS_PACKAGE.check(classes);
  }
}
