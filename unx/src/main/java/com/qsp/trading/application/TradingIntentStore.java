package com.qsp.trading.application;

import com.qsp.trading.api.TradingIntentPage;
import com.qsp.trading.api.TradingIntentQuery;
import com.qsp.trading.domain.TradingIntent;
import java.util.Optional;
import java.util.UUID;

public interface TradingIntentStore {
    TradingIntent insertOrExisting(TradingIntent intent);
    Optional<TradingIntent> byId(UUID id);
    /** Lock the persisted Intent before any Portfolio or Position lock in final admission. */
    Optional<TradingIntent> lockById(UUID id);
    Optional<TradingIntent> byDecision(UUID id);
    TradingIntentPage list(TradingIntentQuery query, UUID targetPositionId);
    default TradingIntentPage list(TradingIntentQuery query) { return list(query, null); }
    boolean saveRevision(TradingIntent intent, long expectedRevision);
}
