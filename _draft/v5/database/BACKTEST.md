# Backtest｜数据集、任务与唯一历史槽

[功能目录](../modules/backtest/README.md#functions) · [字段](#ownership) · [数据集](#dataset) · [文件块](#block) · [引用](#reference) · [操作](#operation) · [任务](#task) · [子运行](#run) · [历史槽](#backtest-slot) · [验证](#verify)

<a id="ownership"></a>

## 1　字段与关系

仅 Backtest 读写本卷私有表。数据集与任务能各自保留，原文件归 Backtest。Strategy、Trading 和 Portfolio 以同一 `(BACKTEST,business_run_id)`、交易对、版本和业务原键通过公开方法参与。固定配置、成绩和必要原据不硬连可改删的策略或文件正文。

- 依[共同数据](../03-DATABASE.md#schema)，`id` 为 UUID，`us` 为 UTC Unix 微秒 BIGINT，时长用正微秒 BIGINT，`rev` 为正 BIGINT 修订，`n` 为非负 BIGINT。序号从 1 起，先查范围再运算。`amount` 为无损 NUMERIC，`ratio` 用整数分子与正整数分母。币、交易对、名称、受限状态用 TEXT，布尔为 BOOLEAN。`?` 仅所列条件可空，未列默认非空。
- `key` 为有类型的非空原键，组合展开成确定列。`basis` 为带格式版本和列明成员的 JSONB，按[原值规则](../03-DATABASE.md#values)拒绝重复键和有损转换，排他、关联、检索及排序键独立成列。同寿命子项按主键或完整复合外键约束。跨寿命保独立身份与必要原据，禁止连带删除。
- 各行核实际业务对象和来源和适用修订。未知用知识状态、原因、范围和原证据表示。可清正文须有明确封闭和保留状态，最小存根不伪装可运行、可复制或完整历史。索引按下列方向核执行计划，已有唯一索引不重复建。

<a id="dataset"></a>

## 2　backtest_dataset　一次原获取与保存结局

[保存](../modules/backtest/DATASET.md#create)按 `dataset_id id` 主键。`save_operation_id id` 在 DATASET 域唯一，`acquisition_id id` 唯一。它们与服务端分配的独立文件域同次登记。同名同区间允许另建。

| 列 | 约束 |
| --- | --- |
| `symbol,base_asset,quote_asset,name,description?` | 规范 USDT 现货、非空名称，可无说明。只整理后两项 |
| `from_us,to_us,created_at` 为 us | 整秒半开请求不可改，至少一秒，原创建时间与来源时点分开 |
| `save_state,body_state` | 按[双状态](../modules/backtest/DATASET.md#list)约束。原成功须有已证全覆盖和发布，删除不改原结局。保存中不能删 |
| `metadata_revision,body_revision,reference_revision,execution_epoch` 为 rev | 显示、文件现状、真实引用和执行代次分开。只在各自实变时推进 |
| `source_plan,progress,quality` 为 basis | 来源、格式、字段、预算、已知范围与行数、字节、缺口和限制。下载进度仅供显示，临时目录按原集与获取身份隔离 |
| `content_identity? key,manifest? basis,closure? basis` | 仅已发布有内容身份。清单列全体原块、次序、长度、校验、覆盖与完成依据。封闭后保原保存结果、必要质量及删除依据 |

按交易对、保存或文件状态、创建时间和身份查。下载通过进程内有界队列按登记顺序串行执行，`progress` 内的等候标记供页面读取，开始下载即清除。中断后按[原发布结果](../modules/backtest/DATASET.md#publish)核实，不用队列恢复下载。发布后内容不可替换。清正文不删原身份，移除无用清单和进度，独立保有原范围、来源、内容与质量依据和必要回执。

[整理名称与说明](../modules/backtest/DATASET.md#metadata)与本集封删按原身份互斥。先核可写及 `metadata_revision`，实变仅写相应显示字段并递增该修订。不改 `save_operation_id`、文件、内容身份、引用或任务快照，不写 `backtest_operation`。

<a id="block"></a>

## 3　backtest_dataset_block　已发布清单成员

主键 `(dataset_id id,block_no n)`，归准确原集。文件身份唯一，原集内按起秒索引。原获取、固定块及内容键、格式与内容修订、`from_us,to_us`、`row_count,byte_count`、校验值与算法、受控相对名、质量、整集发布依据、清理证据按[发布规则](../modules/backtest/DATASET.md#publish)保有。

- 同一序号只接同一内容。区间不重叠、落在原集内，发布全体时连续，行数等于秒数且实际逐秒核验。序号、原范围、校验和路径均不能独立授权覆盖。
- 与完整清单及 READY 同次登记。仅供发布后的定位、验证与清理，文件写入和同步在库锁外。失败残留由原集独占目录与操作范围定位。清理已证且必要依据独立后才移除。

<a id="reference"></a>

## 4　backtest_dataset_reference　持久依赖与短读者

`(dataset_id,content_identity,consumer_kind,consumer_key)` 非空主键。内容身份与原集核对。`consumer_kind` 区分子运行、实际读者和仍持有证据的使用者。排队项必有准确任务及子项，读者必有实际读者键。另存 `symbol,from_us,to_us,fields,dependency,execution_ref,acquired_at,state,release_at?,release_basis?`。字段、实际依赖、执行及句柄证据为 basis 或稳定原键，区间和时点用 us。仅已证释放才有末两值。

按原集、状态与反向消费方索引。获取及释放与头引用修订同次生效。[开读](../modules/backtest/DATASET.md#access)与封删互斥，权限不得超过原范围，逐块核版本。实际句柄结束、原写封闭及依据独立分别核。引用解除后保所需释放证据，不能依靠内存计数清未决。

<a id="operation"></a>

## 5　backtest_operation　原操作与清理进度

`(operation_domain,operation_id id)` 主键。DATASET 限创建与正文删除，TASK 限登记、取消及整批删除。按交易对、目标与未完状态查。`action,symbol,target_key,command,expected_revision?,confirmation?,status,parts,observed_at,revision` 分别存动作、原对象或创建前目标、规范内容、适用修订与确认、[原状态](../modules/backtest/README.md#receipt)、各方实际效果及回执、可靠时点和修订。命令、确认及分量为 basis。未决保原进度、影响和旧路径，不能换目标重用。

仅清理操作持 `delete_scope,preserve_basis,delete_phase,delete_progress`。存完整成员及版本、保留计划、封闭、已证片、下一稳定键与未决，依[共同事务](../03-DATABASE.md#lifetime)及[文件清理](../modules/backtest/CLEANUP.md#body)分别办理。完成后缩至可核同键内容、原结局、防重与释放证明。不能借保留操作重建已删成绩。

<a id="task"></a>

## 6　backtest_task　整批公共条件

`task_id id` 主键，原 TASK 创建操作与 `queue_order n` 各唯一。按交易对、数据集、创建时间及身份查，领取按可靠登记序。与[全部子项及引用](../modules/backtest/TASK.md#register)同次登记。

| 固定列 | 取值与用途 |
| --- | --- |
| `symbol,created_at,dataset_id,content_identity,input_basis` | 准确原集、实际清单依据、版本、质量及可知假设。内容独立保全后不依赖文件存在 |
| `from_us,to_us,interval_us,schedule_anchor,schedule_revision` | 测试区间、正微秒间隔、起点 A、计划修订。按[历史钟](../modules/backtest/EXECUTION.md#clock)核范围和点数 |
| `initial_usdt,budget,target_capacity,principal_loss_pct,buy_fee_rate,sell_fee_rate` | 前两项正 USDT amount，容量正 n。本金亏损阈值为 (0,100] 人类百分数 amount，必填。两项费率为计算比例 amount，保原百分数及转换依据 |
| `model_identity,model_basis` | 原键与[固定规则](../modules/trading/SIMULATION.md#model)的全部输入、版本、能力、精度来源和假设。无真实账户 |
| `member_revision,member_count,cancel_basis?,end_basis?,deletion_state` | 原成员版本及正数、实际取消范围与效果、全体可靠终结依据、清理状态。任务阶段从全体派生 |

原公共参数只一份。单项停止不改其他项。整删后只保必要原据，原数据集和槽不随之删除。

<a id="run"></a>

## 7　backtest_run　子项、统计与结果

`business_run_id id` 主键，`task_id id` 指向本任务。`(task_id,ordinal)`、`(task_id,source_id)` 分别唯一。按任务原序、队列阶段、原执行及终态查。源为独立固定输入，不能级联源库。

| 字段组 | 条件 |
| --- | --- |
| `symbol,ordinal,source_id,source_revision,source_name,config_basis` | 与父币相同，正序号。完整节点、参数、格式与算法版本按原配置保全，不另建 Strategy 应用快照 |
| `phase,init_key?,init_receipts?,execution_epoch?,grant_revision?,reference_key` | QUEUED、ACTIVE、CLOSING、TERMINAL。初始化键为 id，有值唯一。执行代次和授予修订为 rev，回执 basis 同记关联的 Strategy 执行身份。只有实际初始化有完整授予、原执行者、代次和各方回执。未领可直接取消 |
| `completed_through?,execution_basis` | us 可靠段末边界及原执行、版本与待核键。普通位置、阶段和轮间计算留内存。中断只认可靠提交范围，无跨进程续算 |
| `buy_true,buy_false,buy_unknown,buy_not_evaluated,counted_round_key?,count_coverage` | 四个 n，有证空计数起步。原轮键仅已计才有。覆盖 basis 明示未初始化及不完整。与[段内计数](../modules/backtest/RESULT.md#buys)和段末进度同次推进。首成交和卖出从实际原据核 |
| `cancel_basis?,cutoff_at?,terminal_at?,terminal_kind?,terminal_reason?,closure_evidence?,result_coverage?,unresolved_effects?` | 意图与实际停止分开。截止和终结为 us。可靠终结才有完成、取消、失败之一及封闭证明，按实存未决范围。未启动不造截止行情 |
| `final_result_id?,result_basis?,comparison_return?,comparison_max_drawdown?` | 可靠结果身份有值唯一，固定各方成员、版本、原用途成交及经济引用。只投影收益率及[回测最大回撤](../modules/portfolio/RISK.md#history)两个有据 ratio 和修订，后者含适用截止及完整性依据，缺证为空。按[准确排序](../modules/backtest/RESULT.md#compare)同修订有界取全任务比较 |

原结果从[同一终结提交](../modules/backtest/EXECUTION.md#finish)取得。不可重写、单删或经独立文件删除而失效。整任务删除才清专属内容。

<a id="backtest-slot"></a>

## 8　BACKTEST_SLOT　全程序一个历史执行位置

Backtest 独写 [system_data](../03-DATABASE.md#system-data) 的 `(BACKTEST_SLOT, GLOBAL)`。固定一行，初始空闲，`lastQueueOrder` 为零，`revision` 为公用行修订。`owner_run_id` 占用时唯一对应原子运行，空闲为空。

`data` 仅含 `formatVersion, lastQueueOrder, grantRevision, executionEpoch, currentGrant, lastRelease`。登记序为非负 BIGINT，授予修订与执行代次为正 BIGINT，精确字符串、受检递增。占用时唯一 `currentGrant` 固定原任务、子运行、交易对、执行者、原授予及代次，须与持有人和子项一致。空闲时无当前授予。`lastRelease` 未释放过为空，仅留最近一次释放与封闭依据，各子项另有永久封闭证明。无历史列表。

**历史执行位置只占一行。** 跨币、跨任务全程序最多一个历史子运行。按 `queue_order, ordinal` 取最早合格项，旧授予和队头未明先核，不插队或按页面倒序领取。执行位置与数据库连接、线程、下载位置和文件互斥分别管理。

**分开登记与执行版本。** 新任务只分配严格递增的登记序，核公用行原版更新，不改在用授予。固定原 `grantRevision`、`executionEpoch` 及持有人，分别与子项 `grant_revision, execution_epoch` 等核对。公用行版本变化本身不作执行失效依据。清旧任务不删除槽、不回退 `lastQueueOrder`，不从仍在库的最大登记号重新起算。

**只按登记、授予和释放等真实变化写位置。** 正常每批登记一次，每个实际初始化的子运行领取和释放各一次。每段核原执行资格，不逐轮逐段刷新位置。无心跳、定时抢占、租约、续期或因让出资源转授。终结同事务只释放准确自有授予。未领取消不占槽，迟到回执不得影响后任。

**统一首装、初始化和异常处理。** 可信首装及本人主动初始化的最后事务预建空闲位置，初始登记序为零，保合法修订。主动初始化须先停止旧业务、清库和清受管文件，最后事务先建空闲位置，再建 `ACCOUNT_BINDING / GLOBAL = UNBOUND`。可靠成功才提示并退出，失败或未知不自动重试。普通启动缺槽、冲突或资格未明不补建、不猜空闲、不接管。先核原领取、原事务、实际执行及终结。

1. [共同锁序](../03-DATABASE.md#locks)下只短用槽。登记递增顺序，领取按顺序和序号，原操作在先，锁后以新语句重核持有人、实际队头、取消及版本，仅原授予可初始化、推进和释放。槽不等于线程、连接或文件锁。
2. `dispatchHistory` 在[资源上限](../02-SYSTEM.md#resources)内给必要实时工作留余量。更早保护不足释放重取。大计算及文件在短事务外。等原事务和旧执行停止，按[原结果](../03-DATABASE.md#unknown)核同一连接提交的实际分量。原授予不明不能移交。
3. 封闭终结与释放按实际本项一次完成。清历史不删槽、不借当前槽覆盖旧证明。

<a id="verify"></a>

## 数据验收

- 并发登记和领取跨币任务，核严格登记序、单授予、单初始根、取消优先及原提交未知。切断文件同步、目录移动、整集登记和引用释放，逐一核实际内容及保护。 甲持有时登记乙，甲仍可按原授予提交，乙不能抢占。甲释放且乙领取后甲旧释放无效。删除队尾任务再登记不能复用旧号。
- 在整段计数、经济回执、终结、分片清理前后中断，核无重复、无错放，任务与原集可分别清理。验证超大集合按全体比较和稳定分页，空值、零值、同分及已删项分开。
