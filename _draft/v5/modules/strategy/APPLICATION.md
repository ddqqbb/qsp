# Strategy｜选用、应用与切换

[策略目录](README.md#functions) · [页面协议](README.md#http) · [数据分卷](../../database/STRATEGY.md#ownership) · [全局索引](../../01-INDEX.md#strategy)

[ST-14 选用并固定策略](#fix) · [ST-15 查看当前应用与历史快照](#snapshots) · [ST-16 切换运行策略](#switch)

策略库显示今天的源。当前应用说明今后新买入使用哪一份。已有持仓和实盘原买单要回到各自买入时的依据。回测始终使用该子运行确认时的固定配置。

<a id="fix"></a>

## ST-14　选用并固定策略

### 从选择到确认

本人在具体用途中选择同一交易对已保存的策略。并列显示名称、修订、配置、版本、必要历史、实际适用性及原因。草稿、同名替代品、比较结果和未核实的本地样例不能直接选用。预览可读已知内容，不授予资金或启动权限。

| 检查 | 何时检查 | 通过条件 |
| --- | --- | --- |
| 源及配置 | 三种新建、实盘与模拟换入 | 交易对、源 ID、预期修订准确，[完整配置](CONFIG.md#validate)及版本可用 |
| 初始本金 X、单笔预算 B、容量 | 三种新建 | X、B 为正 USDT，B ≤ X，容量为正整数。无需 X 覆盖 B 乘容量 |
| 金额止损 | 三种新建、实盘与模拟换入 | 开启且单位为 USDT 时 `0 < loss < B`。其他分支按[退出配置](CONFIG.md#conditions)核，不能自动改金额、单位或开关 |
| 判断间隔 | 确认初始条件 | 默认 15 秒，可配置，正且能精确转为微秒。确认后保持原值，恢复或换策均不能修改 |

页面提前标出具体策略、两个冲突值和调整入口，后台用精确值复核。仅为上述数值比较不另查账户、下载行情或增加校验页。换策按该周期已固定的 B，不拿当前剩余现金重定 B。真实可用本金、容量、风险和执行条件在相关动作独立检查。适用性通过不保证每一笔都能形成合法止损价。

### 各自固定什么

| 本人确认的动作 | 外层负责方及 Strategy 的交付 | 后续使用 |
| --- | --- | --- |
| 创建实盘周期 | Trading `confirmCreate` 组织，Portfolio 核资格与资本。Strategy `initializeRealRuntime` 固定独立应用、方向和判断间隔 | 创建后待启动，有实际本金归属，未建立判断起点 |
| 创建实时模拟 | Shadow `createCycle` 组织，Strategy 按周期及应用修订 1 固定独立应用、方向和间隔，外层同时固定虚拟经济、规则及模型 | 待启动，不产生模拟成交或真实账户操作 |
| 确认回测任务 | Backtest 按本人选择顺序固定同币不重复的源，逐项保留完整内容及顺序，同次登记任务、全部子运行、一份任务持久引用及任务模型 | 各项按自己的固定配置和指标需求独立核读，在整批覆盖内各自推进。无实盘或模拟应用快照，无运行中换策 |

回测与实时模拟共用[公开规则准备](../market/SOURCE.md#rules)。缺规则时由本人点「准备规则并查看确认单」，只有原表单与用途仍一致时才展示。回测逐项预告[指标需求与覆盖](INDICATORS.md#requirements)，不因准备不足移动正式起点。任何一项不适用，整批不登记。预览不排队。

### 确认事务

1. 锁外取本次选择 `{symbol,strategyId,expectedRevision}`、实际参数、版本、用途及适用性，完成有界解析和必要准备。本人确认绑定本次完整输入、适用规则、原目标及有效期。不能长期持锁等用户。
2. 外层动作按[事务与锁顺序](../../03-DATABASE.md#locks)核原操作、资格、生命周期和相关范围。`StrategyConfigApi.fixSavedConfig(symbol,strategyId,expectedRevision)` 使用同一连接，在需要的末端资源上逐一重核准确源和修订、完整内容、校验依据及当前支持。多项按稳定键取得保护，结果按本人原顺序返回。变化、缺源或失证时本次不能固定。
3. 返回不可变 `FixedConfig={symbol,sourceStrategyId,sourceRevision,name,description?,config,formatVersion,algorithmVersions}`，`formatVersion` 从原 `config.formatVersion` 读取，算法清单覆盖全部节点及嵌套指标，与正文一致。同一事务由对应持有方保存完整值。[独立应用](../../database/STRATEGY.md#snapshot)与运行、资本、资格、原结果必须按外层动作一起可靠生效。任何必要写入失败均不留半套。原操作结果由外层查询。回测由子项 `config_basis` 保存原固定内容，`source_strategy_id` 指向原来源身份。实时模拟由初始回执及首份快照共同定位，当前应用和旧仓绑定分别核。两者均不依赖源策略一直存在。
4. 可靠创建后可提前准备需求。实盘与模拟由本人另行确认首次启动，重新核当时应用、实际方向、间隔、能力及独立资格，按可靠生效时刻一次确定[计划锚点](../../02-SYSTEM.md#runtime)。只缺指标样本且其他条件已满足时允许启动，显示等待，受影响信号按实际缺证处理。身份、必要输入路径、原结果等未核清不能冒充单纯样本不足。启动本身不发单。

<a id="verify-fix"></a>

**验收**　X=500、B=500、容量 3 通过预算检查。B=100、止损 100 拒绝，99.99 只通过这一项。已运行可周转 490、原预算 500，不自动缩为 490，不借留存盈利，也不单凭此项否定换策或恢复。回测第三项在提交前改版，前两项也不登记。待启动期间换入乙，首启核乙的实际应用，不能重读甲或最新源。

<a id="snapshots"></a>

## ST-15　查看当前应用与历史快照

| 入口 | 参数 | 返回 |
| --- | --- | --- |
| GET `R/application` | 原实盘或实时模拟作用域 | `ApplicationView`。不接受旧仓筛选或选择参数 |
| GET `S/snapshots` | 可选 `sourceStrategyId`、`sourceName`、`purpose` 和翻页参数。按快照当时名称用[同一名称口径](CONFIG.md#name)检索。按运行筛选须同时有用途与 `businessRunId` | `Page<SnapshotSummary>`。仅实盘及实时模拟，按实际应用时点和快照 ID 稳定倒序 |
| GET `R/snapshots/{snapshotId}` | 准确运行、交易对和快照 ID | `SnapshotDetail`。核本作用域归属，不可用其他运行 ID 查同名源的快照 |

`SnapshotSummary` 给 `symbol, scope, snapshotId, sourceStrategyId, sourceRevision, name, appliedAtUs, formatVersion, algorithmVersions, readAtUs, sourceState, actualUse, reasons[]`。`sourceState=PRESENT / ABSENT / UNKNOWN` 说明源策略是否仍存在，使用情况按[引用范围](README.md#library)核当前、旧持仓、未清和历史。详情再给原说明（若有）、完整 `config`、原应用依据、支持情况及限制。源已删除不影响读取有权保留的原件。点击[复制为新策略](README.md#copy)只预填可准确读取的完整内容。

`ApplicationView` 给 `symbol, scope, applicationRevision, snapshotState, snapshot?, control, readAtUs, reasons[]`。`snapshotState=PRESENT / ABSENT / UNKNOWN`，在同一读取边界按 `(scope,applicationRevision)` 唯一关联[快照](../../database/STRATEGY.md#snapshot)，核交易对、快照身份及固定内容，已证存在时给当前快照详情，缺失与未核分别报告，不能取最大编号或最近时刻补位。`control` 沿用[运行控制摘要](CONTROL.md#state)。外层创建返回的 `applicationId` 对应该份应用的 `snapshotId`。回测由 Backtest 自己的子运行详情提供固定内容和时点，页面按核准身份组合。Strategy 只持固定引用，不反调 Backtest。缺证要说明缺哪一部分，不能按名称或现存源补回。此处应用身份定位策略快照，不能用经济根号替代。新到账即使晚于换策也须核清整笔数量后沿原买入快照及准确分配初绑，已绑定者不重新选择当前快照。

**原买入依据。** Trading 以实盘原请求或模拟成交定位本笔，核经济回执、实际分配、原应用及数量核清。仍有正余且允许管理才调用 `initializePositionBinding(scope,symbol,logicalBuyId,buyBasis)`。同一初绑复用，冲突保限制并核原事实。已入账未绑只补缺项，旧仓及原单晚到均不跟随当前应用。按[持仓状态](CONTROL.md#state)查原结果，源编辑和切换不改已有状态。

**本轮用哪份配置。** Strategy 按用途、原运行、交易对及实际应用修订维护[有界的解析结果](../../system/RESOURCES.md#capacity)。首次将当前买入和旧仓卖出仍依赖的[独立快照](../../database/STRATEGY.md#snapshot)按身份去重读取。同一有效缓存期只解析一次，复用不可变的参数、信号组合、机会条件、止盈止损、指标需求和算法版本。每笔的绑定、实际持仓、阶段、峰值及许可仍分别核实。回测只取当前子运行固定配置。

编辑、改名或删除源策略不改变已固定的应用。重启、失效或淘汰后按原身份重读原快照，无法证明的旧依据明确受限。不能用现有源、同名应用或当前买入配置补齐。

<a id="verify-snapshots"></a>

**验收**　同币两个周期使用同一源，各自可查独立快照。源删除再同名新建时，原快照仍按旧 ID 检索，不能计入新源。原配置已随所属历史合法清理时，详情明确不可取。模拟与实盘即使裸号相同也不能串读。回测无额外应用记录。

同一快照供多笔退出时只装入一次，仍逐笔核绑定及阶段。淘汰后按原号重读，移走原据则该项受限。

<a id="switch"></a>

## ST-16　切换运行策略

### 本人操作

先对照当前应用与目标源，单纯对照不要求暂停。确认要换时，待启动周期仍待启动。已启动周期必须由本人先[暂停](CONTROL.md#control)，核清旧正式轮，不允许用双关或停用替代。结束中、已结束、回测或原轮仍未决时不能切换。

| 入口 | 本次输入与结果 |
| --- | --- |
| POST `R/application/preview` | 选定后自动调用。`symbol, scope, strategyId, sourceRevision, applicationRevision, controlGeneration`。返回 `current, selected, effect?, affectedRange, reasons[], canConfirm, previewRef?, expiresAtUs?`。不改应用或登记命令 |
| POST `R/application/confirm` | [持久命令](README.md#http) `SWITCH`，目标含运行和 `strategyId`，`expectedRevision` 为控制代次，`payload={sourceRevision,applicationRevision}`，带 `previewRef, confirmation`。`data` 给 `effect, snapshotId, appliedAtUs, applicationRevision, controlGeneration, mainControl` 和实际限制 |

`current` 取当前应用视图，`selected` 取已保存目标源内容。确认单列当前快照当时的名称和修订、目标源现有版本、预计新建或复用、只对后续新买入生效、原仓和实盘原单保留及实际限制。无法核准时不给可执行的确认依据，无法可靠判断时不填预计效果。不额外要求点预览，不查询全仓来挑选或试算。确认只绑定真实影响，不能提交旧仓清单。

| 实际对照 | 处理 |
| --- | --- |
| 当前快照与目标同一源，完整业务配置、格式及算法版本相同 | `REUSE`。核准后 `NO_CHANGE`，保原快照、名称、来源修订和时点。单纯改名无需重新应用 |
| 不同源但参数相同、同源业务配置确有变化、或甲→乙后再回甲 | `NEW`。固定一份新快照，不从旧历史中寻找同参对象 |
| 确认前源仅改了名称、控制或应用已变、依据失效 | 旧确认不能使用。展示变化，重新取得本人的有效确认 |
| 取消、拒绝或不能证实提交 | 取消及明确拒绝不换入，原暂停保留。未确定时保持受影响范围待核，查 R 下原结果 |

### 生效边界

1. 后端在原进程、会话、实际来源和原运行内绑定确认单与完整对照、资格、预算、预期修订和期限。禁止仅凭页面返回的 `effect` 判断可以复用。核原结果优先于新执行检查。按[并发保护](../../database/STRATEGY.md#transitions)由实盘的 Trading 或模拟的 Shadow 按原运行组织，Strategy 在同一事务核真实状态和未决轮，重做适用性与版本检查。
2. 真实变化在一次事务写新快照、将运行头应用修订推进至新快照的序号、废止旧自动资格并更新相应代次、处理受影响的计算依据、必要事件与原回执。关联核验失败则整组撤销。无变化不改时钟、代次或算态。共同输入及可信前态确能兼容才可接续，新需求按[指标规则](INDICATORS.md#requirements)准备。
3. 可靠结果后重读应用和控制。新应用只供生效后发起的新买入。既有持仓、已交出及未核清的实盘原买单仍追原订单和原快照。不得更换旧持仓的卖出依据。不会自动撤单、首次启动、恢复、改变方向、重设间隔或移动计划点。释放旧需求前先查仍需它的使用者。

只有换入已可靠生效才切换当前引用，按变化补装新内容。旧快照仍供在途、迟到到账、原持仓、未清责任和在读者使用，最后一个使用者释放后回收对应内存。确认未生效继续核原应用，结果未知先核原操作，迟到结果不得覆盖更晚修订。回收不改变快照历史和正式清理条件。

<a id="verify-switch"></a>

**验收**　甲的买单在切换为乙后才到账，整笔核清后仍按当初甲的快照处理。本人再切回甲得到新快照，原晚到持仓不能改指新甲。源策略只改说明，确认刷新后可复用当前同源快照。两窗同时换策只有符合预期的一次变更生效。回包丢失不再生成快照，取消换策仍暂停。两次甲的配置完全相同仍按不同应用识别。原甲的迟到到账、当前甲的新买入和已删同名源逐项核 ID 与版本。
