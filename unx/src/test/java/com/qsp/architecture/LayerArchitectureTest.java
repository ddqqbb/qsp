package com.qsp.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerArchitectureTest {

    private static final ArchRule DOMAIN_NO_WEB = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat(resideInAnyPackage(
                    "..web..", "..controller..", "org.springframework.web..")
                    .or(simpleNameEndingWith("Controller")));
    private static final ArchRule DOMAIN_NO_SERVLET = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.servlet..");
    private static final ArchRule DOMAIN_NO_JOOQ = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("org.jooq..");
    private static final ArchRule APPLICATION_API_WEB_NO_JOOQ = noClasses()
            .that().resideInAnyPackage("..application..", "..api..", "..web..", "..controller..")
            .should().dependOnClassesThat().resideInAnyPackage("org.jooq..");
    private static final ArchRule JOOQ_ONLY_PERSISTENCE = noClasses()
            .that().resideOutsideOfPackages(
                    "..internal..", "com.qsp.infrastructure.persistence..", "com.qsp.infrastructure.jooq.generated..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.jooq..", "com.qsp.infrastructure.jooq.generated..");
    private static final ArchRule DOMAIN_NO_INFRASTRUCTURE = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..");
    private static final ArchRule MARKET_DOMAIN_ONLY_USES_JDK_AND_OWN_DOMAIN = noClasses()
            .that().resideInAPackage("com.qsp.market.domain..")
            .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.market.domain..");
    private static final ArchRule MARKET_API_NO_PRIVATE_OR_OTHER_BUSINESS_MODULES = noClasses()
            .that().resideInAPackage("com.qsp.market.api..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.market.domain..", "com.qsp.market.internal..",
                    "com.qsp.infrastructure..", "com.qsp.strategy..", "com.qsp.trading..",
                    "com.qsp.account..");
    private static final ArchRule MARKET_READ_CONTROLLER_NO_SIDE_EFFECT_PORTS = noClasses()
            .that().haveSimpleName("MarketReadController")
            .should().dependOnClassesThat(resideInAnyPackage(
                    "com.qsp.market.internal.persistence..", "com.qsp.market.internal.binance..",
                    "com.qsp.infrastructure.jooq..", "org.jooq..")
                    .or(simpleNameEndingWith("MarketKlineRepository"))
                    .or(simpleNameEndingWith("MarketHistoryGateway"))
                    .or(simpleNameEndingWith("MarketStreamGateway"))
                    .or(simpleNameEndingWith("MarketRecoveryCoordinator"))
                    .or(simpleNameEndingWith("ApplicationEventPublisher")));
    private static final ArchRule MARKET_NO_STRATEGY_OR_TRADING = noClasses()
            .that().resideInAPackage("com.qsp.market..")
            .should().dependOnClassesThat().resideInAnyPackage("com.qsp.strategy..", "com.qsp.trading..");
    private static final ArchRule MARKET_APPLICATION_NO_PROVIDER_OR_PERSISTENCE = noClasses()
            .that().resideInAPackage("com.qsp.market.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.market.internal..", "com.qsp.infrastructure.jooq.generated..", "org.jooq..");
    private static final ArchRule MARKET_INTERNAL_NOT_CROSS_MODULE = noClasses()
            .that().resideOutsideOfPackage("com.qsp.market..")
            .should().dependOnClassesThat().resideInAPackage("com.qsp.market.internal..");
    private static final ArchRule BINANCE_NOT_IN_PUBLIC_OR_OTHER_MODULES = noClasses()
            .that().resideOutsideOfPackage("com.qsp.market.internal.binance..")
            .should().dependOnClassesThat().resideInAPackage("com.qsp.market.internal.binance..");
    private static final ArchRule BINANCE_MAPPER_HAS_NO_SIDE_EFFECT_DEPENDENCY = noClasses()
            .that().resideInAPackage("com.qsp.market.internal.binance.mapper..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.market.internal.persistence..", "com.qsp.market.application..",
                    "com.qsp.market.api..", "com.qsp.strategy..", "com.qsp.trading..",
                    "org.springframework.context..", "org.springframework.jdbc..");
    private static final ArchRule BINANCE_WEBSOCKET_HAS_NO_PERSISTENCE_OR_DOWNSTREAM_DEPENDENCY = noClasses()
            .that().resideInAPackage("com.qsp.market.internal.binance.websocket..")
            .should().dependOnClassesThat(resideInAnyPackage(
                    "com.qsp.market.internal.persistence..", "com.qsp.strategy..", "com.qsp.trading..")
                    .or(simpleNameEndingWith("MarketKlineRepository"))
                    .or(simpleNameEndingWith("KlineClosedEvent")));
    private static final ArchRule MARKET_STREAM_PORT_HAS_NO_PROVIDER_OR_TRANSPORT = noClasses()
            .that().resideInAPackage("com.qsp.market.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.market.internal.binance..", "java.net.http..", "java.net.URI");
    private static final ArchRule MARKET_GAP_DETECTOR_IS_PURE = noClasses()
            .that().haveSimpleName("MarketGapDetector")
            .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.market.domain..",
                    "com.qsp.market.application..");
    private static final ArchRule MARKET_FRESHNESS_EVALUATOR_BOUNDARY = noClasses()
            .that().haveSimpleName("MarketFreshnessEvaluator")
            .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.common.time..",
                    "com.qsp.market.domain..", "com.qsp.market.application..");
    private static final ArchRule MARKET_READINESS_EVALUATOR_BOUNDARY = noClasses()
            .that().haveSimpleName("MarketReadinessEvaluator")
            .should().dependOnClassesThat().resideOutsideOfPackages("java..", "com.qsp.common.time..",
                    "com.qsp.market.api..", "com.qsp.market.domain..", "com.qsp.market.application..");
    private static final ArchRule GENERATED_TABLES_PRIVATE_TO_PERSISTENCE = noClasses()
            .that().resideOutsideOfPackages("com.qsp.market..", "com.qsp.infrastructure..",
                    "com.qsp.strategy.internal.signal..", "com.qsp.strategy.internal.version..",
                    "com.qsp.portfolio.internal..", "com.qsp.trading.internal..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.qsp.infrastructure.jooq.generated.tables..");
    private static final ArchRule MARKET_TABLE_PRIVATE_TO_MARKET = noClasses()
            .that().resideOutsideOfPackages("com.qsp.market..", "com.qsp.infrastructure..")
            .should().dependOnClassesThat().haveFullyQualifiedName(
                    "com.qsp.infrastructure.jooq.generated.tables.MarketKline");
    private static final ArchRule SIGNAL_TABLES_PRIVATE_TO_STRATEGY = noClasses()
            .that().resideOutsideOfPackages("com.qsp.strategy..", "com.qsp.infrastructure..")
            .should().dependOnClassesThat().haveNameMatching(
                    "com\\.qsp\\.infrastructure\\.jooq\\.generated\\.tables\\.Signal(State|Snapshot)");
    private static final ArchRule COMMON_NO_BUSINESS = noClasses().that().resideInAPackage("..common..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..market..", "..account..", "..portfolio..", "..strategy..", "..trading..",
                    "..research..", "..backtest..", "..experiment..", "..shadow..", "..ai..", "..evolution..");
    private static final ArchRule WEB_NO_INTERNAL = noClasses()
            .that(resideInAnyPackage("..web..", "..controller..")
                    .or(simpleNameEndingWith("Controller")))
            .should().dependOnClassesThat().resideInAPackage("..internal..")
            .allowEmptyShould(true);
    private static final ArchRule WEB_NO_DOMAIN = noClasses()
            .that(resideInAnyPackage("..web..", "..controller..")
                    .or(simpleNameEndingWith("Controller")))
            .should().dependOnClassesThat().resideInAPackage("..domain..")
            .allowEmptyShould(true);
    private static final ArchRule[] BUSINESS_NO_DIRECT_WALL_CLOCK = {
            noClasses().that().resideInAnyPackage("..domain..", "..application..")
                    .should().callMethod(Instant.class, "now"),
            noClasses().that().resideInAnyPackage("..domain..", "..application..")
                    .should().callMethod(System.class, "currentTimeMillis"),
            noClasses().that().resideInAnyPackage("..domain..", "..application..")
                    .should().callMethod(LocalDateTime.class, "now"),
            noClasses().that().resideInAnyPackage("..domain..", "..application..")
                    .should().callMethod(ZonedDateTime.class, "now")
    };

    @Test
    void productionLayersObeyArchitectureRules() {
        JavaClasses production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.qsp");
        for (ArchRule rule : new ArchRule[] {
                DOMAIN_NO_WEB, DOMAIN_NO_SERVLET, DOMAIN_NO_JOOQ, APPLICATION_API_WEB_NO_JOOQ,
                DOMAIN_NO_INFRASTRUCTURE, MARKET_DOMAIN_ONLY_USES_JDK_AND_OWN_DOMAIN,
                MARKET_API_NO_PRIVATE_OR_OTHER_BUSINESS_MODULES, MARKET_NO_STRATEGY_OR_TRADING,
                MARKET_READ_CONTROLLER_NO_SIDE_EFFECT_PORTS,
                MARKET_APPLICATION_NO_PROVIDER_OR_PERSISTENCE, MARKET_INTERNAL_NOT_CROSS_MODULE,
                BINANCE_NOT_IN_PUBLIC_OR_OTHER_MODULES, BINANCE_MAPPER_HAS_NO_SIDE_EFFECT_DEPENDENCY,
                BINANCE_WEBSOCKET_HAS_NO_PERSISTENCE_OR_DOWNSTREAM_DEPENDENCY,
                MARKET_STREAM_PORT_HAS_NO_PROVIDER_OR_TRANSPORT, MARKET_GAP_DETECTOR_IS_PURE,
                MARKET_FRESHNESS_EVALUATOR_BOUNDARY, MARKET_READINESS_EVALUATOR_BOUNDARY,
                GENERATED_TABLES_PRIVATE_TO_PERSISTENCE, MARKET_TABLE_PRIVATE_TO_MARKET,
                SIGNAL_TABLES_PRIVATE_TO_STRATEGY, JOOQ_ONLY_PERSISTENCE,
                COMMON_NO_BUSINESS, WEB_NO_INTERNAL, WEB_NO_DOMAIN }) {
            rule.check(production);
        }
        for (ArchRule rule : BUSINESS_NO_DIRECT_WALL_CLOCK) {
            rule.check(production);
        }
    }

    @Test
    void directBusinessWallClockCallsAreRejected() {
        JavaClasses fixtures = new ClassFileImporter().importPackages("architecturefixture.time");
        for (ArchRule rule : BUSINESS_NO_DIRECT_WALL_CLOCK) {
            assertRejected(rule, fixtures, "DirectWallClockUse");
        }
    }

    @Test
    void isolatedFixturesProveEachAdditionalRuleRejectsItsViolation() {
        JavaClasses fixtures = new ClassFileImporter().importPackages("architecturefixture.rules");
        assertRejected(DOMAIN_NO_WEB, fixtures, "WebApi");
        assertRejected(DOMAIN_NO_SERVLET, fixtures, "ServletRequest");
        assertRejected(DOMAIN_NO_JOOQ, fixtures, "DSLContext");
        assertRejected(APPLICATION_API_WEB_NO_JOOQ, fixtures, "DSLContext");
        assertRejected(JOOQ_ONLY_PERSISTENCE, fixtures, "DSLContext");
        assertRejected(DOMAIN_NO_INFRASTRUCTURE, fixtures, "TechnicalAdapter");
        assertRejected(COMMON_NO_BUSINESS, fixtures, "PublicContract");
        assertRejected(WEB_NO_INTERNAL, fixtures, "RepositoryAdapter");
        assertRejected(WEB_NO_DOMAIN, fixtures, "DomainType");
    }

    private static void assertRejected(ArchRule rule, JavaClasses classes, String offendingType) {
        var result = rule.evaluate(classes);
        assertTrue(result.hasViolation(), rule.getDescription());
        assertFalse(result.getFailureReport().getDetails().isEmpty());
        assertTrue(result.getFailureReport().toString().contains(offendingType),
                result.getFailureReport().toString());
    }
}
