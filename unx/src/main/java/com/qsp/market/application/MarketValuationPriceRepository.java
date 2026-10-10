package com.qsp.market.application;

import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;

/** Market-owned persistence port for an evidence-qualified asOf read. */
public interface MarketValuationPriceRepository {
    ValuationPriceEvidence priceAt(ValuationPriceRequest request);
}
