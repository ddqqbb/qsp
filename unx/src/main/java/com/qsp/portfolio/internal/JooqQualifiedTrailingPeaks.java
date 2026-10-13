package com.qsp.portfolio.internal;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.portfolio.api.ActivePositionExitFacts;
import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.api.PositionNetProfitRateEvidence;
import com.qsp.portfolio.api.PositionView;
import com.qsp.portfolio.api.QualifiedTrailingPeaks;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

/** Portfolio's only exact qualified Peak writer. Every preview is made under B01's ledger locks. */
public final class JooqQualifiedTrailingPeaks implements QualifiedTrailingPeaks {
    private static final JsonMapper JSON = new JsonMapper();
    private final DSLContext dsl;
    private final MarketValuationPriceQueryService market;
    private final MarketQueryService marketQueries;
    private final QspClock clock;

    public JooqQualifiedTrailingPeaks(DSLContext dsl,
            MarketValuationPriceQueryService market, MarketQueryService marketQueries,
            QspClock clock) {
        this.dsl = Objects.requireNonNull(dsl);
        this.market = Objects.requireNonNull(market);
        this.marketQueries = Objects.requireNonNull(marketQueries);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override public Preparation prepare(ActivePositionExitFacts.Read read, PositionView target,
            UUID configSnapshotId, String expectedReference, String interval) {
        requireTransaction();
        Objects.requireNonNull(read); Objects.requireNonNull(target);
        Objects.requireNonNull(configSnapshotId); Objects.requireNonNull(expectedReference);
        Objects.requireNonNull(interval);
        if (read.conflictingCaptures() || read.valuation().isEmpty() || read.rates().isEmpty())
            return refused(Status.NOT_READY);
        var valuation = read.valuation().orElseThrow();
        var rates = read.rates().orElseThrow();
        var request = valuation.request();
        if (!read.members().contains(target) || !target.portfolioId().equals(read.ledger().portfolioId())
                || !target.exitDefinitionReference().equals(expectedReference)
                || !target.state().equals("OPEN") && !target.state().equals("DEEP_HOLD")
                || target.remainingQuantity().signum() <= 0
                || !request.marketInterval().equals(interval)
                || !request.kind().equals(com.qsp.portfolio.api.PortfolioValuationRequest.Kind
                        .CURRENT_LEDGER_AT_MARKET_BOUNDARY)
                || valuation.portfolioRevision() != read.ledger().revision()
                || rates.portfolioRevision() != read.ledger().revision()
                || !rates.snapshotId().equals(request.snapshotId()))
            return refused(Status.NOT_READY);
        if (target.highestProfitRate() != null || target.highestProfitRateAt() != null
                || target.highestPrice() != null
                || dsl.fetchOne("SELECT position_id FROM portfolio_peak_genesis WHERE position_id = ?",
                        target.positionId()) == null)
            return refused(Status.LEGACY_UNQUALIFIED);
        var rate = rates.positions().stream().filter(p -> p.positionId().equals(target.positionId()))
                .findFirst().orElse(null);
        var positionValue = valuation.positions().stream()
                .filter(p -> p.positionId().equals(target.positionId())).findFirst().orElse(null);
        if (rate == null || positionValue == null
                || rate.kind() != PositionNetProfitRateEvidence.Kind.CURRENT_ESTIMATED_FULL_POSITION
                || rate.positionRevision() != target.revision()
                || !rate.strategyVersionId().equals(target.strategyVersionId())
                || !positionValue.ledgerPosition().equals(target)
                || rate.originalAcquisitionCost() == null
                || rate.originalAcquisitionCost().signum() <= 0
                || rate.originalAcquisitionCost().compareTo(target.acquisitionCost()) != 0
                || rate.netProfit() == null || positionValue.totalPositionPnL() == null
                || rate.netProfit().compareTo(positionValue.totalPositionPnL()) != 0
                || rate.marketFact() == null || rate.feeFact() == null
                || rate.quoteProof() == null || rate.runProof() == null
                || rate.appliedFinancialPnL() == null)
            return refused(Status.NOT_READY);
        var priced = market.priceAt(new ValuationPriceRequest(target.symbol(), interval,
                request.valuationAsOf()));
        if (priced.status() != ValuationPriceEvidence.Status.QUALIFIED
                || !priced.fact().orElseThrow().equals(rate.marketFact()))
            return refused(Status.NOT_READY);
        var price = rate.marketFact();
        long seconds = marketQueries.intervalDuration(interval).getSeconds();
        if (price.openTime().getNano() != 0 || Math.floorMod(price.openTime().getEpochSecond(), seconds) != 0)
            return refused(Status.NOT_READY);
        long barSequence = Math.floorDiv(price.openTime().getEpochSecond(), seconds);
        if (target.openedAt() == null || price.closeTime().isBefore(target.openedAt()))
            return refused(Status.NOT_READY);
        var events = dsl.fetch("""
                SELECT e.event_sequence, e.fill_id, e.side, e.position_revision, e.portfolio_revision
                  FROM portfolio_applied_event_epoch e WHERE e.position_id = ?
                 ORDER BY e.event_sequence
                """, target.positionId());
        long appliedCount = ((Number) dsl.fetchValue("""
                SELECT count(*) FROM fill_financial_application
                 WHERE position_id = ? AND state = 'APPLIED'
                """, target.positionId())).longValue();
        if (events.isEmpty() || events.size() != appliedCount) return refused(Status.NOT_READY);
        var epoch = new ArrayList<String>();
        long sequence = 0;
        for (var row : events) {
            long next = row.get("event_sequence", Long.class);
            if (next != ++sequence) return refused(Status.NOT_READY);
            epoch.add(next + ":" + row.get("fill_id", UUID.class) + ":"
                    + row.get("side", String.class) + ":"
                    + row.get("position_revision", Long.class) + ":"
                    + row.get("portfolio_revision", Long.class));
        }
        String epochHash = sha(String.join("|", epoch));
        String contentHash = sourceHash(target, rate, positionValue);
        var v022 = dsl.fetchOne("""
                SELECT content_hash FROM position_net_profit_rate_evidence
                 WHERE snapshot_id = ? AND portfolio_id = ? AND portfolio_revision = ?
                """, rates.snapshotId(), rates.portfolioId(), rates.portfolioRevision());
        if (v022 == null) return refused(Status.NOT_READY);
        String snapshotHash = v022.get("content_hash", String.class);
        String identityHash = sha(rates.snapshotId() + "|" + snapshotHash + "|"
                + target.revision() + "|" + read.ledger().revision() + "|"
                + price.id() + "|" + rate.feeFact().snapshotId() + "|"
                + rate.quoteProof().sourceFactId() + "|" + rate.runProof().sourceFactId());
        String semantic = sha(target.positionId() + "|" + target.strategyVersionId() + "|"
                + request.executionMode() + "|" + request.runScope() + "|" + target.symbol() + "|"
                + interval + "|" + price.id() + "|" + barSequence + "|" + sequence
                + "|PEAK_OBSERVATION");
        Record existing = dsl.fetchOne("SELECT * FROM portfolio_peak_observation WHERE semantic_key_hash = ?",
                semantic);
        if (existing != null) {
            return existing.get("source_content_hash", String.class).equals(contentHash)
                    && existing.get("financial_epoch_hash", String.class).equals(epochHash)
                    && existing.get("net_profit", BigDecimal.class).compareTo(rate.netProfit()) == 0
                    && existing.get("original_cost", BigDecimal.class)
                            .compareTo(rate.originalAcquisitionCost()) == 0
                    ? refused(Status.REPLAY) : refused(Status.CONFLICT);
        }
        Record state = dsl.fetchOne("SELECT * FROM portfolio_peak_state WHERE position_id = ? FOR UPDATE",
                target.positionId());
        BigDecimal peakProfit = rate.netProfit();
        BigDecimal peakCost = rate.originalAcquisitionCost();
        long expectedRevision = 0;
        boolean sameBarNewFinancialEpoch = false;
        if (state != null) {
            expectedRevision = state.get("revision", Long.class);
            if (!state.get("origin_strategy_version_id", UUID.class).equals(target.strategyVersionId())
                    || !state.get("config_snapshot_id", UUID.class).equals(configSnapshotId)
                    || !state.get("exit_definition_reference", String.class).equals(expectedReference)
                    || !state.get("execution_mode", String.class).equals(request.executionMode())
                    || !state.get("run_scope", String.class).equals(request.runScope())
                    || !state.get("symbol", String.class).equals(target.symbol())
                    || !state.get("market_interval", String.class).equals(interval)
                    || state.get("original_cost", BigDecimal.class)
                            .compareTo(rate.originalAcquisitionCost()) != 0)
                return refused(Status.NOT_READY);
            long lastBar = state.get("last_market_bar_sequence", Long.class);
            long lastEpoch = state.get("last_financial_epoch_sequence", Long.class);
            if (barSequence < lastBar || sequence < lastEpoch
                    || barSequence == lastBar && sequence <= lastEpoch
                    || price.firstAcceptedClosedAt().isBefore(state.get(
                            "last_market_first_accepted_closed_at", OffsetDateTime.class).toInstant()))
                return refused(Status.OUT_OF_ORDER);
            if (barSequence > lastBar + 1 && !pendingExitCoversMissingBars(
                    target.positionId(), lastBar + 1, barSequence, seconds))
                return refused(Status.OUT_OF_ORDER);
            sameBarNewFinancialEpoch = barSequence == lastBar && sequence > lastEpoch;
            var previousP = state.get("peak_profit", BigDecimal.class);
            var previousC = state.get("peak_cost", BigDecimal.class);
            if (previousP.multiply(peakCost).compareTo(peakProfit.multiply(previousC)) >= 0) {
                peakProfit = previousP;
                peakCost = previousC;
            }
        } else {
            // The Position cannot have had a qualified P/C before its first
            // applicable CLOSED boundary. A later first Peak needs proof that
            // every skipped boundary was in an unresolved exit, not just V023
            // genesis or Market continuity at the current boundary.
            long openingBar = Math.floorDiv(target.openedAt().getEpochSecond(), seconds);
            if (barSequence < openingBar || !pendingExitCoversMissingBars(
                    target.positionId(), openingBar, barSequence, seconds))
                return refused(Status.NOT_READY);
        }
        return new Preparation(Status.FRESH, peakProfit, peakCost,
                new Candidate(semantic, target.positionId(), target.strategyVersionId(),
                        configSnapshotId, expectedReference, request.executionMode(), request.runScope(),
                        target.symbol(), interval, price.id(), barSequence, price.openTime(),
                        price.closeTime(), price.firstAcceptedClosedAt(), price.committedAt(),
                        sequence, epochHash, rates.snapshotId(), snapshotHash, contentHash,
                        identityHash, target.revision(), read.ledger().revision(),
                        rate.originalAcquisitionCost(), rate.netProfit(), peakCost, peakProfit,
                        clock.now(), expectedRevision, sameBarNewFinancialEpoch));
    }

    @Override public void admit(Candidate c) {
        requireTransaction();
        Objects.requireNonNull(c);
        var position = dsl.fetchOne("SELECT revision FROM portfolio_position WHERE id = ? FOR UPDATE",
                c.positionId());
        if (position == null || position.get("revision", Long.class) != c.positionRevision())
            throw new IllegalStateException("Peak admission lost Position lock/revision");
        var state = dsl.fetchOne("SELECT revision FROM portfolio_peak_state WHERE position_id = ? FOR UPDATE",
                c.positionId());
        long actualRevision = state == null ? 0 : state.get("revision", Long.class);
        if (actualRevision != c.expectedStateRevision())
            throw new IllegalStateException("Peak admission lost state revision");
        int inserted = dsl.execute("""
                INSERT INTO portfolio_peak_observation
                (semantic_key_hash, position_id, origin_strategy_version_id, config_snapshot_id,
                 exit_definition_reference, execution_mode, run_scope, symbol, market_interval,
                 market_bar_id, market_bar_sequence, market_open_time, market_close_time,
                 market_first_accepted_closed_at, market_committed_at, financial_epoch_sequence,
                 financial_epoch_hash, snapshot_id, snapshot_content_hash, source_content_hash,
                 source_identity_hash, position_revision, portfolio_revision, original_cost, net_profit,
                 effective_peak_cost, effective_peak_profit, recorded_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::timestamptz,
                        ?::timestamptz, ?::timestamptz, ?::timestamptz,
                        ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::timestamptz)
                """, c.semanticKeyHash(), c.positionId(), c.originVersionId(), c.configSnapshotId(),
                c.exitDefinitionReference(), c.executionMode(), c.runScope(), c.symbol(), c.interval(),
                c.marketBarId(), c.marketBarSequence(), at(c.marketOpenTime()), at(c.marketCloseTime()),
                at(c.marketFirstAcceptedAt()), at(c.marketCommittedAt()), c.financialEpochSequence(),
                c.financialEpochHash(), c.snapshotId(), c.snapshotContentHash(), c.sourceContentHash(),
                c.sourceIdentityHash(), c.positionRevision(), c.portfolioRevision(), c.originalCost(),
                c.netProfit(), c.effectivePeakCost(), c.effectivePeakProfit(), at(c.recordedAt()));
        if (inserted != 1) throw new IllegalStateException("Peak observation insert did not occur");
        if (state == null) {
            int count = dsl.execute("""
                    INSERT INTO portfolio_peak_state
                    (position_id, origin_strategy_version_id, config_snapshot_id,
                     exit_definition_reference, execution_mode, run_scope, symbol, market_interval,
                     original_cost, peak_cost, peak_profit, last_market_bar_sequence,
                     last_market_first_accepted_closed_at, last_financial_epoch_sequence,
                     last_observation_key_hash, revision)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::timestamptz, ?, ?, 1)
                    """, c.positionId(), c.originVersionId(), c.configSnapshotId(),
                    c.exitDefinitionReference(), c.executionMode(), c.runScope(), c.symbol(), c.interval(),
                    c.originalCost(), c.effectivePeakCost(), c.effectivePeakProfit(),
                    c.marketBarSequence(), at(c.marketFirstAcceptedAt()), c.financialEpochSequence(),
                    c.semanticKeyHash());
            if (count != 1) throw new IllegalStateException("Peak state insert did not occur");
        } else {
            int count = dsl.execute("""
                    UPDATE portfolio_peak_state SET peak_cost = ?, peak_profit = ?,
                        last_market_bar_sequence = ?, last_market_first_accepted_closed_at = ?::timestamptz,
                        last_financial_epoch_sequence = ?, last_observation_key_hash = ?,
                        revision = revision + 1
                     WHERE position_id = ? AND revision = ?
                    """, c.effectivePeakCost(), c.effectivePeakProfit(), c.marketBarSequence(),
                    at(c.marketFirstAcceptedAt()), c.financialEpochSequence(), c.semanticKeyHash(),
                    c.positionId(), c.expectedStateRevision());
            if (count != 1) throw new IllegalStateException("Peak state CAS failed");
        }
    }

    private static String sourceHash(PositionView p,
            PositionNetProfitRateEvidence.PositionRate rate,
            PortfolioValuationResult.PositionValuation value) {
        var a = rate.appliedFinancialPnL();
        // Capture IDs, revisions, and legacy Peak projection are proof identity, not content.
        return sha(JSON.writeValueAsString(new Object[] { p.positionId(), p.portfolioId(), p.symbol(),
                p.strategyVersionId(), p.entryTradingIntentId(), p.exitDefinitionReference(), p.state(),
                p.acquiredQuantity(), p.remainingQuantity(), p.grossBuyQuoteAmount(),
                p.entryFeeQuoteValue(), p.acquisitionCost(), p.remainingCostBasis(), p.realizedPnL(),
                p.averageEntryPrice(), p.openedAt(), p.preExitState(), rate.kind(),
                rate.originalAcquisitionCost(), rate.netProfit(), rate.returnPolicyId(),
                a.acquisitionCost(), a.remainingCostBasis(), a.releasedCostBasisToDate(),
                a.appliedRealizedPnL(), rate.marketFact(), rate.feeFact(), rate.quoteProof(),
                rate.runProof(), value.provenRealizedPnL(), value.unrealizedPnL(),
                value.estimatedExitFeeQuote(), value.totalPositionPnL() }));
    }

    private boolean pendingExitCoversMissingBars(UUID positionId,
            long fromInclusive, long toExclusive, long intervalSeconds) {
        long next = fromInclusive;
        while (next < toExclusive) {
            Instant boundary = Instant.ofEpochSecond(Math.multiplyExact(next + 1, intervalSeconds));
            var flows = dsl.fetch("""
                    SELECT started_at, ended_at FROM position_exit_flow
                     WHERE position_id = ? AND state = 'CANCELLED'
                       AND started_at <= ?::timestamptz AND ended_at > ?::timestamptz
                     ORDER BY started_at LIMIT 2
                    """, positionId, at(boundary), at(boundary));
            if (flows.size() != 1) return false;
            Instant end = flows.getFirst().get("ended_at", OffsetDateTime.class).toInstant();
            long lastCoveredCloseSecond = end.getEpochSecond() - (end.getNano() == 0 ? 1 : 0);
            long lastCoveredBar = Math.floorDiv(lastCoveredCloseSecond, intervalSeconds) - 1;
            if (lastCoveredBar < next) return false;
            next = Math.min(lastCoveredBar, toExclusive - 1) + 1;
        }
        return true;
    }

    private static Preparation refused(Status status) { return Preparation.refused(status); }
    private static OffsetDateTime at(Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
    private static void requireTransaction() {
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("Peak authority requires Strategy claim transaction");
    }
    private static String sha(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
