# Trading｜首页独立遗留订单与本人处置

[功能目录](README.md#functions) · [查看独立遗留订单](#orders) · [为遗留处置补齐证据](#prepare) · [整份限价卖出遗留资产](#sell) · [撤销已发遗留订单](#cancel) · [取消确定未发的遗留请求](#unsent) · [核清后自动完成订单](#complete) · [确认整份归还原币](#return)

[实盘协议](README.md#real) · [独立原币](../portfolio/LEGACY.md#assets) · [原操作](QUERY.md#original) · [后继责任](LATE-FACTS.md#successor) · [最后依赖](CLEANUP.md#release)

从首页分别进入订单或遗留份额详情。**本人一次只处置一个目标。** 卖出或归还选中一份，撤单选中一张已证真实受管单，取消选中一项确定未发的请求。订单核清自动完成，普通剩余份额继续保留。旧周期已删仍可办理。

<a id="orders"></a>

## TR-37　查看独立遗留订单

| 请求 | 返回 |
| --- | --- |
| GET `T0/legacy/orders` | `readLegacyOrders` 按实际账户、可选 `symbol,side` 和稳定责任键分页。筛选 BUY 或 SELL 时另示方向未知的覆盖缺口，不将其归到任一方向 |
| GET `O` | 按准确 `legacyId` 及当前成立依据取本笔详情、实际限制及可办理动作。晚到响应与当前修订不同则重取 |

`LegacyOrderView={legacyId,responsibilityRevision,establishedBasis,origin,endedAtUs,symbol,side,requestRef,orderRef?,dispatchKnowledge,price?,quantity?,executed?,remaining?,cancelRefs,fillCoverage,feeParts,applicationState,shareRefs,occupancy,missing,actions}`。按原买入订单号、原买入与各份标识定位，按原根展示原意图、发送知识、在途取消、成交和费用（逐项沿[费用详情](QUERY.md#fills)标明实扣版、适用估值版及争议）、已应用及待处理。未知单号、方向或实际余量注明原因。详情中多笔事实按原子范围稳定翻页，不能按本页成交合计推余量。交出知识沿请求、唯一认领及发撤事实取得，撤单按原单查全，预占按请求查，操作按原域、责任和成立修订查。原请求引用必有。已交出或未明而暂缺实单号时保原责任，按同一请求核查补号。真实单独立出现而无可信原请求，不得据此建立可操作的遗留订单。

对本页非空去重责任连同版本一次调用 [`readLegacyProtectionBatch`](../portfolio/LEGACY.md#protection)，同一截面核实际保护及归属，空页不调。缺资产或保护不影响读取原单，仍限制相关操作。关联的每份按 `legacyAssetId` 跳转，卖单只指一份，买单可有多份。不从旧周期活动列表补一份订单。

<a id="verify-orders"></a>

**验收**

同一原单两次撤单在一行内可定位。无到账买单有订单无资产。已完成的责任不再作为当前订单展示。保护取不到不能显示可用额为全部余额。已删周期后查看不触发外查或自动处理。

<a id="prepare"></a>

## TR-38　为遗留处置补齐证据

| 请求 | 输入和边界 |
| --- | --- |
| POST `O/prepare` | `prepareLegacyOrder` 限原责任、实际目标和缺项，核原请求、发撤、真实订单、逐笔、费用及必要占用。可以只核事实，不要求先选撤单 |
| POST `L/prepare` | `prepareLegacyAssetAction` 限本份 `SELL / RETURN` 明确意图及对应参数，按该动作核订单、归属、实际余额、规则或支付缺口。无全账户扫描 |
| POST `O/preview`、POST `O/confirm` | `previewLegacyOrder / confirmLegacyOrder` 固定 `legacyId,responsibilityRevision,establishedBasis,requestRef,orderRef?,action`。动作限 `CANCEL_ORDER / CANCEL_UNSENT` 之一。必核原请求，外撤还须核准确交易所订单号 |
| POST `L/preview`、POST `L/confirm` | `previewLegacyAsset / confirmLegacyAsset` 固定 `legacyAssetId,origin,originBuyId,originShareId,asset,revision,action` 和实际影响。仅 `SELL / RETURN`，动作专属字段不能串用 |

补证按原操作登记后经 [Account](../account/SOURCE.md#jobs) 复用兼容读取、预算和覆盖，必要公开资料走 Market。返回 `workRef?,registered,fetched,merged,applied,missing,inFlight,eligible,reasons`，其中 `workRef` 仅在有适用 Market 工作时返回。按原业务操作、当前实际在途和原证据分别说明是否已取得、接收、入账及能否继续。新事实立即登记影响。补证不消耗本人处置确认。取得的新事实可触发[自动核清](#complete)。留在本笔看结果或离开，普通刷新无私有读取。 私有临时需求不作为持久工作或恢复键。断电先核原操作、观察、接收、费用与应用，只补未得部分。无独立定时挂单轮询，重连及原单实需沿[接续机制](../account/SOURCE.md#observe)核实。

**各动作共同执行。** 预览只读，列账户环境、来源、对象、当前成立依据、真实数量、消耗、保护和必要保留、交集、前后可用、风险及不能办理原因。本人不能指定卖量、归还量或释放量。确认带[原内容与本人接受项](README.md#http)。先核权、原键、同一目标及内容，已成只返原效果，异内容拒绝，结果未知先查原操作。换操作号不能复用确认。新操作按原确认取[适用保护](../../03-DATABASE.md#locks)，核本人、时限、完整成员、当前责任及其成立事实修订、资产修订和竞争动作。共同门后依次取原操作、必要来源、交易键及空位、资本与末端。无须回锁旧运行、旧策略或同币新周期来证明身份。确实共用的资源、反向冲突和其他归属必须核。等待后用新语句重读成员、修订、资金、占用、未清及实际依赖。相竞的本人操作先成立者生效，后者直接拒绝，不排队、不自动重试、不换目标。原单核清移除后不再建旧待办。

同一连接保存本次动作、各方效果与结果，回滚全不成立。返回原操作、实际效果、剩余原因和后续原单或转属依据。未知先查原键。停用时不新增私有读取或任何真实发撤，换钥与重启后须核新代次。只需本地处置且已有充分依据时不捆绑无关交易许可。[严重故障](../../system/RECOVERY.md#fault)禁止全部实盘发撤，包括独立卖出和单撤。原授权收紧另核。

<a id="verify-prepare"></a>

**验收**

本人补证后退出，不新增卖单、不撤单或归还。补齐最后一项责任时可自动完成订单。存续中新增影响使旧确认失效。已核清后保真实影响，不复建旧单。将 `RETURN` 投订单、将 `CANCEL_ORDER` 投份额或提交未列动作均拒绝。

<a id="sell"></a>

## TR-39　整份限价卖出遗留资产

1. 在 L 对选中一份使用 `SELL`，卖出参数只传 `price,warningPct`，不接受数量或选量模式。只做一笔 `LIMIT GTC`，可接受亏损和长期挂单。无策略、买入、批量、自动重挂、补卖或改价。活动份额按[活动卖出](EXECUTION.md#manual)办理。
2. 取 [`prepareLegacySale`](../portfolio/LEGACY.md#quantity) 的整份网格量和两层可用依据。预览列原买入及份额、净余、只读委托量、尾量、实际占用、费用和名义额。已有卖单或未清冲突不受理。确认绑定实际量价和修订，确认前量变先重看。接纳后的版本变化只容许本单预占引起的推进，须核已存前后修订，证明归属和影响无其他变化，交出时不得用本单占用抵消他单影响。条件不足不拆单、不自行缩量。
3. **仅生成确认单时判断一次低价。** 本人非负百分数 θ，无偏好建议 5，空或非法先修正。取当时已有可信最新成交价 R，最坏年龄严格小于 3 秒。限价 p 满足 `p < R` 且 `100 × (R − p) ≥ θ × R` 则提示并要求 `acceptLowPrice`。列 R 和时点。仅提醒价缺证须单独 `acceptUnknownReference`。原有效单内行情变化或提醒价自然到期不重算。换对象、量价、阈值、实质影响或重新开单重判。接受提醒不豁免其他价格条件。
4. 确认接纳与真实交出前分别按[实际条件](EXECUTION.md#check)核权限、交易状态、量价网格、动态及名义额限制、真实余额、费用、时钟和预算。核同账户其他运行、遗留、外单及可能已发的反向冲突，适用 `EXPIRE_TAKER` 必须显式可用。逐笔舍入、可达混合及附加费、公共 BNB、正常回退均须可支付。必要 BNB 当前成交价年龄严格小于 5 秒。不得用历史折算或预计回款垫付。仅执行余额过期按原授权有界重核。
5. `acceptOriginalRequest` 以本次独立份额、有效确认身份和动作约束来源。新 `requestId`、[固定请求](../../database/TRADING.md#request)、当次独立订单、唯一预占、实际占用及份额排他和结果一并成立，不先扣归属。遵守[新单编号](DISPATCH.md#number)，上海时间 `yyyyMMddHHmm` 加 12 位随机数字，保前导零。只在请求表内唯一，同表碰撞可靠记录本次拒绝，全部业务效果不成立，不换号、不发。原单交接不发新号。
6. `executeOriginalOnce` 仅凭接纳已成、实际唯一 Claim 插入可靠提交及本进程一次 Permit，经 [`handoffOnce`](DISPATCH.md#handoff) 在 H 重核原确认、责任、该份净余、整份量及全部适用条件。只抵本次预占可证交集。不能从换钥、日志或重启恢复 Permit。可能已发只核原单。成交按[实际分量](LATE-FACTS.md#route)扣量和收净款。交易所部分成交后余量仍在原份，撤清不补卖，全部责任核清后[自动完成订单](#complete)。

<a id="verify-sell"></a>

**验收**

R 为 100、θ 为 5，95 提醒、96 不提醒，θ 为 0 时只有低于才提醒。随后涨至 102 不重判。整份量 0.03，传 0.02 或另一窗口先占均拒绝。已成交 0.02 再撤清，若无其他扣币则本份尚余 0.01。换操作键重送原确认不再接纳，另一次相同量价必须有独立新确认。重号不留半笔待办。

<a id="cancel"></a>

## TR-40　撤销已发遗留订单

`CANCEL_ORDER` 针对交接来的受管买卖单或独立新卖单。核[受管真实订单](../../database/TRADING.md#order)、准确原请求、当前处置权、方向、量价、已成、可撤余量、占用和取消全史。仅用已核实的交易所订单号撤单。本人确认撤销**该单届时所有未成余量**。无准确单号、可能已发待证、全成、终态或有相竞取消未决不发。不得撤外单、批撤、部分撤或改价。

`registerLegacyCancel` 按[原取消](CANCEL.md#register)同次保目标、原因、预览及实际余量、责任和操作，不增加卖出预占。登记和 H 前分别核当前本人确认、原单和唯一撤权、激活及交易权限、全实盘发撤禁令、时钟额度。不要求无关报价、余额和新卖费率。仅同一单可靠新增逐笔完整解释余量单向减少且其他条件未变，原确认才继续。回升、新未知或成员变动重看，全成不发。

分开显示登记、交出、撤回包、目标终态、实际逐笔应用。已交出无响应只查原取消和目标。失败仍看原单，原取消和影响已核清且仍可撤才可另办。

<a id="verify-cancel"></a>

**验收**

预览剩 10，确认前可靠成交 5，真正撤成前再成 1。结局为成交 6、撤掉 4。按 6 核实际付款、到账和费用。不能凭撤单结果释放 10 或把 4 当成已经可卖。

<a id="unsent"></a>

## TR-41　取消确定未发的遗留请求

`CANCEL_UNSENT` 仅限可证从未交出的本地原请求。`closeUnsentLegacyRequest` 核原请求、客户号、Claim、发送资格、进程及替代通道，和[真实 H](ENDING.md#paths)共用连续排他。确证从未交出且能永久禁止竞争和迟到发送，才按本人确认本地关闭本次请求、阻断后发并核实际未用分量。无交易所调用。只解除本次确证未用部分，未明影响仍保。

<a id="verify-unsent"></a>

**验收**

取消先成立，迟到执行不能越过 H。H 先或先后无证，取消失败转查原请求。超时、查无单、旧进程失联及交出后被拒均不能标未发取消。本地取消后仍核真实影响，全清再自动完成。

<a id="complete"></a>

## TR-43　核清后自动完成订单

Trading 在事实归并、撤单或未发取消落定、费用及经济交付确认、补证或恢复后，按受影响的 `legacyId,responsibilityRevision,establishedBasis` 调用 `verifyLegacyClosure`。重启从当前待办中有界发现漏办项。逐项核真实终态或可靠无远端责任、原发撤路径、所有取消、逐笔与实际费用、原消费和释放、经济应用及确认、公共影响和接收依据。撤单回包、余额相等或列表为空均不足以判清。

1. 缺实际费币、仍可交出、成交未齐、应用未证或有新未清责任时，保留待办、占用和具体原因。若仅缺历史估值或无经济余责的传输确认，且已有独立可靠承接，这些缺项不妨碍核清本单。无关份额分别保留。
2. 全清后由 `completeLegacyOrder` 按[共同顺序](../../03-DATABASE.md#locks)在本地事务中重读原单、当次责任与事实版本，调用 [applyLegacyUsage](../portfolio/LEGACY.md#protection)核实已用及可释放部分，更新作用范围并保留原效果，移除当次订单待办。不改变真实成交的五次提交，不生成本人命令或已处理订单副本。失败全退，未知查原责任修订、占用和处置效果，不凭缺行重复释放。
3. 不自动卖出、归还普通余量或删除历史。仅对受影响份额另核[尾量条件](../portfolio/LEGACY.md#return)，独立核[最后依赖](CLEANUP.md#release)。[新事实](LATE-FACTS.md#successor)按当前真实责任另核，旧处理结果不覆盖仍需补齐的分量，不恢复已完成订单。

<a id="verify-complete"></a>

**验收**

两单分别对应同一买入的两份。甲撤清且已核实全部应用，自动移出待办，原份余量仍在，乙仍保。只缺历史 BNB 折算且实际全清可完成，实费未知不行。两个执行者同时核同一版，只解除一次。

<a id="return"></a>

## TR-44　确认整份归还原币

`RETURN` 不接收数量、价格、阈值。`previewLegacyAsset` 取[整份转属依据](../portfolio/LEGACY.md#return)，列来源、实有、原币净余、关联订单、全部影响及转属前后。`confirmLegacyAsset` 在原保护下重核实有足额和相关责任全清。`commitLegacyReturn` 仅将本份全部净余原币转普通公共，更新承担和结果，返回实际数量、币种、原去向及当前限制。无卖单、外部划转、已实现收益或新授权。

<a id="verify-return"></a>

**验收**

卖出先占、晚到扣量、尾量先退或数量变化都不能按旧预览部分归还。归还先成则旧卖出失效。原币 0.03 转公共后账户总量不变。只剩零量不伪造归还。两窗同时确认只有一次归还，同键核原效果，异键拒绝。原单已清后再报扣费冲突按[现行影响](../portfolio/LEGACY.md#late)核查，不能自动追缴。
