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
                var positionBeforeForgery = sql.fetchOne("select acquired_quantity, remaining_quantity, "
                        + "acquisition_cost, remaining_cost_basis, realized_pnl, revision "
                        + "from portfolio_position where id=?", position).intoMap();
                var portfolioBeforeForgery = sql.fetchOne("select initial_capital, available_capital, "
                        + "frozen_capital, position_capital, realized_pnl, revision "
                        + "from portfolio where id=?", portfolio).intoMap();
                connection.setAutoCommit(false);
                try {
                    assertThrows(org.jooq.exception.DataAccessException.class, () -> {
                        sql.execute("""
                                insert into sell_allocation_evidence(
                                fill_id,order_id,trading_intent_id,portfolio_id,position_id,
                                strategy_version_id,execution_mode,run_scope,gross_quantity,
                                gross_sell_quote,fee_asset,fee_amount,fee_quote_value,fee_evidence_id,
                                net_sell_income,released_cost_basis,realized_pnl,entry_cost_basis,
                                opened_at,exit_executed_at,holding_duration_micros,
                                position_before_revision,position_after_revision,
                                position_before_quantity,position_after_quantity,
                                position_before_cost,position_after_cost,
                                position_before_realized,position_after_realized,
                                portfolio_before_revision,portfolio_after_revision,
                                portfolio_before_available,portfolio_after_available,
                                portfolio_before_position_capital,portfolio_after_position_capital,
                                portfolio_before_realized,portfolio_after_realized,applied_at,recorded_at)
                                select f.id,f.order_id,f.trading_intent_id,f.portfolio_id,f.position_id,
                                f.strategy_version_id,f.execution_mode,p.run_scope,f.quantity,
                                f.quote_amount,f.fee_asset,f.fee_amount,f.fee_quote_value,null,
                                24,20,4,pos.acquisition_cost,
                                pos.opened_at,f.executed_at,1000000,
                                2,3,1,0.6,50,30,0,4,
                                1,2,950,974,50,30,0,4,a.applied_at,a.applied_at
                                from fill_record f join fill_financial_application a on a.fill_id=f.id
                                join portfolio p on p.id=f.portfolio_id
                                join portfolio_position pos on pos.id=f.position_id
                                where f.id=?
                                """, fill);
                        sql.execute("""
                                insert into trade_record(fill_id,portfolio_id,position_id,
                                realized_pnl,released_cost_basis,realized_profit_rate,
                                return_policy_id,recorded_at)
                                select fill_id,portfolio_id,position_id,realized_pnl,
                                released_cost_basis,0.2,'QSP-05F-v1.2-RETURN-1',recorded_at
                                from sell_allocation_evidence where fill_id=?
                                """, fill);
                        connection.commit();
                    });
                } finally {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
                assertEquals(positionBeforeForgery, sql.fetchOne("select acquired_quantity, "
                        + "remaining_quantity, acquisition_cost, remaining_cost_basis, realized_pnl, "
                        + "revision from portfolio_position where id=?", position).intoMap());
                assertEquals(portfolioBeforeForgery, sql.fetchOne("select initial_capital, "
                        + "available_capital, frozen_capital, position_capital, realized_pnl, "
                        + "revision from portfolio where id=?", portfolio).intoMap());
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
            UUID freshFill = applyFutureSell(pg, portfolio, position, intent, request, order, fill);
            var mixed = audit.coverage(portfolio, "BACKTEST", scope, null, 10);
            assertEquals(3, mixed.totalAppliedSell());
            assertEquals(1, mixed.proven());
            assertEquals(2, mixed.unprovenLegacy());
            assertEquals(java.util.Set.of(fill, conflictingFill), mixed.entries().stream()
                    .filter(e -> "UNPROVEN_LEGACY".equals(e.status()))
                    .map(e -> e.fillId()).collect(java.util.stream.Collectors.toSet()));
            assertTrue(audit.byFill(portfolio, "BACKTEST", scope, freshFill).isPresent());
            assertTrue(audit.byFill(portfolio, "BACKTEST", scope, fill).isEmpty());
            var reopened = new DriverManagerDataSource(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword());
            var restartedAudit = new JooqSellTradeAuditQueries(
                    DSL.using(new TransactionAwareDataSourceProxy(reopened), SQLDialect.POSTGRES),
                    new DataSourceTransactionManager(reopened));
            assertEquals(mixed, restartedAudit.coverage(portfolio, "BACKTEST", scope, null, 10));
            assertTrue(restartedAudit.byFill(portfolio, "BACKTEST", scope, freshFill).isPresent());
            assertTrue(restartedAudit.byFill(portfolio, "BACKTEST", scope, fill).isEmpty());
        }
    }

    /** A newer SELL may still commit its original audit pair with its first APPLIED transition. */
    private static UUID applyFutureSell(PostgreSQLContainer<?> pg, UUID portfolio, UUID position,
            UUID oldIntent, UUID oldRequest, UUID oldOrder, UUID oldFill) throws Exception {
        UUID intent = UUID.randomUUID(), request = UUID.randomUUID(), order = UUID.randomUUID();
        UUID fill = UUID.randomUUID();
        String client = "qsp-" + request.toString().replace("-", "");
        try (var connection = DriverManager.getConnection(pg.getJdbcUrl(), pg.getUsername(), pg.getPassword())) {
            connection.setAutoCommit(false);
            var sql = DSL.using(connection, SQLDialect.POSTGRES);
            try {
                sql.execute("""
                        insert into trading_intent select (jsonb_populate_record(null::trading_intent,
                        to_jsonb(t) || jsonb_build_object('id',?::text,'strategy_decision_id',?::text,
                        'requested_quantity',0.2,'created_at','2026-10-09T10:00:04Z',
                        'updated_at','2026-10-09T10:00:04Z'))).* from trading_intent t where id=?
                        """, intent, UUID.randomUUID(), oldIntent);
                sql.execute("""
                        insert into execution_request select (jsonb_populate_record(null::execution_request,
                        to_jsonb(r) || jsonb_build_object('id',?::text,'trading_intent_id',?::text,
                        'client_order_id',?,'requested_quantity',0.2,'resolved_quantity',0.2,
                        'normalized_quantity',0.2,'created_at','2026-10-09T10:00:04Z'))).*
                        from execution_request r where id=?
                        """, request, intent, client, oldRequest);
                sql.execute("""
                        insert into order_record select (jsonb_populate_record(null::order_record,
                        to_jsonb(o) || jsonb_build_object('id',?::text,'execution_request_id',?::text,
                        'trading_intent_id',?::text,'client_order_id',?,
                        'requested_quantity',0.2,'resolved_quantity',0.2,'normalized_quantity',0.2,
                        'created_at','2026-10-09T10:00:04Z',
                        'updated_at','2026-10-09T10:00:04Z'))).* from order_record o where id=?
                        """, order, request, intent, client, oldOrder);
                sql.execute("""
                        insert into fill_record select (jsonb_populate_record(null::fill_record,
                        to_jsonb(f) || jsonb_build_object('id',?::text,'order_id',?::text,
                        'execution_request_id',?::text,'trading_intent_id',?::text,
                        'client_order_id',?,'source_trade_key','future-trade',
                        'quantity',0.2,'quote_amount',12,
                        'executed_at','2026-10-09T10:00:05Z',
                        'received_at','2026-10-09T10:00:06Z'))).* from fill_record f where id=?
                        """, fill, order, request, intent, client, oldFill);
                sql.execute("""
                        insert into fill_financial_application(fill_id,order_id,portfolio_id,
                        position_id,state,updated_at) values (?,?,?,?, 'PENDING_AUTHORITY',
                        '2026-10-09T10:00:06Z')
                        """, fill, order, portfolio, position);
                sql.execute("""
                        insert into position_fill_application(fill_id,position_id,application_kind,
                        applied_at) values (?,?,'EXIT','2026-10-09T10:00:07Z')
                        """, fill, position);
                sql.execute("""
                        insert into order_applied_fill_totals(order_id,applied_quantity,
                        applied_quote_amount,applied_fill_count) values (?,0.2,12,1)
                        """, order);
                sql.execute("""
                        update portfolio_position set remaining_quantity=0.4,
                        remaining_cost_basis=20,realized_pnl=6,revision=4,
                        updated_at='2026-10-09T10:00:07Z' where id=? and revision=3
                        """, position);
                sql.execute("""
                        update portfolio set available_capital=986,position_capital=20,
                        realized_pnl=6,revision=3,updated_at='2026-10-09T10:00:07Z'
                        where id=? and revision=2
                        """, portfolio);
                sql.execute("""
                        insert into sell_allocation_evidence(
                        fill_id,order_id,trading_intent_id,portfolio_id,position_id,
                        strategy_version_id,execution_mode,run_scope,gross_quantity,
                        gross_sell_quote,fee_asset,fee_amount,fee_quote_value,fee_evidence_id,
                        net_sell_income,released_cost_basis,realized_pnl,entry_cost_basis,
                        opened_at,exit_executed_at,holding_duration_micros,
                        position_before_revision,position_after_revision,
                        position_before_quantity,position_after_quantity,
                        position_before_cost,position_after_cost,
                        position_before_realized,position_after_realized,
                        portfolio_before_revision,portfolio_after_revision,
                        portfolio_before_available,portfolio_after_available,
                        portfolio_before_position_capital,portfolio_after_position_capital,
                        portfolio_before_realized,portfolio_after_realized,applied_at,recorded_at)
                        select f.id,f.order_id,f.trading_intent_id,f.portfolio_id,f.position_id,
                        f.strategy_version_id,f.execution_mode,p.run_scope,f.quantity,
                        f.quote_amount,f.fee_asset,f.fee_amount,f.fee_quote_value,null,
                        12,10,2,pos.acquisition_cost,pos.opened_at,f.executed_at,5000000,
                        3,4,0.6,0.4,30,20,4,6,2,3,974,986,30,20,4,6,
                        '2026-10-09T10:00:07Z','2026-10-09T10:00:07Z'
                        from fill_record f join portfolio p on p.id=f.portfolio_id
                        join portfolio_position pos on pos.id=f.position_id where f.id=?
                        """, fill);
                sql.execute("""
                        insert into trade_record(fill_id,portfolio_id,position_id,
                        realized_pnl,released_cost_basis,realized_profit_rate,
                        return_policy_id,recorded_at)
                        select fill_id,portfolio_id,position_id,realized_pnl,
                        released_cost_basis,0.2,'QSP-05F-v1.2-RETURN-1',recorded_at
                        from sell_allocation_evidence where fill_id=?
                        """, fill);
                sql.execute("""
                        update fill_financial_application set state='APPLIED',
                        applied_at='2026-10-09T10:00:07Z',updated_at='2026-10-09T10:00:07Z'
                        where fill_id=? and state='PENDING_AUTHORITY'
                        """, fill);
                connection.commit();
            } catch (Exception failure) {
                connection.rollback();
                throw failure;
            }
        }
        return fill;
    }
}
