package com.qsp.architecture;

import com.qsp.common.time.QspClock;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PortfolioDomainArchitectureTest {
    @Test void portfolioPureDomainCannotReachIoFrameworkClockOrRandomIds() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.portfolio.domain");
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.portfolio.domain..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(LocalDateTime.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(System.class, "currentTimeMillis").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(Clock.class, "systemUTC").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(QspClock.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.domain..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }
}
