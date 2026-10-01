# QSP Project Status

Current Milestone: M0 — IN_PROGRESS
Current Work Unit: M0-W04 — PostgreSQL / Redis Compose
Current Batch: M0-W04-B01
Batch Status: COMPLETED_READY_FOR_REVIEW
Source Revision (base): 355b6e1eb2ab4895a9c3fd3487daf64c54027bfa
Working Tree: W04 实施与跟踪改动，未提交

Accepted Milestones: none
Blocked: none。W04 首次尝试的 Docker 环境故障已保留在 WORK-UNIT-LOG；人工在仓库外恢复 daemon 后，本次验证通过。
Latest Verification: 2026-10-01 — PostgreSQL 18.6 / Redis 8.10.2 Compose 启动健康、连接与版本检查、重启与停止通过；后端 `mvn verify` 含独立 PostgreSQL Testcontainers smoke 通过。详情见 WORK-UNIT-LOG。
Review: W01、W02、W03 已获 Human 通过；W03 已提交并推送。M0 尚未完成或接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力、业务表或 CI。
- 后端默认启动不连接数据库；`local` profile 已连接 Compose PostgreSQL。Testcontainers PostgreSQL / Flyway smoke 已通过；业务 jOOQ Schema 集成留待后续正式批次。
- 前端目前仅有 bootstrap 构建页；构建身份与产物完整性自动验证留待 W06。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。

Next Batch: M0-W05-B01 — 待 Human 审核 W04 后再授权；本次不执行。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
