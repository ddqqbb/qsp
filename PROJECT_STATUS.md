# QSP Project Status

Current Milestone: M0 — IN_PROGRESS
Current Work Unit: M0-W05 — Verification & CI Commands
Current Batch: M0-W05-B01
Batch Status: COMPLETED_READY_FOR_REVIEW
Source Revision (base): 6065035ba2ab8749a836a9afcf0da711e8c42912
Working Tree: W05 实施与跟踪改动，未提交

Accepted Milestones: none
Blocked: none。W05 首次沙箱运行的 Docker socket 权限问题已保留在 WORK-UNIT-LOG；同一命令在当前用户可访问 Docker 的环境中通过。
Latest Verification: 2026-10-01 — `scripts/verify-backend.sh`、`scripts/verify-frontend.sh`、`scripts/verify-all.sh` 通过；PostgreSQL Testcontainers 集成测试、前端 clean `npm ci` 与质量检查通过。CI workflow 尚未在 GitHub runner 实际触发。详情见 WORK-UNIT-LOG。
Review: W01–W04 已获 Human 通过、提交并推送；W05 待审核。M0 尚未完成或接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力或业务表。CI 配置已建立，远端运行尚待提交后验证。
- 后端默认启动不连接数据库；`local` profile 已连接 Compose PostgreSQL。Testcontainers PostgreSQL / Flyway smoke 已通过；业务 jOOQ Schema 集成留待后续正式批次。
- 前端目前仅有 bootstrap 构建页；构建身份与产物完整性自动验证留待 W06。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。

Next Batch: M0-W06-B01 — 待 Human 审核 W05 后另行授权；本次不执行。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
