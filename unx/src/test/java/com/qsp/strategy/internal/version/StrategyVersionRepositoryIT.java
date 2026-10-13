package com.qsp.strategy.internal.version;

import static com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyConfigSnapshot.STRATEGY_CONFIG_SNAPSHOT;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyVersion.STRATEGY_VERSION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.StrategyVersionUseCase;
import com.qsp.strategy.application.StrategyExitDefinitionQuery;
import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import com.qsp.strategy.domain.signal.ComponentKey;
import com.qsp.strategy.domain.signal.IndicatorReference;
import com.qsp.strategy.domain.signal.SignalComponentEvaluator;
import com.qsp.strategy.domain.signal.SignalComponentEvaluatorRegistry;
import com.qsp.strategy.domain.signal.SignalContext;
import com.qsp.strategy.domain.signal.SignalDefinition;
import com.qsp.strategy.domain.signal.SignalScore;
import com.qsp.strategy.domain.version.CreatorIdentity;
import com.qsp.strategy.domain.version.CreatorType;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.Strategy;
import com.qsp.strategy.domain.version.StrategyStatus;
import com.qsp.strategy.domain.version.StrategyValidator;
import com.qsp.strategy.domain.version.StrategyVersionFactory;
import com.qsp.strategy.domain.version.StrategyVersion;
import com.qsp.strategy.domain.version.VersionNumber;
import com.qsp.strategy.domain.version.StrategyCanonicalJson;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import com.qsp.strategy.support.StrategyFixture;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.HexFormat;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.exception.DataAccessException;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

class StrategyVersionRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant NOW = Instant.parse("2026-10-05T00:00:00Z");
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.HUMAN, "operator");

    @Test void legacyTrailingNoOverrideCloneFailsBeforeAnyPostgreSqlWrite() throws Exception {
        var source = postgresDataSource();
        var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
        var repository = new JooqStrategyVersionRepository(dsl);
        var useCase = new StrategyVersionUseCase(repository, factory(), () -> NOW,
                new DataSourceTransactionManager(source));
        UUID strategyId = UUID.randomUUID();
        useCase.createStrategy(StrategyFixture.active(strategyId, "Legacy trailing", NOW));
        var indicator = new IndicatorRequirement("trend.fast", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(9),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
        var signal = new SignalDefinition("v1", List.of(indicator), List.of(new ComponentDefinition(
                new ComponentKey("trend"), "test.rule.v1", BigDecimal.ONE, List.of("trend.fast"))),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        var legacy = new StrategyVersion(UUID.randomUUID(), strategyId, new VersionNumber(1),
                StrategyVersionStatus.DRAFT, List.of(indicator), signal,
                new ExitDefinition.TrailingProfit(new BigDecimal("0.03"), new BigDecimal("0.01")),
                UUID.randomUUID(), Optional.empty(), Optional.of("legacy-revision"), CREATOR, NOW, "v1");
        repository.insertDraft(legacy, new StrategyConfig());
        assertTrue(useCase.freezeCandidate(legacy.strategyVersionId()).validation().valid());
        var frozen = repository.loadVersion(legacy.strategyVersionId());
        var originalSnapshot = repository.findSnapshot(legacy.strategyVersionId()).orElseThrow();
        String originalJson = dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(legacy.strategyVersionId()))
                .fetchOne(STRATEGY_VERSION.DEFINITION_JSON).data();
        UUID cloneId = UUID.randomUUID();
        var error = assertThrows(IllegalArgumentException.class, () -> useCase.cloneToDraft(
                frozen.strategyVersionId(), cloneId, UUID.randomUUID(), CREATOR));
        assertEquals("LEGACY_TRAILING_V2_DEFINITION_REQUIRED", error.getMessage());
        assertTrue(repository.findVersion(cloneId).isEmpty());
        assertEquals(1, dsl.fetchCount(STRATEGY_VERSION, STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)));
        assertEquals(1, dsl.fetchCount(STRATEGY_CONFIG_SNAPSHOT,
                STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID.eq(frozen.strategyVersionId())));
        assertEquals(frozen, repository.loadVersion(frozen.strategyVersionId()));
        assertEquals(originalJson, dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(frozen.strategyVersionId()))
                .fetchOne(STRATEGY_VERSION.DEFINITION_JSON).data());

        var supplied = new ExitDefinition.TrailingProfitV2(new BigDecimal("0.04"),
                new BigDecimal("0.015"), new BigDecimal("0.02"), true);
        UUID newSnapshotId = UUID.randomUUID();
        var draft = useCase.cloneLegacyTrailingToDraft(frozen.strategyVersionId(), cloneId,
                newSnapshotId, CREATOR, supplied);
        assertEquals(StrategyVersionStatus.DRAFT, draft.status());
        assertEquals("v2", draft.definitionSchemaVersion());
        assertEquals(2, draft.version().value());
        assertEquals(newSnapshotId, draft.configSnapshotId());
        assertEquals(supplied, draft.exitDefinition());
        assertEquals(frozen.indicatorRequirements(), draft.indicatorRequirements());
        assertEquals(frozen.signalDefinition(), draft.signalDefinition());
        assertEquals(frozen.codeRevision(), draft.codeRevision());
        assertEquals(new StrategyConfig(), repository.loadConfig(draft.strategyVersionId()));
        assertTrue(repository.findSnapshot(draft.strategyVersionId()).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> useCase.cloneLegacyTrailingToDraft(
                draft.strategyVersionId(), UUID.randomUUID(), UUID.randomUUID(), CREATOR, supplied));
        String draftJson = dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(draft.strategyVersionId()))
                .fetchOne(STRATEGY_VERSION.DEFINITION_JSON).data();
        assertEquals("v2", StrategyDefinitionJson.parse(draftJson).schemaVersion());
        assertEquals(supplied, StrategyDefinitionJson.parse(draftJson).exit());
        assertFalse(draftJson.contains("\"activationRate\""));
        assertFalse(draftJson.contains("\"drawdownRate\""));

        var editedExit = new ExitDefinition.TrailingProfitV2(new BigDecimal("0.05"),
                new BigDecimal("0.02"), new BigDecimal("0.025"), false);
        var edited = useCase.editDraft(draft.strategyVersionId(), draft.indicatorRequirements(),
                draft.signalDefinition(), editedExit, new StrategyConfig(), draft.codeRevision());
        assertEquals(editedExit, repository.loadVersion(edited.strategyVersionId()).exitDefinition());
        var newFreeze = useCase.freezeCandidate(edited.strategyVersionId());
        assertTrue(newFreeze.validation().valid(), () -> newFreeze.validation().errors().toString());
        var newRepository = new JooqStrategyVersionRepository(dsl);
        var newFrozen = newRepository.loadVersion(edited.strategyVersionId());
        assertEquals(StrategyVersionStatus.CANDIDATE, newFrozen.status());
        assertEquals(editedExit, newFrozen.exitDefinition());
        assertEquals(newFreeze.version().orElseThrow(), newFrozen);
        assertEquals(newFreeze.snapshot().orElseThrow(),
                newRepository.findSnapshot(newFrozen.strategyVersionId()).orElseThrow());
        String storedJson = dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(newFrozen.strategyVersionId()))
                .fetchOne(STRATEGY_VERSION.DEFINITION_JSON).data();
        assertEquals(editedExit, StrategyDefinitionJson.parse(storedJson).exit());
        String fullJson = StrategyCanonicalJson.definition(newFrozen, new StrategyConfig());
        String completeHash;
        try {
            completeHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(fullJson.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
        assertEquals(completeHash, newFrozen.definitionHash().orElseThrow().hex());
        assertEquals(frozen, newRepository.loadVersion(frozen.strategyVersionId()));
        assertEquals(originalSnapshot, newRepository.findSnapshot(frozen.strategyVersionId()).orElseThrow());
        assertEquals(originalJson, dsl.select(STRATEGY_VERSION.DEFINITION_JSON).from(STRATEGY_VERSION)
                .where(STRATEGY_VERSION.ID.eq(frozen.strategyVersionId()))
                .fetchOne(STRATEGY_VERSION.DEFINITION_JSON).data());
        assertEquals(2, dsl.fetchCount(STRATEGY_VERSION, STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)));
        assertEquals(2, dsl.fetchCount(STRATEGY_CONFIG_SNAPSHOT,
                STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID.in(frozen.strategyVersionId(),
                        newFrozen.strategyVersionId())));

        assertThrows(NullPointerException.class, () -> useCase.cloneLegacyTrailingToDraft(
                frozen.strategyVersionId(), UUID.randomUUID(), UUID.randomUUID(), CREATOR, null));
        assertThrows(IllegalArgumentException.class, () -> useCase.cloneLegacyTrailingToDraft(
                draft.strategyVersionId(), UUID.randomUUID(), UUID.randomUUID(), CREATOR, supplied));
        assertThrows(IllegalArgumentException.class, () -> useCase.cloneLegacyTrailingToDraft(
                frozen.strategyVersionId(), frozen.strategyVersionId(), UUID.randomUUID(), CREATOR, supplied));
        assertThrows(IllegalArgumentException.class, () -> useCase.cloneLegacyTrailingToDraft(
                frozen.strategyVersionId(), UUID.randomUUID(), frozen.configSnapshotId(), CREATOR, supplied));
        assertThrows(NullPointerException.class, () -> useCase.cloneLegacyTrailingToDraft(
                frozen.strategyVersionId(), UUID.randomUUID(), UUID.randomUUID(), null, supplied));
        assertThrows(DataAccessException.class, () -> useCase.cloneLegacyTrailingToDraft(
                frozen.strategyVersionId(), cloneId, UUID.randomUUID(), CREATOR, supplied));
        assertEquals(2, dsl.fetchCount(STRATEGY_VERSION, STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)));

        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var a = workers.submit(() -> {
                start.await();
                return useCase.cloneLegacyTrailingToDraft(frozen.strategyVersionId(), UUID.randomUUID(),
                        UUID.randomUUID(), CREATOR, supplied);
            });
            var b = workers.submit(() -> {
                start.await();
                return useCase.cloneLegacyTrailingToDraft(frozen.strategyVersionId(), UUID.randomUUID(),
                        UUID.randomUUID(), CREATOR, supplied);
            });
            start.countDown();
            assertEquals(java.util.Set.of(3, 4), java.util.Set.of(
                    a.get().version().value(), b.get().version().value()));
        }
        assertEquals(4, dsl.fetchCount(STRATEGY_VERSION, STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)));
        assertEquals(frozen, new JooqStrategyVersionRepository(dsl).loadVersion(frozen.strategyVersionId()));
    }

    @Test void postgresFreezeCloneLifecycleAndConcurrentChampion() throws Exception {
        {
            var source = postgresDataSource();
            assertEquals(23, postgresMigrationsExecuted());
            var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
            var repository = new JooqStrategyVersionRepository(dsl);
            QspClock clock = () -> NOW;
            var useCase = new StrategyVersionUseCase(repository, factory(), clock,
                    new DataSourceTransactionManager(source));
            var strategyId = UUID.fromString("00000000-0000-0000-0000-0000000000b1");
            useCase.createStrategy(StrategyFixture.active(strategyId, "Trend", NOW));
            var first = create(useCase, strategyId, 9);
            var exitDefinitions = new StrategyExitDefinitionQuery(repository);
            assertTrue(exitDefinitions.referenceForFrozenVersion(UUID.randomUUID()).isEmpty());
            assertTrue(exitDefinitions.referenceForFrozenVersion(first.strategyVersionId()).isEmpty());
            assertEquals(first, repository.loadVersion(first.strategyVersionId()));
            assertEquals(1, first.version().value());
            assertThrows(IllegalStateException.class, () -> useCase.resolveFrozen(first.strategyVersionId()));
            assertThrows(DataAccessException.class, () -> dsl.insertInto(STRATEGY_VERSION)
                    .set(STRATEGY_VERSION.ID, UUID.randomUUID())
                    .set(STRATEGY_VERSION.STRATEGY_ID, strategyId)
                    .set(STRATEGY_VERSION.VERSION_NUMBER, first.version().value())
                    .set(STRATEGY_VERSION.STATUS, "DRAFT")
                    .set(STRATEGY_VERSION.DEFINITION_JSON, dsl.select(STRATEGY_VERSION.DEFINITION_JSON)
                            .from(STRATEGY_VERSION).where(STRATEGY_VERSION.ID.eq(first.strategyVersionId()))
                            .fetchOne(STRATEGY_VERSION.DEFINITION_JSON))
                    .set(STRATEGY_VERSION.DRAFT_SNAPSHOT_ID, UUID.randomUUID())
                    .set(STRATEGY_VERSION.CREATOR_TYPE, "HUMAN")
                    .set(STRATEGY_VERSION.CREATOR_ID, "operator")
                    .set(STRATEGY_VERSION.CREATED_AT, java.time.OffsetDateTime.parse("2026-10-05T00:00:00Z"))
                    .execute());
            assertTrue(repository.findSnapshot(first.strategyVersionId()).isEmpty());
            var invalid = createInvalid(useCase, strategyId);
            var rejected = useCase.freezeCandidate(invalid.strategyVersionId());
            assertFalse(rejected.validation().valid());
            assertEquals(StrategyVersionStatus.DRAFT, repository.loadVersion(invalid.strategyVersionId()).status());
            assertTrue(repository.findSnapshot(invalid.strategyVersionId()).isEmpty());
            assertNull(dsl.select(STRATEGY_VERSION.DEFINITION_HASH).from(STRATEGY_VERSION)
                    .where(STRATEGY_VERSION.ID.eq(invalid.strategyVersionId()))
                    .fetchOne(STRATEGY_VERSION.DEFINITION_HASH));
            var frozen = useCase.freezeCandidate(first.strategyVersionId());
            assertTrue(frozen.validation().valid(), () -> frozen.validation().errors().toString());
            assertEquals(Optional.of("strategy-version:" + first.strategyVersionId() + ":"
                    + frozen.version().orElseThrow().definitionHash().orElseThrow().hex()),
                    exitDefinitions.referenceForFrozenVersion(first.strategyVersionId()));
            assertEquals(StrategyVersionStatus.CANDIDATE, repository.loadVersion(first.strategyVersionId()).status());
            assertEquals(frozen.snapshot().orElseThrow(), repository.findSnapshot(first.strategyVersionId()).orElseThrow());
            assertEquals(frozen.snapshot().orElseThrow(), useCase.resolveFrozen(first.strategyVersionId()).snapshot());
            assertThrows(DataAccessException.class, () -> dsl.update(STRATEGY_VERSION)
                    .set(STRATEGY_VERSION.DEFINITION_HASH, "0".repeat(64))
                    .where(STRATEGY_VERSION.ID.eq(first.strategyVersionId())).execute());
            assertThrows(DataAccessException.class, () -> dsl.update(STRATEGY_CONFIG_SNAPSHOT)
                    .set(STRATEGY_CONFIG_SNAPSHOT.CONFIG_HASH, "0".repeat(64))
                    .where(STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID.eq(first.strategyVersionId())).execute());
            assertThrows(DataAccessException.class, () -> dsl.deleteFrom(STRATEGY_VERSION)
                    .where(STRATEGY_VERSION.ID.eq(first.strategyVersionId())).execute());
            assertThrows(IllegalStateException.class, () -> useCase.editDraft(first.strategyVersionId(),
                    first.indicatorRequirements(), first.signalDefinition(), first.exitDefinition(),
                    new StrategyConfig(), Optional.empty()));
            assertThrows(IllegalStateException.class, () -> useCase.promoteAuthorizedShadow(first.strategyVersionId(), 0));
            var clone = useCase.cloneToDraft(first.strategyVersionId(), UUID.randomUUID(), UUID.randomUUID(), CREATOR);
            assertEquals(StrategyVersionStatus.DRAFT, clone.status());
            assertEquals(StrategyVersionStatus.CANDIDATE, repository.loadVersion(first.strategyVersionId()).status());
            assertNotEquals(first.strategyVersionId(), clone.strategyVersionId());
            assertEquals(first.indicatorRequirements(), clone.indicatorRequirements());
            useCase.enterShadow(first.strategyVersionId());
            assertEquals(StrategyVersionStatus.SHADOW, repository.loadVersion(first.strategyVersionId()).status());

            var second = create(useCase, strategyId, 11);
            useCase.freezeCandidate(second.strategyVersionId());
            useCase.enterShadow(second.strategyVersionId());
            var start = new CountDownLatch(1);
            try (var workers = Executors.newFixedThreadPool(2)) {
                var a = workers.submit(() -> { start.await(); useCase.promoteAuthorizedShadow(first.strategyVersionId(), 0); return true; });
                var b = workers.submit(() -> { start.await(); useCase.promoteAuthorizedShadow(second.strategyVersionId(), 0); return true; });
                start.countDown();
                int winners = 0;
                for (var result : List.of(a, b)) {
                    try { if (result.get()) winners++; }
                    catch (java.util.concurrent.ExecutionException expectedConflict) {
                        assertInstanceOf(IllegalStateException.class, expectedConflict.getCause());
                    }
                }
                assertEquals(1, winners);
            }
            var champion = repository.currentChampion(strategyId).orElseThrow();
            assertEquals(champion.strategyVersionId(),
                    repository.findStrategy(strategyId).orElseThrow().currentChampionVersionId().orElseThrow());
            assertEquals(1, dsl.fetchCount(STRATEGY_VERSION,
                    STRATEGY_VERSION.STRATEGY_ID.eq(strategyId)
                            .and(STRATEGY_VERSION.STATUS.eq("CHAMPION"))));
            assertEquals(1L, dsl.select(STRATEGY.ROW_VERSION).from(STRATEGY)
                    .where(STRATEGY.ID.eq(strategyId)).fetchOne(STRATEGY.ROW_VERSION));
            assertEquals(1, dsl.fetchCount(STRATEGY_CONFIG_SNAPSHOT,
                    STRATEGY_CONFIG_SNAPSHOT.STRATEGY_VERSION_ID.eq(first.strategyVersionId())));
            var loser = champion.strategyVersionId().equals(first.strategyVersionId()) ? second : first;
            useCase.promoteAuthorizedShadow(loser.strategyVersionId(), 1);
            assertEquals(StrategyVersionStatus.RETIRED,
                    repository.loadVersion(champion.strategyVersionId()).status());
            champion = repository.currentChampion(strategyId).orElseThrow();
            assertEquals(loser.strategyVersionId(), champion.strategyVersionId());
            useCase.retire(champion.strategyVersionId());
            assertTrue(repository.currentChampion(strategyId).isEmpty());
            assertTrue(repository.findStrategy(strategyId).orElseThrow().currentChampionVersionId().isEmpty());
        }
    }

    private static StrategyVersionFactory factory() {
        SignalComponentEvaluator evaluator = new SignalComponentEvaluator() {
            @Override public String evaluatorId() { return "test.rule.v1"; }
            @Override public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> indicators) { return new SignalScore(BigDecimal.ZERO); }
        };
        return new StrategyVersionFactory(new StrategyValidator(IndicatorCalculatorRegistry.production(),
                new SignalComponentEvaluatorRegistry(List.of(evaluator))));
    }

    private static com.qsp.strategy.domain.version.StrategyVersion create(StrategyVersionUseCase useCase,
            UUID strategyId, int period) {
        var indicator = new IndicatorRequirement("trend.fast", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(period),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
        var signal = new SignalDefinition("v1", List.of(indicator), List.of(new ComponentDefinition(
                new ComponentKey("trend"), "test.rule.v1", BigDecimal.ONE, List.of("trend.fast"))),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        return useCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(), List.of(indicator),
                signal, new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                new StrategyConfig(), Optional.empty(), CREATOR);
    }

    private static com.qsp.strategy.domain.version.StrategyVersion createInvalid(StrategyVersionUseCase useCase,
            UUID strategyId) {
        var indicator = new IndicatorRequirement("trend.fast", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(-1),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
        var signal = new SignalDefinition("v1", List.of(indicator), List.of(new ComponentDefinition(
                new ComponentKey("trend"), "test.rule.v1", BigDecimal.ONE, List.of("trend.fast"))),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        return useCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(), List.of(indicator), signal,
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")), new StrategyConfig(), Optional.empty(), CREATOR);
    }
}
