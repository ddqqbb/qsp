package com.qsp.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PortfolioPersistenceBoundaryTest {
    @Test void strategyUsesOnlyPortfolioApiAndPortfolioHasNoReverseStrategyDependency() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy", "com.qsp.portfolio");
        noClasses().that().resideInAPackage("com.qsp.strategy..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.portfolio.internal..", "com.qsp.portfolio.application..",
                        "com.qsp.portfolio.domain..").check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio..")
                .should().dependOnClassesThat().resideInAPackage("com.qsp.strategy..").check(classes);
    }

    @Test void positionPersistenceIsPrivateToPortfolioAndPublicPortHasNoAggregateDependency() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp");
        noClasses().that().resideOutsideOfPackages(
                        "com.qsp.portfolio.internal..", "com.qsp.infrastructure.jooq.generated..")
                .should().dependOnClassesThat().haveNameMatching(
                        "com\\.qsp\\.infrastructure\\.jooq\\.generated\\.tables\\.(PortfolioPosition|PositionFillApplication)")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.portfolio.api..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.portfolio.domain..", "com.qsp.portfolio.internal..")
                .check(classes);
    }
}
