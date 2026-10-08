package com.qsp.portfolio.api;

import java.util.Optional;
import java.util.UUID;

/** Side-effect-free reservation facts for later Trading orchestration. */
public interface CapitalReservationQueries {
    Optional<CapitalReservationView> byReservationId(UUID id);
    Optional<CapitalReservationView> byTradingIntentId(UUID id);
    CapitalReservationPage list(CapitalReservationQuery query);
}
