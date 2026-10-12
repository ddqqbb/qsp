# M4-W08-B01 — Qualified Active Position Exit

Date: 2026-10-13

Authority: [Issue #61](https://github.com/ddqqbb/qsp/issues/61), [Human execution authorization](https://github.com/ddqqbb/qsp/issues/61#issuecomment-6133149840). This report records B01 only; independent Human Review controls acceptance.

Entry: independently verified main `0809eb7d369423b3784fa6dc430313c964ef4ba2`, CI #210 backend-quality/frontend-quality SUCCESS; Issue #57/#59 Post-Merge ACCEPTED, INDEX v1.4 / QSP-05F v1.3 / QSP-15G v1.4 Canonical, W07 ACCEPTED, M4/W08 IN_PROGRESS, B02 NOT_STARTED. Dedicated branch: `m4-w08-b01-issue-61`.

## Independent R1 review and same-PR rework

[PR #62 independent R1 review](https://github.com/ddqqbb/qsp/pull/62#pullrequestreview-5496816793) returned **REWORK_REQUIRED / NOT PASS / DO NOT MERGE** on immutable HEAD `421868cc80aeb008c5cff0fa984ca027a66764cc`. Its exact-head push CI #221 and PR CI #222 backend/frontend SUCCESS remain historical, not review approval. The same Issue #61, branch and PR are retained. R3-01 required a single genuine PostgreSQL APPLIED BUY plus partial SELL → V022 → origin-version Signal → `StrategyEvaluationOrchestrator` → `DefaultStrategyRuntime` → durable Position decision chain. R3-02 required available V022 evidence identity on known-target UNAVAILABLE HOLD and content-sensitive unavailable retry. R3-03 required equivalent S1/S2 replay across proven Peak-only Position revision changes without renewing the Signal Edge.

The rework adds that actual PostgreSQL chain using test-only BACKTEST fee/run/quote attestations, asserts original `C=50.10`, complete `P=21.82`, remaining basis `30.06`, origin-version SELL, threshold HOLD, missing-source HOLD, same-edge S1/S2 reuse, qualified and unavailable source conflict, and a later fresh GREEN→RED decision. Production LIVE orchestration retains its M3 recovery gate; the scoped non-LIVE test path uses the existing durable fresh Signal State and no external side effect. The Portfolio reader now selects only V022 captures matching the complete **current Position revision set**, then compares both V021 and V022 content among current captures. A stale pre-Peak snapshot is never promoted to current proof. Strategy stores a snapshot/proof identity separately from a normalized economic/source content hash, retains unavailable proof when present, and only reuses a prior decision when exact source content and target state agree. The content hash excludes only snapshot/capture identity, mutable revisions, and the existing Peak metadata/processing timestamp; all non-Peak Position, V021 and V022 facts remain in its comparison. No B02 Peak observation or SELL is implemented.

R1 validation history is preserved: push/PR CI #223/#224 failed in the new test because M3 reconstruction is LIVE-only (`TEST_DEFECT` in the new BACKTEST scenario); #225/#226 failed because the fixed historical fixture `asOf` preceded its real PostgreSQL Market commit (`TEST_DEFECT`); #227/#228 reached the Peak replay assertion and found old and current Position revisions incorrectly compared as one V022 capture set (`REGRESSION_CAUSED_BY_BATCH`). Each red run remained visible; subsequent commits fix the identified cause without relaxing W07 Market or financial checks. The rework code HEAD `57f699ffd180c1c5a8ae883db856b03cbf58bf59` passed [push CI #229](https://github.com/ddqqbb/qsp/actions/runs/38321133593) and [PR CI #230](https://github.com/ddqqbb/qsp/actions/runs/38321137504), both backend-quality/frontend-quality SUCCESS. Backend ran 329/329 unit and 241/241 PostgreSQL integration tests with Flyway V001–V022, jOOQ and architecture gates. Local Java 25 test compilation and focused M3 Runtime/NOT_READY tests passed; frontend full verification passed. The final report/tracking commit still requires its own exact-head push and PR dual CI before handoff. The older delivery and CI paragraphs below describe their dated pre-review state.

Historical initial delivery state: **COMPLETED_READY_FOR_REVIEW** after implementation HEAD `9a9caef78acc9ff0f6fb0f508281039b47f90947` passed push CI #218. The independent R1 review superseded that readiness; the current same-PR rework gate is stated above. Neither status is Human ACCEPTED.

## B01 implementation and authority boundary

| Contract | Implementation | Proof |
|---|---|---|
| Qualified current active Position | Portfolio read-only `ActivePositionExitFacts` locks complete bounded membership and ledger under the Strategy evaluation transaction, reads V021/V022, and rejects absent, stale, mixed or conflicting evidence. Strategy adapter checks Position/Portfolio versions, exact original cost and full PnL, applied Trading, accepted CLOSED Market, frozen fee and independent run/quote facts. No Portfolio financial formula or production issuer is added. | Real PostgreSQL APPLIED BUY and partial SELL, `C=50.10`, released cost `20.04`, remaining cost `30.06`, realized `3.94`, qualified remaining unrealized `17.88`, full `P=21.82`; incomplete execution and missing fee/Market remain typed non-SELL. |
| Pure exact exit | Existing M3 Fixed/Signal ExitPolicy compares `P.compareTo(C.multiply(T)) >= 0`. Signal mode requires origin-version SELL_CANDIDATE; Fixed mode does not. Each Position yields its own targeted decision. | Equality and `±5e-19` around `P=1,C=100,T=.01`; v2 zero and negative P; positive/negative real partial-SELL decisions; independent HOLD/SELL unit vectors. |
| Version compatibility | v1 canonical JSON/hash and T>0 remain byte-stable. v2 Fixed/Signal permit T=0 with strict read/write. v2 Trailing four-field definition is readable and HOLD-only; B02 Peak and SELL are absent. | v1/v2 golden JSON/hash, frozen-version tests, trailing HOLD regression. |
| Origin and durable replay | Orchestrator evaluates active origin versions separately from the current Champion with version-scoped Signal State; old Positions retain frozen config and threshold. Existing PostgreSQL evaluation key/claim transaction and unique target decisions consume one scoped accepted CLOSED transition per Position. Stable event hash excludes valuation snapshot and mutable revisions; source hash and persisted Signal proof verify equivalent retry or reject conflict. | PostgreSQL origin-A-after-Champion-B, same Edge recapture reuse, changed source conflict, PENDING_EXIT HOLD and later fresh Edge; repository concurrent same-key, rollback/restart/duplicate proof tests. |
| Typed non-READY | Known targets with unavailable V022 produce HOLD with deterministic fee/Market/authority/quote or generic multi/core-invalid primary and sorted original source codes. No reliable Portfolio/target produces SKIP. `PROFIT_NOT_ELIGIBLE` requires qualified numeric operands. | Source matrix unit tests and genuine incomplete/fee/Market PostgreSQL vectors. |

No Flyway migration or generated jOOQ change is necessary: existing durable `strategy_evaluation` key and per-target decision uniqueness represent B01 consumption, while existing V022 is the immutable source authority. The bounded read port is read-only and remains within Portfolio public API. No B02 Peak update or Trailing SELL, W09 intent/admission/order/Fill/capital mutation, production source issuer, or Live permission is introduced.

## Red-first and verification history

- Red-first active Position test failed against the pre-B01 adapter that returned empty; the bounded read adapter then enabled real PostgreSQL APPLIED facts. CI #211 was expected red. Subsequent #212 found two stale v1-oriented test expectations (`TEST_DEFECT`), corrected without weakening financial assertions. CI #213 found a Signal snapshot FK on a skipped old-version evaluation (`REGRESSION_CAUSED_BY_BATCH`); the Signal audit is now persisted first. CI #214 reached genuine W06/W07 PostgreSQL facts and found the pending V022 test expected only authority when W07 correctly emitted both incomplete execution and pending Market (`TEST_DEFECT`); the assertion now checks deterministic multi-category PNL plus both secondaries and source codes. Failed CI runs remain historical, not acceptance evidence.
- Push CI #215 had two PostgreSQL test defects: a pending and later ready recapture shared one asOf/revision and correctly conflicted, and a durable-vs-domain decision type comparison was invalid. CI #216 then found two further fixture expectations: durable decision read order is unspecified, and W07 correctly emits both fee and Market pending when a missing fee leaves unrealized PnL absent. Tests now use distinct valuation asOf where appropriate, compare immutable decision sets, and assert the canonical multi-category primary/secondaries and original W07 codes. [Push CI #217](https://github.com/ddqqbb/qsp/actions/runs/38316462984) and [#218](https://github.com/ddqqbb/qsp/actions/runs/38316835451) each passed backend/frontend; #218 covers the added full-member identity/revision check. Both had Surefire 329/329 and Failsafe 240/240 on PostgreSQL 18.6/Flyway V001–V022, jOOQ and architecture checks. #215/#216 failed results remain historical.
- Java 25 local compilation and focused runtime/version/classification tests passed. `scripts/verify-frontend.sh` passed lint, typecheck, Vitest, Node tests, build and dist integrity. `scripts/check-project-tracking.sh --root .` passed T01–T12. Tracking fixture first failed in the restricted child-process sandbox (`ENVIRONMENT_FAILURE`); one current-user retry passed 21/21. `git diff --check` is required on the final revision.
- Local Docker/Testcontainers preflight could not access its socket under sandbox and one current-user retry (`ENVIRONMENT_FAILURE`), so local full PostgreSQL/clean-backend cannot be claimed PASS. Exact-head GitHub backend CI runs PostgreSQL/Flyway/jOOQ/architecture/full regression and is the required executable proof. Its result and final push/PR CI are recorded before review, never inferred from an older HEAD.

## Exact changed-file scope

The following paths are the complete Issue #61 branch diff against entry main; no Migration or generated jOOQ path is changed.

| Path | B01 reason |
|---|---|
| `PROJECT_STATUS.md` | Completion evidence or append-only project tracking |
| `docs/implementation/M4-W08-B01-COMPLETION-REPORT.md` | Completion evidence or append-only project tracking |
| `docs/implementation/MILESTONE-PLAN.md` | Completion evidence or append-only project tracking |
| `docs/implementation/RISK-REGISTER.md` | Completion evidence or append-only project tracking |
| `docs/implementation/WORK-QUEUE.md` | Completion evidence or append-only project tracking |
| `docs/implementation/WORK-UNIT-LOG.md` | Completion evidence or append-only project tracking |
| `unx/src/main/java/com/qsp/portfolio/api/ActivePositionExitFacts.java` | Typed read-only qualified Portfolio facts port |
| `unx/src/main/java/com/qsp/portfolio/internal/JooqActivePositionExitFacts.java` | Transactional Portfolio fact reader and bean wiring |
| `unx/src/main/java/com/qsp/portfolio/internal/PortfolioPersistenceConfiguration.java` | Transactional Portfolio fact reader and bean wiring |
| `unx/src/main/java/com/qsp/strategy/application/SaveStrategyEvaluationUseCase.java` | Per-origin orchestration, Signal proof and durable evaluation reuse |
| `unx/src/main/java/com/qsp/strategy/application/SignalEvaluationUseCase.java` | Per-origin orchestration, Signal proof and durable evaluation reuse |
| `unx/src/main/java/com/qsp/strategy/application/StrategyEvaluationOrchestrator.java` | Per-origin orchestration, Signal proof and durable evaluation reuse |
| `unx/src/main/java/com/qsp/strategy/application/StrategyEvaluationProcessOutcome.java` | Per-origin orchestration, Signal proof and durable evaluation reuse |
| `unx/src/main/java/com/qsp/strategy/application/StrategyPortfolioContextProvider.java` | Per-origin orchestration, Signal proof and durable evaluation reuse |
| `unx/src/main/java/com/qsp/strategy/domain/context/ExitProfitInput.java` | Qualified Position operands and provenance context |
| `unx/src/main/java/com/qsp/strategy/domain/context/ExitSourceIdentity.java` | Qualified Position operands and provenance context |
| `unx/src/main/java/com/qsp/strategy/domain/context/PortfolioContext.java` | Qualified Position operands and provenance context |
| `unx/src/main/java/com/qsp/strategy/domain/context/PositionContext.java` | Qualified Position operands and provenance context |
| `unx/src/main/java/com/qsp/strategy/domain/decision/ReasonCode.java` | Typed non-READY vocabulary |
| `unx/src/main/java/com/qsp/strategy/domain/runtime/DefaultStrategyRuntime.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/main/java/com/qsp/strategy/domain/runtime/ExitPolicyDecisions.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/main/java/com/qsp/strategy/domain/runtime/FixedProfitExitPolicy.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/main/java/com/qsp/strategy/domain/runtime/SignalAndProfitExitPolicy.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/main/java/com/qsp/strategy/domain/runtime/TrailingProfitExitPolicy.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/main/java/com/qsp/strategy/domain/version/ExitDefinition.java` | Frozen v1/v2 definition compatibility |
| `unx/src/main/java/com/qsp/strategy/domain/version/StrategyCanonicalJson.java` | Frozen v1/v2 definition compatibility |
| `unx/src/main/java/com/qsp/strategy/domain/version/StrategyVersion.java` | Frozen v1/v2 definition compatibility |
| `unx/src/main/java/com/qsp/strategy/domain/version/StrategyVersionFactory.java` | Frozen v1/v2 definition compatibility |
| `unx/src/main/java/com/qsp/strategy/internal/orchestration/PersistedStrategyPortfolioContextProvider.java` | Persisted Position adapter, wiring or classification test |
| `unx/src/main/java/com/qsp/strategy/internal/orchestration/ExitSourceContent.java` | R1 stable V021/V022 content fingerprint, separate from capture/revision identity |
| `unx/src/main/java/com/qsp/strategy/internal/orchestration/StrategyOrchestrationConfiguration.java` | Persisted Position adapter, wiring or classification test |
| `unx/src/main/java/com/qsp/strategy/internal/version/JooqStrategyVersionRepository.java` | Strict v2 read/write and v1 compatibility test |
| `unx/src/main/java/com/qsp/strategy/internal/version/StrategyDefinitionJson.java` | Strict v2 read/write and v1 compatibility test |
| `unx/src/test/java/com/qsp/strategy/domain/runtime/DefaultStrategyRuntimeTest.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/test/java/com/qsp/strategy/domain/runtime/StrategyRuntimeDeterminismTest.java` | Existing pure ExitPolicy/runtime exact B01 qualification |
| `unx/src/test/java/com/qsp/strategy/domain/version/StrategyVersionModelTest.java` | Frozen v1/v2 definition compatibility |
| `unx/src/test/java/com/qsp/strategy/internal/evaluation/StrategyEvaluationRepositoryIT.java` | PostgreSQL origin Signal and durable replay test |
| `unx/src/test/java/com/qsp/strategy/internal/evaluation/StrategyOrchestrationIT.java` | PostgreSQL origin Signal and durable replay test |
| `unx/src/test/java/com/qsp/strategy/internal/orchestration/W08UnavailableClassificationTest.java` | Persisted Position adapter, wiring or classification test |
| `unx/src/test/java/com/qsp/strategy/internal/version/StrategyDefinitionV2Test.java` | Strict v2 read/write and v1 compatibility test |
| `unx/src/test/java/com/qsp/trading/internal/FillFinancialApplicationIT.java` | Existing W06/W07 real APPLIED PostgreSQL acceptance test only |

## Limits and handoff

Production frozen exit-fee/run/quote issuers remain absent. Market's 4096 known CLOSED bound and 4097th non-READY, arbitrary historical ledger unavailable, pre-V017 per-SELL `UNPROVEN_LEGACY` audit distinct from proven cumulative PnL, G2/base SELL fee, M3-PORTFOLIO-01 and M4-CAPACITY-01 remain unchanged. B01, W08 and M4 are not ACCEPTED by this report. B02 is NOT_STARTED and needs separate Human authorization after B01 review, merge, exact-main CI and Post-Merge acceptance.
