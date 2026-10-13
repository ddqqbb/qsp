package com.qsp.portfolio.internal;

import com.qsp.portfolio.api.ActivePositionExitFacts;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.api.PortfolioValuationRequest;
import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.api.PortfolioValuations;
import com.qsp.portfolio.api.PositionNetProfitRateEvidence;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.PositionQuery;
import com.qsp.portfolio.api.PositionView;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Locks existing ledger rows while Strategy claims its evaluation; no valuation is created here. */
public final class JooqActivePositionExitFacts implements ActivePositionExitFacts {
    private static final int PAGE = 200;
    private static final int MAX = 10_000;
    private final DSLContext dsl;
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final PortfolioValuations valuations;

    public JooqActivePositionExitFacts(DSLContext dsl, PortfolioQueries portfolios,
            PositionQueries positions, PortfolioValuations valuations) {
        this.dsl = Objects.requireNonNull(dsl);
        this.portfolios = Objects.requireNonNull(portfolios);
        this.positions = Objects.requireNonNull(positions);
        this.valuations = Objects.requireNonNull(valuations);
    }

    @Override public List<UUID> originVersions(PortfolioScope scope, String symbol) {
        Objects.requireNonNull(scope); Objects.requireNonNull(symbol);
        var portfolio = portfolios.byScope(scope);
        if (portfolio.isEmpty()) return List.of();
        return dsl.fetch("""
                SELECT DISTINCT strategy_version_id FROM portfolio_position
                 WHERE portfolio_id = ? AND symbol = ?
                   AND state IN ('OPEN', 'DEEP_HOLD', 'PENDING_EXIT')
                 ORDER BY strategy_version_id
                """, portfolio.orElseThrow().portfolioId(), symbol)
                .map(row -> row.get("strategy_version_id", UUID.class));
    }

    @Override public Optional<Read> read(PortfolioScope scope, String symbol,
            String interval, Instant asOf) {
        Objects.requireNonNull(scope); Objects.requireNonNull(symbol);
        Objects.requireNonNull(interval); Objects.requireNonNull(asOf);
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("active exit facts require Strategy claim transaction");
        var located = portfolios.byScope(scope);
        if (located.isEmpty()) return Optional.empty();
        UUID portfolioId = located.orElseThrow().portfolioId();
        if (dsl.fetchOne("SELECT id FROM portfolio WHERE id = ? FOR UPDATE", portfolioId) == null)
            return Optional.empty();
        long count = positions.totalCount(portfolioId);
        if (count > MAX) return Optional.empty();
        // The bound matches V021; a partial member lock or page is never certified.
        var locked = dsl.fetch("SELECT id FROM portfolio_position WHERE portfolio_id = ? "
                + "ORDER BY id LIMIT ? FOR UPDATE", portfolioId, MAX + 1);
        if (locked.size() != count) return Optional.empty();
        var ledger = portfolios.byId(portfolioId).orElseThrow();
        if (!ledger.scope().equals(scope)) return Optional.empty();
        var members = new ArrayList<PositionView>();
        String cursor = null;
        do {
            var page = positions.list(new PositionQuery(portfolioId, null, null, null, PAGE, cursor));
            members.addAll(page.items());
            cursor = page.nextCursor();
            if (members.size() > MAX) return Optional.empty();
        } while (cursor != null);
        if (members.size() != count || positions.totalCount(portfolioId) != count
                || portfolios.byId(portfolioId).map(p -> p.revision()).orElse(-1L)
                        != ledger.revision())
            return Optional.empty();
        var ids = dsl.fetch("""
                SELECT snapshot_id FROM portfolio_valuation_evidence
                 WHERE portfolio_id = ? AND valuation_kind = 'CURRENT_LEDGER_AT_MARKET_BOUNDARY'
                   AND execution_mode = ? AND run_scope = ? AND market_interval = ?
                   AND valuation_as_of = ?::timestamptz AND portfolio_revision = ?
                 ORDER BY persisted_at, snapshot_id LIMIT 101
                """, portfolioId, scope.executionMode(), scope.runScope(), interval,
                OffsetDateTime.ofInstant(asOf, ZoneOffset.UTC), ledger.revision())
                .map(row -> row.get("snapshot_id", UUID.class));
        if (ids.isEmpty()) return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), false));
        if (ids.size() > 100) return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), true));
        PortfolioValuationResult currentValue = null;
        PositionNetProfitRateEvidence currentRates = null;
        for (var id : ids) {
            var value = valuations.bySnapshotId(id);
            var rates = valuations.ratesBySnapshotId(id);
            if (value.isEmpty() || rates.isEmpty())
                return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), true));
            var candidateRates = rates.orElseThrow();
            // An accepted Peak-only update advances Position revision but not Portfolio
            // economic revision. Its older V022 capture cannot conflict with a current
            // capture, and cannot be reused when no current capture exists.
            if (!matchesCurrentMembers(candidateRates, members)) continue;
            var candidateValue = value.orElseThrow();
            if (!candidateValue.request().portfolioId().equals(portfolioId)
                    || !candidateValue.request().kind().equals(
                            PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY)
                    || candidateValue.portfolioRevision() != ledger.revision()
                    || candidateValue.completeMemberCount() != count
                    || !candidateRates.portfolioId().equals(portfolioId)
                    || candidateRates.portfolioRevision() != ledger.revision())
                return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), true));
            if (currentValue == null) {
                currentValue = candidateValue;
                currentRates = candidateRates;
            } else if (!candidateRates.positions().equals(currentRates.positions())
                    || !sameValuationContent(currentValue, candidateValue)) {
                return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), true));
            }
        }
        if (currentValue == null)
            return Optional.of(new Read(ledger, members, Optional.empty(), Optional.empty(), false));
        return Optional.of(new Read(ledger, members, Optional.of(currentValue),
                Optional.of(currentRates), false));
    }

    private static boolean matchesCurrentMembers(
            PositionNetProfitRateEvidence rates, List<PositionView> members) {
        if (rates.positions().size() != members.size()) return false;
        var byId = new java.util.HashMap<UUID, PositionView>();
        for (var member : members)
            if (byId.putIfAbsent(member.positionId(), member) != null) return false;
        return rates.positions().stream().allMatch(rate -> {
            var member = byId.get(rate.positionId());
            return member != null && rate.positionRevision() == member.revision()
                    && rate.strategyVersionId().equals(member.strategyVersionId());
        });
    }

    private static boolean sameValuationContent(PortfolioValuationResult first,
            PortfolioValuationResult other) {
        if (other.portfolioRevision() != first.portfolioRevision()) return false;
        var request = other.request();
        if (!first.request().equals(new PortfolioValuationRequest(first.request().snapshotId(),
                request.portfolioId(), request.executionMode(), request.runScope(),
                request.runIdentity(), request.marketInterval(), request.valuationAsOf(),
                request.kind()))) return false;
        // Capture ID/time are observation identity. Every underlying V021 source fact
        // must agree before two V022 captures may count as one economic proof.
        return new PortfolioValuationResult(first.request(), null, first.portfolioRevision(),
                first.ledgerPortfolio(), first.completeMemberCount(), first.positions(),
                first.financialReadiness(), first.marketValuationReadiness(),
                first.portfolioAggregationReadiness(), first.runProof(), first.tradeAuditReasons(),
                first.realizedPnL(), first.unrealizedPnL(), first.totalPnL(),
                first.costBasisCapital(), first.equity(), first.capitalUtilization()).equals(
                new PortfolioValuationResult(first.request(), null, other.portfolioRevision(),
                        other.ledgerPortfolio(), other.completeMemberCount(), other.positions(),
                        other.financialReadiness(), other.marketValuationReadiness(),
                        other.portfolioAggregationReadiness(), other.runProof(),
                        other.tradeAuditReasons(), other.realizedPnL(), other.unrealizedPnL(),
                        other.totalPnL(), other.costBasisCapital(), other.equity(),
                        other.capitalUtilization()));
    }
}
