package com.qsp.architecture;

import com.qsp.common.time.QspClock;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyContextArchitectureTest {
    private static final String RUNTIME = "..strategy.domain.runtime..";
    private static final ArchRule RUNTIME_NO_IO_OR_FRAMEWORK = noClasses().that().resideInAPackage(RUNTIME)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.strategy.application..", "com.qsp.strategy.internal..",
                    "com.qsp.market.internal..", "com.qsp.market.application..",
                    "com.qsp.trading.internal..", "com.qsp.trading..", "com.qsp.account..",
                    "com.qsp.ai..", "com.qsp.infrastructure..", "com.qsp.common.time..",
                    "org.jooq..", "jakarta.servlet..", "org.springframework..",
                    "org.postgresql..", "io.lettuce..", "redis.clients..", "com.binance..",
                    "java.sql..", "javax.sql..", "java.net..", "java.net.http..");
    private static final ArchRule[] RUNTIME_SIDE_CHANNELS = {
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(Instant.class, "now"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(java.time.LocalDateTime.class, "now"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(System.class, "currentTimeMillis"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(Clock.class, "systemUTC"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(Clock.class, "systemDefaultZone"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(Clock.class, "system", java.time.ZoneId.class),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(UUID.class, "randomUUID"),
            noClasses().that().resideInAPackage(RUNTIME).should().callMethod(Math.class, "random"),
            noClasses().that().resideInAPackage(RUNTIME).should().dependOnClassesThat()
                    .haveFullyQualifiedName(Random.class.getName()),
            noClasses().that().resideInAPackage(RUNTIME).should().dependOnClassesThat()
                    .haveFullyQualifiedName(ThreadLocalRandom.class.getName())
    };
    private static final ArchRule PURE_UNIT_NO_EXTERNAL_SETUP = noClasses()
            .that().resideInAPackage("..strategy.domain..").and().haveSimpleNameEndingWith("Test")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "org.testcontainers..", "org.postgresql..",
                    "com.qsp.testsupport..", "com.qsp.strategy.internal..", "org.jooq..",
                    "io.lettuce..", "redis.clients..", "com.binance..",
                    "java.sql..", "javax.sql..", "java.net..");
    private static final ArchRule[] PURE_UNIT_NO_SLEEP = {
            noClasses().that().resideInAPackage("..strategy.domain..").and().haveSimpleNameEndingWith("Test")
                    .should().callMethod(Thread.class, "sleep", long.class),
            noClasses().that().resideInAPackage("..strategy.domain..").and().haveSimpleNameEndingWith("Test")
                    .should().callMethod(Thread.class, "sleep", long.class, int.class),
            noClasses().that().resideInAPackage("..strategy.domain..").and().haveSimpleNameEndingWith("Test")
                    .should().callMethod(Thread.class, "sleep", Duration.class),
            noClasses().that().resideInAPackage("..strategy.domain..").and().haveSimpleNameEndingWith("Test")
                    .should().callMethod(TimeUnit.class, "sleep", long.class)
    };

    @Test void pureRuntimeCannotReachAdaptersClockRandomOrFinancialAuthority() {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp.strategy.domain.runtime");
        RUNTIME_NO_IO_OR_FRAMEWORK.check(classes);
        for (ArchRule rule : RUNTIME_SIDE_CHANNELS) rule.check(classes);
    }

    @Test void runtimeRulesRejectIsolatedViolations() {
        var fixtures = new ClassFileImporter().importPackages("architecturefixture.strategy.domain.runtime");
        assertRejected(RUNTIME_NO_IO_OR_FRAMEWORK, fixtures, "JooqRepositoryUse", "NetworkUse",
                "QspClockUse", "PrivateModuleUse", "SpringStateUse");
        for (ArchRule rule : RUNTIME_SIDE_CHANNELS) assertTrue(rule.evaluate(fixtures).hasViolation(),
                rule.getDescription());
    }

    private static void assertRejected(ArchRule rule, JavaClasses classes, String... offenders) {
        var report = rule.evaluate(classes).getFailureReport().toString();
        for (String offender : offenders) assertTrue(report.contains(offender), report);
    }

    @Test void frozenInputAndOtherPureDomainTestsRequireNoExternalSetupOrRealSleep() {
        var tests = new ClassFileImporter().importPackages("com.qsp.strategy.domain");
        assertTrue(tests.stream().anyMatch(type -> type.getSimpleName().equals("StrategyRuntimeDeterminismTest")));
        assertTrue(tests.stream().anyMatch(type -> type.getSimpleName().equals("DefaultStrategyRuntimeTest")));
        PURE_UNIT_NO_EXTERNAL_SETUP.check(tests);
        for (ArchRule rule : PURE_UNIT_NO_SLEEP) rule.check(tests);
    }

    @Test void pureTestGuardsRejectExternalSetupAndRealSleep() {
        var fixtures = new ClassFileImporter().importPackages("architecturefixture.pure.strategy.domain.runtime");
        assertRejected(PURE_UNIT_NO_EXTERNAL_SETUP, fixtures, "SpringSetupTest", "PostgresSetupTest",
                "NetworkSetupTest");
        for (ArchRule rule : PURE_UNIT_NO_SLEEP) assertTrue(rule.evaluate(fixtures).hasViolation(),
                rule.getDescription());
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
