# Trading｜首页独立遗留订单与本人处置

[功能目录](README.md#functions) · [查看独立遗留订单](#orders) · [为遗留处置补齐证据](#prepare) · [限价卖出遗留资产](#sell) · [撤销已发遗留订单](#cancel) · [取消确定未发的遗留请求](#unsent) · [确认调整本单保护额](#adjust) · [确认本次订单处理完成](#complete) · [确认整笔归还原币](#return)

[实盘协议](README.md#real) · [独立原币](../portfolio/LEGACY.md#assets) · [原操作](QUERY.md#original) · [后继责任](LATE-FACTS.md#successor) · [最后依赖](CLEANUP.md#release)

从首页直接进入订单或资产详情。**每次只办理本人确认的一项。** 卖出针对一笔来源资产，撤单针对一张已证真实受管单，取消针对确证未发的请求，归还针对该来源全部剩余原币。旧周期已删仍可办理。

<a id="orders"></a>

## TR-37　查看独立遗留订单

| 请求 | 返回 |
| --- | --- |
| GET `T0/legacy/orders` | `readLegacyOrders` 按实际账户、可选 `symbol,side` 和稳定责任键分页。筛选 BUY 或 SELL 时另示方向未知的覆盖缺口，不将其归到任一方向 |
| GET `O` | 按准确 `legacyId` 及当前成立依据取本笔详情、实际限制及可办理动作。晚到响应与当前修订不同则重取 |

`LegacyOrderView={legacyId,responsibilityRevision,establishedBasis,origin,endedAtUs,symbol,side,requestRef?,orderRef?,dispatchKnowledge,price?,quantity?,executed?,remaining?,cancelRefs,fillCoverage,feeParts,applicationState,assetRefs,protection,missing,actions}`。按原根展示原意图、发送知识、在途取消、成交和费用、已应用及待处理。未知单号、方向或实际余量注明原因。详情中多笔事实按原子范围稳定翻页，不能按本页成交合计推余量。

对本页非空去重责任连同版本一次调用 [`readLegacyProtectionBatch`](../portfolio/LEGACY.md#protection)，同一截面核实际保护及归属，空页不调。缺资产或保护不影响读取原单，仍限制相关操作。关联原币按独立键跳转。不从旧周期活动列表补一份订单。

<a id="verify-orders"></a>

**验收**

同一原单两次撤单在一行内可定位。无到账买单有订单无资产。已完成的责任不再作为当前订单展示。保护取不到不能显示可用额为全部余额。已删周期后查看不触发外查或自动处理。

<a id="prepare"></a>

## TR-38　为遗留处置补齐证据

| 请求 | 输入和边界 |
| --- | --- |
| POST `O/prepare` | `prepareLegacyOrder` 限原责任、实际目标和缺项，核原请求、发撤、真实订单、逐笔、费用及必要占用。可以只核事实，不要求先选撤单 |
| POST `L/prepare` | `prepareLegacyAssetAction` 限本笔 `SELL / RETURN` 明确意图及对应参数，按该动作核订单、归属、实际余额、规则或支付缺口。无全账户扫描 |
| POST `O/preview`、POST `O/confirm` | `previewLegacyOrder / confirmLegacyOrder` 固定 `legacyId,responsibilityRevision,establishedBasis,requestRef?,orderRef?,action`。动作限 `CANCEL_ORDER / CANCEL_UNSENT / ADJUST / COMPLETE` 之一。至少有可靠原请求或真实订单身份 |
| POST `L/preview`、POST `L/confirm` | `previewLegacyAsset / confirmLegacyAsset` 固定 `legacyAssetId,origin,asset,revision,action` 和实际影响。仅 `SELL / RETURN`，动作专属字段不能串用 |

补证按原操作登记后经 [Account](../account/SOURCE.md#jobs) 复用兼容读取、预算和覆盖，必要公开资料走 Market。返回 `workRef?,registered,fetched,merged,applied,missing,inFlight,eligible,reasons`，分别说明是否已取得、接收、入账及能否继续。新事实立即登记影响。补证不消耗本人处置确认，不重开结束专用机会。留在本笔看结果或离开，普通刷新无私有读取。

**各动作共同执行。** 预览只读，列账户环境、来源、对象、当前成立依据、真实数量、消耗、保护和必要保留、交集、前后可用、风险及不能办理原因。本人不能指定释放量。确认带[原内容与本人接受项](README.md#http)。按原键先查可靠效果，再取[适用保护](../../03-DATABASE.md#locks)，核本人、时限、完整成员、当前责任及其成立事实修订、资产修订和竞争动作。共同门后依次取原操作、必要来源、交易键及空位、资本与末端。无须回锁旧运行、旧策略或同币新周期来证明身份。确实共用的资源、反向冲突和其他归属必须核。移除后重新成立不回到初始修订。

同一连接保存本次动作、各方效果与结果，回滚全不成立。返回原操作、实际效果、剩余原因和后续原单或转属依据。未知先查原键。停用时不新增私有读取或任何真实发撤，换钥与重启后须核新代次。只需本地处置且已有充分依据时不捆绑无关交易许可。灾后及原授权收紧按影响另核。

<a id="verify-prepare"></a>

**验收**

本人只补证后退出，不新增卖单、不撤单、不降保护、不完成或归还。原订单完成后新事实使同键责任再现，旧确认失效。把订单路径的 `RETURN` 或资产路径的 `COMPLETE` 提交均拒绝，不能改投别的对象。

<a id="sell"></a>

## TR-39　限价卖出遗留资产

1. 在 L 选 `SELL`，传 `price,mode,quantity?,warningPct`。`PARTIAL` 要求本人明确正数量，`ALL_LEGAL` 不传数量。只做一笔 `LIMIT GTC`，可接受亏损和长期挂单。无策略、买入、批量、自动重挂、补卖或改价。活动份额仍按[活动卖出](EXECUTION.md#manual)全量办理。
2. 取 [`prepareLegacySale`](../portfolio/LEGACY.md#quantity) 的两层上界与规则。给原归属、占用、缺口、实际委托量价、名义额、支付和可能余量。非法输入不代改。确认锁定实际精确量价。上限降低不能缩单，高了也不加量。原量已不合法或实质影响变动先重看。
3. **仅生成确认单时判断一次低价。** 本人非负百分数 θ，无偏好建议 5，空或非法先修正。取当时已有可信最新成交价 R，最坏年龄严格小于 3 秒。限价 p 满足 `p < R` 且 `100 × (R − p) ≥ θ × R` 则提示并要求 `acceptLowPrice`。列 R 和时点。仅提醒价缺证须单独 `acceptUnknownReference`。原有效单内行情变化或提醒价自然到期不重算。换对象、量价、阈值、实质影响或重新开单重判。接受提醒不豁免其他价格条件。
4. 确认接纳与真实交出前分别按[实际条件](EXECUTION.md#check)核权限、交易状态、量价网格、动态及名义额限制、真实余额、费用、时钟和预算。核同账户其他运行、遗留、外单及可能已发的反向冲突，适用 `EXPIRE_TAKER` 必须显式可用。逐笔舍入、可达混合及附加费、公共 BNB、正常回退均须可支付。必要 BNB 当前成交价年龄严格小于 5 秒。不得用历史折算或预计回款垫付。仅执行余额过期按原授权有界重核。
5. `acceptOriginalRequest` 以本次独立资产、有效确认身份和动作约束来源。新 `intentId,requestId`、[固定请求](../../database/TRADING.md#request)、当次独立订单、唯一预占、实际固定保护和结果一并成立，不先扣归属。遵守[新单编号](DISPATCH.md#number)，上海时间 `yyyyMMddHHmm` 加 12 位随机数字，保前导零。只在请求表内唯一，同表碰撞可靠记录本次拒绝，全部业务效果不成立，不换号、不发。原单交接不发新号。
6. `executeOriginalOnce` 仅凭接纳已成、实际唯一 Claim 插入可靠提交及本进程一次 Permit，经 [`handoffOnce`](DISPATCH.md#handoff) 在 H 重核原确认、责任、上界和全部条件。只抵本次预占可证交集。不能从换钥、日志或重启恢复 Permit。可能已发只核原单。成交按[实际分量](LATE-FACTS.md#route)扣量和收净款，不自动完成。

<a id="verify-sell"></a>

**验收**

R 为 100、θ 为 5，95 提醒、96 不提醒，θ 为 0 时只有低于才提醒。随后涨至 102 不重判。可卖 0.03 确认 0.02，另一窗口先占后仅余 0.01 则拒绝。换操作键重送原确认不再接纳，另一次相同量价必须有独立新确认。重号不留半笔待办。

<a id="cancel"></a>

## TR-40　撤销已发遗留订单

`CANCEL_ORDER` 针对交接来的受管买卖单或独立新卖单。核真实订单、原请求、方向、量价、已成、可撤余量、占用和取消全史。本人确认撤销**该单届时所有未成余量**。无准确单号、可能已发待证、全成、终态或有相竞取消未决不发。不得撤外单、批撤、部分撤或改价。

`registerLegacyCancel` 按[原取消](CANCEL.md#register)同次保目标、原因、预览及实际余量、责任和操作，不增加卖出预占。登记和 H 前分别核当前本人确认、原单和唯一撤权、激活及交易权限、灾后限制、时钟额度。不要求无关报价、余额和新卖费率。仅同一单可靠新增逐笔完整解释余量单向减少且其他条件未变，原确认才继续。回升、新未知或成员变动重看，全成不发。

分开显示登记、交出、撤回包、目标终态、实际逐笔应用。已交出无响应只查原取消和目标。失败仍看原单，原取消和影响已核清且仍可撤才可另办。

<a id="verify-cancel"></a>

**验收**

预览剩 10，确认前可靠成交 5，真正撤成前再成 1。结局为成交 6、撤掉 4。按 6 核实际付款、到账和费用。不能凭撤单结果释放 10 或把 4 当成已经可卖。

<a id="unsent"></a>

## TR-41　取消确定未发的遗留请求

`CANCEL_UNSENT` 只在有原请求的详情提供。`closeUnsentLegacyRequest` 核原请求、客户号、Claim、发送资格、进程及替代通道，和[真实 H](ENDING.md#paths)共用连续排他。确证从未交出且能永久禁止竞争和迟到发送，才按本人确认本地关闭本次请求、阻断后发并核实际未用分量。无交易所调用。固定保护继续，不释放未知影响。

<a id="verify-unsent"></a>

**验收**

取消先成立，迟到执行不能越过 H。H 先或先后无证，取消失败转查原请求。超时、查无单、旧进程失联及交出后被拒均不能标未发取消。取消成功不等于订单处理完成。

<a id="adjust"></a>

## TR-42　确认调整本单保护额

`ADJUST` 仅处理[本单固定保护](../portfolio/LEGACY.md#protection)。按 `prepareLegacyResolution` 给原分量、已消耗、已释、真实锁定、未清款费、待交及重合，逐币展示前后固定额与可用上限。仅对仍有责任且可独立证明的变化增减。`commitLegacyResolution` 同次写新保护、可用影响、责任修订和回执。仅仍有责任且目标确有变化时显示调整。同额返回 `NO_CHANGE`，不调整则原保护继续。已核清可直接确认完成。提交未知保两侧限制，按原保护与实际变化核结果，不反向补一笔。

<a id="verify-adjust"></a>

**验收**

原 500 已使用 200，核实保留 300，实有 1,800 时可用由 1,300 到 1,500。新增未覆盖负担立即另保。无可证固定值不造值，不能调掉全部正保护代替完成，不能解除其他订单的量。

<a id="complete"></a>

## TR-43　确认本次订单处理完成

`COMPLETE` 的 `verifyLegacyClosure` 逐项核真实终态或可靠无远端责任、旧路径、所有取消、逐笔和实际费用、原消费、应用、公共影响和保留依据。即使没有固定额也要核。仅剩不影响实际责任的历史估值、已证明无经济余责的传输确认或无关资产可独立保留。缺真实费用、删除会失唯一证据或新增未清，禁止完成。

预览列实际解保、已消耗、未返费用、剩余资产与应留关系。撤单回包、余额相等、工作结束或空列表均不足以判清。本人确认后按原版本和实际证据同次解除本单固定保护、移除当次订单待办、保存必要转属和处理结果。展示未动的资产与其他保护。无已处理订单副本。相关责任核清可触发独立[尾量复核](../portfolio/LEGACY.md#return)，仍须另核全部条件。按[依赖](CLEANUP.md#release)判断原记录能否删除。新事实另核[当次责任](LATE-FACTS.md#successor)。

<a id="verify-complete"></a>

**验收**

两单同一资产，只完成甲，乙仍保，原币不归还、不重挂。仅缺历史 BNB 折算且实际全清可以完成。原实际费币未知则不能。旧完成回执只指原修订。

<a id="return"></a>

## TR-44　确认整笔归还原币

`RETURN` 不接收数量、价格、阈值。`previewLegacyAsset` 取[整笔转属依据](../portfolio/LEGACY.md#return)，列来源、实有、原币净余、关联订单、全部影响及转属前后。`confirmLegacyAsset` 在原保护下重核实有足额和相关责任全清。`commitLegacyReturn` 仅将本笔全部原币转普通公共，更新承担和结果，返回实际数量、币种、原去向及当前限制。无卖单、外部划转、已实现收益或新授权。

<a id="verify-return"></a>

**验收**

卖出先占、晚到扣量、尾量先退或数量变化都不能按旧预览部分归还。归还先成则旧卖出失效。原币 0.03 转公共后账户总量不变。只剩零量不伪造归还。
