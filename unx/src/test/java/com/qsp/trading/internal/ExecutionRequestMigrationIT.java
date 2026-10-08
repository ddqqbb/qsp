package com.qsp.trading.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

/** Forward migration proves historical requested facts are preserved, never inferred from normalization. */
class ExecutionRequestMigrationIT {
    private Flyway flyway(PostgreSQLContainer<?> postgres, String target) {
        return Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration").target(target).load();
    }

    private UUID oldRequest(DSLContext sql, boolean sell, BigDecimal quantity, BigDecimal quote) {
        UUID request = UUID.randomUUID(), intent = UUID.randomUUID(), portfolio = UUID.randomUUID();
        UUID position = UUID.randomUUID();
        sql.execute("""
                INSERT INTO trading_intent (id, strategy_decision_id, portfolio_id, strategy_version_id,
                    symbol, action, target_position_id, requested_quantity, requested_quote_amount,
                    execution_mode, state, created_at, updated_at, revision)
                VALUES (?, ?, ?, ?, 'BTCUSDT', ?, ?, ?, ?, 'BACKTEST', 'RESERVED',
                    TIMESTAMPTZ '2026-10-08T12:00:00Z', TIMESTAMPTZ '2026-10-08T12:00:00Z', 2)
                """, intent, UUID.randomUUID(), portfolio, UUID.randomUUID(),
                sell ? "CLOSE_POSITION" : "OPEN_POSITION", sell ? position : null, quantity, quote);
        sql.execute("""
                INSERT INTO execution_request (id, trading_intent_id, portfolio_id, position_id,
                    symbol, side, order_type, requested_quantity, requested_quote_amount,
                    normalized_quantity, execution_mode, state, client_order_id, created_at, revision)
                VALUES (?, ?, ?, ?, 'BTCUSDT', ?, 'MARKET', ?, ?, 2, 'BACKTEST', 'PREPARED', ?,
                    TIMESTAMPTZ '2026-10-08T12:00:00Z', 0)
                """, request, intent, portfolio, position, sell ? "SELL" : "BUY", quantity, quote,
                "qsp-" + request.toString().replace("-", ""));
        return request;
    }

    @Test void forwardMigrationPreservesExistingBuyAndExplicitSellAndRestoresImmutability() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            assertEquals(12, flyway(postgres, "12").migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                UUID buy = oldRequest(sql, false, null, new BigDecimal("100"));
                UUID sell = oldRequest(sql, true, new BigDecimal("2.005"), null);
                var beforeBuy = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", buy).intoMap();
                var beforeSell = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", sell).intoMap();
                assertEquals(1, flyway(postgres, "13").migrate().migrationsExecuted);
                flyway(postgres, "13").validate();
                var afterBuy = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", buy).intoMap();
                var afterSell = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", sell).intoMap();
                assertNull(afterBuy.remove("resolved_quantity"));
                assertEquals(new BigDecimal("2.005"), afterSell.remove("resolved_quantity"));
                assertEquals(beforeBuy, afterBuy);
                assertEquals(beforeSell, afterSell);
                assertThrows(org.jooq.exception.DataAccessException.class,
                        () -> sql.execute("UPDATE execution_request SET resolved_quantity = 2 WHERE id = ?", sell));
            }
        }
    }

    @Test void migrationFailsClosedWhenHistoricalDefaultInputCannotBeReconstructed() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            flyway(postgres, "12").migrate();
            try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                UUID id = oldRequest(sql, true, null, new BigDecimal("100"));
                var before = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", id).intoMap();
                assertThrows(FlywayException.class, () -> flyway(postgres, "13").migrate());
                assertEquals(before, sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", id).intoMap());
                assertEquals(12, sql.fetchCount(DSL.table("flyway_schema_history")));
            }
        }
    }
}
