# M4-W07-Q0-FIX-01 — Complete Position NetProfitRate Correction

Date: 2026-10-10

Authority: [Issue #55](https://github.com/ddqqbb/qsp/issues/55) and [Human Direction on held PR #54](https://github.com/ddqqbb/qsp/pull/54#issuecomment-6099823212)

Entry main: `adbedc6f7a6037d2a15a710478ff5762ca74a8c4`

State: **COMPLETED_READY_FOR_REVIEW**, subject to exact corrective PR HEAD CI and independent Human Review. M4-W07 stays **BLOCKED / IMPLEMENTATION_GAP**.

## Entry and preserved audit

M4-W07-B01–B05 have independent Human Post-Merge ACCEPTED records on PRs #43, #47, #49, #51 and #53. Main CI #190/run 38065711889 completed backend-quality and frontend-quality SUCCESS at the entry SHA. PR #54 remains OPEN/HOLD at `ade7906cab3000aec8fb10291887e2b2d5697c7d` and its branch was not modified. Its original `SPEC_GAP` finding and Human's later `IMPLEMENTATION_GAP` reclassification both remain in the PR record. This correction neither accepts W07 nor authorizes PR #54 merge.

## Requirement → implementation → PostgreSQL evidence

| Requirement | Implementation | Verification |
|---|---|---|
| QSP-05F v1.2 §§3/149 and QSP-15G v1.3 REQ-056 full Position denominator | `PositionNetProfitRateEvidence`, `PortfolioValuationUseCase.fullRate` use original exact AcquisitionCost and `ReturnMathPolicy.ID`; never use released or remaining cost | Real APPLIED partial SELL: `21.82 / 50.10`, distinct from `3.94 / 20.04` and `17.88 / 30.06`; existing ReturnMathPolicy finite and infinite decimal vectors |
| Terminal actual versus remaining estimated | `FULL_ACTUAL_CLOSED` requires CLOSED, zero remaining quantity/cost and complete applied Trading financial facts; independent per-SELL historical audit coverage is disclosed separately. `CURRENT_ESTIMATED_FULL_POSITION` requires actual realized plus qualified B03/B04 remaining unrealized, run and quote proofs | Real APPLIED BUY→SELL→CLOSED profit, loss and zero paths; real partial SELL with B03 CLOSED and test-only B04/run/quote attestations |
| Fail closed | Typed `UNAVAILABLE` with reasons and null rate when cost, execution, Market, fee, run, quote or lineage is unproved | Incomplete execution and simultaneous Market/fee unavailable PostgreSQL tests; production allowlists remain empty |
| Immutable provenance and V021 compatibility | V022 separate projection FK to unmodified V021, plus per-Position unrestricted PostgreSQL `NUMERIC` cost/profit/rate columns; atomic transaction, typed source facts, SHA-256, PostgreSQL immutable triggers and conflict check | Real V021-only row written before upgrade retains exact JSON/hash and reads after restart; no automatic projection; new save/read, duplicate, conflict, rollback, trigger and JSON/NUMERIC cross-check tests |

## Red-first reproduction and correction

The first real PostgreSQL regression failed 1/1 at the pre-correction B05 READY path: `complete Position NetProfitRate evidence is missing`. A preliminary test expression had a Java type error before database execution; that test defect was fixed, then the PostgreSQL assertion failed as intended. The correction stores a separate V022 projection because changing the V021 record/JSON would alter pre-existing semantic hashes. The V021 serialization and hash implementation remain unchanged. One repeatable-read valuation transaction persists both V021 and V022 or rolls back both. A pre-V022 snapshot remains readable without an automatically claimed full rate.

The public result records snapshot, Portfolio and Position identity/revision, strategy version, original acquisition cost, exact numerator, policy ID, rate kind, Trading applied facts and, for estimates, Market, fee, quote and run proofs. The store verifies new evidence against the V021 source document on write and restart read, and compares each JSON amount with its unrestricted `NUMERIC` row. Actual closed returns do not depend on current Market or prospective fee authority.

## Human Review R1 and same-PR correction

[Human R1 review 5480118814](https://github.com/ddqqbb/qsp/pull/56#pullrequestreview-5480118814) returned **REWORK_REQUIRED** on immutable PR #56 HEAD `9ab41c25ed8629878b39c9b8e052668fb0ff37b1`, although push CI #193/run 38070925874 and PR CI #194/run 38070983024 each had backend-quality and frontend-quality SUCCESS at that exact HEAD. The blocking defect was new rate logic treating Portfolio-wide `UNPROVEN_LEGACY` per-SELL audit coverage as a veto on every Position's independently proven cumulative rate, twice: in `PortfolioValuationUseCase.fullRate` and `JooqPortfolioValuationSnapshotStore.validateRateLineage`. This was a scope-mixing regression in the new projection; the accepted W06/B01 ledger and B02 audit policy did not change.

Before source repair, genuine PostgreSQL 18.6/V022 `PortfolioValuationIT.legacyTradeAuditDoesNotInvalidateIndependentlyProvenCumulativeRealized` failed 1/1: expected `FULL_ACTUAL_CLOSED`, actual `UNAVAILABLE`, despite persisted CLOSED cost `80`, realized `10`, READY Equity `1010`, and separate `UNPROVEN_LEGACY` audit. A second multi-Position PostgreSQL test failed 1/1: a qualified open Position's expected `CURRENT_ESTIMATED_FULL_POSITION` was `UNAVAILABLE` for the sole reason `UNPROVEN_LEGACY` on unrelated historical audit coverage. Its initial test-only released-cost input exceeded the Position's remaining cost (`TEST_DEFECT`); this was corrected before the intended red assertion. Logs: `/tmp/qsp-issue55-r1-red.log` and `/tmp/qsp-issue55-r1-multi-red.log`.

The bounded fix removes only the Portfolio-wide audit veto in both named methods. Position-specific applied Trading PnL, complete execution, revision/cost conservation, terminal CLOSED state or qualified B03/B04 Market/Fee/run/quote, and V022 JSON/hash/NUMERIC binding remain enforced. V021 `tradeAuditReasons=[UNPROVEN_LEGACY]` stays visible and immutable; no per-SELL history is invented or made READY. The first regression now persists/reloads `FULL_ACTUAL_CLOSED=10/80=0.125` with `ReturnMathPolicy.ID`. The second keeps the unrelated audit label and reloads a qualified estimated rate using original cost. A separate real W06 APPLIED BUY→SELL PostgreSQL test uses actual Trading `forValuation` and an injected independent legacy audit-coverage response; it proves actual financial source authenticity and audit/rate separation, while the injected response itself is not claimed to be a genuine old V016 row. Unmodified `SellLegacyMigrationIT` independently verifies genuine V016 APPLIED legacy audit coverage remains `UNPROVEN_LEGACY` after migration.

R1 focused PostgreSQL `PortfolioValuationIT,FillFinancialApplicationIT,PortfolioValuationMigrationIT,SellLegacyMigrationIT,JooqGenerationIT` passed **46/46** (`/tmp/qsp-issue55-r1-focused-final.log`). Clean backend passed Surefire **322/322** and Failsafe **240/240**, including Flyway V001–V022, jOOQ, Architecture/Modulith and dependency checks (`/tmp/qsp-issue55-r1-backend-final.log`); frontend lint/typecheck/tests/build/dist passed (`/tmp/qsp-issue55-r1-frontend-final.log`). Tracking **T01–T12**, fixtures **21/21**, and `git diff --check` passed. Exact new PR HEAD CI is the remaining remote gate. The original R1 red tests and CI #193/#194 remain historical evidence, not acceptance of that HEAD.

## Verification

Focused real PostgreSQL suite: `FillFinancialApplicationIT`, `PortfolioValuationIT`, `PortfolioValuationMigrationIT` **42/42 PASS** after the final NUMERIC correction with capped Maven/test JVM memory, PostgreSQL 18.6, Flyway V001–V022. jOOQ was regenerated from the final V022 schema. Final `scripts/verify-backend-clean.sh` passed Surefire **322/322** and Failsafe **238/238**, including PostgreSQL, Flyway/jOOQ, Architecture/Modulith and dependency evidence. Final `scripts/verify-frontend.sh` passed lint, typecheck, tests, build and dist integrity. `scripts/check-project-tracking.sh --root .` passed T01–T12; `scripts/test-project-tracking.sh` passed fixtures 21/21 with current-user subprocess access. `git diff --check` passed. The earlier pre-NUMERIC clean backend pass is historical only; the subsequent clean attempt was intentionally interrupted on discovery of the NUMERIC omission and is not counted as a pass. The initial restricted fixture run was an ENVIRONMENT_FAILURE because sandboxed child processes could not complete; one current-user rerun passed. Exact corrective PR HEAD dual-green CI remains the final remote delivery gate.

## Boundary and open risks

No W06 settlement or B02 TradeRecord allocation changed. B03 still rejects the 4097th known CLOSED history row; no checkpoint was added. No production B04 fee issuer, independent production run/quote issuer, cross-currency fee authority or historical economic ledger was created. Estimates remain unavailable when any required source is missing. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain open. W08/W09/M5/Live are not started. This corrective PR awaits Human Review; W07 Work Unit Exit and held PR #54 require separate later authorization and review.
