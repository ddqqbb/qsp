# Backtest｜一次测试多份策略

[功能目录](README.md#functions) · [选择测试范围和策略](#select) · [确认并登记多策略任务](#register) · [查看任务与子运行进度](#progress) · [领取并初始化子运行](#claim) · [取消单项或整批任务](#cancel)

[接口约定](README.md#http) · [任务与子项](../../database/BACKTEST.md#task) · [历史执行](EXECUTION.md#position)

<a id="select"></a>

## BT-06　选择测试范围和策略

选一份[可用集](DATASET.md#access)，默认整个区间。「调整区间」默认收起，展开可改 `[A,E)`，收起仍保留并摘要显示。两端对齐整秒且位于同一集内，至少一秒。完整自然日可简显上海日期，确认始终列准确两端和终点不含。换集明确显示新范围待核，禁止静默裁剪。每份策略独立一项，整批只填一次公共条件。

本人点「查看确认单」。缺规则时点「准备规则并查看确认单」，由 [Market](../market/SOURCE.md#rules) 在公开预算内办理，受限或失败显示等待与重试条件。原用途、交易对和表单仍一致才自动开预览，不自动确认。

POST `J/preview`，`previewTask` 接收以下选择，返回原条件、逐项可用性及确认依据。无排队、下载、永久配置、模拟资金或执行资格。

| 字段 | 预览及确认均核 |
| --- | --- |
| `datasetId,contentIdentity,fromUs,toUs` | 原文件完整性、实际测试秒数、[计划点数](EXECUTION.md#clock)、可用前段、质量和限制 |
| `sources[]` | 本人顺序，至少一份不同身份的同交易对已保存可用源。逐项带 `sourceId,sourceRevision`，核源名、完整参数、格式和算法版本、可执行性及金额止损适用性 |
| `settings,ruleRef,ruleRevision` | [模型条件](../trading/SIMULATION.md#model)全字段。显示 X、B、容量、费率、本金亏损阈值 T、间隔、网格、量价和金额限制、费用单位、直接成交假设及止损按固定价可能低估跳跌损失和回撤的提示、规则来源与核实时刻、模型及程序版本。未证当日适用的规则明列本次假设 |
| `requirements[],issues[],canConfirm`（输出） | Strategy 逐项[声明需求](../strategy/INDICATORS.md#requirements)，Market 核实际覆盖。列全体冲突、起始可算性、临时值和可能未知。合法短样本与坏输入分开 |

`sourceId` 即源库的 `strategyId`。显示将创建的项目数及原顺序。更改实质条件使旧预览失效。任一不合格整批挡住，不自动改参、剔除、拆批或重排。仅当全部合格才给可用凭据。`fromUs,toUs` 对应任务 `start_at,end_at`，选区左端就是计划锚点。`intervalUs` 对应 `schedule_interval`，均为微秒。源身份写入子项 `source_strategy_id`。单笔预算与容量分别为 `buy_budget`、`capacity`。

<a id="verify-select"></a>

**验收**

X=B=500、容量 3 在其他条件合格时可登记。第三项启用金额止损 500 则三项都不入队。相同名称不同身份可选，重复同一源拒绝。缩到一秒再折叠，确认仍是一秒。

<a id="register"></a>

## BT-07　确认并登记多策略任务

POST `J`，`CREATE_TASK` 传完整选择、原预览与本人确认。`registerTask` 返回 `taskId,queueOrder,runs[{runId,ordinal}],operationId` 及[原回执](README.md#receipt)。

1. 先核原操作，按原内容复用已成结果或保护未决。新执行在事务外核文件和版本，短事务依[顺序](../../database/BACKTEST.md#backtest-slot)取得稳定登记资源，分配严格递增登记序。正执行的子项不长期持库锁。锁 [BACKTEST_SLOT / GLOBAL](../../database/BACKTEST.md#backtest-slot)，新语句核 `lastQueueOrder` 及公用行原修订，仅推进登记序和行修订，不变更在用授予。
2. 核任务及全部子项、数据集头、原内容和各自实际引用。按稳定源键逐一调用 [fixSavedConfig](../strategy/APPLICATION.md#fix)，按本人顺序还原。核规则及能力，实变退回重看。只改数据集显示名不换内容。
3. 公共条件固定一次。每项保独立完整配置、原名称、版本、节点和算法、序号、`businessRunId=runId` 与本项引用。全部 QUEUED、排队引用、登记序、成员修订和回执同成同败。此时尚无 Strategy 运行、应用快照、Portfolio 本金或执行权。每项取得一份从排队开始的持久引用，连同原集引用修订一并提交。子项从准确父任务取交易对、集及内容身份，按本项消费身份定位引用。按 `(BACKTEST,TASK_MODEL,taskId)` 复用原模型，不能把任务号当运行号。

<a id="verify-register"></a>

**验收**

确认前删改源，整批回滚无空任务、孤立引用或提前初始化。确认后源改删，仍按原配置执行。提交已成响应断开，读原键只得原一批。本人以新操作明确另测相同组合，各自独立排队。

<a id="progress"></a>

## BT-08　查看任务与子运行进度

GET `J` 按交易对，可筛状态、创建时段、数据集，按创建时间与身份倒序。GET `J/{taskId}` 按原序列出子项，成员多时同一修订分页。`readTask` 返回原条件、登记时间、整批取消范围、各阶段数量、终结覆盖、清理状态和各项原操作入口。不泄露别的窗口队列。

| 子项阶段 | 本人可见 |
| --- | --- |
| QUEUED | 原序号和策略、等待或受限原因、取消是否已登记 |
| ACTIVE | 初始化结果、已可靠推进边界、最近可靠段的覆盖、已成轮数、总计划、资源等待和待核范围 |
| CLOSING | 实际停止位置、已封和未清部分。尚无可靠结局不得显示已结束 |
| TERMINAL | 完成、取消或失败，准确原因、截止及[结果可用性](RESULT.md#detail)，与读取成功分别显示 |

任务状态从全体子项和取消意图派生，全体可靠终结才结束。关页面不影响执行。无运行中换策、改参、暂停续跑、方向开关、人工交易、锁仓、实时打印或推送。按原成员修订、身份、顺序及范围全量核覆盖和封闭，不以总数、末序号或本页推断完整。即使某项可靠取消或失败，全体已终结也可以结束，逐项结局不改。

<a id="verify-progress"></a>

**验收**

两项已结束、一项取消登记、一项未开始，不能显示整批完成。进度读失败保留上次可靠位置及时间，不能按排队时长推算。结束后才出现[整批清理](CLEANUP.md#task)资格。

<a id="claim"></a>

## BT-09　领取并初始化子运行

`claimNext` 在[全程序唯一历史槽](../../database/BACKTEST.md#backtest-slot)内按 `queueOrder,ordinal` 取最早合格项。排除可靠终结和已封取消。槽、队头或授予未明先核原键，不能绕过。无抢占租约、插队或每项线程。初始化及各段核当前子运行、`grantRevision` 和 `executionEpoch`，公用行修订因新登记变化不撤销原授予。无可靠位置或冲突时不能补建。

- `initializeRun` 核原执行已停止、同一授予代次、队列资格、取消、版本、实际文件和持久引用。预先检查、锁后重核。暂缺资源等待，已证无法执行走[失败收口](EXECUTION.md#failure)。
- `initKey` 取 `(BACKTEST,INIT,businessRunId)`，仅核本子项一次，同一事务固定槽授予、执行者和位置，Strategy 引用原固定配置建立运行与计划，Portfolio [初始化独立本金](../portfolio/SIMULATION.md#initialize)。USDT=X，基础币、持仓、已用名额为零，初始权益 X。按子运行在内存初始化回测统计，高点 1、最大回撤 0。各方原回执、ACTIVE 和首点未完成同时生效。
- 未证提交不准下发首轮。原执行权与临时工作资源分开，实际持有者才可推进或交还。单项可靠终结后再领取下一项。

<a id="verify-claim"></a>

**验收**

甲任务两项早于乙任务，列表倒序不改变甲一、甲二、乙一的执行序。甲一收益不进入甲二。两个执行者同时领取仅一人成立，授予回包丢失不加第二笔本金。

<a id="cancel"></a>

## BT-10　取消单项或整批任务

POST `J/{taskId}/cancel/preview` 和 POST `J/{taskId}/cancel`，`CANCEL_TASK` 按 `targetKind=TASK` 不带子项，或 `RUN` 必带同批 `runId`。显示实际未完成员、阶段、可靠进度、未决、可能保留的仓和已成交范围。确认带原范围、修订和接受依据，目标或影响实变重新预览。返回原登记、逐项停止及待核部分。

`cancelOriginal` 与领取、段提交和终结串行。整批封住未完范围，单项只封本项。已成结局保持。未初始化且原尝试已封，直接按取消终结，只放本项无依赖引用。已领取则通知停止，按实际可靠段界截断，不能按点击或回复时间推算。

段提交在先保留整段。取消先成立时拒绝后续段写入，丢弃未提交计算，停止推进。结果未知先核原效果。由 [finishRun](EXECUTION.md#finish)逐项固定结果，登记成功不代表全部已停。

<a id="verify-cancel"></a>

**验收**

只预览仍可执行。领取先成与取消先成分别有一份或零份资本。整批取消时已完成项不改，未领取项无收益值，活动项保已成旧成交。换子项重放原键冲突。最后一项截止提交未知，整批仍待核。
