package com.qsp.market.internal.persistence;

import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.market.api.ClosedKlinePage;
import com.qsp.market.api.ClosedKlineQuery;
import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import java.time.Instant;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Public CLOSED projections backed solely by the Market PostgreSQL repository. */
public final class PostgresMarketQueryService implements MarketQueryService {
    private static final String CURSOR_KIND = "market-closed-v1";
    private final MarketKlineRepository repository;

    public PostgresMarketQueryService(MarketKlineRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
        return repository.latestClosed(new MarketSymbol(symbol), MarketInterval.fromExternalValue(interval))
                .map(PostgresMarketQueryService::view);
    }

    @Override
    public Duration intervalDuration(String interval) {
        return MarketInterval.fromExternalValue(interval).duration();
    }

    @Override
    public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
        Objects.requireNonNull(query);
        MarketSymbol symbol = new MarketSymbol(query.symbol());
        MarketInterval interval = MarketInterval.fromExternalValue(query.interval());
        Instant after = query.cursor() == null ? null : decode(query, symbol, interval);
        List<MarketKline> fetched = repository.closedRange(symbol, interval, query.fromInclusive(),
                query.toExclusive(), after, query.limit() + 1);
        boolean more = fetched.size() > query.limit();
        List<MarketKline> page = more ? fetched.subList(0, query.limit()) : fetched;
        String next = more ? CursorToken.encode(context(query, symbol, interval) + "|"
                + page.getLast().openTime()).value() : null;
        return new ClosedKlinePage(page.stream().map(PostgresMarketQueryService::view).toList(), next);
    }

    private static String context(ClosedKlineQuery query, MarketSymbol symbol, MarketInterval interval) {
        return CURSOR_KIND + "|" + symbol.value() + "|" + interval.externalValue() + "|"
                + query.fromInclusive() + "|" + query.toExclusive() + "|" + query.limit();
    }

    private static Instant decode(ClosedKlineQuery query, MarketSymbol symbol, MarketInterval interval) {
        String payload = CursorToken.decode(query.cursor());
        String prefix = context(query, symbol, interval) + "|";
        if (!payload.startsWith(prefix)) {
            throw new InvalidCursorException();
        }
        try {
            Instant after = Instant.parse(payload.substring(prefix.length()));
            if (after.isBefore(query.fromInclusive()) || !after.isBefore(query.toExclusive())) {
                throw new InvalidCursorException();
            }
            return after;
        } catch (DateTimeParseException exception) {
            throw new InvalidCursorException();
        }
    }

    private static MarketKlineView view(MarketKline kline) {
        return new MarketKlineView(kline.symbol().value(), kline.interval().externalValue(),
                kline.openTime(), kline.closeTime(), kline.openPrice(), kline.highPrice(),
                kline.lowPrice(), kline.closePrice(), kline.baseVolume(), kline.quoteVolume(),
                kline.tradeCount(), kline.takerBuyBaseVolume(), kline.takerBuyQuoteVolume(),
                MarketKlineState.valueOf(kline.state().name()), kline.sourceEventTime());
    }
}
