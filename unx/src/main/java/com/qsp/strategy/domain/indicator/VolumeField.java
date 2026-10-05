package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineView;
import java.math.BigDecimal;

enum VolumeField {
    BASE_VOLUME, QUOTE_VOLUME;

    BigDecimal from(MarketKlineView kline) {
        return this == BASE_VOLUME ? kline.baseVolume() : kline.quoteVolume();
    }
}
