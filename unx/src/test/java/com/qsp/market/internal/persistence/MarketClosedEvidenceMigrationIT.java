package com.qsp.market.internal.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.DriverManager;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

class MarketClosedEvidenceMigrationIT {
    @Test
    void disabledPostgresCommitTrackingCannotQualifyHistoricalVisibility() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            assertEquals(19, Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").load().migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                insert(connection, UUID.randomUUID(), "BTCUSDT");
                var query = new JooqMarketValuationPriceRepository(DSL.using(connection, SQLDialect.POSTGRES));
                assertEquals(ValuationPriceEvidence.Reason.COMMIT_PROVENANCE_UNAVAILABLE,
                        query.priceAt(new ValuationPriceRequest("BTCUSDT", "1m",
                                java.time.Instant.parse("2026-10-02T00:01:00Z"))).reason());
            }
        }
    }

    @Test
    void v017LegacyCloseStaysUnprovenWhileNewCloseIsGuardedAndMigrationReruns() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")
                .withCommand("postgres", "-c", "track_commit_timestamp=on")) {
            pg.start();
            var baseline = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").target("17").load();
            assertEquals(17, baseline.migrate().migrationsExecuted);
            UUID legacy = UUID.randomUUID();
            UUID fresh = UUID.randomUUID();
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                insert(connection, legacy, "BTCUSDT");
                var upgrade = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                        .locations("classpath:db/migration").target("18").load();
                assertEquals(1, upgrade.migrate().migrationsExecuted);
                assertTrue(upgrade.validateWithResult().validationSuccessful);
                assertEquals(0, upgrade.migrate().migrationsExecuted);
                try (var statement = connection.createStatement();
                        var rows = statement.executeQuery("SELECT first_accepted_closed_at FROM market_kline "
                                + "WHERE id = '" + legacy + "'")) {
                    assertTrue(rows.next());
                    assertNull(rows.getObject(1));
                }
                var priceQuery = new JooqMarketValuationPriceRepository(DSL.using(connection, SQLDialect.POSTGRES));
                assertEquals(ValuationPriceEvidence.Reason.UNPROVEN_HISTORY,
                        priceQuery.priceAt(new ValuationPriceRequest("BTCUSDT", "1m",
                                java.time.Instant.parse("2026-10-02T00:01:00Z"))).reason());
                insert(connection, fresh, "ETHUSDT");
                insert(connection, UUID.randomUUID(), "BTCUSDT", Instant.parse("2026-10-02T00:01:00Z"));
                assertEquals(ValuationPriceEvidence.Reason.UNPROVEN_HISTORY,
                        priceQuery.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", Instant.now())).reason());
                try (var statement = connection.createStatement();
                        var rows = statement.executeQuery("SELECT first_accepted_closed_at FROM market_kline "
                                + "WHERE id = '" + fresh + "'")) {
                    assertTrue(rows.next());
                    assertNotNull(rows.getObject(1, OffsetDateTime.class));
                }
                try (var statement = connection.createStatement()) {
                    assertEquals("23514", assertThrows(java.sql.SQLException.class,
                            () -> statement.executeUpdate("DELETE FROM market_kline WHERE id = '" + legacy + "'"))
                            .getSQLState());
                    assertEquals("23514", assertThrows(java.sql.SQLException.class,
                            () -> statement.executeUpdate("UPDATE market_kline SET close_price = 12 WHERE id = '"
                                    + fresh + "'")) .getSQLState());
                    assertEquals(3, count(connection));
                }
            }
        }
    }

    private static int count(java.sql.Connection connection) throws Exception {
        try (var statement = connection.createStatement();
                var rows = statement.executeQuery("SELECT count(*) FROM market_kline")) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private static void insert(java.sql.Connection connection, UUID id, String symbol) throws Exception {
        insert(connection, id, symbol, Instant.parse("2026-10-02T00:00:00Z"));
    }

    private static void insert(java.sql.Connection connection, UUID id, String symbol, Instant open) throws Exception {
        try (var statement = connection.prepareStatement("""
                INSERT INTO market_kline (id, symbol, interval, open_time, close_time,
                    open_price, high_price, low_price, close_price, base_volume, quote_volume,
                    trade_count, taker_buy_base_volume, taker_buy_quote_volume, state, source,
                    first_received_at, last_received_at, closed_at, created_at, updated_at)
                VALUES (?, ?, '1m', ?::timestamptz, ?::timestamptz,
                    10, 11, 9, 10, 1, 10, 1, 1, 10, 'CLOSED', 'BINANCE',
                    '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z',
                    '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z')
                """)) {
            statement.setObject(1, id);
            statement.setString(2, symbol);
            statement.setObject(3, open.atOffset(java.time.ZoneOffset.UTC));
            statement.setObject(4, open.plusSeconds(59).atOffset(java.time.ZoneOffset.UTC));
            assertEquals(1, statement.executeUpdate());
        }
    }
}
