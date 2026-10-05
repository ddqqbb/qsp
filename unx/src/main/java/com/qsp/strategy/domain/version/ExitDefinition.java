package com.qsp.strategy.domain.version;

import java.math.BigDecimal;
import java.util.Objects;

/** Strategy policy only; realized PnL and financial authority belong to M4. */
public sealed interface ExitDefinition permits ExitDefinition.FixedProfit,
        ExitDefinition.SignalAndProfit, ExitDefinition.TrailingProfit {
    ExitMode mode();

    record FixedProfit(BigDecimal minProfitRate) implements ExitDefinition {
        public FixedProfit { minProfitRate = positive(minProfitRate); }
        @Override public ExitMode mode() { return ExitMode.FIXED_PROFIT; }
    }

    record SignalAndProfit(BigDecimal minProfitRate) implements ExitDefinition {
        public SignalAndProfit { minProfitRate = positive(minProfitRate); }
        @Override public ExitMode mode() { return ExitMode.SIGNAL_AND_PROFIT; }
    }

    record TrailingProfit(BigDecimal activationRate, BigDecimal drawdownRate) implements ExitDefinition {
        public TrailingProfit {
            activationRate = positive(activationRate);
            drawdownRate = positive(drawdownRate);
        }
        @Override public ExitMode mode() { return ExitMode.TRAILING_PROFIT; }
    }

    private static BigDecimal positive(BigDecimal value) {
        Objects.requireNonNull(value, "rate");
        if (value.signum() <= 0) throw new IllegalArgumentException("rate must be positive");
        return value.stripTrailingZeros();
    }
}
