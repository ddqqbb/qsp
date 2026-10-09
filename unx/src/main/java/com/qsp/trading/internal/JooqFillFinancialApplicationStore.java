package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.FeeValuationEvidence.FEE_VALUATION_EVIDENCE;
import static com.qsp.infrastructure.jooq.generated.tables.FillFinancialApplication.FILL_FINANCIAL_APPLICATION;
import static com.qsp.infrastructure.jooq.generated.tables.OrderAppliedFillTotals.ORDER_APPLIED_FILL_TOTALS;
import static com.qsp.infrastructure.jooq.generated.tables.OrderRecord.ORDER_RECORD;
import static com.qsp.infrastructure.jooq.generated.tables.EntryOrderFinalization.ENTRY_ORDER_FINALIZATION;
import static com.qsp.infrastructure.jooq.generated.tables.FillRecord.FILL_RECORD;

import com.qsp.infrastructure.jooq.generated.tables.records.FeeValuationEvidenceRecord;
import com.qsp.trading.application.FillFinancialApplicationStore;
import com.qsp.trading.domain.FeeConversionStatus;
import com.qsp.trading.domain.FeeValuationEvidence;
import com.qsp.trading.domain.Fill;
import com.qsp.trading.domain.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;

/** PostgreSQL row claims serialize duplicate Fill and same-Order local totals. */
public final class JooqFillFinancialApplicationStore implements FillFinancialApplicationStore {
    private final DSLContext dsl;
    public JooqFillFinancialApplicationStore(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public ApplicationState claim(Fill f, Instant time) {
        dsl.insertInto(FILL_FINANCIAL_APPLICATION)
                .set(FILL_FINANCIAL_APPLICATION.FILL_ID, f.fillId())
                .set(FILL_FINANCIAL_APPLICATION.ORDER_ID, f.orderId())
                .set(FILL_FINANCIAL_APPLICATION.PORTFOLIO_ID, f.portfolioId())
                .set(FILL_FINANCIAL_APPLICATION.POSITION_ID, f.positionId())
                .set(FILL_FINANCIAL_APPLICATION.STATE, "PENDING_AUTHORITY")
                .set(FILL_FINANCIAL_APPLICATION.UPDATED_AT, at(time))
                .onConflict(FILL_FINANCIAL_APPLICATION.FILL_ID).doNothing().execute();
        var row = dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(f.fillId())).forUpdate().fetchOne();
        if (row == null || !row.getOrderId().equals(f.orderId())
                || !row.getPortfolioId().equals(f.portfolioId())
                || !row.getPositionId().equals(f.positionId()))
            throw new IllegalStateException("Fill application claim lineage mismatch");
        return new ApplicationState(row.getState(), row.getFeeEvidenceId());
    }

    @Override public void markPending(Fill f, String state, Instant time) {
        if (!"PENDING_FEE_VALUATION".equals(state) && !"PENDING_AUTHORITY".equals(state)
                && !"READY_TO_APPLY".equals(state) && !"STALE_EXIT_FLOW".equals(state))
            throw new IllegalArgumentException("invalid pending application state");
        int changed = dsl.update(FILL_FINANCIAL_APPLICATION)
                .set(FILL_FINANCIAL_APPLICATION.STATE, state)
                .set(FILL_FINANCIAL_APPLICATION.UPDATED_AT, at(time))
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(f.fillId()))
                .and(FILL_FINANCIAL_APPLICATION.STATE.ne("APPLIED")).execute();
        if (changed != 1) throw new IllegalStateException("Fill application is already applied");
    }

    @Override public void markApplied(Fill f, UUID evidenceId, Instant time) {
        int changed = dsl.update(FILL_FINANCIAL_APPLICATION)
                .set(FILL_FINANCIAL_APPLICATION.STATE, "APPLIED")
                .set(FILL_FINANCIAL_APPLICATION.FEE_EVIDENCE_ID, evidenceId)
                .set(FILL_FINANCIAL_APPLICATION.APPLIED_AT, at(time))
                .set(FILL_FINANCIAL_APPLICATION.UPDATED_AT, at(time))
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(f.fillId()))
                .and(FILL_FINANCIAL_APPLICATION.STATE.ne("APPLIED")).execute();
        if (changed != 1) throw new IllegalStateException("Fill application already committed");
    }

    @Override public Optional<LocalOrderTotals> localOrderTotals(UUID id) {
        var row = dsl.selectFrom(ORDER_APPLIED_FILL_TOTALS)
                .where(ORDER_APPLIED_FILL_TOTALS.ORDER_ID.eq(id)).forUpdate().fetchOne();
        return Optional.ofNullable(row).map(r -> new LocalOrderTotals(r.getAppliedQuantity(),
                r.getAppliedQuoteAmount(), r.getAppliedFillCount()));
    }

    @Override public LocalOrderTotals persistedOrderTotals(UUID id) {
        var facts = dsl.select(org.jooq.impl.DSL.coalesce(org.jooq.impl.DSL.sum(FILL_RECORD.QUANTITY), BigDecimal.ZERO),
                        org.jooq.impl.DSL.coalesce(org.jooq.impl.DSL.sum(FILL_RECORD.QUOTE_AMOUNT), BigDecimal.ZERO),
                        org.jooq.impl.DSL.count(FILL_RECORD.ID))
                .from(FILL_RECORD).where(FILL_RECORD.ORDER_ID.eq(id)).fetchOne();
        return new LocalOrderTotals(facts.value1(), facts.value2(), facts.value3().longValue());
    }

    @Override public void markUnappliedExitStale(UUID orderId, Instant time) {
        dsl.update(FILL_FINANCIAL_APPLICATION)
                .set(FILL_FINANCIAL_APPLICATION.STATE, "STALE_EXIT_FLOW")
                .set(FILL_FINANCIAL_APPLICATION.UPDATED_AT, at(time))
                .where(FILL_FINANCIAL_APPLICATION.ORDER_ID.eq(orderId))
                .and(FILL_FINANCIAL_APPLICATION.STATE.ne("APPLIED"))
                .execute();
    }

    @Override public void lockOrderForFinalization(UUID id) {
        if (dsl.selectFrom(ORDER_RECORD).where(ORDER_RECORD.ID.eq(id)).forUpdate().fetchOne() == null)
            throw new IllegalArgumentException("unknown Order for finalization");
    }

    @Override public boolean hasUnappliedFill(UUID id) {
        return dsl.fetchExists(dsl.selectOne().from(FILL_RECORD)
                .leftJoin(FILL_FINANCIAL_APPLICATION)
                .on(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(FILL_RECORD.ID))
                .where(FILL_RECORD.ORDER_ID.eq(id))
                .and(FILL_FINANCIAL_APPLICATION.STATE.isNull()
                        .or(FILL_FINANCIAL_APPLICATION.STATE.ne("APPLIED"))));
    }

    @Override public boolean entryFinalized(UUID id) {
        return dsl.fetchExists(ENTRY_ORDER_FINALIZATION,
                ENTRY_ORDER_FINALIZATION.ORDER_ID.eq(id));
    }

    @Override public void recordEntryFinalization(Order order, LocalOrderTotals totals,
            BigDecimal released, Instant time) {
        dsl.insertInto(ENTRY_ORDER_FINALIZATION)
                .set(ENTRY_ORDER_FINALIZATION.ORDER_ID, order.orderId())
                .set(ENTRY_ORDER_FINALIZATION.PORTFOLIO_ID, order.portfolioId())
                .set(ENTRY_ORDER_FINALIZATION.POSITION_ID, order.positionId())
                .set(ENTRY_ORDER_FINALIZATION.OBSERVED_TERMINAL_STATUS, order.status().name())
                .set(ENTRY_ORDER_FINALIZATION.LOCAL_APPLIED_QUANTITY, totals.quantity())
                .set(ENTRY_ORDER_FINALIZATION.LOCAL_APPLIED_QUOTE, totals.quote())
                .set(ENTRY_ORDER_FINALIZATION.RELEASED_RESERVATION, released)
                .set(ENTRY_ORDER_FINALIZATION.FINALIZED_AT, at(time)).execute();
    }

    @Override public void addLocalOrderTotals(Fill f) {
        dsl.insertInto(ORDER_APPLIED_FILL_TOTALS)
                .set(ORDER_APPLIED_FILL_TOTALS.ORDER_ID, f.orderId())
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUANTITY, BigDecimal.ZERO)
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUOTE_AMOUNT, BigDecimal.ZERO)
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_FILL_COUNT, 0L)
                .onConflict(ORDER_APPLIED_FILL_TOTALS.ORDER_ID).doNothing().execute();
        var row = dsl.selectFrom(ORDER_APPLIED_FILL_TOTALS)
                .where(ORDER_APPLIED_FILL_TOTALS.ORDER_ID.eq(f.orderId()))
                .forUpdate().fetchOne();
        if (entryFinalized(f.orderId()))
            throw new IllegalStateException("entry Order is already financially finalized");
        var order = dsl.select(ORDER_RECORD.NORMALIZED_QUANTITY).from(ORDER_RECORD)
                .where(ORDER_RECORD.ID.eq(f.orderId())).fetchOne();
        if (row == null || order == null
                || row.getAppliedQuantity().add(f.quantity()).compareTo(order.value1()) > 0)
            throw new IllegalStateException("local Fill quantity exceeds persisted Order limit");
        int changed = dsl.update(ORDER_APPLIED_FILL_TOTALS)
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUANTITY,
                        row.getAppliedQuantity().add(f.quantity()))
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_QUOTE_AMOUNT,
                        row.getAppliedQuoteAmount().add(f.quoteAmount()))
                .set(ORDER_APPLIED_FILL_TOTALS.APPLIED_FILL_COUNT,
                        Math.addExact(row.getAppliedFillCount(), 1))
                .where(ORDER_APPLIED_FILL_TOTALS.ORDER_ID.eq(f.orderId()))
                .and(ORDER_APPLIED_FILL_TOTALS.APPLIED_FILL_COUNT.eq(row.getAppliedFillCount()))
                .execute();
        if (changed != 1) throw new IllegalStateException("stale local Order applied totals");
    }

    @Override public Optional<FeeValuationEvidence> evidenceFor(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(FEE_VALUATION_EVIDENCE)
                .where(FEE_VALUATION_EVIDENCE.FILL_ID.eq(id)).fetchOne()).map(this::domain);
    }

    @Override public FeeValuationEvidence appendEvidence(FeeValuationEvidence evidence) {
        Objects.requireNonNull(evidence);
        dsl.insertInto(FEE_VALUATION_EVIDENCE)
                .set(FEE_VALUATION_EVIDENCE.EVIDENCE_ID, evidence.evidenceId())
                .set(FEE_VALUATION_EVIDENCE.FILL_ID, evidence.fillId())
                .set(FEE_VALUATION_EVIDENCE.ISSUER, evidence.issuer())
                .set(FEE_VALUATION_EVIDENCE.AUTHORITY_TYPE, evidence.authorityType())
                .set(FEE_VALUATION_EVIDENCE.SOURCE_EVIDENCE_KEY, evidence.sourceEvidenceKey())
                .set(FEE_VALUATION_EVIDENCE.ORIGINAL_FEE_AMOUNT, evidence.originalFeeAmount())
                .set(FEE_VALUATION_EVIDENCE.ORIGINAL_FEE_ASSET, evidence.originalFeeAsset())
                .set(FEE_VALUATION_EVIDENCE.ACCOUNTING_CURRENCY, evidence.accountingCurrency())
                .set(FEE_VALUATION_EVIDENCE.VALUATION_STATUS, evidence.valuationStatus().name())
                .set(FEE_VALUATION_EVIDENCE.CONVERSION_RATE, evidence.conversionRate())
                .set(FEE_VALUATION_EVIDENCE.FEE_QUOTE_VALUE, evidence.feeQuoteValue())
                .set(FEE_VALUATION_EVIDENCE.CONVERSION_SOURCE, evidence.conversionSource())
                .set(FEE_VALUATION_EVIDENCE.CONVERSION_AS_OF, at(evidence.conversionAsOf()))
                .set(FEE_VALUATION_EVIDENCE.SOURCE_FACT_AT, at(evidence.sourceFactAt()))
                .set(FEE_VALUATION_EVIDENCE.RECORDED_AT, at(evidence.recordedAt()))
                .set(FEE_VALUATION_EVIDENCE.PREDECESSOR_EVIDENCE_ID, evidence.predecessorEvidenceId())
                .onConflictDoNothing().execute();
        var canonical = evidenceFor(evidence.fillId()).orElseThrow(
                () -> new IllegalStateException("evidence key belongs to another Fill"));
        if (!sameEvidence(canonical, evidence))
            throw new IllegalStateException("conflicting FeeValuationEvidence");
        return canonical;
    }

    private static boolean sameEvidence(FeeValuationEvidence a, FeeValuationEvidence b) {
        return a.evidenceId().equals(b.evidenceId()) && a.fillId().equals(b.fillId())
                && a.issuer().equals(b.issuer()) && a.authorityType().equals(b.authorityType())
                && a.sourceEvidenceKey().equals(b.sourceEvidenceKey())
                && a.originalFeeAmount().compareTo(b.originalFeeAmount()) == 0
                && a.originalFeeAsset().equals(b.originalFeeAsset())
                && a.accountingCurrency().equals(b.accountingCurrency())
                && a.valuationStatus() == b.valuationStatus()
                && same(a.conversionRate(), b.conversionRate())
                && a.feeQuoteValue().compareTo(b.feeQuoteValue()) == 0
                && Objects.equals(a.conversionSource(), b.conversionSource())
                && Objects.equals(a.conversionAsOf(), b.conversionAsOf())
                && a.sourceFactAt().equals(b.sourceFactAt())
                && a.recordedAt().equals(b.recordedAt())
                && Objects.equals(a.predecessorEvidenceId(), b.predecessorEvidenceId());
    }
    private static boolean same(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }

    private FeeValuationEvidence domain(FeeValuationEvidenceRecord r) {
        return new FeeValuationEvidence(r.getEvidenceId(), r.getFillId(), r.getIssuer(),
                r.getAuthorityType(), r.getSourceEvidenceKey(), r.getOriginalFeeAmount(),
                r.getOriginalFeeAsset(), r.getAccountingCurrency(),
                FeeConversionStatus.valueOf(r.getValuationStatus()), r.getConversionRate(),
                r.getFeeQuoteValue(), r.getConversionSource(), instant(r.getConversionAsOf()),
                r.getSourceFactAt().toInstant(), r.getRecordedAt().toInstant(),
                r.getPredecessorEvidenceId());
    }
    private static OffsetDateTime at(Instant time) {
        return time == null ? null : time.atOffset(ZoneOffset.UTC);
    }
    private static Instant instant(OffsetDateTime time) {
        return time == null ? null : time.toInstant();
    }
}
