# Portfolio｜一笔买入的在途、持仓与退出

[功能目录](README.md#functions) · [整笔买入](#buys) · [持仓查询](#position) · [到账分配](#allocation) · [不可交易尾量](#tail) · [整笔锁定与解锁](#lock) · [成本结转](ECONOMICS.md#exit)

持仓页按[运行协议](README.md#http)查看。**一个用途、运行和交易对内，一笔买入一行，最多一笔持仓。** 分次到账更新原笔，同币同刻不同买入分列。原买入标识 `logicalBuyId` 对应 [`buy_id`](../../database/PORTFOLIO.md#buy)，贯穿在途、取得、控制、退出和历史。独立遗留另按实际资产键办理。

<a id="buys"></a>

## PF-09　查看逻辑买入与成交依据

`GET R/logical-buys` 返回 `Page<LogicalBuyView>`。必核 `symbol` 与路径用途、实际运行、本人权限。可选 `view,logicalBuyId,occupied,managed,fromUs,toUs,cursor,limit`。时间按 `[fromUs,toUs)` 取原买入时间，布尔筛选按明确值相交。`occupied` 核本笔是否仍占名额，`managed` 核数量已清且仍纳入本运行管理的状态。两者均不代替初绑、锁及当前权限检查。指定 ID 也要核其余条件。非法区间、视图、类型、重复参数及不适用组合拒绝，不能静默放宽。

| view | 选取本运行内有权查看的买入 |
| --- | --- |
| `CURRENT`（默认） | 仍有持仓、在途、待核或其他未结束责任。纯历史不列 |
| `POSITION` | 仍有实量或暂不能排除持仓，不能因数量待核隐藏可能的资产 |
| `PENDING` | 数量、费用、估值、资金应用、初绑等有待核或补齐项 |
| `ALL` | 包括已卖清及已证零成交且释放的历史，限仍有依据且有权查看的范围。合法清尽不重建 |

`readLogicalBuys(scope,symbol,selection,boundary)` 以该截面买入为单位，先判范围、视图和筛选，再分页。实盘按原接纳、模拟按实际买入成交时间倒序，同刻 `logicalBuyId` 升序。补齐和锁变不改排序。按[共同协议](README.md#http)每页 1～100 条，游标绑定用途、运行、交易对、全部条件、相关范围修订和末行完整排序键。等待或跨页换版、条件变化时旧游标失效，409 后从首屏重读。复用既有修订和真实成员，分页或页内总计不证明正式轮全量。

| 字段 | 来源及用途 |
| --- | --- |
| `logicalBuyId,requestRef?,simTradeKey?,buyBasis,buyBudget,acceptedAtUs` | 实盘[接纳时](CAPITAL.md#reserve)或模拟成交时一次固定，分别给原请求或原成交键，保原应用或回测配置引用。换策略后仍可追原买入 |
| `firstFillAtUs?,grossQty?,grossQuote?,vwap?,inFlight[],coverage` | 最早实际成交、毛成交量和计价额、整笔毛量加权均价及仍可能成交的各笔固定报价。已证未成交没有均价。缺项注明已知范围 |
| `remainingQty?,quantityKnowledge,occupied,managed,manualLock?,lockRevision?,bindingStatus,pendingParts[],actions[],reasons[],revision` | 已证余量及完整性、[名额](CAPITAL.md#capacity)、管理、锁和初绑、待核、可办动作及限制。无成交的在途行不显示虚构资产。回测不提供人工动作 |

`projectBuyFacts(scope,symbol,logicalBuyId,cutoff)` 按[真实根及分量](ECONOMICS.md#apply)核已证买入成交的完整集合，使用真实方向和成交量价。`firstFillAtUs` 按实际业务先后取最早时点，原覆盖未清时补得更早成交只在存续期按实更新首成依据及相关原业务日，已证逐笔和冻结成绩不变。时间区间重叠无法确定会影响结论时保留不确定性。`vwap=Σ实际买入计价额 ÷ Σ毛买量`，分母须正。保精确比值。不能以净到账、当前余量、委托价格或扣费后的资金成本作分母或分子。

**在途。** 模拟成交的 `inFlight` 为空，锁预览的 `pendingBuy,sellResponsibilities` 返回无对应责任，仍核未决影响。实盘按原请求的接纳、交出、订单及可靠关闭证据确定。已接纳待发、可能已发、部分成交仍有余责等都要核。已证未首成、已有部分成交、已证不会再成、未明分别列示。每项给 `requestRef,limitPrice,remainingGross?,firstFillKnown,mayFill,evidenceRef` 及缺项。未明不按已撤。部分成交同一笔可以同时有均价及在途报价。机会比较核两者，统计笔数按同一逻辑买入去重。可靠卖清不抹去仍在统计窗口的首成交记录。详见[固定输入](DECISION-INPUT.md#round)。

<a id="verify-buys"></a>

**验收**　先成 2 枚各 100，后成 1 枚 110，整笔均价 310/3。手续费或核清后全量委托部分卖成 1 枚均不改历史均价。原委托仍可能在 110 成交时保留在途比较依据，同笔不计两次。在原覆盖尚未核清时，若补得更早真实首成交，调整原日统计和未来限制，不补判旧轮。

同笔已部分成交且仍在途只出现一行。核同刻 101 笔分两页、补录早成交排序不跳、同号不同用途、仅待初绑及改变筛选或修订后续读。已卖清无余责、确认零成交且无余责的两行只在 `ALL` 可查。列表不逐行装载分配明细。

<a id="position"></a>

## PF-10　查看整笔持仓与可卖量

`GET R/logical-buys/{logicalBuyId}` 传 `symbol,cursor?,limit?`。`readLogicalBuy(scope,symbol,logicalBuyId,allocationPage,boundary)` 核准确运行、交易对、原笔和访问权限。允许从在途、待核、持有、退出或可查历史打开。返回 `LogicalBuyDetail`，含列表摘要、原应用及原请求或模拟成交引用、实际毛量及均价、逐笔覆盖和下列内容。列表筛选不授予详情权限，历史清尽后不得改投别笔。

| 内容 | 含义 |
| --- | --- |
| `firstCreditAtUs?,creditedQty?,finalNetQty?,remainingQty?,cashCost?,economicCost?,acquisitionRef` | 首次正入账、已证到账、核清原净量和当前净余分列。基础币计量，两种余成本用 USDT。缺项不填零 |
| `sellQuantity?,unroundedRemainder?,reservedQty?,orderRefs[],blockingRefs[],bindingRef?` | 按[合法全量](DECISION-INPUT.md#basis)给拟卖量和未对齐余数，实盘另列占用。展示初绑、原单和受限原因，冻结时不另开冲突卖单 |
| `allocations: Page<AllocationView>` | 独立按原分配顺序及稳定分配键分页。每项给 `allocationId,kind,sourceRef,allocationSeq?,predecessorRef?,grossQty?,grossQuote?,feeParts[],netDelta?,consumedQty?,cashDelta?,economicDelta?,businessAtUs?,coverage`，列取得、实际消耗、卖出、尾量、费项、净量、双成本变动及缺项。沿用页限和失效规则，游标另绑本笔、分配范围和修订，不能与列表互用 |

可见、占名额、实有资产、数量核清、必要成本可靠、已初绑、当前允许自动交易分别判。按原买入读 [Strategy 状态](../strategy/CONTROL.md#state)的追踪、峰值及止损，按原单读 [Trading](../trading/QUERY.md#orders) 的真实委托、成交和费用，分别标明截至时点。Portfolio 不生成他方状态。卖出回[原入口](../trading/EXECUTION.md#manual)重核，交接后转[独立资产](LEGACY.md#assets)。普通查看不取私有新证据、不补账、不初绑、不交易、不写状态。已有变化通知只提示按原范围重读。

<a id="verify-position"></a>

**验收**　净余 10.5、步长 1，可委托 10。实际成 4，未另扣基础币，撤清余单 6 后仍有 6.5，只清本次占用，0.5 不自动转出。核分配跨页不重漏、换笔游标拒绝、待核量与仅缺折价的不同提示、初绑未证仍可查以及查看前后零业务写入。

<a id="allocation"></a>

## PF-11　逐笔入账与整笔核量

`prepareBuyAllocation(buyRef,fillRoot,revision,netTarget,prior)` 按原买入和真实前序返回 `logicalBuyId,allocationKey,amounts,costs,dependencies,missing[]`。交易方提供原请求、订单终态、逐笔和费用覆盖，资金方核实际分配、消耗与签收。不得反查他方私表。每笔可能有多次取得、退出和费用应用，管理目标始终唯一。独立未清买单沿原请求与必要 `ACQUIRE` 核量，`costs` 仅给有经营用途的部分，不补零。旧行已清以独立成立及实际分配依据核实，不能重占名额或恢复原策略。

1. 实盘在原请求接纳时按预占、预算、原策略、来源及真实接纳时点固定原笔和一个名额，不虚构正持仓。`applyBuyAllocation` 随[经济提交](ECONOMICS.md#apply)核原根、[分配键](../../database/PORTFOLIO.md#allocation)与前序。可信成交和每项实费随到随记，已用不重扣，原缺项按实际承担补齐。首次成交、正净入账与数量核清分别记录。待核期间保护实有、未决影响、费用及名额。
2. `resolveBuyQuantity` 同时核原 IOC 可靠终态、累计成交与真实逐笔完整覆盖相符、影响净量的原币费用已证、净到账与实际资金应用一致、无任何未决数量事实。单有终态、余额变化、成交通知或接收确认均不够。部分成交后余单可靠关闭可按实核清。确证未交出且全部发送路径已永久封闭的本地取消，按原关闭证据核无成交，不要求虚构交易所终态。零成交核实后按[容量](CAPITAL.md#capacity)和预占原条件释放，不生成持仓。原量已核清后再见矛盾增量，保存证据与真实影响，限制并交本人核查，不能自动追加或重建。
3. 未核清时允许查看、正常核查、整笔锁定或解锁、暂停及换策。禁止本笔建立追踪、自动止盈止损、QSP 人工卖出、尾量退出、归还或当作已清责任删除。其他独立买入分别判断。原币数量均已证、仅缺 BNB 首次历史折价时可核清数量。完整成本型退出仍受限，确实不依赖所缺收益且支付、余额、订单、占用和其他权限均通过的人工卖出可另行确认。
4. W 取本笔全部真实买入毛额除以毛量，退出不改 W。原净量、实际消耗、分配、先后及承担已证且中途无增量且仍有经济用途时，沿[原分配](ECONOMICS.md#allocation)补首次折价。数量、成本、分配、管理、绑定及锁实变推进整笔修订。数量核清且有正余、原运行仍允许管理时，Trading 核实已应用的回执，按原买入应用及当前锁调用 [initializePositionBinding](../strategy/APPLICATION.md#snapshots)。同笔只初绑一次，已入账未绑只补缺项。不得追补等待期峰值、触发或旧轮。已有阶段不重置。
5. 模拟按用途、原运行和实际买入正成交建立原笔。同次核费用、净量、签收和一个名额，不造实盘请求。回测以买入毛量减基础币实费得净量，毛额为 C，按实际退出量及退出前完整净余结转，[两列余成本](SIMULATION.md#settle)沿同一余数。按原回测子项或实时模拟买入应用核首成、分配、签收和实仓后初绑。已成未绑仍保实量、成本和名额，进入结束后不得补开管理。回测随段，实时模拟按独立动作，不等待实盘异步确认。
6. 进入结束后不补绑或恢复管理。已知正量和未清原单分别[交接](LIFECYCLE.md#transfer)。未到账不建空资产，后到账沿[实际接手](LEGACY.md#late)处理，不重开旧策略或释放未清责任。沿真实原请求及已接手原单核截止、原买入与独立对应。原运行清理不改变原分量的身份。

**交接时的买入均价。** 以同一原笔、相同已证范围的真实成交根去重，W = Σ 毛成交计价额 / Σ 毛成交量，按[精确比值](../../database/PORTFOLIO.md#legacy-asset)无损承接。分母未证正或金额缺证时不给完整均价。数量未清时沿原成交、金额、覆盖、费项与取得依据保留待补范围，增量到达重核原分量及累计毛量额。禁止以已售后的净余或扣基础币费后到账量加权。核清且毛量额齐全才固定最终 W，能独立取证且无其他用途才释放原明细。不为均价恢复旧运行或触发初绑。

**运行中的整笔集合。** 按[整轮需求](DECISION-INPUT.md#round)从本运行完整买入范围生成只读投影，按 `logicalBuyId` 归集实际到账与分配。`projectBuyFacts` 说明每笔的事实口径，正式轮按相同口径批量取得，不能为每一行重新查一遍成交明细。当前持仓、有效在途、首成历史和已占名额分别取成员。页面筛选和历史翻页不决定判断范围。未绑、锁定及待核各自保留原因，Strategy 另核本笔管理阶段。

- 第一笔已证正成交按原业务时刻进入首成集合。迟到的更早成交按原身份更正统计位置。后续部分成交只补本笔的毛量、毛额和覆盖，均价以累计毛额与毛量精确比较。卖出不改买入均价，清仓只移出相应现持集合，仍保适用的历史。
- 真实到账、补费、消耗、尾量、分配、初绑或整笔锁变化后，按[实际提交](ECONOMICS.md#apply)更新或失效受影响的原笔、成员及机会输入。锁中到账仍按现锁处理。解锁不复活旧判断，换策后到账不换原应用。

**分配边界。** 本运行的实际取得、卖出消耗和尾量分别沿 `ACQUIRE / SELL / TAIL` 核前序。已成立的分配按真实分摊、实费和跨截止用途保留。原卖单交接后单笔直接承担的新增成交按[独立资产](LEGACY.md#late)入账，新挂及撤中成交同样办理，不补 `SELL` 或在活动明细虚列一笔消耗。

<a id="verify-allocation"></a>

**验收**　甲策略一笔先成 2 枚各 100，仍在途时即记账。暂停、换乙并锁本笔，又成 1 枚 110。无基础币费时核清原净量 3，W 为 310/3，始终一个名额、一笔持仓。覆盖未证不能卖。核清后按甲和现锁补一次初绑。中断重入无重复经济效果，解锁也不补等待期间峰值。另验同币另一笔、零成交释放、缺基础币费、仅缺折价及核清后矛盾新证据。

<a id="tail"></a>

## PF-12　办理不可交易尾量

`resolveTailEligibility(scope,logicalBuyId,ruleBasis,closureEvidence)` 只处理运行中的持仓。在到账、相关经济变更、补证、订单或费用核清及合法截止时核实际受影响的持仓。必须先核清原笔数量及实际分配。与[完整卖量](DECISION-INPUT.md#basis)使用同一合法数量网格。返回 `remainingQty,minPositiveQty?,status,blockingRefs[],basis`。

1. 对原点 o、正步长 h，在适用合法索引范围内取首个满足 `o+k×h > 0` 且不低于数量下限的量，另核精度等数量约束。规则冲突或最低量未证时保持待核。只有净余 Q 严格满足 `0 < Q < minPositiveQty` 才可能退出。Q 已证为零时无新增尾量损益。
2. 有合法正量仍管理完整净余。现价、最低名义金额、数量上限、临时锁定、支付能力、余额缺口、界面显示零或暂停均不能单独证明尾量。不得拼仓、补买、虚拟成交或兑换。尚有合法可卖量时不提前剥离其零头。
3. 原买入不会再改变数量、全部可能到账与订单、撤单、费用、实际归属、双成本、旧执行、待交及占用均有可靠结论，且无人工锁、相关缺口或其他未决，才在原事务重核规则和全部成员。候选或观察本身不清仓。实盘截止按原锁判断，不能提前解锁使尾量合格。截止后独立尾量转由 PF-40 按整笔核准，不调用下述经营退出。
4. `applyTailExit` 以原取得批次、分配和稳定退出效果键沿[原经济根](ECONOMICS.md#apply)唯一应用。实盘原币归公共，模拟只移出本运行受管量。剩余现金成本列未回收，剩余经济成本取负列一次非成交退出损益。原实际成交和手续费不改。回测 `TAIL` 沿原笔结清 C 的准确余数，未回收与负损益不重复入账，不计正常卖出。取消或失败不补办尾量退出。没有卖单、回款、转账或新成交根。
5. 同次处理归属、两种余成本、退出效果、适用的实盘日结果、相关影响修订和管理终止。由原动作组织方同步封闭该笔旧候选及执行资格。再查[整笔能否释放容量](CAPITAL.md#capacity)。若之后有原缺项补齐，沿原效果与当前接手人核未用部分，不重复退出或恢复旧卖出许可。

<a id="verify-tail"></a>

**验收**　零原点、步长 0.01、最低量 0.015，最小合法正量为 0.02。0.019 只进入待核，未清费或人工锁仍阻止退出。0.020 即使名义金额太低也不能据此退出。成交净收益 +10，可靠尾量退出的余经济成本 0.5，合计 +9.5。重复回执仍为 +9.5，不增加可周转现金。

<a id="lock"></a>

## PF-28　锁定或解锁整笔买入

从持仓行点「锁定」或「解锁」直接进入确认。目标为**本运行内这一笔逻辑买入，含已入账和随后到账的全部数量**。本人若还要停止其他新买入，另用[关买](../strategy/CONTROL.md#control)。锁定不改变原策略、资金归属或容量。

### 预览及确认

使用 [R 运行接口](README.md#http)，限本人有权操作的已启动、未进入结束的 REAL 或 SHADOW。BACKTEST 无入口。`logicalBuyId` 核准确原运行、交易对和仍存的原笔及实际影响。数量待核也可操作，不以数量核清或初绑为前提。锁值 `locked` 为明确布尔，不接受「反转」。

| 入口 | 请求与返回 |
| --- | --- |
| POST `R/logical-buys/{logicalBuyId}/manual-lock/preview` | `symbol,scope,expectedRevision,locked`。修订取原整笔行。返回 `previewRef,expiresAtUs,buyRevision,lockRevision,impactRef,currentLocked,locked,position,pendingBuy,sellResponsibilities,trackingEffects,otherRestrictions,reasons` |
| POST `R/logical-buys/{logicalBuyId}/manual-lock` | [本人命令](README.md#receipt)，`action=SET_MANUAL_LOCK`、`objectRef=logicalBuyId`、`payload={locked}`。带原整笔预期修订、有效预览及明确确认，`basisRef=previewRef`。返回 `OperationView`，data 另给 `logicalBuyId,locked,lockRevision,positionRevision,continuingOrders` |

展示已证数量与覆盖、追踪阶段、止损影响和待核范围。实盘另列原委托、未成买入和卖出占用，明示「已有挂单不会自动撤销」。预览只读，必要时按稳定原引用展示分段明细，服务端始终核全体。订单未明原样标出。范围、现状、实际影响改变或确认到期，重新核对后确认。保护范围和影响可核时，无关信号、报价缺失不拦锁定。查不清受影响对象不得假定为空。

### 谁来写入

1. 实盘由可调用双方的 Trading 入口组织，实时模拟由 Shadow 组织。Portfolio 持有[整笔控制和原结果](../../database/PORTFOLIO.md#buy)，不调用 Strategy 或 Trading。按[共同顺序](../../03-DATABASE.md#locks)先取得原操作、资格、控制和影响保护，后取本笔、实际分配与末端对象。新到分量也必须参加，不能先锁持仓再回头等策略控制。
2. 先核原命令，再对新执行核完整预览和实际成员。`applyManualLock(scope,symbol,logicalBuyId,locked,expected,impactRef)` 按整笔、原锁和影响修订条件写。相同目标且已证无效果返回 NO_CHANGE，无新阶段、无重复失效。原键不同内容冲突。
3. 实变同事务写整笔锁与修订、实际管理变化、[策略阶段及依据](../strategy/EXIT.md#binding)、必要交易影响头和整笔回执。锁定即停止该笔新的自动管理，废止旧建议、未完自动止损触发、浮动激活和峰值的执行效力。保原绑定、管理历史和仍适用的固定止损价。实盘已接纳未交出的自动路径按原关断历史封闭，已交出继续核原单。同次记录本笔受影响范围和已有阶段末峰及其依据。持锁期间新到账核清后按现锁初绑，不从旧峰接续。
4. 锁中到账按[原笔分配](#allocation)继承锁。实盘原单仍可能成交，原费用、两种成本、权益核算和独立安全保护继续。锁不释放预占、不触发尾量退出。本人仍可另办有资格的[人工卖出](../trading/EXECUTION.md#manual)，实盘另可办[单张撤单](../trading/CANCEL.md#manual)。
5. 解锁仅解除本锁，不触发下单、撤单或旧触发恢复。下一合法轮按原绑定、新余量、成本和当时可信行情重新判断。不得补锁中价格。其他冻结或风险继续。提交不明沿原操作核全体效果，未清期间不放行受影响执行。

<a id="verify-lock"></a>

**验收**

- 同币两笔，同一笔多次成交，锁其中一笔只影响该笔。锁中原买单新到账也受锁，另一买入不变。已有卖单随后成交照实入账，未自动撤单或腾名额。
- 预览后同笔新增到账先提交，旧确认不能覆盖。锁先提交，迟到初绑不能绕过。锁与真实交出竞争按实际先后，关后再开也不能让旧请求获得交出资格。
- 峰值 35，锁后见 50，解锁下一点利润 8。不能沿用 35 或 50 判断回吐。相同命令重放只查原结果，解锁后原单仍未核清则保持其他限制。
