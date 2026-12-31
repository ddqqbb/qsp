# Strategy｜策略库与策略使用

[功能目录](#functions) · [页面协议](#http) · [原结果](#receipt) · [数据分卷](../../database/STRATEGY.md#ownership) · [开发与验证](#delivery) · [全局索引](../../01-INDEX.md#strategy)

在交易对窗口打开策略库，三种运行方式共用本币种已保存的源策略。首页负责跨交易对文件操作。**编辑改的是源。运行只使用确认时固定的内容。** 卖出还要看原买入绑定的依据。

从空白开始可直接[新建](#edit)，也可[复制](#copy)现成配置。先设[信号](CONFIG.md#structure)和[买卖条件](CONFIG.md#conditions)，保存后到具体用途[选用](APPLICATION.md#fix)。保存不要求已有运行、真实账户、资金或行情就绪。

<a id="functions"></a>

## 功能目录

| 功能 | 可以做什么 | 检查 |
| --- | --- | --- |
| [ST-01 查询策略库与详情](#library) | 查看实际使用、支持情况和快照数 | [验收](#verify-library) |
| [ST-02 新建与编辑源策略](#edit) | 保存表单，处理改名和两窗冲突 | [验收](#verify-edit) |
| [ST-03 复制与并排比较](#copy) | 从已保存内容预填，独立另存 | [验收](#verify-copy) |
| [ST-04 永久删除源策略](#delete) | 只删指定源，已有运行继续 | [验收](#verify-delete) |
| [ST-05 导出全部源策略](#export) | 取得同一时点的跨交易对配置 | [验收](#verify-export) |
| [ST-06 整份导入策略](#import) | 一次列明问题，全部通过才独立新建 | [验收](#verify-import) |
| [ST-07 组件目录与配置校验](CONFIG.md#validate) | 理解字段、版本、参数错误及兼容性 | [验收](CONFIG.md#verify-validate) |
| [ST-08 编辑信号树与权重](CONFIG.md#structure) | 设置两层组合、位置和活动成员 | [验收](CONFIG.md#verify-structure) |
| [ST-09 设置买入限制与退出条件](CONFIG.md#conditions) | 填写六种可选限制、止盈和止损 | [验收](CONFIG.md#verify-conditions) |
| [ST-10 声明需求与准备历史](INDICATORS.md#requirements) | 按位置向 Market 取数，区分缺口与短历史 | [验收](INDICATORS.md#verify-requirements) |
| [ST-11 计算 EMA 与 SMA](INDICATORS.md#averages) | 固定起点、精度、形成值及可信前态 | [验收](INDICATORS.md#verify-averages) |
| [ST-12 判断三类信号](INDICATORS.md#signals) | 用同一截面的字段和位置得出三态 | [验收](INDICATORS.md#verify-signals) |
| [ST-13 组合信号与处理未知](INDICATORS.md#combine) | 分层求值，保留未知权重 | [验收](INDICATORS.md#verify-combine) |
| [ST-14 选用并固定策略](APPLICATION.md#fix) | 新建时校验预算，区分三种用途 | [验收](APPLICATION.md#verify-fix) |
| [ST-15 查看当前应用与历史快照](APPLICATION.md#snapshots) | 查实际版本和独立的原买入依据 | [验收](APPLICATION.md#verify-snapshots) |
| [ST-16 切换运行策略](APPLICATION.md#switch) | 核对确认单、当前复用和生效范围 | [验收](APPLICATION.md#verify-switch) |
| [ST-17 查看运行与持仓状态](CONTROL.md#state) | 识别实际限制、原计划和待核状态 | [验收](CONTROL.md#verify-state) |
| [ST-18 暂停与调整买卖方向](CONTROL.md#control) | 分别控制观察和执行资格 | [验收](CONTROL.md#verify-control) |
| [ST-19 确认恢复与封闭旧执行](CONTROL.md#resume) | 逐个恢复原运行，保留独立限制 | [验收](CONTROL.md#verify-resume) |
| [ST-20 观察实时判断日志](CONTROL.md#print) | 分别观察实盘和模拟，只接收新内容 | [验收](CONTROL.md#verify-print) |
| [ST-21 按原计划进入正式轮](ROUND.md#schedule) | 核时钟、先行事实与旧执行 | [验收](ROUND.md#verify-schedule) |
| [ST-22 固定整轮输入并逐项判断](ROUND.md#freeze) | 完整成员只截取一次，旧仓在先 | [验收](ROUND.md#verify-freeze) |
| [ST-23 提交整轮与核清未知结果](ROUND.md#commit) | 核普通免写、必要实变原子提交及未知结果 | [验收](ROUND.md#verify-commit) |
| [ST-24 交付及复核有效候选](ROUND.md#candidates) | 核原建议、失效点和当前控制 | [验收](ROUND.md#verify-candidates) |
| [ST-25 判断本轮买入信号](BUY.md#signal) | 在唯一买入位置核固定信号和资源 | [验收](BUY.md#verify-signal) |
| [ST-26 限制买入间隔与次数](BUY.md#time) | 按首成交及有效在途去重 | [验收](BUY.md#verify-time) |
| [ST-27 核买入价差与附近数量](BUY.md#price) | 核参考价和机会，实盘接纳及交出再查 | [验收](BUY.md#verify-price) |
| [ST-28 绑定持仓和维护追踪阶段](EXIT.md#binding) | 区分原策略、整笔锁、占用及实变 | [验收](EXIT.md#verify-binding) |
| [ST-29 判断固定止盈](EXIT.md#fixed) | 按剩余成本核有效目标 | [验收](EXIT.md#verify-fixed) |
| [ST-30 判断浮动止盈](EXIT.md#trailing) | 同阶段维护净峰和回吐区间 | [验收](EXIT.md#verify-trailing) |
| [ST-31 建立限价止损计划与触发](EXIT.md#stop) | 核实盘公式及模拟两候选，区分计划、触发、实盘限价和模拟成交 | [验收](EXIT.md#verify-stop) |
| [ST-32 判断止损能否接管](EXIT.md#takeover) | 仅实盘检查原自动止盈的替换条件 | [验收](EXIT.md#verify-takeover) |
| [ST-33 查看正式轮与关键事件](HISTORY.md#history) | 从原运行查决策和关键变化 | [验收](HISTORY.md#verify-history) |
| [ST-34 追溯候选及清理判断依据](HISTORY.md#detail) | 按原版本解释建议与实际后续 | [验收](HISTORY.md#verify-detail) |

<a id="http"></a>

## 页面协议

下列前缀适用于本目录所有接口。路径不接受额外业务身份。按[固定段和参数域](../../02-SYSTEM.md#http)先定路由，再核对象与范围。

| 简写 | 实际前缀 | 适用范围 |
| --- | --- | --- |
| `L` | `/api/strategy/library` | 首页全部源策略的文件操作。`library` 永不解释为交易对。库内原键查无、无权或编码非法时不得改投单币原操作 |
| `S` | `/api/strategy/{symbol}` | 固定交易对，例如 `/api/strategy/BTCUSDT`。核[现货身份](../market/README.md#status)，排除 BNBUSDT、杠杆和合约 |
| `R` | `/api/strategy/{symbol}/runs/{purpose}/{businessRunId}` | 原运行。`REAL / SHADOW` 取各自周期，`BACKTEST` 取子运行。核 `scope={purpose,businessRunId}` 和固定交易对 |

- **读取。** GET、HEAD 和 SSE 均只读。遵守[会话和权限](../../02-SYSTEM.md#access)、[按需读取](../../02-SYSTEM.md#events)及[资源限制](../../02-SYSTEM.md#resources)。列表返回 `Page<T>`，可传 `cursor?, limit?`，默认及最多 100 项，最少 1 项。游标绑定筛选、排序和读取边界，失效返回 409 后重读。读取不会联网补行情、读取私有余额、切换应用或取得交易许可。
- **字段。** `?` 表示可缺，按具体用途说明。未经允许不传 null。标识、游标和版本为不透明字符串，修订、代次、整数和金额按[无损表示](../../03-DATABASE.md#values)传字符串，`Us` 时点为 UTC Unix 微秒。开关为布尔，列举值为枚举，列表允许空。未知值不填零，给 `reasons[]`。业务字段不能由 URL、请求体或当前页面互相替换。
- **写入。** POST 要求本人会话、精确 Origin、JSON、CSRF 和本次权限。持久命令有 `operationId, target, payload`，S、R 带 `symbol`，R 另带 `scope`。其中 `target={action,strategyId?}` 与顶层 `symbol?, scope?` 共同定位。修改、删除、切换带目标源 ID，创建指向本币库，导入指向跨币库。适用的 `expectedRevision, previewRef, confirmation` 放顶层，余下业务字段放 `payload`。[BASIC](#edit) 为普通保存。预览和临时观察另见相应入口。需确认时 `confirmation={accepted:true,basisRef}`，`basisRef` 取本次删除依据或对应的 `previewRef`。服务端核该不透明引用与实际内容、有效身份和期限，只有新执行才消费确认，原结果重查不再消费。读取和预览不写确认记录或产生授权。文件导入由本人选定文件并明确提交，命令本身表达意图，不另取预览凭据。客户端不能提供授权事实、数据库键生成器或服务器文件路径。
- **响应。** 持久命令返回[OperationView](../../02-SYSTEM.md#operation)。成功或无变化用 200，处理或待核用 202。结构或类型错 400，会话或权限问题 401/403，当前不可取 404，原键、版本、重名或竞争冲突 409，业务不适用 422，实际额度或服务受限 429/503。错误体用 `Error`，已有原结果放 `outcome`。可定位的错误给[字段路径及原因](CONFIG.md#validate)。页面保留可用输入，不静默覆盖。

<a id="receipt"></a>

### 原操作结果

| 读取原结果 | 适用动作 | 结果范围 |
| --- | --- | --- |
| GET `S/operations/{operationId}` | `CREATE / SAVE / DELETE` | `SAVE` 仅指 FULL。查原交易对及该次源身份、新修订或删除事实 |
| GET `L/operations/{operationId}` | `IMPORT` | 原文件级命令和各项实际新增结果 |
| GET `R/operations/{operationId}` | `SWITCH / PAUSE / DIRECTIONS / RESUME` | 原运行当时的应用或控制结果 |

按原域与原键查 `OperationView`。按需核原目标，不能用当前同名源、同币新周期或另一个域补查。对象已变化时只展示原回执，`data.detailAvailable` 表示原详情是否仍可准确取得，当前状态另读。首次创建丢失响应时无须先知道新 ID。外层创建、启动、结束和任务登记查各自负责模块的原操作。

`target` 从动作、原域、作用范围和 `content_identity` 的准确对象还原。对原规范请求中适用的源、控制、应用及资格修订逐项校验。`resultKnown` 由原五态给出，已知结果须有原回执。普通参与仅在[外层完整承接](../../database/STRATEGY.md#operation)时免写重复行，不能免去表内八类正式命令。

先核读取权，再区分原内容和新意图。同键异内容拒绝，同内容优先返回可靠原结果。`APPLIED / NO_CHANGE / REJECTED` 为已知，只说明原动作。`PENDING / RESULT_UNKNOWN` 均未确定，分别显示处理中与结果待核，按原键有限观察。超时、断线、查无结果或空列表不证明未执行。依[操作保留与恢复](../../database/STRATEGY.md#operation)处理，禁止换键重做来探测。

<a id="library"></a>

## ST-01　查询策略库与详情

| 入口 | 参数 | 返回 |
| --- | --- | --- |
| GET `S/configs` | `q?` 及翻页参数 | `Page<ConfigSummary>`，无筛选列出本币全部现存源 |
| GET `S/configs/{strategyId}` | `view?=DETAIL / CONTENT`，默认 DETAIL | 完整详情含摘要和内容。CONTENT 只取配置、身份和版本，供编辑、复制和比较。两种读取在可删除时附 `deleteBasis={basisRef,expiresAtUs}` |

`readConfig(symbol,strategyId,view)` 只按准确归属查[源配置](../../database/STRATEGY.md#source)。名称检索用[同一规范键](CONFIG.md#name)作文字子串匹配，空搜索不筛选。按 `nameKey, strategyId` 稳定升序，通配字符按字面处理。原交易对停牌或下架仍能管理已有配置，不能据此推断可开新运行。

| 字段组 | 含义 |
| --- | --- |
| 共用 | `strategyId, symbol, revision, readAtUs, name, description?, formatVersion, compatible?, reasons[]`。说明未填可缺。`formatVersion` 直接取 `config.formatVersion`，与文件封装及组件算法分别核。原算法无法支持为 false，不能判断支持状态时缺值并说明 |
| 内容 | `config` 为[完整已保存配置](CONFIG.md#validate)，保留原版本、节点顺序与精度。无法无损读取时限制相关操作，不拼一份默认配置 |
| 摘要 | `actualUse={known,refs[],reasons[]}, snapshotCount?`。与共用字段合并为一个对象，计数不可得的原因放共用 `reasons[]`。计数只含该源现存实盘和模拟应用快照，含历史，不计回测固定配置 |

每条引用有 `kind, scope?, objectId?, count?, readAtUs`，`kind` 分别为 `CURRENT_APPLICATION / OLD_POSITION / OPEN_RESPONSIBILITY / FIXED_TASK / HISTORY`，表示当前应用、旧仓、未清责任、固定任务或历史。分项给可证的对象或数量。以源身份有界批查自有应用和运行，经允许的公开读取或页面组合补足其他用途，分别标读取时点。没有可靠全量时 `known=false`，已知部分照实列出。快照数能独立确定就显示，点击进入[对应来源的快照列表](APPLICATION.md#snapshots)。使用提示不能用作写权限。

<a id="verify-library"></a>

**验收**　两个币种同名只见本币。空库能新建。对 `GET /api/strategy/library/operations/{operationId}` 给出库内查无时，不能落到 `S` 的查询。固定任务引用未知但现存两个快照时显示「使用情况待核，快照 2」。CONTENT 不为取参数扫描引用。跨币 ID、失效游标和迟到的旧页结果不能污染当前页。

<a id="edit"></a>

## ST-02　新建与编辑源策略

| 入口 | 本次输入 | 成功返回 |
| --- | --- | --- |
| POST `S/configs/create` | `CREATE`，`name, description?, config` | `OperationView.data` 给 `strategyId, name, revision, createdAtUs`，返回新身份 |
| POST `S/configs/{strategyId}/save` | [普通保存](../../02-SYSTEM.md#edit)，`symbol, expectedRevision, payload={mode:BASIC,name?,description?}` | 直接返回 `strategyId, name, revision, changedFields[], savedAtUs` |
| 同一保存入口 | 完整 `SAVE` 命令，目标含原 `strategyId`，传源 `expectedRevision` 和 `payload={mode:FULL,name,description,config}` | `OperationView.data` 给同样的保存字段，按原键核结果 |

1. 新建填名称和可选说明，按[配置目录](CONFIG.md#validate)设置条件。取消只丢本地草稿。新建和 FULL 均交完整内容，FULL 明确给出名称、说明和配置，清空说明传空串。任何参数变化都用 FULL，包括同时改名。完整校验失败时整次不改。
2. BASIC 仅传实际编辑的名称、说明，至少一项，清空说明传空串。不接收配置、操作号或其他字段。`saveBasic` 只校验基础字段、本币源身份、写权限和预期修订。可准确读取但当前算法不支持时仍可整理，原参数、版本和限制提示不动。不得掩盖损坏。
3. 按[源写入顺序](../../database/STRATEGY.md#source)核名称、对象和修订。实变才推进修订并更新保存时间。等值保留原值，`changedFields` 为空。成功按原 ID 重读。两窗冲突返回 409，保留有权的本地输入。BASIC 失败或结果不明，提示本人按[详情](#library)重读比较，不自动重交。FULL 未明查原命令。
4. 保存不取行情、不试算持仓、不检查运行资金、不创建应用快照。源变化会使依赖原修订的未生效确认失效，已固定的内容不随之改变。

<a id="verify-edit"></a>

**验收**　两窗持修订 7，甲先改名到 8，乙用 7 改参数被拒。甲用 7 再保存同名也冲突，用 8 保存同名仍为 8，均无 BASIC 回执。旧算法可以只改说明，混合编辑校验失败整次不变。FULL 原键重送只返原结果。已删除的源不能由迟到保存恢复。

<a id="copy"></a>

## ST-03　复制与并排比较

- **复制为新策略。** 从本币已保存源、[应用快照](APPLICATION.md#snapshots)或仍可读取的回测子运行取得实际完整配置、名称、说明可用部分及版本。回测内容由 Backtest 从所选子运行提供。标明来源与当时版本，预填普通新建页面。复制回测配置只取策略部分，数据集、投入和模型留在原任务。预填成功后独立编辑，保存只走 CREATE，不回查原件，不自动改名。名称冲突由本人处理。
- **并排比较。** 两侧分别用 CONTENT 读取同币已保存配置，标身份、修订和各自读取时间。按信号层级、启用、位置、参数、版本、权重、买入限制和退出单位对齐展示。允许同一份作对照。缺字段或不支持的分支标明原因，不换算或重排。草稿不参加。后来变更、失效或删除时提示重读，不把两个时点视为一致快照。

<a id="verify-copy"></a>

**验收**　预填后源策略被删或原快照已清，副本名称及配置合法仍可保存。修改副本不改变原件，不继承交易、持仓、运行、资金或权限。不能准确取到完整配置时不给虚构副本。比较和预填不留业务记录。

<a id="delete"></a>

## ST-04　永久删除源策略

页面复用已读的有效依据，确需更新时按 CONTENT 只读核实源身份和名称修订，显示本币、名称、准确 ID、修订和永久删除后果。**删除源不会停止自动交易。已有应用、原单、持仓和固定回测仍保留。** 本人确认一次，取消不写入。用原详情直接展示，删除时不重复统计引用。

POST `S/configs/{strategyId}/delete` 用动作 `DELETE`，带目标 ID、`expectedRevision`、`payload.name` 和 `confirmation`。读取提供的 `deleteBasis` 只说明原对象，绑定本人会话、原进程及业务范围、交易对、源、名称、修订和期限。确认须明确同意永久删除。后台核真实依据与原结果，不能仅凭页面布尔值放行。应用引用数量变化本身不使确认失效。

只删除指定的源策略行，返回 `data={strategyId,name,deletedRevision,deletedAtUs,detailAvailable:false}`。名称可再用，身份不可复用。与[选用](APPLICATION.md#fix)竞争时，已先固定的配置独立有效，先删除则后来固定失败。

<a id="verify-delete"></a>

**验收**　源改名后拒绝旧确认。删除后同名重建，旧命令不能删新源。断线只查原结果。现有应用仍可读且不被暂停，快照保留时可复制。

<a id="export"></a>

## ST-05　导出全部源策略

首页策略库 → 导出全部。GET `L/export` 无筛选参数，返回 UTF-8 `application/json` 下载。由本人选择本地保存位置。文件含 `formatVersion="strategy-library-r01"` 和 `strategies[]`，每项仅 `symbol, name, description?, config`。配置内含独立格式及所有组件版本，包括关闭项仍保留的合法值。示例见[配置文件](CONFIG.md#example)。

按同一数据库只读快照取得所有交易对的已保存源，按 `symbol, nameKey, strategyId` 稳定取全，分块也要保持同一读取边界。空库可导出空数组。保留能无损读取的原配置及版本，导入另核实际支持。排除草稿、源身份、快照、实际运行开关、账务、密钥、账户和授权。导出不更改源，不启动运行。[主动初始化](../../03-DATABASE.md#reset)不要求先导出。

<a id="verify-export"></a>

**验收**　两币同名、超过一页、导出间源被编辑时，文件仍对应单一读取边界。不能证实取全、编码失败、下载中断或资源超限不报成功。页面不把服务器响应等同于本人已保存文件。

<a id="import"></a>

## ST-06　整份导入策略

首页选择本人文件，确认导入。POST `L/import` 用 `IMPORT`，`payload.fileText` 为完整 UTF-8 解码后的 JSON 文本。保留原始文本至后端严格解析，避免浏览器预解析吞掉重复键或改动精度。不得提交服务器路径。文件不继承当前窗口的币种。

1. **先检查整份。** 分别核 `strategy-library-r01` 封装、每项 `config.formatVersion`、成员类型、准确交易对、[名称与全部参数](CONFIG.md#validate)和版本。只用已核身份。同币只核一次，优先复用[已证现货身份](../market/SOURCE.md#rules)。初始化后也可直接选择文件，无须先开每个交易对窗口。仅缺必要身份依据时按 Market 的 `resolveSymbol` 规则在写事务外核实，不要求当前可交易，不取私有数据或下载指标历史。无法核准时列明待核范围，不能靠导入授予交易资格。按 `symbol, nameKey` 检查文件内部及现存源。同名跨币允许。一次列出能识别的问题，路径如 `strategies[2].config.stopLoss.loss`，附可识别的币种、名称和原因。语法损坏或资源不足时说明未核范围。
2. **再一次提交。** 按[导入事务](../../database/STRATEGY.md#import)在原操作和名称保护下复核。任何一项失败本次新增为零。不能覆盖、跳项、改名、静默升级或拆开提交。合法空集合返回 `NO_CHANGE`、数量 0 和空列表。成功返回 `data={createdCount,created[]}`，每项 `index, symbol, strategyId, name, revision` 对应原文件从零起的下标。资源须能承载整个操作及结果。
3. **按原结果办理。** 文件里每项独立新建，不应用、不启动、不恢复授权。取消提交不写。提交后失联只查 L 下原键。不能用当前同名数量倒推结果。错误改正后由本人明确发起新的导入。

<a id="verify-import"></a>

**验收**　第 10 项在写入前被同币重名抢占，前 9 项也不落库。成功 10 项后丢回包，重查仍为原 10 个 ID。重复键、无效 Unicode、未知版本、越权字段均不能部分通过。导出后在空库导入，逐项比对无损参数、单位、启用、树顺序和版本。

<a id="delivery"></a>

## 开发与验证

[正式轮](ROUND.md#schedule)只在原运行中推进。按[买入](BUY.md#signal)、[逐笔退出](EXIT.md#binding)、[正式历史](HISTORY.md#history)分别实现纯判断、原子提交和只读追溯。由 [Trading](../trading/README.md#functions) 复核并按用途处理。页面分开显示策略判断、模拟成交或实盘发撤事实。

实时模拟只在原计划点固定一次输入。普通无实变记进程完成，必要变化与全部建议同次提交。按 [RoundOutcome](ROUND.md#schedule) 解释 `COMPLETED_IN_MEMORY` 与 `NOT_RETAINED`，都不能交付动作。只有已提交且仍有效的原候选可供自动成交。历史回测沿段内计算及段末提交，实盘保持原可靠判断。

前端可以先用本地样例走通空库、比较、整份错误、换策确认和受限提示。后端共用一次配置定义，库管理和文件操作复用校验，指标只接收固定值。用 Mock 对照[完整状态](CONTROL.md#state)与模拟周期在同一可靠修订下的不同进程时间、重启缺值、未决和迟回。用实际接口核精度、身份、并发、原结果和显示时点。参见[界面独立验收](../../04-DEVELOPMENT.md#frontend)与[工程验证](../../04-DEVELOPMENT.md#checks)。
