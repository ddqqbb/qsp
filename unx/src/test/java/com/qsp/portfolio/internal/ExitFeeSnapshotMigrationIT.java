package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

/** V019 and the R1 V020 correction are forward-only and preserve older facts. */
class ExitFeeSnapshotMigrationIT {
    @Test void v018ToV019PreservesPriorFactsAndRejectsRewritingAllNewEvidence() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")
                .withCommand("postgres", "-c", "track_commit_timestamp=on")) {
            pg.start();
            var before = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").target("18").load();
            assertEquals(18, before.migrate().migrationsExecuted);
            UUID old = UUID.randomUUID();
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                sql.execute("""
                        INSERT INTO market_kline (id, symbol, interval, open_time, close_time,
                        open_price, high_price, low_price, close_price, base_volume, quote_volume,
                        trade_count, taker_buy_base_volume, taker_buy_quote_volume, state, source,
                        first_received_at, last_received_at, closed_at, created_at, updated_at)
                        VALUES (?, 'BTCUSDT', '1m', '2026-10-02T00:00:00Z', '2026-10-02T00:01:00Z',
                        10, 11, 9, 10, 1, 10, 1, 1, 10, 'CLOSED', 'BINANCE',
                        '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z',
                        '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z', '2026-10-02T00:01:00Z')
                        """, old);
                var accepted = sql.fetchOne("SELECT first_accepted_closed_at FROM market_kline WHERE id = ?", old)
                        .get(0, java.time.OffsetDateTime.class);
                var upgrade = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                        .locations("classpath:db/migration").target("19").load();
                assertEquals(1, upgrade.migrate().migrationsExecuted);
                assertTrue(upgrade.validateWithResult().validationSuccessful);
                assertEquals(0, upgrade.migrate().migrationsExecuted);
                assertEquals(accepted, sql.fetchOne(
                        "SELECT first_accepted_closed_at FROM market_kline WHERE id = ?", old)
                        .get(0, java.time.OffsetDateTime.class));
                UUID snapshot = UUID.randomUUID(), conflict = UUID.randomUUID(), revoke = UUID.randomUUID();
                sql.execute("""
                        INSERT INTO portfolio_exit_fee_snapshot (snapshot_id, policy_id, version,
                        content_hash, issuer_id, source_owner, source_fact_id, issuance_proof_id,
                        capture_id, execution_mode, run_scope, run_identity, symbol, side,
                        quote_currency, accounting_currency, fee_asset, fee_model, quote_fee_rate,
                        effective_from, effective_to, issued_at, source_captured_at)
                        VALUES (?, 'p', 1, repeat('a', 64), 'fixture', 'fixture', ?, ?, ?,
                        'BACKTEST', 'run:one', 'one', 'BTCUSDT', 'SELL', 'USDT', 'USDT',
                        'USDT', 'QUOTE_PROPORTIONAL', 0.00125,
                        '2026-10-01T00:00:00Z', '2026-10-11T00:00:00Z',
                        '2026-10-01T00:00:00Z', '2026-10-01T00:00:00Z')
                        """, snapshot, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                sql.execute("""
                        INSERT INTO portfolio_exit_fee_conflict(snapshot_id, attempted_source_fact_id,
                        attempted_content_hash) VALUES (?, ?, repeat('b', 64))
                        """, snapshot, conflict);
                sql.execute("""
                        INSERT INTO portfolio_exit_fee_revocation(revocation_id, snapshot_id, source_fact_id,
                        issuance_proof_id, issued_at) VALUES (?, ?, ?, ?, '2026-10-02T00:00:00Z')
                        """, revoke, snapshot, UUID.randomUUID(), UUID.randomUUID());
                for (String table : new String[] {"portfolio_exit_fee_snapshot", "portfolio_exit_fee_conflict",
                        "portfolio_exit_fee_revocation"}) {
                    assertThrows(org.jooq.exception.DataAccessException.class,
                            () -> sql.execute("DELETE FROM " + table));
                    assertThrows(org.jooq.exception.DataAccessException.class,
                            () -> sql.execute("UPDATE " + table + " SET "
                                    + (table.equals("portfolio_exit_fee_snapshot") ? "policy_id = 'x'" :
                                    table.equals("portfolio_exit_fee_conflict") ?
                                    "attempted_content_hash = repeat('c', 64)" : "issued_at = now()")));
                }
            }
        }
    }

    @Test void v019ToV020KeepsLegacyWithdrawalUnprovenAndRejectsNewCrossSourceWrites() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            var prior = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").target("19").load();
            assertEquals(19, prior.migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                UUID a = UUID.randomUUID(), b = UUID.randomUUID();
                for (var snapshot : new UUID[] {a, b}) {
                    sql.execute("""
                            INSERT INTO portfolio_exit_fee_snapshot(snapshot_id, policy_id, version,
                            content_hash, issuer_id, source_owner, source_fact_id, issuance_proof_id,
                            capture_id, execution_mode, run_scope, run_identity, symbol, side,
                            quote_currency, accounting_currency, fee_asset, fee_model, quote_fee_rate,
                            effective_from, effective_to, issued_at, source_captured_at)
                            VALUES (?, 'p', 1, repeat('a',64), 'fixture', 'fixture', ?, ?, ?,
                            'BACKTEST', ?, ?, 'BTCUSDT', 'SELL', 'USDT', 'USDT', 'USDT',
                            'QUOTE_PROPORTIONAL', 0.00125, '2026-10-01T00:00:00Z',
                            '2026-10-11T00:00:00Z', '2026-10-01T00:00:00Z', '2026-10-01T00:00:00Z')
                            """, snapshot, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                            "run:" + snapshot, snapshot.toString());
                }
                UUID oldWithdrawal = UUID.randomUUID();
                sql.execute("""
                        INSERT INTO portfolio_exit_fee_revocation(revocation_id, snapshot_id,
                        source_fact_id, issuance_proof_id, issued_at)
                        VALUES (?, ?, ?, ?, '2026-10-02T00:00:00Z')
                        """, oldWithdrawal, a, UUID.randomUUID(), UUID.randomUUID());
                var upgrade = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                        .locations("classpath:db/migration").target("20").load();
                assertEquals(1, upgrade.migrate().migrationsExecuted);
                assertTrue(upgrade.validateWithResult().validationSuccessful);
                assertEquals(0, upgrade.migrate().migrationsExecuted);
                assertNull(sql.fetchOne("SELECT original_content_hash FROM portfolio_exit_fee_revocation "
                        + "WHERE revocation_id = ?", oldWithdrawal).get(0));
                assertThrows(org.jooq.exception.DataAccessException.class, () -> sql.execute("""
                        INSERT INTO portfolio_exit_fee_revocation(revocation_id, snapshot_id,
                        source_fact_id, issuance_proof_id, issuer_id, original_source_fact_id,
                        original_issuance_proof_id, original_content_hash, issued_at)
                        SELECT ?, snapshot_id, ?, ?, issuer_id, source_fact_id,
                        issuance_proof_id, content_hash, '2026-10-02T00:00:00Z'
                        FROM portfolio_exit_fee_snapshot WHERE snapshot_id = ?
                        """, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), a));
                assertThrows(org.jooq.exception.DataAccessException.class, () -> sql.execute("""
                        INSERT INTO portfolio_exit_fee_revocation(revocation_id, snapshot_id,
                        source_fact_id, issuance_proof_id, issuer_id, original_source_fact_id,
                        original_issuance_proof_id, original_content_hash, issued_at)
                        SELECT ?, snapshot_id, ?, ?, 'wrong', source_fact_id,
                        issuance_proof_id, content_hash, '2026-10-02T00:00:00Z'
                        FROM portfolio_exit_fee_snapshot WHERE snapshot_id = ?
                        """, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), b));
                assertEquals(1, sql.fetchOne("SELECT count(*) FROM portfolio_exit_fee_revocation").get(0, Integer.class));
            }
        }
    }

    @Test void disabledCommitTrackingIsNotTreatedAsHistoricalVisibilityProof() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            assertEquals(22, Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").load().migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                assertFalse(new JooqExitFeeSnapshotStore(DSL.using(connection, SQLDialect.POSTGRES))
                        .commitTrackingEnabled());
            }
        }
    }
}
