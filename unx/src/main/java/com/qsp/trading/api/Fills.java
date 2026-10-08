package com.qsp.trading.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Fills {
    Optional<FillView> byId(UUID portfolioId, UUID fillId);
    List<FillView> byOrder(UUID portfolioId, UUID orderId, int limit);
}
