# QSP V4｜总目录与功能导航

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12 及 R13-1～5 各阶段已获 Human 验收，R13 整体未最终验收（见[WORKFLOW](06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

<a id="reading"></a>

## 阅读入口

| 文档 | 主要用途 |
| --- | --- |
| [README](00-README.md) | 协作章程、文档标准 |
| [WORKFLOW](06-WORKFLOW.md#checkpoint) | 最新停点、有效确认及授权 |
| [SYSTEM](02-SYSTEM.md) | 工程与共同协议、事务、生命周期、安全 |
| [DATABASE](03-DATABASE.md) | 逐表设计、约束、关系及事务 |
| [DEVELOPMENT](04-DEVELOPMENT.md) | 编制/开发路线、设计门槛、实施与验收 |
| [联合主定义导航](#joint-contract-navigation) | 跨owner实际正式入口，不定义业务合同或管理决议 |

从具体功能开始：

| 业务模块 | 正式功能入口 | 数据 |
| --- | --- | --- |
| Market | [公开行情与价格证据](modules/market/README.md#functions) | [数据](03-DATABASE.md#market-data) |
| Strategy | [策略、正式判断与控制](modules/strategy/README.md#functions) | [数据](03-DATABASE.md#strategy-data) |
| Account | [账户、按需资产、真实来源与安全](modules/account/README.md#functions) | [数据](03-DATABASE.md#account-data) |
| Portfolio | [公共资金、运行经济与风险](modules/portfolio/README.md#functions) | [数据](03-DATABASE.md#portfolio-data) |
| Trading | [接纳、执行、事实与生命周期](modules/trading/README.md#functions) | [数据](03-DATABASE.md#trading-data) |
| Backtest | [独立历史数据集与任务](modules/backtest/README.md#functions) | [数据](03-DATABASE.md#backtest-data) |
| Shadow | [实时模拟周期](modules/shadow/README.md#functions) | [数据](03-DATABASE.md#shadow-data) |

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

<a id="joint-contract-navigation"></a>

## 联合业务主定义导航

本节仅提供跨owner入口，不重复定义合同。以各实际功能、SYSTEM及DATABASE为正式主定义，原验收和技术待验见DEVELOPMENT；原决议及移除依据见[WORKFLOW收口记录](06-WORKFLOW.md#p05-close)；历史由固定Git追溯；本导航不承接决议管理。

<a id="joint-real"></a>

- **REAL周期与结束**：[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)～[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[ST-20](modules/strategy/CONTROL.md#st-20)～[ST-24](modules/strategy/CONTROL.md#st-24)、[AC-22](modules/account/RECOVERY.md#ac-22)。

<a id="joint-source-config"></a>

- **源策略与快照**：[ST-01](modules/strategy/CONFIG.md#st-01)～[ST-17](modules/strategy/APPLICATION.md#st-17)、[PF-14](modules/portfolio/POSITION.md#pf-14)～[PF-16](modules/portfolio/POSITION.md#pf-16)、[TR-01](modules/trading/FACTS.md#tr-01)、[BT-12](modules/backtest/TASK.md#bt-12)、[SH-04](modules/shadow/CYCLE.md#sh-04)。

<a id="joint-control"></a>

- **正式控制、执行资格**：[ST-18](modules/strategy/CONTROL.md#st-18)～[ST-24](modules/strategy/CONTROL.md#st-24)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)、[TR-05](modules/trading/EXECUTION.md#tr-05)～[TR-13](modules/trading/EXECUTION.md#tr-13)、[SH-09](modules/shadow/EXECUTION.md#sh-09)～[SH-13](modules/shadow/EXECUTION.md#sh-13)。

<a id="joint-components"></a>

- **纯指标与信号**：[ST-25](modules/strategy/BUY.md#st-25)～[ST-37](modules/strategy/BUY.md#st-37)、[MK-13](modules/market/INPUT.md#mk-13)～[MK-16](modules/market/INPUT.md#mk-16)、[PF-12](modules/portfolio/POSITION.md#pf-12)～[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)。

<a id="joint-stop-loss"></a>

- **预定价格止损**：[ST-42](modules/strategy/STOP-LOSS.md#st-42)～[ST-45](modules/strategy/STOP-LOSS.md#st-45)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-11](modules/trading/EXECUTION.md#tr-11)～[TR-13](modules/trading/EXECUTION.md#tr-13)。

<a id="joint-market"></a>

- **行情、来源、图表**：[MK-01](modules/market/CHART.md#mk-01)～[MK-22](modules/market/PRICE.md#mk-22)、[BT-01](modules/backtest/DATASET.md#bt-01)～[BT-09](modules/backtest/DATASET.md#bt-09)。

<a id="joint-history"></a>

- **正式判断与历史**：[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-59](modules/strategy/HISTORY.md#st-59)、[BT-16](modules/backtest/EXECUTION.md#bt-16)～[BT-27](modules/backtest/RESULT.md#bt-27)、[SH-08](modules/shadow/EXECUTION.md#sh-08)～[SH-18](modules/shadow/RESULT.md#sh-18)。

<a id="joint-profit"></a>

- **完整经济及止盈**：[PF-20](modules/portfolio/ECONOMICS.md#pf-20)～[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[ST-38](modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](modules/strategy/STOP-LOSS.md#st-45)、[TR-06](modules/trading/EXECUTION.md#tr-06)～[TR-13](modules/trading/EXECUTION.md#tr-13)。

<a id="joint-capital"></a>

- **公共资金与运行授权**：[PF-05](modules/portfolio/CAPITAL.md#pf-05)～[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)～[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[TR-05](modules/trading/EXECUTION.md#tr-05)～[TR-09](modules/trading/EXECUTION.md#tr-09)、[AC-04](modules/account/SOURCE.md#ac-04)、[AC-22](modules/account/RECOVERY.md#ac-22)。

<a id="joint-fees"></a>

- **公共BNB与真实费用**：[MK-20](modules/market/PRICE.md#mk-20)～[MK-22](modules/market/PRICE.md#mk-22)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[TR-01](modules/trading/FACTS.md#tr-01)～[TR-04](modules/trading/FACTS.md#tr-04)、[AC-22](modules/account/RECOVERY.md#ac-22)。

<a id="joint-nav"></a>

- **独立NAV与风险**：[PF-17](modules/portfolio/RISK.md#pf-17)～[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-01～03](modules/portfolio/ECONOMICS.md#pf-01)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[实际资产证据](modules/account/RECOVERY.md#ac-22)。

<a id="joint-legacy"></a>

- **E05独立遗留订单/资产交接、本人处理与安全清理**：[TR-23](modules/trading/LEGACY.md#tr-23)～[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-31](modules/trading/QUERY.md#tr-31)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)～[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[AC-22](modules/account/RECOVERY.md#ac-22)。

<a id="joint-reconciliation"></a>

- **按需资产、真实事实及独立恢复**：[AC-01](modules/account/SOURCE.md#ac-01)、[AC-04](modules/account/SOURCE.md#ac-04)、[AC-05](modules/account/SOURCE.md#ac-05)、[AC-17](modules/account/SOURCE.md#ac-17)～[AC-18](modules/account/SOURCE.md#ac-18)、[AC-22](modules/account/RECOVERY.md#ac-22)、[AC-11](modules/account/RECOVERY.md#ac-11)、[AC-20](modules/account/RECOVERY.md#ac-20)、[TR-01～04](modules/trading/FACTS.md#tr-01)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[PF-01～03](modules/portfolio/ECONOMICS.md#pf-01)。普通外部资产流水、差异确认、归属候选及混用解除已退出本阶段主定义。

<a id="joint-backtest"></a>

- **独立数据集与历史执行**：[BT-01](modules/backtest/DATASET.md#bt-01)～[BT-27](modules/backtest/RESULT.md#bt-27)、[TR-14](modules/trading/SIMULATION.md#tr-14)～[TR-17](modules/trading/SIMULATION.md#tr-17)、[MK-17](modules/market/INPUT.md#mk-17)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)。

<a id="joint-shadow"></a>

- **实时模拟周期**：[SH-01](modules/shadow/CYCLE.md#sh-01)～[SH-18](modules/shadow/RESULT.md#sh-18)、[TR-14](modules/trading/SIMULATION.md#tr-14)～[TR-17](modules/trading/SIMULATION.md#tr-17)、[MK-16](modules/market/INPUT.md#mk-16)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)～[PF-19](modules/portfolio/RISK.md#pf-19)。

<a id="planned-modules"></a>

## Account、Portfolio、Trading、Backtest、Shadow

以下为正式模块的功能、验收及数据入口；各阶段固定验收基线与历史见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

| 模块 | 功能、原验收与导航 |
| --- | --- |
| Portfolio | [47功能/737验收/21HTTP含2SSE](modules/portfolio/README.md#functions)，[数据](03-DATABASE.md#portfolio-data) |
| Trading | [36功能/841验收/38HTTP含2SSE](modules/trading/README.md#functions)，[数据](03-DATABASE.md#trading-data) |
| Account | [16功能/408验收/7HTTP含1SSE](modules/account/README.md#functions)，[数据](03-DATABASE.md#account-data)，[联合收口](modules/account/README.md#joint-closure) |


<a id="p04-modules"></a>

| 模块 | 真实功能、验收与数据 |
| --- | --- |
| Backtest | [24功能/153验收/21HTTP](modules/backtest/README.md#functions)；[数据集](modules/backtest/DATASET.md#functions) · [任务](modules/backtest/TASK.md#functions) · [执行](modules/backtest/EXECUTION.md#functions) · [结果/删除](modules/backtest/RESULT.md#functions) · [详细数据](03-DATABASE.md#backtest-data) |
| Shadow | [18功能/108验收/14HTTP](modules/shadow/README.md#functions)；[周期](modules/shadow/CYCLE.md#functions) · [执行](modules/shadow/EXECUTION.md#functions) · [结果/删除](modules/shadow/RESULT.md#functions) · [详细数据](03-DATABASE.md#shadow-data) |

原P04固定验收基线：45功能275本owner验收、37HTTP、55跨owner增补、32Java方法（4新增窄组，原M/T组定向增补），无新增SSE；R12现行BT+SH为42功能261本owner验收、35HTTP、31项原P04范围Java方法。M5、P17、S16、T17项增补见各owner README#p04-integration及[联合验收](04-DEVELOPMENT.md#p04-verification)；[整体删除](02-SYSTEM.md#simulation-history-deletion)、[实际数据关系](03-DATABASE.md#p04-relationships)、[原子集合](03-DATABASE.md#p04-atomic-sets)。

R13-2固定验收基线为222功能、2841项功能级验收、138 HTTP/SSE（7 SSE）、23组135Java方法、72张详细设计表。R13-3保持原功能/接口及验收身份，重构遗留实际存续归属并增加[独立遗留资产表](03-DATABASE.md#table-portfolio-legacy-asset)，现73张详细设计表（均非最终物理表数）；R13-3实际联合自检及正式交付见[WORKFLOW](06-WORKFLOW.md#checkpoint)。原193项退役验收见[逐项处置](04-DEVELOPMENT.md#r13-2-acceptance-disposition)，不重计联合验证行。原P01～P03固定验收基线保持，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)；全部工程NOT_EXECUTED。

R13-3固定正式验收已获Human认可HUMAN_PASS。R13-4固定验收设计：222功能、2864功能级验收（2809主定义＋55原跨owner）、142HTTP/SSE（7 SSE）、23组136Java公开方法、73详细表。新增23项主定义验收及4实际资产HTTP、P原REAL生命周期组新增1只读方法，无新表/组/功能编号或第四用途。实际联合自检和正式交付见[WORKFLOW](06-WORKFLOW.md#checkpoint)，全部工程NOT_EXECUTED。

P06-F01定点接缝：[S真实管理历史](modules/strategy/CONTROL.md#share-management-evidence)、[P真实管理分配及创建回执](modules/portfolio/ECONOMICS.md#share-allocation-work)、[T→P→S可靠初绑](modules/trading/FACTS.md#share-handoff)、[S自动初绑](modules/strategy/APPLICATION.md#initial-share-binding)、[定点联合验收](04-DEVELOPMENT.md#p06-fix-verification)。三原组增3方法，原功能、HTTP/SSE、验收及详细表数保持；独立定点复核及覆盖收口已完成，F01设计层RESOLVED，P06 HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)。

[联合主定义导航](#joint-contract-navigation) · [联合验收](04-DEVELOPMENT.md#p05-joint-verification) · [原待验承接](04-DEVELOPMENT.md#decision-verification) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)


R13-1～5 各阶段均已获 HUMAN_PASS。R13-5现行设计保持222功能、142 HTTP/SSE（7 SSE）、23组136 Java公开方法及73详细表。主定义2827项＋原跨owner 55项＝2882项。按[余量条件](modules/portfolio/POSITION.md#tail-eligibility)、[经济结算](modules/portfolio/ECONOMICS.md#tail-settlement)、[遗留资产](modules/portfolio/LIFECYCLE.md#legacy-tail)及[联合验收](04-DEVELOPMENT.md#tail-review)查阅。
