package com.qsp.strategy.domain.context;

import com.qsp.market.api.MarketSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorSnapshot;
import com.qsp.strategy.domain.signal.SignalSnapshot;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.qsp.strategy.domain.context.InvalidStrategyContextException.Reason;

/** One frozen evaluation input. Construction validates scope and temporal ordering. */
public record StrategyContext(MarketSnapshot marketSnapshot, IndicatorSnapshot indicatorSnapshot,
        SignalSnapshot signalSnapshot, List<PositionContext> positionContexts,
        PortfolioContext portfolioContext, StrategyConfigSnapshot strategyConfigSnapshot,
        Optional<OptionalAISnapshot> optionalAISnapshot, TimeContext timeContext,
        ExecutionMode executionMode) {
    public StrategyContext {
        if (marketSnapshot == null || indicatorSnapshot == null || signalSnapshot == null
                || positionContexts == null || portfolioContext == null || strategyConfigSnapshot == null
                || optionalAISnapshot == null || timeContext == null || executionMode == null) {
            throw invalid(Reason.MISSING_PART);
        }
        if (positionContexts.stream().anyMatch(Objects::isNull)) throw invalid(Reason.MISSING_PART);
        positionContexts = List.copyOf(positionContexts);
        if (!timeContext.marketTime().equals(marketSnapshot.marketTime())) {
            throw invalid(Reason.MARKET_TIME_MISMATCH);
        }
        if (!marketSnapshot.symbol().equals(indicatorSnapshot.symbol())
                || !marketSnapshot.symbol().equals(signalSnapshot.symbol())
                || positionContexts.stream().anyMatch(p -> !marketSnapshot.symbol().equals(p.symbol()))) {
            throw invalid(Reason.SYMBOL_MISMATCH);
        }
        if (!marketSnapshot.interval().equals(indicatorSnapshot.interval())
                || !marketSnapshot.interval().equals(signalSnapshot.interval())) {
            throw invalid(Reason.INTERVAL_MISMATCH);
        }
        if (!strategyConfigSnapshot.strategyVersionId().equals(indicatorSnapshot.strategyVersionId())
                || !strategyConfigSnapshot.strategyVersionId().equals(signalSnapshot.strategyVersionId())) {
            throw invalid(Reason.STRATEGY_VERSION_MISMATCH);
        }
        if (indicatorSnapshot.asOfKlineOpenTime().isAfter(marketSnapshot.asOfKlineOpenTime())) {
            throw invalid(Reason.FUTURE_INDICATOR);
        }
        if (signalSnapshot.asOfKlineOpenTime().isAfter(marketSnapshot.asOfKlineOpenTime())) {
            throw invalid(Reason.FUTURE_SIGNAL);
        }
        if (positionContexts.stream().anyMatch(p -> p.openedAt().isAfter(timeContext.marketTime()))) {
            throw invalid(Reason.FUTURE_POSITION);
        }
    }

    private static InvalidStrategyContextException invalid(Reason reason) {
        return new InvalidStrategyContextException(reason);
    }
}
