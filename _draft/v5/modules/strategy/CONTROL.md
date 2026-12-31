# Strategy｜运行控制与实时观察

[策略目录](README.md#functions) · [页面协议](README.md#http) · [数据分卷](../../database/STRATEGY.md#ownership) · [全局索引](../../01-INDEX.md#strategy)

[ST-17 查看运行与持仓状态](#state) · [ST-18 暂停与调整买卖方向](#control) · [ST-19 确认恢复与封闭旧执行](#resume) · [ST-20 观察实时判断日志](#print)

在原实盘或实时模拟周期内控制自动判断。**只想停止新买入时关买即可。需要停止正式观察或换策略时由本人暂停。** 实盘已有订单、既成事实、人工操作及独立保护各按自身条件处理。回测按任务与历史时钟执行，没有手动方向、暂停恢复或实时打印。

<a id="state"></a>

## ST-17　查看运行与持仓状态

### 当前状态与持仓

| 入口与 Java 读取 | 输入 | 返回 |
| --- | --- | --- |
| GET `R/state` · `readRuntime(scope,symbol,view,page)` | 默认 `view=FULL`，可带持仓翻页参数。`CONTROL_SUMMARY` 仅实盘与模拟，不带分页或买入键 | 完整 `StrategyStateView` 或轻量 `ControlView` |
| GET `R/logical-buys/{logicalBuyId}/state` · `readPositionState(scope,symbol,logicalBuyId)` | 核本用途、运行、交易对、原买入及访问权 | 独立返回 `PositionState` 或对应缺项。与[持仓详情](../portfolio/POSITION.md#position)按原买入跳转，不凭同币其他买入补齐 |

按[原运行身份](../../03-DATABASE.md#keys)读取。完整结果含 `symbol, scope, readAtUs, lifecycle, application, plan, progress, control?, positions, restrictions[], streamCursor?, reasons[]`。生命周期由所属业务提供，`application={availability,currentSnapshotId?,fixedConfigRef?,applicationRevision}`。`availability=PRESENT / ABSENT / UNKNOWN`，实盘和实时模拟的 `currentSnapshotId` 按同域运行头的 `application_revision` 关联唯一快照给出，缺行或冲突不猜配，回测给固定子项引用，两者互斥。见[固定依据](APPLICATION.md#snapshots)。游标仅在相应通知确有可证位置时给出。外层可组合有权读取的结果，标明各自时点，不越过[模块方向](../../02-SYSTEM.md#modules)取私表。仅当缺证原因明确时允许部分结果，无法核实目标归属则不交付该对象。

| 视图 | 必要含义 |
| --- | --- |
| `ControlView` | `symbol, scope, lifecycle, mainControl, buyEnabled, sellEnabled, controlGeneration, applicationRevision, executionEpoch, recoveryRequired, revision, readAtUs, restrictions[]`。主控 `RUNNING / PAUSED` 表示设置，未启动、待恢复或受限均可使运行不能执行 |
| `plan` | `intervalUs, scheduleRevision, anchorUs?, nextScheduledUs?`。`intervalUs` 对应 `schedule_interval`，`anchorUs` 取 `schedule_anchor_at`，均保留微秒。待启动无锚点，实际启动才固定，未证下一点不猜。回测使用原测试范围与计划 |
| `progress` | `lastCompletedUs?, lastProcessCompletedUs?, inFlightScheduledAtUs?, pendingRound?, roundClosure, closedThroughUs?, reasons[]`。`roundClosure=NO_PENDING_PROVEN / PENDING / UNKNOWN`，分别表示已证无未决、存在未决、不能确定。区分最后可靠计划点、未明原轮和已封闭范围。没有候选或日志不证明没有处理 |
| `positions` | `Page<PositionState>`，按准确范围与稳定买入键。`scope, symbol, logicalBuyId, bindingStatus, sellBasis?, tracking?, stopPlan?, trigger?, frozenReasons[], revision, readAtUs, reasons[]`。区分原卖出快照或固定引用、跟踪阶段、曾达峰值与当前可信峰值、计划受限与已触发、已挂与已成交 |

`sellBasis` 给 `bindingRevision` 和唯一的 `sellSnapshotId` 或 `fixedConfigRef`。前者沿原买入快照，后者沿本回测运行头。初绑时刻按对应 `BINDING` 事件读取。`tracking` 给适用的阶段、是否激活、当前可信经济净利润峰值（USDT）、关键事件中可证的旧阶段末峰、依据和观察时刻。不能承诺逐次峰值轨迹，固定止盈无峰值。`stopPlan` 给实际启用、计划 ID 与修订、有效亏损额（USDT）、止损价与相应价格依据（USDT/基础币）。`trigger` 按证据给原触发身份、当前有效性及限制。失效触发有历史记录也不得显示为可以执行。实盘订单阶段和各用途成交只取相应模块的实际证据，不由触发推断。

按原成员批读 Portfolio 的实际持仓投影，关联 Strategy 对应依据。数量待核、待初绑、已绑但控制关闭或冻结分别显示。真实持仓缺策略分量仍须显示该缺口，不能漏行、新建绑定或套用当前策略。控制摘要不遍历持仓。回测不构造 `ControlView`。部分字段不能证实就缺值并列具体原因，不用 false、零或正常状态代答。页面按需重读，[原操作结果](README.md#receipt)与当前栏分别展示。

**实时模拟进度。** 仅 `SHADOW` 的 `FULL` 与 [周期详情](../shadow/EXECUTION.md#monitor) 在 `progress` 内共享两项可选的进程时间，均为原计划点的 UTC 微秒。沿原访问、运行与执行范围读取。`CONTROL_SUMMARY` 不带这两项，实盘、回测沿各自原义。

| 字段 | 取值与显示 |
| --- | --- |
| `lastCompletedUs?` | [运行头](../../database/STRATEGY.md#runtime)最后有可靠业务依据的判断计划点，可靠点间未必连续。普通观察不能更新它 |
| `lastProcessCompletedUs?` | 同一进程本运行最近正常完成点，包括免写。新进程无本次完成时不填，不从可靠时间、日志、成交或墙上时钟推算 |
| `inFlightScheduledAtUs?` | 同一进程本运行正在计算的点。无在算轮不填。不表示已完成、已提交或有可靠待办 |
| `pendingRound?`、`roundClosure` | 仅实际未决给原依据。核原执行、事务、实际效果和封闭范围才能判定。没有待办行不自动给 `NO_PENDING_PROVEN` |
| `closedThroughUs?`、`reasons[]` | 只给有证封闭范围，缺项、不能确定和限制分别说明。`plan.nextScheduledUs?` 只给可确定的下一合法点，待恢复时不填 |

可靠修订相同也可能观察不同。按[读取范围和先后](../../system/UPDATES.md#read)丢弃迟回，清除失效的进程值。`COMPLETED_IN_MEMORY` 只反映正常完成，`NOT_RETAINED` 只解释已核清后无留存明细。两者均不提供交易资格，不新增请求或轮询。

<a id="verify-state"></a>

**验收**　实盘与模拟使用相同裸号也按原作用域隔离。源已删除仍显示该持仓的原卖出依据。持仓在翻页期间变化时失效旧游标。暂停后收到先前运行中的迟到响应，不覆盖当前控制。摘要读不到持仓明细，普通 GET 不启动正式轮。

模拟最近正常点 10:30:45、可靠点 10:27:00、下一点 10:31:00。10:30:50 断电后只恢复有证的可靠点，缺失时间不填零。注入在算、实际未决、闭合不明和已证无未决，分别核两个页面及空值。

<a id="control"></a>

## ST-18　暂停与调整买卖方向

### 控制入口

以下两个 POST 均使用[持久命令](README.md#http)，目标为原运行，`expectedRevision` 对应所见 `controlGeneration`。`data` 返回本次生效时的 `control`、`effects[]` 和 `remainingReasons[]`。方向是明确提交的目标值，不能发送「反转」指令。

| 入口 | 动作和输入 | 可操作时机 |
| --- | --- | --- |
| POST `R/control/pause` | `PAUSE`，`payload={}` | 已启动的实盘或模拟，本人暂停本周期。已暂停且可证无需改变时 `NO_CHANGE` |
| POST `R/control/directions` | `DIRECTIONS`，`payload={buyEnabled,sellEnabled}`，两项布尔必给 | 待启动、已运行或暂停时按实际资格调整。默认双开，首启不重置，改方向不改变主控或恢复要求 |

结束中、已结束、对象不明、跨用途或越权均不得变更。保护性收紧不要等无关行情、资金或整仓试算。未知范围仍需保护。一个方向打开而另一个关闭的请求必须整体合法，不能只执行其中一半。

### 操作的实际影响

| 操作 | 观察及追踪 | 自动资格与旧责任 |
| --- | --- | --- |
| 运行中关买留卖 | 合法观察继续，保持可信峰值 | 关闭新的自动买入，不单独清除有效止损触发。实盘原买单仍可能成交 |
| 运行中关卖或双关 | 主控仍运行。只要依据可信且无独立冻结，继续正式观察、激活和更新峰值 | 关闭相应方向的新执行，关卖使未完成自动止损触发失效。关闭期间不能积攒可执行触发 |
| 本人暂停 | 停新正式轮和新价格观察。保留可信峰值、原跟踪阶段及仍适用的固定止损价 | 停止相关新自动动作，未完自动止损触发失效。保留开关、实盘旧单与必要责任 |
| 重新打开方向 | 不补缺口，暂停下仍暂停，待启动仍待启动 | 只对新合法判断开放。不能复活已失效候选、未完成触发或原已关闭方向失去资格的请求 |

**其他独立影响。** 人工锁定由 Portfolio 核整笔逻辑买入及后续到账。待核也可按原权限锁定、解锁、暂停及换策，不凭这些动作取得退出或管理资格。Strategy 按实际锁定范围同次废止旧激活、峰值及候选的执行效力，保留管理历史及仍适用的止损价。解锁不下单、不补锁中价格，下一合法轮按原卖出依据重判。实盘实际卖出占用对相应持仓的冻结独立存在，建议本身不冻结。普通暂停及重启不能当作人工锁处理。

<a id="boundary"></a>

### 谁先完成就保留谁的实际效果

1. 实盘跨模块动作由 Trading 组织，模拟由 Shadow 组织。按[共同锁序](../../03-DATABASE.md#locks)取得原操作、生命周期及控制的必要保护。Strategy 的 `applyControl(scope,symbol,command,expected,verifiedImpact)` 在外层同一事务核准自己的实际影响，不反向调用 Trading、Shadow 或 Account。只需本模块的读写按同一身份及顺序办理。
2. 先查原命令。新命令核预期控制代次、当前资格、原运行、相关未决和适用依据。两值相同时不重复推进。实变时按[原子变更](../../database/STRATEGY.md#transitions)一起写控制、实际代次、被收紧的方向边界、必要失效、关键变化与原回执。可靠提交后才报告成功。结果未定先挡住受影响的新动作。买、卖分别以 `buy_close_generation`、`sell_close_generation` 留最近收紧代次，重开不清。暂停两向同记，其他独立失效另核。
3. 原轮先提交则保留当时事实。控制先变则旧计算不得越过控制校验提交进度、峰值或依据。原建议须核原执行代次、控制依据、对应方向最近收紧代次及其他适用条件。原执行已失效或对应方向已关断的建议不得执行，重开也不复活。仅另一方向关断不废止仍合法的管理。仍在结束的旧计算须核清，不允许重读一次控制值就换成新执行。暂停已生效与原轮已全部收尾分别显示。实时模拟即使拟免写也核同一控制边界。人工锁定按实际生效顺序终止旧激活、峰值及执行资格，解锁不补旧价格。
4. 实盘已接纳而未交出的原请求须按原方向、真实关断历史、当前许可和实际影响复核。关后再开不能绕过中间的失效。真实交出 H 与控制收紧按[同一保护](../../02-SYSTEM.md#handoff)定先后。先交出的原单继续查原结果。模拟已生效成交保留，未生效按原控制和窗口核准，禁止跨轮沿用。
5. 仅当收紧与阻挡旧执行均已可靠生效才能显示「暂停生效」。若原轮仍待核，单独列明并禁止换策与恢复。主暂停不等于已撤、已成交、已清责任或已释放占用。事实归集、费用与资金应用和本人操作分别核准。主暂停不阻止有权的本人单撤，止损接管须满足原控制及触发条件。遇[严重故障](../../system/RECOVERY.md#fault)立即禁止全部实盘发撤。任何撤单都不能绕过真实禁写或已进入结束的封闭。

<a id="verify-control"></a>

**验收**　两窗同时基于代次 8，一方关买成功后，另一方不能用旧双值把买重新打开。已关卖再开，旧止损触发无效。运行中双关仍可观察持仓的可信止盈峰值，暂停后不再由新行情抬高。先交出的原买单暂停后成交仍按原依据处理。只关闭买入不阻断合法旧仓退出。

<a id="resume"></a>

## ST-19　确认恢复与封闭旧执行

### 恢复一个周期

| 入口 | 本次输入 | 结果 |
| --- | --- | --- |
| POST `R/control/resume-preview` | `symbol, scope, controlGeneration, applicationRevision` | `control, application, plan, recoveryReasons[], remainingReasons[], canConfirm, previewRef?, expiresAtUs?`。仅准备本次确认 |
| POST `R/control/resume` | `RESUME`，目标为原运行，`expectedRevision` 为控制代次，`payload={applicationRevision}`，带 `previewRef, confirmation` | `OperationView`，返回本次 `control, effects[], remainingReasons[]`。只解除本次有权解除的主暂停或普通恢复要求 |

本人查看实际应用、仍关闭的方向、原计划、恢复原因及仍有效的限制，明确确认该运行。预览不取私有余额、不下载、不释放保护。按[控制事务](#boundary)先复用原结果，后核确认对应的会话、进程、实际来源、目标、控制和应用修订、实际影响、期限及资格。变化须重新确认。复核真实适用的账户、资金、行情路径、风险、实盘未清订单及执行状态，模拟不得读真实账户。原提交、正式轮或必要旧执行未核清时不能恢复。确认通过才把主控改为 RUNNING 并解除本次普通恢复要求。只影响后续特定动作的局部等待必须保留并说明，不为恢复主控而清除。

实盘由 Trading 组织原责任和资格核实。Account 提供当前 `activation_id`。Strategy 按所选周期在首启随真实首刻及计划、恢复随实际控制结果，同事务写 `strategy_runtime.recovery_basis`，核原操作、本人确认及当次激活。已运行者缺证或不一致即待恢复。旧激活的确认、旧计算和未用许可不得换代使用。A001 换成 A002 后只确认 BTC，不更新 ETH，不重开原已关方向。恢复不重设本金、既定计划或独立保护。

已正常运行且无恢复要求时，依据有效才可返回 `NO_CHANGE`。待启动走所属业务首次启动。结束中只继续原结束，已结束不能恢复。普通恢复不解人工锁或其他客观限制，不另行授权账户。本金、亏损阈值及原计划保持，后续买入独立复核，最早从恢复后合法计划点继续。停止期间的判断、错过的观察和失效触发均不补。

实时模拟恢复在原周期核 `SHADOW_ACTIVE` 持有人及原授予修订、当前执行代次、唯一首启起点和实际控制。先封旧写并核外层代次与原执行身份。排除原提交可能性后放弃未提交轮，可能已成则等原事务结束，按原键在保护下新读进度、状态、事件和建议，未明不放行，另核各动作、经济签收及未绑影响。已取不重选，旧轮不补做。原暂停保留，已进结束只核封闭。控制和恢复回执仍由 Strategy 负责，不新建 Shadow 操作。

| 发生什么 | 自动判断 | 其他责任 |
| --- | --- | --- |
| 页面关闭、SSE 中断、短时行情故障 | 不自动改开关。只限制实际失效依赖 | 重读权威状态。页面恢复不授予控制权 |
| 实盘主动停用、换钥或程序重启 | 换钥先停用。重新激活同一账户并核原责任，原已运行者须本人逐周期确认。原暂停保持 | 保留方向、锁、有效止盈峰值、本金及原阈值。停用期间原订单可能成交。激活不恢复判断，不补做错过的动作 |
| 模拟程序重启 | 新自动判断逐周期确认 | 核原成交和本人操作。旧建议失效，停机期间不补交易 |
| 回测执行中断 | 按原任务核清并终结，不从普通控制恢复 | 保留同一执行的原结果、未清范围及必要证据 |

**封闭旧执行。** `sealExecution(scope,symbol,expectedEpoch,reason)` 在所属动作的保护和事务内核原运行与实际停止边界，返回已封闭的代次、未清对象及原因。重启先隔离原进程、连接、提交及迟到发布。进入结束时封闭新判断、追踪、计划推进、换策、方向及恢复。不能证明封闭时限制受影响业务。已发生的订单、费用或其他经济事实仍需原责任方接续。完整结束另核全部交接，不能由 Strategy 的一次成功替代。

<a id="verify-resume"></a>

**验收**　锚点 10:00:10、间隔 15 秒，10:00:26 核清并恢复，下一个可用点为 10:00:40。原关买状态保持。两周期只恢复所选一个。确认前应用变更须重看。回包失联按原操作读取，不能再次推进代次。重启后的旧线程或迟到回调不得在新代次发布。

<a id="real-lifecycle"></a>

### 实盘创建、首启与永久封闭

由 [Trading](../trading/LIFECYCLE.md#create) 组织同一外层事务。Strategy 只维护原应用、控制、方向、计划和判断上下文。`lockRealLifecycleControl(scope,symbol,expected)` 在资格之后按原键或可靠空位取控制保护，核使用者、修订、执行代次、未决轮和实际封闭。固定源及其他末端资源按[共同顺序](../../03-DATABASE.md#locks)取得后再写。不能持后序资源重新取早序锁。

| 实际动作 | 同次参与效果 |
| --- | --- |
| `initializeRealRuntime` | 取新 REAL 身份、创建操作、原源版本、应用输入和间隔。按 [`fixSavedConfig`](APPLICATION.md#fix) 固定同币已保存配置，初始买卖双开，控制为待启动。保应用、起始控制和本方结果，不建首刻、正式轮或执行权 |
| `startRealRuntime` | 核原创建、实际生效应用、方向和限制。只首次可靠生效时以与 Portfolio 相同的 A 建[唯一计划](ROUND.md#schedule)。随首启在 `recovery_basis` 固定原操作和真实激活代次。保持首启前已改的方向，双关也不自动打开。可靠提交和保护生效才可判断 |
| 进入结束 | `sealExecution` 同原进入键和真实时点永久禁止原代次提交、计划推进、方向、恢复、换策、追踪、接纳新候选。保适用原锁、原管理和未决依据。迟到回包可证明实际事实，不能触发新的旧仓管理 |
| `finalizeRealRuntimeEnd` | 在原结束授权下自动复核原进入、最后可靠正式轮和旧代次封闭。以[同一截止](../trading/HANDOVER.md#confirm)终止计划、管理、追踪、止损和未完绑定。从进入结束起不再因迟到确认重开绑定。核原分配、已绑与未绑资产的保护和接手，核旧持仓与候选再无执行能力，保必要历史和结束效果。未启动没有首刻 |

各次回传原操作及本方成立依据、修订、效果和限制。回滚全退，未知核原结果及迟到发布。激活、换钥或重启不能解除原暂停、待恢复和永久封闭。结束后的净到账和原缺项由实际接手方处理。已用不再应用，已清不重建，不创建策略绑定。运行历史按[保留用途](HISTORY.md#real-history)独立核实。原业务回执只有满足[参与结果的完整承接条件](../../database/STRATEGY.md#operation)才免写重复分量，独立控制及恢复命令始终查原域原键。

**联查**　删源与创建竞争，不能生成半份应用。待启动两天后双关首启只建一个 A。首启与进入先后改变要重看。原轮计算未提交即封闭，迟到不能推进峰值。最终末项失败不单独终止到已结束，仍按结束中禁新执行。确认回滚后按原进入键自动续办，重启不放行交易。

<a id="print"></a>

## ST-20　观察实时判断日志

实盘、实时模拟各有独立页签和开关，默认关闭，可切换或拖动并排。切换和并排不改开关，换运行则释放原需求。页面只显示开启后新收到的内容。回测没有该入口。

### 观察需求

均为本人会话下的临时 POST，受[页面协议](README.md#http)保护。带 `operationId, target, symbol, scope, payload`。`target` 含动作 `PRINT_ON / PRINT_OFF` 及原运行。当前进程按会话、窗口与代次、运行、原键和需求标识核相同请求。不得写入持久命令表。

| 入口 | `payload` 与结果 |
| --- | --- |
| POST `R/print/demands` | 带 `windowId, windowGeneration, demandId`。需求号由页面本次开启生成。返回 `OperationView.data={demandId,subscriptionId,generation,active}`。同一活跃需求重送不增引用 |
| POST `R/print/demands/{demandId}/release` | 带原窗口、窗口代次、`subscriptionId, generation`。只释放本页原需求，`data` 返回原 `demandId, subscriptionId, generation, active`。旧释放不能关掉新开启 |

只接受可观察的原周期，结束、失权或旧代次不投递。同一临时命令在有效期内以相同键及完整内容重送时核原需求，复用已经可证的受理或释放结果。释放先到也要封住同一原需求的迟到登记。没有可证原结果时先隔离旧代次，不能靠反复开关推断。丢失临时依据时说明不可核，重新建立只收今后的内容。关页尽力释放，断开后按窗口存活及会话清理，最后一个有效需求退出即停止持续生成展示文本。关闭一窗不能关闭其他观察者或运行。

### 打印内容与断线

- 共用[窗口 SSE](../../02-SYSTEM.md#events)的 `print` 事件及标准外层字段。`payload={blockId,businessAtUs,observedAtUs,scheduledAtUs?,category,stageLabel,lines[],summary,omittedReason?,evidenceRef?}`。业务时间与观察时间分开，追加顺序不证明因果。一条完整块可多行，标明当时信号、控制、动作或受限原因。只有实际仍可查询的依据才附引用。按订阅、代次、发布序、块身份及修订核重复和冲突，拒绝旧周期包。
- `category` 用 NEUTRAL（中性判断）、BUY（绿）、SELL（红）、RISK（橙黄）、CONTROL（蓝）。`stageLabel` 明确候选、请求、交出、受理、实际成交、控制变化或待核等真实阶段。颜色不表示成功或盈亏。只渲染脱敏纯文本。正式轮可靠提交后才可展示已成效果，结果未知只报待核。实时模拟普通免写至多显示进程内判断，打印不能证明提交或恢复历史。其他模块按允许方向交付可信事实，不能为打印反查私表、补算或重放。
- 同一运行可一次生成文本，按各自权限和起收位置发送。先核授权再投递。使用[有界发送队列](../../02-SYSTEM.md#resources)，超限给有标记的摘要、缺口或断开，不能把截断内容当完整。生成、序列化和慢端写入都在业务提交外，失败不得影响正式判断、订单或经济事实。
- 每页每运行仅浏览器内存最多 120 条完整块，按接收先后整条淘汰，另核单块和总字节。短断保留本页已有内容并标缺口，重连不补日志。刷新或重新打开不提供旧内容。重连按准确对象另读正式状态、实盘订单、对应成交和持仓。正式通知按各自规则接续。
- 不建后端最近日志缓存、回看接口、文件或数据库归档。[正式依据和保留](../../database/STRATEGY.md#observation)独立处理。页面打印既不能证明正式轮已提交，也不能证明原单已成交。

<a id="verify-print"></a>

**验收**　同窗并排观察实盘和模拟只占一条 SSE。第 121 条到达淘汰最早整条。两窗看同一运行，一窗刷新后不从另一窗补读。断线期间新日志缺失明确提示，之后只收新块。旧订阅的关闭晚到不影响新订阅。慢端队列超限不阻塞业务，最后一个需求失效后停止生成打印。
