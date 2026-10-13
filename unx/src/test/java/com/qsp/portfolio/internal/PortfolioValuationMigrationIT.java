package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.portfolio.api.PortfolioValuationRequest;
import com.qsp.portfolio.api.PortfolioValuationResult;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

/** Forward V020→V021 upgrade does not reinterpret V008 snapshots or B04 facts. */
class PortfolioValuationMigrationIT {
    @Test void oldSnapshotPreservedAndV021SeparateUnavailableSchema() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            var prior = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                    .locations("classpath:db/migration").target("20").load();
            assertEquals(20, prior.migrate().migrationsExecuted);
            var oldPortfolio = UUID.randomUUID();
            try (var connection = java.sql.DriverManager.getConnection(pg.getJdbcUrl(),
                    pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                sql.execute("""
                        INSERT INTO portfolio(id, execution_mode, run_scope, accounting_currency,
                          initial_capital, available_capital, frozen_capital, position_capital,
                          realized_pnl, revision, created_at, updated_at)
                        VALUES (?, 'PAPER', 'paper', 'USDT', 1000, 1000, 0, 0, 0, 0,
                          '2026-10-08T00:00:00Z', '2026-10-08T00:00:00Z')
                        """, oldPortfolio);
                var upgrade = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                        .locations("classpath:db/migration").target("22").load();
                assertEquals(2, upgrade.migrate().migrationsExecuted);
                assertTrue(upgrade.validateWithResult().validationSuccessful);
                assertEquals(0, upgrade.migrate().migrationsExecuted);
                assertEquals(1000, sql.fetchOne("SELECT initial_capital FROM portfolio WHERE id = ?",
                        oldPortfolio).get(0, java.math.BigDecimal.class).intValueExact());
                assertEquals(0, sql.fetchOne("SELECT count(*) FROM portfolio_valuation_evidence")
                        .get(0, Integer.class));
                assertEquals(0, sql.fetchOne("SELECT count(*) FROM portfolio_snapshot")
                        .get(0, Integer.class));
            }
        }
    }

    @Test void originalV021JsonAndHashSurviveV022WithoutAutomaticRateCertification() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            var flyway = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(),
                    pg.getPassword()).locations("classpath:db/migration").target("21").load();
            assertEquals(21, flyway.migrate().migrationsExecuted);
            UUID portfolioId = UUID.randomUUID(), snapshotId = UUID.randomUUID();
            var request = new PortfolioValuationRequest(snapshotId, portfolioId, "PAPER", "paper",
                    "legacy-run", "1m", Instant.parse("2026-10-08T12:00:00Z"),
                    PortfolioValuationRequest.Kind.HISTORICAL_POINT_IN_TIME);
            var layer = new PortfolioValuationResult.Layer(
                    PortfolioValuationResult.Status.UNAVAILABLE,
                    List.of(PortfolioValuationResult.Reason.HISTORICAL_LEDGER_UNAVAILABLE));
            var legacy = new PortfolioValuationResult(request, null, -1, null, -1,
                    List.of(), layer, layer, layer, null, List.of(),
                    null, null, null, null, null, null);
            String oldHash, oldJson;
            try (var connection = java.sql.DriverManager.getConnection(pg.getJdbcUrl(),
                    pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                sql.execute("""
                        INSERT INTO portfolio(id, execution_mode, run_scope, accounting_currency,
                          initial_capital, available_capital, frozen_capital, position_capital,
                          realized_pnl, revision, created_at, updated_at)
                        VALUES (?, 'PAPER', 'paper', 'USDT', 1000, 1000, 0, 0, 0, 0,
                          '2026-10-08T00:00:00Z', '2026-10-08T00:00:00Z')
                        """, portfolioId);
                var store = new JooqPortfolioValuationSnapshotStore(sql);
                assertEquals(legacy, store.save(legacy));
                var row = sql.fetchOne("SELECT content_hash, evidence_json::text AS original_json "
                        + "FROM portfolio_valuation_evidence WHERE snapshot_id = ?", snapshotId);
                oldHash = row.get("content_hash", String.class);
                oldJson = row.get("original_json", String.class);
            }
            var upgrade = Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(),
                    pg.getPassword()).locations("classpath:db/migration").target("22").load();
            assertEquals(1, upgrade.migrate().migrationsExecuted);
            assertTrue(upgrade.validateWithResult().validationSuccessful);
            try (var connection = java.sql.DriverManager.getConnection(pg.getJdbcUrl(),
                    pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                var store = new JooqPortfolioValuationSnapshotStore(sql);
                assertEquals(legacy, store.byId(snapshotId).orElseThrow());
                assertTrue(store.ratesById(snapshotId).isEmpty());
                var row = sql.fetchOne("SELECT content_hash, evidence_json::text AS original_json "
                        + "FROM portfolio_valuation_evidence WHERE snapshot_id = ?", snapshotId);
                assertEquals(oldHash, row.get("content_hash", String.class));
                assertEquals(oldJson, row.get("original_json", String.class));
                assertEquals(0, sql.fetchOne("SELECT count(*) FROM position_net_profit_rate_evidence")
                        .get(0, Integer.class));
                assertEquals(0, sql.fetchOne("SELECT count(*) FROM position_net_profit_rate_amount")
                        .get(0, Integer.class));
            }
        }
    }
}
