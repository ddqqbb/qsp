package com.qsp.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.qsp.common.time.QspClock;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TradingDomainArchitectureTest {
    @Test void tradingDomainIsPureAndNoRandomBusinessIdentity() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.trading.domain");
        noClasses().that().resideInAPackage("com.qsp.trading.domain..")
                .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.trading.domain..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.trading.domain..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.trading.domain..")
                .should().callMethod(QspClock.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.trading.domain..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }

    @Test void eligibilityUsesOnlyPublicForeignFactsAndExplicitTime() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.trading.application");
        noClasses().that().resideInAPackage("com.qsp.trading.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.portfolio.internal..", "com.qsp.market.internal..",
                        "com.qsp.strategy.internal..", "org.jooq..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.trading.application..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.trading.application..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }
}
