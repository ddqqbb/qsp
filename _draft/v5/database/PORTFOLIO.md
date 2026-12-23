# Portfolio｜资金、持仓、经济应用和风险数据

[归属](#ownership) · [公共资本](#public) · [运行资本](#capital) · [原币归属](#asset) · [预占](#reservation) · [负担](#liability) · [影响](#pending) · [经济根](#application) · [回执](#receipt) · [买入](#buy) · [份额](#share) · [净值](#nav) · [风险](#risk) · [操作](#operation) · [日结果](#daily) · [活动资格](#real-head) · [周期](#real-cycle) · [冻结](#snapshot) · [遗留](#legacy-asset) · [锁序](#locks) · [清理](#cleanup) · [验收](#verify)

<a id="ownership"></a>

## 1　数据归属和字段通则

Portfolio 独写本卷各表。Account 证明真实账户和实际余额，Trading 证明请求、委托、成交和原费用，Strategy 证明管理经过和判断。外层组织方通过[公开方法](../02-SYSTEM.md#calls)传入相应依据及版本，在约定的同一事务内核对。不能跨模块读写私表。查询和预览不建占位记录。

| 从哪里开始查 | 真实关系 |
| --- | --- |
| [账户与币种](../modules/portfolio/README.md#public) | 公共资本保护头 → 实际归属及承担者 → 仍在保护的预占、负担和未决影响。同一实际资源可有多个观察，只计一份 |
| [运行与请求](../modules/portfolio/CAPITAL.md#reserve) | 原运行资本 → [整笔买入的名额](#buy)及其份额。实盘原请求 → 唯一预占 → 资源分量。独立交接变更承担者，不重建请求 |
| [事实及修订](../modules/portfolio/ECONOMICS.md#apply) | 原来源 → 待处理影响 → 经济根及分量。每次交付有消费回执和实际效果。多条来源可指向一根 |
| [取得与消耗](../modules/portfolio/POSITION.md#allocation) | 原成交及分量 ↔ 原分配 ↔ 实际份额。原币量、现金成本和经济成本各自守恒，按真实前序核后继 |
| [风险与收益](../modules/portfolio/RISK.md#nav) | 运行 → 净值观察、当前可信头及独立风险。实盘按原业务日保存已实现日值，另核结束截止 |

**字段记法**　按[共同结构](../03-DATABASE.md#schema)、[无损表示](../03-DATABASE.md#values)和[时间](../03-DATABASE.md#time)实施。字段组按列展开，未标 `?` 必填。可选值只在列明不适用、尚未发生或有对应缺证原因时为空。未知不是数值零，实际异常值和正常可执行量分开保留。

- `id` 为 UUID。`key` 为有界规范 TEXT 或表中明确列出的非空复合键，外部编号原串无损。枚举为限定值 TEXT，`flag` 为 BOOLEAN。`rev` 为从 1 起的正 BIGINT，`count` 为非负 BIGINT。版本只在对应事实变化时受检推进，溢出不回绕。`us` 为 UTC Unix 微秒 BIGINT。业务先后另保时钟、原精度和不确定区间。
- `amount` 为无损十进制 NUMERIC，保实际币种及原精度。`ratio` 为两列整数值 NUMERIC，按 `ExactRatio` 保存，正分母、互质、零为 0/1。未知时两列一同空。可分摊或可派生为分数的金额、数量和比例均用 `ratio`。币种或单位属分量身份。价格单位为 USDT/基础币。禁止用浮点、显示值或舍入余数驱动资格。
- `scope` 展开为 `purpose, business_run_id`，分别限定 `REAL / SHADOW / BACKTEST` 和准确 id。`symbol` 与所属运行一致。实盘 `domain` 为交易所、环境、UID 命名域和稳定账户，按不可改账户引用还原。模拟域为本用途及原运行，不含真实账户。`holder` 展开为归属种类及其稳定身份，公共用原真实账户，运行用准确 scope，遗留用独立受管对象。原来源值与现处置者分开。
- `basis` 为有版本且限定字段的有界 JSONB，含 `formatVersion`、所列实际成员或不可变引用、适用修订、时点、覆盖和缺项。先拒重复键，精确数值用字符串。不能仅指向会覆盖的最新值，不能把检索键、前序和关系塞入任意 JSON。大集合按本卷真实子项取，不复制整页快照。
- 同模块同寿命用外键及必要复合约束。跨寿命核可靠来源值、原效果和存续证据，不用依赖已删对象的外键。每个条件唯一域均需约束必填、互斥及非空，首次写入以稳定父行或唯一键裁决。下列查找方向复用已覆盖的主键或唯一索引。

<a id="public"></a>

## 2　portfolio_public_capital　公共资源保护头

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `account_id, asset` | id、key | 联合主键。真实账户中每币一个稳定位置。所有交易对共用同一 USDT 和同一 BNB 保护范围 |
| `member_revision, impact_revision, revision` | rev | 分别覆盖归属成员增删、未清影响改变和本币可用资格变化。不得只比较既有行的最大修订 |
| `basis, updated_at_us` | basis、us | 保护范围、来源及最近实际改变依据。余额及锁定量的权威截面仍归 [Account](ACCOUNT.md#balance) |

首次使用时在原写事务内按账户和币种有序建立。涉及共享资源的归属、负担、预占和未清影响同次推进相应头。只发生 Account 截面变化时另核来源修订。读空不能跳过首次竞争，普通历史删除不重置修订。不存第二份钱包或逐策略 BNB 配额。

<a id="capital"></a>

## 3　portfolio_capital　运行本金和现金分类

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `scope, symbol, account_id?` | scope、key、id? | scope 主键。仅实盘必有真实账户。按真实账户和交易对反查所有仍有责任的周期 |
| `initial_usdt, buy_budget, capacity, drawdown_pct` | amount、amount、count、amount | 仅在实盘[实际创建](../modules/portfolio/CAPITAL.md#initial)或[虚拟初始化](../modules/portfolio/SIMULATION.md#initialize)写入。X ≥ B > 0，容量正，阈值为 (0,100] 人类百分数。风险状态核同一配置 |
| `principal_cash, retained_profit, unclassified_cash, classification_basis` | ratio、ratio、ratio、basis | USDT。本金现金、已证留存和待分类独立，实际异常差额及尚未分配范围单列。不能将待分类当本金 |
| `initial_application_id, last_effect_id?, member_revision, impact_revision, revision` | id、id?、rev | 唯一期初根，适用时的最近真实效果及所属成员、影响、资本版本。效果引用不代替全部前序 |

已用名额只统计该运行[逻辑买入](#buy)中 `occupied=true` 的行，可周转数按[资本规则](../modules/portfolio/CAPITAL.md#available)派生。已划归资产仍须与同一边界的实际归属对齐。运行设置不可原地变更。历史清理前核无当前义务和未迁出的依据。

### 虚拟运行专用字段

只适用 BACKTEST 和 SHADOW，实盘以下字段全空。模拟 `account_id` 必空。原运行有且仅有一个 [INITIAL_BASELINE](#application)，不建立实际账户对应关系，不进入实盘日值、冻结与遗留表。

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `virtual_init_key,model_ref,grant_basis` | key、key、basis | 本用途及运行内原初始化唯一。回测绑定槽授予和子项，实时模拟绑定创建与本币资格。保持原模型版本和初始回执。与运行方固定比例按原人类百分数精确换算核对 |
| `virtual_result_id?,virtual_cutoff_us?,virtual_close_kind?` | id?、us?、TEXT? | 原运行一次可靠封闭才有结果标识及类型。截止按已证时刻，失败或异常缺失须保范围和原因。未初始化不建本行 |
| `virtual_result?,virtual_coverage?,virtual_closure?` | basis?、basis?、basis? | 与结果标识同有。固定[经济结果](../modules/portfolio/SIMULATION.md#result)、有据原成员和修订、缺口、估值依赖、未决及旧写永久停止依据。精确分量用规范分数，大集合引用本运行不再变化的实际子项 |

`sealBacktestCapital` 或 `sealShadowCapital` 只在所属运行方的唯一终结事务内填一次，结果身份有值唯一。核[模拟成交根](#application)、原动作、逻辑笔、份额、双成本、尾量、风险及使用者。不能把未证费用或回执补零。大集合按原范围稳定反查，保固定时点的数据，不依赖可覆盖的当前头。

<a id="asset"></a>

## 4　portfolio_asset_ownership　原币归属

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `ownership_id, domain, asset, holder, component_key` | id、domain、key、holder、key | 主键 `ownership_id`，后四组联合唯一。分量键指原授权、取得、结算或独立责任。按承担者和实际币种反查 |
| `quantity?, unit_basis, source_key, predecessor?, revision` | ratio?、basis、key、rev?、rev | 受管原币量、精度及覆盖、准确应用或归属原键、已证旧版本。缺量需影响保护，首次无前序 |

与资本分类、受管份额及独立遗留数量对同一分量只归一次。公共未分配为[实际与受管量之差](../modules/portfolio/README.md#public)，不得存成另一份可同时花用的资产。公共承担的专属保护必须有真实来源。交接同次更新持有人及保护头，原归还效果保留至最后依赖。不得按同币新运行重新认领。

<a id="reservation"></a>

## 5　portfolio_reservation　实盘原请求预占

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `reservation_id, request_domain, request_id` | id、key、id | 主键 `reservation_id`，原请求域及稳定请求 ID 唯一。核原授权和用途，不以客户号唯一 |
| `symbol, side, original_holder, current_holder, authority` | key、TEXT、holder、holder、basis | `BUY / SELL`。以[请求](TRADING.md#request)的唯一目标核整笔预算、选中份额或指定遗留资产。保当时的资金依据、适用策略与现处置范围，不另授交易权 |
| `state, opened_at_us, closure?, revision` | TEXT、us、basis?、rev | `OPEN / PARTIAL / CLOSED`。只有未用和已用均有证、无本预占剩余义务才可关闭，保存关闭依据 |

按现承担对象、状态及请求定位。外层[接纳](../modules/portfolio/CAPITAL.md#reserve)内建一次，取消和交接均不重建。修订导致重开须有真实原责任，先保护后重算。预占关闭不表示相关订单、容量或全部费用均已核清。

<a id="component"></a>

## 6　portfolio_reservation_component　占用、消耗与保护

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `reservation_id, kind, object_key, unit, part_key` | id、TEXT、key、key、key | 联合主键，引用原预占。种类限 `BUDGET / SELL_QUANTITY / FEE`，分别对应预算、卖出数量、费用。核实际资产、对象和分量。不为公共 BNB 建逐单硬预占。无适用项不建行 |
| `original, consumed, released, remaining` | ratio | 正常原量为正，其余非负，[四量守恒](../modules/portfolio/CAPITAL.md#settle)，按各自资产与单位核实 |
| `evidence, effect_key?, revision` | basis、key?、rev | 对应原归属、实际重合、消费、确定释放及未解依据。只在对应效果存在时指向原效果 |

按实际对象、单位及未清分量查。可证未用的预算独立释放。名额只由[整笔买入](#buy)按实际余责决定。已证超额仍保实际消耗，超出原量部分单列负担和缺口，不把原量扩大。实际持仓、锁定和预占按可证重合只保护一次。

<a id="liability"></a>

## 7　portfolio_liability　实际负担

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `liability_id, domain, origin_key, component_key, asset` | id、domain、key、key、key | 主键 `liability_id`，后四组联合唯一。原费项或真实负担来源、稳定分量及实际币种。转交不换键 |
| `holder, quantity?, reflected?, overlap?, basis, revision` | holder、ratio?、ratio?、ratio?、basis、rev | 当前承担者、原币负担、已反映量、剩余中已由其他保护覆盖的量。证据分别列实际截面、对应分量、数量范围、修订及未证原因 |

按承担者、币种和未清来源查。普通正负担中两类扣除相互不重叠且合计不超原量。带符号修订按原事实处理。余额、归属和净值的反映范围分别核实，不能拿一处已反映推断全部已反映。预计费额和实际负担分开。清理须不再影响任何现行资源及后继核算。

<a id="pending"></a>

## 8　portfolio_pending_impact　未解影响

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `impact_id, source_key, source_revision, affected_key` | id、key、key、key | 主键 `impact_id`，后三列联合唯一。原事实及修订、实际或可能影响范围。未定位按可证明的上层范围占位 |
| `application_id?, holder?, state, evidence, accepted_by?, revision` | id?、holder?、TEXT、basis、key?、rev | 根或承担者未明可以缺。`OPEN / PARTIAL / RESOLVED`。原依据、冲突、已接和仍未清范围。已承接必有实际接收方和可靠依据 |

按受影响资源与未清状态、原来源和已定位根查。[影响登记](../modules/portfolio/ECONOMICS.md#pending)与相应版本同外层提交。范围缩小时先保证剩余责任仍在。发送方确认、显示已结束和本项已解各自判断。未解不随原周期删除。

<a id="application"></a>

## 9　portfolio_application　唯一经济根

`application_id id` 主键。`kind TEXT` 仅限下列组合。`symbol key` 必填。每行仅填写对应域的定位列。真实成交的原订单、请求、原运行用 `origin_basis basis` 另核，不能加入真实唯一键。`current_holder holder`、`applied_basis basis`、`revision rev` 记录实际承担、已证前序与适用版本。根未能定位或承担归属仍不明时先保[未解影响](#pending)。

| kind | 必填且在该类唯一 | 互斥与用途 |
| --- | --- | --- |
| `REAL_FILL` | `account_id id, symbol, trade_id key` | 不填模拟或初始根定位列。交易对与 tradeId 同根指向不同真实订单时隔离，换钥或迁出不重建 |
| `SIM_FILL` | `scope, symbol, trade_key key` | 只用于虚拟运行，完整引用[同域成交](TRADING.md#fill)的原动作键，不能填真实账户或 tradeId，不能换价重算 |
| `INITIAL_BASELINE` | `scope` | 三种运行均可。成交定位字段全空，期初授权、权益、配置和身份同次固定 |

按现承担者和原来源查。保留足以判定前序和已用目标的实际根。预占、归还、确认、尾量及更正均不新增根。原作用域消失不改变真实成交唯一域。

<a id="value"></a>

## 10　portfolio_application_component　目标与实际已用值

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `component_id, application_id, meaning, unit, allocation_key, bearer_key` | id、id、key、key、key、key | 主键 `component_id`，其余联合唯一。引用原根，按原币量、现金、负担、两种成本、回收、收益等真实含义区分。未分配的整根项明确用原根级键，不能空值绕开唯一 |
| `target?, applied?, predecessor?, source_basis, revision` | ratio?、ratio?、rev?、basis、rev | 目标可待证。已用未知与已证从未使用区分。保最后可信值、目标来源、原分配、估价、覆盖、原应用前序和缺项。正常首次无前序 |

按承担身份、原分配和单位反查。稳定承担身份与当前处置者分开。按[原目标差额](../modules/portfolio/ECONOMICS.md#apply)更新，不能以新交付覆盖旧有已用量。相同金额的两笔费项仍按各自原键区分。修订更换单位或承担范围时分别核原项调整和新项依据。

<a id="receipt"></a>

## 11　portfolio_economic_receipt　交付接收与消费

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `receipt_id, delivery_key, consumer_key, dependency_key` | id、key、key、key | 主键 `receipt_id`，后三列唯一。按原交付域及原键、真实消费对象和准确依赖组合查回。多根交付按根或明确子范围分别辨识。模拟 delivery_key 直接取本域成交来源键 |
| `application_id, input_basis, resolution, received_at_us, revision` | id、basis、basis、us、rev | 对应经济根。完整输入及前序、已接收、已用、仍待核范围、接手对象和原效果依据。期初用原初始化身份。无根待办仅登记影响 |

按根及尚待处理范围反查。相同交付重读原结果，确认丢失可单独接续确认。新的依赖组合仍核原根已用值。无差额也可有可靠回执。不能合并相似输入或因上游已见回执就删除承担防重及后继处理的证据。

<a id="effect"></a>

## 12　portfolio_application_effect　实际效果及后继

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `effect_id, receipt_id, effect_key, component_id` | id、id、key、id | 主键 `effect_id`。回执及效果子键联合唯一。查同一经济根的准确分量。分量与实际新版本另限唯一，不能由另一次交付重复落同一效果 |
| `before_revision?, after_revision, delta, holder, business_at_us?, recorded_at_us` | rev?、rev、ratio、holder、us?、us | 首次无旧修订。保实际差额、承担者、原业务时点及可靠登记时间。原时点未证时不归入猜测日期 |
| `predecessor_id?, effect_basis, exit_key?` | id?、basis、key? | 真实前驱、目标、原单位、费用及必要后继依据。仅非成交退出带稳定退出键，按原取得或分配、承担对象及原退出责任限定 |

按分量及前序、原退出键、承担者及业务时间加稳定 ID 查。非成交退出同一原分量只允许一次首效果，更正沿同一效果链记差。多个分量共用同一退出依据。当前周期历史删除不使仍有责任的退出、归还或后继失去判别依据。

<a id="buy"></a>

## 13　portfolio_logical_buy　整笔买入

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `buy_id, scope, request_id?, sim_trade_key?, accepted_at_us` | id、scope、id?、key?、us | 主键 `buy_id`。实盘按运行及请求唯一，接纳时 `buy_id` 必须与原请求的 `logical_buy_id` 相同，核同一运行、交易对、账户及预占。模拟按运行及买入动作唯一，成交时建，取原成交业务时点。两键按域二选一并分别条件唯一 |
| `budget, strategy_basis, first_fill_at_us?, fill_basis` | amount、basis、us?、basis | 冻结预算 B、原应用或回测输入、最早有证成交及毛量价依据。无首成与先后未明分别标识 |
| `occupied, capacity_basis, manual_lock?, lock_revision?, member_revision, revision` | flag、basis、flag?、rev?、rev、rev | `occupied` 是本笔是否占用名额的唯一标志。`capacity_basis` 保所据修订、未清原因及释放或恢复依据。实盘和实时模拟有整笔锁与修订，回测两者都空。成员变化推进整笔版本 |
| `lock_boundary?, management_basis` | basis?、basis | 有整笔控制的用途记录最近实际锁定代次、原操作、完整作用范围、成员与影响修订，以及最新解锁边界。未锁过或回测无锁边界。管理依据记录真实到账、历史追踪及卖出经历的原引用，不能用当前未激活替代 |

按运行和接纳时间、首成交时间加稳定 ID 查历史。按 `scope` 查仍占用的买入，核[容量](../modules/portfolio/CAPITAL.md#capacity)时在同一运行资本保护下重读完整集合。实盘接纳、模拟直接买入成交时置真。新增到账、分份及单份退出只更新原笔责任，整笔核清才置假。更正或迟到事实仍归本运行时按原键重核，必要时恢复占用。占用变化与所据事实、整笔和资本修订一并提交。回测按段内前序推进，随段提交。

在途订单从真实请求关系核，不能以未首成等价于未接纳。卖清后仍要保留实际统计窗口和更正所需依据。

[整笔人工锁](../modules/portfolio/POSITION.md#lock)与锁中到账共用 `buy_id`、成员头和预期修订。首次取得受管对象即有合法初值，实盘和实时模拟默认未锁。实变推进锁和整笔修订，不抹关断史。实际成员、管理、订单或冻结影响变化须能使旧预览失效。后到份额按同一头核原绑定和实际锁，不另存可独立切换的份额锁。按原运行、原买入及当前成员查，锁定不转移归属。

<a id="share"></a>

## 14　portfolio_share　受管份额

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `share_id, buy_id, creation_key, created_at_us` | id、id、key、us | 主键 `share_id`。买入及创建分配键唯一。首次可信正到账才建。可先确定两端身份后同事务核实际创建分配 |
| `remaining_qty?, cash_cost?, economic_cost?, acquisition_basis` | ratio?、ratio?、ratio?、basis | 基础币、USDT、USDT。保原取得、毛量加权输入及完整性。异常超耗保差额，不伪造可卖净量。未知经济成本不覆盖已证现金成本 |
| `managed, management_basis, binding_basis?, member_revision, revision` | flag、basis、basis?、rev、rev | 当前归属、曾否追踪或接纳卖出和相应先后、首次绑定是否有证。未初绑保缺项。真实追踪和止损状态归 Strategy |

按整笔和当前受管状态、创建时点及 ID 查。[追加或新份](../modules/portfolio/POSITION.md#allocation)按原经历裁决，禁止从当前跟踪状态反推从未管理。整笔人工锁关联新到账，无逐份重复锁。原仓清零不立即删除核后继所需依据。

<a id="allocation"></a>

## 15　portfolio_share_allocation　取得与退出分配

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `allocation_id, application_id, allocation_key, share_id, kind` | id、id、key、id、TEXT | 主键 `allocation_id`，原根及稳定分配子键唯一。子键含真实成员及角色。`ACQUIRE / SELL / TAIL`，尾量用原取得依据。更正沿原分配 |
| `gross_qty?, gross_quote?, net_delta?, cash_delta?, economic_delta?` | ratio? | 实际毛量、计价额、受管净变动和两种成本变动。非成交退出无成交毛量及计价额。正负方向按原事实，未知逐项标明 |
| `weight?, original_order, predecessor_id?, fee_basis, source_basis, revision` | ratio?、count、id?、basis、basis、rev | 分摊时必有原非负权重和原序。前序首项可空。含逐费原分量、最小单位、实际承担量、真实先后、适用法则、价格修订及缺项 |

按份额及前序、原根和原分配双向查。原序只裁决[同余分配](../modules/portfolio/ECONOMICS.md#correction)等合法顺序，不替代未知成交先后。费项的目标和已用值由[经济分量](#value)持有。改变原分配须能循前序还原每笔后继，不能只留当前余仓平均成本。

<a id="nav"></a>

## 16　portfolio_nav_state　可信净值头

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `scope, initial_application_id, initial_equity` | scope、id、ratio | scope 主键，原期初根唯一，固定 E0 > 0 USDT |
| `equity, unit_nav, high_water, drawdown, max_drawdown` | ratio | 同一最近完整可靠观察的 E、v、高点、当前与最大回撤。高点至少 1，回撤非负且可超过 1。首次 v 与高点为 1，两项回撤为 0 |
| `reliable_observation_id, latest_observation_id, coverage, revision` | id、id、basis、rev | 最近完整可信、最近已记录观察及各项缺证和当前性。两者可不同。首锚与创建同次生效 |

按原运行核当前头。缺证时另取已证分量，不以最后可信头代表当前。更正导致旧值失去可信性时退回仍有证的前序，并保原事实与影响。启动、换钥、暂停和解除回撤不得建立另一初值。

<a id="observation"></a>

## 17　portfolio_nav_observation　必要观察与真实次序

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `observation_id, scope, trigger_kind, trigger_key` | id、scope、TEXT、key | 主键 `observation_id`，唯一 `(scope,trigger_kind,trigger_key)`。按下表限定用途和原触发，不能用可变输入、时间戳或价格替代原键 |
| `business_at_us, known_through_us, predecessor_id?, input_basis` | us、us、id?、basis | 原边界、可知截止、可信前序及 Q、M、p、L 各分量和来源修订。首次无前序。先后未明时保候选关系和缺口，不擅自串联 |
| `original_result, effective_result, correction_basis?, revision` | basis、basis、basis?、rev | 原可知结论和当前有证投影，含精确权益、净值、高点、两项回撤及缺项。仅实际更正有更正依据，保真实修订与必要前态 |

| 触发种类 | `trigger_key` 的构成 | 用途与边界 |
| --- | --- | --- |
| `INITIAL` | 本运行原初始经济根的身份 | 原运行建立初值一次。首次启动、恢复均不重开 |
| `PLAN` | 原评估计划修订与原计划位置 | 仅实际成立的计划观察。位置取原计划点，不取本次唤醒时刻 |
| `ECONOMIC` | 原经济效果引用及实际生效分量身份 | 按真实变化定位。一次共同生效的分量按该组原效果核，不按投递次数拆分 |
| `PRE_DISPATCH` | 原发单 `(NEW,requestId)` 与该次必要风险检查的原业务位置 | 仅 REAL 原运行[发单前](../modules/trading/DISPATCH.md#claim)。同一请求仅一个检查位置时直接由原发单键确定。不同必要位置须能由原业务依据区分，重读、换调用、重启或重试不另编号 |
| `REAL_CUTOFF` | `entryOperationRef`，即原 `(REAL_LIFECYCLE,operationId)`，核 `ENTER_END` 与原周期 | 仅已启动 REAL 在[自动交接](../modules/portfolio/RESULTS.md#freeze)实际成立的唯一截止。进入时不写，重启不换键，发单检查与遗留接手均不能代替 |
| `VIRTUAL_CUTOFF` | 原虚拟运行的合法截止依据，含原终结位置 | 仅有合法截止观察的回测子运行或实时模拟周期。失败及未启动不补造 |

同键同内容只取原结果，不能因后来价格不同覆盖原输入。原内容冲突先保留差异并限制依赖结论，可靠更正沿原观察修订，不作新触发。不同原键即使同刻、同价也保留各自依据。两类实盘观察均不因查询、撤单、独立遗留处置或虚拟运行而建立。虚拟运行的必要风险复核沿[原运行规则](../modules/portfolio/SIMULATION.md#result)核对应的实际触发，不把复读记为计划。回测逐点在内存核高点和回撤，按段保必要风险变化、可信头及结果依据，不要求逐轮存行。

按运行、原时间及稳定 ID 查，沿前序和实际影响引用核[更正](../modules/portfolio/RISK.md#history)。排序键不裁决真实先后。相同值可共用有证引用，原观察及其价格依据不能丢。无逐行情档案，冻结后按真实用途清理。

<a id="risk"></a>

## 18　portfolio_risk_state　独立风险原因

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `scope, reason_key, restricted, revision` | scope、key、flag、rev | 运行与准确原因联合主键。回撤、非正权益和必要失证按各自范围独立处理。外部禁发与开关仍由各自持有方控制 |
| `threshold_pct?, trigger_id?, triggered_at_us?, observation_id?, reason_basis` | amount?、id?、us?、id?、basis | 仅回撤有阈值，核原资本配置。已触发有真实身份、实际时点及相应依据。依赖观察时必须指向本运行观察。保真实未决及限制范围 |
| `recovery_operation_id?, recovered_at_us?` | id?、us? | 仅本人可靠解除该次回撤后同有。原触发和解除经过随观察及原操作保留。新触发不沿用旧恢复字段 |

按运行及受限原因、原触发查。每次锁存用新触发身份，未解除期间重复超线不重建。恢复时按[原次及当前资格](../modules/portfolio/RISK.md#recovery)比较，不能依赖单个允许交易布尔值。

<a id="operation"></a>

## 19　portfolio_operation　本人操作与实际参与结果

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `participation_id, operation_domain, operation_id, part_key` | id、key、id、key | 主键 `participation_id`，原操作域、原操作号、实际参与键联合唯一。本人直接恢复在本模块原域用唯一主项，外层动作按实际对象和作用区分 |
| `action, target_key, request_basis, before_revision?, after_revision?` | key、key、basis、rev?、rev? | 真实动作、原目标、规范输入和适用确认、必要前序与影响。新建无旧版本，未生效无新版本。同一原键的目标和规范命令不可更换 |
| `status, result_known, result_basis, recorded_at_us, revision` | TEXT、flag、basis、us、rev | [共同五态](../02-SYSTEM.md#operation)及对应已知性。本次实际分量、前后触发、待核范围、原回执及修订。无业务效果的预览不建行 |

按原域、原操作及实际目标反查。参与结果与总结果分开。整笔锁在本人原操作域只设一个总结果，固定原目标、明确锁值、版本、预览范围和确认。核策略、实际交易保护与全部成员效果同成同败，重复读取不重置阶段。回撤恢复只准一个主项，另按原运行及准确触发限制成功解除一次。原结果未知先查实际前序和效果，不能换号解除。可靠结果跟随原责任和查证需要，非永久档案。

创建、首启按原域和周期定位。进入与交接在同一原操作下以不同阶段标识参与键。独立订单自动核清按责任、成立修订及实际分量定位，不造本人命令。归还或尾量核原币来源、对应修订、前后归属及唯一效果。清理按模式和实际范围保必要结果。由 [Trading 原操作](TRADING.md#operation) 组织时只保本方具有核实用途的分量，回执不能替代实际余额、原消费或转属。

<a id="daily"></a>

## 20　portfolio_daily_result　实盘已实现日值

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `cycle_id, business_day` | id、DATE | 实盘原周期和上海业务日联合主键。按同一周期日期范围查。不得为未启动周期、模拟或回测在此造每日成绩 |
| `trading_net?, non_trade_exit?, coverage, revision` | ratio?、ratio?、basis、rev | USDT。两项分别记录已证金额、缺项及截至范围。确为零须有依据。发生过而缺值不得与无发生日混同 |
| `boundary_key?, frozen_at_us?` | key?、us? | 仅在适用可靠冻结时同有，必须与该周期摘要同一截止，不因后来的资产交接更新 |

按[业务日和两图](../modules/portfolio/ECONOMICS.md#results)只修实际受影响日期。稀疏存储必须能由存续的周期或冻结覆盖证据区分已证空日和缺日。完整时两项合计之和等于同次冻结的已实现总额。累计线与对比柱按需取得。明细清理不删日值，彻底删除才连同本周期成绩清除。

`cycle_id` 对应下列 `business_run_id`。唯一截止对该周期全部日值生效。用原周期与冻结摘要的截止和覆盖核冻结，不需要逐日填充可选边界字段或持门全扫。任何日值写入均核原周期未冻结及其实际版本。读[两图](../modules/portfolio/RESULTS.md#daily)须校验前缀证据与分量完整性。

<a id="real-head"></a>

## 21　portfolio_real_active_head　同账户同交易对资格

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `account_id, symbol` | id、TEXT | 联合主键。账户引用确定稳定 domain，核同一环境及规范交易对。只用于实盘 |
| `active_cycle_id?, admission_revision` | id?、rev | 有值唯一，须为同账户同币唯一未结束周期。空值须有可靠空闲依据。每次占用及释放受检推进，不随暂停、停用、首启或进入结束改成空闲 |
| `owner_evidence, changed_at_us, impact_ref?` | basis、us、key? | 当前资格及必要封闭依据、实际生效时点、适用影响。不能靠删除旧历史改写当前拥有者 |

[争用规则](../modules/portfolio/LIFECYCLE.md#admission)同时核本头和未结束成员。首次已证无历史位置才原子争空位。应有而丢失先保待核。按账户和交易对、非空活动键双向核。原释放后空闲头只留当前必要资格和修订，不携旧业务档案。两窗见 8，创建后 9，结束后 10，旧历史已删仍拒绝 8。

<a id="real-cycle"></a>

## 22　portfolio_real_cycle　周期身份与生效次序

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `business_run_id, account_id, symbol, base_asset` | id、id、TEXT、TEXT | 主键为实盘运行 ID，账户、交易对、基础币固定。与活动资格核同域。账户与交易对下未结束成员条件唯一 |
| `lifecycle, lifecycle_revision, admission_at_create` | TEXT、rev、rev | 状态见下。记录创建取得的资格修订。暂停、方向与恢复不另建周期 |
| `create_operation_ref, created_at_us` | key、us | 唯一原创建、真实创建时点。本金转属、初始权益、应用与原资格一并成立 |
| `start_operation_ref?, first_started_at_us?, plan_ref?` | key?、us?、key? | 仅已首启有操作和时点。计划据同一时刻成立，清理后只留必要首启原值 |
| `entry_operation_ref?, entered_at_us?, closure_basis?` | key?、us?、basis? | 已进入必有唯一进入、实际时点和原执行封闭依据。按结束中状态与原进入键查续办，直到实际交接 |
| `ended_at_us?, handover_basis?` | us?、basis? | 仅已结束同有。沿原进入操作核同一截止、报告、资格释放、订单和逐份去向，不跟踪现行处置来改写历史 |
| `initial_root_ref?, initial_application_ref?, detail_coverage` | key?、key?、basis | 创建时原初始经济根与应用必有。按存续用途查实际前序、可查类别、已清范围和缺证。解除详情依赖前先证结果独立可查 |

原操作引用包括准确操作域及身份。同阶段操作非空条件唯一，不借同一原键成立多次。`CREATED` 无首启、进入和最终。`STARTED` 有首启和计划，无进入及最终。`ENDING` 有进入无最终。`ENDED` 有进入、唯一交接及冻结。后两态允许从未首启，首启操作与时点同有同无。核创建 ≤ 进入 ≤ 截止及适用的创建 ≤ 首启 ≤ 进入，时点同值核真实次序。不能从提交未知的拟写入状态直接放行。

按 `(account_id,symbol,ended_at_us,business_run_id)` 支持同币历史和对比，按账户、截止和键取全部历史。活动期参数取资本、风险和应用真实头。清明细后不强引已删控制及资本行。整删移除外壳，不级联任何现行独立责任。

<a id="snapshot"></a>

## 23　portfolio_end_snapshot　交还前冻结成绩

[截止核算](../modules/portfolio/RESULTS.md#freeze)只写一份。按实盘周期主键关联同寿命原周期，核原进入键与周期一致，截止参与效果唯一。金额按 USDT，原币按列示单位，时长为非负微秒。

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `business_run_id, entry_operation_ref, account_id, symbol` | id、key、id、TEXT | 原周期、原进入操作、账户和交易对。按周期取详情，比较按周期索引连接，核同域同截止 |
| `created_at_us, first_started_at_us?, entered_at_us, ended_at_us, duration_us?` | us、us?、us、us、count? | 已启动时长等于截止减首启。未启动无时长、运行净值及收益成绩 |
| `initial_principal, buy_budget, capacity, initial_equity` | amount、amount、count、ratio | 原 X、B、N 和 E₀，按原初始依据，不能随清明细丢失 |
| `owned_usdt?, cash_principal?, retained_profit?, unclassified?` | amount?、ratio?、ratio?、ratio? | 含锁定的实际所属现金及其分类。真实可交回与未清保护由交接依据分列 |
| `remaining_buy_count?, remaining_quantity?, remaining_cash_cost?, remaining_economic_cost?` | count?、amount?、ratio?、ratio? | 有余量的逻辑买入去重，全部净余与两种余成本。尾量已退出部分不得再计 |
| `valuation_price?, market_value?, unrealized?, uncovered_liability?, equity?` | amount?、ratio?、ratio?、ratio?、ratio? | 截止合格价、市值、浮动、未反映负担和权益。缺证只限制相关列，负权益照实 |
| `nav?, high_nav?, nav_return?, drawdown?, max_drawdown?` | ratio? | 真实净值、高点、累计收益率、当次及最大回撤。比值不截断，不能用缺证刷新高点 |
| `realized_trade_net?, non_trade_exit?, realized_total?, bnb_quantity?, bnb_historical_value?` | ratio?、ratio?、ratio?、amount?、ratio? | 成交净额、非成交退出、合计、实际 BNB 和历史等值。覆盖分别证明，不能据已知小计伪造完整金额 |
| `open_buy_count?, open_sell_count?, unnumbered_count?` | count? | 未清真实买卖单与可能已发无号请求分开，按真实身份去重 |
| `performance_state, completeness, valuation_basis, outstanding_basis, day_coverage` | TEXT、basis、basis、basis、basis | 区分适用、部分、未知及未运行。分量的原值或可靠小计、覆盖、时点、精度、估值需要、缺口、未清订单及各币保护、日范围与缺项 |

完整值严格核市值、双成本、权益、净值及已实现等式。总值与逐日完整性独立。摘要不保存可回写的现状，也不靠已清明细或当前余额计算。仅清明细保留，整删同移除。

<a id="legacy-asset"></a>

## 24　portfolio_legacy_asset　独立遗留份额

| 字段 | 类型 | 用途 |
| --- | --- | --- |
| `legacy_asset_id, account_id, origin_cycle_id, asset` | id、id、id、TEXT | 首列为独立处置主键，稳定账户域、原实盘周期及对应基础币不可变 |
| `origin_buy_id, origin_share_id, buy_request_id, buy_order_id?` | id、id、id、key? | 前两项与 `account_id, origin_cycle_id` 非空联合唯一。核原整笔、原份、原买入请求与真实分配。已证交易所原买入订单号按账户和交易对定位，未取得时留缺，补号不换份或增行 |
| `symbol, original_end_key, ended_at_us` | TEXT、key、us | 原交易对、原进入键所指的交接身份和真实截止为来源值，无原周期、快照、策略或旧份额存活外键 |
| `applied_quantity?, quantity_knowledge, initial_asset_basis` | amount?、TEXT、basis | 实际已证净量、完整性与初始转属或首笔新到的依据。不含预计到账。缺口或带符号异常单列，不能按负量卖出或当作耗尽 |
| `responsibility_revision, updated_at_us, current_basis` | rev、us、basis | 实际承担版本、变化时点、必要原根、原应用前序、观察及归还或退出依据。已退出的新到账另核新成立依据，不复用旧处置权 |

按账户、交易对、原买入订单号和稳定键定位、分页。按 `(account_id,symbol,buy_order_id)` 反查原买入及各份，单号仅作查询依据，同笔多份及同币多笔并存。保存原分配、经济根和必要管理经历的实际值，不依赖原行。与[原币归属](#asset)同一分量只计一次。[订单](TRADING.md#legacy-order)通过原请求、分配和[实际预占](#component)核所占份额，无单余仓也独立存续。零量仍有余责保必要对应，无依赖时实删。迟到事实按[分份规则](../modules/portfolio/LEGACY.md#late)核原根和原分配，锁原买入的成员范围及目标空位，防止并发重复建份或套用已退出身份。

<a id="locks"></a>

## 25　同一事务、成员和等待

遵守[实际作用域全序](../03-DATABASE.md#locks)。先在锁外求全成员、所需依据、受影响后继及计算目标。仅取本次必要保护。每层按稳定完整键排序。同一运行的入口和直接写入共同使用相应资本头。公共币种在运行资本之前，独立遗留核当前真实对象，不锁已结束周期的活动位置。模拟不用实盘写门或公共资本。

| 动作 | 必须一起核实和改变 |
| --- | --- |
| 创建、接纳 | 核实际资格、控制、账户、交易依据及原操作后，锁对应资本及受影响资产。创建一次固定原授权、期初根与净值初值。实盘接纳时请求与资源预占同写，买入同时建立占用名额的整笔，卖出核指定目标及必要冻结，任一失败同次回滚 |
| 来源影响、应用及补正 | 新影响先与来源归并同成同败。应用锁核实际承担者、原买入与份额、根、前序及后继，原分量、效果、资金、持仓、风险、日值、剩余责任和回执同次提交。实盘交易方稍后核原范围确认，模拟随成交同次签收，不在持锁时反向调用 |
| 尾量、风险、处置与清理 | 在相应早序保护下核真实成员、实效先后与未清责任。尾量核原分配和处置资格，风险核原观察，交接核截止前成绩与截止后唯一承担者。清理还核原使用方和新增引用 |

末端对实际需要的买入、份额、应用及分量、分配与效果、观察及风险、日值按统一次序和稳定键取得。整笔锁与到账先护原资格及控制，再核买入头和实际成员，与策略控制及交易影响同事务更新，不能从末端反取早序锁。新增、删除和迁移同次推进两端相应成员及影响版本，含原来为空的集合。等待后用新语句重读，核真实前序及依赖当前性。发现更早资源或缺成员则释放并重新准备。不得持写锁等网络、本人、文件或长计算。原事务[提交未知](../03-DATABASE.md#unknown)时先保护并核原结果，不重做全量。

<a id="cleanup"></a>

## 26　保留目的与清除边界

- **仍有使用者。** 通过原请求、根及分量、实际承担者、分配前序、效果与交付引用双向核对。各持有方在原作用失效且无在途依赖后释放自己所持引用。新增使用、改变接手方和清理都须核同一范围修订。身份、授权、已用量、必要后继及旧执行无法核清时不删相关依据。
- **实盘结束。** 先固定截止前成绩，后续由真实接手者承担。资本分类、容量、买入、份额、两种成本、观察与风险明细随原历史处理。公共资源、独立资产、原预占、真实负担和待解影响随现行责任走。需要跨期延续的原应用、分量、效果、回执和必要对应保一份，核可独立还原后才解除原明细依赖。不得复制整套历史到遗留。
- **两端独立。** 清明细保原周期摘要和日值，彻底删除再清该周期成绩。遗留未清不靠原周期行存活。遗留自身处理完成且无真实依赖后可实删，不改旧成绩。原周期与遗留先删哪一端都不能跨删另一端，不留无用途空行、永久订单号或逐次清理档案。
- **其他用途。** 回测整任务和实时模拟整周期分别核停止、最后使用者及自身归属范围，连同可清的专属虚拟事实和引用处理。已可靠失败或异常结束者可按[虚拟历史规则](../03-DATABASE.md#lifetime)清理不完整专属账，必须证明永久封闭、准确分离及必要保留。不级联其他运行、独立数据集、已另存策略、账户安全或共享限制。日常清理不替代[本人主动初始化](../03-DATABASE.md#reset)。

`inspectCapitalHistory` 按[完整范围](../modules/trading/CLEANUP.md#inspect)列精确键、前后继、使用者、修订和实际保留原因。`eraseCapitalHistory` 在对应保护下先落实必要迁属，再按强引用先子后父删除已确认范围。`checkLastUse` 与晚到应用、实际归还、费用更正、订单自动完成和同币竞争者核同一真实键。任何应留分量无法续办或两图效果不符均回滚。

<a id="verify"></a>

## 27　数据验收

| 输入或故障点 | 必须验证的实际结果 |
| --- | --- |
| 同账户两个交易对同时首次占用 USDT，两个运行又使用同一 BNB | 各币只有一个公共保护头。首方提交后另一方重核实际余量，不能把共享额度各算一份 |
| 原请求重放、换操作号、客户号同表撞号、争最后一个名额 | 同一买入请求仅一份资源预占、一个占用中的整笔。按原请求核两方买入键一致。失败方不残留新增效果。卖出与撤单不占新买入名额 |
| 转为已用 200，余 800 后释放，再接收原回执 | 实耗仍为 200，释放只发生一次，原锁定已反映部分不重复扣。交接只迁现承担者 |
| 来源缺页且根不明，应用时插入新费用 | 旧资格失效。成员改变重新准备。可独立的已知量可查，待核量未获授权 |
| 同一成交三路到达，随后费用从 3 单位修到 4 | 一个根，按原分配完整目标作差。丢确认只补确认。已售和在管后继的两种成本、归属与日值分别核平 |
| 部分成交后新到账与追踪、卖出接纳竞争 | 同一真实先后只有一个合并或新建结果。整笔锁和容量正确，不能写入旧成员集 |
| 更正首日事实，末值相同但高点不同，解除回执丢失后再次触线 | 回算原有观察。旧确认不解新限制。冻结后受影响真实责任另核，原成绩不改 |
| 在必要分量写入后分别模拟回滚、断电及提交未知 | 不能可靠读到半套相依效果。先核原事务和准确根、原键、分量实际前序，再按未解范围接续 |
| 两端分别先清、并发出现新引用、同币新周期、不同用途同裸号 | 保原使用者、必要目标值和当前归属。清理不越域，最后真实责任消失后不留无用副本 |

工程验证须覆盖真实 PostgreSQL 并发和约束、可表示上界、实际索引和锁范围、长前序及更正成本、断电、恢复、清理和跨模块回执。参见[共同验证](../04-DEVELOPMENT.md#cases)与[实盘启用条件](../04-DEVELOPMENT.md#real-gate)。
- 整笔锁与到账、交出、解锁并发，核完整成员、原方向关断及新份额继承。相同目标无变化不改峰值，事务回滚无局部失效，旧操作迟到不翻转现锁。回测不能写入锁或本人确认。

- 空闲重现核修订前进。创建、首启、进入、自动交接逐次核状态与原操作约束，未启动直接结束无日值。任一最终写入失败不能孤立释放资格。
- 交还前核真实权益，日值完整时与唯一摘要相等。清明细后两图和冻结成绩可独立读，查询不依赖当前账户余额。整删不影响其他周期及独立资产。
- 同笔两份和另笔同币份额独立，重复插入同一原份必须失败。一份已有卖单不能再次处置。整份归还与迟到更正、新到账竞争，核唯一原效果与后继，旧确认不转走新增量。
