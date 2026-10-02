# QSP Project Status

Current Milestone: M1 — Architecture & Persistence Foundation
State: READY_FOR_REVIEW（M1-EXIT-B01 Attempt 2；M2 NOT_STARTED）
Current Work Unit: M1-EXIT — Milestone Exit Review
Current Batch: M1-EXIT-B01
Batch Status: COMPLETED_READY_FOR_REVIEW
M0 Accepted Revision: 61c58ba7b5e43cbe5a4340204e8be04477baf58c
M1-W01 Accepted Revision: ed5304354510c2f622f065cfeadf8f91d23782a5
M1-W02 Accepted Revision: 25c36f93a4ffe0f05ac5b3599414e01aab487992
M1-W03 Accepted Revision: 4ad1f097efb80bb5a95c56fbe007e92a51538c64
M1-W04 Accepted Revision: 2b83ce2d18ef18d542a6530e78008eb637622bfa
M1-W05 Accepted Revision: fe0be8d0e2371286aa6adda378b1f57c8e83162c
M1-W06 Accepted Revision: 334e29b0341120e25750016b84486e7ab3d24bec
M1-W07 Accepted Revision: 8106b7ca26e47500c26e323ca03c351bdc6f403b
M1-EXIT Source Revision: 8106b7ca26e47500c26e323ca03c351bdc6f403b
Working Tree: M1-EXIT-B01 Attempt 1 跟踪/报告及 Attempt 2 观测返工改动未提交；两次入口基线为同一 HEAD

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）
Blocked: none for Attempt 2。Attempt 1 的 M1-EXIT-OBS-01 缺口及环境失败历史保留于 WORK-UNIT-LOG 与完成报告。
Latest Verification: 2026-10-02 — Attempt 2 获准 Docker 上下文 `verify`：33 个单元/MVC/架构测试与 12 个 PostgreSQL 18.6 Testcontainers 集成测试 PASS；jOOQ 生成 PASS 且无差异；前端验证及 Playwright 1/1 PASS。
Review: Human 已接受 M0、M0-EXIT-B01 与 M1-W01-B01 至 M1-W07-B01；W07 已提交推送且 Human 报告远端 CI 绿色。M1-EXIT-B01 Attempt 1 为 REWORK_REQUIRED，Attempt 2 为 READY_FOR_REVIEW；M1 不能自报 ACCEPTED。

Known Limitations:

- 后端仅有基础设施，无业务 Endpoint 或业务表。W07 仅新增技术表 `http_idempotency_record`。正式资源/操作 API 与 OpenAPI 合同留待对应批次。
- 后端默认启动不连接数据库；`local` profile 连接 Compose PostgreSQL。W05 已用一次性 PostgreSQL 18.6 验证 Flyway、jOOQ 生成、事务与 SQL 类型；业务 schema 留待对应正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- W01–W06 的模块、QspClock、DecimalString、Flyway/jOOQ、Servlet 请求上下文与错误基线继续通过回归。W07 完成 PostgreSQL `LOCAL_ATOMIC` HTTP 幂等；`DOMAIN_RECOVERABLE` 和 `EXTERNAL_AMBIGUOUS` 仅定义契约，不执行或恢复。Actor/RBAC、业务 Endpoint、OpenAPI 与后续持久清理尚未引入。

Next: Human 审核 M1-EXIT-B01 Attempt 2。M1 尚未 ACCEPTED，M2 不得开始。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
退出报告见 [M1-COMPLETION-REPORT](docs/implementation/M1-COMPLETION-REPORT.md)。
