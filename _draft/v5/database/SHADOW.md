# Shadow｜交易对资格、周期与原操作

[功能目录](../modules/shadow/README.md#functions) · [字段](#ownership) · [活动头](#shadow-active) · [周期](#cycle) · [原操作](#operation) · [验证](#verify)

<a id="ownership"></a>

## 1　数据边界与字段

仅 Shadow 读写本卷私有表。按 `(SHADOW,business_run_id)`、交易对及执行代次核参与方。Strategy 持应用、计划执行依据、控制、首次截取和关键事实。Trading 持原动作来源、模拟成交及费用。Portfolio 持虚拟资本、仓、本金校验及固定经济结果。Market 只提供公开输入。跨模块经原方法核同一来源和实际版本，不读他方私表。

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
| [终结](../modules/shadow/ENDING.md#normal) | 原终态及全部封闭同成才清本持有人、记释放并增修订。释放证明在原周期独立保留 |
| 删除旧历史 | 只核真实原释放及永久停止，不要求当前空闲，不改新持有人，空闲头也保留修订 |

<a id="cycle"></a>

## 3　shadow_cycle　生命周期与固定依据

以 `business_run_id` 为主键，`creation_operation_id` 唯一。对未终结周期按 `symbol` 设条件唯一，配合活动头裁决，不靠可空终态排他。按交易对、终态类别、可靠结束时间及周期身份分页，未决与执行按实际阶段定位。

下表的 `?` 表示有条件可空。保有正文时仍须满足各项业务约束，包括[清理时逐列规则](#cycle-stub)中的正文必填项。已封闭但未清到本行时也按正文检查。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `business_run_id, creation_operation_id` | id、id | 原周期、创建操作。按 `(SHADOW,INIT,business_run_id)` 核本次唯一初始化 |
| `symbol, base_asset?, created_at?, init_receipts?` | TEXT、TEXT?、us?、basis? | 规范 USDT 现货、核准的基础币、创建时点及各方回执。核原授予、本金根、应用修订 1 和独立快照 |
| `initial_usdt?, buy_budget?, capacity?` | amount?、amount?、BIGINT? | 初始 USDT ≥ 单笔预算 > 0，容量正整数。不要求覆盖全部名额。启用的金额止损小于预算 |
| `principal_loss_pct?, buy_fee_rate?, sell_fee_rate?` | amount?、amount?、amount? | 本人明填本金亏损阈值 (0,100] 人类百分数、买卖费率各 0～5%，零也明填，费率按计算比例保存 |
| `model_basis?, schedule_interval?` | basis?、BIGINT? | [本场模型](../modules/trading/SIMULATION.md#model)取 `(SHADOW,CYCLE_MODEL,business_run_id)`，固定规则、来源、时点、价格和数量网格、过滤、费用单位及原百分数、转换、程序与算法版本、成交假设。正整微秒间隔仅省略时默认 15,000,000 |
| `qualification_revision, execution_epoch, cycle_revision` | rev、rev、rev | 原取得资格修订、当前执行代次及周期修订各自核实。保原执行责任，不因换代或释放覆盖原授予 |
| `lifecycle, first_started_at?, schedule_revision?, start_basis?` | TEXT、us?、rev?、basis? | 待启、已启、ENDING、终态。实际首启时刻即唯一计划锚点，须不早于创建。首启成功才同有时点、计划修订及启动控制与回执 |
| `end_operation_id?, end_mode?, cutoff_at?, control_boundary?` | id?、TEXT?、us?、basis? | 有结束意图才有原操作和模式。按真实停止留截止及控制与输入边界，异常缺证列明范围 |
| `terminal_kind?, terminal_at?, closure_basis?` | TEXT?、us?、basis? | 可靠终结才有正常或异常结局、各方永久封闭及原释放证明，终结时点缺证不补写 |
| `result_basis?, coverage?, unresolved?` | basis?、basis?、basis? | 仅实际固定的原结果留取证依据。各方覆盖、已知和未决范围、版本及原因分别记录 |
| `history_revision, deletion_state` | rev、TEXT | 历史修订独立。正文从 RETAINED 经 DELETING 至 DELETED |

按 `(SHADOW,FINAL,business_run_id)` 核原结果。只有可靠终结才承认已形成的引用，按原用途、周期、经济截面、签收、覆盖及封闭证明查实。无首启无运行成绩，异常不补齐未知值。首份应用、当前应用、旧仓原应用分别读取。模型和资金设置不随换策、重启或行情更新。普通判断、成交、展示和日志无周期实变不写周期。

### 与各方如何同成

1. [首次启动](../modules/shadow/CYCLE.md#start)与 Strategy 原计划、控制和原回执同成。当前方向、暂停、恢复要求和当前应用只取 Strategy，不能由创建值或最近一次原操作推测。快照、原持仓及换策不复制到周期表。
2. [实际固定](../modules/shadow/EXECUTION.md#inputs)沿 Strategy 运行头保待固定、输入边界、执行进度与必要前序，Trading 保[成交来源及效果](TRADING.md#fill)。原输入截取未明挡相关动作。重启核旧代、原资格与未决，不能续旧轮。
3. [正常及异常](../modules/shadow/ENDING.md#abnormal)均须以原资格和实际封闭证明终结。锁后复核全体原成员，各方封执行、留事实及[经济截面](PORTFOLIO.md#capital)，本周期终态、实际覆盖、原回执与活动头释放同事务。异常保真实缺口，不能伪造正常交付。
4. [整周期清理](../modules/shadow/RESULT.md#delete)仅移除专属内容。最小存根保原身份、准确终态及必要封闭、释放与删除依据。不得从存根还原执行或整套历史。

<a id="cycle-stub"></a>

### 周期正文的删留范围

| 本行清除正文后 | 逻辑字段 |
| --- | --- |
| 存根必留（13） | `business_run_id`、`creation_operation_id`、`symbol`、`qualification_revision`、`execution_epoch`、`cycle_revision`、`lifecycle`、`end_operation_id`、`end_mode`、`terminal_kind`、`closure_basis`、`history_revision`、`deletion_state` |
| 存根按条件保留（2） | `cutoff_at`、`terminal_at` |
| 正文必填，存根清空（13） | `base_asset`、`created_at`、`init_receipts`、`initial_usdt`、`buy_budget`、`capacity`、`principal_loss_pct`、`buy_fee_rate`、`sell_fee_rate`、`model_basis`、`schedule_interval`、`coverage`、`unresolved` |
| 正文按条件填写，存根清空（5） | `first_started_at`、`schedule_revision`、`start_basis`、`control_boundary`、`result_basis` |

按[共同清理条件](../03-DATABASE.md#virtual-erasure)以原周期、历史修订和[原操作](#cycle-operation-stub)核准清理片。`lifecycle` 必为可靠终态，保实际结束操作、结束模式、终态类别及原资格、执行代次和修订。`closure_basis` 保本周期停止、永久封闭及原资格释放的必要证明。截止和终结时点分别有据才留。不得以同币当前持有人或当前修订代替原证明。

创建时的必要初始化效果由原创建回执承接。未首启不造启动或成绩。正常受限不改写为完整。异常保实际结局、本人接受不完整的依据、必要缺口说明及适用的原正常意图关联。经确认清除专属排查明细后不能从操作或封闭证明还原历史。旧周期及迟到操作均不得改动后任。

<a id="operation"></a>

## 4　shadow_operation　原本人意图与实际效果

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `operation_id, action` | id、TEXT | Shadow 域内操作主键。动作限 CREATE_CYCLE、START_CYCLE、END_CYCLE、DELETE_CYCLE |
| `symbol, business_run_id?` | TEXT、id? | 规范交易对及原周期。创建前可无周期，成功后关联准确周期，其余命令必有 |
| `command, status, parts` | basis、TEXT、basis | 原目标与规范内容、适用修订、原预览和本人确认。五态与各方实际进度、效果、未清及原因分别保存 |
| `observed_at, revision` | us、rev | 实际观察效果的时点及本操作修订。重复读取和无变化复核不推进 |
| `prior_end_operation_id?` | id? | 异常结束承接已登记正常意图时须指向同周期准确原操作 |
| `delete_plan?, delete_phase?` | basis?、TEXT? | 仅删除适用。保原成员、版本、共享与专属范围、停止释放、依赖次序、保留项、不可恢复影响及阶段 |

按交易对、原周期、动作及未完状态查。创建以当次空闲资格及修订、源策略、模型与设置定位，成功后仍比对原创建目标。首启核原授予、应用、控制、执行和周期修订。结束核本次模式、风险变化及本人接受范围。整删核原历史修订与计划。方向、暂停、恢复、换策、整笔锁及人工卖出查各自负责方，不增外围命令。

`APPLIED / NO_CHANGE / REJECTED` 为已知，`PENDING / RESULT_UNKNOWN` 为未决。核本人读取权后先查原键，同目标同内容只返原效果或待核，异内容冲突。新意图才核当前资格与确认。

- [原结果](../modules/shadow/README.md#receipt)与当前状态分开。原键先查本人权限和内容。旧提交不明按[原动作](../03-DATABASE.md#unknown)封住迟到路径，等原事务结束后在原保护和新语句下查真实参与效果。不能用新周期、空页或最大序号推定结果。
- 结束模式只取 NORMAL、ABNORMAL。已确认正常意图确实无法完成才由独立异常操作关联 `prior_end_operation_id`，保原进度、不能完成原因、实际接受和未清证据。不覆盖正常原回执。
- 按 `delete_plan` 和 `delete_phase` 核[共同清理](../03-DATABASE.md#lifetime)。`parts` 保稳定分组、已证片段、下一位置和未知。片内清理与进度同成，最后核专属清零及应留完整。已删只留核原键、结局、释放和防重所需依据。

<a id="cycle-operation-stub"></a>

### 周期原操作的删留范围

| 整删后核原操作 | 逻辑字段 |
| --- | --- |
| 必留（8） | `operation_id`、`action`、`symbol`、`command`、`status`、`parts`、`observed_at`、`revision` |
| 按条件保留（4） | `business_run_id`、`prior_end_operation_id`、`delete_plan`、`delete_phase` |

按[共同规则](../03-DATABASE.md#virtual-erasure)保创建时的原目标和必要初始化效果、首启实际结果、结束及整删各自的原确认与效果。只有尚未成功的创建操作可以没有周期号。创建成功后及其余三类命令必须保留原周期号。仅异常操作承接同周期原正常意图时必留关联，两份回执分别保留，原未清原因与本人实际接受范围可核。删除计划及阶段只用于 `DELETE_CYCLE`，待核中保完整计划与实际进度，最终回执不含专属排查明细。

<a id="verify"></a>

## 数据验收

- 同币并发创建、停启竞争、异常释放与新建相遇，分别核持有人、资格修订、唯一资本、应用及唯一起点。中断待截取登记和首次截取、成交和应用、终态和读取，核原序及旧执行隔离。
- 损坏虚拟账但停止与范围可靠时，异常结束与删除必须两次不同确认。实际仍有旧写或复制读者时核相应拒绝。新周期活动期间清旧结果不能改变当前控制、资金、资格及行情需求。
- 资格修订 9 授甲、10 释放、11 授乙。重放甲的创建、结束与删除，乙的资格及实际状态不变。断在首启前后、结束意图与异常关联之间及清理片提交后，分别核原确认、原键、阶段和唯一终态。
