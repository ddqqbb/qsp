package com.qsp.portfolio.api;

import java.util.Objects;

/** Explicit execution/run capital partition. LIVE always uses the persistent live scope. */
public record PortfolioScope(String executionMode, String runScope) {
    public PortfolioScope {
        Objects.requireNonNull(executionMode);
        Objects.requireNonNull(runScope);
        boolean valid = switch (executionMode) {
            case "LIVE" -> runScope.equals("live");
            case "PAPER" -> runScope.equals("paper");
            case "BACKTEST", "SHADOW", "EXPERIMENT" ->
                    runScope.matches("run:[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
            default -> false;
        };
        if (!valid) throw new IllegalArgumentException("invalid portfolio execution scope");
    }
}
