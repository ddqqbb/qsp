package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

/** Pure, deterministic evaluation of only the declared definitions. */
public final class DefaultIndicatorEngine implements IndicatorEngine {
    private final IndicatorCalculatorRegistry registry;
    private final IndicatorObservation observation;

    public DefaultIndicatorEngine(IndicatorCalculatorRegistry registry) {
        this(registry, IndicatorObservation.NONE);
    }

    public DefaultIndicatorEngine(IndicatorCalculatorRegistry registry, IndicatorObservation observation) {
        this.registry = Objects.requireNonNull(registry);
        this.observation = Objects.requireNonNull(observation);
    }

    @Override
    public IndicatorSnapshot calculate(IndicatorContext context, List<IndicatorRequirement> requirements) {
        Objects.requireNonNull(context);
        validateMarketInput(context);
        var entries = IndicatorRequirements.canonical(requirements);
        var results = new TreeMap<IndicatorKey, IndicatorResult>();
        boolean requiredFailed = false;
        boolean requiredNotReady = false;
        boolean optionalUnavailable = false;
        for (var entry : entries.values()) {
            var definition = entry.definition();
            long started = System.nanoTime(); // elapsed telemetry only; never business time
            Throwable cause = null;
            IndicatorResult result;
            try {
                var calculator = registry.resolve(definition.type());
                var history = calculator.historyRequirement(definition);
                if (history == null)
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
                int requiredBars = history.totalClosedBars();
                if (historyReady(context, requiredBars)) {
                    try {
                        result = calculator.calculate(context, definition);
                        if (result == null)
                            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
                    } catch (RuntimeException exception) {
                        cause = exception;
                        result = IndicatorResult.failed(IndicatorFailure.CALCULATION_FAILED, "calculator exception");
                    }
                } else {
                    result = IndicatorResult.notReady(historyFailure(context, requiredBars),
                            "required CLOSED window unavailable");
                }
            } catch (InvalidIndicatorException exception) {
                cause = exception;
                result = IndicatorResult.failed(exception.reason() == InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR
                        ? IndicatorFailure.UNSUPPORTED_INDICATOR : IndicatorFailure.INVALID_PARAMETERS,
                        exception.reason().name());
            } catch (RuntimeException exception) {
                cause = exception;
                result = IndicatorResult.failed(IndicatorFailure.CALCULATION_FAILED, "calculator exception");
            }
            results.put(definition.key(), result);
            if (entry.required()) {
                requiredFailed |= result.status() == IndicatorStatus.FAILED;
                requiredNotReady |= result.status() == IndicatorStatus.NOT_READY;
            } else {
                optionalUnavailable |= result.status() != IndicatorStatus.READY;
            }
            try {
                observation.calculated(context, definition, result, System.nanoTime() - started, cause);
            } catch (RuntimeException ignored) {
                // Telemetry cannot become business authority.
            }
        }
        var status = requiredFailed ? IndicatorSnapshotStatus.FAILED
                : requiredNotReady ? IndicatorSnapshotStatus.NOT_READY
                : optionalUnavailable ? IndicatorSnapshotStatus.PARTIALLY_READY
                : IndicatorSnapshotStatus.READY;
        return new IndicatorSnapshot(context.strategyVersionId(), context.symbol(), context.interval(),
                context.asOfKlineOpenTime(), status, results);
    }

    private static void validateMarketInput(IndicatorContext context) {
        var klines = context.closedKlines();
        MarketKlineView previous = null;
        for (var kline : klines) {
            if (kline.state() != MarketKlineState.CLOSED || !context.symbol().equals(kline.symbol())
                    || !context.interval().equals(kline.interval())
                    || kline.openTime().isAfter(context.asOfKlineOpenTime())
                    || previous != null && !kline.openTime().isAfter(previous.openTime()))
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            previous = kline;
        }
    }

    private static boolean historyReady(IndicatorContext context, int count) {
        var klines = context.closedKlines();
        if (klines.size() < count || !klines.getLast().openTime().equals(context.asOfKlineOpenTime()))
            return false;
        for (int index = klines.size() - count + 1; index < klines.size(); index++) {
            if (!Duration.between(klines.get(index - 1).openTime(), klines.get(index).openTime())
                    .equals(context.intervalDuration()))
                return false;
        }
        return true;
    }

    private static IndicatorFailure historyFailure(IndicatorContext context, int count) {
        var klines = context.closedKlines();
        if (klines.size() < count || klines.isEmpty()
                || !klines.getLast().openTime().equals(context.asOfKlineOpenTime()))
            return IndicatorFailure.INSUFFICIENT_HISTORY;
        return IndicatorFailure.INVALID_MARKET_INPUT;
    }
}
