# QSP Work Unit Log

**CURRENT M4-W08 exit re-review (2026-10-13):** Protected original unpublished `55840d9dafbf17ca6dd1aa83d85fe4b23ebcf0ec` and merged accepted main non-destructively on the same Issue #65 branch, retaining both historical top tracking entries. Issue #66 Q0 passed independent Human R3 Review on `6ccb2370fd3188e17ed83e60dbaed6450830872f`, PR #67 merged at actual main `2b8e5852428648e662def13688e54f08742dd733`, CI #261 backend/frontend SUCCESS with 336/336 unit and 245/245 genuine PostgreSQL/Flyway V023/jOOQ; Human Post-Merge ACCEPTED, Issue #66 CLOSED. Refreshed [complete W08 matrix](M4-W08-COMPLETION-REPORT.md) rechecks accepted B01/B02 source, real APPLIED BUY/partial SELL Fixed/Signal/Trailing decisions, V022, Peak continuity/replay, v1/v2 and Q0 explicit clone, DEEP_HOLD/PENDING_EXIT and W07 limits; no new Q0 found. Renewed local pure 39/39, frontend, tracking T01–T12, fixtures 21/21 and six-path diff PASS. An ambiguous status citation caused one T10 documentation failure and was corrected before the PASS; restricted fixtures failed to spawn a child, with one approved current-user rerun PASS. Local full PostgreSQL/backend NOT RUN because Docker socket unavailable even on one current-user preflight. Exact exit PR-head CI remains pending. W08/M4 IN_PROGRESS, W09 NOT_STARTED; old BLOCKED/CI #257 remain dated history.

**CURRENT M4-W08 Work Unit Exit Review (2026-10-13):** Issue #65 / Human execution authorization started the independent six-file audit from verified merge/main `2cb3dcef58c1cc740b5750f66196a603db26300e`, CI #256 backend/frontend SUCCESS. B01 PR #62 and B02 PR #64 each passed distinct final R3 Re-Review, merge, exact-main dual CI and Human Post-Merge ACCEPTED; original HOLD/red CI remain historical below. [Completion evidence](M4-W08-COMPLETION-REPORT.md) finds QSP-04D §§12/48–49 clone workflow fails for historical v1 two-field Trailing because factory creates v2 Draft with unchanged v1 exit and domain constructor rejects it. Existing 9 focused pure tests PASS but omit that cross-version clone; independent Java 25 pure probe asserts the exception and exits 0. Local PostgreSQL NOT RUN due Docker socket. Disposition `WORK_UNIT_EXIT_BLOCKED / GAP-Q0 / HUMAN_DIRECTION_REQUIRED`; no W08 READY/ACCEPTED, exit PR, W09 or production authority. Separate Human correction scope is required before renewed exit review.
**M4-W08-Q0-FIX-01 / Issue #66 (2026-10-13):** Issue #65 independently identified the QSP-04D §49 / QSP-05F v1.3 §155 / QSP-15G v1.4 REQ-066 cross-version clone Q0 and remains BLOCKED. From main `2cb3dcef58c1cc740b5750f66196a603db26300e` / CI #256 dual SUCCESS, test-only `b141f4e` established actual PostgreSQL red-first CI #257 (new error assertion was the sole failure among 245 integration tests; frontend passed). Fix `940371b` adds typed early error and explicit caller-complete v2 clone, with version lock, frozen-source immutability, edit/freeze/reload, canonical hash, rollback and concurrent tests; its #258 backend/frontend passed with 336 unit and 245 PostgreSQL tests. Local pure targeted 37/37 and frontend PASS; local complete PostgreSQL/backend NOT RUN due Docker socket ENVIRONMENT_FAILURE. Final exact PR-head push/PR gates remain pending. No migration, jOOQ or Issue #65 worktree change. B01/B02 ACCEPTED; W08 IN_PROGRESS/BLOCKED FOR EXIT, M4 IN_PROGRESS, W09 NOT_STARTED. Historical log below is preserved.

**M4-W08-B02 same-PR R3 Rework 1 (2026-10-13):** Independent [R1 review](https://github.com/ddqqbb/qsp/pull/64#pullrequestreview-5497609292) = REWORK_REQUIRED on `fef8b17674e109d10a8e3464f650e021b62b28e2`, despite historical #246/#247 dual-green CI. Real PostgreSQL red-first `f48de19` / #248/#249 failed the exact skipped-predecessor assertion (241/242 other PG tests green). R3-01 code `5e5b256` now checks first applicable CLOSED boundary and every skipped boundary against ordered Peak observations or terminal `PENDING_EXIT` proof. #250/#251 failed 2/244 due the new positive fixture placing Market valuation before actual PostgreSQL commit (`TEST_DEFECT`); W07 correctly stayed UNAVAILABLE. The fixture now uses genuine APPLIED Fill times at future Market bar0/bar3, preserving W07's time rule; repaired source `a923e139ed7b181ec17e7a07e402a95bb33fa8f9` passed push #252 / PR #253 backend/frontend, 332/332 unit and 244/244 real PostgreSQL, Flyway V023/jOOQ/architecture; final report/tracking HEAD dual CI remains pending. Local Java 25 compile, pure Runtime 19/19, frontend, tracking T01–T12, fixtures 21/21 and diff pass; local PG NOT RUN due existing Docker ENVIRONMENT_FAILURE. Same Issue #63/branch/PR; B02 COMPLETED_READY_FOR_REVIEW subject to final HEAD dual CI and independent Human R3 Re-Review, W08/M4 IN_PROGRESS, no W09 or acceptance. Detailed evidence remains in B02 Completion Report.

**Historical initial M4-W08-B02 delivery candidate (2026-10-13):** After correcting the #238–#241 rollback fixture at `a6e7185bcc3cc24eddc1d9fe4ef8fa9b80b56ea5`, push #242/PR #243 passed backend/frontend, 332 unit/242 genuine PostgreSQL integration, Flyway V023, generated jOOQ and architecture. A final bounded acceptance change at `2b25b94f407da63bba0278d7d680d87e4115b402` made the real APPLIED BUY/partial-SELL → V022 → original frozen version GREEN→RED → Trailing Runtime → durable SELL path require `requireSellSignal=true`; a PENDING_EXIT HOLD cannot mark an Edge consumed. [Push #244](https://github.com/ddqqbb/qsp/actions/runs/38327854493) and [PR #245](https://github.com/ddqqbb/qsp/actions/runs/38327858284) passed backend/frontend again with 332/332 Surefire and 242/242 PostgreSQL Failsafe. Local Java 25 pure Runtime 19/19, test compilation, frontend, tracking T01–T12, fixtures 21/21, diff/scope PASS; local Docker/Testcontainers remains ENVIRONMENT_FAILURE, not PASS. Final tracking/report HEAD needs its own dual CI. B02 = COMPLETED_READY_FOR_REVIEW subject to that gate and independent R3 Human Review; W08/M4 IN_PROGRESS. All earlier failed CI and repairs below remain historical.

**M4-W08-B02 CI #238/#239 lifecycle fixture (2026-10-13):** HEAD `314a0d1` passed frontend, pure Runtime and 241/242 PostgreSQL tests; [push #238](https://github.com/ddqqbb/qsp/actions/runs/38327123271) / [PR #239](https://github.com/ddqqbb/qsp/actions/runs/38327128601) backend failed only in the newly added rollback vector because the direct adapter fixture passed a bare UUID as BACKTEST runScope instead of the established `run:<UUID>` scope (`TEST_DEFECT`). This is corrected to the actual Portfolio scope; the intended forced rollback must now be reached and proven. Later #240/#241 at `1fca5a6` include that same fixture defect and cannot be treated as green. The V023 Peak state guard is additionally strengthened to bind every state insert/update to its immutable admitted observation, exact fraction and order. All red history remains visible; fresh CI follows.

**M4-W08-B02 WIP CI #236/#237 diagnosis (2026-10-13):** HEAD `9481016e267ccbcf312dd7938fcef783d28d7115` passed frontend and 18/18 pure Runtime plus PostgreSQL Flyway V023/jOOQ consistency, and 241/242 PostgreSQL integration tests, but [push #236](https://github.com/ddqqbb/qsp/actions/runs/38326728379) and [PR #237](https://github.com/ddqqbb/qsp/actions/runs/38326733896) backend failed because the new database-decrease test expected Spring `DataAccessException` while jOOQ correctly surfaced its own typed `DataAccessException` (`TEST_DEFECT`). The assertion now expects the actual precise jOOQ type; the Peak monotonic guard remains active. Further B02 acceptance assertions were added for same-bar APPLIED epoch, rollback, concurrent claim, PENDING_EXIT, cancellation and proof conflict. The temporary CI artifact upload was removed after generated jOOQ was imported; final PR diff must contain no workflow change. #236/#237 remain failed history, not pass evidence.

**M4-W08-B02 WIP CI #235 diagnosis (2026-10-13):** [Push CI #235](https://github.com/ddqqbb/qsp/actions/runs/38326002793) at `dbbbd66ac98f9cf96aed2c6a5e9ea09a74b21d1e` passed frontend but failed backend. Flyway V023 migrated and 18/18 pure Runtime tests passed; prior migration-count assertions (22 rather than 23) were `TEST_DEFECT` due the new forward migration and are updated with exact count, while two V021/V022-only upgrade tests now target V022 explicitly. The new PostgreSQL Peak INSERT exposed untyped plain-SQL TIMESTAMPTZ binds (`REGRESSION_CAUSED_BY_BATCH`); explicit casts are added. Existing B01 PostgreSQL test exposed a null `peaks` method reference in the B02-compatible adapter (`REGRESSION_CAUSED_BY_BATCH`); optional Peak admission is now a no-op for B01. The CI-generated 85-file jOOQ artifact was downloaded and copied into the generated-source tree without hand editing. #235 remains failed history, never a green gate; fresh HEAD CI is required after repair.

**M4-W08-B02 entry / red-first (2026-10-13):** [Issue #63](https://github.com/ddqqbb/qsp/issues/63) / Human execution authorization bound only B02. Entry main `6292f13dc9378d67e686b9678265f29857aed12f`, CI #233 backend/frontend SUCCESS, B01 Human Post-Merge ACCEPTED; clean dedicated worktree/branch. Before business code/Migration, Source → Invariant → API/DB → Transaction → Test preflight mapped V016 APPLIED and Position/Portfolio locks to an append-only post-V023 per-Position economic epoch; V018 CLOSED first acceptance and aligned Market sequence to ordered Peak observation; old unqualified `highestProfitRate` to typed non-SELL; V021/V022 original C/full P to a Portfolio public Peak port and exact NUMERIC state; B01 Strategy claim and frozen origin Signal to same-transaction Peak admission/Decision and rollback tests. No old APPLIED event is retro-ordered. Initial pure v2 exact-fraction unit test failed as expected before Trailing implementation, then 17/17 and expanded 18/18 passed. Java 25 test compilation passed. Local Docker socket preflight and one current-user retry failed before PostgreSQL (`ENVIRONMENT_FAILURE`); sandbox full unit suite exposed unrelated Mockito attach failures (`ENVIRONMENT_FAILURE`), while focused Runtime passed. [Draft PR #64](https://github.com/ddqqbb/qsp/pull/64) WIP HEAD `dbbbd66ac98f9cf96aed2c6a5e9ea09a74b21d1e` starts CI #235 for real PostgreSQL and generated jOOQ diagnostics. That HEAD/CI is not B02 completion or Human acceptance. Subsequent CI failures and repairs remain append-only below this entry.

**M4-W08-B01 same-PR R1 log (2026-10-13):** [Independent R1](https://github.com/ddqqbb/qsp/pull/62#pullrequestreview-5496816793) held original reviewed HEAD `421868cc80aeb008c5cff0fa984ca027a66764cc` despite historical #221/#222 dual CI. The original Issue #61/branch/PR now includes a real PostgreSQL APPLIED partial-SELL through V022/origin Signal/Runtime/persisted decision, preserved unavailable proof and content-sensitive conflict, and current-member-revision S1/S2 Peak-only replay. Red CI #223–#228 records test fixture and reader faults; code HEAD `57f699ffd180c1c5a8ae883db856b03cbf58bf59` passed push #229 and PR #230 backend/frontend, 329 unit and 241 PostgreSQL integration. Final report/tracking HEAD gates remain before COMPLETED_READY_FOR_REVIEW and independent Human Re-Review. W08/M4 IN_PROGRESS, W07 ACCEPTED, B02 NOT_STARTED; older delivery record below is historical.

**M4-W08-B01 delivery candidate (2026-10-13):** [Issue #61](https://github.com/ddqqbb/qsp/issues/61) B01 is **COMPLETED_READY_FOR_REVIEW** on its dedicated branch after implementation HEAD `9a9caef78acc9ff0f6fb0f508281039b47f90947` passed [push CI #218](https://github.com/ddqqbb/qsp/actions/runs/38316835451) backend-quality/frontend-quality SUCCESS, including PostgreSQL 18.6, Flyway V001–V022, jOOQ and 329/329 unit plus 240/240 integration tests. Final documentation HEAD push/PR dual CI and independent Human Review remain separate gates; the earlier B01 IN_PROGRESS entry below is historical. W07 = ACCEPTED, M4/W08 = IN_PROGRESS, B02 = NOT_STARTED; no B01/W08/M4 ACCEPTED, merge, production issuer or W09 authority.


**M4-W08-B01 entry (2026-10-13):** Human [Issue #61 execution authorization](https://github.com/ddqqbb/qsp/issues/61#issuecomment-6133149840) starts only B01 from verified main `0809eb7d369423b3784fa6dc430313c964ef4ba2` / CI #210 dual SUCCESS, after Issue #57/#59 Post-Merge ACCEPTED. Canonical INDEX v1.4 / 05F v1.3 / 15G v1.4. B01 is IN_PROGRESS in its dedicated branch; W08/M4 IN_PROGRESS, W07 ACCEPTED, B02 NOT_STARTED. The Issue #59 task and previous status blocks below are historical as of their dates; no B01/W08/M4 ACCEPTED or production authority is implied.

**Current authority update — SPEC-M4-W08-INDEX-01 / Issue #59 (2026-10-13):** [Issue #57 Post-Merge ACCEPTED](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6132337554) and [PR #58 Post-Merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/58#issuecomment-6132334140) follow independent Re-Review PASS, manual merge at exact main `c29959c0a1651ec658a7d2b87c61cffc1f229f54`, and [main push CI #207](https://github.com/ddqqbb/qsp/actions/runs/38305907759) backend-quality/frontend-quality SUCCESS. Issue #57 is CLOSED/COMPLETED; 05F v1.3 and 15G v1.4 are accepted source documents. [Issue #59](https://github.com/ddqqbb/qsp/issues/59) authorizes only the separate eight-file INDEX v1.4 navigation candidate. Entry state: this task IN_PROGRESS and INDEX v1.3 remains current. After local documentation verification, delivery state: COMPLETED_READY_FOR_REVIEW with INDEX v1.3 still current; exact new PR HEAD CI and independent Human Review are separate gates; only independent Human Review, explicit merge approval/manual merge, fresh exact-main dual-green CI and Human Post-Merge ACCEPTED may activate INDEX v1.4. M4-W07 = ACCEPTED, M4 = IN_PROGRESS, W08-B01/B02 = NOT_STARTED. Earlier R1 HOLD, R2 REWORK_REQUIRED, reviewed heads, old CI and older "Latest"/"Current" paragraphs below are dated history, preserved without reinterpretation. No production issuer, READY, W09 or Live authority follows from this documentation task. This is a SPEC navigation task, not W08-B01/B02 implementation or a new W07 acceptance.

**Latest SPEC-M4-W08-ENTRY-01 Rework 2 gate (2026-10-13):** [Independent R2 review](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495597408) returned **REWORK_REQUIRED / NOT PASS** on immutable Rework 1 HEAD `5f60f16ac87f7d5f3c8fbe6b3ddbfcf75d35b934`, despite [PR CI #204](https://github.com/ddqqbb/qsp/actions/runs/38302247658) backend/frontend SUCCESS. R2-01 requires granular V022 UNAVAILABLE cause precedence; R2-02 requires semantic event/Edge consumption identity separate from snapshot/source proof. Rework 2 changes are confined to those two textual corrections on original Issue #57 / branch / PR #58; C1–C5 Human direction stands. Earlier R1 HOLD, R2 reviewed HEAD and both old CI histories remain immutable. Candidate is **NOT CANONICAL / PENDING INDEPENDENT HUMAN RE-REVIEW**; W07 = ACCEPTED, M4 = IN_PROGRESS, W08-B01/B02 = NOT_STARTED. No business code, source issuer, READY, W09 or Live authority. The older "Latest" paragraphs below retain their as-of history.

**Latest SPEC-M4-W08-ENTRY-01 Rework 1 authority (2026-10-13):** [Issue #57 Human Direction](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6131623793) approved C1=A, C2=A, C3=A with exact qualified Peak protocol, C4=A and C5=A **for candidate SPEC rework only** on original [PR #58](https://github.com/ddqqbb/qsp/pull/58#issuecomment-6131628550). Original PR HEAD `87eaf669dea811a039777842a23c56c809ce4bfd`, independent [R1 HOLD](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495350286) and exact-head CI #202 backend/frontend SUCCESS remain immutable history, not PASS for rework. This branch updates only the two Issue #57 candidate formal files and the decision report; candidate is **NOT CANONICAL / PENDING INDEPENDENT HUMAN RE-REVIEW**. INDEX v1.3 still selects 05F v1.2/15G v1.3. W07 = Human Post-Merge ACCEPTED at main `83f5f55e10b710fc6936248bf8b9d130e2242113`/main CI #200 dual green; M4 = IN_PROGRESS; W08-B01/B02 = NOT_STARTED. No business code, migration, production issuer, W09 or Live authority. Existing fee/run/quote, Market N=4096, historical ledger, per-SELL UNPROVEN_LEGACY, G2 and M3-PORTFOLIO-01/M4-CAPACITY-01 limits remain open/fail closed. New-HEAD verification and Human Re-Review are separate gates; prior "Latest"/"Current" paragraphs below remain dated history.


**Latest verified authority (2026-10-12; Issue #57 SPEC branch):** [PR #54 Human Post-Merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/54#issuecomment-6130356605) establishes M4-W07 = **ACCEPTED** on actual merge/main `83f5f55e10b710fc6936248bf8b9d130e2242113`; [main push CI #200](https://github.com/ddqqbb/qsp/actions/runs/38291478417) backend-quality and frontend-quality both SUCCESS at that SHA. Original HOLD/R1/R2 and Q0 history below remains unchanged. M4 = **IN_PROGRESS**; M4-W08 business implementation = **NOT_STARTED**. [Issue #57](https://github.com/ddqqbb/qsp/issues/57) authorizes only `SPEC-M4-W08-ENTRY-01` candidate contract work on its dedicated branch. Candidate QSP-05F v1.3 / QSP-15G v1.4 are **NOT CANONICAL / HUMAN_DIRECTION_REQUIRED**; INDEX v1.3 still selects v1.2/v1.3. C1–C5 direction and independent Human Review are pending on the same Issue/PR; no B01/B02 or production source issuer is authorized. See [decision report](SPEC-M4-W08-ENTRY-01-COMPLETION-AND-DECISION-REPORT.md). Production fee/run/quote, Market N=4096, historical ledger, per-SELL UNPROVEN_LEGACY, G2, M3-PORTFOLIO-01 and M4-CAPACITY-01 remain fail-closed/open. Earlier "Current" snapshots below are historical as of their own dates.


M4-W07 closure branch refresh (2026-10-12): M4-W07-Q0-FIX-01 Human Post-Merge ACCEPTED (2026-10-10): [Issue #55](https://github.com/ddqqbb/qsp/issues/55) CLOSED/COMPLETED; [PR #56](https://github.com/ddqqbb/qsp/pull/56) MERGED after R1 REWORK_REQUIRED at `9ab41c25ed8629878b39c9b8e052668fb0ff37b1`, real PostgreSQL red-first repair, and [Human Re-Review PASS](https://github.com/ddqqbb/qsp/pull/56#pullrequestreview-5480229871) at `539f1ea5711f341fb180c8fcfaaa54754f86cf5d`. Actual merge/live main `88b3f04e9126b895ff5d6e46e0a710f9b9930f30` passed [main CI #197/run 38075024080](https://github.com/ddqqbb/qsp/actions/runs/38075024080) backend-quality/frontend-quality SUCCESS; [Post-Merge Human acceptance](https://github.com/ddqqbb/qsp/pull/56#issuecomment-6100780977) applies to Q0 only. Original PR #54 HOLD/review and initial SPEC_GAP label remain historical; Human reclassified it IMPLEMENTATION_GAP and authorized this documentation-only Work Unit re-review. W07 awaits independent Exit Review, M4 IN_PROGRESS and W08 NOT_STARTED. Verified original PR #54 HEAD `ade7906cab3000aec8fb10291887e2b2d5697c7d` and original HOLD review 5479895548; safely merged verified origin/main without reset/rebase/force and manually reconciled five tracking conflicts. New PostgreSQL/full backend/frontend/tracking and exact-head CI evidence follow in W07 Completion Report and PR #54.

M4-W07 closure verification (2026-10-10): scripts/check-toolchain.sh all initially could not access Docker in the restricted sandbox (ENVIRONMENT_FAILURE before Maven); one current-user rerun PASS. Focused PostgreSQL W07 regressions 85/85 PASS (/tmp/qsp-w07-closure-targeted.log). Fresh scripts/verify-backend-clean.sh PASS Surefire 322/322 + Failsafe 235/235, PostgreSQL 18.6/Flyway V001–V021/jOOQ/Architecture/Modulith/dependency gate (/tmp/qsp-w07-closure-backend-clean.log). Full scripts/verify-frontend.sh PASS (/tmp/qsp-w07-closure-frontend.log). Tracking T01–T12 PASS; restricted fixture child process failed (ENVIRONMENT_FAILURE). New formal section citations in governed tracking prose then made the minimal copied fixture set fail 5/21 (TEST_DEFECT in new tracking prose); exact citations remain in the Completion Report, concise tracking prose avoids unavailable fixture references, and final current-user rerun PASS 21/21 without fixture edits. Final diff check follows report/tracking edits. These green suites do not cure the newly identified full-Position rate Q0 gap; W07 remains BLOCKED / SPEC_GAP pending Human Direction.

M4-W07 Work Unit closure review (2026-10-10): [Human authorization](https://github.com/ddqqbb/qsp/pull/53#issuecomment-6099583412) approved exactly seven document/tracking paths and branch m4-w07-closure-review from accepted main adbedc6f7a6037d2a15a710478ff5762ca74a8c4. The clean single worktree was inspected; origin/main and local main were safely fast-forwarded without reset/clean or user-file overwrite. B01–B05 PRs #43/#47/#49/#51/#53 MERGED, Issues #42/#46/#48/#50/#52 CLOSED/COMPLETED and each Human Post-Merge ACCEPTED. B05 final source HEAD 8263ca6f24c69622f172c0bbf35fd944b574fff5 passed Human Re-Review after original R1 at 64311e00c5eb52e91a385b895086f6463afc5483 and real PostgreSQL APPLIED-Fill proof. Actual PR #53 merge/live main SHA adbedc6f7a6037d2a15a710478ff5762ca74a8c4 passed fresh push CI #190/run 38065711889 with backend-quality/frontend-quality SUCCESS. M4-W07-COMPLETION-REPORT.md maps canonical requirements to code, PostgreSQL tests and accepted limits but found one Q0 coverage gap: full-Position NetProfitRate under accepted full-Position return requirement has no authoritative output/test, although per-SELL and unrealized rates exist. W07 is BLOCKED / SPEC_GAP pending Human Direction, not READY/ACCEPTED; M4 IN_PROGRESS. B03 N=4096, absent production fee/run/quote issuers, historical ledger unavailable, UNPROVEN_LEGACY and G2 plus M3-PORTFOLIO-01/M4-CAPACITY-01 remain OPEN. Prior R1/R2/red/failed CI records below remain unchanged.
M4-W07-Q0-FIX-01 / PR #56 Human R1 Rework 1 (2026-10-10): [Review 5480118814](https://github.com/ddqqbb/qsp/pull/56#pullrequestreview-5480118814) rejected immutable `9ab41c25ed8629878b39c9b8e052668fb0ff37b1` despite push #193/run 38070925874 and PR #194/run 38070983024 exact-head backend/frontend dual green. Real PostgreSQL red-first: CLOSED cost 80/realized 10 expected FULL_ACTUAL_CLOSED but was UNAVAILABLE; unrelated qualified OPEN expected CURRENT_ESTIMATED_FULL_POSITION but was UNAVAILABLE solely due to global UNPROVEN_LEGACY. Initial multi-Position released-cost fixture exceeded remaining cost (TEST_DEFECT), corrected before target red assertion. Same-PR two-method source repair removes only global audit veto, keeps V021 audit flag and actual Trading/source proof gates. Focused PostgreSQL including genuine V016 legacy migration and V021/V022/jOOQ 46/46 PASS; clean backend 322/322 + 240/240, frontend, tracking T01–T12, fixtures 21/21 and diff check PASS. Exact new-head CI and Human Re-Review remain gates. PR #54 OPEN/HOLD, W07 BLOCKED / IMPLEMENTATION_GAP, no next Work Unit.

M4-W07-Q0-FIX-01 implementation (2026-10-10): Human [Issue #55](https://github.com/ddqqbb/qsp/issues/55) and [Direction 6099823212](https://github.com/ddqqbb/qsp/pull/54#issuecomment-6099823212) approve the separate Q0 IMPLEMENTATION_GAP correction, preserving original PR #54 OPEN/HOLD at ade7906cab3000aec8fb10291887e2b2d5697c7d and its initial SPEC_GAP wording. Entry exact main adbedc6f7a6037d2a15a710478ff5762ca74a8c4 / CI #190 backend/frontend SUCCESS; B01–B05 Post-Merge ACCEPTED. Real PostgreSQL red-first test initially had a Java test-expression type error (TEST_DEFECT), corrected to produce 1/1 intended assertion failure: missing complete Position rate on the genuine APPLIED partial-SELL READY path. V022 stores separate immutable typed actual/estimated/unavailable full-Position rate evidence in the same valuation transaction, without changing V021 JSON/hash. Focused PostgreSQL Fill/valuation/migration suite then passed 42/42, including actual CLOSED profit/loss/zero, estimated 21.82/50.10, unavailable reasons, old V021 read/restart/hash, idempotence/conflict/rollback/trigger. Completion report and full verification evidence follow; no W06/B02/B03/B04 authority or W08 change. Correction remains at most COMPLETED_READY_FOR_REVIEW; W07 BLOCKED / IMPLEMENTATION_GAP pending Human gates.

M4-W07-Q0-FIX-01 final persistence review (2026-10-10): QSP-05F v1.2 §149 requires PostgreSQL unrestricted NUMERIC for the rate, so V022 was expanded before commit with one immutable amount row per Position (cost, complete net profit and rate), verified against JSON/hash on restart. The in-flight second full backend attempt was intentionally stopped when this omission was found; its partial log is not a green verification. jOOQ was regenerated from the final schema and final-schema focused PostgreSQL 42/42 passed with explicit JVM memory caps. The prior pre-NUMERIC clean backend 322/322 + 238/238 pass is retained as historical only; final clean L3 rerun is required for delivery.

M4-W07-Q0-FIX-01 final local gates (2026-10-10): Final V022 NUMERIC schema and source passed clean backend Surefire 322/322, Failsafe 238/238 in `/tmp/qsp-issue55-backend-numeric-final.log`, including PostgreSQL 18.6/Flyway V001–V022, regenerated jOOQ consistency, Architecture/Modulith and dependency evidence. Final frontend PASS in `/tmp/qsp-issue55-frontend-final.log`; tracking T01–T12 and 21/21 fixtures PASS, diff check PASS. The earlier interrupted clean attempt remains historical and is not treated as evidence. One Issue #55 PR and exact HEAD CI/Human Review are still pending; M4-W07 remains BLOCKED / IMPLEMENTATION_GAP.

M4-W07-B05 PR #53 Human R1 Rework 1 (2026-10-10): [Review 5479514812](https://github.com/ddqqbb/qsp/pull/53#pullrequestreview-5479514812) found missing real APPLIED Fill-to-B05 READY acceptance evidence at reviewed HEAD `64311e00c5eb52e91a385b895086f6463afc5483` despite CI #187/run 38059443248 backend/frontend SUCCESS. Existing synthetic READY tests retained; new `FillFinancialApplicationIT.appliedFillAndTerminalExitProduceRealTradingEvidenceAndB05Ready` uses genuine PostgreSQL W06 BUY/partial SELL application, settlement and V017 audit, real Trading store/port, historical aligned B03 CLOSED and fixed independent test-only B04/run/quote attestation. Pre-terminal real Trading facts keep B05 non-READY/Equity null while preserving proven realized; terminal exit yields three READY layers and exact `1021.82` Equity, with V021 restart evidence and no extra settlement. Initial `/tmp/qsp-b05-r1-red-first.log`, expanded `/tmp/qsp-b05-r1-e2e-final.log` and final `/tmp/qsp-b05-r1-e2e-fixed-proofs.log` all PASS: no source defect or red-first business repair needed. Final clean backend Surefire 322/322 + Failsafe 235/235, frontend, jOOQ, tracking T01–T12 and fixtures 21/21 PASS; exact new-head CI and Human Re-Review remain. The initial future-relative Market test candle was replaced by a past UTC-day candle, and dynamic test run/quote replies were replaced by fixed pre-attested identities before final verification. Prior B04/B03 and B05 original failures remain below. Same PR only, B05 at most COMPLETED_READY_FOR_REVIEW.

M4-W07-B05 local delivery (2026-10-10): Issue #52 final-source targeted PostgreSQL/V021/math/Modulith PASS (`/tmp/qsp-b05-targeted-final.log`); clean backend Surefire 322/322 and Failsafe 234/234 PASS (`/tmp/qsp-b05-backend-delivery.log`), PostgreSQL 18.6, Flyway V001–V021, regenerated jOOQ, Architecture/Modulith/dependency gate. Frontend lint/typecheck/Vitest/Node/build/dist PASS (`/tmp/qsp-b05-frontend.log`); tracking T01–T12, fixtures 21/21 and diff check PASS. Earlier B05 initial architecture cycle (`REGRESSION_CAUSED_BY_BATCH`), experimental unaligned Market fixture (`TEST_DEFECT`) and overlapping test compilation (`TOOLING_ENVIRONMENT_FAILURE`) are retained in the Completion Report; final frozen-source rerun is green. B05 = COMPLETED_READY_FOR_REVIEW pending exact PR HEAD CI and independent Human Review; W07/M4 IN_PROGRESS, no next unit.

M4-W07-B05 entry (2026-10-10): Human-approved [Issue #52](https://github.com/ddqqbb/qsp/issues/52) is the only active Batch on `m4-w07-b05-issue-52`. B04 PR #51 original R1 at `c23738694c30401983ff22a23d5b275e25cf6245` had CI #182 backend/frontend SUCCESS yet Human REWORK_REQUIRED; PostgreSQL red-first cross-snapshot/stale original withdrawal cases failed 2/2, followed by same-PR V020 source-binding repair, 45/45 targeted and clean backend 320/320 + 220/220, frontend/tracking/fixtures green. [Human Re-Review PASS](https://github.com/ddqqbb/qsp/pull/51#pullrequestreview-5479054744) at `27501af82f98bccdcb21563fbaaf7b8766b161f8`, PR #51 MERGED, Issue #50 CLOSED/COMPLETED, [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/51#issuecomment-6097915166). Exact main `b2ca70f30ab22897d6e77feecb8bad5c9a99f53e`, CI #185/run 38054805989 backend/frontend SUCCESS. Clean local main fast-forwarded; worktree/user changes protected. W06/B01/B02/B03/B04 ACCEPTED, B05 COMPLETED_READY_FOR_REVIEW pending exact PR-head CI and Human Review, W07/M4 IN_PROGRESS. Earlier R1/R2/Human Direction and failed CI histories remain below; no W08/W09/M5/Live work.

M4-W07-B04 / PR #51 Human R1 Rework 1 (2026-10-10): [Human review 5478961437](https://github.com/ddqqbb/qsp/pull/51#pullrequestreview-5478961437) returned REWORK_REQUIRED at `c23738694c30401983ff22a23d5b275e25cf6245`; CI #182/run 38051702236 dual green is retained as historical evidence. Real PostgreSQL regression-first run `/tmp/qsp-b04-r1-red.log` failed 2/2 as expected: source authority A could revoke target B, and same-ID stale source/proof could revoke its persisted target. Same Issue/branch/PR repair checks target identity, issuer, sourceFactId, original issuance proof and hash across typed proof, independent authority and locked persisted original; V020 enforces new withdrawal binding and uniqueness, while legacy V019 rows remain unproven. R1 tests include valid/idempotent withdrawal, concurrency, rollback, historical asOf, independently approved zero versus missing rate, and prospective fee versus actual APPLIED Fill realized PnL. Final verification/new-head CI below or on PR; B04 remains at most COMPLETED_READY_FOR_REVIEW, B05 NOT_STARTED.

B04 R1 final local verification (2026-10-10): genuine PostgreSQL targeted 45/45 (`/tmp/qsp-b04-r1-targeted-final2.log`), final clean backend Surefire 320/320 and Failsafe 220/220 (`/tmp/qsp-b04-r1-backend-clean-final.log`), V001–V020/Flyway/jOOQ/Market/Architecture/Modulith/dependency gate PASS; frontend PASS (`/tmp/qsp-b04-r1-frontend.log`); tracking T01–T12 and fixtures 21/21 PASS (`/tmp/qsp-b04-r1-tracking-fixtures-final.log`); diff check PASS. Restricted Node child spawn initially returned EPERM (ENVIRONMENT_FAILURE), then one approved current-user rerun passed without changing tests. Exact new PR-head dual-green CI and Human Re-Review remain pending; B05 NOT_STARTED.

M4-W07-B04 entry (2026-10-10): Human-approved Issue #50, dedicated `m4-w07-b04-issue-50` from clean main `0f59c0f80fe99d413133585c23aad8268f443cf2`. B03 [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/49#issuecomment-6097179909), PR #49 MERGED, Issue #48 CLOSED/COMPLETED, main CI #180/run 38049493916 backend/frontend SUCCESS. R1 internal gap/older conflict, R2 unbounded history, N=4096 Human Direction and earlier CI/failure history remain below. W06/B01/B02/B03 ACCEPTED; W07/M4 IN_PROGRESS; B04 at most COMPLETED_READY_FOR_REVIEW; B05 NOT_STARTED. V019 Portfolio frozen prospective fee facts, exact BigDecimal quote math and test-only independently pre-attested fixture are the bounded implementation. No production run-frozen issuer/provider exists, so production returns PENDING_EXIT_FEE_ESTIMATE; no B05 valuation or accepted financial economics changed.

B04 verification (2026-10-10): initial targeted PostgreSQL run exposed source nanoseconds lost by PostgreSQL microsecond storage (REGRESSION_CAUSED_BY_BATCH) and new test-only SQL timestamp binding/jOOQ fetch overload (TEST_DEFECT). Corrected by rejecting sub-microsecond source times and fixing fixture bindings. A subsequent targeted test compilation error from a missing migration-test `throws` was TEST_DEFECT; corrected. Final targeted ExitFeeSnapshotRepositoryIT, ExitFeeSnapshotMigrationIT and JooqGenerationIT **14/14 PASS** (`/tmp/qsp-b04-targeted4.log`). Clean backend Surefire **320/320** + Failsafe **212/212**, zero failures/errors/skips, PostgreSQL 18.6/V019, V018→V019, jOOQ, Market, Architecture/Modulith and dependency gate PASS (`/tmp/qsp-b04-backend-clean.log`). Frontend lint/format/typecheck/Vitest/Node/build/dist PASS (`/tmp/qsp-b04-frontend.log`). Tracking T01–T12 and fixtures **21/21** PASS (`/tmp/qsp-b04-tracking-fixtures.log`); diff check PASS. Restricted Docker preflight ENVIRONMENT_FAILURE was followed by one current-user PASS. Exact PR-head CI and Human Review still gate acceptance. B05 NOT_STARTED.

M4-W07-B03 Human Direction / same-PR R2 rework (2026-10-10): [PR #49 comment 6096928454](https://github.com/ddqqbb/qsp/pull/49#issuecomment-6096928454) approved `SPEC-M4-W07-B03-BOUND-01` Option 2 at blocked HEAD `9f2d6f15e2c81abc783452fc2c2b5bce12c432a0`: fixed N=4096 per canonical symbol/interval/asOf, deterministic `open_time ASC, id ASC` raw relevant CLOSED N+1=4097 limit before candidate/LAG/conflict/no-candidate reasoning; 4097th fact means `UNAVAILABLE / HISTORY_WINDOW_LIMIT_EXCEEDED`. Full-known-history R1 gap/conflict/legacy/first-acceptance/commit proof remains for <=4096, with late facts excluded by asOf. No checkpoint, recent-suffix qualification or cap rotation. PostgreSQL first targeted run found `REGRESSION_CAUSED_BY_BATCH`: a legacy row with unknown first acceptance and later commit was incorrectly excluded, changing `UNPROVEN_HISTORY` to `NO_ELIGIBLE_CLOSED`; predicate repaired to keep legacy as fail-closed blocker, then real PostgreSQL Market/migration/jOOQ suite 32/32 PASS (`/tmp/qsp-b03-bound-targeted.log`). Tests include 4095/4096 QUALIFIED, 4097 overflow, early gap/conflict, unknown source/no candidate and overflow, uncommitted row, repeated/re-instantiated read, late backfill/post-asOf conflict, and EXPLAIN raw Limit before WindowAgg. V018/formal specs/finance/old Market API unchanged. Continuous 1m/15m 4096 facts span ~2.84/~42.67 days; B05 must propagate UNAVAILABLE. Original R1/R2 immutable HEADs, red-first proof, failed #171, green #170/#172–#177 remain in prior entries; #176/#177 do not repair R2. Final clean backend Surefire 320/320 + Failsafe 199/199 PASS (`/tmp/qsp-b03-bound-backend-clean-final.log`); frontend PASS (`/tmp/qsp-b03-bound-frontend.log`); tracking T01–T12 and fixtures 21/21 PASS after restricted child-process ENVIRONMENT_FAILURE/current-user rerun (`/tmp/qsp-b03-bound-fixtures.log`); diff check PASS. New HEAD CI/Human Re-Review still required; B03 COMPLETED_READY_FOR_REVIEW, B04/B05 NOT_STARTED.

## M4-W07-B03 — Human Re-Review R2 / SPEC-M4-W07-B03-BOUND-01 (Issue #48 / PR #49)

2026-10-10. [Human Re-Review 5478695820](https://github.com/ddqqbb/qsp/pull/49#pullrequestreview-5478695820) returned REWORK_REQUIRED on immutable `bb75c0a9d92323a01b37616a6112476ed91c4220`; [push #174](https://github.com/ddqqbb/qsp/actions/runs/38045970957) and [PR #175](https://github.com/ddqqbb/qsp/actions/runs/38045973569) each had backend/frontend SUCCESS. Reviewer explicitly accepted the R1 internal-gap and prior-conflict fix. New R2: `JooqMarketValuationPriceRepository.history` filters only `close_time <= asOf`, with no lower bound or row limit, so a growing 1m feed forces repeated all-history assessment and violates QSP-03D §48. This is a static query-contract failure, not a measured production latency claim. Initial #171 backend fixture failure, corrected #172/#173 green, R1 red-first regression and #174/#175 green remain historical.

SPEC_GAP: QSP-05F v1.2 §152 requires no applicable historical gap/conflict; Issue #48 Scope B/C requires fail-closed asOf proof; QSP-03D §48 requires bounded historical reads. Existing V003/V018 only record immutable CLOSED facts, first acceptance and conflicts, with no persisted prefix/segment continuity checkpoint or authorized historical assessment start. QSP-03E §27–28 controls Recovery resource bounds/Indicator warm-up, not the valuation quality scope. A fixed suffix lookback could hide older applicable gaps/conflicts. A finite row cap with overflow UNAVAILABLE preserves correctness and query bounds but ultimately makes an otherwise continuous long-lived symbol unavailable, so it is not a durable B03 completion. A rolling checkpoint that keeps qualification available defines new Market quality authority: its starting evidence, invalidation on late/backfilled facts and conflicts, asOf issue/commit visibility, transaction atomicity and legacy boundary need Human Direction. Recommended path: approve an explicit, versioned/immutable asOf continuity checkpoint and a bounded tail read in a separately reviewable Market evidence amendment; retain fail-closed for missing/ambiguous checkpoint and pre-V018 history. Alternative: Human explicitly accepts a resource cap that returns UNAVAILABLE on overflow, with its availability limit documented. No code, V018, accepted specs or R1 tests were changed in this SPEC_GAP record; affected implementation is stopped, same Issue/branch/PR remain open, B03 BLOCKED and B04/B05 NOT_STARTED.

Verification of unchanged Market implementation and this SPEC_GAP record: real PostgreSQL Market/V017→V018 targeted 24/24 PASS (`/tmp/qsp-b03-r2-spec-gap-focused.log`); clean backend Surefire 320/320 plus Failsafe 192/192 PASS (`/tmp/qsp-b03-r2-spec-gap-backend-clean.log`) with PostgreSQL 18.6, Flyway V018, generated jOOQ consistency, architecture/Modulith and Market regressions; frontend lint/typecheck/Vitest/Node/build/dist PASS (`/tmp/qsp-b03-r2-spec-gap-frontend.log`); tracking T01–T12 PASS and diff check PASS. Restricted Docker preflight was ENVIRONMENT_FAILURE before Maven; one current-user rerun PASS. First current-user tracking fixtures were 16/21 because the test fixture omitted canonical QSP-03D now cited in governed status/risk text (`TEST_DEFECT`, T09 false failure); adding that formal file to fixture setup preserved all assertions and rerun 21/21 PASS (`/tmp/qsp-b03-r2-spec-gap-fixtures-final.log`). No growing-history positive test or R2 fix is claimed: its semantics are the pending Human decision.

## M4-W07-B03 — Human Review Rework 1 (Issue #48 / PR #49)

2026-10-10. [Human R1 review 5478615476](https://github.com/ddqqbb/qsp/pull/49#pullrequestreview-5478615476) returned REWORK_REQUIRED on immutable `bd91fdbc85b40aeb685b2c4e782cf3a24006adb8`: only the latest candidate's age and conflict were checked, allowing a known earlier internal gap or CLOSED conflict to be ignored. Original CI #171 backend fixture red, and corrected #172/#173 backend/frontend dual green at that reviewed HEAD, remain historical; CI did not prove this missing behavior. Same Issue #48, branch `m4-w07-b03-issue-48` and PR #49 only. Restricted Docker preflight failed before Maven (`ENVIRONMENT_FAILURE`); one current-user rerun passed. Red-first genuine PostgreSQL test with certified committed 1m rows at 10:00 and 10:02, no 10:01, and asOf 10:03 failed as intended: expected `GAP_OR_STALE_BOUNDARY`, actual `NONE` / QUALIFIED (`/tmp/qsp-b03-r1-red.log`, confirmed reviewed-head defect).

Rework: the Market query now forms one PostgreSQL-statement assessment window from the earliest asOf-visible persisted CLOSED fact for the symbol/interval through the requested market-close boundary, including the newest eligible candidate. It checks each consecutive openTime against the fixed interval, alignment and close ordering, legacy first-acceptance evidence, retained commit timestamps, source and every window row's committed conflict. Rows first accepted or committed after asOf cannot repair an old gap; conflict observed/committed later cannot alter the old view. The candidate still has the two temporal gates and next expected-close boundary. This finite known-fact window does not certify unobserved history before its anchor or pre-V018 attempted conflicts; legacy uncertified and missing commit evidence fail closed. No current MarketReadiness projection, recovery orchestration, financial code, V001–V017 or formal specs were changed. Final targeted real PostgreSQL `MarketKlineRepositoryIT` and V017→V018 `MarketClosedEvidenceMigrationIT` 24/24 PASS (`/tmp/qsp-b03-r1-focused-final.log`), including contiguous positive, prior committed conflict, late backfill, later conflict old-asOf stability and same-symbol legacy history. Final clean backend Surefire 320/320 plus Failsafe 192/192 PASS (`/tmp/qsp-b03-r1-backend-clean-final.log`), PostgreSQL 18.6/Flyway V018/jOOQ generation consistency/architecture/Modulith/dependency gate. Frontend lint/typecheck/Vitest/Node/build/dist PASS (`/tmp/qsp-b03-r1-frontend.log`). Tracking T01–T12 PASS; restricted tracking fixtures failed on child-process access (`ENVIRONMENT_FAILURE`), one current-user rerun 21/21 PASS (`/tmp/qsp-b03-r1-tracking-fixtures-current-user.log`); diff check PASS. Fresh exact-head CI and Human Re-Review follow push.

## M4-W07-B03 — Issue #48 Market asOf / first-accepted CLOSED evidence

2026-10-10 entry: Independently verified M4-W06/B01 Human ACCEPTED and [B02 post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/47#issuecomment-6087193937). PR #47 original R1 REWORK_REQUIRED at `b86c34a9cdede70ab08e548cd27a088bd86df6b0` despite #165/#166 dual green; same PR repair at `c4a2fa3abdd888311f2b0848d6ce18ac81b39b52` received Human Re-Review PASS, #167/#168 dual green, manual merge, Issue #46 CLOSED/COMPLETED. Main `70ca5a14a4cc6250fccd01ba06875146cea38522`, CI #169/run 37975504580 backend/frontend SUCCESS. Clean local main fast-forwarded and `m4-w07-b03-issue-48` created. Canonical INDEX v1.3/05F v1.2/15G v1.3. No prior user changes were overwritten.

Implementation: V018 preserves legacy CLOSED without first-close certification; a PostgreSQL trigger stamps the first INSERT CLOSED or OPEN→CLOSED only and rejects direct UPDATE/DELETE of any CLOSED fact. A separate immutable per-key conflict record is written for committed conflicting CLOSED ingestion. `market.api` exposes an explicit UTC asOf request with typed qualified/unavailable result and exact price/natural identity/source/first-accepted/commit boundaries, backed by Market application port and jOOQ adapter. PostgreSQL commit timestamps gate historical visibility; disabled or missing metadata fails closed. The candidate must be CLOSED, accepted and committed by asOf, market close no later than asOf, supported source, no applicable unproven later row or conflict, and within the next expected interval boundary. Existing latestClosed/cursor reads remain unchanged. No B04/B05/Portfolio or financial changes.

Verification history: initial restricted Docker preflight failed before Maven (ENVIRONMENT_FAILURE); one current-user preflight passed. Initial jOOQ generation failed because code referenced its not-yet-generated table, then due old migration-count assertions (REGRESSION_CAUSED_BY_BATCH / TEST_DEFECT), repaired and regenerated. Initial focused query tests exposed raw SQL timestamptz bind types (REGRESSION_CAUSED_BY_BATCH), corrected with explicit casts. First clean backend failed three stale migration-history assertions and three preexisting strategy TEST-source fixtures blocked by an unnecessary new source constraint (REGRESSION_CAUSED_BY_BATCH); assertions updated to 18 and the constraint removed, preserving existing fixture behavior while public valuation still rejects unknown sources. A new same-asOf test first expected a gap after adding the next CLOSED candle (TEST_DEFECT); the gap assertion now precedes that insert. Focused PostgreSQL 21/21 PASS; final clean backend Surefire 320/320 and Failsafe 189/189 PASS, zero failures/errors/skips; Flyway V018, jOOQ, architecture/Modulith and dependency gate PASS. Frontend lint/typecheck/Vitest/build/dist PASS. Tracking T01–T12 PASS; restricted fixture child process failed (ENVIRONMENT_FAILURE), one current-user rerun 21/21 PASS. Exact PR-head CI is verified on the Issue-linked PR before handoff. No tests skipped or weakened to obtain green.

First pushed HEAD `c3bd1d8ce4d1fe47489252df75526bdcc50ac3f5`: push CI #170/run 38042092399 completed backend/frontend SUCCESS, but PR CI #171/run 38042122930 failed backend Surefire 320 tests with one `BinanceRestHistoryGatewayTest.sendsOneBoundedPublicPageAndPreservesFacts` TIMEOUT; frontend succeeded. The positive local HTTP fixture had a 250ms request deadline and failed under CI scheduling; this is FLAKY_TEST / test fixture timing, unrelated to V018/query semantics. Same Issue #48 branch/PR #49 repair gives ordinary local fixture requests 2s while the dedicated TIMEOUT test explicitly uses 100ms and still asserts TIMEOUT. Targeted REST tests 11/11 PASS; repaired clean backend Surefire 320/320 plus Failsafe 189/189 PASS, zero failures/errors/skips (`/tmp/qsp-issue48-backend-clean-r1.log`). Prior red CI remains historical; new exact-head dual-green CI is required before handoff, not inferred from #170.

## M4-W07-B02 — Issue #46 / PR #47 Human Review Rework 1

2026-10-09. Human [review 5473771867](https://github.com/ddqqbb/qsp/pull/47#pullrequestreview-5473771867) returned REWORK_REQUIRED (R3 financial-integrity blocker) on immutable original HEAD `b86c34a9cdede70ab08e548cd27a088bd86df6b0`. Push CI #165/run 37970434689 and PR CI #166/run 37970838955 each had backend-quality/frontend-quality SUCCESS; these gates remain historical and did not cover R1. Root cause: V017 deferred integrity validated final arithmetic and APPLIED state but did not verify that allocation/TradeRecord inserts preceded the Fill's original APPLIED transition; read-only STATUS then trusted pair presence and could falsely classify old history as PROVEN. No production falsification was claimed. Same Issue #46, branch `m4-w07-b02-issue-46` and PR #47 only.

Regression-first PostgreSQL 18.6 proof on original source: a genuine V016 APPLIED SELL with valid direct fee and Position EXIT was migrated to V017; a post-migration, self-consistent allocation plus TradeRecord with fabricated before/after snapshots committed successfully. The added rejection assertion failed 1/1 (`/tmp/qsp-pr47-r1-red.log`, PRE_EXISTING_FAILURE confirming Human R1). Bounded V017 repair adds BEFORE INSERT row-locking origin guards to both audit tables: an existing APPLIED application (or missing application) rejects, while the original new-SELL path inserts x/t under a non-APPLIED application and transitions to APPLIED before commit; deferred guards still enforce complete identity/economics. V016 already makes APPLIED applications immutable, so a grandfathered row cannot be moved back to pending. No V001–V016 or financial calculation changed. The corrected migration test verifies rejected forgery, empty audit tables, old Position/Portfolio capital/cost/PnL/revisions unchanged, old coverage `2=0+2` and no old byFill; a newer same-scope atomic SELL yields mixed `3=1+2`, with old identities still unproven and fresh byFill present after a new query instance. Existing real W06 PostgreSQL tests cover fresh partial/full SELL, 100 same-Fill retries, distinct-Fill concurrency, rollback and immutable direct-write checks. Targeted legacy/W06 24/24 and rate+legacy/W06 26/26 PASS; `scripts/generate-jooq.sh` PASS with no generated-file changes. Final clean `scripts/verify-backend-clean.sh` PASS: Surefire 320/320, Failsafe 184/184, PostgreSQL 18.6/V017, jOOQ, Architecture/Modulith and dependency gate (`/tmp/qsp-pr47-r1-backend-clean.log`). `scripts/verify-frontend.sh` PASS lint/typecheck/Vitest 2/2/Node 1/1/build/dist (`/tmp/qsp-pr47-r1-frontend.log`); tracking T01–T12, current-user fixtures 21/21 and diff check PASS. Exact new-head CI follows push.

## M4-W07-B02 — Issue #46 implementation

Entry (2026-10-09): Human approved the four sequential W07 batches and only Issue #46 B02 execution. M4-W06/B01 ACCEPTED. SPEC-M4-W07-B02-FIN-01 / Issue #44 was originally HUMAN_DIRECTION_REQUIRED at PR #45 HEAD `5d80d424ece15e5e5d4d04a4fe85493dec9f4131` despite CI #161 dual green; binding A/B/C/D Human Direction 6084902564 led to same-PR rework HEAD `b297477e771e1cbeec00e4f796055690f3c173b3`, Human Re-Review PASS 5472876050, manual merge and post-merge ACCEPTED 6085399201. Issue #44 CLOSED. Accurate main `72d849da1cb0fc695a8bc455a88aafe1605a29c5`, CI #164/run 37961623043 backend-quality/frontend-quality SUCCESS; clean local main fast-forwarded and dedicated branch `m4-w07-b02-issue-46` created from exact main. INDEX v1.3, 05F v1.2, 15G v1.3 canonical. B03/B04/B05 NOT_STARTED.

Read-only legacy audit: V009 position_fill_application records EXIT identity and timestamp; V016 fill_financial_application records APPLIED identity, bound fee evidence and timestamp. Neither stores original per-allocation released cost/net income/realized PnL with before/after revisions and settlement ordering. Existing cumulative Position/Portfolio amounts and Fill timestamps cannot independently establish them. Therefore V016 APPLIED SELL rows without a V017 pair remain UNPROVEN_LEGACY; no historical economic replay or audit-only backfill is authorized by observed evidence. A PostgreSQL V016→V017 fixture preserves two APPLIED SELL identities with cumulative cost/PnL unchanged and reports total=2, proven=0, unproven=2 by exact fillId: one missing original allocation and one foreign-Fill fee binding conflict. Live production historical row counts are not available in this local repository; the scoped bounded read-only coverage API supplies actual identity/count results per database. Coverage readiness is separate from W06/B01 financial readiness.

Implementation: QSP-05F-v1.2-RETURN-1 pure rate/threshold policy, V017 forward migration with immutable per-SELL allocation and TradeRecord tables, evidence/lineage/fee/revision/conservation and rate guards, generated jOOQ, Portfolio-owned W06 transaction audit insert, and Portfolio-scoped repeatable-read coverage query. Actual W06 released cost is calculated once and passed to the audit write in the same transaction. No historical accounting update, exit fee estimate, Market/valuation, W08/W09/M5/Live.

Verification history: first restricted toolchain preflight could not access Docker socket (ENVIRONMENT_FAILURE); one current-user rerun PASS. Initial jOOQ generation failed because the implementation store method was temporarily incomplete; REGRESSION_CAUSED_BY_BATCH, completed the method. Next generation found expected migration count 16; TEST_DEFECT in migration-count assertions, updated only full-schema assertions to 17 and kept explicit target-16 history checks at 16. First targeted W06 regression rejected a test's forged direct APPLIED SELL without audit (new V017 guard); TEST_DEFECT in old fixture expectation, now asserts atomic rejection. First V016→V017 fixture compilation and resolved-quantity insertion failed (TEST_DEFECT); corrected fixture to satisfy existing V013 contract. Targeted rate/W06/migration tests then PASS, including 100 same-Fill concurrent SELL applications, distinct SELL race, rate NUMERIC round-trip, scoped old-row coverage and audit failure rollback. First clean full backend had Surefire 320/320 but jOOQ generation rejected the final SQL rate function missing from generated sources (REGRESSION_CAUSED_BY_BATCH); generated from final V017 and clean backend passed Surefire 320/320 plus Failsafe 184/184. Later legacy fee-conflict and detailed read-only TradeRecord query targeted PostgreSQL tests passed 24/24. Frontend lint/typecheck/Vitest 2/2/Node 1/1/build/dist PASS. Tracking T01–T12 PASS after updating the Batch Status projection (TRACKING_PROJECTION_DEFECT); restricted fixture child process failed (ENVIRONMENT_FAILURE), one current-user rerun PASS 21/21. Final exact PR-head CI remains pending push. No tests disabled or assertions weakened.

Final trigger review: V017 now gates only new APPLIED inserts or first state transitions. An added migration fixture initially expected a legacy APPLIED `updated_at` edit to succeed; PostgreSQL correctly rejected it under V016's preexisting immutable applied-settlement guard (TEST_DEFECT). The fixture now asserts the rejection, with legacy economics unchanged. Targeted PostgreSQL migration/W06 tests passed 24/24 on final source. Final `scripts/verify-backend-clean.sh` passed Surefire 320/320 and Failsafe 184/184 with zero failures/errors/skips, PostgreSQL 18.6/Flyway V017, jOOQ, Architecture/Modulith and dependency gate (`/tmp/qsp-issue46-backend-clean-final.log`). Tracking T01–T12, fixtures 21/21 and diff check passed after the final documentation projection.


## SPEC-M4-W07-B02-FIN-01 — candidate W07-B02 financial authority (Issue #44)

Human R1 / same-PR rework (2026-10-09): [Review 5472626750](https://github.com/ddqqbb/qsp/pull/45#pullrequestreview-5472626750) assigned HUMAN_DIRECTION_REQUIRED / SPEC_GAP to immutable PR #45 HEAD `5d80d424ece15e5e5d4d04a4fe85493dec9f4131`; exact-head CI #161/run 37956330173 backend-quality/frontend-quality SUCCESS was historical evidence, not merge authority. Reviewer upheld the bounded design but required explicit return representation, fee issuer/conversion boundary, and Human affirmation of legacy/current-vs-historical limits. [Issue #44 Human Direction 6084902564](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) approved all A/B/C/D directions; [PR comment 6084905897](https://github.com/ddqqbb/qsp/pull/45#issuecomment-6084905897) directs rework on the same Issue/branch/PR. Rework makes finite return exact, nonterminating return `MathContext(18, HALF_EVEN)` with exact threshold, unmixed NUMERIC/API/UI authority; future one-per-SELL same-transaction immutable TradeRecord and evidence-only historical coverage; audited run-frozen Paper/Backtest/Shadow quote-fee multiplication with unsupported conversions and absent issuer non-READY; CLOSED double-time boundary, current/historical separation and version-consistent multi-reason readiness. Source inspection found `ConfiguredFixtureFinancialSourceAuthority` and `FillFinancialApplicationIT` only authorize actual Fill fixture fee evidence; Backtest/Shadow are module placeholders and no exit-fee snapshot issuer/provider exists. This is an explicit fail-closed input-availability risk, not an invented provider or remaining numerical-policy choice. Original local verification and initial restricted environment/tracking failures in the next paragraph remain historical; fresh rework validation will be recorded separately. No business code/migration or B02 work; status COMPLETED_READY_FOR_REVIEW pending new-head CI and Human Re-Review.

R1 rework verification (2026-10-09): document/version/requirement/reference check PASS: 109 physical QSP files, 15G requirement IDs 001–062 unique/contiguous and original 001–054 preserved. Independent Python `Decimal`/rational check PASS for 10 return vectors (finite/infinite, negative, small/large, HALF_EVEN midpoint sides and exponent carry), equal represented nonterminating rates with opposite exact-threshold eligibility, and quote fee `80.125 × 0.00125 = 0.10015625`. Two initial check-harness assertions wrongly required INDEX to list its own filename and an exact `QSP-INDEX v1.2` spelling; classified TEST_DEFECT, corrected without changing product rules. The next check correctly exposed that an initial exponent-carry example was mathematically terminating and must remain exact; classified REGRESSION_CAUSED_BY_BATCH (specification acceptance vector), changed its numerator to a nonterminating quotient and reran all checks PASS. Restricted Docker socket and fixture child process were ENVIRONMENT_FAILURE; one approved current-user preflight PASS and one fixture rerun 21/21 PASS. Tracking T01–T12 and diff check PASS. Current-user `scripts/verify-all.sh` PASS: clean backend Surefire 318/318, Failsafe 180/180, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V016, jOOQ/architecture/Modulith/dependency gate; frontend lint/typecheck/Vitest 2/2/Node 1/1/build/dist PASS. These are local rework results; exact new PR-head CI and Human Re-Review remain required. W06/B01 ACCEPTED; W07/M4 IN_PROGRESS; B02 NOT_STARTED/PLANNED; M3-PORTFOLIO-01/M4-CAPACITY-01 OPEN.

Entry 2026-10-09: independently verified PR #43 MERGED, Issue #42 CLOSED/COMPLETED, Human R1 REWORK_REQUIRED on `acd54db246211d2958f4da00419e47b8968c4492`, same-PR Human Re-Review PASS on `032b51c04a483e093c44a11a34b02bd316be4d42`, historical push/PR CI #157/#158 dual SUCCESS, manual main merge `30b539d233e19941ca084766710b0efb0d2bf58c` and exact-main CI #159/run 37952316107 backend-quality/frontend-quality SUCCESS. [Human post-merge B01 ACCEPTED](https://github.com/ddqqbb/qsp/pull/43#issuecomment-6084101446) controls status; original R1, CI #156 and local failure classification below remain history. Clean local main/origin/main match the merge SHA; branch `spec-m4-w07-b02-fin-01-issue-44` starts there without reset or user-file loss. Scope: candidate QSP-05F v1.2, QSP-15G v1.3, INDEX v1.3, minimal navigation/tracking; no Java/SQL/Flyway/jOOQ or B02 business work. M4-W06/B01 ACCEPTED; W07/M4 IN_PROGRESS; B02 NOT_STARTED/PLANNED; M3-PORTFOLIO-01/M4-CAPACITY-01 OPEN. Verification and exact PR-head CI evidence will follow actual execution.

Candidate/verification (2026-10-09): §149–152 in new 05F define exact positive-cost threshold comparison, explicit unresolved nonterminating rate representation options, unique future per-SELL allocation/TradeRecord evidence, historical V016 read-only audit and UNPROVEN_LEGACY coverage, versioned ExitFeeEstimationPolicy, explicit-asOf CLOSED and current-vs-historical ledger readiness. New 15G §431–434 and REQ-055–062 map implementation dependency and PostgreSQL/restart/concurrency acceptance vectors; INDEX v1.3 remains candidate only. Independent checks: 109 physical QSP files, 62 contiguous unique 15G REQs, old REQ-001–054 and G1/G2/G3 anchors preserved, 6 exact threshold cases and rounding-cross/high-low candidate distinctions PASS. T01–T12 and current-user fixtures 21/21 PASS. Current-user `scripts/verify-all.sh` PASS: clean backend Surefire 318/318 and Failsafe 180/180, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V016, jOOQ, Architecture/Modulith/dependency gate; frontend lint, typecheck, Vitest 2/2, Node 1/1, build and dist PASS. Restricted Docker socket and tracking subprocess failures were ENVIRONMENT_FAILURE; each one approved current-user rerun PASS. Initial new tracking `Current Batch: SPEC-*` conflicted with checker T03, classified REGRESSION_CAUSED_BY_BATCH in tracking prose; corrected to last accepted implementation Batch B01 and a separate current Formal Spec Task, then T01–T12 PASS. No business source/migration change. Status COMPLETED_READY_FOR_REVIEW subject to final diff, exact PR-head backend/frontend CI and independent Human Review; W07-B02 remains NOT_STARTED/PLANNED.

## M4-W07-B01 — Read-only Cost Basis / Applied Realized PnL / Execution Readiness (Issue #42)

Human Review R1 / Rework 1 (2026-10-09): [PR #43 review 5471835660](https://github.com/ddqqbb/qsp/pull/43#pullrequestreview-5471835660) returned REWORK_REQUIRED at `acd54db246211d2958f4da00419e47b8968c4492`. Original CI #156 / run 37941134160 backend-quality/frontend-quality SUCCESS does not supersede R1. Root cause: Trading read projection compared terminal Order totals to applied Fill totals but ignored persisted `reconciliation_status=MISMATCH` / `LOCAL_FILL_INCOMPLETE`; late Fill coverage could yield false READY while W05 retained the mismatch. Same Issue #42 / branch / PR now reads Order reconciliation and preserves non-READY INCOMPLETE_EXECUTION_FACTS without changing Order or settlement authority. V016 `fill_application_evidence_fk` binds only evidence ID, and `fee_valuation_evidence.fill_id` is UNIQUE; no cross-table same-Fill guard exists. Read projection checks applied SELL bound `fee_evidence_id` against the evidence's Fill identity, rejecting inconsistency. Real PostgreSQL tests cover durable mismatch then late APPLIED Fill with equal quantity/quote, unchanged mismatch/reason, normal READY, concurrent reasons, and foreign-Fill fee evidence rejection. Initial testCompile failure from new test's wrong `LocalOrderTotals.quoteAmount()` accessor was TEST_DEFECT; corrected to `quote()` before targeted 8/8 Order and 20/20 PostgreSQL tests passed. Restricted Docker preflight failure was ENVIRONMENT_FAILURE; one current-user rerun passed. Full clean backend, frontend, tracking, new-head CI and Human Re-Review evidence follow separately.

R1 verification continuation (2026-10-09): first clean full backend passed Surefire 318/318 and Failsafe 180/180 with zero failures/errors/skips, PostgreSQL 18.6 / V001–V016, jOOQ, Architecture/Modulith and dependency gate. `scripts/verify-frontend.sh` passed lint, format, typecheck, Vitest 2/2, Node 1/1, build and dist integrity. `scripts/check-project-tracking.sh --root .` passed T01–T12. Restricted fixture harness failed before case assertions (ENVIRONMENT_FAILURE); one current-user rerun passed 21/21. `git diff --check` passed. The final Order reconciliation guard was tightened to validate both persisted status and reason and to fail closed on unrecognized pairs after that full backend run; targeted and clean full backend are rerun on the final code before handoff.

Final R1 source verification (2026-10-09): after the status/reason guard was finalized, targeted `scripts/mvnw25.sh -Dit.test=FillFinancialApplicationIT -Dtest=OrderTest -DfailIfNoTests=false verify` passed Order 8/8 and PostgreSQL 20/20. A fresh `scripts/verify-backend-clean.sh` passed Surefire 318/318 and Failsafe 180/180 with zero failures/errors/skips; PostgreSQL 18.6/Flyway V001–V016, jOOQ, Architecture/Modulith and dependency gate passed (`/tmp/qsp-pr43-r1-backend-clean.log`). Frontend, tracking T01–T12, fixture 21/21 and diff check passed as recorded above. Exact new-head GitHub dual-green CI is still required before Human Re-Review handoff.

2026-10-09. Entry: independently verified PR #40 MERGED / Issue #35 CLOSED / COMPLETED, PR #41 MERGED / Human Work Unit Review PASS, W06 Human [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/41#issuecomment-6081634307), main `5aa3f4841092466c03692d24ec6ca1358f7a11d3` and CI #154 run 37934129656 backend-quality/frontend-quality SUCCESS. Fixed local Git SSH access with per-command trusted user config and host-key verification, fetched remote and safely fast-forwarded clean local main; local main/origin/main/GitHub SHA matched without reset or lost changes. M4-W06-B01/B02 and W06 ACCEPTED; W07/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Human authorized exactly Issue #42 B01 scope on `m4-w07-b01-issue-42`.

Implementation: Portfolio public read-only interpretation exposes existing acquisition cost, remaining cost, cumulative released difference and already applied realized PnL, checking Position and Portfolio capital invariants without per-Fill reallocation or economic writes. Trading-owned evidence checks immutable Fill application/fee, terminal Order facts and applied totals within a repeatable-read snapshot, returns independent non-READY reasons for fee, authority, stale exit and incomplete execution facts. B01 adds no return division, threshold, TradeRecord, valuation, fee estimation, PnL aggregation, migration or settlement. W07-B02 remains NOT_STARTED / PLANNED with unresolved return precision, historical TradeRecord, fee-config authority/version, time-consistent valuation and READY contract.

Verification history: restricted `scripts/check-toolchain.sh all` could not access Docker (ENVIRONMENT_FAILURE); one approved current-user rerun PASS for Java 25, Node 24 and Docker. Initial targeted PostgreSQL test failed solely because a new test fixture paired FILLED Order with invalid reconciliation reason (TEST_DEFECT); corrected the fixture without weakening assertions. Subsequent targeted 19/19 PASS; expanded concurrent-read targeted 20/20 PASS; final read-only settlement-consistency update targeted 20/20 PASS. Final `scripts/verify-backend-clean.sh` PASS: Surefire 318/318, Failsafe 178/178, zero failures/errors/skips, PostgreSQL 18.6/V001–V016, jOOQ, Architecture/Modulith and dependency gate (`/tmp/qsp-issue42-backend-clean-final.log`). `scripts/verify-frontend.sh` PASS; `scripts/check-project-tracking.sh --root .` T01–T12 PASS; `scripts/test-project-tracking.sh` restricted child-process failure ENVIRONMENT_FAILURE then current-user 21/21 PASS; `git diff --check` PASS. Exact PR-head CI pending push. B01 = COMPLETED_READY_FOR_REVIEW subject to Human Review; no self-acceptance or merge.

W06 closure tracking validation (2026-10-09): `scripts/check-project-tracking.sh --root .` PASS T01–T12. Initial current-user `scripts/test-project-tracking.sh` failed 5/21 because newly added tracking-summary section markers referenced formal documents deliberately absent from fixture copies; classified TEST_DEFECT in tracking prose. Precise section citations remain in the W06 Completion Report, while summaries now use document names. The unchanged fixture suite then PASS 21/21, and `git diff --check` PASS. No checker or fixture was weakened.

M4-W06 Work Unit scope verification / closure review (2026-10-09): independently rechecked PR #34/#40 MERGED, Issue #33/#35 CLOSED / COMPLETED, B02 Human Re-Review PASS at `765abca826a9b956b5757e2132f3a1e6a5bcb62c`, live main `987796a0955e825547e38b7fa461ce40761e6722`, and main CI #151/run 37929496131 exact-SHA backend/frontend SUCCESS. The previous four local B02 ACCEPTED tracking edits were the sole uncommitted files and were carried intact from clean main baseline to `m4-w06-closure-review`; no reset or user file overwrite. `M4-W06-COMPLETION-REPORT.md` maps 17 W06 requirements to implementation and tests; no W06-blocking gap found. `scripts/check-toolchain.sh all` PASS (Java 25.0.3, Node 24.21.0, Docker); targeted W06 domain/PostgreSQL 18.6 tests PASS 57/57 (`/tmp/qsp-w06-closure-targeted.log`); `scripts/verify-backend-clean.sh` PASS Surefire 316/316 + Failsafe 175/175, Flyway V015→V016, jOOQ, Architecture/Modulith/dependency gate (`/tmp/qsp-w06-closure-backend-clean.log`); `scripts/verify-frontend.sh` PASS (`/tmp/qsp-w06-closure-frontend.log`). Tracking/fixture/diff and exact PR-head CI evidence follows final edits and push. W06 = READY_FOR_REVIEW pending Human Work Unit Review; M4 IN_PROGRESS, W07-B01 PLANNED only, both prior OPEN risks unchanged.

M4-W06-B02 post-merge acceptance (2026-10-09): GitHub PR #40 MERGED after Human Re-Review PASS (review 5469833143) at immutable head `765abca826a9b956b5757e2132f3a1e6a5bcb62c`; initial Human REWORK_REQUIRED R1 (review 5469525911) at `201ac32cf77af7c85fed65e4c1fc17ea1c0d435d` remains historical. Human merge SHA and live main HEAD both `987796a0955e825547e38b7fa461ce40761e6722`; Issue #35 CLOSED / COMPLETED. Main CI #151 / run 37929496131 completed SUCCESS on that exact SHA, with backend-quality and frontend-quality both SUCCESS. The original push/PR CI #147/#148 and rework push/PR CI #149/#150 were dual green on their respective reviewed heads; local PostgreSQL 18.6 focused 36/36, clean backend Surefire 316/316 plus Failsafe 175/175, frontend, capital conservation, rollback, concurrency and failure/repair classifications remain recorded below. Initial sandboxed fetch failed writing `.git/FETCH_HEAD` (ENVIRONMENT_FAILURE); one approved current-user SSH fetch passed, followed by clean local main fast-forward. Post-merge `scripts/check-project-tracking.sh --root .` PASS T01–T12; first restricted fixture run failed in its child-process harness (ENVIRONMENT_FAILURE), one approved current-user rerun PASS 21/21; `git diff --check` PASS. B02 = ACCEPTED. W06/M4 = IN_PROGRESS pending separate Work Unit scope verification and Human acceptance; W07-B01 is only a Task Packet proposal. Prior accepted work and OPEN M3-PORTFOLIO-01/M4-CAPACITY-01 risks unchanged.

## M4-W06-B02 — Atomic Idempotent Fill Application (Issue #35)

R1 validation and failure classification (2026-10-09): restricted Docker preflight was ENVIRONMENT_FAILURE; one current-user rerun PASS. Focused PostgreSQL 18.6 run first exposed a timestamp bind SQL type failure (REGRESSION_CAUSED_BY_BATCH) and an invalid test observation provenance (TEST_DEFECT); both corrected. Second run found a nonmonotonic fixture cancellation clock (TEST_DEFECT), corrected. Final focused FillFinancialApplicationIT + FinalAdmissionIT 36/36 PASS, including current-flow Order binding, A1/A2 pending-fee/cancel/B/revalued A2/late A facts, concurrent old/new Fill application and injected outer-transaction rollback. `scripts/generate-jooq.sh` PASS against V016. Final `scripts/verify-backend-clean.sh` Surefire 316/316 + Failsafe 175/175 PASS, zero failures/errors/skips; PostgreSQL 18.6, Flyway V016, generated jOOQ consistency, Architecture/Modulith and dependency gate PASS (`/tmp/qsp-pr40-r1-backend-clean.log`). `scripts/verify-frontend.sh` PASS (`/tmp/qsp-pr40-r1-frontend.log`); tracking T01–T12 PASS, fixtures 21/21 PASS on one current-user rerun after restricted child-process ENVIRONMENT_FAILURE, `git diff --check` PASS. Capital conservation in A1/B scenario: applied realized PnL 12 and available + frozen + position capital 1012 against initial 1000; old A2 and late A have no economic or local Order applied effect. Original CI #147/#148 and earlier B02 test failures below remain historical. Exact new PR-head CI still required; no merge or W07.

Human Review / Rework 1 (2026-10-09): PR #40 review 5469525911 of immutable head `201ac32cf77af7c85fed65e4c1fc17ea1c0d435d` returned REWORK_REQUIRED R1 even though original push CI #147 run 37923790994 and PR CI #148 run 37923913928 both had backend-quality/frontend-quality SUCCESS. R1: Fill/Order/Request/Intent historical lineage plus Position PENDING_EXIT failed to prove that a SELL Fill belongs to the current effective exit generation. Same Issue #35, branch `m4-w06-b02-issue-35` and PR #40. Rework adds a Portfolio-owned durable exit-flow row keyed by Intent, exact Order binding, Portfolio → Position → flow transaction locks, audited cancellation only after terminal Order and persisted Fill quantity/quote coverage, and typed `STALE_EXIT_FLOW` disposition without local applied totals or economic effects. Old raw Fill and later authoritative fee evidence remain immutable. Controlled PostgreSQL scenario covers A1 applied, A2 pending, A cancelled, B admitted, A2 valued/retried, concurrent B Fill, and late A Fill; independent rollback, normal SELL and DEEP_HOLD remain covered. Original CI and initial B02 failure/repair history below are retained. B02 remains COMPLETED_READY_FOR_REVIEW pending final verification, new-head CI and Human Re-Review; W06/M4 IN_PROGRESS, accepted W01–W06-B01 and both OPEN risks unchanged. No merge or W07.

Entry (2026-10-09): independent GitHub preflight verified PR #39 MERGED and Human Re-Review PASS at exact reviewed head `3dd424f16ef29834cf30a7de5a2424d2490e60cc`; Issue #38 CLOSED / COMPLETED; main HEAD `fd9187cc6f8447eab380d3fb8d457273794667d9`; CI #146 run 37919924768 completed SUCCESS with backend-quality/frontend-quality SUCCESS on that SHA; Issue #35 remains OPEN. Local main was clean and safely fast-forwarded; sole B02 branch `m4-w06-b02-issue-35` starts at that main. Initial SPEC-M4-AVG-01 R1 REWORK_REQUIRED, rework, Human PASS, manual merge and main CI are preserved in historical entries below. SPEC-M4-AVG-01 = ACCEPTED; QSP-05B v1.1 / QSP-05D v1.1 / QSP-05F v1.1 / QSP-15G v1.2 / INDEX v1.2 are current Canonical authorities. Earlier B02 SPEC_GAP remains historical. B02 = IN_PROGRESS; W06/M4 IN_PROGRESS; M4-W01–W05/W06-B01 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Delivery (2026-10-09): Issue #35 atomic, durable, idempotent financial application of persisted Fill uses a short shared PostgreSQL transaction: Portfolio capital-scope lock → canonical Trading lineage and Fill identity claim → independent local Order totals → Portfolio-owned Position/Portfolio/Reservation settlement → APPLIED marker. V016 holds the claim, local totals, exact gross BUY denominator, append-only FeeValuationEvidence and entry finalization; generated jOOQ matches migrated PostgreSQL 18.6. BUY uses real net base quantity and actual quote cost; gross average divides separately accumulated gross quote by gross traded base, with exact terminating or MathContext(34, HALF_EVEN) nonterminating result. SELL uses actual net proceeds and approved strict partial cost allocation, keeps real residual/dust, permits loss, preserves DEEP_HOLD on cancelled partial exit, and blocks SELL base fee. PENDING/UNAVAILABLE fees await pre-authorized immutable evidence; no price lookup or synthetic zero fee. External observed Order totals and local applied Fill totals remain independent; terminal status alone cannot release unused reservation. No W07, Live gateway, external submit, automatic trading or unapproved financial policy.

Verification: `scripts/check-toolchain.sh all` PASS on one current-user Docker rerun; targeted `scripts/mvnw25.sh -Dtest=FillFinancialApplicationIT,FillFinancialMigrationIT,FinancialMathPolicyTest,FeeValuationEvidenceTest test` 18/18 PASS. Final `scripts/verify-backend-clean.sh` Surefire 316/316 + Failsafe 174/174 PASS with zero failures/errors/skips, PostgreSQL 18.6, Flyway V015→V016, jOOQ consistency, Architecture/Modulith and dependency gate. `scripts/verify-frontend.sh` PASS (lint, typecheck, Vitest 2/2, Node 1/1, build/dist integrity); `scripts/check-project-tracking.sh --root .` T01–T12 PASS; `scripts/test-project-tracking.sh` fixtures 21/21 PASS; `git diff --check` PASS. PostgreSQL proofs include 120+ concurrent duplicate applications with one economic effect, 120 different Fill races on one Order/Position, restart replay, staged rollback after CLAIMED/local totals/Portfolio settlement/APPLIED, V015 Fill column preservation, positive/negative PnL and exact capital conservation (`900 + 100 = 1000` before application, partial cancellation `974.95 + 25.05 = 1000`, realized loss `995.98 = 1000 - 4.02`), zero/all rounding rejection, exact full-exit residue, base/quote/third-asset fee and pending/unknown/terminal coverage blocks.

Failure and repair history: restricted Docker socket and tracking child-process failures were ENVIRONMENT_FAILURE; each passed on one current-user rerun. Initial new migration-test Java text-block typo and stale 15→16 migration-count assertions were TEST_DEFECT; corrected. A real PostgreSQL deadlock in the first 120-distinct-Fill race was REGRESSION_CAUSED_BY_BATCH: the initial marker FK acquired Portfolio KEY SHARE before Order/local locks; application and Fill insert now take Portfolio lock first, and the race passes. First clean backend run then failed only `JooqGenerationIT` because generated types lagged the final V016 constraint; REGRESSION_CAUSED_BY_BATCH, corrected by `scripts/generate-jooq.sh`, with the final clean backend fully green. All failed attempts remain classified; no tests were disabled, retried for green, or weakened. B02 = COMPLETED_READY_FOR_REVIEW pending exact PR-head backend/frontend CI and Human Review; W06/M4 IN_PROGRESS, accepted W01–W06-B01 unchanged, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. No merge or next Batch.

每个实际执行的 Batch 追加记录：Batch ID、日期、base source revision、目标、
状态、要求覆盖、改动文件、验证命令/结果、失败分类、限制、偏差、风险及阻塞。
保留失败历史；不得预填未来 PASS。开发验证不等于系统验收或发布证据。

## SPEC-M4-AVG-01 — Average Entry Price Formal Revision (Issue #38)

Human Review / Rework 1 (2026-10-09): PR #39 review 5468667315 of immutable head `3b46fc66e8c776c67cab3ecb3bb4b4e0d6d5dbda` returned `REWORK_REQUIRED` R1 despite exact-head push CI #142 run 37914303435 and pull_request CI #143 run 37914458263 backend-quality/frontend-quality SUCCESS. The legal zero-fee two-Fill gross quote `29.9999999999999999999999999999999999` / gross base `3` has exact infinite quotient `10 - 1/(3×10^34)`; rounding crosses from exact exponent 0 to result exponent 1. Unconditional `33-e` gives candidate scale 33, inconsistent with `MathContext(34, HALF_EVEN)` canonical numeric 10 / precision 34 / scale 32. Failure classification: SPEC_CONFLICT within the initial v1.1/v1.2 draft's two representation clauses; resolved for re-review by making MathContext final authority and treating `33-e` as pre-rounding candidate only. Same Issue #38, branch `spec-m4-avg-01-issue-38`, PR #39 updates QSP-05B §24.1/§24.2 and QSP-15G §167.1, QSP-15G-REQ-054 and AverageEntryPricePolicyTest inventory; PostgreSQL must not numerically re-round but need not retain trailing-zero spelling. Previous accepted financial rules, frozen specs and code remain untouched. SPEC-M4-AVG-01 stays COMPLETED_READY_FOR_REVIEW pending new-head tests/CI and Human Re-Review, not ACCEPTED; Issue #35 / B02 stays BLOCKED / SPEC_GAP, W06/M4 IN_PROGRESS, accepted W01–W06-B01 and risks OPEN. Original review and CI are historical evidence.

Rework 1 local verification (2026-10-09): Java 25 `BigDecimal` check PASS for exact two-Fill quote/base, numeric `10` / precision `34` / scale `32`, finite `2/4`, `5/3`, high/low magnitude scales, BUY base-fee gross denominator and exact third-Fill recomputation. Document/version checks PASS: 99 logical / 106 physical files, QSP-15G-REQ-001–054, new section/vector references, six changed spec/tracking paths only; QSP-00 v1.0, 05B v1.0, 05D/05F v1.1, 15G v1.1 and INDEX v1.2 remain byte-identical to reviewed head. `scripts/check-project-tracking.sh --root .` PASS T01–T12; `scripts/test-project-tracking.sh` PASS 21/21 on current-user rerun; `git diff --check` PASS. Initial tracking T10 found an ambiguous bare requirement mention on a line with multiple QSP document owners; corrected to an explicit ID. The first current-user fixture run then found that the fixture intentionally includes only QSP-15G v1.0, while new current-status prose referenced its new v1.2 requirement in the checker's governed header; removed that ID from the status projection while retaining it in the formal spec and detailed log, then 21/21 PASS. These were REGRESSION_CAUSED_BY_BATCH in tracking prose, not weakened tests. Restricted fixture child processes and Docker socket preflight were ENVIRONMENT_FAILURE; Docker/Maven were not needed for the spec-only local rework. JShell's default socket engine and later preference-lock exit were ENVIRONMENT_FAILURE; a standalone Java 25 source check completed cleanly. New exact PR-head CI follows commit/push.

Date: 2026-10-09. Base main: `258d876cf8f9a693e1d840c3ff4ef3a457841c04` (clean local and independently checked `origin/main`). Branch: `spec-m4-avg-01-issue-38`. Status: COMPLETED_READY_FOR_REVIEW; spec-only, pending independent Human Review; B02 implementation remains BLOCKED / SPEC_GAP. Human Direction: Issue #35 comment 6078347862. Scope: new QSP-05B v1.1, QSP-15G v1.2, QSP-INDEX v1.2; minimal AGENTS navigation and four tracking projections. Existing QSP-00 v1.0, 05D/05F v1.1, all source versions, Java, Flyway, jOOQ and Position storage remain unchanged. Review/CI results for this PR must be appended only after actual execution.

Preflight: SPEC-M4-FIN-01 / Issue #36 CLOSED / COMPLETED and ACCEPTED. PR #37 initial head `adbe33bb365c85f5bf4ac11aec396bd738bbc5e0` Human REWORK_REQUIRED R1 despite CI #138 dual SUCCESS; R1 correction passed Human Re-Review at `66d4abb90635f1a58d614c68e5011a39628270c5`, then Human manually merged main `258d876cf8f9a693e1d840c3ff4ef3a457841c04`. Main CI #141 run 37909571249 backend-quality/frontend-quality SUCCESS. The preceding SPEC-M4-FIN-01 entry retains initial review, rework, failure classification and verification history. Current B02 blocker is only the newly confirmed average price authority gap; Issue #35 remains OPEN. M4-W01–W05/W06-B01 ACCEPTED, W06/M4 IN_PROGRESS, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Approved policy: exact gross BUY quote / exact gross traded BUY base quantity; terminating quotient exact, nonterminating quotient 34 significant decimal digits HALF_EVEN using exact magnitude; derived price cannot feed economic ledgers or later average updates. Portfolio owns separately auditable cumulative inputs through its public API boundary. Mandatory vectors include `5/3`, `2/4`, high/low magnitude, BUY base fee gross/net separation, duplicate/restart and chaining prohibition. The v1.1 G1 SELL cost 24 fractional places, G2 base-fee block and G3 append-only valuation evidence remain unchanged.

Verification (2026-10-09): `scripts/check-project-tracking.sh --root .` PASS T01–T12; `scripts/test-project-tracking.sh` PASS 21/21 current-user fixtures; exact decimal vectors and exact rational magnitude checks PASS (`/tmp/qsp-spec-m4-avg-math-vectors.log`): 5/3 at 34 significant digits, finite 2/4, high/low scale -7/73, base-fee gross/net distinction, duplicate/restart and no chained average, invalid inputs. Document filename references, QSP-15G REQ-001–053 preservation plus REQ-054, physical 106/logical 99 count PASS. QSP-00 v1.0, 05B v1.0, 05D/05F v1.1, 15G v1.1 and INDEX v1.1 byte-identical to base main. `scripts/verify-all.sh` PASS with clean backend Surefire 313/313 and Failsafe 159/159, PostgreSQL 18.6, Flyway V001–V015, jOOQ/Architecture/Modulith and dependency gate; frontend lint, typecheck, Vitest 2/2, Node 1/1, build and dist integrity PASS (`/tmp/qsp-spec-m4-avg-verify-all.log`). `git diff --check` and `git diff --cached --check` PASS; the first staged check found inherited Markdown header trailing spaces in the newly copied 05B v1.1 file, removed only there and reran green. PR-head CI follows commit/push. Restricted tracking fixture subprocess and Docker socket preflight were ENVIRONMENT_FAILURE; one approved current-user rerun of each PASS. An initial standalone math-check harness expected a padded scientific spelling for an exact 2000/0.020 quotient and used default precision in a chained-rounding assertion; both were TEST_DEFECT in the ad hoc verifier, corrected before the logged PASS, with no spec changes to accommodate them. npm ci emitted pre-existing audit/deprecation warnings but no verification failure. No B02 code work or ACCEPTED declaration.

## SPEC-M4-FIN-01 — v1.1 Financial Authority Specification Revision (Issue #36)

Post-merge acceptance (2026-10-09): Human Re-Review PASS on rework head `66d4abb90635f1a58d614c68e5011a39628270c5`; PR #37 manually MERGED into main `258d876cf8f9a693e1d840c3ff4ef3a457841c04`; Issue #36 CLOSED / COMPLETED; main CI #141 / run 37909571249 backend-quality/frontend-quality SUCCESS. Final status **ACCEPTED**. Earlier COMPLETED_READY_FOR_REVIEW, initial REWORK_REQUIRED R1, CI #138 and environment/test defect records below are immutable historical steps.

Rework 1 validation: independent Python Decimal scale-24/HALF_EVEN vectors confirm `C=1e-24,Q=3,q=1` releases `0` and `q=2` releases `1e-24` with quantity `1` remaining; both reject. Exact terminating `2×1/4=0.5` and final full residual release verified. Versioned document-section references, original sections and QSP-15G REQ-001–050 preserved; diff scope is only two v1.1 specs and four tracking files. `scripts/check-project-tracking.sh --root .` PASS T01–T12, `scripts/test-project-tracking.sh` PASS 21/21 on current-user rerun, `git diff --check` PASS. Restricted fixture child-process failure was ENVIRONMENT_FAILURE. The first current-user fixture rerun exposed T09 because the fixture intentionally omits QSP-00 while new tracking prose named its financial precision section; classified TEST_DEFECT and resolved by leaving the exact section reference in formal specs and naming the QSP-00 financial precision rule without a section marker in tracking. No test or checker was weakened. PR-head CI pending push.

Human Review / Rework 1 (2026-10-08): PR #37 reviewed immutable head `adbe33bb365c85f5bf4ac11aec396bd738bbc5e0` and returned `REWORK_REQUIRED` R1. CI #138 / pull_request run 37825621314 and push CI #137 were backend-quality/frontend-quality SUCCESS; green CI did not establish financial-spec acceptance. Counterexample: positive cost `C=1e-24`, quantity `Q=3`, strict partial sale `q=2` yields scale 24 / HALF_EVEN released cost `C`, zero remaining cost and positive remaining quantity `1`. Original `q=1` round-to-zero vector remains. Same Issue #36, branch `spec-m4-fin-01-issue-36`, PR #37: QSP-05F v1.1 §16.1 and QSP-15G v1.1 §§181/183, REQ-051 and test inventory now require post-rounding `0 < released < C`, positive remaining cost and quantity, otherwise `REJECT / FINANCIAL_APPLICATION_BLOCKED` with no economic mutation or APPLIED. Finite quotients retain deterministically derived exact scale under QSP-00 financial precision rule; true full exit releases actual residual. Failure classification: REGRESSION_CAUSED_BY_BATCH in the initial v1.1 draft, corrected for Human Re-Review. G2/G3, all v1.0 files, business code, V016, jOOQ and accepted work unchanged; Issue #35 B02 remains BLOCKED / SPEC_GAP. Rework validation and new-head CI recorded after execution.

Date: 2026-10-08. Base main: `397fb2e75f01dd6c243ff7235d0c51a7fbfafc4b`. Status: COMPLETED_READY_FOR_REVIEW, subject to exact PR-head CI and Human Review. Scope: new 05D/05F/15G/INDEX v1.1 plus minimal AGENTS navigation and tracking; no business code or V016.

Entry evidence: PR #34 initial Human REWORK_REQUIRED R1 (later receivedAt replay) / R2 (racing fillId conflict classification), same PR Rework 1 head `9e5d50beccd3680b00215767332b5caed9d343c7` Human Re-Review PASS, Human manual merge; Issue #33 CLOSED/COMPLETED. Main CI #136 run 37820666631 at exact merge SHA: backend-quality and frontend-quality SUCCESS. Prior B01 review, red tests, rework and CI evidence retained in historical B01 section below. Issue #35 Human SPEC_GAP assessment at comment 6066262339 remains the implementation blocker. Issue #36 explicitly approves G1 scale 24/HALF_EVEN for nonterminating partial cost division, G2 interim SELL base-fee block, G3 append-only trusted FeeValuationEvidence. M4-W01–W05 and W06-B01 ACCEPTED; B02 BLOCKED/SPEC_GAP; W06/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Environment: initial sandboxed `git fetch origin main` failed because `.git/FETCH_HEAD` was read-only (`ENVIRONMENT_FAILURE`); one approved current-user rerun passed. Clean local main was fast-forwarded, then a dedicated Issue #36 branch created. Verification: `scripts/check-project-tracking.sh --root .` T01–T12 PASS; `scripts/test-project-tracking.sh` initially failed in the restricted child-process fixture environment (ENVIRONMENT_FAILURE), then one approved current-user rerun PASS 21/21. Document references/section and requirement preservation checks PASS; 1/3 and HALF_EVEN vectors checked with Python Decimal. All four v1.0 files retain their original hashes; no business code, schema or generated files changed. PR-head CI to be appended after push.

## M0-W01-B01

Date: 2026-10-01
Source Revision (base): a5e99f5de73c687ce4d8ac4c6776a1e770ff7db8
Goal: 建立 QSP monorepo 骨架与实施跟踪。
Risk: R1
Status: COMPLETED_READY_FOR_REVIEW

Entry: Git 初始干净；仅有 README、AGENTS 和正式规范，无代码/测试/迁移/公共契约。
Human 已确认预检通过；无上游依赖，无 W01 环境阻碍。
文档英文显示名对应磁盘中文 Canonical v1.0 文件；仅加载当前批次相关章节。

Requirements: QSP-15C 第 10–28、341、352 节；QSP-15B 执行、验证和跟踪规则。
修改 README、AGENTS；新增 .gitignore、.editorconfig、PROJECT_STATUS、
五份 implementation 跟踪文件和 unm/unx/docker/scripts 各自的 .gitkeep。
无业务代码、迁移、生成代码或自动化测试需要新增。

Verification (2026-10-01):

| Level | 实际命令 / 检查 | 结果 |
|---|---|---|
| L1 | `find unm unx docker scripts docs/implementation -maxdepth 2 -print` | PASS：四个占位目录和五份跟踪文档存在 |
| L1 | Python 调用 `git check-ignore --no-index -q <path>`，逐项断言退出码 | PASS：23 个应忽略路径、16 个应保留路径 |
| L2 | Python 检查改动文件集合、目录内容、UTF-8/LF、Markdown 链接 | PASS：14 个文件，四个目录仅含 .gitkeep，链接均存在 |
| L2 | 改动内容逐项审阅及 Python 私钥标头/长凭据赋值模式检查 | PASS：未发现真实 secret；未新增错误包名或业务实现 |
| L3（W01 收尾） | `git diff --check`、`git diff -- AGENTS.md README.md`、新增文件全文检查 | PASS：无空白错误；无越界实现或用户改动覆盖 |
| L3（W01 收尾） | `git diff --name-only -- 'docs/QSP-*.md'`、`git status --short` | PASS：正式规范未修改，改动仅限 W01 |

忽略探针包括 target、class、node_modules、dist、coverage、.vite、Playwright 输出、
IDE/OS 元数据、根目录与子目录 .env 变体、logs、docker/data、docker/volumes、私钥后缀。
保留探针包括根目录与子目录 .env.example、package-lock.json、mvnw/mvnw.cmd、
.mvn/wrapper properties/jar、Flyway migration、正式规范、工作队列及四个 .gitkeep。
探针仅检查路径，不创建凭据或构建产物。Secret 检查针对本批次改动，不代表完整安全审计。

NOT RUN：Maven、前端构建/测试、Compose、Testcontainers、全 M0 回归。
原因：相关工程与基础设施尚不存在，属于 W02–W06 / M0-EXIT；不能据此声称 M0 验收通过。
本批次无可执行应用代码，未新增自动化业务测试或 W05 验证脚本。

Requirements fully addressed: QSP-15C W01 第 10–28、341、352 节。
README 如实标注未来构建/启动命令未提供；AGENTS 保留原约束并补充基线链接和 Live 默认配置。
M0 其余要求均不在本批次范围。

Files Modified:

- AGENTS.md
- README.md

Files Created:

- .gitignore
- .editorconfig
- PROJECT_STATUS.md
- unm/.gitkeep
- unx/.gitkeep
- docker/.gitkeep
- scripts/.gitkeep
- docs/implementation/MILESTONE-PLAN.md
- docs/implementation/WORK-QUEUE.md
- docs/implementation/WORK-UNIT-LOG.md
- docs/implementation/RISK-REGISTER.md
- docs/implementation/KNOWN-DEVIATIONS.md

Forbidden Shortcut Check: 未安装/升级工具，未创建 Wrapper、前后端工程、Compose 或业务实现，
未改正式规范，未执行破坏性 Git 命令，未提交 commit，未宣告里程碑 ACCEPTED。
Ready For Review: YES — 仅本批次；停止，等待人工审核。

Implementation note: 首次 apply_patch 因 AGENTS 上下文未匹配而失败，未应用该 patch；
重新使用精确文本定位完成改动。这是编辑工具上下文不匹配，不是测试失败。

Deferred: W02 Java/Wrapper/后端；W03 Node/前端；W04 Compose/Docker；W05 验证脚本/CI；W06 构建身份。
Blockers: none.
Deviations: none.
Known Risks: 后续工具链及运行时尚未验证，见 RISK-REGISTER.md。

## M0-W02-B01

Date: 2026-10-01
Source Revision (base): 32c8eef029a795963280d887d6279b5526e3a9eb
Goal: 在 `unx/` 建立 Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1 后端构建基线。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 W01 已通过并授权 W02；Git 初始干净，`unx/` 仅有 `.gitkeep`，无后端代码、测试或迁移。
仅当前 shell 设置 `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` 和相应 `PATH`；`java -version` 为 Temurin 25.0.4 LTS，`javac -version` 为 25.0.4。

Requirements: QSP-15C 第 29–55、342 节；QSP-00/01、QSP-12K/12N 与 QSP-15A/15B 的相关基线。
单 Maven 工程、项目内 Wrapper、正确根包与主类、Actuator health/info、JUnit/context/Modulith 测试，
Testcontainers 依赖、Flyway/jOOQ/PostgreSQL 依赖及最小配置。默认启动暂不连接外部数据库；
`local` profile 用环境变量接入 PostgreSQL，迁移位置固定但尚无业务迁移。

Verification (2026-10-01):

| Level | 命令 / 检查 | 结果 |
|---|---|---|
| L1 | 临时 Java 25 环境中执行 `java -version`、`javac -version` | PASS：25.0.4 LTS / 25.0.4 |
| L1 | `cd unx && ./mvnw -version` | PASS：项目内 Wrapper，Maven 3.9.14、Java 25.0.4 |
| L2 | `cd unx && ./mvnw test` | PASS：3 tests，0 failures/errors/skips |
| L2 | `cd unx && ./mvnw verify` | PASS：测试、jar 打包与 Boot repackage |
| L2 | `cd unx && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=18080` | PASS：Boot 4.1.1 默认配置启动；验证后停止 |
| L2 | `curl` 本机 `/actuator/health`、`/actuator/info`、`/actuator/env` | PASS：200 `UP`、200、404 |
| L3 | `git status --short`、`git diff --check`、文件清单、禁用依赖/包名及 `docs/QSP-*.md` 改动检查 | PASS：仅 W02 文件；无空白错误、禁用项或正式规范改动 |

所有 Maven 命令均在临时 Java 25 环境中执行；首次引导用机器已有 `/usr/bin/mvn`
一次性运行固定版本 `maven-wrapper-plugin:3.3.4:wrapper`，生成 Maven 3.9.14 Wrapper，
未安装全局 Maven。因沙箱禁止写用户 Maven 缓存，使用 `/tmp/qsp-m2` 与
`MAVEN_USER_HOME=/tmp/qsp-maven-home`；首次下载经执行权限审批访问 Maven Central。
Wrapper 分发包 SHA-256 已写入属性文件。

Environment failures preserved: 初次引导的默认 `~/.m2` 写入失败；改用 `/tmp` 后沙箱 DNS 被拒；
`./mvnw test` 与 `verify` 的首次沙箱运行因缺少尚未缓存的依赖失败；启动 smoke 首次在沙箱中因
禁止绑定本机 socket 失败。分类均为 ENVIRONMENT_FAILURE；经审批在允许网络/socket 的环境中
使用同一版本与命令完成验证，未禁用或削弱测试。

Files Created: `unx/pom.xml`、`unx/mvnw`、`unx/mvnw.cmd`、
`unx/.mvn/wrapper/maven-wrapper.jar`、`unx/.mvn/wrapper/maven-wrapper.properties`、
`unx/src/main/java/com/qsp/QspApplication.java`、`unx/src/main/resources/application.yml`、
`unx/src/main/resources/application-local.yml`、`unx/src/main/resources/application-test.yml`、
`unx/src/main/resources/db/migration/.gitkeep`、`unx/src/test/java/com/qsp/QspApplicationTest.java`、
`unx/src/test/java/com/qsp/BackendBaselineTest.java`、
`unx/src/test/java/com/qsp/architecture/ModularityTest.java`。
Files Modified: `README.md`、`PROJECT_STATUS.md`、`docs/implementation/WORK-QUEUE.md`、
`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`、
`docs/implementation/KNOWN-DEVIATIONS.md`。Removed: `unx/.gitkeep`。

Deferred: W03 前端；W04 Compose、PostgreSQL Testcontainers 与真实 Flyway/jOOQ 集成；
W05 CI/验证命令；W06 构建身份。当前 Modulith 验证只覆盖已存在的根包，业务模块边界待 M1 建立。
No business module, domain schema, Binance, AI, Live execution, H2, frontend or Compose was added.
No formal `docs/QSP-*.md` file was modified. No commit was made.
Deviations: none. Blockers: none. Remaining risk: 真实数据库集成与模块边界尚未验证，见风险登记。
Ready For Review: YES — 仅 W02；停止等待 Human 审核。

## M0-W03-B01

Date: 2026-10-01
Source Revision (base): c9eed70697026c586b45c52f286605948b766e0c
Goal: 在 `unm/` 建立 Vue 3 / TypeScript strict / Vite 8 / Node 24 的可重复前端构建基线。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 W02 已评审、验收、提交、推送并授权 W03；Git 初始干净，`unm/` 仅有 `.gitkeep`。无既有前端包管理器或实现须保留。仅当前 shell 通过 fnm 选择 Node 24；系统 `/usr/bin/node` 未改动。

Requirements: QSP-15C 第 56–86、343、354 节；QSP-00/02、QSP-14Q 中直接相关的前端工具链、按需加载和产物安全要求。Vue Router 仅注册 `/`，Pinia 注册于入口，Element Plus 仅按需引入 `ElButton` 与样式，ECharts 仅锁定依赖而不加载。页面只表明 frontend build 可用和 W06 build identity 尚未建立，不包含业务数据、后端健康判断或命令能力。`package.json` 声明 Node 24/npm 11，不增加第二种版本管理文件。

Verification (2026-10-01；全部 Node/npm 命令先在当前 zsh shell 激活 fnm v24.21.0):

| Level | 实际命令 / 检查 | 结果 |
|---|---|---|
| L1 | `node --version`、`npm --version`、`which node`、`which npm` | PASS：v24.21.0 / 11.19.0；路径均为 fnm 临时 multishell |
| L1 | `npm ls --depth=0` | PASS：Vue 3.5.43、Vite 8.3.2、TypeScript 5.9.3、Pinia 4.0.3、Vue Router 4.6.4、Element Plus 2.14.7、ECharts 6.1.0、Vitest 5.0.3、Playwright 1.63.0、ESLint 9.39.5、Prettier 3.9.9 |
| L2 | `npm ci --no-audit --no-fund`（最终重新安装） | PASS：从 `package-lock.json` 安装 323 packages；无 peer 依赖绕过 |
| L2 | `npm run lint` | PASS：ESLint 及 Prettier，无告警 |
| L2 | `npm run typecheck` | PASS：vue-tsc，strict=true |
| L2 | `npm run test` | PASS：1 test file，2 tests（app mount / router） |
| L2 | `npm run build` | PASS：Vite 8.3.2，`dist/index.html` 与 hashed JS/CSS |
| L2 | `npm run test:e2e` | PASS：Chromium headless，1 bootstrap smoke；本地 preview，不依赖 backend |
| L2 | `find unm/dist -type f`、源文件和 HTML/构建配置检查 | PASS：dist 仅 HTML、hashed JS/CSS；无公开 `.map`、Service Worker、远程运行时脚本或 ECharts eager import |
| L3（W03 收尾） | `git status --short`、`git diff --check`、改动范围及正式规范路径检查 | PASS：无空白错误；无 `docs/QSP-*.md`、后端、Compose 或后续批次实现改动 |

Initial environment/test failures retained: 初次 `fnm env` 因 `/run/user/1000` 只读失败，改为当前 shell 临时 `XDG_RUNTIME_DIR=/tmp/qsp-fnm-runtime` 后验证通过（ENVIRONMENT_FAILURE）。首次锁文件解析发现 ESLint 10 与 `eslint-plugin-vue` peer 约束不兼容，固定 ESLint 9.39.5 后正常解析（依赖兼容问题，不使用 `--force`）。首次 lint 因格式检查失败，按 Prettier 格式化；首次 Vitest 因 Element Plus CSS 外部依赖解析失败，在 Vitest 中内联该依赖。首次 Playwright 在沙箱中无法启动本地 preview；获执行权限后发现浏览器未安装，下载匹配的 Chromium headless shell 到 `/tmp/qsp-playwright-browsers` 后通过。所有失败均已修复并重跑，不计作 PASS。

Files Created: `unm/.env.example`、`unm/.prettierignore`、`unm/.prettierrc.json`、`unm/eslint.config.js`、`unm/index.html`、`unm/package.json`、`unm/package-lock.json`、`unm/playwright.config.ts`、`unm/tsconfig.json`、`unm/vite.config.ts`、`unm/src/App.vue`、`unm/src/main.ts`、`unm/src/style.css`、`unm/src/router/index.ts`、`unm/src/views/BootstrapView.vue`、`unm/src/bootstrap.test.ts`、`unm/tests/e2e/bootstrap.spec.ts`。
Files Modified: `README.md`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`、`docs/implementation/KNOWN-DEVIATIONS.md`。Removed: `unm/.gitkeep`。

Forbidden Shortcut Check: 未改全局 Node、shell profile、后端行为、Compose 或正式规范；未新增 Service Worker、公开生产 Source Maps、远程运行时 JS、真实 Secret、业务 UI、假交易数据或通用 POST retry；未提交 `node_modules`、未执行破坏性 Git 命令或 commit。

Deferred: W04 Compose；W05 统一验证脚本/CI；W06 正式 Build Identity、manifest 与产物完整性自动检查。当前仅对 W03 产物做人工路径/配置检查，不宣称 W06 已完成。
Deviations: none. Blockers: none. Remaining risk: `npm ci` 显示 ESLint 9 和两个传递依赖的弃用提示；所选 ESLint 9 是当前 `eslint-plugin-vue` peer 兼容版本，后续版本治理应跟踪，不在 W03 越界升级。Playwright 浏览器位于临时目录，新的开发环境需按 README 安装。
Ready For Review: YES — 仅 W03；停止，不执行 W04。

## M0-W04-B01 — blocked preflight

Date: 2026-10-01
Source Revision (base): 355b6e1eb2ab4895a9c3fd3487daf64c54027bfa
Goal: 建立 PostgreSQL 18.x / Redis 8.x 本地 Compose 基础设施与独立 Testcontainers smoke。
Risk: R2
Status: BLOCKED

Entry: Human 确认 W03 已评审、接受、提交及推送，并仅授权 W04。Git 起始工作区干净；`docker/` 只有 `.gitkeep`。已检查 QSP-15C W04 第 87–111、344 节以及相关规范。未发现 SPEC_CONFLICT。

Preflight (2026-10-01):

| 检查 | 结果 |
|---|---|
| `git status --short --branch`、`git diff --stat` | PASS：`main...origin/main`，工作区干净 |
| `ls -la docker` | PASS：仅 `.gitkeep` |
| `docker --version` | PASS：Docker 29.6.1 |
| `docker compose version` | PASS：Compose v5.2.0 |
| `docker info --format ...`（沙箱内与当前用户宿主环境） | ENVIRONMENT_FAILURE：默认 socket `/var/run/docker.sock` 不存在，无法连接 daemon；当前用户宿主环境属于 `docker` 组，不使用 sudo/root |
| `docker manifest inspect postgres:18.1` | PASS：公共镜像 manifest 可查询；这不证明实际 pull 或 daemon 权限 |
| `timeout 20 docker manifest inspect redis:8.2.2` / image pull | ENVIRONMENT_FAILURE：manifest 查询超时（退出码 124）；daemon 不可用，无法进行实际 pull |

QSP-15C 第 110 节要求 Docker 不可用时停止。故未创建 `docker/compose.yml`、`docker/README.md` 或 smoke 测试，未运行 Compose config/up/health/version/stop/restart、PostgreSQL/Redis 连接测试或 Testcontainers。无容器或服务由本次启动；最终 Compose 状态不可查询。无镜像 tag/digest 可作为本批次实施产物报告。未执行 `down -v` 或其他数据删除操作。

Files Modified: `PROJECT_STATUS.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`（仅阻塞与已接受 W03 的跟踪）。Files Created: none。

Failure Classification: ENVIRONMENT_FAILURE。Product failure: 未发现；产品配置尚未实施和验证。Deviations: none。Blocker: 当前用户需有可访问的 Docker daemon 才能继续 W04。Remaining risk: PostgreSQL/Redis 镜像拉取与运行时兼容性尚未验证。未执行 M0-W05，未修改 `docs/QSP-*.md`，未提交代码。

## M0-W04-B01 — resumed execution

Date: 2026-10-01
Source Revision (base): 355b6e1eb2ab4895a9c3fd3487daf64c54027bfa
Goal: 建立 PostgreSQL 18.x / Redis 8.x 本地 Compose 基础设施与独立 Testcontainers smoke。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 在仓库外恢复 Docker daemon，明确要求恢复同一 W04 批次。前述 blocked preflight 记录保留。起始工作区仅有该阻塞记录的四份跟踪文件改动；`docker/` 仅有 `.gitkeep`。`systemctl is-active docker` 为 `active`；`docker version` 客户端/服务端均 29.6.1，`docker info`、`docker ps`、Compose v5.2.0 正常；`/var/run/docker.sock` 存在且当前用户可访问。未使用 sudo/root，未修改 Docker 服务状态。

Implementation: `docker/compose.yml` 固定 `postgres:18.6`、`redis:8.10.2`；Compose 专用 bridge network、仅 `127.0.0.1` 的可覆盖端口、PostgreSQL 开发凭据环境覆盖、PostgreSQL 命名卷、无 Redis 持久化、双方健康检查。无固定全局 container name、admin UI、MQ、业务 Schema 或迁移。`docker/README.md` 与根 README 记录启动、健康、停止及删除本地数据警告。后端 `local` profile 增加 Redis host/port 环境配置（尚无 Redis client）；Maven Failsafe 在 `verify` 中执行 PostgreSQL 18.6 Testcontainers / Flyway / SQL smoke，独立于手动 Compose。Redis Testcontainers smoke 按 QSP-15C 第 102 节在 client 尚未初始化时 deferred。

Images: `postgres:18.6` = `postgres@sha256:5a5a84b19854a9ffaa54082c166ff4ec27473a361e496e5ea167f298f2da9722`；`redis:8.10.2` = `redis@sha256:6f81e8915c60b065a524e6967e0ad1c639ba6efa84d669f823683ea04d9150ee`。两者均已实际 `docker pull` 成功；运行服务版本分别为 PostgreSQL 18.6 与 Redis 8.10.2。

Verification (2026-10-01):

| Level | 命令 / 检查 | 结果 |
|---|---|---|
| L1 | `docker compose -f docker/compose.yml config -q`、`config --images` | PASS：配置有效，仅固定的两张镜像，无 `latest` |
| L1 | `docker pull postgres:18.6`、`docker pull redis:8.10.2`、`docker image inspect` | PASS：镜像拉取及上述 digest 确认 |
| L2 | `docker compose -f docker/compose.yml up -d --wait`、`ps`、`docker inspect` | PASS：两服务 healthy；宿主机仅 `127.0.0.1:5432/6379` 发布 |
| L2 | `pg_isready`、`psql SHOW server_version`、`redis-cli ping`、`redis-cli INFO server` | PASS：PostgreSQL 接受连接、18.6；Redis PONG、8.10.2 |
| L2 | 后端 `local` profile 指向 `127.0.0.1:5432` 启动，`curl /actuator/health` | PASS：Hikari 建立 PostgreSQL 连接，健康端点 `UP`；验证后后端正常停止 |
| L2 | Java 25、Maven Wrapper 执行 `./mvnw -Dmaven.repo.local=/tmp/qsp-m2 verify` | PASS：3 个 unit tests、1 个 PostgreSQL Testcontainers IT；Flyway 执行 0 个业务迁移，SQL 查询确认 18.x |
| L2 | `docker compose restart`、`up -d --wait`、`ps`、PostgreSQL/Redis 再连接 | PASS：重启后双方恢复 healthy；PostgreSQL 18.6，Redis PONG；public 业务表数量 0 |
| L2 | `docker compose down`、`docker compose ps -a`、`docker ps --filter label=com.docker.compose.project=qsp-local`、`docker volume inspect` | PASS：最终无 QSP 容器，PostgreSQL 本地命名卷保留；未运行 `down -v` |
| L3 | `git diff --check`、`git status --short --branch`、`git diff`、正式规范路径与禁止项检查 | PASS：无空白错误；改动仅限 W04 实施/跟踪，`docs/QSP-*.md` 未改，无 `latest` 或禁用服务 |

During implementation, an initial `internal: true` network let both containers become healthy but prevented host port publication. Classification: REGRESSION_CAUSED_BY_BATCH；使用 Compose 专用 bridge network 修正，保留命名卷并重建，最终宿主机端口与 backend 连接验证通过。一次只读 SQL 检查因 shell 引号错误失败，分类 TEST_DEFECT；修正命令后返回 PostgreSQL 18.6 和 0 个 public 表。两项失败均保留在本记录，未作为 PASS 计数。与前述 Docker daemon 缺失的 ENVIRONMENT_FAILURE 是不同尝试。

Files Created: `docker/compose.yml`、`docker/README.md`、`unx/src/test/java/com/qsp/infrastructure/PostgresInfrastructureIT.java`。Files Modified: `README.md`、`unx/pom.xml`、`unx/src/main/resources/application-local.yml`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`。Removed: `docker/.gitkeep`。

Deviations: none。Blockers: none。Remaining risk: Redis client 尚未建立，因此没有 Redis Testcontainers smoke；真实业务 jOOQ Schema/SQL 集成属于后续批次。无真实 secret、业务表/迁移、Market/Strategy/Trading、M0-W05、正式规范改动或 commit。Human 审核控制 W04 接受；未宣告 M0 ACCEPTED。

## M0-W05-B01

Date: 2026-10-01
Source Revision (base): 6065035ba2ab8749a836a9afcf0da711e8c42912
Goal: 建立开发者与 CI 共用的后端、前端及完整验证入口。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 W04 已评审、接受、提交及推送，仅授权 W05。起始 `main...origin/main`，工作树干净；`scripts/` 只有 `.gitkeep`，没有 CI workflow。已检查 QSP-15C W05 第 112–139、345 节及本批次相关的 QSP-00/01/02、12K/12L/12N/14Q、15A/15B。无 SPEC_CONFLICT。

Implementation: `verify-backend.sh` 检查 Java/JDK 25 后运行项目内 `./mvnw verify`，其 Maven lifecycle 包含 unit test、打包及 PostgreSQL 18.6 Testcontainers/Flyway 集成测试；`verify-frontend.sh` 检查 Node 24/npm 11 后运行 `npm ci`、lint、typecheck、unit test、build；`verify-all.sh` 顺序调用两者。所有脚本 `set -euo pipefail`、无测试重试或忽略失败。CI 采用两个独立 GitHub Actions job，固定 Java 25、Node 24.21.0、action commit SHA，后端在有 Docker Engine 的 Ubuntu 24.04 runner 检查 `docker info` 后执行同一脚本；只读 token 权限、无业务 secret 或部署。Compose 启停继续使用 W04 命令，W05 增加 Docker/Compose 可用性检查和 README 验证说明。W06 build identity 未实施。

Verification (2026-10-01):

| Level | 实际命令 / 检查 | 结果 |
|---|---|---|
| L1 | `bash -n scripts/*.sh`、YAML parse、`docker compose -f docker/compose.yml config --quiet` | PASS：脚本语法、两个 CI job、Compose 配置有效 |
| L1 | Java 25.0.4、Node 24.21.0/npm 11.19.0 执行 `scripts/check-toolchain.sh java/node` | PASS |
| L1 | `scripts/check-toolchain.sh docker`（当前用户可访问 Docker 的环境） | PASS：Docker Engine 29.6.1 可连接、Compose v5.2.0 |
| L2 | `scripts/verify-backend.sh`（当前用户可访问 Docker 的环境） | PASS：3 unit tests、1 PostgreSQL 18.6 Testcontainers IT，0 failures/errors/skips；Maven BUILD SUCCESS |
| L2 | `scripts/verify-frontend.sh` | PASS：`npm ci` 从 lockfile 安装 323 packages；lint、typecheck、2 unit tests、Vite production build |
| L3 | `scripts/verify-all.sh`（当前用户可访问 Docker 的环境） | PASS：上述 backend 与 frontend 流程再次完整通过 |
| L1 | `PATH=/usr/bin:/bin scripts/verify-frontend.sh` | 预期失败：检测到 Node 22.22.2 并返回 1，未启动 npm 安装或测试 |

Environment failure preserved: 首次 `fnm env` 因沙箱中的 `/run/user/1000` 只读失败，按现有 README 指引设置 `XDG_RUNTIME_DIR=/tmp/qsp-fnm-runtime` 后 Node 24 检查通过。首次 Maven Wrapper 默认尝试写只读的用户 `~/.m2`，按 W02 既有环境设置 `MAVEN_USER_HOME=/tmp/qsp-maven-home`、`MAVEN_OPTS=-Dmaven.repo.local=/tmp/qsp-m2`。首次 `scripts/verify-backend.sh` 中 3 个 unit tests 通过，但 Testcontainers 因沙箱禁止连接 `/var/run/docker.sock` 而失败，脚本返回 1；`docker info` 及同一脚本在当前用户可访问 Docker 的执行环境中成功。上述均为 ENVIRONMENT_FAILURE，非产品测试失败；没有使用 sudo、启动 daemon、设置开机自启、跳过测试或修改断言。

CI workflow 尚未提交/推送，因此 GitHub hosted runner 上实际 job 结果 NOT RUN；本地等价命令和 Docker/Testcontainers 已验证，不能把本地 PASS 写成远端 CI PASS。无生产凭据、Live 订单、业务功能、正式规范改动、自动重试或构建身份变更。Deviations: none。Blockers: none。Remaining risk: 远端 runner 的首次执行仍需确认，见 RISK-REGISTER CI-01。Human 审核控制批次接受；未宣告 M0 ACCEPTED。

Files Created: `scripts/check-toolchain.sh`、`scripts/verify-backend.sh`、`scripts/verify-frontend.sh`、`scripts/verify-all.sh`、`.github/workflows/ci.yml`。
Files Modified: `README.md`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`、`docs/implementation/KNOWN-DEVIATIONS.md`。
Ready For Review: YES — 仅 W05；停止，不执行 W06，不提交。

### M0-W05-B01 — Human acceptance and remote CI

Date: 2026-10-01
Human decision: M0-W05-B01 ACCEPTED。W05 已提交并推送；已推送的 GitHub Actions `backend-quality` PASS、`frontend-quality` PASS、整体 workflow Success（由 Human 报告）。上方实施时“远端 CI NOT RUN”是当时状态，现已由该后续验证解决；RISK-REGISTER CI-01 关闭。M0 仍为 IN_PROGRESS，下一批次 M0-W06-B01 为 READY、尚未启动。本次仅更新追踪记录，未改源代码、CI 配置或正式规范。

## M0-W06-B01

Date: 2026-10-01
Source Revision (base): a4db273a01d8fc8c365995c0eeb460e02d733387
Status: COMPLETED_READY_FOR_REVIEW
Risk: R2

Entry: Human 确认 W01–W05 接受及 W05 远端 CI PASS，仅授权 W06。起始 `main...origin/main` 且工作树干净，已核对 QSP-15C W06 与 QSP-12N/14N/14Q；无 SPEC_CONFLICT。Java 25.0.4、Node 24.21.0、npm 11.19.0 已验证。Git 基准 SHA 如上；旧 `target/`/`dist/` 为忽略的本地输出，原代码无构建标识或 dirty 检测；锁文件已提交、Vite manifest 未启用、sourcemap 已关闭、无 Service Worker。

Implementation: 后端验证入口生成 `target/qsp-build-info.json` 和 jar 内仅三项安全字段的资源，Actuator info 只公开 applicationVersion/sourceRevision/buildIdentityHash；Maven dependency tree 与 POM/树 SHA-256 证据放在 `target/`。前端 `npm ci` 继续以已提交 `package-lock.json` 为权威，Git checkout 中锁文件与 HEAD 不一致即失败；生产构建生成 Vite manifest、`unm/target/` 完整 build info，以及 `unm/dist/` 仅三项字段的公开投影，bootstrap 页仅读取该投影。`verify:dist` 检查 HTML、manifest 引用、全部 JS/CSS 的哈希文件名、无 map/SW/明显 fixture/远程脚本。前端验证入口还执行辅助性的已跟踪源码/配置明显凭据模式检查；此轻量检查不是完整 secret scanner。构建标识输入为固定顺序、NUL 分隔的 UTF-8 字段并取 SHA-256；`builtAt` 为 UTC 观测元数据，不参与哈希。未提交含时间戳产物。

Verification: `scripts/verify-backend.sh` PASS：4 个单元测试及 1 个 PostgreSQL 18.6 Testcontainers IT，Maven verify 与 dependency:tree 均成功；`scripts/verify-frontend.sh` PASS：npm ci、lint、typecheck、2 个 Vitest 测试、1 个 Node hash 测试、Vite 构建、verify:dist。两端元数据记录真实 SHA 与 DIRTY；POM、锁文件和依赖树哈希与原文件重新计算一致。两次生成时 builtAt 改变而哈希不变。受控插入 `dist/assets/app.js` 使 verify:dist 非零失败，移除后重新 PASS。`git diff --check` PASS。

失败记录：首次 Maven Wrapper 默认访问只读 `~/.m2`，沿用 `/tmp` Maven 缓存环境解决；初次新增 antrun 插件在沙箱中无法解析，改为不增加插件依赖的现有验证入口；首次后端 verify 在沙箱中因 Docker socket 权限失败，在当前用户宿主权限下同一入口 PASS，分类 ENVIRONMENT_FAILURE。前端旧占位文案测试及 lint/Prettier 问题由本批次修正，分类 REGRESSION_CAUSED_BY_BATCH。一次从 `unm/` 使用错误相对路径调用根验证脚本返回 127，分类 TEST_DEFECT，根目录重跑通过。以上失败未当作 PASS。

Files: `scripts/check-obvious-secrets.sh`、`scripts/generate-backend-build-info.sh`、`scripts/verify-backend.sh`、`scripts/verify-frontend.sh`、`unx/src/main/java/com/qsp/BuildIdentityInfoContributor.java`、`unx/src/test/java/com/qsp/BuildIdentityInfoContributorTest.java`、`unm/package.json`、`unm/vite.config.ts`、`unm/scripts/*`、`unm/src/views/BootstrapView.vue`、`unm/src/bootstrap.test.ts`、`README.md` 及实施跟踪。正式 `docs/QSP-*.md` 未改；无 commit、部署、M0-EXIT 或 M1 工作。

Deviations: none。Blockers: none。Remaining risk: 当前工作树为 DIRTY，CLEAN 产物须待 Human 审核/提交后的 CI 构建验证；本地沙箱内无法运行 Docker Testcontainers，宿主当前用户执行已通过。W06 待 Human 审核，不宣告 M0 ACCEPTED。

## M0-EXIT-B01 — Milestone Exit Review

Date: 2026-10-01
Source Revision (reviewed): `0da3666a5f2d9423e723841135f83b2b7e4eb6d7`
Status: REWORK_REQUIRED
Risk: R2

Entry: Human 确认 W01–W06 和最新推送的 GitHub Actions workflow 均通过。入口 `git status --short` 与 `--porcelain` 为空；仓库 `qsp`、`unm/`、`unx/`、README、AGENTS、实现追踪及 Wrapper/lockfile 均存在。先前追踪文件未反映 W06 Human 通过，现按本次 Human 确认更新。

Attempt 1 (previous turn): BLOCKED / ENVIRONMENT_FAILURE。Codex 沙箱中 `docker info` 因 `/var/run/docker.sock` permission denied 失败；按 Human 指示停止，未将其归为 QSP 产品故障。

Attempt 2: Human 在常规主机 Shell 独立验证 Docker daemon 和当前用户权限。Codex 沙箱内重试 `docker info`、`docker ps` 仍 permission denied，`docker compose version` 成功；申请并获得当前用户 Docker 执行权限后，`docker info`、`docker ps` 成功。未使用 sudo/root，未改变 Docker 配置、用户组或 daemon 自启状态。

Verification: Java/javac 25.0.4、Maven Wrapper 3.9.14、Node 24.21.0、npm 11.19.0。`./mvnw verify` PASS（4 unit、1 PostgreSQL 18.6 Testcontainers IT，0 failures/errors/skips）；`scripts/verify-backend.sh` 与 `scripts/verify-all.sh` 均 PASS。前端 `npm ci`、lint、typecheck、Vitest 2 tests、Node hash test、Vite 8.3.2 build、`verify:dist` 与完整脚本均 PASS。Playwright `npm run test:e2e` 在获批上下文及现有 `/tmp/qsp-playwright-browsers` 中实际运行并 FAIL：`unm/tests/e2e/bootstrap.spec.ts:8` 期待旧文案 `Build identity pending M0-W06`，生产页实际显示真实构建身份。分类 TEST_DEFECT；未跳过或弱化测试。

Infrastructure: Compose config PASS；PostgreSQL `18.6`、Redis `8.10.2` 运行并 Healthy，实际 `SHOW server_version` 与 `redis-cli INFO server` 匹配，端口仅绑定 localhost。`docker compose down` 后命名卷 `qsp-local_postgres_data` 保留。Compose 停止后 Testcontainers 仍独立启动 PostgreSQL `18.6` 并通过 Flyway 空迁移 smoke（独立临时端口 `32783` / `32785`，非 Compose `5432`）。

Runtime/identity/safety: 后端 JAR 启动成功，`/actuator/health` UP、`/actuator/info` 仅含真实安全构建字段，`/actuator/env` 404。两端 build info 均指向本次 HEAD 且 CLEAN；重新计算的 backend/frontend SHA-256 身份、POM/dependency tree/lockfile SHA-256 均一致。Vite manifest、哈希 JS/CSS、dist 完整性 PASS，无公开 map、Service Worker、Workbox 或远程运行时脚本。明显凭据检查 PASS；默认 Live false、无业务/Live 实现。远端 CI 绿色由 Human 确认，仓库 workflow 两个 job 使用 Java 25/Node 24、只读权限且无自动重试。

Environment notes: Maven Wrapper 首次写 `~/.m2` 遇沙箱只读，沿用 W05/W06 的 `/tmp` Maven 缓存；Playwright 首次在沙箱内无法启动本地预览服务，获批上下文中又因默认浏览器缓存缺失失败，设置已有 `/tmp` 浏览器缓存后用例运行并揭示真实 TEST_DEFECT。这些环境事件均未记作产品测试通过。

Output: `M0-COMPLETION-REPORT.md`。唯一当前退出驳回项为 Playwright smoke TEST_DEFECT；M0 Exit 需返工，M0 仍 IN_PROGRESS，未进入 M1、未提交、未宣告 ACCEPTED。

### M0-EXIT-B01 — Attempt 3 rework and resumed exit verification

Date: 2026-10-01
Source Revision: `0da3666a5f2d9423e723841135f83b2b7e4eb6d7`
Status: READY_FOR_REVIEW（待 Human 审核；不代表 M0 ACCEPTED）

Scope: 保留 Attempt 1 BLOCKED / ENVIRONMENT_FAILURE 与 Attempt 2 REWORK_REQUIRED / TEST_DEFECT 历史。先阅读现行 bootstrap 页面、Playwright 测试及 QSP-15C W06、QSP-14Q runtime identity 条款。仅修改 `unm/tests/e2e/bootstrap.spec.ts` 的旧占位文案断言，改为验证页面标题、引导文案及三个公开的运行时构建身份字段，采用值格式匹配而非固定 SHA 或 builtAt。未修改产品代码、正式规格、依赖或 CI。

Verification: L1 单个 Playwright smoke PASS（1 test）。首次新正则未容纳模板首尾空白而失败，修正测试正则后 PASS；首次 L2 lint/Prettier 发现新测试格式问题，格式化后遇错即停重跑 L2：lint、typecheck、Vitest 2 tests、Node identity test、build、verify:dist、Playwright 1 test 全部 PASS。前两次调试失败未被记作通过、未重试以掩盖缺陷或延长超时。

Full Exit: `scripts/verify-all.sh` PASS：Java/javac 25.0.4，Maven Wrapper 3.9.14，4 unit + 1 PostgreSQL 18.6 Testcontainers/Flyway IT，Node 24.21.0/npm 11.19.0，npm ci 323 packages，前端 lint/typecheck/test/build/verify:dist PASS。运行此入口时 Compose 已停止，Testcontainers 使用独立临时端口 32787。Docker 29.6.1/Compose v5.2.0 可用，Compose config PASS；随后 PostgreSQL 18.6/Redis 8.10.2 均 Healthy，实际运行版本匹配，最后 `down` 保留 `qsp-local_postgres_data`。后端 JAR health UP、info 只公开安全构建字段、env 404，进程已停止。

Identity/Safety: 两端构建身份源修订为真实 HEAD，工作树因本次未提交改动如实为 DIRTY；重新计算身份哈希、POM/dependency tree/lockfile 哈希与输出一致。Vite manifest、内容哈希资源、dist integrity PASS；明显凭据检查 PASS；无公开 sourcemap、Service Worker、Workbox、远程运行时脚本、业务模块或 Live 订单能力。默认 Live false。CI workflow 未变；此前最新远端绿色由 Human 确认，本次未声称新远端 CI 结果。

Tracking: 已更新 PROJECT_STATUS、WORK-QUEUE、MILESTONE-PLAN、RISK-REGISTER、KNOWN-DEVIATIONS 和 M0-COMPLETION-REPORT。无环境 blocker 或未解决的 M0 Exit 驳回项；剩余限制为改动未提交、远端 CI 对这些改动尚无新运行记录。未提交、未进入 M1、未宣告 M0 ACCEPTED。

### M0-EXIT-B01 — Final post-commit confirmation and Human acceptance

Date: 2026-10-01
Accepted Revision: `61c58ba7b5e43cbe5a4340204e8be04477baf58c`
Human decision: M0 ACCEPTED；M0-EXIT-B01 ACCEPTED。

Final candidate was committed and pushed by Human. Post-commit verification on CLEAN working tree: corrected Playwright bootstrap smoke PASS（1/1）；`scripts/verify-all.sh` PASS（含 PostgreSQL 18.6 Testcontainers）；`npm run verify:dist` PASS。两端 BuildIdentity 的 sourceRevision 均等于接受的 HEAD，sourceTreeState 均为 CLEAN；确定性哈希、POM/dependency-tree/lockfile 哈希匹配。无公开 sourcemap、Service Worker、远程运行时 JS 或 blocker。针对该 revision 的 GitHub Actions PASS 由 Human 单独确认。

保留先前 Attempt 1 BLOCKED / ENVIRONMENT_FAILURE、Attempt 2 REWORK_REQUIRED / TEST_DEFECT、Attempt 3 READY_FOR_REVIEW 原始记录。本次仅更新实现追踪状态；M1 NOT_STARTED，M1-W01-B01 READY 仅作为建议的下一批次，本次未执行。

## M1-W01-B01 — Module Skeleton

Date: 2026-10-01
Source Revision (base): `a592cb322445b58efd1d1bbb141bd533bc72e4b2`
Risk: R2 HIGH
Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）

Entry: M0 已由 Human 接受，接受 revision 为 `61c58ba7b5e43cbe5a4340204e8be04477baf58c`。工作树 CLEAN；`com.qsp.QspApplication` 存在；Spring Modulith BOM 为 2.1.1。QSP-01 与 QSP-15D 模块清单和声明要求一致，本地 2.1.1 JAR 提供 `@ApplicationModule`、`@NamedInterface` 以及用于检查模块发现结果的 API。

Scope: 为 11 个业务模块和 2 个技术模块新增 57 个 `package-info.java`。每个业务模块有根包及 `api/application/domain/internal`；`api` 声明为 named interface，`internal` 不导出。技术模块只建立根包。扩展现有 `ModularityTest`，断言 13 个模块均被发现、业务/技术分组、`api` 导出、`internal` 未导出、包形态和不存在 `com.ai.qsp`。未新增业务类、公共契约、迁移、前端代码或新架构框架。

Requirements: QSP-15D 第 7–28 节，尤其 M1-W01-B01；QSP-01 第 7–16 节；QSP-15A/15B 的批次和验证要求。

Verification:

| Level | Command / check | Result |
|---|---|---|
| Environment | Java / javac 25.0.4 | PASS |
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dtest=ModularityTest test` | PASS：3/3，包含模块发现与既有 `verify()` |
| L2 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 test` | PASS：6/6 |
| L3 attempt 1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` | ENVIRONMENT_FAILURE：沙箱拒绝访问 `/var/run/docker.sock`，PostgreSQL Testcontainers 未启动；单元测试 6/6 PASS |
| L3 attempt 2 | 相同 `verify` 命令，在获批 Docker socket 访问的执行上下文运行 | PASS：单元测试 6/6、PostgreSQL 18.6 Testcontainers 集成测试 1/1、Flyway 空基线、构建成功 |

最终仅调整 W01 包形态测试，使其不限制后续批次在模块内添加正式业务类；随后在获批上下文重跑同一 `verify` 命令，单元测试 6/6、PostgreSQL 集成测试 1/1，再次 PASS。

以上 Maven 命令均使用仓库 Maven Wrapper、Java 25 和已有 `/tmp` Maven 缓存；未安装全局工具。首次 L3 环境失败保留，未视作产品失败或伪造通过。最终改动未提交，M1-W01-B01 待 Human 审核。M1-W02-B01 和后续批次未执行。

### M1-W01-B01 — Human acceptance

Date: 2026-10-01。Human 确认 M1-W01-B01 已通过审核、提交并推送，远端 CI 绿色；当前 HEAD 为 `ed5304354510c2f622f065cfeadf8f91d23782a5`，工作树在 M1-W02-B01 入口为 CLEAN。状态更新为 ACCEPTED。原实施与环境失败历史保留。

## M1-W02-B01 — Spring Modulith Boundary Tests

Date: 2026-10-01
Source Revision (base): `ed5304354510c2f622f065cfeadf8f91d23782a5`
Risk: R2 HIGH
Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）

Entry: M1-W01-B01 已由 Human 接受、提交推送且远端 CI 绿色；入口 `main` 工作树干净。既有 13 个模块包元数据和 `ModularityTest` 仅验证发现、包形态及当前有效树。Spring Modulith 2.1.1 本地 API 支持 `verify()`、`detectViolations()` 和显式 Test ImportOption；ArchUnit 1.4.2 已由 Modulith 间接提供，本批添加直接 TEST 依赖以固定架构规则编译契约。

Scope: 保留真实树的 `ApplicationModules.of(QspApplication.class).verify()`；新增三个独立 test-scope Modulith 夹具，分别证明模块环、跨模块 internal、越过 allowed named interface 会被拒绝。ArchUnit 用同一组规则检查生产类与独立 test-scope 负向夹具：domain 到 Web/Controller、Servlet、jOOQ、全局 infrastructure；common 到 11 个业务模块；Controller/Web 到 internal。生产扫描排除 test classes；没有非法生产类。新增简明模块边界文档。无业务能力、QspClock、迁移、端点、仓储或前端改动。

Verification (Java 25.0.4、仓库 Maven Wrapper、已有 `/tmp/qsp-m2` 缓存)：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dtest=ModularityTest,LayerArchitectureTest test` | PASS：8/8；三个 Modulith 与六个 ArchUnit 负向类别均检出预期违规 |
| L2 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 test` | PASS：11/11，包含 M0/M1-W01 回归 |
| L3 attempt 1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` | ENVIRONMENT_FAILURE：11 个单元测试全部 PASS；沙箱拒绝 `/var/run/docker.sock`，PostgreSQL Testcontainers IT 无法启动 |
| L3 attempt 2 | 相同 `verify` 命令，在获批 Docker socket 执行上下文 | PASS：11 个单元测试及 PostgreSQL 18.6 Testcontainers/Flyway 集成测试 1/1 |

初次 Maven Wrapper 尝试因默认 `~/.m2/wrapper` 只读而失败，改用既有 `/tmp/qsp-maven-home`；分类 ENVIRONMENT_FAILURE。首次 POM 构建因新 ArchUnit 直接依赖缺版本而失败，固定至既有传递版本 1.4.2；分类 REGRESSION_CAUSED_BY_BATCH。首次架构定向测试发现 test fixtures 未被 Modulith 默认导入、当前没有 Controller 导致 ArchUnit 空来源，以及 named interface 错误文本与断言不一致；均为新增测试自身缺陷，分类 TEST_DEFECT，修复后 L1 PASS。未禁用测试或放松违规判定；仅 Controller/Web 来源在当前无生产类时允许空集合，未来加入类后规则仍生效。

Deviations: none。Blockers: none。Remaining risk: 当前业务模块仍只有包元数据；真实业务类进入后，门禁将首次评估实际依赖。风险见 RISK-REGISTER。

Files Created: `unx/src/test/java/com/qsp/architecture/LayerArchitectureTest.java`、`unx/src/test/java/architecturefixture/` 下 21 个测试夹具文件、`docs/backend/MODULE-BOUNDARIES.md`。
Files Modified: `unx/pom.xml`、`unx/src/test/java/com/qsp/architecture/ModularityTest.java`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`。
正式 `docs/QSP-*.md` 未改；没有 commit。下一批为 M1-W03-B01，仅在本批 Human Review 后执行。M1 保持 IN_PROGRESS，M2 保持 NOT_STARTED。

### M1-W02-B01 — Human acceptance

Date: 2026-10-01。Human 确认 M1-W02-B01 已通过审核、提交推送，远端 CI 绿色；M1-W03-B01 入口 HEAD 为 `25c36f93a4ffe0f05ac5b3599414e01aab487992`，工作树 CLEAN。状态更新为 ACCEPTED，原实施和环境失败历史保留。

## M1-W03-B01 — QspClock & Time Foundation

Date: 2026-10-01
Source Revision (base): `25c36f93a4ffe0f05ac5b3599414e01aab487992`
Risk: R2 HIGH
Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）

Entry: M1-W02-B01 已由 Human 接受、提交推送且远端 CI 绿色；入口 `main` 工作树干净。生产源码未发现 `Instant.now()`、`System.currentTimeMillis()`、`LocalDateTime.now()`、`ZonedDateTime.now()`、`OffsetDateTime.now()` 或 `Clock.system*` 调用；无既有 QspClock、Jackson 时间自定义配置或业务时间代码。Java/javac 为 25.0.4，仅使用仓库 Maven Wrapper。

Scope: 在 `common.time` 新增 `QspClock.now(): Instant`，以 Modulith named interface 公开共享契约；在 `infrastructure.time` 新增唯一 `@Component` 生产实现，封装 `Clock.systemUTC()`。测试源码新增可固定及显式推进的 `MutableTestQspClock`，不会注册成生产 Bean。测试验证固定时间、推进、生产 UTC 时钟、Spring 单 Bean、ISO-8601 `Instant` 序列化与反序列化、默认 JVM 时区独立性；时区测试在 `finally` 恢复全局状态并以 JUnit resource lock 标记。ArchUnit 规则禁止 domain/application 直接调用四种墙钟 API，独立负向夹具证明规则有效。`docs/backend/TIME-CONVENTIONS.md` 记录 UTC、`Instant`、LocalDateTime 限制、`TIMESTAMPTZ` 方向及非单调时间限制。现有 Spring Jackson 默认配置经测试满足时间 JSON 要求，因此未增加配置。

Verification（Java 25.0.4、仓库 Maven Wrapper、已有 `/tmp/qsp-m2` 缓存）：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dtest=MutableTestQspClockTest,TimeFoundationTest,LayerArchitectureTest test` | PASS：8/8，涵盖固定、推进、UTC、Spring Bean、JSON、时区与架构规则 |
| L2 attempt 1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 test` | REGRESSION_CAUSED_BY_BATCH：新增 `QspClock` 未经 Modulith named interface 导出，W02 模块门禁检出；17 tests 中 1 error。新增 `common.time` named interface 后修复 |
| L2 attempt 2 | 相同 `test` 命令 | PASS：17/17，包括 M1-W01/W02 模块及架构回归 |
| L3 attempt 1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` | ENVIRONMENT_FAILURE：17 单元测试 PASS；沙箱无 Docker socket 权限，PostgreSQL Testcontainers 未能启动 |
| L3 attempt 2 | 相同 `verify` 命令，在获准 Docker socket 的执行上下文运行 | PASS：17 单元测试及 1 个 PostgreSQL 18.6 Testcontainers/Flyway 集成测试，构建成功 |

Files Created: `unx/src/main/java/com/qsp/common/time/QspClock.java`、`unx/src/main/java/com/qsp/common/time/package-info.java`、`unx/src/main/java/com/qsp/infrastructure/time/SystemQspClock.java`、`unx/src/test/java/com/qsp/common/time/MutableTestQspClock.java`、`unx/src/test/java/com/qsp/common/time/MutableTestQspClockTest.java`、`unx/src/test/java/com/qsp/TimeFoundationTest.java`、`unx/src/test/java/architecturefixture/time/market/domain/DirectWallClockUse.java`、`docs/backend/TIME-CONVENTIONS.md`。
Files Modified: `unx/src/test/java/com/qsp/architecture/LayerArchitectureTest.java`、`unx/src/test/java/com/qsp/architecture/ModularityTest.java`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`。

No business behavior, schema, API endpoint, financial policy, NTP, exchange offset, ClockHealth, ClockSafety or later batch was added. No `docs/QSP-*.md` changed. No `Thread.sleep` in deterministic time tests. No commit. Deviations: none. Blockers: none. Remaining risks: 当前架构规则针对 domain/application 包，后续实际业务类进入时持续由门禁验证；PostgreSQL 实际时间列映射留待 W05。M1 保持 IN_PROGRESS，M2 保持 NOT_STARTED。下一批 M1-W04-B01 仅在 W03 Human Review 后执行。

### M1-W03-B01 — Human acceptance

Date: 2026-10-02。Human 确认 M1-W03-B01 已通过审核、提交推送，远端 CI 绿色；M1-W04-B01 入口 HEAD 为 `4ad1f097efb80bb5a95c56fbe007e92a51538c64`，工作树 CLEAN。状态更新为 ACCEPTED；原实施及失败历史保留。

## M1-W04-B01 — Decimal / JSON Financial Representation Policy

Date: 2026-10-02
Source Revision (base): `4ad1f097efb80bb5a95c56fbe007e92a51538c64`
Risk: R3 CRITICAL
Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）

Entry: W03 已获 Human 接受，提交推送且远端 CI 绿色；入口 `main` 工作树 CLEAN。生产源码无 BigDecimal、double/Double、float/Float、setScale、Jackson 自定义或 OpenAPI 工具。现有 Spring 管理的 `JsonMapper` 已覆盖 Instant JSON。使用 Java 25.0.4、仓库 Maven Wrapper。

Scope: 新增 `DecimalStrings`，以 `^-?(0|[1-9][0-9]*)(\\.[0-9]+)?$` 严格解析并用纯十进制格式输出；零与负零 canonical 为 `"0"`，非零保留 scale。新增 Spring 自动注册的 Jackson Decimal 模块，对 BigDecimal 输出 JSON 字符串、仅接受 JSON 字符串输入。正反测试覆盖高精度、JS 不安全范围、非法词法、JSON 数字、科学计数法和 Instant 回归。`DECIMAL-CONVENTIONS.md` 记录 Java/SQL/API 表示与未来 OpenAPI 方向。无业务对象、schema、全局 scale/舍入或 OpenAPI 依赖。

Verification（Java 25.0.4、仓库 Maven Wrapper、已有 `/tmp/qsp-m2` 缓存）：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dtest=DecimalRepresentationTest,TimeFoundationTest test` | PASS：9/9，包含 Decimal 正反路径和 Instant 回归 |
| L2 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 test` | PASS：22/22，含 W01/W02 架构、W03 QspClock 回归 |
| L3 attempt 1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` | ENVIRONMENT_FAILURE：22 个单元测试 PASS；沙箱拒绝 Docker socket，PostgreSQL Testcontainers 无法启动 |
| L3 attempt 2 | 相同 `verify` 命令，在获准 Docker socket 的执行上下文运行 | PASS：22 个单元测试及 PostgreSQL 18.6 Testcontainers/Flyway 集成测试 1/1 |

Architecture guard: 未添加针对空金融包的虚假规则；没有具体金融类可界定可靠的字段范围。后续模块引入金融字段时添加窄规则，记为 M1-DEC-01。OpenAPI：仓库无生成工具，本批不适用。偏差：无。Blockers：无。残留风险：同一 Spring JSON mapper 若未来用于非 API BigDecimal 文档，应审查表示合同。未提交、未改 `docs/QSP-*.md`。M1 保持 IN_PROGRESS，M2 保持 NOT_STARTED；下一批 M1-W05-B01 仅在 Human Review 后执行。

Files Created: `unx/src/main/java/com/qsp/common/decimal/DecimalStrings.java`、`unx/src/main/java/com/qsp/common/decimal/package-info.java`、`unx/src/main/java/com/qsp/infrastructure/decimal/DecimalJsonModule.java`、`unx/src/test/java/com/qsp/DecimalRepresentationTest.java`、`docs/backend/DECIMAL-CONVENTIONS.md`。
Files Modified: `PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`。

### M1-W04-B01 — Human acceptance

Date: 2026-10-02。Human 确认 M1-W04-B01 已通过审核、提交推送，远端 CI 绿色；接受 revision `2b83ce2d18ef18d542a6530e78008eb637622bfa`。原实施及验证历史保留；W05 入口工作树 CLEAN。

## M1-W05-B01 — Flyway / jOOQ / Persistence Foundation

Date: 2026-10-02。Base revision: `2b83ce2d18ef18d542a6530e78008eb637622bfa`。Risk: R3 CRITICAL。Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）。

Entry: 已读取 INDEX、15A/15B/15D 与本批相关 01、12I/J/K/M/N；核对源码、迁移目录、POM、数据源、模块边界、W03/W04 约定及追踪文件。既有迁移仅 `.gitkeep`，无已共享版本迁移。Flyway 12.4.0、jOOQ 3.21.7 由 Spring Boot 4.1.1 管理。初始沙箱 Maven `~/.m2` 只读、Docker socket 不可访问，沿用 `/tmp` Maven 缓存并在获准上下文以当前用户运行 Testcontainers；未用 sudo/root 或修改 Docker 配置。无 SPEC_CONFLICT。

Scope: `V001__persistence_baseline.sql` 仅登记版本，无业务 schema。jOOQ 生成使用**提交源码 + 构建一致性校验**策略：`scripts/generate-jooq.sh` 在一次性 PostgreSQL 18.6 上执行 Flyway migrate/validate 后生成 `com.qsp.infrastructure.jooq.generated`；`verify` 的 `JooqGenerationIT` 在另一个一次性迁移库重生并逐文件比较。当前生成模型仅包含 Flyway 历史表。`PostgresInfrastructureIT` 验证清空数据库迁移、checksum、Flyway validate、jOOQ 类型化查询、默认 READ COMMITTED、事务提交/回滚，以及测试临时表上的 Instant/TIMESTAMPTZ 和 BigDecimal/NUMERIC 精确往返。ArchUnit 扩展禁止 domain/application/API/web/controller 使用 jOOQ，仅允许内部持久化与技术基础设施生成代码；负向夹具证明违规被拒。`PERSISTENCE-CONVENTIONS.md` 固定边界和事务规范。未增加生产 Repository，因为尚无业务持久化用例。

Verification（Java 25.0.4、仓库 Maven Wrapper、PostgreSQL 18.6 Testcontainers）：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dit.test=PostgresInfrastructureIT,JooqGenerationIT verify` | PASS：22 个现有单元测试及 2 个 PostgreSQL 集成测试；迁移、validate、生成一致性、事务与精度往返 |
| Independent generation | `scripts/generate-jooq.sh` | PASS：独立一次性迁移库生成，7 个生成文件无差异 |
| L2 | `./mvnw -o test` | PASS：22/22，包含 W01–W04 回归及架构负向夹具 |
| L3 | `./mvnw -o verify` | PASS：22/22 单元测试、2/2 PostgreSQL 集成测试；构建成功 |

Flyway `validate` 经集成测试在一次性 PostgreSQL 库实际执行，等价于针对该库的 `flyway:validate`，未使用开发者数据库。未执行独立 `flyway:validate` Maven goal。无 H2、业务表、业务行为、schema reset、开发者本地 DB 依赖、JPA 平行持久化或 W07 表。网络调用不得位于事务内已文档化为架构审查约束；没有真实外部网关可建立可靠静态测试，记录风险 M1-PERSIST-01。无正式规格改动、无 commit。M1 IN_PROGRESS，M2 NOT_STARTED；下一批 W06 仅在 W05 Human Review 后开始。

Files Created: `unx/src/main/resources/db/migration/V001__persistence_baseline.sql`、`unx/src/main/java/com/qsp/infrastructure/jooq/generated/`（7 个生成文件）、`unx/src/test/java/com/qsp/infrastructure/JooqGenerationIT.java`、`scripts/generate-jooq.sh`、`docs/backend/PERSISTENCE-CONVENTIONS.md`。
Files Modified: `unx/pom.xml`、`unx/src/test/java/com/qsp/infrastructure/PostgresInfrastructureIT.java`、`unx/src/test/java/com/qsp/architecture/LayerArchitectureTest.java`、`unx/src/test/java/architecturefixture/rules/market/web/MarketController.java`、`PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`docs/implementation/WORK-QUEUE.md`、`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`。

### M1-W05-B01 — Human acceptance

Date: 2026-10-02。Human 确认 M1-W05-B01 已通过审核、提交推送，远端 CI 绿色；接受 revision `fe0be8d0e2371286aa6adda378b1f57c8e83162c`。原实施及验证历史保留；W06 入口工作树 CLEAN。

## M1-W06-B01 — API Error / Request Context / Cursor Foundation

Date: 2026-10-02。Base revision: `fe0be8d0e2371286aa6adda378b1f57c8e83162c`。Risk: R2 HIGH。Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）。

Entry: Human 确认 W05 已接受、推送、远端 CI 绿色；Git 初始干净。读取 AGENTS、INDEX、15A/15B/15D W06、12I、12A Actor 分离及 12K 相关条款，检查既有时间、Decimal、架构、持久化与跟踪文件。无 SPEC_CONFLICT。范围限定为同步 Servlet API 传输基础，无业务 Endpoint。

Scope: `RequestContextFilter` 对每次 HTTP 请求生成服务端权威 UUID requestId，合法小写 UUID correlationId 可沿用，缺失/畸形/超长则生成；两个响应头始终返回。MDC 在 `finally` 清理。统一 QSP-12I 错误 DTO、字段验证、not-found、conflict、非法 Cursor/Revision/page size 与内部异常安全映射。内部异常日志保留堆栈帧与关联 MDC，但不打印可能携带 SQL/secret 的异常消息。Cursor 为版本化 Base64URL token 加 SHA-256 校验和；Revision 为非负 long；页大小默认 50、上限 200。复用 QspClock、Instant 与 DecimalString JSON 映射。ArchUnit 增加 Web/controller 不依赖 domain 的门禁及负向夹具。`docs/backend/API-FOUNDATION.md` 记录合同和后续边界。

Verification（Java 25.0.4、项目 Maven Wrapper、`/tmp/qsp-m2` 离线缓存）：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dtest=ApiFoundationMvcTest,ApiPrimitivesTest,LayerArchitectureTest test` | PASS：10/10；请求/关联 ID、MDC 生命周期、错误安全、Cursor/Revision/page size、架构负向夹具 |
| L2 | `./mvnw -o test` | PASS：29/29；W01–W05 架构、时间与 Decimal 回归 |
| L3 attempt 1 | `./mvnw -o verify`（沙箱） | ENVIRONMENT_FAILURE：29 个单元测试通过；Docker socket 不可访问，2 个 PostgreSQL Testcontainers 测试无法启动 |
| L3 attempt 2 | 同一 `verify` 命令（获准访问 Docker socket） | PASS：29/29 单元测试、2/2 PostgreSQL 18.6 Testcontainers 集成测试、jOOQ 生成一致性 |
| Closeout | `git diff --check`、范围/禁用项检查 | PASS：无正式 QSP 规格变动；无业务 Endpoint、认证/RBAC 或 W07 幂等实现 |

初次定向测试暴露 Spring Boot 4 自动配置的 `requestContextFilter` Bean 命名冲突，已将 QSP Bean 命名为 `qspRequestContextFilter`。随后字段验证测试中错误地要求空值字段完全不出现；合同允许可空 `rejectedValueSummary`，已改用非空 sentinel 并证明原值不回显。这些是本批实现/测试缺陷，修正后定向与全量测试通过；历史失败未视作 PASS。Docker 首次失败为 ENVIRONMENT_FAILURE，未削弱测试或改 Docker 配置。

Files Created: `unx/src/main/java/com/qsp/infrastructure/web/`（11 个传输类）、`unx/src/test/java/com/qsp/ApiFoundationMvcTest.java`、`unx/src/test/java/com/qsp/ApiPrimitivesTest.java`、`docs/backend/API-FOUNDATION.md`。
Files Modified: `unx/src/test/java/com/qsp/architecture/LayerArchitectureTest.java`、`unx/src/test/java/architecturefixture/rules/market/web/MarketController.java`、`PROJECT_STATUS.md` 与 implementation 跟踪文件。

No business endpoints, auth/RBAC, Actor authority, idempotency persistence, ETag workflow, offset framework, production order or formal `docs/QSP-*.md` changes. No commit. Deviations: none. Blockers: none. Remaining risks: 业务 Cursor 的筛选/排序绑定与端点合同尚未存在；异步上下文传播留待所属批次，见 RISK-REGISTER。M1 IN_PROGRESS，M2 NOT_STARTED；下一批 W07 仅在本批 Human Review 后执行。

### M1-W06-B01 — Human acceptance

Date: 2026-10-02。Human 确认 M1-W06-B01 已通过审核、提交推送，远端 CI 绿色；接受 revision `334e29b0341120e25750016b84486e7ab3d24bec`。原实施及验证历史保留；W07 入口工作树 CLEAN。

## M1-W07-B01 — PostgreSQL HTTP Idempotency Infrastructure

Date: 2026-10-02。Base revision: `334e29b0341120e25750016b84486e7ab3d24bec`。Risk: R3 CRITICAL。Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）。

Entry: Human 确认 W06 已接受、提交推送且远端 CI 绿色；Git 初始干净。读取 AGENTS、INDEX、15A/15B/15D、12I、12H、05D、10C、12K 的当前批相关内容，核对 W05 的 Flyway/jOOQ 生成、W06 的请求上下文/错误合同、时间/Decimal 与既有测试。无 SPEC_CONFLICT。

Scope: V002 仅新增技术表 `http_idempotency_record`，含 `(operation_id, idempotency_key)` 唯一约束、64 KiB 数据库快照界限及过期/状态索引；列中保存原 key 的 SHA-256 摘要。显式 `IdempotentCommandExecutor` 只执行 LOCAL_ATOMIC，单 PostgreSQL 事务内占位、调用纯本地 handler、写入最多 64 KiB 的安全 JSON 逻辑响应并提交。类型化请求指纹使用 SHA-256、稳定字段顺序、UTF-8、带类型标记和 BigDecimal 规范值。终态同键重放，异请求冲突；提交的 IN_PROGRESS 不自动接管，EXTERNAL_AMBIGUOUS 无通用重执。DOMAIN_RECOVERABLE / EXTERNAL_AMBIGUOUS 仅有执行类别与恢复契约。默认保留 7 天、可配置且上限 30 天，无清理 Job。W05 机制生成 jOOQ 源码，W06 错误 envelope 加入幂等错误映射。仅在测试中加入技术 HTTP 适配器；无业务 Endpoint、业务表或外部网络动作。

Verification（Java 25.0.4、项目 Maven Wrapper、`/tmp/qsp-m2`、获准 Docker socket）：

| Level | Command / check | Result |
|---|---|---|
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dtest=IdempotencyPrimitivesTest test` | PASS：3/3，key 格式/长度、类型化指纹、快照界限与 secret 字段拒绝 |
| L1 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 -Dit.test=HttpIdempotencyIT verify` | PASS：9/9 PostgreSQL 测试，含并发、事务回滚、终态重放、冲突、stale policy、唯一作用域、TIMESTAMPTZ/revision/过期查询、测试 HTTP 适配器和 local profile 真实接线 |
| Generation | `scripts/generate-jooq.sh`（`MAVEN_OPTS=-Dmaven.repo.local=/tmp/qsp-m2`） | PASS：Flyway V001+V002 后从 PostgreSQL 18.6 生成；第二次生成无源码差异 |
| L2 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 test` | PASS：32/32 单元测试，含 W01–W06 回归 |
| L3 | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` | PASS：32/32 单元测试，11/11 PostgreSQL 集成测试（W07 9、jOOQ 一致性 1、W05 基线 1） |
| Closeout | `git diff --check`、正式 QSP 规格改动检查、禁止快捷路径检查 | PASS：无空白错误、无正式规格改动、无 Redis authority/业务表/通用重试/外部副作用执行 |

失败历史与分类：首次 Maven 调用写只读 `~/.m2` 失败，改用既有 `/tmp` 缓存，ENVIRONMENT_FAILURE。首次定向单元测试中私有 record 访问失败，修正类型化访问器，REGRESSION_CAUSED_BY_BATCH。首次 Testcontainers 沙箱运行无法访问 Docker socket，获准上下文运行后通过，ENVIRONMENT_FAILURE。首次 PostgreSQL 定向测试发现过期 IN_PROGRESS 错误优先级与跨测试计数断言错误，分别修正实现和测试，REGRESSION_CAUSED_BY_BATCH / TEST_DEFECT。首次全量 verify 发现 W05 旧测试假设 Flyway 历史只有一行，修正为指定 V001 并断言两次迁移，TEST_DEFECT triggered by this migration。新增真实 local profile 接线测试先因测试启动配置优先级导致错误 URL（TEST_DEFECT），修正测试参数后发现 `@ConditionalOnBean` 评估时序漏注册执行器（REGRESSION_CAUSED_BY_BATCH）；改用数据源 URL 条件后通过。所有失败均保留报告，未通过自动重试、跳过或弱化断言获得绿灯。

Files Created: `unx/src/main/resources/db/migration/V002__http_idempotency.sql`、`unx/src/main/java/com/qsp/infrastructure/idempotency/`、两份 W07 测试、`docs/backend/HTTP-IDEMPOTENCY.md`、两份新 jOOQ 表/记录生成文件。
Files Modified: jOOQ 顶层生成引用四份、`ApiExceptionHandler`、W05 两份迁移相关测试、`PROJECT_STATUS.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md`。

Deviations: none。Blockers: none。Remaining risks: 尚无真实业务 adapter 可验证其对安全响应、类型化 command 和事务内无网络调用的遵守；未实现保留清理/墓碑治理。见 RISK-REGISTER。未提交、未改 `docs/QSP-*.md`。M1 IN_PROGRESS，M2 NOT_STARTED。下一批 M1-EXIT-B01 仅在本批 Human Review 后执行，本次不执行。

### M1-W07-B01 — Human acceptance

Date: 2026-10-02。Human 确认 M1-W07-B01 已通过审核、提交并推送，远端 CI 绿色；M1-EXIT-B01 入口 HEAD 为 `8106b7ca26e47500c26e323ca03c351bdc6f403b`，`main` 与 `origin/main` 一致，工作树 CLEAN。状态更新为 ACCEPTED；原 W07 实施及失败历史保留。

## M1-EXIT-B01 — M1 Milestone Exit Review

Date: 2026-10-02。Risk: R2 HIGH。Source revision: `8106b7ca26e47500c26e323ca03c351bdc6f403b`。Entry: M1-W01-B01 至 M1-W07-B01 已获 Human 接受；入口工作树干净。Scope: 只审核 M1、运行正式验证、逐项评价 QSP-15D §495、更新实施跟踪和完成报告；无业务实现、正式规格修改、提交或 M2 工作。

Verification: 首次 Maven Wrapper 调用因只读 `~/.m2` 失败，ENVIRONMENT_FAILURE；使用既有 `/tmp/qsp-maven-home`、`/tmp/qsp-m2` 后受限沙箱 `./mvnw verify` 的 32/32 Surefire 测试通过，Testcontainers 因 Docker socket 权限导致 3 个集成类无法启动，ENVIRONMENT_FAILURE。获准当前用户 Docker 上下文完整 `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` PASS：32/32 Surefire、11/11 PostgreSQL 18.6 Failsafe，含 9/9 幂等、1/1 jOOQ、1/1 持久化。`scripts/generate-jooq.sh` PASS，生成源码无差异。`scripts/verify-frontend.sh` PASS（lint、typecheck、Vitest 2/2、Node identity 1/1、build、dist）；受限沙箱 Playwright 预览端口 `EPERM`，ENVIRONMENT_FAILURE；获准上下文 Playwright 1/1 PASS。`git diff --check` 与源代码安全搜索通过。未用 sudo/root、修改 Docker 配置、跳过测试、弱化断言或重试掩盖失败。

Review: QSP-15D §495 的 33 项逐项记录于 `M1-COMPLETION-REPORT.md`，均 PASS；但该清单未覆盖全部正式要求。生产代码没有 QSP-15D §391/§467 要求的幂等计数器/指标，requestId/correlationId、DB operation name 日志字段与 §442 的安全 5xx 日志字段也未得到实现/验证。正式要求缺口 `M1-EXIT-OBS-01` 阻止 READY_FOR_REVIEW；结论 **REWORK_REQUIRED**。无已发现正式规格冲突或业务能力越界。M2 NOT_STARTED；后续须单独有界返工并重做 Exit Review。本次不修补 W07 生产功能。

### M1-EXIT-B01 — Attempt 2: bounded observability rework

Date: 2026-10-02。Risk: R2 HIGH；保留 W07 R3 幂等语义。Source base: `8106b7ca26e47500c26e323ca03c351bdc6f403b`；Attempt 1 未提交跟踪/报告改动完整保留。状态：**COMPLETED_READY_FOR_REVIEW**，M1 READY_FOR_REVIEW、M2 NOT_STARTED。未创建 M1-W08、未修改正式 `docs/QSP-*.md`、未提交。

Scope: `IdempotentCommandExecutor` 添加四个无标签 Micrometer 计数器，分别在新占位完成并提交、终态重放、不同指纹冲突、重复请求看到已提交 `IN_PROGRESS` 时计数；测试证明回滚不增加 claim、同键 handler 只运行一次、EXTERNAL_AMBIGUOUS 不通用重执。仅三个真实 JDBC 调用以内部固定 `api.idempotency.claim/find/complete` operationName 计时，不记录 SQL/bind/key/UUID。`RequestContextFilter` 在清理 MDC 前安全记录 requestId/correlationId/status；`ApiExceptionHandler` 的意外 5xx 安全记录两个 ID、异常类与固定文案，不记录原始异常 message/堆栈。更新 API、幂等、持久化约定和 M1 完成报告。无 migration、业务 Endpoint、通用 DB 平台或幂等状态语义修改。

Verification: 定向 `ApiFoundationMvcTest` 6/6 PASS，含真实 Logback 事件、MDC 安全及伪 secret/SQL 不泄漏；定向 `HttpIdempotencyIT` 10/10 PASS，含真实 `SimpleMeterRegistry` 计数/标签/DB 操作名与原有并发/事务回滚/重放回归。最终获准当前用户 Docker 上下文 `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify`：33/33 Surefire、12/12 PostgreSQL 18.6 Failsafe PASS；`scripts/generate-jooq.sh` PASS 且生成源码无差异。`scripts/verify-frontend.sh` PASS（lint、typecheck、Vitest 2/2、Node identity 1/1、build、dist integrity）；获准上下文 Playwright 1/1 PASS。`git diff --check` 与源代码/正式规格/迁移/生成代码安全检查 PASS。未用 sudo/root、修改 Docker 配置、跳过测试或弱化断言。QSP-15D §495 的 33 项在完成报告中再次逐项 PASS，且 §391/§442/§467–469 的额外要求有实际观测证据；无剩余 M1 Exit blocker。Attempt 1 的 REWORK_REQUIRED 与环境失败历史未改写，Human 尚未接受 M1。

### M1-EXIT-B01 — Human acceptance and M2 queue transition

Date: 2026-10-02。Human 确认 M1 已完成正式审核并 PASS，接受 revision `45cc5989d4419c85abe7265ceb860e3575948e2b`。入口 `main`、`origin/main` 与该 revision 一致，工作树 CLEAN。M1 状态转为 ACCEPTED；M1-EXIT-B01 Attempt 1 仍为 REWORK_REQUIRED，Attempt 2 的 PASS / READY_FOR_REVIEW 及所有失败、环境记录完整保留。当前 Milestone 转为 M2，状态 NOT_STARTED；M2-W01-B01 为 READY / 下一批，尚未执行。M3 及以后保持 NOT_STARTED。本次仅修改跟踪文件，未修改生产代码、测试、构建配置或正式 `docs/QSP-*.md`，未提交。

## M2-W01-B01 — Domain Value Objects & Kline

Date: 2026-10-02。Base HEAD: `637890e`（M1 接受状态跟踪提交，包含接受 revision `45cc5989d4419c85abe7265ceb860e3575948e2b`）。Risk: R2。Status: **COMPLETED_READY_FOR_REVIEW**；M2 IN_PROGRESS，M1 保持 ACCEPTED，M3 NOT_STARTED。

Entry: 工作树 CLEAN；`market` 的 root/api/application/domain/internal 仅有 package-info，未有 Market 业务类型。读取 INDEX、15A、15B、15E、03A、03D、12K、12M、01 与 M1 时间/Decimal/模块约定；未发现本批 SPEC_CONFLICT。尝试创建本批分支时 `.git` refs 为只读，故改动保留在当前工作树且不提交。

Scope: 新增 `MarketSymbol`（ASCII 大写 canonical、长度 1–32）、七种 `MarketInterval`（固定 external value、Duration、nextOpenTime）、自然键 `KlineKey`、仅 OPEN/CLOSED 的 `KlineState` 及不可变 `MarketKline`。Kline 构造校验时间、OHLC、量、成交笔数及 taker-buy base volume；所有价格/量保留原始 BigDecimal 精度和 scale；`sourceEventTime` 可空。UUID 是存储 ID，`key()` 只含 symbol/interval/openTime。ArchUnit 增加 Market domain 仅依赖 JDK 和自身包的约束。没有 B02 公开契约、Binance DTO/适配、迁移、SQL、Repo、网络或处理用例。

Verification: Java 25.0.3；定向 14/14 PASS；`./mvnw test` 44/44 PASS；首次受限 `verify` 的 44 个单元测试通过但 Docker socket 不可访问，3 个 Testcontainers 类未启动，归类 ENVIRONMENT_FAILURE；获准当前用户 Docker 上下文重跑同一 `verify` 后 44/44 单元及 12/12 PostgreSQL 18.6 集成测试 PASS，包括 Modulith、Flyway 和 jOOQ 生成一致性。首次 Maven Wrapper 访问默认只读 `~/.m2` 失败，改用既有 `/tmp/qsp-maven-home` 与 `/tmp/qsp-m2`，归类 ENVIRONMENT_FAILURE。未跳过或弱化测试。

Files Created: `unx/src/main/java/com/qsp/market/domain/` 下五个领域类型；`unx/src/test/java/com/qsp/market/domain/` 下五个聚焦单元测试。Files Modified: `LayerArchitectureTest.java`、`PROJECT_STATUS.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md`。无正式规格或数据库 schema 修改。Deviation: none。Blocker: none。Remaining risk: QSP-03A §62 的 openTime/interval UTC 边界对齐须在后续 REST/WS Adapter 完成，见 `M2-DOM-01`。下一批 M2-W01-B02 仅在 Human Review 后开始；本次停止。

## M2-W01-B02 — Public Contracts & Status Types

Date: 2026-10-02
Source Revision (base): `56e06cdfd7b74ba27f16f3905116c4fa5895bc63` (`main` = `origin/main`)
Goal: 完成 M2-W01 的不可变 MarketSnapshot、独立运行/处理状态、Market 公开只读契约和 KlineClosedEvent 合同。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 M1 ACCEPTED、M2 IN_PROGRESS、M2-W01-B01 Human Review PASS 且已提交推送、远端 CI PASS。入口工作树 CLEAN；HEAD 与 B01 revision 一致。已检查 B01 域类型、Modulith named interface、M1 cursor/request/correlation 基础及架构测试。正式规格未发现 SPEC_CONFLICT。

Scope: 新增 `market.domain` 的 MarketSnapshot 和 source/channel/policy 枚举；`market.api` 的 connection/quality/readiness/Kline 状态、KlineView、StatusView、两个只读查询接口、半开区间有界分页合同和 Closed Event。API 自包含，不引用未导出的 Market Domain、内部包或 Infrastructure。新增纯单元/架构约束测试、MARKET-DOMAIN 文档及最小 AGENTS Market 规则。无服务实现、持久化、事件发布、网关、HTTP、Strategy/Trading 集成。

Verification (Java 25.0.4, Maven Wrapper 3.9.14):

| Level | Command / result | Classification |
|---|---|---|
| L1 | `./mvnw -q -Dtest=MarketSnapshotTest,MarketProcessingTypesTest,MarketContractsTest,ModularityTest,LayerArchitectureTest test` — PASS，16/16 | PASS |
| L3 | `./mvnw test` — PASS，51/51，含 B01 与 M1 regression | PASS |
| L3 | `./mvnw verify` — PASS，51/51 unit + 12/12 PostgreSQL 18.6 Testcontainers integration；最终 MarketSnapshot 时间校验后再次 `./mvnw -q verify` — PASS | PASS |
| Initial L1 | 受限沙箱中 Maven Wrapper 不能创建只读 `~/.m2/wrapper`，测试未启动；获准用户缓存上下文后运行通过 | ENVIRONMENT_FAILURE |

Spring Modulith 与 ArchUnit PASS；Flyway/jOOQ 回归 PASS。无 schema、jOOQ generated source、Binance 网络、Strategy/Trading 依赖或正式 `docs/QSP-*.md` 改动。`git diff --check` 与完整差异复核见本批完成检查。

Files: 新增 `market.domain` 4 类、`market.api` 11 类、3 个测试类及 `docs/backend/MARKET-DOMAIN.md`；修改 `LayerArchitectureTest.java`、`AGENTS.md`、`PROJECT_STATUS.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、本日志。Deviations: none。Blockers: none。Remaining risk: 查询/状态接口尚无实现，实际 cursor 绑定、持久化 CLOSED 过滤和就绪评估由后续正式批次验证；B01 风险 `M2-DOM-01` 保留。下一批 M2-W02-B01 只在 Human Review 后开始。本批未提交，未宣告 M2 ACCEPTED。

## M2-W02-B01 — market_kline Migration / jOOQ

Date: 2026-10-02
Source Revision (base): `e7ffa42` (`main` = `origin/main`)
Goal: 建立规范化 MarketKline 的 PostgreSQL schema，并重生成提交的 jOOQ SQL 模型。
Risk: R3 CRITICAL
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 明确确认 M2-W01-B02 已审核、提交推送且远端 CI PASS；入口工作树 CLEAN、HEAD 为 B02 revision。旧迁移只有 V001/V002，均未修改。独立工作树工具返回 “Git is unavailable”，故在干净的当前 checkout 保留未提交差异供审核。正式规格未发现 SPEC_CONFLICT。

Scope: 新增前向 `V003__create_market_kline.sql`，22 列、UUID 主键、自然唯一键、OPEN/CLOSED 与时间/OHLC/量/成交笔数 CHECK、自然键索引和 CLOSED 查询索引。八个价格/量字段采用无固定 scale 的 NUMERIC，以保留现有 BigDecimal 接受的超过 18 位小数；不引入舍入。全部 Market/Processing 时间为 TIMESTAMPTZ，不设数据库当前时间默认值。由一次性 PostgreSQL 18.6、Flyway 与 `scripts/generate-jooq.sh` 重生成 `com.qsp.infrastructure.jooq.generated`。无生产 Repository、原子状态转换、查询实现、Binance 适配或事件发布。

Verification（Java 25.0.3、PostgreSQL 18.6、Maven Wrapper 与已有离线依赖缓存）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketKlineSchemaIT` 4/4 PASS：fresh migrate、validate、22 列/类型、键/索引、非法值拒绝、BigDecimal 高精度和 Instant 往返 | PASS |
| Generation | `scripts/generate-jooq.sh` PASS；`JooqGenerationIT` 在完整 verify 独立生成并逐文件比对 PASS | PASS |
| L3 | `./mvnw test` 51/51 PASS；`./mvnw verify` 51/51 单元 + 16/16 PostgreSQL 集成 PASS，含 Modulith、M1、M2-W01 回归 | PASS |
| Initial targeted | 系统默认 Java 8 编译已有 Java text block 失败；指定项目要求的 Java 25 后运行通过 | ENVIRONMENT_FAILURE |
| Initial verify | `HttpIdempotencyIT` 固定期待 2 个迁移，V003 后得到 3；更新该计数断言后完整通过 | REGRESSION_CAUSED_BY_BATCH |

Files: 新迁移、`MarketKlineSchemaIT`、重生成的 jOOQ 表/Record/键/索引元数据、新增 `docs/backend/MARKET-PERSISTENCE.md`；更新 3 个旧迁移数量测试及 `PROJECT_STATUS.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、本日志。未修改已有迁移或正式 `docs/QSP-*.md`。Deviations: none。Blockers: none。Remaining risk: OPEN/CLOSED 竞争与首次关闭写入语义尚待 B02；`M2-DOM-01` 仍留待来源适配器。下一批 M2-W02-B02 只在 Human Review 后开始。本批未提交，未宣告 M2 ACCEPTED。

## M2-W02-B02 — Atomic Repository / Query / Concurrency

Date: 2026-10-02
Source Revision (base): `6efcb8c` (`main` = `origin/main`)
Goal: 在已接受的 V003 上实现 Market 的原子写入、状态判定、有界 CLOSED 查询和 PostgreSQL 并发证明。
Risk: R3 CRITICAL
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 明确确认 B01 已审核、提交、推送且远端 CI PASS。入口工作树 CLEAN，HEAD 为 B01 提交，M1 ACCEPTED，M2 IN_PROGRESS，M2-W01-B01/B02 ACCEPTED。V003 已提交，本批未修改；无 SPEC_CONFLICT。

Scope: 模块内部 Repository Port、`MarketKlineWrite`、类型化 `KlineWriteResult`、jOOQ Adapter/Record Mapper、PostgreSQL backed `MarketQueryService`。事务内 `INSERT ON CONFLICT DO NOTHING` 处理缺行竞争，`SELECT FOR UPDATE` 与 OPEN 条件 UPDATE 处理现有行竞争；CLOSED 不可降级或被不同数据覆盖。OPEN 使用来源事件时间与累计字段、高低价单调性保护。CLOSED 十项核心字段使用 BigDecimal 数值相等判定；处理元数据不参与冲突。公开历史查询仅 CLOSED、半开区间、ASC、limit+1 keyset 游标并绑定上下文。为 Modulith 明确导出基础设施游标工具与 jOOQ table/record 包；生成源码及正式规格未改。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketKlineRepositoryIT` 定向 13/13 PASS；新增固定 DB 指标名断言后完整 verify 为 14/14 PASS。含 concurrent identical CLOSED 正好 1 个 first-close 与 1 个 duplicate、conflicting CLOSED 1 个 winner 与 1 个 conflict、OPEN/CLOSED race 终态 CLOSED、duplicate OPEN 仅 1 行、CLOSED 后 OPEN 不降级、时间/精度往返、游标上下文及外层回滚 | PASS |
| B01 regression | `MarketKlineSchemaIT` 4/4 PASS；Flyway validate 3 migrations | PASS |
| L3 | `./mvnw test` 56/56 PASS；最终 `./mvnw verify` 56/56 unit + 30/30 integration PASS，含 Spring Modulith、M1、M2-W01/B01、jOOQ 一致性 | PASS |
| Generation | `scripts/generate-jooq.sh` PASS，生成文件 0 修改；V003 对 HEAD 0 差异，SHA-256 `91835771b5fc7228d8d5af980f25cf9a1669cdbfa96ee20397f57df1d2ceaff3` | PASS |
| Initial L1 | 受限沙箱拒绝连接 Docker socket，Testcontainers 尚未启动；获准当前用户上下文后同一测试通过。未用 sudo/root，未修改 Docker 配置 | ENVIRONMENT_FAILURE |
| Initial L3 | 首次完整 `test` 发现 Market 对基础设施 jOOQ 生成类型缺少 Spring Modulith named interface；按具体 table/record 包显式导出并重跑通过 | REGRESSION_CAUSED_BY_BATCH |

Production files: 新增 `market.application` Repository/命令/结果/异常，`market.internal.persistence` Adapter/Mapper/Query/Config，以及基础设施 jOOQ table/record 和 web 包元数据。Tests: 新增 `MarketKlineRepositoryIT`，修改 `JooqGenerationIT`（仅忽略非生成的 package-info 元数据，逐个生成文件与计数仍全部校验）和 `LayerArchitectureTest`。Docs/Tracking: 更新 `MARKET-PERSISTENCE.md`、`PROJECT_STATUS.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`RISK-REGISTER.md` 与本日志。Deviations: none。Blockers: none。Remaining risk: B02 不发布 Closed Event；W05 需消费事务结果并验证提交后事件行为，来源边界校验仍由 W03/W04 完成。下一批 M2-W03-B01 仅在 Human Review 后开始。本批不提交，不宣告 M2 ACCEPTED。

## M2-W03-B01 — Binance Config / DTO / Mapper

Date: 2026-10-02
Source Revision (base): `0bd4fe2` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 M2-W02-B02 Human Review PASS、已提交推送且远端 CI PASS。入口工作树 CLEAN，HEAD 为 B02 提交；M1 ACCEPTED、M2 IN_PROGRESS、M2-W01-B01/B02 与 M2-W02-B01/B02 均 ACCEPTED。读取 INDEX、15A、15B、15E、03A–03D 相关条款、12K、12M、M1 时间/Decimal 约定，检查 Market 代码、配置、Jackson 与 ArchUnit；无 SPEC_CONFLICT。

Scope: 新增 `qsp.market.binance` 类型化配置及启动校验（默认关闭、无凭证、无连接），独立 WS/REST DTO，BTCUSDT 与七种周期双向转换，纯 `BinanceMarketMapper` 和内部映射异常。WS `x` 决定 OPEN/CLOSED，REST 仅在显式确认历史边界下产生 CLOSED 候选；epoch 毫秒精确转换为 Instant，字符串直接构造 BigDecimal，UTC openTime 对齐与既有 MarketKline invariants 保留。未知 WS 字段局部忽略，已知字段不合法则拒绝。新增五个固定 fixture、纯测试/配置绑定测试、窄 ArchUnit 规则和 `BINANCE-MARKET-GATEWAY.md`。无网络客户端、存储、事件、Readiness、schema、jOOQ 或正式规格变更。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `./mvnw -q -Dtest=BinanceMarketMapperTest,BinanceMarketPropertiesTest,LayerArchitectureTest test` — PASS | PASS |
| L3 | `./mvnw test` — 60/60 PASS；`./mvnw verify` — 60/60 unit + 30/30 PostgreSQL integration PASS；W02 Repository 14/14、Schema 4/4，Flyway validate、jOOQ 生成一致性、Spring Modulith PASS | PASS |
| Initial L1 | Shell 默认 Java 8，既有 text block 无法编译；明确设置项目要求的 Java 25 后通过 | ENVIRONMENT_FAILURE |
| Initial L3 | 受限沙箱无法访问 Docker socket，五个 Testcontainers 类未启动；获准当前用户上下文重跑通过，未改环境或跳过测试 | ENVIRONMENT_FAILURE |

Files: 新增 `market.internal.binance` 配置/DTO/映射/异常九个生产类、两个测试类、五个 fixture、`BINANCE-MARKET-GATEWAY.md`；修改 `application.yml`、`LayerArchitectureTest.java` 及状态/队列/计划/风险/本日志。Deviation: none。Blocker: none。Remaining risk: REST Client 尚未实现，须在 B02 证明确认边界安全，见 `M2-BINANCE-REST-01`。下一批 M2-W03-B02 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

## M2-W03-B02 — REST History Client

Date: 2026-10-02
Source Revision (base): `4715c8a` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 M2-W03-B01 Human Review PASS、已提交推送且远端 CI PASS。入口工作树 CLEAN，HEAD 为 B01 提交；M1 ACCEPTED、M2 IN_PROGRESS，M2-W01-B01/B02、M2-W02-B01/B02、M2-W03-B01 均 ACCEPTED。读取 INDEX、15A、15B、15E、03A/03B/03C、12K、12M 相关条款及现有配置、DTO、Mapper、HTTP/指标/时间约定；无 SPEC_CONFLICT。

Scope: `market.application.MarketHistoryGateway` 端口与提供稳定分类的 `MarketHistoryException`；`market.internal.binance.BinanceRestHistoryGateway` 使用 JDK `HttpClient` 发一次公开 Spot `/api/v3/klines` 请求，不带凭证。校验入参、配置页上限和提供者 1000 上限；请求端按 epoch 毫秒映射排他末端，返回端再次强制 `[from,to)` 与确认关闭边界。B01 DTO/Mapper 保留直接 BigDecimal、精确 Instant 和 taker-buy 字段。乱序、重复、超页、坏 JSON/结构显式失败；成功空数组仍是成功。分类 429/4xx/5xx/超时/传输/协议/映射；429 提供最多一天的 Retry-After 秒数或 HTTP 日期提示，不自动重试。Micrometer 固定标签指标和安全分类日志。无 WebSocket、恢复编排、持久化、事件、readiness、schema 或正式规格修改。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `./mvnw -q -Dtest=BinanceRestHistoryGatewayTest,BinanceMarketMapperTest,BinanceMarketPropertiesTest,LayerArchitectureTest test` — PASS；REST mock 覆盖参数、精度、区间、关闭边界、单页、超时、429/Retry-After、4xx/5xx、错误分类和无真实网络 | PASS |
| L3 | `./mvnw -q test` — 74/74；`./mvnw -q verify` — 74/74 unit + 30/30 PostgreSQL integration；W02 Repository 14/14、Schema 4/4，Flyway validate、jOOQ 生成一致性、Spring Modulith PASS | PASS |
| Initial L1 | 受限沙箱不允许 JDK mock server 绑定 127.0.0.1，8 个测试在 `@BeforeEach` 报 `SocketException: Operation not permitted`；获准当前用户上下文重跑通过。未用 sudo/root，未更改系统安全配置 | ENVIRONMENT_FAILURE |

Files: 新增 Market application 端口/异常、Binance REST 适配器及本地 mock 测试；修改 Binance 配置接线、`BINANCE-MARKET-GATEWAY.md`、状态/队列/计划/风险/本日志。Deviation: none。Blocker: none。Remaining risk: W07 编排方必须提供真实确认的关闭历史边界，见 `M2-BINANCE-REST-01`。下一批 M2-W04-B01 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

### Human Review — REWORK_REQUIRED

Human 指出 QSP-15E §8.6 要求单次历史查询的 lookback 有界，原实现只验证时间顺序和页大小，未设最大时间跨度。原批测试结果与沙箱失败历史保留；本次仅修复该缺口。

## M2-W03-B02 Rework 1 — Per-request historical lookback guard

Date: 2026-10-02
Source Revision (base): `4715c8a`；原 B02 改动仍在工作树，未提交
Status: COMPLETED_READY_FOR_REVIEW

Scope: `qsp.market.binance.max-history-lookback` 默认 30 天，正数配置校验；`MarketHistoryGateway` 一次查询的 `[fromInclusive,toExclusive)` 跨度大于上限时在 HTTP 之前抛出参数错误，不更改边界或限制值。此约束独立于未来 W07 整轮恢复的 lookback/page 上限。原有一调用一页、无隐藏分页、零自动重试和显式确认 CLOSED 边界均保留。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `./mvnw -q -Dtest=BinanceMarketPropertiesTest,BinanceRestHistoryGatewayTest test` — 14/14 PASS；配置绑定、零/负/null 值拒绝、恰好 2 小时上限接受、超出 1ns 在网络前拒绝且 0 次 HTTP | PASS |
| L3 | `./mvnw -q test` — 75/75；`./mvnw -q verify` — 75/75 unit + 30/30 PostgreSQL integration；原范围、限流、超时、4xx/5xx、W02、Flyway、jOOQ、Spring Modulith 回归 PASS | PASS |

Files: 仅修改 `BinanceMarketProperties.java`、`BinanceRestHistoryGateway.java`、两个已有 Binance 测试类、`BINANCE-MARKET-GATEWAY.md` 与适用的状态/队列/计划/本日志。Deviation: none。Blocker: none。W07 尚未实现；本批不提交，不开始 W04，不宣告 M2 ACCEPTED。

### Human Review — PASS

Human 于 M2-W04-B01 入口确认 M2-W03-B02 Rework 1 已通过审核、提交推送为 `dac08d9`，远端 CI PASS。原 REWORK_REQUIRED 历史保留。

## M2-W04-B01 — WebSocket Connection / Subscription

Date: 2026-10-02
Source Revision (base): `dac08d9` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 M2-W03-B02 Human Review PASS、已提交推送且远端 CI PASS。入口工作树 CLEAN；M1 ACCEPTED，M2 IN_PROGRESS，M2-W01-B01/B02、M2-W02-B01/B02、M2-W03-B01/B02 均 ACCEPTED。读取 INDEX、15A、15B、15E、03A/03B/03C、12K、12M 相关条款，检查现有 DTO、Mapper、translator、配置、QspClock、correlation、架构测试与跟踪；无 SPEC_CONFLICT。

Scope: Market application 新增流端口、监听器、逻辑订阅身份和单一 `MarketKlineEnvelope`。Binance 内部 JDK WebSocket 适配器按一逻辑订阅一物理连接，从配置 URL 与集中 topic builder 连接公开 Kline stream；传输回调通过既有 DTO/Mapper 归一化 OPEN/CLOSED，并用 QspClock 捕获收到时间及入口 UUID correlation。连接状态通知 DISCONNECTED/CONNECTING/CONNECTED/FAILED；重复订阅拒绝，缺席退订幂等，显式退订及全局 close 停止物理连接。畸形帧拒绝、低基数指标和每连接限一条警告；无凭证、自动启动、自动 reconnect、DB、事件、Strategy/Trading、Readiness、schema 或正式规格变更。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1/L2 | WebSocket mock、REST、Mapper、配置、ArchUnit 定向测试 PASS；本地 mock 覆盖 topic、状态顺序、重复/无效订阅、OPEN/CLOSED、精度、时间、correlation、坏帧、退订、关闭、失败握手与远端关闭 | PASS |
| L3 | 最终 `./mvnw test` — 76/76 PASS；`./mvnw verify` — 76/76 unit + 30/30 PostgreSQL integration PASS；Flyway validate、jOOQ 一致性及 Spring Modulith PASS | PASS |
| Initial L1 | 默认 Java 8 无法编译既有 text block；设置 Java 25 后通过。受限沙箱拒绝本地 ServerSocket 绑定，获准当前用户上下文后通过 | ENVIRONMENT_FAILURE |
| Initial L1/L3 | 测试最初对 null 输入异常类型、后续对新增初始 DISCONNECTED 状态的异步队列断言不正确；修正测试预期与队列后通过，未削弱业务断言 | TEST_DEFECT |

Files: 新增四个 Market application 类型、两个 Binance 内部 WS 类型及一个本地 mock 测试；修改 Binance 配置接线、架构测试、`BINANCE-MARKET-GATEWAY.md` 与实施跟踪。Deviation: none。Blocker: none。Remaining risk: 自动 reconnect/resubscribe 尚未实现，见 `M2-BINANCE-WS-01`。下一批 M2-W04-B02 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

### M2-W04-B01 — Human acceptance

Date: 2026-10-02。Human 确认 B01 Human Review PASS、已提交推送为 `bf0e913`，远端 CI PASS。原 B01 实施与环境/测试历史保留。

## M2-W04-B02 — Reconnect / Resubscribe

Date: 2026-10-02
Source Revision (base): `bf0e913` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS、M2-W01-B01/B02、M2-W02-B01/B02、M2-W03-B01/B02 与 M2-W04-B01 均由 Human 接受。入口工作树 CLEAN。读取 INDEX、15A、15B、15E、03A/03B/03C、12K、12M 相关条款，检查 B01 WebSocket 生命周期、端口/Envelope、配置、Mapper、QspClock、指标、mock 测试及跟踪；无 SPEC_CONFLICT。

Scope: Binance 内部保留每 `MarketSubscription` 一个逻辑会话，物理连接按代次替换。可恢复远端关闭和 I/O/超时进入 RECONNECTING；受控单线程调度器执行带 ±10% 默认抖动、1s 初始、30s 封顶的指数退避，最多 5 次重连，耗尽进入 FAILED。连接握手成功才发 CONNECTED；首条有效 Kline 后重置新断线 episode 预算，快速连上又断开仍受原预算约束。固定分类区分协议/配置/TLS 致命错误与临时传输错误。重复错误回调及旧代次关闭/错误/消息/迟到连接均受保护；退订与全局关闭取消排队、阻止在途连接复活并释放自有调度器/HttpClient。消息路径继续使用 B01 DTO、Mapper、Envelope、QspClock 和 listener。无持久化、Closed Event、恢复编排、REST 实时轮询、Readiness、schema、jOOQ 或正式规格修改。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `ReconnectBackoffTest`、`BinanceReconnectTest`、B01 WebSocket mock 定向 PASS；覆盖退避/抖动、预算耗尽、重订、重复/旧代次回调、退订/关闭竞争、OPEN/CLOSED 消息 | PASS |
| L2 | Binance REST、Mapper、配置、ArchUnit 与重连定向回归 PASS | PASS |
| L3 | `./mvnw test` — 86/86 PASS；`./mvnw verify` — 86/86 unit + 30/30 PostgreSQL integration PASS；Flyway validate、jOOQ 一致性、Spring Modulith PASS | PASS |
| Initial L1 | shell 默认 Java 8，设置项目要求的 Java 25 后编译通过；受限沙箱拒绝本地 ServerSocket 绑定，获准当前用户上下文重跑全部 mock PASS | ENVIRONMENT_FAILURE |

Files: 修改 Binance WebSocket gateway、配置、B01 WebSocket/配置测试；新增局部退避、调度器及聚焦测试；更新 `BINANCE-MARKET-GATEWAY.md` 与实施跟踪。Deviation: none。Blocker: none。Remaining risk: 重连仅代表传输恢复，W07 须执行 gap 检查/REST 恢复/对账，见 `M2-BINANCE-WS-02`。下一批 M2-W05-B01 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

### M2-W04-B02 — Human acceptance

Date: 2026-10-02。Human 确认 M2-W04-B02 已通过审核、提交推送为 `387aa9d`，远端 CI PASS；M2-W05-B01 入口 `main...origin/main` 工作树 CLEAN。原环境失败历史保留。

## M2-W05-B01 — ProcessMarketKlineUseCase

Date: 2026-10-02
Source Revision (base): `387aa9d` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS、M2-W01-B01/B02、M2-W02-B01/B02、M2-W03-B01/B02、M2-W04-B01/B02 均由 Human 接受。入口工作树 CLEAN。读取 INDEX、15A/15B/15E、03A–03D、03E 恢复边界、12K/12M 相关条款及现有 Market Repository/网关/架构测试；无 SPEC_CONFLICT。

Scope: 新增 Market Application 的 `ProcessMarketKlineUseCase`、结构化结果、稳定 action/reason enum 和带原因码的异常。显式 policy 与 envelope 经同一 Repository port 原子写入；九种 `KlineWriteResult.Outcome` 直接映射，不做二次查询或应用层状态机。`persisted` 表示权威数据库事实与结果一致，`changed` 另示本次行变更；首次关闭仅取 Repository 结果。应用层持有 `@Transactional`，保留 ingress 关联 ID 与上下文。B01 的 `closedEventCreated` 始终 false，无正式事件发布。新增低基数指标、冲突/失败分类日志、处理文档及架构规则；无 schema/jOOQ、Strategy/Trading、恢复编排或 Readiness 修改。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | 处理器映射/策略/无效入参/持久化失败/指标及 ArchUnit 定向 PASS；PostgreSQL 处理器 4 项集成 PASS，含回滚与同键 CLOSED 并发 | PASS |
| L2 | W02 Repository/并发、Binance REST 与 WebSocket/reconnect 包含于全量回归，全部 PASS | PASS |
| L3 | `./mvnw test` — 89/89 PASS；最终 `./mvnw verify` — 90/90 单元 + 34/34 PostgreSQL 集成 PASS；Flyway validate、jOOQ 一致性、Spring Modulith PASS | PASS |
| Initial L1/L3 | 受限沙箱 Docker socket 和本地 mock 端口被拒；获准当前用户上下文重跑通过 | ENVIRONMENT_FAILURE |

Files: 新增五个 Market Application 生产类型、两个处理器测试、`MARKET-KLINE-PROCESSING.md`；修改 Market 持久化配置、架构测试和实施跟踪。Deviation: none。Blocker: none。Remaining risk: 正式 Closed Event 与 Live 边界仍由 B02/W07 实现，见 `M2-PROCESS-01`。下一批 M2-W05-B02 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

### M2-W05-B01 — Human acceptance

Date: 2026-10-03。Human 确认 B01 Human Review PASS、已提交推送为 `914ce23`，远端 CI PASS。原 B01 实施、环境和测试历史保留。

## M2-W05-B02 — Transactional KlineClosedEvent

Date: 2026-10-03
Source Revision (base): `914ce23` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS，M2-W01-B01 至 M2-W05-B01 均由 Human 接受。入口工作树 CLEAN。读取 INDEX、15A/15B/15E、03A–03E 相关边界、12K/12M、Market 实现文档及事件/处理器/Repository/Clock/事务测试；检查 Spring Modulith 2.1.1 实际依赖和官方机制。无 SPEC_CONFLICT。

Scope: 复用 `market.api.KlineClosedEvent`。处理器仅在 Repository 首次持久 CLOSED、显式 LIVE policy、Market 自有 Gate 放行时，在现有 `@Transactional` 边界内通过 `ApplicationEventPublisher` 发布。事件映射规范 symbol/interval、Market open/close time、QspClock occurredAt 和入口 correlation UUID。生产 Gate 在 W07 恢复/Live boundary 接线前安全拒绝。引入 Spring Modulith 2.1.1 JDBC Publication Registry，local 数据库 profile 初始化其框架表；无数据库默认启动隔离事件 JDBC 自动配置。`closedEventCreated` 表示本次已交给事务发布机制，不表示最终提交或消费完成。无 Market 自制 outbox、schema migration、Strategy/Trading、Gap、Recovery 或 Readiness 实现。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | 单元映射/Gate/策略/重复冲突、PostgreSQL + Spring Modulith 5 项事务集成 PASS；覆盖 OPEN→CLOSED、直接 CLOSED、并发唯一创建、发布后强制回滚、RECOVERY/IMPORT/REPLAY 抑制、消费者失败保留 Market 行及未完成记录 | PASS |
| L2/L3 | `./mvnw test` — 92/92 PASS；`./mvnw verify` — 92/92 单元 + 39/39 集成 PASS，含 W05-B01、W02 Repository、Binance REST/WS、Spring Modulith 模块检查、Flyway validate 和 jOOQ 一致性 | PASS |
| Initial environment | 默认 shell 为 Java 8；设 Java 25 后通过。受限沙箱 Maven 缓存不可写，获准当前用户环境获取 Modulith 依赖及运行 Testcontainers，无 sudo/root | ENVIRONMENT_FAILURE |
| Initial test/config | 测试监听器 Spring 代理不能直接读取目标字段；Boot local 测试上下文未自动执行 Flyway，改为测试显式迁移；Modulith 2.1.1 吞并记录监听器异常，按真实语义断言未完成记录；新增 JDBC starter 最初影响无数据库启动，随后隔离默认自动配置。均修正并通过全量门禁 | TEST_DEFECT / REGRESSION_CAUSED_BY_BATCH（已修复） |

Files: Market 处理器、Gate、持久化配置、Maven 依赖、默认/local 应用配置、两个既有处理器测试、新事务集成测试、Market 处理文档和实施跟踪。Deviation: none。Blocker: none。Remaining risk: W07 仍需接入真实 Live boundary；未来事务消费者须按自然键幂等并治理 Registry 未完成/已完成记录，见 `M2-EVENT-01`。下一批 M2-W06-B01 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

### M2-W05-B02 — Human acceptance

Date: 2026-10-03。Human 确认 B02 Human Review PASS、已提交推送为 `0dbe6cd`，远端 CI PASS。原 B02 实施、环境和测试历史保留。

## M2-W06-B01 — Gap Detector

Date: 2026-10-03
Source Revision (base): `0dbe6cd` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS，M2-W01 至 M2-W05 各批均由 Human 接受。入口工作树 CLEAN。读取 INDEX、15A/15B/15E、03A/03C/03D/03E、12K/12M 相关条款，Market Domain/Repository/Query/Processing 文档与实现、架构测试及跟踪文件；无 SPEC_CONFLICT。

Scope: 新增 Market 自有 `MissingRange`、`GapDetectionResult` 与纯 `MarketGapDetector`。对同一 symbol/interval 的 CLOSED 事实复制排序，以自然键折叠等价重复、拒绝矛盾重复和混合 symbol/interval 输入，按 `openTime + MarketInterval.duration()` 直接生成内部半开缺口范围；同作用域 OPEN 不填补缺口，空/单根不推断外部范围。UTC Instant 对齐校验，无法表示步进时显式异常。结果携带可空最新 CLOSED openTime，无 freshness/stale/expectedLatestClosed/generatedAt。无 DB/REST/WS、时钟、事件、质量/就绪或 schema/jOOQ 改动；纯检测器不记录直接指标。新增实现说明、纯单元测试与架构边界规则；未新增 PostgreSQL 集成测试，因为现有 CLOSED ASC 范围查询未改变，既有集成测试与完整 verify 已覆盖查询边界。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketGapDetectorTest,MissingRangeTest` 定向 PASS；连续、单/连续/分离缺口、重复冲突、OPEN、排序、空/单根、混合范围、全部七种 interval、时区、输入不可变、大缺口、固定种子生成序列与范围不变量 | PASS |
| L2/L3 | 当前用户环境 `./mvnw test` — 102/102 PASS；`./mvnw verify` — 102/102 单元 + 39/39 PostgreSQL 集成 PASS，含架构、W05、W02、Binance REST/WS、Spring Modulith、Flyway 与 jOOQ 一致性 | PASS |
| Initial environment | 受限沙箱首次全量 `test` 102 项中 16 个既有 REST/WS 本地 mock 因 loopback socket `Operation not permitted` 报错；获准当前用户环境重跑全部通过，无断言或主机安全配置改动 | ENVIRONMENT_FAILURE |

Files: Market Application 检测器与结果、Market Domain 范围值类型、两项新单元测试、架构测试、`MARKET-RECOVERY.md` 和实施跟踪。Deviation: none。Blocker: none。Remaining risk: B01 不评估 expected latest CLOSED 或 freshness；B02 负责，W07 负责恢复，见 `M2-GAP-01`。下一批 M2-W06-B02 仅在 Human Review 后开始；本批不提交，不宣告 M2 ACCEPTED。

## M2-W06-B02 — Freshness / Expected Boundary

Date: 2026-10-03
Source Revision (base): `3b087af` (`main` = `origin/main`)
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 于本批入口确认 M2-W06-B01 已审核通过、提交推送且远端 CI PASS；M1 ACCEPTED、M2 IN_PROGRESS，M2-W01 至 M2-W05 均已接受。入口工作树 CLEAN。读取 INDEX、15A/15B/15E、03A/03C/03D/03E、12K/12M 对应条款、Market 后端说明、现有实现/测试及跟踪；无 SPEC_CONFLICT。

Scope: Market Application 新增 `MarketFreshnessEvaluator`、`MarketFreshnessAssessment`、`FreshnessStatus` 与 `MarketGapReport`。单次 `QspClock` 快照，`assessedAt - allowedCloseDelay` 后以 UTC epoch 对 `MarketInterval.duration()` 向下对齐，再减一个 interval 得预期最新 CLOSED 的 openTime；在准确 grace deadline 生效。空 CLOSED 历史为 UNKNOWN，已知 latest >= expected 为 FRESH，否则 STALE。合并 B01 内部 ranges 与尾部 `[latest + interval, expected + interval)`；不逐根枚举、不虚构首部。`qsp.market.freshness.allowed-close-delay` 为 Market 自有非空非负 Duration，配置文件 `PT1M` 仅为部署默认值，非正式规格数值。评估器无直接指标；运行时指标留待 W07/W08。无 DB/REST/WS、恢复/调度、事件、质量/就绪、schema/jOOQ 改动。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketFreshnessEvaluatorTest,MarketFreshnessPropertiesTest,MarketGapDetectorTest,LayerArchitectureTest` 定向 PASS；包含 1m/15m/1h/4h/1d、精确 grace 边界、零/正 grace、时区、UNKNOWN/FRESH/STALE、B01 组合、单次时钟采样、越界与配置校验 | PASS |
| L1 initial | 新增测试首轮两个样例错误：1d 样例开盘取 12:00 而非 UTC 00:00；手工构造的内部缺口与 latestClosed 自相矛盾。修正样例后定向通过，未改生产断言或弱化期望 | TEST_DEFECT |
| L2/L3 initial | 受限沙箱首次 `./mvnw test` 112 项中 16 个既有 REST/WS 本地 mock 因 loopback socket `Operation not permitted` 报错；其余无失败 | ENVIRONMENT_FAILURE |
| L2/L3 | 获准当前用户上下文 `./mvnw test` 112/112 PASS；`./mvnw verify` 112/112 单元与 39/39 PostgreSQL 18.6 集成 PASS，含 W05、W02、Binance REST/WS、Spring Modulith、Flyway validate 和 jOOQ 一致性 | PASS |

Files: Market Application 四个类型、Market internal freshness 配置两个类型、`application.yml`、两项新测试、架构测试、`MARKET-RECOVERY.md` 和实施跟踪。Deviation: none。Blocker: none。Remaining risk: W07 尚需以持久 CLOSED 查询和可信边界编排 Startup/Gap-fill/重连恢复；W08 尚需最终质量/就绪评估，见 `M2-GAP-01`。下一批 M2-W07-B01 仅在 Human Review 后开始；本批不提交，不宣告 M2-W06 或 M2 ACCEPTED。

### M2-W06-B02 — Human acceptance

Date: 2026-10-03。Human 确认 B02 Human Review PASS、已提交推送为 `96e02f1`，远端 CI PASS。原 B02 实施、环境和测试历史保留。

## M2-W07-B01 — Startup / Gap-Fill Recovery

Date: 2026-10-03
Source Revision (base): `96e02f1` (`main` = `origin/main`)
Risk: R3
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS，M2-W01 至 M2-W06 各批由 Human 接受；入口工作树 CLEAN。读取 INDEX、15A/15B/15E、03A–03E、12K/12M 相关恢复、时间及测试条款，Market 后端说明、现有 Gateway/Repository/Processor/Gap/Freshness/架构测试与追踪；无 SPEC_CONFLICT。

Scope: Market Application 新增显式 `MarketRecoveryCoordinator`、恢复状态、不可变结果及有界设置。以 `(symbol, interval)` 单飞，重复触发明确 `ALREADY_RUNNING`；从 PostgreSQL 有界 CLOSED 历史和 QspClock 预期边界生成 GapReport，空库只取配置初始窗口。按缺口时间游标分页，每页校验后仅用 `ProcessMarketKlineUseCase(RECOVERY)` 写入；最终重读并重算，完整时停在 `RECONCILING`，失败为 `FAILED`。历史网关失败一次后退出，分类由既有 Market-owned `MarketHistoryException` 提供，不做紧密重试。生产不自动启动恢复、不启用 Live Gate、不引入对账/竞态/Live boundary/Readiness、schema、jOOQ 或跨模块依赖。

Verification（Java 25.0.3、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketRecoveryCoordinatorTest` 11 项、`MarketRecoveryPropertiesTest` 1 项单元 PASS；`MarketRecoveryCoordinatorIT` 2 项 PostgreSQL 集成 PASS，覆盖空库、连续、内部/尾部缺口、大缺口多页、部分失败重启、重复、冲突、页数/回看/超时/空页、429/超时/5xx 分类与单飞 | PASS |
| L2/L3 | 当前用户环境初次 `./mvnw test` 120/120 PASS；补齐窗口边界、配置、大缺口和错误分类测试后最终 `./mvnw verify` 124/124 单元 + 41/41 集成 PASS，含 W06、W05、W04、W03、W02、Spring Modulith、Flyway 和 jOOQ 一致性 | PASS |
| Initial environment | 默认 shell 为 Java 8，首轮 compile 不能解析既有 Java 文本块；切换 Java 25。受限沙箱首次 Testcontainers 被拒绝访问 Docker socket；获准当前普通用户环境重跑通过，无 sudo/root | ENVIRONMENT_FAILURE |

Files: 新增 Market Application 四个生产类型、内部 recovery 配置两个类型、Coordinator/配置单元与 PostgreSQL 集成测试；修改 `application.yml`、`MARKET-RECOVERY.md` 及实施跟踪。Deviation: none。Blocker: none。Remaining risk: B02 仍须关闭 REST/WS 竞态盲区、对账并建立 Live boundary；B01 仅显式补数、未自动启动或 READY，见 `M2-RECOVERY-01`。Gateway 暂态失败单次退出，见 `M2-RECOVERY-02`。下一批 M2-W07-B02 仅在 Human Review 后开始；本批不提交，不宣告 M2-W07 或 M2 ACCEPTED。

### M2-W07-B01 — Human Review / Rework 1

Date: 2026-10-03。Human Review 指出原 B01 对暂态 REST 历史失败只请求一次，缺少 QSP-03E §49 所需受控有界重试；批次退回 IN_PROGRESS。原 B01 测试与环境失败历史保留，不将原结果追认为正式 ACCEPTED。

Rework 1 Status: COMPLETED_READY_FOR_REVIEW。只对 Market-owned `TIMEOUT/RATE_LIMIT/TEMPORARY_TRANSPORT/SERVER_ERROR` 重试；`CLIENT_REQUEST_ERROR/PROTOCOL_ERROR/MAPPING_ERROR` 不重试。每逻辑页最多 3 次总尝试（含首次），固定 1 秒退避；429 取固定退避与 provider-neutral Retry-After 较大值，封顶 30 秒。QspClock 整轮 2 分钟默认超时优先，等待前、等待后和网关调用后检查。Market 自有 `RecoveryRetryWaiter` 允许测试推进时钟；生产 `TimedRecoveryRetryWaiter` 使用有界可中断等待，不使用 `Thread.sleep`、线程池或任务队列。结果区分逻辑页、网络尝试和重试次数，并保留稳定错误分类；暂态耗尽为 `HISTORY_RETRY_EXHAUSTED`。无 B02、schema/jOOQ、Live Gate 或 Readiness 改动。

Verification（Java 25.0.3、PostgreSQL 18.6）：定向单元与 PostgreSQL 集成 PASS，覆盖 TIMEOUT/5xx/transport/429 重试成功、Retry-After 封顶、永久失败不重试、精确尝试预算、超时阻断下一次请求、同页 cursor、先前成功页持久、耗尽后同 Coordinator 再运行及重建后续补数、RECOVERY 零 Live 事件。`./mvnw test` 130/130 PASS；最终 `./mvnw verify` 130/130 单元 + 42/42 集成 PASS，含 W02–W06、Spring Modulith、Flyway 与 jOOQ 一致性。配置测试首次使用的 100000 天仍在纳秒可表示范围，改成 200000 天后通过，归类 TEST_DEFECT；等待中断处理的首次编译因局部 catch 变量重名失败，改名后完整 verify 通过，归类 REGRESSION_CAUSED_BY_BATCH（已修复）。两者均未弱化生产断言。历史 Java/Docker 沙箱 ENVIRONMENT_FAILURE 记录不变。Deviation: none。Blocker: none。B01 待 Human Review；B02 不开始。

### M2-W07-B01 — Human acceptance

Date: 2026-10-03。Human 确认 B01 Human Review PASS，已提交并推送为 `0e13346cfb862ddca39173a5a2cc5021257820e0`，远端 CI PASS。原审核退回、rework、环境失败与测试修复历史均保留。

## M2-W07-B02 — Reconciliation / Race Window / Live Boundary

Date: 2026-10-03
Source Revision (base): `0e13346cfb862ddca39173a5a2cc5021257820e0` (`main` = `origin/main`)
Risk: R3
Status: COMPLETED_READY_FOR_REVIEW

Entry: M1 ACCEPTED、M2 IN_PROGRESS，M2-W01 至 M2-W07-B01 已由 Human 接受，入口工作树 CLEAN。以 INDEX、15A/15B/15E、03A–03E、12K/12M、Market 实现说明和代码/测试界定本批；未发现 SPEC_CONFLICT。未修改正式 `docs/QSP-*.md`。

Scope: Market-owned `ClosedKlineFacts` 统一 Repository、Gap 和对账的 CLOSED 业务相等性。`MarketReconciler` 对配置 4 根（可配置 2–20，受 REST 单页/回看限制）的有界 REST 与 PostgreSQL CLOSED 双向核对；本地缺失只经 RECOVERY 处理，REST 缺失为 INCOMPLETE，不同事实为 CONFLICT，保留自然键/固定原因且不覆盖。每轮 `MarketRuntimeRecoveryResult` 关联 runId、计数、最终报告、对账结果和边界供 W08 读取。补数与对账/边界 continuation 共用 B01 单飞。`MarketRuntimeSupervisor` 通过实际 CONNECTED 回调在固定最多 4 worker、订阅数大小的有界队列中执行恢复；恢复期间 WS 帧立即使用 RECOVERY 写 PostgreSQL，无专用 Kline 缓冲或回调线程 REST。对账后在每订阅锁内用一次 QspClock 快照重读缺口/新鲜度和最新 CLOSED，检查连接/代次后安装自然键边界与 `MarketRecoveryState.READY`。生产 Gate 要求 CONNECTED、恢复 READY、已安装边界和键严格晚于边界；仅连续下一根 CLOSED 可 LIVE，首次 durable close 后推进边界。跳根、冲突、断线、调度拒绝与关闭均撤销 Live；重新连接先恢复。W08 的 MarketReadinessEvaluator、最终质量映射与公开状态 API 未实现；无 schema/jOOQ、Strategy/Trading 改动。

Verification（Java 25.0.4、PostgreSQL 18.6）：

| Level | Command / result | Classification |
|---|---|---|
| L1 | `MarketReconcilerTest,MarketRecoveryPropertiesTest,LayerArchitectureTest` PASS；同事实、scale/元数据排除、冲突不覆盖、本地/REST 缺失、配置和模块边界 | PASS |
| L2 | `MarketRecoveryCoordinatorIT` PostgreSQL PASS；WS 在 REST 中途到达、RECOVERY 零事件、首根边界后事件一次、重复/迟到帧、WS/REST 不同 CLOSED 冲突、跳根补数、断线重连、边界短临界区与并发帧排序、断线先赢抑制事件、旧连接冲突结果不能污染新连接 | PASS |
| Startup | `BinanceMarketRuntimeConfigurationTest` PASS；配置订阅只注册一次、关闭退订；默认 disabled 的全量测试无真实 Binance 网络 | PASS |
| L3 | `./mvnw test` 141/141 PASS；`./mvnw verify` 141/141 单元 + 49/49 集成 PASS，含 W02–W07-B01、Spring Modulith、Flyway validate、jOOQ 一致性 | PASS |
| Initial environment | 默认 Java 8 首轮 compile 不支持既有文本块；受限沙箱首次 Docker socket 和 loopback 被拒。切换 Java 25 并经自动审查后在普通用户上下文通过；审查曾因用量上限暂时不能执行重跑，重试窗口恢复后完成。无 sudo/root 或主机安全修改 | ENVIRONMENT_FAILURE（已解决；保留历史） |
| Corrections | 首轮新增架构测试发现 recovery 配置跨入 `market.internal.binance`，已把订阅装配移至 Binance 内部配置；全量 verify 首轮发现重复 Gate Bean 装配，已删除；新增边界测试首轮缺 Optional import、启动测试误用尚不支持的 ETHUSDT，均修正后通过 | REGRESSION_CAUSED_BY_BATCH / TEST_DEFECT（已修复） |

Files: Market application/domain 的对账、运行时、边界与共享比较；Binance runtime 配置、recovery/persistence 配置、`application.yml`、单元/PostgreSQL/启动测试、`MARKET-RECOVERY.md` 和实施追踪。Deviation: none。Blocker: none。Remaining risk: 最终公开质量/Readiness 权威和状态读取由 W08 实施；本批运行时内存冲突证据进程重启后靠重新对账重建，不设新表。下一批 M2-W08-B01 仅在 Human Review 后开始；本批不提交，不宣告 M2-W07 或 M2 ACCEPTED。

### M2-W07-B02 — Human acceptance

Date: 2026-10-03。Human 确认 M2-W07-B02 Human Review PASS，已提交推送为 `3cd9d8f`，远端 CI PASS。M2-W07 Work Unit 接受；M2 继续 IN_PROGRESS。

## M2-W08-B01 — MarketReadinessEvaluator

Date: 2026-10-03。State: COMPLETED_READY_FOR_REVIEW；不提交，待 Human Review。

Entry: M1 ACCEPTED、M2 IN_PROGRESS，M2-W01 至 M2-W07 均获 Human 接受；入口工作树 CLEAN，HEAD `3cd9d8f`。读取 INDEX、15A/15B/15E、03A–03E、12K/12M 与 Market 后端文档、运行时/处理器/架构测试及跟踪；无 SPEC_CONFLICT。

Scope: 新增 Market application 的不可变 `MarketReadinessInput`、`MarketReadinessAssessment`、稳定有序原因码和 `MarketReadinessEvaluator`。只取一次 QspClock，通过既有 W06 FreshnessEvaluator 重新计算当前预期边界；按 CONFLICT > GAP > STALE > RECOVERING > UNKNOWN > HEALTHY 派生质量。READY 为 CONNECTED、恢复 READY、最新 CLOSED FRESH、GapReport 无缺口、对账 CONSISTENT、有效 Live boundary、未停止的合取；所有硬阻断为 NOT_READY，V1 保留 DEGRADED 不派生。W07 每订阅 Slot 供 Gate 和状态查询派生；Gate 要求当前候选评估 READY 和连续下一根，Supervisor 在过期下一根进入处理器前转 RECOVERY 并重入恢复。无 DB/网络 Gate 调用，无 HTTP、schema、jOOQ 或跨业务模块改动。指标仅固定低基数标签。

Verification（Java 25.0.4、PostgreSQL 18.6）：`MarketReadinessEvaluatorTest` 矩阵、原因、时钟、质量与边界 PASS；`MarketRecoveryCoordinatorIT` 的真实事务、W07 竞态/边界与新增断线、重连、过期候选 Gate PASS。`./mvnw test` 161/161 PASS；`./mvnw verify` 161/161 单元 + 50/50 集成 PASS，含 Spring Modulith、Flyway validate、jOOQ。`git diff --check` PASS。首轮受限沙箱 Docker socket `Operation not permitted` 为 ENVIRONMENT_FAILURE；受控提权后通过，历史保留。首轮全量 test 的 `DISCONNECTED` 恢复状态未生成原因码为 REGRESSION_CAUSED_BY_BATCH，已修正并重跑全绿。

Files: Market application 四个新类型及 W07 Slot/Supervisor、Market persistence Bean 接线、评估矩阵/PostgreSQL/配置测试、测试时钟、`MARKET-RECOVERY.md` 与实施跟踪。Deviation: none。Blocker: none。Remaining risk: W08-B02 尚须实现公开状态读取与 HTTP，并按实时源事实刷新；本批没有公开 Endpoint。下一批 M2-W08-B02 仅在 Human Review 后开始；不宣告 M2-W08 或 M2 ACCEPTED。

## M2-W08-B02 — Status / Read API

Date: 2026-10-03。State: COMPLETED_READY_FOR_REVIEW；不提交，待 Human Review。

Entry: Human 确认 W08-B01 Review PASS、已提交推送且远端 CI PASS；入口工作树 CLEAN，HEAD `c2fc1bb`。M1 ACCEPTED、M2 IN_PROGRESS，W01–W08-B01 已接受。按 INDEX→15A/15B→15E 及 03A–03E、12I/12K/12M、现有 API/Market 实现与测试完成预检；无 SPEC_CONFLICT。

Scope: 增加三条版本化只读 GET。历史复用 PostgreSQL CLOSED 查询和绑定版本/筛选/limit 的 opaque cursor，公开 `CursorPageResponse`（50 默认、200 上限、`limit+1`，无 COUNT）。最新 CLOSED 无数据为 204。Status 结合最新持久化 CLOSED、无变更的运行态快照和 `MarketReadinessEvaluator` 每次重算；记录流入口 `lastMessageReceivedAt`，GET 不创建 Slot。现有 DecimalString 和 Instant JSON 基线直接用于公开视图；公共错误封套处理验证/坏 cursor。低基数 readiness/age gauges 在采集时读取当前状态。无 schema、jOOQ、前端、命令或 SSE 改动。

Verification: 定向服务、HTTP、指标、架构测试 PASS；PostgreSQL 18.6 历史三页、OPEN 排除、空状态/历史与 GET 行数不变 PASS。Java Temurin 25.0.4 下完整 `./mvnw test` PASS；`./mvnw verify` 169/169 单元、53/53 集成 PASS，含 Spring Modulith、Flyway validate、jOOQ 一致性。`git diff --check` PASS。首轮受限沙箱的本地 mock socket 禁止及 Red Hat JDK Mockito 自附加失败归类 ENVIRONMENT_FAILURE，使用既有 Temurin 工具链与允许本地测试 socket 的执行环境后通过；新 HTTP 集成测试首轮未在夹具中执行 Flyway 归类 TEST_DEFECT，修正后全量 verify 通过。失败历史保留。

Files: Market 公开状态视图、应用查询/运行态快照、内部 HTTP/指标与 Bean 接线、公共分页 DTO/验证错误、单元/HTTP/PostgreSQL/架构测试、`MARKET-READ-API.md` 与实施追踪。Deviation: none。Blocker: none。Remaining risk: Cursor 跨请求不保证全局数据库快照，按自然键向前翻页；这是文档化的读取一致性语义。下一批 M2-EXIT-B01 仅在本批 Human Review、提交和远端 CI 后开始；不宣告 M2-W08 或 M2 ACCEPTED。

### M2-W08-B02 — Human acceptance

Date: 2026-10-03。Human 于 M2-EXIT-B01 入口确认 W08-B02 已通过 Human Review、提交推送，且远端 CI green；当前 HEAD/origin/main 为 `0246fd949a550d58c779678b81ab1956bf00000f`。M2-W08 Work Unit 接受；M2 未获接受。

## M2-EXIT-B01 — Milestone Exit Review, Attempt 1

Date: 2026-10-03。Verification-only；冻结源码 `0246fd949a550d58c779678b81ab1956bf00000f`，入口工作树 CLEAN。M1 ACCEPTED，M2 W01–W08 已获 Human ACCEPTED，M3 NOT_STARTED。读取 INDEX、15A/15B/15E、03A–03E、12I/12K/12M 相应条款，M2 后端说明、实现/测试/迁移/构建/CI 与跟踪；未发现 SPEC_CONFLICT。远端 CI green 由 Human 本批入口确认；本环境无 `gh`，未独立读取 run。

Fresh `./mvnw verify`：首次受限沙箱本地 mock REST/WS socket `Operation not permitted`，Surefire 153 tests、1 关联配置失败与 16 socket errors，归类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m2-exit-verify.log`。在获准当前用户环境重跑完全相同命令成功：Java 25.0.3、Maven Wrapper 3.9.14、PostgreSQL 18.6；Surefire 169/169、Failsafe 53/53 PASS，0 failure/error/skip。Spring Modulith、PostgreSQL 空库 V001–V003、Flyway validate、jOOQ fresh generation/committed-source 对比、Market 并发与各套件及 M0/M1 后端回归均通过。日志 `/tmp/qsp-m2-exit-verify-approved.log`；无 sudo/root、Flyway repair、H2 替代或生成源码改动。

Static Exit audit: QSP-15E §14 明确要求低基数 `market_gap_detected_total`、`market_recovery_run_total`、`market_recovery_failure_total` 及当前 WS connection-state 指标。Market 生产源码中已有处理、WS 状态变化 counter、对账、Readiness/age 指标，但无缺口检测/恢复运行/失败指标；WS 仅有变化计数，没有当前状态 gauge。此前风险登记未给这些必需观测明确延期。分类 IMPLEMENTATION_GAP / REWORK_REQUIRED；不得在 Exit 批补生产功能。其余 23 项必需 Exit 验证分类 PASS；QSP-15E 40 项需求追溯、85 项最终标准（#83 FAIL）及 25 项拒绝条件详见 `M2-COMPLETION-REPORT.md`。M2 与本批均 REWORK_REQUIRED，M3 NOT_STARTED。仅修改实施追踪、完成报告及后端说明中的纯状态文字；不提交、不宣告 M2 ACCEPTED。

## M2-REWORK-B01 — Market Observability Completion

Date: 2026-10-03。Human 确认 Exit 决定为 REWORK_REQUIRED，并批准将盘点中新发现的 `market_kline_received_total` 与原四项一起纳入本批；五项范围为当前 WS 连接态、规范化 Kline 接收、运行态缺口检测、已接受恢复运行、终态恢复失败。入口 HEAD `0246fd949a550d58c779678b81ab1956bf00000f`，工作树原有未提交文档：`PROJECT_STATUS.md`、`docs/backend/MARKET-DOMAIN.md`、`MARKET-KLINE-PROCESSING.md`、`MARKET-PERSISTENCE.md`、`docs/implementation/MILESTONE-PLAN.md`、`RISK-REGISTER.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md` 及未跟踪 `M2-COMPLETION-REPORT.md`；均保留。入口 `git diff --check` PASS。

实现：`ProcessMarketKlineUseCase` 在有效 envelope 进入后记录 received，故重复与持久化失败仍计入，原始无效帧不计入；Supervisor 对配置订阅注册五态 one-hot 连接 gauge，在 Live 跳过一根或多根 CLOSED 时记录缺口；RecoveryCoordinator 在单飞取得后记录一次 run，对每次非空运行态 gap 评估记录一次检测，对不为 READY/RECONCILING 的最终 episode 记录一次 failure。新增指标失败不改变 Market 事实；所有标签只用配置订阅的 symbol/interval 或固定连接枚举。完整十二项清单与 Micrometer 名、类型、标签及语义见 `docs/backend/MARKET-OBSERVABILITY.md`。无 Prometheus registry，未宣称暴露名。

验证：Java Temurin 25.0.4、PostgreSQL 18.6。定向处理/恢复/WS/运行态配置及 PostgreSQL 恢复测试 PASS；最终 `./mvnw test` 156/156 PASS；最终 `./mvnw verify` 156/156 Surefire、53/53 Failsafe PASS，包含 Spring Modulith/架构、WebSocket、Gap/Freshness、Recovery/重试/重启、对账/Live 边界、Readiness、Read API、事件、持久化/并发、Flyway V001–V003 与 jOOQ 一致性。最终日志：`/tmp/qsp-m2-rework-test-final.log`、`/tmp/qsp-m2-rework-verify-final.log`。前次 Exit 文档写 169 Surefire，但其原始成功日志 `/tmp/qsp-m2-exit-verify-approved.log` 的实际汇总是 153；本批增加三项测试后为 156，保留原报告并记录此核对差异。受限 shell 首轮选中 Java 8 导致编译失败；切至 Java 25 后通过。受限 sandbox 的 Mockito 自附加失败归类 ENVIRONMENT_FAILURE，获准当前用户环境后同一定向测试通过；最终 verify 的首次批准审查超时且未执行命令，重试一次后通过。失败历史保留。

状态：COMPLETED_READY_FOR_REVIEW。原 `M2-EXIT-B01=REWORK_REQUIRED`、`M2=REWORK_REQUIRED`、`M3=NOT_STARTED` 不变；失败 Exit 报告不改为 PASS。本批不重跑 Exit、不提交。Human Review、提交推送且远端 CI green 后，下一批才重做 M2-EXIT-B01。

## M2-EXIT-B01 — Attempt 2（Market Observability Rework 后重审）

Date: 2026-10-03。候选源码 `3a1e4a54561e44ede2968d0e56cce368b6faea9e` (`main`，`HEAD=origin/main`，入口工作树干净)。M1 与 M2-W01..W08 已 Human ACCEPTED；M2-REWORK-B01 已 Human Review PASS、提交推送，远端 CI green 由 Human 交接确认；前次 M2-EXIT-B01 在 `0246fd9` 的 REWORK_REQUIRED 历史保留。Java Red Hat OpenJDK 25.0.3，Maven Wrapper 3.9.14；本次 Testcontainers PostgreSQL 18.6，Redis 未运行。默认 shell 指向 Java 8，命令显式选用 Java 25。

Goal: 仅重跑 M2 Exit 验证、重审 QSP-15E §14/REQ-001..040/最终标准 1..85/拒绝条件 25 项，不新增功能、不启动 M3。状态：**REWORK_REQUIRED**；M2 仍 REWORK_REQUIRED，M3 NOT_STARTED。

新鲜 `cd unx && ./mvnw verify` 首次在受限环境失败：Surefire 156 中 1 failure、16 errors、0 skip，原因是本机 REST/WS mock socket 权限拒绝；Failsafe 未执行，分类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m2-exit-rerun-verify.log`。获准当前用户环境原命令重跑 `BUILD SUCCESS`：Surefire **156/156**、Failsafe **53/53**，0 failure/error/skip，含 PostgreSQL 18.6 空库 Flyway V001–V003/validate、jOOQ 生成比较、Market 并发、Mock REST/WS、恢复、事件、Readiness、Read API、Modulith/ArchUnit 与 M0/M1 后端回归；日志 `/tmp/qsp-m2-exit-rerun-verify-approved.log`。没有 sudo/root、H2 替代、Flyway repair、手工 SQL patch 或源码修改。前次 Exit 文档 169 与原始成功日志 153 的历史差异保留，绝不作为本次计数。

静态审查：12 项 §14 逻辑指标语义均可对应当前 Micrometer 名、低基数标签及更新点；无 Prometheus registry，不声称 exporter 名。新增五项有局部指标异常隔离；但旧 `ProcessMarketKlineUseCase` 在事务性写入/事件处理后的旧计数与计时调用没有隔离 `MeterRegistry` 异常，`MarketRuntimeSupervisor` 亦有未隔离旧调用。指标故障可中断 Kline 处理/事务，此性质没有故障注入测试。按 Human 交接的 Exit 硬条件，分类 IMPLEMENTATION_GAP / `M2-EXIT-OBS-02` Q0 BLOCKER；测试绿不能证明故障隔离。Exit 不修生产代码或测试。完整 32 项验证矩阵、12 项指标清单、40 项 REQ、85 项最终标准（#83 FAIL）、25 项拒绝条件（全部 ABSENT）、限制及禁止组件扫描见 M2-COMPLETION-REPORT.md 的 Attempt 2。

Files Modified: `PROJECT_STATUS.md`、`docs/implementation/M2-COMPLETION-REPORT.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md`，仅实施证据/跟踪。Known Deviations: none。Remaining risk: 指标异常隔离 Q0 blocker；其他有界限制与部署前置条件见完成报告。下一步应由独立有界 M2 Rework 修复并故障注入验证，随后新鲜重审 Exit；不在本批提交、不自宣 M2 ACCEPTED。

## M2-REWORK-B02 — Market Metric Failure Isolation

Date: 2026-10-03。入口 source revision `3a1e4a54561e44ede2968d0e56cce368b6faea9e`；`git status/diff --check/diff --name-only/diff` 已核对，保留前次 Exit 的六份未提交实施文档：`PROJECT_STATUS.md`、`docs/implementation/M2-COMPLETION-REPORT.md`、`MILESTONE-PLAN.md`、`RISK-REGISTER.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`。前次 M2-EXIT-B01 Attempt 2 的 REWORK_REQUIRED、156/53 验证及完整矩阵保持不变。本批只处理 Market 指标故障隔离，不重跑 Exit、不启动 M3。

修改前盘点：`unx/src/main/java/com/qsp/market` 中 49 个指标操作语法调用点，4 个已隔离、45 个未隔离，分布于 Processor、RuntimeSupervisor、LiveRuntimeState、RecoveryCoordinator、REST、WebSocket、jOOQ Repository、ReadMetrics 八个文件；四个数据库 Timer 共用一处注册代码。每组指标名、类型、业务相对位置、失败影响与原行号见 `docs/backend/MARKET-OBSERVABILITY.md` 的 B02 盘点。没有已实现的 ingestion-delay、recovery retry/duration/completed 或 DistributionSummary 指标。

实现：新增 Market 范围的 `MarketMetricRecorder`，窄边界隔离 counter 查找/递增、gauge 与稳定 timer 注册、timer 记录，`RuntimeException` 仅来自指标操作；业务调用在 `try/finally` 中独立执行，业务异常原样传播，不捕获 `Error`。警告按固定指标名和操作去重，只记异常类，不记录任意异常消息。无指标重试、持久化、队列、调度或外部服务。既有四个 jOOQ DB operation 与 REST latency 指标仍安全预注册，保留原有“未调用时已存在”的指标合同。§14 十二项指标名称、标签、更新点及计数语义未改。

故障注入：`ThrowingMarketMeterRegistry` 可在 counter/gauge/timer 注册、counter 递增、timer 记录时确定性抛出。Processor 单元测试比较控制组与故障组的结果、写入次数及事件次数，覆盖 received/processed/closed/duplicate/conflict/timer/事件计数，持久化失败仍返回原 `PERSISTENCE_FAILED` cause。Recovery 单元测试覆盖接受运行、终态失败、缺口指标故障及单飞释放；WS reconnect 测试覆盖 gauge/连接态/重连计数故障；Readiness 与 Read Gauge 测试覆盖 assessment 不变、注册失败不触发状态读取；REST mock 测试覆盖请求/延迟/失败指标故障。PostgreSQL 18.6 `KlineClosedEventPublicationIT` 在 CLOSED 指标故障下仍验证 OPEN→CLOSED、ABSENT→CLOSED、回滚、消费者失败、重复，以及新加重复/冲突断言；`MarketKlineRepositoryIT` 验证 Timer 注册/记录故障下事务读写仍成立。

验证：Java 25.0.3、Maven Wrapper 3.9.14、PostgreSQL 18.6。定向单元测试获准环境 PASS；完整 `./mvnw test` Surefire **164/164**、0 failure/error/skip，日志 `/tmp/qsp-m2-rework-b02-test.log`。首次完整 `./mvnw verify` Surefire 164 PASS、Failsafe 55 中 1 failure：数据库计时器改为懒注册违反既有预注册合同，分类 `REGRESSION_CAUSED_BY_BATCH`；保留日志 `/tmp/qsp-m2-rework-b02-verify.log`，恢复安全预注册后最终重跑 `./mvnw verify` **BUILD SUCCESS**，Surefire **164/164**、Failsafe **55/55**、0 failure/error/skip，日志 `/tmp/qsp-m2-rework-b02-verify-final.log`。含 Flyway V001–V003/validate、jOOQ 一致性、Spring Modulith/ArchUnit、Market 并发、Mock REST/WS、恢复/重启、Gap/Freshness、Readiness、Read API、事件和 M0/M1 后端回归。首次定向受限环境 Mockito 自附加失败分类 `ENVIRONMENT_FAILURE`，获准当前用户环境原命令通过；未使用 sudo/root 或削弱主机安全。

状态：`COMPLETED_READY_FOR_REVIEW`。生产行为仅改指标异常隔离；无 HTTP/API、schema/Flyway、jOOQ 生成源、领域/恢复/事件/Readiness 语义变更，无 M3 工作。`M2-EXIT-B01=REWORK_REQUIRED`、`M2=REWORK_REQUIRED`、`M3=NOT_STARTED` 保持。需 Human Review、提交推送、远端 CI green 后另批重跑 Exit。Known Deviations: none。Remaining risk: Human/CI/Exit 尚未完成，不以本批测试自宣 M2 ACCEPTED。

## M2-EXIT-B01 — Attempt 3（Metric Failure Isolation Rework 后当前 HEAD 新鲜审查）

Date: 2026-10-03。入口 `HEAD=origin/main=c3245a86d2a2be42bf926b652275601f50e273a3`、`main`、工作树 CLEAN；Human 交接确认 M2-REWORK-B02 Human Review PASS、已提交推送且当前 HEAD 远端 CI green。M1 ACCEPTED，M2-W01..W08 与 Rework B01/B02 ACCEPTED；Attempt 1 (`0246fd9`) 与 Attempt 2 (`3a1e4a5`) 的 REWORK_REQUIRED 历史原样保留，M3 NOT_STARTED。按 INDEX→15A/15B→15E、03A–03E、12D/12I/12K/12M 及后端实现/测试/迁移/跟踪复核；本批只验证与整理证据，源码冻结，无正式 `docs/QSP-*.md` 改动，未发现 SPEC_CONFLICT。

首次 `./mvnw verify` 由 shell 默认 Java 8 导致 Surefire fork class version 错误，0 项执行；第二次显式 Java 25 在受限沙箱执行 Surefire 164 中 1 failure、18 errors（本地 mock socket/Mockito 自附加被拒），Failsafe 未运行。均分类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m2-exit-verify.log` 与 `/tmp/qsp-m2-exit-verify-java25.log`，不当作业务回归或 PASS。获准当前用户权限后，Java 25.0.3、Maven Wrapper 3.9.14 在同一 HEAD 新鲜运行 `./mvnw verify`：**BUILD SUCCESS**，Surefire **164/164**、Failsafe **55/55**，0 failure/error/skip；PostgreSQL 18.6 空库 V001–V003、Flyway validate、jOOQ 逐文件生成一致性、Modulith、Market 全链路及 M0/M1 后端回归 PASS，日志 `/tmp/qsp-m2-exit-verify-approved.log`。无 sudo/root、无安全配置削弱。

硬复核：B02 先前 49 个指标操作盘点已重新映射到当前 46 个 `MarketMetricRecorder` 业务调用点（Timer.Sample 操作合并），46/46 经隔离、0 直接不安全、0 不确定。Processor/Repository/Event/Recovery/Gap/WS/Readiness/REST 故障注入证明指标故障不改变业务事实、结果、事件、恢复/重连/就绪或 HTTP；12 项 §14 指标语义 PASS，Prometheus registry NOT CONFIGURED。QSP-15E 40/40 REQ COVERED，最终验收 85/85 PASS，25/25 拒绝条件 ABSENT；33 项验证矩阵全部 PASS。逐项证据、风险/延期/限制/环境历史与安全范围扫描见 `M2-COMPLETION-REPORT.md` Attempt 3。M2-EXIT-OBS-01/02 当前已解决，前次失败不改写；无当前 Q0 blocker。

Files: 仅 `PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md`、`M2-COMPLETION-REPORT.md` 跟踪/证据。无生产、测试、迁移、jOOQ 生成源或配置行为变更；不提交。Known Deviations: none。Remaining limitations: 进程内单飞、运行态 Live boundary、非快照 cursor、生产消费者 registry 部署前置、仅配置订阅、Prometheus 未配置与正式延期项均已明列。结果：`M2-EXIT-B01=COMPLETED_READY_FOR_REVIEW`、`M2=READY_FOR_REVIEW`、`M2=NOT ACCEPTED`、`M3=NOT_STARTED`；下一步仅待 Human Review，不启动 M3。

### M2-EXIT-B01 — Human Milestone Review PASS / post-review tracking

Human 正式决定：`M2-EXIT-B01=ACCEPTED`、`M2=ACCEPTED`；受审源码修订为 `c3245a86d2a2be42bf926b652275601f50e273a3`（`c3245a8`），`M3=NOT_STARTED`。当前入口 HEAD `1a6969b` 是该受审源码之后的纯跟踪/证据文档提交；未把文档提交误当受审源码。Attempt 1 `REWORK_REQUIRED` → M2-REWORK-B01 → Attempt 2 `REWORK_REQUIRED` → M2-REWORK-B02 → Attempt 3 `COMPLETED_READY_FOR_REVIEW` → Human Milestone Review PASS 的原始次序与结论保持不变。M2 的进程内单飞、运行态 Live boundary、非快照 cursor、生产消费者 registry 部署前置、仅配置订阅、未配置 Prometheus 及后续延期责任继续有效。

本次仅作审后实施跟踪定稿，不重跑验证、不修改生产/测试/迁移/jOOQ/配置/正式规格、不启动 M3。M2 无未解决退出阻断；后续可建议 M3 — Deterministic Strategy Runtime，由独立批次启动。

## M3-W01-B01 — ExecutionMode / Time / Immutable Strategy Context

Date: 2026-10-05. Base revision `d9da1d3` (`main=origin/main`), initial working tree clean. M0/M1/M2 Human ACCEPTED; M2 accepted source `c3245a8`, post-acceptance tracking present, remote CI green per Human handoff. M3 initially NOT_STARTED. Scope R2, QSP-15F-REQ-001–006/037–038 contract evidence only. Read INDEX → 15A/15B → 15F W01, 04A–04D, relevant 03A/03C/03E, 12K/12M, Market public contracts, architecture tests and tracking. No SPEC_CONFLICT.

Implemented: one `ExecutionMode` enum, caller-supplied immutable `TimeContext`, public `market.api.MarketSnapshot` built from the accepted CLOSED `MarketKlineView` and `MarketReadiness`, and immutable `StrategyContext` with minimal Indicator/Signal snapshots, read-only Position/Portfolio facts, Config identity and optional AI reference. Market as-of is Kline openTime; marketTime equals its closeTime. Validation returns typed `INVALID_CONTEXT` with stable reasons for missing parts, market-time mismatch, symbol/interval/version mismatch and future Indicator/Signal/Position facts. Position version is preserved independently of current strategy version for existing Position lineage. The indicator value map is key-sorted and copied; Position list is copied; both cannot be changed through accessors. AI reference carries no fact timestamp, so future AI payload temporal ordering is deferred. No runtime, indicator/signal engine, decisions, M4 financial authority, schema, Flyway, jOOQ, repository or external side effect added.

Files: `AGENTS.md`, `PROJECT_STATUS.md`, `docs/backend/STRATEGY-RUNTIME.md`, `docs/implementation/{MILESTONE-PLAN,WORK-QUEUE,WORK-UNIT-LOG,RISK-REGISTER}.md`; `unx/src/main/java/com/qsp/market/api/MarketSnapshot.java`; new `strategy/domain/context` records/typed failure, minimal `strategy/domain/indicator/IndicatorSnapshot.java`, `strategy/domain/signal/SignalSnapshot.java`; `unx/src/test/java/com/qsp/strategy/domain/context/StrategyContextTest.java`, `unx/src/test/java/com/qsp/architecture/StrategyContextArchitectureTest.java`. No formal QSP spec edit or Known Deviations change.

Verification: Java 25.0.3, targeted `StrategyContextTest,StrategyContextArchitectureTest,ModularityTest` PASS (no Spring required for pure context test); initial sandbox `./mvnw test` failed 171 tests with 1 failure/18 errors from blocked local mock socket and Mockito attach, classified `ENVIRONMENT_FAILURE`, log `/tmp/qsp-m3-w01-b01-test.log`; identical command in current-user environment PASS 171/171, log `/tmp/qsp-m3-w01-b01-test-approved.log`. `./mvnw verify` in current-user environment PASS 171/171 Surefire + 55/55 Failsafe, PostgreSQL 18.6/Flyway V001–V003, jOOQ source verification, Spring Modulith, M2 tests, logs `/tmp/qsp-m3-w01-b01-verify.log` and final-source rerun `/tmp/qsp-m3-w01-b01-verify-final.log`. No sudo/root or host security weakening. `git diff --check` PASS. Pure context tests need no DB, Redis, Binance or network.

Status: `COMPLETED_READY_FOR_REVIEW`. M3 remains IN_PROGRESS; W01 and M3 are not ACCEPTED. Next `M3-W01-B02` only after Human Review. Risks tracked in RISK-REGISTER; blocker none.

Post-review: Human ACCEPTED W01-B01 at `bc544c3`, committed and pushed; remote CI green per B02 handoff. This does not imply M3 acceptance.

## M3-W01-B02 — Runtime Result Contracts

Date: 2026-10-05. Entry `HEAD=origin/main=bc544c3`, clean working tree. Human handoff confirms W01-B01 ACCEPTED, committed/pushed, remote CI green; local `gh` is unavailable, so remote CI was not independently queried. M0/M1/M2 ACCEPTED; M3 IN_PROGRESS. Read INDEX, 15A/15B, 15F W01-B02, 04A/04E and 04D identity, existing W01 input contracts, architecture gates, and tracking. No SPEC_CONFLICT.

Scope: pure `DecisionType`, Strategy-owned `ReasonCode`, immutable typed `DecisionEvidence`, `StrategyDecision`, and `StrategyEvaluationResult` with deterministic normalization and structural invariants. No generated ID/time, EvaluationKey, runtime algorithm, persistence, schema, event, or Trading authority. QSP-04A/04E full evaluation identity belongs to W07. Empty pure result rejected; explicit NO_ACTION/SKIP required. W06 owns runtime selection and later business rule validation.

Files: `unx/src/main/java/com/qsp/strategy/domain/decision/*`, `unx/src/test/java/com/qsp/strategy/domain/decision/StrategyEvaluationResultTest.java`, `unx/src/test/java/com/qsp/architecture/StrategyContextArchitectureTest.java`, `docs/backend/STRATEGY-RUNTIME.md`, and implementation tracking. No formal spec, schema, Flyway, jOOQ, event, or Trading change.

Verification: Java 25.0.3; targeted `StrategyEvaluationResultTest,StrategyContextTest,StrategyContextArchitectureTest,ModularityTest` PASS. First default Java 8 compile attempt failed on existing Java 25 source syntax (ENVIRONMENT_FAILURE). First sandbox full `test` ran 177 with 1 failure/18 errors from local mock socket/Mockito attach restriction (ENVIRONMENT_FAILURE), log `/tmp/qsp-m3-w01-b02-test.log`. Same Java 25 command in current-user environment PASS 177/177, `/tmp/qsp-m3-w01-b02-test-approved.log`. Final-source `./mvnw verify` PASS Surefire 177/177 + Failsafe 55/55, PostgreSQL 18.6/Flyway V001–V003, jOOQ and Modulith, log `/tmp/qsp-m3-w01-b02-verify-final.log`. `git diff --check` PASS. No sudo/root or security weakening. Status `COMPLETED_READY_FOR_REVIEW`; next W02-B01 only after Human Review.

Post-review: Human ACCEPTED W01-B02 at `edc1341`, committed and pushed; remote CI green per W02-B01 handoff. W01 is ACCEPTED. This does not imply M3 acceptance.

## M3-W02-B01 — Indicator Model / Registry

Date: 2026-10-05. Entry `HEAD=origin/main=edc1341`, clean working tree. Human handoff confirms W01-B02 and W01 ACCEPTED, committed/pushed, remote CI green; remote CI was not independently queried. M0/M1/M2 ACCEPTED; M3 IN_PROGRESS. Read INDEX, 15A/15B, 15F W02-B01/B02, 04A/04B, accepted Market API, W01 contracts, architecture tests, and implementation tracking. No SPEC_CONFLICT.

Scope: immutable IndicatorType/Key/Definition/Requirement/Status/Result/Value/Snapshot, CLOSED-only IndicatorContext, HistoryRequirement, pure IndicatorCalculator and immutable constructor-based Registry. IndicatorKey is canonical definition identity derived from type and sorted bounded scalar parameters; human alias is explicit on IndicatorRequirement. Input selection is part of parameters. Same type with two configurations has two keys; no giant switch. Structural definition validation belongs to B01, formula parameter validation to W03, full StrategyVersion validation/freeze/hash to W05. B02 owns Engine, history/continuity/no-look-ahead validation and readiness aggregation.

Files: `unx/src/main/java/com/qsp/strategy/domain/indicator/*`, `unx/src/test/java/com/qsp/strategy/domain/indicator/*`, W01 StrategyContext test, Strategy architecture test, `docs/backend/STRATEGY-INDICATORS.md`, `docs/backend/STRATEGY-RUNTIME.md`, and implementation tracking. No schema, Flyway, jOOQ, formula, Engine, Signal, Decision or Trading change.

Verification: Java 25.0.3; targeted Indicator model/Registry + W01 context + architecture/Modulith PASS. Sandbox full `./mvnw test` ran 184 with 1 failure/18 errors from blocked local socket/Mockito attach, classified ENVIRONMENT_FAILURE and preserved at `/tmp/qsp-m3-w02-b01-test.log`. Current-user `./mvnw test` PASS 184/184 at `/tmp/qsp-m3-w02-b01-test-approved.log`; final-source `./mvnw verify` PASS Surefire 184/184 + Failsafe 55/55 including M2, PostgreSQL 18.6/Flyway V001–V003, jOOQ and Modulith at `/tmp/qsp-m3-w02-b01-verify-final.log`. No sudo/root or security weakening. `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`. M3 remains IN_PROGRESS; W02 and M3 are not ACCEPTED. Next `M3-W02-B02` only after Human Review. Risks M3-IND-01 and M3-DECIMAL-01 remain assigned to W03; no new known deviation or blocker.

Post-review: Human ACCEPTED W02-B01 at `52d3d24`, committed and pushed; remote CI green per W02-B02 handoff. W02 as a Work Unit remains unaccepted pending B02 review.

## M3-W02-B02 — Indicator Engine / Readiness / History Requirement

Date: 2026-10-05. Entry `HEAD=origin/main=52d3d24`, clean working tree. Human handoff confirms M0/M1/M2 ACCEPTED, M3 IN_PROGRESS, W01 ACCEPTED, W02-B01 ACCEPTED and remote CI green; remote CI was not independently queried. Read INDEX, 15A/15B, 15F W02 and rejection conditions, 04A/04B, accepted indicator and Market API contracts, architecture tests and implementation tracking. No SPEC_CONFLICT.

Scope: pure Registry-dispatched Engine computes only declared requirements; IndicatorKey deduplicates across aliases while duplicate alias is rejected. Calculator-owned minimum/prior-close history determines a bounded Market public API query. Context freezes scope/time and validates CLOSED, ASC, unique, no-look-ahead input. Required suffix at T drives per-indicator NOT_READY; unsupported and calculator failures remain explicit; aggregate status includes PARTIALLY_READY. A public `MarketQueryService.intervalDuration` method exposes canonical `MarketInterval.duration()` without a Strategy dependency on Market domain/internal. Precision policy and low-cardinality best-effort observation are established. No formula, Signal/Decision, schema, Flyway or jOOQ change.

Verification: Java 25.0.3; Engine/Builder/observation/StrategyContext/architecture targeted tests PASS. First sandbox full test ran 197 with 1 architecture failure and 19 socket/Mockito errors; environment errors classified ENVIRONMENT_FAILURE. First current-user full test exposed `market.api` -> `market.domain` architecture failure from an initial facade, classified REGRESSION_CAUSED_BY_BATCH; the facade was removed and public query contract adopted. Final-source sandbox `./mvnw test` ran 197 with 1 failure/18 errors from restricted socket/Mockito, classified ENVIRONMENT_FAILURE and preserved at `/tmp/qsp-m3-w02-b02-test-sandbox.log`. Current-user `./mvnw test` PASS 197/197 at `/tmp/qsp-m3-w02-b02-test-final.log`. Final-source `./mvnw verify` PASS Surefire 197/197 + Failsafe 55/55, including PostgreSQL 18.6/Flyway V001–V003, jOOQ, and Modulith, at `/tmp/qsp-m3-w02-b02-verify-final.log`. `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`. M3 remains IN_PROGRESS; W02 and M3 are not ACCEPTED. Next `M3-W03-B01` only after Human Review. M3-IND-01 and M3-DECIMAL-01 remain OPEN for W03; no known specification deviation.

Post-review: Human ACCEPTED W02-B02 and W02 at `a49db0c`, committed and pushed; remote CI green per W03-B01 handoff. This does not imply M3 acceptance.

## M3-W03-B01 — Trend & Momentum Calculators

Date: 2026-10-05. Entry `HEAD=origin/main=a49db0c`, clean working tree. Human handoff confirms M0/M1/M2 ACCEPTED, M3 IN_PROGRESS, W01/W02 ACCEPTED, and remote CI green. Read INDEX → 15A/15B → 15F W03-B01/B02 boundary → 04A/04B and accepted indicator, Market and implementation contracts. No SPEC_CONFLICT. Managed worktree creation failed with `Git is unavailable`; work continued in the initially clean repository checkout. No commit.

Scope: pure EMA, SMA, Wilder RSI, MACD and PRICE_CHANGE calculators only, with typed immutable parameter records, CLOSE-only field, calculator-owned minimum history, common BigDecimal `MathContext(34, HALF_EVEN)`, explicit regression vectors, and production Registry factory. SMA and PRICE_CHANGE use only their trailing continuous suffix; recursively seeded EMA, RSI and MACD consume all supplied contiguous history. Invalid selected Market prices are typed INVALID_MARKET_INPUT. Formal QSP formulas and V1 project-policy choices are distinguished in `docs/backend/STRATEGY-INDICATORS.md`. No W03-B02 calculator, Signal, Decision, Runtime, schema, Flyway, jOOQ, or external side effect.

Verification: Java 25.0.3; targeted production formula/Engine/Registry/Builder/Strategy architecture PASS. Initial sandbox `./mvnw test` ran 203 tests with 1 failure/18 errors from blocked local socket and Mockito attach, classified ENVIRONMENT_FAILURE, log `/tmp/qsp-m3-w03-b01-test.log`. Same source in current-user environment PASS 203/203, log `/tmp/qsp-m3-w03-b01-test-approved.log`; `./mvnw verify` Surefire 203/203 + Failsafe 55/55 PASS with PostgreSQL 18.6, Flyway V001–V003, jOOQ and Modulith, log `/tmp/qsp-m3-w03-b01-verify.log`. After used-suffix boundary refinement, final-source targeted tests PASS, `./mvnw test` 203/203 PASS at `/tmp/qsp-m3-w03-b01-test-final.log`, and `./mvnw verify` Surefire 203/203 + Failsafe 55/55 PASS at `/tmp/qsp-m3-w03-b01-verify-final.log`. `git diff --check` PASS; no formal QSP spec edit.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS, W03 and M3 are not ACCEPTED. Next `M3-W03-B02` only after Human Review. Risks M3-IND-01, M3-DECIMAL-01 and M3-HISTORY-01 remain OPEN for later W03/W06/W09 work. No known specification deviation or blocker.

Post-review: Human ACCEPTED W03-B01 at `56ec021`, committed and pushed; remote CI green per B02 handoff. W03 as a Work Unit remains unaccepted pending B02 review.

## M3-W03-B02 — Volume / Flow / Volatility / Structure Calculators

Date: 2026-10-05. Entry `HEAD=origin/main=56ec021`, clean working tree. Human handoff confirms M0/M1/M2 ACCEPTED, M3 IN_PROGRESS, W01/W02 and W03-B01 ACCEPTED, and remote CI green; remote CI was not independently queried. Read INDEX → 15A/15B → 15F W03-B02/W04 boundary → 04B, accepted W02/B01 code, Market public facts, architecture gates and tracking. No SPEC_CONFLICT. No commit.

Scope: pure VOLUME_MA, VOLUME_RATIO, TAKER_BUY_RATIO, ATR, RECENT_HIGH and RECENT_LOW calculators, each with own HistoryRequirement and typed results, fixed numerical regression, production Registry integration, and no Engine formula branch. Volume field selects raw BASE_VOLUME or QUOTE_VOLUME. Volume Ratio uses preceding N bars only; zero baseline yields typed DIVISION_BY_ZERO. Taker Buy Ratio uses current raw base/taker-buy volumes; zero/zero maps to READY zero. ATR uses previous-close True Range, first N TR arithmetic seed, then Wilder recurrence, consuming all supplied contiguous history. Recent extrema and volume windows use trailing suffix including current where specified. BigDecimal MathContext(34, HALF_EVEN) reused. The recommended V1 window/base-volume choices, zero policies and Wilder recurrence are documented as project policies, not represented as formal mandates. No Signal/Decision/Runtime, schema, Flyway, jOOQ, external side effect, or formal QSP spec change.

Verification: Java 25; targeted six formulas, B01 formulas, Registry, Engine and architecture PASS. Initial restricted sandbox full test ran 210 tests with 1 failure/18 errors from local socket and Mockito attach limits, classified ENVIRONMENT_FAILURE and preserved at `/tmp/qsp-m3-w03-b02-test.log`; same source in current-user environment passed 210/210. After final regression fixtures, final-source `./mvnw test` PASS 211/211 at `/tmp/qsp-m3-w03-b02-test-final.log`; `./mvnw verify` PASS Surefire 211/211 + Failsafe 55/55 at `/tmp/qsp-m3-w03-b02-verify-final.log`, including M2, PostgreSQL 18.6/Flyway V001–V003, jOOQ and Modulith. `git diff --check` PASS. No sudo/root or host security change.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS, W03 and M3 are not ACCEPTED. Next `M3-W04-B01` only after Human Review. M3-HISTORY-01 remains OPEN for versioned Live/backtest history depth; M3-IND-01 and M3-DECIMAL-01 remain OPEN for W09/W06. No known specification deviation or blocker.
# M3-W04-B01 — Signal Model / Definition / Engine

Date: 2026-10-05. Entry `HEAD=origin/main=7e79582`, clean working tree. Human handoff confirms M0/M1/M2, W01/W02/W03 ACCEPTED and remote CI green; remote CI not independently queried. Read INDEX, 15A/15B, 15F W04-B01/B02, 04A/B/C/D boundaries, accepted Market/Indicator/Strategy contracts, architecture gates and tracking. No SPEC_CONFLICT.

Scope: immutable GREEN/RED/NEUTRAL state, READY/NOT_READY/FAILED calculation status, bounded BigDecimal scores, normalized extensible component keys, immutable versioned rule IDs/definitions and registry, exact alias-to-IndicatorKey resolution, required-input readiness, deterministic weighted sum/thresholds, structured immutable evidence and a pure Engine. No production experimental scoring rule is invented; tests use deterministic evaluator fixtures. Snapshot leaves previous state, Edge, definition hash and calculatedAt unresolved. No persistence, recovery, Runtime/Decision, schema, Flyway or jOOQ change. B02 owns state/Edge/recovery; W05 owns hashing.

Verification: Java 25.0.3 targeted Signal/StrategyContext/architecture tests PASS. Default terminal Java 8 caused an initial compiler parse failure; correcting JAVA_HOME to Java 25 resolved it (ENVIRONMENT_FAILURE). Restricted `./mvnw test` and `./mvnw verify` each ran 217 tests with 1 failure/18 errors in Market socket/Mockito tests; new Signal and prior W01–W03 tests passed. Logs `/tmp/qsp-m3-w04-b01-test.log` and `/tmp/qsp-m3-w04-b01-verify.log`; classified ENVIRONMENT_FAILURE consistent with earlier batches. Current-user rerun was rejected twice before execution because automatic approval review reported selected model capacity; this is a review service failure, not a safety determination. Full test/verify remain unverified. No sudo/root or host security change.

Status: `PARTIAL` pending full current-user `./mvnw test` and `./mvnw verify`; M3 remains IN_PROGRESS, W04 and M3 are not ACCEPTED. Next M3-W04-B02 only after Human Review of B01.

Verification continuation, 2026-10-05: Current user `pt-asky` and installed Java 25.0.3 confirmed. Default shell still points to Java 8, so only command-local JAVA_HOME/PATH selected existing Java 25. Both sandbox reruns repeated 217 tests with 1 failure/18 errors from local socket/Mockito restrictions; preserved at `/tmp/qsp-m3-w04-b01-retry-test-sandbox.log` and `/tmp/qsp-m3-w04-b01-retry-verify-sandbox.log` as ENVIRONMENT_FAILURE. Current-user approvals were granted for the exact commands. `./mvnw test` PASS Surefire 217/217 (0 failure/error/skip, exit 0); `./mvnw verify` PASS Surefire 217/217 and Failsafe 55/55 (0 failure/error/skip, exit 0), including PostgreSQL 18.6, Flyway V001–V003, jOOQ Generation and Spring Modulith. Logs `/tmp/qsp-m3-w04-b01-retry-test-current-user.log` and `/tmp/qsp-m3-w04-b01-retry-verify-current-user.log`. Earlier automatic approval service capacity errors remain TOOLING_ENVIRONMENT_FAILURE; those commands were not executed. No source edit, commit, push, sudo/root or host security change. Updated status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS; W04-B02 awaits Human Review.

Post-review: Human ACCEPTED W04-B01 at `a913f816c4bace82ea2c9e228192f9e7ebd42ea3`, committed and pushed; remote CI green per B02 handoff. W04 and M3 remain IN_PROGRESS.

## M3-W04-B02 — Signal State / Edge / Recovery

Date: 2026-10-05. Entry `HEAD=origin/main=a913f816c4bace82ea2c9e228192f9e7ebd42ea3`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01/W02/W03/W04-B01 ACCEPTED; remote CI green was reported by Human and not independently queried. Read INDEX → 15A/15B → 15F W04-B02/REQ-012..018 → 04A/04B/04C, accepted contracts, migrations, jOOQ/transaction/test conventions and tracking. No SPEC_CONFLICT. No commit.

Scope: pure SignalEdgeDetector, complete SignalStateScope and SignalEvaluationKey; V004 forward migration separates mutable `signal_state` from immutable `signal_snapshot`. LIVE/PAPER fixed scope and virtual run IDs are non-null and isolated. Application use case uses QspClock for metadata, calls the pure Engine and detector, and commits historical snapshot plus monotonic current state in one Spring transaction. PostgreSQL scope-row lock serializes concurrent workers; duplicate same key reuses persisted snapshot, changed calculation raises typed conflict, older input is stale. NOT_READY/FAILED remain audit-only. Recovery path validates ascending same-scope input, persists historical edge with recovery marker, and returns no fresh edge; restart loads durable baseline. No StrategyVersion lifecycle/hash, Strategy Runtime decision, Trading, Redis authority, or formal spec change. Evidence JSON is bounded to 64 KiB; NUMERIC fields retain BigDecimal. Best-effort low-cardinality Signal metrics cannot alter state.

Verification: Java 25.0.3; targeted edge matrix, scope, PostgreSQL state/snapshot round-trip, duplicate/conflict/stale, same-key and older-key concurrency, rollback, unavailable status and recovery tests PASS. Generated jOOQ via `scripts/generate-jooq.sh` on PostgreSQL 18.6 and full verify independently confirmed generated source. `./mvnw test` PASS 219/219; final source `./mvnw verify` PASS Surefire 219/219 and Failsafe 64/64, including Flyway V001–V004, jOOQ, Spring Modulith and M2/M3 regressions. Logs `/tmp/qsp-m3-w04-b02-test.log` and `/tmp/qsp-m3-w04-b02-verify.log`. First restricted generation attempt failed on Docker socket (ENVIRONMENT_FAILURE); approved current-user rerun passed. First full test found new scope package and generated-table architecture violations; corrected package boundary and narrowed table-rule allowance (REGRESSION_CAUSED_BY_BATCH). First verify found final transactional use case proxy and old Flyway count assertions (REGRESSION_CAUSED_BY_BATCH); corrected and full verify passed. No test weakened, skipped, or retried to hide a failure.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS, W04 and M3 are not ACCEPTED. Next M3-W05-B01 only after Human Review. M3-SIGNAL-01 tracks future consumer obligation to honor `freshEdge`/recovery provenance; W08 integration is not implemented here.

Post-review: Human ACCEPTED W04-B02 and W04; source committed and pushed at `d9c1efd5e21808944045bc00ab7c2ec500dfaca7`, remote CI green per W05-B01 handoff. The earlier `COMPLETED_READY_FOR_REVIEW` conclusion remains historical.

## M3-W05-B01 — Strategy / StrategyVersion / ConfigSnapshot Model

Date: 2026-10-05. Entry `HEAD=origin/main=d9c1efd`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01/W02/W03/W04 ACCEPTED and remote CI green; remote CI not independently queried. Read INDEX → 15A/15B → 15F W05-B01/B02 boundary and REQ-019..025 → 04A/B/C/D, accepted code and implementation tracking. No SPEC_CONFLICT. No commit.

Scope: distinct immutable Strategy, StrategyVersion and StrategyConfigSnapshot models; exact Strategy and version status enums; positive typed human version sequence; HUMAN/SYSTEM/AI_RESEARCH creator provenance; pure six-edge lifecycle matrix; typed BigDecimal fixed, signal-and-profit and trailing exit definitions. StrategyVersion reuses accepted IndicatorRequirement and SignalDefinition models with immutable ordered requirements. Snapshot uses an empty typed StrategyConfig because V1 defines no additional independent strategy knob; it excludes platform/risk/live configuration and secrets. Optional supplied SHA-256 digest values model unresolved config/definition hashes without generation. Optional source code revision binding is distinct from actual per-evaluation runtimeCodeRevision. No Candidate validation/freeze, canonical serialization/hash, persistence, migration, jOOQ, Champion transaction/promotion command, M4 financial authority, or Live control.

Verification: Java 25.0.3; targeted version, StrategyContext, architecture and W04 Signal Engine/Edge/Scope tests PASS. Restricted sandbox full `test` ran 225 with 1 failure/18 errors from blocked Market socket/Mockito attach, classified ENVIRONMENT_FAILURE. Approved current-user `./mvnw test` PASS 225/225; `./mvnw verify` PASS Surefire 225/225 and Failsafe 64/64, 0 failure/error/skip, including PostgreSQL 18.6, Flyway V001–V004, jOOQ and Spring Modulith. No schema/Flyway/jOOQ source changes. `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS, W05 and M3 are not ACCEPTED. Next M3-W05-B02 only after Human Review. M3-CONFIG-01 remains OPEN for canonical hash and freeze persistence in B02; M3-RUNTIME-01 remains OPEN for actual runtime code revision recording. No known specification deviation.

## M3-W05-B02 — Validation / Canonical Hash / Persistence / Freeze

Date: 2026-10-05. Entry `HEAD=origin/main=170144625d8caf6acafccbb5c73fc0eca796d448`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01/W02/W03/W04/W05-B01 ACCEPTED, B01 committed/pushed and remote CI green; remote CI was not independently queried. Read INDEX → 15A/15B → 15F W05-B02/REQ-019..025 → 04A/B/C/D, accepted contracts, persistence and tracking. No formal SPEC_CONFLICT. No commit.

Scope: structured ordered validation over constructed typed Drafts, exact Indicator calculator and Signal evaluator availability, cross-definition alias checks, explicit V1 canonical JSON and UTF-8 SHA-256 ConfigHash/DefinitionHash, typed Draft replacement/clone, transactional Candidate freeze, typed JSONB round-trip and application-side frozen resolution. V005 creates Strategy/Version/Snapshot with version uniqueness, FK/history guards, Snapshot immutability, lifecycle trigger, partial unique Champion and deferred Champion-reference checks. Internal promotion takes expected Strategy row revision, locks the row, retires old Champion and atomically switches reference; no endpoint or governance authority. jOOQ regenerated from PostgreSQL. No M4/Live/Trading behavior or formal QSP spec edit.

Verification: Java 25. First restricted jOOQ generation failed on Docker socket (ENVIRONMENT_FAILURE); approved current-user rerun passed. First PostgreSQL repository test used a non-transaction-aware test DSL and failed on deferred Champion consistency (TEST_DEFECT); switched the fixture to a transaction-aware DataSource proxy, then PostgreSQL integration passed. First full test exposed the new private persistence package missing from the ArchUnit generated-table allowlist (REGRESSION_CAUSED_BY_BATCH); narrowed rule update and 228/228 passed. Final targeted tests, current-user `./mvnw test` 231/231 and `./mvnw verify` Surefire 231/231 + Failsafe 65/65 passed; logs `/tmp/qsp-m3-w05-b02-targeted.log`, `/tmp/qsp-m3-w05-b02-test-final.log`, `/tmp/qsp-m3-w05-b02-verify-final.log`. Flyway V001–V005, PostgreSQL 18.6, generated jOOQ consistency, Modulith and prior M3/M2 regressions passed. No test was skipped or assertion weakened.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS. W05-B01 remains Human ACCEPTED; W05 as a whole is not self-declared ACCEPTED. M3-W06-B01 is next only after Human Review. The accepted V1 `StrategyConfig` has no independent knobs, so ConfigHash is constant for schema v1; changing Indicator/Signal/Exit semantics changes DefinitionHash. Production Signal evaluator registry still has no concrete rule; an unregistered evaluator fails validation. These bounded risks are recorded in RISK-REGISTER.

Post-review: Human ACCEPTED W05-B02 and W05 at `0caed0f`, committed and pushed; remote CI green per W06-B01 handoff. M3 remains IN_PROGRESS.

## M3-W06-B01 — DefaultStrategyRuntime Core

Date: 2026-10-05. Entry `HEAD=origin/main=0caed0f`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01–W05 ACCEPTED, W05 committed/pushed and remote CI green; remote CI was not independently queried. Read INDEX → 15A/15B → 15F B01/B02 boundary → 04A/04E, accepted W01–W05 contracts, architecture tests, implementation docs and tracking. No formal SPEC_CONFLICT. No commit.

Scope: one I/O-free shared `StrategyRuntime`/`DefaultStrategyRuntime` for all five modes, exact frozen Version/Config identity and as-of validation, LIVE Market gate, required Indicator and Signal readiness/failure distinction, basic BUY candidate, NONE NO_ACTION, and SELL edge without invented target. Typed `StrategyCalculationFailureException` represents FAILED Indicator/Signal without a fake Decision. Global SKIP and result ordering use accepted W01 contracts. Decision evidence is bounded and deterministic. No per-position SELL/HOLD or ExitPolicy (B02), persistence/events (W07), CLOSED-Kline/recovery orchestration (W08), or M4 financial authority.

Verification: Java 25.0.3; targeted Runtime/architecture tests PASS. Restricted sandbox `./mvnw test` ran 241 with 1 failure/18 errors from existing Market socket/Mockito restrictions, ENVIRONMENT_FAILURE, log `/tmp/qsp-m3-w06-b01-test.log`. Approved current-user `./mvnw test` PASS 241/241; `./mvnw verify` PASS Surefire 241/241 and Failsafe 65/65, 0 failure/error/skip, including PostgreSQL 18.6, Flyway V001–V005, jOOQ generation consistency and Spring Modulith; logs `/tmp/qsp-m3-w06-b01-test-current-user.log`, `/tmp/qsp-m3-w06-b01-verify-current-user.log`. W05/W04/W03/W02/W01 and M2 regression covered. No schema/Flyway/jOOQ source change. `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`; W06 and M3 remain IN_PROGRESS. Next M3-W06-B02 only after Human Review. Top-level StrategyStatus is absent from the pure Runtime input, so disabled Strategy gating remains with future application orchestration. Fresh Live edge provenance remains W08 responsibility; Runtime revision/evaluation identity remains W07/W09. No known specification deviation or blocker.

## M3-W06-B02 — Multi-Position / Exit Extension / Result Invariants

Date: 2026-10-05. Entry `HEAD=origin/main=2b00ead`, clean working tree. Human handoff confirms M0/M1/M2, M3-W01–W05 and W06-B01 ACCEPTED; B01 committed/pushed with remote CI green (not independently queried; local `gh` unavailable). Read INDEX → 15A/15B → 15F §§154–184 → 04A/04D/04E/05F and 15G boundary, accepted contracts, implementation docs, tracking, tests and repository state. No formal SPEC_CONFLICT. No commit.

Scope: one pure Runtime evaluation now returns at most one BUY plus one explicit SELL/HOLD for each Position. It rejects duplicate Position IDs, wrong originating StrategyVersion and exit mode mismatch. A pure ExitPolicy registry resolves FIXED_PROFIT and SIGNAL_AND_PROFIT against immutable precomputed currentNetProfitRate and frozen thresholds. TRAILING_PROFIT observes immutable peak/activation/drawdown facts but returns HOLD only: accepted frozen definition lacks minimumExitProfitRate and optional signal rule for safe full trigger. No financial calculation, peak/Position mutation, DB lookup, schema/migration/jOOQ source change, W07 persistence, W08 orchestration, or M4 authority. ResultValidator enforces target/count/exclusivity/conflict rules; Evidence has explicit bounds. See M3-EXIT-01.

Verification: Java 25.0.3. Targeted Runtime/Context/Result/architecture tests PASS. Initial new-test fixture/BigDecimal equality failures were TEST_DEFECT and corrected before final targeted PASS. Restricted `./mvnw test` ran 250 with existing Market socket/Mockito 1 failure/18 errors, ENVIRONMENT_FAILURE, log `/tmp/qsp-m3-w06-b02-test.log`. Approved current-user `./mvnw test` PASS 250/250; final-source `./mvnw verify` PASS Surefire 250/250 and Failsafe 65/65, 0 failure/error/skip, including PostgreSQL 18.6, Flyway V001–V005, jOOQ generation consistency and Spring Modulith; logs `/tmp/qsp-m3-w06-b02-test-current-user.log`, `/tmp/qsp-m3-w06-b02-verify-final.log`. W06-B01, W05–W01 and M2 regressions covered. `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`; W06 and M3 remain IN_PROGRESS, M4 NOT_STARTED. Next M3-W07-B01 only after Human Review. Trailing SELL completion is explicitly deferred to formal definition/M4 financial authority rather than assumed complete.

## M3-W07-B01 — Evaluation / Decision Schema & Persistence

Date: 2026-10-05. Entry `HEAD=origin/main=8ba7ea469d73adfa23d24c74a28231445fa64773`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01–W06 ACCEPTED, W06 committed/pushed and remote CI green. Read INDEX → 15A/15B → 15F W07-B01/B02 boundary → 04A/04C/04D/04E and accepted code, implementation docs, migrations, tests, tracking. No formal SPEC_CONFLICT. No commit.

Scope: V006 adds separate StrategyEvaluation and StrategyDecision tables, six-dimensional unique logical key with non-null normalized runScope, source CLOSED Kline and immutable Version/Snapshot references, optional SignalSnapshot natural-key FK, target/duplicate constraints, and historical update/delete guards. Application and jOOQ adapter save one supplied completed result set atomically and offer narrow audit lookup. Evidence schema v1 stores exact decimal strings and rejects over 4,096 UTF-8 bytes before insertion. RuntimeRevision uses existing embedded sourceRevision, including explicit UNKNOWN fallback. No event publication, claim/reuse workflow, retry policy, W08 orchestration, Trading mutation, or Live authority. See docs/backend/STRATEGY-EVALUATION.md.

Verification: Java 25.0.3. Initial restricted Maven attempt used an empty temporary dependency cache and could not resolve cached artifacts (ENVIRONMENT_FAILURE; no source/test conclusion). Normal offline Maven compilation and targeted unit tests PASS. Approved current-user PostgreSQL 18.6 targeted verify initially exposed an OffsetDateTime raw SQL binding defect in the new test fixture (REGRESSION_CAUSED_BY_BATCH); explicit `timestamptz` casts fixed it. Final targeted test and jOOQ generation PASS. Current-user `./mvnw test` PASS 253/253; final-source `./mvnw verify` PASS Surefire 253/253 + Failsafe 66/66, 0 failure/error/skip, including Flyway V001–V006, jOOQ consistency, Spring Modulith, W06–W01 and M2 regression. Later NULL-global-duplicate, oversize-before-insert, and required SignalSnapshot assertions passed targeted PostgreSQL verify and final full verify. Logs `/tmp/qsp-m3-w07-b01-targeted-final.log`, `/tmp/qsp-m3-w07-b01-test.log`, `/tmp/qsp-m3-w07-b01-verify-final.log`.

Status: `COMPLETED_READY_FOR_REVIEW`; W07 and M3 remain IN_PROGRESS; M4 NOT_STARTED. Next M3-W07-B02 only after Human Review. No known specification deviation. Remaining risk: B02 still must implement EvaluationKey claim/reuse, concurrent duplicate suppression, controlled FAILED retry and post-commit transactional events; W08 must bind source event and fresh/recovery semantics.

Post-review: Human ACCEPTED W07-B01 at `a7cffac`, committed and pushed; remote CI green per B02 handoff. The original READY_FOR_REVIEW conclusion remains historical.

## M3-W07-B02 — Idempotent Evaluation / Evidence / Transactional Events

Date: 2026-10-06. Entry `HEAD=origin/main=a7cffac`, clean working tree. Human handoff confirms M0/M1/M2, M3-W01–W06 and W07-B01 ACCEPTED, B01 committed/pushed and remote CI green. Read INDEX → 15A/15B → 15F W07-B02/REQ-030..038 → 04E/04C/01, accepted code, schema, event conventions and implementation tracking. No formal SPEC_CONFLICT. No commit.

Scope: PostgreSQL transaction-scoped advisory lock over full EvaluationKey, lock-then-recheck claim/reuse, STARTED in-progress outcome, immutable COMPLETED/SKIPPED reuse, terminal FAILED without automatic retry, safe FailureCode, one transaction for new Evaluation/Decisions and rollback on persistence failure. StrategyEvaluatedEvent records each newly final Evaluation; BUY/SELL alone produce StrategyDecisionCreatedEvent. Minimal payload and QspClock time, caller correlation propagation, Spring Modulith transactional listener/JDBC Registry commit-before-consumption, at-least-once contract. V007 adds failure_code and Flyway-managed Modulith 2.1.1 PostgreSQL V2 publication table; local framework auto-DDL disabled; jOOQ regenerated from migrated PostgreSQL. Public bounded historical query resolves frozen hashes/revision and stored Evidence. Low-cardinality counters and safe technical failure log added. No W08 KlineClosedEvent consumer/Signal orchestration or M4 authority.

Verification: Java 25; restricted Testcontainers could not connect Docker socket, ENVIRONMENT_FAILURE; approved current-user targeted PostgreSQL test then passed after fixing test listener registration. First full verify exposed a new Spring proxy private-field test defect; changed test to access listener methods, then targeted PASS. Final current-user `./mvnw test` PASS 253/253 and `./mvnw verify` PASS Surefire 253/253 + Failsafe 68/68, 0 failure/error/skip, including PostgreSQL 18.6, Flyway V001–V007, jOOQ generation consistency, Modulith registry, W07-B01/W06–W01/M2 regression. Logs `/tmp/qsp-b02-events-targeted.log`, `/tmp/qsp-m3-w07-b02-test.log`, `/tmp/qsp-m3-w07-b02-verify-final.log`. No test weakened or skipped.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS and M4 NOT_STARTED. Next M3-W08-B01 only after Human Review. W08 must defer work until after claim, coordinate SignalState scope lock/revision and snapshot writes safely with the Evaluation transaction, run potentially failing pure Runtime before state writes, and retain fresh versus recovery edge authority. No known formal specification deviation.

Post-review: Human ACCEPTED W07-B02 at `38720df`, committed and pushed; remote CI green per W08-B01 handoff. The original READY_FOR_REVIEW conclusion remains historical.

## M3-W08-B01 — KlineClosedEvent Evaluation Orchestrator

Date: 2026-10-06. Entry `HEAD=origin/main=38720df`, clean working tree. Human handoff confirms M0/M1/M2 and M3-W01–W07 ACCEPTED, W07-B02 committed/pushed and remote CI green. Read INDEX → 15A/15B → 15E/15F W08-B01 and B02 boundary → 03C/03E/04A–04E, accepted application/market contracts, tests and tracking. No formal SPEC_CONFLICT. Managed worktree tool was unavailable; created local `m3-w08-b01` branch. No commit.

Scope: Spring Modulith listener delegates committed M2 KlineClosedEvent to application orchestrator. Public Market query verifies exact durable CLOSED key and closeTime, readiness is checked before and after bounded history preparation. Live enumerates Strategy identities, selects only current Champion, fixes frozen Version/Config hashes, and uses a six-field EvaluationKey. W02 IndicatorContextBuilder fixes max calculator minimum-history window with no look-ahead; W02/W03 IndicatorEngine, W04 SignalEngine/SignalState lock, W06 Runtime/ResultValidator and W07 Evaluation claim/transactional events are reused. New deferred Signal callback validates Runtime before any SignalSnapshot/state write in the same transaction. Duplicate and stale handling is explicit. No-M4 Portfolio provider returns unavailable; full BUY chain uses a test-only fixture and production Signal registry remains empty. No Recovery reconstruction, M4 authority, schema, Flyway or jOOQ change. See docs/backend/STRATEGY-ORCHESTRATION.md.

Verification: Java 25; initial default Java 8 compile was ENVIRONMENT_FAILURE, Java 25 compile PASS. Initial PostgreSQL test fixture lacked a durable Market row and explicit timestamptz casts (TEST_DEFECT), corrected. First full verify exposed final Modulith listener proxy and M2 publication count regressions (REGRESSION_CAUSED_BY_BATCH), corrected without reducing logical assertions. Targeted Strategy orchestration and M2 publication PostgreSQL tests PASS, including Indicator/Signal/Runtime FAILED, persistence rollback, readiness race, duplicate/concurrent BUY, and correlation propagation. Final current-user `./mvnw test` PASS 288/288 and `./mvnw verify` PASS Surefire 288/288 + Failsafe 69/69, zero failure/error/skip, including Flyway V001–V007, Modulith, W07–W01 and M2 regressions. Logs `/tmp/qsp-m3-w08-b01-targeted.log`, `/tmp/qsp-m3-w08-b01-test-final.log`, `/tmp/qsp-m3-w08-b01-verify-final.log`; `git diff --check` PASS.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS and M4 NOT_STARTED. Next M3-W08-B02 only after Human Review. M3-HISTORY-01 remains OPEN for W09 same-window replay proof; M3-PORTFOLIO-01 remains OPEN for M4 authority; M3-RECOVERY-01 remains OPEN for B02. No known formal specification deviation.

## M3-W08-B02 — Recovery Reconstruction / Live Edge Safety

Date: 2026-10-06. Entry `main=origin/main=5187807`, clean working tree; created `m3-w08-b02` branch. The base includes accepted W08-B01 and DEVX scripts/PostgreSQL shared harness. Read INDEX → 15A/15B → 15F W04/W07/W08 and recovery §§226–235/317–321 → 03E recovery/live boundary, then inspected W04 SignalState/Snapshot, W07 Evaluation events, B01 transaction, M2 public Market reads/status, migrations and tests. No formal specification conflict; no commit or push.

Scope: Strategy application `StrategySignalStateReconstructor` reconciles the exact frozen LIVE scope with public authoritative CLOSED Market history before a new B01 LIVE event. The existing W04 `recovery` snapshot column and `freshEdge=false` distinguish historical edges from fresh actions; no new execution mode, schema, migration, jOOQ type, Market event or Market internal access. The service uses the same indicator requirement depth as B01, pages a missed prefix in chronological order, verifies durable as-of Snapshot and Market fact, and returns typed accepted/gap/conflict/older outcomes. PostgreSQL scope row locking, monotonic W04 state updates and one transaction provide duplicate/concurrent safety and rollback. Conflict blocks the fresh orchestrator path. No StrategyEvaluation/Decision event, M4 authority or M6 runner is created by reconstruction.

Verification: Java 25.0.3, PostgreSQL 18.6. Restricted `check-toolchain` reported `DOCKER_SOCKET_UNAVAILABLE` (ENVIRONMENT_FAILURE); approved current-user preflight PASS. `./scripts/mvnw25.sh -DskipTests test-compile` PASS; targeted `StrategySignalStateReconstructorIT,StrategyOrchestrationIT,SignalStateRepositoryIT` PASS 17/17 after correcting one pre-B02 as-of assertion to account for the newly reconstructed historical prefix (TEST_DEFECT, failure evidence retained in Maven output). Diff review found that durable fresh Snapshot reconciliation must retain its original READY context; a new regression test covers this correction. Final-source current-user `./scripts/verify-backend.sh` PASS, Surefire 321/321 and Failsafe 78/78, zero failure/error/skip; Flyway V001–V007 and Spring Modulith regressions pass. Final log `/tmp/qsp-m3-w08-b02-verify-final.log`. `git diff --check` PASS; final diff, branch and forbidden-shortcut inspection complete.

Status: `COMPLETED_READY_FOR_REVIEW`; M3 remains IN_PROGRESS, M4 and M6 not started. W09 remains NOT_STARTED pending Human Review. M3-RECOVERY-01 mitigated pending Human Review; M3-RECOVERY-02 records potential long scope-lock duration for an extreme gap. M3-HISTORY-01 remains assigned to W09. No known formal specification deviation.

## DEVX-QSP-AUTO-B01 — GitHub Task / Review Bridge (Issue #1)

Date: 2026-10-06. Entry `main=origin/main=31a6996ae2cf0296b131aded51f83fecdc6c842d`, clean working tree. Issue #1 explicitly authorizes a dedicated branch, commit, push, and one PR. This side-track changes repository process only; M3-W08-B02 remains pending Human Review and M3-W09 remains NOT_STARTED.

Scope: Add conditional Issue/PR handoff rules to `AGENTS.md` and a review evidence template. The existing PR CI trigger remains in place. No product, runtime, schema, Flyway, jOOQ, formal QSP specification, or M3 state change.

Verification: final diff and `git diff --check` PASS; PR template inspected as plain Markdown; `.github/workflows/ci.yml` retains `pull_request`. Backend/frontend suites NOT RUN because this Batch changes process documentation only. GitHub Actions on the PR provide remote integration evidence; status is reported in the PR.

Status: `COMPLETED_READY_FOR_REVIEW`; same PR is used for any ordinary rework. Human Review and final merge approval remain Human-controlled. No known specification deviation.

## M3-W08-B02 — Human acceptance

Date: 2026-10-06. Issue #3 entry confirms Human Review PASS / ACCEPTED for W08-B02 source revision `31a6996ae2cf0296b131aded51f83fecdc6c842d`, with remote main CI green / closed. W08 is ACCEPTED; its original review-ready report and failed test attempt remain historical records. DEVX-QSP-AUTO-B01 is merged with green main CI. M3 remains IN_PROGRESS.

## M3-W09-B01 — Determinism Harness (Issue #3)

Date: 2026-10-06. Entry `main=origin/main=8ffb5a33cfd2511f59ea752d21593791f953ddd2`, clean working tree. Issue #3 authorizes one dedicated branch, commit, push, and PR. Read INDEX → 15A/15B → 15F W09-B01 and relevant 04A/04B/04C/04E determinism clauses, then inspected existing M3 engines, runtime, tests and tracking. Scope is test-only executable determinism verification; no production strategy evaluator, M3-W09-B02, schema, Flyway, jOOQ or formal specification change.

Harness: fixed version/config IDs, frozen UTC Instants and explicit RuntimeRevision provenance feed production EMA/SMA calculators, DefaultIndicatorEngine, DefaultSignalEngine, SignalEdgeDetector and DefaultStrategyRuntime. A typed logical projection compares indicator status/values, signal calculation status/state/score/component scores, edge, ordered decision type/target/reason codes and all DecisionEvidence fact maps. Decimal values are normalized for comparison; generated application/persistence IDs and timestamps are absent. Tests cover 100 repeats, reversed indicator requirement/component/parameter-map/position insertion, locale and timezone changes with teardown restoration and a JUnit resource lock, equivalent decimal scales, and canonical observable ordering.

Verification: restricted preflight Docker socket unavailable (ENVIRONMENT_FAILURE); current-user targeted Harness/Runtime/Signal/Indicator 30/30 PASS. First Harness run had wrong expected decision order and a test decimal construction mistake (TEST_DEFECT); both corrected and freshly retested. Final current-user `./scripts/verify-backend.sh` PASS: Surefire 258/258, Failsafe 78/78, no failures/errors/skips, including PostgreSQL 18.6, Flyway V001–V007, Spring Modulith and dependency tree. Log `/tmp/qsp-m3-w09-b01-verify.log`; `git diff --check` PASS. No known formal specification deviation.

Status: `COMPLETED_READY_FOR_REVIEW`; W09-B02 remains NOT_STARTED. M3 remains IN_PROGRESS and is not ACCEPTED. Pure deterministic replay proof does not establish persistence reload or a production Signal evaluator; W09-B02 and later milestones retain their stated scope.

### M3-W09-B01 — Human Review and Rework 1 (same Issue #3 / PR #4)

Date: 2026-10-06. Human Review returned `REWORK_REQUIRED` on original commit `66a45599ca4f7e62f410afb27eddb2688444bb69` despite green PR CI #58: QSP-15F §249 requires restart persistence/reload and same Signal state reconstruction as W09-B01 acceptance cases. The prior report's statement that persistence reload was outside the Batch was incorrect. That review finding and the original 30/30 targeted, 258/258 Surefire, 78/78 Failsafe results remain historical evidence.

Rework: `StrategyRuntimePersistenceDeterminismIT` uses the shared PostgreSQL 18.6 support to create/freeze and persist fixed StrategyVersion/ConfigSnapshot facts, then persists RED and GREEN Signal snapshots and their durable LIVE state through the production application/repositories. Fresh repository and use-case instances reload the frozen facts; the same CLOSED history runs through production Indicator/Signal engines and DefaultStrategyRuntime. A typed projection compares version/config hashes, Indicator status/values, Signal status/state/score/components/edge, durable Signal state and ordered decisions while excluding incidental application IDs and creation timestamps. The expected decision is explicitly BUY with `BUY_SIGNAL_EDGE` and no position target; same-key replay after reload is duplicate, not fresh.

The existing `StrategySignalStateReconstructorIT` now uses fixed identities for its deterministic case and replays authoritative CLOSED RED→GREEN history across fresh repository/use-case/reconstructor instances. Durable baseline and both snapshots match, repeated reconstruction leaves row version and snapshot count unchanged, the historical BUY_TRIGGER stays a recovery fact, a duplicate fresh evaluation has `freshEdge=false`, and no StrategyEvaluation/Decision fact is created. No second Testcontainers base, production evaluator, schema/Flyway/jOOQ or QSP formal spec change.

Verification: final-source current-user targeted Harness/Version/SignalState/Reconstructor/Runtime/Signal/Indicator tests PASS 49/49. Final `./scripts/verify-backend.sh` PASS, Surefire 258/258 and Failsafe 80/80, zero failures/errors/skips; PostgreSQL 18.6, Flyway V001–V007, Spring Modulith and dependency-tree gate pass. Logs `/tmp/qsp-m3-w09-b01-rework-targeted-final.log` and `/tmp/qsp-m3-w09-b01-rework-verify-final.log`. `git diff --check` PASS. Initial restricted Docker preflight remains classified ENVIRONMENT_FAILURE; no new code/test failure remains. Rework 1 state: `COMPLETED_READY_FOR_REVIEW` on the same PR #4; M3 remains IN_PROGRESS, W09-B02 NOT_STARTED, no formal deviation.

### M3-W09-B01 — Human acceptance

Date: 2026-10-07. Human Review PASS for reworked B01 head `fad6655cd4c2123f72f354018c59504fe42f4d93`; PR #4 merged to main as `47b2de1d6fd924fc39641cb92d0fee5291a24f28`. Issue #3 closed; main GitHub Actions CI #61 completed successfully (`backend-quality` and `frontend-quality`). B01 is ACCEPTED. The earlier `REWORK_REQUIRED` and rework evidence above remain historical. M3 remains IN_PROGRESS.

## M3-W09-B02 — Architecture / No-I/O / Frozen Input Regression (Issue #5)

Date: 2026-10-07. Entry `main=origin/main=47b2de1d6fd924fc39641cb92d0fee5291a24f28`, clean working tree; Issue #5 authorizes dedicated branch, commit, push, and one PR. Read INDEX → 15A/15B → 15F §§250–260 → directly relevant 04A/12K/12M requirements, inspected existing ArchUnit tests, B01 frozen-input tests and integration test support. No formal specification conflict.

Scope: Strengthen the existing StrategyContext ArchUnit test for runtime external I/O/framework/private-module dependencies and time/random side channels. Compile-only negative fixtures prove rejection of jOOQ/repository, HTTP, QspClock/wall clock, randomness, cross-module private access and Spring state. Pure `strategy.domain` `*Test` classes (including B01 determinism and DefaultStrategyRuntime tests) are checked against Spring/Testcontainers/database/network setup and `Thread.sleep`/`TimeUnit.sleep`; `*IT` persistence/reconstruction tests remain outside that unit boundary and retain shared PostgreSqlIntegrationTestSupport. No production code, new architecture framework, schema/Flyway/jOOQ, formal spec or M3-EXIT implementation.

Initial verification report (superseded by Rework 1 below): restricted `./scripts/check-toolchain.sh` reported Docker socket unavailable (`ENVIRONMENT_FAILURE`); approved current-user rerun PASS. Targeted architecture, negative-fixture and B01 runtime tests PASS 37/37 (`/tmp/qsp-m3-w09-b02-targeted-final.log`). Non-clean current-user `./scripts/verify-backend.sh` reported Surefire 330/330 and Failsafe 80/80, zero failures/errors/skips (`/tmp/qsp-m3-w09-b02-verify-final.log`). The 330 count is invalid as clean-source evidence because stale compiled tests remained in `unx/target` (`VERIFICATION_EVIDENCE_DEFECT`). `git diff --check` PASS. Initial B02 delivery state was `COMPLETED_READY_FOR_REVIEW`; M3-EXIT-B01 NOT_STARTED and M3 IN_PROGRESS.

### M3-W09-B02 — Human Review and Rework 1 (same Issue #5 / PR #6)

Date: 2026-10-07. Human Review returned `REWORK_REQUIRED` on initial head `4833e1b1e234d580aacb109411ea8cf08e35f1dc`. Implementation findings were positive, but the initial local non-clean `verify-backend.sh` reported Surefire 330/330 while clean PR CI #63 on that exact head reported Surefire 261/261; both reported Failsafe 80/80 and no test failures. The 330 count came from stale compiled classes in existing `unx/target`, so the earlier line remains historical but is classified `VERIFICATION_EVIDENCE_DEFECT` and must not be used as final-source acceptance evidence. CI #63 `backend-quality` and `frontend-quality` both SUCCESS.

Rework: no production or architecture-test behavior changes. Ran `./scripts/mvnw25.sh clean` successfully, deleting `unx/target`, then passed current-user `./scripts/check-toolchain.sh` and fresh `./scripts/verify-backend.sh`. The clean local run matches CI: Surefire 261/261 and Failsafe 80/80, zero failure/error/skip, with PostgreSQL 18.6, Flyway V001–V007, jOOQ generation, Spring Modulith and dependency-tree gates passing. Logs: `/tmp/qsp-m3-w09-b02-rework-clean.log` and `/tmp/qsp-m3-w09-b02-rework-verify-clean.log`. The non-clean verification script's susceptibility to stale output is a follow-up tooling observation, not a DEVX change in this Batch. Rework 1 state: `COMPLETED_READY_FOR_REVIEW` on the same PR #6; M3-EXIT-B01 NOT_STARTED, M3 IN_PROGRESS, no merge.

## M3-EXIT-B01 — Milestone Exit Review (Issue #7)

Date: 2026-10-07. Entry: clean `main=origin/main=fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`; PR #6 merged; W09-B02 reviewed head `3c90746e66688ae4c51b1f5ce5b66090971dad32`; main CI #66 green/closed per Issue #7 (`backend-quality` and `frontend-quality` SUCCESS). W01–W09 are Human ACCEPTED; W09-B01 and B02 first-review `REWORK_REQUIRED` and B02 stale-output `VERIFICATION_EVIDENCE_DEFECT` remain above. Read INDEX → 15A/15B → 15F §§429–445 and §500 → relevant 04A–04E M3 contracts; audited current main source, migrations, architecture guards, deterministic and PostgreSQL tests. No formal SPEC_CONFLICT or known formal deviation. This Batch changes only implementation tracking. It does not implement M4.

### M3 Completion Report — QSP-15F §439

- Milestone: M3. State: `COMPLETED_READY_FOR_REVIEW`; Human Milestone Review pending. Source Revision: Issue #7 PR head (`m3-exit-issue-7`; exact immutable SHA in PR metadata and description); audited source baseline `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`. Runtime Revision: each formal `StrategyEvaluation` stores the build-info `sourceRevision` returned by `BuildInfoRuntimeRevisionSource`, separately from StrategyVersion/config hashes; unavailable provenance is explicitly `UNKNOWN`, never invented.
- Runtime: `StrategyRuntime` / `DefaultStrategyRuntime` is shared by `LIVE`, `PAPER`, `BACKTEST`, `SHADOW`, `EXPERIMENT`; `StrategyContext` and nested collections are immutable, `TimeContext` carries distinct market/evaluation Instants. `StrategyContextTest`, `DefaultStrategyRuntimeTest` and `StrategyRuntimeDeterminismTest` cover context consistency, 100 frozen repeats, insertion order, locale, timezone, decimal scale and multi-position results. `StrategyContextArchitectureTest` plus violating negative fixtures prohibit Runtime I/O/framework/private-module, clock and random dependencies; `ModularityTest` verifies Spring Modulith. Pure Runtime has no side effects.
- Indicators: production registry has exactly the V1 EMA, SMA, RSI, MACD, Volume MA, Volume Ratio, Taker Buy Ratio, ATR, Recent High, Recent Low and Price Change calculators. `IndicatorCalculatorRegistryTest` covers extensibility/duplicate/unsupported; `IndicatorModelTest`, `IndicatorEngineTest`, `IndicatorContextBuilderTest` cover per-calculator history requirements, ordered CLOSED Klines, duplicate/gap validation, bounded history, immutable snapshots, warm-up `NOT_READY`, `FAILED` isolation and MathContext/BigDecimal policy. `ProductionPriceCalculatorsTest` and `ProductionVolumeStructureCalculatorsTest` cover each formula, seed/window and boundary behavior; `StrategyRuntimeDeterminismTest` covers repeated logical indicator output.
- Signal: `SignalCalculationStatus` distinguishes READY/NOT_READY/FAILED; `SignalState` is GREEN/RED/NEUTRAL, score and component maps are typed and immutable. `SignalEngineTest` covers thresholds, weights, required-input failure and stable component order. `SignalEdgeDetectorTest` covers all V1 transitions, including first observation NONE and GREEN→GREEN NONE. `SignalStateScopeTest`, `SignalStateRepositoryIT` and `StrategySignalStateReconstructorIT` cover version/symbol/interval/mode/run isolation, monotonic PostgreSQL state, duplicate/concurrent processing, restart durability, historical recovery suppression and next fresh edge.
- Strategy Versioning: distinct Strategy, StrategyVersion and StrategyConfigSnapshot IDs; DRAFT→CANDIDATE freeze with immutable definitions, cloning to a new DRAFT, SHADOW/CHAMPION/RETIRED lifecycle and one-Champion repository invariant. `StrategyVersionModelTest`, `StrategyVersionFactoryTest`, `StrategyVersionRepositoryIT` cover invalid transitions, frozen round-trip, SHA-256 canonical config/definition hashes, ordering and concurrent Champion claim. No promotion-bypass HTTP endpoint or Live enablement exists. Runtime code revision is recorded on Evaluation independently of the frozen version.
- Decisions: stable six-field `StrategyEvaluationKey` is separate from the incidental UUID; `StrategyEvaluationStatus` and BUY/SELL/HOLD/SKIP/NO_ACTION are explicit. `DefaultStrategyRuntimeTest`, `StrategyEvaluationResultValidatorTest` and `StrategyEvaluationResultTest` cover target and multi-position invariants, reason codes, immutable structured decimal-safe evidence and bounded payload. `StrategyEvaluationRepositoryIT` covers PostgreSQL claim/reuse, concurrent dedup, immutable Evaluation/Decision facts, transaction rollback and after-commit event delivery; downstream rejection cannot rewrite a historical Decision. `DecisionEvidenceJsonTest` covers persistence representation.
- Orchestration: `KlineClosedStrategyListener` delegates to application `StrategyEvaluationOrchestrator`; public Market contracts provide exact CLOSED source/readiness and bounded history via `IndicatorContextBuilder`. `StrategyOrchestrationIT` covers duplicate events, current-candle failure rollback and fresh chain; `StrategySignalStateReconstructorIT` covers restart, historical edge suppression, conflict/gap fail-closed and next fresh Live edge. Production M3's missing M4 portfolio adapter returns unavailable explicitly; fixture-only integration proves CLOSED Kline→deterministic auditable Decision without implying real execution.
- Tests: pure Runtime/formulas/edge/architecture PASS; PostgreSQL 18.6 persistence/concurrency/event/recovery PASS; frozen-input and persistence-reload determinism PASS; Spring Modulith PASS. Clean full backend verification PASS: Surefire 261/261, Failsafe 80/80, zero failures/errors/skips; Flyway V001–V007, jOOQ generation and dependency tree PASS. `./scripts/mvnw25.sh clean`, `./scripts/check-toolchain.sh` (current-user rerun), `./scripts/verify-backend.sh`, targeted pure/architecture `./scripts/mvnw25.sh -Dtest=<20 listed classes> test` (102/102) and targeted PostgreSQL `./scripts/mvnw25.sh -Dtest=<6 listed IT classes> test` (22/22) were run. Full and targeted logs: `/tmp/qsp-m3-exit-issue-7-verify.log`, `/tmp/qsp-m3-exit-issue-7-targeted-unit.log`, `/tmp/qsp-m3-exit-issue-7-targeted-it.log`. PR CI is pending at report creation and must be inspected by Human Review. Restricted preflight Docker socket failure was `ENVIRONMENT_FAILURE`; one approved current-user preflight and verification passed. No product test failure remains.
- QSP-15F §500 Final Acceptance Criteria 1–250: covered by the grouped matrix below. Missing: none found in the M3 contract. Indeterminate: none after clean local verification. Known limitations: production signal evaluator registry is empty until a formal rule is supplied; M3 cannot supply authoritative Portfolio/Position values, so production evaluation reports unavailable rather than fabricating financial facts. Long historical gap reconstruction can hold a scope lock; `M3-RECOVERY-02` remains OPEN. Frozen trailing exit lacks later M4 authority/rule fields; `M3-EXIT-01` remains OPEN, and M3 does not fabricate a trailing SELL. These are recorded scope boundaries, not a claim that trading is ready.
- Deferred to M4: Portfolio/Position financial authority, capital reservation, PnL, TradeEligibility, TradingIntent, Order/Fill and execution. Deferred later: Backtest/Experiment/Shadow runners, Promotion Gate and AI research. Blockers for M3 Exit: none found. Recommended next after Human Milestone acceptance and required main CI: M4 Portfolio / Trading Core. Ready For Review: YES; M3 remains `IN_PROGRESS`, not `ACCEPTED`.

### QSP-15F §500 acceptance matrix

Each listed range covers every numbered criterion within the range; status applies to each criterion. Source paths below are under `unx/src/main/java/com/qsp/strategy/` and test paths under `unx/src/test/java/com/qsp/`.

| Criteria | Evidence on current main | Status |
|---|---|---|
| 1–29 Runtime/context/module boundary | `domain/runtime/StrategyRuntime.java`, `domain/context/{StrategyContext,TimeContext,ExecutionMode}.java`; `strategy/domain/context/StrategyContextTest`, `architecture/{StrategyContextArchitectureTest,ModularityTest}`; negative fixtures; clean full gate | PASS |
| 30–53 Indicator contracts, CLOSED history, precision | `domain/indicator/{IndicatorCalculatorRegistry,DefaultIndicatorEngine,IndicatorContext,IndicatorPrecision}.java`; `strategy/domain/indicator/{IndicatorModelTest,IndicatorEngineTest,IndicatorCalculatorRegistryTest}`, `strategy/application/IndicatorContextBuilderTest` | PASS |
| 54–67 All 11 V1 formulas, seeds and minimum history | `domain/indicator/*Calculator.java`; `strategy/domain/indicator/{ProductionPriceCalculatorsTest,ProductionVolumeStructureCalculatorsTest}` formula and all-calculator engine cases | PASS |
| 68–80 Signal states, scores, definition and readiness | `domain/signal/{DefaultSignalEngine,SignalDefinition,SignalSnapshot}.java`; `strategy/domain/signal/SignalEngineTest` | PASS |
| 81–101 Edge scope, persistence, restart and recovery | `domain/context/SignalStateScope.java`, `application/{SignalEvaluationUseCase,StrategySignalStateReconstructor}.java`; `strategy/domain/signal/{SignalEdgeDetectorTest,SignalStateScopeTest}`, `strategy/internal/signal/{SignalStateRepositoryIT,StrategySignalStateReconstructorIT}` | PASS |
| 102–132 Version lifecycle, freeze, hashes and revision | `domain/version/*`, `application/StrategyVersionUseCase.java`, `internal/evaluation/BuildInfoRuntimeRevisionSource.java`; `strategy/domain/version/{StrategyVersionModelTest,StrategyVersionFactoryTest}`, `strategy/internal/version/StrategyVersionRepositoryIT`, `strategy/internal/evaluation/StrategyEvaluationRepositoryIT` | PASS |
| 133–153 Decision vocabulary, targets, evidence | `domain/{runtime/DefaultStrategyRuntime,decision/StrategyEvaluationResultValidator,decision/DecisionEvidence}.java`; `strategy/domain/{runtime/DefaultStrategyRuntimeTest,decision/StrategyEvaluationResultTest,decision/StrategyEvaluationResultValidatorTest}` | PASS |
| 154–184 Evaluation keys, SQL constraints, events, provenance | `domain/decision/StrategyEvaluationKey.java`, `application/SaveStrategyEvaluationUseCase.java`, `internal/evaluation/JooqStrategyEvaluationRepository.java`; Flyway V004–V007; `strategy/internal/evaluation/StrategyEvaluationRepositoryIT` | PASS |
| 185–199 Closed-event orchestration and typed boundaries | `internal/orchestration/*`, `application/{StrategyEvaluationOrchestrator,IndicatorContextBuilder}.java`; `strategy/internal/evaluation/StrategyOrchestrationIT`, `architecture/StrategyContextArchitectureTest` | PASS |
| 200–211 M4/later features absent by M3 design | `domain/decision/StrategyDecision.java` and current module inventory; architecture rule/test and explicit missing M4 financial provider in `StrategyOrchestrationConfiguration`; no execution authority | PASS |
| 212–221 Repeated/reloaded deterministic replay | `strategy/domain/runtime/{StrategyRuntimeDeterminismTest,StrategyRuntimePersistenceDeterminismIT}`, `strategy/internal/signal/StrategySignalStateReconstructorIT` | PASS |
| 222–232 Required test gates and M0/M1/M2 regression | Clean `./scripts/verify-backend.sh`: Surefire 261/261, Failsafe 80/80, Modulith, PostgreSQL 18.6/Flyway V001–V007, jOOQ and dependency tree | PASS |
| 233–246 Tracking, requirement register and review discipline | `AGENTS.md`, `PROJECT_STATUS.md`, `docs/implementation/{MILESTONE-PLAN,WORK-QUEUE,WORK-UNIT-LOG,RISK-REGISTER,KNOWN-DEVIATIONS}.md`; this report; no unrun mandatory gate | PASS |
| 247–250 No trading/Champion/financial overclaim; frozen input→Decision | `StrategyRuntimeDeterminismTest`, `StrategyRuntimePersistenceDeterminismIT`, `StrategyOrchestrationIT`; missing M4 provider returns unavailable; this report preserves Human acceptance boundary | PASS |

Rejection audit QSP-15F §§440–445: no listed hard rejection found in source or fresh tests. No schema/Flyway/jOOQ or production-code change in this Exit Batch. Historical failures and the B02 stale-output evidence defect are preserved above; none is reused as current-source proof.

### M3-EXIT-B01 — Human Milestone Review and Rework 1 (same Issue #7 / PR #8)

Date: 2026-10-07. Human Milestone Review returned `REWORK_REQUIRED` on initial Exit head `bb8ef10d7d5bed882d02a9109daed5866ff58000`, despite PR CI #68 SUCCESS (backend-quality and frontend-quality; clean Surefire 261/261 and Failsafe 80/80). Two Exit evidence/tracking findings: the Completion Report used `REQ-001–040` as the label for the §500 matrix, whose actual numbered Final Acceptance Criteria are 1–250; and the introductory M3-SIGNAL-01 risk note still read as OPEN/future W08 while the current risk table marked it CLOSED. The original report and review outcome remain in Git/PR history.

Rework 1: corrected the report to name QSP-15F §500 criteria 1–250, with its existing grouped evidence matrix unchanged. Marked the old M3-SIGNAL-01 paragraph explicitly historical and identified the table as the current state; preserved its W04-B02 risk context. Updated tracking to retain the Human review and current review-ready state. No production code, tests, schema/Flyway/jOOQ, formal QSP spec or M4 work changed. Additional local full backend rerun: NOT RUN, per Human Review's documentation-only scope; initial clean Exit and CI #68 results remain historical evidence. `git diff --check`: PASS. New-head PR CI: pending at local rework completion; must pass before Human rereview. State: `COMPLETED_READY_FOR_REVIEW` on the same PR #8; M3 remains `IN_PROGRESS`, M4 `NOT_STARTED`, and no merge.

## M3-EXIT-B01 — Post-merge Human acceptance record

2026-10-07: Issue #7 / PR #8 merged into main `85a6b1223ace6d5b07cd21e6574f28b8a214788b`; main CI #73 completed SUCCESS. Human post-merge record establishes M3-EXIT-B01=ACCEPTED and M3=ACCEPTED. M4 remains NOT_STARTED. The earlier Completion Report and REWORK_REQUIRED review paragraphs above retain their original time-specific conclusions.

## DEVX-QSP-HARDEN-B01 — Final Verification / Tracking Consistency Guard (Issue #9)

2026-10-07. Baseline main `85a6b1223ace6d5b07cd21e6574f28b8a214788b`; entry tree clean. Bounded side-track: clean final backend wrapper, read-only Node 24 tracking checker T01–T12, deterministic fixtures, frontend CI integration, minimal verification guidance, and post-M3 current-state normalization. No M4 Issue or implementation, production behavior, schema, Flyway, jOOQ, dependency, or formal QSP specification change. Historical Exit/Review evidence remains above.

Verification: `scripts/test-project-tracking.sh` 17/17 PASS under current-user permissions after restricted Node child-process `EPERM` (ENVIRONMENT_FAILURE). `scripts/check-project-tracking.sh --root .` PASS. Restricted `scripts/check-toolchain.sh` reported Docker socket unavailable (ENVIRONMENT_FAILURE); one approved current-user `scripts/verify-all.sh` PASS: toolchain/Docker, tracking, clean backend Surefire 261/261 + Failsafe 80/80, dependency tree, frontend lint/typecheck/Vitest 2/2/build/dist integrity. `git diff --check` PASS. Remote PR CI is pending at local completion and must be inspected during Human Review. State: COMPLETED_READY_FOR_REVIEW. M3 ACCEPTED; M4 NOT_STARTED.

### DEVX-QSP-HARDEN-B01 — Human Review and evidence Rework 2 (same Issue #9 / PR #10)

2026-10-07. Initial 17/17 fixture result above remains historical evidence. Human Review first returned `REWORK_REQUIRED` for T09's premature M4 Completion Report requirement and T11's incomplete reproduction of PR #8's `REQ-001–040` acceptance-label defect. Rework 1 at `70d2f80ccc8c77caecdb89bcbd96d7d5803cf8d4` fixed only checker/fixture logic; PR #10 CI #76 (push) and #77 (pull_request) both SUCCESS with backend-quality and frontend-quality green, and CI #77 reported 20/20 tracking/clean-gate fixtures plus real-repository tracking PASS. The next Human Review returned `REWORK_REQUIRED (evidence-only)` because current PROJECT_STATUS, this DEVX log and the PR body still showed initial 17/17, the original head or pending CI. No further checker logic change is required.

Evidence rework: reran `scripts/test-project-tracking.sh` in the current-user environment against the Rework 1 source: 20 tests, 20 PASS, 0 fail/skip. This includes ordinary M4 `IN_PROGRESS` without a Completion Report and the PR #8-style `REQ-001–040` label with the complete §500 criteria 1–250 matrix. Current-source `scripts/check-project-tracking.sh --root .` PASS (T01–T12); `git diff --check` PASS. New-head PR CI is pending at this evidence record and must pass before Human rereview. Scope: PROJECT_STATUS and WORK-UNIT-LOG evidence plus PR body; no checker/product/M4/formal spec/schema/dependency change. State: `COMPLETED_READY_FOR_REVIEW` on the same Issue #9 / PR #10; M3 ACCEPTED, M4 NOT_STARTED; no merge.

## DEVX-QSP-HARDEN-B01 — Post-merge acceptance projection

2026-10-07. Issue #9 / PR #10 merged into main `ccd3c09a744090ad7a8ec4dd9769a7a01294ac6d`; main CI #80 SUCCESS (`backend-quality`, `frontend-quality`). Human post-merge record establishes DEVX-QSP-HARDEN-B01 = ACCEPTED. Earlier review and rework evidence above remains historical.

## M4-W01-B01 — Portfolio / Capital Domain (Issue #11)

2026-10-07 Batch entry: clean current `main=origin/main=ccd3c09a744090ad7a8ec4dd9769a7a01294ac6d`; M1 and M3 ACCEPTED, DEVX-QSP-HARDEN-B01 ACCEPTED; dedicated branch `m4-w01-b01-issue-11`. M4 = IN_PROGRESS, M4-W01-B01 = IN_PROGRESS. Scope: pure Portfolio / Capital and immutable PortfolioSnapshot domain only; no persistence, reservation, Position, Trading, valuation, or external side effects. `M3-PORTFOLIO-01` remains OPEN.

### M4-W01-B01 — Final delivery evidence

2026-10-07. Pure immutable Portfolio, generic accounting currency, typed capital utilization, and immutable PortfolioSnapshot implemented. Cost-basis/no-external-cash-flow, TotalPnL, Equity, zero denominator, negative realized PnL and explicit frozen time are covered. Targeted `scripts/mvnw25.sh -Dtest=PortfolioTest,PortfolioDomainArchitectureTest,LayerArchitectureTest,ModularityTest test` PASS 16/16. `scripts/check-project-tracking.sh --root .` PASS T01–T12; current-user `scripts/test-project-tracking.sh` PASS 21/21 after restricted Node child-process EPERM (`ENVIRONMENT_FAILURE`). Restricted `scripts/check-toolchain.sh` reported inaccessible Docker socket (`ENVIRONMENT_FAILURE`); one approved current-user rerun PASS. Approved current-user `scripts/verify-backend-clean.sh` PASS: clean Surefire 268/268, Failsafe 80/80, zero failures/errors/skips; PostgreSQL 18.6/Flyway V001–V007, jOOQ generation, Modulith and dependency gate pass. No schema, Flyway, jOOQ source, persistence, reservation, Position, Trading, valuation, or external-side-effect changes. `M3-PORTFOLIO-01` remains OPEN for B02 production provider. M4 = IN_PROGRESS; M4-W01-B01 = COMPLETED_READY_FOR_REVIEW pending Human Review. PR CI to be recorded in the PR after the candidate head is pushed.

## M4-W01-B02 — Portfolio Persistence / Snapshot Queries (Issue #13)

2026-10-07 Batch entry: PR #12 merged; main `c8145b9539a062be394e15d68f775daa41a4c4f4`, CI #85 SUCCESS. B01 = ACCEPTED; M4 = IN_PROGRESS. Dedicated branch `m4-w01-b02-issue-13`. Human direction resolves the entry SPEC_GAP: authoritative unique Portfolio scope `executionMode=LIVE, runScope=live`; StrategyVersion is audit/origin context and not the selection key. B02 = IN_PROGRESS. Scope remains PostgreSQL Portfolio/Snapshot persistence, read-only portfolio.api, CAS, QspClock processing time and fail-closed Strategy adapter; W02 and later excluded.

### M4-W01-B02 — Final delivery evidence

2026-10-07. V008 persists Portfolio scope/authority and immutable PortfolioSnapshot rows; jOOQ regenerated from PostgreSQL 18.6 migration. Portfolio CAS rejects stale revisions and concurrent lost updates. Snapshot asOf is explicit valuation Market time; createdAt is QspClock processing time. portfolio.api queries are bounded and side-effect free; exact asOf rejects future/stale substitution. Strategy adapter consumes only portfolio.api and fails closed for missing scope/snapshot, unavailable utilization or active Position without W03 PositionContext authority. Human direction authorizes unique LIVE/live scope, never StrategyVersion mapping or hidden Portfolio creation. Focused PostgreSQL/wiring/architecture tests PASS; initial clean backend gate Surefire 269/269 and Failsafe 85/85 PASS, including Flyway V008, jOOQ consistency and Modulith. A final post-review clean rerun follows. `M3-PORTFOLIO-01` remains OPEN for W03 PositionContext. M4-W01-B02 = COMPLETED_READY_FOR_REVIEW; M4-W01 and M4 remain IN_PROGRESS. No W02 or later work.

Final post-fix clean rerun `scripts/verify-backend-clean.sh` PASS: Surefire 269/269, Failsafe 86/86, zero failures/errors/skips; PostgreSQL 18.6, Flyway V001–V008 validate, jOOQ generation consistency, Spring Modulith and dependency gate. Log `/tmp/qsp-m4-w01-b02-verify-final.log`. Initial pre-fix clean run also passed (Surefire 269/269, Failsafe 85/85); final run adds nanosecond/CAS regression. Tracking T01–T12 and `git diff --check` PASS.

PR #14 Rework 1 (same Issue/branch/PR): CI #87 frontend-quality failed at tracking checker tests because its historical fixture hard-coded the former current Batch `M4-W01-B01`; backend-quality was still running at diagnosis. Classification: REGRESSION_CAUSED_BY_BATCH. Fixture now derives the active M4 Batch from PROJECT_STATUS and removes M4 rows before constructing the historical DEVX state. Current-user `scripts/test-project-tracking.sh` PASS 21/21, `scripts/check-project-tracking.sh --root .` PASS T01–T12, `git diff --check` PASS. Restricted child-process runner failure classified ENVIRONMENT_FAILURE; one approved current-user rerun passed. CI #87 failure remains historical evidence; updated head awaits CI rerun.

PR #14 rework head `627ee46265b9025e3ccdf4c791a6121d8954328a`: GitHub Actions CI #89 completed SUCCESS; backend-quality SUCCESS and frontend-quality SUCCESS. CI #87 frontend-quality failure remains recorded above. This tracking-only evidence update requires a fresh final-head CI before Human Review handoff.

### M4-W01-B02 — Human Review Rework 2 (PR #14)

2026-10-07 Human Review at `0f940416d798d92aa5fc0e97a3ce4b58fa21299b`: `REWORK_REQUIRED`. Finding 1: offset pagination could duplicate/skip historical PortfolioSnapshots after a newer immutable insertion. Finding 2: provider could return an empty PositionContext list while valid persisted positionCapital was nonzero and activePositionCount was zero. The initial review head and CI #91 SUCCESS remain historical; acceptance was withheld. Same Issue #13, branch `m4-w01-b02-issue-13`, and PR #14 are retained.

Rework scope: replace offset history query with the existing CursorToken style, bound to portfolioId and limit and keyed by the deterministic descending `(asOf, revision, createdAt, snapshotId)` order. Reject mismatched cursor contexts and keep reads side-effect free. Strategy provider now fails closed for nonzero positionCapital in either current Portfolio or exact-asOf Snapshot, independently of activePositionCount. PostgreSQL regression tests cover insertion between pages, sort ties, cursor context binding, and nonzero positionCapital with zero count. No W03 Position authority or later M4 work added. `M3-PORTFOLIO-01` remains OPEN; B02 remains COMPLETED_READY_FOR_REVIEW pending Human Review.

Rework 2 verification on final local source: `scripts/mvnw25.sh -Dtest=PortfolioRepositoryIT,PortfolioProviderWiringIT,PortfolioPersistenceBoundaryTest,LayerArchitectureTest,ModularityTest test` PASS 19/19; `scripts/verify-backend-clean.sh` PASS Surefire 269/269 + Failsafe 89/89, zero failures/errors/skips, PostgreSQL 18.6, Flyway V001–V008, jOOQ consistency, Spring Modulith and dependency gate. Logs `/tmp/qsp-m4-w01-b02-review-rework-targeted-final.log` and `/tmp/qsp-m4-w01-b02-review-rework-verify-clean.log`. `scripts/check-project-tracking.sh --root .` PASS T01–T12; `git diff --check` PASS. No migration or generated jOOQ changes in this rework. Updated PR head CI awaits push.

## M4-W01 — Post-merge Human acceptance projection

2026-10-07. Issue #13 / PR #14 merged into main `7eaa18e99e59660028f380feb9fecce941b23c47`; main CI #94 SUCCESS, backend-quality and frontend-quality SUCCESS. Human accepted M4-W01-B02 and M4-W01. Earlier review and rework evidence remains historical. M4 stays IN_PROGRESS.

## M4-W02-B01 — CapitalReservation Domain (Issue #15)

2026-10-07. Entry baseline clean origin/main `7eaa18e99e59660028f380feb9fecce941b23c47`; dedicated branch `m4-w02-b01-issue-15`. Bounded pure domain scope: immutable reservation identity, exact BigDecimal reserve/consume/release transfers, conservation, state derivation, explicit operation time, and Portfolio identity preservation. No persistence, PostgreSQL concurrency, slot, Position, Trading, Fill, Exchange, or B02 work. `M3-PORTFOLIO-01` remains OPEN. M4-W02-B01 = COMPLETED_READY_FOR_REVIEW pending Human Review; M4-W02 and M4 are not ACCEPTED.

Verification: targeted `scripts/mvnw25.sh -Dtest=CapitalReservationTest,PortfolioTest,PortfolioDomainArchitectureTest,LayerArchitectureTest,ModularityTest test` PASS 23/23. Restricted `scripts/check-toolchain.sh` found Docker socket unavailable (ENVIRONMENT_FAILURE); one current-user `scripts/verify-backend-clean.sh` PASS: clean Surefire 276/276 and Failsafe 89/89, zero failures/errors/skips; PostgreSQL 18.6, Flyway V001–V008, jOOQ consistency, Modulith and dependency gate. Log `/tmp/qsp-m4-w02-b01-verify-clean.log`. `scripts/check-project-tracking.sh --root .` PASS T01–T12; `scripts/test-project-tracking.sh` PASS 21/21 under current-user permissions after restricted child-process failure (ENVIRONMENT_FAILURE); `git diff --check` PASS. No schema/Flyway/jOOQ source changes. Final-head GitHub Actions to be checked after PR push.

## M4-W02-B01 — Post-merge Human acceptance projection

2026-10-07. Issue #15 / PR #16 merged into main `43aede23873e4b4b6e185cdd582235cc50b3b50e`; main CI #97 SUCCESS, backend-quality and frontend-quality SUCCESS. Human accepted M4-W02-B01. The preceding review-ready evidence remains historical. M4-W02 stays IN_PROGRESS.

## M4-W03-B01 — Independent Position Aggregate / Lifecycle (Issue #17)

2026-10-07. Entry baseline clean origin/main `43aede23873e4b4b6e185cdd582235cc50b3b50e`; dedicated branch `m4-w03-b01-issue-17`. Human sequencing defers M4-W02-B02 until W03-B02 acceptance; W02-B02 = NOT_STARTED and W02 = IN_PROGRESS. Scope: pure deterministic Position identity, immutable origin and exit-definition reference, seven-state lifecycle, accepted normalized entry/exit facts, residual and cost invariants, peak tracking, explicit execution/processing time and monotonic revision. No persistence, Fill deduplication, slot concurrency, W07 calculators, or later M4 work. `M3-PORTFOLIO-01` stays OPEN. M4-W03-B01 = COMPLETED_READY_FOR_REVIEW pending Human Review; M4-W03 not ACCEPTED and M4 IN_PROGRESS.

Verification: targeted `scripts/mvnw25.sh -Dtest=PositionTest,PortfolioTest,CapitalReservationTest,PortfolioDomainArchitectureTest,LayerArchitectureTest,ModularityTest test` PASS 30/30. Restricted `scripts/check-toolchain.sh` Docker socket failure classified ENVIRONMENT_FAILURE; one current-user rerun PASS. Restricted `scripts/test-project-tracking.sh` child-process failure classified ENVIRONMENT_FAILURE; one current-user rerun PASS 21/21. `scripts/check-project-tracking.sh --root .` PASS T01–T12. Current-user `scripts/verify-backend-clean.sh` PASS: clean Surefire 283/283 + Failsafe 89/89, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V008, jOOQ consistency, Modulith and dependency gate. Log `/tmp/qsp-m4-w03-b01-verify-clean.log`. `git diff --check` PASS. No migration or generated jOOQ changes. Final-head GitHub Actions checked after PR creation.

## M4-W03-B01 — Post-merge Human acceptance projection

2026-10-07. Issue #17 / PR #18 merged into main `b7849947057156452ac68510c019803ea9665322`; main CI #100 SUCCESS, backend-quality and frontend-quality SUCCESS. Human accepted M4-W03-B01. The preceding review-ready evidence remains historical. M4-W03 stays IN_PROGRESS.

## M4-W03-B02 — Position Persistence / Fill Idempotency Hooks (Issue #19)

2026-10-07. Entry baseline clean main `b7849947057156452ac68510c019803ea9665322`; dedicated branch `m4-w03-b02-issue-19`. B02 moved IN_PROGRESS then COMPLETED_READY_FOR_REVIEW pending Human Review. Flyway V009 and PostgreSQL-generated jOOQ persist the accepted Position fields and Position-side opaque fill application facts. Portfolio application initiates short transactions containing row lock, fill claim, deterministic domain transition and revision CAS; public DTO reads expose active count and context-bound keyset pages. Current Strategy provider checks persisted active count and remains fail closed for active Position pending W07 valuation/currentNetProfitRate and later integration. M3-PORTFOLIO-01 stays OPEN. M4-W02-B02 stays NOT_STARTED; M4-W02 and M4 IN_PROGRESS; M4-W03 not ACCEPTED. No Trading Fill authority, W02 admission, W07 formulas or later M4 work.

Verification: targeted `scripts/mvnw25.sh -Dtest=PositionRepositoryIT,PortfolioRepositoryIT,PortfolioProviderWiringIT,PortfolioPersistenceBoundaryTest,ModularityTest test` PASS 23/23. Restricted `scripts/check-toolchain.sh` could not access Docker (`ENVIRONMENT_FAILURE`); current-user rerun PASS. `scripts/generate-jooq.sh` PASS against PostgreSQL 18.6/Flyway V009. Initial clean attempt stopped at an incorrect ArchUnit test method (`TEST_DEFECT`); second clean attempt had Surefire 284/284 PASS but Failsafe 3/96 FAIL because existing migration-history assertions still expected V008 (`TEST_DEFECT`). Both were corrected. Final current-user `scripts/verify-backend-clean.sh` PASS: Surefire 284/284 + Failsafe 96/96, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V009, jOOQ consistency, Modulith and dependency gate. Log `/tmp/qsp-m4-w03-b02-verify-clean-final.log`. Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. Final-head GitHub Actions checked after PR creation.

## M4-W03-B02 — Human Review Rework 1 (PR #20)

2026-10-08. Human Review at head `4253ab8d37aad66718ad3e8a3566a608ee26a732` returned REWORK_REQUIRED: the formal peak mutation lacked a public/application persistence path, and `manageable(...)` could mix Positions from Portfolios sharing StrategyVersion and symbol. Same Issue #19, branch `m4-w03-b02-issue-19`, and PR #20 retained. Rework adds only a caller-supplied normalized peak fact and public command, routed through the existing short transaction, row lock, domain `Position.updatePeak(...)` and revision-safe write. Manageable reads now require portfolioId, bind it in the cursor context and still select OPEN/DEEP_HOLD by origin StrategyVersion and symbol. PostgreSQL tests cover peak reload/monotonicity/times/revisions and two-Portfolio query/cursor isolation. No V009, Fill idempotency, Admission, valuation/PnL, or Strategy fail-closed expansion.

Verification: focused `scripts/mvnw25.sh -Dtest=PositionRepositoryIT,PortfolioRepositoryIT,PortfolioProviderWiringIT,PortfolioPersistenceBoundaryTest,ModularityTest test` PASS 26/26. Current-user `scripts/check-toolchain.sh` PASS. Restricted tracking fixture child process failed (`ENVIRONMENT_FAILURE`); one current-user rerun PASS 21/21. `scripts/check-project-tracking.sh --root .` PASS T01–T12 and `git diff --check` PASS. Current-user `scripts/verify-backend-clean.sh` PASS: Surefire 284/284 + Failsafe 98/98, zero failures/errors/skips, PostgreSQL 18.6/Flyway V009/jOOQ, Modulith and dependency gate. Log `/tmp/qsp-m4-w03-b02-rework-verify-clean.log`. Fresh-head GitHub Actions evidence is recorded in PR #20 after push. State remains M4-W03-B02 COMPLETED_READY_FOR_REVIEW; M4-W03 not ACCEPTED, M4-W02-B02 NOT_STARTED, M4 IN_PROGRESS, M3-PORTFOLIO-01 OPEN.

## M4-W02-B02 — Atomic Capital Reservation + Position Slot Concurrency (Issue #21)

2026-10-08. Entry baseline clean merged main `5ebe4b5177197ba586e0420d19dbb4b95835cbdb`; PR #20 merged and main CI #105 backend-quality/frontend-quality SUCCESS. Human accepted M4-W03-B02 and M4-W03; their original review/rework evidence above remains historical. Dedicated branch `m4-w02-b02-issue-21`. M4-W02-B02 = IN_PROGRESS, M4-W02 and M4 = IN_PROGRESS, M3-PORTFOLIO-01 = OPEN. Bounded scope: PostgreSQL V010/jOOQ CapitalReservation authority and Portfolio-owned atomic capital/active-Position-slot claim, composable into later W04-B03 Final Admission. No TradingIntent, ExecutionRequest, Order, Fill, W06/W07 or complete QSP-15G-REQ-018.

2026-10-08. Delivery: V010 persists complete CapitalReservation identity, amount/state/revision/time authority with UNIQUE tradingIntentId/positionId, FK and deferred Position-lineage guard; jOOQ regenerated from PostgreSQL 18.6. Portfolio application locks its row first, rechecks current active Position rows and available capital, applies the accepted pure reserve transition, writes Portfolio CAS, PENDING_ENTRY Position and reservation in one short transaction. The public unguarded Position creation command is removed; internal fixture insertion is package-local. Default maxActivePositions authority is unavailable/fail closed, recorded as M4-CAPACITY-01. Same-intent retry reuses canonical IDs without another freeze; public by-ID/by-intent/keyset reads are side-effect free. The claim joins an outer Spring transaction and rolls back with later failure. No TradingIntent/ExecutionRequest/Order/Fill, W06/W07 or complete QSP-15G-REQ-018. M4-W02-B02 = COMPLETED_READY_FOR_REVIEW; M4-W02/M4 remain IN_PROGRESS, M4-W03 = ACCEPTED, M3-PORTFOLIO-01 = OPEN.

Verification: `scripts/generate-jooq.sh` PASS; focused PostgreSQL reservation, concurrency, state/constraint, failure-injection, W03 Position, Portfolio wiring and architecture/Modulith PASS (32/32 before added cases; final targeted reservation 11/11, Spring wiring 2/2). Restricted `scripts/check-toolchain.sh` failed Docker socket preflight (`ENVIRONMENT_FAILURE`); one current-user rerun PASS. Tracking checker T01–T12 PASS. Tracking fixtures initially failed 5/21 (`TEST_DEFECT`: historical DEVX fixture inherited current IN_PROGRESS state and omitted QSP-15G source); fixture repaired, final 21/21 PASS. `git diff --check` PASS. Clean backend on the expanded source PASS Surefire 284/284 and Failsafe 110/110, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V010, jOOQ, Spring Modulith and dependency gate; log `/tmp/qsp-m4-w02-b02-verify-clean-final.log`. Final clean rerun on the exact source after the public capacity port relocation and mismatch-matrix test PASS Surefire 284/284 + Failsafe 110/110; log `/tmp/qsp-m4-w02-b02-verify-clean-head.log`. Final PR-head CI remains to be checked after push.

## M4-W02-B02 — Post-merge Human acceptance projection

2026-10-08. Issue #21 / PR #22 merged into main `c588fbf1d51ade33398a3e9c5f12ec3ca0a444c3`; main CI #108 backend-quality/frontend-quality SUCCESS. Human accepted M4-W02-B02 and M4-W02. Original review-ready delivery and verification above remain historical. M4 remains IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN.

## M4-W04-B01 — TradingIntent Domain / Durable Identity (Issue #23)

2026-10-08. Entry baseline: local main=origin/main=GitHub main `c588fbf1d51ade33398a3e9c5f12ec3ca0a444c3`, worktree clean; main CI #108 SUCCESS as recorded in Issue #23. Dedicated `m4-w04-b01-issue-23` branch. Scope: Trading-owned pure Intent identity/state, explicit Decision mapping, caller-resolved Portfolio/sizing, V011/jOOQ persistence, duplicate Decision uniqueness, revision CAS and bounded reads. No production Strategy event consumer, W04-B02/B03, Portfolio claim, Position mutation, Order/Fill or Live side effect. M4-W04-B01 = COMPLETED_READY_FOR_REVIEW; W04/M4 not ACCEPTED, W02/W03 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: PostgreSQL 18.6 V001–V011 / jOOQ generation PASS; focused TradingIntent domain, repository, architecture and Modulith PASS 16/16, including 100 same-Decision attempts, rejected restart reload, CAS and keyset. Restricted Docker preflight ENVIRONMENT_FAILURE; one current-user preflight PASS. Tracking checker T01–T12 PASS; restricted fixture child process ENVIRONMENT_FAILURE, one current-user rerun PASS 21/21. Initial clean backend Failsafe 3/113 failed because three historical migration-count assertions still expected V010 (TEST_DEFECT); corrected. A later V011 terminal-reason constraint edit changed generated jOOQ CHECK metadata; clean Failsafe 1/115 failed (REGRESSION_CAUSED_BY_BATCH), then `scripts/generate-jooq.sh` regenerated it. Final clean backend PASS Surefire 288/288 + Failsafe 115/115, zero failures/errors/skips, including PostgreSQL 18.6 V011, generated jOOQ, Modulith and dependency gate. `git diff --check` PASS. Final PR-head CI follows push.

## M4-W04-B01 — Post-merge Human acceptance projection

2026-10-08. Issue #23 / PR #24 merged into main `1b15f9cf6cf3341bf97dc1811d2e7277fac4aa45`; main CI #111 backend-quality/frontend-quality SUCCESS independently verified on GitHub Actions run `37768652840`. Human Review PASS and manual merge establish M4-W04-B01 = ACCEPTED. Earlier review-ready evidence remains historical. M4-W04 and M4 remain IN_PROGRESS; M4-W02/W03 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

## M4-W04-B02 — TradeEligibility Model / Providers (Issue #25)

2026-10-08. Entry: fetched/pruned origin, safely fast-forwarded clean local main from `c588fbf` to `1b15f9c`, created dedicated `m4-w04-b02-issue-25` branch. Bounded scope: Trading application read-only Eligibility over persisted Intent with explicit checkedAt/interval, authoritative Market/Portfolio/Position reads, controlled capacity, fail-closed typed execution/account/rules providers, normalized BigDecimal candidate, and separately invoked TradingIntent revision-CAS outcome recording. No Final Admission, capital/slot claim, Position mutation, ExecutionRequest/Order/Fill, network side effect, frontend or formal specification edits. B02 = COMPLETED_READY_FOR_REVIEW pending Human Review; W04/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: restricted toolchain preflight reported Docker socket ENVIRONMENT_FAILURE; one approved current-user preflight PASS. Final targeted PostgreSQL 18.6/Flyway V001–V011, deterministic Eligibility, TradingIntent persistence and ArchUnit/Modulith PASS 26/26; log `/tmp/qsp-m4-w04-b02-targeted-final.log`. Initial test fixture's below-minNotional CLOSE quantity was corrected (TEST_DEFECT). Final-source clean backend PASS Surefire 298/298 + Failsafe 116/116, zero failures/errors/skips, with generated jOOQ and dependency gate; log `/tmp/qsp-m4-w04-b02-verify-clean-final.log`. Tracking T01–T12 and current-user fixtures 21/21 PASS; restricted fixture child-process failure classified ENVIRONMENT_FAILURE. Production default missing authorities remain restrictive; B03 must still re-read and atomically admit. PR-head CI follows push.

## M4-W04-B02 — Human Review Rework 1 (PR #26)

2026-10-08. Human Review at `94245927129f4a628333bc293c969ea0e41dcd2d` returned REWORK_REQUIRED. R1: boolean degraded-Market policy could accept NOT_READY, INCONSISTENT/UNKNOWN/RECOVERING or disconnected CLOSE facts. R2: fresh repeated positive record on ELIGIBLE called the CREATED-only transition and threw. Preserve the initial delivery and CI #112/#113 SUCCESS as historical evidence. Same Issue #25, branch `m4-w04-b02-issue-25`, PR #26; no new Batch. Rework accepts degraded CLOSE only when Market symbol/interval/time/closed-data/gap/conflict, CONNECTED transport and HEALTHY quality are credible, readiness is specifically DEGRADED, and the controlled policy sees the typed Market observation. Contradictory READY observations fail closed. On an already ELIGIBLE Intent, a freshly recomputed positive outcome with matching revision returns the persisted Intent without a write or revision advance; changed facts may still reject via CAS. No Admission/Position/Execution side effects or formal spec change. B02 = COMPLETED_READY_FOR_REVIEW after rework verification; W04/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: restricted Docker preflight ENVIRONMENT_FAILURE; one current-user rerun PASS. First targeted run had 1 error/28 because added Market evidence exceeded the prior 16-field bound (REGRESSION_CAUSED_BY_BATCH); raised the explicit bound to 24, final targeted deterministic/PostgreSQL/Architecture/Modulith PASS 28/28, log `/tmp/qsp-m4-w04-b02-rework-targeted-final.log`. Tracking T01–T12 and current-user fixtures 21/21 PASS; restricted fixture child-process failure classified ENVIRONMENT_FAILURE. Final clean backend PASS Surefire 299/299 + Failsafe 117/117, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V011, jOOQ, Modulith and dependency gate; log `/tmp/qsp-m4-w04-b02-rework-verify-clean.log`. `git diff --check` PASS. New-head GitHub Actions evidence follows push in PR #26 before Human rereview.

## M4-W04-B02 — Post-merge Human acceptance projection

2026-10-08. Issue #25 CLOSED; PR #26 MERGED into main `0fb945d9cd805e57a13d28071f3212c790110359` after initial Human REWORK_REQUIRED and Rework 1 Human Re-Review PASS. Main CI #116 run 37774833016 backend-quality/frontend-quality SUCCESS. M4-W04-B02 = ACCEPTED; W04-B03 remains NOT_STARTED and W04/M4 IN_PROGRESS. Historical review/rework evidence above is retained. Human explicitly approved W05-B01 → W04-B03 → W05-B02; this is sequencing only.

## M4-W05-B01 — ExecutionRequest Domain / Durable Identity / Stable ClientOrderId (Issue #27)

2026-10-08. Entry: PR #26 MERGED, Issue #25 CLOSED, main `0fb945d9cd805e57a13d28071f3212c790110359` and CI #116 dual green independently verified. Local main safely fast-forwarded, clean dedicated `m4-w05-b01-issue-27` branch created. Scope: pure immutable Request identity and stable ClientOrderId; V012/jOOQ Trading-owned PostgreSQL uniqueness/guards; private outer-transaction-only preparation with exact reserved Intent/Position lineage; scoped read-only lookup. B03 owns eligibility and atomic Final Admission. No Order, Fill, exchange side effect, capital freeze or Position creation in this Batch. M4-W05-B01 = COMPLETED_READY_FOR_REVIEW pending Human Review; W04-B03 NOT_STARTED; W05/W04/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: `scripts/generate-jooq.sh` PASS on PostgreSQL 18.6/Flyway V001–V012 after updating historical migration-count expectations; expanded targeted ExecutionRequest, TradingIntent, Eligibility, CapitalClaim, Position, Architecture and Modulith 54/54 PASS. `scripts/verify-backend-clean.sh` PASS Surefire 301/301 + Failsafe 121/121, zero failure/error/skip; real PostgreSQL 18.6, V012 migration and jOOQ consistency PASS; log `/tmp/qsp-issue27-verify-clean.log`. Tracking T01–T12 PASS, fixtures 21/21 PASS, `git diff --check` PASS. First generation attempt failed on stale migration-count test (TEST_DEFECT); fixed counts and generated successfully. First Request integration run failed on invalid PAPER fixture scope (TEST_DEFECT); fixed to `paper`, then final targeted and clean PASS. Restricted Docker preflight and tracking fixture child process were ENVIRONMENT_FAILURE; one current-user rerun each PASS. Final PR-head CI must be checked after push.

## M4-W05-B01 — Post-merge Human acceptance projection

2026-10-08. Issue #27 CLOSED, PR #28 MERGED after Human Review PASS and manual merge. Main `fb1a34bee0ae5b89479bbe40f1921cd29ccca458`; CI #119 run 37779363136 backend-quality/frontend-quality SUCCESS. M4-W05-B01 = ACCEPTED; W05 remains IN_PROGRESS and W05-B02 NOT_STARTED. Human-approved W05-B01 → W04-B03 → W05-B02 order and earlier review records remain.

## M4-W04-B03 — Final Admission (Issue #29)

2026-10-08. Entry: PR #28 MERGED, Issue #27 CLOSED, main and CI #119 exact-SHA dual green independently verified; clean local main safely fast-forwarded and dedicated `m4-w04-b03-issue-29` branch created. Bounded scope: Trading application admission over a persisted locked Intent, fresh Eligibility and controlled facts, Portfolio public capital claim/slot authority, narrow locked CLOSE identity/quantity verification, originating frozen StrategyVersion ExitDefinition reference, Intent revision CAS and durable PREPARED ExecutionRequest in one short shared PostgreSQL transaction. No Order/Fill, gateway, W05-B02, W09 event consumer, frontend automation or formal spec edit. M4-W04-B03 = COMPLETED_READY_FOR_REVIEW pending Human Review; W04/W05/M4 IN_PROGRESS, W05-B02 NOT_STARTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: PostgreSQL 18.6 / Flyway V001–V012 focused FinalAdmissionIT validates correlated OPEN/CLOSE commit, request and reservation reload, stable clientOrderId, rollback after each durable stage, typed database failure, 100 concurrent same-Intent and 100 conflicting-proposal calls, distinct OPEN capital/slot and distinct CLOSE Position races, 9→10/10→10 slot boundary, stale permission/rule snapshots, controlled context, production fail closed, terminal Intent and locked CLOSE facts. Real StrategyVersionRepositoryIT proves missing/DRAFT exit references deny and frozen hash reference resolves. Initial focused fixture reused unique PAPER scope (TEST_DEFECT); changed fixture to unique BACKTEST run scope. Initial distinct CLOSE race surfaced an untyped locked revision mismatch (REGRESSION_CAUSED_BY_BATCH); added typed conflict and reran green. Restricted Docker preflight and tracking fixture child-process were ENVIRONMENT_FAILURE; one current-user rerun of each PASS. Final-source `scripts/verify-backend-clean.sh` PASS: Surefire 301/301, Failsafe 133/133, zero failure/error/skip, jOOQ generation consistency, architecture/Modulith and dependency gate; log `/tmp/qsp-issue29-verify-clean-final.log`. Tracking checker T01–T12, fixtures 21/21 and `git diff --check` PASS. PR-head CI evidence follows push.

## M4-W04-B03 — Human Review Rework 1 (Issue #29 / PR #30)

2026-10-08. Human Review of initial PR head `76ca6a8545c821d2c49bf5bc8bd6c186a0432bde` returned REWORK_REQUIRED. R1: an unaligned SystemQspClock nanosecond time could make PostgreSQL-persisted Admission facts disagree with returned in-memory facts or temporal checks. R2: different Intents colliding on executionRequestId, reservationId or entryPositionId were classified as temporary infrastructure failure. Initial delivery and CI #120/#121 dual green remain historical evidence; they did not cover these cases. On the same Issue #29, `m4-w04-b03-issue-29` branch and PR #30, the rework uses one QspClock observation truncated to PostgreSQL microseconds for Eligibility and all Intent/CapitalClaim/Position/ExecutionRequest transitions. Only PostgreSQL SQLSTATE 23505 in the bounded Admission persistence path maps to CONFLICT; genuine DataAccess/database failures retain INFRASTRUCTURE_FAILURE. No formal QSP spec, W05-B02, Order, Fill, PnL or Gateway change. B03 returns to COMPLETED_READY_FOR_REVIEW pending Human Re-Review; W04/W05/M4 remain IN_PROGRESS, W05-B02 NOT_STARTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Verification: current-user `scripts/check-toolchain.sh` PASS. Initial focused compile failed because PostgreSQL JDBC is runtime-scoped while the first classifier imported its concrete exception (REGRESSION_CAUSED_BY_BATCH); corrected to standard `SQLException` SQLSTATE inspection. Focused deterministic/Architecture/Modulith plus real PostgreSQL `FinalAdmissionIT` PASS: Surefire 15/15 and Failsafe 15/15, zero failures/errors/skips, log `/tmp/qsp-issue29-rework-targeted.log`. Real PostgreSQL tests cover non-microsecond OPEN/CLOSE exact commit/reload, monotonic check and injected rollback; three cross-Intent identity collisions leave the first Admission intact and failed Admission with no residual writes. Final current-user `scripts/verify-backend-clean.sh` PASS: Surefire 301/301 + Failsafe 136/136, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V012, jOOQ generation, Architecture/Modulith and dependency gate; log `/tmp/qsp-issue29-rework-verify-clean.log`. Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. New exact-head GitHub Actions dual green is required after push before Human Re-Review.


## M4-W04-B03 — Human Re-Review / Rework 2 (Issue #29 / PR #30)

Human re-review at `0abd3fdbac36de76eabe49ec3ea368543d3de502`: REWORK_REQUIRED. R1 Admission microsecond precision and R2 identity-conflict classification are resolved and their regressions remain. R3 is pending at rework entry: QSP-05C §40 default CLOSE resolves missing requested quantity from authoritative Position.remainingQuantity, but ExecutionRequest required an original requested economic field. Same branch `m4-w04-b03-issue-29` and PR #30. First added PostgreSQL regression `defaultFullCloseAcceptsMissingOriginalRequestedAmounts` reproduces `IllegalArgumentException: missing requested economic fact` (PRE_EXISTING_FAILURE / confirmed R3); log `/tmp/qsp-issue29-rework2-red.log`. W04/W05/M4 remain IN_PROGRESS, W05-B02 NOT_STARTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Rework 2 delivery: preserve original Intent requestedQuantity/requestedQuoteAmount in the Request, and persist resolvedQuantity separately from normalizedQuantity. For CLOSE its source is the original requestedQuantity when present; when null the source is the target Position remainingQuantity, read after identity/revision/state/quantity verification while its row stays locked in the outer Admission transaction. Eligibility exposes its pre-normalization input and Admission checks equality against the locked resolution. V013 adds one column to the existing Request, retains exact original requested/Intent matching, and validates SELL resolved input against locked Position identity/remaining quantity; BUY remains quote-sized. V012 is unchanged; jOOQ generated by `scripts/generate-jooq.sh` on PostgreSQL 18.6. Existing explicit SELL rows backfill only from original requestedQuantity; ambiguous historical SELL rows with no requested quantity fail migration and roll back rather than inventing historical input. Forward migration tests verify preservation, restored immutability, and that failure mode. No new table, Order/Fill/PnL/consumer/Gateway, permissive production authority or formal spec change.

Verification: initial red regression was the confirmed PRE_EXISTING_FAILURE R3. First expanded suite failed one newly added residual test because 2.005 was already aligned to the fixture's 0.001 step (TEST_DEFECT); corrected input to 2.0005 while retaining the residual assertion. One tool approval-service timeout happened before Maven startup (TOOLING_ENVIRONMENT_FAILURE, Maven NOT RUN); the permitted single current-user retry PASS. Final targeted Surefire 23/23 + Failsafe 27/27 PASS (FinalAdmissionIT 21, ExecutionRequestRepositoryIT 4, forward migration 2); log `/tmp/qsp-issue29-rework2-targeted-final.log`. Covers OPEN/DEEP_HOLD defaults, explicit quantity, unchanged raw nullable fields, precise resolved/normalized reload and source semantics, nonzero/dust retention, 100 concurrent default retries, distinct default CLOSE single-flight, each-stage rollback, request identity collision rollback and invented resolved-input rejection at application and database boundaries. R1/R2 regressions remain green. Final current-user `scripts/verify-backend-clean.sh` PASS: Surefire 302/302, Failsafe 144/144, zero failures/errors/skips; PostgreSQL 18.6/Flyway V001–V013, jOOQ consistency, Architecture/Modulith and dependency gate PASS; log `/tmp/qsp-issue29-rework2-verify-clean.log`. Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. R3 is repaired and B03 = COMPLETED_READY_FOR_REVIEW pending Human Re-Review. Exact new-head backend-quality/frontend-quality CI evidence must be recorded in PR #30 after push; no merge, auto-merge or next Batch.

## M4-W04-B03 — Post-merge Human acceptance projection (Issue #29 / PR #30)

2026-10-08. Human Re-Review PASS on final B03 head `85a99973533405789e167e0821286a6f2c1c3487` after original R1/R2 REWORK_REQUIRED and later R3 REWORK_REQUIRED. PR #30 MERGED, Issue #29 CLOSED/COMPLETED. Merge/main `b6e960f68c175dd0f0c72ccce0ee77264ac5fa5a`; main CI #126 run 37805070580 backend-quality and frontend-quality SUCCESS. M4-W04-B03 and M4-W04 = ACCEPTED. Initial delivery, all rework failures, fixtures and prior verification remain above as historical evidence.

## M4-W05-B02 — Order Aggregate / Persistence / UNKNOWN & Reconciliation (Issue #31)

2026-10-08. Entry: PR #30/Issue #29/main/CI independently checked; clean local main safely fast-forwarded and dedicated `m4-w05-b02-issue-31` branch created. W01/W02/W03, W04-B01/B02/B03, W04 and W05-B01 = ACCEPTED; W05-B02 = IN_PROGRESS; W05/M4 = IN_PROGRESS. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN. Scope is Trading-owned deterministic Order identity/state, V014 PostgreSQL/jOOQ, controlled internal observation fixtures and Portfolio-scoped read-only queries. No gateway, external submit/cancel/reconcile, Fill, fee, settlement, Position/Portfolio mutation or production auto-creation.

B02 delivery: `Order` snapshots derive immutable identity, origination and exact requested/resolved/normalized facts from persisted PREPARED Request and RESERVED Intent. Stable `clientOrderId` is reused; replay returns the same canonical Order even after the Intent advances. V014 `order_record` enforces one Request/client ID, matching Intent/Request/StrategyVersion/Portfolio/Position facts, amount/time/status constraints and immutable lineage. Repository updates use revision CAS; the trigger rejects direct immutable changes, decreasing cumulative facts and illegal terminal/status regression. `OrderStatus` and `ReconciliationStatus` are separate. UNKNOWN records PENDING plus reason; FILLED with no accepted local Fill detail remains PENDING, and a controlled incomplete-local-coverage fixture records MISMATCH. MATCHED is unavailable until a later authoritative Fill completeness contract. The controlled observation service is not a production Spring bean; only Portfolio-scoped read-only queries are wired. No gateway, external submission/cancellation/recovery, Fill, fee, settlement, capital release, Position mutation or event consumer.

Verification on final source: `scripts/generate-jooq.sh` PASS against fresh PostgreSQL 18.6/V001–V014; focused Order/domain/Architecture/Modulith and Order/FinalAdmission/ExecutionRequest/V013/V014 PostgreSQL suite Surefire 15/15 + Failsafe 32/32 PASS (`/tmp/qsp-issue31-targeted-final.log`). Final `scripts/verify-backend-clean.sh` Surefire 308/308 + Failsafe 149/149 PASS, zero failures/errors/skips (`/tmp/qsp-issue31-verify-clean-final.log`), including jOOQ consistency and dependency gate. PostgreSQL tests prove 120 concurrent same-Request creations yield one identity, 120 concurrent revision-0 observations yield one winner, wrong direct insert/update rejection, UNKNOWN reload with stable identity, outer transaction rollback after insert and status update, V013→V014 upgrade, duplicate uniqueness and default-null CLOSE Order snapshot with residual quantity retained. Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. Exact final PR-head GitHub Actions dual-green evidence follows push.

Failure history/classification: restricted Docker preflight was ENVIRONMENT_FAILURE; current-user rerun PASS. First jOOQ generation failed because migration-count fixture expected V013 (TEST_DEFECT), corrected to V014 and regeneration PASS. First targeted test compile lacked the test-only capital repository import (TEST_DEFECT), corrected. Initial Order integration fixture used an invalid BACKTEST scope (TEST_DEFECT), corrected. Two raw SQL guard assertions assumed one exception wrapper although jOOQ and Spring translated different constraints differently (TEST_DEFECT); both were tightened to assert rejection plus unchanged durable Order, then tests passed. Restricted tracking child-process run failed (ENVIRONMENT_FAILURE); one current-user rerun passed all 21 fixtures. No failing attempt was hidden or retried unchanged.

Final state: M4-W05-B02 = COMPLETED_READY_FOR_REVIEW; M4-W05/M4 = IN_PROGRESS; M4-W04 and its B01/B02/B03 = ACCEPTED; M4-W05-B01 and W01/W02/W03 = ACCEPTED. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN. Await Human Review; no merge, auto-merge or later Batch.

## M4-W05-B02 — Human Review Rework 1 (Issue #31 / PR #32)

2026-10-08. Human Review of immutable PR #32 head `a094c6c829138c262f56cf5f42da1334b73769f4` returned REWORK_REQUIRED. Exact-head CI #128 run 37809624681 backend-quality/frontend-quality SUCCESS remains historical positive evidence, not a resolution of R1–R3. R1: identical terminal FILLED/CANCELLED/REJECTED/EXPIRED/FAILED observation with a later time was treated as a transition and failed; identical nonterminal ACK advanced revision. R2: PARTIALLY_FILLED accepted zero or normalized-full executed quantity in domain and V014. R3: AFFIRMATIVE_NO_ACTIVE_ORDER was not restricted to FAILED and could create execution or rejection states. Same Issue #31, branch `m4-w05-b02-issue-31` and PR #32; no new Issue/PR or formal spec revision. B02 remains COMPLETED_READY_FOR_REVIEW pending Human Re-Review; W05/M4 IN_PROGRESS, W04 ACCEPTED, both existing risks OPEN.

Rework regression-first evidence: new Order domain tests failed 2/8 on original source (`/tmp/qsp-issue31-rework-red-domain.log`); isolated PostgreSQL OrderRepositoryIT failed 2 and errored 1 out of 7 (`/tmp/qsp-issue31-rework-red-it.log`). These are confirmed PRE_EXISTING_FAILURE/Human Review R1–R3. Fixes: validate a bounded status/provenance truth table before observation equivalence; a same-status/same-exchange-identity/same-execution-totals report is a no-op regardless of later delivery time, preserving timestamps and revision. The controlled application service returns the canonical durable Order for a proven duplicate even when the caller's expected revision predates that accepted fact; changed facts still use revision CAS and fail closed. AFFIRMATIVE_NO_ACTIVE_ORDER is restricted to FAILED with no exchange identity or execution totals, while trusted ACK, external status and reconciliation query paths remain explicit. PARTIALLY_FILLED now requires `0 < executedQuantity < normalizedQuantity` in Order construction/transition and V014 `order_amount_ck`; FILLED still requires equality. V001–V013 unchanged. No Fill, gateway, financial or Position mutation.

Initial repaired focused suite: OrderTest 8/8, Architecture/Modulith 9/9, PostgreSQL OrderRepositoryIT 7/7 + OrderMigrationIT 1/1 + FinalAdmissionIT 21/21 PASS (`/tmp/qsp-issue31-rework-targeted.log`). Real PostgreSQL tests cover later terminal and ACK duplicate reload/concurrent replay, one revision with no timestamp churn, conflicting terminal facts, zero/full partial direct SQL guard and transaction rollback, no-active proof denial, existing UNKNOWN/CAS/reconciliation and default-null CLOSE regression. jOOQ regenerated from updated V014 (`/tmp/qsp-issue31-rework-jooq.log`). Final clean backend, tracking, diff and new PR-head CI evidence to follow.

Rework 1 final verification: `scripts/check-toolchain.sh` current-user PASS; `scripts/generate-jooq.sh` PASS with real PostgreSQL 18.6/V014. Targeted OrderTest + LayerArchitectureTest + ModularityTest Surefire 17/17 and OrderRepositoryIT + OrderMigrationIT + FinalAdmissionIT Failsafe 29/29 PASS, zero failures/errors/skips (`/tmp/qsp-issue31-rework-targeted.log`). Final `scripts/verify-backend-clean.sh` Surefire 310/310 + Failsafe 152/152 PASS, zero failures/errors/skips, V001–V014 Flyway, jOOQ consistency and dependency gate (`/tmp/qsp-issue31-rework-verify-clean.log`). Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. Failure classification: only the deliberate original-source red regressions above, confirming the three Human Review blockers; no post-fix regression or unresolved failure. B02 = COMPLETED_READY_FOR_REVIEW pending new-head CI/Human Re-Review; W05/M4 IN_PROGRESS, W04 ACCEPTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. No merge or later Batch.

## M4-W05-B02 — Post-merge Human acceptance projection (Issue #31 / PR #32)

2026-10-08. Human Re-Review PASS on final head `b5e8cd2b6c95fb9c764f4cf83f481c86b285f602` after original REWORK_REQUIRED R1/R2/R3. PR #32 MERGED manually, Issue #31 CLOSED/COMPLETED. Merge/main `034db273706cc6040c4653b4d8d0bdab6a66b439`; main CI #131 run 37813813869 backend-quality/frontend-quality SUCCESS at that exact SHA. M4-W05-B02 and M4-W05 = ACCEPTED. Original Human Review, rework, failure and verification records above remain historical.

## M4-W06-B01 — Immutable Fill / Fee Facts, Identity & Durable Persistence (Issue #33)

2026-10-08. Entry: PR #32/Issue #31/main/CI independently verified; clean local main safely fast-forwarded and dedicated `m4-w06-b01-issue-33` branch created from exact main. M4-W01/W02/W03/W04/W05 and W05-B01/B02 = ACCEPTED; W06-B01 entered IN_PROGRESS, W06-B02 NOT_STARTED, W06/M4 IN_PROGRESS. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN.

B01 delivery: pure immutable Fill/FillIdentity/FeeFact records retain stable Order-scoped source key, provider, exact BigDecimal quantity/price/source quote, raw fee asset amount, distinct quote valuation and execution/receipt timestamps. Fee statuses DIRECT, CONVERTED, PENDING, UNAVAILABLE have explicit validity rules; unresolved fee retains raw facts and null quote. V015 Trading-owned append-only `fill_record` has a nonnullable scoped source UNIQUE key, Order/Request/Intent/Portfolio/Position lineage guards, amount/fee/time checks and direct UPDATE/DELETE denial. PostgreSQL arbitrates races; exact same-source replay returns the original canonical row, conflicting immutable facts raise FillConflictException. LIVE persistence is explicitly blocked in B01 because no authenticated exchange capture authority exists. No Order cumulative, Position, Portfolio, fee settlement, PnL, event consumer, gateway or Live trading path is introduced. W06-B02 remains NOT_STARTED.

Verification: `scripts/check-toolchain.sh` restricted Docker preflight failed (ENVIRONMENT_FAILURE); one current-user rerun PASS. `scripts/generate-jooq.sh` PASS on PostgreSQL 18.6, log `/tmp/qsp-issue33-jooq-final.log`. Focused FillTest/Architecture/Modulith Surefire 12/12 and FillRepositoryIT/OrderMigrationIT/OrderRepositoryIT/FinalAdmissionIT Failsafe 33/33 PASS, log `/tmp/qsp-issue33-focused.log`. Final `scripts/verify-backend-clean.sh` PASS: Surefire 313/313 and Failsafe 156/156, zero failures/errors/skips; Flyway V001–V015, jOOQ consistency, dependency and Architecture/Modulith gates PASS, log `/tmp/qsp-issue33-verify-clean.log`. `scripts/check-project-tracking.sh --root .` T01–T12 PASS. Restricted tracking child-process fixture runner failed (ENVIRONMENT_FAILURE); its single current-user rerun PASS 21/21, log `/tmp/qsp-issue33-tracking-fixtures.log`. `git diff --check` PASS. Migration V014→V015 preserves a populated Request/Order and creates an empty Fill table. No unresolved regression.

Final projection: M4-W06-B01 = COMPLETED_READY_FOR_REVIEW pending PR-head CI and Human Review; M4-W06-B02 = NOT_STARTED; M4-W06/M4 = IN_PROGRESS; M4-W01/W02/W03/W04/W05 = ACCEPTED. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN. No merge, auto-merge or later Batch.

## M4-W06-B01 — Human Review Rework 1 (Issue #33 / PR #34)

2026-10-08. Human Review at immutable PR #34 head `246866f189f77200b1558930026eb01abdfcdad5` returned REWORK_REQUIRED. Initial CI #133 backend-quality/frontend-quality SUCCESS and clean backend Surefire 313/313 + Failsafe 156/156 remain historical positive evidence, but did not cover R1/R2. R1: canonical source replay compared local receivedAt and incorrectly rejected a later receipt. R2: two source keys racing on one fillId could leak PostgreSQL primary-key violation as Spring/jOOQ DataAccessException. Rework stays on Issue #33, `m4-w06-b01-issue-33` and PR #34.

Regression-first evidence: newly added real PostgreSQL tests on the original reviewed source failed R1 with FillConflictException and R2 with an untyped DuplicateKeyException (FillRepositoryIT 1 failure/1 error of 6; `/tmp/qsp-issue33-rework-red.log`, PRE_EXISTING_FAILURE confirmed Human findings). The first repair handled jOOQ DataAccessException but PostgreSQL in the Spring context translated the R2 collision to Spring DuplicateKeyException (1/6 failure; `/tmp/qsp-issue33-rework-targeted.log`, REGRESSION_CAUSED_BY_BATCH). Diagnostic `/tmp/qsp-issue33-rework-diagnostic.log` showed the exact `fill_record_pkey` constraint. The bounded repair now classifies only SQLSTATE 23505 with `fill_record_pkey` or `fill_source_identity_uq`; other database exceptions propagate. It does not query an aborted transaction. Source replay ignores only the later local receivedAt and returns the original persisted Fill including original fillId and receivedAt; source economics, executedAt and conversion provenance still conflict. PostgreSQL tests cover 120 independent later-receipt redeliveries, new proposed local IDs, fresh connection/repository reload, concurrent same-ID different-key collision, outer rollback and injected closed-connection infrastructure failure. V015 and V001–V014 unchanged; no economic application or Gateway introduced.

Rework 1 final verification: repaired focused FillTest, LayerArchitectureTest, ModularityTest Surefire 12/12 and FillRepositoryIT, OrderMigrationIT, OrderRepositoryIT, FinalAdmissionIT, ExecutionRequestMigrationIT/RepositoryIT Failsafe 42/42 PASS (`/tmp/qsp-issue33-rework-focused.log`). A final real PostgreSQL injection holds a SHARE lock and times out the INSERT after the read, proving the insert-side classifier propagates non-23505 database faults; Fill-focused rerun PASS (`/tmp/qsp-issue33-rework-targeted-final.log`). `scripts/verify-backend-clean.sh` PASS Surefire 313/313 + Failsafe 159/159, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V015, jOOQ consistency, Architecture/Modulith and dependency gate (`/tmp/qsp-issue33-rework-verify-clean-final.log`). Tracking T01–T12, fixtures 21/21 and `git diff --check` PASS. Restricted Docker and tracking child-process checks were ENVIRONMENT_FAILURE; one current-user rerun of each PASS. No Flyway or generated jOOQ file changed. B01 = COMPLETED_READY_FOR_REVIEW pending new-head CI and Human Re-Review; W06-B02 NOT_STARTED, W06/M4 IN_PROGRESS, W01–W05 ACCEPTED, both existing risks OPEN.
