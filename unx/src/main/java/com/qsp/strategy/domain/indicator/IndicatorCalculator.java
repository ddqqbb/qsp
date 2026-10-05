package com.qsp.strategy.domain.indicator;

/** Pure calculation contract; implementations must not perform I/O or read time. */
public interface IndicatorCalculator {
    IndicatorType type();
    HistoryRequirement historyRequirement(IndicatorDefinition definition);
    IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition);
}
