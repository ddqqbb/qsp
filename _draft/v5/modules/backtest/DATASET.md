# Backtest｜独立数据集与历史输入

[功能目录](README.md#functions) · [查看数据集](#list) · [创建独立历史数据集](#create) · [核验并发布完整数据集](#publish) · [整理数据集名称和说明](#metadata) · [取得固定历史输入](#access)

[路径与原操作](README.md#http) · [保存与引用](../../database/BACKTEST.md#dataset) · [清除正文](CLEANUP.md#body)

<a id="list"></a>

## BT-01　查看数据集

GET `D` 按窗口交易对列本地登记。可选 `saveState,bodyState,includeDeleted=false,cursor,limit`，按创建时点、身份倒序。GET `D/{datasetId}` 取同一集的详情，缺口、块和受限原因过多按原修订分段。列表不展开大清单。

| 读值 | 本人看什么 |
| ---|---|
| `datasetId,symbol,name,description,metadataRevision` | 以身份选取，同名分别显示创建时间、范围和短标识 |
| `fromUs,toUs,coveredRanges,missingRanges,source,quality` | 原请求、实际连续位置、未齐或冲突范围、来源及承接价 / 无价情况 |
| `saveState,bodyState,bodyRevision,contentIdentity?,lastCheckedAt` | 原保存结局、现有可读性和核实时间分别展示 |
| `rowCount,byteCount,referenceRevision,restrictions,operationId` | 实存进度、当前引用或读者的阻删原因、原操作。未证的剩余字节标未知 |

`SAVING` 对应暂存 `STAGING`，成功 `READY` 才有可用 `AVAILABLE`，失败 `FAILED` 可有零至多块 `PARTIAL`。现状另分待核 `UNVERIFIED`、受损 `DAMAGED`、删除中 `DELETING`、正文已删 `DELETED`。只读本地状态，不遍历全盘。可选提示仍须[实际检查](#access)。

<a id="verify-list"></a>

**验收**

甲乙同名同段。甲已保存后文件失踪，乙仍在获取。核实后甲显示 READY 与 DAMAGED，保原成功时间，乙显示自己的覆盖，两者均不能登记测试。清甲正文后默认列表隐藏甲，按原身份仍能解释清理结局。

<a id="create"></a>

## BT-02　创建独立历史数据集

POST `D`，`target.action=CREATE_DATASET`，目标为本窗口的新集，`payload={name,description?,fromUs,toUs}`。本人核准确范围和预计秒数后提交。名称去两端空白后非空。时间为整秒对齐的 UTC 微秒，显示上海时刻并注明右端不含。要求 `fromUs < toUs ≤ 已证结束秒的右边界`，预先以宽整数算差及秒数，拒绝精度损失、溢出或未来秒。说明已知资源限制，不设总天数上限。

1. `registerDataset` 按[原操作](README.md#receipt)一次登记数据集、独占文件域、原 `acquisitionId`、执行代次、需求及进度。返回原键、集身份和已登记部分。保存未证仍列待办。换窗口、关闭页面不停止。
2. `saveOriginal` 在事务外按[独立获取](../market/INPUT.md#dataset)调用 `prepareAcquisition`，带原范围、来源政策、字段及预算。仅按同次获取的准确游标 `readAcquiredPage`，记已得待存与尚未请求两类范围。受限显示确知等待与原因，不占历史槽。
3. 每页按[发布](#publish)交接。原计划允许时可取尚未取得的下一页。已取得的内容不可证不能重下载、读别集或普通缓存拼回。结束按原键 `releaseAcquisition`，不释放他人引用。

<a id="verify-create"></a>

**验收**

已结束至 10:00:01 时 [10:00:00,10:00:01) 是一秒，空段、微秒偏移或含下一未完秒拒绝。提交后断线，同操作只见一套获取。本人明确另建同段产生独立身份、文件及本次新获取。

<a id="publish"></a>

## BT-03　核验并发布完整数据集

`publishBlock` 与 `publishDataset` 共用[块登记](../../database/BACKTEST.md#block)及[文件约束](../../03-DATABASE.md#lifetime)。先核独占数据根和同一数据集文件互斥，后取短事务。文件读写、同步及大计算不持库锁。路径全由后端在受管域生成并核实际对象，拒绝链接、路径替换、跨设备发布和覆盖。

1. **核内容。** 对原固定块逐秒按[规范行](../market/INPUT.md#normalize)核交易对、原时间与单位、OHLC、两币量额、主动买两项、笔数、价格类型、质量、完成和来源修订。首尾及块间精确相接，核重复、量价与零成交语义。保留真实无新价，缺行不得补成零量。复制完整页，按固定格式编码，计算实际字节及校验。
2. **先落预期。** 短事务锁原获取及头，核代次、下一序号、范围及版本。登记不可改的内容证明、相对名、暂存名、字节与下一位置。命中原序号必须完整一致。登记结果未知不动文件。
3. **再落文件。** 独立暂存，核实写入、长度及全部字节，同步文件，在同一文件系统无覆盖发布并同步必要目录。已存在须能证明同一对象和完整原内容。闭句柄后短事务重核原依据，同记可靠块、连续进度和下一位置。文件互斥持至本次登记尝试结束。原登记确定才 `releaseFixed`，释放未知核原引用。
4. **整集发布。** 有界复核实际块，清单同样可靠发布。固定币对、范围、格式、全部有序成员、长度、校验、来源、质量及完成依据。原获取成功、覆盖精确且无待存块，短事务重核不可变成员、封闭及版本，同记内容身份、READY、AVAILABLE 和原成功回执。不能凭行数、总字节或获取完成提前开放。
5. **断电。** `reconcileSave` 在[原结果核清](../../03-DATABASE.md#unknown)下核数据身份、旧执行、句柄、原事务、预期、清单及文件。仅能证明同一原内容才补原登记或接原暂存。已证无法继续记 FAILED，保实际残留和原因。未知继续封住相关写入和删除，心跳消失或换代不能证明句柄关闭。

<a id="verify-publish"></a>

**验收**

两块各 60 行却重复边界一秒、缺末秒，拒绝发布。零成交秒有可靠记录可以保存。文件已同步、登记答复丢失，先核原块，不产生第二块。清单改名后目录同步未证即断电，不能先公布 READY。损坏与路径越界分别报告，禁止自动覆盖。

<a id="metadata"></a>

## BT-04　整理数据集名称和说明

POST `D/{datasetId}/metadata`，`UPDATE_METADATA`，带预期元数据修订、完整新名称及可选说明。`updateMetadata` 仅在本人有权、未封删且修订仍合时更新显示字段和回执，等值 NO_CHANGE。保存中、失败或受损也可整理。不得传路径、改原范围、来源、内容身份或触发获取。删除中及已删拒绝。

<a id="verify-metadata"></a>

**验收**

改名后旧任务仍定位相同内容，持旧元数据修订的第二次改名需重读。等值不涨修订。只改显示名不使相同内容的测试选择失效。

<a id="access"></a>

## BT-05　取得固定历史输入

`checkInput(datasetId,contentIdentity,range,fields,version)` 返回可用性、实际覆盖、质量、限制及依据修订。核 READY 且 AVAILABLE、原格式和身份、清单、可读授权及所需块。预览与确认均有界实查，预览不留队列引用。检查后实质变化须重核。确认时按[整批登记](TASK.md#register)建立每个子项的 `acquireReference`。

- 实读也须登记[准确读者](../../database/BACKTEST.md#reference)，在同一文件保护内核原头、授权、文件身份、准确区间及偏移后开读。锁外逐块核字节、修订和接缝。发现异常立即停用，由合法处理路径登记影响范围。预览只能返回检查结果，不能自修文件。
- `readHistory(reference,position,knownThrough,cursor,limit)` 只交获准的有界固定页给 Market，绑定内容版本、块号、偏移、用途与可知边界。无实际接收证据时明确 `HISTORICAL_AVAILABLE_AT_CLOSE`。不交路径，不得让整页未来值进入[历史位置](EXECUTION.md#clock)。
- 句柄关闭后释放本读者。子项可靠结束、正式原值已独立保全且确无依赖，才 `releaseReference`。未决、独立读者、存续的原据依赖和未证停止的旧句柄分别阻删。原释放未知查原键。

<a id="verify-access"></a>

**验收**

两个子项共用一集，首项结束只放本项。次项排队、预览尚在读或唯一判断依据仍在文件时不能清。确认后替换同长文件，实读须拦截，不能继续用上次“可用”提示或用新下载补足。
