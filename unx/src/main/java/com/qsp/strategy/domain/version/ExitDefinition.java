package com.qsp.strategy.domain.version;

import java.math.BigDecimal;
import java.util.Objects;

/** Strategy policy only; realized PnL and financial authority belong to M4. */
public sealed interface ExitDefinition permits ExitDefinition.FixedProfit,
        ExitDefinition.SignalAndProfit, ExitDefinition.TrailingProfit, ExitDefinition.TrailingProfitV2 {
    ExitMode mode();

    record FixedProfit(BigDecimal minProfitRate) implements ExitDefinition {
        public FixedProfit { minProfitRate = nonnegative(minProfitRate); }
        @Override public ExitMode mode() { return ExitMode.FIXED_PROFIT; }
    }

    record SignalAndProfit(BigDecimal minProfitRate) implements ExitDefinition {
        public SignalAndProfit { minProfitRate = nonnegative(minProfitRate); }
        @Override public ExitMode mode() { return ExitMode.SIGNAL_AND_PROFIT; }
    }

    record TrailingProfit(BigDecimal activationRate, BigDecimal drawdownRate) implements ExitDefinition {
        public TrailingProfit {
            activationRate = positive(activationRate);
            drawdownRate = positive(drawdownRate);
        }
        @Override public ExitMode mode() { return ExitMode.TRAILING_PROFIT; }
    }

    /** Frozen v2 wire only. Trailing execution and peak lifecycle belong to W08-B02. */
    record TrailingProfitV2(BigDecimal activationProfitRate, BigDecimal trailingDrawdownRate,
            BigDecimal minimumExitProfitRate, boolean requireSellSignal) implements ExitDefinition {
        public TrailingProfitV2 {
            activationProfitRate = nonnegative(activationProfitRate);
            trailingDrawdownRate = positive(trailingDrawdownRate);
            minimumExitProfitRate = nonnegative(minimumExitProfitRate);
        }
        @Override public ExitMode mode() { return ExitMode.TRAILING_PROFIT; }
    }

    private static BigDecimal positive(BigDecimal value) {
        Objects.requireNonNull(value, "rate");
        if (value.signum() <= 0) throw new IllegalArgumentException("rate must be positive");
        return value.stripTrailingZeros();
    }

    private static BigDecimal nonnegative(BigDecimal value) {
        Objects.requireNonNull(value, "rate");
        if (value.signum() < 0) throw new IllegalArgumentException("rate must be nonnegative");
        return value.stripTrailingZeros();
    }
}
