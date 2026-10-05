package com.qsp.strategy.domain.signal;

import static org.junit.jupiter.api.Assertions.*;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalStateScope;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SignalStateScopeTest {
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test void stableScopesAndIsolation() {
        var live = SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.LIVE, null);
        assertEquals("live", live.runScope());
        assertEquals("paper", SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.PAPER, null).runScope());
        assertNotEquals(live, SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.PAPER, null));
        assertNotEquals(SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.BACKTEST, "a"),
                SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.BACKTEST, "b"));
        assertEquals("run:a", SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.SHADOW, "a").runScope());
        assertThrows(InvalidSignalException.class,
                () -> SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.LIVE, "random"));
        assertThrows(InvalidSignalException.class,
                () -> SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.EXPERIMENT, null));
    }
}
