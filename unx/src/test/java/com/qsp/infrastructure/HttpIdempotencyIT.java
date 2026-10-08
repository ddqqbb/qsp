package com.qsp.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qsp.common.time.QspClock;
import com.qsp.QspApplication;
import com.qsp.infrastructure.idempotency.IdempotencyException;
import com.qsp.infrastructure.idempotency.IdempotencyKey;
import com.qsp.infrastructure.idempotency.IdempotentCommandExecutor;
import com.qsp.infrastructure.idempotency.LogicalResponse;
import com.qsp.infrastructure.idempotency.RequestFingerprint;
import com.qsp.infrastructure.web.ApiExceptionHandler;
import com.qsp.infrastructure.web.RequestContextFilter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import org.flywaydb.core.Flyway;
import org.slf4j.MDC;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HttpIdempotencyIT {
    private static final Instant NOW = Instant.parse("2026-10-02T00:00:00Z");
    private static final QspClock CLOCK = () -> NOW;
    private static PostgreSQLContainer<?> postgres;
    private static JdbcTemplate jdbc;
    private static IdempotentCommandExecutor executor;
    private static SimpleMeterRegistry meters;

    @BeforeAll
    static void start() {
        postgres = new PostgreSQLContainer<>("postgres:18.6");
        postgres.start();
        var flyway = Flyway.configure().dataSource(postgres.getJdbcUrl(),
                postgres.getUsername(), postgres.getPassword()).locations("classpath:db/migration").load();
        assertEquals(13, flyway.migrate().migrationsExecuted);
        assertTrue(flyway.validateWithResult().validationSuccessful);
        var source = new DriverManagerDataSource(postgres.getJdbcUrl(),
                postgres.getUsername(), postgres.getPassword());
        jdbc = new JdbcTemplate(source);
        meters = new SimpleMeterRegistry();
        executor = new IdempotentCommandExecutor(jdbc, new DataSourceTransactionManager(source),
                CLOCK, Duration.ofDays(7), meters);
        jdbc.execute("CREATE TABLE idempotency_test_mutation (id UUID PRIMARY KEY)");
    }

    @AfterAll
    static void stop() {
        if (meters != null) meters.close();
        if (postgres != null) postgres.stop();
    }

    private static String key() {
        return UUID.randomUUID().toString();
    }

    private static String hash(String value) {
        return RequestFingerprint.sha256("POST", "test.mutate", value);
    }

    @Test
    void atomicCommitReplayConflictAndTransportIdentity() {
        String key = key();
        String mutation = UUID.randomUUID().toString();
        AtomicInteger calls = new AtomicInteger();
        var first = executor.executeLocalAtomic("test.mutate", key, hash("same"), () -> {
            calls.incrementAndGet();
            jdbc.update("INSERT INTO idempotency_test_mutation (id) VALUES (?)", UUID.fromString(mutation));
            return new LogicalResponse(201, "application/json", "{\"resource\":\"" + mutation + "\"}");
        });
        String firstTransportRequestId = UUID.randomUUID().toString();
        String retryTransportRequestId = UUID.randomUUID().toString();
        var replay = executor.executeLocalAtomic("test.mutate", key, hash("same"), () -> {
            calls.incrementAndGet();
            throw new AssertionError("replay executed handler");
        });
        assertFalse(first.replayed());
        assertTrue(replay.replayed());
        assertEquals(first.response(), replay.response());
        assertNotEquals(firstTransportRequestId, retryTransportRequestId);
        assertEquals(1, calls.get());
        assertEquals(1, countMutation(mutation));
        assertEquals(1L, jdbc.queryForObject("SELECT revision FROM http_idempotency_record WHERE operation_id=? AND idempotency_key=?",
                Long.class, "test.mutate", IdempotencyKey.parse(key).hash()));
        assertEquals("IDEMPOTENCY_KEY_REUSED", assertThrows(IdempotencyException.class,
                () -> executor.executeLocalAtomic("test.mutate", key, hash("different"),
                        () -> new LogicalResponse(200, "application/json", "{}"))).errorCode());
        assertEquals(1, calls.get());
    }

    @Test
    void rollbackLeavesNoClaimAndSafeRetryCommits() {
        String key = key();
        String mutation = key();
        double claims = count("qsp.http.idempotency.claim");
        assertThrows(IllegalStateException.class, () -> executor.executeLocalAtomic(
                "test.mutate", key, hash("rollback"), () -> {
                    jdbc.update("INSERT INTO idempotency_test_mutation (id) VALUES (?)", UUID.fromString(mutation));
                    throw new IllegalStateException("test failure");
                }));
        assertEquals(0, countMutation(mutation));
        assertEquals(0, recordCount(key));
        assertEquals(claims, count("qsp.http.idempotency.claim"));
        executor.executeLocalAtomic("test.mutate", key, hash("rollback"), () -> {
            jdbc.update("INSERT INTO idempotency_test_mutation (id) VALUES (?)", UUID.fromString(mutation));
            return new LogicalResponse(200, "application/json", "{}");
        });
        assertEquals(1, countMutation(mutation));
        assertEquals(1, recordCount(key));
        assertEquals(claims + 1, count("qsp.http.idempotency.claim"));
    }

    @Test
    void countersAndDbOperationNamesReflectRealPersistenceWithoutRequestLabels() {
        String key = key();
        String fingerprint = hash("metered");
        AtomicInteger calls = new AtomicInteger();
        double claims = count("qsp.http.idempotency.claim");
        double replays = count("qsp.http.idempotency.replay");
        double conflicts = count("qsp.http.idempotency.conflict");
        double inProgress = count("qsp.http.idempotency.in.progress");
        long dbClaim = dbCount("api.idempotency.claim");
        long dbFind = dbCount("api.idempotency.find");
        long dbComplete = dbCount("api.idempotency.complete");

        String transportRequestId = UUID.randomUUID().toString();
        String transportCorrelationId = UUID.randomUUID().toString();
        try {
            MDC.put("requestId", transportRequestId);
            MDC.put("correlationId", transportCorrelationId);
            executor.executeLocalAtomic("test.mutate", key, fingerprint, () -> {
                calls.incrementAndGet();
                return new LogicalResponse(200, "application/json", "{}");
            });
        } finally {
            MDC.remove("requestId");
            MDC.remove("correlationId");
        }
        assertEquals(claims + 1, count("qsp.http.idempotency.claim"));
        assertEquals(dbClaim + 1, dbCount("api.idempotency.claim"));
        assertEquals(dbComplete + 1, dbCount("api.idempotency.complete"));

        assertTrue(executor.executeLocalAtomic("test.mutate", key, fingerprint, () -> {
            throw new AssertionError("replay executed handler");
        }).replayed());
        assertEquals(replays + 1, count("qsp.http.idempotency.replay"));
        assertEquals(1, calls.get());
        assertEquals(dbFind + 1, dbCount("api.idempotency.find"));

        assertEquals("IDEMPOTENCY_KEY_REUSED", assertThrows(IdempotencyException.class,
                () -> executor.executeLocalAtomic("test.mutate", key, hash("changed"),
                        () -> { throw new AssertionError("conflict executed handler"); })).errorCode());
        assertEquals(conflicts + 1, count("qsp.http.idempotency.conflict"));

        String activeKey = key();
        jdbc.update("""
                INSERT INTO http_idempotency_record
                (id, operation_id, idempotency_key, request_hash, state, execution_class,
                 created_at, expires_at, revision)
                VALUES (?, 'test.mutate', ?, ?, 'IN_PROGRESS', 'EXTERNAL_AMBIGUOUS', ?, ?, 0)
                """, UUID.randomUUID(), IdempotencyKey.parse(activeKey).hash(), fingerprint,
                Timestamp.from(NOW), Timestamp.from(NOW.plus(Duration.ofDays(7))));
        assertEquals("IDEMPOTENCY_RECOVERY_REQUIRED", assertThrows(IdempotencyException.class,
                () -> executor.executeLocalAtomic("test.mutate", activeKey, fingerprint,
                        () -> { throw new AssertionError("active duplicate executed handler"); })).errorCode());
        assertEquals(inProgress + 1, count("qsp.http.idempotency.in.progress"));
        assertEquals(1, calls.get());
        assertEquals(claims + 1, count("qsp.http.idempotency.claim"));

        Set<String> operationNames = meters.getMeters().stream()
                .filter(meter -> meter.getId().getName().equals("qsp.db.operation"))
                .map(meter -> meter.getId().getTag("operationName"))
                .collect(Collectors.toSet());
        assertEquals(Set.of("api.idempotency.claim", "api.idempotency.find",
                "api.idempotency.complete"), operationNames);
        assertTrue(meters.getMeters().stream().allMatch(meter -> meter.getId().getTags().stream()
                .allMatch(tag -> tag.getKey().equals("operationName")
                        && operationNames.contains(tag.getValue())
                        && !tag.getValue().contains(key)
                        && !tag.getValue().contains(activeKey)
                        && !tag.getValue().contains(transportRequestId)
                        && !tag.getValue().contains(transportCorrelationId)
                        && !tag.getValue().contains("SELECT"))));
        assertTrue(meters.getMeters().stream()
                .filter(meter -> meter.getId().getName().startsWith("qsp.http.idempotency."))
                .allMatch(meter -> meter.getId().getTags().isEmpty()
                        && !meter.getId().getName().endsWith("_total")));
    }

    private static double count(String name) {
        return meters.get(name).counter().count();
    }

    private static long dbCount(String operationName) {
        return meters.get("qsp.db.operation").tag("operationName", operationName).timer().count();
    }

    @Test
    void rejectionIsTerminalButInfrastructureFailureIsNot() {
        String key = key();
        var first = executor.executeLocalAtomic("test.mutate", key, hash("rejected"),
                () -> new LogicalResponse(422, "application/json", "{\"errorCode\":\"REJECTED\"}"));
        var replay = executor.executeLocalAtomic("test.mutate", key, hash("rejected"),
                () -> { throw new AssertionError("rejection rerun"); });
        assertEquals(first.response(), replay.response());
        assertEquals("TERMINAL_RESPONSE", jdbc.queryForObject(
                "SELECT state FROM http_idempotency_record WHERE operation_id=? AND idempotency_key=?",
                String.class, "test.mutate", IdempotencyKey.parse(key).hash()));
        String failureKey = key();
        assertThrows(IllegalArgumentException.class, () -> executor.executeLocalAtomic(
                "test.mutate", failureKey, hash("5xx"),
                () -> new LogicalResponse(500, "application/json", "{}")));
        assertEquals(0, recordCount(failureKey));
    }

    @Test
    void committedInProgressNeverGenericReexecutesForAnyClass() {
        for (String executionClass : new String[]{"LOCAL_ATOMIC", "DOMAIN_RECOVERABLE", "EXTERNAL_AMBIGUOUS"}) {
            String key = key();
            jdbc.update("""
                    INSERT INTO http_idempotency_record
                    (id, operation_id, idempotency_key, request_hash, state, execution_class,
                     created_at, expires_at, revision)
                    VALUES (?, 'test.mutate', ?, ?, 'IN_PROGRESS', ?, ?, ?, 0)
                    """, UUID.randomUUID(), IdempotencyKey.parse(key).hash(), hash("stale"),
                    executionClass, Timestamp.from(NOW.minus(Duration.ofDays(10))),
                    Timestamp.from(NOW.minus(Duration.ofDays(3))));
            AtomicInteger calls = new AtomicInteger();
            assertEquals("IDEMPOTENCY_RECOVERY_REQUIRED", assertThrows(IdempotencyException.class,
                    () -> executor.executeLocalAtomic("test.mutate", key, hash("stale"), () -> {
                        calls.incrementAndGet();
                        return new LogicalResponse(200, "application/json", "{}");
                    })).errorCode());
            assertEquals(0, calls.get());
            assertEquals(1, recordCount(key));
        }
    }

    @Test
    void postgresUniqueScopeTimestampsAndExpirationQuery() {
        String key = key();
        executor.executeLocalAtomic("test.mutate", key, hash("scope"),
                () -> new LogicalResponse(200, "application/json", "{}"));
        assertThrows(Exception.class, () -> jdbc.update("""
                INSERT INTO http_idempotency_record
                (id, operation_id, idempotency_key, request_hash, state, execution_class, created_at, revision)
                VALUES (?, 'test.mutate', ?, ?, 'IN_PROGRESS', 'LOCAL_ATOMIC', ?, 0)
                """, UUID.randomUUID(), IdempotencyKey.parse(key).hash(), hash("scope"), Timestamp.from(NOW)));
        executor.executeLocalAtomic("test.other", key,
                RequestFingerprint.sha256("POST", "test.other", "scope"),
                () -> new LogicalResponse(200, "application/json", "{}"));
        assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM http_idempotency_record WHERE idempotency_key=?",
                Integer.class, IdempotencyKey.parse(key).hash()));
        assertThrows(Exception.class, () -> jdbc.update(
                "UPDATE http_idempotency_record SET response_body=? WHERE operation_id='test.mutate' AND idempotency_key=?",
                "x".repeat(65_537), IdempotencyKey.parse(key).hash()));
        assertEquals(NOW, jdbc.queryForObject("SELECT created_at FROM http_idempotency_record WHERE operation_id='test.mutate' AND idempotency_key=?",
                (rs, row) -> rs.getTimestamp(1).toInstant(), IdempotencyKey.parse(key).hash()));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM http_idempotency_record WHERE operation_id='test.mutate' AND idempotency_key=? AND expires_at < ?",
                Integer.class, IdempotencyKey.parse(key).hash(), Timestamp.from(NOW.plus(Duration.ofDays(8)))));
    }

    @Test
    void sameKeyConcurrentRequestsExecuteOneHandler() throws Exception {
        String key = key();
        AtomicInteger calls = new AtomicInteger();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> executor.executeLocalAtomic("test.mutate", key, hash("concurrent"), () -> {
                calls.incrementAndGet();
                entered.countDown();
                await(release);
                return new LogicalResponse(200, "application/json", "{\"ok\":true}");
            }));
            assertTrue(entered.await(10, TimeUnit.SECONDS));
            CountDownLatch secondStarted = new CountDownLatch(1);
            var second = pool.submit(() -> {
                secondStarted.countDown();
                return executor.executeLocalAtomic("test.mutate", key, hash("concurrent"), () -> {
                    calls.incrementAndGet();
                    throw new AssertionError("duplicate handler");
                });
            });
            assertTrue(secondStarted.await(10, TimeUnit.SECONDS));
            assertThrows(TimeoutException.class, () -> second.get(100, TimeUnit.MILLISECONDS));
            release.countDown();
            assertFalse(first.get(10, TimeUnit.SECONDS).replayed());
            assertTrue(second.get(10, TimeUnit.SECONDS).replayed());
            assertEquals(1, calls.get());
        } finally {
            release.countDown();
        }
    }

    @Test
    void differentKeysCanExecuteIndependently() throws Exception {
        CountDownLatch bothEntered = new CountDownLatch(2);
        CountDownLatch release = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> executeParallel(key(), bothEntered, release));
            var second = pool.submit(() -> executeParallel(key(), bothEntered, release));
            assertTrue(bothEntered.await(10, TimeUnit.SECONDS));
            release.countDown();
            assertFalse(first.get(10, TimeUnit.SECONDS).replayed());
            assertFalse(second.get(10, TimeUnit.SECONDS).replayed());
        } finally {
            release.countDown();
        }
    }

    @Test
    void optInHttpAdapterReplaysLogicalResultWithFreshRequestId() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new FixtureController())
                .setControllerAdvice(new ApiExceptionHandler(CLOCK))
                .addFilters(new RequestContextFilter()).build();
        String key = key();
        var first = mvc.perform(post("/api/v1/_test/idempotency")
                        .header("Idempotency-Key", key).param("value", "fixture"))
                .andExpect(status().isCreated()).andReturn().getResponse();
        var replay = mvc.perform(post("/api/v1/_test/idempotency")
                        .header("Idempotency-Key", key).param("value", "fixture"))
                .andExpect(status().isCreated()).andReturn().getResponse();
        assertNotEquals(first.getHeader("X-Request-Id"), replay.getHeader("X-Request-Id"));
        assertEquals(first.getContentAsString(), replay.getContentAsString());
        assertEquals("application/json", replay.getContentType());
        mvc.perform(post("/api/v1/_test/idempotency")
                        .header("Idempotency-Key", key).param("value", "changed"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/_test/idempotency")
                        .header("Idempotency-Key", "bad key").param("value", "fixture"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/_test/idempotency")
                        .header("Idempotency-Key", "a".repeat(129)).param("value", "fixture"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void localProfileWiresExecutorAfterDatasource() {
        try (var context = new SpringApplicationBuilder(QspApplication.class)
                .profiles("local").web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + postgres.getJdbcUrl(),
                        "--spring.datasource.username=" + postgres.getUsername(),
                        "--spring.datasource.password=" + postgres.getPassword())) {
            assertTrue(context.containsBean("idempotentCommandExecutor"));
        }
    }

    @RestController
    public static class FixtureController {
        @PostMapping("/api/v1/_test/idempotency")
        public ResponseEntity<String> mutate(@RequestHeader("Idempotency-Key") String key,
                                              @RequestParam String value) {
            var result = executor.executeLocalAtomic("test.mutate", key, hash(value),
                    () -> new LogicalResponse(201, "application/json", "{\"result\":\"fixture\"}"));
            return ResponseEntity.status(result.response().status()).contentType(MediaType.APPLICATION_JSON)
                    .body(result.response().body());
        }
    }

    private static IdempotentCommandExecutor.Result executeParallel(String key, CountDownLatch entered,
                                                                     CountDownLatch release) {
        return executor.executeLocalAtomic("test.mutate", key, hash("independent"), () -> {
            entered.countDown();
            await(release);
            return new LogicalResponse(200, "application/json", "{}");
        });
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) throw new AssertionError("barrier timed out");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AssertionError(exception);
        }
    }

    private static int recordCount(String key) {
        return jdbc.queryForObject("SELECT count(*) FROM http_idempotency_record WHERE operation_id='test.mutate' AND idempotency_key=?",
                Integer.class, IdempotencyKey.parse(key).hash());
    }

    private static int countMutation(String id) {
        return jdbc.queryForObject("SELECT count(*) FROM idempotency_test_mutation WHERE id=?",
                Integer.class, UUID.fromString(id));
    }
}
