package com.qsp.strategy.domain.version;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.context.StrategyConfigSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import com.qsp.strategy.domain.signal.ComponentKey;
import com.qsp.strategy.domain.signal.SignalDefinition;
import com.qsp.strategy.domain.signal.SignalComponentEvaluatorRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StrategyVersionModelTest {
    private static final Instant TIME = Instant.parse("2026-01-01T00:00:00Z");
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.HUMAN, "reviewer-1");
    private static final UUID STRATEGY_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID VERSION_A = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID VERSION_B = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID SNAPSHOT_A = UUID.fromString("00000000-0000-0000-0000-000000000004");

    @Test void strategyIdentityStatusAndImmutableValue() {
        assertEquals(List.of("ACTIVE", "DISABLED", "ARCHIVED"),
                Arrays.stream(StrategyStatus.values()).map(Enum::name).toList());
        var strategy = new Strategy(STRATEGY_ID, "Generic Trend", "research", StrategyStatus.ACTIVE,
                Optional.empty(), TIME, TIME);
        assertEquals(STRATEGY_ID, strategy.strategyId());
        assertTrue(strategy.currentChampionVersionId().isEmpty());
        assertEquals(strategy, new Strategy(STRATEGY_ID, "Generic Trend", "research", StrategyStatus.ACTIVE,
                Optional.empty(), TIME, TIME));
        assertNotEquals(strategy, new Strategy(STRATEGY_ID, "Generic Trend", "research", StrategyStatus.ACTIVE,
                Optional.of(VERSION_A), TIME, TIME));
        assertThrows(IllegalArgumentException.class, () -> new Strategy(STRATEGY_ID, " ", "", StrategyStatus.ACTIVE,
                Optional.empty(), TIME, TIME));
        assertThrows(IllegalArgumentException.class, () -> new Strategy(STRATEGY_ID, "name", "",
                StrategyStatus.ACTIVE, Optional.empty(), TIME, TIME.minusSeconds(1)));
    }

    @Test void versionIdentityOrderAndImmutableDefinitions() {
        assertEquals(List.of("DRAFT", "CANDIDATE", "SHADOW", "CHAMPION", "RETIRED"),
                Arrays.stream(StrategyVersionStatus.values()).map(Enum::name).toList());
        assertThrows(IllegalArgumentException.class, () -> new VersionNumber(0));
        assertTrue(new VersionNumber(1).compareTo(new VersionNumber(2)) < 0);
        var requirements = new ArrayList<>(List.of(requirement("trend.slow", 21), requirement("trend.fast", 9)));
        var definition = signal(requirements);
        var version = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1), StrategyVersionStatus.DRAFT,
                requirements, definition, new ExitDefinition.FixedProfit(new BigDecimal("0.01")), SNAPSHOT_A,
                Optional.empty(), Optional.empty(), CREATOR, TIME);
        requirements.clear();
        assertEquals(List.of("trend.fast", "trend.slow"),
                version.indicatorRequirements().stream().map(IndicatorRequirement::alias).toList());
        assertThrows(UnsupportedOperationException.class, () -> version.indicatorRequirements().clear());
        assertThrows(UnsupportedOperationException.class, () -> version.signalDefinition().components().clear());
        assertEquals(version, new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.DRAFT, List.of(requirement("trend.fast", 9), requirement("trend.slow", 21)),
                definition, new ExitDefinition.FixedProfit(new BigDecimal("0.01")), SNAPSHOT_A,
                Optional.empty(), Optional.empty(), CREATOR, TIME));
        var second = new StrategyVersion(VERSION_B, STRATEGY_ID, new VersionNumber(2), StrategyVersionStatus.DRAFT,
                List.of(requirement("trend.fast", 7)), signal(List.of(requirement("trend.fast", 7))),
                new ExitDefinition.SignalAndProfit(new BigDecimal("0.02")), VERSION_B,
                Optional.empty(), Optional.of("git-source-revision"), CREATOR, TIME);
        assertNotEquals(version.strategyVersionId(), second.strategyVersionId());
        assertNotEquals(version.version(), second.version());
        assertNotEquals(version.signalDefinition(), second.signalDefinition());
        assertNotEquals(version.configSnapshotId(), second.configSnapshotId());
        assertEquals(STRATEGY_ID, second.strategyId());
        assertEquals(Optional.of("git-source-revision"), second.codeRevision());
    }

    @Test void lifecycleMatrixHasNoPromotionShortcut() {
        var allowed = List.of("DRAFT:CANDIDATE", "CANDIDATE:SHADOW", "CANDIDATE:RETIRED",
                "SHADOW:CHAMPION", "SHADOW:RETIRED", "CHAMPION:RETIRED");
        for (var from : StrategyVersionStatus.values()) {
            for (var to : StrategyVersionStatus.values()) {
                assertEquals(allowed.contains(from + ":" + to), StrategyVersionTransitions.isAllowed(from, to),
                        from + " -> " + to);
            }
        }
        assertThrows(NullPointerException.class,
                () -> StrategyVersionTransitions.isAllowed(StrategyVersionStatus.DRAFT, null));
    }

    @Test void exitParametersAreTypedAndStructurallyValid() {
        assertEquals(ExitMode.FIXED_PROFIT, new ExitDefinition.FixedProfit(new BigDecimal("0.01")).mode());
        assertEquals(ExitMode.SIGNAL_AND_PROFIT,
                new ExitDefinition.SignalAndProfit(new BigDecimal("0.01")).mode());
        assertEquals(ExitMode.TRAILING_PROFIT,
                new ExitDefinition.TrailingProfit(new BigDecimal("0.03"), new BigDecimal("0.01")).mode());
        var zero = new ExitDefinition.FixedProfit(BigDecimal.ZERO);
        var requirements = List.of(requirement("trend.fast", 9));
        assertThrows(IllegalArgumentException.class, () -> new StrategyVersion(VERSION_A, STRATEGY_ID,
                new VersionNumber(1), StrategyVersionStatus.DRAFT, requirements, signal(requirements),
                zero, SNAPSHOT_A, Optional.empty(), Optional.empty(), CREATOR, TIME));
        assertEquals("v2", new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.DRAFT, requirements, signal(requirements), zero,
                SNAPSHOT_A, Optional.empty(), Optional.empty(), CREATOR, TIME, "v2")
                .definitionSchemaVersion());
        assertThrows(NullPointerException.class, () -> new ExitDefinition.TrailingProfit(null, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> new ExitDefinition.TrailingProfit(BigDecimal.ONE, BigDecimal.ZERO));
    }

    @Test void snapshotHasIndependentIdentityAndUnresolvedHash() {
        assertEquals(List.of("HUMAN", "SYSTEM", "AI_RESEARCH"),
                Arrays.stream(CreatorType.values()).map(Enum::name).toList());
        var snapshot = new StrategyConfigSnapshot(SNAPSHOT_A, VERSION_A, "v1", new StrategyConfig(),
                Optional.empty(), TIME, new CreatorIdentity(CreatorType.AI_RESEARCH, "experiment-1"));
        assertEquals(VERSION_A, snapshot.strategyVersionId());
        assertNotEquals(SNAPSHOT_A, snapshot.strategyVersionId());
        assertTrue(snapshot.configHash().isEmpty());
        assertEquals(new StrategyConfig(), snapshot.config());
        assertThrows(IllegalArgumentException.class, () -> new Sha256Hash("not-a-hash"));
        assertThrows(IllegalArgumentException.class,
                () -> new CreatorIdentity(CreatorType.AI_RESEARCH, " "));
    }

    @Test void legacyTrailingNoOverrideCloneRequiresExplicitV2Definition() {
        var requirements = List.of(requirement("trend.fast", 9));
        var source = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, requirements, signal(requirements),
                new ExitDefinition.TrailingProfit(new BigDecimal("0.03"), new BigDecimal("0.01")),
                SNAPSHOT_A, Optional.of(new Sha256Hash("a".repeat(64))), Optional.empty(),
                CREATOR, TIME, "v1");
        var factory = new StrategyVersionFactory(new StrategyValidator(
                IndicatorCalculatorRegistry.production(), new SignalComponentEvaluatorRegistry(List.of())));
        var rejected = assertThrows(IllegalArgumentException.class,
                () -> factory.cloneToDraft(source, VERSION_B, new VersionNumber(2),
                        UUID.randomUUID(), CREATOR, TIME.plusSeconds(1)));
        assertEquals("LEGACY_TRAILING_V2_DEFINITION_REQUIRED", rejected.getMessage());
        assertEquals(LegacyTrailingV2DefinitionRequiredException.CODE,
                assertInstanceOf(LegacyTrailingV2DefinitionRequiredException.class, rejected).code());
        assertEquals("v1", source.definitionSchemaVersion());
        assertInstanceOf(ExitDefinition.TrailingProfit.class, source.exitDefinition());
    }

    @Test void explicitLegacyTrailingCloneUsesOnlyCallerSuppliedV2Fields() {
        var requirements = List.of(requirement("trend.fast", 9));
        var source = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, requirements, signal(requirements),
                new ExitDefinition.TrailingProfit(new BigDecimal("0.03"), new BigDecimal("0.01")),
                SNAPSHOT_A, Optional.of(new Sha256Hash("a".repeat(64))),
                Optional.of("frozen-code"), CREATOR, TIME, "v1");
        var factory = new StrategyVersionFactory(new StrategyValidator(
                IndicatorCalculatorRegistry.production(), new SignalComponentEvaluatorRegistry(List.of())));
        var exit = new ExitDefinition.TrailingProfitV2(new BigDecimal("0.04"),
                new BigDecimal("0.015"), new BigDecimal("0.02"), true);
        UUID newSnapshot = UUID.randomUUID();
        var clone = factory.cloneLegacyTrailingToDraft(source, VERSION_B, new VersionNumber(2),
                newSnapshot, CREATOR, TIME.plusSeconds(1), exit);
        assertEquals(StrategyVersionStatus.DRAFT, clone.status());
        assertEquals("v2", clone.definitionSchemaVersion());
        assertEquals(exit, clone.exitDefinition());
        assertNotEquals(((ExitDefinition.TrailingProfit) source.exitDefinition()).activationRate(),
                exit.activationProfitRate());
        assertNotEquals(((ExitDefinition.TrailingProfit) source.exitDefinition()).drawdownRate(),
                exit.trailingDrawdownRate());
        assertEquals(source.indicatorRequirements(), clone.indicatorRequirements());
        assertEquals(source.signalDefinition(), clone.signalDefinition());
        assertEquals(source.codeRevision(), clone.codeRevision());
        assertEquals(newSnapshot, clone.configSnapshotId());
        assertTrue(clone.definitionHash().isEmpty());
        assertEquals(StrategyVersionStatus.CANDIDATE, source.status());
        assertThrows(NullPointerException.class, () -> factory.cloneLegacyTrailingToDraft(source, VERSION_B,
                new VersionNumber(2), newSnapshot, CREATOR, TIME, null));
        assertThrows(IllegalArgumentException.class, () -> factory.cloneLegacyTrailingToDraft(source,
                VERSION_A, new VersionNumber(2), newSnapshot, CREATOR, TIME, exit));
        assertThrows(IllegalArgumentException.class, () -> factory.cloneLegacyTrailingToDraft(source,
                VERSION_B, new VersionNumber(1), newSnapshot, CREATOR, TIME, exit));
        assertThrows(IllegalArgumentException.class, () -> factory.cloneLegacyTrailingToDraft(source,
                VERSION_B, new VersionNumber(2), SNAPSHOT_A, CREATOR, TIME, exit));
        var invalidSource = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.DRAFT, requirements, signal(requirements), source.exitDefinition(),
                SNAPSHOT_A, Optional.empty(), Optional.empty(), CREATOR, TIME, "v1");
        assertThrows(IllegalArgumentException.class, () -> factory.cloneLegacyTrailingToDraft(invalidSource,
                VERSION_B, new VersionNumber(2), newSnapshot, CREATOR, TIME, exit));
        var v2Source = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, requirements, signal(requirements), exit,
                SNAPSHOT_A, Optional.of(new Sha256Hash("a".repeat(64))), Optional.empty(),
                CREATOR, TIME, "v2");
        assertThrows(IllegalArgumentException.class, () -> factory.cloneLegacyTrailingToDraft(v2Source,
                VERSION_B, new VersionNumber(2), newSnapshot, CREATOR, TIME, exit));
        assertEquals(exit, factory.cloneToDraft(v2Source, VERSION_B, new VersionNumber(2),
                newSnapshot, CREATOR, TIME).exitDefinition());
    }

    @Test void ordinaryFixedSignalAndV2TrailingClonesKeepTheirExitDefinitions() {
        var requirements = List.of(requirement("trend.fast", 9));
        var factory = new StrategyVersionFactory(new StrategyValidator(
                IndicatorCalculatorRegistry.production(), new SignalComponentEvaluatorRegistry(List.of())));
        for (var exit : List.<ExitDefinition>of(
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                new ExitDefinition.SignalAndProfit(new BigDecimal("0.02")),
                new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO, new BigDecimal("0.01"),
                        BigDecimal.ZERO, false))) {
            for (String schema : List.of("v1", "v2")) {
                if (schema.equals("v1") && exit instanceof ExitDefinition.TrailingProfitV2) continue;
                var source = new StrategyVersion(VERSION_A, STRATEGY_ID, new VersionNumber(1),
                        StrategyVersionStatus.CANDIDATE, requirements, signal(requirements), exit,
                        SNAPSHOT_A, Optional.of(new Sha256Hash("a".repeat(64))), Optional.empty(),
                        CREATOR, TIME, schema);
                var clone = factory.cloneToDraft(source, VERSION_B, new VersionNumber(2),
                        UUID.randomUUID(), CREATOR, TIME.plusSeconds(1));
                assertEquals("v2", clone.definitionSchemaVersion());
                assertEquals(exit, clone.exitDefinition());
            }
        }
        assertThrows(NullPointerException.class, () -> new ExitDefinition.TrailingProfitV2(
                null, new BigDecimal("0.01"), BigDecimal.ZERO, false));
        assertThrows(NullPointerException.class, () -> new ExitDefinition.TrailingProfitV2(
                BigDecimal.ZERO, new BigDecimal("0.01"), null, false));
        assertThrows(IllegalArgumentException.class, () -> new ExitDefinition.TrailingProfitV2(
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false));
    }

    private static IndicatorRequirement requirement(String alias, int period) {
        return new IndicatorRequirement(alias, IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(period)), "v1"), true);
    }

    private static SignalDefinition signal(List<IndicatorRequirement> requirements) {
        var alias = requirements.get(0).alias();
        return new SignalDefinition("v1", requirements,
                List.of(new ComponentDefinition(new ComponentKey("trend"), "test.rule.v1", BigDecimal.ONE,
                        List.of(alias))), new BigDecimal("0.5"), new BigDecimal("-0.5"));
    }
}
