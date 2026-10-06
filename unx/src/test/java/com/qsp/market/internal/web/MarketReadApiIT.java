package com.qsp.market.internal.web;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.qsp.QspApplication;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketKlineWrite;
import com.qsp.market.domain.*;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.jooq.DSLContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(classes = QspApplication.class)
@ActiveProfiles("local")
class MarketReadApiIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant OPEN = Instant.parse("2026-10-03T12:00:00Z");
    @Autowired WebApplicationContext context;
    @Autowired MarketKlineRepository repository;
    @Autowired DSLContext dsl;
    @Autowired JsonMapper mapper;
    private MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test void emptyDatabaseReportsNotReadyAndDoesNotBackfill() throws Exception {
        mvc.perform(get("/api/v1/market/status").param("symbol", "BTCUSDT").param("interval", "15m"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.readiness").value("NOT_READY"))
                .andExpect(jsonPath("$.reasonCodes").isArray());
        mvc.perform(history(null)).andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.hasMore").value(false));
        mvc.perform(get("/api/v1/market/klines/latest-closed")
                        .param("symbol", "BTCUSDT").param("interval", "15m"))
                .andExpect(status().isNoContent());
        assertEquals(0, dsl.fetchCount(MARKET_KLINE));
    }

    @Test void persistedHistoryIsClosedAscendingAndCursorBound() throws Exception {
        for (int i = 0; i < 5; i++) repository.write(write(OPEN.plusSeconds(i * 900L), KlineState.CLOSED));
        repository.write(write(OPEN.plusSeconds(5 * 900L), KlineState.OPEN));
        int rows = dsl.fetchCount(MARKET_KLINE);
        String cursor = null;
        for (int page = 0; page < 3; page++) {
            var result = mvc.perform(history(cursor)).andExpect(status().isOk()).andReturn();
            var json = mapper.readTree(result.getResponse().getContentAsString());
            assertEquals(page == 2 ? 1 : 2, json.get("items").size());
            assertEquals(OPEN.plusSeconds(page * 1800L).toString(),
                    json.get("items").get(0).get("openTime").asText());
            assertEquals("1.234500", json.get("items").get(0).get("closePrice").asText());
            assertEquals(true, json.get("items").get(0).get("closePrice").isString());
            cursor = json.get("nextCursor").isNull() ? null : json.get("nextCursor").asText();
        }
        mvc.perform(get("/api/v1/market/klines/latest-closed")
                        .param("symbol", "BTCUSDT").param("interval", "15m"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openTime").value(OPEN.plusSeconds(3600).toString()));
        assertEquals(rows, dsl.fetchCount(MARKET_KLINE));
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder history(String cursor) {
        var request = get("/api/v1/market/klines").param("symbol", "BTCUSDT").param("interval", "15m")
                .param("from", OPEN.toString()).param("to", OPEN.plusSeconds(5400).toString())
                .param("limit", "2");
        return cursor == null ? request : request.param("cursor", cursor);
    }

    private static MarketKlineWrite write(Instant open, KlineState state) {
        var symbol = new MarketSymbol("BTCUSDT");
        var interval = MarketInterval.FIFTEEN_MINUTES;
        var price = new BigDecimal("1.234500");
        return new MarketKlineWrite(new MarketKline(UUID.randomUUID(), symbol, interval, open,
                open.plusSeconds(900), price, price, price, price, BigDecimal.ONE,
                BigDecimal.ONE, 1, BigDecimal.ONE, BigDecimal.ONE, state, open.plusSeconds(900)),
                MarketDataSource.BINANCE, open.plusSeconds(901));
    }
}
