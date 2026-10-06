package com.qsp.strategy.domain.decision;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.strategy.domain.context.ExecutionMode;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StrategyEvaluationKeyTest {
    private static final Instant AS_OF = Instant.parse("2026-10-05T00:00:00Z");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test void stableScopeAndIsolation() {
        var live = StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", AS_OF, ExecutionMode.LIVE, null);
        assertEquals("live", live.runScope());
        assertEquals(live, StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", AS_OF, ExecutionMode.LIVE, null));
        assertEquals("paper", StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", AS_OF,
                ExecutionMode.PAPER, null).runScope());
        for (var mode : new ExecutionMode[] { ExecutionMode.BACKTEST, ExecutionMode.SHADOW, ExecutionMode.EXPERIMENT }) {
            var a = StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", AS_OF, mode, "a");
            var b = StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", AS_OF, mode, "b");
            assertNotEquals(a, b);
            assertEquals("run:a", a.runScope());
        }
        assertThrows(RuntimeException.class, () -> StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m",
                AS_OF, ExecutionMode.LIVE, "random"));
        assertThrows(RuntimeException.class, () -> StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m",
                AS_OF, ExecutionMode.BACKTEST, null));
        assertEquals(4, StrategyEvaluationStatus.values().length);
    }
}
