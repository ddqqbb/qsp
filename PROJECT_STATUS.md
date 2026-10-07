# QSP Project Status

Current Milestone: M4 — Portfolio / Trading Core
State: IN_PROGRESS
Current Work Unit: M4-W01 — Portfolio Capital Model
Current Batch: M4-W01-B02 — Issue #13
DEVX Side-track: DEVX-QSP-HARDEN-B01 (Issue #9 / PR #10) — ACCEPTED; merged main `ccd3c09a744090ad7a8ec4dd9769a7a01294ac6d`, main CI #80 SUCCESS.
Batch Status: COMPLETED_READY_FOR_REVIEW
M4-W01-B02 PR Rework 1: PR #14 initial CI #87 frontend-quality failed because tracking fixture hard-coded B01; same branch/PR fixture corrected, current-user tracking tests PASS 21/21. PR #14 CI #89 for rework head `627ee46265b9025e3ccdf4c791a6121d8954328a`: backend-quality SUCCESS, frontend-quality SUCCESS; initial CI #87 failure history retained in WORK-UNIT-LOG.
M4-W01-B02 Verification: 2026-10-07, PostgreSQL 18.6 / Flyway V008 / jOOQ generation and final `scripts/verify-backend-clean.sh` PASS (Surefire 269/269, Failsafe 86/86), including PostgreSQL 18.6, Flyway V008, jOOQ generation consistency, Modulith and dependency gate; log `/tmp/qsp-m4-w01-b02-verify-final.log`. B02 = COMPLETED_READY_FOR_REVIEW; M4-W01 and M4 remain IN_PROGRESS pending Human Review. `M3-PORTFOLIO-01` remains OPEN because W03 PositionContext authority is absent.
M4-W01-B02 Entry: PR #12 merged; M4-W01-B01 ACCEPTED on main `c8145b9539a062be394e15d68f775daa41a4c4f4`, main CI #85 SUCCESS. Dedicated Issue #13 branch `m4-w01-b02-issue-13`; M4 IN_PROGRESS, B02 IN_PROGRESS. Human direction establishes unique persisted `LIVE/live` execution scope; no StrategyVersion-to-Portfolio mapping.
M3 Base Revision: `d9da1d3`（含 M2 受审源码 `c3245a8` 及验收后跟踪；入口 `main=origin/main`，工作树干净；远端 CI green 由 Human 交接确认）
M3 Latest Verification: 2026-10-05，M3-W03-B01 Java 25.0.3；定向公式/Engine/Registry/Builder/架构 PASS；最终源码在当前用户环境 `./mvnw test` 203/203、`./mvnw verify` Surefire 203/203 + Failsafe 55/55 PASS，含 M2、Flyway、jOOQ、Modulith，日志 `/tmp/qsp-m3-w03-b01-test-final.log`、`/tmp/qsp-m3-w03-b01-verify-final.log`。受限沙箱完整 test 的 socket/Mockito 1 failure/18 errors 归类 ENVIRONMENT_FAILURE，当前用户环境重跑通过。
M3-W03-B02 Verification: 2026-10-05，Java 25；六种新公式、11 指标生产 Registry/Engine、B01/W02/W01/M2 与架构定向 PASS；最终源码当前用户权限 `./mvnw test` 211/211、`./mvnw verify` Surefire 211/211 + Failsafe 55/55 PASS，含 PostgreSQL 18.6/Flyway V001–V003、jOOQ、Modulith；日志 `/tmp/qsp-m3-w03-b02-test-final.log`、`/tmp/qsp-m3-w03-b02-verify-final.log`。受限沙箱首次全量 test 的 socket/Mockito 1 failure/18 errors 归类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m3-w03-b02-test.log`。
M3-W04-B01 Verification: 2026-10-05，Java 25.0.3；Signal/StrategyContext/架构定向 PASS。受限环境 `./mvnw test` 与 `./mvnw verify` 均运行 217 项，其中新增 Signal 与既有 W01–W03 测试通过；Market socket/Mockito 均为 1 failure/18 errors，归类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m3-w04-b01-test.log`、`/tmp/qsp-m3-w04-b01-verify.log`。当前用户权限复跑两次被自动审批服务容量错误拒绝，命令未执行；全量 test/verify 尚未通过。
M3-W04-B01 Verification Continuation: 2026-10-05，当前用户 `pt-asky`，Java 25.0.3；沙箱 `test`/`verify` 的本地 socket/Mockito 失败仍归类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m3-w04-b01-retry-test-sandbox.log`、`/tmp/qsp-m3-w04-b01-retry-verify-sandbox.log`。获准当前用户权限后 `./mvnw test` PASS 217/217，`./mvnw verify` PASS Surefire 217/217 + Failsafe 55/55，0 failure/error/skip；PostgreSQL 18.6、Flyway V001–V003、jOOQ Generation、Spring Modulith 均 PASS。日志 `/tmp/qsp-m3-w04-b01-retry-test-current-user.log`、`/tmp/qsp-m3-w04-b01-retry-verify-current-user.log`。历史审批服务容量错误保留为 TOOLING_ENVIRONMENT_FAILURE，未执行 Maven。源码未改，未提交。
M3-W04-B02 Verification: 2026-10-05，Java 25.0.3；Signal 边矩阵、范围、PostgreSQL 持久化/JSON 证据、重复/冲突/乱序、恢复、并发、回滚定向通过。完整 `./mvnw test` PASS 219/219；最终源码 `./mvnw verify` PASS Surefire 219/219 + Failsafe 64/64，包含 PostgreSQL 18.6、Flyway V001–V004、jOOQ 重生成一致性与 Spring Modulith；日志 `/tmp/qsp-m3-w04-b02-test.log`、`/tmp/qsp-m3-w04-b02-verify.log`。首轮 verify 的 Spring 事务代理 final 类与旧迁移计数失败归类 REGRESSION_CAUSED_BY_BATCH，已修复并全量复核通过。受限沙箱 Docker socket 失败归类 ENVIRONMENT_FAILURE，获准当前用户执行通过。
M3-W05-B02 Verification: 2026-10-05，Java 25；定向 Factory/Validation/Hash 与 PostgreSQL 18.6 策略版本集成 PASS。最终源码 `./mvnw test` Surefire 231/231 PASS；`./mvnw verify` Surefire 231/231 + Failsafe 65/65 PASS，含 Flyway V001–V005、jOOQ 重生成一致性、Spring Modulith、W04–W01 与 M2 回归。日志 `/tmp/qsp-m3-w05-b02-test-final.log`、`/tmp/qsp-m3-w05-b02-verify-final.log`。B01 Human ACCEPTED 源码 `1701446`、已推送且远端 CI green 由本批交接确认；B02 未提交、待 Human Review。
M3-W06-B01 Verification: 2026-10-05，Java 25.0.3；纯 Runtime 与架构定向 PASS。受限沙箱全量 test 241 项中 1 failure/18 errors 来自既有 Market socket/Mockito 权限，归类 ENVIRONMENT_FAILURE；当前用户权限 `./mvnw test` PASS 241/241，`./mvnw verify` PASS Surefire 241/241 + Failsafe 65/65，含 PostgreSQL 18.6、Flyway V001–V005、jOOQ 生成一致性与 Modulith；日志 `/tmp/qsp-m3-w06-b01-test.log`、`/tmp/qsp-m3-w06-b01-test-current-user.log`、`/tmp/qsp-m3-w06-b01-verify-current-user.log`。无 schema/Flyway/jOOQ 源码变更。W05 已获 Human ACCEPTED，源码 `0caed0f`，远端 CI green 由本次交接确认。
M3-W06-B02 Verification: 2026-10-05，Java 25.0.3；多仓位、固定/信号利润/受限 trailing、结果校验与纯架构定向 PASS。受限沙箱全量 test 250 项中既有 Market socket/Mockito 1 failure/18 errors，ENVIRONMENT_FAILURE；获准当前用户 `./mvnw test` PASS 250/250，最终源码 `./mvnw verify` PASS Surefire 250/250 + Failsafe 65/65，含 PostgreSQL 18.6、Flyway V001–V005、jOOQ 与 Modulith。日志 `/tmp/qsp-m3-w06-b02-test.log`、`/tmp/qsp-m3-w06-b02-test-current-user.log`、`/tmp/qsp-m3-w06-b02-verify-final.log`。Trailing 因冻结定义缺少 minimumExitProfitRate/requireSellSignal 仅输出 HOLD；M4 完整退出语义见风险登记。无 schema/Flyway/jOOQ 源码变更。
M3-W07-B01 Verification: 2026-10-05，Java 25.0.3；V006 PostgreSQL 18.6 Flyway、Evaluation/Decision 审计往返、唯一键、Signal 引用、证据十进制字符串/大小、历史防改、原子回滚及 jOOQ 生成一致性定向 PASS。当前用户 `./mvnw test` PASS 253/253；最终源码 `./mvnw verify` PASS Surefire 253/253 + Failsafe 66/66，含 Spring Modulith、W06–W01 与 M2 回归。日志 `/tmp/qsp-m3-w07-b01-targeted-final.log`、`/tmp/qsp-m3-w07-b01-test.log`、`/tmp/qsp-m3-w07-b01-verify-final.log`。B02 认领/去重处理、重试、事务事件及 W08 编排均未实施。
M3-W07-B02 Verification: 2026-10-06，Java 25；PostgreSQL 18.6 下同键顺序/并发认领、终态复用、STARTED/FAILED、BUY/SELL/HOLD/SKIP/NO_ACTION、回滚、审计过滤与 Spring Modulith JDBC 发布登记定向 PASS。V007 由 Flyway 管理 failure_code 与 Event Publication Registry，jOOQ 从迁移库重新生成。当前用户 `./mvnw test` PASS 253/253；最终源码 `./mvnw verify` PASS Surefire 253/253 + Failsafe 68/68，含 V001–V007、Modulith、W07-B01/W06–W01/M2 回归。日志 `/tmp/qsp-m3-w07-b02-test.log`、`/tmp/qsp-m3-w07-b02-verify-final.log`。首次沙箱 Testcontainers socket 权限失败归类 ENVIRONMENT_FAILURE；首次扩展事件矩阵的代理字段访问失败归类 TEST_DEFECT，修复后全部复核通过。
M3-W08-B01 Verification: 2026-10-06，Java 25；PostgreSQL 18.6 定向编排与既有 M2 事件发布测试 PASS，当前用户最终 `./mvnw test` PASS 288/288；`./mvnw verify` PASS Surefire 288/288 + Failsafe 69/69，含 Flyway V001–V007、Spring Modulith、W07–W01 与 M2 回归。日志 `/tmp/qsp-m3-w08-b01-targeted.log`、`/tmp/qsp-m3-w08-b01-test-final.log`、`/tmp/qsp-m3-w08-b01-verify-final.log`。首轮测试 fixture 缺持久 Market 行/时间参数 cast 为 TEST_DEFECT；首轮全量 Spring 监听代理与 M2 发布数量断言为 REGRESSION_CAUSED_BY_BATCH，已修复并新鲜全量复核。无 schema/Flyway/jOOQ 变更。
M3-W08-B02 Verification: 2026-10-06，Java 25、PostgreSQL 18.6；受限预检 Docker socket 不可访问（ENVIRONMENT_FAILURE），获准当前用户 `./scripts/check-toolchain.sh` PASS。定向 W04/重建/B01 PostgreSQL 测试 17/17 PASS；首次定向 B01 旧 asOf 断言因新增历史前缀重建失败（TEST_DEFECT），改为验证失败的当前 candle 未接受后复测通过。最终源码 `./scripts/verify-backend.sh` PASS：Surefire 321/321、Failsafe 78/78，0 failure/error/skip，完整日志 `/tmp/qsp-m3-w08-b02-verify-final.log`。无 schema/Flyway/jOOQ 变更；M3-W09 未启动。
M3-W09-B01 Verification: 2026-10-06，Java 25、PostgreSQL 18.6；受限 `check-toolchain` 报 Docker socket 不可访问（ENVIRONMENT_FAILURE），当前用户权限定向 Harness/Runtime/Signal/Indicator 30/30 PASS。首次 Harness 运行的预期决策顺序和 decimal fixture 拼接错误为 TEST_DEFECT，已修正复测。最终源码 `./scripts/verify-backend.sh` PASS：Surefire 258/258、Failsafe 78/78，0 failure/error/skip，Flyway V001–V007、Spring Modulith 与依赖树门禁通过；日志 `/tmp/qsp-m3-w09-b01-verify.log`。仅测试与实施跟踪变化；无 schema/Flyway/jOOQ 变更。
M3-W09-B01 Rework 1: 2026-10-06，PR #4 Human Review `REWORK_REQUIRED`：QSP-15F §249 缺 PostgreSQL 持久化重载及相同 Signal 状态重建证明。已补冻结 Version/ConfigSnapshot 与 Signal state/snapshot 的新仓储实例重载、重算完整逻辑结果，以及恢复历史跨新实例幂等、无新鲜 Live edge/Decision 的集成测试。原审查结论保留于 WORK-UNIT-LOG；当前批待 Human 复审。无生产代码或 schema/Flyway/jOOQ 变更。
M3-W09-B01 Rework 1 Verification: 2026-10-06，当前用户权限新鲜定向 Harness/Version/SignalState/Reconstructor/Runtime/Signal/Indicator 49/49 PASS；最终源码 `./scripts/verify-backend.sh` PASS：Surefire 258/258、Failsafe 80/80，0 failure/error/skip，PostgreSQL 18.6、Flyway V001–V007、Spring Modulith、依赖树门禁通过。日志 `/tmp/qsp-m3-w09-b01-rework-targeted-final.log` 与 `/tmp/qsp-m3-w09-b01-rework-verify-final.log`。`git diff --check` PASS；本次无剩余失败。
M3-W09-B02 Verification: 2026-10-07，受限 Docker 预检失败归类 ENVIRONMENT_FAILURE；获准当前用户预检 PASS。初次定向 ArchUnit/负例/B01 Runtime 37/37 PASS；初次非 clean `verify-backend.sh` 报 Surefire 330/330、Failsafe 80/80，但 PR #6 Human Review 判定 Surefire 统计混入旧 `unx/target` 测试类，330 不作为最终源码验收证据（VERIFICATION_EVIDENCE_DEFECT）。同一源码 PR CI #63：backend-quality、frontend-quality SUCCESS，干净 Surefire 261/261、Failsafe 80/80。Rework 1 执行 `./scripts/mvnw25.sh clean` 删除 `unx/target` 后，以当前用户权限重新运行 `./scripts/verify-backend.sh` PASS：Surefire 261/261、Failsafe 80/80，0 failure/error/skip，含 PostgreSQL 18.6、Flyway V001–V007、jOOQ、Modulith 与依赖树门禁。新鲜日志 `/tmp/qsp-m3-w09-b02-rework-clean.log`、`/tmp/qsp-m3-w09-b02-rework-verify-clean.log`。仅测试和实施跟踪变更；无 schema/Flyway/jOOQ 变更。
M3-EXIT-B01 Verification: 2026-10-07，Issue #7 入口 `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`；先 `./scripts/mvnw25.sh clean` PASS。受限 `./scripts/check-toolchain.sh` Docker socket 不可访问（ENVIRONMENT_FAILURE），一次获准当前用户复检 PASS。干净 `./scripts/verify-backend.sh` PASS：Surefire 261/261、Failsafe 80/80，0 failure/error/skip，PostgreSQL 18.6、Flyway V001–V007、jOOQ、Spring Modulith 和依赖树检查通过。定向纯逻辑/架构 102/102、PostgreSQL 持久化/并发/事件/恢复 22/22 PASS。完整证据矩阵与限制见 WORK-UNIT-LOG；日志 `/tmp/qsp-m3-exit-issue-7-verify.log`、`/tmp/qsp-m3-exit-issue-7-targeted-unit.log`、`/tmp/qsp-m3-exit-issue-7-targeted-it.log`。本批仅实施跟踪，无 schema/Flyway/jOOQ 或生产行为变更；初始 PR CI #68 SUCCESS；文档 Rework 1 的新 head CI 结果以 PR #8 GitHub Actions 为准，M3 仍 IN_PROGRESS。
M3-W05-B01 Verification: 2026-10-05，Java 25.0.3；Strategy/Version/ConfigSnapshot/Exit/lifecycle 与架构定向 PASS，W04 Signal Engine/Edge/State 回归 PASS。受限沙箱全量 `test` 225 项中 1 failure/18 errors，均为 Market socket/Mockito 权限，归类 ENVIRONMENT_FAILURE；当前用户权限 `./mvnw test` PASS 225/225，`./mvnw verify` PASS Surefire 225/225 + Failsafe 64/64，0 failure/error/skip，含 PostgreSQL 18.6、Flyway V001–V004、jOOQ、Spring Modulith。无 schema/Flyway/jOOQ 变更。
M3-W01-B02 Verification: 2026-10-05，Java 25.0.3；纯结果定向测试与架构测试 PASS；最终源码 `./mvnw verify` Surefire 177/177、Failsafe 55/55 PASS，含 M2、PostgreSQL 18.6/Flyway V001–V003、jOOQ、Modulith。首次 Java 8 编译器失败及受限沙箱本地 socket/Mockito 失败均归类 ENVIRONMENT_FAILURE；当前用户权限全量复核通过。日志 `/tmp/qsp-m3-w01-b02-verify-final.log`。
M3-W02-B01 Verification: 2026-10-05，Java 25.0.3；模型/Registry、W01 上下文、架构定向 PASS；`./mvnw test` 当前用户环境 184/184 PASS；最终源码 `./mvnw verify` Surefire 184/184 + Failsafe 55/55 PASS，含 PostgreSQL 18.6/Flyway V001–V003、jOOQ、Modulith。受限沙箱首次全量 test 的 socket/Mockito 失败保留为 ENVIRONMENT_FAILURE。无公式、Engine、schema、Flyway 或 jOOQ 变更。日志 `/tmp/qsp-m3-w02-b01-test.log`、`/tmp/qsp-m3-w02-b01-test-approved.log`、`/tmp/qsp-m3-w02-b01-verify-final.log`。
M3-W02-B02 Verification: 2026-10-05，Java 25.0.3；Engine/Builder/观测/StrategyContext/架构定向 PASS；当前用户权限 `./mvnw test` 197/197 PASS，日志 `/tmp/qsp-m3-w02-b02-test-final.log`；最终源码 `./mvnw verify` Surefire 197/197 + Failsafe 55/55 PASS，含 PostgreSQL 18.6/Flyway V001–V003、jOOQ、Modulith，日志 `/tmp/qsp-m3-w02-b02-verify-final.log`。最终源码受限沙箱全量 test 的 1 failure/18 errors 均关联 socket/Mockito，归类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m3-w02-b02-test-sandbox.log`；首次当前用户权限 test 的 Market 公共 interval 适配架构失败为 REGRESSION_CAUSED_BY_BATCH，已修复并复核通过。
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
M2-EXIT Attempt 1 Source Revision: 0246fd949a550d58c779678b81ab1956bf00000f
M2-REWORK-B01 Accepted Revision: `3a1e4a54561e44ede2968d0e56cce368b6faea9e`（Human Review PASS、已推送；远端 CI green 由 Human 在本次交接确认）
M2-EXIT Attempt 2 Source Revision: `3a1e4a54561e44ede2968d0e56cce368b6faea9e`
M2-REWORK-B02 Accepted Revision: `c3245a86d2a2be42bf926b652275601f50e273a3`（Human Review PASS、已提交推送；远端 CI green 由 Human 本批交接确认）
M2-EXIT Attempt 3 Source Revision: `c3245a86d2a2be42bf926b652275601f50e273a3`
M2-EXIT-B01 Human Accepted Source Revision: `c3245a86d2a2be42bf926b652275601f50e273a3`
M2 Accepted Source Revision: `c3245a86d2a2be42bf926b652275601f50e273a3`
M3-W02-B01 Accepted Revision: `52d3d24`（Human Review PASS；已提交推送；远端 CI green 由本批交接确认）
M3-W02-B02 Accepted Revision: `a49db0c`（Human Review PASS；已提交推送；远端 CI green 由本批交接确认；W02 ACCEPTED）
M2 Historical Working Tree: Attempt 3 入口 `HEAD=origin/main=c3245a8`，干净；退出批仅更新实施证据及跟踪文档。Human Review 后本次跟踪入口 HEAD `1a6969b` 为纯文档提交，受审源码仍为 `c3245a8`。

Accepted Milestones: M0（Human；revision 61c58ba7b5e43cbe5a4340204e8be04477baf58c）；M1（Human；revision 45cc5989d4419c85abe7265ceb860e3575948e2b）；M2（Human Milestone Review PASS；受审源码 `c3245a8`）；M3（Human post-merge ACCEPTED；main `85a6b1223ace6d5b07cd21e6574f28b8a214788b`；CI #73 SUCCESS）
Blocked: M2 无未解决退出阻断；Attempt 1/2 的 REWORK_REQUIRED 作为历史证据保留。有界限制及后续责任仍见完成报告和风险登记。
M2 Historical Verification: 2026-10-03 — Attempt 3 当前 HEAD `c3245a8`，Java 25.0.3、Maven Wrapper 3.9.14；获准当前用户环境新鲜 `./mvnw verify` Surefire 164/164、Failsafe 55/55，0 failure/error/skip，含 PostgreSQL 18.6 空库迁移与 Flyway validate、jOOQ、Spring Modulith。默认 Java 8 与受限沙箱失败均按 ENVIRONMENT_FAILURE 保留，见 M2-COMPLETION-REPORT。
Review: M1 Human Review PASS，正式 ACCEPTED revision `45cc5989d4419c85abe7265ceb860e3575948e2b`。M1-EXIT-B01 Attempt 1 保留 REWORK_REQUIRED，Attempt 2 保留 PASS / READY_FOR_REVIEW；环境与失败历史不变。
M2 Review: Human Milestone Review PASS；`M2-EXIT-B01=ACCEPTED`，`M2=ACCEPTED`，受审源码 `c3245a8`。M2 Attempt 1/2 为 REWORK_REQUIRED，Attempt 3 为 COMPLETED_READY_FOR_REVIEW 的原始结论不改写。

Known Limitations:

- 后端已有 Market schema/Repository、Binance REST 与可重连 WS 网关、事务性 Closed Event、Gap/Freshness、Recovery、重叠对账及 Live 边界。M2-W08-B01 已完成派生 Readiness/Gate；M2-W08-B02 提供逐订阅即时状态、CLOSED 历史分页及最新 CLOSED 三条只读 API。§14 五项指标缺口由已接受的 B01 补齐；已接受的 B02 隔离 Market 指标异常，Attempt 3 新鲜验证通过。M3-W08-B02 已加入 Strategy 恢复重建与 B01 新鲜路径前的基线核对；生产 Signal evaluator 与 M4 财务上下文仍缺席，完整 BUY 仅测试 fixture 验证；Market 命令 Endpoint 尚无。
- 后端默认启动不连接数据库；`local` profile 连接 Compose PostgreSQL。M2-W02-B01 已用一次性 PostgreSQL 18.6 验证 V003、NUMERIC/TIMESTAMPTZ、约束、索引及 jOOQ 模型。
- 前端目前仅有 bootstrap 构建页；W06 已加入构建身份、Vite manifest 与产物完整性自动验证。完整 Release 治理不属于 M0。
- PostgreSQL 18.6 / Redis 8.10.2 Compose 已验证，当前容器按 W04 规范停止，PostgreSQL 本地命名卷保留。
- W01–W06 的模块、QspClock、DecimalString、Flyway/jOOQ、Servlet 请求上下文与错误基线继续通过回归。W07 完成 PostgreSQL `LOCAL_ATOMIC` HTTP 幂等；`DOMAIN_RECOVERABLE` 和 `EXTERNAL_AMBIGUOUS` 仅定义契约，不执行或恢复。Actor/RBAC、业务命令 Endpoint、OpenAPI 与后续持久清理尚未引入。

M3-W01–W09 已获 Human ACCEPTED，验收源码与历史见 WORK-QUEUE；W09-B01 受审 head `fad6655cd4c2123f72f354018c59504fe42f4d93`，合入 main `47b2de1d6fd924fc39641cb92d0fee5291a24f28`，main CI #61 green / closed；W09-B02 受审 head `3c90746e66688ae4c51b1f5ce5b66090971dad32`，合入 main `fd77b94e98a18e2c88fdd8eb9d6dc4baee9a0d2a`，main CI #66 green / closed。M3-EXIT-B01 已由 Issue #7／PR #8 post-merge Human record 确认 ACCEPTED；M3 ACCEPTED，M4 NOT_STARTED（历史记录）。当时批次为 DEVX Issue #9。

执行队列以 [WORK-QUEUE](docs/implementation/WORK-QUEUE.md) 为准；
验证明细见 [WORK-UNIT-LOG](docs/implementation/WORK-UNIT-LOG.md)。
退出报告见 [M1-COMPLETION-REPORT](docs/implementation/M1-COMPLETION-REPORT.md)。
M2 退出审查见 [M2-COMPLETION-REPORT](docs/implementation/M2-COMPLETION-REPORT.md)。

Post-merge M3 acceptance: Issue #7 / PR #8 已合入 main `85a6b1223ace6d5b07cd21e6574f28b8a214788b`，CI #73 SUCCESS；Human record 确认 M3-EXIT-B01=ACCEPTED、M3=ACCEPTED。历史 M3 Completion Report 的审查前结论原样保留；当时 DEVX Issue #9 待 Human Review，M4=NOT_STARTED（历史记录）。
DEVX-QSP-HARDEN-B01 Initial Verification（历史证据）: 2026-10-07，初版 17/17 脚本夹具 PASS；tracking T01–T12 PASS；获准当前用户 `scripts/verify-all.sh` PASS（clean backend Surefire 261/261、Failsafe 80/80；frontend lint/typecheck/Vitest 2/2/build/dist integrity）。受限 Docker socket 与 Node 子进程 EPERM 为 ENVIRONMENT_FAILURE；当时 PR CI 待 Human Review 检查。
DEVX-QSP-HARDEN-B01 Evidence Rework Verification（历史候选）: 2026-10-07，在 `70d2f80ccc8c77caecdb89bcbd96d7d5803cf8d4` 的 checker/fixture 源码上，当前用户环境重跑 `scripts/test-project-tracking.sh`：20/20 PASS、0 fail/skip；新增 M4 普通工作批次与 PR #8 错标回归均 PASS。该源码的 PR #10 CI #76（push）与 #77（pull_request）均 SUCCESS，backend-quality/frontend-quality 全部通过。证据修订仅涉及本文件和 WORK-UNIT-LOG；最终证据提交的 CI 以 PR #10 新运行结果为准。M3 ACCEPTED，M4 NOT_STARTED。

M4-W01-B01 Verification: 2026-10-07, targeted `scripts/mvnw25.sh -Dtest=PortfolioTest,PortfolioDomainArchitectureTest,LayerArchitectureTest,ModularityTest test` PASS 16/16. `scripts/check-project-tracking.sh --root .` PASS T01–T12; current-user `scripts/test-project-tracking.sh` PASS 21/21 after restricted Node child-process EPERM (ENVIRONMENT_FAILURE). Restricted `scripts/check-toolchain.sh` Docker socket failure classified ENVIRONMENT_FAILURE; one approved current-user preflight PASS. Approved current-user `scripts/verify-backend-clean.sh` PASS: clean Surefire 268/268, Failsafe 80/80, zero failures/errors/skips, PostgreSQL 18.6/Flyway V001–V007, jOOQ, Modulith and dependency gate. M4 remains IN_PROGRESS; M4-W01-B01 COMPLETED_READY_FOR_REVIEW. `M3-PORTFOLIO-01` remains OPEN.
