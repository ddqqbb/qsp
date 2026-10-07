package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Independent, immutable position authority. Application facts are normalized by the caller. */
public record Position(
        UUID positionId, UUID portfolioId, String symbol, UUID strategyVersionId,
        UUID entryTradingIntentId, String exitDefinitionReference, PositionState state,
        BigDecimal acquiredQuantity, BigDecimal remainingQuantity,
        BigDecimal grossBuyQuoteAmount, BigDecimal entryFeeQuoteValue,
        BigDecimal acquisitionCost, BigDecimal remainingCostBasis, BigDecimal realizedPnL,
        BigDecimal averageEntryPrice, BigDecimal highestPrice, BigDecimal highestProfitRate,
        Instant highestProfitRateAt, Instant createdAt, Instant openedAt, Instant closedAt,
        Instant updatedAt, long revision, PositionState preExitState) {

    public Position {
        Objects.requireNonNull(positionId, "positionId");
        Objects.requireNonNull(portfolioId, "portfolioId");
        requireText(symbol, "symbol");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(entryTradingIntentId, "entryTradingIntentId");
        requireText(exitDefinitionReference, "exitDefinitionReference");
        Objects.requireNonNull(state, "state");
        Portfolio.requireNonnegative(acquiredQuantity, "acquiredQuantity");
        Portfolio.requireNonnegative(remainingQuantity, "remainingQuantity");
        Portfolio.requireNonnegative(grossBuyQuoteAmount, "grossBuyQuoteAmount");
        Portfolio.requireNonnegative(entryFeeQuoteValue, "entryFeeQuoteValue");
        Portfolio.requireNonnegative(acquisitionCost, "acquisitionCost");
        Portfolio.requireNonnegative(remainingCostBasis, "remainingCostBasis");
        Objects.requireNonNull(realizedPnL, "realizedPnL");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (revision < 0 || updatedAt.isBefore(createdAt)
                || remainingQuantity.compareTo(acquiredQuantity) > 0
                || remainingCostBasis.compareTo(acquisitionCost) > 0) {
            throw new IllegalArgumentException("inconsistent position quantity, cost or time");
        }
        if (state == PositionState.PENDING_ENTRY || state == PositionState.CANCELLED || state == PositionState.FAILED) {
            if (acquiredQuantity.signum() != 0 || remainingQuantity.signum() != 0
                    || grossBuyQuoteAmount.signum() != 0 || entryFeeQuoteValue.signum() != 0
                    || acquisitionCost.signum() != 0 || remainingCostBasis.signum() != 0
                    || realizedPnL.signum() != 0 || averageEntryPrice != null
                    || highestPrice != null || highestProfitRate != null
                    || openedAt != null || closedAt != null || preExitState != null) {
                throw new IllegalArgumentException("entry state cannot own acquired quantity");
            }
        } else if (acquiredQuantity.signum() <= 0 || openedAt == null
                || openedAt.isBefore(createdAt) || openedAt.isAfter(updatedAt)) {
            throw new IllegalArgumentException("opened position requires a valid first execution time");
        }
        if (state == PositionState.CLOSED) {
            if (remainingQuantity.signum() != 0 || remainingCostBasis.signum() != 0
                    || closedAt == null || closedAt.isBefore(openedAt) || closedAt.isAfter(updatedAt)) {
                throw new IllegalArgumentException("closed position requires zero residual and final execution time");
            }
        } else if (closedAt != null || (state != PositionState.PENDING_EXIT
                && state != PositionState.PENDING_ENTRY && state != PositionState.CANCELLED
                && state != PositionState.FAILED && remainingQuantity.signum() <= 0)) {
            throw new IllegalArgumentException("active position requires remaining quantity and no close time");
        }
        if (state == PositionState.PENDING_EXIT) {
            if (remainingQuantity.signum() <= 0
                    || preExitState != PositionState.OPEN && preExitState != PositionState.DEEP_HOLD) {
                throw new IllegalArgumentException("pending exit requires prior manageable state");
            }
        } else if (preExitState != null) {
            throw new IllegalArgumentException("prior exit state exists outside pending exit");
        }
        if (averageEntryPrice != null && averageEntryPrice.signum() <= 0
                || acquiredQuantity.signum() > 0 && averageEntryPrice == null
                || highestPrice != null && highestPrice.signum() <= 0
                || (highestProfitRate == null) != (highestProfitRateAt == null)
                || highestProfitRateAt != null && (openedAt == null
                    || highestProfitRateAt.isBefore(openedAt) || highestProfitRateAt.isAfter(updatedAt))) {
            throw new IllegalArgumentException("inconsistent price or peak");
        }
    }

    public static Position pendingEntry(UUID positionId, UUID portfolioId, String symbol,
            UUID strategyVersionId, UUID entryTradingIntentId, String exitDefinitionReference, Instant createdAt) {
        return new Position(positionId, portfolioId, symbol, strategyVersionId, entryTradingIntentId,
                exitDefinitionReference, PositionState.PENDING_ENTRY, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                null, null, null, null, createdAt, null, null, createdAt, 0, null);
    }

    /** Each call represents one already accepted logical entry application, not Fill deduplication. */
    public Position applyEntry(BigDecimal quantity, BigDecimal grossQuote, BigDecimal feeQuote,
            BigDecimal acquisitionCostDelta, BigDecimal resultingAverageEntryPrice,
            Instant executedAt, Instant processedAt) {
        if (state != PositionState.PENDING_ENTRY && state != PositionState.OPEN) {
            throw new IllegalStateException("entry is not allowed in this state");
        }
        Portfolio.requirePositive(quantity);
        Portfolio.requireNonnegative(grossQuote, "grossQuote");
        Portfolio.requireNonnegative(feeQuote, "feeQuote");
        Portfolio.requireNonnegative(acquisitionCostDelta, "acquisitionCostDelta");
        Portfolio.requirePositive(resultingAverageEntryPrice);
        requireExecutionTime(executedAt, processedAt);
        return next(PositionState.OPEN, acquiredQuantity.add(quantity), remainingQuantity.add(quantity),
                grossBuyQuoteAmount.add(grossQuote), entryFeeQuoteValue.add(feeQuote),
                acquisitionCost.add(acquisitionCostDelta), remainingCostBasis.add(acquisitionCostDelta),
                realizedPnL, resultingAverageEntryPrice, highestPrice, highestProfitRate,
                highestProfitRateAt, openedAt == null ? executedAt : openedAt, null, processedAt, null);
    }

    public Position cancelEntry(Instant at) { return terminalEntry(PositionState.CANCELLED, at); }
    public Position failEntry(Instant at) { return terminalEntry(PositionState.FAILED, at); }

    private Position terminalEntry(PositionState target, Instant at) {
        if (state != PositionState.PENDING_ENTRY) {
            throw new IllegalStateException("only an empty pending entry can terminate");
        }
        return next(target, acquiredQuantity, remainingQuantity, grossBuyQuoteAmount, entryFeeQuoteValue,
                acquisitionCost, remainingCostBasis, realizedPnL, averageEntryPrice, highestPrice,
                highestProfitRate, highestProfitRateAt, openedAt, null, at, null);
    }

    public Position enterDeepHold(Instant at) { return changeManageable(PositionState.OPEN, PositionState.DEEP_HOLD, at); }
    public Position leaveDeepHold(Instant at) { return changeManageable(PositionState.DEEP_HOLD, PositionState.OPEN, at); }

    private Position changeManageable(PositionState from, PositionState to, Instant at) {
        if (state != from) throw new IllegalStateException("invalid hold transition");
        return next(to, acquiredQuantity, remainingQuantity, grossBuyQuoteAmount, entryFeeQuoteValue,
                acquisitionCost, remainingCostBasis, realizedPnL, averageEntryPrice, highestPrice,
                highestProfitRate, highestProfitRateAt, openedAt, null, at, null);
    }

    public Position beginExit(Instant at) {
        if ((state != PositionState.OPEN && state != PositionState.DEEP_HOLD)
                || remainingQuantity.signum() <= 0) throw new IllegalStateException("position cannot begin exit");
        return next(PositionState.PENDING_EXIT, acquiredQuantity, remainingQuantity, grossBuyQuoteAmount,
                entryFeeQuoteValue, acquisitionCost, remainingCostBasis, realizedPnL, averageEntryPrice,
                highestPrice, highestProfitRate, highestProfitRateAt, openedAt, null, at, state);
    }

    /** Released cost and realized PnL are supplied by the later financial authority. */
    public Position applyExit(BigDecimal soldQuantity, BigDecimal releasedCostBasis,
            BigDecimal realizedPnLDelta, Instant executedAt, Instant processedAt) {
        if (state != PositionState.PENDING_EXIT) throw new IllegalStateException("no exit in progress");
        Portfolio.requirePositive(soldQuantity);
        Portfolio.requireNonnegative(releasedCostBasis, "releasedCostBasis");
        Objects.requireNonNull(realizedPnLDelta, "realizedPnLDelta");
        requireExecutionTime(executedAt, processedAt);
        if (soldQuantity.compareTo(remainingQuantity) > 0
                || releasedCostBasis.compareTo(remainingCostBasis) > 0) {
            throw new IllegalArgumentException("exit exceeds remaining position");
        }
        BigDecimal quantityLeft = remainingQuantity.subtract(soldQuantity);
        BigDecimal costLeft = remainingCostBasis.subtract(releasedCostBasis);
        if (quantityLeft.signum() == 0 && costLeft.signum() != 0) {
            throw new IllegalArgumentException("full exit requires complete cost-basis release");
        }
        boolean closed = quantityLeft.signum() == 0;
        return next(closed ? PositionState.CLOSED : PositionState.PENDING_EXIT, acquiredQuantity, quantityLeft,
                grossBuyQuoteAmount, entryFeeQuoteValue, acquisitionCost, costLeft,
                realizedPnL.add(realizedPnLDelta), averageEntryPrice, highestPrice, highestProfitRate,
                highestProfitRateAt, openedAt, closed ? executedAt : null, processedAt,
                closed ? null : preExitState);
    }

    public Position cancelExit(Instant at) {
        if (state != PositionState.PENDING_EXIT || remainingQuantity.signum() <= 0) {
            throw new IllegalStateException("no residual exit to cancel");
        }
        return next(preExitState, acquiredQuantity, remainingQuantity, grossBuyQuoteAmount,
                entryFeeQuoteValue, acquisitionCost, remainingCostBasis, realizedPnL, averageEntryPrice,
                highestPrice, highestProfitRate, highestProfitRateAt, openedAt, null, at, null);
    }

    /** Peak inputs come from accepted valuation facts; the aggregate never reads Market. */
    public Position updatePeak(BigDecimal price, BigDecimal profitRate, Instant observedAt, Instant processedAt) {
        if (state != PositionState.OPEN && state != PositionState.DEEP_HOLD && state != PositionState.PENDING_EXIT) {
            throw new IllegalStateException("position is not active");
        }
        Portfolio.requirePositive(price);
        Objects.requireNonNull(profitRate, "profitRate");
        requireExecutionTime(observedAt, processedAt);
        boolean higherProfit = highestProfitRate == null || profitRate.compareTo(highestProfitRate) > 0;
        return next(state, acquiredQuantity, remainingQuantity, grossBuyQuoteAmount, entryFeeQuoteValue,
                acquisitionCost, remainingCostBasis, realizedPnL, averageEntryPrice,
                highestPrice == null || price.compareTo(highestPrice) > 0 ? price : highestPrice,
                higherProfit ? profitRate : highestProfitRate,
                higherProfit ? observedAt : highestProfitRateAt, openedAt, null, processedAt, preExitState);
    }

    private Position next(PositionState nextState, BigDecimal acquired, BigDecimal remaining,
            BigDecimal gross, BigDecimal fee, BigDecimal cost, BigDecimal remainingCost,
            BigDecimal realized, BigDecimal average, BigDecimal peakPrice, BigDecimal peakProfit,
            Instant peakProfitAt, Instant open, Instant close, Instant at, PositionState prior) {
        requireProcessingTime(at);
        return new Position(positionId, portfolioId, symbol, strategyVersionId, entryTradingIntentId,
                exitDefinitionReference, nextState, acquired, remaining, gross, fee, cost, remainingCost,
                realized, average, peakPrice, peakProfit, peakProfitAt, createdAt, open, close, at,
                Math.addExact(revision, 1), prior);
    }

    private void requireProcessingTime(Instant at) {
        Objects.requireNonNull(at, "at");
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("processing time must be monotonic");
    }

    private void requireExecutionTime(Instant executedAt, Instant processedAt) {
        Objects.requireNonNull(executedAt, "executedAt");
        requireProcessingTime(processedAt);
        if (executedAt.isBefore(openedAt == null ? createdAt : openedAt)
                || executedAt.isAfter(processedAt)) {
            throw new IllegalArgumentException("invalid execution time");
        }
    }

    private static void requireText(String text, String name) {
        Objects.requireNonNull(text, name);
        if (text.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
    }
}
