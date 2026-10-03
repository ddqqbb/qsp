# QSP Project Status

Current Milestone: M2 — Market Data Foundation
State: REWORK_REQUIRED（M1 已获 Human ACCEPTED；M2 尚未获接受）
Current Work Unit: M2-REWORK — Market Observability Completion
Current Batch: M2-REWORK-B01 — Market Observability Completion
Batch Status: COMPLETED_READY_FOR_REVIEW（待 Human Review；M2-EXIT-B01 与 M2 仍 REWORK_REQUIRED）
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
M2-W01-B02 Accepted Revision: e7ffa42
M2-W02-B01 Accepted Revision: 6efcb8c（Human Review PASS；已推送；远端 CI PASS）
M2-W02-B02 Accepted Revision: 0bd4fe2（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W03-B01 Accepted Revision: 4715c8a（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W03-B02 Accepted Revision: dac08d9（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W04-B01 Accepted Revision: bf0e913（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W04-B02 Accepted Revision: 387aa9d（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W05-B01 Accepted Revision: 914ce23（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W05-B02 Accepted Revision: 0dbe6cd（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W06-B01 Accepted Revision: 3b087af（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W06-B02 Accepted Revision: 96e02f1（Human Review PASS；已推送；远端 CI PASS，Human 于本批入口确认）
M2-W07-B01 Accepted Revision: 0e13346cfb862ddca39173a5a2cc5021257820e0（Human Review PASS；已提交推送；远端 CI PASS）
M2-W07-B02 Accepted Revision: 3cd9d8f（Human Review PASS；已提交推送；远端 CI PASS）
M2-W08-B01 Accepted Revision: c2fc1bb（Human Review PASS；已提交推送；远端 CI PASS，Human 于 B02 入口确认）
M2-W08-B02 Accepted Revision: 0246fd949a550d58c779678b81ab1956bf00000f（Human Review PASS；已提交推送；远端 CI PASS，Human 于 Exit 入口确认）
M2-EXIT Source Revision: 0246fd949a550d58c779678b81ab1956bf00000f
Working Tree: HEAD `0246fd9` 与 origin/main 一致；前次 M2-EXIT-B01 未提交文档证据已保留，本次 Rework 代码、测试及实施文档未提交，待 Human Review

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）；M1（Human；revision 45cc5989d4419c85abe7265ceb860e3575948e2b）
Blocked: M2 仍等待 M2-REWORK-B01 Human Review、提交推送与远端 CI；其后才可重做 Exit。历史环境失败记录保留于 WORK-UNIT-LOG。
Latest Verification: 2026-10-03 — M2-REWORK-B01 使用 Java 25.0.4，定向指标与 PostgreSQL 18.6 恢复集成测试 PASS；完整 `./mvnw test` 156/156、`./mvnw verify` 156/156 Surefire 与 53/53 Failsafe PASS，含 Spring Modulith、Flyway、jOOQ。新增指标容错代码后的最终复验见 WORK-UNIT-LOG。前次 Exit 失败证据仍见 M2-COMPLETION-REPORT。
Review: M1 Human Review PASS，正式 ACCEPTED revision `45cc5989d4419c85abe7265ceb860e3575948e2b`。M1-EXIT-B01 Attempt 1 保留 REWORK_REQUIRED，Attempt 2 保留 PASS / READY_FOR_REVIEW；环境与失败历史不变。

Known Limitations:

- 后端已有 Market schema/Repository、Binance REST 与可重连 WS 网关、事务性 Closed Event、Gap/Freshness、Recovery、重叠对账及 Live 边界。W08-B01 已完成派生 Readiness/Gate；W08-B02 提供逐订阅即时状态、CLOSED 历史分页及最新 CLOSED 三条只读 API。M2-EXIT-B01 已执行且发现 §14 指标缺口；仍无生产消费者或 Market 命令 Endpoint。
- 后端默认启动不连接数据库；`local` profile 连接 Compose PostgreSQL。M2-W02-B01 已用一次性 PostgreSQL 18.6 验证 V003、NUMERIC/TIMESTAMPTZ、约束、索引及 jOOQ 模型。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- W01–W06 的模块、QspClock、DecimalString、Flyway/jOOQ、Servlet 请求上下文与错误基线继续通过回归。W07 完成 PostgreSQL `LOCAL_ATOMIC` HTTP 幂等；`DOMAIN_RECOVERABLE` 和 `EXTERNAL_AMBIGUOUS` 仅定义契约，不执行或恢复。Actor/RBAC、业务命令 Endpoint、OpenAPI 与后续持久清理尚未引入。

Next: M2-REWORK-B01 Human Review；提交推送且远端 CI green 后重新执行 M2-EXIT-B01。M3 及以后保持 NOT_STARTED。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
退出报告见 [M1-COMPLETION-REPORT](docs/implementation/M1-COMPLETION-REPORT.md)。
M2 退出审查见 [M2-COMPLETION-REPORT](docs/implementation/M2-COMPLETION-REPORT.md)。
