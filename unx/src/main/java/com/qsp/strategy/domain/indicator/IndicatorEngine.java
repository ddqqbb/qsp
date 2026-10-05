package com.qsp.strategy.domain.indicator;

import java.util.List;

public interface IndicatorEngine {
    IndicatorSnapshot calculate(IndicatorContext context, List<IndicatorRequirement> requirements);
}
