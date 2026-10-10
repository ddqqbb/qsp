# M4-W07-B03 Completion Report — Issue #48

Status: **BLOCKED / SPEC-M4-W07-B03-BOUND-01** after Human R2; M4-W07 and M4 remain IN_PROGRESS. B04/B05 remain NOT_STARTED / PLANNED. Human Direction controls the unresolved bounded-history authority.

## Authority and scope

Issue #48 authorizes only Market first-accepted CLOSED and explicit UTC `valuationAsOf` price evidence. Canonical sources: QSP-INDEX v1.3, QSP-05F v1.2 §152, QSP-15G v1.3 §§189–190, 200, 431–434 / REQ-060, and QSP-03A/03C/03D/03E v1.0. W06/B01/B02 were Human ACCEPTED before branch creation. B02 PR #47 original R1 and same-PR repair/Human PASS, merge SHA `70ca5a14a4cc6250fccd01ba06875146cea38522`, Issue #46 CLOSED/COMPLETED and exact-main CI #169/run 37975504580 backend/frontend SUCCESS are retained in tracking.

## Requirements → implementation → evidence

| Requirement | Implementation | Verification |
|---|---|---|
| First CLOSED INSERT and OPEN→CLOSED occur once; CLOSED immutable | V018 PostgreSQL trigger; existing natural-key row lock and first-transition logic; `first_accepted_closed_at` set only by the trigger | `MarketKlineRepositoryIT` first-close/race/duplicate/direct UPDATE and DELETE; `MarketClosedEvidenceMigrationIT` |
| Legacy CLOSED unproven | V018 nullable new marker, no backfill; legacy rows retain `NULL` and are ineligible | V017→V018 migration test, explicit `UNPROVEN_HISTORY` result |
| Explicit asOf price evidence | `market.api` request/result/service; Market application port/use case; Market jOOQ adapter; exact `BigDecimal` price and UTC `Instant` boundaries | PostgreSQL temporal, exact decimal, re-instantiated query and conflict tests |
| Historical commit visibility | Query requires retained PostgreSQL `pg_xact_commit_timestamp(xmin)` at or before asOf; when tracking is off or metadata missing returns `COMMIT_PROVENANCE_UNAVAILABLE` | Tracking-enabled and disabled PostgreSQL Testcontainers tests |
| Late/future/OPEN/gap/conflict/unknown source fail closed | Dual time and commit filters; R1 all-asOf-visible CLOSED sequence from earliest persisted fact, with interval/provenance/conflict checks and next-close boundary. R2 boundedness remains BLOCKED. | Red-first PostgreSQL gap reproduction; repaired contiguous, earlier conflict, late/backfill and legacy tests; R2 static SQL review |
| Forward schema and generated persistence | New V018 only; jOOQ generated from migrated PostgreSQL | Flyway fresh and V017→V018/re-run/validate; `scripts/generate-jooq.sh`; `JooqGenerationIT` |

## Exact semantics and limits

`close_time` is market time. `first_accepted_closed_at` is the database-observed first transition into CLOSED after V018. `closed_at` remains the existing QspClock processing field and is never used to certify legacy history. `pg_xact_commit_timestamp(xmin)` proves the CLOSED row's last write transaction committed no later than asOf; the CLOSED immutability trigger prevents a later write from replacing that transaction. The conflict table records committed, Market-ingestion-observed distinct CLOSED facts and is immutable. The read uses one SQL statement for the qualified candidate and quality blockers.

PostgreSQL disables commit tracking by default. Local Compose enables it; an existing deployment must explicitly enable it and retain the commit metadata, otherwise this contract returns UNAVAILABLE. A rolled-back conflict observation leaves no durable conflict record. Pre-V018 attempted conflicts have no historical attestation, so pre-V018 CLOSED rows stay unavailable. Human R1 found that the reviewed-head interval check covered only the selected candle through the next expected close. Rework 1 checks every asOf-visible persisted CLOSED row from the first known fact through the requested market-close boundary, including the selected candidate, for interval continuity, provenance and committed conflicts. Human R2 correctly found that this first-known-fact start grows without limit: it is not a bounded persistence query under QSP-03D §48. It also cannot prove unobserved history before that fact or composite Portfolio readiness. No `Portfolio` valuation, fee estimation or historical economic ledger was added.

## Human Review R1 / same-PR Rework 1

[Review 5478615476](https://github.com/ddqqbb/qsp/pull/49#pullrequestreview-5478615476) returned REWORK_REQUIRED on `bd91fdbc85b40aeb685b2c4e782cf3a24006adb8`. A real PostgreSQL red-first test persisted certified committed CLOSED at 10:00 and 10:02 but no 10:01, then queried asOf 10:03: expected `GAP_OR_STALE_BOUNDARY`, received `NONE` / QUALIFIED (`/tmp/qsp-b03-r1-red.log`). Root cause was newest-row freshness as a substitute for historical continuity, plus a conflict check scoped to that newest row. The repaired single SQL statement assesses the known sequence from its earliest asOf-visible anchor through the requested market-close boundary and checks prior-row conflicts with a commit/observation asOf cutoff. Positive three-row continuity and same-request reread remain QUALIFIED; preceding committed conflict, historical gap and legacy unknown history are UNAVAILABLE. Backfill and conflict after an asOf do not rewrite the prior result. The new focused PostgreSQL Market/migration suite passed 24/24 (`/tmp/qsp-b03-r1-focused.log`). Original CI #171 failed backend fixture, while corrected #172/#173 were dual green at the reviewed HEAD; these historical results are retained and fresh new-head CI is required for this repair.

Final Rework 1 local verification: real PostgreSQL Market/V017→V018 focused 24/24 PASS (`/tmp/qsp-b03-r1-focused-final.log`); clean backend Surefire 320/320 and Failsafe 192/192 PASS (`/tmp/qsp-b03-r1-backend-clean-final.log`), including PostgreSQL 18.6, Flyway V018, generated jOOQ source consistency, Market regression, architecture/Modulith and dependency gate. Frontend lint/typecheck/Vitest/Node/build/dist PASS (`/tmp/qsp-b03-r1-frontend.log`). Tracking T01–T12, current-user fixtures 21/21 and diff check PASS. Restricted fixture runner failed on child-process access (`ENVIRONMENT_FAILURE`); its one current-user rerun passed. Exact new PR HEAD backend/frontend CI must be checked after push.

## Human Re-Review R2 / SPEC-M4-W07-B03-BOUND-01

[Human Re-Review 5478695820](https://github.com/ddqqbb/qsp/pull/49#pullrequestreview-5478695820) returned REWORK_REQUIRED on `bb75c0a9d92323a01b37616a6112476ed91c4220` while expressly confirming R1 gap/conflict correctness. Push CI #174/run 38045970957 and PR CI #175/run 38045973569 were each backend/frontend dual green at that exact HEAD. The remaining `history` CTE has `q.close_time <= valuationAsOf` but no lower time bound or row cap, violating QSP-03D §48 as stored history grows. Green CI does not establish the missing bounded-read invariant.

**Precise missing authority:** QSP-05F v1.2 §152 and Issue #48 require a sourced, gap/conflict-free historical asOf price. QSP-03D §48 requires bounded historical queries. V003/V018 persist CLOSED facts and conflicts but no asOf-qualified prefix/segment checkpoint. QSP-03E §27–28's configurable recovery lookback belongs to current recovery and Indicator warm-up, not historical valuation qualification. No accepted rule defines a permissible valuation lookback, a checkpoint's trusted start, or how late facts/conflicts invalidate prior prefix proof at a given asOf. A truncated suffix cannot silently inherit integrity from unexamined earlier rows.

**Human decision requested:** Recommend an explicit, versioned and immutable Market continuity checkpoint whose issuance and asOf commit visibility are proved in PostgreSQL; the valuation query then checks a finite tail from that checkpoint, with missing/invalid/ambiguous evidence UNAVAILABLE. Human must approve the checkpoint start, interval coverage, late backfill/conflict invalidation, legacy boundary and atomic update rules before implementation. A conservative `N+1` row cap with overflow UNAVAILABLE is a smaller alternative, but its chosen cap makes a continuously growing valid feed eventually unavailable; Human must explicitly accept that operational limitation if preferred. A fixed suffix lookback that still returns QUALIFIED would change quality semantics and is not implemented.

AFFECTED IMPLEMENTATION STOPPED. R1 code/tests, V018, old Market API, financial code and formal specs are unchanged in this SPEC_GAP record. Same Issue #48/branch/PR remain open; B03 is BLOCKED pending Human Direction and must not be merged or called ACCEPTED. B04/B05 remain NOT_STARTED.

Verification on the unchanged Market code: real PostgreSQL Market/V017→V018 focused 24/24 PASS; clean backend Surefire 320/320 + Failsafe 192/192 PASS with PostgreSQL 18.6/Flyway V018/jOOQ/architecture/Market regression; frontend PASS; tracking T01–T12 and fixtures 21/21 PASS; diff check PASS. Tracking fixtures initially failed 5/21 because their temporary repository omitted canonical QSP-03D now referenced in governed tracking text (`TEST_DEFECT`); only the fixture document copy list was corrected, then all 21 passed. These green checks do not settle R2. New growing-history/window-boundary positive tests depend on Human's chosen authority model and were not invented for a status claim.

## Verification

- `scripts/check-toolchain.sh all`: current-user PASS after initial restricted Docker-socket ENVIRONMENT_FAILURE.
- Focused PostgreSQL Market/V017→V018 tests: 21/21 PASS; fresh Flyway V018 and jOOQ generation PASS.
- `scripts/verify-backend-clean.sh`: Surefire 320/320 and Failsafe 189/189 PASS, zero failures/errors/skips; PostgreSQL 18.6, Flyway V018, jOOQ, architecture/Modulith and dependency gate PASS.
- `scripts/verify-frontend.sh`: lint, typecheck, Vitest, Node test, build and dist integrity PASS.
- Tracking T01–T12 PASS; current-user fixtures 21/21 PASS after restricted child-process ENVIRONMENT_FAILURE; `git diff --check` PASS.
- Exact PR HEAD backend-quality and frontend-quality: see this Batch's Issue-linked PR checks; those results are verified separately from local commands before delivery.

Earlier failures and classifications are preserved in `WORK-UNIT-LOG.md`. No accepted financial settlement, TradeRecord, B04/B05, formal specification or old Flyway migration changed.

Initial pushed HEAD `c3bd1d8ce4d1fe47489252df75526bdcc50ac3f5` had push CI #170 dual green and PR CI #171 frontend green/backend red due the Market REST test's 250ms local HTTP timeout. The same PR repair separates ordinary fixture timing (2s) from the explicit 100ms timeout test; targeted REST 11/11 PASS and repaired clean backend 320/320 + 189/189 PASS. Both CI runs remain historical evidence; final acceptance requires dual green at the repaired PR HEAD.
