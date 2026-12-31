# Shadow｜实时模拟

[功能目录](#functions) · [页面协议](#http) · [原结果](#receipt) · [数据分卷](../../database/SHADOW.md#ownership) · [开发与验证](#delivery) · [全局索引](../../01-INDEX.md#shadow)

在交易对窗口用公开实时行情和虚拟本金观察一份策略，支持本人干预。创建固定本场条件并占本币模拟资格，首次启动才有判断时间表。本人可查看原操作、结束本场并独立查看历史。

**边界。** 本模块组织交易对活动资格、周期、实际处理顺序、恢复与结束。只经普通 Java 方法使用 Market 的公开值、Strategy 的配置与判断、Trading 的[直接成交](../trading/SIMULATION.md#model)、Portfolio 的[虚拟资本](../portfolio/SIMULATION.md#initialize)。沿[允许依赖](../../02-SYSTEM.md#modules)执行。不调用 Backtest 或 Account，不经间接路径取密钥、私有余额、签名、真实发撤资格、公共资金或遗留。无真实账户也可用。

<a id="functions"></a>

## 功能目录

| 功能 | 查阅重点 | 验收 |
| --- | --- | --- |
| [SH-01 查看实时模拟资格](CYCLE.md#current) | 同币唯一活动位置 | [验收](CYCLE.md#verify-current) |
| [SH-02 确认创建模拟周期](CYCLE.md#create) | 固定模型、独立应用和本金 | [验收](CYCLE.md#verify-create) |
| [SH-03 首次启动实时模拟](CYCLE.md#start) | 首启核实际方向和计划起点 | [验收](CYCLE.md#verify-start) |
| [SH-04 控制模拟运行与切换策略](CYCLE.md#control) | 核原轮、旧仓与自动权限 | [验收](CYCLE.md#verify-control) |
| [SH-05 取得本轮实时输入](EXECUTION.md#inputs) | 进程内排他、前序及首次 F | [验收](EXECUTION.md#verify-inputs) |
| [SH-06 推进模拟交易和持仓](EXECUTION.md#dispatch) | 判断免写或一次提交，逐笔先卖后买，核初绑和买入条件 | [验收](EXECUTION.md#verify-dispatch) |
| [SH-07 办理人工操作](EXECUTION.md#manual) | 锁整笔、按确认价卖一笔合法全量 | [验收](EXECUTION.md#verify-manual) |
| [SH-08 观察当前周期与判断日志](EXECUTION.md#monitor) | 区分进程进度、可靠进度、在算和未决，核通知与临时打印 | [验收](EXECUTION.md#verify-monitor) |
| [SH-09 断线与重启后接续](EXECUTION.md#restart) | 封旧写、核原判断及逐笔成交、自动与人工分别核权 | [验收](EXECUTION.md#verify-restart) |
| [SH-10 正常结束模拟周期](ENDING.md#normal) | 核已成事实、保留余仓并封闭执行 | [验收](ENDING.md#verify-normal) |
| [SH-11 放弃成绩并结束](ENDING.md#abnormal) | 复用结束预览及确认，仅已证本场账损坏且无法可靠给出成绩时由本人选择 | [验收](ENDING.md#verify-abnormal) |
| [SH-12 查找已结束周期](RESULT.md#history) | 按真实终态和结束时点读 | [验收](RESULT.md#verify-history) |
| [SH-13 查看固定成绩与干预记录](RESULT.md#detail) | 分清正常受限与整场放弃，后者只查原材料 | [验收](RESULT.md#verify-detail) |
| [SH-14 删除完整模拟周期](RESULT.md#delete) | 另行确认，整行清除并保原操作，隔离后任 | [验收](RESULT.md#verify-delete) |

<a id="http"></a>

## 页面协议

`C` 表示 `/api/shadow/{symbol}/cycles`。按方法及完整路径先认 `cycles,operations,current,history,preview,start,end,delete`。当前和历史固定段永不作为周期 ID。`runId` 即 `scope={purpose:SHADOW,businessRunId:runId}` 的原周期。跨模块沿 [Strategy](../strategy/README.md#http)、[Trading](../trading/README.md#http)、[Portfolio](../portfolio/README.md#http) 的原路径和身份。

- 路径仅规范交易对、合法域和不透明 UUID。拒绝二次解码、保留字冲突、跨币跨用途、错父项和正文与路径不符。找不到、过期或无权不改投。按[本机访问](../../02-SYSTEM.md#access)核 Host、精确来源、本人会话、窗口和对象权限，全部 POST 含预览按 JSON、防伪和字段约束处理。
- 按[无损协议](../../03-DATABASE.md#values)传整数、修订、精确金额及 UTC 微秒字符串。区间左闭右开，布尔严格取值。GET、HEAD 和预览仅读本地已知及必要依赖，不隐式外查、推进、修复或清理。预览可作有界只读核实，无永久业务效果。
- 复合读取用同一只读 REPEATABLE READ 截面或准确可核修订。`Page<T>` 的 `limit` 默认及上限 100、最少 1，`cursor` 绑定作用域、筛选、排序、读取修订及完整末键。失效 409 后重新定位。显示原业务时点、读取时间、覆盖及缺项。打开、恢复可见、本人刷新或操作后按需读取，一资源至多一笔在途。保留上次可信值及时间，旧响应不覆盖新值。必要通知复用[窗口流](EXECUTION.md#monitor)。无普通定时轮询。

<a id="receipt"></a>

## 原结果

GET `/api/shadow/{symbol}/operations/{operationId}`，只查 Shadow 域。方向、换策、人工锁和卖出查原负责方。创建前即有原操作号，响应丢失无需先知道新对象 ID。

1. 命令含 `operationId,symbol,target={action,objectRef},payload`。创建指向本币空闲资格，其余指向原周期并带 scope。`expectedRevision` 对应创建前空闲资格、首启或结束前周期、历史删除前历史修订，其他原版本与成员绑定 `impactRef`。预览返回 `previewRef,expiresAtUs,impactRef,canConfirm,reasons[]` 及依据与实际影响，绑定会话、窗口、本进程与实际周期或空闲资格、执行代次、完整范围和参数。确认带原字段及 `previewRef,confirmation={accepted:true,basisRef:previewRef}` 和必要接受项。后端重核真实影响，过期或实变重看。
2. 核读取权后先查原键、目标、规范内容与效果，同键同内容返回原结果或未决，异内容冲突。新意图才核当前准入，另核业务来源和修订。遵循[原结果](../../02-SYSTEM.md#operation)。`OperationView.data` 按功能列实际对象、`appliedParts[],pendingParts[],observedAt`。创建、启动与资格释放分开，停止与可靠结束分开。原结果与当前对象另读。
3. `APPLIED / NO_CHANGE / REJECTED` 对应 `resultKnown=true`，`PENDING / RESULT_UNKNOWN` 为 false。200 仍看实际状态，202 处理中或待核，409 冲突，422 明确不合格，429/503 仅给有据等待。按原域有界观察，断线、超时、404 和 5xx 不证明未成。重挂不重置期限。[核原提交](../../03-DATABASE.md#unknown)由后端在旧路径封住后执行，页面查询不触发恢复。

四类本人操作按 `operation_id` 查。原空闲资格、创建前目标、预期修订、影响与确认按动作在 `command` 核实。`runId` 对应 `business_run_id`，创建丢响应时仍可凭原操作查询。`parts` 分列实际效果和未清范围，`observed_at` 只随有证变化记录。原正常意图和另行确认的[放弃成绩](ENDING.md#abnormal)分别查，自动模拟动作不计为本人操作。`END_CYCLE` 的 `data` 分列 `mode,priorEndOperationId?,terminalKind?,stopKnown,releaseKnown,coverage,unresolved` 及适用接受范围，首启取实际操作效果。

**先正常停止，后另行放弃成绩。** 仅当原正常操作 N 已可靠停止、正常结算确实无法完成，且本人另行确认的操作 A 已可靠终结时，按原操作号分别返回下表。N、A 代指两个不同的操作号。

| 原号查询 | N | A |
| --- | --- | --- |
| `mode` | `NORMAL` | `ABNORMAL` |
| `status / resultKnown` | `APPLIED / true` | `APPLIED / true` |
| `stopKnown` | true，原停止已生效 | true，承接同一次停止 |
| `releaseKnown` | false | true |
| `terminalKind` | 省略 | 放弃成绩终态 |
| `priorEndOperationId` | 省略 | N 的原操作号 |
| 页面显示 | 模拟已停止，正常结算未完成，已另行确认放弃成绩。 | 已放弃本场成绩，模拟周期已结束，模拟资格已释放。 |

N 的 `APPLIED` 只确认原停止。从原 `parts` 取已证停止效果列入 `appliedParts`，在 `reasons` 说明正常结算未完成及另行放弃的原因，`coverage` 和 `unresolved` 如实列明范围。不得将缺项展示为仍在生成成绩。`releaseKnown` 只说明本操作是否有已证释放效果，N 返回 false 不代表当前资格仍被占用。仅 A 承担终结和释放。不得单凭 HTTP 200、`APPLIED` 或当前活动头判断成绩和释放。直接放弃无前次意图，省略 `priorEndOperationId`。

`DELETE_CYCLE` 只向已结束的原周期开放。用[原操作查询与继续删除](../../02-SYSTEM.md#continue-deletion)区分删除阶段、五态及已证效果。清理完成仍可按原操作号核创建资格与必要初始化、实际首启、结束意图与接受、原释放及实际删留，不依赖已删周期行。

<a id="delivery"></a>

## 开发与验证

前端可先用待启、双关、已暂停、重启待恢复、原成交待核、账损坏待本人决定、已放弃成绩、清理中断及末验丢回包等本地样例走实际路径。后端分活动头、输入固定、直接成交、原经济和封闭逐项验证。用可控制的接收、发布及提交次序核先后，验证重启隔离、同币并发、保护性收紧和新旧周期清理竞争。同币实盘、历史执行位置与 [SHADOW_ACTIVE](../../database/SHADOW.md#shadow-active) 互不排斥。新周期已创建后重放旧释放及清旧历史，不得影响新持有人或重置资格修订。

**周期详情 Mock。** 让 [SH-08](EXECUTION.md#monitor) 与 [ST-17](../strategy/CONTROL.md#state) 读取同一模拟周期。用 `progress.lastCompletedUs` 表示 10:27:00，`lastProcessCompletedUs` 表示 10:30:45。下一点 10:31:00 开算时才给 `inFlightScheduledAtUs`，结束后撤下。分别模拟以下返回，时间按同一时区展示，传输仍用 UTC 微秒。

- `COMPLETED_IN_MEMORY` 仅更新本进程观察，不显示已提交、轮号或成交。`COMMITTED` 无候选仍可能有可信升峰，有候选也要另查每笔成交。
- 另在 10:30:50 断电。重启后普通时间未保留，可靠点仍为 10:27:00。已证无未决且无留存明细才解释为 `NOT_RETAINED`，不能显示为失败、未执行或可重试。`PENDING` 和 `UNKNOWN` 另列原据及限制，待本人恢复时不猜下一点。
- 页面按原状态与历史解释两种无候选的进程结果，不把 Java 阶段另加为 HTTP 字段。切页、重连、旧执行同修订迟回不得回填临时值，关闭打印不影响业务。

**结束回执 Mock。** 先演示 N 已停止、仍在收尾，再以已证账损坏且无法结算为前提，分别模拟取消放弃预览、A 回滚、A 提交未明和 A 已成丢回包。仅在核实 A 已成后按[两份原结果](#receipt)逐字段展示。换窗、重启和整删后交换查询次序，原号仍返回各自效果。验证旧响应不会把 N 显示为正常结算成功，或覆盖同币后任的当前资格。

按[工程验收](../../04-DEVELOPMENT.md#checks)验证实际接口、精度、权限、并发、资源与故障。验证共存时周期身份隔离、共用资源受限和独立故障处理。模拟结果不放行[实盘启用](../../04-DEVELOPMENT.md#real-gate)。
