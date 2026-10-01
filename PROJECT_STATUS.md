# QSP Project Status

Current Milestone: M0 — IN_PROGRESS
Current Work Unit: M0-W02 — Backend Build Baseline
Current Batch: M0-W02-B01
Batch Status: COMPLETED_READY_FOR_REVIEW
Source Revision (base): 32c8eef029a795963280d887d6279b5526e3a9eb
Working Tree: W02 未提交改动

Accepted Milestones: none
Blocked: none
Latest Verification: 2026-10-01 — W02 Java 25、Wrapper、Maven test/verify、启动和 Actuator smoke 通过；详情见 WORK-UNIT-LOG。
Review: W01 已获 Human 通过；W02 等待 Human 审核。M0 尚未完成或接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力、业务表或 CI。
- 默认启动不连接数据库；PostgreSQL Testcontainers 与真实 Flyway/jOOQ 集成留待 W04。
- Node.js 24 留待 W03，PostgreSQL 18.x / Redis 8.x Compose 及 Docker 验证留待 W04。

Next Batch: M0-W03-B01 — BACKLOG；仅供人工审核后的后续调度，本次不执行。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
