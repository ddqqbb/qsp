package com.qsp.strategy.domain.signal;

public interface SignalEngine {
    SignalSnapshot evaluate(SignalContext context, SignalDefinition definition);
}
