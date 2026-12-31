# Portfolio｜逻辑买入、独立份额与尾量

[功能目录](README.md#functions) · [整笔买入](#buys) · [持仓查询](#shares) · [到账分配](#allocation) · [不可交易尾量](#tail) · [整笔锁定与解锁](#lock) · [成本结转](ECONOMICS.md#exit)

本人在交易对窗口按运行展开一笔买入。上层看原预算、首成交、均价、在途、容量和整笔锁，下层看各份实际数量、成本、策略及未清影响。**整笔只有一个容量，卖出管理按独立份额处理。** 查询走[运行协议](README.md#http)，无隐式取证或写入。

<a id="buys"></a>

## PF-09　查看逻辑买入与成交依据

`GET R/logical-buys` 按 `symbol` 及实际运行取 `Page<LogicalBuyView>`。可用 `logicalBuyId` 精确定位，或按 `occupied?,fromUs?,toUs?` 查容量状态及接纳时间。默认按实际接纳时间倒序、逻辑买入 ID 升序稳定翻页。实盘列无成交的在途请求。模拟以实际买入成交时点为准。

| 字段 | 来源及用途 |
| --- | --- |
| `logicalBuyId,requestRef?,simTradeKey?,buyBasis,buyBudget,acceptedAtUs` | 实盘[接纳时](CAPITAL.md#reserve)或模拟成交时一次固定，分别给原请求或原成交键，保原应用或回测配置引用。换策略后仍可追原买入 |
| `firstFillAtUs?,grossQty?,grossQuote?,vwap?,inFlight[],coverage` | 最早实际成交、毛成交量和计价额、整笔毛量加权均价及仍可能成交的各笔固定报价。已证未成交没有均价。缺项注明已知范围 |
| `occupied,blockingRefs[],manualLock?,lockRevision?,shareCount,revision` | [容量](CAPITAL.md#capacity)、在途或未清原因、整笔锁及实际份额数量。回测不提供人工操作。锁定和交易控制分别判断 |

`projectBuyFacts(scope,symbol,logicalBuyId,cutoff)` 按[真实根及分量](ECONOMICS.md#apply)核已证买入成交的完整集合，使用真实方向和成交量价。`firstFillAtUs` 按实际业务先后取最早时点，迟到的另一笔更早成交只在存续期按实更新首成依据及相关原业务日，已证逐笔和冻结成绩不变。时间区间重叠无法确定会影响结论时保留不确定性。`vwap=Σ实际买入计价额 ÷ Σ毛买量`，分母须正。保精确比值。不能以净到账、当前余量、委托价格或扣费后的资金成本作分母或分子。

**在途。** 模拟成交的 `inFlight` 为空，锁预览的 `pendingBuy,sellResponsibilities` 返回无对应责任，仍核未决影响。实盘按原请求的接纳、交出、订单及可靠关闭证据确定。已接纳待发、可能已发、部分成交仍有余责等都要核。已证未首成、已有部分成交、已证不会再成、未明分别列示。每项给 `requestRef,limitPrice,remainingGross?,firstFillKnown,mayFill,evidenceRef` 及缺项。未明不按已撤。部分成交同一笔可以同时有均价及在途报价。机会比较核两者，统计笔数按同一逻辑买入去重。可靠卖清不抹去仍在统计窗口的首成交记录。详见[固定输入](DECISION-INPUT.md#round)。

<a id="verify-buys"></a>

**验收**　先成 2 枚各 100，后成 1 枚 110，整笔均价 310/3。手续费或卖出其中 1 枚不重算历史均价。原委托仍可能在 110 成交时保留在途比较依据，同笔不计两次。如果后到的是更早真实首成交，调整原日统计和未来限制，不补判旧轮。

<a id="shares"></a>

## PF-10　查看持仓份额与可卖量

| 路径 | 参数和返回 |
| --- | --- |
| `GET R/shares` | `symbol,logicalBuyId?,managed?,cursor?,limit?`。按建立业务时点倒序、稳定份额 ID 升序返回 `Page<ShareView>`，只按实际成员汇总 |
| `GET R/shares/{shareId}` | 精确核 `scope,symbol,shareId` 及所属买入。返回 `ShareView` 和按原分配顺序的 `Page<AllocationView>`，可带 `cursor?,limit?`。不把交易所订单号当份额号 |

`readShares(scope,symbol,selection,boundary)` 供按页查看或按真实成员批读。按页不会授予完整集合证明。`ShareView` 有 `shareId,logicalBuyId,buyRequestRef,buyBasis,createdAtUs,grossQty,baseBuyFee?,netReceived?,remainingQty?,weightedBuyPrice?,cashCost?,economicCost?,sellQuantity?,unroundedRemainder?,reservedQty?,management,bindingStatus,manualLock?,orderRefs[],blockingRefs[],revision`。已知分量与缺项并列。成本为剩余值，两种单位均为 USDT。数量按基础币。`AllocationView` 给原取得或退出引用、类型、毛量、原币费项、净量、两种成本变动、业务时间和处理顺序。

- `management` 分列是否曾经建立追踪、是否曾经接纳卖出、事实修订和当前受管状态。`bindingStatus` 表达初始绑定是否已证。追踪、止损、冻结和触发详情由 [Strategy 份额状态](../strategy/CONTROL.md#state)按同一身份返回。真实委托、成交和费用从 Trading 原单读取。各自标时点，不能由一方猜另一方。
- `remainingQty` 为受管净余，实盘 `reservedQty` 另列，模拟无此项。`sellQuantity` 是按[实际全量网格](DECISION-INPUT.md#basis)算出的拟卖量，条件不成立仍要显示具体受限原因。未对齐部分留在同份内，不能只按委托剩余管理。已有卖出冻结时不新建并行卖单。交接沿原买入及该份的身份和实际余量[逐份移交](LIFECYCLE.md#transfer)。
- 人工锁归整笔逻辑买入，包含现有各份及后来到账。人工卖出只处理选中的一份合法全量，实盘用本人限价，实时模拟用确认时参考价，不合并同笔其他份，不因资源不足缩量。实盘锁不自动撤既有订单。解锁不恢复旧峰值或已失效触发。保留[策略控制](../strategy/CONTROL.md#control)和原历史。
- 持仓通知仅提示变化。原页以 `scope,symbol,revision` 核准后重读受影响集合。无权限、同编号但交易对不同或已清且无依据的原对象，不能用另一周期条目补答。

<a id="verify-shares"></a>

**验收**　受管 10.5、步长 1，可委托 10。实际成交 4，未另扣基础币，撤清委托剩余 6 后仍管 6.5。只清本次占用，不把 0.5 自动转出。持仓可见而策略初绑未证时列真实数量和缺项，查看不产生绑定。并发新增份额时旧页不得作为锁定全体成员的依据。

<a id="allocation"></a>

## PF-11　按净到账分份和补齐

`prepareShareAllocation(buyRef,fillRoot,revision,netTarget,managementBasis,prior)` 在写入前取得原买入、原分配及实际管理先后，给出 `allocationKey,mode,shareRef?,amounts,costs,dependencies,missing[]`。Trading 固定真实成交、卖出接纳及适用管理经过，Strategy 提供真实追踪经历，由有权上层组织传入。Portfolio 不反向查询两方。判断对象为**这笔买入的新到账及将要并入的准确份额**。份额保准确取得、曾建追踪或曾接纳卖出的最小经历和初绑结果，不能从当前无阶段推断从未管理。实际状态归 Strategy。`allocation_seq` 只表示原分配顺序。

| 真正发生的情况 | 处理 |
| --- | --- |
| 首次可信正净到账 | `NEW` 建立该笔首份，保原买入和原到账分配。只有建议、接纳、挂单均不能建仓 |
| 同一笔的追加，能证明从未进入追踪、从未接纳卖出，管理依据、层次和先后确实兼容 | `MERGE` 增加原份净量及两种成本，更新毛量依据和管理依赖。不得跨买入或按同币种拼份 |
| 曾建立过追踪阶段，未激活、已结束或已清当前峰值均包括在内 | 后续新到账另建独立份，不能继承已有份的峰值或触发 |
| 曾接纳卖出，含零成交后撤清 | 后续新到账另成一份。仅有卖出建议尚不构成接纳。已结清的原份不因新到账重新并入 |
| 原成交或费用的兼容缺项与已证冲突 | 已分配分量补齐沿[原分配及实际消耗](ECONOMICS.md#allocation)只补未用部分，不重复建份或改变已用分配。缺项补齐后才首次证实正净量且原责任仍在，按上列实际到账办理一次。已证矛盾保原值、冲突及限制，不能套当前持仓比例 |
| 净量、承担者、原成员、管理经历或先后不明 | `PENDING` 保住已证资产和实际影响。缺失追踪行不能证明从未追踪。等待可靠核对，不猜可合并对象 |

1. `applyShareTarget` 在[原经济提交](ECONOMICS.md#apply)内锁核成员、份额、管理证据及真实前序。按[原分配键](../../database/PORTFOLIO.md#allocation)防重，分别结转实际量和成本。未证部分保留保护。净量非正或实际消耗超过有证范围时保原事实和缺口，不给虚假正持仓。
2. 份额原始毛量加权买价 W = 分配给此份的真实买入计价额合计 ÷ 对应毛买量合计。仅相关原取得依据实变才调整。实际消耗和剩余成本另算。同一笔分成不同份，止损各用本份 W。活动期新到账继承整笔当前人工锁及原策略，不能因为换策略或预算变化改绑。数量、费用分配、两种成本、管理经历或绑定实变都推进本份 `revision`。即使余量恢复相同，旧预览也须重核。整笔成员与锁修订仍独立。
3. 仅在原运行仍允许绑定时，经济入账确认后，Trading 按原新份额、原买入及可靠结果调用 [initializeShareBinding](../strategy/APPLICATION.md#snapshots)。同内容只初绑一次。若中断，保真实仓、原引用和待办，核原绑定后接续。尚未证实的份额不自动卖，不重复扣款或建份。初始绑定历史、现在的管理状态与执行资格各自保留。交付已确认仍可欠初绑。进入结束后不再建立绑定，核资产与成本、名额、未绑范围和实际接手人后封闭。

   **虚拟份额。** 按本用途、原运行、模拟成交、经济签收和实际分配逐份定位，初绑按原子项固定配置或原买入应用核准。经济已成只补仍获准的缺项，查原锁及阶段，不回退后继。未绑资产、双成本和名额继续保护。回测沿原段及终结边界，实时模拟逐动作核实，不依赖实盘异步交付。
4. 绑定及管理事实变化由实际组织方提交相应影响和修订。首次追踪和卖出接纳事实须可核顺序，纯提高可信净峰只更新 Strategy 必要状态，不重复写份额经历。与人工锁、追踪建立或卖出接纳竞争时，按真实生效先后核。先进入管理则不能再沿旧合并计划写入。仅刷新页面、断线或重启不能消除历史经历。进入实盘结束后封闭初绑和策略推进，保留实际分配依据。交接后按[独立经济承接](LEGACY.md#late)核新到账或补齐，不恢复旧策略、旧锁的执行权或容量。

<a id="verify-allocation"></a>

**验收**　甲策略下买 2 枚各 100，开始追踪后暂停换乙并锁此笔，又到账一枚 110。两份 W 为 100、110，均属甲且锁定，容量仍为一笔。若仅有未接纳建议并能证明其他合并条件，则可得一份 W = 310/3。经济提交后初绑前中断，重读应只有原一份，继续初绑不新增经济效果。卖出已撤零成和初次追踪未激活两种经历均须阻止误并。

<a id="tail"></a>

## PF-12　办理不可交易尾量

`resolveTailEligibility(scope,shareId,ruleBasis,closureEvidence)` 仅在到账、相关经济变更、补证、订单或费用核清及合法截止时核实际受影响的份额。先处理有据可合并的新到账。与[完整卖量](DECISION-INPUT.md#basis)使用同一合法数量网格。返回 `remainingQty,minPositiveQty?,status,blockingRefs[],basis`。

1. 对原点 o、正步长 h，在适用合法索引范围内取首个满足 `o+k×h > 0` 且不低于数量下限的量，另核精度等数量约束。规则冲突或最低量未证时保持待核。只有净余 Q 严格满足 `0 < Q < minPositiveQty` 才可能退出。Q 已证为零时无新增尾量损益。
2. 有合法正量仍管理完整净余。现价、最低名义金额、数量上限、临时锁定、支付能力、余额缺口、界面显示零或暂停均不能单独证明尾量。不得拼仓、补买、虚拟成交或兑换。一个合法整份尚未卖出时不提前剥离其零头。
3. 原买入不会再改变数量、全部可能到账与订单、撤单、费用、实际归属、双成本、旧执行、待交及占用均有可靠结论，且无人工锁、相关缺口或其他未决，才在原事务重核规则和全部成员。候选或观察本身不清仓。独立遗留按其单份归属和授权处理，不套用活动周期损益。
4. `applyTailExit` 以原取得批次、分配和稳定退出效果键沿[原经济根](ECONOMICS.md#apply)唯一应用。实盘原币归公共，模拟只移出本运行受管量。剩余现金成本列未回收，剩余经济成本取负列一次非成交退出损益。原实际成交和手续费不改。没有卖单、回款、转账或新成交根。
5. 同次处理归属、两种余成本、退出效果、日结果、相关影响修订和管理终止。由原动作组织方同步封闭该份旧候选及执行资格。再查[整笔能否释放容量](CAPITAL.md#capacity)。若之后有原缺项补齐，沿原效果与当前接手人核未用部分，不重复退出或恢复旧卖出许可。

<a id="verify-tail"></a>

**验收**　零原点、步长 0.01、最低量 0.015，最小合法正量为 0.02。0.019 只进入待核，未清费或人工锁仍阻止退出。0.020 即使名义金额太低也不能据此退出。成交净收益 +10，可靠尾量退出的余经济成本 0.5，合计 +9.5。重复回执仍为 +9.5，不增加可周转现金。

<a id="lock"></a>

## PF-28　锁定或解锁整笔买入

从持仓行点「锁定」或「解锁」直接进入确认。即使从一份进入，目标也始终是 **本运行内这一笔逻辑买入，含全部已有份额和以后到账**。本人若还要停止其他新买入，另用[关买](../strategy/CONTROL.md#control)。锁定不改变原策略、资金归属或容量。

### 预览及确认

使用 [R 运行接口](README.md#http)，限本人有权操作的已启动、未进入结束的 REAL 或 SHADOW。BACKTEST 无入口。`logicalBuyId` 核准确原运行、交易对和实际仍受管对象，不接受份额 ID 代替。锁值 `locked` 为明确布尔，不接受「反转」。

| 入口 | 请求与返回 |
| --- | --- |
| POST `R/logical-buys/{logicalBuyId}/manual-lock/preview` | `symbol,scope,expectedRevision,locked`。修订取原整笔行。返回 `previewRef,expiresAtUs,buyRevision,lockRevision,memberRevision,impactRef,currentLocked,locked,shares,pendingBuy,sellResponsibilities,trackingEffects,otherRestrictions,reasons` |
| POST `R/logical-buys/{logicalBuyId}/manual-lock` | [本人命令](README.md#receipt)，`action=SET_MANUAL_LOCK`、`objectRef=logicalBuyId`、`payload={locked}`。带原整笔预期修订、有效预览及明确确认，`basisRef=previewRef`。返回 `OperationView`，data 另给 `logicalBuyId,locked,lockRevision,affectedShares,continuingOrders` |

展示各份数量、追踪阶段、止损影响和待核范围。实盘另列原委托、未成买入和卖出占用，明示「已有挂单不会自动撤销」。预览只读，必要时按稳定原引用展示分段明细，服务端始终核全体。订单未明原样标出。范围、现状、实际影响改变或确认到期，重新核对后确认。保护范围和影响可核时，无关信号、报价缺失不拦锁定。查不清受影响对象不得假定为空。

### 谁来写入

1. 实盘由可调用双方的 Trading 入口组织，实时模拟由 Shadow 组织。Portfolio 持有[整笔控制和原结果](../../database/PORTFOLIO.md#buy)，不调用 Strategy 或 Trading。按[共同顺序](../../03-DATABASE.md#locks)先取得原操作、资格、控制和影响保护，后取本笔、准确份额与末端对象。同范围新成员也必须参加，不能先锁持仓再回头等策略控制。
2. 先核原命令，再对新执行核完整预览和实际成员。`applyManualLock(scope,symbol,logicalBuyId,locked,expected,impactRef)` 按原锁和成员修订条件写。相同目标且已证无效果返回 NO_CHANGE，无新阶段、无重复失效。原键不同内容冲突。
3. 实变同事务写整笔锁与修订、相关份额管理经历、[策略阶段及依据](../strategy/EXIT.md#binding)、必要交易影响头和整笔回执。锁定即停止该笔新的自动管理，废止旧建议、未完自动止损触发、浮动激活和峰值的执行效力。保原绑定、管理历史和仍适用的固定止损价。实盘已接纳未交出的自动路径按原关断历史封闭，已交出继续核原单。同次记录受影响的实际成员和每份旧阶段末峰及其依据。持锁期间新到账按现锁初绑，不从旧峰接续。
4. 锁中到账按[实际分份](#allocation)继承锁。实盘原单仍可能成交，原费用、两种成本、权益核算和独立安全保护继续。锁不释放预占、不触发尾量退出。本人仍可另办有资格的[人工卖出](../trading/EXECUTION.md#manual)，实盘另可办[单张撤单](../trading/CANCEL.md#manual)。
5. 解锁仅解除本锁，不触发下单、撤单或旧触发恢复。下一合法轮按原绑定、新余量、成本和当时可信行情重新判断。不得补锁中价格。其他冻结或风险继续。提交不明沿原操作核全体效果，未清期间不放行受影响执行。

<a id="verify-lock"></a>

**验收**

- 同一买入两份，从其中一份锁定，两份都受控。锁中原买单新到账也受锁，另一买入不变。已有卖单随后成交照实入账，未自动撤单或腾名额。
- 预览后新增一份先提交，旧确认不能覆盖。锁先提交，迟到初绑不能绕过。锁与真实交出竞争按实际先后，关后再开也不能让旧请求获得交出资格。
- 峰值 35，锁后见 50，解锁下一点利润 8。不能沿用 35 或 50 判断回吐。相同命令重放只查原结果，解锁后原单仍未核清则保持其他限制。
