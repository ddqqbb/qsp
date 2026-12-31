# Backtest｜数据集、任务与唯一历史槽

[功能目录](../modules/backtest/README.md#functions) · [字段](#ownership) · [数据集](#dataset) · [文件块](#block) · [引用](#reference) · [操作](#operation) · [任务](#task) · [子运行](#run) · [历史槽](#backtest-slot) · [验证](#verify)

<a id="ownership"></a>

## 1　字段与关系

仅 Backtest 读写本卷私有表。数据集与任务能各自保留，原文件归 Backtest。Strategy、Trading 和 Portfolio 以同一 `(BACKTEST,business_run_id)`、交易对、版本和业务原键通过公开方法参与。固定配置、成绩和必要原据不硬连可改删的策略或文件正文。

- 依[共同数据](../03-DATABASE.md#schema)，`id` 为 UUID，`us` 为 UTC Unix 微秒 BIGINT，时长用正微秒 BIGINT，`rev` 为正 BIGINT 修订，`n` 为非负 BIGINT。序号从 1 起，先查范围再运算。`amount` 为无损 NUMERIC，`ratio` 用整数分子与正整数分母。币、交易对、名称、受限状态用 TEXT，布尔为 BOOLEAN。`?` 仅所列条件可空，未列默认非空。
- `key` 为有类型的非空原键，组合展开成确定列。`basis` 为带格式版本和列明成员的 JSONB，按[原值规则](../03-DATABASE.md#values)拒绝重复键和有损转换，排他、关联、检索及排序键独立成列。同寿命子项按主键或完整复合外键约束。跨寿命保独立身份与必要原据，禁止连带删除。
- 各行核实际业务对象、来源和适用修订。未知用知识状态、原因、范围和原证据表示。可清正文须有明确封闭和保留状态，最小存根不伪装可运行、可复制或完整历史。索引按下列方向核执行计划，已有唯一索引不重复建。

<a id="dataset"></a>

## 2　backtest_dataset　一次原获取与保存结局

[保存](../modules/backtest/DATASET.md#create)在 DATASET 域核原键。一个集对应一次原获取，Market 的 `acquisitionId` 取本次 `dataset_id`，仍传原保存操作、需求身份及执行代次。同名同区间另建也取得独立身份和独占文件域。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `dataset_id, save_operation_id` | id、id | 原集主键、唯一原保存操作。与独占文件域同次登记，同一操作不再建集或入队 |
| `symbol, base_asset` | TEXT、TEXT | 仅规范 USDT 现货，按已核规则确认基础币和单位 |
| `name, description?` | TEXT、TEXT? | 非空名称、可选说明。仅这两项可整理 |
| `start_at, end_at, created_at` | us、us、us | 固定请求为已结束、整秒对齐的左闭右开范围，至少一秒。另存真实创建时间 |
| `save_state, body_state` | TEXT、TEXT | 按[双状态](../modules/backtest/DATASET.md#list)约束。原成功须有已证全覆盖和发布。保存中不可删，后来失证或删除不改原结局 |
| `metadata_revision, body_revision, reference_revision, execution_epoch` | rev、rev、rev、rev | 显示、文件现状、持久引用、执行代次分别在对应变化时推进 |
| `source_plan, quality` | basis、basis | 原来源、格式、需要的字段与边界。另记实际质量、覆盖、缺项和限制，未取到时明示未核 |
| `content_identity?, manifest?, closure?` | key?、basis?、basis? | 仅已发布有内容身份。清单依据随发布登记，保文件身份、版本、汇总及整集校验。封闭时记录原结局、旧路径停止和适用删除依据 |

按交易对、保存或正文状态、创建时间和集身份查。下载等候、页游标及普通过程进度只在进程内有界保留。中断核[原发布结果](../modules/backtest/DATASET.md#publish)，不按旧进度续传。成功内容不可替换。清正文后移除无用清单，保原身份、范围、来源、质量、必要发布证明和回执。

[整理名称与说明](../modules/backtest/DATASET.md#metadata)与本集封删按原身份互斥。先核可写及 `metadata_revision`，实变仅写相应显示字段并递增该修订。不改 `save_operation_id`、文件、内容身份、引用或任务快照，不写 `backtest_operation`。

<a id="block"></a>

## 3　backtest_dataset_block　已发布清单成员

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `dataset_id, block_no` | id、n | 指向原集，正块序。两列联合主键 |
| `start_at, end_at` | us、us | 整秒半开，按原集及起秒定位。由受检差值除以一百万求应有行数 |
| `file_id, byte_count, checksum` | id、n、TEXT | 受管文件身份唯一，实际字节数为正，按清单指定算法核校验值 |
| `content_key, content_revision, quality` | key、rev、basis | 原块内容键及修订，实得字段、覆盖与质量。按原获取和清单交叉核实 |

每个正式块一条索引。完整顺序、受管相对名、格式、文件头、算法和整集完成证明按[发布规则](../modules/backtest/DATASET.md#publish)核正式清单文件与实际块。不能单凭索引、文件名、长度或校验值授权读取或删除。

- 同一序号只接同一内容。区间不重叠、落在原集内，发布全体时连续，行数等于秒数且实际逐秒核验。序号、原范围、校验和路径均不能独立授权覆盖。
- 与完整清单及 READY 同次登记。仅供发布后的定位、验证与清理，文件写入和同步在库锁外。失败残留由原集独占目录与操作范围定位。清理已证且必要依据独立后才移除。

<a id="reference"></a>

## 4　backtest_dataset_reference　持久依赖与短读者

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `dataset_id, content_identity` | id、key | 对应原集及确切已发布内容，二者与消费方两列组成主键 |
| `consumer_kind, consumer_key` | TEXT、key | 受约束的消费类别和准确持久消费身份。子运行按原任务和原子项核准，按消费方反查 |
| `start_at, end_at, fields` | us、us、basis | 原集范围内的半开区间、授权字段和必要偏移。交易对取原集 |
| `dependency, execution_ref, acquired_at` | basis、key、us | 依赖范围、原因及仍需的原据，准确执行引用和取得时间。排队即以原子项定位，不预授执行权 |
| `released_at?, release_basis?` | us?、basis? | 仅依赖确已消除且可靠释放时同有，核原对象、内容、范围和实际解除依据 |

[任务登记](../modules/backtest/TASK.md#register)为每个子项固定一份持久引用，覆盖排队、执行及仍需原正文的证据。取得和释放与原集引用修订同成，重放不重复推进。按原集、内容及未释放条件查，再核真实依赖。引用缺失、冲突或释放未明时阻止删除，不能以首项结束代替全体释放。

[开读](../modules/backtest/DATASET.md#access)与封删互斥。预览、检查和普通短读仅在本进程保护内登记实际读者和句柄，逐块核身份、授权、版本与接缝，实际关闭才释放。重启后仍须证明旧进程、写者与迟到路径停止，内存为空不足以解除保护。

<a id="operation"></a>

## 5　backtest_operation　原操作与清理进度

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `operation_domain, operation_id` | TEXT、id | 操作域与原操作号联合主键 |
| `action, symbol, target_key` | TEXT、TEXT、key | 核动作、原交易对、创建前目标或准确原对象。取消限整任务或同批指定子项 |
| `command, status, parts` | basis、TEXT、basis | 规范参数、适用预期修订和确认范围，按[原状态](../modules/backtest/README.md#receipt)判已知性，各方实际分量、未决、原因及回执 |
| `observed_at, revision` | us、rev | 实际观察效果的时点和原操作修订。无实变不推进 |
| `delete_plan?, delete_phase?` | basis?、TEXT? | 仅删除适用。原成员、版本、顺序、删除与保留范围及当前清理阶段 |

DATASET 只办 `CREATE_DATASET / DELETE_DATASET_BODY`，TASK 只办 `CREATE_TASK / CANCEL_TASK / DELETE_TASK`。按交易对、目标和未完状态查。核权后先查原键，同目标同内容返原效果或待核，异内容拒绝。创建登记与后台完成分别表示。预览、普通整理、领取、判断、段提交、成交及后台终结不另建本人操作。

`parts` 承接已证片段、可靠前序、下一稳定键、待核及旧路径。依[共同事务](../03-DATABASE.md#lifetime)及[文件清理](../modules/backtest/CLEANUP.md#body)分别查实际剩余，不按最新时点或查无重办。完成后仅保同键核验、原结局、释放、封闭及防重所需依据，不复制已删成绩。

<a id="task-operation-stub"></a>

### 任务原操作的删留范围

| 整删后核原操作 | 逻辑字段 |
| --- | --- |
| 必留（10） | `operation_domain`、`operation_id`、`action`、`symbol`、`target_key`、`command`、`status`、`parts`、`observed_at`、`revision` |
| 按条件保留（2） | `delete_plan`、`delete_phase` |

整任务删除后按[共同规则](../03-DATABASE.md#virtual-erasure)保各原操作的准确目标、命令及最小效果。`CREATE_TASK` 能核登记与原成员，`CANCEL_TASK` 能区分整批与指定项及实际取消结果。不得将后台结局当作当次本人命令效果。`DELETE_TASK` 依原删除计划与实际阶段核清，末验前不能缩减成员或进度。非删除操作不填两项删除字段。`DELETE_DATASET_BODY` 仍保原计划、文件删除和目录同步证明。

<a id="task"></a>

## 6　backtest_task　整批公共条件

下表的 `?` 表示有条件可空。保有正文时仍须满足各项业务约束，包括[清理时逐列规则](#task-stub)中的正文必填项。已封闭但未清到本行时也按正文检查。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `task_id, creation_operation_id, queue_order` | id、id、n | 任务主键，TASK 创建操作和全局正登记序分别唯一 |
| `symbol, created_at?` | TEXT、us? | 原交易对和创建时间 |
| `dataset_id, content_identity, input_basis?` | id、key、basis? | 原集、准确内容及本次输入的清单、字段、版本、质量和可知性依据 |
| `start_at?, end_at?, schedule_interval?, schedule_revision?` | us?、us?、BIGINT?、rev? | 原集内的实际选区、正整微秒间隔与计划修订。[历史钟](../modules/backtest/EXECUTION.md#clock)以选区左端为 A，省略间隔才用 15,000,000 |
| `initial_usdt?, buy_budget?, capacity?` | amount?、amount?、n? | 初始 USDT ≥ 单笔预算 > 0，容量为正整数。启用金额止损须小于预算 |
| `principal_loss_pct?, buy_fee_rate?, sell_fee_rate?` | amount?、amount?、amount? | 本金亏损阈值为 (0,100] 人类百分数。买卖费率由各自明填的 0～5% 精确除以 100 一次 |
| `model_basis?` | basis? | [固定规则](../modules/trading/SIMULATION.md#model)、来源、程序及算法版本、量价精度、原费率与单位、量化及直接成交假设 |
| `member_revision, member_count, cancel_basis?, deletion_state` | rev、n、basis?、TEXT | 原成员修订、正数、实际取消时的范围和效果、整任务正文状态 |

模型按 `(BACKTEST,TASK_MODEL,task_id)` 定位，原条件全批一份。按交易对、数据集、创建时点及任务身份查。与[全部子项及引用](../modules/backtest/TASK.md#register)同次登记。按原修订逐一核完整成员、顺序、取消、唯一结局和封闭证明派生整批结束。失败及取消也可可靠终结。缺页、未决或同数换成员不成立。单项取消不改兄弟项，整删不删原集或槽。

<a id="task-stub"></a>

### 任务公共正文的删留范围

| 本行清除正文后 | 逻辑字段 |
| --- | --- |
| 存根必留（9） | `task_id`、`creation_operation_id`、`queue_order`、`symbol`、`dataset_id`、`content_identity`、`member_revision`、`member_count`、`deletion_state` |
| 正文必填，存根清空（13） | `created_at`、`input_basis`、`start_at`、`end_at`、`schedule_interval`、`schedule_revision`、`initial_usdt`、`buy_budget`、`capacity`、`principal_loss_pct`、`buy_fee_rate`、`sell_fee_rate`、`model_basis` |
| 正文按条件填写，存根清空（1） | `cancel_basis` |

只有整任务可由 `RETAINED` 经 `DELETING` 到 `DELETED`。按[共同清理条件](../03-DATABASE.md#virtual-erasure)先核全体原序、身份、成员修订和逐项封闭。各项应清依赖解除后才能清任务公共正文。原登记序仍唯一，不能凭它再次排队。原集和内容身份仅供查证，不占文件或充当持久引用。取消范围和效果由原操作及各子项实际结局承接。

<a id="run"></a>

## 7　backtest_run　子项、统计与结果

下表的 `?` 表示有条件可空。保有正文时仍须满足各项业务约束，包括[清理时逐列规则](#run-stub)中的正文必填项。已封闭但未清到本行时也按正文检查。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `business_run_id, task_id, ordinal` | id、id、n | 子项主键，父任务外键及本人原顺序，序号为正 |
| `source_strategy_id, source_revision, source_name?, config_basis?` | id、rev、TEXT?、basis? | 原策略、修订、名称和独立固定配置，含节点、参数、格式与算法版本。无源级联或应用快照 |
| `phase, init_receipts?, execution_epoch?, grant_revision?` | TEXT、basis?、rev?、rev? | QUEUED、ACTIVE、CLOSING、TERMINAL。仅实际初始化才同有参与回执、原执行代次和授予修订，核原执行者和 Strategy 执行身份 |
| `completed_through?, execution_basis?` | us?、basis? | 已证段界才有可靠位置。另存阶段、连续前序、版本与待核范围，不作跨进程续算点 |
| `buy_true_count?, buy_false_count?, buy_unknown_count?, buy_not_evaluated_count?` | n?、n?、n?、n? | 已证真、假、未知及确未计算各自累计，缺证和未决不混计 |
| `counted_round_key?, count_coverage?` | key?、basis? | 仅已计才有末次可靠轮键。覆盖含未初始化、不完整及原因，与[段内计数](../modules/backtest/RESULT.md#buys)和进度同次推进 |
| `cancel_basis?, cutoff_at?, terminal_at?` | basis?、us?、us? | 有取消才记范围及原意图。按实际分别核历史截止和终结时点，未领取不造行情截止 |
| `terminal_kind?, terminal_reason?, closure_evidence?` | TEXT?、TEXT?、basis? | 可靠终态才有完成、取消或失败及永久封闭证明，按实际给原因，核原授予释放或从未授予 |
| `result_coverage?, unresolved_effects?, result_basis?` | basis?、basis?、basis? | 按实际结果列覆盖、未清影响及可定位的原结果依据，终结区分已证、未知与不适用 |
| `comparison_return?, comparison_max_drawdown?` | ratio?、ratio? | 仅分别投影有据收益率与[回测最大回撤](../modules/portfolio/RISK.md#history)，随原结果核版本。缺项不填零 |

`(task_id,ordinal)`、`(task_id,source_strategy_id)` 分别唯一。按原任务顺序、阶段、执行和终态查。交易对取准确父任务并核原集和固定配置。引用由父任务的原集、内容和本项消费身份定位。按原修订取全体[准确排序](../modules/backtest/RESULT.md#compare)后分页。

初始化与最终引用分别用 `(BACKTEST,INIT,business_run_id)`、`(BACKTEST,FINAL,business_run_id)`。先核原授予、代次、回执和实际效果。仅[可靠终结](../modules/backtest/EXECUTION.md#finish)同次核准原成员、各方封闭、经济签收及固定结果，单凭键不可认定已成。未领取消和技术失败不补造成绩。保原结局和实际范围，不随文件删除失效，不允许单删。

<a id="run-stub"></a>

### 子运行正文的删留范围

| 本行清除正文后 | 逻辑字段 |
| --- | --- |
| 存根必留（8） | `business_run_id`、`task_id`、`ordinal`、`source_strategy_id`、`source_revision`、`phase`、`terminal_kind`、`closure_evidence` |
| 存根按条件保留（6） | `init_receipts`、`execution_epoch`、`grant_revision`、`cutoff_at`、`terminal_at`、`terminal_reason` |
| 正文必填，存根清空（8） | `source_name`、`config_basis`、`execution_basis`、`buy_true_count`、`buy_false_count`、`buy_unknown_count`、`buy_not_evaluated_count`、`count_coverage` |
| 正文按条件填写，存根清空（8） | `completed_through`、`counted_round_key`、`cancel_basis`、`result_coverage`、`unresolved_effects`、`result_basis`、`comparison_return`、`comparison_max_drawdown` |

逐项沿父任务的 `deletion_state` 和[原删除操作](#task-operation-stub)核本项是否已清。锁后按原成员修订比较全体身份、顺序和原策略版本，禁止换项、漏项、重复或以同数代替相同成员。不设子项删除标志。各项可分片清除，未清项仍符合正文约束。

- 存根的 `phase` 必为 `TERMINAL`，`terminal_kind` 保留实际结局（完成、取消或失败）。`closure_evidence` 只留本项结局、永久封闭和原授予已释放或从未授予的证明。不得从当前槽或最近一次释放推定旧结局。
- 仅实际初始化才同时保必要初始化回执、执行代次和原授予修订，否则三列全空。截止、终结时点及必要原因按原事实分别保留。未领取消不造初始化、授予、行情截止或成绩。
- 计数即便为零也清空。两项比较值各自连分子、分母一起清空。原策略身份不提供配置，原序号不提供排名，不能靠原键重建结果。

<a id="backtest-slot"></a>

## 8　BACKTEST_SLOT　全程序一个历史执行位置

Backtest 独写 [system_data](../03-DATABASE.md#system-data) 的 `(BACKTEST_SLOT, GLOBAL)`。固定一行，初始空闲，`lastQueueOrder` 为零，`revision` 为公用行修订。`owner_run_id` 占用时唯一对应原子运行，空闲为空。

`data` 仅含 `formatVersion, lastQueueOrder, grantRevision, executionEpoch, currentGrant, lastRelease`。登记序为非负 BIGINT，授予修订与执行代次为正 BIGINT，精确字符串、受检递增。占用时唯一 `currentGrant` 固定原任务、子运行、交易对、执行者、原授予及代次，须与持有人和子项一致。空闲时无当前授予。`lastRelease` 未释放过为空，仅留最近一次释放与封闭依据，各子项另有永久封闭证明。无历史列表。

**历史执行位置只占一行。** 跨币、跨任务全程序最多一个历史子运行。按 `queue_order, ordinal` 取最早合格项，旧授予和队头未明先核，不插队或按页面倒序领取。执行位置与数据库连接、线程、下载位置和文件互斥分别管理。

**分开登记与执行版本。** 新任务只分配严格递增的登记序，核公用行原版更新，不改在用授予。固定原 `grantRevision`、`executionEpoch` 及持有人，分别与子项 `grant_revision, execution_epoch` 等核对。公用行版本变化本身不作执行失效依据。清旧任务不删除槽、不回退 `lastQueueOrder`，不从仍在库的最大登记号重新起算。

**只按登记、授予和释放等真实变化写位置。** 正常每批登记一次，每个实际初始化的子运行领取和释放各一次。每段核原执行资格，不逐轮逐段刷新位置。无心跳、定时抢占、租约、续期或因让出资源转授。终结同事务只释放准确自有授予。未领取消不占槽，迟到回执不得影响后任。

**统一首装、初始化和异常处理。** 可信首装及本人主动初始化的最后事务预建空闲位置，初始登记序为零，保合法修订。主动初始化须先停止旧业务、清库和清受管文件，最后事务由 Backtest 先建空闲位置，Trading 再建[全实盘固定影响行](TRADING.md#impact)，最后由 Account 建 `ACCOUNT_BINDING / GLOBAL = UNBOUND`。可靠成功才提示并退出，失败或未知不自动重试。普通启动核三处，缺槽、冲突或资格未明不补建、不猜空闲、不接管。先核原领取、原事务、实际执行及终结。

1. [共同锁序](../03-DATABASE.md#locks)下只短用槽。登记递增顺序，领取按顺序和序号，原操作在先，锁后以新语句重核持有人、实际队头、取消及版本，仅原授予可初始化、推进和释放。槽不等于线程、连接或文件锁。
2. `dispatchHistory` 在[资源上限](../02-SYSTEM.md#resources)内给必要实时工作留余量。更早保护不足释放重取。大计算及文件在短事务外。等原事务和旧执行停止，按[原结果](../03-DATABASE.md#unknown)核同一连接提交的实际分量。原授予不明不能移交。
3. 封闭终结与释放按实际本项一次完成。清历史不删槽、不借当前槽覆盖旧证明。

<a id="verify"></a>

## 数据验收

- 并发登记和领取跨币任务，核严格登记序、单授予、单初始根、取消优先及原提交未知。切断文件同步、目录移动、整集登记和引用释放，逐一核实际内容及保护。甲持有时登记乙，甲仍可按原授予提交，乙不能抢占。甲释放且乙领取后甲旧释放无效。删除队尾任务再登记不能复用旧号。
- 在整段计数、经济回执、终结、分片清理前后中断，核无重复、无错放，任务与原集可分别清理。验证超大集合按全体比较和稳定分页，空值、零值、同分及已删项分开。
- 同一集两项排队再开短读。只增两份持久引用，首项释放及最后短读关闭都不能替另一项释放。实测重复块、等长缺秒、移动后未提交、提交丢响应和受管文件被替换。
- 一段内同笔从建仓到清仓，核每笔实际成交、费用、分配、经济签收和精确余数均可逐项还原。核同数换成员、异用途同号及未知释放不会串用成绩。
