package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.FillFinancialApplication.FILL_FINANCIAL_APPLICATION;
import static com.qsp.infrastructure.jooq.generated.tables.FillRecord.FILL_RECORD;
import static com.qsp.infrastructure.jooq.generated.tables.FeeValuationEvidence.FEE_VALUATION_EVIDENCE;
import static com.qsp.infrastructure.jooq.generated.tables.OrderAppliedFillTotals.ORDER_APPLIED_FILL_TOTALS;
import static com.qsp.infrastructure.jooq.generated.tables.OrderRecord.ORDER_RECORD;

import com.qsp.trading.api.PositionFinancialReadiness.Reason;
import com.qsp.trading.application.PositionFinancialEvidenceStore;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.jooq.DSLContext;

/** Aggregates durable Trading facts inside the caller's repeatable-read transaction. */
public final class JooqPositionFinancialEvidenceStore implements PositionFinancialEvidenceStore {
    private final DSLContext dsl;

    public JooqPositionFinancialEvidenceStore(DSLContext dsl) {
        this.dsl = Objects.requireNonNull(dsl);
    }

    private static final class Totals {
        BigDecimal quantity = BigDecimal.ZERO;
        BigDecimal quote = BigDecimal.ZERO;
        long count;
        void add(BigDecimal q, BigDecimal amount) {
            quantity = quantity.add(q);
            quote = quote.add(amount);
            count = Math.addExact(count, 1);
        }
    }

    @Override public Evidence inspect(UUID portfolioId, UUID positionId) {
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(positionId);
        EnumSet<Reason> reasons = EnumSet.noneOf(Reason.class);
        Map<UUID, Totals> appliedByOrder = new HashMap<>();
        boolean appliedEntry = false;
        BigDecimal appliedNetSellIncome = BigDecimal.ZERO;
        for (var row : dsl.select(FILL_RECORD.ORDER_ID, FILL_RECORD.SIDE,
                        FILL_RECORD.QUANTITY, FILL_RECORD.QUOTE_AMOUNT,
                        FILL_RECORD.FEE_CONVERSION_STATUS, FILL_RECORD.FEE_QUOTE_VALUE,
                        FILL_FINANCIAL_APPLICATION.STATE,
                        FILL_FINANCIAL_APPLICATION.FEE_EVIDENCE_ID,
                        FEE_VALUATION_EVIDENCE.EVIDENCE_ID,
                        FEE_VALUATION_EVIDENCE.FEE_QUOTE_VALUE)
                .from(FILL_RECORD)
                .leftJoin(FILL_FINANCIAL_APPLICATION)
                .on(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(FILL_RECORD.ID))
                .leftJoin(FEE_VALUATION_EVIDENCE)
                .on(FEE_VALUATION_EVIDENCE.FILL_ID.eq(FILL_RECORD.ID))
                .where(FILL_RECORD.PORTFOLIO_ID.eq(portfolioId))
                .and(FILL_RECORD.POSITION_ID.eq(positionId)).fetch()) {
            String state = row.get(FILL_FINANCIAL_APPLICATION.STATE);
            if ("APPLIED".equals(state)) {
                appliedByOrder.computeIfAbsent(row.get(FILL_RECORD.ORDER_ID), ignored -> new Totals())
                        .add(row.get(FILL_RECORD.QUANTITY), row.get(FILL_RECORD.QUOTE_AMOUNT));
                if ("BUY".equals(row.get(FILL_RECORD.SIDE))) appliedEntry = true;
                if ("SELL".equals(row.get(FILL_RECORD.SIDE))) {
                    UUID boundEvidenceId = row.get(FILL_FINANCIAL_APPLICATION.FEE_EVIDENCE_ID);
                    UUID availableEvidenceId = row.get(FEE_VALUATION_EVIDENCE.EVIDENCE_ID);
                    boolean laterValuation = "PENDING".equals(row.get(FILL_RECORD.FEE_CONVERSION_STATUS))
                            || "UNAVAILABLE".equals(row.get(FILL_RECORD.FEE_CONVERSION_STATUS));
                    if (laterValuation ? boundEvidenceId == null
                            || !boundEvidenceId.equals(availableEvidenceId)
                            : boundEvidenceId != null || availableEvidenceId != null)
                        throw new IllegalStateException("APPLIED SELL fee evidence binding is inconsistent");
                    BigDecimal fee = laterValuation
                            ? row.get(FEE_VALUATION_EVIDENCE.FEE_QUOTE_VALUE)
                            : row.get(FILL_RECORD.FEE_QUOTE_VALUE);
                    if (fee == null)
                        throw new IllegalStateException("APPLIED SELL has no trusted fee valuation");
                    appliedNetSellIncome = appliedNetSellIncome.add(
                            row.get(FILL_RECORD.QUOTE_AMOUNT).subtract(fee));
                }
            } else {
                reasons.add(Reason.INCOMPLETE_EXECUTION_FACTS);
                if (("PENDING".equals(row.get(FILL_RECORD.FEE_CONVERSION_STATUS))
                        || "UNAVAILABLE".equals(row.get(FILL_RECORD.FEE_CONVERSION_STATUS)))
                        && row.get(FEE_VALUATION_EVIDENCE.EVIDENCE_ID) == null)
                    reasons.add(Reason.PENDING_FEE_VALUATION);
                if ("PENDING_AUTHORITY".equals(state)) reasons.add(Reason.PENDING_AUTHORITY);
                if ("STALE_EXIT_FLOW".equals(state)) reasons.add(Reason.STALE_EXIT_FLOW);
            }
        }
        int orderCount = 0;
        for (var row : dsl.select(ORDER_RECORD.ID, ORDER_RECORD.STATUS,
                        ORDER_RECORD.RECONCILIATION_STATUS, ORDER_RECORD.RECONCILIATION_REASON,
                        ORDER_RECORD.EXECUTED_QUANTITY, ORDER_RECORD.CUMULATIVE_QUOTE_AMOUNT,
                        ORDER_APPLIED_FILL_TOTALS.APPLIED_QUANTITY,
                        ORDER_APPLIED_FILL_TOTALS.APPLIED_QUOTE_AMOUNT,
                        ORDER_APPLIED_FILL_TOTALS.APPLIED_FILL_COUNT)
                .from(ORDER_RECORD).leftJoin(ORDER_APPLIED_FILL_TOTALS)
                .on(ORDER_APPLIED_FILL_TOTALS.ORDER_ID.eq(ORDER_RECORD.ID))
                .where(ORDER_RECORD.PORTFOLIO_ID.eq(portfolioId))
                .and(ORDER_RECORD.POSITION_ID.eq(positionId)).fetch()) {
            orderCount++;
            Totals actual = appliedByOrder.getOrDefault(row.get(ORDER_RECORD.ID), new Totals());
            BigDecimal localQuantity = row.get(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUANTITY);
            BigDecimal localQuote = row.get(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUOTE_AMOUNT);
            Long localCount = row.get(ORDER_APPLIED_FILL_TOTALS.APPLIED_FILL_COUNT);
            String reconciliation = row.get(ORDER_RECORD.RECONCILIATION_STATUS);
            String reconciliationReason = row.get(ORDER_RECORD.RECONCILIATION_REASON);
            // PENDING is scoped to this read only when the independent Fill checks below prove coverage.
            boolean reconciliationPermitsReadiness = "NOT_REQUIRED".equals(reconciliation)
                    && "NONE".equals(reconciliationReason)
                    || "PENDING".equals(reconciliation)
                    && "EXTERNAL_EXECUTION_UNVERIFIED".equals(reconciliationReason)
                    || "MATCHED".equals(reconciliation)
                    && "NONE".equals(reconciliationReason);
            if (!reconciliationPermitsReadiness
                    || !Set.of("FILLED", "CANCELLED", "REJECTED", "EXPIRED", "FAILED")
                            .contains(row.get(ORDER_RECORD.STATUS))
                    || actual.quantity.compareTo(row.get(ORDER_RECORD.EXECUTED_QUANTITY)) != 0
                    || actual.quote.compareTo(row.get(ORDER_RECORD.CUMULATIVE_QUOTE_AMOUNT)) != 0
                    || actual.quantity.compareTo(localQuantity == null ? BigDecimal.ZERO : localQuantity) != 0
                    || actual.quote.compareTo(localQuote == null ? BigDecimal.ZERO : localQuote) != 0
                    || actual.count != (localCount == null ? 0 : localCount))
                reasons.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        }
        if (orderCount == 0 || !appliedEntry)
            reasons.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        return new Evidence(appliedEntry,
                !reasons.contains(Reason.INCOMPLETE_EXECUTION_FACTS),
                appliedNetSellIncome, Set.copyOf(reasons));
    }
}
