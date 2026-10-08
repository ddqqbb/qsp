package com.qsp.trading.application;

import com.qsp.trading.domain.TradingIntent;
import java.time.Duration;

/** Controls the permitted subscription interval and freshness bounds for Admission. */
@FunctionalInterface
public interface AdmissionObservationAuthority {
    boolean permits(TradingIntent intent, String interval, Duration maxMarketAge, Duration maxRulesAge);
}
