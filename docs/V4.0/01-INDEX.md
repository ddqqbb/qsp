# QSP V4｜总目录与功能导航

> P01 基础文档已通过 Human 阶段验收；[PENDING](05-PENDING.md) 记录 V4-R01～R09 已确认待落实规则，在其明确变更范围内暂替代相冲突旧规则。P02 前置产品讨论已收口，正式正文编制尚未启动。 [多交易对架构专项讨论](06-MULTI-SYMBOL.md) A～E、F01～F04 已确认，F05/F06 收口已获 Human 认可；整体架构及 R10 尚未正式确认，P02 继续暂停。以下为当前存在的文档及原拟编制功能范围，不代表多交易对设计已落实。未编制模块暂不提供跳转，不代表该功能已取消或已可实施。当前工作状态见 [README](00-README.md#current-work)。

## 工作指南与总体设计

| 文档 | 简介 |
| --- | --- |
| [README｜工作说明与协作章程](00-README.md) | 三方合作、授权、维护、聊天衔接及当前工作。 |
| [SYSTEM｜系统设计](02-SYSTEM.md) | 工程结构、共同协作、通用接口、安全及恢复。 |
| [DATABASE｜数据库设计](03-DATABASE.md) | 核心对象、所有权、数据关系及事务约束。 |
| [DEVELOPMENT｜开发指南与验收](04-DEVELOPMENT.md) | 手册编制、未来代码路线、实施方案与验证。 |
| [PENDING｜待落实决议](05-PENDING.md) | 临时事项索引、生效边界、最新已确认待落实规则及技术责任。 |
| [MULTI-SYMBOL｜多交易对架构专项讨论](06-MULTI-SYMBOL.md) | A～E（含 A02 界面补充）、F01～F04 完整确认，F05/F06 PASS_WITH_NOTES 已认可；[承接路线](06-MULTI-SYMBOL.md#f06)及技术待验。尚无正式 R10，不覆盖 PENDING。 |

## 业务功能

七模块详细文档将在 P02～P04 逐步建立；下列为当前计划导航。已存在的系统、数据及验收入口可先查阅。模块正文建立后，用真实功能链接替换相应计划入口，不累计历史目录。

| 模块 / 计划阶段 | 主要功能 | 当前可查资料 |
| --- | --- | --- |
| Market / P02 | 当前行情图表、历史按需获取、来源与质量、BNB 价格、15m 持久化、缓存及重连 | [数据对象](03-DATABASE.md#market-data) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) |
| Strategy / P02 | 统一策略库、创建编辑复制比较、删除、应用快照及查看、指标信号组件化、控制及机会、固定止盈单参数与浮动止盈、止损、正式判断与实时打印 | [数据对象](03-DATABASE.md#strategy-data) · [R02](05-PENDING.md#r02) · [R03](05-PENDING.md#r03) · [R04](05-PENDING.md#r04) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) |
| Portfolio / P03 | 实盘周期、资金初始化与摘要、本金与现金盈利、预算/预占/容量、份额、双成本、止损价格反算、N2、NAV 与风险 | [数据对象](03-DATABASE.md#portfolio-data) · [R01](05-PENDING.md#r01) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) |
| Trading / P03 | 自动买卖、止损及接管撤核、人工卖出、单张取消、订单/Fill/费用、N1、共同模拟执行、控制与未知恢复 | [数据对象](03-DATABASE.md#trading-data) · [R01](05-PENDING.md#r01) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) |
| Account / P03 | 绑定与凭据、账户来源、周期隔离、N3、无 Fill 资金流、可靠交付及核清 | [数据对象](03-DATABASE.md#account-data) · [R01](05-PENDING.md#r01) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) |
| Backtest / P04 | 数据集、新建回测与固定配置、队列、执行取消、恢复、结果与比较 | [数据对象](03-DATABASE.md#backtest-data) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) |
| Shadow / P04 | 创建启动、应用快照与人工操作、资金调整、运行/暂停与双开关、实时判断打印、终止与恢复 | [数据对象](03-DATABASE.md#shadow-data) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) |

## 开发快捷入口

**系统与正确性**

- [模块职责与依赖](02-SYSTEM.md#module-boundaries) · [共同生命周期](02-SYSTEM.md#lifecycle) · [资源顺序及未知恢复](02-SYSTEM.md#coordination)
- [HTTP 与 SSE](02-SYSTEM.md#http) · [本机安全](02-SYSTEM.md#security) · [启动与恢复](02-SYSTEM.md#recovery)
- [核心对象关系](03-DATABASE.md#relationships) · [精确数值与时间](03-DATABASE.md#data-semantics) · [关键事务](03-DATABASE.md#transactions)

**开发与验收**

- [V4 编制路线](04-DEVELOPMENT.md#documentation-roadmap) · [未来代码路线](04-DEVELOPMENT.md#development-roadmap)
- [编码前实施方案](04-DEVELOPMENT.md#implementation-plan) · [验收覆盖](04-DEVELOPMENT.md#acceptance) · [开放合同与待验](04-DEVELOPMENT.md#open-items) · [REAL 启用门槛](04-DEVELOPMENT.md#real-gate)

**协作**

- [三方章程](00-README.md#cooperation) · [文档维护](00-README.md#maintenance) · [新会话衔接](00-README.md#handoff) · [当前工作](00-README.md#current-work)
