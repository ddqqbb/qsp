# QSP Milestone Plan

M4-W06-B01 current projection (2026-10-08): PR #32 MERGED and Issue #31 CLOSED/COMPLETED after Human REWORK_REQUIRED R1/R2/R3, Rework 1 Human PASS and manual merge. Main `034db273706cc6040c4653b4d8d0bdab6a66b439`, CI #131 run 37813813869 backend-quality/frontend-quality SUCCESS. M4-W01/W02/W03/W04/W05 and W05-B01/B02 = ACCEPTED. Issue #33 W06-B01 = COMPLETED_READY_FOR_REVIEW; W06-B02 = NOT_STARTED; W06/M4 = IN_PROGRESS. M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN. V015 records immutable Fill/Fee facts only; W06-B02 owns economic application. Prior W05 review/rework projections remain historical below.

本文件简洁投影 QSP-15A 的里程碑顺序；M0/M1 的执行范围分别见 QSP-15C/QSP-15D，不改变正式语义。
当前 Milestone：M4，IN_PROGRESS；M3 ACCEPTED（Issue #7 / PR #8 合入 main `85a6b12`；main CI #73 SUCCESS；Human post-merge record）；M2 Human Milestone Review PASS，正式 ACCEPTED 的受审源码为 `c3245a8`；M2-EXIT-B01=ACCEPTED。M2-W01 至 M2-W08 与 M2-REWORK-B01/B02 均获 Human ACCEPTED。M2-EXIT-B01 Attempt 1 在源码 `0246fd9` 上发现 QSP-15E §14 指标缺口；Attempt 2 在 `3a1e4a5` 上发现旧指标故障隔离缺口；Attempt 3 在 `c3245a8` 上新鲜验证通过并形成 COMPLETED_READY_FOR_REVIEW，随后 Human Review PASS。两次失败历史见 M2-COMPLETION-REPORT.md。M2-W03-B02 原审核 REWORK_REQUIRED 及 Rework 1 历史保留于 WORK-UNIT-LOG。M1 已由 Human 审核 PASS，并正式 ACCEPTED revision `45cc5989d4419c85abe7265ceb860e3575948e2b`。M1-EXIT-B01 Attempt 1/2 历史见 M1-COMPLETION-REPORT.md 与 WORK-UNIT-LOG.md。
M4-W05-B02 current projection: PR #30 MERGED, Issue #29 CLOSED/COMPLETED after B03 Human Re-Review PASS and R1/R2/R3 rework. Main `b6e960f68c175dd0f0c72ccce0ee77264ac5fa5a`, CI #126 run 37805070580 backend-quality/frontend-quality SUCCESS. W04-B03 and W04 = ACCEPTED; W01/W02/W03, W04-B01/B02, W05-B01 remain ACCEPTED. Issue #31 B02 = COMPLETED_READY_FOR_REVIEW; W05/M4 = IN_PROGRESS; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Approved W05-B01 → W04-B03 → W05-B02 sequence fulfilled. Initial delivery clean backend Surefire 308/308, Failsafe 149/149 and CI #128 dual green are historical; Rework 1 clean backend Surefire 310/310, Failsafe 152/152; new exact PR-head CI pending push. Prior B03 projection and review records below are historical.
M4-W05-B02 Human Review Rework 1: PR #32 head `a094c6c829138c262f56cf5f42da1334b73769f4` received REWORK_REQUIRED on R1 duplicate observation idempotency, R2 strict partial quantity and R3 no-active proof provenance. Initial exact-head CI #128 dual green remains historical. Same Issue #31/branch/PR rework; B02 = COMPLETED_READY_FOR_REVIEW pending new-head CI and Human Re-Review, W05/M4 IN_PROGRESS, W04 ACCEPTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Details and original failure evidence in WORK-UNIT-LOG.
M4-W04-B03 historical entry projection: Issue #27 CLOSED, PR #28 MERGED at main `fb1a34bee0ae5b89479bbe40f1921cd29ccca458`, CI #119 run 37779363136 backend-quality/frontend-quality SUCCESS; M4-W05-B01 = ACCEPTED. Issue #29 B03 = COMPLETED_READY_FOR_REVIEW pending Human Review. W04/W05/M4 = IN_PROGRESS; W05-B02 = NOT_STARTED. Human-approved W05-B01 → W04-B03 → W05-B02 sequence remains. M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Prior review and rework records below remain historical.
M4-W04-B03 Human Review Rework 1: PR #30 initial head `76ca6a8` received REWORK_REQUIRED for Admission clock precision and cross-Intent identity-conflict classification. Same Issue, branch and PR rework normalizes the single QspClock time to PostgreSQL microseconds and distinguishes SQLSTATE 23505 identity conflicts from genuine infrastructure failures. B03 = COMPLETED_READY_FOR_REVIEW pending Human Re-Review after verification; W04/W05/M4 IN_PROGRESS, W05-B02 NOT_STARTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Original review and delivery remain recorded in WORK-UNIT-LOG.
M4-W04-B03 Human Re-Review Rework 2: `0abd3fd` was REWORK_REQUIRED for R3 default CLOSE quantity propagation; R1/R2 passed review. Same Issue #29 / PR #30 now preserves original requested fields and separately persists the locked resolved CLOSE input through V013. B03 remains COMPLETED_READY_FOR_REVIEW pending Human Re-Review; W04/W05/M4 IN_PROGRESS, W05-B02 NOT_STARTED, both existing risks OPEN. Prior review/failure evidence remains in WORK-UNIT-LOG.
M4-W04-B01 entry/delivery: PR #22 merged main `c588fbf1d51ade33398a3e9c5f12ec3ca0a444c3`, main CI #108 backend-quality/frontend-quality SUCCESS; M4-W02-B02 and M4-W02 Human ACCEPTED. Issue #23 delivers TradingIntent domain, V011/jOOQ identity and read authority. B01 = COMPLETED_READY_FOR_REVIEW; W04 and M4 remain IN_PROGRESS, W03 ACCEPTED, M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. W09-B01 owns production Strategy event consumption; W04-B02/B03 are not started.
M4-W04-B02 current projection: PR #24 merged main `1b15f9cf6cf3341bf97dc1811d2e7277fac4aa45`, CI #111 backend-quality/frontend-quality SUCCESS, Human accepted W04-B01. Issue #25 delivers read-only Eligibility and explicit TradingIntent outcome CAS; B02 = COMPLETED_READY_FOR_REVIEW. W04/M4 remain IN_PROGRESS; W01/W02/W03 ACCEPTED; M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. B03 has not started.
M4-W04-B02 Human Review Rework 1: PR #26 reviewed head `9424592` was REWORK_REQUIRED for untrusted degraded CLOSE and repeated positive ELIGIBLE recording. Same branch/PR rework tightens typed Market trust and makes fresh positive ELIGIBLE recording a revision-checked no-op. B02 remains COMPLETED_READY_FOR_REVIEW pending rereview; W04/M4 IN_PROGRESS; both risks OPEN.
M4-W04-B02 post-merge acceptance and approved sequence: Issue #25 CLOSED; PR #26 MERGED into main `0fb945d9cd805e57a13d28071f3212c790110359` after Rework 1 Human PASS; main CI #116 run 37774833016 backend-quality/frontend-quality SUCCESS. W04-B02 = ACCEPTED; W04-B03 = NOT_STARTED. Human approved W05-B01 → W04-B03 → W05-B02. Current Issue #27 W05-B01 = COMPLETED_READY_FOR_REVIEW; W05/W04/M4 remain IN_PROGRESS. W01/W02/W03 and W04-B01 ACCEPTED. M3-PORTFOLIO-01 and M4-CAPACITY-01 OPEN. Earlier review and rework remain historical.
M4-W02-B02 entry/delivery: PR #20 merged main `5ebe4b5177197ba586e0420d19dbb4b95835cbdb` and main CI #105 backend-quality/frontend-quality SUCCESS. Human accepted M4-W03-B02 and M4-W03. Current Issue #21 is M4-W02-B02 COMPLETED_READY_FOR_REVIEW on a dedicated branch; M4-W02 and M4 remain IN_PROGRESS, M3-PORTFOLIO-01 OPEN. Historical W03 review evidence below is retained. This Batch owns only Portfolio-side atomic reserve/slot claim; W04-B03 owns complete Final Admission.
默认按 M0 → M1 → … → M16 顺序实施；下表列出正式硬依赖。

| Milestone | 目标 | 硬依赖 | 状态 |
|---|---|---|---|
| M0 | Repository & Build Baseline | none | ACCEPTED（Human；`61c58ba7b5e43cbe5a4340204e8be04477baf58c`） |
| M1 | Architecture & Persistence Foundation | M0 | ACCEPTED（Human Review PASS；`45cc5989d4419c85abe7265ceb860e3575948e2b`） |
| M2 | Market Data Foundation | M1 | ACCEPTED（Human Milestone Review PASS；受审源码 `c3245a8`） |
| M3 | Deterministic Strategy Runtime | M1, M2 | ACCEPTED（M3-EXIT-B01 Human post-merge record；main `85a6b12`，CI #73 SUCCESS） |
| M4 | Portfolio / Trading Core | M1, M3 | IN_PROGRESS |
| M5 | Paper Trading End-to-End | M2, M3, M4 | NOT_STARTED |
| M6 | Historical Replay / Backtest | M5 | NOT_STARTED |
| M7 | Experiment / Walk-Forward | M6 | NOT_STARTED |
| M8 | Shadow Evaluation | M7 | NOT_STARTED |
| M9 | Promotion Governance | M8 | NOT_STARTED |
| M10 | Live Safety Foundation | M4, M5, M9 | NOT_STARTED |
| M11 | Controlled Live Execution | M10 | NOT_STARTED |
| M12 | AI Research / Evolution | M6, M7, M8, M9 | NOT_STARTED |
| M13 | Production Governance Foundation | M10, M11 | NOT_STARTED |
| M14 | Operator Console Core | M13 | NOT_STARTED |
| M15 | System Acceptance / Release Evidence | M13, M14 | NOT_STARTED |
| M16 | Production Readiness & Go-Live Drill | M15 | NOT_STARTED |

M12 不得成为确定性 Live 执行的可用性依赖。M0、M1、M2 已获人工接受；M3 已获人工接受，M4 IN_PROGRESS，M5–M16 未启动。
当前批次与下一步状态见 WORK-QUEUE.md；M2-EXIT-B01 前两次失败审查及 Attempt 3 的原始 READY_FOR_REVIEW 结论均保留，Human Review PASS 已单独记录。M3-W01–W09 已获 Human ACCEPTED；W09-B02 的首次 REWORK_REQUIRED 与干净重验历史保留于 WORK-UNIT-LOG；M3-EXIT-B01 已获 Human post-merge ACCEPTED；M3 ACCEPTED，M4 IN_PROGRESS。

Post-merge M3 acceptance record: M3-EXIT-B01=ACCEPTED，M3=ACCEPTED。当前 M4=IN_PROGRESS；历史 Exit review/rework 证据见 WORK-UNIT-LOG，不回写原报告当时结论。

M4-W01 post-merge acceptance (historical Issue #15 entry): Issue #13 / PR #14 merged into main `7eaa18e99e59660028f380feb9fecce941b23c47`; main CI #94 SUCCESS (backend-quality/frontend-quality). Human accepted M4-W01-B02 and M4-W01. Current Issue #15 M4-W02-B01 = COMPLETED_READY_FOR_REVIEW; M4-W02 and M4 remain IN_PROGRESS / not ACCEPTED. `M3-PORTFOLIO-01` remains OPEN; M4-W02-B02 has not started.

M4-W02-B01 post-merge acceptance: Issue #15 / PR #16 merged into main `43aede23873e4b4b6e185cdd582235cc50b3b50e`; main CI #97 SUCCESS (backend-quality/frontend-quality). Human accepted M4-W02-B01. Human sequencing executes M4-W03-B01/B02 before returning to M4-W02-B02; W02-B02 = NOT_STARTED, W02 = IN_PROGRESS. Current Issue #17 M4-W03-B01 = COMPLETED_READY_FOR_REVIEW; M4-W03 not ACCEPTED, M4 IN_PROGRESS, `M3-PORTFOLIO-01` OPEN.

M4-W03-B01 post-merge acceptance and B02 review projection: Issue #17 / PR #18 merged into main `b7849947057156452ac68510c019803ea9665322`; main CI #100 SUCCESS (backend-quality/frontend-quality). Human accepted M4-W03-B01. Current Issue #19 M4-W03-B02 = COMPLETED_READY_FOR_REVIEW pending Human Review. M4-W03, M4-W02 and M4 remain IN_PROGRESS / not ACCEPTED; M4-W02-B02 = NOT_STARTED under Human sequencing; `M3-PORTFOLIO-01` OPEN for later authoritative valuation and Strategy context integration.
