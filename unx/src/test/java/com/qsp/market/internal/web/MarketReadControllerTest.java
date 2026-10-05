package com.qsp.market.internal.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.qsp.infrastructure.web.ApiExceptionHandler;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.market.api.*;
import com.qsp.market.application.MarketSubscriptionCatalog;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
class MarketReadControllerTest {
    private static final Instant OPEN = Instant.parse("2026-10-03T12:00:00Z");
    @Autowired JsonMapper mapper;
    private MockMvc mvc;
    private FakeQueries queries;
    private FakeStatuses statuses;

    @BeforeEach void setup() {
        queries = new FakeQueries();
        statuses = new FakeStatuses();
        mvc = MockMvcBuilders.standaloneSetup(new MarketReadController(queries, statuses,
                        new MarketSubscriptionCatalog(List.of("BTCUSDT"), List.of("15m"))))
                .setControllerAdvice(new ApiExceptionHandler(() -> OPEN))
                .setMessageConverters(new JacksonJsonHttpMessageConverter(mapper)).build();
    }

    @Test void statusIsSuccessfulEvenWhenMarketIsNotReady() throws Exception {
        mvc.perform(get("/api/v1/market/status").param("symbol", "BTCUSDT").param("interval", "15m"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readiness").value("NOT_READY"))
                .andExpect(jsonPath("$.reasonCodes[0]").value("NO_CLOSED_DATA"))
                .andExpect(jsonPath("$.asOf").value(OPEN.toString()));
        assertEquals(1, statuses.reads);
        assertEquals(0, queries.reads);
    }

    @Test void historyUsesBoundedCursorContractAndDecimalStrings() throws Exception {
        mvc.perform(get("/api/v1/market/klines").param("symbol", "BTCUSDT")
                        .param("interval", "15m").param("from", OPEN.toString())
                        .param("to", OPEN.plusSeconds(1800).toString()).param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].closePrice").value("12345.678900"))
                .andExpect(jsonPath("$.items[0].openTime").value(OPEN.toString()))
                .andExpect(jsonPath("$.items[0].state").value("CLOSED"))
                .andExpect(jsonPath("$.hasMore").value(true))
                .andExpect(jsonPath("$.pageSize").value(2))
                .andExpect(jsonPath("$.nextCursor").value("opaque"));
        assertEquals(2, queries.lastQuery.limit());
        assertEquals(OPEN.plusSeconds(1800), queries.lastQuery.toExclusive());
    }

    @Test void latestClosedAndEmptyUseStableHttpSemantics() throws Exception {
        mvc.perform(get("/api/v1/market/klines/latest-closed").param("symbol", "BTCUSDT")
                        .param("interval", "15m"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closePrice").value("12345.678900"));
        queries.latest = Optional.empty();
        mvc.perform(get("/api/v1/market/klines/latest-closed").param("symbol", "BTCUSDT")
                        .param("interval", "15m"))
                .andExpect(status().isNoContent());
    }

    @Test void validationAndCursorErrorsReuseCommonEnvelope() throws Exception {
        mvc.perform(get("/api/v1/market/klines").param("symbol", "ETHUSDT")
                        .param("interval", "15m").param("from", OPEN.toString())
                        .param("to", OPEN.plusSeconds(900).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
        mvc.perform(get("/api/v1/market/klines").param("symbol", "BTCUSDT")
                        .param("interval", "15m").param("from", OPEN.toString())
                        .param("to", OPEN.plusSeconds(900).toString()).param("limit", "201"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
        mvc.perform(get("/api/v1/market/klines").param("symbol", "BTCUSDT")
                        .param("interval", "15m").param("from", OPEN.toString())
                        .param("to", OPEN.plusSeconds(900).toString()).param("cursor", "bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_CURSOR"));
        assertEquals(1, queries.reads);
    }

    private static MarketKlineView kline() {
        BigDecimal price = new BigDecimal("12345.678900");
        return new MarketKlineView("BTCUSDT", "15m", OPEN, OPEN.plusSeconds(900),
                price, price, price, price, BigDecimal.ONE, BigDecimal.ONE, 1,
                BigDecimal.ONE, BigDecimal.ONE, MarketKlineState.CLOSED, OPEN.plusSeconds(900));
    }

    private static final class FakeQueries implements MarketQueryService {
        int reads;
        ClosedKlineQuery lastQuery;
        Optional<MarketKlineView> latest = Optional.of(kline());
        @Override public java.time.Duration intervalDuration(String interval) {
            return com.qsp.market.domain.MarketInterval.fromExternalValue(interval).duration();
        }
        @Override public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
            reads++;
            return latest;
        }
        @Override public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
            reads++;
            lastQuery = query;
            if (query.cursor() != null) throw new InvalidCursorException();
            return new ClosedKlinePage(List.of(kline()), "opaque");
        }
    }

    private static final class FakeStatuses implements MarketStatusQueryService {
        int reads;
        @Override public Optional<MarketStatusView> status(String symbol, String interval) {
            reads++;
            return Optional.of(new MarketStatusView(symbol, interval, MarketConnectionState.DISCONNECTED,
                    MarketDataQuality.UNKNOWN, MarketReadiness.NOT_READY, null, null, null, OPEN,
                    "STARTING", OPEN, false, false, List.of("NO_CLOSED_DATA")));
        }
    }
}
