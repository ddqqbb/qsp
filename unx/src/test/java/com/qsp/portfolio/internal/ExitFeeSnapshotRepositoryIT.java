package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.market.application.MarketValuationPriceUseCase;
import com.qsp.market.internal.persistence.JooqMarketValuationPriceRepository;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.ExitFeeSnapshotUseCase;
import com.qsp.portfolio.application.ExitFeeSnapshotHash;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;

/** Only this test-owned fixture has an independently pre-attested source; production has none. */
class ExitFeeSnapshotRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final String ISSUER = "TEST_PREATTESTED_EXIT_FEE";
    private static DSLContext dsl;
    private static DataSourceTransactionManager manager;
    private static JooqExitFeeSnapshotStore store;
    private FixtureAuthority authority;
    private ExitFeeSnapshotUseCase useCase;

    @BeforeAll static void setup() {
        assertEquals(22, postgresMigrationsExecuted());
        manager = new DataSourceTransactionManager(postgresDataSource());
        dsl = DSL.using(new TransactionAwareDataSourceProxy(postgresDataSource()), SQLDialect.POSTGRES);
        store = new JooqExitFeeSnapshotStore(dsl);
    }

    @BeforeEach void fixture() {
        authority = new FixtureAuthority();
        useCase = service(qualifiedMarket());
    }

    private ExitFeeSnapshotUseCase service(MarketValuationPriceQueryService market) {
        return new ExitFeeSnapshotUseCase(authority, Set.of(ISSUER), store, market,
                Instant::now, manager);
    }

    @Test void exactQuoteFeeAndFullFrozenAuditSurviveRestart() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        authority.add(terms);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                useCase.freeze(terms.sourceFactId()).status());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.IDEMPOTENT,
                useCase.freeze(terms.sourceFactId()).status());
        var restarted = service(qualifiedMarket());
        var result = restarted.estimate(request(terms, new BigDecimal("80.125"), Instant.now().plusSeconds(10)));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED, result.status());
        var fact = result.fact().orElseThrow();
        assertEquals(new BigDecimal("0.10015625"), fact.estimatedExitFeeQuote());
        assertEquals(terms.snapshotId(), fact.snapshotId());
        assertEquals(terms.sourceFactId(), fact.sourceFactId());
        assertEquals(terms.issuanceProofId(), fact.issuanceProofId());
        assertEquals(terms.runIdentity(), fact.runIdentity());
        assertNotNull(fact.committedAt());
        assertTrue(!fact.committedAt().isAfter(fact.valuationAsOf()));
        assertEquals(64, fact.contentHash().length());
        assertEquals(1, count("portfolio_exit_fee_snapshot"));
        assertEquals(new BigDecimal("0.00000"), restarted.estimate(request(terms,
                BigDecimal.ZERO, Instant.now().plusSeconds(10))).fact().orElseThrow().estimatedExitFeeQuote());
    }

    @Test void noProductionIssuerAndCallerSuppliedLabelsCannotCreateAuthority() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                useCase.freeze(terms.sourceFactId()).status());
        authority.add(terms);
        var production = new ExitFeeSnapshotUseCase(authority, Set.of(), store, qualifiedMarket(),
                Instant::now, manager);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                production.freeze(terms.sourceFactId()).status());
        assertEquals(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE,
                production.estimate(request(terms, BigDecimal.ONE, Instant.now())).reason());
        assertEquals(0, count("portfolio_exit_fee_snapshot"));
    }

    @Test void scopeCurrencyFeeModelAndModeAreFailClosed() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        authority.add(terms);
        useCase.freeze(terms.sourceFactId());
        Instant asOf = Instant.now().plusSeconds(10);
        assertEquals(ExitFeeEstimateResult.Reason.NO_FROZEN_VERSION,
                useCase.estimate(new ExitFeeEstimateRequest("BACKTEST", "run:bt-1", "other-run",
                        null, "BTCUSDT", "1m", "USDT", "USDT", "USDT", BigDecimal.ONE, asOf)).reason());
        assertEquals(ExitFeeEstimateResult.Reason.CURRENCY_MISMATCH,
                useCase.estimate(new ExitFeeEstimateRequest("BACKTEST", "run:bt-1", "bt-1",
                        null, "BTCUSDT", "1m", "USDT", "USDT", "BTC", BigDecimal.ONE, asOf)).reason());
        assertEquals(ExitFeeEstimateResult.Reason.UNSUPPORTED_EXECUTION_MODE,
                useCase.estimate(new ExitFeeEstimateRequest("LIVE", "live", "live-1",
                        null, "BTCUSDT", "1m", "USDT", "USDT", "USDT", BigDecimal.ONE, asOf)).reason());
        assertEquals(ExitFeeEstimateResult.Reason.INVALID_GROSS_QUOTE,
                useCase.estimate(request(terms, BigDecimal.ONE.negate(), asOf)).reason());
        var tiered = terms(1, "run:bt-2", "bt-2", "TIERED", new BigDecimal("0.00125"));
        authority.add(tiered);
        useCase.freeze(tiered.sourceFactId());
        assertEquals(ExitFeeEstimateResult.Reason.UNSUPPORTED_FEE_MODEL,
                useCase.estimate(request(tiered, BigDecimal.ONE, asOf)).reason());
        var missing = terms(1, "run:bt-3", "bt-3", "QUOTE_PROPORTIONAL", null);
        authority.add(missing);
        useCase.freeze(missing.sourceFactId());
        assertEquals(ExitFeeEstimateResult.Reason.UNSUPPORTED_FEE_MODEL,
                useCase.estimate(request(missing, BigDecimal.ONE, asOf)).reason());
    }

    @Test void explicitlyAuthorizedZeroRateDiffersFromMissingRate() {
        var free = terms(1, "run:free", "free", "QUOTE_PROPORTIONAL", BigDecimal.ZERO);
        var missing = terms(1, "run:missing", "missing", "QUOTE_PROPORTIONAL", null);
        authority.add(free, missing);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                useCase.freeze(free.sourceFactId()).status());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                useCase.freeze(missing.sourceFactId()).status());
        Instant asOf = Instant.now().plusSeconds(10);
        var zero = useCase.estimate(request(free, new BigDecimal("80.125"), asOf));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED, zero.status());
        assertEquals(0, zero.fact().orElseThrow().estimatedExitFeeQuote().signum());
        assertEquals(BigDecimal.ZERO, zero.fact().orElseThrow().quoteFeeRate());
        var unavailable = useCase.estimate(request(missing, new BigDecimal("80.125"), asOf));
        assertEquals(ExitFeeEstimateResult.Status.PENDING_EXIT_FEE_ESTIMATE, unavailable.status());
        assertEquals(ExitFeeEstimateResult.Reason.UNSUPPORTED_FEE_MODEL, unavailable.reason());
        assertTrue(unavailable.fact().isEmpty());
    }

    @Test void differentSameVersionFactRecordsConflictWithoutChangingOriginal() {
        var first = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var second = copy(first, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("0.002"));
        authority.add(first, second);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN, useCase.freeze(first.sourceFactId()).status());
        Instant beforeConflict = Instant.now();
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(first, BigDecimal.ONE, beforeConflict)).status());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.CONFLICT,
                useCase.freeze(second.sourceFactId()).status());
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(first, BigDecimal.ONE, beforeConflict)).status());
        assertEquals(ExitFeeEstimateResult.Reason.FROZEN_CONFLICT,
                useCase.estimate(request(first, BigDecimal.ONE, Instant.now().plusSeconds(10))).reason());
        assertEquals(1, count("portfolio_exit_fee_snapshot"));
        assertEquals(1, count("portfolio_exit_fee_conflict"));
    }

    @Test void overlappingFrozenVersionsAreAmbiguousButNonoverlapReplaysVersion() {
        var first = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var overlap = copy(first, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("0.002"), 2,
                first.effectiveFrom(), first.effectiveTo());
        authority.add(first, overlap);
        useCase.freeze(first.sourceFactId());
        useCase.freeze(overlap.sourceFactId());
        assertEquals(ExitFeeEstimateResult.Reason.AMBIGUOUS_VERSION,
                useCase.estimate(request(first, BigDecimal.ONE, Instant.now().plusSeconds(10))).reason());
    }

    @Test void nonoverlapFrozenVersionsReplayByExplicitAsOfWithoutLatestWins() {
        Instant boundary = Instant.now().plusSeconds(20).truncatedTo(ChronoUnit.MICROS);
        var original = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var first = copy(original, original.snapshotId(), original.sourceFactId(), original.quoteFeeRate(),
                1, original.effectiveFrom(), boundary);
        var second = copy(original, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("0.002"),
                2, boundary, original.effectiveTo());
        authority.add(first, second);
        useCase.freeze(first.sourceFactId());
        useCase.freeze(second.sourceFactId());
        var old = useCase.estimate(request(first, new BigDecimal("80.125"), boundary.minusSeconds(1)));
        var next = useCase.estimate(request(first, new BigDecimal("80.125"), boundary.plusSeconds(1)));
        assertEquals(1, old.fact().orElseThrow().version());
        assertEquals(new BigDecimal("0.10015625"), old.fact().orElseThrow().estimatedExitFeeQuote());
        assertEquals(2, next.fact().orElseThrow().version());
        assertEquals(new BigDecimal("0.160250"), next.fact().orElseThrow().estimatedExitFeeQuote());
    }

    @Test void subMicrosecondSourceTimeCannotBecomeUnverifiableFrozenHash() {
        var original = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var invalid = new ExitFeeSnapshotTerms(original.snapshotId(), original.policyId(), original.version(),
                original.issuerId(), original.sourceOwner(), original.sourceFactId(),
                original.issuanceProofId(), original.captureId(), original.executionMode(),
                original.runScope(), original.runIdentity(), original.strategyVersionId(), original.symbol(),
                original.side(), original.quoteCurrency(), original.accountingCurrency(), original.feeAsset(),
                original.feeModel(), original.quoteFeeRate(), original.effectiveFrom(), original.effectiveTo(),
                original.issuedAt(), original.sourceCapturedAt().plusNanos(1));
        authority.add(invalid);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.INVALID_SOURCE,
                useCase.freeze(invalid.sourceFactId()).status());
        assertEquals(0, count("portfolio_exit_fee_snapshot"));
    }

    @Test void rollbackLeavesNoFrozenEvidenceAndDatabaseRejectsMutation() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        authority.add(terms);
        new TransactionTemplate(manager).execute(status -> {
            assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                    useCase.freeze(terms.sourceFactId()).status());
            status.setRollbackOnly();
            return null;
        });
        assertEquals(0, count("portfolio_exit_fee_snapshot"));
        useCase.freeze(terms.sourceFactId());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.execute("UPDATE portfolio_exit_fee_snapshot SET quote_fee_rate = 0 WHERE snapshot_id = ?",
                        terms.snapshotId()));
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.execute("DELETE FROM portfolio_exit_fee_snapshot WHERE snapshot_id = ?", terms.snapshotId()));
        assertEquals(new BigDecimal("0.00125"), dsl.fetchOne(
                "SELECT quote_fee_rate FROM portfolio_exit_fee_snapshot WHERE snapshot_id = ?",
                terms.snapshotId()).get(0, BigDecimal.class));
    }

    @Test void concurrentDifferentFreezeKeepsOneWinnerAndAuditsConflict() throws Exception {
        var first = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var second = copy(first, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("0.002"));
        authority.add(first, second);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { gate.await(); return useCase.freeze(first.sourceFactId()).status(); });
            var b = pool.submit(() -> { gate.await(); return useCase.freeze(second.sourceFactId()).status(); });
            gate.countDown();
            assertEquals(Set.of(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                            ExitFeeSnapshotFreezes.FreezeResult.Status.CONFLICT),
                    Set.of(a.get(), b.get()));
        }
        assertEquals(1, count("portfolio_exit_fee_snapshot"));
        assertEquals(1, count("portfolio_exit_fee_conflict"));
    }

    @Test void independentRevocationIsDurableAndHistoricalAsOfStaysStable() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        authority.add(terms);
        useCase.freeze(terms.sourceFactId());
        Instant before = Instant.now();
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(terms, BigDecimal.ONE, before)).status());
        var proof = proof(terms);
        authority.add(proof);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.REVOKED,
                useCase.revoke(proof.sourceFactId()).status());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.IDEMPOTENT,
                useCase.revoke(proof.sourceFactId()).status());
        var distinct = proof(terms);
        authority.add(distinct);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.CONFLICT,
                useCase.revoke(distinct.sourceFactId()).status());
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(terms, BigDecimal.ONE, before)).status());
        assertEquals(ExitFeeEstimateResult.Reason.REVOKED,
                useCase.estimate(request(terms, BigDecimal.ONE, Instant.now().plusSeconds(10))).reason());
        assertEquals(1, count("portfolio_exit_fee_revocation"));
        var restarted = new ExitFeeSnapshotUseCase(authority, Set.of(ISSUER),
                new JooqExitFeeSnapshotStore(dsl), qualifiedMarket(), Instant::now, manager);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.IDEMPOTENT,
                restarted.revoke(proof.sourceFactId()).status());
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                restarted.estimate(request(terms, BigDecimal.ONE, before)).status());
        assertEquals(ExitFeeEstimateResult.Reason.REVOKED,
                restarted.estimate(request(terms, BigDecimal.ONE, Instant.now().plusSeconds(10))).reason());
    }

    @Test void revocationIssuerAndProofBindingMismatchCannotWrite() {
        var b = terms(1, "run:b", "b", "QUOTE_PROPORTIONAL", new BigDecimal("0.002"));
        authority.add(b);
        useCase.freeze(b.sourceFactId());
        var valid = proof(b);
        var wrongIssuer = new ExitFeeRevocationProof(UUID.randomUUID(), b.snapshotId(), UUID.randomUUID(),
                UUID.randomUUID(), "OTHER_ISSUER", b.sourceFactId(), b.issuanceProofId(),
                ExitFeeSnapshotHash.of(b), valid.issuedAt());
        var wrongOriginalProof = new ExitFeeRevocationProof(UUID.randomUUID(), b.snapshotId(),
                UUID.randomUUID(), UUID.randomUUID(), b.issuerId(), b.sourceFactId(),
                UUID.randomUUID(), ExitFeeSnapshotHash.of(b), valid.issuedAt());
        var wrongHash = new ExitFeeRevocationProof(UUID.randomUUID(), b.snapshotId(), UUID.randomUUID(),
                UUID.randomUUID(), b.issuerId(), b.sourceFactId(), b.issuanceProofId(),
                "f".repeat(64), valid.issuedAt());
        for (var bad : new ExitFeeRevocationProof[] {wrongIssuer, wrongOriginalProof, wrongHash}) {
            authority.add(bad);
            assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                    useCase.revoke(bad.sourceFactId()).status());
            assertEquals(0, count("portfolio_exit_fee_revocation"));
        }
    }

    @Test void revokedSourceMustStillBeIndependentlyRetrievableByOriginalFactId() {
        var b = terms(1, "run:b", "b", "QUOTE_PROPORTIONAL", new BigDecimal("0.002"));
        authority.add(b);
        useCase.freeze(b.sourceFactId());
        var proof = proof(b);
        authority.add(proof);
        authority.removeSnapshot(b.sourceFactId());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                useCase.revoke(proof.sourceFactId()).status());
        assertEquals(0, count("portfolio_exit_fee_revocation"));
    }

    @Test void revocationRollbackAndConcurrentDifferentProofsKeepOneAuthoritativeWithdrawal() throws Exception {
        var b = terms(1, "run:b", "b", "QUOTE_PROPORTIONAL", new BigDecimal("0.002"));
        authority.add(b);
        useCase.freeze(b.sourceFactId());
        var first = proof(b);
        var second = proof(b);
        authority.add(first);
        authority.add(second);
        new TransactionTemplate(manager).execute(status -> {
            assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.REVOKED,
                    useCase.revoke(first.sourceFactId()).status());
            status.setRollbackOnly();
            return null;
        });
        assertEquals(0, count("portfolio_exit_fee_revocation"));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(b, BigDecimal.TEN, Instant.now().plusSeconds(10))).status());
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { gate.await(); return useCase.revoke(first.sourceFactId()).status(); });
            var c = pool.submit(() -> { gate.await(); return useCase.revoke(second.sourceFactId()).status(); });
            gate.countDown();
            assertEquals(Set.of(ExitFeeSnapshotFreezes.FreezeResult.Status.REVOKED,
                            ExitFeeSnapshotFreezes.FreezeResult.Status.CONFLICT),
                    Set.of(a.get(), c.get()));
        }
        assertEquals(1, count("portfolio_exit_fee_revocation"));
    }

    @Test void crossLinkedRevocationCannotWithdrawAnotherPersistedSnapshot() {
        var a = terms(1, "run:a", "a", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        var b = terms(1, "run:b", "b", "QUOTE_PROPORTIONAL", new BigDecimal("0.002"));
        authority.add(a, b);
        useCase.freeze(a.sourceFactId());
        useCase.freeze(b.sourceFactId());
        Instant asOf = Instant.now().plusSeconds(10);
        var before = useCase.estimate(request(b, BigDecimal.TEN, asOf));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED, before.status());
        var proof = proof(b);
        authority.add(proof);
        authority.revocationOriginal(b.snapshotId(), a);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                useCase.revoke(proof.sourceFactId()).status());
        var after = useCase.estimate(request(b, BigDecimal.TEN, asOf));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED, after.status());
        assertEquals(before.fact().orElseThrow().snapshotId(), after.fact().orElseThrow().snapshotId());
        assertEquals(before.fact().orElseThrow().estimatedExitFeeQuote(),
                after.fact().orElseThrow().estimatedExitFeeQuote());
        assertEquals(0, count("portfolio_exit_fee_revocation"));
    }

    @Test void sameIdButStaleSourceOrProofCannotRevokePersistedSnapshot() {
        var b = terms(1, "run:b", "b", "QUOTE_PROPORTIONAL", new BigDecimal("0.002"));
        authority.add(b);
        useCase.freeze(b.sourceFactId());
        var stale = new ExitFeeSnapshotTerms(b.snapshotId(), b.policyId(), b.version(), b.issuerId(),
                b.sourceOwner(), UUID.randomUUID(), UUID.randomUUID(), b.captureId(), b.executionMode(),
                b.runScope(), b.runIdentity(), b.strategyVersionId(), b.symbol(), b.side(),
                b.quoteCurrency(), b.accountingCurrency(), b.feeAsset(), b.feeModel(),
                new BigDecimal("0.003"), b.effectiveFrom(), b.effectiveTo(), b.issuedAt(),
                b.sourceCapturedAt());
        authority.add(stale);
        var proof = proof(stale);
        authority.add(proof);
        authority.revocationOriginal(b.snapshotId(), stale);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.PENDING_AUTHORITY,
                useCase.revoke(proof.sourceFactId()).status());
        assertEquals(0, count("portfolio_exit_fee_revocation"));
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(b, BigDecimal.TEN, Instant.now().plusSeconds(10))).status());
    }

    @Test void realPostgresMarketGapOrWindowLimitCannotQualifyFee() {
        var terms = terms(1, "run:bt-1", "bt-1", "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"));
        authority.add(terms);
        useCase = service(new MarketValuationPriceUseCase(new JooqMarketValuationPriceRepository(dsl)));
        useCase.freeze(terms.sourceFactId());
        Instant open = Instant.now().plusSeconds(180).truncatedTo(ChronoUnit.MINUTES);
        insertClosed(open);
        Instant asOf = open.plusSeconds(60);
        assertEquals(ExitFeeEstimateResult.Status.ESTIMATED,
                useCase.estimate(request(terms, BigDecimal.ONE, asOf)).status());
        insertClosed(open.plusSeconds(120));
        assertEquals(ExitFeeEstimateResult.Reason.MARKET_EVIDENCE_UNAVAILABLE,
                useCase.estimate(request(terms, BigDecimal.ONE, open.plusSeconds(180))).reason());
    }

    private static MarketValuationPriceQueryService qualifiedMarket() {
        return request -> ValuationPriceEvidence.qualified(request, new ValuationPriceEvidence.PriceFact(
                UUID.randomUUID(), request.symbol(), request.interval(), "BINANCE",
                request.valuationAsOf().minusSeconds(60), request.valuationAsOf().minusSeconds(1),
                BigDecimal.TEN, request.valuationAsOf().minusSeconds(2),
                request.valuationAsOf().minusSeconds(2), request.valuationAsOf()));
    }

    private static ExitFeeSnapshotTerms terms(long version, String scope, String run, String model, BigDecimal rate) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        return new ExitFeeSnapshotTerms(UUID.randomUUID(), "paper-exit-fee", version,
                ISSUER, "test-fixture", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "BACKTEST", scope, run, null, "BTCUSDT", "SELL", "USDT", "USDT", "USDT",
                model, rate, now.minusSeconds(3600), now.plusSeconds(3600),
                now.minusSeconds(120), now.minusSeconds(60));
    }

    private static ExitFeeSnapshotTerms copy(ExitFeeSnapshotTerms t, UUID id, UUID source, BigDecimal rate) {
        return copy(t, id, source, rate, t.version(), t.effectiveFrom(), t.effectiveTo());
    }

    private static ExitFeeSnapshotTerms copy(ExitFeeSnapshotTerms t, UUID id, UUID source, BigDecimal rate,
            long version, Instant from, Instant to) {
        return new ExitFeeSnapshotTerms(id, t.policyId(), version, t.issuerId(), t.sourceOwner(), source,
                UUID.randomUUID(), UUID.randomUUID(), t.executionMode(), t.runScope(), t.runIdentity(),
                t.strategyVersionId(), t.symbol(), t.side(), t.quoteCurrency(), t.accountingCurrency(),
                t.feeAsset(), t.feeModel(), rate, from, to, t.issuedAt(), t.sourceCapturedAt());
    }

    private static ExitFeeEstimateRequest request(ExitFeeSnapshotTerms t, BigDecimal gross, Instant asOf) {
        return new ExitFeeEstimateRequest(t.executionMode(), t.runScope(), t.runIdentity(),
                t.strategyVersionId(), t.symbol(), "1m", t.quoteCurrency(), t.accountingCurrency(),
                t.feeAsset(), gross, asOf);
    }

    private static ExitFeeRevocationProof proof(ExitFeeSnapshotTerms t) {
        return new ExitFeeRevocationProof(UUID.randomUUID(), t.snapshotId(), UUID.randomUUID(),
                UUID.randomUUID(), t.issuerId(), t.sourceFactId(), t.issuanceProofId(),
                ExitFeeSnapshotHash.of(t), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    private static int count(String table) { return dsl.fetchCount(DSL.table(DSL.name(table))); }

    private static void insertClosed(Instant open) {
        OffsetDateTime start = open.atOffset(ZoneOffset.UTC);
        OffsetDateTime end = open.plusSeconds(60).atOffset(ZoneOffset.UTC);
        dsl.execute("""
                INSERT INTO market_kline (id, symbol, interval, open_time, close_time,
                  open_price, high_price, low_price, close_price, base_volume, quote_volume,
                  trade_count, taker_buy_base_volume, taker_buy_quote_volume, state, source,
                  first_received_at, last_received_at, closed_at, created_at, updated_at)
                VALUES (?, 'BTCUSDT', '1m', ?::timestamptz, ?::timestamptz, 10, 11, 9, 10, 1, 10,
                  1, 1, 10, 'CLOSED', 'BINANCE', ?::timestamptz, ?::timestamptz,
                  ?::timestamptz, ?::timestamptz, ?::timestamptz)
                """, UUID.randomUUID(), start, end, start, start, end, start, start);
    }

    private static final class FixtureAuthority implements ExitFeeSourceAuthority {
        private final Map<UUID, ExitFeeSnapshotTerms> facts = new ConcurrentHashMap<>();
        private final Map<UUID, ExitFeeRevocationProof> revocations = new ConcurrentHashMap<>();
        private final Map<UUID, ExitFeeSnapshotTerms> revocationOriginals = new ConcurrentHashMap<>();
        void add(ExitFeeSnapshotTerms... terms) {
            for (var term : terms) facts.put(term.sourceFactId(), term);
        }
        void add(ExitFeeRevocationProof proof) { revocations.put(proof.sourceFactId(), proof); }
        void removeSnapshot(UUID sourceFactId) { facts.remove(sourceFactId); }
        void revocationOriginal(UUID targetId, ExitFeeSnapshotTerms terms) {
            revocationOriginals.put(targetId, terms);
        }
        @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
            return Optional.ofNullable(facts.get(id));
        }
        @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
            return Optional.ofNullable(revocations.get(id));
        }
        @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshotForRevocation(UUID id) {
            if (revocationOriginals.containsKey(id)) return Optional.of(revocationOriginals.get(id));
            return facts.values().stream().filter(f -> f.snapshotId().equals(id)).findFirst();
        }
    }
}
