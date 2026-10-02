# Backend Time Conventions

- `QspClock` in `com.qsp.common.time` is the injectable source of current business time. The sole production bean is `SystemQspClock` in `com.qsp.infrastructure.time`, backed by `Clock.systemUTC()`.
- Tests may construct `MutableTestQspClock` directly to fix or advance time exactly. Deterministic business-time tests do not use `Thread.sleep`.
- Canonical business, event, and audit timestamps use `Instant` and UTC. External event timestamps remain external facts; they are not replaced with processing time.
- `LocalDateTime` is for explicitly local calendar semantics only, never canonical event, audit, exchange, or persisted universal timestamps.
- API timestamps use ISO-8601 offset-aware `Instant` strings such as `2026-09-30T12:34:56.789Z`, not epoch milliseconds by default. Persisted canonical instants use PostgreSQL `TIMESTAMPTZ`; the W07 technical table and W05 PostgreSQL integration probe verify this mapping.
- `QspClock.now()` is wall-clock business time and is **not guaranteed monotonic**. Latency, elapsed timeouts, and performance durations use a monotonic source where required, rather than subtracting wall-clock instants.
- NTP synchronization, exchange clock offset, ClockHealth, and ClockSafety are deferred to their designated later batches.
