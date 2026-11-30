# QSP V4｜总目录与功能导航

> 原 P01 HUMAN_PASS 历史保留；本次共同基础定向更新已获 Human 正式验收 `HUMAN_PASS`，Codex 独立审核 PASS_WITH_NOTES 及 N01/N02 收口记录见 [README](00-README.md#current-work)。[PENDING](05-PENDING.md#p01-integration) 记录 R01～R10 部分落实及剩余责任，全部技术待验保留。P02 Market + Strategy 已完成正式编制，待 Codex 独立审核及 Human 验收。下列为现有正文与后续功能导航，不代表七模块已落实或具备开发资格。未编制模块仅提供共同骨架及决议入口。

## 工作指南与总体设计

| 文档 | 简介 |
| --- | --- |
| [README｜工作说明与协作章程](00-README.md) | 三方合作、授权、维护、聊天衔接及当前工作。 |
| [SYSTEM｜系统设计](02-SYSTEM.md) | 工程结构、共同协作、通用接口、安全及恢复。 |
| [DATABASE｜数据库设计](03-DATABASE.md) | 核心对象、所有权、数据关系及事务约束。 |
| [DEVELOPMENT｜开发指南与验收](04-DEVELOPMENT.md) | 手册编制、未来代码路线、实施方案与验证。 |
| [PENDING｜待落实决议](05-PENDING.md) | 临时事项索引、生效边界、最新已确认待落实规则及技术责任。 |
| [R10｜多交易对独立运行与公共账户架构](05-PENDING.md#r10) | 公共首页/工作窗口、公共资金、BNB、独立 NAV、结束交接及遗留责任、回测及模拟周期、落实路线及待验。 |

## 业务功能

P01 共同基础定向更新已验收。P02 两模块正文、集中候选数据及详细验收已编制待审；P03/P04 五模块仍为计划，先查共同骨架与已确认规则。模块正文建立后直接替换计划导航。

| 模块 / 计划阶段 | 主要功能 | 当前可查资料 |
| --- | --- | --- |
| [Market / P02](modules/MARKET.md)（已编制待审） | [行情身份/质量](modules/MARKET.md#quality) · [需求](modules/MARKET.md#demands) · [来源与恢复](modules/MARKET.md#sources) · [缓存与持久化](modules/MARKET.md#storage) · [固定输入](modules/MARKET.md#fixed-input) · [价格证据](modules/MARKET.md#prices) · [图表](modules/MARKET.md#chart) | [数据](03-DATABASE.md#market-data) · [验收](04-DEVELOPMENT.md#p02-market-verification) |
| [Strategy / P02](modules/STRATEGY.md)（已编制待审） | [策略库](modules/STRATEGY.md#strategy-library) · [快照](modules/STRATEGY.md#snapshots) · [控制](modules/STRATEGY.md#control) · [组件](modules/STRATEGY.md#components) · [算法](modules/STRATEGY.md#algorithms) · [组合](modules/STRATEGY.md#signal-groups) · [机会](modules/STRATEGY.md#opportunities) · [固定止盈](modules/STRATEGY.md#fixed-profit) · [浮动止盈](modules/STRATEGY.md#trailing-profit) · [止损](modules/STRATEGY.md#stop-loss) · [正式轮](modules/STRATEGY.md#evaluation) · [历史与打印](modules/STRATEGY.md#history) | [数据](03-DATABASE.md#strategy-data) · [验收](04-DEVELOPMENT.md#p02-strategy-verification) |
| Portfolio / P03 | 每交易对独立实盘周期、公共资金归属及本金授权、冻结摘要、本金与现金盈利、预算/预占/容量、份额、双成本、止损价格反算、N2、独立实际资产 NAV 与风险 | [数据对象](03-DATABASE.md#portfolio-data) · [R01](05-PENDING.md#r01) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Trading / P03 | 自动买卖、止损及接管撤核、人工卖出、单张取消、订单/Fill/费用、N1、共同模拟执行、遗留订单责任、控制与未知恢复 | [数据对象](03-DATABASE.md#trading-data) · [R01](05-PENDING.md#r01) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Account / P03 | 公共首页、稳定账户绑定与凭据、来源、公共资产核清及遗留订单、N3、无 Fill 资金流、可靠交付 | [数据对象](03-DATABASE.md#account-data) · [R01](05-PENDING.md#r01) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R10](05-PENDING.md#r10) |
| Backtest / P04 | 同交易对数据集、单任务单交易对及固定配置、全程序单历史槽、执行取消、恢复、同币种结果与比较 | [数据对象](03-DATABASE.md#backtest-data) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |
| Shadow / P04 | 每交易对单活动模拟周期、初始化与首次启动、应用快照及人工操作、资金调整、运行/暂停与双开关、实时判断打印、结束与恢复 | [数据对象](03-DATABASE.md#shadow-data) · [R03](05-PENDING.md#r03) · [R05](05-PENDING.md#r05) · [R06](05-PENDING.md#r06) · [R07](05-PENDING.md#r07) · [R08](05-PENDING.md#r08) · [R09](05-PENDING.md#r09) · [R10](05-PENDING.md#r10) |

## 开发快捷入口

**系统与正确性**

- [模块职责与依赖](02-SYSTEM.md#module-boundaries) · [共同生命周期](02-SYSTEM.md#lifecycle) · [资源顺序及未知恢复](02-SYSTEM.md#coordination)
- [HTTP 与 SSE](02-SYSTEM.md#http) · [公共首页与工作窗口](02-SYSTEM.md#workspaces) · [本机安全](02-SYSTEM.md#security) · [启动与恢复](02-SYSTEM.md#recovery)
- [REAL 周期](02-SYSTEM.md#real-lifecycle) · [留存](02-SYSTEM.md#retention) · [全程序资源](02-SYSTEM.md#resources) · [遗留订单数据骨架](03-DATABASE.md#legacy-data)
- [核心对象关系](03-DATABASE.md#relationships) · [精确数值与时间](03-DATABASE.md#data-semantics) · [关键事务](03-DATABASE.md#transactions)

**开发与验收**

- [V4 编制路线](04-DEVELOPMENT.md#documentation-roadmap) · [未来代码路线](04-DEVELOPMENT.md#development-roadmap) · [P01 已验收位置](05-PENDING.md#p01-integration) · [P02 编制及剩余责任](05-PENDING.md#p02-integration) · [R10 完整待落实规则](05-PENDING.md#r10)
- [编码前实施方案](04-DEVELOPMENT.md#implementation-plan) · [验收覆盖](04-DEVELOPMENT.md#acceptance) · [X 联合覆盖](04-DEVELOPMENT.md#cross-coverage) · [开放合同与待验](04-DEVELOPMENT.md#open-items) · [决议待验责任](04-DEVELOPMENT.md#decision-verification) · [REAL 启用门槛](04-DEVELOPMENT.md#real-gate)

**协作**

- [三方章程](00-README.md#cooperation) · [文档维护](00-README.md#maintenance) · [新会话衔接](00-README.md#handoff) · [当前工作](00-README.md#current-work)
