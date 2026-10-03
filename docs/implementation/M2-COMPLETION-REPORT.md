# M2 Completion Report — Exit Attempt History

当前结论：**M2-EXIT-B01 Attempt 2 = REWORK_REQUIRED；M2 = REWORK_REQUIRED**。候选源码为 `3a1e4a54561e44ede2968d0e56cce368b6faea9e`。下文 Attempt 1 是原始历史证据，保持其当时结论和计数陈述；当前计数仅见 Attempt 2。

## Exit Attempt History

| 阶段 | 源码 revision | 结论 | 证据 |
|---|---|---|---|
| Attempt 1 | `0246fd949a550d58c779678b81ab1956bf00000f` | REWORK_REQUIRED | §14 指标缺口；原报告如下，原始成功日志实际 Surefire 153，与旧报告 169 不一致，此差异由 Rework 日志核实并保留 |
| M2-REWORK-B01 | `3a1e4a54561e44ede2968d0e56cce368b6faea9e` | Human ACCEPTED | 五项观测指标补齐；已提交推送，远端 CI green 由 Human 交接确认 |
| Attempt 2 | `3a1e4a54561e44ede2968d0e56cce368b6faea9e` | REWORK_REQUIRED | 新鲜 verify 通过；发现旧指标调用未隔离异常，见末尾当前审查 |

## Attempt 1 — Historical Evidence

Milestone: M2
State: REWORK_REQUIRED
Source Revision: `0246fd949a550d58c779678b81ab1956bf00000f` (`main`, `0246fd9`)

Domain:
- MarketSymbol: QSP canonical symbol；`MarketSymbolTest` PASS。
- MarketInterval: 支持规定区间并按 UTC duration 推进；`MarketIntervalTest` PASS。
- KlineKey: `symbol + interval + openTime`，UUID 仅技术主键。
- MarketKline: 不可变 BigDecimal/Instant 事实；Market Time 与 Processing Time 分离。
- KlineState: 仅 `OPEN/CLOSED`；CLOSED terminal。
- invariants: 领域、Mapper、Repository、数据库约束及测试共同验证；OPEN 不作正式策略输入。

Public API:
- query: `market.api.MarketQueryService` 仅返回 CLOSED、有限分页。
- status: `MarketStatusQueryService` 逐订阅实时派生质量与就绪。
- KlineClosedEvent: `market.api` 纯 QSP 载荷，事务后消费者按至少一次处理。

Persistence:
- migration: V001–V003 在空 PostgreSQL 18.6 上成功迁移并 validate。
- market_kline: PostgreSQL 权威；Redis 未参与 Market 历史。
- unique key: `(symbol, interval, open_time)`，UUID 不替代自然身份。
- numeric precision: 无固定 scale 的 NUMERIC ↔ BigDecimal 精确往返。
- indexes: natural unique 及 `(symbol, interval, state, open_time DESC)`。
- atomic transition: 事务与行锁保持 OPEN 更新及 OPEN→CLOSED 原子。
- first close: 并发仅一名赢家，`closed_at` 稳定。
- conflict handling: 不同 CLOSED 拒绝并保留已存事实。

Binance REST:
- configuration: 公共 HTTPS、无交易密钥，非法配置 fail fast。
- mapping: 独立 REST DTO，经共享 symbol/interval translator 与 mapper 规范化。
- query bounds: 有限区间与页大小；只用于历史、初始化、恢复、对账。
- retry: 网关错误分类；恢复编排只对暂态失败有界重试。
- mock tests: `BinanceRestHistoryGatewayTest` 10/10 PASS。

Binance WebSocket:
- subscription: `(symbol, interval)` 逻辑订阅；`x` 明确决定 OPEN/CLOSED。
- connection states: 连接态独立于 Readiness。
- reconnect: 有界退避、代次保护和取消。
- resubscribe: 重连恢复同一逻辑 topic；不重复订阅。
- mock tests: WS 6/6、Reconnect 8/8、Backoff 2/2 PASS。

Processing:
- policies: LIVE / RECOVERY / IMPORT / REPLAY 分离。
- actions: INSERTED / UPDATED / CLOSED / IGNORED / REJECTED。
- reason codes: 稳定类型化处理结果。
- duplicate/conflict behavior: 重复不二次首次关闭；冲突不覆盖。

Closed Event:
- transaction boundary: durable CLOSED commit 后事务监听器可消费；rollback 无已提交登记。
- delivery semantics: Spring Modulith JDBC publication registry，至少一次；消费者失败不删除事实。
- correlation: 事件保留 correlationId 与自然键。
- recovery suppression: RECOVERY/IMPORT/REPLAY 无正式 Live Closed Event。

Gap / Freshness:
- gap detector: 只按 CLOSED 连续性与 MarketInterval.duration() 检测。
- missing ranges: 合并 `[from,to)`；大缺口不逐根枚举。
- expected boundary: QspClock 的 UTC 当前快照计算。
- close grace: 配置化，精确截止与空历史测试通过。

Recovery:
- startup: NOT_READY，按有限窗口从 PostgreSQL 事实恢复。
- pagination: 有限页大小、页数、lookback、总超时与时间游标。
- bounds: 暂态重试、Retry-After、单飞和 executor queue 均有界。
- restart: 持久部分页后重建协调器收敛。
- race window: WS 先启动，恢复期间帧按 RECOVERY 立即持久化。
- buffering: 无无界 Kline 缓冲；固定 worker 与有限队列。
- reconciliation: 多根 overlap 双向核对；冲突使 Live 停止。
- live boundary: KlineKey 边界，仅之后连续首次 CLOSED 可进 Live。

Readiness:
- recovery states: 启动、连接、补数、对账、READY/失败分离。
- data quality: 冲突、缺口、过期、恢复中、未知、健康保守派生。
- readiness evaluator: 当前 QspClock + 连接/恢复/质量/边界合取。
- reason codes: 多个结构化阻断原因保留。
- status API: GET 即时重评，NOT_READY 仍 HTTP 200。

Observability:
- logs: 处理策略、自然键、原因与 correlation 的安全日志已有。
- metrics: 处理/冲突/重复、WS 转换次数、对账、Readiness/age 等已有；**QSP-15E §14 所要求的 gap detected、recovery run/failure 和当前 WS connection state 指标缺失或没有等价当前状态语义**。这是本次 REWORK_REQUIRED 的生产实现缺口。

Tests:
- unit: 169/169 PASS（Surefire，含部分类名为 IT 的测试）。
- PostgreSQL: 53/53 PASS（Failsafe，PostgreSQL 18.6）。
- concurrency: Repository、Processor、Event 并发 PASS。
- REST mock: 10/10 PASS。
- WS mock: 6/6；Reconnect 8/8 PASS。
- recovery: Coordinator 17、PostgreSQL 11 PASS。
- readiness: Evaluator 9、状态服务 3 PASS。
- architecture: Layer 3、Modularity 6 PASS。

Verification:
- commands: 在 `unx` 对候选 HEAD 新运行 `./mvnw verify`；首次受限沙箱失败，获准当前用户环境同命令重跑成功。
- results: `BUILD SUCCESS`，169 Surefire + 53 Failsafe，0 failure/error/skip；空库 Flyway/jOOQ/Modulith PASS。静态规格审查发现 §14 指标缺口，因此退出状态为 REWORK_REQUIRED。

QSP-15E Requirements:
- covered: REQ-001..040 的功能/验证边界见附录 C；REQ-040 的最终状态治理遵守。
- missing: 列表 001..040 无已证实缺项；§14 独立观测要求缺项，见风险 `M2-EXIT-OBS-01`。
- indeterminate: 正式生产部署的 Event Publication Registry schema 初始化证据不在本次本地测试范围。

QSP-15E Final Acceptance Criteria:
- PASS: 1..82、84..85，具体见附录 D；其中 82 是本次实施跟踪修订后的文档一致性。
- FAIL: 83（存在未被事先登记的 §14 Q0 指标缺口；本次已登记为 blocker）。
- NOT RUN: 无。
- INDETERMINATE: 无。

Rejection Conditions:
- present: QSP-15E §24 所列 25 项未发现为真；另有 §14 指标缺口阻断退出。
- absent: 25 项逐项见附录 E。

Known Limitations:
- 恢复单飞为单进程；运行态 Live boundary 在重启后必须重新恢复/对账建立。
- Cursor 跨请求按自然键前进，不提供全局数据库快照。
- 正式环境启用事件消费者时需提供 Spring Modulith JDBC publication registry schema/init；现有 PostgreSQL 集成测试已验证测试环境，尚无生产部署证据。
- 只激活配置的 Market 订阅；这些是已记录的 V1 边界。

Deferred To M3:
- indicators
- signals
- strategy runtime
- StrategyDecision

Deferred To Later:
- retention/archive
- governed market-data repair
- multi-exchange

Blockers:
- `M2-EXIT-OBS-01`：QSP-15E §14 必需低基数 gap/recovery/connection state 指标不完整；独立有界 Rework 后重做 Exit。

Recommended Next:
- 完成 M2 指标 Rework 后重做 M2 Exit；其后仅建议 M3 Deterministic Strategy Runtime，不启动 M3。

Ready For Review:
- NO（当前源码不能获 M2 READY_FOR_REVIEW；本报告可供 Human 审核缺口）。

## A. Source Revision Evidence

| 项 | 证据 |
| --- | --- |
| Full/short SHA | `0246fd949a550d58c779678b81ab1956bf00000f` / `0246fd9` |
| Branch | `main`，入口 `HEAD = origin/main`，工作树干净 |
| Commit | `feat(m2): add market status and read APIs`；W01–W08 提交链见 `git log` |
| W08-B02 审核/远端 CI | Human 于 Exit 入口确认 PASS、已推送、CI green；本环境无 `gh` 命令，未独立读取 GitHub run |
| Java / Maven | `/usr/lib/jvm/java-25` 为 Java 25.0.3；Wrapper Maven 3.9.14 |
| PostgreSQL | Testcontainers `postgres:18.6` |
| Redis / Node | 本次后端验证未使用 Redis/Node；不以旧批结果冒充本次运行 |
| 时间 | 2026-10-03T11:37:23Z（环境命令，仅证据元数据） |

## B. Verification Matrix

| # | 必需检查 | 状态 | 本次证据 |
| ---: | --- | --- | --- |
| 1 | Spring Modulith verify | PASS | `ModularityTest` 6/6，`ApplicationModules.verify()` |
| 2 | fresh PostgreSQL migration | PASS | `MarketKlineSchemaIT`，空 PostgreSQL 18.6，V001–V003 |
| 3 | Flyway validate | PASS | Schema/Jooq IT validate；日志 `Successfully validated 3 migrations` |
| 4 | jOOQ generation | PASS | `JooqGenerationIT` 对空库迁移后再生成与提交源码逐文件比较 |
| 5 | Market concurrency | PASS | `MarketKlineRepositoryIT`、Processor/Event IT |
| 6 | Mock REST | PASS | `BinanceRestHistoryGatewayTest` 10/10 |
| 7 | Mock WebSocket | PASS | `BinanceWebSocketMarketStreamGatewayTest` 6/6 |
| 8 | reconnect/resubscribe | PASS | `BinanceReconnectTest` 8/8、`ReconnectBackoffTest` 2/2 |
| 9 | Kline transition | PASS | `MarketKlineRepositoryIT` 15/15、`KlineStateTest` |
| 10 | Event commit/rollback | PASS | `KlineClosedEventPublicationIT` 5/5 |
| 11 | Gap/Freshness | PASS | Gap 9/9、Freshness 9/9 |
| 12 | Recovery/restart/race | PASS | Coordinator 17/17 + PostgreSQL 11/11 |
| 13 | Reconciliation/conflict | PASS | `MarketReconcilerTest` 5/5 + Coordinator IT |
| 14 | Live boundary/event gate | PASS | Coordinator IT boundary/过期/重连/竞争测试 |
| 15 | Readiness matrix | PASS | `MarketReadinessEvaluatorTest` 9/9 |
| 16 | Read API | PASS | Controller 4/4、`MarketReadApiIT` 2/2 |
| 17 | Read API side effects | PASS | Controller 只注入 query/status/catalog；ArchUnit 禁止副作用端口；HTTP IT 验证行数未变与空库不补数 |
| 18 | Decimal JSON | PASS | Controller/HTTP IT 与 `DecimalRepresentationTest` |
| 19 | Instant JSON | PASS | Controller/HTTP IT、`TimeFoundationTest` |
| 20 | Cursor/bounded history | PASS | Repository IT 及 Controller/HTTP IT |
| 21 | architecture | PASS | `LayerArchitectureTest` 3/3、`ModularityTest` 6/6 |
| 22 | M0 regression | PASS | Baseline/Application/Build Identity 测试；本批只要求后端 verify，不主张前端重跑 |
| 23 | M1 regression | PASS | Time、Decimal、API、Idempotency、Postgres/Jooq IT |

`./mvnw verify` 最终在当前用户获准环境 `BUILD SUCCESS`，Surefire 169/169、Failsafe 53/53；无 Flyway repair、手工 SQL patch、H2 替代或 jOOQ 手改。`git status` 在生成验证后无意外生成源码差异。

## C. QSP-15E REQ-001..REQ-040 Traceability Matrix

下列每行顺序为“实现证据；执行证据；责任批次；状态”。测试简名与附录 B 对应。`COVERED` 不表示本次 Milestone Exit 成功；§14 的独立指标缺口见 Blockers。

| REQ | 实现证据 | 测试/验证证据 | 责任批次 | 状态 |
| --- | --- | --- | --- | --- |
| 001 | domain/api 与 Binance internal 分隔 | LayerArchitectureTest | W01/W03 | COVERED |
| 002 | KlineKey、natural UK | KlineKeyTest、SchemaIT | W01/W02 | COVERED |
| 003 | KlineState OPEN/CLOSED | KlineStateTest、RepositoryIT | W01/W02 | COVERED |
| 004 | MarketSnapshot CLOSED、Gate | MarketSnapshotTest、CoordinatorIT | W01/W07 | COVERED |
| 005 | BigDecimal、NUMERIC | SchemaIT、RepositoryIT、HTTP IT | W01/W02/W08 | COVERED |
| 006 | Instant 与 QspClock | TimeFoundationTest、FreshnessTest | W01/W06 | COVERED |
| 007 | Postgres Repository；无 Market Redis | SchemaIT、RepositoryIT、依赖扫描 | W02 | COVERED |
| 008 | V003 natural UK | SchemaIT | W02-B01 | COVERED |
| 009 | 同键 OPEN 更新 | RepositoryIT | W02-B02 | COVERED |
| 010 | 行锁/首次关闭结果 | RepositoryIT 并发 | W02-B02 | COVERED |
| 011 | CLOSED terminal | RepositoryIT 竞态 | W02-B02 | COVERED |
| 012 | CLOSED conflict outcome | RepositoryIT、ReconcilerTest | W02/W07 | COVERED |
| 013 | 事务事件/Registry | EventPublicationIT commit/rollback | W05-B02 | COVERED |
| 014 | at-least-once 合同 | EventPublicationIT consumer failure | W05-B02 | COVERED |
| 015 | RECOVERY/IMPORT 无 Live 事件 | ProcessorIT、CoordinatorIT | W05/W07 | COVERED |
| 016 | connection/readiness 分离 | ReadinessTest、HTTP IT | W01/W08 | COVERED |
| 017 | public gateway 无 secret | PropertiesTest、源码扫描 | W03 | COVERED |
| 018 | WS primary，REST history port | Gateway mock 与 RuntimeIT | W03/W04/W07 | COVERED |
| 019 | 共享 translator，显式拒绝 | MapperTest、PropertiesTest | W03-B01 | COVERED |
| 020 | mock 本地 REST/WS | Gateway mock tests、CI workflow | W03/W04 | COVERED |
| 021 | logical subscription/代次 | ReconnectTest | W04-B02 | COVERED |
| 022 | reconnect 后恢复/对账 | CoordinatorIT | W07-B02 | COVERED |
| 023 | CLOSED-only Gap | GapDetectorTest | W06-B01 | COVERED |
| 024 | MissingRange 合并 | GapDetectorTest 大缺口 | W06-B01 | COVERED |
| 025 | QspClock + grace | FreshnessEvaluatorTest | W06-B02 | COVERED |
| 026 | WS/REST race 处理 | CoordinatorIT race cases | W07-B02 | COVERED |
| 027 | 自然键重入/重启收敛 | CoordinatorTest/IT | W07-B01 | COVERED |
| 028 | 页数/lookback/timeout | CoordinatorTest、PropertiesTest | W07-B01 | COVERED |
| 029 | ProcessMarketKlineUseCase RECOVERY | CoordinatorTest/IT、源码 | W07-B01 | COVERED |
| 030 | overlap Reconciler | ReconcilerTest、CoordinatorIT | W07-B02 | COVERED |
| 031 | KlineKey Live boundary | CoordinatorIT boundary cases | W07-B02 | COVERED |
| 032 | ReadinessEvaluator 合取 | ReadinessTest | W08-B01 | COVERED |
| 033 | 初始 NOT_READY | ReadinessTest、ReadApiIT | W08-B01/B02 | COVERED |
| 034 | Market 无 Trading 依赖 | LayerArchitectureTest、源码扫描 | W08-B01 | COVERED |
| 035 | GET query/status 只读 | Controller/HTTP IT、LayerArchitectureTest | W08-B02 | COVERED |
| 036 | `market.api` public contract | ModularityTest、LayerArchitectureTest | W01/W08 | COVERED |
| 037 | 有界 executor/retry/queue | CoordinatorTest、ReconnectTest、源码 | W04/W07 | COVERED |
| 038 | 仅 Market 实现 | 源码/build/config 禁用组件扫描 | M2 | COVERED |
| 039 | PG/Mock/Recovery/Readiness/Event | 附录 B，169+53 PASS | M2-EXIT | COVERED |
| 040 | Human acceptance gate | 本报告/WORK-QUEUE 为 REWORK_REQUIRED | M2-EXIT | COVERED |

## D. QSP-15E Final Acceptance 1..85 Matrix

| # | 状态 | 简短证据 | # | 状态 | 简短证据 |
| ---: | --- | --- | ---: | --- | --- |
| 1 | PASS | LayerArchitectureTest | 2 | PASS | KlineKeyTest |
| 3 | PASS | KlineStateTest | 4 | PASS | RepositoryIT |
| 5 | PASS | MarketSnapshotTest/Gate | 6 | PASS | SchemaIT/RepositoryIT |
| 7 | PASS | Domain/SchemaIT | 8 | PASS | RepositoryIT |
| 9 | PASS | 无 Market Redis | 10 | PASS | V003/SchemaIT |
| 11 | PASS | RepositoryIT | 12 | PASS | RepositoryIT |
| 13 | PASS | RepositoryIT | 14 | PASS | RepositoryIT |
| 15 | PASS | RepositoryIT | 16 | PASS | RepositoryIT |
| 17 | PASS | RepositoryIT 并发 | 18 | PASS | LayerArchitectureTest |
| 19 | PASS | RepositoryIT 分页 | 20 | PASS | 查询源码/IT |
| 21 | PASS | PropertiesTest/源码 | 22 | PASS | MapperTest |
| 23 | PASS | 独立 DTO 源码 | 24 | PASS | MapperTest |
| 25 | PASS | MapperTest | 26 | PASS | Runtime/WS mock |
| 27 | PASS | History port/源码 | 28 | PASS | 本地 mock 套件 |
| 29 | PASS | ReconnectTest | 30 | PASS | ReconnectTest |
| 31 | PASS | ReadinessTest | 32 | PASS | ProcessorIT |
| 33 | PASS | CoordinatorTest/源码 | 34 | PASS | ProcessorTest |
| 35 | PASS | ProcessorIT | 36 | PASS | EventPublicationIT |
| 37 | PASS | EventPublicationIT | 38 | PASS | EventPublicationIT |
| 39 | PASS | GapDetectorTest | 40 | PASS | GapDetectorTest |
| 41 | PASS | GapDetectorTest | 42 | PASS | FreshnessTest |
| 43 | PASS | FreshnessTest | 44 | PASS | Properties/FreshnessTest |
| 45 | PASS | ReadinessTest/ReadApiIT | 46 | PASS | CoordinatorTest |
| 47 | PASS | CoordinatorIT | 48 | PASS | CoordinatorIT |
| 49 | PASS | Supervisor 有界队列 | 50 | PASS | ReconcilerTest |
| 51 | PASS | ReconcilerTest | 52 | PASS | CoordinatorIT |
| 53 | PASS | CoordinatorIT | 54 | PASS | ReadinessTest |
| 55 | PASS | ReadinessTest | 56 | PASS | LayerArchitectureTest |
| 57 | PASS | ReadApiIT | 58 | PASS | Controller/HTTP IT |
| 59 | PASS | Controller 依赖/ArchUnit | 60 | PASS | Controller 依赖/HTTP IT |
| 61 | PASS | `market.api`/Modulith | 62 | PASS | Coordinator/WS/源码 |
| 63 | PASS | JDK HttpClient 标准 TLS/源码 | 64 | PASS | PropertiesTest |
| 65 | PASS | 缺失范围显式/源码 | 66 | PASS | ReconcilerTest |
| 67 | PASS | 禁用组件扫描 | 68 | PASS | 禁用组件扫描 |
| 69 | PASS | 禁用组件扫描 | 70 | PASS | 禁用组件扫描 |
| 71 | PASS | 禁用组件扫描 | 72 | PASS | ModularityTest |
| 73 | PASS | RepositoryIT 并发 | 74 | PASS | REST/WS mock |
| 75 | PASS | CoordinatorTest/IT | 76 | PASS | EventPublicationIT |
| 77 | PASS | ReadinessTest | 78 | PASS | M0/M1 suites |
| 79 | PASS | 本次 `./mvnw verify` | 80 | PASS | 首次环境失败已分类 |
| 81 | PASS | 附录 C 逐项登记 | 82 | PASS | 本次实施文档同步 |
| 83 | FAIL | §14 指标先前未登记/实现 | 84 | PASS | 未宣告 ACCEPTED |
| 85 | PASS | M3 仅推荐 |  |  |  |

## E. Rejection Condition Matrix

QSP-15E §24 的 25 项均为“否”（未观察到）。逐项证据如下；§14 指标缺口属于独立退出阻断，不在该 25 项列表中。

| # | 拒绝条件（缩写） | 是否存在 | 证据 |
| ---: | --- | --- | --- |
| 1 | Binance DTO 泄漏 | 否 | ArchUnit/包扫描 |
| 2 | UUID-only 身份 | 否 | KlineKey/V003 |
| 3 | 第二 IN_PROGRESS enum | 否 | KlineState/扫描 |
| 4 | OPEN 正式输入 | 否 | MarketSnapshot/Gate |
| 5 | CLOSED→OPEN | 否 | RepositoryIT |
| 6 | double/float 财务事实 | 否 | domain/API 扫描/SchemaIT |
| 7 | 无 natural unique | 否 | V003/SchemaIT |
| 8 | 重复行可能 | 否 | RepositoryIT 并发 |
| 9 | CLOSED 冲突静默覆盖 | 否 | RepositoryIT/ReconcilerTest |
| 10 | 多个首次关闭赢家 | 否 | RepositoryIT 并发 |
| 11 | public Market 要交易密钥 | 否 | PropertiesTest/源码 |
| 12 | 普通测试真实 Binance | 否 | 本地 mock/CI |
| 13 | 不支持 interval 静默回退 | 否 | MapperTest |
| 14 | 重连重复订阅 | 否 | ReconnectTest |
| 15 | REST polling 代替实时 WS | 否 | Runtime/port/源码 |
| 16 | Recovery 绕过 Processor | 否 | CoordinatorTest/源码 |
| 17 | Market 调 Strategy/Trading | 否 | ArchUnit/源码扫描 |
| 18 | rollback 有已提交事件 | 否 | EventPublicationIT |
| 19 | Recovery 产生 Live 历史事件 | 否 | ProcessorIT/CoordinatorIT |
| 20 | CONNECTED 直接 READY | 否 | ReadinessTest |
| 21 | startup READY | 否 | ReadinessTest/ReadApiIT |
| 22 | gap/stale/conflict 仍 READY | 否 | ReadinessTest |
| 23 | REST/WS race 未解 | 否 | CoordinatorIT |
| 24 | 无界分页/缓冲 | 否 | CoordinatorTest/Supervisor |
| 25 | GET 触发恢复/Binance | 否 | Controller 依赖、ArchUnit/HTTP IT |

## F. Forbidden-Component Scan

`rg` 检查 `unx/src/main/java`、`unx/src/main/resources`、`unx/pom.xml`、CI/scripts 中的 Indicator/Signal/StrategyDecision/TradingIntent/Portfolio/Position/Order/Fill/PnL 实现、Binance private user stream/order client、Paper/Backtest/AI provider、Kafka/TimescaleDB/ClickHouse：无匹配实现。存在各业务模块的 M1 package skeleton 与规格文字，不算业务实现。Market API/domain 无 Binance DTO、jOOQ、Trading/Strategy/Account internal 引用；Controller 仅依赖 Market public query/status、catalog；Recovery 使用 Processor。未发现 trust-all 或 hostname verification 关闭代码；未做独立 TLS 负向证书测试，以 JDK 标准 HttpClient 配置审查为据。

## G. Known Limitations / Deferred Ownership

单实例 recovery single-flight、运行态边界重启重建、跨请求 Cursor 非快照、配置订阅范围是本仓库明确的 V1 边界。未来消费者的 Spring Modulith registry schema/init 属于部署前置条件，不能以测试 profile 推断生产已配置。Retention/archive 与 governed CLOSED repair、multi-exchange 由后续正式 Milestone 承担；M3 只承担指标/信号/策略运行时。`M2-EXIT-OBS-01` 没有被延期，必须在独立 Rework 中修复。`TODO/FIXME/XXX` 源码扫描无 M2 遗留；RISK-REGISTER 的 M2 REST 边界风险仍为调用方确认边界的剩余风险，其余 M2 过往阻断保留已关闭历史。

## H. Changed Files During Exit

仅实施/完成报告文档：`PROJECT_STATUS.md`、`docs/implementation/WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`MILESTONE-PLAN.md`、`RISK-REGISTER.md`、本报告，以及 `docs/backend/MARKET-DOMAIN.md`、`MARKET-PERSISTENCE.md`、`MARKET-KLINE-PROCESSING.md` 的纯状态文字。无生产源码、测试、迁移、jOOQ 或正式 `docs/QSP-*.md` 改动。

## I. Environment Failures / Reruns

初次 `./mvnw verify` 在受限沙箱因 localhost mock REST/WS `Socket Operation not permitted` 失败（Surefire 153，1 个关联配置失败、16 个 socket errors），归类 `ENVIRONMENT_FAILURE`；日志保存 `/tmp/qsp-m2-exit-verify.log`。获准当前用户环境重跑原命令成功，日志 `/tmp/qsp-m2-exit-verify-approved.log`，未使用 sudo/root、未变更主机安全设置、未弱化测试。两次原始结果保留，不把首次失败冒称 PASS。

## J. Git Status / diff-check result

入口干净，`HEAD` 与 `origin/main` 同为 `0246fd9`。退出文档编辑后的 `git diff --check` PASS；`git status` 只列出附录 H 的实施/后端说明文档，无生产源码、生成 jOOQ、迁移、secret、local env 或 Testcontainer 产物。`git log --oneline --decorate -20` 保留 W01–W08 提交链；本次未提交。


# Attempt 2 — 当前候选重新退出审查（2026-10-03）

Milestone: M2
State: **REWORK_REQUIRED**
Batch: **M2-EXIT-B01 = REWORK_REQUIRED**
Source Revision: `3a1e4a54561e44ede2968d0e56cce368b6faea9e` (`main`, `3a1e4a5`)
Ready For Review: **NO**（本次结论与阻断证据可供 Human 审阅；不宣告 M2 ACCEPTED）
M3: **NOT_STARTED**。

## A2. 当前源码与入口证据

入口 `git status --short --branch` 仅 `## main...origin/main`，无未提交变更；`HEAD` 与本地 `origin/main` 同为上述 SHA。`git show --stat HEAD` 包含五项指标的源码、测试及实施文档。Human 交接确认 M2-W01..W08、M2-REWORK-B01 已审核通过、提交推送且当前 HEAD 远端 CI green；此环境无 `gh`，未独立读取远端 run，因此远端 CI 证据来源标为 Human 确认，不冒称本机复核。M1 为 Human ACCEPTED；Attempt 1 及当前 M2 均为 REWORK_REQUIRED。

Java `/usr/lib/jvm/java-25` = Red Hat OpenJDK 25.0.3；Maven Wrapper 3.9.14；Testcontainers `postgres:18.6`。本批未运行 Redis。系统默认 `java` 为 Java 8，因此验证命令显式指定 Java 25 环境。源码冻结期间没有修改生产、测试、迁移或生成文件。

## B2. 新鲜主验证与环境重跑

| 执行 | 结果 | 分类 |
|---|---|---|
| 受限环境当前 HEAD `./mvnw verify` | Surefire 156：1 failure、16 errors、0 skips；本机 REST/WS mock socket 被拒，Failsafe 未执行 | ENVIRONMENT_FAILURE；`/tmp/qsp-m2-exit-rerun-verify.log` |
| 获准当前用户环境同命令 `./mvnw verify` | **BUILD SUCCESS**；Surefire **156/156**，Failsafe **53/53**；0 failures、0 errors、0 skips | PASS；`/tmp/qsp-m2-exit-rerun-verify-approved.log` |

获准运行没有 sudo/root、Docker 或 TLS 安全配置更改。空 PostgreSQL 18.6 中 Flyway 从空 schema 执行 V001–V003 且 validate 三项迁移；`MarketKlineSchemaIT` 检查表、唯一约束、NUMERIC、时间戳、索引，`MarketKlineRepositoryIT` 真实读写和并发通过。`JooqGenerationIT` 从迁移后的 schema 重新生成并与提交生成源逐文件比对通过，无手工改写、意外 diff、Flyway repair、SQL patch 或 H2 替代。`ModularityTest`、架构测试与 M0/M1 后端回归包含在此新鲜运行中。旧 Attempt 1 的 169 计数不作为本次证据；其原始成功日志实际为 153，此处保留历史差异。

## C2. 必需验证矩阵

| # | 检查 | 状态 | 当前证据 |
|---:|---|---|---|
| 1 | Spring Modulith verification | PASS | `ModularityTest` 6，`ApplicationModules.verify()` |
| 2 | fresh PostgreSQL migration | PASS | `MarketKlineSchemaIT` 4，空 PostgreSQL 18.6 |
| 3 | Flyway validate | PASS | 日志验证 V001–V003 |
| 4 | jOOQ generation/verification | PASS | `JooqGenerationIT` 1，逐文件比较 |
| 5 | Market persistence concurrency | PASS | `MarketKlineRepositoryIT` 15 |
| 6 | Kline state transitions | PASS | `KlineStateTest`、RepositoryIT |
| 7 | atomic first-close concurrency | PASS | RepositoryIT、ProcessorIT |
| 8 | Mock Binance REST | PASS | `BinanceRestHistoryGatewayTest` 10 |
| 9 | Mock Binance WebSocket | PASS | `BinanceWebSocketMarketStreamGatewayTest` 6 |
| 10 | reconnect/resubscribe | PASS | `BinanceReconnectTest`、`ReconnectBackoffTest` |
| 11 | Kline processing | PASS | `ProcessMarketKlineUseCaseTest` 7、IT 4 |
| 12 | event commit/rollback | PASS | `KlineClosedEventPublicationIT` 5 |
| 13 | consumer-failure event semantics | PASS | EventPublicationIT 失败监听器与未完成登记 |
| 14 | Gap detection | PASS | `MarketGapDetectorTest` 9 |
| 15 | Freshness | PASS | `MarketFreshnessEvaluatorTest` 9 |
| 16 | Recovery pagination | PASS | `MarketRecoveryCoordinatorTest` 18、IT 11 |
| 17 | Recovery retry | PASS | CoordinatorTest 暂态分类、上限与超时 |
| 18 | Recovery restart/idempotency | PASS | CoordinatorIT 部分页/重建路径 |
| 19 | REST/WS race-window | PASS | CoordinatorIT stream-first、重叠时序 |
| 20 | Reconciliation/conflict | PASS | `MarketReconcilerTest` 5、CoordinatorIT |
| 21 | Live boundary | PASS | CoordinatorIT 自然键边界与连续推进 |
| 22 | LiveClosedEventGate | PASS | ProcessorIT/CoordinatorIT；过期 exact-next 候选不发事件 |
| 23 | Readiness matrix | PASS | `MarketReadinessEvaluatorTest` 9 |
| 24 | status/read API | PASS | `MarketReadControllerTest` 4、`MarketReadApiIT` 2 |
| 25 | read API no-side-effect | PASS | Controller 依赖/ArchUnit、HTTP IT 空库与行数检查 |
| 26 | Decimal JSON | PASS | `DecimalRepresentationTest`、ReadApiIT |
| 27 | Instant JSON | PASS | `TimeFoundationTest`、ReadApiIT |
| 28 | cursor/bounded history | PASS | RepositoryIT、ReadApiIT |
| 29 | Market observability | **FAIL** | 12 项语义清单存在；旧计数/计时调用未隔离 registry 异常，见 G2 |
| 30 | architecture tests | PASS | `LayerArchitectureTest` 3、ModularityTest 6 |
| 31 | M0 regression | PASS | 后端 baseline、context/build identity 等；前端本批未要求重跑 |
| 32 | M1 regression | PASS | Time、Decimal、API、HTTP IdempotencyIT 10、Postgres/jOOQ |

## D2. §14 全部逻辑指标语义清单

下表基于当前 HEAD 源码与本次测试复查。测试列中的“行为”代表间接自动证据；表内 PASS 仅表示**指标存在及计数语义**，不能覆盖本节末尾的故障隔离 FAIL。当前只使用 Micrometer；**没有 Prometheus registry**，不推断 Prometheus exposition 名称。

| §14 逻辑指标 | Micrometer 名 | 类型 | 标签 | 更新点／语义 | 自动证据 | 状态 |
|---|---|---|---|---|---|---|
| `market_ws_connection_state` | `qsp.market.ws.connection.state` | 五态 one-hot Gauge | `symbol,interval,state` | Supervisor 已接受的 `MarketConnectionState`；每订阅五个固定 state，仅当前态为 1，运行时停止后按 `stopped` 事实观测为 DISCONNECTED，不改写业务状态 | `BinanceMarketRuntimeConfigurationTest` | PASS |
| `market_ws_reconnect_total` | `qsp.market.binance.websocket.reconnect_attempts` | Counter | 无 | WebSocket 同一逻辑订阅开始一次重连尝试 | `BinanceReconnectTest`（行为） | PASS |
| `market_kline_received_total` | `qsp.market.kline.received` | Counter | `symbol,interval` | 有效 `MarketKlineEnvelope` 进入 `ProcessMarketKlineUseCase` 一次即加一；重复及持久化失败仍计入，映射失败的原始帧不计入 | `ProcessMarketKlineUseCaseTest`, `BinanceWebSocketMarketStreamGatewayTest` | PASS |
| `market_kline_processed_total` | `qsp.market.kline.processed` | Counter | `policy,action` | 持久化结果映射为处理结果后加一 | `ProcessMarketKlineUseCaseTest` | PASS |
| `market_kline_duplicate_total` | `qsp.market.kline.duplicates` | Counter | 无 | 写入结果为 `DUPLICATE_OPEN/CLOSED` | `ProcessMarketKlineUseCaseTest`（行为） | PASS |
| `market_kline_closed_transition_total` | `qsp.market.kline.closed` | Counter | 无 | `INSERTED_CLOSED/CLOSED_OPEN` 首次关闭结果 | `ProcessMarketKlineUseCaseTest`（行为） | PASS |
| `market_kline_conflict_total` | `qsp.market.kline.conflicts` | Counter | 无 | `CLOSED_CONFLICT` 写入结果 | `ProcessMarketKlineUseCaseTest` | PASS |
| `market_gap_detected_total` | `qsp.market.gap.detected` | Counter | `symbol,interval` | 每次权威运行态恢复检查产生非空 `missingRanges` 加一；Live 连续性越过预期下一根时另加一。按检测事件计，不按缺失 candle 数计。只读 Status 不调用这些更新点 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | PASS |
| `market_recovery_run_total` | `qsp.market.recovery.run` | Counter | `symbol,interval` | 同订阅单飞标记成功取得后每次运行加一；`ALREADY_RUNNING`、页、重试均不加 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | PASS |
| `market_recovery_failure_total` | `qsp.market.recovery.failure` | Counter | `symbol,interval` | 同一运行的最终结果不为 `READY/RECONCILING` 时加一；超时、重试耗尽、页数上限、未解决缺口、对账失败均只记一次；暂态失败后成功不计 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | PASS |
| `market_readiness_state` | `market_readiness_state` | Gauge | `symbol,interval` | 查询当前状态，READY 为 1，其余为 0 | `MarketReadMetricsTest` | PASS |
| `market_data_age_seconds` | `market_data_age_seconds` | Gauge | `symbol,interval` | 当前检查时间距最新 CLOSED 关闭时间的非负秒数；无 CLOSED 为 NaN | `MarketReadMetricsTest` | PASS |

标签仅有配置订阅的 symbol/interval、固定连接 state 或固定 policy/action/reason；未发现 openTime、KlineKey、recoveryRunId、correlationId、eventId 或异常消息标签。连接 gauge 为当前传输态 one-hot，与 Readiness 分离；received 在有效 envelope 进入后、处理结果前计数，原始无效帧不计；gap 在运行态缺口检测/Live 跳跃处计检测事件，Status GET 不加；run 在取得单飞后每 episode 一次；failure 在终态非 READY/RECONCILING 时每 episode 一次，暂态重试不计。恢复与处理业务判断不以指标值为权威。

**故障隔离 FAIL / Q0 blocker `M2-EXIT-OBS-02`**：新增五项的计数/注册异常有局部 `try/catch`，但旧指标并非全部如此。`ProcessMarketKlineUseCase.process` 在 `@Transactional` 方法中先写 Repository，随后无保护地调用 `qsp.market.kline.closed_events.created/suppressed`、`processed`、`closed/duplicates/conflicts` 及 processing timer；若 MeterRegistry 此时抛 RuntimeException，处理不能正常返回且事务可回滚，因而指标故障可改变已观察到的 Market 处理结果。`MarketRuntimeSupervisor` 的旧 suppression/reconciliation/boundary 计数也无隔离。现有测试用正常 `SimpleMeterRegistry`，没有旧指标故障注入；不能把 209 项测试通过当作此性质的证明。Exit 不修改源码或测试；需独立 Rework。

## E2. QSP-15E REQ-001..REQ-040 当前追溯

下表每行均按当前 HEAD 的实现、当前新鲜 `verify` 自动证据及责任批次重审。`COVERED` 仅用于编号 001..040；独立 §14 故障隔离阻断另列，不用 040 项覆盖来掩盖它。短测试名对应 C2。

| REQ | 实现证据 | 测试/验证证据 | 责任批次 | 状态 |
| --- | --- | --- | --- | --- |
| 001 | domain/api 与 Binance internal 分隔 | LayerArchitectureTest | W01/W03 | COVERED |
| 002 | KlineKey、natural UK | KlineKeyTest、SchemaIT | W01/W02 | COVERED |
| 003 | KlineState OPEN/CLOSED | KlineStateTest、RepositoryIT | W01/W02 | COVERED |
| 004 | MarketSnapshot CLOSED、Gate | MarketSnapshotTest、CoordinatorIT | W01/W07 | COVERED |
| 005 | BigDecimal、NUMERIC | SchemaIT、RepositoryIT、HTTP IT | W01/W02/W08 | COVERED |
| 006 | Instant 与 QspClock | TimeFoundationTest、FreshnessTest | W01/W06 | COVERED |
| 007 | Postgres Repository；无 Market Redis | SchemaIT、RepositoryIT、依赖扫描 | W02 | COVERED |
| 008 | V003 natural UK | SchemaIT | W02-B01 | COVERED |
| 009 | 同键 OPEN 更新 | RepositoryIT | W02-B02 | COVERED |
| 010 | 行锁/首次关闭结果 | RepositoryIT 并发 | W02-B02 | COVERED |
| 011 | CLOSED terminal | RepositoryIT 竞态 | W02-B02 | COVERED |
| 012 | CLOSED conflict outcome | RepositoryIT、ReconcilerTest | W02/W07 | COVERED |
| 013 | 事务事件/Registry | EventPublicationIT commit/rollback | W05-B02 | COVERED |
| 014 | at-least-once 合同 | EventPublicationIT consumer failure | W05-B02 | COVERED |
| 015 | RECOVERY/IMPORT 无 Live 事件 | ProcessorIT、CoordinatorIT | W05/W07 | COVERED |
| 016 | connection/readiness 分离 | ReadinessTest、HTTP IT | W01/W08 | COVERED |
| 017 | public gateway 无 secret | PropertiesTest、源码扫描 | W03 | COVERED |
| 018 | WS primary，REST history port | Gateway mock 与 RuntimeIT | W03/W04/W07 | COVERED |
| 019 | 共享 translator，显式拒绝 | MapperTest、PropertiesTest | W03-B01 | COVERED |
| 020 | mock 本地 REST/WS | Gateway mock tests、CI workflow | W03/W04 | COVERED |
| 021 | logical subscription/代次 | ReconnectTest | W04-B02 | COVERED |
| 022 | reconnect 后恢复/对账 | CoordinatorIT | W07-B02 | COVERED |
| 023 | CLOSED-only Gap | GapDetectorTest | W06-B01 | COVERED |
| 024 | MissingRange 合并 | GapDetectorTest 大缺口 | W06-B01 | COVERED |
| 025 | QspClock + grace | FreshnessEvaluatorTest | W06-B02 | COVERED |
| 026 | WS/REST race 处理 | CoordinatorIT race cases | W07-B02 | COVERED |
| 027 | 自然键重入/重启收敛 | CoordinatorTest/IT | W07-B01 | COVERED |
| 028 | 页数/lookback/timeout | CoordinatorTest、PropertiesTest | W07-B01 | COVERED |
| 029 | ProcessMarketKlineUseCase RECOVERY | CoordinatorTest/IT、源码 | W07-B01 | COVERED |
| 030 | overlap Reconciler | ReconcilerTest、CoordinatorIT | W07-B02 | COVERED |
| 031 | KlineKey Live boundary | CoordinatorIT boundary cases | W07-B02 | COVERED |
| 032 | ReadinessEvaluator 合取 | ReadinessTest | W08-B01 | COVERED |
| 033 | 初始 NOT_READY | ReadinessTest、ReadApiIT | W08-B01/B02 | COVERED |
| 034 | Market 无 Trading 依赖 | LayerArchitectureTest、源码扫描 | W08-B01 | COVERED |
| 035 | GET query/status 只读 | Controller/HTTP IT、LayerArchitectureTest | W08-B02 | COVERED |
| 036 | `market.api` public contract | ModularityTest、LayerArchitectureTest | W01/W08 | COVERED |
| 037 | 有界 executor/retry/queue | CoordinatorTest、ReconnectTest、源码 | W04/W07 | COVERED |
| 038 | 仅 Market 实现 | 源码/build/config 禁用组件扫描 | M2 | COVERED |
| 039 | PG/Mock/Recovery/Readiness/Event | 附录 B，156+53 PASS | M2-EXIT | COVERED |
| 040 | Human acceptance gate | 本次报告/WORK-QUEUE 为 REWORK_REQUIRED | M2-EXIT | COVERED |

## F2. Final Acceptance 1..85 当前复核

每个编号均列出。#83 因当前 Q0 观测故障隔离阻断为 FAIL；#79 使用本次新鲜运行，#80 把首次受限运行如实归类，#82 以本次跟踪同步为证，#84 未自宣 ACCEPTED。

| # | 状态 | 简短证据 | # | 状态 | 简短证据 |
| ---: | --- | --- | ---: | --- | --- |
| 1 | PASS | LayerArchitectureTest | 2 | PASS | KlineKeyTest |
| 3 | PASS | KlineStateTest | 4 | PASS | RepositoryIT |
| 5 | PASS | MarketSnapshotTest/Gate | 6 | PASS | SchemaIT/RepositoryIT |
| 7 | PASS | Domain/SchemaIT | 8 | PASS | RepositoryIT |
| 9 | PASS | 无 Market Redis | 10 | PASS | V003/SchemaIT |
| 11 | PASS | RepositoryIT | 12 | PASS | RepositoryIT |
| 13 | PASS | RepositoryIT | 14 | PASS | RepositoryIT |
| 15 | PASS | RepositoryIT | 16 | PASS | RepositoryIT |
| 17 | PASS | RepositoryIT 并发 | 18 | PASS | LayerArchitectureTest |
| 19 | PASS | RepositoryIT 分页 | 20 | PASS | 查询源码/IT |
| 21 | PASS | PropertiesTest/源码 | 22 | PASS | MapperTest |
| 23 | PASS | 独立 DTO 源码 | 24 | PASS | MapperTest |
| 25 | PASS | MapperTest | 26 | PASS | Runtime/WS mock |
| 27 | PASS | History port/源码 | 28 | PASS | 本地 mock 套件 |
| 29 | PASS | ReconnectTest | 30 | PASS | ReconnectTest |
| 31 | PASS | ReadinessTest | 32 | PASS | ProcessorIT |
| 33 | PASS | CoordinatorTest/源码 | 34 | PASS | ProcessorTest |
| 35 | PASS | ProcessorIT | 36 | PASS | EventPublicationIT |
| 37 | PASS | EventPublicationIT | 38 | PASS | EventPublicationIT |
| 39 | PASS | GapDetectorTest | 40 | PASS | GapDetectorTest |
| 41 | PASS | GapDetectorTest | 42 | PASS | FreshnessTest |
| 43 | PASS | FreshnessTest | 44 | PASS | Properties/FreshnessTest |
| 45 | PASS | ReadinessTest/ReadApiIT | 46 | PASS | CoordinatorTest |
| 47 | PASS | CoordinatorIT | 48 | PASS | CoordinatorIT |
| 49 | PASS | Supervisor 有界队列 | 50 | PASS | ReconcilerTest |
| 51 | PASS | ReconcilerTest | 52 | PASS | CoordinatorIT |
| 53 | PASS | CoordinatorIT | 54 | PASS | ReadinessTest |
| 55 | PASS | ReadinessTest | 56 | PASS | LayerArchitectureTest |
| 57 | PASS | ReadApiIT | 58 | PASS | Controller/HTTP IT |
| 59 | PASS | Controller 依赖/ArchUnit | 60 | PASS | Controller 依赖/HTTP IT |
| 61 | PASS | `market.api`/Modulith | 62 | PASS | Coordinator/WS/源码 |
| 63 | PASS | JDK HttpClient 标准 TLS/源码 | 64 | PASS | PropertiesTest |
| 65 | PASS | 缺失范围显式/源码 | 66 | PASS | ReconcilerTest |
| 67 | PASS | 禁用组件扫描 | 68 | PASS | 禁用组件扫描 |
| 69 | PASS | 禁用组件扫描 | 70 | PASS | 禁用组件扫描 |
| 71 | PASS | 禁用组件扫描 | 72 | PASS | ModularityTest |
| 73 | PASS | RepositoryIT 并发 | 74 | PASS | REST/WS mock |
| 75 | PASS | CoordinatorTest/IT | 76 | PASS | EventPublicationIT |
| 77 | PASS | ReadinessTest | 78 | PASS | M0/M1 suites |
| 79 | PASS | 本次 `./mvnw verify` | 80 | PASS | 首次环境失败已分类 |
| 81 | PASS | 附录 C 逐项登记 | 82 | PASS | 本次实施文档同步 |
| 83 | FAIL | 旧指标故障隔离缺口（Q0） | 84 | PASS | 未宣告 ACCEPTED |
| 85 | PASS | M3 仅推荐 |  |  |  |

## G2. §24 拒绝条件矩阵

以下逐项是当前源码/测试审查结论；25 项均 ABSENT。§14 指标故障隔离是额外退出阻断，不属于这 25 项。

| # | 拒绝条件（缩写） | 是否存在 | 证据 |
| ---: | --- | --- | --- |
| 1 | Binance DTO 泄漏 | ABSENT | ArchUnit/包扫描 |
| 2 | UUID-only 身份 | ABSENT | KlineKey/V003 |
| 3 | 第二 IN_PROGRESS enum | ABSENT | KlineState/扫描 |
| 4 | OPEN 正式输入 | ABSENT | MarketSnapshot/Gate |
| 5 | CLOSED→OPEN | ABSENT | RepositoryIT |
| 6 | double/float 财务事实 | ABSENT | domain/API 扫描/SchemaIT |
| 7 | 无 natural unique | ABSENT | V003/SchemaIT |
| 8 | 重复行可能 | ABSENT | RepositoryIT 并发 |
| 9 | CLOSED 冲突静默覆盖 | ABSENT | RepositoryIT/ReconcilerTest |
| 10 | 多个首次关闭赢家 | ABSENT | RepositoryIT 并发 |
| 11 | public Market 要交易密钥 | ABSENT | PropertiesTest/源码 |
| 12 | 普通测试真实 Binance | ABSENT | 本地 mock/CI |
| 13 | 不支持 interval 静默回退 | ABSENT | MapperTest |
| 14 | 重连重复订阅 | ABSENT | ReconnectTest |
| 15 | REST polling 代替实时 WS | ABSENT | Runtime/port/源码 |
| 16 | Recovery 绕过 Processor | ABSENT | CoordinatorTest/源码 |
| 17 | Market 调 Strategy/Trading | ABSENT | ArchUnit/源码扫描 |
| 18 | rollback 有已提交事件 | ABSENT | EventPublicationIT |
| 19 | Recovery 产生 Live 历史事件 | ABSENT | ProcessorIT/CoordinatorIT |
| 20 | CONNECTED 直接 READY | ABSENT | ReadinessTest |
| 21 | startup READY | ABSENT | ReadinessTest/ReadApiIT |
| 22 | gap/stale/conflict 仍 READY | ABSENT | ReadinessTest |
| 23 | REST/WS race 未解 | ABSENT | CoordinatorIT |
| 24 | 无界分页/缓冲 | ABSENT | CoordinatorTest/Supervisor |
| 25 | GET 触发恢复/Binance | ABSENT | Controller 依赖、ArchUnit/HTTP IT |

## H2. 领域、边界、安全与禁止组件

当前领域 `MarketSymbol`/`MarketInterval`/`KlineKey`/`MarketKline` 不依赖 Binance DTO 或 jOOQ Record；身份是 symbol+interval+openTime，UUID 只作技术标识，状态只有 OPEN/CLOSED 且 CLOSED terminal。REST/WS 在 internal adapter 规范化为 BigDecimal/Instant（UTC），数据库 V003 使用 NUMERIC/TIMESTAMPTZ 与自然唯一键；Market Time 与 QspClock Processing Time 分开。OPEN、RECOVERY/IMPORT/REPLAY 均不能成为正式新鲜 Closed Event；Gate 要求 LIVE、首次关闭、CONNECTED、READY、显式边界及后续连续进展；STALE 的旧边界 exact-next 候选拒绝。恢复通过 Processor，不直接 SQL；Market 不依赖 Strategy/Trading，跨模块读经 market.api。

状态 API `GET /api/v1/market/status` 逐订阅即时重评，NOT_READY 返回 200 和结构化 reasonCodes；`GET /api/v1/market/klines` 只返 CLOSED、`[from,to)` ASC、默认/最大有界、筛选绑定 opaque cursor、空集 `[]`、无 full count；`GET /api/v1/market/klines/latest-closed` 忽略 OPEN，空结果按接口约定处理。Decimal 为 JSON string、Instant 为 UTC string；非法输入为稳定 ApiErrorResponse 而非 500/栈信息。Controller 仅依赖查询/状态/catalog，ArchUnit 约束与 HTTP IT 的空库及行数证据支持三条 GET 不调用 Binance REST、WS connect/subscribe、Recovery、对账/修复、Kline 写入、事件发布，也不更改恢复或 Live boundary。

配置限公共 HTTPS/WSS，JDK HttpClient 标准 TLS；未见 trust-all/关闭 hostname verification。非法配置测试 fail-fast；公共行情不需要交易 secret。本次仅源码/构建/配置扫描，未做独立恶意证书实验。`unx/src/main/java`、`unx/src/main/resources`、`unx/pom.xml` 未发现 private user stream、Binance order/withdraw/transfer 客户端、Indicator、Signal、Strategy Runtime、StrategyDecision、TradingIntent、TradeEligibility、Portfolio、Position、Order、Fill、PnL、Paper、Backtest、Live order、AI provider、Kafka、TimescaleDB、ClickHouse 的 M2 业务实现；M1 模块空骨架及文档文字不计入。普通测试使用本地 Mock REST/WS，无真实 Binance 依赖。

## I2. 风险、延期与限制分类

| 项 | 分类 | Owner / 时点 |
|---|---|---|
| 旧 Market 指标异常影响业务处理 | **BLOCKER** | 独立有界 M2 Rework；重跑 Exit 前解决 |
| 恢复 single-flight 进程内、V1 单活应用 | ACCEPTED_BOUNDED_LIMITATION | 后续多实例部署设计时重审 |
| Live boundary 运行态保存，重启经恢复/对账重建 | ACCEPTED_BOUNDED_LIMITATION | M2 现有重启测试；部署流程持续验证 |
| Cursor 跨请求不提供全局数据库快照 | ACCEPTED_BOUNDED_LIMITATION | Read API 使用者/未来快照需求 |
| 未来正式消费者的 Modulith publication registry schema/init | 部署前置条件，非本次 M2 功能缺陷 | 引入消费者/生产部署前 |
| 仅配置订阅激活 | ACCEPTED_BOUNDED_LIMITATION | 运行配置 owner |
| governed CLOSED repair、retention/archive、多交易所 | FORMALLY_DEFERRED | 后续正式 Milestone；不当作 M2 Q0 豁免 |
| 无 Prometheus registry | 已记录当前 exporter 状态 | 未来运维/部署批次，不虚构暴露名 |
| REST 历史 close 边界依赖调用方确认 | ACCEPTED_BOUNDED_LIMITATION | 运行编排/未来调用方审查，见 RISK-REGISTER |

`TODO/FIXME/XXX` 对 M2 生产源码与实施说明的扫描未发现未登记 Q0；KNOWN-DEVIATIONS 仍为 none。禁止把此 blocker 改写成延期。M3 仅可推荐 Deterministic Strategy Runtime，在 M2 Human ACCEPTED 前不启动。

## J2. 环境失败与历史保全

本次受限沙箱本机 socket 拒绝造成 1 failure、16 errors，是环境失败，不是业务回归；获准当前用户环境的新鲜同命令运行成功。Attempt 1 的 REWORK_REQUIRED、旧 SHA、指标缺口及后续 M2-REWORK-B01 仍完整位于前半报告；Attempt 2 不覆写历史。远端 CI 由 Human 交接确认，本环境无 `gh` 独立查询。

## K2. 本次变更与 Git 检查

Exit 仅更新 `PROJECT_STATUS.md`、`docs/implementation/M2-COMPLETION-REPORT.md`、`MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md` 的证据/跟踪文字。没有生产源码、测试、迁移、生成源码或 `docs/QSP-*.md` 修改；最终 `git status`、`git diff --check`、`git diff --name-only` 见收尾检查。本批不提交。最终状态 `M2-EXIT-B01=REWORK_REQUIRED`、`M2=REWORK_REQUIRED`、`M3=NOT_STARTED`；不自宣 M2 ACCEPTED。


# Attempt 3 — 指标故障隔离 Rework 后当前候选退出审查（2026-10-03）

Milestone: M2
State: **READY_FOR_REVIEW**（尚未获 Human ACCEPTED）
Batch: **M2-EXIT-B01 = COMPLETED_READY_FOR_REVIEW**
Source Revision: `c3245a86d2a2be42bf926b652275601f50e273a3` (`c3245a8`, `main`)
Ready For Review: **YES**
M3: **NOT_STARTED**；仅建议下一里程碑为 M3 Deterministic Strategy Runtime。

## A3. 当前源码修订与完整 Exit 历史

入口 `git status --short --branch` 仅 `## main...origin/main`，无改动；本地 HEAD 与 `origin/main` 同为上述完整 SHA。M1 已由 Human ACCEPTED，M2-W01..W08 及 M2-REWORK-B01/B02 均由 Human 审核通过、提交推送，当前 HEAD 远端 CI green 由本次交接确认；本地未独立读取远端 CI run。Exit 只验证与更新证据文档，不改变冻结候选源码。

| 历程 | 源码修订 | 结论与保留证据 |
|---|---|---|
| Attempt 1 | `0246fd949a550d58c779678b81ab1956bf00000f` | REWORK_REQUIRED：QSP-15E §14 观测指标缺口；上文 Attempt 1 完整保留 |
| M2-REWORK-B01 | `3a1e4a54561e44ede2968d0e56cce368b6faea9e` | 五项指标补齐，Human ACCEPTED，远端 CI green |
| Attempt 2 | `3a1e4a54561e44ede2968d0e56cce368b6faea9e` | REWORK_REQUIRED：旧 Market 指标异常未完全隔离；上文 Attempt 2 完整保留 |
| M2-REWORK-B02 | `c3245a86d2a2be42bf926b652275601f50e273a3` | 49 处历史指标操作盘点并隔离，故障注入测试；Human ACCEPTED，远端 CI green |
| Attempt 3 | `c3245a86d2a2be42bf926b652275601f50e273a3` | 当前新鲜验证与全量退出复核：COMPLETED_READY_FOR_REVIEW；M2 待 Human Review |

环境：Red Hat OpenJDK 25.0.3（`/usr/lib/jvm/java-25`），Maven Wrapper 3.9.14，Testcontainers PostgreSQL 18.6；Redis 未用于 Market 权威验证。命令执行于 `unx/`，只在最终成功运行中显式设置 `JAVA_HOME`/`PATH` 指向 Java 25。

## B3. 领域、接口、持久化与运行链路

Domain：`MarketSymbol`/`MarketInterval`/`KlineKey`/`MarketKline` 与 Binance DTO 分离；自然键为 symbol+interval+openTime，UUID 非业务身份；状态仅 OPEN/CLOSED 且 CLOSED terminal。BigDecimal→NUMERIC→Decimal String 保持精度；Market Time、Processing Time 用 Instant/UTC 与 QspClock 分开。无合成 Candle。

Public API：`market.api` 提供 KlineClosedEvent、查询与状态合同；三个 GET 路由是逐订阅当前状态、CLOSED 历史、最新 CLOSED。状态即时派生，NOT_READY 返回 200 与 reasonCodes；历史为 `[from,to)`、ASC、默认/最大有界分页和筛选绑定 opaque cursor，空历史 `[]`，最新无 CLOSED 返回 204。Decimal 为 JSON string，Instant 为 ISO-8601；校验与 cursor 错误走公共错误 envelope。`MarketReadControllerTest`、`CurrentMarketStatusQueryServiceTest`、`MarketReadApiIT` 与 `LayerArchitectureTest` 同时证明 Controller 只有查询/状态/catalog 依赖、状态服务仅读 Repository 且运行态不变、三条 HTTP GET 不写 Kline；GET 不连接 Binance、不启动 Recovery、不发布事件、不推进 Live boundary，不能仅凭 GET 动词推断。

Persistence：PostgreSQL 18.6 上 V001–V003 从空 schema 迁移/校验；V003 natural unique、NUMERIC/TIMESTAMPTZ 与索引通过 `MarketKlineSchemaIT`。`MarketKlineRepositoryIT` 验证同键 OPEN 更新、ABSENT→CLOSED、OPEN→CLOSED、重复/冲突、并发单一首次关闭、CLOSED terminal、closed_at 稳定和有界查询；jOOQ 生成源逐文件比对通过。

Binance REST/WS：公共 HTTPS/WSS 使用标准 TLS，无交易 secret、私有用户流或订单客户端。独立 REST/WS DTO 经中央 translator 映射；REST 有界历史、错误分类与 mock，WS 为实时主通道，`x` 标志决定 OPEN/CLOSED；重连预算、退避、代次与订阅恢复由 mock 覆盖，CONNECTED 不直接 READY。普通测试无真实 Binance。

Processing/Event：统一 `ProcessMarketKlineUseCase` 区分 LIVE/RECOVERY/IMPORT/REPLAY；首次 durable CLOSED 且 Live Gate 放行才创建 `market.api.KlineClosedEvent`。事务提交后可投递，回滚无正式效果；消费者失败保留未完成发布登记，合同按至少一次交付；重复、冲突、恢复历史不产生第二个新鲜事件。正式消费者部署时需准备 Modulith publication registry schema/init；当前无生产消费者。

Gap/Freshness/Recovery/Readiness：仅 CLOSED 连续性用于 gap，连续缺失合并 `[from,to)`；Freshness 独立按 QspClock、预期边界与 close delay 判断。恢复单飞、lookback/页数/超时/重试均有界，重启重读 PostgreSQL，历史行经 Processor(RECOVERY)；stream-first 覆盖 REST/WS 竞态，重叠对账以持久事实为权威，冲突转 INCONSISTENT。显式自然键 Live boundary 只允许后续连续首次 LIVE CLOSED；断线、缺口、旧候选、持久化失败与冲突不能推进。Readiness 由连接/恢复/质量/新鲜度/缺口/对账/边界合取派生，Market 不修改 Trading/Live 控制。

Observability：§14 十二项逻辑指标的名称、标签与更新点见附录 E；结构化日志保留安全业务上下文，未发现默认 raw Binance frame dump。无 Prometheus registry，exporter 为 NOT CONFIGURED，不声称暴露名。指标值不是数据库、恢复或 Readiness 权威。

## C3. 新鲜验证矩阵

成功命令：`JAVA_HOME=/usr/lib/jvm/java-25 PATH=/usr/lib/jvm/java-25/bin:$PATH ./mvnw verify`，日志 `/tmp/qsp-m2-exit-verify-approved.log`。Surefire **164/164**、Failsafe **55/55**，总计 219，失败 0、错误 0、跳过 0，**BUILD SUCCESS**。含 PostgreSQL 18.6 Testcontainers 空库 V001–V003、Flyway validate、jOOQ 逐文件生成一致性、Spring Modulith `ApplicationModules.verify()`。本次验证没有使用 H2、schema reset、Flyway repair 或真实 Binance。

| # | 必需检查 | 状态 | 当前证据 |
|---:|---|---|---|
| 1 | Spring Modulith architecture | PASS | `ModularityTest` 6 |
| 2 | PostgreSQL 零起点迁移 | PASS | `MarketKlineSchemaIT` 4，PG 18.6 |
| 3 | Flyway validate | PASS | 当前日志 V001–V003 validated |
| 4 | jOOQ generation/verification | PASS | `JooqGenerationIT` 1，逐文件比对 |
| 5 | Repository/concurrency | PASS | `MarketKlineRepositoryIT` 16 |
| 6 | Kline transition | PASS | `KlineStateTest`、RepositoryIT |
| 7 | atomic first close | PASS | RepositoryIT、ProcessorIT |
| 8 | mock Binance REST | PASS | `BinanceRestHistoryGatewayTest` 11 |
| 9 | mock Binance WS | PASS | `BinanceWebSocketMarketStreamGatewayTest` 6 |
| 10 | reconnect/resubscribe | PASS | `BinanceReconnectTest` 9、`ReconnectBackoffTest` 2 |
| 11 | Processor | PASS | `ProcessMarketKlineUseCaseTest` 9、IT 4 |
| 12 | event commit/rollback | PASS | `KlineClosedEventPublicationIT` 6 |
| 13 | consumer failure | PASS | EventPublicationIT 失败监听器与未完成登记 |
| 14 | Gap detector | PASS | `MarketGapDetectorTest` 9 |
| 15 | Freshness | PASS | `MarketFreshnessEvaluatorTest` 9 |
| 16 | recovery pagination | PASS | `MarketRecoveryCoordinatorTest` 19、IT 11 |
| 17 | recovery retry | PASS | CoordinatorTest 暂态/永久分类与上限 |
| 18 | recovery restart/idempotency | PASS | CoordinatorIT 重启/重复页 |
| 19 | REST/WS race window | PASS | CoordinatorIT stream-first/重叠 |
| 20 | reconciliation/conflict | PASS | `MarketReconcilerTest` 5、CoordinatorIT |
| 21 | Live boundary | PASS | CoordinatorIT 边界/连续推进 |
| 22 | LiveClosedEventGate | PASS | ProcessorIT/CoordinatorIT，过期 exact-next 不放行 |
| 23 | Readiness matrix | PASS | `MarketReadinessEvaluatorTest` 10 |
| 24 | status/read API | PASS | `MarketReadControllerTest` 4、ReadApiIT 2 |
| 25 | GET no side effect | PASS | Controller 依赖 ArchUnit、状态服务读写计数/运行态、HTTP IT 行数 |
| 26 | Decimal String JSON | PASS | `DecimalRepresentationTest`、ReadApiIT |
| 27 | Instant JSON | PASS | `TimeFoundationTest`、ReadApiIT |
| 28 | cursor/bounded history | PASS | RepositoryIT、ReadApiIT |
| 29 | Market observability semantics | PASS | 附录 E 十二项与测试 |
| 30 | Metric failure isolation | PASS | Processor、Recovery、WS、REST、Readiness、Repository/Event 故障注入；附录 D |
| 31 | architecture/module boundary | PASS | `LayerArchitectureTest` 3、ModularityTest 6 |
| 32 | M0 regression | PASS | backend baseline/build identity/context 测试 |
| 33 | M1 regression | PASS | Time/Decimal/API/IdempotencyIT 10、PG/jOOQ |

## D3. 指标故障隔离硬复核

B02 历史盘点为 49 个指标操作语法点（先前 4 已隔离、45 未隔离）。当前生产 Market 源码中有 **46 个** `MarketMetricRecorder.increment/register/timed/recordDuration` 调用点，因原 `Timer.Sample` start/stop 等操作合并，不能把 46 误报为历史 49。八个业务类逐组重新核对：Processor 13、Supervisor 6、LiveRuntimeState 1、RecoveryCoordinator 1、REST 5、WS 13、jOOQ Repository 5、ReadMetrics 2；46/46 经窄边界隔离，直接不经包装的业务路径指标操作 0，不确定 0。Recorder 内部 1 处 counter lookup+increment、1 处 timer lookup+record 在 `try/catch RuntimeException` 内；Gauge 与预注册 timer lambda 只包含仪表操作，交给 `register` 隔离。`timed` 的业务 Supplier 在 `try` 内独立执行，`finally` 只安全记录计时，原业务异常保留。

| 路径 | 故障注入与结果 |
|---|---|
| Processor/Persistence | received 故障不丢有效 Kline；processed/duplicate/closed/conflict/timer 故障不改处理分类或首次关闭；Repository timer 注册/记录故障不回滚有效事实、不将成功变 `PERSISTENCE_FAILED`；持久化自身失败且指标失败时，原持久化 cause 仍是权威。`ProcessMarketKlineUseCaseTest`、`MarketKlineRepositoryIT`。 |
| Event | 指标故障下提交 CLOSED 仍投递、回滚无正式事件、重复/冲突无第二事件，RECOVERY 无新鲜 Live 事件；指标异常不被误判成事件失败。`KlineClosedEventPublicationIT`、ProcessorIT。 |
| Recovery/Gap | run/failure/gap 指标失败不改单飞接受、重试策略、终态、缺口与恢复动作，finally 清除单飞标记；不会反转成功/失败。`MarketRecoveryCoordinatorTest`。 |
| WS | gauge/state/reconnect 指标失败不改连接、调度与代次，不能阻止或多造重连，也不能让旧代次回调获胜。`BinanceReconnectTest`、RuntimeConfigurationTest。 |
| Readiness/Read/REST | readiness 与 age gauge 注册失败不改评估/HTTP，纯读不启动恢复；REST 请求、失败与 latency 指标错误不改网关结果或掩盖 provider 异常。`MarketReadinessEvaluatorTest`、`MarketReadMetricsTest`、REST mock、ReadApiIT。 |

源码扫描无指标重试循环、指标用 Thread.sleep、持久指标 outbox、指标数据库权威或全局 static MeterRegistry。`MarketMetricRecorder` 的静态去重告警集合只记固定指标名+操作，不是 registry/业务权威；不记录异常消息。无新增/改变的指标名与标签，metric label 无 openTime、KlineKey、recoveryRunId、correlationId、eventId、exception message。

## E3. §14 全部逻辑指标清单

当前 Micrometer 实现与 `docs/backend/MARKET-OBSERVABILITY.md` 一致。每项经 `MarketMetricRecorder` 隔离；Prometheus exporter **NOT CONFIGURED**。自动证据中的行为测试与指标语义测试各按其实际范围解读。

| §14 逻辑指标 | Micrometer 名 | 类型 | 标签 | 更新点／语义 | 自动证据 | 隔离机制 | 状态 |
|---|---|---|---|---|---|---|---|
| `market_ws_connection_state` | `qsp.market.ws.connection.state` | 五态 one-hot Gauge | `symbol,interval,state` | Supervisor 已接受的 `MarketConnectionState`；每订阅五个固定 state，仅当前态为 1，运行时停止后按 `stopped` 事实观测为 DISCONNECTED，不改写业务状态 | `BinanceMarketRuntimeConfigurationTest` | `MarketMetricRecorder` | PASS |
| `market_ws_reconnect_total` | `qsp.market.binance.websocket.reconnect_attempts` | Counter | 无 | WebSocket 同一逻辑订阅开始一次重连尝试 | `BinanceReconnectTest`（行为） | `MarketMetricRecorder` | PASS |
| `market_kline_received_total` | `qsp.market.kline.received` | Counter | `symbol,interval` | 有效 `MarketKlineEnvelope` 进入 `ProcessMarketKlineUseCase` 一次即加一；重复及持久化失败仍计入，映射失败的原始帧不计入 | `ProcessMarketKlineUseCaseTest`, `BinanceWebSocketMarketStreamGatewayTest` | `MarketMetricRecorder` | PASS |
| `market_kline_processed_total` | `qsp.market.kline.processed` | Counter | `policy,action` | 持久化结果映射为处理结果后加一 | `ProcessMarketKlineUseCaseTest` | `MarketMetricRecorder` | PASS |
| `market_kline_duplicate_total` | `qsp.market.kline.duplicates` | Counter | 无 | 写入结果为 `DUPLICATE_OPEN/CLOSED` | `ProcessMarketKlineUseCaseTest`（行为） | `MarketMetricRecorder` | PASS |
| `market_kline_closed_transition_total` | `qsp.market.kline.closed` | Counter | 无 | `INSERTED_CLOSED/CLOSED_OPEN` 首次关闭结果 | `ProcessMarketKlineUseCaseTest`（行为） | `MarketMetricRecorder` | PASS |
| `market_kline_conflict_total` | `qsp.market.kline.conflicts` | Counter | 无 | `CLOSED_CONFLICT` 写入结果 | `ProcessMarketKlineUseCaseTest` | `MarketMetricRecorder` | PASS |
| `market_gap_detected_total` | `qsp.market.gap.detected` | Counter | `symbol,interval` | 每次权威运行态恢复检查产生非空 `missingRanges` 加一；Live 连续性越过预期下一根时另加一。按检测事件计，不按缺失 candle 数计。只读 Status 不调用这些更新点 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | `MarketMetricRecorder` | PASS |
| `market_recovery_run_total` | `qsp.market.recovery.run` | Counter | `symbol,interval` | 同订阅单飞标记成功取得后每次运行加一；`ALREADY_RUNNING`、页、重试均不加 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | `MarketMetricRecorder` | PASS |
| `market_recovery_failure_total` | `qsp.market.recovery.failure` | Counter | `symbol,interval` | 同一运行的最终结果不为 `READY/RECONCILING` 时加一；超时、重试耗尽、页数上限、未解决缺口、对账失败均只记一次；暂态失败后成功不计 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` | `MarketMetricRecorder` | PASS |
| `market_readiness_state` | `market_readiness_state` | Gauge | `symbol,interval` | 查询当前状态，READY 为 1，其余为 0 | `MarketReadMetricsTest` | `MarketMetricRecorder` | PASS |
| `market_data_age_seconds` | `market_data_age_seconds` | Gauge | `symbol,interval` | 当前检查时间距最新 CLOSED 关闭时间的非负秒数；无 CLOSED 为 NaN | `MarketReadMetricsTest` | `MarketMetricRecorder` | PASS |


## F3. QSP-15E REQ-001..REQ-040 矩阵

逐项按当前 HEAD、上述新鲜 `verify` 和源码复核；每行保留实现证据、测试证据、责任批次。40 COVERED，0 MISSING/INDETERMINATE/NOT RUN。

| REQ | 实现证据 | 测试/验证证据 | 责任批次 | 状态 |
| --- | --- | --- | --- | --- |
| 001 | domain/api 与 Binance internal 分隔 | LayerArchitectureTest | W01/W03 | COVERED |
| 002 | KlineKey、natural UK | KlineKeyTest、SchemaIT | W01/W02 | COVERED |
| 003 | KlineState OPEN/CLOSED | KlineStateTest、RepositoryIT | W01/W02 | COVERED |
| 004 | MarketSnapshot CLOSED、Gate | MarketSnapshotTest、CoordinatorIT | W01/W07 | COVERED |
| 005 | BigDecimal、NUMERIC | SchemaIT、RepositoryIT、HTTP IT | W01/W02/W08 | COVERED |
| 006 | Instant 与 QspClock | TimeFoundationTest、FreshnessTest | W01/W06 | COVERED |
| 007 | Postgres Repository；无 Market Redis | SchemaIT、RepositoryIT、依赖扫描 | W02 | COVERED |
| 008 | V003 natural UK | SchemaIT | W02-B01 | COVERED |
| 009 | 同键 OPEN 更新 | RepositoryIT | W02-B02 | COVERED |
| 010 | 行锁/首次关闭结果 | RepositoryIT 并发 | W02-B02 | COVERED |
| 011 | CLOSED terminal | RepositoryIT 竞态 | W02-B02 | COVERED |
| 012 | CLOSED conflict outcome | RepositoryIT、ReconcilerTest | W02/W07 | COVERED |
| 013 | 事务事件/Registry | EventPublicationIT commit/rollback | W05-B02 | COVERED |
| 014 | at-least-once 合同 | EventPublicationIT consumer failure | W05-B02 | COVERED |
| 015 | RECOVERY/IMPORT 无 Live 事件 | ProcessorIT、CoordinatorIT | W05/W07 | COVERED |
| 016 | connection/readiness 分离 | ReadinessTest、HTTP IT | W01/W08 | COVERED |
| 017 | public gateway 无 secret | PropertiesTest、源码扫描 | W03 | COVERED |
| 018 | WS primary，REST history port | Gateway mock 与 RuntimeIT | W03/W04/W07 | COVERED |
| 019 | 共享 translator，显式拒绝 | MapperTest、PropertiesTest | W03-B01 | COVERED |
| 020 | mock 本地 REST/WS | Gateway mock tests、CI workflow | W03/W04 | COVERED |
| 021 | logical subscription/代次 | ReconnectTest | W04-B02 | COVERED |
| 022 | reconnect 后恢复/对账 | CoordinatorIT | W07-B02 | COVERED |
| 023 | CLOSED-only Gap | GapDetectorTest | W06-B01 | COVERED |
| 024 | MissingRange 合并 | GapDetectorTest 大缺口 | W06-B01 | COVERED |
| 025 | QspClock + grace | FreshnessEvaluatorTest | W06-B02 | COVERED |
| 026 | WS/REST race 处理 | CoordinatorIT race cases | W07-B02 | COVERED |
| 027 | 自然键重入/重启收敛 | CoordinatorTest/IT | W07-B01 | COVERED |
| 028 | 页数/lookback/timeout | CoordinatorTest、PropertiesTest | W07-B01 | COVERED |
| 029 | ProcessMarketKlineUseCase RECOVERY | CoordinatorTest/IT、源码 | W07-B01 | COVERED |
| 030 | overlap Reconciler | ReconcilerTest、CoordinatorIT | W07-B02 | COVERED |
| 031 | KlineKey Live boundary | CoordinatorIT boundary cases | W07-B02 | COVERED |
| 032 | ReadinessEvaluator 合取 | ReadinessTest | W08-B01 | COVERED |
| 033 | 初始 NOT_READY | ReadinessTest、ReadApiIT | W08-B01/B02 | COVERED |
| 034 | Market 无 Trading 依赖 | LayerArchitectureTest、源码扫描 | W08-B01 | COVERED |
| 035 | GET query/status 只读 | Controller/HTTP IT、LayerArchitectureTest | W08-B02 | COVERED |
| 036 | `market.api` public contract | ModularityTest、LayerArchitectureTest | W01/W08 | COVERED |
| 037 | 有界 executor/retry/queue | CoordinatorTest、ReconnectTest、源码 | W04/W07 | COVERED |
| 038 | 仅 Market 实现 | 源码/build/config 禁用组件扫描 | M2 | COVERED |
| 039 | PG/Mock/Recovery/Readiness/Event | 附录 C，164+55 PASS | M2-EXIT | COVERED |
| 040 | Human acceptance gate | 本次报告/WORK-QUEUE 为 READY_FOR_REVIEW | M2-EXIT | COVERED |


## G3. Final Acceptance 1..85 矩阵

逐项按 QSP-15E §26 审计：85 PASS、0 FAIL/NOT RUN/INDETERMINATE；#79 绑定当前 HEAD 的新鲜运行，#80 如实标注先前环境失败并成功重跑，#82 指本次实施跟踪同步，#83 无静默 Q0 延期，#84 仅 READY_FOR_REVIEW。

| # | 状态 | 简短证据 | # | 状态 | 简短证据 |
| ---: | --- | --- | ---: | --- | --- |
| 1 | PASS | LayerArchitectureTest | 2 | PASS | KlineKeyTest |
| 3 | PASS | KlineStateTest | 4 | PASS | RepositoryIT |
| 5 | PASS | MarketSnapshotTest/Gate | 6 | PASS | SchemaIT/RepositoryIT |
| 7 | PASS | Domain/SchemaIT | 8 | PASS | RepositoryIT |
| 9 | PASS | 无 Market Redis | 10 | PASS | V003/SchemaIT |
| 11 | PASS | RepositoryIT | 12 | PASS | RepositoryIT |
| 13 | PASS | RepositoryIT | 14 | PASS | RepositoryIT |
| 15 | PASS | RepositoryIT | 16 | PASS | RepositoryIT |
| 17 | PASS | RepositoryIT 并发 | 18 | PASS | LayerArchitectureTest |
| 19 | PASS | RepositoryIT 分页 | 20 | PASS | 查询源码/IT |
| 21 | PASS | PropertiesTest/源码 | 22 | PASS | MapperTest |
| 23 | PASS | 独立 DTO 源码 | 24 | PASS | MapperTest |
| 25 | PASS | MapperTest | 26 | PASS | Runtime/WS mock |
| 27 | PASS | History port/源码 | 28 | PASS | 本地 mock 套件 |
| 29 | PASS | ReconnectTest | 30 | PASS | ReconnectTest |
| 31 | PASS | ReadinessTest | 32 | PASS | ProcessorIT |
| 33 | PASS | CoordinatorTest/源码 | 34 | PASS | ProcessorTest |
| 35 | PASS | ProcessorIT | 36 | PASS | EventPublicationIT |
| 37 | PASS | EventPublicationIT | 38 | PASS | EventPublicationIT |
| 39 | PASS | GapDetectorTest | 40 | PASS | GapDetectorTest |
| 41 | PASS | GapDetectorTest | 42 | PASS | FreshnessTest |
| 43 | PASS | FreshnessTest | 44 | PASS | Properties/FreshnessTest |
| 45 | PASS | ReadinessTest/ReadApiIT | 46 | PASS | CoordinatorTest |
| 47 | PASS | CoordinatorIT | 48 | PASS | CoordinatorIT |
| 49 | PASS | Supervisor 有界队列 | 50 | PASS | ReconcilerTest |
| 51 | PASS | ReconcilerTest | 52 | PASS | CoordinatorIT |
| 53 | PASS | CoordinatorIT | 54 | PASS | ReadinessTest |
| 55 | PASS | ReadinessTest | 56 | PASS | LayerArchitectureTest |
| 57 | PASS | ReadApiIT | 58 | PASS | Controller/HTTP IT |
| 59 | PASS | Controller 依赖/ArchUnit | 60 | PASS | Controller 依赖/HTTP IT |
| 61 | PASS | `market.api`/Modulith | 62 | PASS | Coordinator/WS/源码 |
| 63 | PASS | JDK HttpClient 标准 TLS/源码 | 64 | PASS | PropertiesTest |
| 65 | PASS | 缺失范围显式/源码 | 66 | PASS | ReconcilerTest |
| 67 | PASS | 禁用组件扫描 | 68 | PASS | 禁用组件扫描 |
| 69 | PASS | 禁用组件扫描 | 70 | PASS | 禁用组件扫描 |
| 71 | PASS | 禁用组件扫描 | 72 | PASS | ModularityTest |
| 73 | PASS | RepositoryIT 并发 | 74 | PASS | REST/WS mock |
| 75 | PASS | CoordinatorTest/IT | 76 | PASS | EventPublicationIT |
| 77 | PASS | ReadinessTest | 78 | PASS | M0/M1 suites |
| 79 | PASS | 本次 `./mvnw verify` | 80 | PASS | Java 8 与沙箱失败已分类并成功重跑 |
| 81 | PASS | 附录 C 逐项登记 | 82 | PASS | 本次实施文档同步 |
| 83 | PASS | B02 隔离与新鲜故障注入验证，无静默 Q0 延期 | 84 | PASS | 未宣告 ACCEPTED |
| 85 | PASS | M3 仅推荐 |  |  |  |


## H3. QSP-15E §24 拒绝条件矩阵

25 项逐项复核：25 ABSENT、0 PRESENT/INDETERMINATE。之前两次 Exit 的额外 §14 阻断已由独立 Rework 解决；本表不抹去历史结论。

| # | 拒绝条件（缩写） | 是否存在 | 证据 |
| ---: | --- | --- | --- |
| 1 | Binance DTO 泄漏 | ABSENT | ArchUnit/包扫描 |
| 2 | UUID-only 身份 | ABSENT | KlineKey/V003 |
| 3 | 第二 IN_PROGRESS enum | ABSENT | KlineState/扫描 |
| 4 | OPEN 正式输入 | ABSENT | MarketSnapshot/Gate |
| 5 | CLOSED→OPEN | ABSENT | RepositoryIT |
| 6 | double/float 财务事实 | ABSENT | domain/API 扫描/SchemaIT |
| 7 | 无 natural unique | ABSENT | V003/SchemaIT |
| 8 | 重复行可能 | ABSENT | RepositoryIT 并发 |
| 9 | CLOSED 冲突静默覆盖 | ABSENT | RepositoryIT/ReconcilerTest |
| 10 | 多个首次关闭赢家 | ABSENT | RepositoryIT 并发 |
| 11 | public Market 要交易密钥 | ABSENT | PropertiesTest/源码 |
| 12 | 普通测试真实 Binance | ABSENT | 本地 mock/CI |
| 13 | 不支持 interval 静默回退 | ABSENT | MapperTest |
| 14 | 重连重复订阅 | ABSENT | ReconnectTest |
| 15 | REST polling 代替实时 WS | ABSENT | Runtime/port/源码 |
| 16 | Recovery 绕过 Processor | ABSENT | CoordinatorTest/源码 |
| 17 | Market 调 Strategy/Trading | ABSENT | ArchUnit/源码扫描 |
| 18 | rollback 有已提交事件 | ABSENT | EventPublicationIT |
| 19 | Recovery 产生 Live 历史事件 | ABSENT | ProcessorIT/CoordinatorIT |
| 20 | CONNECTED 直接 READY | ABSENT | ReadinessTest |
| 21 | startup READY | ABSENT | ReadinessTest/ReadApiIT |
| 22 | gap/stale/conflict 仍 READY | ABSENT | ReadinessTest |
| 23 | REST/WS race 未解 | ABSENT | CoordinatorIT |
| 24 | 无界分页/缓冲 | ABSENT | CoordinatorTest/Supervisor |
| 25 | GET 触发恢复/Binance | ABSENT | Controller 依赖、ArchUnit/HTTP IT |


## I3. 安全、范围与禁止组件扫描

生产 Market domain/api 对 Binance DTO、jOOQ Record 与其他模块 internal 保持隔离，Spring Modulith 与 ArchUnit 通过。`unx/src/main/java`、配置、构建依赖扫描未见 trust-all、关闭 hostname verification、私有 user stream、Binance order/withdraw/transfer 客户端、交易密钥需求，也未引入 Indicator、Signal、Strategy Runtime、StrategyDecision、TradingIntent、TradeEligibility、Portfolio、Position、Order、Fill、PnL、Paper execution、Backtest engine、Live execution、AI provider、Kafka、TimescaleDB、ClickHouse 的 M2 实现。M1 空包骨架与文档引用不计为功能。测试只使用本地 REST/WS mock；未做独立恶意证书实验，标准 JDK TLS 由源码/配置核对。

## J3. TODO、风险与延期分类

`unx/src/main/java/com/qsp/market` 与 M2 实施说明无未登记 `TODO/FIXME/XXX` Q0。`KNOWN-DEVIATIONS` 为 none。`M2-EXIT-OBS-01/02` 已由 B01/B02 解决，前次阻断作为历史保留；`M2-BINANCE-REST-01` 的调用方确认关闭边界为 **ACCEPTED_BOUNDED_LIMITATION**，运行编排/未来调用方持续负责。`M2-EVENT-01` 的正式消费者 publication registry schema/init 为部署前置条件，消费者引入批次负责；本次无消费者。M1 遗留开放风险继续由各自后续批次治理，未作为 M2 Q0 静默延期。无当前 M2 Exit BLOCKER。

## K3. 已知限制

恢复 single-flight 为进程内、V1 单活：**ACCEPTED_BOUNDED_LIMITATION**，多实例部署设计时重审。Live boundary 仅运行态存储、重启经 PostgreSQL 恢复与对账重建：**ACCEPTED_BOUNDED_LIMITATION**。Cursor 跨请求不是全局 DB 快照：**ACCEPTED_BOUNDED_LIMITATION**，API 使用者按自然键向前分页。仅配置订阅激活：**ACCEPTED_BOUNDED_LIMITATION**，运行配置 owner。Governed CLOSED repair、retention/archive、多交易所：**FORMALLY_DEFERRED** 至后续正式里程碑。Prometheus registry 未配置：exporter 状态 **NOT CONFIGURED**，由未来运维/部署批次决定。M3 只建议 indicators、signals、strategy runtime、StrategyDecision，未在本批实现。

## L3. 环境失败与重跑

第一次 `./mvnw verify` 用 shell 默认 Java 8，在 Surefire fork 启动前 `UnsupportedClassVersionError`，0 测试执行，分类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m2-exit-verify.log`。第二次显式 Java 25 在受限沙箱执行，Surefire 164 中 1 failure、18 errors、0 skips：本地 REST/WS mock socket `Operation not permitted` 与 Mockito 自附加受阻；Failsafe 未执行，分类 ENVIRONMENT_FAILURE，日志 `/tmp/qsp-m2-exit-verify-java25.log`。第三次以获准当前用户权限、Java 25 同一 HEAD 重跑 `./mvnw verify`，164+55 全通过；不使用 sudo/root，不改变 Docker/TLS/主机安全设置，成功日志 `/tmp/qsp-m2-exit-verify-approved.log`。仅第三次成功结果算 PASS，前两次失败记录保留。

## M3. Exit 期间变更文件

只更新 `PROJECT_STATUS.md`、`docs/implementation/MILESTONE-PLAN.md`、`WORK-QUEUE.md`、`WORK-UNIT-LOG.md`、`RISK-REGISTER.md`、`M2-COMPLETION-REPORT.md` 的实施跟踪与审查证据。无生产/测试源码、迁移、生成 jOOQ、配置行为、依赖、Endpoint、正式 `docs/QSP-*.md` 变更。本批不提交。

## N3. Git status / diff-check

入口干净且 `HEAD=origin/main=c3245a86d2a2be42bf926b652275601f50e273a3`。收尾执行 `git status`、`git diff --check`、`git diff --name-only`、`git diff`，结果以本批最终复查为准；文档未提交待 Human Review。M2-EXIT-B01 = COMPLETED_READY_FOR_REVIEW；M2 = READY_FOR_REVIEW；M2 = NOT ACCEPTED；M3 = NOT_STARTED。

# Human Milestone Review — 正式接受记录

Human Milestone Review **PASS**。正式决定：`M2-EXIT-B01 = ACCEPTED`，`M2 = ACCEPTED`，`M3 = NOT_STARTED`。接受对象是源码修订 `c3245a86d2a2be42bf926b652275601f50e273a3`（`c3245a8`）；审查后跟踪入口 HEAD `1a6969b` 是纯文档提交，不改变受审源码身份。本段为审后决定，不回写 Attempt 1/2/3 的当时结论。

| 顺序 | 阶段 | 当时结论 |
|---:|---|---|
| 1 | Exit Attempt 1（`0246fd9`） | REWORK_REQUIRED；§14 指标缺口 |
| 2 | M2-REWORK-B01（`3a1e4a5`） | Human ACCEPTED；指标补齐 |
| 3 | Exit Attempt 2（`3a1e4a5`） | REWORK_REQUIRED；指标故障隔离缺口 |
| 4 | M2-REWORK-B02（`c3245a8`） | Human ACCEPTED；故障隔离 |
| 5 | Exit Attempt 3（`c3245a8`） | COMPLETED_READY_FOR_REVIEW；新鲜验证与完整矩阵通过 |
| 6 | Human Milestone Review（受审源码 `c3245a8`） | PASS；M2-EXIT-B01 和 M2 正式 ACCEPTED |

当前 M2 退出阻断：无。Attempt 3 的 164/164 Surefire、55/55 Failsafe、40 项需求、85 项验收、25 项拒绝条件证据及环境失败历史保持不变。进程内恢复单飞、运行态 Live boundary、非快照 cursor、正式消费者 publication registry 部署前置、仅配置订阅、未配置 Prometheus registry，以及 governed CLOSED repair、retention/archive、多交易所的后续责任均保持原记录。下一里程碑可建议 M3 — Deterministic Strategy Runtime；本次未启动，状态仍 `NOT_STARTED`。
