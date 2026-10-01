# QSP Project Status

Current Milestone: M0 — IN_PROGRESS
Current Work Unit: M0-W03 — Frontend Build Baseline
Current Batch: M0-W03-B01
Batch Status: COMPLETED_READY_FOR_REVIEW
Source Revision (base): c9eed70697026c586b45c52f286605948b766e0c
Working Tree: W03 未提交改动

Accepted Milestones: none
Blocked: none
Latest Verification: 2026-10-01 — W03 Node 24 / npm 11、npm ci、lint/typecheck/Vitest/build/Playwright smoke 通过；详情见 WORK-UNIT-LOG。
Review: W01 与 W02 已获 Human 通过；W03 等待 Human 审核。M0 尚未完成或接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力、业务表或 CI。
- 默认启动不连接数据库；PostgreSQL Testcontainers 与真实 Flyway/jOOQ 集成留待 W04。
- 前端目前仅有 bootstrap 构建页；构建身份与产物完整性自动验证留待 W06。
- PostgreSQL 18.x / Redis 8.x Compose 及 Docker 验证留待 W04。

Next Batch: M0-W04-B01 — BACKLOG；仅供人工审核后的后续调度，本次不执行。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
