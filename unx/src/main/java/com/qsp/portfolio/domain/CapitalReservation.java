package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable reservation accounting; persistence and concurrent admission belong to B02. */
public record CapitalReservation(
        UUID reservationId,
        UUID portfolioId,
        UUID tradingIntentId,
        UUID strategyVersionId,
        UUID positionId,
        AccountingCurrency accountingCurrency,
        BigDecimal requestedAmount,
        BigDecimal reservedAmount,
        BigDecimal consumedAmount,
        BigDecimal releasedAmount,
        CapitalReservationState state,
        Instant createdAt,
        Instant updatedAt,
        long revision) {

    public CapitalReservation {
        Objects.requireNonNull(reservationId, "reservationId");
        Objects.requireNonNull(portfolioId, "portfolioId");
        Objects.requireNonNull(tradingIntentId, "tradingIntentId");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(positionId, "positionId");
        Objects.requireNonNull(accountingCurrency, "accountingCurrency");
        Portfolio.requirePositive(requestedAmount);
        Portfolio.requirePositive(reservedAmount);
        Portfolio.requireNonnegative(consumedAmount, "consumedAmount");
        Portfolio.requireNonnegative(releasedAmount, "releasedAmount");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (revision < 0 || updatedAt.isBefore(createdAt)
                || requestedAmount.compareTo(reservedAmount) != 0
                || consumedAmount.add(releasedAmount).compareTo(reservedAmount) > 0
                || state != stateFor(reservedAmount, consumedAmount, releasedAmount)) {
            throw new IllegalArgumentException("inconsistent capital reservation");
        }
    }

    public static CapitalReservationTransition reserve(Portfolio portfolio, UUID reservationId,
            UUID tradingIntentId, UUID strategyVersionId, UUID positionId,
            AccountingCurrency currency, BigDecimal amount, Instant at) {
        Objects.requireNonNull(portfolio, "portfolio");
        requireCurrency(portfolio, currency);
        Portfolio reservedPortfolio = portfolio.reserveCapital(amount, at);
        CapitalReservation reservation = new CapitalReservation(reservationId, portfolio.portfolioId(),
                tradingIntentId, strategyVersionId, positionId, currency, amount, amount,
                BigDecimal.ZERO, BigDecimal.ZERO, CapitalReservationState.RESERVED, at, at, 0);
        return new CapitalReservationTransition(reservedPortfolio, reservation);
    }

    public BigDecimal remainingReservedAmount() {
        return reservedAmount.subtract(consumedAmount).subtract(releasedAmount);
    }

    public CapitalReservationTransition consume(Portfolio portfolio, BigDecimal amount, Instant at) {
        checkTransition(portfolio, amount, at);
        Portfolio nextPortfolio = portfolio.consumeReservation(amount, at);
        BigDecimal nextConsumed = consumedAmount.add(amount);
        return new CapitalReservationTransition(nextPortfolio, next(nextConsumed, releasedAmount, at));
    }

    public CapitalReservationTransition release(Portfolio portfolio, BigDecimal amount, Instant at) {
        checkTransition(portfolio, amount, at);
        Portfolio nextPortfolio = portfolio.releaseReservation(amount, at);
        BigDecimal nextReleased = releasedAmount.add(amount);
        return new CapitalReservationTransition(nextPortfolio, next(consumedAmount, nextReleased, at));
    }

    private CapitalReservation next(BigDecimal consumed, BigDecimal released, Instant at) {
        return new CapitalReservation(reservationId, portfolioId, tradingIntentId, strategyVersionId,
                positionId, accountingCurrency, requestedAmount, reservedAmount, consumed, released,
                stateFor(reservedAmount, consumed, released), createdAt, at, Math.addExact(revision, 1));
    }

    private void checkTransition(Portfolio portfolio, BigDecimal amount, Instant at) {
        Objects.requireNonNull(portfolio, "portfolio");
        if (!portfolioId.equals(portfolio.portfolioId())) {
            throw new IllegalArgumentException("portfolio ID mismatch");
        }
        requireCurrency(portfolio, accountingCurrency);
        Portfolio.requirePositive(amount);
        Objects.requireNonNull(at, "at");
        if (at.isBefore(updatedAt) || amount.compareTo(remainingReservedAmount()) > 0) {
            throw new IllegalArgumentException("invalid reservation amount or time");
        }
    }

    private static void requireCurrency(Portfolio portfolio, AccountingCurrency currency) {
        if (!portfolio.accountingCurrency().equals(Objects.requireNonNull(currency, "currency"))) {
            throw new IllegalArgumentException("accounting currency mismatch");
        }
    }

    private static CapitalReservationState stateFor(BigDecimal reserved, BigDecimal consumed,
            BigDecimal released) {
        BigDecimal remaining = reserved.subtract(consumed).subtract(released);
        if (remaining.signum() == 0) {
            return released.signum() == 0 ? CapitalReservationState.CONSUMED : CapitalReservationState.RELEASED;
        }
        return consumed.signum() > 0 ? CapitalReservationState.PARTIALLY_CONSUMED
                : CapitalReservationState.RESERVED;
    }
}
