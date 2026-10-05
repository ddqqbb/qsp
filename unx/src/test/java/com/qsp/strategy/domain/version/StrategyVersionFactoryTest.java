package com.qsp.strategy.domain.version;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import com.qsp.strategy.domain.signal.ComponentKey;
import com.qsp.strategy.domain.signal.SignalComponentEvaluator;
import com.qsp.strategy.domain.signal.SignalComponentEvaluatorRegistry;
import com.qsp.strategy.domain.signal.SignalContext;
import com.qsp.strategy.domain.signal.SignalScore;
import com.qsp.strategy.domain.signal.IndicatorReference;
import com.qsp.strategy.domain.signal.SignalDefinition;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StrategyVersionFactoryTest {
    private static final Instant NOW = Instant.parse("2026-10-05T00:00:00Z");
    private static final UUID STRATEGY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.HUMAN, "owner");

    private static StrategyVersionFactory factory() {
        SignalComponentEvaluator evaluator = new SignalComponentEvaluator() {
            @Override public String evaluatorId() { return "test.rule.v1"; }
            @Override public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> indicators) { return new SignalScore(BigDecimal.ZERO); }
        };
        return new StrategyVersionFactory(new StrategyValidator(IndicatorCalculatorRegistry.production(),
                new SignalComponentEvaluatorRegistry(List.of(evaluator))));
    }

    private static IndicatorRequirement indicator(String alias, int period) {
        return new IndicatorRequirement(alias, IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(period),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
    }

    private static SignalDefinition signal(IndicatorRequirement requirement) {
        return new SignalDefinition("v1", List.of(requirement),
                List.of(new ComponentDefinition(new ComponentKey("trend"), "test.rule.v1",
                        BigDecimal.ONE, List.of(requirement.alias()))),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
    }

    private static StrategyVersion draft(IndicatorRequirement requirement) {
        return factory().draft(UUID.randomUUID(), STRATEGY, new VersionNumber(1), List.of(requirement),
                signal(requirement), new ExitDefinition.FixedProfit(new BigDecimal("0.0100")),
                UUID.randomUUID(), Optional.of("source-1"), CREATOR, NOW);
    }

    @Test void validDraftFreezesAndClonesWithoutCopyingAuthority() {
        var source = draft(indicator("trend.fast", 9));
        var result = factory().freeze(source, new StrategyConfig(), NOW);
        assertTrue(result.validation().valid());
        var frozen = result.version().orElseThrow();
        assertEquals(StrategyVersionStatus.CANDIDATE, frozen.status());
        assertTrue(frozen.definitionHash().isPresent());
        assertTrue(result.snapshot().orElseThrow().configHash().isPresent());
        assertEquals(StrategyVersionStatus.DRAFT, source.status());
        assertThrows(IllegalStateException.class, () -> factory().replaceDraft(frozen,
                frozen.indicatorRequirements(), frozen.signalDefinition(), frozen.exitDefinition(), Optional.empty()));
        var cloned = factory().cloneToDraft(frozen, UUID.randomUUID(), new VersionNumber(2),
                UUID.randomUUID(), CREATOR, NOW.plusSeconds(1));
        assertEquals(StrategyVersionStatus.DRAFT, cloned.status());
        assertTrue(cloned.definitionHash().isEmpty());
        assertNotEquals(frozen.strategyVersionId(), cloned.strategyVersionId());
        assertEquals(frozen.indicatorRequirements(), cloned.indicatorRequirements());
        for (var status : List.of(StrategyVersionStatus.SHADOW, StrategyVersionStatus.CHAMPION)) {
            var later = new StrategyVersion(frozen.strategyVersionId(), frozen.strategyId(), frozen.version(),
                    status, frozen.indicatorRequirements(), frozen.signalDefinition(), frozen.exitDefinition(),
                    frozen.configSnapshotId(), frozen.definitionHash(), frozen.codeRevision(),
                    frozen.createdBy(), frozen.createdAt());
            var laterClone = factory().cloneToDraft(later, UUID.randomUUID(), new VersionNumber(3),
                    UUID.randomUUID(), CREATOR, NOW.plusSeconds(2));
            assertEquals(StrategyVersionStatus.DRAFT, laterClone.status());
            assertTrue(laterClone.definitionHash().isEmpty());
            assertThrows(IllegalStateException.class, () -> factory().replaceDraft(later,
                    later.indicatorRequirements(), later.signalDefinition(), later.exitDefinition(), Optional.empty()));
        }
    }

    @Test void independentErrorsAreOrderedAndDoNotFreeze() {
        var first = indicator("trend.fast", -1);
        var mismatched = indicator("trend.fast", 9);
        var source = factory().draft(UUID.randomUUID(), STRATEGY, new VersionNumber(1),
                List.of(first, first), signal(mismatched),
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")), UUID.randomUUID(),
                Optional.empty(), CREATOR, NOW);
        var result = factory().freeze(source, new StrategyConfig(), NOW);
        assertFalse(result.validation().valid());
        assertTrue(result.version().isEmpty());
        assertTrue(result.snapshot().isEmpty());
        assertEquals(result.validation().errors().stream().sorted().toList(), result.validation().errors());
        assertTrue(result.validation().errors().stream().anyMatch(e -> e.code().equals("DUPLICATE_INDICATOR_ALIAS")));
        assertTrue(result.validation().errors().stream().anyMatch(e -> e.code().equals("INVALID_INDICATOR_PARAMETERS")));
        assertTrue(result.validation().errors().stream().anyMatch(e -> e.code().equals("UNKNOWN_INDICATOR_ALIAS")));
    }

    @Test void unavailableCalculatorAndEvaluatorAreExplicit() {
        var source = draft(indicator("trend.fast", 9));
        var validator = new StrategyValidator(new IndicatorCalculatorRegistry(List.of()),
                new SignalComponentEvaluatorRegistry(List.of()));
        var result = validator.validate(source, new StrategyConfig());
        assertEquals(List.of("UNSUPPORTED_CALCULATOR", "UNSUPPORTED_SIGNAL_EVALUATOR"),
                result.errors().stream().map(StrategyValidationError::code).toList());
    }

    @Test void arbitraryTokenMaterialCannotEnterCanonicalDefinition() {
        var requirement = new IndicatorRequirement("trend.fast", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(9),
                        "priceField", new IndicatorParameterValue.TokenValue("ARBITRARY_TOKEN")), "v1"), true);
        var source = draft(requirement);
        assertThrows(IllegalArgumentException.class,
                () -> StrategyCanonicalJson.definition(source, new StrategyConfig()));
    }

    @Test void canonicalHashesIgnoreMetadataAndDecimalScaleButTrackDefinition() {
        var original = draft(indicator("trend.fast", 9));
        var scaleVariant = factory().replaceDraft(original, original.indicatorRequirements(),
                original.signalDefinition(), new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                Optional.of("source-2"));
        assertEquals(StrategyCanonicalJson.definition(original, new StrategyConfig()),
                StrategyCanonicalJson.definition(scaleVariant, new StrategyConfig()));
        assertEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(original, new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(scaleVariant, new StrategyConfig())));
        var altered = factory().replaceDraft(original, List.of(indicator("trend.fast", 10)),
                signal(indicator("trend.fast", 10)), original.exitDefinition(), Optional.empty());
        assertNotEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(original, new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(altered, new StrategyConfig())));
        var thresholdChanged = factory().replaceDraft(original, original.indicatorRequirements(),
                new SignalDefinition("v1", original.signalDefinition().indicatorRequirements(),
                        original.signalDefinition().components(), new BigDecimal("0.6"),
                        original.signalDefinition().redThreshold()), original.exitDefinition(), Optional.empty());
        assertNotEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(original, new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(thresholdChanged, new StrategyConfig())));
        var exitChanged = factory().replaceDraft(original, original.indicatorRequirements(),
                original.signalDefinition(), new ExitDefinition.FixedProfit(new BigDecimal("0.02")), Optional.empty());
        assertNotEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(original, new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(exitChanged, new StrategyConfig())));
        var anotherIdentity = factory().draft(UUID.randomUUID(), STRATEGY, new VersionNumber(4),
                original.indicatorRequirements(), original.signalDefinition(), original.exitDefinition(),
                UUID.randomUUID(), Optional.of("different-source"),
                new CreatorIdentity(CreatorType.AI_RESEARCH, "research"), NOW.plusSeconds(8));
        assertEquals(StrategyCanonicalJson.definition(original, new StrategyConfig()),
                StrategyCanonicalJson.definition(anotherIdentity, new StrategyConfig()));
        assertEquals("207ce9d03d3641d81991c5c959a963786da4bfd133298fa00e67e0cd29809939",
                StrategyCanonicalJson.hash(StrategyCanonicalJson.config("v1", new StrategyConfig())).hex());
        assertNotEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.config("v1", new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.config("v2", new StrategyConfig())));
    }

    @Test void changingWeightsChangesDefinitionHashWithoutDependingOnComponentOrder() {
        var requirement = indicator("trend.fast", 9);
        var a = new ComponentDefinition(new ComponentKey("a"), "test.rule.v1",
                new BigDecimal("0.4"), List.of(requirement.alias()));
        var b = new ComponentDefinition(new ComponentKey("b"), "test.rule.v1",
                new BigDecimal("0.6"), List.of(requirement.alias()));
        var forward = new SignalDefinition("v1", List.of(requirement), List.of(a, b),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        var reverse = new SignalDefinition("v1", List.of(requirement), List.of(b, a),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        var source = draft(requirement);
        var first = factory().replaceDraft(source, source.indicatorRequirements(), forward,
                source.exitDefinition(), Optional.empty());
        var reordered = factory().replaceDraft(source, source.indicatorRequirements(), reverse,
                source.exitDefinition(), Optional.empty());
        assertEquals(StrategyCanonicalJson.definition(first, new StrategyConfig()),
                StrategyCanonicalJson.definition(reordered, new StrategyConfig()));
        var changed = new SignalDefinition("v1", List.of(requirement), List.of(
                new ComponentDefinition(new ComponentKey("a"), "test.rule.v1", new BigDecimal("0.5"),
                        List.of(requirement.alias())),
                new ComponentDefinition(new ComponentKey("b"), "test.rule.v1", new BigDecimal("0.5"),
                        List.of(requirement.alias()))), new BigDecimal("0.5"), new BigDecimal("-0.5"));
        var changedVersion = factory().replaceDraft(source, source.indicatorRequirements(), changed,
                source.exitDefinition(), Optional.empty());
        assertNotEquals(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(first, new StrategyConfig())),
                StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(changedVersion, new StrategyConfig())));
    }
}
