package com.qsp.market.internal.recovery;

import com.qsp.market.application.RecoveryRetryWaiter;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Bounded synchronous wait; owns no executor, queue, or background thread. */
public final class TimedRecoveryRetryWaiter implements RecoveryRetryWaiter {
    @Override
    public void await(Duration delay) {
        try {
            new CountDownLatch(1).await(delay.toNanos(), TimeUnit.NANOSECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Market recovery retry interrupted", exception);
        }
    }
}
