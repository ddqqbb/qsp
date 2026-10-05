package com.qsp.strategy.domain.context;

import com.qsp.strategy.domain.signal.InvalidSignalException;
import java.util.UUID;

/** Complete, non-null state partition identity. */
public record SignalStateScope(UUID strategyVersionId, String symbol, String interval,
        ExecutionMode executionMode, String runScope) {
    public SignalStateScope {
        if (strategyVersionId == null || symbol == null || symbol.isBlank()
                || interval == null || interval.isBlank() || executionMode == null
                || runScope == null || runScope.isBlank())
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
        String expected = switch (executionMode) {
            case LIVE -> "live";
            case PAPER -> "paper";
            case BACKTEST, SHADOW, EXPERIMENT -> {
                if (!runScope.matches("run:[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))
                    throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
                yield runScope;
            }
        };
        if (!expected.equals(runScope))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
    }

    public static SignalStateScope of(UUID version, String symbol, String interval,
            ExecutionMode mode, String runId) {
        if (mode == null) throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
        String runScope = switch (mode) {
            case LIVE -> {
                if (runId != null) throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
                yield "live";
            }
            case PAPER -> {
                if (runId != null) throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
                yield "paper";
            }
            case BACKTEST, SHADOW, EXPERIMENT -> {
                if (runId == null || runId.isBlank())
                    throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
                yield "run:" + runId;
            }
        };
        return new SignalStateScope(version, symbol, interval, mode, runScope);
    }
}
