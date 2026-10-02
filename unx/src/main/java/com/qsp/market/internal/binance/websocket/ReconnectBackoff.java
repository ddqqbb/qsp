package com.qsp.market.internal.binance.websocket;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.util.function.DoubleSupplier;

/** Attempt numbers start at one. Jitter is symmetric and clipped to configured bounds. */
final class ReconnectBackoff {
    private static final BigInteger BILLION = BigInteger.valueOf(1_000_000_000L);
    private final Duration initial;
    private final Duration maximum;
    private final double jitterRatio;
    private final DoubleSupplier random;

    ReconnectBackoff(Duration initial, Duration maximum, double jitterRatio, DoubleSupplier random) {
        if (initial == null || initial.isZero() || initial.isNegative() || maximum == null
                || maximum.compareTo(initial) < 0 || !Double.isFinite(jitterRatio)
                || jitterRatio < 0 || jitterRatio > 0.25) {
            throw new IllegalArgumentException("Invalid reconnect backoff");
        }
        this.initial = initial;
        this.maximum = maximum;
        this.jitterRatio = jitterRatio;
        this.random = java.util.Objects.requireNonNull(random);
    }

    Duration baseDelay(int attempt) {
        if (attempt < 1) throw new IllegalArgumentException("attempt must be positive");
        Duration delay = initial;
        for (int i = 1; i < attempt && delay.compareTo(maximum) < 0; i++) {
            try {
                delay = delay.multipliedBy(2);
            } catch (ArithmeticException overflow) {
                return maximum;
            }
        }
        return delay.compareTo(maximum) > 0 ? maximum : delay;
    }

    Duration delay(int attempt) {
        Duration base = baseDelay(attempt);
        if (jitterRatio == 0) return base;
        double sample = random.getAsDouble();
        if (!Double.isFinite(sample) || sample < 0 || sample >= 1) {
            throw new IllegalStateException("Jitter source must return [0,1)");
        }
        BigInteger baseNanos = nanos(base);
        BigDecimal factor = BigDecimal.valueOf(1 + (sample * 2 - 1) * jitterRatio);
        BigInteger value = new BigDecimal(baseNanos).multiply(factor).toBigInteger();
        value = value.max(nanos(initial)).min(nanos(maximum));
        BigInteger[] parts = value.divideAndRemainder(BILLION);
        return Duration.ofSeconds(parts[0].longValueExact(), parts[1].longValueExact());
    }

    private static BigInteger nanos(Duration duration) {
        return BigInteger.valueOf(duration.getSeconds()).multiply(BILLION)
                .add(BigInteger.valueOf(duration.getNano()));
    }
}
