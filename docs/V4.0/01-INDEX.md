# QSP V4｜总目录与功能导航

> P01 原验收与共同基础定向更新均保持 HUMAN_PASS（见 [README](00-README.md#current-work)）。P02-RW01 已按获准技术设计标准重构，待 Codex 独立审核及 Human 验收；R01～R10、全部技术待验及 P03/P04 责任保持。未进入代码开发。

<a id="reading"></a>

## 阅读入口

| 文档 | 主要用途 |
| --- | --- |
| [README](00-README.md) | 协作、授权、文档标准及状态 |
| [SYSTEM](02-SYSTEM.md) | 工程与共同协议、事务、生命周期、安全 |
| [DATABASE](03-DATABASE.md) | 逐表设计、约束、关系及事务 |
| [DEVELOPMENT](04-DEVELOPMENT.md) | 编制/开发路线、设计门槛、实施与验收 |
| [PENDING](05-PENDING.md) | 决议及尚未落实的责任；不是已落实功能的第二套正文 |

从具体功能开始：[Market](#market-functions) · [Strategy](#strategy-functions) · [共同规范](#system-navigation) · [后续模块](#planned-modules)。

<a id="market-functions"></a>

## Market｜公开行情与价格证据

[模块总览](modules/MARKET.md#overview) · [接口索引](modules/MARKET.md#capabilities) · [数据总览](03-DATABASE.md#market-data) · [功能验收](04-DEVELOPMENT.md#p02-market-verification)

| 功能 | 设计 / 接口 | 数据 | 验收 |
| --- | --- | --- | --- |
| 时间、根与质量 | [时间](modules/MARKET.md#time) · [质量](modules/MARKET.md#quality) | [完成根](03-DATABASE.md#table-market-kline-15m) | [输入](04-DEVELOPMENT.md#verify-market-input) |
| 需求及历史准备 | [需求](modules/MARKET.md#demands) · [REST](modules/MARKET.md#api-market-prepare) | [完成根](03-DATABASE.md#table-market-kline-15m) | [来源](04-DEVELOPMENT.md#verify-market-source) |
| 来源控制及恢复 | [来源](modules/MARKET.md#sources) · [REST](modules/MARKET.md#api-market-source) · [异常](modules/MARKET.md#failures) | [来源控制](03-DATABASE.md#table-market-source-control) · [质量事项](03-DATABASE.md#table-market-quality-issue) | [来源](04-DEVELOPMENT.md#verify-market-source) |
| 缓存与持久化 | [存储](modules/MARKET.md#storage) | [完成根](03-DATABASE.md#table-market-kline-15m) · [质量事项](03-DATABASE.md#table-market-quality-issue) | [存储](04-DEVELOPMENT.md#verify-market-storage) |
| 固定输入与数据集 | [固定输入](modules/MARKET.md#fixed-input) · [Java](modules/MARKET.md#java-market-input) | [完成根](03-DATABASE.md#table-market-kline-15m) | [输入](04-DEVELOPMENT.md#verify-market-input) |
| 价格及 BNB 证据 | [价格](modules/MARKET.md#prices) · [BNB](modules/MARKET.md#bnb-prices) · [Java](modules/MARKET.md#java-market-price) | [质量事项](03-DATABASE.md#table-market-quality-issue) | [价格](04-DEVELOPMENT.md#verify-market-price) |
| 图表与实时状态 | [页面](modules/MARKET.md#chart) · [REST](modules/MARKET.md#api-market-chart) · [SSE](modules/MARKET.md#sse-market-chart) | [完成根](03-DATABASE.md#table-market-kline-15m) | [图表](04-DEVELOPMENT.md#verify-market-chart) |

<a id="strategy-functions"></a>

## Strategy｜策略、正式判断与控制

[模块总览](modules/STRATEGY.md#overview) · [接口索引](modules/STRATEGY.md#capabilities) · [数据总览](03-DATABASE.md#strategy-data) · [功能验收](04-DEVELOPMENT.md#p02-strategy-verification)

| 功能 | 设计 / 接口 | 数据 | 验收 |
| --- | --- | --- | --- |
| 策略库及源配置 | [策略库](modules/STRATEGY.md#strategy-library) · [REST/Java](modules/STRATEGY.md#api-strategy-library) · [配置合同](modules/STRATEGY.md#strategy-config-contract) | [源配置](03-DATABASE.md#table-strategy-config) · [操作](03-DATABASE.md#table-strategy-operation) | [策略库](04-DEVELOPMENT.md#verify-strategy-library) |
| 应用、改绑、快照 | [快照](modules/STRATEGY.md#snapshots) · [REST/Java](modules/STRATEGY.md#api-strategy-application) | [快照](03-DATABASE.md#table-strategy-snapshot) · [运行](03-DATABASE.md#table-strategy-runtime) · [份额](03-DATABASE.md#table-strategy-share-state) | [应用](04-DEVELOPMENT.md#verify-strategy-application) |
| 运行及方向控制 | [控制](modules/STRATEGY.md#control) · [REST/Java](modules/STRATEGY.md#api-strategy-control) | [运行](03-DATABASE.md#table-strategy-runtime) · [操作](03-DATABASE.md#table-strategy-operation) | [控制](04-DEVELOPMENT.md#verify-strategy-control) |
| 组件、指标、信号与组合 | [组件](modules/STRATEGY.md#components) · [算法](modules/STRATEGY.md#algorithms) · [组合](modules/STRATEGY.md#signal-groups) | [计算状态](03-DATABASE.md#table-strategy-calc-state) · [关键轮](03-DATABASE.md#table-strategy-key-round) | [指标信号](04-DEVELOPMENT.md#verify-strategy-signals) |
| 六项机会 | [机会算法](modules/STRATEGY.md#opportunities) · [经济输入](modules/STRATEGY.md#java-strategy-economic-input) | [关键轮](03-DATABASE.md#table-strategy-key-round) · [Portfolio 骨架](03-DATABASE.md#portfolio-data) | [机会](04-DEVELOPMENT.md#verify-strategy-opportunity) |
| 经济输入与固定止盈 | [经济合同](modules/STRATEGY.md#economics) · [FIXED](modules/STRATEGY.md#fixed-profit) | [份额](03-DATABASE.md#table-strategy-share-state) · [候选](03-DATABASE.md#table-strategy-candidate) | [止盈](04-DEVELOPMENT.md#verify-strategy-profit) |
| 浮动止盈 | [TRAILING](modules/STRATEGY.md#trailing-profit) | [份额](03-DATABASE.md#table-strategy-share-state) · [关键事件](03-DATABASE.md#table-strategy-key-event) | [止盈](04-DEVELOPMENT.md#verify-strategy-profit) |
| 止损与接管 | [止损](modules/STRATEGY.md#stop-loss) | [份额](03-DATABASE.md#table-strategy-share-state) · [候选](03-DATABASE.md#table-strategy-candidate) | [止损](04-DEVELOPMENT.md#verify-strategy-stop) |
| 正式轮及事务 | [评估](modules/STRATEGY.md#evaluation) · [Java](modules/STRATEGY.md#java-strategy-round) | [关键轮](03-DATABASE.md#table-strategy-key-round) · [候选](03-DATABASE.md#table-strategy-candidate) · [事务](03-DATABASE.md#p02-data-operations) | [正式轮](04-DEVELOPMENT.md#verify-strategy-round) |
| 历史与实时打印 | [历史](modules/STRATEGY.md#history) · [REST](modules/STRATEGY.md#api-strategy-history) · [SSE](modules/STRATEGY.md#sse-strategy) | [关键事件](03-DATABASE.md#table-strategy-key-event) · [关键轮](03-DATABASE.md#table-strategy-key-round) | [历史](04-DEVELOPMENT.md#verify-strategy-history) |

<a id="system-navigation"></a>

## 共同技术规范

| 主题 | 主定义 |
| --- | --- |
| 工程、模块及依赖 | [架构](02-SYSTEM.md#system-overview) · [模块边界](02-SYSTEM.md#module-boundaries) |
| 身份、生命周期及真实周期 | [共同生命周期](02-SYSTEM.md#lifecycle) · [REAL](02-SYSTEM.md#real-lifecycle) |
| 并发、操作恢复与安全 | [资源顺序](02-SYSTEM.md#coordination) · [操作恢复](02-SYSTEM.md#operation-recovery) · [安全](02-SYSTEM.md#security) |
| HTTP、SSE 与界面 | [HTTP](02-SYSTEM.md#http-contract) · [SSE](02-SYSTEM.md#sse-contract) · [窗口](02-SYSTEM.md#workspaces) |
| 恢复、留存及资源 | [恢复](02-SYSTEM.md#recovery) · [留存](02-SYSTEM.md#retention) · [资源](02-SYSTEM.md#resources) |
| 数据、键、数值及事务 | [表设计](03-DATABASE.md#table-design) · [数值](03-DATABASE.md#data-semantics) · [关系](03-DATABASE.md#relationships) · [事务](03-DATABASE.md#transactions) |
| 设计及开发 | [设计门槛](04-DEVELOPMENT.md#design-gate) · [编制路线](04-DEVELOPMENT.md#documentation-roadmap) · [开发路线](04-DEVELOPMENT.md#development-roadmap) · [实施方案](04-DEVELOPMENT.md#implementation-plan) |
| 联合验收与待验 | [覆盖](04-DEVELOPMENT.md#acceptance) · [联合覆盖](04-DEVELOPMENT.md#cross-coverage) · [待验](04-DEVELOPMENT.md#decision-verification) · [REAL 启用](04-DEVELOPMENT.md#real-gate) |
| 协作与状态 | [章程](00-README.md#cooperation) · [维护](00-README.md#maintenance) · [衔接](00-README.md#handoff) · [当前状态](00-README.md#current-work) |

<a id="planned-modules"></a>

## 后续模块（尚未编制）

仅链接现有数据骨架及有效决议；不提前建立模块正文或宣称完成。后续按独立授权逐步替换为功能级导航。

| 模块 / 计划阶段 | 主要功能 | 当前可查资料 |
| --- | --- | --- |
| Portfolio / P03 | 每交易对独立实盘周期、公共资金归属及本金授权、冻结摘要、本金与现金盈利、预算/预占/容量、份额、双成本、止损价格反算、N2、独立实际资产 NAV 与风险 | [数据对象](03-DATABASE.md#portfolio-data) · [R01](05-PENDING.md#r01) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Trading / P03 | 自动买卖、止损及接管撤核、人工卖出、单张取消、订单/Fill/费用、N1、共同模拟执行、遗留订单责任、控制与未知恢复 | [数据对象](03-DATABASE.md#trading-data) · [R01](05-PENDING.md#r01) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Account / P03 | 公共首页、稳定账户绑定与凭据、来源、公共资产核清及遗留订单、N3、无 Fill 资金流、可靠交付 | [数据对象](03-DATABASE.md#account-data) · [R01](05-PENDING.md#r01) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R10](05-PENDING.md#r10) |
| Backtest / P04 | 同交易对数据集、单任务单交易对及固定配置、全程序单历史槽、执行取消、恢复、同币种结果与比较 | [数据对象](03-DATABASE.md#backtest-data) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Shadow / P04 | 每交易对单活动模拟周期、初始化与首次启动、应用快照及人工操作、资金调整、运行/暂停与双开关、实时判断打印、结束与恢复 | [数据对象](03-DATABASE.md#shadow-data) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |

[已验收 P01 位置](05-PENDING.md#p01-integration) · [P02-RW01 落实与剩余责任](05-PENDING.md#p02-integration) · [R10](05-PENDING.md#r10) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)
