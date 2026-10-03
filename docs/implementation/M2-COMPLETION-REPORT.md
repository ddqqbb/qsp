# M2 Completion Report — Exit Attempt 1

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
