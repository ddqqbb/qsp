# Portfolio｜独立原币、保护和经济承接

[功能目录](README.md#functions) · [查看独立遗留资产](#assets) · [核定遗留资产合法可卖量](#quantity) · [核算遗留固定保护及实际负担](#protection) · [核实整笔转属、耗尽及尾量](#return) · [应用交接后的真实差额](#late)

[首页资产](README.md#public) · [实盘查询](README.md#real) · [订单操作](../trading/LEGACY.md#orders) · [原币存储](../../database/PORTFOLIO.md#legacy-asset) · [两端清理](../trading/CLEANUP.md#release)

<a id="assets"></a>

## PF-37　查看独立遗留资产

| 请求 | 本人看到的内容 |
| --- | --- |
| GET `P/legacy/assets` | `readLegacyAssets` 按实际账户、可选交易对和稳定资产键分页。来源相同的同币一笔，跨周期不合并。无单原币也在列表 |
| GET `P/legacy/assets/{legacyAssetId}` | 按当前独立键取本笔来源、交接量、实际应用与退出、已证余量、保留原因、保护和关联订单引用。原周期已删仍可使用 |

`LegacyAssetView={legacyAssetId,accountRef,originCycleId,endedAtUs,symbol,asset,appliedQuantity,quantityKnowledge,ownedBound?,actualBound?,sellableBound?,protectionParts,orderRefs,shortfall,revision,asOfUs,coverage,missing,reasons}`。未知或有争议时列已证分量和不能处置的范围，不把负差、无余额行或零量待核当成结清。可卖上界还须经单次规则及本人确认。订单走[订单详情](../trading/LEGACY.md#orders)，本模块不反向调用 Trading。

从归属、原应用和保护关系读同一截面。现行量与 `portfolio_asset_ownership` 的对应分量只算一次。无量无余责不造占位。零量尚待处理时给缺项及关联责任，不能发卖或归还。按键不再存在时清原视图，不能按旧交易对寻找一笔替代。

<a id="verify-assets"></a>

**验收**

同一来源两笔买入净余 0.03、0.02 且无挂单，显示一笔 0.05。另一个周期同币 0.01 单列。只有可能到账的订单不能列出预计可卖量。原周期整删后，资产仍能定位独立成立依据和实际保护。

<a id="quantity"></a>

## PF-38　核定遗留资产合法可卖量

`prepareLegacySale(legacyAssetId,revision,orderImpact,resourceBasis,rules,selection)` 只为本笔意图核量。复用[逐币资格](README.md#eligibility)，核原来源、现行版本、在途发撤、可能已发、已用未反映、实际锁定、固定保护、待交、原币实费及冲突。返回两层依据、重合、缺口、最高可用量、最大合法单量、所选影响与待核部分。

1. Q₁ 取该来源已证净归属，扣其中本次不能动用的量。卖单未成交时所占仍在归属内。已经实际扣量不再从新量重复扣。
2. Q₂ 取实际账户可供该笔使用的上限，先保护其他受管归属及必要独立负担。实有总量、实际可用、已锁与未反映影响按原分量核，已含在余额或归属内的同一占用只算一次。真实交集不明不假设相等。
3. 数量上限为 `max(0,min(Q₁,Q₂))`，其余独立保护仍有效。不足以证明本次条件就限制动作。确认及真实交出前重核，本次已预占只抵自己确证重合部分，不能拿别单预占抵用。
4. 按[当前规则](../market/SOURCE.md#rules)核精确价格、数量网格原点、步长、限额、名义额和额外支付。部分量按本人原值核。全部合法量在界内取**单次**满足所有条件的最大正网格值。先求上界内最后网格点，再核下界和其他条件，未证有解不得下单。不切单凑数，不将展示舍入带入核算。

<a id="verify-quantity"></a>

**验收**

活动与遗留各 0.04 BTC，实有 0.07，无其他影响。Q₁ 为 0.04，Q₂ 为 0.03。合法卖 0.02 且已成交、无额外基础币费，则遗留归属 0.02，合计实有 0.05，缺口 0.01 仍在。不得缩小活动归属、把遗留改成 0.01 或将这 0.01 当成全部归还。两窗口竞争以锁后真实上界为准。

<a id="protection"></a>

## PF-39　核算遗留固定保护及实际负担

`readLegacyProtectionBatch(account,distinctResponsibilities,versions)` 一批取当前实际依据，逐项回 `owner,establishedBasis,revision,reservationRef,asset,original,consumed,released,remaining,fixed?,exchangeLocked,overlap,extra,actualImpact,knowledge`。同一账户、对象、币种、数量范围、承担者和可比时点证实后才能抵重。缺行、版本不同、保护未知均明示，不能回零。

**固定保护和真实消耗分别核。** 原预占在[分量](../../database/PORTFOLIO.md#component)内核已用、已释与剩余。固定额是该责任仍需保障的下限，成交、撤成、取消、补证和一般入账均不自动降额。实际占用取锁定与本地保护的有证并集，加尚未覆盖也未反映的负担。多项先按同一实际量归一，不能两两多减或在已隔离的受管归属之外重复全扣。

`prepareLegacyResolution` 取本次责任、原分量、真实使用、来源和未清，逐币给原额、最低必要保留、可靠目标、差额、调整前后可用及限制。`commitLegacyResolution` 在[订单调整](../trading/LEGACY.md#adjust)或[完成](../trading/LEGACY.md#complete)的同一保护和事务内再核后变更。释放固定额不冲销已花资金。未反映的新负担立即保护，无须等本人调整。

<a id="verify-protection"></a>

**验收**

只有一张买单，交易所锁定完全在保护内，无其他限制。

| 事实 | 实有 USDT | 锁定 | 固定 | 可用上限 |
| --- | ---: | ---: | ---: | ---: |
| 刚交接 | 2,000 | 500 | 500 | 1,500 |
| 已消费 200 | 1,800 | 300 | 500 | 1,300 |
| 确认调整 | 1,800 | 300 | 300 | 1,500 |
| 撤成待完成 | 1,800 | 0 | 300 | 1,500 |
| 全核清且确认完成 | 1,800 | 0 | 0 | 1,800 |

调整后另有独立未反映的 50，上限 1,450。若最初 500 全部消耗，仍保 500 则上限 1,000，完成后仅 1,500。

<a id="return"></a>

## PF-40　核实整笔转属、耗尽及尾量

`prepareLegacyReturn` 核当前来源全部正净余和实有足额，先保其他归属。关联买卖、可能发送、在途取消、可能到账、实费、固定和实际保护、共享影响、已收到未应用及缺口都须对该量核清。给出 `origin,asset,quantity,fromOwner,toOwner,before,after,affected,revision,blockers`，不得让本人自定数量。

| 入口 | 处理 |
| --- | --- |
| 本人[整笔归还](../trading/LEGACY.md#return) | `commitLegacyReturn` 仅对确认的完整当前量同次扣遗留、增普通公共原币，保存转属效果、必要前序及结果。账户总量不变，不交易、不划转、不增加本金或收益 |
| 真实耗尽 | 已证零量不造归还。仍有待到账或相关责任时保必要依据。核清退出当前列表，原记录按实际依赖决定能否删 |
| 数量尾量 | 真实应用、补证或相关责任核清时由 Trading 传完整影响。`resolveTailEligibility(legacyAssetId,revision,ruleBasis,closureEvidence)` 按同源整笔核，正余量严格小于真实最小合法正量、无可并到账且上述条件齐备才唯一转公共。无定时扫尾，不代完成订单，不写旧损益 |

按[数量网格](POSITION.md#tail)核原点、步长、精度和最低量。仅名义额不足、报价、最大量、费用、暂停、被占、实有缺口或显示取整均不构成尾量。归还、卖出、更正与尾量退出争同一资产保护。旧确认遇余量、成员或影响实质变化即失效。

<a id="verify-return"></a>

**验收**

零原点、步长 0.01、最低量 0.015，实际最低正量 0.02。0.019 只满足数量条件，0.020 不满足。两个 0.011 同源合为 0.022，不能分别退出或抽走 0.002。不同来源分别核。0.05 已卖 0.02，核清可归还 0.03。归属仍为 0.05、只证实有 0.04 则全不动。

<a id="late"></a>

## PF-41　应用交接后的真实差额

`resolveEconomicRoot` 按[跨截止事实](../trading/LATE-FACTS.md#route)核原根、含义、原币、原分配或承担者、真实已用已释、后继、当前归属和退出对应。`applyEconomicFacts` 只沿[完整可靠目标差额](ECONOMICS.md#correction)应用。真实资产、公共与独立承担、未清、保护、风险和精确回执同成同败。

- 旧买单净到账进原来源独立资产，必要时按原来源唯一键争空位。核同一真实现金消费及费用。旧卖单和独立卖单按实扣本来源已售及承担原币，可靠可用的净款归公共，未清款费仍保。不能自动下调固定保护。
- 原量已归还或已退出，对应分量的可靠更正只找当前实际承担方。若影响公共，按真实差额和缺口限制公共。真正新增的原买单净量按原来源接手，旧归还授权不覆盖。无法区分先保可能范围。
- 任何仍在用的依赖按真实前序核实，必要时重算受影响的现行结果。已冻结部分仅作差额基数。不重算旧成绩、成本、份额、名额或策略，不向同币新周期挪钱。

<a id="verify-late"></a>

**验收**

0.03 已整笔归公共，随后证实原扣币另有 0.001，对应公共影响 −0.001，不恢复旧持仓。另笔真实新到账 0.01 独立承接，仍按当前完整条件核能否退出。重复输入差额为零，旧确认不转走新量。
