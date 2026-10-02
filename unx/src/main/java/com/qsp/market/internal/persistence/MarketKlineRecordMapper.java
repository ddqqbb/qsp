package com.qsp.market.internal.persistence;

import com.qsp.infrastructure.jooq.generated.tables.records.MarketKlineRecord;
import com.qsp.market.application.MarketKlineWrite;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Database record mapping only; exchange transport has a separate boundary. */
final class MarketKlineRecordMapper {
    private MarketKlineRecordMapper() { }

    static OffsetDateTime at(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }

    static MarketKline fromRecord(MarketKlineRecord row) {
        return new MarketKline(row.getId(), new MarketSymbol(row.getSymbol()),
                MarketInterval.fromExternalValue(row.getInterval()), row.getOpenTime().toInstant(),
                row.getCloseTime().toInstant(), row.getOpenPrice(), row.getHighPrice(), row.getLowPrice(),
                row.getClosePrice(), row.getBaseVolume(), row.getQuoteVolume(), row.getTradeCount(),
                row.getTakerBuyBaseVolume(), row.getTakerBuyQuoteVolume(), KlineState.valueOf(row.getState()),
                row.getSourceEventTime() == null ? null : row.getSourceEventTime().toInstant());
    }

    static MarketDataSource source(MarketKlineRecord row) {
        return MarketDataSource.valueOf(row.getSource());
    }

    static MarketKlineRecord forInsert(MarketKlineRecord row, MarketKlineWrite command, Instant now) {
        MarketKline kline = command.kline();
        row.setId(kline.id());
        row.setSymbol(kline.symbol().value());
        row.setInterval(kline.interval().externalValue());
        row.setOpenTime(at(kline.openTime()));
        row.setCloseTime(at(kline.closeTime()));
        row.setOpenPrice(kline.openPrice());
        row.setHighPrice(kline.highPrice());
        row.setLowPrice(kline.lowPrice());
        row.setClosePrice(kline.closePrice());
        row.setBaseVolume(kline.baseVolume());
        row.setQuoteVolume(kline.quoteVolume());
        row.setTradeCount(kline.tradeCount());
        row.setTakerBuyBaseVolume(kline.takerBuyBaseVolume());
        row.setTakerBuyQuoteVolume(kline.takerBuyQuoteVolume());
        row.setState(kline.state().name());
        row.setSource(command.source().name());
        row.setSourceEventTime(at(kline.sourceEventTime()));
        row.setFirstReceivedAt(at(command.receivedAt()));
        row.setLastReceivedAt(at(command.receivedAt()));
        row.setClosedAt(kline.state() == KlineState.CLOSED ? at(now) : null);
        row.setCreatedAt(at(now));
        row.setUpdatedAt(at(now));
        return row;
    }
}
