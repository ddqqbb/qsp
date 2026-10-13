package com.qsp.strategy.internal.version;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import com.qsp.strategy.domain.signal.ComponentKey;
import com.qsp.strategy.domain.signal.SignalDefinition;
import com.qsp.strategy.domain.version.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StrategyDefinitionV2Test {
    private static final SignalDefinition SIGNAL = new SignalDefinition("v1", List.of(),
            List.of(new ComponentDefinition(new ComponentKey("rule"), "fixture.v1",
                    BigDecimal.ONE, List.of())), new BigDecimal("0.5"), new BigDecimal("-0.5"));
    private static final String PREFIX = "{\"config\":{\"config\":{},\"schemaVersion\":\"v1\"},\"exitDefinition\":";
    private static final String SUFFIX = ",\"indicatorRequirements\":[],\"schemaVersion\":\"v2\","
            + "\"signalDefinition\":{\"components\":[{\"evaluatorId\":\"fixture.v1\","
            + "\"key\":\"rule\",\"requiredIndicatorAliases\":[],\"weight\":\"1\"}],"
            + "\"greenThreshold\":\"0.5\",\"indicatorRequirements\":[],"
            + "\"redThreshold\":\"-0.5\",\"schemaVersion\":\"v1\"}}";

    private static StrategyVersion version(ExitDefinition exit, String schema) {
        return new StrategyVersion(new UUID(0, 1), new UUID(0, 2), new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, List.of(), SIGNAL, exit, new UUID(0, 3),
                Optional.of(new Sha256Hash("a".repeat(64))), Optional.empty(),
                new CreatorIdentity(CreatorType.SYSTEM, "fixture"),
                Instant.parse("2026-10-12T00:00:00Z"), schema);
    }

    @Test void oldV1FullBytesAndHashRemainFrozenAcrossReaderRoundTrip() {
        String expected = PREFIX + "{\"mode\":\"FIXED_PROFIT\",\"minProfitRate\":\"0.01\"}"
                + SUFFIX.replace("\"schemaVersion\":\"v2\"", "\"schemaVersion\":\"v1\"");
        assertEquals(expected, StrategyCanonicalJson.definition(
                version(new ExitDefinition.FixedProfit(new BigDecimal("0.01")), "v1"),
                new StrategyConfig()));
        assertEquals("8d92718cd08b39bd4d0928a024904f4b20535254433548227ef98bcaddf1b4ea",
                StrategyCanonicalJson.hash(expected).hex());
        var parsed = StrategyDefinitionJson.parse(expected);
        assertEquals("v1", parsed.schemaVersion());
        assertEquals(expected, StrategyCanonicalJson.definition(
                version(parsed.exit(), parsed.schemaVersion()), parsed.config()));
    }

    @Test void oldV1TwoFieldTrailingHasAnIndependentFullGoldenAndCannotBecomeV2() {
        var exit = new ExitDefinition.TrailingProfit(new BigDecimal("0.03"), new BigDecimal("0.01"));
        String expected = PREFIX + "{\"mode\":\"TRAILING_PROFIT\","
                + "\"activationRate\":\"0.03\",\"drawdownRate\":\"0.01\"}"
                + SUFFIX.replace("\"schemaVersion\":\"v2\"", "\"schemaVersion\":\"v1\"");
        assertEquals(expected, StrategyCanonicalJson.definition(version(exit, "v1"), new StrategyConfig()));
        assertEquals("71d0516113adab5b9f48af1cfb4a54f6c53b0e4379cc03a6d06825398751b767",
                StrategyCanonicalJson.hash(expected).hex());
        assertEquals(exit, StrategyDefinitionJson.parse(expected).exit());
        assertThrows(IllegalArgumentException.class, () -> version(exit, "v2"));
        assertThrows(RuntimeException.class, () -> StrategyDefinitionJson.parse(
                expected.replace("\"schemaVersion\":\"v1\",\"signalDefinition\"",
                        "\"schemaVersion\":\"v2\",\"signalDefinition\"")));
    }

    @Test void fixedAndSignalV2ZeroAreExplicitStringsAndV1CannotReinterpretThem() {
        for (var exit : List.<ExitDefinition>of(new ExitDefinition.FixedProfit(BigDecimal.ZERO),
                new ExitDefinition.SignalAndProfit(BigDecimal.ZERO))) {
            String expected = PREFIX + "{\"mode\":\"" + exit.mode()
                    + "\",\"minProfitRate\":\"0\"}" + SUFFIX;
            assertEquals(expected, StrategyCanonicalJson.definition(version(exit, "v2"),
                    new StrategyConfig()));
            if (exit.mode() == ExitMode.FIXED_PROFIT)
                assertEquals("d8352060b39a14b54c97fb4e565fb6ba3f7c61be6d6649ecef5b4a4efb5b2e39",
                        StrategyCanonicalJson.hash(expected).hex());
            var parsed = StrategyDefinitionJson.parse(expected);
            assertEquals("v2", parsed.schemaVersion());
            assertEquals(exit, parsed.exit());
            assertEquals(expected, StrategyCanonicalJson.definition(
                    version(parsed.exit(), parsed.schemaVersion()), parsed.config()));
            assertThrows(IllegalArgumentException.class, () -> version(exit, "v1"));
            assertThrows(IllegalStateException.class, () -> StrategyDefinitionJson.parse(
                    expected.replace("\"schemaVersion\":\"v2\"", "\"schemaVersion\":\"v1\"")));
        }
    }

    @Test void trailingV2WireRequiresAllFourTypedFieldsAndCannotExecuteAsV1() {
        var exit = new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO, new BigDecimal("0.01"),
                BigDecimal.ZERO, false);
        String expected = PREFIX + "{\"mode\":\"TRAILING_PROFIT\","
                + "\"activationProfitRate\":\"0\",\"trailingDrawdownRate\":\"0.01\","
                + "\"minimumExitProfitRate\":\"0\",\"requireSellSignal\":false}" + SUFFIX;
        assertEquals(expected, StrategyCanonicalJson.definition(version(exit, "v2"),
                new StrategyConfig()));
        assertEquals("0f8bb41f0f4ee1c3b84229c6781f804e090d0c20f689735f74c0f932270803b4",
                StrategyCanonicalJson.hash(expected).hex());
        assertEquals(exit, StrategyDefinitionJson.parse(expected).exit());
        for (String bad : List.of(
                expected.replace(",\"requireSellSignal\":false", ""),
                expected.replace("\"requireSellSignal\":false", "\"requireSellSignal\":null"),
                expected.replace("\"requireSellSignal\":false", "\"requireSellSignal\":\"false\""),
                expected.replace("\"trailingDrawdownRate\":\"0.01\"", "\"trailingDrawdownRate\":\"0\""),
                expected.replace("\"minimumExitProfitRate\":\"0\"", "\"minimumExitProfitRate\":0"),
                expected.replace("\"requireSellSignal\":false", "\"requireSellSignal\":false,\"extra\":1")))
            assertThrows(RuntimeException.class, () -> StrategyDefinitionJson.parse(bad), bad);
    }
}
