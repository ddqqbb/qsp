# M4-W07-B05 Completion Report — Issue #52

Status: **COMPLETED_READY_FOR_REVIEW** after local verification, subject to exact PR HEAD CI and Human Review. Human Review alone controls acceptance. M4-W07 and M4 remain IN_PROGRESS.

## Entry and scope

Human-approved [Issue #52](https://github.com/ddqqbb/qsp/issues/52) is the sole B05 authority. W06 and B01–B04 were independently ACCEPTED before entry. B04 [Human Re-Review PASS](https://github.com/ddqqbb/qsp/pull/51#pullrequestreview-5479054744) at `27501af82f98bccdcb21563fbaaf7b8766b161f8` followed original R1 REWORK_REQUIRED at `c23738694c30401983ff22a23d5b275e25cf6245`, CI #182 dual green, PostgreSQL red-first cross-snapshot/stale revocation proof and same-PR V020 correction. PR #51 MERGED, Issue #50 CLOSED/COMPLETED, [B04 Human post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/51#issuecomment-6097915166). The exact main `b2ca70f30ab22897d6e77feecb8bad5c9a99f53e` has CI #185/run 38054805989 backend-quality/frontend-quality SUCCESS. Local main was clean and safely fast-forwarded; this dedicated branch started from that SHA. Earlier B03 R1/R2, N=4096 Human Direction, failure and CI history remains in tracking.

Canonical INDEX v1.3, QSP-05F v1.2 and QSP-15G v1.3 govern the work. B05 adds no production issuer, currency mapping, historical ledger, Market checkpoint or Live capability. V001–V020 and the formal specifications are unchanged.

## Implementation and evidence boundary

- `PortfolioValuationUseCase` owns one PostgreSQL REPEATABLE_READ transaction. It reads the Portfolio, exact total Position count, every keyset page (200 per page, maximum 10,000), all Position ID/state/revision/source fields and the Trading actual financial port inside that same transaction. Duplicate, skipped, overflowed, inconsistent revision or capital evidence fails closed. The `PortfolioFinancialEvidence` outbound port is implemented by Trading without B01's `REQUIRES_NEW` query; Modulith has no new cycle.
- CURRENT_LEDGER_AT_MARKET_BOUNDARY records separate Market `valuationAsOf` and observational `ledgerCapturedAt`, full Portfolio/Position source views, B01 actual cumulative PnL/readiness, qualified B03 Market fact, B04 frozen fee identity/hash/issuer/source/commit, independent test-only quote and run proof, three readiness layers, full reason sets, exact amounts and separate B02 TradeRecord audit reason. HISTORICAL_POINT_IN_TIME always returns `HISTORICAL_LEDGER_UNAVAILABLE` until an approved audited historical economic ledger exists.
- Position price uses only B03 public CLOSED evidence. Fee gross derives from captured remaining quantity × that price and is checked against B04 FeeFact and separately approved issuer. Missing proof yields nullable estimated amounts and explicit reasons. Production symbol/run/fee issuer allowlists are empty. `UNPROVEN_LEGACY` is separate from independently proven cumulative realized PnL.
- V021 stores a complete typed JSONB evidence document and explicit identity/readiness/nullable amounts with SHA-256 content identity. Trigger blocks UPDATE/DELETE; same snapshot ID replays, different request/content conflicts; concurrent races cannot yield a second row. Stored column/payload/hash mismatches fail on read. Legacy V008 portfolio_snapshot remains a distinct evidence class.

## Issue #52 acceptance matrix

| # | Requirement | Evidence / result |
|---|---|---|
| 1 | Signed, zero, partial exit | `PositionValuationCalculatorTest` exact positive/negative/zero; W06 `FillFinancialApplicationIT` partial SELL conservation; B05 closed realized test. |
| 2 | OPEN, DEEP_HOLD, PENDING_EXIT, CLOSED and terminal guards | `PortfolioValuationIT.openDeepHoldAndPendingExitAllRetainRemainingAssetUnderMissingFee`; closed realized/legacy audit test; `PositionRepositoryIT` seven-state PostgreSQL constraints. |
| 3 | Two Position aggregation and no realized double count | `PortfolioValuationIT.twoProvenPositionsAggregateOnceWithOppositeProfitSigns` using two independently frozen B04 source facts. |
| 4 | Proved empty versus unknown | `PortfolioValuationIT.provenEmptySetCanHaveExactZeroButUnprovedRunCannot`, 205-member completeness and mismatch test. |
| 5 | Capital, TotalPnL, Equity and utilization | Exact two-position and one-position fixture, constructor conservation guards; W06 capital tests. |
| 6 | More than 200 complete members | 205 PostgreSQL Positions crossing the 200-row keyset page with real Trading financial port; count and unique ID assertion. The 10,001 synthetic count guard refuses pagination and returns typed unknown, never zero. |
| 7 | Concurrent membership, state and revision | PostgreSQL concurrent insertion, PENDING_ENTRY→FAILED and Portfolio revision update during capture; one RR view, no mixed result. Existing W06 exit/settlement races remain in regression suite. |
| 8 | Current versus historical | Typed request; historical ledger UNAVAILABLE, no Equity; separate capturedAt/asOf and immutable replay tests. |
| 9 | Trading B01 REQUIRES_NEW isolation | New `PortfolioFinancialEvidence`/Trading `forValuation` path validates active RR and reads same transactional jOOQ store; 205-row test uses the real adapter. B01 `byPosition` remains unchanged. |
| 10 | Two simultaneous non-READY reasons | Two-position PostgreSQL fixture: genuine production-empty B04 allowlist and B03 overflow cause yield `PENDING_EXIT_FEE_ESTIMATE` plus `PENDING_MARKET_VALUATION`, no partial aggregate amount. |
| 11 | B03 CLOSED chronology and 4095/4096/4097 | `MarketKlineRepositoryIT` real PostgreSQL boundary, gap, earlier conflict, late data and 4097 overflow; B05 preserves nested `HISTORY_WINDOW_LIMIT_EXCEEDED`. |
| 12 | Production absent B04 issuer; test success | Production `Set.of()` issuer; `PortfolioValuationIT` genuine B04 freeze via independent test attestation, 80.125 × .00125 = .10015625. |
| 13 | B04 identity/gross/Market mismatch | PostgreSQL valuation test rejects altered Kline ID, issuer, policy, version, hash, symbol, scope and gross quote with `SOURCE_PROOF_MISMATCH`. |
| 14 | Currency/run authority and unsupported conversion | Production quote/run adapters and allowlists empty; wrong quote proof and missing run proof tests refuse authoritative aggregate; only quote-asset model accepted. |
| 15 | Exact finite/nonterminating rate and invalid basis | `PositionValuationCalculatorTest` exact 1/4, 1/3, negative rate, zero/negative denominator and high-magnitude decimal; shared QSP-05F return policy reused. |
| 16 | Financial versus legacy TradeRecord audit | Closed Position realized test retains proven cumulative realized/Equity while `UNPROVEN_LEGACY` remains a separate audit reason; B02 legacy PostgreSQL migration regression. |
| 17 | Idempotency, conflict, rollback, restart, concurrency | V021 PostgreSQL same-ID replay, different request conflict, immutable trigger, rollback, restart read and concurrent same-ID single-row test. |
| 18 | V021 fresh/upgrade and jOOQ | Fresh Testcontainers PostgreSQL 18.6 V001–V021, independent V020→V021 migration/validate test, generated jOOQ and generation consistency gate. |
| 19 | W06/B01–B04 and architecture regression | Final full backend verification includes W06 actual Fill, B01/B02 financial/legacy, B03 Market, B04 frozen fee and Spring Modulith/ArchUnit suites. |
| 20 | Backend/frontend/tracking/fixtures/diff | Final verification results recorded below; exact PR HEAD dual-green CI is a separate delivery gate. |

## Verification history and limitations

The first full backend run exposed a new Portfolio→Trading→Strategy→Portfolio Modulith cycle (`REGRESSION_CAUSED_BY_BATCH`); a Portfolio outbound evidence port implemented by Trading removed it and targeted Modulith/PostgreSQL verification passed. A later experimental real-Market B05 success fixture had an unaligned candle time and B03 correctly returned `GAP_OR_STALE_BOUNDARY` (`TEST_DEFECT`); that fixture was withdrawn. The stable B05 success fixture uses a prequalified Market fact, while B03's separate real PostgreSQL suite certifies CLOSED continuity, temporal proof and 4095/4096/4097 limits. No Market policy or test assertion was weakened. A full backend run during active test-file edits hit a `NoSuchMethod` mismatch between compiled and loaded anonymous test classes (`TOOLING_ENVIRONMENT_FAILURE` from overlapping edits); targeted PostgreSQL verification on the frozen source passed and a fresh clean full run was started only after edits ended. Prior B04 R1 red-first history and B03 R1/R2/Human Direction remain recorded in tracking.

The final source adds a fail-closed guard for cost-basis capital and utilization when Position/Portfolio/Trading consistency is unproved; targeted PostgreSQL/architecture regression passed after that change. The clean full backend is rerun on the final source; the result is recorded below. Production remains unavailable where no approved frozen fee issuer, independently trusted instrument quote/run identity, qualified Market price, or historical economic ledger exists. B03 N=4096 and B02 `UNPROVEN_LEGACY` remain binding. No claim is made that `ledgerCapturedAt` is a transaction commit-visibility timestamp. No B05/W08/W09/M5/Live acceptance or merge is performed by Codex.

## Final verification

- Final targeted PostgreSQL, V021 migration, exact decimal and Modulith tests: PASS (`/tmp/qsp-b05-targeted-final.log`).
- Final clean backend: PASS, Surefire 322/322 and Failsafe 234/234, zero failures/errors/skips, PostgreSQL 18.6, Flyway V001–V021, jOOQ generation consistency, Architecture/Modulith and dependency gate (`/tmp/qsp-b05-backend-delivery.log`).
- Frontend lint, typecheck, Vitest, Node build identity, production build and dist integrity: PASS (`/tmp/qsp-b05-frontend.log`).
- Tracking T01–T12 PASS, fixtures 21/21 PASS and `git diff --check` PASS after delivery state update (`/tmp/qsp-b05-tracking-final.log`, `/tmp/qsp-b05-tracking-fixtures-final.log`).
- Exact PR HEAD backend-quality/frontend-quality: pending PR creation; required before Human Review handoff.
