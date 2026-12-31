# Portfolio｜资金、持仓、经济应用和本金保护数据

[归属](#ownership) · [公共资本](#public-capital) · [运行资本](#capital) · [归属取证](#attribution) · [预占](#reservation) · [负担](#liability) · [影响](#pending) · [经济根](#application) · [回执](#receipt) · [买入](#buy) · [分配](#allocation) · [操作](#operation) · [日结果](#daily) · [活动资格](#real-active) · [周期](#real-cycle) · [冻结](#snapshot) · [遗留](#legacy-asset) · [锁序](#locks) · [清理](#cleanup) · [验收](#verify)

<a id="ownership"></a>

## 1　数据归属和字段通则

Portfolio 独写本卷各表。Account 证明真实账户和实际余额，Trading 证明请求、委托、成交和原费用，Strategy 证明管理经过和判断。外层组织方通过[公开方法](../02-SYSTEM.md#calls)传入相应依据及版本，在约定的同一事务内核对。不能跨模块读写私表。查询和预览不建占位记录。

| 从哪里开始查 | 真实关系 |
| --- | --- |
| [账户与币种](../modules/portfolio/README.md#public) | 公共资本保护头 → 实际归属及承担者 → 仍在保护的预占、负担和未决影响。同一实际资源可有多个观察，只计一份 |
| [运行与请求](../modules/portfolio/CAPITAL.md#reserve) | 原运行资本 → [整笔买入的名额](#buy)及本笔实际持仓。实盘原请求 → 唯一主预占 → 实际消耗与释放。独立交接变更承担者，不重建请求 |
| [事实及修订](../modules/portfolio/ECONOMICS.md#apply) | 原来源 → 待处理影响 → 经济根及分量。按消费范围查回执和适用的实际效果。多条来源可指向一根 |
| [取得与消耗](../modules/portfolio/POSITION.md#allocation) | 原成交及分量 ↔ 原分配 ↔ 实际持仓。原币量、现金成本和经济成本各自守恒，按真实前序核后继 |
| [权益与收益](../modules/portfolio/RISK.md#nav) | 用资本、持仓、价格及实际负担计算权益。买入校验随原动作保必要依据，实盘保存已实现日值和截止成绩。回测最大回撤仅随[子运行结果](BACKTEST.md#run)保存 |

**字段记法**　按[共同结构](../03-DATABASE.md#schema)、[无损表示](../03-DATABASE.md#values)和[时间](../03-DATABASE.md#time)实施。字段组按列展开，未标 `?` 必填。可选值只在列明不适用、尚未发生或有对应缺证原因时为空。未知不是数值零，实际异常值和正常可执行量分开保留。

- `id` 为 UUID。`key` 为有界规范 TEXT 或表中明确列出的非空复合键，外部编号原串无损。枚举为限定值 TEXT，`flag` 为 BOOLEAN。`rev` 为从 1 起的正 BIGINT，`count` 为非负 BIGINT。版本只在对应事实变化时受检推进，溢出不回绕。`us` 为 UTC Unix 微秒 BIGINT。业务先后另保时钟、原精度和不确定区间。
- `amount` 为无损十进制 NUMERIC，保实际币种及原精度。`ratio` 为两列整数值 NUMERIC，按 `ExactRatio` 保存，正分母、互质、零为 0/1。未知时两列一同空。可分摊或可派生为分数的金额、数量和比例均用 `ratio`。币种或单位属分量身份。价格单位为 USDT/基础币。禁止用浮点、显示值或舍入余数驱动资格。
- `scope` 展开为 `purpose, business_run_id`，分别限定 `REAL / SHADOW / BACKTEST` 和准确 id。`symbol` 与所属运行一致。实盘 `domain` 为交易所、环境、UID 命名域和稳定账户，在唯一绑定下核真实来源依据，不能选户、按密钥分户或另加内部编号。模拟域为本用途及原运行，不含真实账户。`holder` 展开为归属种类及其稳定身份，公共用原真实账户，运行用准确 scope，遗留用独立受管对象。原来源值与现处置者分开。
- `basis` 为有版本且限定字段的有界 JSONB，含 `formatVersion`、所列实际成员或不可变引用、适用修订、时点、覆盖和缺项。先拒重复键，精确数值用字符串。不能仅指向会覆盖的最新值，不能把检索键、前序和关系塞入任意 JSON。大集合按本卷真实子项取，不复制整页快照。
- 同模块同寿命用外键及必要复合约束。跨寿命核可靠来源值、原效果和存续证据，不用依赖已删对象的外键。每个条件唯一域均需约束必填、互斥及非空，首次写入以稳定父行或唯一键裁决。下列查找方向复用已覆盖的主键或唯一索引。

<a id="public-capital"></a>

## 2　PUBLIC_CAPITAL　公共资源保护头

Portfolio 独写 [system_data](../03-DATABASE.md#system-data) 的 `(PUBLIC_CAPITAL, 规范资产)`。`owner_run_id` 为空。每币一行，跨交易对共享同一 USDT 与 BNB。`data` 只含 `formatVersion, memberRevision, impactRevision, availableRevision, basis`。三项业务修订按正 BIGINT 无损表示，分别核归属增删、未清影响与可用条件。`basis` 有界，仅保当前保护范围、来源及必要变化证据，不复制成员清单、[实际余额](ACCOUNT.md#balance)或另算一份钱包。

按[锁序](#locks)在原写事务按资产稳定顺序锁行，有证首次需要时以主键裁决，等待后重读全部相关成员、实际来源和修订。归属、负担、预占、未清影响的实际变化及同额换成员同次更新相关修订并推进公用行 `revision`，不能只比最大值。仅余额来源改变另核来源头及 `balance_revision`。读空不证明可用。缺失或回退先保守限制。普通历史删除不重置保护及修订。

<a id="capital"></a>

## 3　portfolio_capital　运行本金和现金分类

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `scope, symbol` | scope、key | scope 主键。实盘核唯一绑定及真实来源。按交易对反查仍有责任的实盘周期 |
| `initial_usdt, buy_budget, capacity, principal_loss_pct` | amount、amount、count、amount | 仅在实盘[实际创建](../modules/portfolio/CAPITAL.md#initial)或[虚拟初始化](../modules/portfolio/SIMULATION.md#initialize)写入。X ≥ B > 0，容量正，阈值为 (0,100] 人类百分数。按固定本金核本次亏损，不随盈利改变阈值 |
| `principal_cash, retained_profit, unclassified_cash, classification_basis` | ratio、ratio、ratio、basis | USDT。本金现金、已证留存和待分类独立，实际异常差额及尚未分配范围单列。不能将待分类当本金 |
| `initial_equity, revision` | ratio、rev | 有据且正的 E₀。期初按运行唯一根反查，沿分量、效果、回执与分配核前序。成员增删、空位变化、同额替换、迁属及实际影响都推进运行修订，不能替代公共头、余额或各方原版本 |

已用名额只统计该运行[逻辑买入](#buy)中 `occupied=true` 的行，可周转数按[资本规则](../modules/portfolio/CAPITAL.md#available)派生。已划归资产仍须与同一边界的实际归属对齐。运行设置不可原地变更。历史清理前核无当前义务和未迁出的依据。

### 虚拟运行专用字段

只适用 BACKTEST 和 SHADOW，实盘以下字段全空。原运行有且仅有一个 [INITIAL_BASELINE](#application)，不建立实际账户对应关系，不进入实盘日值、冻结与遗留表。

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `virtual_init_key?, model_ref?, grant_basis?` | key?、key?、basis? | 虚拟初始化三项必有。`virtual_init_key` 按 `(purpose,INIT,business_run_id)` 唯一，核实际根和回执。回测绑定槽授予和子项，实时模拟绑定创建与本币资格。保持原模型版本和初始回执。本金亏损阈值按原百分数核对，费率按原百分数精确换算 |
| `virtual_result_id?, virtual_result?, virtual_closure?` | id?、basis?、basis? | 三者同有或同空，仅可靠封闭时按实际固定结果登记。放弃成绩时三者均空，停止与释放由原周期和结束操作证明。`virtual_result_id` 有值须等于本行 `business_run_id`，按 `(purpose,FINAL,business_run_id)` 引用。固定经济值、成员、覆盖、估值依据和缺项。封闭依据含准确截止或缺因、结局、未决和旧写停止证据，分量用规范分数 |

`sealBacktestCapital` 或 `sealShadowCapital` 仅在所属运行方唯一终结事务中有适用固定经济结果时填一次，在各自用途内按原运行唯一，不对裸 UUID 建跨用途唯一约束，也不另发号。未初始化取消不建资本，技术失败或未知不补造成绩，永久封闭时仍保原结局、可证范围和未清依据。仅缺估值不丢独立可证分量。整场放弃时只封闭写入，按原用途、原笔保实有材料和缺口，禁止生成统计及经济成绩。核[模拟成交根](#application)、原动作、整笔买入与实际分配、双成本、尾量、权益及使用者。不能把未证费用或回执补零。大集合按原范围稳定反查，保固定时点的数据，不依赖可覆盖的当前头。

<a id="attribution"></a>

### 按原业务对象核实实际归属

现金取[本金的三类现金](#capital)，活动基础币取本运行各笔已证实有净余（含数量待核或尚未初绑的已入账部分），独立持有取[遗留资产](#legacy-asset)的 `applied_qty`。按原根、分配、接手依据及当前责任认定，冻结量不参与现行归属。同一分量仅归一方。公共未分配量和可授权上限按需用可信实有、归属与保护并集推得，不能形成另一份可支出余额。未清及缺口按实列示，不用余额差认单或按比例削仓。交接同次更新实际承担与公共保护。合法清理后只追溯仍有业务依据的部分。

<a id="reservation"></a>

## 4　portfolio_reservation　实盘原请求预占

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `reservation_id, request_id, symbol` | id、id、key | 主键 `reservation_id`，实盘原 `request_id` 唯一。核交易对、实际来源和原请求，不按客户号认领 |
| `side, original_holder, current_holder, authority` | TEXT、holder、holder、basis | BUY / SELL，原承担者与当前承担者分开。按原授权保必要资金、策略和占用依据。移交只换现责任，不重新授权 |
| `object_key, unit` | key、key | 买入只保一个完整预算 B（USDT），卖出保指定活动或遗留资产的合法全量委托量（基础币）。不分设费用预占 |
| `original, consumed, released` | ratio、ratio、ratio | 原量正，已用与已释放非负且合计不超原量。剩余按原量减后两者。超额保实际负担，已证量冲突时保原值与限制，不扩大原量 |
| `evidence, closure?, revision` | basis、basis?、rev | 证据定位原分配、消耗、重合及释放。仅当本预占责任已清才有关闭依据。余量为零不证明关闭。实质变化推进修订 |

按原请求、现承担者、对象与单位查未清。实际作用沿经济根与分配反查。与接纳同写，预览、单撤、模拟不建。B 为 1,000 时即使订单额 999.99991 也占足 1,000。已用 200、未释放时仍护 800，只释放确证不再使用的部分。交出前只抵本次有证重合的未消费保护。释放不生收入。查空、撤回包或锁量消失都不单独证明可释放。

普通综合费率只供预计，按实际原币、未清占用及普通回退另核支付，共享 BNB 不逐单硬分配。不支持必须另占手续费资产的新方式。费用、异常超额及混合分笔按真实承担核实，预计费用不写实际负担、不释放占用，也不作为实际费用的上限。预占关闭不证明订单、名额和费用均已清。

<a id="liability"></a>

## 5　portfolio_liability　实际负担

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `domain, origin_key, component_key, asset` | domain、key、key、key | 联合主键，按实际来源域、原费项或原责任、稳定分量及币种定位。转属不换键 |
| `holder, qty?, basis, revision` | holder、ratio?、basis、rev | 仅真实发生、尚未完整反映且需独立保护的原币负担。保承担者、真实量和可证范围，量未明须限制。实际反映与重合按本次用途、时点和修订重核 |

按承担者、币种和原分量独立查尚未反映范围。与未解影响可以并存，也可各自单独成立。锁定、预占、实际负担和未清按原责任、同币、承担者、数量交集、时间和可比修订求有证并集，不按同额或逐对互减。总额 1,000 已锁 300，另护 400 中有 200 已锁，则上限 500。余额、支付、本金和权益分别核反映范围，普通已反映费不另记。

<a id="pending"></a>

## 6　portfolio_pending_impact　未解影响

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `impact_id, source_key, source_revision, affected_key` | id、key、key、key | 主键 `impact_id`，后三列联合唯一。原事实及修订、实际或可能影响范围。未定位按可证明的上层范围占位 |
| `economic_root_id?, holder?, state, evidence, accepted_by?, revision` | id?、holder?、TEXT、basis、key?、rev | 根或承担者未明可以缺。`OPEN / PARTIAL / RESOLVED`。原依据、冲突、已接和仍未清范围。已承接必有实际接收方和可靠依据 |

按受影响资源与未清状态、原来源和已定位根查。[影响登记](../modules/portfolio/ECONOMICS.md#pending)与相应版本同外层提交。范围缩小时先保证剩余责任仍在。发送方确认、显示已结束和本项已解各自判断。未解不随原周期删除。实盘新增影响随归并登记 OPEN，覆盖应用前空隙。按 OPEN / PARTIAL 和原键独立有界发现，核实际接收方，已解决但有恢复、补齐、防重或共享用途时保留。旧确认不清新修订。虚拟成交、费用、资产、成本、持仓、必要修订及回执同事务可靠成立且可整体回滚，无未受保护的影响才可省本项。免独立影响不免经济签收。

<a id="application"></a>

## 7　portfolio_economic_root　唯一经济根

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `economic_root_id, kind, symbol` | id、TEXT、key | 主键为经济根号。类型与交易对固定，分域条件唯一见下 |
| `origin_basis, revision` | basis、rev | 仅原来源、必要对应依据及根实变修订，真实请求和订单不入唯一键。现承担沿分配、效果及交接核实 |
| `scope?, trade_key?` | scope?、key? | 仅下表适用组合可填，适用列均非空。未可靠定位先保护未解范围 |

| kind | 必填且在该类唯一 | 互斥与用途 |
| --- | --- | --- |
| `REAL_FILL` | `symbol, trade_key` | 键为真实成交号，核唯一真实来源域，不填模拟或初始根定位列。交易对与 tradeId 同根指向不同真实订单时隔离，换钥或迁出不重建 |
| `SIM_FILL` | `scope, symbol, trade_key` | 只用于虚拟运行，完整引用[同域成交](TRADING.md#fill)的原动作键，不能填真实账户或 tradeId，不能换价重算 |
| `INITIAL_BASELINE` | `scope` | 三种运行均可。成交定位字段全空，期初授权、权益、配置和身份同次固定 |

按原来源和分配关系反查现承担者。按根取分量的 `applied / source_basis`、回执的 `input_basis / resolution` 及必要效果、原分配和前序核已用与未用。相同可靠依据按原键引用，不另存已用汇总、整份快照或流水副本。预占、归还、确认、尾量及补齐均不新增根。原作用域消失不改变真实成交唯一域。

<a id="value"></a>

## 8　portfolio_economic_component　经济分量与实际已用值

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `component_id, economic_root_id, meaning, unit, allocation_key, bearer_key` | id、id、key、key、key、key | 主键 `component_id`，其余联合唯一。引用原根，按原币量、现金、负担、两种成本、回收、收益等真实含义区分。未分配的整根项明确用原根级键，不能空值绕开唯一 |
| `applied?, source_basis, revision` | ratio?、basis、rev | 只保最后可靠已用值。未知与已证从未使用分开。原值、修订、覆盖、分配及前序可核。完整目标取本次准确事实和交付，未完沿交付、回执及未解继续 |

按承担身份、原分配和单位反查。稳定承担身份与当前处置者分开。按[实际未用分量](../modules/portfolio/ECONOMICS.md#apply)更新，不能以新交付覆盖旧有已用量。相同金额的两笔费项仍按各自原键区分。新承担者核真实交接，已证分量的币种、单位和原承担不得因输入变版被覆盖。

<a id="receipt"></a>

## 9　portfolio_economic_receipt　交付接收与消费

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `receipt_id, delivery_key, consumer_key, dependency_key` | id、key、key、key | 主键 `receipt_id`，后三列唯一。按原交付域及原键、真实消费对象和准确依赖组合查回。实费依赖逐项核身份、实扣版、估值适用性、适用估值版及对应内容。多根交付按根或明确子范围分别辨识。模拟 delivery_key 直接取本域成交来源键 |
| `economic_root_id, input_basis, resolution, revision` | id、basis、basis、rev | 对应经济根。完整输入及前序、已接收、已用、仍待核范围、接手对象和原效果依据。期初用原初始化身份。无根待办仅登记影响 |

按根及尚待处理范围反查。相同交付重读原结果，确认丢失可单独接续确认。新的依赖组合仍核原根各分量已用值。无差额也可有可靠回执。不能合并相似输入或因上游已见回执就删除承担防重及后继处理的证据。不单存接收时点，沿原事实及实际效果核业务和登记时间。

<a id="effect"></a>

## 10　portfolio_economic_effect　实际效果及后继

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `effect_id, receipt_id, effect_key, component_id` | id、id、key、id | 主键 `effect_id`。回执及效果子键联合唯一。查同一经济根的准确分量。分量与实际新版本另限唯一，不能由另一次交付重复落同一效果 |
| `before_revision?, after_revision, delta, holder, business_at?, recorded_at` | rev?、rev、ratio、holder、us?、us | 首次无旧修订。保实际差额、承担者、原业务时点及可靠登记时间。原时点未证时不归入猜测日期 |
| `predecessor_id?, effect_basis, exit_key?` | id?、basis、key? | 真实前驱、目标、原单位、费用及必要后继依据。仅非成交退出带稳定退出键，按原取得或分配、承担对象及原退出责任限定 |

按分量及前序、原退出键、承担者及业务时间加稳定 ID 查。非成交退出同一原分量只允许一次首效果，补齐按原分配和已用分量记必要效果。多个分量共用同一退出依据。当前周期历史删除不使仍有责任的退出、归还或后继失去判别依据。实盘首次效果照写。仅在普通虚拟首次完整成交、费、分量、分配、轻量签收和现结果同次生效且能整体回滚、原值不被覆盖、后继能独立准确复原时，才可省首次效果。后续补齐、非成交尾量、异常、未决及后继需要时保实际效果。合并段内同对象状态后若不能独立还原中间前序，必须保留相应效果。缺行不证明未应用。

<a id="buy"></a>

## 11　portfolio_logical_buy　整笔买入

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `buy_id, scope, request_id?, sim_trade_key?, accepted_at, strategy_basis` | id、scope、id?、key?、us、basis | 主键 `buy_id` 对应 `logicalBuyId`。REAL 按原请求接纳，同域 `(scope,request_id)` 唯一，与请求的买入键、账户、交易对和预占一致。虚拟按实际正成交建立，`(scope,sim_trade_key)` 唯一。来源按用途二选一，时间取原接纳或模拟成交业务时点，固定原买入应用或回测配置 |
| `first_fill_at?, fill_basis, occupied, capacity_basis` | us?、basis、flag、basis | 首次已证正成交、实际毛量与计价额、逐笔覆盖及缺口。未首成和先后未明分开。预算取原运行。名额只计 `occupied`，留未清、释放及所据修订 |
| `manual_lock?, lock_revision?, revision, lock_boundary?` | flag?、rev?、rev、basis? | 实盘及实时模拟从建立起有整笔锁和锁修订，默认未锁，锁有历史保最近代次、原操作、影响及解锁边界。回测三项空。整笔 `revision` 一律必填 |
| `first_credit_at?, final_net_qty?, remaining_qty?, cash_cost?, economic_cost?, acquisition_basis` | us?、ratio?、ratio?、ratio?、ratio?、basis | 首次正净入账时点、核清的原买入净量、当前基础币净余及两种剩余 USDT 成本。保原取得、实际应用、数量核清证据及缺项。未到账、未知和已证零区分，异常超耗保差额 |
| `managed, binding_basis?` | flag、basis? | 当前是否纳入本运行整笔管理及已证初绑依据。未绑为空，已绑保原应用、分配及初绑回执引用。实际阶段、追踪、计划和触发归 Strategy。未核清不开放管理，不以本列单独放行交易 |

每笔最多一笔持仓。锁原买入并核实际分配，按[取得与核清](../modules/portfolio/POSITION.md#allocation)及时入账。首次成交、首次入账、数量核清、初绑分别取证。`final_net_qty` 在原买入数量未证时为空，已证无成交为零。核清后卖出和尾量只沿原消耗结转余量及成本，不改原净量。仅缺经济折价保已证原币、现金及实际负担。后见矛盾保护并核查，不自动增仓。清零保留仍需的历史和依赖。

按 `(scope,accepted_at DESC,buy_id ASC)` 支持[统一列表](../modules/portfolio/POSITION.md#buys)，按原运行、首成时点与买入键核统计，按 `scope` 核全部占用。接纳或模拟买入时占一个名额。分次到账、部分退出不重复占用，核清全部责任后才释放。存续原笔确有新增未清责任时保护相应资源，不重建合法清尽的责任。[容量](../modules/portfolio/CAPITAL.md#capacity)变化与整笔、资本修订及实际依据同次提交，回测随段提交。

[整笔锁](../modules/portfolio/POSITION.md#lock)与到账争同一买入键，核本笔、锁与实际影响修订。数量、分配、成本、管理、锁或初绑实变推进整笔修订，改锁另推进锁修订。订单或影响换版也使相关预览失效。锁中到账仍受现锁约束。原成交及在途均按请求关系查，不以缺首成推断未接纳。

<a id="allocation"></a>

## 12　portfolio_buy_allocation　取得与退出分配

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `allocation_id, economic_root_id, allocation_key, buy_id, kind` | id、id、key、id、TEXT | 主键 `allocation_id`，原根及稳定分配子键唯一。子键含实际买入及角色。同寿命核对应原买入，独立交接后保可验证来源值。`ACQUIRE / SELL / TAIL`，尾量用原取得依据。补齐沿原分配 |
| `gross_qty?, gross_quote?, net_delta?, cash_delta?, economic_delta?` | ratio? | 实际毛量、计价额、受管净变动和两种成本变动。非成交退出无成交毛量及计价额。正负方向按原事实，未知逐项标明 |
| `weight?, allocation_seq?, predecessor_id?, fee_basis?, source_basis, revision` | ratio?、count?、id?、basis?、basis、rev | 分摊必有原非负权重和先后。首项无前序。保逐费分量、单位、承担量、适用法则、真实先后、价格修订及缺项。仅单笔直接承担且能准确还原费项、版本和后继时可省重复费用依据 |

按 `(buy_id,allocation_seq,allocation_id)` 查明细，按买入及前序、原根和原分配双向查。未分摊且无序号的单项用原分配依据及稳定键定位。原序只裁决[同余分配](../modules/portfolio/ECONOMICS.md#allocation)等合法顺序，不替代未知成交先后。费项目标沿对应原事实核，已用值由[经济分量](#value)持有。补齐须证原分配、实际消耗及剩余，不能按当前余仓平均成本反推，不能为新输入重排已用分配。

<a id="operation"></a>

## 13　portfolio_operation　本人操作与实际参与结果

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `operation_domain, operation_id, part_key` | key、id、key | 联合主键。本人整笔锁在原域只有唯一主项，外层参与按实际对象、作用及阶段区分 |
| `action, target_key, request_basis` | TEXT、key、basis | 原动作、目标、输入、预期修订、适用预览和确认。仅新执行重核当前资格并消费确认 |
| `status, result_basis, recorded_at, revision` | TEXT、basis、us、rev | APPLIED / NO_CHANGE / REJECTED 已知，PENDING / RESULT_UNKNOWN 未知。按需保前后修订、效果、未清和限制。实变才更新 |

按原域、原操作及实际目标反查。参与结果与总结果分开。整笔锁在本人原操作域只设一个总结果，固定原目标、明确锁值、版本、预览范围和确认。核策略、实际交易保护与全部成员效果同成同败，重复读取不重置阶段。原结果未知先查实际前序和效果，不能换号重做。可靠结果跟随原责任和查证需要，非永久档案。

创建、首启按原域和周期定位。进入与交接在同一原操作下以不同阶段标识参与键。独立订单自动核清按责任、成立修订及实际分量定位，不造本人命令。归还或尾量核原币来源、对应修订、前后归属及唯一效果。清理按模式和实际范围保必要结果。由 [Trading 原操作](TRADING.md#operation) 组织时只保本方具有核实用途的分量，回执不能替代实际余额、原消费或转属。普通参与已有原操作与实际业务记录可唯一证明且按原键查回时免写。仅独立核实、续办、恢复或清理需要时另记。不能以当前锁值推断历史。 `APPLIED / NO_CHANGE / REJECTED` 返回 `resultKnown=true`，`PENDING / RESULT_UNKNOWN` 返回假。

<a id="daily"></a>

## 14　portfolio_daily_result　实盘已实现日值

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `cycle_id, business_day` | id、DATE | 实盘原周期和上海业务日联合主键。按同一周期日期范围查。不得为未启动周期、模拟或回测在此造每日成绩 |
| `trading_net?, non_trade_exit?, coverage, revision` | ratio?、ratio?、basis、rev | USDT。两项分别记录已证金额、缺项及截至范围。确为零须有依据。发生过而缺值不得与无发生日混同 |

按[业务日和两图](../modules/portfolio/ECONOMICS.md#results)只修实际受影响日期。稀疏存储必须能由存续的周期或冻结覆盖证据区分已证空日和缺日。完整时两项合计之和等于同次冻结的已实现总额。累计线与对比柱按需取得。明细清理不删日值，彻底删除才连同本周期成绩清除。

`cycle_id` 对应下列 `business_run_id`。唯一截止对该周期全部日值生效。用原周期与冻结摘要的截止和覆盖核冻结，不逐日改写或持门全扫。任何日值写入均核原周期未冻结及其实际版本。读[两图](../modules/portfolio/RESULTS.md#daily)须校验前缀证据与分量完整性。

<a id="real-active"></a>

## 15　REAL_ACTIVE　同交易对实盘资格

Portfolio 独写 [system_data](../03-DATABASE.md#system-data) 的 `(REAL_ACTIVE, 规范交易对)`。`owner_run_id` 占用时唯一，须与本币唯一未结束实盘周期双向一致，空闲为空。`revision` 为准入修订，授予与最终交接释放均受检推进。`data` 仅含 `formatVersion, state, ownerEvidence, impactRef?`，核当前状态、真实来源、取得或释放及封闭依据和必要影响。只保本次资格所需证明，空值不单独证明空闲。待启动、停用、换钥、首次启动、暂停、待恢复、结束中及释放未明均不让位。占用随创建同事务成立，释放与冻结、转属和终结同事务，按持有人及原修订核准。

[争用规则](../modules/portfolio/LIFECYCLE.md#admission)同时核本头和未结束成员。首次已证无历史位置才原子争空位。应有而丢失先保待核。等待后新读实际绑定，按交易对、非空活动键双向核。原释放后空闲头只留当前必要资格和修订，不携旧业务档案。两窗见 8，创建后 9，结束后 10，旧历史已删仍拒绝 8。

<a id="real-cycle"></a>

## 16　portfolio_real_cycle　周期身份与生效次序

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `business_run_id, symbol, base_asset` | id、TEXT、TEXT | 主键为实盘运行 ID，实际绑定域、交易对、基础币固定。与活动资格核同域。按交易对未结束成员条件唯一 |
| `lifecycle, lifecycle_revision, initial_admission_revision` | TEXT、rev、rev | 状态见下。记录创建取得的资格修订。暂停、方向与恢复不另建周期 |
| `create_operation_ref, created_at` | key、us | 唯一原创建、真实创建时点。本金转属、初始权益、应用与原资格一并成立 |
| `start_operation_ref?, first_started_at?` | key?、us? | 仅已首启同有。沿原周期及原首启查同刻成立的计划，清理后只留必要原值 |
| `entry_operation_ref?, entered_at?, closure_basis?` | key?、us?、basis? | 已进入必有唯一进入、实际时点和原执行封闭依据。按结束中状态与原进入键查续办，直到实际交接 |
| `ended_at?, handover_basis?` | us?、basis? | 仅已结束同有。沿原进入操作核同一截止、报告、资格释放、订单和逐笔去向，不跟踪现行处置来改写历史 |
| `detail_coverage` | basis | 实际可查类别、已清范围与缺证。沿运行及唯一期初根查初始应用，解除详情依赖前先证结果独立可查 |

原操作引用包括准确操作域及身份。同阶段操作非空条件唯一，不借同一原键成立多次。`CREATED` 无首启、进入和最终。`STARTED` 有首启和计划，无进入及最终。`ENDING` 有进入无最终。`ENDED` 有进入、唯一交接及冻结。后两态允许从未首启，首启操作与时点同有同无。核创建 ≤ 进入 ≤ 截止及适用的创建 ≤ 首启 ≤ 进入，时点同值核真实次序。不能从提交未知的拟写入状态直接放行。

按 `(symbol,ended_at,business_run_id)` 支持同币历史和对比，按截止和键取全部历史。活动期参数取资本配置和实际应用依据。清明细后不强引已删控制及资本行。整删移除外壳，不级联任何现行独立责任。

<a id="snapshot"></a>

## 17　portfolio_end_snapshot　交还前冻结成绩

[截止核算](../modules/portfolio/RESULTS.md#freeze)只写一份。按实盘周期主键关联同寿命原周期，核原进入键与周期一致，截止参与效果唯一。金额按 USDT，原币按列示单位，从原周期取交易对、进入及截止，启动后时长按结束减首启（含暂停、停机与结束中）求非负微秒，未运行无时长及运行成绩。

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `business_run_id` | id | 主键，关联同寿命周期，核同域同截止 |
| `initial_usdt, buy_budget, capacity, principal_loss_pct, initial_equity` | amount、amount、count、amount、ratio | 原 X、B、N、T 和 E₀，按原初始依据，不能随清明细丢失 |
| `owned_usdt?, principal_cash?, retained_profit?, unclassified_cash?` | amount?、ratio?、ratio?、ratio? | 含锁定的实际所属现金及其分类。真实可交回与未清保护由交接依据分列 |
| `remaining_buy_count?, remaining_qty?, remaining_cash_cost?, remaining_economic_cost?` | count?、amount?、ratio?、ratio? | 有余量的逻辑买入去重，全部净余与两种余成本。尾量已退出部分不得再计 |
| `valuation_price?, uncovered_liability?, equity?` | amount?、ratio?、ratio? | 截止合格价、尚未反映的真实负担和有证权益，负值照实。缺证只限制相关列 |
| `realized_trade_net?, non_trade_exit?, realized_total?, bnb_qty?, bnb_historical_value?` | ratio?、ratio?、ratio?、amount?、ratio? | 成交净额、非成交退出、合计、实际 BNB 和历史等值。覆盖分别证明，不能据已知小计伪造完整金额 |
| `open_buy_count?, open_sell_count?, unnumbered_count?` | count? | 未清真实买卖单与可能已发无号请求分开，按真实身份去重 |
| `performance_state, completeness, valuation_basis, outstanding_basis, day_coverage` | TEXT、basis、basis、basis、basis | 区分适用、部分、未知及未运行。分量的原值或可靠小计、覆盖、时点、精度、估值需要、缺口、未清订单及各币保护、日范围与缺项 |

完整值严格核市值、双成本、权益、收益率及已实现等式。总值与逐日完整性独立。摘要不保存可回写的现状，也不靠已清明细或当前余额计算。仅清明细保留，整删同移除。 11 项必填，19 项按条件核。按 12 个精确比值展开为 42 个物理列。以后端冻结原值算市值 Q×p、浮盈 Q×p−Ce、收益率 E/E₀−1，计算前不舍入，不重新判价龄。Q=3、p=160，仅 1 单位经济成本 150 可证，市值 480，可比浮盈 10，不能报整体 330。覆盖不足保缺项。

<a id="legacy-asset"></a>

## 18　portfolio_legacy_asset　独立遗留资产

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `legacy_asset_id, origin_cycle_id, asset` | id、id、TEXT | 首列为独立处置主键，稳定账户域、原实盘周期及对应基础币不可变 |
| `origin_buy_id, buy_request_id, buy_order_id?` | id、id、key? | 在稳定账户域内 `(origin_cycle_id,origin_buy_id)` 非空联合唯一。核原买入请求、分配及正净量依据。交易所单号可待补，只作同一原买入的查证。原行清理后仍能核来源值 |
| `symbol, original_end_key, ended_at` | TEXT、key、us | 原交易对、原进入键所指的交接身份和真实截止为来源值，无原周期、快照、策略或原持仓存活外键 |
| `applied_qty?, quantity_knowledge, initial_asset_basis` | amount?、TEXT、basis | 实际已证净量、完整性与初始转属或首笔新到的依据。不含预计到账。缺口或带符号异常单列，不能按负量卖出或当作耗尽 |
| `responsibility_revision, current_basis` | rev、basis | 数量、归属、成员、占用、证据或影响实变推进，保原根、分配、实扣、后继、归还或退出依据。无单独更新时间，原生效、查询截至与修订分判 |

按交易对、原买入订单号及稳定键查。锁原周期和原买入的唯一位置。每笔已知正量最多建一个独立资产，不同买入各自处置。无到账不建空资产，[未清订单](TRADING.md#legacy-order)仍按请求、分配与[实际预占](#reservation)接手。沿[原责任](../modules/portfolio/LEGACY.md#late)将可信迟到量与费用记到准确原笔，未核清不卖、不归还、不作尾量退出。数量已核清后矛盾新增证据转异常。存原分配、经济根和必要来源值，不依赖旧行。[现行归属](#attribution)只计一次。无单正量仍存，零量有余责留必要对应，最后依赖解除才实删，不重开已清责任。

<a id="locks"></a>

## 19　同一事务、成员和等待

遵守[实际作用域全序](../03-DATABASE.md#locks)。先在锁外求全成员、所需依据、受影响后继及计算目标。仅取本次必要保护。每层按稳定完整键排序。同一运行的入口和直接写入共同使用相应资本头。公共币种在运行资本之前，独立遗留核当前真实对象，不锁已结束周期的活动位置。模拟不用实盘写门或公共资本。

**正式判断如何批读。** 在同一运行和[读取边界](../modules/portfolio/DECISION-INPUT.md#round)内组织下列查询。各组按实际键归并，再交付不可变结果。不能把买入、多个分配和多项费用直接展开后求和，避免同一笔资本、名额或成本被重复计算。

| 范围 | 批量核对 | 何时展开 |
| --- | --- | --- |
| `portfolio_capital` | 按 `scope` 核 `symbol`、资本修订、原本金、预算、容量、现金分类及适用权益前序。占用按本运行全体 `occupied` 买入键计 | 首次、资本或相关资源变化时读实际值。空集也核资本及成员变化，实盘另核公共资源与真实影响 |
| `portfolio_logical_buy` | 按 `scope` 固定实际成员，分批取 `buy_id,revision,lock_revision`，连同新增、迁出、已清和待核边界核齐。占用、持仓及首成历史分别定范围 | 新增、变版、缺失时取原笔首成与毛量额、覆盖、净余、双成本、锁、管理及初绑依据。按首成时点及买入键补统计范围，不能只查仍占名额的行 |
| `portfolio_buy_allocation` | 按所需买入键批核原分配身份、前序与修订，覆盖新增分配、实际承担变化和原空位。已证覆盖的未变部分不重读分配正文 | 动作、补齐或有疑点时沿 `allocation_id`、原根及真实后继查取得、卖出、尾量、逐费与权重。无序号的直接承担仍按原键核 |

批内按稳定业务键排序，分页不得跨版本。先按整笔核实分配的归属和完整覆盖，再按运行归并。资本头只负责所辖变化，不能覆盖逐笔差异。读取次数随所需范围和批量变化，不为每笔依次重读资本、成交及全部经济表。

| 动作 | 必须一起核实和改变 |
| --- | --- |
| 创建、接纳 | 核实际资格、控制、账户、交易依据及原操作后，锁对应资本及受影响资产。创建一次固定原授权、期初根与初始权益。实盘接纳时请求与资源预占同写，买入按本次可信权益核本金亏损后同时建立占用名额的整笔，卖出核指定目标及必要冻结，任一失败同次回滚 |
| 来源影响、应用及补齐 | 新影响先与来源归并同成同败。应用锁核实际承担者、原买入与实际分配、根、前序及后继，原分量、效果、资金、持仓、影响修订、日值、剩余责任和回执同次提交。实盘交易方稍后核原范围确认，模拟随成交同次签收，不在持锁时反向调用 |
| 尾量、估值、处置与清理 | 在相应早序保护下核真实成员、实效先后与未清责任。尾量核原分配和处置资格，估值核同一边界的实际资产、负担及价格，交接核截止前成绩与截止后唯一承担者。清理还核原使用方和新增引用 |

末端对实际需要的整笔买入、应用及分量、分配与效果、日值按统一次序和稳定键取得。整笔锁与到账先护原资格及控制，再核买入行、原分配和实际影响，与策略控制及交易影响同事务更新，不能从末端反取早序锁。新增、删除和迁移同次推进两端相应成员及影响版本，含原来为空的集合。等待后用新语句重读，核真实前序及依赖当前性。发现更早资源或缺成员则释放并重新准备。不得持写锁等网络、本人、文件或长计算。原事务[提交未知](../03-DATABASE.md#unknown)时先保护并核原结果，不重做全量。

<a id="cleanup"></a>

## 20　保留目的与清除边界

- **仍有使用者。** 通过原请求、根及分量、实际承担者、分配前序、效果与交付引用双向核对。各持有方在原作用失效且无在途依赖后释放自己所持引用。新增使用、改变接手方和清理都须核同一范围修订。身份、授权、已用量、必要后继及旧执行无法核清时不删相关依据。
- **实盘结束。** 先固定截止前成绩，后续由真实接手者承担。资本分类、容量、整笔持仓、两种成本、本金校验依据随原历史处理。公共资源、独立资产、原预占、真实负担和待解影响随现行责任走。需要跨期延续的原应用、分量、效果、回执和必要对应保一份，核可独立还原后才解除原明细依赖。不得复制整套历史到遗留。
- **两端独立。** 清明细保原周期摘要和日值，彻底删除再清该周期成绩。遗留未清不靠原周期行存活。遗留自身处理完成且无真实依赖后可实删，不改旧成绩。原周期与遗留先删哪一端都不能跨删另一端，不留无用途空行、永久订单号或逐次清理档案。
- **其他用途。** 回测整任务和实时模拟整周期分别核停止、最后使用者及自身归属范围，连同可清的专属虚拟事实和引用处理。已可靠失败的回测或本人已明确放弃成绩并结束的模拟可按[虚拟历史规则](../03-DATABASE.md#lifetime)清理不完整专属账，必须证明永久封闭、准确分离及必要保留。按原运行及前序清专属实际效果、签收、分配、经济根、持仓、本金与成绩。每片实删和进度同成，保有最后用途的必要操作效果。父任务或周期已封删或消失时拒绝迟到入账、重建资本及 FINAL 查询，不级联其他运行、独立数据集、已另存策略、账户安全或共享限制。日常清理不替代[本人主动初始化](../03-DATABASE.md#reset)。
- **虚拟清理定位。** 同一裸号的回测子项和实时周期可以各有独立本金及结果。按完整用途、原运行、成交来源和经济根核分量、分配、双成本及回执，再核各自封闭与最后使用者。清其中一端不改另一端。

`inspectCapitalHistory` 按[完整范围](../modules/trading/CLEANUP.md#inspect)列精确键、前后继、使用者、修订和实际保留原因。`eraseCapitalHistory` 只在真实接手关系已证、等待后用新语句重读成员、修订、占用和全部依赖均与预览相符时，按强引用先子后父清已确认范围。删除不得主动迁属、释放占用或代办处置。`checkLastUse` 与晚到应用、实际归还、费项补齐、订单自动完成和同币竞争者核同一真实键。换成员或换承担者即使同数同额也拒绝旧确认。仍在用的共享项保留并说明，最后真实依赖解除时清无用依据。任何应留分量无法续办或两图效果不符均回滚。

<a id="verify"></a>

## 21　数据验收

| 输入或故障点 | 必须验证的实际结果 |
| --- | --- |
| 同账户两个交易对同时首次占用 USDT，两个运行又使用同一 BNB | 各币只有一个公共保护头。首方提交后另一方重核实际余量，不能把共享额度各算一份 |
| 原请求重放、换操作号、客户号同表撞号、争最后一个名额 | 同一买入请求仅一份资源预占、一个占用中的整笔。按原请求核两方买入键一致。失败方不残留新增效果。卖出与撤单不占新买入名额 |
| 转为已用 200，余 800 后释放，再接收原回执 | 实耗仍为 200，释放只发生一次，原锁定已反映部分不重复扣。交接只迁现承担者 |
| 来源缺页且根不明，应用时插入新费用 | 旧资格失效。成员改变重新准备。可独立的已知量可查，待核量未获授权 |
| 空集后首次占用，或 20 笔中等量换入一笔，原笔两项分配且费用同额换承担 | 核全体买入键、资本与分配修订，旧集合失效。按原承担分别核净余及双成本，名额只算一次，不能只比总额或条数 |
| 同一成交三路到达，随后同一已证费用从 3 改报 4 | 一个根，保 3 与争议，不新增扣款，不重分已用结果。丢确认只补确认。另测新增独立费项按原分配签收一次 |
| 部分成交后新到账与锁、追踪、卖出接纳竞争 | 同笔取得分配各自防重，影响净量的实扣或资金应用未核清时，`final_net_qty` 为空，不能追踪或卖出。核清后只初绑一次，旧修订无效。矛盾新量不自动加仓 |
| 迟到独立费项改变负担，未交出请求仍持旧版本，另有已冻结成绩 | 按实际承担者记一次，旧依据失效。另测同费改报，保原值与冲突。已冻结成绩均不改 |
| 在必要分量写入后分别模拟回滚、断电及提交未知 | 不能可靠读到半套相依效果。先核原事务和准确根、原键、分量实际前序，再按未解范围接续 |
| 两端分别先清、并发出现新引用、同币新周期、不同用途同裸号 | 保原使用者、必要目标值和当前归属。清理不越域，最后真实责任消失后不留无用副本 |

工程验证须覆盖真实 PostgreSQL 并发和约束、可表示上界、实际索引和锁范围、原分配及补齐成本、断电、恢复、清理和跨模块回执。参见[共同验证](../04-DEVELOPMENT.md#cases)与[实盘启用条件](../04-DEVELOPMENT.md#real-gate)。
- 整笔锁与到账、交出、解锁并发，核原买入、全部分配、关断及锁中到账。相同目标无变化不改峰值，事务回滚无局部失效，旧操作迟到不翻转现锁。回测不能写入锁或本人确认。

- 空闲重现核修订前进。创建、首启、进入、自动交接逐次核状态与原操作约束，未启动直接结束无日值。任一最终写入失败不能孤立释放资格。
- 交还前核真实权益，日值完整时与唯一摘要相等。清明细后两图和冻结成绩可独立读，查询不依赖当前账户余额。整删不影响其他周期及独立资产。
- 同笔多次成交仅一个买入键，多条分配各自防重。同币另一笔独立。并发移交同一原周期和原买入仅得一个遗留资产。已占用或数量待核不能再处置。归还与实费、迟到到账竞争核真实先后，不据旧确认转走新增量。
- 归并先登记 OPEN，交付已确认而实扣 BNB 尚缺历史价，另测仅余未反映负担。两路都须发现，不重复扣原币。补价沿原根，迁属不改变已用值。
- 同额换成员、先清明细再整删、两端先后清理、只缺单号、缺请求号及请求映射失证分别核实。允许单号待补，缺请求号不得建遗留资产，失证保护原责任。不得凭过时预览处置新成员，也不能从空行推断已完成。
