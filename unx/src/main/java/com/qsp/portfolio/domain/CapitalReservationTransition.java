package com.qsp.portfolio.domain;

import java.util.Objects;

/** Both immutable results of one pure accounting transition. */
public record CapitalReservationTransition(Portfolio portfolio, CapitalReservation reservation) {
    public CapitalReservationTransition {
        Objects.requireNonNull(portfolio, "portfolio");
        Objects.requireNonNull(reservation, "reservation");
        if (!portfolio.portfolioId().equals(reservation.portfolioId())
                || !portfolio.accountingCurrency().equals(reservation.accountingCurrency())) {
            throw new IllegalArgumentException("reservation and portfolio scope differ");
        }
    }
}
