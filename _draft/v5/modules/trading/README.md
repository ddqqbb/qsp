# Trading｜交易请求、执行和真实事实

[功能目录](#functions) · [页面协议](#http) · [实盘协议](#real) · [操作及阶段](#receipt) · [调用边界](#calls) · [数据分卷](../../database/TRADING.md#ownership) · [开发与验证](#development)

从交易对窗口进入原运行。看某次操作先查原结果，看交易经过先找原请求。实际订单出现后按订单查每笔成交、费用、撤单和处理进度。**接纳请求、交给传输、交易所受理、实际成交、经济应用各有自己的证据。**

<a id="functions"></a>

## 功能目录

| 功能 | 要解决的问题 | 核对 |
| --- | --- | --- |
| [TR-01 生成自动买入委托](EXECUTION.md#buy) | 预算内固定限价和数量 | [验收](EXECUTION.md#verify-buy) |
| [TR-02 生成自动退出委托](EXECUTION.md#exit) | 按原笔核普通综合费率、止盈底价或固定止损价 | [验收](EXECUTION.md#verify-exit) |
| [TR-03 预览及确认人工全量卖出](EXECUTION.md#manual) | 指定一笔，实盘低价提醒或模拟确认价 | [验收](EXECUTION.md#verify-manual) |
| [TR-04 核实交易条件与冲突](EXECUTION.md#check) | 分开核预计费用、真实支付与回退、反向单及规则 | [验收](EXECUTION.md#verify-check) |
| [TR-05 接纳并预占原请求](EXECUTION.md#accept) | 同一事务按原来源接纳请求并保护实际资源 | [验收](EXECUTION.md#verify-accept) |
| [TR-06 确定实盘客户订单号](DISPATCH.md#number) | 本表一次生成，撞号原次失败 | [验收](DISPATCH.md#verify-number) |
| [TR-07 认领一次发单或撤单](DISPATCH.md#claim) | 单独提交，原调用取得一次许可 | [验收](DISPATCH.md#verify-claim) |
| [TR-08 复核并向传输层唯一交出](DISPATCH.md#handoff) | 在不可撤回点执行最后一道检查 | [验收](DISPATCH.md#verify-handoff) |
| [TR-09 区分交出与外部结果](DISPATCH.md#outcome) | 按证据推进原责任 | [验收](DISPATCH.md#verify-outcome) |
| [TR-10 预览并确认单张撤单](CANCEL.md#manual) | 核同单剩余和本人确认边界 | [验收](CANCEL.md#verify-manual) |
| [TR-11 登记和执行唯一取消](CANCEL.md#register) | 本人及止损接管两种来源共用同一目标排他 | [验收](CANCEL.md#verify-register) |
| [TR-13 执行止损接管撤单](CANCEL.md#takeover) | 先核替换，再撤原单和等待重判 | [验收](CANCEL.md#verify-takeover) |
| [TR-14 归属订单与合并状态](FACTS.md#orders) | 核实际身份、订单关联、累计和终态 | [验收](FACTS.md#verify-orders) |
| [TR-15 归并逐笔成交及缺项](FACTS.md#fills) | 按成交根判同、补齐或保留冲突 | [验收](FACTS.md#verify-fills) |
| [TR-16 认列费用与补齐估值](FACTS.md#fees) | 按原费项和历史秒估值 | [验收](FACTS.md#verify-fees) |
| [TR-17 接收原来源并确认分量](FACTS.md#merge) | 按真实交付和原范围回查 | [验收](FACTS.md#verify-merge) |
| [TR-18 交付经济影响并核实应用](FACTS.md#delivery) | 先保护再按版本核各项实际效果 | [验收](FACTS.md#verify-delivery) |
| [TR-19 核清整笔数量与原策略初绑](FACTS.md#binding) | 按整笔已核净量及原应用核唯一初绑 | [验收](FACTS.md#verify-binding) |
| [TR-20 查原请求和本人操作](QUERY.md#requests) | 分开核本地接纳、发送和外部结果 | [验收](QUERY.md#verify-requests) |
| [TR-21 查看订单与取消进度](QUERY.md#orders) | 按原单展示累计、在途及限制 | [验收](QUERY.md#verify-orders) |
| [TR-22 查看成交、费用与应用](QUERY.md#fills) | 从逐笔追溯原费项、首次估值和争议 | [验收](QUERY.md#verify-fills) |
| [TR-23 核查未明发撤与订单](RECOVERY.md#unknown) | 以原身份求证，禁止未知重发 | [验收](RECOVERY.md#verify-unknown) |
| [TR-24 接续旧责任与封闭执行](RECOVERY.md#closure) | 逐项判断保护、释放和移交，严重故障按 [SYS-11](../../system/RECOVERY.md#fault) 全停实盘发撤 | [验收](RECOVERY.md#verify-closure) |
| [TR-27 查看实盘资格与当前动作](LIFECYCLE.md#admission) | 按交易对区分空闲、已有周期和待核 | [验收](LIFECYCLE.md#verify-admission) |
| [TR-28 为创建或首次启动准备依据](LIFECYCLE.md#prepare) | 只补本次实际缺项，沿原操作及实际覆盖核进度 | [验收](LIFECYCLE.md#verify-prepare) |
| [TR-29 确认创建实盘周期](LIFECYCLE.md#create) | 本金、应用、资格及回执一起成立 | [验收](LIFECYCLE.md#verify-create) |
| [TR-30 首次启动实盘判断](LIFECYCLE.md#start) | 首启才定计划，保留待启动方向 | [验收](LIFECYCLE.md#verify-start) |
| [TR-31 确认进入结束](ENDING.md#entry) | 一次确认，封闭原执行并授权自动交接 | [验收](ENDING.md#verify-entry) |
| [TR-32 核清旧执行与发撤先后](ENDING.md#paths) | 分清本地未知、已交出及确证未发 | [验收](ENDING.md#verify-paths) |
| [TR-33 本地核清结束条件](ENDING.md#review) | 只读进度和阻断，条件恢复自动续办 | [验收](ENDING.md#verify-review) |
| [TR-34 自动核实交接清单](HANDOVER.md#preview) | 按完整去向决定哪些未清项可以带走 | [验收](HANDOVER.md#verify-preview) |
| [TR-35 确定独立订单与真实接手方](HANDOVER.md#orders) | 原单、取消、交付和余责逐一对应 | [验收](HANDOVER.md#verify-orders) |
| [TR-36 自动完成结束交接](HANDOVER.md#confirm) | 同一截止冻结报告、迁属、释放资格并固定唯一去向 | [验收](HANDOVER.md#verify-confirm) |
| [TR-37 查看独立遗留订单](LEGACY.md#orders) | 首页独立查订单，批读实际占用 | [验收](LEGACY.md#verify-orders) |
| [TR-38 为遗留处置补齐证据](LEGACY.md#prepare) | 按本笔订单或选定资产意图取证 | [验收](LEGACY.md#verify-prepare) |
| [TR-39 整笔限价卖出遗留资产](LEGACY.md#sell) | 单笔全量只读，限价与低价提醒 | [验收](LEGACY.md#verify-sell) |
| [TR-40 撤销已发遗留订单](LEGACY.md#cancel) | 按已证原单撤届时未成余量 | [验收](LEGACY.md#verify-cancel) |
| [TR-41 取消确定未发的遗留请求](LEGACY.md#unsent) | 先封闭全部旧发送路径再本地取消 | [验收](LEGACY.md#verify-unsent) |
| [TR-43 核清后自动完成订单](LEGACY.md#complete) | 只解已证占用，保留未处置持仓 | [验收](LEGACY.md#verify-complete) |
| [TR-44 确认整笔归还原币](LEGACY.md#return) | 将选中一笔的全部可靠余量归公共 | [验收](LEGACY.md#verify-return) |
| [TR-45 归并跨截止事实](LATE-FACTS.md#route) | 沿真实身份定位原贡献及当前接手方 | [验收](LATE-FACTS.md#verify-route) |
| [TR-46 接续迟到成交与未清责任](LATE-FACTS.md#successor) | 保原根及消费先后，旧授权不复活 | [验收](LATE-FACTS.md#verify-successor) |
| [TR-47 核定周期清理范围](CLEANUP.md#inspect) | 按真实引用检查完整成员和独立保留 | [验收](CLEANUP.md#verify-inspect) |
| [TR-48 清理交易明细](CLEANUP.md#details) | 仅删本人确认的安全范围，保留两图 | [验收](CLEANUP.md#verify-details) |
| [TR-49 彻底删除已结束周期](CLEANUP.md#entire) | 整次成功或全不删，另一端仍可用 | [验收](CLEANUP.md#verify-entire) |
| [TR-50 释放最后一处遗留依赖](CLEANUP.md#release) | 核两端结清、晚写和共享依据 | [验收](CLEANUP.md#verify-release) |
| [TR-51 跨生命周期查原操作](QUERY.md#original) | 无周期号、已删或独立遗留按原域查 | [验收](QUERY.md#verify-original) |
| [TR-52 固定本场模拟规则](SIMULATION.md#model) | 共用模型与真实交易隔离 | [验收](SIMULATION.md#verify-model) |
| [TR-53 核定模拟成交条件](SIMULATION.md#eligibility) | 资格、轮初资金和唯一来源 | [验收](SIMULATION.md#verify-eligibility) |
| [TR-54 按本轮价格直接成交](SIMULATION.md#direct) | 判断参考、固定止损及人工确认 | [验收](SIMULATION.md#verify-direct) |
| [TR-55 交付模拟成交与费用](SIMULATION.md#settle) | 量化、原根及回执 | [验收](SIMULATION.md#verify-settle) |
| [TR-56 核实模拟原效果与截止](SIMULATION.md#close) | 成交签收、余仓及停止 | [验收](SIMULATION.md#verify-close) |

**模拟调用。** [回测](../backtest/EXECUTION.md#position)和[实时模拟](../shadow/EXECUTION.md#dispatch)按本轮历史位置或实际截取组织。Trading 在 [SIMULATED](SIMULATION.md#model) 域校验模型、直接成交、计费和核实截止。只提供本用途成交及效果查询。SHADOW 另有人工卖出和原操作查询。由原任务或模拟周期组织[候选与原动作核实](SIMULATION.md#close)，保原限制及未决范围。自动拒绝与本人命令分域，不开放实盘请求、撤单或操作写入口。已成的实时动作逐笔可靠，回测随原段保逐笔依据。

<a id="http"></a>

## 页面协议

按[会话与权限](../../02-SYSTEM.md#access)、[固定路由](../../02-SYSTEM.md#http)和[资源限制](../../02-SYSTEM.md#resources)处理。只开放正文列明的方法。无页面通用下单、代签、外部查询、补发、改价、批撤或手工登记交易所结果入口。

| 简写 | 前缀和定位 |
| --- | --- |
| `T` | `/api/trading/runs/{purpose}/{businessRunId}`。REAL 与 SHADOW 各用原周期，BACKTEST 用子运行。GET 另带查询参数 `symbol`，POST 体必带 `symbol,scope={purpose,businessRunId}`。核原运行固定交易对及本人资格 |

`runs / orders / requests / operations / manual-exit / cancel / fills / preview` 等固定段先匹配，再解析类型。内部路径 ID 为单段规范 UUID，`orderRef,fillRef` 为本地不透明引用。禁止直接传客户号、外部订单号或裸成交号代替。非法编码、重复段、越域、不明对象不投其他入口。运行清理后不能转到新周期。

- **读。** GET、HEAD、订阅和预览只用已有本地证据。跨模块组合用同一短只读 REPEATABLE READ，内存另核版本和时点。多次读取不假定同一截面。列表 `Page<T>` 可传 `cursor?,limit?`，1 至 100，默认 100。区间 `[fromUs,toUs)`。稳定游标绑定域、筛选、排序、末键和实际读取修订，变化致失效返回 409 后重读。
- **字段。** `?` 表示按条件可省，未允许不传空。ID、引用、枚举、UTC Unix 微秒、整数、修订、原币数量和价格用字符串，开关布尔，精确值遵守[无损表示](../../03-DATABASE.md#values)。视图给 `readAtUs,revision,coverage,missing[],reasons[]`，运行视图给 `symbol,scope`。覆盖 COMPLETE、PARTIAL 或 UNKNOWN。缺证、实际零与不适用分列。
- **写。** POST 必须本人有效会话、精确 Origin、JSON、CSRF 和当前权限，预览也须核。活动运行的本人交易只用于已启动且未进入结束、确有授权的 REAL 或 SHADOW。BACKTEST 只读结果。预览无外查、占位、确认消费及资金效果。活动交易按该动作确认后准备执行证据。实盘生命周期与独立遗留另有本人明确的准备入口。票据与权限不跨目标、窗口身份、运行或用途借用。
- **确认。** 本人确认命令带 `operationId,target={action,objectRef},payload,expectedRevision,previewRef,confirmation={accepted:true,basisRef}`，`basisRef=previewRef`。各动作另列字段。本人确认绑定预览所示对象、范围、时限、内容、修订和实际风险。拒绝未知字段、批量、带入权限事实及客户端指定来源。修改实质条件须重看，只有正文明确的同一目标变化可沿用。
- **响应。** 已证成功或无变化 200，待处理或待核 202，参数错误 400，会话或权限 401/403，当前不可取 404，原内容、版本或范围冲突 409，业务不适用 422，限额或服务不可用 429/503。用 `Error` 返回稳定原因及真实等待边界，有可靠原操作时附 `outcome`，不能把 HTTP 失败伪装成已保存拒绝。

<a id="real"></a>

### 实盘周期与独立处置

| 简写 | 解析与权限 |
| --- | --- |
| `T0` | `/api/trading`。`real/{symbol}` 按单段规范交易对取资格及拟建目标。唯一账户、真实来源和环境由服务端核定。路径和命令有同一字段须完全一致 |
| `TR` | `/api/trading/runs/REAL/{businessRunId}`，只匹配 T 中 REAL 的相应子路径。GET 用查询参数 `symbol`，POST 带 `symbol,scope`，`cycleId` 即该原运行 ID |
| `O` | `T0/legacy/orders/{legacyId}`，独立订单。按原身份、当前当次责任和修订核。不能以订单号、请求或资产键改投 |
| `L` | `T0/legacy/assets/{legacyAssetId}`，单笔遗留动作。资产详情从 [Portfolio](../portfolio/LEGACY.md#assets) 读。按原周期、原买入、独立资产键及实际修订核 |

固定的 `real / start / end / entry / history / cleanup / legacy / orders / assets / prepare / preview / confirm / operations` 等先核完整方法、段数及本域，再解析标识。O、L 和无周期的创建不构造运行 `scope`。原来源只用于校验，不从前端取得账户权限。虚拟用途不能命中。入口只有正文列出的 GET、POST，页面打开、恢复可见、手动刷新及操作后读本地。每资源最多一个在途，读取失败或页面断开后由本人[重载或重连](../../system/UPDATES.md#read)。原命令按原键有限观察，遵守已证等待。过时响应不盖新结果。沿用可见运行的既有通知，不增加订阅、周期轮询或日志补读。

- **准备。** 只有 [实盘准备](LIFECYCLE.md#prepare) 和 [本笔补证](LEGACY.md#prepare) 可按对应主动意图申请所需资料，使用 `operationId,target,payload,expectedRevision`。前者按交易对，后者按路径原键及 `PREPARE_ORDER / PREPARE_ASSET` 区分，资产意图置于 `payload`。不消费处置确认，不隐含卖、撤、恢复或清理。
- **预览和确认。** 预览按实际动作带原对象、输入及所见修订，只算本地影响，给 `previewRef,expiresAtUs,expectedRevision,coverage,missing,blockers` 及完整依据。预览按原值重建或有界临时依据核对，等待本人时不持锁。仅证据换新且实际含义未变可沿用，不延长授权。确认按上述共同命令，`target.objectRef` 取交易对、周期、独立订单或资产原键，动作取各节枚举，业务参数在 `payload`。结束周期一次确认，独立处置和历史清理分别授权。过期、跨对象、换模式、同额换成员均不能沿用。
- **状态。** [创建与首启](LIFECYCLE.md#create)分别生效。[进入结束](ENDING.md#entry)封闭原执行，原挂单可能成交。条件具备后[最终交接](HANDOVER.md#confirm)自动按同一截止冻结与迁属。以后只按[现行责任](LEGACY.md#orders)办理，旧周期可按[两项历史选择](CLEANUP.md#inspect)独立清理。活动交易接口不接遗留，原操作可按 [T0](QUERY.md#original) 在准确原域查证。

**联查**　无周期号可查原创建。把 SHADOW 代入 TR、用旧周期替换独立键、预览夹带本人确认、借补证发单或用同一确认重复处置均拒绝。GET 不推进结束或处置。

<a id="receipt"></a>

## 原操作与业务阶段

<a id="domains"></a>

### 本人命令如何定位

提交前，页面按本次命令保留 `operationId`、所属域、原 `target` 及适用的交易对和运行。由页面自动带回查询条件，本人不输入编号。写入时后端从已核准的入口和动作确定 `operationDomain`，不接受页面另选写入域。下表的目标是提交时的 `target.objectRef`，后来取得的订单号、周期号或接手方不能替换它。

| 操作域 | 动作 | 原目标 | [原结果入口](QUERY.md#original) |
| --- | --- | --- | --- |
| `RUN_TRADE` | `MANUAL_EXIT`、`CANCEL_ORDER` | 分别为 `logicalBuyId`、`orderRef` | T，人工卖出限 REAL 或 SHADOW，撤单限 REAL |
| `REAL_LIFECYCLE` | `PREPARE_REAL`、`CREATE_REAL` | 原 `symbol`。准备首启还在原内容中绑定 `cycleId` | T0。已证关联原周期时也可用 T 的 REAL 路径 |
| `REAL_LIFECYCLE` | `FIRST_START`、`ENTER_END`、`CLEAN_HISTORY` | 原 `cycleId` | T 的 REAL 路径或 T0 |
| `LEGACY_ORDER` | `PREPARE_ORDER`、`CANCEL_ORDER`、`CANCEL_UNSENT` | `legacyId` | T0 |
| `LEGACY_ASSET` | `PREPARE_ASSET`、`SELL`、`RETURN` | `legacyAssetId` | T0 |

活动单撤与遗留单撤虽同名，前者核运行内原单，后者核独立订单责任。原操作随原域查询，交接不改域。自动候选及其受理、发撤认领和经济应用按各自业务身份核查，不能借本人命令入口取得执行权。[订单三种命令](LEGACY.md#prepare)按原独立单核成立修订及当次实际修订，撤已发关联实际取消号，取消未发只封本地请求。资产三种命令绑定原笔，准备只补证，卖出看所建请求，归还看原整笔转属。对象退出后按[原效果](QUERY.md#original)查，不能改投同一资产的后续卖单。

### 命令效果与当前进展

按[共同五态](../../02-SYSTEM.md#operation)返回 `OperationView`。`APPLIED / NO_CHANGE / REJECTED` 已知，`PENDING / RESULT_UNKNOWN` 未有最终结论。`data={action,appliedParts[],pendingParts[],observedAt,originalRevision?,requestId?,cancelOperationId?,currentRestrictions[]}` 与各动作专有项分列。`status` 仅描述本人原命令约定的效果。人工单本地已接纳、撤单责任已登记都要显示随后实际进展，不能用一项已成推论对外已成。`ENTER_END` 的 `APPLIED` 表示已可靠进入。另列原操作下的进度与 `receipt?`，从 Portfolio [唯一交接结果](../portfolio/LIFECYCLE.md#transfer)组合读取，仅交接已证才展示已结束。已知性从原五态得出，期望版本随规范内容核。自动成功查请求的接纳依据，无请求的正式拒绝或未决才查来源操作。页面分别显示原效果、现资格、认领、交出、受理、成交与应用。

1. 先认证及核访问域、格式和原身份，查同域原操作、原业务来源和规范内容。同键同内容返回原效果并标当前变化，无需再消耗确认。内容含原目标、适用的已核定数量与本人限价、确认依据、接受项及预期修订。模拟人工成交价属于原效果，不能作为重放请求的新参数。同键不同内容冲突。不同键也不得重复利用同一确认或候选。
2. 仅新动作检查当前业务资格、确认及原资源。在保护中复核后以[原操作](../../database/TRADING.md#operation)记录实际效果。失败时展示哪一项未办和对旧责任的影响。过期重新预览不得把结果未明的原单当作已封闭。
3. 丢响应按 [T 原操作](QUERY.md#requests) 或 [T0 原操作](QUERY.md#original) 查询。权限丢失先恢复合法访问，不能凭 404、超时或页面当前值换身份重做。旧历史已清且无可核原据时明示不可核。

<a id="calls"></a>

## 组织与交付

| Trading 做什么 | 调用与约束 |
| --- | --- |
| 核交易对象 | 向 [Strategy](../strategy/ROUND.md#candidates) 取原建议、方向及控制历史，向 [Portfolio](../portfolio/DECISION-INPUT.md#recheck) 取资源、持仓和保护。Trading 不解释信号树、不写成本表 |
| 核实盘资格 | 通过 [Market](../market/PRICE.md#api) 取规则与价格，通过 [Account](../account/SOURCE.md#execution) 核当前实际来源、激活与证据。[激活](../account/README.md#activate)只核本次账户和权限。激活后 Trading 先核原发撤、订单、费用及未清责任，再按用途组织逐周期恢复或具体动作。Account 不接纳订单、不核资金归属 |
| 组织原子动作 | 实盘按[顺序](../../03-DATABASE.md#locks)先核全部早序保护，同库各方只写自己的对象。实盘[整笔锁](../portfolio/POSITION.md#lock)按其入口组织，自动请求接纳、交易归并和经济交付分别按实际责任组织 |
| 虚拟运行 | 只暴露受限模拟方法。Shadow、Backtest 在自己的合法时钟和原序调用。虚拟成交和费用用固定模型，不碰 Account、实盘门、真实编号、实盘签名、实有资金和真实遗留。无账户也应能完成模拟 |
| 生命周期 | 接收准确运行资格、执行代次与截止。封闭和交接核[原责任](RECOVERY.md#closure)。按原请求批读 Portfolio 保护，按资产键从本方筛关联单。独立遗留不借用活动运行的接口、控制、授权或资金 |

<a id="development"></a>

## 开发与验证

按[完整功能](../../04-DEVELOPMENT.md#split)开发。前端可先用本地样例覆盖无订单号、部分成交待费、旧响应、撤中再成和待核。在人工预览和详情分列预计费用、实扣原币和已证等值，显示可能偏差、价格依据及受限原因。Mock 覆盖费率变化后原单未交出、已挂不调单及跌穿固定价未成交。另测实扣已入但等值未定、首次补价后同秒改报、旧确认和两个同额独立费项，成交详情与遗留页按同一原键标出已用、缺项和争议。后端先固定原身份、只读合同和纯计算，接纳与交出分开验证，事实归并和经济影响按同一组来源联调。不可只测正常响应或以页面样例代替实际约束。补充原进入已成而交接受阻、清明细后原去向仍在、整删后仍有单、资产筛单为空或版本过期的本地样例。

**费用与清理联调。** 同一费项分别给原本无需、仍需补价、已可靠固定、原用途已可靠结束的独立样例。实扣不明另列，不能用空估值版判断。对照原币、估值和精确交付，模拟已用未确认及部分待用。原周期整删后只按独立身份核原卖单后续成交、净余与款费，页面不显示推算收益。核详情已清、旧游标失效、传递确认丢失和共享价仍在途。

核[联合场景](../../04-DEVELOPMENT.md#cases)、断电、跨进程排他、额度争用、时钟误差和真实传输行为。采用无真实发送能力的验证替身时明确覆盖边界。[实盘启用](../../04-DEVELOPMENT.md#real-gate)另需完整证据和本人授权。
