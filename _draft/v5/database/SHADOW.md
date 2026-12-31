# Shadow｜交易对资格、周期与原操作

[功能目录](../modules/shadow/README.md#functions) · [字段](#ownership) · [活动头](#shadow-active) · [周期](#cycle) · [原操作](#operation) · [验证](#verify)

<a id="ownership"></a>

## 1　数据边界与字段

仅 Shadow 读写本卷私有表。按 `(SHADOW,business_run_id)`、交易对及执行代次核参与方。Strategy 持应用、计划执行依据、控制、需留证的首次截取依据和关键事实。Trading 持原动作来源、模拟成交及费用。Portfolio 持虚拟资本、仓、本金校验及固定经济结果。Market 只提供公开输入。跨模块经原方法核同一来源和实际版本，不读他方私表。

- 依[共同约束](../03-DATABASE.md#schema)，`id` 为 UUID，`us` 为 UTC Unix 微秒 BIGINT，`rev` 为正 BIGINT，初值 1，实变递增禁溢出。`amount` 为无损 NUMERIC。状态、币种、交易对用受约束 TEXT，布尔用 BOOLEAN。`?` 限所列条件为空，其余必填，未知有范围和原因。
- `key` 是完整有类型的非空原键，复合键展开成列。`basis` 用带格式版本及明确成员的 JSONB，核重复键、[精度](../03-DATABASE.md#values)、边界、证据与依赖寿命。身份、锁、筛选、分页及唯一字段独立成列。同寿命父子约束真实外键与币对，不跨用途或跨寿命级联清除。不能存凭证、原会话或可执行许可。
- [共同锁序](../03-DATABASE.md#locks)取原操作、轮次或事实，必要活动头与周期，Portfolio 早序，Strategy 控制，Trading 模拟，Portfolio 虚拟资本及末端。直接写控制或资金也核同一封闭。旧代不可读新修订换绑，缺早序保护释放重取。大计算和等待在短事务外。

<a id="shadow-active"></a>

## 2　SHADOW_ACTIVE　同币持续资格

Shadow 独写 [system_data](../03-DATABASE.md#system-data) 的 `(SHADOW_ACTIVE, 规范交易对)`。`owner_run_id` 有值时按类型唯一，与同交易对唯一未终结模拟周期双向一致，空闲为空。周期按交易对对未终结成员设条件唯一。`revision` 即资格修订，授予及释放核旧值推进，与周期执行代次分开。`data` 仅含 `formatVersion, ownershipState, ownershipBasis`，有界保存当前归属、实际授予或释放及必要封闭依据。空持有人不单独证明空闲。只在有证首次创建时按联合主键争用，等待后重读成员、版本与原操作，受损或应有而缺失先挡新建。与实盘、回测分域。

| 时机 | 条件与同次效果 |
| --- | --- |
| [创建](../modules/shadow/CYCLE.md#create) | 锁后核原空闲修订和未结束周期全集，申请成功才置持有人、推进修订。新周期、初始资本、应用及原操作同成 |
| 控制与执行 | 持有人必须为本币唯一未结束周期。待启、暂停、重启待恢复、结束中均不释放。归属未知、待查授予或释放挡住新建 |
| [终结](../modules/shadow/ENDING.md#normal) | 原终态及全部封闭同成才清本持有人、记释放并增修订。按原周期及结束操作核本次授予与释放，整删后由原回执独立证明 |
| 删除旧历史 | 只核真实原释放及永久停止，不要求当前空闲，不改新持有人，空闲头也保留修订 |

<a id="cycle"></a>

## 3　shadow_cycle　生命周期与固定依据

以 `business_run_id` 为主键，`creation_operation_id` 唯一。对未终结周期按 `symbol` 设条件唯一，配合活动头裁决，不靠可空终态排他。按交易对、终态类别、可靠结束时间及周期身份分页，未决与执行按实际阶段定位。

存续行 33 列，带 `?` 的仅按所列条件可空。[清理中](#cycle-erasure)未删行仍须满足全部业务约束。已知覆盖和未清范围始终必填，确无未清时显式给空集合。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `business_run_id, creation_operation_id` | id、id | 原周期、创建操作。按 `(SHADOW,INIT,business_run_id)` 核本次唯一初始化 |
| `symbol, base_asset, created_at, init_receipts` | TEXT、TEXT、us、basis | 规范 USDT 现货、核准的基础币、创建时点及各方回执。核原授予、本金根、应用修订 1 和独立快照 |
| `initial_usdt, buy_budget, capacity` | amount、amount、BIGINT | 初始 USDT ≥ 单笔预算 > 0，容量正整数。不要求覆盖全部名额。启用的金额止损小于预算 |
| `principal_loss_pct, buy_fee_rate, sell_fee_rate` | amount、amount、amount | 本人明填本金亏损阈值 (0,100] 人类百分数、买卖费率各 0～5%，零也明填，费率按计算比例保存 |
| `model_basis, schedule_interval` | basis、BIGINT | [本场模型](../modules/trading/SIMULATION.md#model)取 `(SHADOW,CYCLE_MODEL,business_run_id)`，固定规则、来源、时点、价格和数量网格、过滤、费用单位及原百分数、转换、程序与算法版本、成交假设。正整微秒间隔仅省略时默认 15,000,000 |
| `qualification_revision, execution_epoch, cycle_revision` | rev、rev、rev | 原取得资格修订、当前执行代次及周期修订各自核实。保原执行责任，不因换代或释放覆盖原授予 |
| `lifecycle, first_started_at?, schedule_revision?, start_basis?` | TEXT、us?、rev?、basis? | 待启、已启、ENDING、终态。实际首启时刻即唯一计划锚点，须不早于创建。首启成功才同有时点、计划修订及启动控制与回执 |
| `end_operation_id?, end_mode?, cutoff_at?, control_boundary?` | id?、TEXT?、us?、basis? | 仅登记结束意图后有操作和模式。终结前保留已登记的意图，终结后指向实际完成终结的操作。截止及控制与输入边界按真实停止固定，承接原停止不得改写，放弃成绩时缺证列明范围 |
| `terminal_kind?, terminal_at?, closure_basis?` | TEXT?、us?、basis? | 可靠终结才有正常或放弃成绩的结局、各方永久封闭及原释放证明，终结时点缺证不补写 |
| `result_basis?, coverage, unresolved` | basis?、basis、basis | 仅实际固定正常结果时有结果依据。按阶段列各方覆盖、已知及未清范围、版本和原因。放弃成绩保原事实及缺项，结果依据为空 |
| `history_revision, deletion_state` | rev、TEXT | 历史修订独立。仅 RETAINED 或 DELETING，删除完成只查原操作 |

按 `(SHADOW,FINAL,business_run_id)` 核适用的正常结果。只有可靠终结才承认已形成的引用，按原用途、周期、经济截面、签收、覆盖及封闭证明查实。无首启无运行成绩。放弃成绩不建 FINAL，不补造首启、费用、权益或统计。首份应用、当前应用、旧仓原应用分别读取。模型和资金设置不随换策、重启或行情更新。普通判断、成交、展示和日志无周期实变不写周期。

### 与各方如何同成

1. [首次启动](../modules/shadow/CYCLE.md#start)与 Strategy 原计划、控制和原回执同成。当前方向、暂停、恢复要求和当前应用只取 Strategy，不能由创建值或最近一次原操作推测。快照、原持仓及换策不复制到周期表。
2. [实际固定](../modules/shadow/EXECUTION.md#inputs)核原授予、持有人和外层执行代次到 Strategy 执行身份的唯一映射。原轮在进程内排他。首次 F 和发布位置只随必要可靠结果保存，普通无实变不推进周期修订或写心跳。Trading 保[成交来源及效果](TRADING.md#fill)。重启从未终结周期与原资格定位，封旧连接、事务和回调，按原键或稳定父资源核真实结果。已成保留，确认未提交放弃，不清挡相关后继，不能续旧轮。
3. [正常结束](../modules/shadow/ENDING.md#normal)核已成事实和适用[经济截面](PORTFOLIO.md#capital)。[放弃成绩](../modules/shadow/ENDING.md#abnormal)须证本场账损坏、无法可靠产生成绩，旧事务已核定、无迟到写。只留实际成交、费用等原始材料、已知与缺口及必要接受依据。锁后重核原周期、原授予、成员和影响。本人接受、各方永久封闭、实际结局及唯一终态、原回执与仅本周期的活动头释放同一事务。未知不释放第二次。
4. [整周期删除](../modules/shadow/RESULT.md#delete)必须另取本人确认。结束不清除原始材料，删除不代办结束。

**正常停止后另行放弃。** 设原正常操作为 N，另行确认放弃成绩的操作为 A。N 已停时 `end_operation_id` 为 N，`end_mode=NORMAL`。预览 A 不改归属。仅在 A 可靠终结的同一次提交中，`end_operation_id` 才转为 A，`end_mode=ABNORMAL`。`cutoff_at` 和 `control_boundary` 仍取 N 的原值。`terminal_kind` 记放弃成绩，`terminal_at` 取 A 实际可靠终结时点，`closure_basis` 证明原停止、各方永久封闭和本周期原授予已释放。`result_basis` 为空，`coverage` 和 `unresolved` 按实记录。两份[原操作](#operation)的效果也在本次提交中确定。

<a id="cycle-erasure"></a>

### 原周期的封闭与整行删除

依[共同规则](../03-DATABASE.md#virtual-erasure)按原用途、交易对、周期、历史修订和[删除回执](#cycle-receipts)核范围。封闭前逐一查可靠终态、真实结束模式及原操作、旧执行和事务、读者、回调、资格与修订。`closure_basis` 与原操作须能证明永久停止和原授予释放。当前空闲、后来占用及最近一次释放均不能代替原证明。

只有 `RETAINED` 且可靠结束才可封删。按原周期约束 `DELETE_CYCLE` 同时至多一个在办，含待核。`DELETING` 期间周期行完整，禁止业务使用。各方先清专属明细及已无用途的引用，后删周期整行。最后删除、实查专属清零与应留完整、进度精简及成功回执同次可靠提交。清除后不借原周期号、同币新授予或同号回测恢复历史、首启或执行。

<a id="operation"></a>

## 4　shadow_operation　原本人意图与实际效果

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `operation_id, action` | id、TEXT | Shadow 域内操作主键。动作限 CREATE_CYCLE、START_CYCLE、END_CYCLE、DELETE_CYCLE |
| `symbol, business_run_id?` | TEXT、id? | 规范交易对及原周期。创建前可无周期，成功后关联准确周期，其余命令必有 |
| `command, status, parts` | basis、TEXT、basis | 原目标与规范内容、适用修订、原预览和本人确认。五态与各方实际进度、效果、未清及原因分别保存 |
| `observed_at, revision` | us、rev | 实际观察效果的时点及本操作修订。重复读取和无变化复核不推进 |
| `prior_end_operation_id?` | id? | 放弃成绩承接已登记正常意图时须指向同周期准确原操作 |
| `delete_plan?, delete_phase?` | basis?、TEXT? | 仅删除适用。保原成员、版本、共享与专属范围、停止释放、依赖次序、保留项、不可恢复影响及阶段 |

按交易对、原周期、动作及未完状态查。创建以当次空闲资格及修订、源策略、模型与设置定位，成功后仍比对原创建目标。首启核原授予、应用、控制、执行和周期修订。结束核本次模式、风险变化及本人接受范围。整删核原历史修订与计划。方向、暂停、恢复、换策、整笔锁及人工卖出查各自负责方，不增外围命令。

`APPLIED / NO_CHANGE / REJECTED` 为已知，`PENDING / RESULT_UNKNOWN` 为未决。核本人读取权后先查原键，同目标同内容只返原效果或待核，异内容冲突。新意图才核当前资格与确认。

- [原结果](../modules/shadow/README.md#receipt)与当前状态分开。原键先查本人权限和内容。旧提交不明按[原动作](../03-DATABASE.md#unknown)封住迟到路径，等原事务结束后在原保护和新语句下查真实参与效果。不能用新周期、空页或最大序号推定结果。
- 结束模式仅 `NORMAL / ABNORMAL`。后者只表本人本次明确放弃成绩。已有正常意图时，须先核实原提交并证明正常意图确实无法办完，新操作的 `prior_end_operation_id` 指向同周期原正常操作，禁止自指、串场、覆盖或重复终结。保两次真实进度和原未清原因。无此前意图时不填关联。
- 承接时 N、A 均为 `END_CYCLE`。核同一交易对与周期，N 为 `NORMAL`，A 为 `ABNORMAL`，仅 A 的 `prior_end_operation_id` 指向 N。A 办成时按[回执约定](../modules/shadow/README.md#receipt)分别写两份 `APPLIED`。N 保留原 `command`、已证分量及停止依据，在 `parts` 说明正常结算未完成、原因及已另行放弃。A 保留本人本次接受范围、承接的停止依据、唯一终态及原资格释放。每份回执按实际变化更新自己的修订及观察时点，重放不再推进。
- 按 `delete_plan` 和 `delete_phase` 核[原确认与清理](../03-DATABASE.md#virtual-erasure)。`parts` 保分组、已证连续范围、下一稳定位置和未决。进度及实际效果同成。重启后先核原结果，需继续时由本人触发。

<a id="cycle-receipts"></a>

### 周期原操作的删留范围

| 整删后核原操作 | 逻辑字段 |
| --- | --- |
| 必留（8） | `operation_id`、`action`、`symbol`、`command`、`status`、`parts`、`observed_at`、`revision` |
| 按条件保留（4） | `business_run_id`、`prior_end_operation_id`、`delete_plan`、`delete_phase` |

按[共同规则](../03-DATABASE.md#virtual-erasure)独立保原操作、版本、准确目标、规范内容、本人确认与实际效果。除未成功创建外必有原周期号。保留的操作不能以已删周期行作为必须存在的外键。

- `CREATE_CYCLE` 保原周期、原资格授予及必要初始化效果。`START_CYCLE` 保实际首启结果，未启动不补造。
- `END_CYCLE` 保实际模式、结局、停止与原资格释放，放弃成绩另保本人接受范围、必要原因和适用的前次正常意图关联。A 承接 N 时，整删后仍可按 N 核原停止和未完成原因，按 A 核前序 N、本人接受、唯一终态及原释放。禁止把 A 的终态或释放记在 N 上。缺证不造正常成绩。
- `DELETE_CYCLE` 保原确认和实际删留。删除计划和阶段仅本动作封闭后同有，末验前保全范围，完成后阶段留 `FINAL_CHECK`，只保必要核准和效果。未封闭即拒绝不造进度。不保完整分片史、成绩或专属排查明细。

<a id="verify"></a>

## 数据验收

- 同币并发创建、停启竞争、放弃成绩后的释放与新建相遇，分别核持有人、资格修订、唯一资本、应用及唯一起点。分别在首次 F 前后、计算后、提交可能生效时及各笔成交、应用、终态和读取之间中断。核原序及旧执行隔离，无待办行不证明无未决。普通轮丢失不改资格，旧代次不得向新周期提交。
- 损坏虚拟账但停止与范围可靠时，放弃成绩并结束与删除必须两次不同确认。实际仍有旧写或复制读者时核相应拒绝。新周期活动期间清旧结果不能改变当前控制、资金、资格及行情需求。核 33 列条件，清理中缺任一必填值拒绝，完成后周期无行，仍可查各原操作。
- 资格修订 9 授甲、10 释放、11 授乙。重放甲的创建、结束与删除，乙的资格及实际状态不变。断在首启前后、结束意图与放弃成绩关联之间及清理片提交后，分别核原确认、原键、阶段和唯一终态。
- N 于 10:00 停止，A 于 10:03 办成。核周期指向 A，截止仍为 10:00，终结为 10:03。提交前回滚须仍指向 N，原资格未释放。提交后核两份回执、一次释放、无 FINAL。整删后用两次原号复核，不依赖周期行。
