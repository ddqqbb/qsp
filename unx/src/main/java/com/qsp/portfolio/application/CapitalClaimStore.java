package com.qsp.portfolio.application;

import com.qsp.portfolio.api.CapitalReservationQueries;
import com.qsp.portfolio.api.PositionSeed;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.Portfolio;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** The transaction's locked Portfolio, Position and reservation mutations. */
public interface CapitalClaimStore extends CapitalReservationQueries {
    <T> T inTransaction(Function<CapitalClaimStore, T> work);
    Optional<Portfolio> lockPortfolio(UUID portfolioId);
    long activePositions(UUID portfolioId);
    boolean positionMatches(UUID positionId, String symbol, String exitDefinitionReference);
    boolean savePortfolio(Portfolio portfolio, long expectedRevision);
    void insertPosition(PositionSeed seed);
    void insertReservation(CapitalReservation reservation);
    boolean saveReservation(CapitalReservation reservation, long expectedRevision);
}
