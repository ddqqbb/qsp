# QSP Project Status

Current Milestone: M0
State: READY_FOR_REVIEW
Current Work Unit: M0-EXIT — Milestone Exit Review
Current Batch: M0-EXIT-B01
Batch Status: READY_FOR_REVIEW（尝试 3 返工及退出回归通过，待 Human 审核）
Source Revision (reviewed): 0da3666a5f2d9423e723841135f83b2b7e4eb6d7
Working Tree: 入口存在尝试 2 的退出审核追踪改动；尝试 3 仅修正 Playwright 测试及追踪报告，未提交；构建身份如实为 DIRTY

Accepted Milestones: none
Blocked: none。M0-EXIT 尝试 1 的 Docker 沙箱环境故障与尝试 2 的 Playwright TEST_DEFECT 均保留历史记录；尝试 3 已完成返工。
Latest Verification: 2026-10-01 — Playwright L1/L2、`scripts/verify-all.sh`（含独立 PostgreSQL Testcontainers）、Compose 健康与实际版本、构建身份、Actuator、dist 与安全检查均 PASS。详情见 M0-COMPLETION-REPORT 与 WORK-UNIT-LOG。
Review: W01–W06 及此前最新推送的 GitHub Actions workflow 已获 Human 确认通过。M0 Exit 现待 Human 审核；M0 未获接受。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力或业务表。CI 基线已在远端运行通过。
- 后端默认启动不连接数据库；`local` profile 已连接 Compose PostgreSQL。Testcontainers PostgreSQL / Flyway smoke 已通过；业务 jOOQ Schema 集成留待后续正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- 当前未提交的测试与追踪改动使本地构建身份为 DIRTY；后续提交及远端 CI 由 Human 审核流程控制。

Next: Human 审核 M0-EXIT-B01；仅在 Human 接受 M0 后才可启动 M1。M1 当前 NOT_STARTED。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
