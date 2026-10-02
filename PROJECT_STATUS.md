# QSP Project Status

Current Milestone: M1 — Architecture & Persistence Foundation
State: IN_PROGRESS（M0 已获 Human ACCEPTED）
Current Work Unit: M1-W04 — Decimal / JSON Financial Representation Policy
Current Batch: M1-W04-B01
Batch Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）
M0 Accepted Revision: 61c58ba7b5e43cbe5a4340204e8be04477baf58c
M1-W01 Accepted Revision: ed5304354510c2f622f065cfeadf8f91d23782a5
M1-W02 Accepted Revision: 25c36f93a4ffe0f05ac5b3599414e01aab487992
M1-W03 Accepted Revision: 4ad1f097efb80bb5a95c56fbe007e92a51538c64
M1-W04 Batch Base Revision: 4ad1f097efb80bb5a95c56fbe007e92a51538c64
Working Tree: M1-W04-B01 改动未提交

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）
Blocked: none。既有 M1-W01-B01 Docker socket 环境失败及获批重跑历史保留于 WORK-UNIT-LOG。
Latest Verification: 2026-10-02 — M1-W04-B01 定向测试 9/9 PASS；后端 `test` 22/22 PASS；获准上下文 `verify` 22 个单元测试及 1 个 PostgreSQL 18.6 Testcontainers 集成测试 PASS。初次沙箱 Docker 环境失败历史见 WORK-UNIT-LOG。
Review: Human 已接受 M0、M0-EXIT-B01 与 M1-W01-B01 至 M1-W03-B01；M1-W04-B01 待 Human 审核。M1 不能自报 ACCEPTED。

Known Limitations:

- 后端仅有构建与启动基线；无业务能力或业务表。CI 基线已在远端运行通过。
- 后端默认启动不连接数据库；`local` profile 已连接 Compose PostgreSQL。Testcontainers PostgreSQL / Flyway smoke 已通过；业务 jOOQ Schema 集成留待后续正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- M1-W01-B01 建立模块包元数据；M1-W02-B01 增加模块与层间架构门禁；M1-W03-B01 建立时间基础。M1-W04-B01 建立 DecimalString 解析与 Spring JSON 映射；没有业务功能、迁移或前端改动。OpenAPI 尚未引入。

Next: 等待 M1-W04-B01 Human 审核；随后 M1-W05-B01。本次不执行 M1-W05-B01。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
