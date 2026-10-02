# QSP Project Status

Current Milestone: M1 — Architecture & Persistence Foundation
State: IN_PROGRESS（M0 已获 Human ACCEPTED；M2 NOT_STARTED）
Current Work Unit: M1-W06 — API Error / Request Context / Cursor Foundation
Current Batch: M1-W06-B01
Batch Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）
M0 Accepted Revision: 61c58ba7b5e43cbe5a4340204e8be04477baf58c
M1-W01 Accepted Revision: ed5304354510c2f622f065cfeadf8f91d23782a5
M1-W02 Accepted Revision: 25c36f93a4ffe0f05ac5b3599414e01aab487992
M1-W03 Accepted Revision: 4ad1f097efb80bb5a95c56fbe007e92a51538c64
M1-W04 Accepted Revision: 2b83ce2d18ef18d542a6530e78008eb637622bfa
M1-W05 Accepted Revision: fe0be8d0e2371286aa6adda378b1f57c8e83162c
M1-W06 Batch Base Revision: fe0be8d0e2371286aa6adda378b1f57c8e83162c
Working Tree: M1-W06-B01 改动未提交

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）
Blocked: none。沙箱 Docker socket 首次失败与获准重跑历史见 WORK-UNIT-LOG。
Latest Verification: 2026-10-02 — 定向 MVC/原语/架构测试 10/10 PASS；后端 `test` 29/29 PASS；获准上下文 `verify` 29 个单元测试及 2 个 PostgreSQL 18.6 Testcontainers 集成测试 PASS。
Review: Human 已接受 M0、M0-EXIT-B01 与 M1-W01-B01 至 M1-W05-B01；M1-W06-B01 待 Human 审核。M1 不能自报 ACCEPTED。

Known Limitations:

- 后端仅有基础设施，无业务 Endpoint 或业务表。正式资源/操作 API 与 OpenAPI 合同留待对应批次。
- 后端默认启动不连接数据库；`local` profile 连接 Compose PostgreSQL。W05 已用一次性 PostgreSQL 18.6 验证 Flyway、jOOQ 生成、事务与 SQL 类型；业务 schema 留待对应正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- W01–W05 的模块、QspClock、DecimalString、Flyway/jOOQ 及 PostgreSQL Testcontainers 基线继续通过回归。W06 建立同步 Servlet 请求上下文、统一错误、Cursor/Revision；实际分页筛选绑定、后台传播、Actor/RBAC 和 HTTP 幂等留待对应批次。OpenAPI 尚未引入。

Next: 等待 M1-W06-B01 Human 审核；随后 M1-W07-B01。本次不执行 M1-W07-B01。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
