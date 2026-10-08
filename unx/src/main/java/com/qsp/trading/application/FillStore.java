package com.qsp.trading.application;

import com.qsp.trading.domain.Fill;
import com.qsp.trading.domain.FillIdentity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Private durable fact port; no production ingest or settlement consumer in B01. */
public interface FillStore {
    Fill insertOrExisting(Fill proposal);
    Optional<Fill> byId(UUID fillId);
    Optional<Fill> byIdentity(FillIdentity identity);
    List<Fill> byOrder(UUID portfolioId, UUID orderId, int limit);
}
