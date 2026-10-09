# QSP Work Queue

Current operational authority (2026-10-09): SPEC-M4-W07-B02-FIN-01 is Human [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/45#issuecomment-6085399201) after original R1 HUMAN_DIRECTION_REQUIRED, Issue #44 A/B/C/D Direction, rework HEAD Human PASS, manual merge and exact main `72d849da1cb0fc695a8bc455a88aafe1605a29c5` CI #164 dual SUCCESS. Canonical INDEX v1.3 / 05F v1.2 / 15G v1.3. M4-W07-B02 / Issue #46 is the sole COMPLETED_READY_FOR_REVIEW implementation Batch on `m4-w07-b02-issue-46`, limited to legacy APPLIED SELL audit, approved return math and new immutable allocation/TradeRecord in W06 settlement. B03 Market asOf, B04 exit-fee policy, B05 valuation/aggregation remain NOT_STARTED / PLANNED, with no Issues or implementation. W06/B01 ACCEPTED; W07/M4 IN_PROGRESS; M3-PORTFOLIO-01/M4-CAPACITY-01 OPEN. Earlier entries below are historical.

Current operational authority (2026-10-09): Human [post-merge record on PR #43](https://github.com/ddqqbb/qsp/pull/43#issuecomment-6084101446) confirms M4-W07-B01 ACCEPTED after R1 REWORK_REQUIRED on original `acd54db246211d2958f4da00419e47b8968c4492`, Human Re-Review PASS on `032b51c04a483e093c44a11a34b02bd316be4d42`, push/PR CI #157/#158 dual green, manual merge and Issue #42 CLOSED / COMPLETED. Exact main `30b539d233e19941ca084766710b0efb0d2bf58c`, main CI #159/run 37952316107 backend-quality/frontend-quality SUCCESS. The previous R1/CI/failure narrative below is historical. M4-W06/B01 ACCEPTED; W07/M4 IN_PROGRESS; W07-B02 NOT_STARTED/PLANNED; M3-PORTFOLIO-01/M4-CAPACITY-01 OPEN. Active work is **SPEC-M4-W07-B02-FIN-01 / Issue #44 / PR #45 same-PR rework**: [original Human Review 5472626750](https://github.com/ddqqbb/qsp/pull/45#pullrequestreview-5472626750) held HEAD `5d80d424ece15e5e5d4d04a4fe85493dec9f4131` despite CI #161/run 37956330173 dual green; [Human Direction 6084902564](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) approved A/B/C/D. Candidate 05F v1.2, 15G v1.3 and INDEX v1.3 still require new-head Human Re-Review/manual merge/accurate main CI; B02 also requires separate business authorization. No exit-fee issuer presently exists; unsupported valuation fails closed.

Current R1 handoff (2026-10-09): [PR #43 Human Review 5471835660](https://github.com/ddqqbb/qsp/pull/43#pullrequestreview-5471835660) marked original head `acd54db246211d2958f4da00419e47b8968c4492` REWORK_REQUIRED despite historical CI #156 / run 37941134160 backend/frontend SUCCESS. Same Issue #42, branch `m4-w07-b01-issue-42`, PR #43 now guards durable Order MISMATCH and validates applied SELL fee evidence binding. M4-W07-B01 = COMPLETED_READY_FOR_REVIEW only after rework verification and exact new-head dual-green CI; Human Re-Review controls acceptance. W06 = ACCEPTED; W07/M4 = IN_PROGRESS; B02 = NOT_STARTED / PLANNED; M3-PORTFOLIO-01 and M4-CAPACITY-01 = OPEN. Earlier delivery and CI history remains below.

Current operational authority (2026-10-09): PR #40 MERGED / Issue #35 CLOSED / COMPLETED; PR #41 MERGED, Human Work Unit Review PASS and [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/41#issuecomment-6081634307). Main `5aa3f4841092466c03692d24ec6ca1358f7a11d3` and CI #154 / run 37934129656 backend-quality/frontend-quality SUCCESS independently verified; local main and origin/main safely match. M4-W06-B01/B02 and M4-W06 = ACCEPTED. Human-approved Issue #42 / branch `m4-w07-b01-issue-42` implements only read-only cost/PnL interpretation and execution readiness; M4-W07-B01 = COMPLETED_READY_FOR_REVIEW pending PR-head dual-green CI and Human Review. M4-W07/M4 = IN_PROGRESS; B02 = NOT_STARTED / PLANNED pending separate financial-authority decisions. M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Older projections below are historical.

Current Work Unit review authority (2026-10-09): M4-W06-B01/B02 remain ACCEPTED. QSP-15B Work Unit scope verification is documented in `M4-W06-COMPLETION-REPORT.md`: 17 mapped W06 requirements with code/PostgreSQL evidence, no blocking partial/missing row; targeted 57/57, clean backend 316/316 + 175/175 and frontend PASS. M4-W06 = READY_FOR_REVIEW for Human Work Unit Review after exact closure-PR-head backend/frontend CI; M4 stays IN_PROGRESS. M4-W07-B01 is still PLANNED and cannot start from this review task; no W07 Issue, branch, code or PR. M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Prior B02 post-merge acceptance, R1 and CI history remains below.

Current operational authority (2026-10-09): M4-W06-B02 / Issue #35 = ACCEPTED after PR #40 initial Human REWORK_REQUIRED R1 at `201ac32cf77af7c85fed65e4c1fc17ea1c0d435d`, same-PR rework, Human Re-Review PASS at `765abca826a9b956b5757e2132f3a1e6a5bcb62c`, manual merge main `987796a0955e825547e38b7fa461ce40761e6722`, Issue #35 CLOSED / COMPLETED, and exact-main CI #151 / run 37929496131 backend-quality/frontend-quality SUCCESS. Local main fast-forwarded. Earlier CI #147/#148/#149/#150, test failures and repairs remain historical. M4-W06/M4 IN_PROGRESS pending Work Unit scope verification and Human acceptance; M4-W07-B01 is PLANNED for Human Task Packet confirmation, with no Issue, branch, code or PR. W01–W05/W06-B01 and both accepted financial spec revisions remain ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

PR #40 R1 validation projection: PostgreSQL focused 36/36 and clean backend 316/316 Surefire + 175/175 Failsafe PASS; frontend, tracking T01–T12, fixtures 21/21, diff check PASS. Exact new-head backend/frontend CI remains the operational gate. B02 = COMPLETED_READY_FOR_REVIEW pending Human Re-Review, W06/M4 IN_PROGRESS, prior accepted work and two OPEN risks unchanged.

Current PR #40 R1 rework authority (2026-10-09): Issue #35 / branch `m4-w06-b02-issue-35` / PR #40 only. Human Review 5469525911 marked immutable head `201ac32cf77af7c85fed65e4c1fc17ea1c0d435d` REWORK_REQUIRED although original CI #147 run 37923790994 and #148 run 37923913928 had backend/frontend SUCCESS. R1 requires locked current Exit Intent/Order identity and old-flow Fill fail-closed protection; rework validation and exact new-head CI are pending. B02 remains COMPLETED_READY_FOR_REVIEW for Human Re-Review; W06/M4 IN_PROGRESS, W01–W06-B01 ACCEPTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. No merge or W07. Earlier review, CI and failure records remain below.

Current Issue #35 handoff (2026-10-09): M4-W06-B02 = COMPLETED_READY_FOR_REVIEW on its dedicated branch after PostgreSQL 18.6 clean backend 316/316 Surefire + 174/174 Failsafe, frontend, tracking T01–T12, fixtures 21/21 and diff check PASS; exact PR-head backend/frontend CI and Human Review are still required. SPEC-M4-AVG-01 = ACCEPTED on PR #39 Human PASS/manual merge/main CI #146; historical R1, prior B02 SPEC_GAP and failures remain below. M4-W06/M4 IN_PROGRESS; W01–W06-B01 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Do not start W07.

Current operational authority (2026-10-09): SPEC-M4-AVG-01 / Issue #38 = ACCEPTED after PR #39 initial R1 REWORK_REQUIRED, rework, Human Re-Review PASS on `3dd424f16ef29834cf30a7de5a2424d2490e60cc`, Human manual merge main `fd9187cc6f8447eab380d3fb8d457273794667d9`, and main CI #146 run 37919924768 backend-quality/frontend-quality SUCCESS at the same SHA. Issue #38 CLOSED / COMPLETED; Issue #35 OPEN. M4-W06-B02 = IN_PROGRESS on dedicated branch from that main; M4-W06/M4 IN_PROGRESS, W01–W06-B01 ACCEPTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Historical B02 SPEC_GAP and spec review/CI records below are retained.

Current SPEC-M4-AVG-01 / Issue #38 / PR #39 Rework 1 authority (2026-10-09): Human Review 5468667315 returned REWORK_REQUIRED at immutable head `3b46fc66e8c776c67cab3ecb3bb4b4e0d6d5dbda` despite push CI #142 run 37914303435 and pull_request CI #143 run 37914458263 dual SUCCESS. R1 cross-decade HALF_EVEN carry from exact average `10 - 1/(3×10^34)` requires final MathContext(34, HALF_EVEN) numeric 10 / precision 34 / scale 32, rather than unconditional candidate scale 33. Correct only the same spec branch and PR; keep SPEC-M4-AVG-01 COMPLETED_READY_FOR_REVIEW pending new-head CI and Human Re-Review, not ACCEPTED. Issue #35 / M4-W06-B02 remains BLOCKED / SPEC_GAP; W06/M4 IN_PROGRESS; accepted W01–W06-B01 and open M3-PORTFOLIO-01 / M4-CAPACITY-01 unchanged. The original green CI and review are preserved as history.

Current operational authority (SPEC-M4-AVG-01 / Issue #38): formal Average Entry Price specification revision COMPLETED_READY_FOR_REVIEW, pending Human Review; source Human Direction is Issue #35 comment 6078347862. SPEC-M4-FIN-01 / Issue #36 = ACCEPTED after PR #37 Human Re-Review PASS at `66d4abb90635f1a58d614c68e5011a39628270c5`, manual merge main `258d876cf8f9a693e1d840c3ff4ef3a457841c04`, main CI #141 run 37909571249 backend-quality/frontend-quality SUCCESS. Initial R1 REWORK_REQUIRED and CI #138 below remain historical. Issue #35 / M4-W06-B02 BLOCKED / SPEC_GAP pending Issue #38 spec PR Human Review, manual merge and new main dual-green CI; M4-W06/M4 IN_PROGRESS; M4-W01–W05 and W06-B01 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN.

Historical SPEC-M4-FIN-01 / PR #37 Rework 1: initial head `adbe33bb365c85f5bf4ac11aec396bd738bbc5e0` Human REWORK_REQUIRED R1 after green CI #138 run 37825621314 (backend/frontend SUCCESS). The same Issue #36 / branch / PR receives the positive-cost strict partial SELL round-to-all guard; `C=1e-24,Q=3,q=1` round-to-zero and `q=2` round-to-all both fail closed. SPEC-M4-FIN-01 returns to COMPLETED_READY_FOR_REVIEW only after new-head validation, pending Human Re-Review. Issue #35 M4-W06-B02 stays BLOCKED / SPEC_GAP; accepted W01–W06-B01 and open risks unchanged.

Historical operational authority (Issue #36 entry): SPEC-M4-FIN-01 v1.1 formal specification revision COMPLETED_READY_FOR_REVIEW. PR #34 MERGED, Issue #33 CLOSED/COMPLETED after Human REWORK_REQUIRED R1/R2, Rework 1 Human PASS at `9e5d50b`, manual merge main `397fb2e75f01dd6c243ff7235d0c51a7fbfafc4b`; main CI #136 run 37820666631 backend-quality/frontend-quality SUCCESS. M4-W01–W05 and W06-B01 ACCEPTED; Issue #35 W06-B02 BLOCKED/SPEC_GAP pending this spec PR Human Review, manual merge and fresh exact-main CI. W06/M4 IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. The following overview preserves earlier historical entry context.

Operational next-work authority。Human 已正式接受 M1 revision `45cc5989d4419c85abe7265ceb860e3575948e2b`；M1-EXIT-B01 Attempt 1 保留 REWORK_REQUIRED，Attempt 2 保留 PASS / READY_FOR_REVIEW，M1 Human Review PASS。M2-EXIT-B01 与 M2 已获 Human Milestone Review PASS，正式 ACCEPTED 受审源码 `c3245a8`；M2-W01-B01/B02 至 M2-W08-B02、M2-REWORK-B01/B02 均获 Human Review PASS。M2-EXIT-B01 Attempt 1 的 §14 指标缺口、Attempt 2 的旧指标故障隔离缺口及 Attempt 3 的 COMPLETED_READY_FOR_REVIEW 原始结论保留，W03-B02 原审核及 Rework 1 历史亦保留。M3-W01–W09 已获 Human ACCEPTED；W09-B02 受审 head `3c90746e66688ae4c51b1f5ce5b66090971dad32`，合入 main `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`，main CI #66 green / closed。M3-EXIT-B01 在 Issue #7／PR #8 后获 Human post-merge ACCEPTED，main `85a6b12`、CI #73 SUCCESS；Issue #9 / PR #10 已合入 main `ccd3c09a744090ad7a8ec4dd9769a7a01294ac6d`，main CI #80 SUCCESS，DEVX-QSP-HARDEN-B01 ACCEPTED；当前批为 Issue #33 M4-W06-B01；PR #32 MERGED、Issue #31 CLOSED/COMPLETED，main `034db273706cc6040c4653b4d8d0bdab6a66b439`，CI #131 run 37813813869 backend-quality/frontend-quality SUCCESS；M4-W05-B02/W05 Human post-merge ACCEPTED；M4-W04-B03 与 M4-W04 已获 Human post-merge ACCEPTED；Issue #27 / PR #28 已合入 main `fb1a34b`、main CI #119 双门 SUCCESS，M4-W05-B01 Human post-merge ACCEPTED；Issue #25 / PR #26 已合入 main `0fb945d`、main CI #116 双门 SUCCESS，M4-W04-B02 Human post-merge ACCEPTED；Human 批准 W05-B01 → W04-B03 → W05-B02；Issue #23 / PR #24 已合入 main `1b15f9c`、main CI #111 双门 SUCCESS，M4-W04-B01 Human ACCEPTED；Issue #21 / PR #22 已合入 main `c588fbf`、main CI #108 双门 SUCCESS，M4-W02-B02 与 M4-W02 Human ACCEPTED；Issue #19 / PR #20 已合入 main `5ebe4b5`、main CI #105 双门 SUCCESS，M4-W03-B02 与 M4-W03 Human ACCEPTED；Issue #17 / PR #18 已合入 main `b784994`、main CI #100 SUCCESS，M4-W03-B01 Human ACCEPTED；Issue #15 / PR #16 已合入 main `43aede2`、main CI #97 SUCCESS，M4-W02-B01 Human ACCEPTED；M4-W01-B02 已于 PR #14 合入 main `7eaa18e`，main CI #94 SUCCESS，M4-W01 已获 Human ACCEPTED，M3 ACCEPTED，M4 IN_PROGRESS。M0/M1 队列分别投影 QSP-15C/QSP-15D。owner 为 Codex，reviewer 为 Human。

| Batch ID | Milestone | Work Unit / Goal | Priority | Risk | Dependencies | State |
|---|---|---|---|---|---|---|
| M0-W01-B01 | M0 | Repository Skeleton | P0 | R1 | none | DONE（Human 已通过） |
| M0-W02-B01 | M0 | Backend Build Baseline | P0 | R2 | M0-W01 | DONE（Human 已通过） |
| M0-W03-B01 | M0 | Frontend Build Baseline | P0 | R2 | M0-W01 | DONE（Human 已通过、提交并推送） |
| M0-W04-B01 | M0 | PostgreSQL / Redis Compose | P0 | R2 | M0-W02 | DONE（Human 已通过、提交并推送） |
| M0-W05-B01 | M0 | Verification / CI | P0 | R2 | M0-W02, M0-W03, M0-W04 | ACCEPTED（Human；远端 CI PASS） |
| M0-W06-B01 | M0 | Build Identity / Dist Integrity | P0 | R2 | M0-W02, M0-W03, M0-W05 | DONE（Human 已通过） |
| M0-EXIT-B01 | M0 | M0 Exit Review | P0 | R2 | M0-W01 至 M0-W06 | ACCEPTED（Human；`61c58ba7b5e43cbe5a4340204e8be04477baf58c`） |
| M1-W01-B01 | M1 | Module Skeleton | P0 | R2 | M0 ACCEPTED | ACCEPTED（Human；`ed5304354510c2f622f065cfeadf8f91d23782a5`；远端 CI PASS） |
| M1-W02-B01 | M1 | Spring Modulith Boundary Tests | P0 | R2 | M1-W01 ACCEPTED | ACCEPTED（Human；`25c36f93a4ffe0f05ac5b3599414e01aab487992`；远端 CI PASS） |
| M1-W03-B01 | M1 | QspClock | P0 | R2 | M1-W02 ACCEPTED | ACCEPTED（Human；`4ad1f097efb80bb5a95c56fbe007e92a51538c64`；远端 CI PASS） |
| M1-W04-B01 | M1 | Decimal / JSON Financial Representation Policy | P0 | R3 CRITICAL | M1-W03 ACCEPTED | ACCEPTED（Human；`2b83ce2d18ef18d542a6530e78008eb637622bfa`；远端 CI PASS） |
| M1-W05-B01 | M1 | Flyway / jOOQ / Persistence Foundation | P0 | R3 CRITICAL | M1-W02/W03/W04 | ACCEPTED（Human；`fe0be8d0e2371286aa6adda378b1f57c8e83162c`；远端 CI PASS） |
| M1-W06-B01 | M1 | API Error / Request Context / Cursor Foundation | P0 | R2 HIGH | M1-W05 | ACCEPTED（Human；`334e29b0341120e25750016b84486e7ab3d24bec`；远端 CI PASS） |
| M1-W07-B01 | M1 | PostgreSQL HTTP Idempotency Infrastructure | P0 | R3 CRITICAL | M1-W05/W06 | ACCEPTED（Human；`8106b7ca26e47500c26e323ca03c351bdc6f403b`；远端 CI PASS，Human 报告） |
| M1-EXIT-B01 | M1 | Milestone Exit Review | P0 | R2 HIGH | M1-W01 至 M1-W07 | ACCEPTED（Human Review PASS；M1 `45cc5989d4419c85abe7265ceb860e3575948e2b`；Attempt 1 REWORK_REQUIRED、Attempt 2 PASS / READY_FOR_REVIEW 历史保留） |
| M2-W01-B01 | M2 | Domain Value Objects & Kline | P0 | R2 | M1 ACCEPTED | ACCEPTED（Human；`56e06cdfd7b74ba27f16f3905116c4fa5895bc63`；远端 CI PASS） |
| M2-W01-B02 | M2 | Public Contracts & Status Types | P0 | R2 | M2-W01-B01 Human Review | ACCEPTED（Human；`e7ffa42`；远端 CI PASS） |
| M2-W02-B01 | M2 | market_kline Migration / jOOQ | P0 | R3 | M2-W01-B02 Human Review | ACCEPTED（Human；`6efcb8c`；远端 CI PASS） |
| M2-W02-B02 | M2 | Atomic Repository / Query / Concurrency | P0 | R3 | M2-W02-B01 Human Review | ACCEPTED（Human；`0bd4fe2`；远端 CI PASS） |
| M2-W03-B01 | M2 | Binance Config / DTO / Mapper | P0 | R2 | M2-W02-B02 Human Review | ACCEPTED（Human；`4715c8a`；远端 CI PASS） |
| M2-W03-B02 | M2 | REST History Client | P0 | R2 | M2-W03-B01 Human Review | ACCEPTED（Human；`dac08d9`；远端 CI PASS；原审核 REWORK_REQUIRED 与 Rework 1 历史保留） |
| M2-W04-B01 | M2 | WebSocket Connection / Subscription | P0 | R2 | M2-W03-B02 Human Review | ACCEPTED（Human；`bf0e913`；远端 CI PASS） |
| M2-W04-B02 | M2 | Reconnect / Resubscribe | P0 | R2 | M2-W04-B01 Human Review | ACCEPTED（Human；`387aa9d`；远端 CI PASS） |
| M2-W05-B01 | M2 | ProcessMarketKlineUseCase | P0 | R2 | M2-W04-B02 Human Review | ACCEPTED（Human；`914ce23`；远端 CI PASS） |
| M2-W05-B02 | M2 | Transactional KlineClosedEvent | P0 | R2 | M2-W05-B01 Human Review | ACCEPTED（Human；`0dbe6cd`；远端 CI PASS） |
| M2-W06-B01 | M2 | Gap Detector | P0 | R2 | M2-W05-B02 Human Review | ACCEPTED（Human；`3b087af`；远端 CI PASS，本批入口确认） |
| M2-W06-B02 | M2 | Freshness / Expected Boundary | P0 | R2 | M2-W06-B01 Human Review | ACCEPTED（Human；`96e02f1`；远端 CI PASS） |
| M2-W07-B01 | M2 | Startup / Gap-Fill Recovery | P0 | R3 | M2-W06-B02 Human Review | ACCEPTED（Human；`0e13346`；远端 CI PASS） |
| M2-W07-B02 | M2 | Reconciliation / Race Window / Live Boundary | P0 | R3 | M2-W07-B01 Human Review | ACCEPTED（Human；`3cd9d8f`；远端 CI PASS） |
| M2-W08-B01 | M2 | MarketReadinessEvaluator | P0 | R2 | M2-W07-B02 Human Review | ACCEPTED（Human；`c2fc1bb`；远端 CI PASS，B02 入口确认） |
| M2-W08-B02 | M2 | Status / Read API | P0 | R2 | M2-W08-B01 Human Review | ACCEPTED（Human；`0246fd9`；远端 CI PASS，Exit 入口确认） |
| M2-EXIT-B01 | M2 | Milestone Exit Review | P0 | R2 | M2-W08-B02、M2-REWORK-B01/B02 Human Review/提交/远端 CI | ACCEPTED（Human Milestone Review PASS；受审源码 `c3245a8`；Attempt 3 COMPLETED_READY_FOR_REVIEW、Attempt 1 `0246fd9` 和 Attempt 2 `3a1e4a5` REWORK_REQUIRED 历史保留） |
| M2-REWORK-B01 | M2 | Market Observability Completion（Human 批准增补 received 指标；共五项） | P0 | R2 | M2-EXIT-B01 Attempt 1 REWORK_REQUIRED | ACCEPTED（Human；`3a1e4a5`；已推送，远端 CI green 由 Human 确认） |
| M2-REWORK-B02 | M2 | Market Metric Failure Isolation | P0 | R2 | M2-EXIT-B01 Attempt 2 REWORK_REQUIRED | ACCEPTED（Human；`c3245a8`；已推送，远端 CI green 由 Human 确认） |

## M3 — Deterministic Strategy Runtime（QSP-15F）

`M3-W01` 至 `M3-W09` 已获 Human ACCEPTED；W08-B02 受审源码 `31a6996ae2cf0296b131aded51f83fecdc6c842d`，远端 main CI green / closed。W09-B01 受审 head `fad6655cd4c2123f72f354018c59504fe42f4d93`，PR #4 合入 main `47b2de1d6fd924fc39641cb92d0fee5291a24f28`，main CI #61 green / closed；W09-B02 受审 head `3c90746e66688ae4c51b1f5ce5b66090971dad32`，PR #6 合入 main `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`，main CI #66 green / closed；Issue #7／PR #8 已完成 post-merge Human ACCEPTED；当前批为 Issue #15 `M4-W02-B01`；M4-W01 已获 Human ACCEPTED（PR #14 merged，main CI #94 SUCCESS）。

| Batch ID | Work Unit / Goal | Risk | Dependency | State |
|---|---|---|---|---|
| M3-W01-B01 | ExecutionMode / Time / Context | R2 | M2 ACCEPTED | ACCEPTED（Human；`bc544c3`；远端 CI green 由交接确认） |
| M3-W01-B02 | Runtime Result Contracts | R2 | B01 Human Review | ACCEPTED（Human；`edc1341`；远端 CI green 由交接确认） |
| M3-W02-B01 | Indicator Model / Registry | R2 | W01 | ACCEPTED（Human；`52d3d24`；远端 CI green 由交接确认） |
| M3-W02-B02 | Indicator Engine / Readiness / History Requirement | R2 | W02-B01 | ACCEPTED（Human；`a49db0c`；远端 CI green 由交接确认） |
| M3-W03-B01 | Trend & Momentum Calculators | R2 | W02 | ACCEPTED（Human；`56ec021`；远端 CI green 由交接确认） |
| M3-W03-B02 | Volume / Flow / Volatility / Structure Calculators | R2 | W03-B01 | ACCEPTED（Human；`7e79582`；远端 CI green 由交接确认；W03 ACCEPTED） |
| M3-W04-B01 | Signal Model / Definition / Engine | R3 | W03 | ACCEPTED（Human；`a913f816c4bace82ea2c9e228192f9e7ebd42ea3`；远端 CI green 由交接确认） |
| M3-W04-B02 | Signal State Persistence / Edge / Recovery | R3 | W04-B01 | ACCEPTED（Human；`d9c1efd`；远端 CI green 由交接确认；W04 ACCEPTED） |
| M3-W05-B01 | Strategy / StrategyVersion / ConfigSnapshot Model | R3 | W04 | ACCEPTED（Human；`1701446`；远端 CI green 由交接确认） |
| M3-W05-B02 | Validation / Canonical Hash / Persistence / Freeze | R3 | W05-B01 | ACCEPTED（Human；`0caed0f`；远端 CI green 由交接确认；W05 ACCEPTED） |
| M3-W06-B01 | DefaultStrategyRuntime Core | R3 | W05 | ACCEPTED（Human；`2b00ead`；远端 CI green 由交接确认） |
| M3-W06-B02 | Multi-Position / Exit Extension / Result Invariants | R3 | W06-B01 | ACCEPTED（Human；`8ba7ea4`；远端 CI green 由交接确认；W06 ACCEPTED） |
| M3-W07-B01 | Evaluation / Decision Schema & Persistence | R3 | W06 | ACCEPTED（Human；`a7cffac`；已推送，远端 CI green 由交接确认） |
| M3-W07-B02 | Idempotent Evaluation / Evidence / Events | R3 | W07-B01 | ACCEPTED（Human；`38720df`；已推送，远端 CI green 由交接确认；W07 ACCEPTED） |
| M3-W08-B01 | KlineClosedEvent Evaluation Orchestrator | R3 | W07 | ACCEPTED（基线源码 `632ec20`；已提交推送） |
| M3-W08-B02 | Recovery Reconstruction / Live Edge Safety | R3 | W08-B01 | ACCEPTED（Human；`31a6996ae2cf0296b131aded51f83fecdc6c842d`；远端 main CI green / closed；W08 ACCEPTED） |
| M3-W09-B01 | Determinism Harness | R3 | W08 | ACCEPTED（Issue #3／PR #4；初次 Human Review `REWORK_REQUIRED` 保留；受审 `fad6655cd4c2123f72f354018c59504fe42f4d93`，合入 `47b2de1d6fd924fc39641cb92d0fee5291a24f28`，main CI #61 green / closed） |
| M3-W09-B02 | Architecture / No-I/O / Frozen Input Regression | R3 | W09-B01 | ACCEPTED（Issue #5／PR #6；初次 Human Review `REWORK_REQUIRED` 保留；受审 `3c90746e66688ae4c51b1f5ce5b66090971dad32`，合入 `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`，main CI #66 green / closed） |
| M3-EXIT-B01 | Milestone Exit Review | R2 | W01–W09 | ACCEPTED（Issue #7／PR #8；Human post-merge record；main `85a6b12`，CI #73 SUCCESS；初审 REWORK_REQUIRED 保留于 WORK-UNIT-LOG） |

M1-W07 仅完成 LOCAL_ATOMIC HTTP 幂等基础，不包含业务 Endpoint 或外部副作用恢复。M2 已获 Human ACCEPTED，受审源码 `c3245a8`；前两次失败及 Attempt 3 的审查前结论保持历史原貌。M3-W01–W09 已获 Human ACCEPTED；M3-EXIT-B01 已获 Human ACCEPTED，M3 正式 ACCEPTED，M4 IN_PROGRESS。

## DEVX side-track — GitHub Issue / PR handoff

| Batch ID | Issue | Goal | State |
|---|---|---|---|
| DEVX-QSP-AUTO-B01 | #1 | Issue-driven branch/PR rules and review template | ACCEPTED（已合并；远端 main CI green） |
| DEVX-QSP-HARDEN-B01 | #9 | Final Verification / Tracking Consistency Guard | ACCEPTED（PR #10 合入 main `ccd3c09a744090ad7a8ec4dd9769a7a01294ac6d`；main CI #80 SUCCESS） |

## M4 — Portfolio / Trading Core（QSP-15G）

| Batch ID | Milestone | Work Unit / Goal | Priority | Risk | Dependencies | State |
|---|---|---|---|---|---|---|
| M4-W01-B01 | M4 | Portfolio / Capital Domain | P0 | R3 | M1 + M3 ACCEPTED | ACCEPTED（Issue #11 / PR #12 merged；main `c8145b9`；CI #85 SUCCESS） |
| M4-W01-B02 | M4 | Portfolio Persistence / Snapshot Queries | P0 | R3 | M4-W01-B01 ACCEPTED | ACCEPTED（Issue #13 / PR #14 merged；main `7eaa18e`；CI #94 SUCCESS；M4-W01 ACCEPTED） |
| M4-W02-B01 | M4 | CapitalReservation Domain | P0 | R3 CRITICAL | M4-W01 ACCEPTED | ACCEPTED（Issue #15 / PR #16 merged；main `43aede2`；CI #97 SUCCESS） |
| M4-W02-B02 | M4 | Atomic Admission / Reservation and Position Slot | P0 | R3 CRITICAL | M4-W02-B01 ACCEPTED; M4-W03 ACCEPTED | ACCEPTED（Issue #21 / PR #22 merged；main `c588fbf`；CI #108 SUCCESS；M4-W02 ACCEPTED） |
| M4-W03-B01 | M4 | Independent Position Aggregate / Lifecycle | P0 | R3 CRITICAL | M4-W02-B01 ACCEPTED | ACCEPTED（Issue #17 / PR #18 merged；main `b784994`；CI #100 SUCCESS） |
| M4-W03-B02 | M4 | Position Persistence / Fill Idempotency Hooks | P0 | R3 CRITICAL | M4-W03-B01 ACCEPTED | ACCEPTED（Issue #19 / PR #20 merged；main `5ebe4b5`；CI #105 SUCCESS；M4-W03 ACCEPTED） |
| M4-W04-B01 | M4 | TradingIntent Domain / Durable Identity | P0 | R3 CRITICAL | M4-W02 and M4-W03 ACCEPTED | ACCEPTED（Issue #23 / PR #24 merged；main `1b15f9c`；CI #111 双门 SUCCESS） |
| M4-W04-B02 | M4 | TradeEligibility Model / Providers | P0 | R3 CRITICAL | M4-W04-B01 ACCEPTED | ACCEPTED（Issue #25 / PR #26 Rework 1 Human PASS，合入 main `0fb945d`；CI #116 双门 SUCCESS） |
| M4-W04-B03 | M4 | Final Admission | P0 | R3 CRITICAL | M4-W05-B01 post-merge ACCEPTED | ACCEPTED（Issue #29 / PR #30 merged；main `b6e960f`；CI #126 双门 SUCCESS；W04 ACCEPTED） |
| M4-W05-B01 | M4 | ExecutionRequest Domain / Durable Identity / Stable ClientOrderId | P0 | R3 CRITICAL | M4-W04-B02 ACCEPTED | ACCEPTED（Issue #27 / PR #28 merged；main `fb1a34b`；CI #119 双门 SUCCESS；W05 post-merge ACCEPTED） |
| M4-W05-B02 | M4 | Order Aggregate / Persistence / UNKNOWN & Reconciliation | P0 | R3 CRITICAL | M4-W04-B03 ACCEPTED; M4-W05-B01 ACCEPTED | ACCEPTED（Issue #31 / PR #32 Human Re-Review PASS；main `034db273`；CI #131 双门 SUCCESS；W05 ACCEPTED） |
| M4-W06-B01 | M4 | Immutable Fill / Fee Facts, Identity & Durable Persistence | P0 | R3 CRITICAL | M4-W05 ACCEPTED | ACCEPTED（Issue #33 / PR #34 MERGED；初审 REWORK_REQUIRED R1/R2，Rework 1 Human PASS；main `397fb2e`、CI #136 双门 SUCCESS） |
| M4-W06-B02 | M4 | Idempotent Fill Application | P0 | R3 CRITICAL | M4-W06-B01 ACCEPTED；SPEC-M4-FIN-01 ACCEPTED；SPEC-M4-AVG-01 ACCEPTED；main CI #146 双门 SUCCESS | ACCEPTED（Issue #35 CLOSED / COMPLETED；PR #40 Human R1、返工与 Re-Review PASS；main `987796a`、CI #151 双门 SUCCESS） |
| M4-W07-B01 | M4 | Read-only Cost Basis / Applied Realized PnL / Execution Readiness | P0 | R3 CRITICAL | M4-W06 ACCEPTED; Human-approved bounded Task Packet | ACCEPTED（Issue #42 CLOSED；PR #43 R1、Human Re-Review PASS、人工合并；main `30b539d`、CI #159 双门 SUCCESS） |
| M4-W07-B02 | M4 | Immutable SELL Allocation Evidence / TradeRecord / Legacy Audit / Return Math | P0 | R3 CRITICAL | SPEC-M4-W07-B02-FIN-01 ACCEPTED; Issue #46 Human-approved | COMPLETED_READY_FOR_REVIEW（专用分支；本地验证通过，待单一 PR 准确 HEAD 双门 CI 与 Human Review） |
| M4-W07-B03 | M4 | Market asOf / first-accepted CLOSED Kline | P0 | R3 CRITICAL | B02 Human ACCEPTED and separate authorization | NOT_STARTED / PLANNED |
| M4-W07-B04 | M4 | Frozen ExitFeeEstimationPolicy | P0 | R3 CRITICAL | B03 Human ACCEPTED and separate authorization | NOT_STARTED / PLANNED |
| M4-W07-B05 | M4 | Portfolio Valuation / Aggregation | P0 | R3 CRITICAL | B04 Human ACCEPTED and separate authorization | NOT_STARTED / PLANNED |
| SPEC-M4-FIN-01 | M4 | v1.1 Financial Authority Specification Revision | P0 | R3 CRITICAL | Issue #35 Human SPEC_GAP decision | ACCEPTED（Issue #36 CLOSED；PR #37 Human PASS、人工合并；main CI #141 双门 SUCCESS） |
| SPEC-M4-AVG-01 | M4 | Average Entry Price Formal Revision | P0 | R3 CRITICAL | Issue #35 Human Direction comment 6078347862 | ACCEPTED（Issue #38 CLOSED；PR #39 Human Re-Review PASS、人工合并；main CI #146 双门 SUCCESS） |
| SPEC-M4-W07-B02-FIN-01 | M4 | B02 Financial Authority Revision | P0 | R3 CRITICAL | B01 Human ACCEPTED; Issue #44 / PR #45 R1, A/B/C/D Direction, Re-Review PASS | ACCEPTED（PR #45 MERGED；Issue #44 CLOSED；main `72d849d`、CI #164 双门 SUCCESS；05F v1.2 / 15G v1.3 / INDEX v1.3 Canonical） |
