# QSP Project Status

Current Milestone: M0 — IN_PROGRESS
Current Work Unit: M0-W06 — Build Identity / Lock / Dist Integrity
Current Batch: M0-W06-B01
Batch Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）
Source Revision (base): a4db273a01d8fc8c365995c0eeb460e02d733387
Working Tree: W06 实施与跟踪改动，未提交

Accepted Milestones: none
Blocked: none。W05 首次沙箱运行的 Docker socket 权限问题已保留在 WORK-UNIT-LOG；同一命令在当前用户可访问 Docker 的环境中通过。
Latest Verification: 2026-10-01 — W06 后端完整 verify（含 Testcontainers）与 Maven dependency tree PASS；前端 npm ci/lint/typecheck/test/build/verify:dist PASS；重复输入哈希稳定，dist 受控破坏返回非零。详情见 WORK-UNIT-LOG。
Review: W01–W05 已获 Human 通过；W06 待审核。M0 尚未完成或接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力或业务表。CI 基线已在远端运行通过。
- 后端默认启动不连接数据库；`local` profile 已连接 Compose PostgreSQL。Testcontainers PostgreSQL / Flyway smoke 已通过；业务 jOOQ Schema 集成留待后续正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。

Next Batch: M0-EXIT-B01 — BACKLOG；本次不执行，须待 W06 Human 审核。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
