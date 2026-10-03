package com.qsp.market.application;

import io.micrometer.core.instrument.MeterRegistry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Best-effort Market telemetry. Only meter operations belong inside its exception boundary. */
public final class MarketMetricRecorder {
    private static final Logger LOG = LoggerFactory.getLogger(MarketMetricRecorder.class);
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private MarketMetricRecorder() { }

    public static void increment(MeterRegistry registry, String name, String... tags) {
        if (registry == null) return;
        try {
            registry.counter(name, tags).increment();
        } catch (RuntimeException failure) {
            warn(name, "increment", failure);
        }
    }

    public static void register(String name, Runnable meterRegistration) {
        try {
            meterRegistration.run();
        } catch (RuntimeException failure) {
            warn(name, "register", failure);
        }
    }

    public static void recordDuration(MeterRegistry registry, String name, long startedNanos, String... tags) {
        if (registry == null) return;
        long elapsed = Math.max(0, System.nanoTime() - startedNanos);
        try {
            registry.timer(name, tags).record(elapsed, TimeUnit.NANOSECONDS);
        } catch (RuntimeException failure) {
            warn(name, "record", failure);
        }
    }

    public static <T> T timed(Supplier<T> businessOperation, MeterRegistry registry, String name, String... tags) {
        long started = System.nanoTime();
        try {
            return businessOperation.get();
        } finally {
            recordDuration(registry, name, started, tags);
        }
    }

    private static void warn(String name, String operation, RuntimeException failure) {
        if (WARNED.add(name + ':' + operation)) {
            try {
                LOG.warn("Market metric operation failed metric={} operation={} exceptionClass={}",
                        name, operation, failure.getClass().getSimpleName());
            } catch (RuntimeException ignored) {
                // Diagnostic logging must not replace the Market result either.
            }
        }
    }
}
