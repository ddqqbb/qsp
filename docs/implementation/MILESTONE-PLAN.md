# QSP Milestone Plan

本文件简洁投影 QSP-15A 第 23 节和 QSP-15C，不改变正式语义。
当前 Milestone：M1，IN_PROGRESS。M0 已获 Human 接受（revision `61c58ba7b5e43cbe5a4340204e8be04477baf58c`）；M1-W01-B01、M1-W02-B01 已获 Human 接受；M1-W03-B01 已完成本地验证，等待审核。详见 WORK-UNIT-LOG.md。
默认按 M0 → M1 → … → M16 顺序实施；下表列出正式硬依赖。

| Milestone | 目标 | 硬依赖 | 状态 |
|---|---|---|---|
| M0 | Repository & Build Baseline | none | ACCEPTED（Human；`61c58ba7b5e43cbe5a4340204e8be04477baf58c`） |
| M1 | Architecture & Persistence Foundation | M0 | IN_PROGRESS（W01/W02 ACCEPTED；W03 COMPLETED_READY_FOR_REVIEW） |
| M2 | Market Data Foundation | M1 | NOT_STARTED |
| M3 | Deterministic Strategy Runtime | M1, M2 | NOT_STARTED |
| M4 | Portfolio / Trading Core | M1, M3 | NOT_STARTED |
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

M12 不得成为确定性 Live 执行的可用性依赖。M0 已获人工接受；M1–M16 尚未获人工接受。
当前批次与下一步状态见 WORK-QUEUE.md；本次仅执行 M1-W03-B01。M1-W04-B01 等待 W03 Human Review。
