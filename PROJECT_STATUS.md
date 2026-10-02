# QSP Project Status

Current Milestone: M2 — Market Data Foundation
State: IN_PROGRESS（M1 已获 Human ACCEPTED）
Current Work Unit: M2-W01 — Market Domain Model & Public Contracts
Current Batch: M2-W01-B02 — Public Contracts & Status Types
Batch Status: COMPLETED_READY_FOR_REVIEW（待 Human 审核）
M0 Accepted Revision: 61c58ba7b5e43cbe5a4340204e8be04477baf58c
M1-W01 Accepted Revision: ed5304354510c2f622f065cfeadf8f91d23782a5
M1-W02 Accepted Revision: 25c36f93a4ffe0f05ac5b3599414e01aab487992
M1-W03 Accepted Revision: 4ad1f097efb80bb5a95c56fbe007e92a51538c64
M1-W04 Accepted Revision: 2b83ce2d18ef18d542a6530e78008eb637622bfa
M1-W05 Accepted Revision: fe0be8d0e2371286aa6adda378b1f57c8e83162c
M1-W06 Accepted Revision: 334e29b0341120e25750016b84486e7ab3d24bec
M1-W07 Accepted Revision: 8106b7ca26e47500c26e323ca03c351bdc6f403b
M1-EXIT Source Revision: 8106b7ca26e47500c26e323ca03c351bdc6f403b
M1 Accepted Revision: 45cc5989d4419c85abe7265ceb860e3575948e2b
M2-W01-B01 Accepted Revision: 56e06cdfd7b74ba27f16f3905116c4fa5895bc63
Working Tree: M2-W01-B02 入口 CLEAN 且 HEAD 与 B01 accepted revision 一致；本批代码、测试、文档和跟踪改动未提交

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）；M1（Human；revision 45cc5989d4419c85abe7265ceb860e3575948e2b）
Blocked: none for Attempt 2。Attempt 1 的 M1-EXIT-OBS-01 缺口及环境失败历史保留于 WORK-UNIT-LOG 与完成报告。
Latest Verification: 2026-10-02 — M2-W01-B02 Java 25.0.4 定向、后端 `test` 51/51、`verify` 51/51 单元测试与 12/12 PostgreSQL 18.6 Testcontainers 集成测试 PASS；含 Modulith 与 jOOQ 生成一致性回归。首次受限沙箱定向测试因 Maven Wrapper 缓存目录只读而未启动，归类 ENVIRONMENT_FAILURE；随后获准用户缓存上下文通过。M2-W01-B01 的 Java 25.0.3 定向 14/14、`test` 44/44、`verify` 44/44 + 12/12 PASS 历史保持于 WORK-UNIT-LOG。
Review: M1 Human Review PASS，正式 ACCEPTED revision `45cc5989d4419c85abe7265ceb860e3575948e2b`。M1-EXIT-B01 Attempt 1 保留 REWORK_REQUIRED，Attempt 2 保留 PASS / READY_FOR_REVIEW；环境与失败历史不变。

Known Limitations:

- 后端仅有基础设施，无业务 Endpoint 或业务表。W07 仅新增技术表 `http_idempotency_record`。正式资源/操作 API 与 OpenAPI 合同留待对应批次。
- 后端默认启动不连接数据库；`local` profile 连接 Compose PostgreSQL。W05 已用一次性 PostgreSQL 18.6 验证 Flyway、jOOQ 生成、事务与 SQL 类型；业务 schema 留待对应正式批次。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- W01–W06 的模块、QspClock、DecimalString、Flyway/jOOQ、Servlet 请求上下文与错误基线继续通过回归。W07 完成 PostgreSQL `LOCAL_ATOMIC` HTTP 幂等；`DOMAIN_RECOVERABLE` 和 `EXTERNAL_AMBIGUOUS` 仅定义契约，不执行或恢复。Actor/RBAC、业务 Endpoint、OpenAPI 与后续持久清理尚未引入。

Next: M2-W02-B01（market_kline Migration / jOOQ），仅在 M2-W01-B02 Human Review 后执行。M3 及以后保持 NOT_STARTED。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
退出报告见 [M1-COMPLETION-REPORT](docs/implementation/M1-COMPLETION-REPORT.md)。
