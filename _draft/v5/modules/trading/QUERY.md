# Trading｜请求、订单和逐笔查询

[功能目录](README.md#functions) · [查原请求和本人操作](#requests) · [查看订单与取消进度](#orders) · [查看成交、费用与应用](#fills) · [跨生命周期原操作](#original)

运行内查询使用 [T 运行协议](README.md#http)。先选运行，再按本人原操作、原请求、订单和成交依次展开。能看到原请求就能检查「到哪一步」，无需先有交易所订单号。所有接口只读本地，不隐式发单、撤单、查询私有接口或应用费用。

<a id="requests"></a>

## TR-20　查原请求和本人操作

| 入口 | 查询参数（另带 T 的 `symbol`） | 返回 |
| --- | --- | --- |
| GET `T/requests` | `candidateId?,operationId?,logicalBuyId?,side?,pendingOnly?,fromUs?,toUs?,cursor?,limit?` | `RequestList={requests:Page<RequestItem>,sourceOutcome?,coverage,reasons[]}`，按本地接纳时点、请求 ID 倒序。多项关联只列一次 |
| GET `T/requests/{requestId}` | 无 | `RequestDetail`。只查同一用途、运行和交易对的原请求 |
| GET `T/operations/{operationId}` | 必填 `operationDomain,action,objectRef`，按[本人操作域](README.md#domains)取原值 | [OperationView](README.md#receipt)。核原运行、目标及[实际关联](#original)，给分量效果、未决和相关引用 |

`T/requests` 的 `operationId` 仅在本运行的 `RUN_TRADE` 内筛选直接关联的请求，不能用该筛选取回生命周期操作或替代原结果查询。

查询本人原结果时，`operationId` 取路径原号，`action,objectRef` 分别取原 `target` 的两项。路径的用途和运行号共同确定 `scope`。例如同一周期、同一操作号，人工卖出带 `RUN_TRADE`、`MANUAL_EXIT` 和原 `logicalBuyId`，进入结束带 `REAL_LIFECYCLE`、`ENTER_END` 和原周期。

`RequestItem` 含 `requestId,sourceKind,sourceRef,acceptedAtUs,side,type,timeInForce,quantity,price,logicalBuyId?,dispatch,externalState,orderRef?,pendingParts`。`side=BUY / SELL`，`pendingOnly` 为布尔，按真实未清范围筛。按原候选查询须先核该候选在本域，不能用裸 ID 穿透另一运行。原自动来源有已证拒绝但无原请求时，在 `sourceOutcome` 给原受理依据和原因，不造请求行。

详情加 `authorizationSummary,subject,ruleRefs,protection?,newClientOrderId?,claimEvidence?,transmission?,orderLink?,cancelRefs,impact,originalOutcome,currentAvailability`。`subject` 由[原请求](../../database/TRADING.md#request)直接给出。运行买入和活动卖出都返回原 `logicalBuyId`，独立遗留新卖出核 `legacyAssetId` 及当次修订，交接只改变处置权，不改变这次授权目标。`protection` 按原 `requestId` 核实际预占成立范围、原授权对象、原与现承担者、单位、原量、消费、已释、剩余、关闭依据、修订及缺口。查空不宣告未接纳或全释。按本人权限展示客户号及外部关联。来源候选按[原判断](../strategy/HISTORY.md#detail)查看。历史交易对、有效窗、当时依据按同域原轮取得，原请求实际接纳、交出和受理再按各自证据展示。不能把历史原授权当作当前授权。只提供业务依据，禁止泄露凭据、真实签名和可执行请求。由原请求 `buy_id, qty, accepted_at` 映射 `logicalBuyId, quantity, acceptedAtUs`。方向、类型、时效及防自成交模式依已固定来源规则还原，不套新版本。原业务意图用来源、授权与目标展示，不另编号。

### 为什么没成交

- 无原候选时先看计划、控制、当时信号和资金。未保留的普通轮原因不可还原。
- 有建议但查不到请求时，分开说明已证未接纳、来源拒绝、结果未知、已清历史和无覆盖。与原操作结合，空页不能证明未发。未留普通中间值与合法清理分别说明。历史候选已失效不抹掉当时的可靠原结果。
- 已接纳后分别看本地预占、唯一认领、[交出分类](DISPATCH.md#outcome)、订单映射、真实成交和应用。即使订单为空仍展示原请求和当前未核内容。
- 本人原操作与当前业务状态分开。查原键不可用或已失权不提供「换号再试」。[严重故障](../../system/RECOVERY.md#fault)按首页现有状态查看全实盘停止原因及未清范围。

<a id="verify-requests"></a>

**验收**

同一交易对两个运行的同名筛选不得串单。客户号冲突原操作显示已拒，不能多一张请求。已接纳、认领提交不明且没有外部订单号时仍可定位，占用可见。以同币两笔买入键分别查原卖出，只命中各自请求。实际发撤后页面断线重开不新增传输。

同一 REAL 周期上述两次操作分别返回各自效果。去掉域、改用同名遗留撤单或错用另一周期均不能取回原结果。只换目标再提交同域同号命令不得新增效果。

<a id="orders"></a>

## TR-21　查看订单与取消进度

| 入口 | 可选筛选 | 返回 |
| --- | --- | --- |
| GET `T/orders` | `requestId?,logicalBuyId?,side?,activeOnly?,fromUs?,toUs?,cursor?,limit?` | `Page<OrderItem>`。按订单原业务时点和本地 orderRef 稳定倒序，缺时点另标未核，不编造原时间 |
| GET `T/orders/{orderRef}` | 取消记录续读 `cursor?,limit?` | `OrderDetail`，含同单 `Page<CancelItem>`，按登记时点及取消键倒序 |

`T/requests`、`T/orders` 及其子路径只限 REAL。SHADOW 人工卖出查本人原操作。两种模拟都从[成交与费用](#fills)按本运行的实际来源查看。

`OrderItem={orderRef,requestId,orderKind,orderTimeUs?,side,timeInForce,price,quantity,executed,reportedTotal?,remaining?,state,terminalKnown,cancelPending,unresolved}`。按[原单事实](FACTS.md#orders)列已证和累计，来源状态与本地解释分列。`activeOnly=true` 不得把未证终态的相关责任当已结束漏掉。受管订单须核准确原请求。在办核现持有者，核清后仅存证的映射只按原查询范围查证，不列为活动单或当前遗留待办。外单或尚未确权的单不作本运行的受管单展示，按实际关联显示未明、冲突、锁量和限制。缺实单号从原请求查在途，不编造订单。查询结果不能直接用作执行冲突的全部成员。

详情另有 `externalOrderId?,associationEvidence,originalTerms,actualStatus,fillCoverage,feeCoverage,preventedQty?,actualCanceled?,reservations,subjectRefs,cancels,continuingResponsibilities`。`subjectRefs` 只投影已证原请求的原买入或独立资产引用，不由当前持仓拼回授权。客户号变更仅随必要原事实说明，不能承诺从旧号反查。订单时间未知且筛选所需覆盖不能证明时标缺口。余量区分名义未成、当前可撤和实际已撤。占用及[持仓](../portfolio/POSITION.md#position)按原引用查看，禁止由订单列表合计推算余额。

`CancelItem` 按 `MANUAL / TAKEOVER` 展示本人或止损接管的原取消依据、登记时余量、当前进度、实际交出、撤单结果、仍待目标核清的部分。按钮按最新资格提示[本人单撤](CANCEL.md#manual)，提交重新验权。撤单被拒不等于原单终结，撤成也不表示占用已释放或允许立即重挂。

<a id="verify-orders"></a>

**验收**

原量 10，实际成 6 撤 4，未成交显示 4、可撤 0、撤成 4，不能把 4 记作成交。已撤未清费保留相应占用原因。待核的原单不能因当前活动列表查无而从责任视图消失。旧操作详情不得显示同币新周期的单。仅有客户号或外部单号而原请求无法核实，不显示可执行的受管撤单。

<a id="fills"></a>

## TR-22　查看成交、费用与应用

| 入口 | 可选筛选 | 返回 |
| --- | --- | --- |
| GET `T/orders/{orderRef}/fills` | `fromUs?,toUs?,cursor?,limit?` | `Page<FillItem>`，按真实成交时点和 fillRef 稳定升序，同刻不按收到顺序判断业务前后 |
| GET `T/orders/{orderRef}/fills/{fillRef}` | 费项续读 `cursor?,limit?` | `FillDetail`，与上行均仅 REAL。核两层身份和真实关联。冲突未核不越单借用 |
| GET `T/fills` | `candidateId?,logicalBuyId?,action?,fromUs?,toUs?,cursor?,limit?` | 仅 SHADOW、BACKTEST。`Page<FillItem>`，按原成交业务时点及 fillRef 稳定升序 |
| GET `T/fills/{fillRef}` | 费项续读 `cursor?,limit?` | 仅 SHADOW、BACKTEST。`FillDetail`，核原运行、来源和访问资格 |

`FillItem` 给 `fillRef,orderRef?,businessAtUs,side,price,grossQuantity,quoteAmount,liquidity?,factRevision,feeStatus,applicationStatus`。详情给 `tradeId?,sourceRefs,rawTimePrecision,association,conflictRefs,feeItems,deliveryCoverage,receiptRefs,appliedParts,pendingParts,positionRefs`。真实 ID 按来源准确表达。模拟省略实盘专属字段，另给 `sourceKey,action,logicalBuyId?,candidateId?,operationId?,referenceAtUs,referencePrice,stopPrice?,modelRef`、原秒可知依据、费用与经济签收。固定止损分别展示判断价和成交价。不返回其他账户或共用来源页的无关内容。实盘按成交根和有效事实版读已证值，`conflictRefs` 只列有权查看的争议依据。新成交、原缺项、重复与已确认值矛盾分别说明。虚拟按原成交的 `sim_basis.feeAmount` 给出费用（含零），不要求存在真实费项、首版事实或实盘待交记录。

**模拟候选的去向。** 成交列表只列实际成交。由子运行或周期详情按[原效果核查](SIMULATION.md#close)取已成、已证未成和未明，按原来源与策略建议对应，未成交不填虚假 `fillRef`。自动动作不经本人原操作、真实请求或订单入口反查，实时模拟人工卖出沿原操作另核。

实盘每一 `FeeItem` 给原稳定费项、承担者、资产、带符号数量、真实时点、`feeRevision,valuationRevision?,valuationStatus`、适用的原秒收盘和固定等值、补齐及未解原因。按费项键稳定分页。沿[费项证据](FACTS.md#fees)区分原本无需、仍需补价、已可靠固定、原用途已可靠结束，另列缺证或争议。空估值版不能单独判。实扣和估值版分别核对内容，不合并排序判新旧，不因重读重新折算。可核实金额、估值缺口、已接收和实际已用分别说明。分列传递确认、已用未确认、部分待用、现承担及原因。独立成交显示实际扣量、公共款费及可证覆盖，不填利润或虚列零成本。核[经济回执](FACTS.md#delivery)和[收益](../portfolio/ECONOMICS.md#results)，不把本页费用小计当作整单，不以预估收益改写已实现值。

### 刷新和缺口

可见实盘或实时模拟先按需订阅[同一窗口](../../02-SYSTEM.md#events)，再读现状。`tradeChanged` 提示按用途重读实盘请求、实盘订单或成交结果，`positionChanged` 提示重读[资本及本金限制](../portfolio/CAPITAL.md#available)与持仓。打印另由本人控制。通知只示变化，不承诺先后和完整交付。普通页面按打开、恢复可见、操作后及本人刷新读取，无独立交易事件流、回放或周期轮询。回测无实时订阅。

同一资源至多一读在途，合并同时到达的刷新意图。按窗口代次、运行、范围和修订丢弃旧响应。无效游标作废，缺口按原范围重读。读取失败或页面断开后由本人[重新加载或连接](../../system/UPDATES.md#read)，只读本地。仍有权才保留最后可信值，标原时点和缺失范围，无值显示未取得。失权清除显示。原操作按原键有限观察，实际限流照常有效。

<a id="verify-fills"></a>

**验收**

同一成交两份来源只出现一笔，原费用两个明细和汇总不叠扣。BNB 已扣未定价显示原币和缺口，首次可靠补价后经济应用只变对应项。验证旧实扣版相同但估值版本不同、无须估值、待估值、可靠终止、同一已证实费改报各路径，展示原值与真实缺口，不用新版提示覆盖原值。跨单 fillRef 拒绝。两种模拟用本域 `T/fills` 区分同价不同来源。SHADOW 只查本周期，BACKTEST 只查本子项，访问订单子路径拒绝。切换周期时旧响应迟到不覆盖当前列表，断线或打印关闭后仍能查正式事实。

<a id="original"></a>

## TR-51　跨生命周期查原操作

GET `T0/operations/{operationId}` 查实盘生命周期或独立遗留的本人原结果。与 [T](#requests) 同样必传查询参数 `operationDomain,action,objectRef`，原域涉及交易对时另传 `symbol`。用[入口与动作对照](README.md#domains)核准组合。T0 不要求运行路径，只接收表中已列的原生命周期及遗留操作，活动交易须沿原运行定位。

- **创建尚无号。** 用 T0、原拟建交易对和原操作查。取得周期号后，T 的 REAL 路径必须核创建实际产生的周期，`objectRef` 仍为原交易对。准备首启核原内容中的周期，准备创建不能凭同币关联到后来建立的周期。
- **已有周期或已清理。** 生命周期操作在 T、T0 均可查时，同一原键只读同一份回执。原周期已删时按 T0 核存续依据，不能用当前活动周期代答。独立遗留以原域、操作号及当次目标查存续效果，不限定目标仍在列表。按原修订、真实后继和适用确认核实际关系，不要求旧周期仍在。明细已清时仍可查原交接、冻结、日值与两图，不倒推费项或恢复已清成交。整删后仅按独立权限查存续对象及所需实际依据。未留、已清、缺证及无权分别处理。
- **定位失败。** 缺必填项、重复歧义参数或非法组合按格式错误处理。会话或权限不足先拒绝。按域与操作号唯一定位后再核动作、目标、适用的账户、交易对及运行。无权对象不得泄露。有权范围内已证内容冲突返回 409，当前无可查原据返回 404。404 不证明原操作未生效。禁止按最新时间、同名动作、其他域或当前持有者另找结果。

`readOperation` 先核本机有效会话、当前进程、实际来源、本人访问资格和完整原键。实盘核稳定账户，SHADOW 只核原虚拟范围，不取真实账户。只返回本地 [OperationView](README.md#receipt) 或明确错误。分列原动作实际效果、已核范围、仍待核、原时点和当前处置进展。未有可返回的原操作时只给有权范围内不可查的原因，不拼造操作结果。GET 不加锁推进恢复、不外查、不再次清理。对 `ENTER_END`，与 [readEndProgress](ENDING.md#review) 共用短只读 `REPEATABLE READ` 截面组装规则，携原周期及进入域号调用 [readRealEndBasis](../portfolio/LIFECYCLE.md#transfer)。`APPLIED` 只表进入，另给核清中、受阻、已交接及不可核范围。已证交接才给[九项原结果](HANDOVER.md#confirm)，不据当前资格、余额或列表回填。

**反查当次效果。** 按[四域原目标](README.md#domains)核主体、动作和规范内容，保适用的成立修订、当次预期修订和原确认，后继不能改写它们。可从目标和成立修订或原请求、真实取消号反查，再以原域及操作号精确复核。准备类查原补证结果。`SELL` 查原资产目标和所建请求，不能把另一次卖出当原单。`CANCEL_ORDER` 查本次实际取消号及原单，`CANCEL_UNSENT` 只查原请求和永久封路。`RETURN` 查原整笔唯一转属。必要原效果独立可核，已退出不按今日对象重算，已合法清尽则明示不可核。

**后台如何证实原提交。** `resolveOriginal` 按[原结果未知](../../03-DATABASE.md#unknown)核原内容、原保护和可能两侧。封闭原执行者与迟到写，证明原事务已终结。原键和全部影响按共同排他保护，尚无行的位置用真实唯一占位或稳定上级隔离新增，占位不证明成功。等锁后另发 READ COMMITTED 语句查各方，不沿用等待语句的旧截面。超出短门先退出，按全序重取。

| 原目标 | 必须对上的分量 |
| --- | --- |
| 准备、补证 | 按原操作及适用 Market 工作查已得证据、实际在途、缺口、接收与应用。私有临时进度不跨启动，不恢复普通用量。原一次许可独立核实，不得重领 |
| 创建、首启 | 空闲修订、实际周期和资格、本金转属、初始权益及初始根、应用与参与结果。首启另核原创建、真实首刻、同刻计划、方向和发布 |
| `ENTER_END` | 查原进入、原代次封闭与当时资格，分列[当前进度](ENDING.md#review)。沿原键核 Portfolio 唯一交接依据、截止、永久停止、尾量、报告及日值、公共与各笔遗留、订单、消费前序、占用、实际接手和资格释放。已进入不推定交接已成 |
| 周期内发单、撤单 | 发单核原域、来源、意图、请求行内的唯一目标、同请求键的资源预占、整笔占用或卖出保护。撤单核原取消操作和同一原单。认领、交出和成交分别取证 |
| 遗留发撤和本地处置 | 独立新卖出的原目标及修订、原责任成立版本、H、真实订单及取消和对应资金。未发取消核永久禁发，自动核清按原责任查实际应用、负担及待办变化，归还核单笔全部余量、两端和唯一效果 |
| 历史清理 | 原模式、确认成员、各方实际移除及保留、交接可续办、共享依赖、旧写封闭、日值、摘要、外壳及两图。新周期和后继变动另核次序 |

原提交和原保护不明时保恢复所需最小依据并限制相关动作。可靠成立只回原效果，可靠回滚保原前态。仅确证原未成、迟到路径全封且原授权和内容仍有效，才可按原功能继续。恢复程序不自行补发、重删、换键或重取截止。效果不齐保持待核。经[最后使用](CLEANUP.md#release)合法清尽后，能证当前状态却不能证当次提交时明确「原结果不可核」。无永久删除回执。旧对象消失后旧确认不再可执行。

<a id="verify-original"></a>

**验收**

- 首次创建断线未得周期号，原键查到已分配及应用，不重建。最终提交丢回包后已有后续成交，按同一原截止和接手证据核结果，不取现余额代替。
- 先用 T0 查创建，再以实际周期经 T 查同一操作。两次原效果及创建依据一致，换当前同币新周期不命中。跨域同号、同域异目标、错币及活动交易误投 T0 均不得返回无关回执或增加一次执行。另测独立卖出后撤清、同笔重挂、归还后再查旧操作。必须逐次给准确原效果或明确不可核，不以当前待办重定向。
- 整删回包丢失且可靠依据已合法清尽，404、空表和待办消失都不足以断定原命令成功或允许重做。新周期同币、订单同号、旧库回退均不续用旧执行权。已发现实际来源或连续性严重失证转[全实盘停发撤与重启核查](../../system/RECOVERY.md#fault)。
