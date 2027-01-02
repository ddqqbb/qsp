# Backtest｜数据集、任务与唯一历史槽

[功能目录](../modules/backtest/README.md#functions) · [字段](#ownership) · [数据集](#dataset) · [文件块](#block) · [引用](#reference) · [操作](#operation) · [任务](#task) · [子运行](#run) · [历史槽](#backtest-slot) · [验证](#verify)

<a id="ownership"></a>

## 1　字段与关系

仅 Backtest 读写本卷私有表。数据集与任务能各自保留，原文件归 Backtest。Strategy、Trading 和 Portfolio 以同一 `(BACKTEST,business_run_id)`、交易对、版本和业务原键通过公开方法参与。固定配置、成绩和必要原据不硬连可改删的策略或文件正文。

- 依[共同数据](../03-DATABASE.md#schema)，`id` 为 UUID，`us` 为 UTC Unix 微秒 BIGINT，时长用正微秒 BIGINT，`rev` 为正 BIGINT 修订，`n` 为非负 BIGINT。序号从 1 起，先查范围再运算。`amount` 为无损 NUMERIC，`ratio` 用整数分子与正整数分母。币、交易对、名称、受限状态用 TEXT，布尔为 BOOLEAN。`?` 仅所列条件可空，未列默认非空。
- `key` 为有类型的非空原键，组合展开成确定列。`basis` 为带格式版本和列明成员的 JSONB，按[原值规则](../03-DATABASE.md#values)拒绝重复键和有损转换，排他、关联、检索及排序键独立成列。同寿命子项按主键或完整复合外键约束。跨寿命保独立身份与必要原据，禁止连带删除。
- 各行核实际业务对象、来源和适用修订。未知用知识状态、原因、范围和原证据表示。原任务和子项只在存续期内提供正文。整删后按原操作查必要效果。索引按下列方向核执行计划，已有唯一索引不重复建。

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
| `consumer_kind, consumer_key` | TEXT、key | 固定为 `TASK` 和原 `task_id`，按消费方反查。一个任务只对应原集的一份引用，同集不同任务分别持有 |
| `start_at, end_at, fields` | us、us、basis | 覆盖原集内各项合法需求的半开范围及字段。实际区间、字段与偏移以获准并集为限。交易对取原集 |
| `dependency, execution_ref, acquired_at` | basis、key、us | 并集内的实际需求、指标准备前段、形成根及原据用途。执行关系沿用原登记键 `(TASK,creation_operation_id)`，与固定成员核对。取得时间从登记算起，不预授子项执行权 |
| `released_at?, release_basis?` | us?、basis? | 仅依赖确已消除且可靠释放时同有，核原对象、内容、范围和实际解除依据 |

[整批登记](../modules/backtest/TASK.md#register)时取得一份引用，覆盖排队、执行及仍需原文件的正式依据。不复制子项名单，不随逐项领槽改写。每次读取按本项配置、原执行及历史位置另核需求，不能因整批覆盖而扩大单项读权。

按原集、内容和未释放条件查活动引用，再与原任务和真实依赖交叉核对。全体原成员可靠终结，最后一项文件用途已解除或所需原据已独立保全，才按任务一次释放。取得、释放或清除引用记录时，同次受检推进原集 `reference_revision`，原操作重放不重复推进。应有引用缺失、范围冲突或释放未证先阻删。

整删前核任务引用的实际释放。已释放仍有独立证明用途的记录保原集、内容、消费身份、原登记、范围及释放依据，脱离任务与子项仍可查，不依赖已删行的外键。已无用途的专属引用随整任务清除，按原删除进度或末验回执区分已证清除和无据缺失。原文件另行清理前仍须重核其他任务和读者。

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

`parts` 按[整任务事务](../03-DATABASE.md#virtual-erasure)或[文件清理](../modules/backtest/CLEANUP.md#body)记录真实进度。任务按稳定分组保连续已证范围、下一原键及未决，片效果与进度同成。文件分列实际删除、必要目录同步、数据库记账，三者逐项核实。两类删除均按原域、动作和目标限制在办唯一，待核仍占位。`operationRevision` 取本操作 `revision`，沿[本人继续](../02-SYSTEM.md#continue-deletion)核原计划和实际剩余，查询或重放不推进。

<a id="task-receipts"></a>

### 任务原操作的删留范围

| 整删后核原操作 | 逻辑字段 |
| --- | --- |
| 必留（10） | `operation_domain`、`operation_id`、`action`、`symbol`、`target_key`、`command`、`status`、`parts`、`observed_at`、`revision` |
| 按条件保留（2） | `delete_plan`、`delete_phase` |

整任务删除按[共同规则](../03-DATABASE.md#virtual-erasure)保必要原操作，不要求原业务行继续存在。`command` 可逐项比对原域、操作号、目标、规范参数、源版本与原序、成员修订及本人确认，原键可引用独立存续且不可变的原回执。不能只放摘要、失效链接或复制历史正文。

- `CREATE_TASK` 保准确原创建内容及登记效果 `taskId,queueOrder,runs[{runId,ordinal}],operationId`，删后仍核原名单和登记顺序，不据此恢复策略配置、执行权或名次。
- `CANCEL_TASK` 保整批或同批指定项、实际取消效果及必要原因。后台自然终结不改作本人取消。非删除操作两项删除列均空。
- `DELETE_TASK` 保原确认范围、整批终态和封闭核准结论、实际删除及应留结果。封闭起 `delete_plan` 与 `delete_phase` 同有，末验前保全计划，成功时同次精简为必要范围与结论，阶段留 `FINAL_CHECK`。未封闭即拒绝不造删除进度。成功后不保逐项结局、时点、技术证明、失败档案、成绩及片史。
- `DELETE_DATASET_BODY` 封闭时固定原文件计划，`delete_phase` 按文件清理的实际阶段登记。成功后仍保原计划、实际文件删除、目录同步及记账证明，不套用整任务的计划精简规则。

<a id="task"></a>

## 6　backtest_task　整批公共条件

存续的 23 列中仅 `cancel_basis` 按实际取消条件可空。封闭后至[整行删除](#task-erasure)前约束不变。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `task_id, creation_operation_id, queue_order` | id、id、n | 任务主键，TASK 创建操作和全局正登记序分别唯一 |
| `symbol, created_at` | TEXT、us | 原交易对和创建时间 |
| `dataset_id, content_identity, input_basis` | id、key、basis | 原集、准确内容及本次输入的清单、字段、版本、质量和可知性依据 |
| `start_at, end_at, schedule_interval, schedule_revision` | us、us、BIGINT、rev | 原集内的实际选区、正整微秒间隔与计划修订。[历史钟](../modules/backtest/EXECUTION.md#clock)以选区左端为 A，省略间隔才用 15,000,000 |
| `initial_usdt, buy_budget, capacity` | amount、amount、n | 初始 USDT ≥ 单笔预算 > 0，容量为正整数。启用金额止损须小于预算 |
| `principal_loss_pct, buy_fee_rate, sell_fee_rate` | amount、amount、amount | 本金亏损阈值为 (0,100] 人类百分数。买卖费率由各自明填的 0～5% 精确除以 100 一次 |
| `model_basis` | basis | [固定规则](../modules/trading/SIMULATION.md#model)、来源、程序及算法版本、量价精度、原费率与单位、量化及直接成交假设 |
| `member_revision, member_count, cancel_basis?, deletion_state` | rev、n、basis?、TEXT | 原成员修订、正数、实际取消时的范围和效果、整任务正文状态 |

模型按 `(BACKTEST,TASK_MODEL,task_id)` 定位，原条件全批一份。按交易对、数据集、创建时点及任务身份查。与[全部子项及一份任务引用](../modules/backtest/TASK.md#register)同次登记。按原修订逐一核完整成员、顺序、取消、唯一结局和封闭证明派生整批结束。失败及取消也可可靠终结。缺页、未决或同数换成员不成立。单项取消不改兄弟项，整删不删原集或槽。

<a id="task-erasure"></a>

### 整批封闭与父任务删除

`deletion_state` 只取 `RETAINED / DELETING`。按[共同条件](../03-DATABASE.md#virtual-erasure)串行核父任务、成员修订、登记序、每个原序号、子项身份、源版本与实际结局，按任务另核持久引用及其释放。先证全体可靠终结，再一次封闭，禁止重领、取消、复制、新读写和引用。未清完前 `member_count` 与 `member_revision` 仍对应核准全集，不能改为剩余数或按残余行重新派生结局。

由同一任务唯一在办的 [DELETE_TASK](#task-receipts) 核完整计划及剩余。按原域、动作和规范任务键约束在办唯一，含待核占用。最后子项清除、父行整删、专属清零与保留项末验、进度精简及成功回执同事务。任一步失败整体回滚本次事务。删除后核原创建及删除效果，不复用内部身份，不回退槽的登记序。原独立数据集与文件另办。

<a id="run"></a>

## 7　backtest_run　子项、统计与结果

存续行 29 列，14 列始终必填，带 `?` 的 15 列仅按原业务条件可空。无论是否已初始化，均须有原名称与配置、执行依据、四类计数及覆盖。未计时各计数为零并注明未计范围，不能以零证明覆盖完整。

| 字段 | 类型 | 约束及用途 |
| --- | --- | --- |
| `business_run_id, task_id, ordinal` | id、id、n | 子项主键，父任务外键及本人原顺序，序号为正 |
| `source_strategy_id, source_revision, source_name, config_basis` | id、rev、TEXT、basis | 原策略、修订、名称和独立固定配置，含节点、参数、格式与算法版本。无源级联或应用快照 |
| `phase, init_receipts?, execution_epoch?` | TEXT、basis?、rev? | QUEUED、ACTIVE、CLOSING、TERMINAL。实际初始化才同时具有参与回执和原执行代次，核原执行者、持有人及对应的 Strategy 执行身份 |
| `completed_through?, execution_basis` | us?、basis | 已证段界才有可靠位置。另存阶段、连续前序、版本与待核范围，不作跨进程续算点 |
| `buy_true_count, buy_false_count, buy_unknown_count, buy_not_evaluated_count` | n、n、n、n | 已证真、假、未知及确未计算各自累计，缺证和未决不混计 |
| `counted_round_key?, count_coverage` | key?、basis | 仅已计才有末次可靠轮键。覆盖含未初始化、不完整及原因，与[段内计数](../modules/backtest/RESULT.md#buys)和进度同次推进 |
| `cancel_basis?, cutoff_at?, terminal_at?` | basis?、us?、us? | 登记取消才有原范围与意图，不代替实际停止。仅正常到期以 E 作成绩截止。可靠终结记真实终结时刻，取消或失败按 `completed_through` 和执行依据列实际范围，不造估价截止 |
| `terminal_kind?, terminal_reason?, closure_evidence?` | TEXT?、TEXT?、basis? | 可靠终态才有完成、取消或失败及永久封闭证明，按实际给原因，核原执行停止、参与回执、原授予释放或从未授予。已初始化无成绩也须证明封闭 |
| `result_coverage?, unresolved_effects?, result_basis?` | basis?、basis?、basis? | 按实际列已证范围、缺口和未清影响。仅正常完成且有固定经济结果才有成绩依据，含本项原终结、版本、覆盖和准确引用。取消与失败无 `result_basis`，无成绩仍保事实 |
| `comparison_return?, comparison_max_drawdown?` | ratio?、ratio? | 仅正常完成时分别投影有据收益率与[回测最大回撤](../modules/portfolio/RISK.md#history)，随原结果核版本。各自缺证则该列空，取消或失败两列同空，真实零值仍可比 |

`(task_id,ordinal)`、`(task_id,source_strategy_id)` 分别唯一。按原任务顺序、阶段、执行和终态查。交易对取准确父任务并核原集和固定配置。按父任务的原集、内容及 `TASK`、`task_id` 定位持久引用，按本项 `business_run_id`、配置及执行资格核读权。[任务详情](../modules/backtest/TASK.md#progress)按同一读取修订核完整成员、原结局、覆盖、固定经济依据及各项投影。先全体[准确排序](../modules/backtest/RESULT.md#compare)再分页，不存永久名次。

初始化与最终引用分别用 `(BACKTEST,INIT,business_run_id)`、`(BACKTEST,FINAL,business_run_id)`。先核原授予、代次、回执和实际效果。[可靠终结](../modules/backtest/EXECUTION.md#finish)同次核准原成员、各方封闭、实际经济签收及适用结果。仅正常到期按[固定经济结果](PORTFOLIO.md#capital)核 FINAL。取消和技术失败不生成成绩，能构造键也不得推定已成。已初始化项仅登记取消后中断，按原事务核终态，确证未成且封住旧写后记中断失败。保原结局和实际范围，不随文件删除失效，不允许单删。

<a id="run-erasure"></a>

### 逐项核准与整行清除

按父任务的 [删除状态](#task-erasure) 和[原操作](#task-receipts)核本项，无单独删除状态。封闭前逐项验证 `TERMINAL`、真实结局、`closure_evidence`、旧执行及事务停止、读者退出及迟到路径。已初始化的项按原持有人、执行代次、参与回执及永久封闭证明核实际放槽。未领取消须证从未授予，不造初始化或行情截止。已初始化取消必须核实际账和签收，不能套用失败例外。初始化后失败不能冒充未领取消。当前槽、最近一次释放或总数均不能证明各项。

先按真实依赖清各方专属明细与无用引用。每个子项自身的固定配置、统计、分数及证明随本行一次删除。按原 `ordinal` 和运行身份稳定推进，已证连续前序与存续行恰好覆盖核准全集且互斥。片内检查预期行、受影响键和实际结果，核同数换项、换序及无据缺行。未删行所有业务约束不变，不清空字段，不分批改写结局。可靠失败的项只有专属账不完整可适用[清理例外](../03-DATABASE.md#lifetime)。

<a id="backtest-slot"></a>

## 8　BACKTEST_SLOT　全程序一个历史执行位置

Backtest 独写 [system_data](../03-DATABASE.md#system-data) 的 `(BACKTEST_SLOT, GLOBAL)`。固定一行，初始空闲，`lastQueueOrder` 为零，`revision` 为公用行修订。`owner_run_id` 占用时唯一对应原子运行，空闲为空。

`data` 仅含 `formatVersion, lastQueueOrder, executionEpoch, currentGrant, lastRelease`。登记序为非负 BIGINT，执行代次为正 BIGINT，精确字符串、受检递增。每次实际领取推进一次 `executionEpoch`，同次写入本项 `execution_epoch`。占用时唯一 `currentGrant` 固定原任务、子运行、交易对、执行者及本次授予依据，须与持有人和当前代次一致。空闲时无当前授予，保留代次。`lastRelease` 未释放过为空，只记最近的释放与封闭依据。整删前各子项分别核自己的永久封闭证明，删后按原操作查整批核准。不从槽还原逐项结局，不存历史列表。

**历史执行位置只占一行。** 跨币、跨任务全程序最多一个历史子运行。按 `queue_order, ordinal` 取最早合格项，旧授予和队头未明先核，不插队或按页面倒序领取。执行位置与数据库连接、线程、下载位置和文件互斥分别管理。

**登记和执行分别核验。** 登记按公用行原修订分配严格递增的顺序，不改在用授予和代次。对已授予的执行，推进、取消及释放须核 `owner_run_id`、`currentGrant`、`executionEpoch` 与本项原执行及参与回执的对应关系。仅有代次数值不能放行，公用行修订变化也不使现任失效。Strategy 自身执行 UUID、数据集获取代次及各方原效果键独立。清旧任务不删除槽，不回退 `lastQueueOrder`，不从存续任务重新起算。

**只按登记、授予和释放等真实变化写位置。** 正常每批登记一次，每个实际初始化的子运行领取和释放各一次。每段核原执行资格，不逐轮逐段刷新位置。无心跳、定时抢占、租约、续期或因让出资源转授。终结同事务只释放准确自有授予。未领取消不占槽，迟到回执不得影响后任。

**统一首装、初始化和异常处理。** 可信首装及本人主动初始化的最后事务预建空闲位置，初始登记序为零，保合法修订。主动初始化须先停止旧业务、清库和清受管文件，最后事务由 Backtest 先建空闲位置，Trading 再建[全实盘固定影响行](TRADING.md#impact)，最后由 Account 建 `ACCOUNT_BINDING / GLOBAL = UNBOUND`。可靠成功才提示并退出，失败或未知不自动重试。普通启动核三处，缺槽、冲突或资格未明不补建、不猜空闲、不接管。先核原领取、原事务、实际执行及终结。

1. [共同锁序](../03-DATABASE.md#locks)下只短用槽。登记递增顺序，领取按顺序和序号，原操作在先，锁后以新语句重核持有人、实际队头、取消及版本，仅原授予可初始化、推进和释放。槽不等于线程、连接或文件锁。
2. `dispatchHistory` 在[资源上限](../02-SYSTEM.md#resources)内给必要实时工作留余量。更早保护不足释放重取。大计算及文件在短事务外。等原事务和旧执行停止，按[原结果](../03-DATABASE.md#unknown)核同一连接提交的实际分量。原授予不明不能移交。
3. 封闭终结与释放按实际本项一次完成。清历史不删槽、不借当前槽覆盖旧证明。

<a id="verify"></a>

## 数据验收

- 并发登记和领取跨币任务，核严格登记序、单授予、单初始根、取消优先及原提交未知。切断文件同步、目录移动、整集登记和引用释放，逐一核实际内容及保护。甲持 105 代时登记乙，甲仍可按原资格提交。甲释放且乙取得 106 代后，甲迟到的提交、取消、释放及清理均不能改变乙。删除队尾任务再登记不能复用旧号。
- 在整段计数、经济回执、终结、分片清理前后中断，核无重复、无错放，任务与原集可分别清理。验证超大集合按全体比较和稳定分页，空值、零值、同分及已删项分开。
- 同一集甲任务两项、乙任务一项，排队即两份持久引用。另开短读。甲首项终结只放自己的槽，关短读也不解除任务引用。甲全体终结且正式依赖解除才放甲引用，重放不再写，删甲不动乙。实测重复块、等长缺秒、移动后未提交、提交丢响应和受管文件被替换。
- 一段内同笔从建仓到清仓，核每笔实际成交、费用、分配、经济签收和精确余数均可逐项还原。核同数换成员、异用途同号及未知释放不会串用成绩。另测删除中任一必填列改空须失败。已删项无行且有已证前序，查不到原行又无可靠进度则待核。末验后原父子行均为零，核原回执仍能对照成员及顺序，不能复查每项结局。
