# M4-W08-Q0-FIX-01 — Legacy Trailing clone correction

Date: 2026-10-13

Authority: [Issue #66](https://github.com/ddqqbb/qsp/issues/66), [binding Human Direction A](https://github.com/ddqqbb/qsp/issues/66#issuecomment-6136912379)

Entry main: `2cb3dcef58c1cc740b5750f66196a603db26300e`, main CI [#256](https://github.com/ddqqbb/qsp/actions/runs/38332620826) backend/frontend SUCCESS

State: **IN_PROGRESS** pending the final exact PR HEAD push/PR CI and independent R3 Human Review. At most **COMPLETED_READY_FOR_REVIEW**; no Work Unit acceptance.

## Blocked exit review and bounded source authority

[Issue #65 Q0 disposition](https://github.com/ddqqbb/qsp/issues/65#issuecomment-6136917407) remains `WORK_UNIT_EXIT_BLOCKED / GAP-Q0 / HUMAN_DIRECTION_REQUIRED`. Its unpublished six-document commit `55840d9dafbf17ca6dd1aa83d85fe4b23ebcf0ec` was not modified, pushed or incorporated here. QSP-04D §49 requires a frozen version to yield a new editable Draft, while QSP-05F v1.3 §155 and QSP-15G v1.4 REQ-066 require all four explicit v2 Trailing fields. Previously, the ordinary clone passed a two-field v1 `TrailingProfit` into a v2 Draft and failed with a constructor validation message. This is the specific implementation gap authorized for correction. Canonical documents and already frozen records remain unchanged.

## Requirement → implementation → PostgreSQL proof

| Requirement | Bounded implementation | Evidence |
|---|---|---|
| Old two-field v1 Trailing, no override | `StrategyVersionFactory.cloneToDraft` raises typed `LEGACY_TRAILING_V2_DEFINITION_REQUIRED` before creating a Draft; the use case transaction inserts nothing | Real PostgreSQL `legacyTrailingNoOverrideCloneFailsBeforeAnyPostgreSqlWrite`: source frozen, one version and snapshot before/after, no clone ID. The committed red-first test failed on old source in CI #257. |
| Explicit complete v2 definition | New `cloneLegacyTrailingToDraft` Factory and UseCase entry points require caller-supplied `TrailingProfitV2`. No old-field mapping, default minimum exit or default signal flag. A strategy row lock allocates the next version number in one transaction. New Draft has a new ID, snapshot ID and v2 schema; allowed source indicators, Signal, Config and CodeRevision are inherited. | Real PostgreSQL creates version 2 from the frozen v1 source, proves four exact supplied fields, config reload and no snapshot before freeze; concurrent clones allocate versions 3 and 4. Pure tests distinguish supplied values from the old two fields. |
| Normal Draft lifecycle | Existing `editDraft`, `freezeCandidate`, canonical definition/hash and repository read paths are reused. | Real PostgreSQL edits all four fields, freezes, reloads via a fresh repository and compares independently computed SHA-256 of full canonical JSON; invalid identity, null input and duplicate-key rollback leave counts unchanged. |
| Old frozen version and other clone paths | Source v1 definition, persisted JSON, hash, ConfigSnapshot and owning Position are untouched. Normal Fixed/Signal and v2 Trailing clone paths retain their definitions. Old v1 Trailing remains HOLD-only. | Real PostgreSQL source/snapshot/JSON equality before and after clone/freeze; pure full-byte v1 two-field JSON/hash golden and v2 four-field JSON/hash golden; normal clone matrix. No Position or runtime source file changed. |

## Red-first and verification history

The initial local pure test failed as intended: expected `LEGACY_TRAILING_V2_DEFINITION_REQUIRED`, actual `v2 trailing requires four explicit fields`. A separate test-only commit `b141f4ed518b1d0dfa5ebbdf1741b2e489a1ba49` ran on genuine PostgreSQL in push [CI #257](https://github.com/ddqqbb/qsp/actions/runs/38337751284): backend failed exactly the new regression assertion (1/245 integration failures), while the remaining PostgreSQL tests and frontend passed. That failed run is diagnostic history, not delivery evidence. Fix commit `940371b322560153368c91839094023661f8c389` contains the typed early error, explicit entry point and expanded tests. Its [push CI #258](https://github.com/ddqqbb/qsp/actions/runs/38338197093) passed backend/frontend: 336/336 unit and 245/245 real PostgreSQL integration tests, PostgreSQL 18.6, Flyway V001–V023, jOOQ generation and architecture/dependency checks. The final documentation HEAD gates must be assessed separately.

Local Java 25 targeted pure tests (`StrategyVersionModelTest`, `StrategyDefinitionV2Test`, `StrategyVersionFactoryTest`, `DefaultStrategyRuntimeTest`) passed **37/37** after repair. `scripts/verify-frontend.sh` passed lint, typecheck, Vitest, Node test, build and dist integrity. Toolchain preflight found Java 25 and Node 24, but the local Docker socket was unavailable even on the approved current-user attempt (`ENVIRONMENT_FAILURE`). Local complete backend/PostgreSQL/Flyway/jOOQ is **NOT RUN**, not PASS. Genuine PostgreSQL, full backend and migration/jOOQ regression evidence is required from the exact final GitHub CI HEAD. `scripts/check-project-tracking.sh --root .` passed T01–T12; `scripts/test-project-tracking.sh` passed 21/21 on the single approved current-user rerun after restricted child-process failure (`ENVIRONMENT_FAILURE`); `git diff --check` passed. The final scope check found only the allowlisted source/tests, this report and five tracking files.

## Scope and remaining gate

Only the Issue #66 allowlisted Strategy Version production/test files, this report and the five tracking files may change. No Migration, generated jOOQ, Portfolio, Trading, AGENTS, formal QSP spec or Issue #65 file is modified. This fix neither authorizes a production financial source nor changes B01/B02 accepted runtime and financial rules. B01/B02 remain individually ACCEPTED; **W08 is IN_PROGRESS/BLOCKED FOR EXIT**, M4 IN_PROGRESS, W09 NOT_STARTED. Issue #65 must later refresh its own independent exit matrix after Issue #66 Human Post-Merge ACCEPTED and exact-main CI; this PR cannot declare W08 ACCEPTED.
