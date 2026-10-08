package com.qsp.trading.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

/** V014 upgrades a populated V013 schema without changing the accepted Request identity. */
class OrderMigrationIT {
    private Flyway flyway(PostgreSQLContainer<?> postgres, String target) {
        return Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration").target(target).load();
    }

    @Test void forwardMigrationPreservesV013FactsAndEnforcesOneOrder() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            assertEquals(13, flyway(postgres, "13").migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(),
                    postgres.getUsername(), postgres.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                UUID request = UUID.randomUUID(), intent = UUID.randomUUID(), portfolio = UUID.randomUUID();
                UUID position = UUID.randomUUID(), version = UUID.randomUUID();
                String client = "qsp-" + request.toString().replace("-", "");
                sql.execute("""
                        INSERT INTO trading_intent (id, strategy_decision_id, portfolio_id, strategy_version_id,
                            symbol, action, requested_quote_amount, execution_mode, state, created_at, updated_at, revision)
                        VALUES (?, ?, ?, ?, 'BTCUSDT', 'OPEN_POSITION', 100, 'BACKTEST', 'RESERVED',
                            TIMESTAMPTZ '2026-10-08T12:00:00Z', TIMESTAMPTZ '2026-10-08T12:00:00Z', 2)
                        """, intent, UUID.randomUUID(), portfolio, version);
                sql.execute("""
                        INSERT INTO execution_request (id, trading_intent_id, portfolio_id, position_id,
                            symbol, side, order_type, requested_quote_amount, normalized_quantity,
                            execution_mode, state, client_order_id, created_at, revision)
                        VALUES (?, ?, ?, ?, 'BTCUSDT', 'BUY', 'MARKET', 100, 2,
                            'BACKTEST', 'PREPARED', ?, TIMESTAMPTZ '2026-10-08T12:00:00Z', 0)
                        """, request, intent, portfolio, position, client);
                var before = sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", request).intoMap();
                assertEquals(1, flyway(postgres, "14").migrate().migrationsExecuted);
                flyway(postgres, "14").validate();
                assertEquals(before, sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", request).intoMap());
                sql.execute("""
                        INSERT INTO order_record (id, execution_request_id, trading_intent_id, portfolio_id,
                            position_id, strategy_version_id, symbol, side, order_type, execution_mode,
                            client_order_id, requested_quote_amount, normalized_quantity, status,
                            reconciliation_status, reconciliation_reason, executed_quantity, cumulative_quote_amount,
                            created_at, updated_at, revision)
                        VALUES (?, ?, ?, ?, ?, ?, 'BTCUSDT', 'BUY', 'MARKET', 'BACKTEST', ?, 100, 2,
                            'CREATED', 'NOT_REQUIRED', 'NONE', 0, 0,
                            TIMESTAMPTZ '2026-10-08T12:00:00Z', TIMESTAMPTZ '2026-10-08T12:00:00Z', 0)
                        """, UUID.randomUUID(), request, intent, portfolio, position, version, client);
                assertThrows(org.jooq.exception.DataAccessException.class, () -> sql.execute("""
                        INSERT INTO order_record (id, execution_request_id, trading_intent_id, portfolio_id,
                            position_id, strategy_version_id, symbol, side, order_type, execution_mode,
                            client_order_id, requested_quote_amount, normalized_quantity, status,
                            reconciliation_status, reconciliation_reason, executed_quantity, cumulative_quote_amount,
                            created_at, updated_at, revision)
                        VALUES (?, ?, ?, ?, ?, ?, 'BTCUSDT', 'BUY', 'MARKET', 'BACKTEST', ?, 100, 2,
                            'CREATED', 'NOT_REQUIRED', 'NONE', 0, 0,
                            TIMESTAMPTZ '2026-10-08T12:00:00Z', TIMESTAMPTZ '2026-10-08T12:00:00Z', 0)
                        """, UUID.randomUUID(), request, intent, portfolio, position, version, client));
                assertEquals(1, sql.fetchCount(DSL.table("order_record")));
                assertEquals(1, flyway(postgres, "15").migrate().migrationsExecuted);
                flyway(postgres, "15").validate();
                assertEquals(before, sql.fetchOne("SELECT * FROM execution_request WHERE id = ?", request).intoMap());
                assertEquals(1, sql.fetchCount(DSL.table("order_record")));
                assertEquals(0, sql.fetchCount(DSL.table("fill_record")));
            }
        }
    }
}
