package com.qsp.market.internal.binance.websocket;

import java.time.Duration;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

interface ReconnectScheduler extends AutoCloseable {
    Cancellable schedule(Runnable task, Duration delay);
    @Override void close();

    interface Cancellable { void cancel(); }

    final class ExecutorScheduler implements ReconnectScheduler {
        private final ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(1, task -> {
            Thread thread = new Thread(task, "qsp-market-reconnect");
            thread.setDaemon(true);
            return thread;
        });

        ExecutorScheduler() { executor.setRemoveOnCancelPolicy(true); }

        @Override public Cancellable schedule(Runnable task, Duration delay) {
            long nanos;
            try { nanos = delay.toNanos(); }
            catch (ArithmeticException overflow) { nanos = Long.MAX_VALUE; }
            var future = executor.schedule(task, nanos, TimeUnit.NANOSECONDS);
            return () -> future.cancel(false);
        }

        @Override public void close() { executor.shutdownNow(); }
    }
}
