# M4-W07-B03 Completion Report — Issue #48

Status: **COMPLETED_READY_FOR_REVIEW**; M4-W07 and M4 remain IN_PROGRESS. B04/B05 remain NOT_STARTED / PLANNED. Human Review controls acceptance.

## Authority and scope

Issue #48 authorizes only Market first-accepted CLOSED and explicit UTC `valuationAsOf` price evidence. Canonical sources: QSP-INDEX v1.3, QSP-05F v1.2 §152, QSP-15G v1.3 §§189–190, 200, 431–434 / REQ-060, and QSP-03A/03C/03D/03E v1.0. W06/B01/B02 were Human ACCEPTED before branch creation. B02 PR #47 original R1 and same-PR repair/Human PASS, merge SHA `70ca5a14a4cc6250fccd01ba06875146cea38522`, Issue #46 CLOSED/COMPLETED and exact-main CI #169/run 37975504580 backend/frontend SUCCESS are retained in tracking.

## Requirements → implementation → evidence

| Requirement | Implementation | Verification |
|---|---|---|
| First CLOSED INSERT and OPEN→CLOSED occur once; CLOSED immutable | V018 PostgreSQL trigger; existing natural-key row lock and first-transition logic; `first_accepted_closed_at` set only by the trigger | `MarketKlineRepositoryIT` first-close/race/duplicate/direct UPDATE and DELETE; `MarketClosedEvidenceMigrationIT` |
| Legacy CLOSED unproven | V018 nullable new marker, no backfill; legacy rows retain `NULL` and are ineligible | V017→V018 migration test, explicit `UNPROVEN_HISTORY` result |
| Explicit asOf price evidence | `market.api` request/result/service; Market application port/use case; Market jOOQ adapter; exact `BigDecimal` price and UTC `Instant` boundaries | PostgreSQL temporal, exact decimal, re-instantiated query and conflict tests |
| Historical commit visibility | Query requires retained PostgreSQL `pg_xact_commit_timestamp(xmin)` at or before asOf; when tracking is off or metadata missing returns `COMMIT_PROVENANCE_UNAVAILABLE` | Tracking-enabled and disabled PostgreSQL Testcontainers tests |
| Late/future/OPEN/gap/conflict/unknown source fail closed | Dual time and commit filters, source filter, persisted conflict row, legacy/unknown-source blockers, next expected-close gap boundary | Market PostgreSQL tests and existing Market ingestion/recovery/read API regression |
| Forward schema and generated persistence | New V018 only; jOOQ generated from migrated PostgreSQL | Flyway fresh and V017→V018/re-run/validate; `scripts/generate-jooq.sh`; `JooqGenerationIT` |

## Exact semantics and limits

`close_time` is market time. `first_accepted_closed_at` is the database-observed first transition into CLOSED after V018. `closed_at` remains the existing QspClock processing field and is never used to certify legacy history. `pg_xact_commit_timestamp(xmin)` proves the CLOSED row's last write transaction committed no later than asOf; the CLOSED immutability trigger prevents a later write from replacing that transaction. The conflict table records committed, Market-ingestion-observed distinct CLOSED facts and is immutable. The read uses one SQL statement for the qualified candidate and quality blockers.

PostgreSQL disables commit tracking by default. Local Compose enables it; an existing deployment must explicitly enable it and retain the commit metadata, otherwise this contract returns UNAVAILABLE. A rolled-back conflict observation leaves no durable conflict record. Pre-V018 attempted conflicts have no historical attestation, so pre-V018 CLOSED rows stay unavailable. The interval check proves the selected candle has not been carried beyond the next expected close; it does not certify all earlier candles or composite Portfolio readiness. No `Portfolio` valuation, fee estimation or historical economic ledger was added.

## Verification

- `scripts/check-toolchain.sh all`: current-user PASS after initial restricted Docker-socket ENVIRONMENT_FAILURE.
- Focused PostgreSQL Market/V017→V018 tests: 21/21 PASS; fresh Flyway V018 and jOOQ generation PASS.
- `scripts/verify-backend-clean.sh`: Surefire 320/320 and Failsafe 189/189 PASS, zero failures/errors/skips; PostgreSQL 18.6, Flyway V018, jOOQ, architecture/Modulith and dependency gate PASS.
- `scripts/verify-frontend.sh`: lint, typecheck, Vitest, Node test, build and dist integrity PASS.
- Tracking T01–T12 PASS; current-user fixtures 21/21 PASS after restricted child-process ENVIRONMENT_FAILURE; `git diff --check` PASS.
- Exact PR HEAD backend-quality and frontend-quality: see this Batch's Issue-linked PR checks; those results are verified separately from local commands before delivery.

Earlier failures and classifications are preserved in `WORK-UNIT-LOG.md`. No accepted financial settlement, TradeRecord, B04/B05, formal specification or old Flyway migration changed.

Initial pushed HEAD `c3bd1d8ce4d1fe47489252df75526bdcc50ac3f5` had push CI #170 dual green and PR CI #171 frontend green/backend red due the Market REST test's 250ms local HTTP timeout. The same PR repair separates ordinary fixture timing (2s) from the explicit 100ms timeout test; targeted REST 11/11 PASS and repaired clean backend 320/320 + 189/189 PASS. Both CI runs remain historical evidence; final acceptance requires dual green at the repaired PR HEAD.
