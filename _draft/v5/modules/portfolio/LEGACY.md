# Portfolio｜独立遗留份额、实际占用和经济承接

[功能目录](README.md#functions) · [查看独立遗留资产](#assets) · [核定遗留份额的整份卖量](#quantity) · [核算遗留实际占用及负担](#protection) · [核实整份转属、耗尽及尾量](#return) · [接续交接后的未清分量](#late)

[首页资产](README.md#public) · [实盘查询](README.md#real) · [订单操作](../trading/LEGACY.md#orders) · [份额存储](../../database/PORTFOLIO.md#legacy-asset) · [两端清理](../trading/CLEANUP.md#release)

<a id="assets"></a>

## PF-37　查看独立遗留资产

| 请求 | 本人看到的内容 |
| --- | --- |
| GET `P/legacy/assets` | `readLegacyAssets` 由服务端核唯一真实域，按可选 `symbol,buyOrderId` 与稳定独立键分页。按原买入订单号查时须给交易对，分别列出每份，另示匹配范围内未获单号的缺口。无挂单余仓也列出 |
| GET `P/legacy/assets/{legacyAssetId}` | 按当前独立键取本份来源、交接量、实际应用与退出、已证余量、保留原因、保护和关联订单引用。原周期已删仍可使用 |

`LegacyAssetView={legacyAssetId,originCycleId,endedAtUs,symbol,asset,originBuyId,buyRequestId,buyOrderId?,originShareId,appliedQuantity,quantityKnowledge,wholeQuantity?,tail?,ownedBound?,actualBound?,protectionParts,orderRefs,shortfall,revision,asOfUs,coverage,missing,reasons}`。按原周期及真实来源核归属，同户换钥不改变原分配。展示原买入订单号、原份标识及处置键。`appliedQuantity` 映射 `applied_qty`，查询截至与原生效时点分开。每项必须保留真实买入请求号，核原买入、原分配、实际净到账及接手依据。原历史合法清理后仍须能独立查证所需来源。不能用交易所单号代替原请求。单号未获时列原请求与缺项，不以客户号猜单。负差、无余额行或零量待核均不等于结清。订单走[订单详情](../trading/LEGACY.md#orders)，本模块不反向调用 Trading。

从归属、原应用和保护关系读同一截面。`revision` 对应本份 `responsibility_revision`，以 `legacyAssetId` 与该修订绑定处置。卖单或分配等影响改变时同次推进。当前独立数量以本份已应用量为据，转属分量不再计入活动持仓或按冻结量重复保护。无量无余责不造占位。零量尚待处理时给缺项及关联责任，不能发卖或归还。按键不再存在时清原视图，不能用同币或同一买入的另一份替代。

<a id="verify-assets"></a>

**验收**

一个周期中同一买入的两份净余 0.03、0.02，另笔同币 0.01，无挂单也列三份。另一周期同币另列。未到账的买单不给预计可卖量。整删原周期后仍能核实每份的独立身份、原分配和实际占用。

<a id="quantity"></a>

## PF-38　核定遗留份额的整份卖量

`prepareLegacySale(legacyAssetId,revision,orderImpact,resourceBasis,rules)` 复用[逐币资格](README.md#eligibility)，核单份、原买入、处置权和在途影响。返回 `origin,revision,netRemaining,wholeQuantity,tail,ownedBound,actualBound,feeCoverage,orderRefs,eligible,reasons`。可用界限只用于验证整份，不能据此选量。

1. 取该份已经扣除实际成交和应计原币费用的可信净余 Q。按[与活动份额相同的网格](DECISION-INPUT.md#basis)取 `q=o+floor((Q−o)/h)×h`，步长 h 为正。先按完整 Q 算 q，另列 Q−q。已有占用、可能已发或在途取消尚未核清时禁止另卖或归还，不用差额生成新单。
2. 分别核该份实际可支配上限和真实账户保留其他归属及独立负担后可供本份使用的上限。实有、可用、锁定、已用未反映及未交费用按原分量去重。确认和真实交出前都重核，只排除本次有证重合的自身预占。
3. q 必须为正且同时不超两层上限。按[当前规则](../market/SOURCE.md#rules)核原限价、精度、网格、数量及名义额上下限、支付和其他适用条件。任一不满足或必要依据不清就不下单，不截小、不拆单、不拼份。
4. 零头继续属于该份。实际部分成交只按真实退出扣减，撤清后从本份新净余重新计算，后续处置须本人另行确认。整份耗尽或仅余尾量按[退出条件](#return)办理。

<a id="verify-quantity"></a>

**验收**

0.010009 BTC，零原点、步长 0.00001，整份委托 0.01000，尾数 0.000009。可用仅 0.00999、单笔上限 0.00999、最低量 0.01001 或名义额不足分别拒绝。活动与遗留各 0.04，实有 0.07，保另一方后至多 0.03，两份均不能缩量卖出。

<a id="protection"></a>

## PF-39　核算遗留实际占用及负担

`readLegacyProtectionBatch(account,distinctResponsibilities,versions)` 一批取当前实际依据，逐项回 `owner,establishedBasis,revision,reservationRef,asset,original,consumed,released,remaining,owned,exchangeLocked,overlap,extra,actualImpact,knowledge`。同一账户、对象、币种、数量范围、承担者和可比时点证实后才能抵重。缺行、版本不同、交集未知均明示，不能回零。

**逐币核实同一实际分量。** [原预占](../../database/PORTFOLIO.md#reservation)核原量、已消费、已解除与剩余。归属中的卖单占用仍在本份内。原币、订单预占和交易所锁定取有证并集，另保未覆盖的真实费用、待交和未反映负担。已在可信余额扣除的消费不再扣。不能把同一锁定和两项重合量反复相减。

`applyLegacyUsage(responsibility,revision,components,evidence)` 在真实应用、已证释放或[自动核清](../trading/LEGACY.md#complete)的本地事务内，按原分量和前序重核已用、剩余及确定未用，联动归属、可用影响、修订与效果依据。仅释放已证可释放的部分。撤单回包、锁定减少或某次查空不单独解占。新负担立即保护，未决范围照留，重入仅应用可证未用分量。

<a id="verify-protection"></a>

**验收**

一张买单，交易所锁定全部在本地占用内，消费已反映，无其他限制。

| 事实 | 实有 USDT | 锁定 | 仍须保留 | 可用上限 |
| --- | ---: | ---: | ---: | ---: |
| 刚交接 | 2,000 | 500 | 500 | 1,500 |
| 已消费 200 | 1,800 | 300 | 300 | 1,500 |
| 锁定消失，余款用途未证 | 1,800 | 0 | 300 | 1,500 |
| 余款 300 确证未用，实费及责任全清 | 1,800 | 0 | 0 | 1,800 |

消费 200 后另有独立未反映的 50，可用上限为 1,450。另一例，0.05 BTC 中已有 0.02 被卖单占用且交易所锁定同一分量，受管仍为 0.05，不能出售其余 0.03 或归还该份。

<a id="return"></a>

## PF-40　核实整份转属、耗尽及尾量

`prepareLegacyReturn` 核选中一份的全部正净余和实有足额，先保其他归属。关联买卖、可能发送、在途取消、可能到账、实费、实际占用、共享影响、已收到未应用及缺口都须对该量核清。给出 `origin,asset,quantity,fromOwner,toOwner,before,after,affected,revision,blockers`，不得让本人自定数量。

| 入口 | 处理 |
| --- | --- |
| 本人[整份归还](../trading/LEGACY.md#return) | `commitLegacyReturn` 仅对确认的完整当前量同次扣遗留、增普通公共原币，保存转属效果、必要前序及结果。账户总量不变，不交易、不划转、不增加本金或收益 |
| 真实耗尽 | 已证零量不造归还。仍有待到账或相关责任时保必要依据。核清退出当前列表，原记录按实际依赖决定能否删 |
| 数量尾量 | 真实应用、补证或相关责任核清时由 Trading 传完整影响。`resolveTailEligibility(legacyAssetId,revision,ruleBasis,closureEvidence)` 按单份完整净余核，正余量严格小于真实最小合法正量、无可并到账且上述条件齐备才唯一转公共。无定时扫尾，不代替订单核清，不写旧损益 |

按[数量网格](POSITION.md#tail)核原点、步长、精度和最低量。仅名义额不足、报价、最大量、费用、暂停、被占、实有缺口或显示取整均不构成尾量。归还、卖出、迟到事实、清理与尾量退出争同一资产保护。等待后用新语句核原目标、成员、资金、实有、占用、未清及修订。同额换承担者也拒绝旧确认。冲突的本人操作不排队。

<a id="verify-return"></a>

**验收**

零原点、步长 0.01、最低量 0.015，实际最低正量 0.02。0.019 只满足数量条件，0.020 不满足。同笔已有两份各 0.011，各自核尾量条件，不能拼成 0.022。单份 0.022 不能抽走 0.002。0.05 已卖 0.02，核清可归还 0.03。归属仍为 0.05、只证实有 0.04 则全不动。

<a id="late"></a>

## PF-41　接续交接后的未清分量

`resolveEconomicRoot` 按[跨截止事实](../trading/LATE-FACTS.md#route)核原根、含义、原币、原分配或承担者、真实已用已释、后继、当前归属和退出对应。`applyEconomicFacts` 只沿[已证原分配](ECONOMICS.md#allocation)补未用部分。真实资产、公共与独立承担、未清、保护、风险和精确回执同成同败。

- 仍有未清责任的旧买单净到账按[原分配规则](POSITION.md#allocation)核原买入、真实成交根、原份和管理经历。已分配部分沿原份，真正新到只在有证可并时并入准确目标。须新分份时按原分配键一次确定新份标识，争[独立份额](../../database/PORTFOLIO.md#legacy-asset)空位。所需前序取交接时独立保留的依据，无须原活动份额行。不得合并既有独立份额。无可靠前序保待核。同步核真实现金消费和费用。旧卖单和独立卖单按实扣对应份额，可靠净款归公共，未清款费仍保。已清责任不得据此恢复。
- 整份已核清归还后，独立退款、返还和公共收入只按实际公共资产变化核实。减少时核公共可用、实际负担与缺口。原受管单异常补扣、已证值冲突或来源不清，保必要证据及限制，交本人处理。不自动追缴、改写原归还或恢复持仓。
- 原分量已用的只核接收与确认。尚欠估值、原费或原单后续到账按真实承担及可证前序接续，不重算冻结成绩、回滚本金、重建已清订单或挪给同币新周期。独立资产和原历史分别核真实依赖，最后一项解除才清无用依据。

<a id="verify-late"></a>

**验收**

归还 0.03 后旧单改称多扣 0.001，核可证公共影响和缺口，保留冲突交本人处理，不能凭改报直接扣公共或追缴。另测独立公共返还和仍未清的另一原单实际到账 0.01，各按真实来源计一次，旧确认不得转走新增量。双窗归还同一份只能转属一次。
