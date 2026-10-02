package com.qsp.market.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarketProcessingTypesTest {

    @Test
    void sourceChannelAndPolicyHaveExactIndependentSets() {
        assertEquals(List.of("BINANCE"), names(MarketDataSource.values()));
        assertEquals(List.of("WEBSOCKET", "REST"), names(MarketDataChannel.values()));
        assertEquals(List.of("LIVE", "RECOVERY", "IMPORT", "REPLAY"), names(KlineProcessingPolicy.values()));
    }

    private static List<String> names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).toList();
    }
}
