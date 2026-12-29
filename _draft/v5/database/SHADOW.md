# Shadow｜交易对资格、周期与原操作

[功能目录](../modules/shadow/README.md#functions) · [字段](#ownership) · [活动头](#shadow-active) · [周期](#cycle) · [原操作](#operation) · [验证](#verify)

<a id="ownership"></a>

## 1　数据边界与字段

仅 Shadow 读写本卷私有表。按 `(SHADOW,business_run_id)`、交易对及执行代次核参与方。Strategy 持应用、计划执行依据、控制、真实固定和关键事实。Trading 持原动作来源、模拟成交及费用。Portfolio 持虚拟资本、仓、本金校验及固定经济结果。Market 只提供公开输入。跨模块经原方法核同一来源和实际版本，不读他方私表。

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

`business_run_id id` 主键，`creation_operation_id id,init_key key` 各唯一。以未终结条件下的交易对唯一约束配合活动头裁决，不以可空终态值做唯一判据。按交易对、终态类别、结束时间及周期身份查，另按待核和执行阶段定位。

| 字段 | 实际要求 |
| --- | --- |
| `symbol,base_asset,quote_asset,created_at us,initial_application_id id,init_receipts basis` | 固定币对、实际创建时间、初始应用和 Strategy、Portfolio 原回执。源策略后来改删不影响 |
| `initial_usdt,budget,target_capacity,principal_loss_pct,buy_fee_rate,sell_fee_rate` | 前两项正 USDT amount，容量正 BIGINT。本金亏损阈值为 (0,100] 人类百分数 amount，必填。两项费率为计算比例 amount，保原百分数及转换依据 |
| `model_identity key,model_basis basis,interval_us` | [本场模型](../modules/trading/SIMULATION.md#model)的规则、来源、时点、量价约束、费用精度、版本及假设。间隔正微秒 BIGINT，运行中不变 |
| `qualification_revision,execution_epoch,cycle_revision` | 原资格授予、当前合法执行代次与周期修订为 rev。按原授予及各方回执关联 Strategy 执行身份。更换执行者须保原责任。不能用其中一项充当另两项 |
| `lifecycle,first_start_at?,schedule_anchor?,schedule_revision?,start_basis?` | 待启、已启、ENDING、终态。首启生效后三个计划值同时具备，前两项 us 相等且不早于创建。计划修订为 rev。保原启动及后续依据 |
| `end_operation_id?,end_mode?,cutoff_at?,control_boundary?,terminal_kind?,terminal_at?` | 有意图才有操作及模式。记录实际停止 us 与控制依据，异常缺证范围另列。仅可靠结束有唯一正常或异常终态及释放证明。缺真实时点不补写 |
| `closure_basis?,result_id?,result_basis?,coverage,unresolved,history_revision,deletion_state` | 固定各方原版本、截止截面引用、已知未知及原因。可靠结果 ID 有值唯一。历史修订与清理状态独立，未启动无虚构成绩 |

### 与各方如何同成

1. [首次启动](../modules/shadow/CYCLE.md#start)与 Strategy 原计划、控制和原回执同成。当前方向、暂停、恢复要求和当前应用只取 Strategy，不能由创建值或最近一次原操作推测。快照、原份额及换策不复制到周期表。
2. [实际固定](../modules/shadow/EXECUTION.md#inputs)沿 Strategy 运行头保待固定、输入边界、执行进度与必要前序，Trading 保[成交来源及效果](TRADING.md#fill)。原输入固定未明挡相关动作。重启核旧代、原资格与未决，不能续旧轮。
3. [正常及异常](../modules/shadow/ENDING.md#abnormal)均须以原资格和实际封闭证明终结。锁后复核全体原成员，各方封执行、留事实及[经济截面](PORTFOLIO.md#capital)，本周期终态、实际覆盖、原回执与活动头释放同事务。异常保真实缺口，不能伪造正常交付。
4. [整周期清理](../modules/shadow/RESULT.md#delete)仅移除专属内容。最小存根保原身份、准确终态及必要封闭、释放与删除依据。不得从存根还原执行或整套历史。

<a id="operation"></a>

## 4　shadow_operation　原本人意图与实际效果

`operation_id id` 在本域主键。`action,symbol,target_key,run_id?,expected_revision,command,confirmation,status,parts,observed_at,revision`。创建前按空闲资格修订定位，成功后关联准确周期。其他操作须有原周期。规范内容、原预览与本人接受项、实际已成和待核分量及回执为 basis，时点用 us，修订用 rev。按交易对、周期、动作和未完范围查。方向、换策、锁、人工卖出仍归各自模块。

- [原结果](../modules/shadow/README.md#receipt)与当前状态分开。原键先查本人权限和内容。旧提交不明按[原动作](../03-DATABASE.md#unknown)封住迟到路径，等原事务结束后在原保护和新语句下查真实参与效果。不能用新周期、空页或最大序号推定结果。
- 结束模式只取 NORMAL、ABNORMAL。已确认正常意图确实无法完成才由独立异常操作关联 `prior_end_operation_id`，保原进度、不能完成原因、实际接受和未清证据。不覆盖正常原回执。
- 仅删除持 `delete_scope,preserve_basis,delete_phase,delete_progress`。完整成员、各方版本、停止证据、保留计划、已证片段、下一位置和未知沿[共同清理](../03-DATABASE.md#lifetime)核。已删只留同键内容、原结局及防重所需依据，不保可复原历史的副本。

<a id="verify"></a>

## 数据验收

- 同币并发创建、停启竞争、异常释放与新建相遇，分别核持有人、资格修订、唯一资本、应用及唯一起点。中断待固定和首次截取、成交和应用、终态和读取，核原序及旧执行隔离。
- 损坏虚拟账但停止与范围可靠时，异常结束与删除必须两次不同确认。实际仍有旧写或复制读者时核相应拒绝。新周期活动期间清旧结果不能改变当前控制、资金、资格及行情需求。
