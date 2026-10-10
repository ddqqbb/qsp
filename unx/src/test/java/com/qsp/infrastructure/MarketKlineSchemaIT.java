package com.qsp.infrastructure;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

class MarketKlineSchemaIT {

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");
    private static final Instant OPEN = Instant.parse("2026-10-02T00:00:00Z");
    private static final Instant CLOSE = Instant.parse("2026-10-02T00:01:00Z");
    private static final Instant RECEIVED = Instant.parse("2026-10-02T00:01:02.123456Z");
    private static final String INSERT_COLUMNS = "id,symbol,interval,open_time,close_time,"
            + "open_price,high_price,low_price,close_price,base_volume,quote_volume,trade_count,"
            + "taker_buy_base_volume,taker_buy_quote_volume,state,source,source_event_time,"
            + "first_received_at,last_received_at,closed_at,created_at,updated_at";

    @BeforeAll
    static void migrate() {
        POSTGRES.start();
        var flyway = Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .load();
        assertEquals(19, flyway.migrate().migrationsExecuted);
        assertTrue(flyway.validateWithResult().validationSuccessful);
    }

    @AfterAll
    static void stop() {
        POSTGRES.stop();
    }

    @Test
    void schemaHasRequiredTypesConstraintsAndIndexes() throws Exception {
        try (var connection = connection()) {
            var dsl = DSL.using(connection, SQLDialect.POSTGRES);
            assertTrue(dsl.fetchValue("SHOW server_version").toString().startsWith("18."));
            assertEquals("market_kline", dsl.fetchValue("SELECT to_regclass('public.market_kline')::text"));
            var columns = dsl.fetch("SELECT column_name, data_type, is_nullable, numeric_precision, numeric_scale "
                    + "FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'market_kline'")
                    .intoMaps();
            assertEquals(23, columns.size());
            var expectedColumns = new java.util.HashSet<>(Set.of(INSERT_COLUMNS.split(",")));
            expectedColumns.add("first_accepted_closed_at");
            assertEquals(expectedColumns, columns.stream()
                    .map(column -> (String) column.get("column_name")).collect(Collectors.toSet()));
            for (var column : columns) {
                String name = (String) column.get("column_name");
                String type = (String) column.get("data_type");
                if (name.endsWith("_price") || name.endsWith("_volume")) {
                    assertEquals("numeric", type, name);
                    assertEquals(null, column.get("numeric_scale"), name + " must have no fixed scale");
                }
                if (name.endsWith("_time") || name.endsWith("_at")) {
                    assertEquals("timestamp with time zone", type, name);
                }
                if (name.equals("source_event_time") || name.equals("closed_at")
                        || name.equals("first_accepted_closed_at")) {
                    assertEquals("YES", column.get("is_nullable"), name);
                } else {
                    assertEquals("NO", column.get("is_nullable"), name);
                }
            }
            assertEquals("uuid", dsl.fetchValue("SELECT data_type FROM information_schema.columns "
                    + "WHERE table_name='market_kline' AND column_name='id'"));
            assertEquals("bigint", dsl.fetchValue("SELECT data_type FROM information_schema.columns "
                    + "WHERE table_name='market_kline' AND column_name='trade_count'"));
            assertNotNull(MARKET_KLINE.getPrimaryKey());
            assertEquals("market_kline_pkey", MARKET_KLINE.getPrimaryKey().getName());
            assertEquals("market_kline_natural_uk", MARKET_KLINE.getKeys().stream()
                    .filter(key -> key.getName().equals("market_kline_natural_uk")).findFirst().orElseThrow().getName());
            var constraints = dsl.fetch("SELECT conname, pg_get_constraintdef(oid) AS definition "
                    + "FROM pg_constraint WHERE conrelid = 'market_kline'::regclass").intoMaps();
            assertTrue(constraints.stream().anyMatch(row -> row.get("conname").equals("market_kline_natural_uk")
                    && row.get("definition").toString().replace("\"", "")
                            .contains("UNIQUE (symbol, interval, open_time)")));
            for (String name : new String[] {"market_kline_time_ck", "market_kline_ohlc_ck",
                    "market_kline_volume_ck", "market_kline_trade_count_ck", "market_kline_state_ck"}) {
                assertTrue(constraints.stream().anyMatch(row -> row.get("conname").equals(name)), name);
            }
            var indexes = dsl.fetch("SELECT indexname, indexdef FROM pg_indexes WHERE tablename='market_kline'").intoMaps();
            assertTrue(indexes.stream().anyMatch(row -> row.get("indexname").equals("market_kline_natural_uk")));
            assertTrue(indexes.stream().anyMatch(row -> row.get("indexname").equals("market_kline_closed_open_time_idx")
                    && row.get("indexdef").toString().replace("\"", "")
                            .contains("(symbol, interval, state, open_time DESC)")));
            assertEquals(23, MARKET_KLINE.fields().length);
            assertEquals(BigDecimal.class, MARKET_KLINE.OPEN_PRICE.getType());
            assertEquals(OffsetDateTime.class, MARKET_KLINE.OPEN_TIME.getType());
        }
    }

    @Test
    void naturalIdentityAndStateAreEnforced() throws Exception {
        try (var connection = connection()) {
            var first = fixture();
            insert(connection, first);
            var duplicate = fixture();
            assertSqlState("23505", () -> insert(connection, duplicate));
            var closed = fixture();
            closed.put("symbol", "ETHUSDT");
            closed.put("state", "CLOSED");
            closed.put("closed_at", at(RECEIVED));
            insert(connection, closed);
            var storedClosedAt = DSL.using(connection, SQLDialect.POSTGRES).select(MARKET_KLINE.CLOSED_AT)
                    .from(MARKET_KLINE).where(MARKET_KLINE.ID.eq((UUID) closed.get("id"))).fetchOne(MARKET_KLINE.CLOSED_AT);
            assertEquals(RECEIVED, storedClosedAt.toInstant());
            var invalid = fixture();
            invalid.put("symbol", "SOLUSDT");
            invalid.put("state", "FINAL");
            assertSqlState("23514", () -> insert(connection, invalid));
        }
    }

    @Test
    void timePriceVolumeAndTradeCountChecksRejectInvalidFacts() throws Exception {
        var changes = Map.<String, Object>ofEntries(
                Map.entry("open_time", at(CLOSE)),
                Map.entry("open_price", BigDecimal.ZERO),
                Map.entry("high_price_zero", BigDecimal.ZERO),
                Map.entry("low_price_zero", BigDecimal.ZERO),
                Map.entry("close_price_zero", BigDecimal.ZERO),
                Map.entry("high_price", new BigDecimal("9")),
                Map.entry("low_price", new BigDecimal("11")),
                Map.entry("close_price", new BigDecimal("-1")),
                Map.entry("base_volume", new BigDecimal("-1")),
                Map.entry("quote_volume", new BigDecimal("-1")),
                Map.entry("taker_buy_base_volume", new BigDecimal("-1")),
                Map.entry("taker_buy_quote_volume", new BigDecimal("-1")),
                Map.entry("trade_count", -1L));
        try (var connection = connection()) {
            for (var change : changes.entrySet()) {
                var row = fixture();
                row.put(change.getKey().replace("_zero", ""), change.getValue());
                assertSqlState("23514", () -> insert(connection, row));
            }
            var excessiveTakerVolume = fixture();
            excessiveTakerVolume.put("taker_buy_base_volume", new BigDecimal("6"));
            assertSqlState("23514", () -> insert(connection, excessiveTakerVolume));
        }
    }

    @Test
    void exactDecimalsAndDistinctInstantsRoundTripThroughGeneratedJooqTable() throws Exception {
        try (var connection = connection()) {
            var row = fixture();
            row.put("symbol", "ADAUSDT");
            var large = new BigDecimal("123456789012345678901234567890.123456789012345678901234567890");
            var tiny = new BigDecimal("0.00000000000000000000000000000000000001");
            var scaled = new BigDecimal("10.0000");
            row.put("open_price", large);
            row.put("high_price", large);
            row.put("low_price", tiny);
            row.put("close_price", scaled);
            row.put("base_volume", new BigDecimal("5.000000000000000000001"));
            row.put("source_event_time", at(Instant.parse("2026-10-02T00:00:40.654321Z")));
            insert(connection, row);
            var fetched = DSL.using(connection, SQLDialect.POSTGRES).selectFrom(MARKET_KLINE)
                    .where(MARKET_KLINE.ID.eq((UUID) row.get("id"))).fetchOne();
            assertNotNull(fetched);
            assertEquals(0, large.compareTo(fetched.getOpenPrice()));
            assertEquals(0, tiny.compareTo(fetched.getLowPrice()));
            assertEquals(0, scaled.compareTo(fetched.getClosePrice()));
            assertEquals(0, ((BigDecimal) row.get("base_volume")).compareTo(fetched.getBaseVolume()));
            assertEquals(OPEN, fetched.getOpenTime().toInstant());
            assertEquals(CLOSE, fetched.getCloseTime().toInstant());
            assertEquals(Instant.parse("2026-10-02T00:00:40.654321Z"), fetched.getSourceEventTime().toInstant());
            assertEquals(RECEIVED, fetched.getFirstReceivedAt().toInstant());
            assertEquals(RECEIVED.plusSeconds(2), fetched.getLastReceivedAt().toInstant());
            assertEquals(RECEIVED.plusSeconds(3), fetched.getCreatedAt().toInstant());
            assertEquals(RECEIVED.plusSeconds(4), fetched.getUpdatedAt().toInstant());
            assertEquals(null, fetched.getClosedAt());
            assertTrue(!fetched.getCloseTime().toInstant().equals(fetched.getFirstReceivedAt().toInstant()));
        }
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    private static Map<String, Object> fixture() {
        var row = new LinkedHashMap<String, Object>();
        row.put("id", UUID.randomUUID());
        row.put("symbol", "BTCUSDT");
        row.put("interval", "1m");
        row.put("open_time", at(OPEN));
        row.put("close_time", at(CLOSE));
        row.put("open_price", new BigDecimal("10"));
        row.put("high_price", new BigDecimal("11"));
        row.put("low_price", new BigDecimal("9"));
        row.put("close_price", new BigDecimal("10"));
        row.put("base_volume", new BigDecimal("5"));
        row.put("quote_volume", new BigDecimal("50"));
        row.put("trade_count", 2L);
        row.put("taker_buy_base_volume", new BigDecimal("2"));
        row.put("taker_buy_quote_volume", new BigDecimal("20"));
        row.put("state", "OPEN");
        row.put("source", "BINANCE");
        row.put("source_event_time", null);
        row.put("first_received_at", at(RECEIVED));
        row.put("last_received_at", at(RECEIVED.plusSeconds(2)));
        row.put("closed_at", null);
        row.put("created_at", at(RECEIVED.plusSeconds(3)));
        row.put("updated_at", at(RECEIVED.plusSeconds(4)));
        return row;
    }

    private static OffsetDateTime at(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    private static void insert(Connection connection, Map<String, Object> row) throws SQLException {
        String placeholders = String.join(",", Collections.nCopies(row.size(), "?"));
        try (var statement = connection.prepareStatement("INSERT INTO market_kline (" + INSERT_COLUMNS + ") VALUES (" + placeholders + ")")) {
            int index = 1;
            for (var value : row.values()) {
                statement.setObject(index++, value);
            }
            statement.executeUpdate();
        }
    }

    private static void assertSqlState(String expected, SqlAction action) {
        assertEquals(expected, assertThrows(SQLException.class, action::run).getSQLState());
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }
}
