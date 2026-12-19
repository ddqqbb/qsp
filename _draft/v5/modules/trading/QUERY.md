# Trading｜请求、订单和逐笔查询

[功能目录](README.md#functions) · [查原请求和本人操作](#requests) · [查看订单与取消进度](#orders) · [查看成交、费用与应用](#fills)

使用 [T 运行协议](README.md#http)。先选运行，再按本人原操作、原请求、订单和成交依次展开。能看到原请求就能检查「到哪一步」，无需先有交易所订单号。所有接口只读本地，不隐式发单、撤单、查询私有接口或应用费用。

<a id="requests"></a>

## TR-20　查原请求和本人操作

| 入口 | 可选筛选 | 返回 |
| --- | --- | --- |
| GET `T/requests` | `candidateId?,operationId?,logicalBuyId?,shareId?,side?,pendingOnly?,fromUs?,toUs?,cursor?,limit?` | `RequestList={requests:Page<RequestItem>,sourceOutcome?,coverage,reasons[]}`，按本地接纳时点、请求 ID 倒序。多份关联只列一次 |
| GET `T/requests/{requestId}` | 无 | `RequestDetail`。只查同一用途、运行和交易对的原请求 |
| GET `T/operations/{operationId}` | 无 | [OperationView](README.md#receipt)，本域本人卖出或单撤的原操作，含分量效果、未决和所关联的原请求、取消或目标引用 |

`RequestItem` 含 `requestId,sourceKind,sourceRef,intentId,acceptedAtUs,side,type,timeInForce,quantity,price,logicalBuyId?,shareId?,dispatch,externalState,orderRef?,pendingParts`。`side=BUY / SELL`，`pendingOnly` 为布尔，按真实未清范围筛。按原候选查询须先核该候选在本域，不能用裸 ID 穿透另一运行。原自动来源有已证拒绝但无原请求时，在 `sourceOutcome` 给原受理依据和原因，不造请求行。

详情加 `authorizationSummary,subject,ruleRefs,protection?,reservationRef?,newClientOrderId?,claimEvidence?,transmission?,orderLink?,cancelRefs,impact,originalOutcome,currentAvailability`。实盘有权才展示客户号及外部关联。模拟显示该用途原观察和处理阶段，无真实签名、认领及订单号。来源候选按[原判断](../strategy/HISTORY.md#detail)查看。不能把历史原授权当作当前授权。只提供业务依据，禁止泄露凭据、真实签名和可执行请求。

### 为什么没成交

- 无原候选时先看计划、控制、当时信号和资金。未保留的普通轮原因不可还原。
- 有建议但查不到请求时，分开说明已证未接纳、来源拒绝、结果未知、已清历史和无覆盖。与原操作结合，空页不能证明未发。
- 已接纳后分别看本地预占、唯一认领、[交出分类](DISPATCH.md#outcome)、订单映射、真实成交和应用。即使订单为空仍展示原请求和当前未核内容。
- 本人原操作与当前业务状态分开。查原键不可用或已失权不提供「换号再试」。灾后保护按[独立域](RECOVERY.md#disaster)查。

<a id="verify-requests"></a>

**验收**

同一交易对两个运行的同名筛选不得串单。客户号冲突原操作显示已拒，不能多一张请求。已接纳、认领提交不明且没有外部订单号时仍可定位，占用可见。实际发撤后页面断线重开不新增传输。

<a id="orders"></a>

## TR-21　查看订单与取消进度

| 入口 | 可选筛选 | 返回 |
| --- | --- | --- |
| GET `T/orders` | `requestId?,logicalBuyId?,shareId?,side?,activeOnly?,fromUs?,toUs?,cursor?,limit?` | `Page<OrderItem>`。按订单原业务时点和本地 orderRef 稳定倒序，缺时点另标未核，不编造原时间 |
| GET `T/orders/{orderRef}` | 取消记录续读 `cursor?,limit?` | `OrderDetail`，含同单 `Page<CancelItem>`，按登记时点及取消键倒序 |

`OrderItem={orderRef,requestId,orderKind,orderTimeUs?,side,timeInForce,price,quantity,executed,reportedTotal?,remaining?,state,terminalKnown,cancelPending,unresolved}`。按[原单事实](FACTS.md#orders)列已证和累计，来源状态与本地解释分列。`activeOnly=true` 不得把未证终态的相关责任当已结束漏掉。外单不作本运行的单展示，可在受影响项目显示冲突及可见范围。查询结果不能直接用作执行冲突的全部成员。

详情另有 `externalOrderId?,associationEvidence,aliases,originalTerms,actualStatus,fillCoverage,feeCoverage,preventedQty?,actualCanceled?,reservations,subjectRefs,cancels,continuingResponsibilities`。订单时间未知且筛选所需覆盖不能证明时标缺口。余量区分名义未成、当前可撤和实际已撤。占用及[份额](../portfolio/POSITION.md#shares)按原引用查看，禁止由订单列表合计推算余额。

`CancelItem` 展示原取消依据、登记时余量、当前进度、实际交出、撤单结果、仍待目标核清的部分。按钮按最新资格提示[本人单撤](CANCEL.md#manual)，提交重新验权。撤单被拒不等于原单终结，撤成也不表示占用已释放或允许立即重挂。

<a id="verify-orders"></a>

**验收**

原量 10，实际成 6 撤 4，未成交显示 4、可撤 0、撤成 4，不能把 4 记作成交。已撤未清费保留相应占用原因。待核的原单不能因当前活动列表查无而从责任视图消失。旧操作详情不得显示同币新周期的单。

<a id="fills"></a>

## TR-22　查看成交、费用与应用

| 入口 | 可选筛选 | 返回 |
| --- | --- | --- |
| GET `T/orders/{orderRef}/fills` | `fromUs?,toUs?,cursor?,limit?` | `Page<FillItem>`，按真实成交时点和 fillRef 稳定升序，同刻不按收到顺序判断业务前后 |
| GET `T/orders/{orderRef}/fills/{fillRef}` | 费项续读 `cursor?,limit?` | `FillDetail`，核两层身份和真实关联。冲突未核不越单借用 |

`FillItem` 给 `fillRef,orderRef,businessAtUs,side,price,grossQuantity,quoteAmount,liquidity?,factRevision,feeStatus,applicationStatus`。详情给 `tradeId?,sourceRefs,rawTimePrecision,association,correctionRefs,feeItems,deliveryCoverage,receiptRefs,appliedParts,pendingParts,positionRefs`。真实 ID 按来源准确表达。模拟仅给模拟标识和可知时点。不返回其他账户或共用来源页的无关内容。

每一 `FeeItem` 给原稳定费项、承担者、资产、带符号数量、真实时点、修订、估值状态、适用的原秒收盘和等值、关联调整与未解原因。按费项键稳定分页。可核实金额、估值缺口、已接收和实际已用分别说明。核[经济回执](FACTS.md#delivery)和[收益](../portfolio/ECONOMICS.md#results)，不把本页费用小计当作整单，不以预估收益改写已实现值。

### 刷新和缺口

可见实盘或实时模拟先按需订阅[同一窗口](../../02-SYSTEM.md#events)，再读现状。`tradeChanged` 提示重读相应请求、订单和成交结果，`positionChanged` 提示重读资金、持仓与风险。打印另由本人控制。通知只示变化，不承诺先后和完整交付。普通页面按打开、恢复可见、操作后及本人刷新读取，无独立交易事件流、回放或周期轮询。回测无实时订阅。

每一资源最多一读在途，合并同时到达的刷新意图，断线或缺口按原范围重读。换页、换运行及旧响应按窗口代次、范围和修订核对。无效游标废止重读。失败时能保留的上次可信值须标原时点和缺失范围，失权则清除显示。有证的限流等待在重连、刷新及有限探测间共用。

<a id="verify-fills"></a>

**验收**

同一成交两份来源只出现一笔，原费用两个明细和汇总不叠扣。BNB 已扣未定价显示原币和缺口，补价后经济应用只变对应项。跨单 fillRef 拒绝。切换周期时旧响应迟到不覆盖当前列表，断线或打印关闭后仍能查正式事实。
