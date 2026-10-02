package com.qsp.infrastructure.idempotency;

import com.qsp.common.time.QspClock;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Explicit PostgreSQL transaction boundary for local-only HTTP mutations. */
public final class IdempotentCommandExecutor {
    public record Result(LogicalResponse response, boolean replayed) {
    }

    private record Stored(String hash, String state, String executionClass, Integer status,
                          String contentType, String body, Instant expiresAt) {
    }

    private enum DbOperation {
        CLAIM("api.idempotency.claim"),
        FIND("api.idempotency.find"),
        COMPLETE("api.idempotency.complete");

        private final String name;

        DbOperation(String name) {
            this.name = name;
        }
    }

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;
    private final QspClock clock;
    private final Duration retention;
    private final Counter claims;
    private final Counter replays;
    private final Counter conflicts;
    private final Counter inProgress;
    private final Timer claimDb;
    private final Timer findDb;
    private final Timer completeDb;

    public IdempotentCommandExecutor(JdbcTemplate jdbc, PlatformTransactionManager manager,
                                     QspClock clock, Duration retention, MeterRegistry meters) {
        this.jdbc = Objects.requireNonNull(jdbc);
        this.transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        this.clock = Objects.requireNonNull(clock);
        Objects.requireNonNull(meters);
        if (retention == null || retention.isNegative() || retention.isZero()
                || retention.compareTo(Duration.ofDays(30)) > 0) {
            throw new IllegalArgumentException("Retention must be within 30 days");
        }
        this.retention = retention;
        this.claims = meters.counter("qsp.http.idempotency.claim");
        this.replays = meters.counter("qsp.http.idempotency.replay");
        this.conflicts = meters.counter("qsp.http.idempotency.conflict");
        this.inProgress = meters.counter("qsp.http.idempotency.in.progress");
        this.claimDb = dbTimer(meters, DbOperation.CLAIM);
        this.findDb = dbTimer(meters, DbOperation.FIND);
        this.completeDb = dbTimer(meters, DbOperation.COMPLETE);
    }

    private static Timer dbTimer(MeterRegistry meters, DbOperation operation) {
        return Timer.builder("qsp.db.operation")
                .tag("operationName", operation.name)
                .register(meters);
    }

    public Result executeLocalAtomic(String operationId, String keyHeader, String requestHash,
                                     Supplier<LogicalResponse> handler) {
        if (operationId == null || !operationId.matches("[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)+")
                || operationId.length() > 128 || requestHash == null || !requestHash.matches("[a-f0-9]{64}")) {
            throw new IllegalArgumentException("Invalid operation or fingerprint");
        }
        String keyHash = IdempotencyKey.parse(keyHeader).hash();
        Objects.requireNonNull(handler);
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("LOCAL_ATOMIC executor must own its transaction");
        }
        Result result = transaction.execute(ignored -> {
            Instant now = clock.now();
            int claimed = claimDb.record(() -> jdbc.update("""
                    INSERT INTO http_idempotency_record
                    (id, operation_id, idempotency_key, request_hash, state, execution_class,
                     created_at, expires_at, revision)
                    VALUES (?, ?, ?, ?, 'IN_PROGRESS', 'LOCAL_ATOMIC', ?, ?, 0)
                    ON CONFLICT (operation_id, idempotency_key) DO NOTHING
                    """, UUID.randomUUID(), operationId, keyHash, requestHash,
                    Timestamp.from(now), Timestamp.from(now.plus(retention))));
            if (claimed == 0) {
                Stored stored = findDb.record(() -> jdbc.queryForObject("""
                        SELECT request_hash, state, execution_class, response_status,
                               response_content_type, response_body, expires_at
                        FROM http_idempotency_record WHERE operation_id = ? AND idempotency_key = ?
                        """, (rs, row) -> new Stored(rs.getString(1), rs.getString(2), rs.getString(3),
                        (Integer) rs.getObject(4), rs.getString(5), rs.getString(6),
                        rs.getTimestamp(7) == null ? null : rs.getTimestamp(7).toInstant()),
                        operationId, keyHash));
                if (!requestHash.equals(stored.hash())) {
                    conflicts.increment();
                    throw IdempotencyException.keyReused();
                }
                if ("IN_PROGRESS".equals(stored.state())) {
                    inProgress.increment();
                }
                if (!IdempotencyExecutionClass.LOCAL_ATOMIC.name().equals(stored.executionClass())) {
                    throw IdempotencyException.recoveryRequired();
                }
                if ("IN_PROGRESS".equals(stored.state())) {
                    // A committed IN_PROGRESS row has no proof that its mutation was rolled back.
                    throw IdempotencyException.recoveryRequired();
                }
                if (stored.expiresAt() != null && !now.isBefore(stored.expiresAt())) {
                    throw IdempotencyException.expired();
                }
                return new Result(new LogicalResponse(stored.status(), stored.contentType(), stored.body()), true);
            }
            LogicalResponse response = Objects.requireNonNull(handler.get());
            String state = response.status() < 400 ? "COMPLETED" : "TERMINAL_RESPONSE";
            int updated = completeDb.record(() -> jdbc.update("""
                    UPDATE http_idempotency_record
                    SET state = ?, response_status = ?, response_content_type = ?, response_body = ?,
                        completed_at = ?, revision = revision + 1
                    WHERE operation_id = ? AND idempotency_key = ? AND state = 'IN_PROGRESS' AND revision = 0
                    """, state, response.status(), response.contentType(), response.body(),
                    Timestamp.from(clock.now()), operationId, keyHash));
            if (updated != 1) {
                throw new IllegalStateException("Idempotency claim lost");
            }
            return new Result(response, false);
        });
        Objects.requireNonNull(result);
        if (result.replayed()) {
            replays.increment();
        } else {
            claims.increment();
        }
        return result;
    }
}
