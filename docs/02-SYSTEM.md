# QSP V4｜系统设计

> P03-MIG-5 正式目录及共同设计定向合入已编制；原P01/P02 HUMAN_PASS仅对应各自已批准基线；P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`，Codex最终定点复核PASS、ChatGPT实际交叉复核PASS，见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)。原批次题注、自检及待认可说明为历史记录；全部工程NOT_EXECUTED，V4整体开发设计已获Human正式验收HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)，实际停点见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

> 原 P01 共同基础 HUMAN_PASS 历史保留；本次 R01～R10 共同系统合同定向更新已获 Human 验收 `HUMAN_PASS`，独立审核及收口记录见 [README](00-README.md#current-work)。P02 正式迁移 [Market](modules/market/README.md) 与 [Strategy](modules/strategy/README.md) 已按 Human 认可的技术设计标准迁入正式目录，Codex独立审核PASS_WITH_NOTES、三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS；P03 Account、Portfolio、Trading已按同一标准迁入正式模块；P04 Backtest/Shadow、P04-A01及既有M/P/S/T适用接缝已正式联合迁移，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)。本次补充共同技术表达及导航，不重新选择 P01 已验收业务/安全合同。本文件定义系统级合同，不预设全部 Java 类、SQL 或前端组件。现行owner主定义见[联合导航](01-INDEX.md#joint-contract-navigation)；P05设计阶段已获Human正式验收HUMAN_PASS，P05 CLOSED，见[P05正式验收记录](06-WORKFLOW.md#p05-human-pass)；P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持；F01/F02/F03设计层闭合，B01条件满足，18行现行必要设计覆盖COMPLETE，最终组合独立技术审核PASS_WITH_NOTES；P06 HUMAN_PASS、CLOSED，V4整体开发设计HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)；全部工程NOT_EXECUTED。原临时决议按原条件获准移除，现行主定义及原技术责任不变，见[WORKFLOW收口记录](06-WORKFLOW.md#p05-close)。全部技术待验保持，设计验收不代表工程或真实账户验证通过。

[返回总目录](01-INDEX.md)

| 系统技术专题 | 主定义 |
| --- | --- |
| 架构与技术栈 | [系统概览](#system-overview) · [模块边界](#module-boundaries) |
| 运行及共同资格 | [生命周期](#lifecycle) · [REAL](#real-lifecycle) |
| 并发及未知 | [资源全序](#coordination) · [原操作核查](#operation-recovery) |
| API / SSE / 页面 | [HTTP](#http-contract) · [SSE](#sse-contract) · [工作窗口](#workspaces) |
| 安全、恢复及资源 | [本机安全](#security) · [恢复](#recovery) · [留存](#retention) · [资源](#resources) |

详细接口在所属模块功能章节；[Market](modules/market/README.md) · [Strategy](modules/strategy/README.md) · [数据库](03-DATABASE.md#table-design) · [开发与验收](04-DEVELOPMENT.md#acceptance)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="system-overview"></a>

## 1. 系统概览

QSP 在个人本机运行一个 Spring Boot 后端、一个本地 PostgreSQL 数据库和同源 Vue 界面。使用本人确认的单 Binance Spot 专属子账户及一套 API Key，支持多个独立 USDT 计价现货交易对的运行实例，复用七模块而非复制模块。真实账户只有一份实际资产；各 REAL 周期独立管理所属 USDT 与基础资产，公共 BNB 仅作账户手续费储备。Backtest、Shadow 每运行使用独立虚拟 USDT/基础资产，不使用公共或虚拟 BNB，不访问真实私有账户。

创建/选择交易对时本人手动填写基础资产代码，后端规范化并核准确 symbol、baseAsset、USDT quoteAsset 及实际适用 Spot 资格和规则；不支持 BNB/USDT 策略交易、杠杆、合约、非 USDT、自动选币、币种注册管理、交易对搜索/白名单或全市场行情监控。按实际提交及使用需求核验，不在每次键入时请求交易所。固定运行不可换币；下架、暂停或规则变化限制实际受影响的新动作，保留原事实，不自动删除、换币、清仓或划转。仅 15m/1s 行情，不新增跨币种组合策略或自动资金调度。

```mermaid
flowchart LR
    HOME["公共首页 / Account"] --> APP["单 Spring Boot / 七业务模块"]
    W1["交易对 A 工作窗口"] --> APP
    W2["交易对 B 工作窗口"] --> APP
    APP --> DB[("单 PostgreSQL：各运行及公共事实")]
    PUB["Binance 公开行情：按需共享"] --> APP
    APP <-->|仅获准 REAL 私有读写| EX["单专属 Spot 子账户"]
```

图中交易对仅示意，不限定币种数量；工作窗口不是独立程序。公共账户及来源预算共享，运行状态隔离。模拟不走图中的私有读写路径。

不建设微服务、分布式交易系统、多人组织权限、通用消息平台、Redis、独立模拟资金账本或每币种线程池/数据库。可重建行情和展示状态使用有界 Java 进程内机制。

### 技术方向

| 技术 | 用途 |
| --- | --- |
| Java 25、Spring Boot、Spring Modulith | 单体后端、模块公开边界 |
| Maven / Maven Wrapper | 可重复构建及依赖追溯 |
| PostgreSQL、Flyway、jOOQ | 持久事实、schema 迁移及类型化访问 |
| BigDecimal、NUMERIC、ExactRatio | 无损数值与精确经济派生，见 [数据语义](03-DATABASE.md#data-semantics) |
| Vue 3、TypeScript 严格模式、Vite、Node.js LTS | 前端及构建 |
| Vue Router、Pinia、Element Plus、ECharts | 页面、展示状态、组件及图表 |
| REST + SSE | 命令、权威查询及已有状态通知 |
| Actuator、必要 Micrometer | 本机健康与资源观测，不授交易许可 |
| JUnit、Spring Test、Modulith、ArchUnit、Testcontainers | 计算、模块架构、真实数据库及故障测试 |
| Vitest、Playwright、ESLint、Prettier | 前端测试、浏览器验收及静态质量 |

准确兼容版本、包管理器、锁文件、插件及 CI 命令由对应实施方案核实。旧工程版本不等于当前已验证组合。

### 目标工程结构

```text
qsp/
├── unm/                    # Vue 前端
├── unx/                    # 单 Spring Boot 应用
│   └── src/main/java/com/qsp/
│       ├── market/
│       ├── account/
│       ├── portfolio/
│       ├── strategy/
│       ├── trading/
│       ├── backtest/
│       ├── shadow/
│       ├── common/
│       └── infra/
├── docker/                 # 按需本地依赖及验证
├── scripts/                # 可重复构建与检查
├── docs/
├── AGENTS.md               # 未来按独立授权配置的可选代理入口；协作规则见 docs/00-README.md、06-WORKFLOW.md
└── README.md
```

目录是目标而非现有成果，不预建无用空包。生产前端优先由后端同源提供静态构建产物，不要求 Node/Vite 常驻或部署复杂容器平台。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="module-boundaries"></a>

## 2. 模块职责与依赖

| 模块 | 唯一业务权威 | 允许依赖的业务模块 |
| --- | --- | --- |
| Market | 按 symbol 原行情、内容、时间质量、价格证据及共享来源控制 | 无 |
| Account | 公共稳定账户身份、凭据/权限、外部观察、来源覆盖及核清 | 无 |
| Portfolio | 公共实际资产归属/授权、各运行资金、唯一预占、容量、份额成本、经济及 NAV | Account、Market |
| Strategy | 每交易对源策略库、独立应用快照、正式判断、机会、追踪及自动控制权威 | Portfolio、Market |
| Trading | 意图、原请求、真实发送、订单/Fill/费用及交付、共同模拟执行、遗留订单待办 | Strategy、Portfolio、Account、Market |
| Backtest | 单交易对数据集/任务、全程序历史槽、队列及结果编排 | Strategy、Trading 模拟接口、Portfolio、Market |
| Shadow | 每交易对单活动模拟周期、实时编排、适用控制协调及结果 | Strategy、Trading 模拟接口、Portfolio、Market |

依赖表表示 Java 允许的业务引用方向，不等同于数据流向。

- 模块间优先采用同进程少量类型化公开接口。可使用模块根 API 或明确导出的命名接口；Java public 不自动表示可以跨模块使用。模块私有实现、仓储、SQL、jOOQ 生成表及共享可变对象不得跨 owner 访问。
- common 只放稳定、确需复用且无业务权威的基础类型，不依赖业务包或 infra；infra 可依赖 common，负责技术接线、数据库/时钟/传输等低层能力，不导入任何业务类型（包括公开 API）。
- 根包仅启动与框架装配，不隐藏跨模块业务协调。业务专用 Binance 适配留在所属模块；纯业务计算不直接依赖 jOOQ、HTTP 客户端或持久化实现。
- Backtest 与 Shadow 不相互依赖、不接 Account 或真实出口。模拟共用 Portfolio 经济语义，不触发其 REAL Account 分支。
- Spring Modulith/ArchUnit 同时检查七业务模块、common/infra 职责及全部依赖；不能排除技术包造成盲区。禁止循环依赖和跨 owner 私表访问。详见 [工程验收](04-DEVELOPMENT.md#engineering-checks)。

### 协作方向

```mermaid
flowchart TD
    M["Market：合法输入"] --> S["Strategy：正式判断"]
    S --> T["Trading：订单及执行事实"]
    T --> P["Portfolio：一次经济应用"]
    A["Account：来源观察与核对"] --> T
    A -->|无 Fill 外部流| P
    T --> EX["Binance REAL 出口"]
    EX --> A
    BT["Backtest 历史编排"] --> SIM["Trading 模拟能力"]
    SH["Shadow 实时编排"] --> SIM
    SIM --> P
```

业务流不构成反向代码依赖。Trading 将原观察归并为自身事实，再转换为 Portfolio 自有应用命令；原应用回执及公开快照交 Account 核对。无 Fill 外部流由 Portfolio 通过 Account 公开来源/待交能力直接消费，提交后确认对应回执；Account 不回调 Portfolio、不反向改账。Trading 不承担通用资金划转协调。公共 Account 页面经各 owner 公开查询/命令作只读组合及受保护操作，不使 Account 后端反向调用 Trading/Portfolio；Portfolio 页面直接调用 Strategy 公开控制能力，不反向导入 Strategy。跨 owner 结束交接沿既有允许依赖方向、同库公开入口及共同事务组织，Portfolio 负责自身经济权威、Trading 负责原订单事实与遗留责任，Account 提供来源核清；具体编排由[TR-18～27](modules/trading/LIFECYCLE.md#tr-18)、[PF-39～45](modules/portfolio/LIFECYCLE.md#pf-39)及[StrategyRealLifecycleApi](modules/strategy/CONTROL.md#real-runtime-participation)承担，不另设协调模块或在 common/infra/根包隐藏业务。 S仅依赖P/M，ST-21/22混用解除经P参与及A前序，真实T编排绑定/解绑、E03及灾后见各原功能，禁止反向私表或第二owner。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="lifecycle"></a>

## 3. 运行隔离与共同生命周期

所有运行可变状态带 scope＝(purpose, businessRunId)，每个运行固定准确 symbol、baseAsset 及 USDT quoteAsset；REAL 另固定交易所、环境及稳定账户身份，与绑定/凭据修订分离。不同周期不复用 runId，不以 symbol、名称或时间替代运行身份。三用途可复用规则代码、合法兼容不可变输入，不共享资金、预占、容量、持仓、成本、订单、H、机会、指标连续状态、NAV、控制或恢复资格。公共账户资源按实际依赖共同保护。具体身份见 [DATABASE](03-DATABASE.md#data-semantics)。

| 用途 | 运行边界 |
| --- | --- |
| REAL | 每稳定账户、环境及 symbol 最多一个活动周期；初始化、待启动、运行/暂停/受限、结束交接中或结果未知均占资格；已可靠结束不占；有证才能接真实出口 |
| BACKTEST | 单任务单交易对，多交易对多任务可登记排队，全程序最多一个子运行推进历史；各子运行独立固定条件及资金，执行责任未知不得提前放槽 |
| SHADOW | 每 symbol 最多一个未可靠结束的模拟周期；初始化、待启动、运行/暂停/受限、结束中及结果未知均占同一资格；初始化与首次启动分开，不允许提前创建下一周期 |

同交易对 REAL、Shadow 可并行，不同交易对各自运行；Backtest 历史槽不阻断独立合法实时业务、查询或数据集获取。源策略按交易对归属不可变，同交易对三个用途共用，保存不应用；同币种内名称唯一，禁止跨币种复制、比较和应用。策略管理、公开行情、数据集、Backtest 与 Shadow 不要求活动 REAL、真实本金或私有凭据；账户接入也不要求先建运行。模拟不得解析真实凭据或调用真实私有读/发/撤接口。

<a id="real-lifecycle"></a>

### REAL 周期与公共账户

初始化与首次启动是独立确认操作。创建准确周期时原子取得该交易对活动资格、认领合法实际 USDT 本金、建立独立初始状态和固定依据，初始受管基础资产为零；不将旧持仓、原授权、旧 NAV/H、计数、控制或公共 BNB 重新认领。可信初始权益满足原正值条件才建立新净值锚。首次启动另核准确身份、当前控制、资金、行情、来源及执行保护。待启动属于活动周期；重复操作或未知查原键。

本人结束准确 REAL 周期时先可靠封闭新自动/人工交易、旧发送/计算/恢复及迟到写路径；有限核对当前可证资产、订单、成交、费用及估值，预览真实影响及未知并确认。不要求先清仓、撤单或完整远端核清；已越发送 H 的原责任不得抹掉。可靠结束须一致固定截止点、冻结交还前摘要、将全部剩余资产和未清责任交公共范围、释放该周期活动资格并保存回执；结束失败或未知不释放资格。公共 BNB 不参与交接；可靠结束后可独立初始化新周期，旧历史/待办不单独阻碍新周期，但共享影响无法区分时限制实际依赖动作。

旧订单由本人在 Binance 处理，QSP 只按需核对并确认完成，不新增遗留发撤改、批量执行或专属轮询；常规公共核对与最终执行资格仍核所有可能影响受管资产的外单、未知请求及来源，不限活动 symbol。结束后的已证非受管事实只处理当前公共影响，不重算冻结成绩；实际影响活动运行则按原正确性合同处理。未知归属不能按当前 symbol 或查不到本地订单猜成外单。历史清理与结束分开，清理失败不撤销已结束状态。完整资金、结束摘要及 E05 详细规则按 [R01](01-INDEX.md#joint-real)、[R10](01-INDEX.md#joint-real)，现见[Portfolio REAL周期](modules/portfolio/LIFECYCLE.md#pf-39)、[Trading REAL生命周期](modules/trading/LIFECYCLE.md#tr-18)及[遗留责任](modules/trading/LEGACY.md#tr-23)。

### 两类模拟的共同生命周期边界

Shadow 初始化可靠保存固定模拟条件、虚拟资金、初始应用快照及本 symbol 单活动资格，不产生正式轮/订单；本人另行首次启动，重核原条件并推进同一资格。正常结束可靠封闭新动作并收尾全部未结模拟订单/事实/费用，不强平；固定终态及回执后才释放资格。受损异常结束见 [分层恢复](#recovery)，不将未知抹掉或转交 REAL 遗留责任。Backtest 一次确认固定一个 symbol 的数据集/公共条件与各独立子运行配置，统一持久队列；可靠领取全程序历史槽，按历史时钟推进，取消/结束/未知依原执行责任封闭并保结果，不强平、不使用未来秒。两类模拟共用 Trading 唯一模拟模型及 Portfolio 独立经济（合法 1s、IOC 唯一目标/GTC 未来秒、close 代理、原限价、全成或零成、买费扣基础资产/卖费扣 USDT），不引入真实撮合、私有费率或 BNB。详细规则见[Backtest](modules/backtest/README.md#functions)、[Shadow](modules/shadow/README.md#functions)及[共同模拟](modules/trading/SIMULATION.md#tr-14)。BT无应用快照、方向开关、运行中资金及本人交易，固定历史from锚、单槽与可信检查点；正常截止保原GTC/余仓及真实IOC截止。SH初始S快照、可靠初始化anchor、独立START不改锚、实际实时F、P早序保护、重启三许可、正常全未结收尾及异常四条件保持。结束与P04-A01整体历史删除独立，实际资格与原子集合见[唯一DATABASE](03-DATABASE.md#p04-atomic-sets)。

### 共同运行控制

REAL 与 Shadow 按准确运行各自持有运行/暂停主控制、独立买入和卖出开关（新运行默认双开）。运行且方向关闭只禁止相应新自动动作，双关仍合法正式观察及适用 H；暂停禁止新正式评估和新行情 H 推进。保持必要行情、风险/经济观察、既成事实、旧订单合法处理及未清责任。不存在 STOP 模式、专属 ONLY_NEW 自动撤单、全局启动/暂停、全局买卖开关或批量结束。人工卖出、单张取消、原保护确证失效安全撤核与止损接管按自身独立准入；暂停不授予或取消独立合法人工许可，客观禁写始终有效。Backtest 固定条件不新增运行中买卖开关。详细控制与止损/止盈语义见 [R03](01-INDEX.md#joint-control)、[R05](01-INDEX.md#joint-stop-loss)、[R09](01-INDEX.md#joint-profit)。

### 一次正式判断到既成事实

| 边界 | 业务含义 |
| --- | --- |
| Candidate | 完整正式轮可靠提交后的候选，不是订单、不占容量 |
| T-ACCEPT | 唯一原意图/请求与资源预占可靠成立，尚不表示已发 |
| REAL Claim | 原调用取得唯一持久占位；提交未知或重启不能重领 |
| 发送 H | 固定原请求进入一次不可撤回的发送路径；此后可能已发，不证明受理 |
| 事实归并 | 实际订单、逐 Fill、费项和可靠更正进入原身份，并保存待交 |
| T-ECON | Portfolio 对原经济根可靠分量及差额完成一次经济应用 |
| Account 核清 | 准确身份、来源覆盖、事实、经济及当前依赖均证实；不自动解除其他保护 |

模拟使用正式轮、接纳及经济应用，但不生成真实 Claim/Permit/H，不核真实账户，接纳后由 Trading 共同模拟执行模型产生事实。N1 完整协议归 [Trading](modules/trading/EXECUTION.md#tr-08)，N2 归 [Portfolio](modules/portfolio/README.md#functions)，N3 归 [Account](modules/account/RECONCILIATION.md#ac-06)；P03已编制，真实工程及来源证据待验。模拟观察的精确规则归 Trading，Backtest/Shadow 各自编排时钟与控制。

正式轮固定完整应评估对象、一致实际输入及可信前态，锁外纯计算、最终当前性复核并一次短事务提交必要可信状态、关键行为、Candidate 及原轮身份/进度/恢复依据。凡实际产生 Candidate 保留该轮完整判断及实际依据；普通无动作轮不保存完整判断但仍可靠封闭原轮和必要状态。不能提前发布未证成功的候选或状态，不能让过期计算晚到覆盖。先旧仓后新买、轮初资金、每轮最多一项新逻辑买入、不消费轮中新回款、不在同轮退出新买份额保持。候选匹配 symbol/scope、控制代次、快照及目标事实；REAL/Shadow 最迟到下一计划评估点前有效，漏轮不延长；暂停、关闭对应方向、应用或相关保护可提前失效。Backtest 按历史时钟及可信检查点，不套现实墙钟 TTL。恢复许可不复活失效候选；已生效旧订单不因候选过期失效。

已接纳原订单的内容固定。H 前相关限制先生效则重核失败，仅在有证未交接且旧路径封闭时解除确定未用责任；H 先发生则后续策略、资金及控制改变保留原发送责任。R05 有效止损触发不是 Candidate 或发送许可，允许按其明确边界跨轮保留，接管撤核与新止损责任不重叠；全程序重启后原未完成自动触发失去发送资格。FIXED 只用目标 T，TRAILING 保留 A/F/D/r/H；止损固定 S 不套止盈门槛。完整经济与量价计算由相应 owner 后续展开。正常重启不新增自动发送或自动撤单。发送 H、Strategy 利润峰值 H、Portfolio H_nav 是不同概念。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="coordination"></a>

## 4. 共同资源顺序、可靠交接与未知恢复

### 当前资格

资格针对准确 scope/symbol/account、原动作及实际资源集合，引用控制/应用代次、Account 来源与影响头、Trading 事实/待交头、Portfolio 公共与运行资本/容量/经济头、适用 Market 价格/质量修订和到期。必要依赖变化或有未解影响即失效；无法缩小影响时保守限制相关范围，有证无关的事实仍可继续。禁止以单一 READY 代替实际许可合取。

### 公共资产与两层资金资格

Portfolio 统一拥有公共实际资产归属及各运行经济；不创建各币种钱包、第二账本或公共第二份订单预占。实际余额、所属现金、本金分类、留存盈利、待分类、未分配、可授权量与占用必须区分。初始/追加授权只认领真实有证可用来源，活动运行只能使用本轮可信可周转本金。跨运行本金调整经合法减少原运行本金、再明确授权另一运行两个独立操作，不借资金、不自动划转、缩 B 或复投。结束周期留存盈利、退出管理的旧持仓/旧卖单可信净回款仅可授权新周期初始化本金；已初始化待启动不属此例外。原本金可靠释放可依法授权活动或新周期，活动留存盈利不得绕道复投。外部真实流先公共核归属，未分配流不自动改变运行 NAV；超出可信未分配或归属不明则记录并限制实际依赖，不按比例分摊。详细资格与来源分类见 [R10](01-INDEX.md#joint-capital)及[Portfolio资金](modules/portfolio/CAPITAL.md#pf-05)。

T-ACCEPT 和实际真实发送前按各自边界复核运行资金/容量/经济与公共实际余额、来源、占用及费用支付能力。真实执行仍核准确交易对/filters、相关反向单、STP、遗留/外单的实际占用及来源；专属账户或不同 symbol 不单独证明互不影响。一笔原责任一份预占；真实 locked 与同一原责任占用按可证并集，不能双扣或漏扣独立负担。已知超预占实际事实照存，未知按可能范围保护。遗留订单的原占用随责任交接公共范围，不产生第二冻结。公共 BNB 首次可信账户基线纳入，区分 free/locked 和未清负担；原币实际费用仅应用一次，不因创建/结束/清理周期重复认领，不建逐单 BNB 硬预占或自动补币。BNB 不足本身不阻断有证普通收费路径；全部可信可达收费情景、可靠上界、混合费及支付能力仍须核。完整经济历史费等值不虚扣 USDT；运行实际资产 NAV 排除公共 BNB，独立资金流按原精确中性及零规模/非正保护，完整利润、现金盈利与 NAV 不混用。详细经济见 [R10](01-INDEX.md#joint-fees) 及 [独立 NAV](01-INDEX.md#joint-nav)及[Portfolio风险与NAV](modules/portfolio/RISK.md#pf-17)。无全局用户控制不取消共享客观保护。

### 资源全序

REAL 相关短操作按下列顺序获得必要资源：

```text
REAL_WRITE_INTERLOCK
  → 原操作排他
  → scope / control（实际P稳定活动资格键及必要S同键控制，P先S，跨键稳定顺序）
  → Account 来源 / 影响资源
  → Trading 原请求 / 事实资源
  → Portfolio 公共及运行资本资源
  → 实际 logicalBuy / share / application / flow 及 S 源/应用等末端资源（原实际全序）
```

公共与运行资本同层按稳定身份全序取得该动作必要集合；同一账户共享资源不按币种拆成独立保护门。停用、保护、确认、恢复、经济处理及发送路径都遵循此顺序，不逆序补锁、不持后序锁再取前序锁。所需集合变化先退出，再重新固定输入。 实际相关写者及成员变化受真实资源保护；锁空不证空，缺成员/原范围/前态退出重准备。P早序与资本分开，S早序不得提前锁源/快照，P资本不得提前锁末端flow；各公开Locked仅本次真实同库新RC有效。

REAL_WRITE_INTERLOCK 是全程序统一公平短互斥门，不是业务许可。网络、文件 I/O、分页和大计算在门外；数据库写锁不跨外部请求。Market 在门内只发布本模块不可变价格/质量证据头，不调用下游；动作最终核版本与时间有效性，即使无新消息也不能越过到期。真实发送与 limiter 短锁按门→limiter 单向排序。

模拟不取 REAL 门、不读 Account，按自身 scope 内原操作、控制、Trading、Portfolio 同向顺序满足等价本地原子性。

BT：原operation/业务原键 → 实际必要单历史槽短资源（队列/资格/实际比较成员及删除封闭） → task/run稳定顺序 → dataset真实引用头（文件门仅BT文件操作在DB外先取，持DB锁不等文件） → S scope/gate → T真实请求/事实 → P资本/影响 → 实际末端logicalBuy/share/application/flow/源等稳定全序。SH：原operation/round/原事实键 →（生命周期owner实际必要）symbol活动头/cycle → P早序scope guard → S scope/control → T真实请求/事实 → P资本/影响 → 实际末端。跨run集合每层按准确稳定身份全序，实际必要集合变化退出重备；P直接SH写同早序guard但不取无关S/T资源，不反查原生命周期owner。M短发布锁只核实际不可变头/捕获，不等DB或调用下游。无REAL门/Account。真实空键须实际排他；等待旧事务后另发新RC核原完整效果及真实成员，不能在等待锁的同一旧SQL快照读结果（LAB-07原保护）。外部IO/文件/长计算/用户确认/大分页在短锁外；有界读与最终锁内实际成员保护不同。删除准备锁不跨页面/确认。

实际两用途完整顺序及原原子集合见[唯一DATABASE](03-DATABASE.md#p04-atomic-sets)。Shadow生命周期外层仅本owner取本symbol稳定活动头；准确SHADOW scope各实际业务写在原操作排他后、S/T及资本前取得同一P早序scope保护，P直接操作使用同一保护不反查S/T/Shadow。真实P早序与P资本分开；M自有实时发布短保护只核实际头/捕获，不持锁等下游/数据库，REAL相关发布仍服从原REAL门；Shadow不取REAL门。真实同事务原效果、旧路径/未知及实际保护发布须证明，P/S窄投影不成为第二生命周期权威。无common业务协调服务。Portfolio 直接消费 Account 无 Fill 流时，在 Portfolio 私锁前固定/锁核 Account 证据，应用后释放锁再单独 ACK。

### 跨提交可靠交接

各 owner 只推进自身事实与影响头；同库事务经公开入口参与。源事实和待交必须可靠保存，通知丢失可扫描原待办。内存事件、日志、HTTP 成功、SSE 或运输 ACK 不证明经济应用。

Account T-PAGE 已存待交、Trading T-MERGE 已归并未应用、Portfolio 投影尚旧时，依赖旧头的资金、容量、风险和真实许可立即失效，不能出现两个 owner 均无 pending 的空窗。Trading 直收响应/私有流及 Account 回补均经 T-MERGE 同事务通过 Portfolio 公开入口登记其自有原根/修订待应用影响；登记失败，归并不提交。Portfolio 不需要反向查询 Trading 私表。原子提交集合见 [DATABASE](03-DATABASE.md#transactions)。 A固定DeliveryKey=(ObservationRef,sourceRevision,targetOwner)、T实际子范围接收及T固定经济交付原键分别；完整必要子范围及未解责任可靠承接才可对应ACK，不能以数量/最大号证完整。直接T事实E03不造A观察/ACK；无Fill责任效果沿真实责任键与P准确回执，不造第六经济根。J04真实实变/历史更正原影响可靠发布即限制旧H/旧Candidate，不能等待S新阶段或SSE；真实经济与S阶段可分原事务。

新投影/ACK 只证明准确消费的原修订；旧 ACK 不清新 pending，完成一个根不等于其他根已清。准确回执已证某修订全部应用时，不因运输 ACK 尚在途无条件冻结。唯有可证变化只是本笔预占时，才能用 ownReservationIncluded 派生新适用依据，不忽略其他事实变化。新源/价格保护先可靠生效则后到 T-ACCEPT/H 见新头；H 在先保原责任。外部响应尚未核验保存不能冒称已发布事实。

跨周期交接、遗留核对及清理同样按准确原根及已应用分量处理。Account 可靠新观察、Trading 归并、Portfolio 公共/运行经济影响的依赖修订均须及时失效，不能通过转为公共归属或删除明细重立经济根或丢来源授权。非订单公共差异沿原 Account/Portfolio；不虚造遗留订单。有关事务骨架见 [DATABASE](03-DATABASE.md#transactions)，具体来源覆盖见 [Account/SOURCE required-coverage](modules/account/SOURCE.md#required-coverage)、[Account/SOURCE coverage-algorithm](modules/account/SOURCE.md#coverage-algorithm)、[Account/SOURCE ac-05](modules/account/SOURCE.md#ac-05)；最小安全保留见 [Account/RECONCILIATION real-reconciliation-cleanup](modules/account/RECONCILIATION.md#real-reconciliation-cleanup)、[Portfolio/LIFECYCLE real-cleanup-p-retention](modules/portfolio/LIFECYCLE.md#real-cleanup-p-retention)、[Trading/LIFECYCLE real-cleanup-plan](modules/trading/LIFECYCLE.md#real-cleanup-plan)，实际验证仍待工程证据。

### 实际份额管理历史及经济后初绑（P06-F01）

保持原T-MERGE→T-ECON及经济ACK真实合同。T按原业务时刻取得S实际管理历史与T真实卖出接纳历史、P实际完整候选及归属前序；在同一T-ECON实际全序中核保护、成员、各头及覆盖，P决定实际归并/新建。不能由当前绑定、空epoch、终态或查无推历史否定；管理未证保实际资产及原待证影响，不猜归并/新建。原经济可靠创建新share先成立，S依据真实原买入/固定配置和创建身份独立短事务自动初绑；T现有持久经济交付承接初绑恢复，原准确经济ACK与该接续完成独立。P独立补证仍需新管理判断时保原影响及交付引用，由T原持久扫描接续，不反向依赖。只有可靠创建、真实初始绑定/必要阶段成立及实际原动作前提均已核，才允许依赖该状态的新Candidate/执行；真实已成事实继续，不由GET补建、不强制全局冻结。

REAL按原写门→原交付/应用或初绑稳定排他→原P稳定周期SHARE_HANDOFF早序→S scope/control→实际适用A/T及P资本→实际末端资源全序；BT按原slot/position/phase及S gate，SH按P早序guard/S control及原epoch/栅栏，均实际核合法原责任，不使用REAL账户或写门。S管理史及T实际卖出接纳所有相关写、生命周期/终结及安全清理按同一实际早序保护，最终保护贯穿对应可靠提交。集合变化退出重备；不持后序反取、无新锁序、独立许可不变。T-ECON先提交，初绑独立后续短事务；两者各自原键/未知/新RC及旧路径封闭，T接续知识非S权威。可靠终结后无新管理写，仍保原真实责任及依赖证据，不改变原E05、BT/SH异常四条件、检查点及安全删除。详见[TR-04](modules/trading/FACTS.md#share-handoff)、[ST-19](modules/strategy/CONTROL.md#share-management-evidence)、[ST-13](modules/strategy/APPLICATION.md#initial-share-binding)、[PF-03](modules/portfolio/ECONOMICS.md#share-allocation-work)。

<a id="operation-recovery"></a>

### 提交结果未知

同一逻辑键同内容复用原结果，异内容冲突，不用新 UUID、接收时间或进程号代替原身份。RESULT_UNKNOWN 是调用方不知道结果，不等于失败。

1. 先限制实际依赖范围，保留原操作、占用、待交及全部可能责任。
2. 取得与原写相同原操作和受影响资源的排他保护，等待旧事务结束，以新的 READ COMMITTED 视图核完整原结果。
3. 已可靠提交则返回原结果；锁不可得、数据库不可读或证据不齐继续待核。
4. 欲依据查无认定未生效，必须封闭全部旧迟到路径；普通 SELECT、旧快照、404、超时、心跳消失、页面刷新均不足。

实施约束（LAB-07，有限真实PG反例）：上述第2步须先实际取得原排他并等待旧事务结束，再发真正新的 READ COMMITTED 语句读取完整原结果及适用实际依赖；不得把等待锁和依赖等待后可见结果的读取合入同一旧语句快照。实际PG夹具中一条SQL等待原锁后查回执为0，下一条新RC语句为1。原空键排他须由实际唯一逻辑身份及可证排他机制保护；不存在的行不能仅凭 SELECT FOR UPDATE 宣称已锁定原键。

第4步的查无与封闭独立：持锁查无并释放锁不能阻止尚在事务外的旧执行者随后进入。复用已有持久执行代次/封闭字段及原同序资源保护时，各实际可写入口须在原排他内核其预先固定的原执行资格；禁止旧执行者以重新登记、重新领取或刷新token取得新代次。只有原合法授权、准确旧路径已封闭且封闭可靠成立才允许原键原内容合法续办；封闭自身COMMIT未知仍沿原身份核查，不据未知推进新资格。该组织不重建Claim/Permit，不拒收已成或迟到真实事实，不新增通用租约、恢复平台或操作账本。全部生产入口的栅栏、原注册/封闭自身未知及数据库故障组合仍待工程验证。

不能可靠保存新状态时拒绝依赖新增动作，继续处理独立已证事实。恢复不能重获真实 Claim/Permit，不能凭本地回滚撤销外部已发生订单。外部事实迟到仍归原根，不拒绝或覆盖历史。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="source-application-order"></a>

### 策略源及固定应用的资源组织

此处只将已确认源保存/永久删除与固定配置/应用竞争映射到原资源全序，不增加跨 owner 协调服务或新交易门。运行相关应用按既有 REAL 或模拟顺序取原操作、scope/control 及实际需要的 Account/Trading/Portfolio 公开影响资源，准确源配置、应用及份额资源放在末端实际业务资源集合内稳定排序；源-only 创建/保存/删除操作在原操作保护后只取必要源/名称资源，不持源锁再申请前序运行资源。多源固定（Backtest）按稳定源身份排序；原固定调用者在其同一事务内使用 Strategy 公开入口，源修改/删除与固定配置同一源身份竞争。预览不跨用户确认持锁，确认重新取得必要集合、重核实际版本；如果资源集合变化先释放再重取。不在短门内取行情、等待用户、大量计算或文件 I/O。详见 [应用](modules/strategy/APPLICATION.md#functions)、[源配置](modules/strategy/CONFIG.md#functions)。

```mermaid
sequenceDiagram
    participant C as 调用者
    participant O as 原 owner
    participant D as PostgreSQL
    C->>O: 原 operationId / 相同内容
    O->>D: 等原排他及实际资源，原事务结束
    O->>D: 新 READ COMMITTED 视图核原结果
    alt 可靠成功/拒绝
        D-->>O: 原可靠回执
        O-->>C: 原结果
    else 查无且旧路径可证封闭
        O->>D: 可靠封闭迟到路径
        O-->>C: 仅报告已证未生效
    else 未知
        O-->>C: RESULT_UNKNOWN，保持实际限制
    end
```

普通 GET 仅查询已知结果，不执行上图的业务写核查；原 owner 的合法有界核查/已授权操作恢复才走此流程。原操作查询 404 不表示封闭或未执行。

<a id="http"></a>

## 5. 时间、通用 HTTP 与页面行为

业务时钟、接收/核验、可知截止及提交时间独立；绝对时间、精度和区间见 [数据语义](03-DATABASE.md#data-semantics)。业务日固定 Asia/Shanghai。策略框架 15m，正式评估默认15s，REAL初始化可靠成立时固定间隔，Shadow初始化及Backtest任务确认固定各自计划；周期/任务内不可改，缺真实旧计划不填默认；普通展示5s；Market 图表按有效行情驱动 REST/SSE 增量，正常预期约 2s，不是固定轮询或实测延迟。必要 1s 输入由实际用途请求，模拟观察不额外推进正式轮。各运行正式轮不重叠。采用程序级共享有界调度、执行与连接资源，初始计划可合法错峰而不移动已固定计划；同轮仅复用实际兼容固定行情、算法参数/版本/起点/可信前态及实际经济/机会事实，不共享跨运行可变状态或许可。REAL/Shadow 不补做遗漏的正式轮，不依据停机或断线期间未实际观察的行情补造止损触发或离线 H；Shadow 不补未合法观察的停机或断线期间模拟成交。REAL 停机或断线期间实际发生的订单状态变化、Fill、费用等真实事实，仍按准确原身份及可靠来源回补，并依据实际归属及原根处理经济影响，不因此重发原请求或复活旧失效候选。Backtest 完整推进历史钟。

主运行控制、方向开关、未知责任、风险锁存、账户隔离和灾后禁写各自独立。保存策略不启动交易；预览不预占，应用不恢复，关页不停后台。人工操作确认绑定准确对象、量价、影响及修订；变化须重新预览确认，不沿旧确认自动缩量。合法自动运行不逐笔审批。

| 通用能力 | 必须行为 |
| --- | --- |
| GET / HEAD / SSE | 权威只读，不隐式触发正式轮、公开历史下载、私有抓取、核对重试、恢复写或业务命令；实际图表需求用独立受保护有界准备命令 |
| 业务变更 | 准入、原业务身份、适用修订、准确结果及未知查询；预览不表示已执行 |
| SSE | 通知已有状态；丢通知后重读 owner 权威快照并按身份/修订去重，慢客户端不阻塞正式处理 |
| 结果展示 | 分开明确业务拒绝、处理中、提交未知、读取失败及后端受限，不以显示状态代替许可 |
| 数值传输 | 无损十进制及必要精确依据，不从显示舍入或 JavaScript Number 反推正式结果 |

<a id="http-contract"></a>

### 共同 HTTP 设计合同

以下为 V4 统一设计级表示，保持原 [浏览器与会话](#security)、只读语义、精确数值及原操作保护。正式模块给出实际候选 Method/URL、字段、错误和调用时序；最终 Java/TS DTO/序列化实现可兼容细化，不再把重要接口语义推给编码阶段。七个owner的正式设计已完成并获Human整体设计验收；以实际功能合同为准，未定义接口不得擅造，设计接口不视作工程已实现。

| 类型/约定 | 传输及业务含义 |
| --- | --- |
| API 路径 | 同源 /api/{module}/...；交易对窗口路径显式 symbol，运行路径含 /runs/{purpose}/{businessRunId}；公共 Account 等真实非运行资源按自身身份，不强造 scope |
| Symbol | 规范化准确交易对字符串，服务端核实际归属；不能只信前端窗口或 URL |
| RunScope | {purpose:REAL/BACKTEST/SHADOW,businessRunId:Id}；symbol 独立且必须一致；不接受裸运行ID跨用途 |
| Id / Revision / Cursor | 无损不透明字符串；服务端按准确身份/修订比较；cursor 绑定查询条件、资源/范围与实际读修订，失效要求重读，不跨 scope |
| TimeUs / IntegerText | 十进制整数字符串（绝对 UTC Unix 微秒/无损整数）；Range={from:TimeUs,to:TimeUs} 半开，TimeInterval={earliest:TimeUs,latest:TimeUs,precision:原精度描述} 为可能发生边界，不伪造精度 |
| Decimal / ExactRatio | 无损十进制字符串；ExactRatio={num:IntegerText,den:IntegerText} 正分母约分；百分比输入明确人类百分数或原规范化单位，适用算法只转换一次；禁止 JS Number 回流 |
| Reason / Gap | Reason={code,message?,fieldPath?,affectedRange?,affectedPaths?,evidenceRef?,revision?}；Gap={from,to,reason}，实际缺口，不填0；避免泄漏无权对象/秘密 |
| Page<T> | {items:T[],nextCursor?,revision?}；通常 limit 默认/上限100（原资源初值，未实测）；Market 根批按模块1000位置特例；所有读取有界 |
| 空值与状态 | ? 表示按用途可空/省略，实际字段缺失必须给必要原因；unknown 与零/false/未发生区别；不擅用一个 READY 覆盖其他限制 |

正常成功查询直接返回该功能 DTO（列表用 Page）。命令结果采用 OperationView={operationId,symbol?,scope?,target,status,data?,reasons[],revision?,resultKnown}；模块表中 “OperationView + X” 表示 data:X，不重复设计第二封装。status 设计值 APPLIED/NO_CHANGE/REJECTED/PENDING/RESULT_UNKNOWN，前两者只在可靠生效/无变化确认后给出，REJECTED 仅已证未生效/明确拒绝，PENDING/RESULT_UNKNOWN 不表示失败或成功；resultKnown 在可靠确定原结果时 true，未定时 false。必要原内容、目标、预期修订和本人确认依据绑定原 operationId，原回执与业务提交一致；先核原可靠结果再检查后来已删除/已变化目标。同键异内容冲突。普通临时 Market/打印工作有自己的有界 requestId/workId 与工作状态，不借 OperationView 强制建立永久任务。 运行及源策略等原接口仍按实际用途必有symbol，运行类scope必有；公共非运行Account/Trading/Portfolio实际原操作以准确非运行target（真实账户/环境、原订单责任、安装/数据或其他实际授权身份）定位，不适用的symbol/scope省略，不造PUBLIC_ACCOUNT运行、伪symbol或未知UID。目标、原权限及规范原内容核同原键，原可靠历史效果与当前状态独立，原历史结果不因清理或变化改写。

| HTTP 结果 | 语义 / 调用方行为 |
| --- | --- |
| 200 | 已核正常读取，或已证 APPLIED/NO_CHANGE；原操作查询可返回真实已知拒绝/未知等状态 |
| 202 | 已明确处理中或结果待核（OperationView 显式状态），不能显示已成功或无责任 |
| 400 | 请求结构/类型/范围格式错误；不执行 |
| 401 / 403 | 会话缺失/失效或安全/权限拒绝；不触发业务写，恢复会话不重提未知 |
| 404 | 有权范围内当前对象/保留详情不可取得；仅表示查询结果，不证明原操作未生效 |
| 409 | 原键内容、当前修订/预览、对象竞争或准确身份冲突；重新读取/预览，未知查原键 |
| 422 | 合法结构但参数/联合业务约束/本次准入明确拒绝；原因精确到实际依赖 |
| 429 / 503 | 本地/实际来源或资源暂限、读取/存储不可用，提供可证 notBefore/原因；不能凭传输状态断言业务未生效 |
| 5xx/网络超时 | 调用方未知，按原操作或临时工作合同核查，禁止换键盲提交 |

错误体 {code,message?,reasons:Reason[],operationId?,outcome?:OperationView,notBefore?:TimeUs}；明确拒绝与未知独立。HTTP 成功不是业务许可；交易原请求另由其 owner 核。对于读到真实数据不完整，正常响应可携带 accurate availability/gaps/restrictions，而非统一 HTTP 错误。原源限制未知不编造期限。候选技术状态名称可在实施方案有证兼容调整，不得改变判定边界。

POST（含只读业务预览/校验）采用既有 JSON/精确 Host 与 Origin、有效 session、CSRF 保护；GET/HEAD/SSE 仍只读且按 P01 规则允许正常同源 Origin 缺失。预览仅固定影响依据，可采用有界临时引用或等价完整可验证摘要，确认必须重核原事实与版本，不生成持久草稿/额外资金授权；过期/丢失重新预览。UI 保最后可信状态、真实读取时间与未保存输入；错误和未知显示不同，不在用户刷新、SSE、重挂或会话重配时自动执行业务命令。

<a id="sse-contract"></a>

### 共同 SSE 及权威读取接缝

```mermaid
sequenceDiagram
    participant V as Vue
    participant O as owner
    V->>O: GET 权威视图
    O-->>V: actual revision + stream cursor
    V->>O: GET events(cursor)
    alt 有证接续
        O-->>V: 可靠已发布事实或有界展示增量
        V->>V: 校验 scope/symbol/修订及去重
    else gap/epoch 变化/慢客户端
        O-->>V: resetRequired 或断开
        V->>O: 有界重读权威视图
    end
```

SSE 事件线协议使用 event:<type>、id:<opaque cursor>、data:JSON，数据为 {symbol?,scope?,revision?,payload}；公共资源无运行身份，交易对/运行事件必须匹配其准确范围。eventId/cursor 包含发布 epoch 及实际流序/筛选范围，不能用其他 scope 的序号推断丢消息，不能将到达时间当业务先后；业务 revision 独立。REST为权威读取，SSE为变化提示及临时打印；简单有证接续或先建立通知接收边界再有界读取，读取中变化保待重读标记，较旧响应不得清除后到变化。GET 权威视图提供实际可接续 cursor（适用时），Last-Event-ID 或明确 cursor 只用于原范围重连。heartbeat/重连不改变业务 revision、价格年龄、会话授权或正式状态。resetRequired={reason,currentCursor?} 仅提示重读；不保证永久重放、逐条 ACK 或可靠消息日志；不为中间通知建立额外补偿，必要完成根/更正/质量仍须准确重读。Strategy历史列表采用普通动态keyset、默认100条，正常新增/删除不强制失效，允许一次浏览遗漏迟到记录、刷新重读，不承诺跨页固定快照或完整遍历；单页/详情真实性及范围保护不变。

事件类别及 payload 在所属模块定义：[Market](modules/market/CHART.md#mk-06)、[Strategy](modules/strategy/HISTORY.md#st-59)、[Portfolio PF-51](modules/portfolio/QUERY.md#pf-51)、[Trading TR-37](modules/trading/QUERY.md#tr-37)、[Account AC-21](modules/account/SOURCE.md#ac-21)。SSE 不创建数据准备、打印或运行需求；显式受保护命令管理实际临时需求，关页/会话失效仅释放临时展示资源。默认有界连接/队列，原每连接≤128条且≤256KiB 待验初值、全程序总资源保护保持。慢客户端可合并可替代中间显示更新；丢完成根、必要更正或实际权威修订须重读，不阻塞正式保存。普通读/重连共享原有界预算，禁止自动触发新业务操作。 P03五SSE（P/T各public/events与runs/{purpose}/{businessRunId}/events，A /api/account/events）仅准确原资源变化提示，真实身份/环境/作用域、会话、实际epoch/cursor及覆盖核定；公共不虚构run，模拟无真实账户，不为所有隐藏运行开流。REST权威，缺口/reset/重连有界重读；普通展示5s/每资源一GET在途、本人刷新/SSE补读共同预算及退避，不保证跨窗口绝对物理唯一，隐藏详情按需，不隐式取证、恢复或发送。原M/S通知及120完整PrintBlock/FIFO/全局资源保持。

### 页面路由与模块实现组织

以下为设计级页面路由/组件归属，保留原公共首页与固定交易对窗口的实际菜单。候选 Vue 路由 /workspaces/{symbol}/market、/workspaces/{symbol}/strategy；Portfolio/Shadow 运行页经自己的实际 scope 打开 Strategy 应用/控制/份额视图，不增加独立应用管理模块。公共首页不建立七模块跨币种全局菜单，工作窗口不切 symbol。按模块组织页面、组件、类型化 API client 和本地 UI store（显示态非业务权威），共用会话、HTTP/SSE、无损数值及基础表单控件，不共享可变运行授权。后端模块内部以公开 api、业务 application/domain、必要 adapter/persistence 分工，可按实际简单程度合并目录；不强制预建每层空包，不引入通用领域平台。Controller 只做传输/准入，业务规则及事务由所属 owner 实施，公开类型不输出 jOOQ/私有实体。

<a id="workspaces"></a>

### 公共首页与交易对工作窗口

公共首页集中 Account、未分配资产、公共 BNB、活动 REAL 摘要、遗留订单及历史/工作窗口入口。公共 BNB 展示实际余额、当前可信估值、低余额提示和各活动周期实际消耗/历史费值；提示不授交易许可，不增加跨周期费用报表。其余六模块组织在固定交易对窗口中；本人可同时打开不同交易对的窗口/标签，正常入口同一交易对最多一个，重复打开尽可能激活或复用，关闭后可重新进入。不承诺跨浏览器绝对物理唯一，不建复杂窗口锁；不设窗口内币种切换、其他币种业务详情/菜单/操作或全局回测/模拟管理。历史槽等待仅显示本交易对任务及必要原因，不泄漏其他任务名称、进度或控制。

公共页面与窗口共用原同源本人会话。所有业务查询、命令、SSE 在后端按准确 symbol、purpose、businessRunId、目标及修订校验（非运行对象按自身身份），不向交易对窗口推其他交易对业务再由前端过滤。旧周期页面不得操作新周期；异常重复窗口仍以原操作、当前修订与数据库原子性防重复。GET、SSE、会话恢复及窗口复用不授予交易许可。查询/命令接口能力、页面细节由各模块按阶段展开。

普通读取失败保留最后可靠内容和读取时间，标记“当前未核”，采用有界 REST 探测。每资源至多一 GET 在途；自动探测、本人刷新、SSE 重连补读共享预算/退避，隐藏/重挂不清失败记录。只有取得正确资源及修订的有效权威 GET 更新读取成功时间。SSE 未恢复而 REST 恢复时可显示正常读取，但后端限制仍保留；浏览器读取失败不等于 Market 来源断连。

原 operation 的有限结果观察与普通显示读取分离。显示恢复不重开已耗尽的操作观察预算、不重提未知、不触发账户核对或私有取数。具体探测间隔和退避初值在适用实施方案确定并验证，不降低上述有界规则。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="security"></a>

## 6. 本机安全与外部接入

只使用专属子账户必要 READ/TRADE 权限，不取得主账户 Key、提现或自动划转权限。Account 将定义本地 AES-256-GCM、同机 master.key、自动解锁和可靠文件操作，接受同机密钥隔离强度的既定取舍；不引入 Keyring、云 KMS 或主密码平台。自动解锁不恢复交易许可。

### 浏览器与会话

生产固定绑定 127.0.0.1 同源地址（含固定端口）。所有浏览器入口校验精确 Host，拒绝明确跨源、非法或字面值 null 的 Origin；不开放任意 CORS。正常同源 GET/HEAD 及 SSE 可能不带 Origin，不能把缺失请求头一律当作非法跨源。

| 请求类型 | 安全校验与允许行为 |
| --- | --- |
| 页面及必要静态引导 GET/HEAD | 无会话时允许打开本机页面、必要静态资源及取得绑定本次配对流程的预会话 CSRF 上下文；不返回敏感业务数据、配对码或有效业务会话，不授业务写权限。 |
| 业务只读 GET/HEAD（含诊断、原操作查询） | 有效 session；Origin 若存在必须精确同源，合法同源请求可不携带 Origin；无会话不得读取业务信息。无隐式业务写入。 |
| SSE | 建立连接时有效 session、同源保护；可不带 Origin，存在则须精确匹配。仅通知已有状态，会话撤销或到期后停止该会话的通知。 |
| 首次配对交换 POST | 必须精确 Host/Origin（Origin 必须存在）、JSON、绑定本次流程的预会话 CSRF 上下文及一次性配对码。仅创建/替换会话，不产生业务写授权。 |
| 业务状态变更 POST | 必须精确 Host/Origin（Origin 必须存在）、有效 session、JSON、CSRF；仍须逐项满足业务准入及必要本人确认。 |

缺失 Origin 与 Origin:null 分开处理；配对及状态变更不得利用缺失 Origin 绕过严格校验。对所有入口，有明确跨源证据即拒绝，例如 Fetch Metadata 表明来自其他 origin（含 same-site 非同源）；直接地址栏访问与正常同源读取不得因缺失 Origin 被误拒。具体 Spring 过滤链及浏览器兼容实现由编码前实施方案确定，不能把 CORS 本身当作认证或 CSRF 防护。只读入口继续遵守 [通用 HTTP 规则](#http)。

单本人配对，不建多人用户表或每交易对登录系统。所有窗口共享原唯一有效同源 session；会话使用 host-only、HttpOnly、SameSite=Strict cookie。普通 GET、SSE、刷新不延长闲置会话或隐含确认。

一次性码只在可信 TTY 交本人，不能匿名 GET、入日志或落地；现存 JVM 可经可信 TTY 重发，无需重启。重发废旧码；成功原子消费并替换唯一 session/CSRF，旧者立即失效，并发不得多会话。无会话不开放任何匿名业务状态变更，受保护的配对交换仅创建会话。
- 主动退出、闲置或绝对到期只撤浏览器权限，不自动停止后台、撤单或恢复许可。重配后仍查原未知 operation，不重复提交。
- 不在 Git、镜像、普通配置/数据库、日志、SSE、诊断、URL、浏览器持久表单中保存秘密。明文短期内存，尽力清理可变缓冲，不承诺 JVM 物理擦除；关闭含秘密 wire/body 日志与堆/core 转储。

待验安全初值：256bit 配对码、有效 10min；60s 内最多 5 次失败后等待 60s；闲置 60min、绝对 12h。具体 TTY 接线及 cookie 实现可后移，不改上述安全合同。

### 私有接口与资源预算

签名适配只向固定可信 HTTPS 端点，核 TLS，拒绝 redirect/备用域旁路。匹配真实账户 HMAC 及权限；发送和取消入口不得自动重送。签名时间依据待验初值：60s 采样、样本年龄≤60s、不确定度≤250ms、recvWindow=5000ms；不可靠限制相应新私有请求，已发送不重新签名补发。

共享 IP/账户限流按实际来源统一预算，不按 Key、域名、页面或 symbol 偷拆池。冷启动各窗从零可用预算保守恢复；429/418 或来源限流立即收紧，未知响应不退款；读取有界重试及尊重等待，不套用到真实发送。N1 同机终生 OS 排他、统一短门、唯一 Claim 和不可重建/不可序列化一次 Permit 的完整协议在 Trading 编制，恢复不重领。真实写门及 OS 锁未证均不开放真实写。原发/撤至多一次外发尝试，不保证交易所受理或 exactly-once。换 Key、停用凭据及安全解绑须核全部活动 REAL 和必要遗留责任、来源/权限与真实影响，不只当前窗口；结束周期或停用不等于核清/解绑，凭据恢复不解除其他保护。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="recovery"></a>

## 7. 启停与分层恢复

启动核安装/数据身份、数据库版本及 schema、迁移 checksum、必要约束、秘密格式及存储身份，确认程序能解释各原活动运行、公共资产归属/来源、遗留订单、原订单与未完经济责任。未证或不兼容，停止依赖新增可靠写及真实出口，保安全只读诊断和历史；不自动 clean、repair、删库、覆盖现场、重置账户/本金/H/订单/BNB 或迁移旧活动运行。普通配置不得绕过业务入口修改资金、策略、费用、模拟模型和授权事实。

| 场景 | 恢复边界 |
| --- | --- |
| 普通启动、断线 | 兼容核查后按活动运行、实际用途及未清责任恢复必要行情，Account 有界读存、公共及原运行经济接续；不为全部曾用 symbol 自动准备图表，不重复初始化；合法短断线恢复不一律重新审批 |
| REAL/Shadow 全程序重启 | 保各运行主控制/方向、固定依据及原资格；新自动判断与候选接纳须各运行本人独立恢复确认，旧合法责任及人工许可独立核，Shadow 已核旧有效单只观察重启后合法新秒；不新增自动发撤，不补旧轮/秒/H，不恢复失效候选/触发 |
| Backtest 重启 | 旧路径封闭、固定输入和事实可信才按原 run/检查点自动续跑；不换任务或重撮合 |
| 数据库/提交未知 | 原键核查，不能用查无当失败或补发 |
| 旧库、旧备份、关键来源损坏 | 保存现场、灾后禁真实发和撤；可安全读取及已证经济接续，不因保护资金绕过禁写 |
| 模拟受损 | 旧执行者及事务可靠停止、全部原推进/恢复/观察/经济交付及迟到路径永久封闭、完整已知与未知影响可靠保存、本人明确接受准确不完整结果四条件齐备才异常结束并释放原资格；不清经济事实或释放真实责任 |

灾后保护先于真实出口可用，数据库无法写保护也不能真实写。旧 ACTIVE 凭据、旧授权、当前余额相等或旧心跳消失都不是恢复证据。各 owner 按原身份补必要来源、事实、经济及状态，按实际依赖及原确认要求解除对应保护，未解原因不整体清除。公共差异、真实出口、账户身份或共享基础设施受损时不假定币种隔离；有证无关的范围继续。

正常退出保存各运行控制/待办，封闭推进；退出不等于结束 REAL/Shadow 周期或取消 Backtest，不新增撤单、平仓或划转。浏览器关闭只释放界面/展示需求。旧执行者必须可靠结束或失去实际出口能力，不能删除/替换真实锁 inode。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 8. 留存、资源、构建与备份

<a id="retention"></a>

| 范围 | 留存边界 |
| --- | --- |
| 普通正式判断 | 完整执行合法正式轮，不保存逐轮完整普通判断或最新完整普通判断副本；可靠保存必要连续状态、原轮防重复、可信进度/未完阶段与实时栅栏。无动作/UNKNOWN 成功轮仍封闭原责任。 |
| 关键行为及正式事实 | 产生 Candidate 的完整判断及实际依据；其他关键行为必要证据、当前状态、H/止损计划/有效触发、快照/绑定、实际订单/Fill/费项、经济及更正、控制、恢复及未知责任。共享固定实际内容可去重，不能只存 hash/缓存指针。 |
| Market 与数据集 | 按交易对实际需求的普通 15m 可信完成根长期保存；普通形成根/1s/报价/展示指标不建长期普通表。合法数据集正文删除不删必要正式事实及墓碑，显示不能保证完整复现。 |
| 已结束 REAL | 冻结结束快照与公共未清责任独立。本人按需清理仅限可靠结束、全部必要交接、旧路径封闭、现有公共/活动依赖及重复事实处理有证安全的明细。未清遗留订单无需先全部处理，但不能丢当前必要责任、来源授权、隔离、防重或共享证据；缺证保原记录或暂缓删除。摘要可独立删除，不级联删待办/公共依据，不随以后成交/价格/更正改成绩。 |
| Backtest / Shadow 历史 | 可靠终态与整体历史删除分离；仅P04-A01真实安全条件齐备的完整任务及全部子运行或完整历史周期，依本人一次准确影响确认实际清除无必要专属历史正文及结果，保最小原身份、可靠终态、不可复活、原操作/删除回执及真实必要共享证据。未结束、受损未解、未知及必须保留的复现冲突原结果/处理依据不得删。独立数据集、源策略、其他运行及REAL/公共不动；无单项/批量/强制/TTL/归档。详见下列[共同删除主定义](#simulation-history-deletion)。 |

P01 原独立普通结束摘要仅在结果已核清、问题解除且无引用时可按原默认可配置 30×24h 有界清理；该例外不适用于 REAL 冻结周期摘要、遗留责任、关键正式事实、模拟历史或必要防重/恢复证据。不建设独立清理平台或永久逐笔归档。

<a id="simulation-history-deletion"></a>
### P04-A01｜两类模拟整体历史删除共同主定义

P04-A01：本人可整体删除可靠结束且实际安全条件齐备的一个Backtest完整任务（所有原子运行，不得选单项）或一个Shadow完整历史周期。正常完成、可靠取消、责任核清的普通技术失败可删；缺估值、Backtest可靠期末留仓/GTC固定快照不独立阻删。未结束、原操作/封闭/依赖未知、受损未解、必须保留的复现冲突原结果及处理依据禁止删除。与END/取消、BT-08独立数据集正文删除、REAL E05交还/历史清理完全分开。不提供单项子运行/事实/快照、批量/强制/回收站/TTL/归档/通用清理。

#### 1. 真正安全资格（预览与最终核查同一业务判定）
- 精确目标=(BACKTEST,symbol,taskId,实际完整runId/ordinal成员)，或(SHADOW,symbol,runId)。路径与原固定身份一致，不按当前symbol活动头、名称或当前source替原目标；禁止父taskId充runId。已可靠终态只由BT/Shadow原owner证明。BT全体原子项可靠终结，slot不再属于目标（其他实际owner可继续）；SH原资格已可靠释放，可能另有新周期。原未初始化须证实原CREATE/领取可能效果已核清，不创建S/P/T数据来完成删除。
- 原正常/异常结束与实际关闭独立。必要终态、所有原推进、恢复、观察、交易、经济交付/ACK、控制/应用、写/发布回调、原操作和实际读者均须可靠核清或有证永久封闭；未解受损或实际未完后继责任不能删。异常结束本人已接受不完整仅证明原结束意图，不是核清或删除许可；无另建修账/异常解锁入口。真实已成原效果不借删除抹去未核责任。期末合法未成交GTC、原预占及持仓已固定且永久封闭，只是历史截面，不是未清活动责任，不为删除强平/撤核/释放活动资金/计算利润。缺合法估值但其他实际事实及闭包可信允许；不将真实费用/经济未知当估值缺项。
- 以完整实际关系/成员及原责任核查依赖。独立数据集（含正文、原保存/删除、其他读者）、源策略、已独立复制新策略、其他运行、共享Market输入、REAL/公共账户不在可删集合；普通历史来源说明只用原身份/可空历史引用，不赋持续父子/级联责任。目标无权改变他owner独立对象。目标的准确活动数据引用若仍为必要真实依据或读者未闭则阻删；只在真实证据不再需要、原读取路径已证封闭并由BT-06原门实际核验时解除该目标自己的残留引用；不取文件门清正文、不释放他人pin。必要证据若仍须依赖共享真实内容，保原可靠引用及实际必要内容；不能证明安全保留/解除时阻删。
- 复现保护（BT-24）：在原BT实际条件/成员稳定资源内串行登记实际比较依赖、可靠结果及删除封闭。轻量组织复用单历史槽的短登记资源（不占/转移执行slot），task/run稳定锁按ID全序。仅真实需比较的成员先登记可核CHECK_PENDING依赖（可复用原条件/成员记录），再在门外准备原值比较；有证无依赖、已闭读取且真实等价/差异核查完成才释放普通临时依赖。新的run尚未固定时仅登记真实拟结果/原读取依赖，原差异结论在实际新P/T结果及原修订锁核后、可靠终态同一事务形成；不能用预准备结果冒充已固定。已知可能影响而未核清的旧结果必须可靠保护；原比较成员未证、原读者可能在途、实际冲突原结果/处理依据必须保留时，涉及任一目标子项则全任务阻删。不得删冲突另一方、改原成绩或将真实冲突仅存hash；原错误归类有证解除依BT-24记录真实处理，仍有原冲突证据保留责任不删。对于实际不需要的已核普通比较关系可清真实专属引用，不为每个等值结果保存永久对。删除先可靠封闭时，后续比较只能从实际仍保留的可核成员重新准备；不能对已删成绩声称相等/无冲突，不能获得旧值或复活。依赖先成立则删除拒；新条件成员变化退出重备，不因历史槽已释放忽略实际后续核查。禁止通过删除把受限复现结果重新排名。
- 预览/准备必须区分确知可删、确知必要保留和无权操作的集合。必要大集合用真实完整可核的原成员关系、准确修订/范围及有界页/摘要；不以计数、最大ID、hash单独证明全体。无证集合/真实影响无法表达不报eligible。已证无关的其他运行不因一目标待核而冻结。

#### 2. DTO、本人确认、可见性及错误

共同逻辑DTO（各模块自己的HTTP类型可复用普通Java record，不建公共跨owner服务）：

| 对象 | 精确字段及含义 |
| --- | --- |
| HistoryDeleteTarget | purpose固定本接口用途、symbol、taskId或runId；BT成员由服务器从原task真实读取，不接受客户端成员选择；实际终态及原revision。 |
| HistoryDeletePreview | target、actualTerminalSummary、完整childMembersRef（BT）/原cycleRevision（SH）、actualClosure/operationKnowledge、ownerBasisRefs（各owner实际范围、成员修订、原封闭、影响）、dependencyKnowledge（含复现/共享/读者/原操作）、willDelete（专属历史类别、准确范围及可证数量）、willPreserve（原身份、终态、必要原操作及共享证据）、excluded（非目标）、eligible/reasons、previewRef或等价可核完整依据、有效期。未知计数显式UNKNOWN，不能填0。 |
| HistoryDeleteCommand | operationId、expectedTargetRevision、BT原完整成员引用或SH原cycle修订、原预览依据及实际完整规范确认内容、本人明确确认。拒绝force、路径、任意行ID集合、batch、他scope、客户端自称安全/已结束。服务端锁核实际成员及原影响。 |
| HistoryDeleteReceipt | 原delete operationId、准确目标/原子项稳定身份及原可靠终态、原确认及封闭修订/依据、实际删除完成时点（未完成可空）、可靠清除知识及必要原保留引用、实际范围/结果（可证计数/分类而非完整旧成绩）、原终态不变、实际bodyKnowledge、未解原因（若有）。回执不复制可删历史正文。 |
| HistoryAvailability | 原可靠terminal与独立历史正文知识RETAINED / DELETING / DELETED；原未知用OperationView/FactPart/Reason表达，不增“未知即删完”状态。原结束/失败/取消的事实不改，处理中/已删不能交易或恢复。 |

原HTTP/安全/OperationView遵SYSTEM：准确会话本人授权，400结构错，401/403权限，404对象不可取（不证明原未成），409同键异内容/确认依据冲突，422真实业务不合格，429/503实际资源限制，202/PENDING或RESULT_UNKNOWN只表达真实原知识。既有同键同内容可靠结果优先于当前对象正文已删、原预览过期或源/其他周期改变；异内容仍拒。可靠原拒绝/未成按原合同返回，不能把未知换键继续。新键请求已经可靠删除的准确墓碑可返回NO_CHANGE及原删除结果引用，不另清、改原墓碑或复活；删除处理中仅查/接续原操作，不用新键抢占。

界面：准确历史对象的“删除历史”独立于结束、取消、数据集删除；活动/待核/受损不可删显示实际原因。一次准确影响确认，展示全部子运行、专属记录会实际删除、不能恢复历史/结果、必要身份/回执保留、独立数据集/源/新策略/其他周期不会删除。不加二次确认或输入式强制。关闭页面/退出会话不取消可靠已登记原删除；普通GET/HEAD/SSE/预览不写、不清理、不取证、不调用恢复、不取得新操作资格。沿原页面一GET在途、共享退避及只读原操作观察；失败/未知保原键及实际原因。无全局删除页、批量、通知平台或永久打印。

#### 3. 最小原保留集合及原回执

以各owner实际数据关系为准，逐表归类见 [唯一DATABASE实际数据与保留](03-DATABASE.md#p04-relationships)。BT保taskId、全部原runId/ordinal、purpose/symbol、可靠原终态/时点、真实不可复活及原初始化/结束/删除关键操作身份/回执、必要实际封闭/依赖证据；SH保runId、purpose/symbol、可靠原终态/时点、原CREATE/START（如有）/END/删除身份与必要原回执/封闭。保留稳定ID非全文历史。S/P/T已有实际封闭头可在同一删除事务收缩为最小永久封闭表示，未初始化没有真实头不新造；任何可能旧入口先核原准确scope实际封闭，查无不得新建。实际原操作结果保原域/键、准确规范命令内容/授权（原必须无损实际值，不以hash代）、原可靠效果/必要分量与原身份修订、实际历史正文已不可取的关联提示；原receipt若含安全/防重/原结果真实必要内容保一次可靠值/引用，非必要完整展示副本清除。不篡改原效果为失败、不复制完整快照/账本/结果到回执或墓碑。原请求若本身含必须用于同键比较的配置/实际内容，作为原操作最小必要内容保留，不另存一份策略配置档案。无真实依赖的普通逐轮、观察、专属事实、虚拟经济、应用快照、固定配置及结果正文实际清除；不只隐藏、归档或设deletedFlag仍保全部正文。

共享证据若为真实其他原责任依赖，原实际值和可靠引用须保持且不依赖将删行；仅可在同库实际安全承接中保持所需原值/引用，不能只留指针指向不存在的行。若必须保留整个受影响复现原结果或不能证实可分离的真实依赖，整个删除不合格。原主体无权删除其他主体。备份遵既有维护/灾后合同；历史删除不另承诺擦除已存在独立备份/介质，合法恢复必须维持可证原删除/不可复活责任；无法证连续性按原受控恢复保护，不造防回退账本。

<a id="delete-transaction"></a>
#### 4. 普通同库事务、必要有界接续

1. 门外只读准备完整目标、原终态、实际可删/保留分类、依赖及原owner实际成员/修订和影响；原事务不跨用户确认、网络、文件IO、分页大扫。后台有界读取只用于准备/原合法接续，原GET不启动工作。对大集合使用实际索引及原稳定成员资源，不用摘要代真实原值。
2. 确认先核原delete操作排他；按原BT slot短登记资源（只在真实成员/比较/原资格需要时）→task及全部run稳定顺序→必要dataset引用头；SH仅在原资格核证所需时取symbol稳定活动头→旧cycle→同一P早序scope保护。再按必要S scope门→T实际原事实资源→P资本/影响→末端成员稳定全序，跨run各层按稳定scope顺序取所需集合，不取REAL门、不读Account。原操作排他后等待旧事务结束，再新READ COMMITTED核实际原键及真实终态、实际全部成员/预期修订、原封闭/依赖、原确认及删除分类。S/T/P通过§4公开同库参与核自己的完整实际关系；不能从caller布尔、hash、旧页面、最大修订、仅scope字段或空列表取得安全资格。已可靠新依赖、确认实际影响变化或集合不一致退出重备；不存在的空键须真实稳定排他。先证目标删除与所有会新增依赖的路径共用实际门。
3. 通常一次真实同库事务：在原门内登记本原删除、关闭全部目标历史新依赖准入、各owner实际核查后删除专属正文并最小承接，清目标自身已核无必要残留引用，保存完整实际墓碑及可靠删除回执。S/T/P真实共同事务，不各自独立COMMIT；内部回执不提前报告成功。任一必要失败且证实未提交整体无效果。保留原可靠终态，绝不再结束/初始化/撤单/经济应用、改活动slot/新周期或向数据集发删除。
4. 仅当真实规模不能在合理事务资源内完成才采用有界原操作接续（同一本人确认、同一完整目标、同一原operationId）。第一真实事务在全部目标及必要owner原门内核完整安全资格，可靠登记准确完整授权范围/保留集合/原成员保护及所有目标DELETING，持久封闭新依赖、所有原写及新读者准入；预览不能取得此门。实际仍可能产生后继依赖、跨事务读者或外部正文引用的原读取路径未证封闭不得封闭为可删。普通仅数据库、同一实际短只读RR截面且无后继依赖的GET可按原可靠截面完成，不为其建永久读者表；不能证明该读取范围/后继独立则必须实际原门保护并核闭合。确认后若需分片，锁外准备仅该已确认范围内准确下批原键及保留引用；每片沿原全序及同一删除operation排他、新RC核可靠封闭、实际成员、原前序及保留责任，不持锁等外部IO。实际删除/安全承接及原片结果/可信进度同事务；复用原operation必要阶段和owner回执，不为每表/每行建独立任务或无限事件流水。已证片先核可靠原结果，缺行不能单独判成功。任何新发现的实际必要依赖/未知停止有关清理、保原剩余/必要证据及真实处理中知识；不擅自扩大确认或强制结束。真正原身份/同意范围不变、证据补齐后原键合法接续；若影响需扩大，原授权不得扩大，保真实未解并交本人按原规则处理，不新增通用撤销/部分删除功能。不恢复已删历史或宣称整份结果仍可读。可靠封闭后原终态不回退，旧scope不能复活；释放临时worker、连接不解除原删除保护。
5. 最后同库事务核整个原目标及所有子项、实际应清集合已无剩余、应保集合实际可读、各owner真实封闭及原片结果/引用全部核清、无新增实际依赖/未完；必要owner最小封闭头、BT/SH删除墓碑（DELETED）、原最终删除回执同可靠提交。不能以片数、游标最大、所有表扫空但缺原成员证明或旧ACK代完整。APPLIED仅实际删除完成；可靠封闭/部分清理为PENDING，未知为真实RESULT_UNKNOWN/限制。最终提交未知依原排他、新RC及真实旧路径证明核原原子集合，不重复整批/新操作。
6. 只读可见性：终态未删仍按原完整结果读；DELETING关闭历史详情/比较/复用设置/专属页的完整结果读取（已在途真实后继依赖/跨事务读者须实际保护并先封闭；已证独立同一短RR只读截面可完成，不新增依赖），显示“删除处理中”及原操作；DELETED通常从历史列表/可信比较成员中排除，不返伪造空成绩；直接目标旧ID/分页或详情返回明确不可取/原墓碑知识（原404合同可带准确原因，不暴露越权对象），原操作入口仍可核原可靠效果及删除知识。不得在删除事务内等待浏览器或SSE；已知可靠删除/新历史可用性修订后丢弃旧详情响应，不以稍晚到达的旧截面恢复页面历史或权限。原独立已成复制策略不受影响，旧已删除原配置不能重新复制；并发读要么可靠旧截面且在合法边界完成，要么准确删除/受限，不混接半份结果。后续独立新run按新原身份正常建立；旧scope不得以读/重送/恢复/旧打印创建状态。

<a id="simulation-delete-participation"></a>
#### 共同参与DTO及可靠调用

以下为共享结构语义而非强制同一Java业务类型：各owner公开入口使用自身窄DTO及原实际事务上下文，BT/SH普通直接适配；P不导入S/T/BT/SH业务类型、不读其私表，S/T沿允许依赖方向。common不承载删除权限、业务协调或状态机。

- SealedHistoryDeleteRead = {scope,symbol,originalTerminalRef,originalOwnerTargetRef,expectedOwnerClosureRevision?,boundedPage?}，准确旧scope，终态/封闭证据是待核输入不是许可。SealedHistoryDeleteBasis = {scope,symbol,actualInitKnowledge,actualPermanentSeal/closure,originalOperationKnowledge,actualDependencyKnowledge,bodyKnowledge,memberRevision/actualMembershipRef,willDelete,willPreserve,actualReadCoverage/reasons}。由本owner同一有证只读截面提供真实完整成员依据，可有界分页准备；不能证完整不给可删结论。原查询无写、不锁跨用户、不读取他owner私表。
- SealedHistoryDeleteCommand = {scope,symbol,originalDeleteOperationRef,exactOuterTargetRef,actualConfirmedImpactRef,expectedOwnerBasis,phase,memberSliceRef?}；phase为LOCK_CHECK / SEAL / ERASE / FINAL_CHECK，仅本次准确整体删除内部原事务用途，不是通用命令路由。调用由真实BT/SH owner在原operation排他及当前实际事务中提供已核原上下文（实际锁/身份/原可靠封闭，不持久化新token，不信调用字段）。本owner验证实际同库事务、对应旧scope、已证原资格/永久封闭及真实依赖/成员，原未初始化仅在确证无本owner实际责任时返回准确NOT_APPLICABLE。原操作同键同内容，外层可靠结果优先；异内容/错scope/实际锁序/确认不符拒绝。LOCK_CHECK不得补取已跨越的早序guard；SH由外层先经P原lockShadowScope(HISTORY_DELETE)取得P早序，再S/T/P按层核查。
- LOCK_CHECK：依全序先取本owner必要早序/实际资源及真实成员保护，新RC查原头、原操作及全部真实依赖/修订；不清除、不释放任何资格，不在持后序锁后补早序。BT/SH外层先完成S、T、P各适用LOCK_CHECK，实际必要末端资源在后序取得，真实集合变化退出。SEAL：仅所有适用LOCK_CHECK实际完成且外层真实同一授权，保存最小不可复活及可靠历史删除封闭（单事务可与ERASE合一，必要接续必须先可靠封全部）。ERASE：仅完整实际封闭/原操作及当前准确全序下清本owner专属已授权实际成员并安全承接保留集合，原片实际清除结果同事务；FINAL_CHECK：验证本owner全部原待清集合及真实必要保留可读，返回实际可靠分量及真实剩余/未知，不能只据最大游标。所有phase调用内部普通方法，不对用户暴露，不为每个scope建额外后台；原分量回执随原外层实际COMMIT才有效。原必要锁保护内禁止新增依赖或旧写；不持锁等外部IO/长计算/用户。
- SealedHistoryDeletePart = {scope,originalDeleteOperationRef,participantOwner,phase,exactSliceRef?,actualClosureRevision,actualMemberRevision,removedKnowledge,preservedEvidenceRefs,remainingKnowledge,originalEffectRef,reasons}。原参与分量复用各owner原operation/原可靠效果组织，必要有界接续按实际原成员键及原操作，不新增每条回执行；最终结果不独立提交或自行报告整体APPLIED。外层终态、各owner历史删除知识及原回执在可靠集合内一致，接续途中只允许准确原删除责任。

具体功能及owner主定义：[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)、[S](modules/strategy/CONTROL.md#strategy-simulation-delete)、[P](modules/portfolio/LIFECYCLE.md#portfolio-simulation-delete)、[T](modules/trading/SIMULATION.md#trading-simulation-delete)。共同结构仅语义，不形成BT/SH相互业务依赖或新增平台；实际表及原子集合见[DATABASE](03-DATABASE.md#p04-atomic-sets)。全部NOT_EXECUTED。

### 临时打印及共同资源

REAL/Shadow 临时判断打印默认关闭，按准确运行及实际展示需求生成合法已提交判断及业务事件文本；开启可读取有限现存内容、随后滚动，最多120条完整PrintBlock（每条可多行），后台与浏览器FIFO整条淘汰、有界大小及在途资源管理，实际行为须有文字标签，颜色不作为许可或成交证明，超大块摘要及必要关键记录详情。保留原约 8MiB 全进程临时关键事件缓存待验初值，不为每币种叠加独立额度；关键彩色事件可淘汰，可靠实际事实由 owner 查询。无展示需求不持续格式化普通文本，关页仅释放需求，慢客户端/缺口不阻塞业务，普通打印重启清空、不补印、不持久化日志。Backtest 不生成打印文本、缓存或专属打印通知。

<a id="resources"></a>

全程序总资源有界：实际 CPU、内存（普通行情/引用/修订、解压及历史块、运行状态、打印）、连接/订阅、请求/事务、SSE、磁盘及来源预算共同受限。先保障实时必要行情、正式保存、真实事实、控制、风险及恢复；普通展示、历史图表及回测历史负载使用剩余资源，在可靠边界等待或降速。没有人为固定币种数量上限，不自动暂停其他运行让路，不以少保存必要证据、跳轮/跳秒、缩短合法历史或降精度换性能。新运行资源不足不冒称就绪，现有运行依赖失效按实际范围受限。

Market 按实际需求及 symbol 建立、共享和释放合法兼容公开输入；恢复正式需求独立于图表。实际进入 Market 才准备最近 1000 个完成位置及当前形成根；按需普通内存窗口 30×24h（最多 2880 完成位置），优先本地已有内容，准确缺口；无需求可释放普通缓存，在用固定内容不受损。普通刷新/重挂/重连不隐式下载；每批历史及浏览器窗口有界，详细设计见 [Market](modules/market/INPUT.md#mk-15)（P02 设计阶段HUMAN_PASS），实际跨owner入口见 [R06联合导航](01-INDEX.md#joint-market)。不把展示历史扩大为正式计算起点，公共 BNB 和非受管资产只按必要估值/费用/外部流需求取证，不建完整策略缓存。

保留待验资源初值：历史块 64MiB（计解压/对象开销），列表/描述符每页 100 项，单 SSE 连接≤128 条且≤256KiB。单项初值不代替全程序总量控制；总体容量、分配及实际性能经实施和验证确定。磁盘满明确受限，不自动删正式依据。

备份采用维护窗口：后端可靠终止、文件写入封闭，使用匹配 PostgreSQL 版本的工具保存事务一致数据库，并收齐对应秘密密文/master.key、存储身份及正式文件、数据集正文/manifest/引用/墓碑。数据库及关联证据须覆盖所有运行、公共归属及授权、未清/遗留责任、不可变摘要、原事实应用修订及安全隔离依据，不能因旧明细合法清理遗漏当前保护。清单记录版本、摘要、缺损；数据库与同机秘密是同一敏感集合。失败不覆盖唯一可用旧备份；实际恢复、介质独立性及恢复时间须实测。

构建须可复现：Wrapper、准确依赖和锁文件、Flyway 迁移后 schema 与 jOOQ 生成一致、模块架构测试、前后端质量及测试。具体命令/CI 在开发方案确定；不能用文档或 H2/Mock 代替真实 PostgreSQL 和进程/文件故障证据。
