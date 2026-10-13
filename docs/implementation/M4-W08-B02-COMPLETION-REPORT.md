# M4-W08-B02 — Qualified Trailing Peak and Exit

Date: 2026-10-13. Authority: [Issue #63](https://github.com/ddqqbb/qsp/issues/63) and [binding Human authorization](https://github.com/ddqqbb/qsp/issues/63#issuecomment-6134820763). Dedicated branch `m4-w08-b02-issue-63`; single [draft PR #64](https://github.com/ddqqbb/qsp/pull/64), `Refs #63`. This report is an in-progress evidence record until exact-head dual CI and independent R3 Human Review.

## Entry and bounded preflight

Main `6292f13dc9378d67e686b9678265f29857aed12f` passed CI #233 backend/frontend; Issue #61 closed after PR #62 merge and B01 Human Post-Merge ACCEPTED. Canonical INDEX v1.4 selects 05F v1.3 / 15G v1.4. W07/B01 ACCEPTED, M4/W08/B02 IN_PROGRESS, W09 NOT_STARTED. No user changes were overwritten.

The Source → Invariant → API/DB → Transaction → Test mapping was stated before business code and Migration:

| Source | Invariant | API / DB | Transaction | Proof target |
|---|---|---|---|---|
| V016 APPLIED, W06 Portfolio then Position locks | Genuine economic epoch is ordered independently of equal `applied_at`; no old APPLIED retro-certification | V023 post-genesis append-only `portfolio_applied_event_epoch` keyed by Position and sequence | W06's existing APPLIED transaction records the witness after settlement | Real BUY, partial SELL, same-bar later epoch, concurrency/rollback |
| V018 B03 CLOSED Market fact | Natural key, alignment, complete-known-history qualification and first accepted order | Market public `priceAt`; durable bar sequence and source timestamps | Strategy claim reads Market proof under Portfolio/Position locks | Missing, backfill, stale and ordered bar vectors |
| M3 legacy Position Peak vs QSP-05F §156 | Bare `highestProfitRate` is unqualified; genuine absence needs certified genesis | V023 `portfolio_peak_genesis`, immutable observation, exact NUMERIC state; public Portfolio `QualifiedTrailingPeaks` port | First admitted qualified observation initializes; old/ambiguous history stays non-SELL | Legacy, first Peak, restart, uniqueness |
| V021/V022 and QSP-05F §§154–157 | Original `C>0`, full `P`, frozen sources; exact ratio comparison without rounded rate | Portfolio preview carries exact `P,C`, content/identity hashes and semantic observation key; M3 ExitPolicy uses cross products | Preview then pure Runtime then Peak/Decision write atomically | Precision boundaries, S1/S2 replay/conflict, source loss |
| B01 Strategy claim/Signal state | Origin-version fresh edge cannot be reminted by snapshot or Peak revision | Existing Strategy Evaluation key and Decision store; v2 four-field definition | B01 claim serializes admission and Decision; same-bar new economy records Peak only, no second SELL | Champion switch, concurrent/restarted retry, rollback, fresh edge |

## Implemented boundary under verification

V023 is forward-only and does not change V001–V022. Portfolio alone stores qualified exact Peak and two separated identities: semantic observation key from Position/origin/Market bar/APPLIED epoch/purpose, and immutable V022/source proof identity. It rejects old or unproved history, conflicting same-event content, out-of-order Market/economic events and non-READY sources. Snapshot IDs and Peak-only revisions never create a new semantic event. The Peak fraction is monotonic by exact cross multiplication, with database uniqueness, append-only proof and state guard/CAS. B01's active Position reader now takes the same Portfolio/Position write locks for serial Peak admission. The existing M3 Trailing ExitPolicy evaluates v2 activation, drawdown and minimum with exact products after Portfolio's effective Peak preview; v1 two-field Trailing stays HOLD-only and byte/hash compatibility is unchanged. `requireSellSignal=true` uses the original frozen version's fresh edge; false still requires qualified financial/Market evidence. Strategy evaluation, Signal claim, Peak admission and durable Position Decision share one transaction. No W09 trading action is produced.

## Verification and failure history

- Red-first pure Trailing fraction vector initially failed expected SELL against pre-B02 HOLD, then passed after the implementation. Focused Java 25 Runtime tests: 18/18 PASS; Java 25 test compilation PASS. Frontend lint, typecheck, Vitest, Node test, build and dist integrity PASS locally.
- Local Docker/Testcontainers preflight and one current-user retry failed with `DOCKER_SOCKET_UNAVAILABLE` (`ENVIRONMENT_FAILURE`), so local PostgreSQL and clean backend are **NOT RUN**, not PASS. A sandbox full unit attempt had Mockito/JVM attach errors (`ENVIRONMENT_FAILURE`); focused pure Runtime still passed. The draft WIP HEAD `dbbbd66ac98f9cf96aed2c6a5e9ea09a74b21d1e` / CI #235 is a diagnostic run and is not the final gate.
- [CI #235](https://github.com/ddqqbb/qsp/actions/runs/38326002793) actually passed frontend but failed backend. The failure set was classified: fixed exact Flyway count tests and two isolated V021/V022 upgrade targets (`TEST_DEFECT` after V023); B02 plain-SQL TIMESTAMPTZ bind mismatch and optional B01 adapter Peak callback null reference (`REGRESSION_CAUSED_BY_BATCH`). The real PostgreSQL/Flyway run generated 85 jOOQ files; its artifact was downloaded into the generated-source tree without hand editing. This failed CI remains historical and does not count as final validation.
- Required real PostgreSQL/Flyway/jOOQ, full backend/architecture, tracking T01–T12, fixtures 21/21, diff/scope and exact final push/PR backend/frontend CI remain pending. Record each failed run and specific repair here; do not replace it with a later green result.

## Scope and retained limits

Only Issue #63 B02 code, forward V023 schema/generated jOOQ, tests and necessary tracking are in scope. A temporary draft-CI artifact upload captures generated jOOQ sources while local Docker is unavailable; remove the workflow change before final review. No accepted formal QSP spec, INDEX, AGENTS.md or old Migration is edited. No production fee/run/quote issuer, historical ledger inference, Order/Fill/Capital/Live or W09 authority is added. Market's 4096 known CLOSED bound, missing production sources, legacy per-SELL audit and existing open risks remain fail closed. Independent Human R3 review and post-merge acceptance control B02/W08/M4 status.
