# QSP V4｜总目录与功能导航

> P03-MIG-5 正式目录及共同设计定向合入已编制；原P01/P02 HUMAN_PASS仅对应各自已批准基线；P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`，Codex最终定点复核PASS、ChatGPT实际交叉复核PASS，见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)。原批次题注、自检及待认可说明为历史记录；全部工程NOT_EXECUTED，V4尚未整体验收，实际停点见[WORKFLOW](06-WORKFLOW.md#checkpoint)。 P04-4B已正式联合迁移Backtest/Shadow、P04-A01及M/P/S/T适用接缝，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)；全部工程NOT_EXECUTED，P01～P03固定验收基线保持。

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

从具体功能开始：[Market](#market-functions) · [Strategy](#strategy-functions) · [共同规范](#system-navigation) · [Portfolio / Trading / Account / Backtest / Shadow](#planned-modules)。

<a id="market-functions"></a>

## Market｜公开行情与价格证据

[模块README及功能/接口目录](modules/market/README.md#functions) · [共同合同](modules/market/README.md#contracts) · [数据](03-DATABASE.md#market-data) · [验收](modules/market/README.md#verification)。22功能/9HTTP含SSE/103项验收，P02原基线设计阶段HUMAN_PASS；P03价格专项变化已纳入HUMAN_PASS固定设计验收范围（见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)），工程验收NOT_EXECUTED。

<a id="strategy-functions"></a>

## Strategy｜策略、正式判断与控制

[模块README及功能/接口目录](modules/strategy/README.md#functions) · [公开Java](modules/strategy/README.md#java-api) · [共同合同](modules/strategy/README.md#contracts) · [数据](03-DATABASE.md#strategy-data) · [验收](modules/strategy/README.md#verification)。59功能/28HTTP含SSE/436项验收，P02原基线设计阶段HUMAN_PASS；P03专项变化已纳入HUMAN_PASS固定设计验收范围（见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)），工程验收NOT_EXECUTED。 原P02五组23方法独立，P03附属[StrategyRealLifecycleApi](modules/strategy/CONTROL.md#real-runtime-participation)一组10方法另计；原专项合入不重计ST功能/验收。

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

## P03 已验收设计模块与 P04 正式迁移模块

P03正式主定义入口（MIG-5正式正文合入及其后定向修订已获Human正式设计验收HUMAN_PASS，见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；工程NOT_EXECUTED）：

| 模块 | 功能、原验收与导航 |
| --- | --- |
| Portfolio | [51功能/770验收/27HTTP含2SSE](modules/portfolio/README.md#functions)，[数据](03-DATABASE.md#portfolio-data) |
| Trading | [37功能/865验收/43HTTP含2SSE](modules/trading/README.md#functions)，[数据](03-DATABASE.md#trading-data) |
| Account | [21功能/559验收/14HTTP含1SSE](modules/account/README.md#functions)，[数据](03-DATABASE.md#account-data)，[联合收口](modules/account/README.md#joint-closure) |

P03合计109功能2194验收84HTTP/SSE、12组71方法含S附属10；不重复计P02原81功能539验收37HTTP/SSE及8组37方法。P04-4B现已正式联合合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)。

<a id="p04-modules"></a>

| 模块 | 真实功能、验收与数据 |
| --- | --- |
| Backtest | [27功能/167验收/23HTTP](modules/backtest/README.md#functions)；[数据集](modules/backtest/DATASET.md#functions) · [任务](modules/backtest/TASK.md#functions) · [执行](modules/backtest/EXECUTION.md#functions) · [结果/删除](modules/backtest/RESULT.md#functions) · [详细数据](03-DATABASE.md#backtest-data) |
| Shadow | [18功能/108验收/14HTTP](modules/shadow/README.md#functions)；[周期](modules/shadow/CYCLE.md#functions) · [执行](modules/shadow/EXECUTION.md#functions) · [结果/删除](modules/shadow/RESULT.md#functions) · [详细数据](03-DATABASE.md#shadow-data) |

P04：45功能275本owner验收、37HTTP、55跨owner增补、32Java方法（4新增窄组，原M/T组定向增补），无新增SSE。M5、P17、S16、T17项增补见各owner README#p04-integration及[联合验收](04-DEVELOPMENT.md#p04-verification)；[整体删除](02-SYSTEM.md#simulation-history-deletion)、[实际数据关系](03-DATABASE.md#p04-relationships)、[原子集合](03-DATABASE.md#p04-atomic-sets)。

当前正式设计合计235功能、3063项功能级验收（原2733+275+55），158 HTTP/SSE（原121+37，原7 SSE保持），24组140Java方法（原20组108+4组32方法），89张详细设计表（原77+12，非最终物理表数）。原P01～P03固定验收基线保持，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)；全部工程NOT_EXECUTED。

[已验收 P01 位置](05-PENDING.md#p01-integration) · [P02 落实与剩余责任](05-PENDING.md#p02-integration) · [R10](05-PENDING.md#r10) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)
