package com.qsp.portfolio.internal;

import com.qsp.portfolio.api.SellTradeAuditQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/** V016 history has no original per-allocation released cost/ordering evidence. */
public final class JooqSellTradeAuditQueries implements SellTradeAuditQueries {
    private static final String POSITION_OK = "(pa.fill_id is not null and pa.position_id=f.position_id "
            + "and pa.application_kind='EXIT')";
    private static final String FEE_OK = "((f.fee_conversion_status in ('DIRECT','CONVERTED') "
            + "and a.fee_evidence_id is null) or (f.fee_conversion_status in ('PENDING','UNAVAILABLE') "
            + "and a.fee_evidence_id is not null and e.fill_id=f.id))";
    private static final String STATUS = "case when x.fill_id is not null and t.fill_id is not null "
            + "and " + POSITION_OK + " and " + FEE_OK + " "
            + "and t.realized_pnl = x.realized_pnl and t.released_cost_basis = x.released_cost_basis "
            + "and t.portfolio_id = x.portfolio_id and t.position_id = x.position_id "
            + "then 'PROVEN' else 'UNPROVEN_LEGACY' end";
    private static final String FROM = " from fill_record f join fill_financial_application a on a.fill_id=f.id "
            + "join portfolio p on p.id=f.portfolio_id "
            + "left join sell_allocation_evidence x on x.fill_id=f.id "
            + "left join trade_record t on t.fill_id=f.id "
            + "left join position_fill_application pa on pa.fill_id=f.id "
            + "left join fee_valuation_evidence e on e.evidence_id=a.fee_evidence_id "
            + "where f.side='SELL' and a.state='APPLIED' and f.portfolio_id=? "
            + "and p.execution_mode=? and p.run_scope=?";
    private final DSLContext dsl;
    private final TransactionTemplate read;

    public JooqSellTradeAuditQueries(DSLContext dsl, PlatformTransactionManager manager) {
        this.dsl = Objects.requireNonNull(dsl);
        read = new TransactionTemplate(Objects.requireNonNull(manager));
        read.setReadOnly(true);
        read.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    }

    @Override public Coverage coverage(UUID portfolioId, String executionMode, String runScope,
            UUID afterFillId, int limit) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(executionMode);
        Objects.requireNonNull(runScope);
        if (limit < 1 || limit > 500) throw new IllegalArgumentException("limit must be 1..500");
        return read.execute(ignored -> inspect(portfolioId, executionMode, runScope, afterFillId, limit));
    }

    @Override public Optional<TradeRecordView> byFill(UUID portfolioId, String executionMode,
            String runScope, UUID fillId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(executionMode);
        Objects.requireNonNull(runScope); Objects.requireNonNull(fillId);
        return read.execute(ignored -> {
            var row = dsl.fetchOne("select x.*, t.realized_profit_rate, t.return_policy_id "
                    + FROM + " and f.id=? and " + STATUS + "='PROVEN'",
                    portfolioId, executionMode, runScope, fillId);
            if (row == null) return Optional.empty();
            var position = new PositionTransition(row.get("position_before_revision", Long.class),
                    row.get("position_after_revision", Long.class),
                    row.get("position_before_quantity", BigDecimal.class),
                    row.get("position_after_quantity", BigDecimal.class),
                    row.get("position_before_cost", BigDecimal.class),
                    row.get("position_after_cost", BigDecimal.class),
                    row.get("position_before_realized", BigDecimal.class),
                    row.get("position_after_realized", BigDecimal.class));
            var portfolio = new PortfolioTransition(row.get("portfolio_before_revision", Long.class),
                    row.get("portfolio_after_revision", Long.class),
                    row.get("portfolio_before_available", BigDecimal.class),
                    row.get("portfolio_after_available", BigDecimal.class),
                    row.get("portfolio_before_position_capital", BigDecimal.class),
                    row.get("portfolio_after_position_capital", BigDecimal.class),
                    row.get("portfolio_before_realized", BigDecimal.class),
                    row.get("portfolio_after_realized", BigDecimal.class));
            return Optional.of(new TradeRecordView(row.get("fill_id", UUID.class),
                    row.get("order_id", UUID.class), row.get("trading_intent_id", UUID.class),
                    row.get("portfolio_id", UUID.class), row.get("position_id", UUID.class),
                    row.get("strategy_version_id", UUID.class),
                    row.get("execution_mode", String.class), row.get("run_scope", String.class),
                    row.get("gross_quantity", BigDecimal.class),
                    row.get("gross_sell_quote", BigDecimal.class),
                    row.get("fee_asset", String.class), row.get("fee_amount", BigDecimal.class),
                    row.get("fee_quote_value", BigDecimal.class),
                    row.get("fee_evidence_id", UUID.class),
                    row.get("net_sell_income", BigDecimal.class),
                    row.get("released_cost_basis", BigDecimal.class),
                    row.get("realized_pnl", BigDecimal.class),
                    row.get("entry_cost_basis", BigDecimal.class),
                    row.get("realized_profit_rate", BigDecimal.class),
                    row.get("return_policy_id", String.class),
                    row.get("opened_at", OffsetDateTime.class).toInstant(),
                    row.get("exit_executed_at", OffsetDateTime.class).toInstant(),
                    row.get("holding_duration_micros", Long.class),
                    row.get("applied_at", OffsetDateTime.class).toInstant(),
                    row.get("recorded_at", OffsetDateTime.class).toInstant(), position, portfolio));
        });
    }

    private Coverage inspect(UUID portfolioId, String mode, String scope, UUID after, int limit) {
        var counts = dsl.fetchOne("select count(*), count(*) filter (where " + STATUS + " = 'PROVEN')"
                + FROM, portfolioId, mode, scope);
        long total = counts.get(0, Long.class), proven = counts.get(1, Long.class);
        String cursor = after == null ? "" : " and f.id > ?::uuid";
        Object[] args = after == null
                ? new Object[] { portfolioId, mode, scope, limit + 1 }
                : new Object[] { portfolioId, mode, scope, after, limit + 1 };
        var rows = dsl.fetch("select f.id, " + STATUS + " as audit_status, "
                + "case when not coalesce(" + POSITION_OK + ",false) "
                + "then 'POSITION_APPLICATION_MISMATCH' "
                + "when not coalesce(" + FEE_OK + ",false) then 'FEE_BINDING_CONFLICT' "
                + "when x.fill_id is null and t.fill_id is null "
                + "then 'MISSING_ORIGINAL_ALLOCATION' "
                + "when x.fill_id is null or t.fill_id is null then 'INCOMPLETE_AUDIT_PAIR' "
                + "when " + STATUS + " = 'PROVEN' then 'NONE' "
                + "else 'CONFLICTING_AUDIT_EVIDENCE' end as audit_reason"
                + FROM + cursor + " order by f.id limit ?", args);
        List<Entry> entries = new ArrayList<>(Math.min(rows.size(), limit));
        for (int i = 0; i < Math.min(rows.size(), limit); i++) {
            var row = rows.get(i);
            entries.add(new Entry(row.get(0, UUID.class), row.get(1, String.class),
                    row.get(2, String.class)));
        }
        UUID next = rows.size() > limit ? entries.getLast().fillId() : null;
        return new Coverage(total, proven, total - proven, List.copyOf(entries), next,
                total == proven);
    }
}
