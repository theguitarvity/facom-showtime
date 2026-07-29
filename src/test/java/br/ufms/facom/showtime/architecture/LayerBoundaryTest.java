package br.ufms.facom.showtime.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

import org.junit.jupiter.api.Test;

/**
 * Enforces Constitution Principle I: the domain package must never depend on
 * infrastructure or any framework class. This runs as a plain JUnit test so a
 * violation fails the build (Principle VII), not a code review discussion.
 */
class LayerBoundaryTest {

    private static final String BASE_PACKAGE = "br.ufms.facom.showtime";

    @Test
    void domainMustNotDependOnInfrastructureOrFrameworks() {
        JavaClasses classes = new ClassFileImporter().importPackages(BASE_PACKAGE);

        ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..infrastructure..",
                        "io.quarkus..",
                        "jakarta.enterprise..",
                        "jakarta.inject..",
                        "jakarta.ws.rs..",
                        "jakarta.annotation..",
                        "com.mongodb..",
                        "org.bson..",
                        "org.eclipse.microprofile..")
                .check(classes);
    }
}
