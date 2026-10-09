package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

/** A genuine V016 APPLIED identity is preserved but has no original per-allocation proof. */
class SellLegacyMigrationIT {
    private static Flyway flyway(PostgreSQLContainer<?> pg, String target) {
        return Flyway.configure().dataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())
                .locations("classpath:db/migration").target(target).load();
    }

    @Test void v017PreservesOldEconomicsAndReportsUnprovenIdentity() throws Exception {
        try (var pg = new PostgreSQLContainer<>("postgres:18.6")) {
            pg.start();
            assertEquals(16, flyway(pg, "16").migrate().migrationsExecuted);
            UUID portfolio = UUID.randomUUID(), position = UUID.randomUUID(), version = UUID.randomUUID();
            UUID intent = UUID.randomUUID(), request = UUID.randomUUID(), order = UUID.randomUUID();
            UUID fill = UUID.randomUUID(), conflictingFill = UUID.randomUUID();
            UUID evidenceSourceFill = UUID.randomUUID(), foreignEvidence = UUID.randomUUID();
            String client = "qsp-" + request.toString().replace("-", "");
            String scope = "run:" + portfolio;
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                sql.execute("""
                        insert into portfolio(id,execution_mode,run_scope,accounting_currency,
                        initial_capital,available_capital,frozen_capital,position_capital,realized_pnl,
                        revision,created_at,updated_at) values (?, 'BACKTEST', ?, 'USDT',
                        1000,974,0,30,4,2,'2026-10-09T10:00:00Z','2026-10-09T10:00:04Z')
                        """, portfolio, scope);
                sql.execute("""
                        insert into portfolio_position(id,portfolio_id,symbol,strategy_version_id,
                        entry_trading_intent_id,exit_definition_reference,state,acquired_quantity,
                        remaining_quantity,gross_buy_quote_amount,entry_fee_quote_value,
                        acquisition_cost,remaining_cost_basis,realized_pnl,created_at,opened_at,
                        updated_at,revision,pre_exit_state) values (?,?, 'BTCUSDT',?, ?, 'version',
                        'PENDING_EXIT',1,0.6,50,0,50,30,4,'2026-10-09T10:00:00Z',
                        '2026-10-09T10:00:00Z','2026-10-09T10:00:04Z',3,'OPEN')
                        """, position, portfolio, version, UUID.randomUUID());
                sql.execute("""
                        insert into trading_intent(id,strategy_decision_id,portfolio_id,
                        strategy_version_id,symbol,action,target_position_id,requested_quantity,
                        execution_mode,state,created_at,updated_at,revision) values
                        (?,?,?,?,'BTCUSDT','CLOSE_POSITION',?,0.4,'BACKTEST','RESERVED',
                        '2026-10-09T10:00:00Z','2026-10-09T10:00:00Z',2)
                        """, intent, UUID.randomUUID(), portfolio, version, position);
                sql.execute("""
                        insert into execution_request(id,trading_intent_id,portfolio_id,position_id,
                        symbol,side,order_type,requested_quantity,resolved_quantity,normalized_quantity,
                        execution_mode,state,client_order_id,created_at,revision) values
                        (?,?,?,?, 'BTCUSDT','SELL','MARKET',0.4,0.4,0.4,'BACKTEST','PREPARED',?,
                        '2026-10-09T10:00:00Z',0)
                        """, request, intent, portfolio, position, client);
                sql.execute("""
                        insert into order_record(id,execution_request_id,trading_intent_id,
                        portfolio_id,position_id,strategy_version_id,symbol,side,order_type,
                        execution_mode,client_order_id,requested_quantity,resolved_quantity,normalized_quantity,
                        status,reconciliation_status,reconciliation_reason,executed_quantity,
                        cumulative_quote_amount,created_at,updated_at,revision) values
                        (?,?,?,?,?,?,'BTCUSDT','SELL','MARKET','BACKTEST',?,0.4,0.4,0.4,
                        'CREATED','NOT_REQUIRED','NONE',0,0,'2026-10-09T10:00:00Z',
                        '2026-10-09T10:00:00Z',0)
                        """, order, request, intent, portfolio, position, version, client);
                sql.execute("""
                        insert into fill_record(id,order_id,execution_request_id,trading_intent_id,
                        portfolio_id,position_id,strategy_version_id,client_order_id,source,
                        provider,source_trade_key,symbol,side,execution_mode,quantity,price,
                        quote_amount,fee_amount,fee_asset,accounting_currency,fee_quote_value,
                        fee_conversion_status,executed_at,received_at) values
                        (?,?,?,?,?,?,?,?,'BACKTEST_SIMULATOR','legacy-fixture','trade-1',
                        'BTCUSDT','SELL','BACKTEST',0.4,60,24,0,'USDT','USDT',0,'DIRECT',
                        '2026-10-09T10:00:01Z','2026-10-09T10:00:02Z')
                        """, fill, order, request, intent, portfolio, position, version, client);
                sql.execute("""
                        insert into position_fill_application(fill_id,position_id,application_kind,
                        applied_at) values (?,?,'EXIT','2026-10-09T10:00:04Z')
                        """, fill, position);
                sql.execute("""
                        insert into fill_financial_application(fill_id,order_id,portfolio_id,
                        position_id,state,applied_at,updated_at) values (?,?,?,?,'APPLIED',
                        '2026-10-09T10:00:04Z','2026-10-09T10:00:04Z')
                        """, fill, order, portfolio, position);
                sql.execute("""
                        insert into order_applied_fill_totals(order_id,applied_quantity,
                        applied_quote_amount,applied_fill_count) values (?,0.4,24,1)
                        """, order);
                sql.execute("""
                        insert into fill_record select (jsonb_populate_record(null::fill_record,
                        to_jsonb(f) || jsonb_build_object('id',?::text,
                        'source_trade_key','trade-2'))).* from fill_record f where id=?
                        """, conflictingFill, fill);
                sql.execute("""
                        insert into fill_record select (jsonb_populate_record(null::fill_record,
                        to_jsonb(f) || jsonb_build_object('id',?::text,
                        'source_trade_key','trade-pending','fee_amount',1,
                        'fee_asset','BNB','fee_quote_value',null,
                        'fee_conversion_status','PENDING'))).* from fill_record f where id=?
                        """, evidenceSourceFill, fill);
                sql.execute("""
                        insert into fee_valuation_evidence(evidence_id,fill_id,issuer,
                        authority_type,source_evidence_key,original_fee_amount,
                        original_fee_asset,accounting_currency,valuation_status,
                        conversion_rate,fee_quote_value,conversion_source,conversion_as_of,
                        source_fact_at,recorded_at) values (?,?,'legacy-fixture',
                        'BACKTEST_FIXTURE','foreign-fee',1,'BNB','USDT','CONVERTED',2,2,
                        'legacy-ledger','2026-10-09T10:00:02Z','2026-10-09T10:00:01Z',
                        '2026-10-09T10:00:03Z')
                        """, foreignEvidence, evidenceSourceFill);
                sql.execute("""
                        insert into position_fill_application(fill_id,position_id,
                        application_kind,applied_at) values (?,?,'EXIT',
                        '2026-10-09T10:00:04Z')
                        """, conflictingFill, position);
                sql.execute("""
                        insert into fill_financial_application(fill_id,order_id,portfolio_id,
                        position_id,state,fee_evidence_id,applied_at,updated_at) values
                        (?,?,?,?, 'APPLIED',?,'2026-10-09T10:00:04Z',
                        '2026-10-09T10:00:04Z')
                        """, conflictingFill, order, portfolio, position, foreignEvidence);
            }
            assertEquals(1, flyway(pg, "17").migrate().migrationsExecuted);
            flyway(pg, "17").validate();
            try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                assertEquals(2, sql.fetchCount(DSL.table("fill_financial_application")));
                assertEquals(0, sql.fetchCount(DSL.table("sell_allocation_evidence")));
                assertEquals(0, sql.fetchCount(DSL.table("trade_record")));
                assertEquals(0, new java.math.BigDecimal("30").compareTo(sql.fetchOne(
                        "select remaining_cost_basis from portfolio_position where id=?", position)
                        .get(0, java.math.BigDecimal.class)));
                assertEquals(0, new java.math.BigDecimal("4").compareTo(sql.fetchOne(
                        "select realized_pnl from portfolio where id=?", portfolio)
                        .get(0, java.math.BigDecimal.class)));
                assertEquals(foreignEvidence, sql.fetchOne("select fee_evidence_id "
                        + "from fill_financial_application where fill_id=?", conflictingFill)
                        .get(0, UUID.class));
                assertThrows(org.jooq.exception.DataAccessException.class,
                        () -> sql.execute("update fill_financial_application set updated_at="
                                + "'2026-10-09T10:00:05Z' where fill_id=?", fill));
                assertEquals(17, sql.fetchCount(DSL.table("flyway_schema_history")));
            }
            var source = new DriverManagerDataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword());
            var audit = new JooqSellTradeAuditQueries(
                    DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES),
                    new DataSourceTransactionManager(source));
            var coverage = audit.coverage(portfolio, "BACKTEST", scope, null, 10);
            assertEquals(2, coverage.totalAppliedSell());
            assertEquals(0, coverage.proven());
            assertEquals(2, coverage.unprovenLegacy());
            assertEquals(java.util.Set.of(fill, conflictingFill), coverage.entries().stream()
                    .map(e -> e.fillId()).collect(java.util.stream.Collectors.toSet()));
            assertEquals(java.util.Set.of("MISSING_ORIGINAL_ALLOCATION", "FEE_BINDING_CONFLICT"),
                    coverage.entries().stream().map(e -> e.reason())
                            .collect(java.util.stream.Collectors.toSet()));
            assertTrue(coverage.entries().stream().allMatch(e -> "UNPROVEN_LEGACY".equals(e.status())));
            assertFalse(coverage.completeHistoryReady());
            assertEquals(coverage, audit.coverage(portfolio, "BACKTEST", scope, null, 10));
            assertTrue(audit.byFill(portfolio, "BACKTEST", scope, fill).isEmpty());
            assertTrue(audit.byFill(portfolio, "BACKTEST", scope, conflictingFill).isEmpty());
            assertEquals(0, audit.coverage(portfolio, "BACKTEST", "run:other", null, 10)
                    .totalAppliedSell());
        }
    }
}
