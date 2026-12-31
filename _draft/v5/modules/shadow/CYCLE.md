# Shadow｜创建、首启与控制

[功能目录](README.md#functions) · [查看实时模拟资格](#current) · [确认创建模拟周期](#create) · [首次启动实时模拟](#start) · [控制模拟运行与切换策略](#control)

[窗口入口](README.md#http) · [活动头](../../database/SHADOW.md#shadow-active) · [运行](EXECUTION.md#inputs) · [结束](ENDING.md#normal)

<a id="current"></a>

## SH-01　查看实时模拟资格

GET `C/current`。`readCurrent(symbol)` 以窗口交易对取稳定活动头及同一修订的原周期、控制与限制。返回 `qualificationRevision,ownerRunId?,ownershipKnown,lifecycle?,control?,availableActions[],pendingParts[],readAtUs,reasons[]`。仅能证明空闲时提供新建。取得或释放结果未知保待核。核原创建操作可以早于取得周期 ID。 `qualificationRevision` 来自 `SHADOW_ACTIVE` 行修订，空值须有空闲证明，不读取实盘资格。

| 实际状态 | 页面动作 |
| --- | --- |
| 空闲已证 | 新建或看历史。空闲修订持续有效至实际变更 |
| 待启动 | 看准备情况、调整方向、换策、首次启动或结束，无正式轮和人工卖出 |
| 已启动 | 看原控制、方向、权限及独立限制。暂停和待本人恢复均占原位置 |
| 结束中 | 只查原进度和仍可办理的结束事项。已证账损坏且无法完成原正常意图时，沿原入口另行确认[放弃成绩并结束](ENDING.md#abnormal)，不能新启或释放给他人 |
| 终态已证 | 由[原周期及历史](RESULT.md#history)读取，当前资格另按头判断 |

同币实盘、历史任务与实时模拟资格互不替代。只共享相容的公开值。新周期不继承旧资金、持仓、计划、权限或成绩。头缺损、归属矛盾、旧提交未明均不按空闲修补。正常终结和本人放弃成绩均只释放原授予。整删旧周期不释放第二次，活动头仍保留。迟到的创建、首启、控制或结束先核原操作、归属及代次，原行已清或在删均不得补建、借后任资格执行或回填原首启。

<a id="verify-current"></a>

**验收**

两窗口见同币空闲修订 8，先创建改 9，另一份过期。释放改 10 后删除旧历史，修订 8 仍不能创建。修订 11 已授乙时重放甲的创建和首启，仅按原回执给甲的实际效果。列表读取失败不出现空闲新建许可。其他交易对按各自头核。

<a id="create"></a>

## SH-02　确认创建模拟周期

POST `C/preview`，选择同币一份已保存源 `strategyId,sourceRevision`，带 `qualificationRevision,settings,ruleRef,ruleRevision`。[固定模型](../trading/SIMULATION.md#model)由 `validateModel` 核全部资金、容量、止损、本金亏损阈值、间隔、买卖费率、规则和精度。只需公开实时行情。规则不足本人可明确[准备规则](../market/SOURCE.md#rules)，成功且原表单未变才自动开只读确认单。

展示 X、T、预算、容量、费率、源参数和算法版本、模型与规则来源、核实时点、量价网格和限制、费用单位、本轮直接成交和固定止损按止损价结算的假设及跳跌偏差、默认双开，以及取得本币模拟资格后还须首次启动。任一不适用列字段原值和原因，不能替本人改预算或策略。

POST `C`，`CREATE_CYCLE` 提交完整选择、空闲预期修订和原确认。`createCycle` 按[创建事务](../../database/SHADOW.md#cycle)核原操作、本币 `SHADOW_ACTIVE` 行及同币未结束成员、原版本和全部条件，同一提交完成以下效果。

1. 固定原周期及唯一初始化键，取得资格，锁定模型、设置、间隔和创建时间。`initKey` 取 `(SHADOW,INIT,businessRunId)`，`modelRef` 取 `(SHADOW,CYCLE_MODEL,businessRunId)`。`buy_budget`、`capacity`、`schedule_interval` 按原设置固定。首启、换策或重入都不重置本金和模型。
2. Strategy 按[固定源](../strategy/APPLICATION.md#fix)创建独立初始快照、控制和默认双开，保待启动，无计划起点。初始快照按原周期、应用修订 1 和 `init_receipts` 定位，待启换策后仍可查。当前应用按运行头取，原买入各沿当时快照。
3. Portfolio [初始化](../portfolio/SIMULATION.md#initialize)本周期 USDT=X、币为零、空仓且名额全可用、初始权益 X 及本金亏损阈值 T。
4. 同记原引用、各方效果与创建回执，返回 `runId,qualificationRevision,cycleRevision,applicationRef,capitalRef,createdAtUs`。资格、应用或资本任一失败全回滚。未知查原效果全集。随后按实际需要准备公开行情，规则更新不能暗换模型。

<a id="verify-create"></a>

**验收**

X=B=500、容量 3 可行，启用金额止损 500 则不行。确认时源变更须重看。创建响应丢失，再查原键只有一份本金和快照。源随后删除不撤回应用。创建后等待一天不产生漏轮。

<a id="start"></a>

## SH-03　首次启动实时模拟

POST `C/{runId}/start/preview` 核原周期和当前修订，列实际应用、初始设置、方向、间隔、行情能力、时钟与未决。仅指标短样本可启动，显示影响。必要基础不可信限制启动。POST `C/{runId}/start`，`START_CYCLE` 带 `qualificationRevision,controlGeneration,applicationRevision`、预期周期修订和原接受依据。

`startCycle` 核原活动资格、待启动、完整初始化、原执行已隔离、实际控制及可信时钟。锁后以服务端实际启动生效时刻 A 为唯一锚，Strategy 同写原计划和启动控制，Shadow 同写已启动及回执。返回 `firstStartAtUs,scheduleRevision,intervalUs,nextScheduledAtUs,control`。不重置方向、不代替判断。未知优先查原起点，不能重设计划。`firstStartAtUs` 取唯一的 `first_started_at`，`intervalUs` 取 `schedule_interval`，均为微秒。重启、切换和暂停不另设起点。

首点 A，后续 `A+n×I`。暂停、恢复、换策、重连、跨日保持原表。启动前的输入可准备指标，不用于本周期直接成交定价。首启回执不证明首点判断已完成，首点是否可判断按[实际输入](EXECUTION.md#inputs)核。

<a id="verify-start"></a>

**验收**

02 秒创建、10 秒首启、I=15 秒，计划为 10、25、40、55 秒。首启前已关闭买入，首点仍关。两次操作并发只设一个起点。响应迟到不按接收时间重排。

<a id="control"></a>

## SH-04　控制模拟运行与切换策略

从原周期进入 Strategy 的[控制](../strategy/CONTROL.md#control)和[应用](../strategy/APPLICATION.md#switch)，沿该模块 R 路径和原回执。Shadow 组织外层生命周期与早序保护，Strategy `applyControl` 或原应用动作核控制代次与影响，同一提交各存实际效果。进场的旧轮、候选和实际成交按先后重核，能证范围的保护性收紧不等无关指标。

| 本人操作 | 生效范围 |
| --- | --- |
| 方向 | 一次提交两个目标布尔值。只开卖仍可自动退出，只开买仍核全部保护。双关运行仍判断并跟踪合格峰值。关卖阻止未生效的自动卖出 |
| 暂停 | 停新轮和新行情峰值，作废旧候选，保可信峰值和仍适用固定止损价。经济、资金和人工权限分别核 |
| [恢复](../strategy/CONTROL.md#resume) | 本人逐周期预览和确认。先证无未决轮、控制和必要输入及资金责任可用。只取原计划未来合法点，不补判断、不解锁，按新一轮价格判断 |
| 换策 | 待启动可换，已启先由本人暂停并核清原轮。选定自动展示对照，按原预算重核。双关不能代替暂停，取消确认保原应用与实际暂停 |

核清原轮时按[实际执行](EXECUTION.md#restart)封闭旧路径。即使没有待办行也须核进程内占用、原事务和效果。暂停、关方向或换策先成阻止旧判断越界写，先成判断保可靠结果，每个动作再核收紧史。已放弃点不得因重开方向或换策重新截取。

同一来源、完整配置、格式和算法版本等同才复用当前快照与应用时刻。预览后即便仅改源名也重看。不同来源、变更配置或甲换乙再回甲，新建独立快照。只影响随后新买入，旧仓沿原依据。调方向和换策都不启动或恢复。

<a id="verify-control"></a>

**验收**

暂停前甲已买入，切乙后原仓仍绑定甲。新轮需覆盖当前乙和仍受管的甲。另一窗口已变方向则旧修订提交失败，不能覆盖另一方向。双关时可更新合格峰值，暂停时不更新。首启成功后首点仍可能没有判断。换策与旧轮并发时，即使没有待办行也须先核实旧执行已封闭及真实提交结果。
