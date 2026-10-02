package com.qsp.market.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Supported UTC candle intervals, independent of provider transport tokens. */
public enum MarketInterval {
    ONE_MINUTE("1m", Duration.ofMinutes(1)),
    FIVE_MINUTES("5m", Duration.ofMinutes(5)),
    FIFTEEN_MINUTES("15m", Duration.ofMinutes(15)),
    THIRTY_MINUTES("30m", Duration.ofMinutes(30)),
    ONE_HOUR("1h", Duration.ofHours(1)),
    FOUR_HOURS("4h", Duration.ofHours(4)),
    ONE_DAY("1d", Duration.ofDays(1));

    private final String externalValue;
    private final Duration duration;

    MarketInterval(String externalValue, Duration duration) {
        this.externalValue = externalValue;
        this.duration = duration;
    }

    public String externalValue() {
        return externalValue;
    }

    public Duration duration() {
        return duration;
    }

    public Instant nextOpenTime(Instant openTime) {
        return Objects.requireNonNull(openTime, "openTime").plus(duration);
    }

    public static MarketInterval fromExternalValue(String value) {
        Objects.requireNonNull(value, "value");
        for (MarketInterval interval : values()) {
            if (interval.externalValue.equals(value)) {
                return interval;
            }
        }
        throw new IllegalArgumentException("Unsupported market interval: " + value);
    }
}
