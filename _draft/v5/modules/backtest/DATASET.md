# Backtest｜独立数据集与历史输入

[功能目录](README.md#functions) · [查看数据集](#list) · [创建独立历史数据集](#create) · [核验并发布完整数据集](#publish) · [整理数据集名称和说明](#metadata) · [取得固定历史输入](#access)

[路径与原操作](README.md#http) · [保存与引用](../../database/BACKTEST.md#dataset) · [清除正文](CLEANUP.md#body)

<a id="list"></a>

## BT-01　查看数据集

GET `D` 按窗口交易对列本地登记。可选 `saveState,bodyState,includeDeleted=false,cursor,limit`，按创建时点、身份倒序。GET `D/{datasetId}` 取同一集的详情，缺口、块和受限原因过多按原修订分段。列表不展开大清单。

| 读值 | 本人看什么 |
| ---|---|
| `datasetId,symbol,name,description?,metadataRevision` | 以身份选取，同名分别显示创建时间、范围和短标识 |
| `fromUs,toUs,coveredRanges,missingRanges,source,quality` | 原请求对应 `start_at,end_at`，仍按 UTC 微秒传输。列实际连续位置、未齐或冲突范围、来源及承接价 / 无价情况 |
| `saveState,bodyState,bodyRevision,contentIdentity?,lastCheckedAt` | 原保存结局、现有可读性和核实时间分别展示 |
| `rowCount,byteCount,waitingForDownload?,referenceRevision,restrictions,operationId` | 仅给已证行数和字节，等候标记只在保存中且本进程可核时给出、当前引用或读者的阻删原因、原创建操作。未证的剩余字节标未知 |

`SAVING` 对应暂存 `STAGING`，成功 `READY` 才有可用 `AVAILABLE`，失败 `FAILED` 在 `PARTIAL` 下列实际可核的残留和范围，可能为空。现状另分待核 `UNVERIFIED`、受损 `DAMAGED`、删除中 `DELETING`、正文已删 `DELETED`。只读本地状态，不遍历全盘。可选提示仍须[实际检查](#access)。下载进度、游标及临时页只在内存。重启核原保存和文件现状，不能把页游标或落盘字节推算成可信断点。

<a id="verify-list"></a>

**验收**

甲乙同名同段。甲已保存后文件失踪，乙仍在获取。核实后甲显示 READY 与 DAMAGED，保原成功时间，乙显示自己的覆盖，两者均不能登记测试。清甲正文后默认列表隐藏甲，按原身份仍能解释清理结局。

<a id="create"></a>

## BT-02　创建独立历史数据集

POST `D`，`target.action=CREATE_DATASET`，目标为本窗口的新集，`payload={name,description?,fromUs,toUs}`。本人核准确范围和预计秒数后提交。名称去两端空白后非空。时间为整秒对齐的 UTC 微秒，显示上海时刻并注明右端不含。要求 `fromUs < toUs ≤ 已证结束秒的右边界`，预先以宽整数算差及秒数，拒绝精度损失、溢出或未来秒。说明已知资源限制，不设总天数上限。

1. `registerDataset` 在全程序同一下载登记入口串行办理。先按[原操作](README.md#receipt)核已有登记，已登记只查原进度。新建时核[队列和磁盘上限](../../system/RESOURCES.md#capacity)。队列满或空间不足返回 503 并说明原因，未接纳不占文件域。通过后留出本次队列位置，一次登记数据集、独占文件域、保存操作、执行代次、来源计划及质量范围。`acquisitionId` 复用本次 `datasetId`，仍核本次需求和原操作。确认提交成功后，按原身份交入进程内队列一次，再办理下一份新登记。返回原键、集身份和已登记部分。换窗口、关闭页面不停止。

   提交未明时保留位置，先核原事务，核清前暂停后续新下载登记。确证登记失败才释放预留位置。已提交而入队中断时，本进程先核原身份是否已入队或开始执行，仅对确未交入且仍可执行的原登记补入一次。进程已停止则按[发布与中断](#publish)处理，重启不续传。

   登记入口的串行范围到入队为止。事务内不等队列。网络请求、下载及文件写入均在该入口外执行。

2. 在登记入口外，全程序按登记顺序串行下载，等候项在 `SAVING` 进度中注明等待。一次只执行一份，从首取到发布或中断收束，不占回测历史槽，可与一个历史子运行并行。`saveOriginal` 在事务外按[独立获取](../market/INPUT.md#dataset)调用 `prepareAcquisition`，带原范围、来源政策、字段及预算。仅本次执行使用 `readAcquiredPage` 的游标，受限显示确知等待与原因。
3. 逐页核对并写到本次独占临时目录，可按段报告实得范围。已写且核对的页释放 `releaseFixed`。不能用其他集或普通缓存补空。完整后[一次发布](#publish)，结束按原键 `releaseAcquisition`，不释放他人引用。

<a id="verify-create"></a>

**验收**

已结束至 10:00:01 时 [10:00:00,10:00:01) 是一秒，空段、微秒偏移或含下一未完秒拒绝。提交后断线，同操作只见一套获取。本人另建同段使用独立身份和文件，排到后再获取。两个交易对同时申请，甲已提交但暂未入队时，乙不得先入队。甲入队后即可登记乙，不必等甲下载完成。进程中断含等候项均按[发布结果](#publish)核实，不自动重下。

<a id="publish"></a>

## BT-03　核验并发布完整数据集

`publishDataset` 共用[整集清单](../../database/BACKTEST.md#block)及[文件约束](../../03-DATABASE.md#lifetime)。同一集的写入、发布和清理互斥。后端只在独占受管域操作，拒绝链接、路径替换、跨设备发布和覆盖。文件读写、同步及校验不持库锁。

1. **核内容。** 对原固定块逐秒按[规范行](../market/INPUT.md#normalize)核交易对、原时间与单位、OHLC、两币量额、主动买两项、笔数、价格类型、质量、完成和来源修订。首尾及块间精确相接，核重复、量价与零成交语义。保留真实无新价，缺行不得补成零量。复制完整页，按固定格式编码，计算实际字节及校验。
2. **核整集。** 在临时目录有界复读全部块及清单，核对来源、范围、顺序、格式、长度、校验和质量。同步文件及必要目录，关闭写句柄。下载进度仅供显示，块序和游标只在本次执行内有效。正式清单文件含全部成员、受管相对名、原序、来源、格式、文件头、校验算法和完成依据。逐块以区间秒数复算应有行数，再核实际每秒，等长缺秒或重秒也拒绝。
3. **一次发布。** 核本集、代次及旧写已封，在同一文件系统无覆盖地把完整目录移到正式位置，同步必要目录。短事务复核身份和版本，一次登记清单身份、版本、汇总及整集校验依据、块索引、内容身份、READY、AVAILABLE 和原成功回执。只有可靠提交并核实正文后才允许新读者使用。
4. **中断。** [先查原提交](../../03-DATABASE.md#unknown)，核准确目录、内容和旧执行停止。已发布保成功，正文失证按待核或受损限制使用。确认未发布即 FAILED，保原因和可证残留，由本人重新下载。即使目录已移动也不凭文件补发。结果未明先封住发布与删除，待原结局明确再分类。残留只按[本人清理](CLEANUP.md#body)处理。

<a id="verify-publish"></a>

**验收**

首尾少一秒或块间重复即拒绝发布。真实零成交秒可保存。半途断开、目录已移动但确认未提交均失败。提交成功丢回执保同一成功结果。已发布文件损坏限制使用。任何情况均不自动重下或覆盖。

<a id="metadata"></a>

## BT-04　整理数据集名称和说明

POST `D/{datasetId}/metadata` 使用[普通保存](../../02-SYSTEM.md#edit)。传 `symbol, expectedRevision, payload={name,description?}`。预期版本取本集 `metadataRevision`。新名称去两端空白后非空，允许同名。说明省略保留原值，空串清空。成功直接返回 `datasetId, name, description?, metadataRevision, changedFields[]`。

`updateMetadata` 在同一事务核本人权限、交易对、集身份、可写状态及元数据修订。保存中、失败或受损仍可整理，删除中及已删拒绝。实变只更新显示信息和元数据修订，等值不涨修订，`changedFields` 为空。不接受路径、范围、来源或内容变更，不触发获取。版本冲突返回 409，保留有权的输入。失败或结果不明时由本人用 [GET 详情](#list) 重读比较，不查回执或自动再存。

<a id="verify-metadata"></a>

**验收**

改名后旧任务仍定位相同内容，旧元数据修订再保存须重读。断线前实变一次，重读只显示当前名称及修订。等值不涨修订。原保存操作不变，无编辑回执。只改显示名不使相同内容的测试选择失效。

<a id="access"></a>

## BT-05　取得固定历史输入

`checkInput(datasetId,contentIdentity,range,fields,version)` 返回可用性、实际覆盖、质量、限制及依据修订。核 READY 且 AVAILABLE、原格式和身份、清单、可读授权及所需块。预览与确认均有界实查，预览不留队列引用。检查后实质变化须重核。确认时按[整批登记](TASK.md#register)建立每个子项的 `acquireReference`。

- 短读、预览和检查仅在本进程登记[准确读者](../../database/BACKTEST.md#reference)，在同一文件保护内核原头、授权、文件身份、准确区间及偏移后开读，登记实际句柄，不为短读写持久引用。锁外逐块核字节、修订和接缝。发现异常立即停用，由合法处理路径登记影响范围。预览只能返回检查结果，不能自修文件。
- `readHistory(reference,position,knownThrough,cursor,limit)` 只交获准的有界固定页给 Market，绑定内容版本、块号、偏移、用途与可知边界。无实际接收证据时明确 `HISTORICAL_AVAILABLE_AT_CLOSE`。不交路径，不得让整页未来值进入[历史位置](EXECUTION.md#clock)。
- 句柄关闭后释放本读者。子项可靠结束、正式原值已独立保全且确无依赖，才 `releaseReference`。未决、独立读者、存续的原据依赖和未证停止的旧句柄分别阻删。原释放未知查原键。持久引用按原集、内容、消费类别和原子项查。可靠释放同时记 `released_at`、依据及推进原集引用修订，重复释放不再写。只有时间、没有依据或引用失踪均不能当已释放。

<a id="verify-access"></a>

**验收**

两个子项共用一集，首项结束只放本项。次项排队、预览尚在读或唯一判断依据仍在文件时不能清。确认后替换同长文件，实读须拦截，不能继续用上次“可用”提示或用新下载补足。
