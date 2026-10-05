package com.qsp.architecture;

import com.qsp.common.time.QspClock;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.time.Clock;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class StrategyContextArchitectureTest {
    @Test void pureRuntimeCannotReachAdaptersClockRandomOrFinancialAuthority() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.runtime");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.strategy.application..", "com.qsp.strategy.internal..",
                        "com.qsp.market.internal..", "com.qsp.market.application..",
                        "com.qsp.trading..", "com.qsp.account..", "com.qsp.ai..",
                        "com.qsp.infrastructure..", "com.qsp.common.time..",
                        "org.jooq..", "org.springframework..", "org.postgresql..",
                        "io.lettuce..", "redis.clients..", "com.binance..",
                        "java.sql..", "java.net..", "java.net.http..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(java.time.LocalDateTime.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(System.class, "currentTimeMillis").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(Clock.class, "systemUTC").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(Random.class, "nextInt").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.runtime..")
                .should().callMethod(Math.class, "random").check(classes);
    }

    @Test void pureStrategyContractsCannotReachAdaptersOrOtherModulesInternals() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.market.internal..", "com.qsp.trading.internal..", "com.qsp.account.internal..",
                        "com.qsp.market.domain..", "com.qsp.market.application..",
                        "com.qsp.infrastructure..", "org.jooq..", "org.springframework..",
                        "jakarta.servlet..", "com.binance..", "org.springframework.ai..",
                        "java.sql..", "javax.sql..", "java.net..", "java.net.http..",
                        "org.springframework.data..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().dependOnClassesThat().resideInAPackage("com.qsp.common.time..").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().callMethod(System.class, "currentTimeMillis").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().callMethod(Clock.class, "systemUTC").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().callMethod(QspClock.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }

    @Test void pureResultContractsCannotReachTradingOrInfrastructure() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.decision");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.decision..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.trading..", "com.qsp.account..", "com.qsp.market..",
                        "com.qsp.infrastructure..", "org.springframework..", "org.jooq..",
                        "org.postgresql..", "io.lettuce..", "redis.clients..", "com.binance..",
                        "java.sql..", "java.net..", "java.net.http..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.decision..")
                .should().dependOnClassesThat().resideInAPackage("com.qsp.common.time..").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.decision..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.decision..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.decision..")
                .should().callMethod(Random.class, "nextInt").check(classes);
    }

    @Test void pureIndicatorContractsOnlyUsePublicMarketFacts() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.indicator");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.indicator..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.market.internal..", "com.qsp.market.domain..",
                        "com.qsp.trading..", "com.qsp.account..", "com.qsp.ai..",
                        "com.qsp.strategy.domain.signal..", "com.qsp.strategy.domain.decision..",
                        "com.qsp.infrastructure..", "org.jooq..", "org.springframework..",
                        "org.postgresql..", "io.lettuce..", "redis.clients..",
                        "com.binance..", "java.sql..", "java.net..", "java.net.http..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.indicator..")
                .should().dependOnClassesThat().resideInAPackage("com.qsp.common.time..").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.indicator..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.indicator..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }

    @Test void indicatorContextBuilderOnlyReadsPublicMarketContracts() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.application");
        noClasses().that().resideInAPackage("com.qsp.strategy.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.market.internal..", "com.qsp.market.application..",
                        "org.jooq..", "com.binance..", "org.postgresql..",
                        "org.springframework.data..", "io.lettuce..")
                .check(classes);
    }

    @Test void pureSignalEngineOnlyReadsPublicMarketAndIndicatorFacts() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.signal");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.market.internal..", "com.qsp.market.domain..",
                        "com.qsp.trading..", "com.qsp.account..", "com.qsp.ai..",
                        "com.qsp.strategy.internal..", "com.qsp.strategy.domain.context..",
                        "com.qsp.strategy.domain.decision..", "com.qsp.infrastructure..",
                        "org.jooq..", "org.springframework..", "org.postgresql..",
                        "io.lettuce..", "redis.clients..", "com.binance..",
                        "java.sql..", "java.net..", "java.net.http..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().dependOnClassesThat().resideInAPackage("com.qsp.common.time..").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().callMethod(System.class, "currentTimeMillis").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().callMethod(Random.class, "nextInt").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.signal..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }

    @Test void pureVersionModelHasNoPersistenceTradingOrRuntimeEffects() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.version");
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.version..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.qsp.market..", "com.qsp.trading..", "com.qsp.account..", "com.qsp.ai..",
                        "com.qsp.strategy.internal..", "com.qsp.infrastructure..", "org.jooq..",
                        "org.springframework..", "org.postgresql..", "io.lettuce..", "redis.clients..",
                        "com.binance..", "java.sql..", "java.net..", "java.net.http..")
                .check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.version..")
                .should().callMethod(Instant.class, "now").check(classes);
        noClasses().that().resideInAPackage("com.qsp.strategy.domain.version..")
                .should().callMethod(UUID.class, "randomUUID").check(classes);
    }
}
