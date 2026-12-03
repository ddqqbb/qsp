# QSP V4｜总目录与功能导航

> P01 原验收与共同基础定向更新均保持 HUMAN_PASS（见 [README](00-README.md#current-work)）。P02 已按获准技术设计标准迁入正式目录，Codex独立审核PASS_WITH_NOTES、三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS；R01～R10、全部技术待验及 P03/P04 责任保持。未进入代码开发。

<a id="reading"></a>

## 阅读入口

| 文档 | 主要用途 |
| --- | --- |
| [README](00-README.md) | 协作章程、文档标准 |
| [WORKFLOW](06-WORKFLOW.md#checkpoint) | 最新停点、有效确认及授权 |
| [SYSTEM](02-SYSTEM.md) | 工程与共同协议、事务、生命周期、安全 |
| [DATABASE](03-DATABASE.md) | 逐表设计、约束、关系及事务 |
| [DEVELOPMENT](04-DEVELOPMENT.md) | 编制/开发路线、设计门槛、实施与验收 |
| [PENDING](05-PENDING.md) | 决议及尚未落实的责任；不是已落实功能的第二套正文 |

从具体功能开始：[Market](#market-functions) · [Strategy](#strategy-functions) · [共同规范](#system-navigation) · [后续模块](#planned-modules)。

<a id="market-functions"></a>

## Market｜公开行情与价格证据

[模块README及功能/接口目录](modules/market/README.md#functions) · [共同合同](modules/market/README.md#contracts) · [数据](03-DATABASE.md#market-data) · [验收](modules/market/README.md#verification)。22功能/9HTTP含SSE/103项验收，设计阶段HUMAN_PASS，工程验收NOT_EXECUTED。

<a id="strategy-functions"></a>

## Strategy｜策略、正式判断与控制

[模块README及功能/接口目录](modules/strategy/README.md#functions) · [公开Java](modules/strategy/README.md#java-api) · [共同合同](modules/strategy/README.md#contracts) · [数据](03-DATABASE.md#strategy-data) · [验收](modules/strategy/README.md#verification)。59功能/28HTTP含SSE/436项验收，设计阶段HUMAN_PASS，工程验收NOT_EXECUTED。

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

[已验收 P01 位置](05-PENDING.md#p01-integration) · [P02 落实与剩余责任](05-PENDING.md#p02-integration) · [R10](05-PENDING.md#r10) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)
