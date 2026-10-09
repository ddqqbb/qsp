# M4-W07-B02 Completion Report — Issue #46

Status: COMPLETED_READY_FOR_REVIEW, subject to exact PR HEAD backend-quality and frontend-quality SUCCESS and independent Human Review. M4-W07 and M4 remain IN_PROGRESS. B03/B04/B05 remain NOT_STARTED / PLANNED.

## Entry authority

M4-W06 and M4-W07-B01 are Human ACCEPTED. SPEC-M4-W07-B02-FIN-01 / Issue #44 received original HUMAN_DIRECTION_REQUIRED review at `5d80d424ece15e5e5d4d04a4fe85493dec9f4131`, explicit A/B/C/D Human Direction, same-PR rework Human PASS at `b297477e771e1cbeec00e4f796055690f3c173b3`, manual PR #45 merge, and [post-merge SPEC ACCEPTED](https://github.com/ddqqbb/qsp/pull/45#issuecomment-6085399201). Issue #44 is CLOSED. Exact accepted main `72d849da1cb0fc695a8bc455a88aafe1605a29c5` has [CI #164/run 37961623043](https://github.com/ddqqbb/qsp/actions/runs/37961623043) backend-quality and frontend-quality SUCCESS. Canonical INDEX v1.3 selects QSP-05F v1.2 and QSP-15G v1.3. The branch `m4-w07-b02-issue-46` starts from that SHA with a clean worktree.

## Bounded scope and authority

| Requirement | Implementation | Evidence |
|---|---|---|
| QSP-15G-REQ-055 / QSP-05F §149 exact inclusive threshold | Portfolio `ReturnMathPolicy.reaches` compares exact `P` against `C×T`, with positive trusted cost guard. No W08 consumer. | `ReturnMathPolicyTest` equal, both sides including rates that round alike, legal loss and invalid denominator. |
| QSP-15G-REQ-056 / QSP-05F §149 rate | One policy `QSP-05F-v1.2-RETURN-1`: exact terminating quotient; otherwise `MathContext(18, HALF_EVEN)` significant digits. Original P/C and policy identity persist with each TradeRecord; NUMERIC has no scale bound. | Unit vectors, actual 1/3 SELL PostgreSQL round-trip/replay, SQL guard vectors and invalid rate rejection. Existing W06 cost scale24 and gross average MathContext34 are unchanged. |
| QSP-15G-REQ-057 / QSP-05F §150 new APPLIED SELL | Portfolio computes W06 release once and inserts one immutable `sell_allocation_evidence` plus one final `trade_record` inside the original Trading Fill transaction before APPLIED. V017 PK/FK, conservation, lineage, fee, scope, revision, duration and rate guards require the audit pair for every new APPLIED SELL. | PostgreSQL fresh partial/final SELL, 100 same-Fill concurrent applications, different-Fill race, restart replay, direct-write rejection and failure injection before TradeRecord/after audit. No second capital or PnL mutation. |
| QSP-15G-REQ-058 / QSP-05F §150 V016 history | Scoped repeatable-read read-only coverage reports total, proven, UNPROVEN_LEGACY identity/reason sets via bounded UUID cursor. V017 accepts original audit inserts only before the same Fill's first APPLIED transition; paired, lineage/fee-consistent records then qualify as PROVEN. A scoped `byFill` returns detailed final TradeRecord projection only for proven rows. | Real V016→V017 PostgreSQL fixture with two old APPLIED SELL identities: one lacks original allocation, the other binds foreign fee evidence. A self-consistent forged pair is rejected without economic changes; coverage remains `2=0+2`, reasons `MISSING_ORIGINAL_ALLOCATION` and `FEE_BINDING_CONFLICT`. A newer same-scope SELL yields mixed `3=1+2`; independent real W06 fresh SELL fixture reports `3=3+0`. |

## Legacy coverage finding

The V009 Position-side EXIT identity and V016 Trading-side APPLIED identity, fee evidence, timestamps and current cumulative Position/Portfolio fields do **not** independently establish each old SELL's original released cost, net income, realized amount, application order and before/after revisions. Existing Fill and timestamp presence do not close this proof gap. There is no audit-only historical backfill in this Batch. Every pre-V017 APPLIED SELL without an independently validated V017 audit pair is `UNPROVEN_LEGACY`, never a zero-valued or final TradeRecord. An old row with a fee binding conflict also exposes `FEE_BINDING_CONFLICT` as its incident reason. V017 leaves old APPLIED rows grandfathered and enforces audit for each new transition to APPLIED.

The migration fixture proves old total=2, proven=0, unproven=2 with both exact Fill IDs returned; a same-scope newer SELL makes the result `3=1+2` without upgrading either old Fill. An independent real W06 fixture proves fresh `3=3+0`. A separate old-row fixture is not a measurement of the user's deployed PostgreSQL data. No production database connection or inventory was provided, so its actual APPLIED SELL count/identities are **unmeasured here**; `SellTradeAuditQueries.coverage` obtains them per authorized Portfolio mode/run scope at runtime. Queries requiring complete historical TradeRecord coverage remain NOT_READY when unproven rows exist. This audit limit does not downgrade separately proven W06/B01 cumulative financial readiness; an actual contradictory economic ledger still follows B01's fail-closed checks.

## Human Review R1 and same-PR repair

[Human Review R1](https://github.com/ddqqbb/qsp/pull/47#pullrequestreview-5473771867) returned REWORK_REQUIRED on original HEAD `b86c34a9cdede70ab08e548cd27a088bd86df6b0`. Original [push CI #165](https://github.com/ddqqbb/qsp/actions/runs/37970434689) and [PR CI #166](https://github.com/ddqqbb/qsp/actions/runs/37970838955) each had backend-quality/frontend-quality SUCCESS; all four green jobs remain historical. R1 established that the original V017 deferred guards checked a final self-consistent pair but not whether it was captured at the original settlement. The regression-first genuine V016→V017 PostgreSQL test successfully committed a fabricated pair on the reviewed source and failed its expected rejection assertion (`/tmp/qsp-pr47-r1-red.log`, PRE_EXISTING_FAILURE confirming R1).

Rework 1 adds a V017 BEFORE INSERT guard to both audit tables. It locks and reads that Fill's financial application and rejects an absent or already APPLIED row. V016's immutable APPLIED guard prevents resetting an old row; V017's deferred checks require the first APPLIED transition, both audit rows and W06 economics to commit together. A newly applying SELL still inserts its pair before APPLIED in the original W06 transaction. The repaired PostgreSQL migration test rejects the self-consistent forgery, preserves all original Position/Portfolio funds, cost, PnL and revisions, keeps `coverage()` UNPROVEN and `byFill()` empty for the old Fill, and confirms a newer same-scope SELL as PROVEN without upgrading history. Repeat/new-query reads are stable. No historical backfill or second accounting authority is introduced.

## Changed areas

- `unx/src/main/resources/db/migration/V017__sell_allocation_trade_record.sql`: additive immutable tables and deferred integrity/atomicity guards. V001–V016 are unmodified.
- `unx/src/main/java/com/qsp/portfolio`: pure rate policy, public scoped audit query and W06 settlement audit insert using Portfolio-owned values.
- `unx/src/main/java/com/qsp/trading/application/FillFinancialApplicationUseCase.java`: passes same-Fill fee evidence ID through public Portfolio settlement contract.
- `unx/src/main/java/com/qsp/infrastructure/jooq/generated`: regenerated only from PostgreSQL V017, including the rate guard routine.
- Backend PostgreSQL/unit tests: V017 migration, rates, identity/fee guards, rollback, replay, concurrency, scoped coverage. Existing full-schema migration count assertions advance to 17; explicit V016-target checks remain 16.
- `PROJECT_STATUS.md` and `docs/implementation`: verified SPEC post-merge ACCEPTED projection, B02 scope/status, prior review/failure history, and open risks.

## Verification and failure classification

- `scripts/check-toolchain.sh`: Java 25 and Node 24 PASS. Initial restricted Docker socket attempt was `ENVIRONMENT_FAILURE`; one approved current-user rerun passed.
- `scripts/generate-jooq.sh`: PASS against PostgreSQL 18.6 / V001–V017 after final V017 function generation.
- `scripts/mvnw25.sh -Dtest=ReturnMathPolicyTest,SellLegacyMigrationIT,FillFinancialApplicationIT test`: targeted PostgreSQL/rate PASS 25/25. Later focused legacy/detail query and W06 tests PASS 24/24.
- `scripts/verify-backend-clean.sh`: clean Surefire 320/320 and Failsafe 184/184, zero failures/errors/skips; PostgreSQL 18.6, Flyway V017, jOOQ, Architecture/Modulith and dependency gate PASS.
- `scripts/verify-frontend.sh`: lint, typecheck, Vitest 2/2, Node 1/1, build and dist integrity PASS.
- `scripts/check-project-tracking.sh --root .`: T01–T12 PASS. `scripts/test-project-tracking.sh`: 21/21 PASS on one approved current-user rerun after restricted child-process `ENVIRONMENT_FAILURE`.
- Original `git diff --check`: PASS. Original HEAD push CI #165 and PR CI #166 each had backend-quality/frontend-quality SUCCESS; these are historical after Human R1.

Rework 1 verification on the repaired source: `scripts/check-toolchain.sh` PASS Java 25/Node 24/Docker; `scripts/generate-jooq.sh` PASS with no generated-file diff; regression-first targeted PostgreSQL failed 1/1 on the original source as expected; repaired targeted rate/legacy/W06 26/26 PASS. Final `scripts/verify-backend-clean.sh` PASS Surefire 320/320 and Failsafe 184/184 with zero failures/errors/skips, PostgreSQL 18.6/Flyway V017, jOOQ, Architecture/Modulith and dependency gate. `scripts/verify-frontend.sh` PASS lint/typecheck/Vitest 2/2/Node 1/1/build/dist. Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. Exact new PR HEAD CI and Human Re-Review remain pending at this committed report snapshot.

The first implementation compile failed while the new persistence method was incomplete (`REGRESSION_CAUSED_BY_BATCH`). Initial migration-count assertions, the old forged-APPLIED test expectation, and an incomplete V013 fixture were corrected as `TEST_DEFECT`; the tests now assert the stronger V017 guard. The first clean backend run found missing jOOQ code for the final database function (`REGRESSION_CAUSED_BY_BATCH`); generation from the final schema and a new clean run passed. A later historical-row update fixture expected a metadata edit to succeed, but V016 already makes APPLIED rows immutable (`TEST_DEFECT`); the fixture now asserts that existing guard. No economic failure was hidden, no assertion was weakened, and historical failures remain in WORK-UNIT-LOG.

## Remaining risks and Human Review focus

- Deployed legacy coverage requires a scoped database read; no historical cost reconstruction or backfill is authorized from the available V016 data.
- B03 Market asOf/first-accepted CLOSED, B04 frozen exit-fee issuer and B05 valuation/aggregation are not implemented. Existing `PENDING_EXIT_FEE_ESTIMATE` and unsupported conversion remain non-READY.
- Review V017 deferred guards, Portfolio/Trading API ownership, same-Fill fee binding, concurrency and rollback, exact rate/threshold vectors, and the distinction between audit coverage and W06/B01 financial readiness.

No formal QSP specifications changed. No W08/W09/M5/Live, external order submission, production permission change, auto-merge or Milestone ACCEPTED declaration occurred. Human Review and manual merge remain the acceptance gate.
