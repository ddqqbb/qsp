package com.qsp.strategy.domain.signal;

import java.util.List;

/** Pure versioned rule implementation; may inspect only frozen SignalContext and resolved inputs. */
public interface SignalComponentEvaluator {
    String evaluatorId();
    SignalScore evaluate(SignalContext context, ComponentDefinition definition,
            List<IndicatorReference> requiredIndicators);
}
