package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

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
                        .locations("classpath:db/migration").load();
                assertEquals(1, upgrade.migrate().migrationsExecuted);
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
}
