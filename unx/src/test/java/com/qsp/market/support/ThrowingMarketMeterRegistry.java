package com.qsp.market.support;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import io.micrometer.core.instrument.distribution.pause.PauseDetector;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.function.ToDoubleFunction;

/** Deterministic failures at Micrometer registration and meter-operation boundaries. */
public final class ThrowingMarketMeterRegistry extends SimpleMeterRegistry implements AutoCloseable {
    public enum Failure { REGISTER, INCREMENT, RECORD }

    private final String target;
    private final Failure failure;

    public ThrowingMarketMeterRegistry(String target, Failure failure) {
        this.target = target;
        this.failure = failure;
    }

    @Override protected Counter newCounter(Meter.Id id) {
        if (!id.getName().equals(target)) return super.newCounter(id);
        if (failure == Failure.REGISTER) throw fault();
        Counter delegate = super.newCounter(id);
        if (failure != Failure.INCREMENT) return delegate;
        return (Counter) Proxy.newProxyInstance(Counter.class.getClassLoader(), new Class<?>[]{Counter.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("increment")) throw fault();
                    return invoke(delegate, method, args);
                });
    }

    @Override protected Timer newTimer(Meter.Id id, DistributionStatisticConfig config, PauseDetector detector) {
        if (!id.getName().equals(target)) return super.newTimer(id, config, detector);
        if (failure == Failure.REGISTER) throw fault();
        Timer delegate = super.newTimer(id, config, detector);
        if (failure != Failure.RECORD) return delegate;
        return (Timer) Proxy.newProxyInstance(Timer.class.getClassLoader(), new Class<?>[]{Timer.class},
                (proxy, method, args) -> {
                    if (method.getName().startsWith("record")) throw fault();
                    return invoke(delegate, method, args);
                });
    }

    @Override protected <T> Gauge newGauge(Meter.Id id, T object, ToDoubleFunction<T> valueFunction) {
        if (id.getName().equals(target) && failure == Failure.REGISTER) throw fault();
        return super.newGauge(id, object, valueFunction);
    }

    private static Object invoke(Object delegate, java.lang.reflect.Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(delegate, args);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }

    private static IllegalStateException fault() { return new IllegalStateException("injected metric failure"); }
}
