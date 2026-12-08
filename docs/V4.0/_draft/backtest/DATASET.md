# Backtest / DATASET — 独立历史数据集

> P04-1 DOCS_ONLY 完整功能候选稿；尚未正式迁移、独立审核或 Human 验收，全部工程 NOT_EXECUTED。固定编制父基线 c561b74d6cc3cdb7206c33a7fe00aeaafb216307，P03正式设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e不变。[当前授权与停点](../../06-WORKFLOW.md#checkpoint)。

Backtest 是独立历史数据集唯一创建、管理及正文删除 owner；Market 提供明确本次新获取和固定内容，不代存长期文件。无活动 REAL/Shadow、无任务及无真实凭据仍可创建、使用和管理数据集。任务/结果及 Shadow 完整设计留后批；不提供 Market/Shadow 另存、普通缓存转存、数据集内容编辑、修订链、跨币种复用或回测确认隐式创建。

<a id="functions"></a>
## 功能目录

HTTP 前缀 `/api/backtest/{symbol}`；下列路径均相对此前缀。内部方法为 Backtest owner 内部调用，不增加跨 owner Java 公开接口组。固定输入交接直接使用 Market 现有 [MK-17][mk17] / [MK-16][mk16]。

| 功能 | Method / 路径或调用入口 |
| --- | --- |
| [BT-01 查询数据集列表](#bt-01) | GET /datasets |
| [BT-02 查询数据集详情](#bt-02) | GET /datasets/{datasetId} |
| [BT-03 明确创建及登记保存](#bt-03) | POST /datasets |
| [BT-04 原内容获取、可靠保存与接续](#bt-04) | 内部 saveOriginal / reconcileSave |
| [BT-05 修改名称和说明](#bt-05) | POST /datasets/{datasetId}/metadata |
| [BT-06 固定输入合法性、活动引用及读取](#bt-06) | 内部 checkInput / acquireReference / readHistory / releaseReference |
| [BT-07 数据集正文删除预览](#bt-07) | POST /datasets/{datasetId}/delete/preview |
| [BT-08 确认删除及失败部分清理](#bt-08) | POST /datasets/{datasetId}/delete |
| [BT-09 查询原操作结果](#bt-09) | GET /dataset-operations/{operationId} |

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 作用域、安全 | 显式规范化 symbol、实际允许的 USDT Spot 交易对（不把 BNB 公共估值需求当业务交易对）；后端核实际 datasetId 原归属；列表、点读、操作、引用均不跨 symbol。数据集不是运行，不造 scope、Account 或真实资金字段。读写遵循[共同HTTP][http]及[本机会话][security]；POST JSON、精确同源 Origin、session、CSRF；GET/HEAD 不触发获取、文件修复、状态推进或核查写。 |
| 精确类型 | Id/Revision/Cursor、TimeUs/IntegerText/Decimal、Range、Reason/Gap、Page、OperationView 沿 SYSTEM；时间为UTC Unix微秒、半开；绝不以显示时区、JS Number、默认0或最大ID代真实值。所有数量/字节/位置计数无损。 |
| 原操作 | operationId 按 Backtest 数据集原操作域唯一，绑定 kind、symbol、准确目标、规范内容、适用修订及本人确认依据。同键同内容优先返回原可靠效果或实际未决，异内容409；生成datasetId/acquisitionId由服务端在原可靠登记确定，不靠浏览器重送重建。原结果与当前可用性分开。 |
| 资源 | 复用程序级共享有界后台资源，实时必要工作优先；无活动历史槽也可保存/查询。分块、分页、解码、文件IO、来源请求及大校验在数据库短事务之外；不为每集建线程池、逐秒任务或专属获取平台。历史块64MiB及分页100均为原待验初值，计实际解压及对象开销，全程序共同预算优先。 |
| 读取及界面 | 普通GET/HEAD只读已有管理信息/证据；后台已授权保存、核查及清理独立推进，关页不取消。前端按当前 symbol 维护至多一个同资源GET在途，有界退避，显示实际最近读取时间；刷新、重挂、会话重配不重提未知、不触发下载；无需新增SSE。 |

原批准：V3 [BACKTEST §2及§3.1](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md)、[SIMULATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md)、[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)；现行替代及承接：[R06][r06]、[R07][r07]、[R10 Backtest][f03]、[数据骨架][db]、[共同恢复][recovery]、[模拟执行][sim]。原BT-A01～04完整承接，原BT-B01～07及后续任务、结果、运行终止责任不提前收口。全部功能验收 NOT_EXECUTED。

<a id="dataset-contract"></a>
### 固定身份、状态及正文

保存历史结局与**当前正文可用性**不是同一个状态，不为每次后台尝试另造状态机。

| 字段 | 语义 |
| --- | --- |
| datasetId / symbol / baseAsset / quoteAsset | 不可复用数据集身份，固定准确交易对，quoteAsset=USDT；非运行身份。 |
| saveOperationId / acquisitionId / sourcePlan | 原保存操作及本次明确新获取、固定请求范围/字段/实际来源政策和适配版本、有限资源/来源预算及其消耗、必要原获取关联；原获取尚未产生实际内容时不伪造已知内容身份。 |
| saveState | SAVING（可靠登记、原保存未可靠终结）、READY（完整固定正文和证据可靠保存完成）、FAILED（原保存可靠失败及原因）。READY是历史保存事实；后续损坏、删除不把原成功改写为失败。提交未知由原操作知识/Reason表达，不冒称已可靠终态。 |
| bodyState | STAGING（原保存中）、AVAILABLE（已可靠发布且最近有证可用）、PARTIAL（失败后仍保部分正文，数量可为0）、UNVERIFIED（当前完整性/路径或状态缺证）、DAMAGED（实际损坏）、DELETING（已可靠关闭准入、正文清理未可靠完成）、DELETED（已证原正文清理完成）。UNVERIFIED/DAMAGED保原saveState；只在重新证实原固定内容完整时恢复原可用性，不换内容。失败保存不变READY。 |
| requestedRange / actualCoverage / gaps / quality | 请求及实际覆盖、字段适用性、冲突/缺口、完成证明；真实完整无成交单列，不能用0成交代缺行；部分失败保实际范围和原因。 |
| contentIdentity / manifestRef | READY必有实际不可变全体正文及清单身份、固定格式/校验、范围/块序、原来源/单位/精度/版本、完成/覆盖与质量依据；完整发布前仅保已固定块的实际身份和未完成范围，不预写最终身份。 |
| name / description / metadataRevision | 可修改管理信息，名称不是身份，不改变内容、来源、保存历史、读引用或原任务条件。名称非空；不引入数据集名称唯一性等新产品限制。 |
| bodyRevision / executionEpoch / integrityEvidence | 正文头及实际保存/清理执行代次、已知完整性及核验依据/时点；独立于metadataRevision。未知不填AVAILABLE。 |
| activeReferences / deletion | 实际活动引用、文件读/写封闭及原删除操作、实际清理范围/结果、墓碑证据；普通历史引用不等于活动引用。 |

允许发布的正常组合：SAVING/STAGING → READY/AVAILABLE 或 FAILED/PARTIAL；已证原保存终结的READY或FAILED可按BT-08进入DELETING→DELETED。损坏或缺证作为实际bodyState覆盖，不授新读取/删除许可；原保存未核清且无法封旧写者时不得清理。可靠终态及实际状态改变用新revision，不能依据超时或查无推断。若原操作或DB不可读，返回准确未知/受限并停止依赖动作。

**1s固定内容：** 复用 [MK-13 CandleValue][candle]、MK-17 CandlePage 实际字段/证据。每一位置核实际rootKey、openAt/endExclusive、contentThrough、完成/覆盖、真实OHLC（无价零成交可缺价）、baseVolume/quoteVolume/takerBuyBase/takerBuyQuote、tradeCount、priceKind、fieldQuality/qualityRevision、原contentId/contentRevision、来源/原单位/精度/修订及必要可读实际证据。来源原接收记录缺失不伪造；固定历史消费按HISTORICAL_AVAILABLE_AT_CLOSE。共享证据可在固定块/manifest一份多引用但实际内容必须可读，不能只有hash/普通缓存指针。源格式、schema、量化均用原无损值；不把量价按测试tick/step重新舍入。

正文采用服务器管理的独立固定文件块和清单，数据库保存管理头/块登记及可靠操作结果；不在普通Market 15m库或Backtest普通逐秒数据库表再存一份。块只在原保存过程中按真实固定内容发布，READY后不再增删改块（BT-08整体正文清理例外）。物理编码/压缩及块尺寸由实施方案在无损、可复核、有界条件下确定，不承诺一种未验文件系统能力。

---

<a id="bt-01"></a>
## BT-01 查询数据集列表

**GET /datasets** — 数据集管理页及新建任务的同交易对数据集选择器。

| 参数 | 规则 |
| --- | --- |
| saveState? / bodyState? | 可选精确状态过滤；默认显示本symbol全部未删除数据集，含保存中、失败、受限、清理中；includeDeleted=true 时可含墓碑。 |
| limit / cursor? | limit 默认/上限100，稳定(createdAt,datasetId)降序keyset；游标绑定symbol/过滤/排序，非法或不适用409。动态翻页不承诺跨页固定快照，单页实际查询一致。 |
| selectableOnly? | true仅显示当前管理头 READY/AVAILABLE 的候选；不保证真实文件当前可读、指定区间/策略适用或任务准入，不能据此取得引用。 |

返回 Page<DatasetSummary>：datasetId/symbol/name/description、createdAt、saveState/bodyState、requestedRange、实际保存覆盖摘要/已存块数/字节/已知缺口、contentIdentity?、metadataRevision/bodyRevision、最新有证完整性时点及 reasons；未知数值不给0。保存/清理进度只显示已可靠登记范围，不从已下载字节推算保存成功。删除墓碑可通过原详情或显式过滤取得。

只查询本owner管理信息；不读所有正文、不向Market读工作或补下载、不查其他运行私表。目录不需历史槽。单页读失败保最近可信列表并标当前未核。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-01-T01 | 无运行/凭据，两个symbol各有数据集 | 仅返回准确symbol，独立合法管理；无私有调用/槽领取。 |
| BT-01-T02 | 多页及并发改名/新增/删除 | 单页准确稳定键，动态游标不跨范围；不把前页旧值当当前许可。 |
| BT-01-T03 | 保存中/失败/损坏/已删、未知计数 | 状态分列，真实未知不填0；选择器不把候选当已取得引用。 |
| BT-01-T04 | 重挂/刷新/错误游标/会话失效 | 只读或准确拒绝，无隐式取源、核查写或新保存。 |

---

<a id="bt-02"></a>
## BT-02 查询数据集详情

**GET /datasets/{datasetId}** — 返回 DatasetDetail，供管理、选择前了解原条件及失败原因。

| 参数 / 字段 | 合同 |
| --- | --- |
| datasetId | 固定身份且核路径symbol；不存在404，错归属不泄露他symbol对象。 |
| DatasetDetail | DatasetSummary + 原保存operationId/保存结果与实际进度、原 acquisition/sourcePlan/实际来源、格式/原单位及精度、字段能力、请求范围和实际覆盖、最终manifest摘要/内容身份、当前活动引用摘要及可删除性原因、实际删除状态/墓碑及原操作引用。 |
| part? / limit / cursor? | 默认SUMMARY；可选 BLOCKS 或 GAPS，返回对应 Page<DatasetBlockView/Gap> 及固定实际内容/读修订。按稳定块序/区间键，默认/上限100；cursor绑定datasetId、part及实际清单/覆盖修订，变化409重读，不把未读后页当无缺口。 |
| DatasetBlockView | blockNo、原fixedContentId/实际内容修订、范围、记录数/字节、实际覆盖/字段质量、checksum及登记/验证知识；不返回内部路径、凭据、原文件直链或整个1s正文。 |

活动引用摘要只报告本symbol相关实际引用类型和可证状态；部分读取/未知成员不报“无引用”。详情可显示原输入已删除、历史结果不可保证精确复现；原结果/正式依据不是正文替代品。GET不打开任意文件、不验证磁盘、不补损坏、不推进清理；完整性显示原有证记录及时间，任务准入另按BT-06实核。数据管理可用性与来源当前是否连通独立。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-02-T01 | 固定数据集原来源/质量、当前Market改正 | 返回原实际版本，不取新行情重算旧集。 |
| BT-02-T02 | 缺页、原cursor修订改变、活动引用覆盖不全 | 准确缺证/冲突，不凭空页或截断清单断言完整/可删。 |
| BT-02-T03 | 已删集、失败部分集、损坏集 | 保原保存结果、身份/覆盖/失败及删除证据，区分实际原因。 |
| BT-02-T04 | 错symbol或请求本地路径/全文件 | 不泄露或下载内部文件；无其他symbol详情及恢复副作用。 |

---

<a id="bt-03"></a>
## BT-03 明确创建及登记保存

**POST /datasets → OperationView + DatasetCreateReceipt** — 本人从Backtest数据集管理页明确提交一次创建保存。非任务确认的隐含步骤，不设置持久草稿或自动下载。

### 请求 / 响应

| 字段 | 必填 / 约束 |
| --- | --- |
| operationId | 必，原CREATE_DATASET稳定键。 |
| name / description? | name非空，普通有界文本；服务端合理校验格式/资源，description可空，不作身份。 |
| range | 必，准确半开1s网格，from < to、两个端点可无损表示且整秒对齐；只选择已完成的历史目标范围，真实来源/时钟无法证实则明确限制，不静默裁剪区间，不加60天总范围上限。 |
| symbol | 路径必有；后端核实际支持的Spot/USDT交易对及合法公开来源。 |
| DatasetCreateReceipt | datasetId、saveOperationId、acquisitionId、原请求/来源政策及格式/固定字段版本、初始登记修订。APPLIED仅代表原保存工作可靠登记，不等于READY；当前保存状态以BT-02为准。 |

来源/字段集合由后端现行MK-17、MK-13及模拟合同确定，客户端不提交下载URL、文件路径、任意源、缓存ID、原私有账号或任意字段可信声明。用户只配置名称、说明及明确范围；页面显示范围、估计位置数及有证资源/来源限制，实际文件大小未知不给承诺。可创建相同范围的独立新集，必须是本次明确新获取。

### 原登记及执行

1. 先核原operation身份/内容及原可靠效果。新键结构、作用域、合法范围、名称、实际来源能力及本地管理/资源准入核验；实际等待与明确不可用区分。为原合法创建固定symbol、请求、字段/政策、获取身份、实际有限计划/预算、原保存责任；真正取得内容身份在BT-04原块形成时记录，不假定未知来源字节。
2. 在原operation排他下短事务一次保存原不可复用datasetId、acquisitionId、初始管理头(SAVING/STAGING)、原保存责任及登记回执。原空键须可靠唯一及排他，不能用无行锁假称已锁。未证登记可靠不得启动获取/写文件；成功回执丢失查原键，重复成功返回同一身份。
3. 可靠登记后由共享有界后台工作接续BT-04；通知丢失从原SAVING有界扫描即可恢复，不另建下载任务平台。后台不依赖浏览器会话寿命，不领取历史推进槽、不触发策略/资金/订单。
4. 临时来源等待依原预算、实际notBefore和可证获取身份继续；无法合法开始时可靠记录实际失败及原因。登记已生效但保存失败不是CREATE回执REJECTED。原登记COMMIT未知沿BT-09，禁止换键或先执行后补登记。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-03-T01 | 已有普通缓存/同范围旧集，新建 | 新datasetId/acquisitionId及本次明确新获取，不使用旧缓存冒充。 |
| BT-03-T02 | 同键同内容重复、同键异内容/并发 | 一次可靠登记；异内容冲突，无双获取/双文件责任。 |
| BT-03-T03 | 登记前失败、COMMIT响应丢失、关页 | 未证登记无外部动作；未知核原键；可靠登记继续后台，关页不停。 |
| BT-03-T04 | 反向/非整秒/未来范围、错币种、超资源 | 结构/实际准入明确拒绝或受限，不缩范围、补0或换源/私有调用。 |
| BT-03-T05 | Market/Shadow另存、任务确认隐式创建、路径注入 | 无入口；禁止绕过本人创建及服务器管理文件边界。 |

---

<a id="bt-04"></a>
## BT-04 原内容获取、可靠保存与接续

**Backtest内部 saveOriginal(datasetId, originalOperationId, executionEpoch) / reconcileSave(originalKey)**。只消费已可靠登记的原保存；无需新的HTTP、用户重新批准或独立调度服务。原失败不能以同一datasetId重新下载形成新集。

### 1. 固定原获取与有界复制

| 步骤 | 实际动作 |
| --- | --- |
| 明确原需求 | 通过 [MarketDatasetInputApi][mk17] 的 prepareNewDataset(DatasetInputRequest)，使用原acquisitionId、实际Backtest consumerId（无run scope）、固定symbol/range/fields/sourcePolicy/resourceBudget。原有证同键接续；不得因普通重挂/重启重新登记另一获取。 |
| 查询与读页 | 复用 MarketInputApi.readWork(demand,workId)，按固定页游标 readAcquiredPage(consumerId,acquisitionId,FixedPageRequest)。WAITING/未准备有实际原因；COMPLETE仅原获取满足，不是持久保存；原固定页暂不可读不伪造成末页。 |
| 固定块 | 按实际原固定块及页范围逐步核准完整成员、覆盖、实际不可变值/内容修订、来源、完成及质量证据。块内分页须完整复制，释放原块之前核其完整成员；不凭最大游标、行数或hash单独判断覆盖。保存游标绑定原获取/下一准确块，不能以最大已存秒跳过缺段。 |
| 可靠复制 | 依下述文件发布协议将实际全部内容及必要证据可靠登记为该数据集原块；仅在完整块已可靠复制、原登记结果可证时调用 MarketInputApi.releaseFixed(原DemandKey,原fixedContentId)，释放自己的临时引用。释放未知沿原引用处理，不重取新内容。 |
| 获取终结 | 只有本次原工作和实际保存范围满足才最终发布READY。原来源终结、部分失败或清理按真实已存/未存范围登记；适用时 releaseAcquisition(acquisitionId,consumerId) 封原获取，其他消费者/已存正文不受影响。不能以释放成功当保存成功。 |

保原获取页/块身份、实际覆盖、固定格式/来源/单位、已用预算、剩余范围及必要原未完责任。普通缓存的后来更正/淘汰不改变已存值。原获取的可复用暂存须有证实际属于本次原内容；不能从其他集、另一次获取、最新历史、图表或普通缓存填原块。已证本次原计划内新获取的尚未形成内容与故障后无法证实旧待存内容不同；后者不能重新下载冒充原内容。若原临时获取已经丢失、剩余块原内容无法证实，可靠失败并留部分；若全部正文和原终结证据已经可靠保全，可在原键下完成核查，无需另取行情。

<a id="file-publication"></a>
### 2. 简单文件发布协议及可靠边界

一个数据集一处受控目录、不可复用服务器生成的块身份；一个原保存执行者逐块写入。普通文件锁/进程内互斥只作组织，原数据库头、原操作排他、真实执行代次及实际旧路径封闭为权威。独占数据根/安装及本数据集文件执行资格必须有证；不允许第二进程并行写同一目录，不能只凭心跳/interrupt/换epoch宣称旧文件写已停止。原执行者、实际文件句柄或锁无法证实封闭时保持待核，拒依赖发布/清理。物理平台、文件锁、持久同步及恢复能力留D类。

- 短事务先核原SAVING头、原执行代次及实际本次原块，保存该块固定预期（原fixedContentId、原内容修订/范围、实际规范字节校验、完整块/来源证据、受控相对文件身份、原下一位置）；同一blockNo只接受同一原内容。预期没有真实原内容证明时不得先编造hash。大块规范编码/校验在门外准备；预期登记未知先核原键。只需有界待存块，不建立每秒状态或永久attempt账。
- 文件阶段在原受控目录按不可复用名写同文件系统暂存文件，完整写、校验实际字节及长度、可靠同步，再以可证明不覆盖既有不同内容的方式发布原块，可靠同步必要目录/文件元数据。已有准确文件只在完整核原身份、字节/证据相同后复用；异内容、路径替换、符号链接/逃逸、无证同步能力或损坏拒发布，不覆盖现场。实际文件阶段不持数据库写锁、网络请求不与文件临界区相互等待。
- 每个实际发布/删除入口取本数据集同一文件执行互斥，**持该互斥时**短RC复核预先固定的原执行者/代次、当前允许状态、准确原块/操作及路径身份，释放DB锁才做文件IO；持续保互斥至本次IO/句柄结束及原结果登记尝试完成。封闭及清理也按该文件互斥→原operation→dataset资源顺序（等待文件互斥在DB事务外）；不反向持数据库锁等待文件门。不让旧worker刷新代次、重新登记或延迟回调发布。原短事务最终重核实际头/原键，可靠登记本块PERSISTED、原完成/覆盖、可靠文件证明及下一准确位置；未知不releaseFixed、不推进可信游标。此协议不取REAL门或A/P/T锁。
- 最终在文件门外按有界逐块核原清单与实际文件（文件门保护实际读取），在合法保存执行资格内生成固定全体manifest：准确symbol/range/format、稳定块序及每块实际长度/checksum、内容身份、实际完整成员、来源/完成/覆盖/质量及必要证据。保存manifest真实正文并同步，最后在原短事务锁核全部已固定块及完整发布证据、原获取合格终结、无未完必需范围、当前执行代次及不可变内容身份，发布READY/AVAILABLE及保存结果。写文件未提交头、头未知或证据不足均不得对外授读。文件在此期间不可修改；不在短事务里遍历全文件、计算大hash或联网。
- 失败/未知接续：在有证旧实际文件执行者/路径封闭、原operation及本数据集文件门和短锁下以新RC读原登记。已登记块复用，已发布未登记块只有真实原预期+完整同内容文件可证才补原登记；不完整暂存可在原内容仍可证且原写者已封闭后续原块；否则保已知部分/失败及未知，不删除不明文件。原READY已可靠成立不重新取源/改正文；校验发现真实损坏只记录实际bodyState/影响，不重写原saveState或历史结果。
- 可靠失败只在原保存结局明确（例如原剩余内容无法证明、源失效、预算终结或实际损坏），保存原失败原因、实际已存/待核文件、覆盖及原执行/获取封闭知识。原迟到文件写者仍不证封闭时继续保护并标未清，不允许BT-08清理；不得因故障超时把未知提交判FAILED。没有安全权限不能主动清未知目录。新获取只能由本人另建新数据集。

**READY判定（设计级伪代码）**

```text
require originalSaveRegistered and exactOriginalEpoch
require actualAcquisitionCompleteEvidence and noUnresolvedRequiredBlock
cursor = requested.from
for block in exactManifestOrder:          # streamed, bounded
    require block.range.from == cursor
    require originalBlockIdentityAndActualBytesVerified(block)
    require everyExpected1sPositionVerified(block)
    require actualCompletionAndCoverage(block)
    cursor = block.range.to
require cursor == requested.to
require immutableManifestAndAllFilesReliablyPublished
# final short transaction: recheck sealed complete original member set / revision
# publish contentIdentity + READY + AVAILABLE + original save outcome together
```

完整原正文、每个预期位置和实际字段质量是不同检查。完整零成交且价不可用仍可保存原真实无价事实；原MK-17所需能力不满足、缺行/未证完成/冲突或原范围不完整不得发布READY。READY不承诺任意策略、起点或估值可用，BT-06另判。例：请求[0,4s)，已存[0,2s)和[3s,4s)不是完整，不能用最大to=4s发布；重复[0,2s)相同内容不新增成员；同秒异值不是重复。

### 3. 后台资源与恢复

沿[SYSTEM资源][resources]及LAB-08建议的共享有界派发，限制后台长工作占用，块处理/IO在可靠边界让出资源；不规定实验中的worker/连接数、固定吞吐或新增调度平台。原有限计划等待不跳块、不降精度、不借第二Key/换symbol绕来源限制。LAB-09原效果优先及落后游标反例用于此处的原登记/完整集合原则，非文件发布工程验收。完整备份覆盖DB管理信息、固定正文、manifest、未完部分及墓碑，沿SYSTEM维护窗口；不把只有DB或hash的备份当完整可用输入。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-04-T01 | 新集多页/多块、重复页、原游标缺段 | 原获取/身份、实际成员完整；重复不增块，缺段不READY。 |
| BT-04-T02 | 先释放固定页再存、局部复制、原保存未知 | 必须完整块可靠登记才释放；未知保原引用及原位置。 |
| BT-04-T03 | Market COMPLETE但文件/manifest未齐 | 保SAVING/受限，不发布READY或允许任务。 |
| BT-04-T04 | 文件已发布、登记COMMIT前后故障 | 按实际原预期、同内容及新RC核原结果；不重复块/盲推进。 |
| BT-04-T05 | 预期登记未知、不同字节已有目标文件 | 不先写未知预期；异值/路径冲突保现场，不覆盖。 |
| BT-04-T06 | 中断后同原固定块可读、原临时内容丢失 | 前者原键续存；后者无证原内容可靠失败留部分，不下载新版本填旧集。 |
| BT-04-T07 | 旧worker持预期代次、已封旧路径/切代 | 门内最终复核拒旧发布，不以只增代次替实际文件封闭。 |
| BT-04-T08 | manifest未同步、完整范围但缺结束证据、保存提交未知 | 不发布/授读；查原结果，可靠原READY不重取。 |
| BT-04-T09 | 真实零成交/无价、缺行、冲突/损坏 | 有证零成交非缺行，不造价格；必需能力缺失不READY。 |
| BT-04-T10 | 缓存后来更正、源政策改变、其他数据集同范围 | 固定原值、原条件和实际证据不变，不借其他集。 |
| BT-04-T11 | 后台与实时竞争、磁盘满、429/418、关页/重启 | 原有限工作等待/失败及准确原因，实时优先，保有证部分；不跳块、自动删正式依据或借真实账户。 |
| BT-04-T12 | 文件路径替换、部分写、同步能力未知、备份只含DB | 拒依赖发布/读或清理，保现场及原历史，不冒称恢复完整。 |

---

<a id="bt-05"></a>
## BT-05 修改名称和说明

**POST /datasets/{datasetId}/metadata → OperationView + DatasetMetadataReceipt**

请求：operationId、expectedMetadataRevision、name（非空）、description?（省略表示清空说明，明确只保存这两个完整值）。symbol及datasetId由路径定位。回执保存准确datasetId、原名称/说明的新值及metadataRevision；内容/来源/区间、symbol、saveState、bodyRevision、manifest、旧任务原输入及原操作不在可写字段内。

原键先核原结果；锁核管理头及expectedMetadataRevision，只在实际未删除、未进入DELETING的合法原集修改管理信息。SAVING、已失败、已损坏等可改管理名而不解除原保护；未知状态无法确认可修改则拒依赖动作。无变化可靠NO_CHANGE不推进metadataRevision；变化同事务保存元数据及回执，不为改名重新下载、换contentIdentity或延长执行资格。失败或未知查原operation。改名与删除确认的影响变化按BT-07/08重核；既有原任务显示原固定内容，不把可变名称当输入。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-05-T01 | 改名/说明、活动任务引用同集 | 仅管理信息改变，内容/范围/旧任务条件及实际读资格不变。 |
| BT-05-T02 | 并发元数据保存/无变化/同键异内容 | revision冲突或原回执/NO_CHANGE，不末写覆盖。 |
| BT-05-T03 | 尝试改symbol/范围/来源/正文，清理中或已删 | 拒绝；纠错/换范围另建新集。 |
| BT-05-T04 | 保存响应丢失 | 查原键，重复原结果，不因后来删除或再次改名重做原修改。 |

---

<a id="bt-06"></a>
## BT-06 固定输入合法性、活动引用及读取

Backtest内部 checkInput / acquireReference / readHistory / releaseReference；为后续任务owner提供完整必要接缝，不新增外部Java API、不实现本轮任务确认/领取/取消。Market不能反向查询Backtest私表或目录。

### 1. 实际输入及判定

| 对象 | 逻辑字段及要求 |
| --- | --- |
| DatasetInputBasis | datasetId、symbol、contentIdentity、manifestRef及bodyRevision、实际固定格式/来源、拟正式range、要求能力/字段/策略版本相关需求、精确覆盖及质量/合法性、当前实际完整性证据；不得用metadataRevision/显示名替内容。 |
| ActiveReference | datasetId、准确contentIdentity及symbol、原稳定consumerRef（任务/子运行或真实有界读取责任）、kind、实际需要范围、原取得/解除知识及准确owner/修订；任务未可靠成立不产生持久排队引用。 |
| HistoryRead | 准确子运行scope（BACKTEST,businessRunId）、原dataset及contentIdentity、原活动引用、allowedFrom（正式起点）、knownThrough/固定历史位置及请求range/fields、原page/cursor/有界资源；未来读取或范围扩大不授权。 |

checkInput 在本owner门外有界读取实际manifest、块及证据；只读本地原正文，不创建任务/资金或获取来源。真正任务确认前核准确READY历史事实、AVAILABLE当前准入、固定身份/格式/版本、实际所需范围内完整成员/完成/字段及可读性；必要块及覆盖可按有界块核，不要求全部大文件入内存。确认时短事务重核原输入及真实内容头/活动引用，元数据变化不替代内容修订。已发现损坏/缺证由合法后台可靠记录实际范围；已在途读取失败立即停止依赖输入，头发布失败不能继续基于旧AVAILABLE授新读。未核实实际文件或前序的确认不成立。读取时仍按每块实际校验，外部文件损坏/缺失不通过旧预检放行。

| 场景 | 判定 |
| --- | --- |
| 准确范围/必要1s字段、完整覆盖及来源证据可信 | 可作为固定输入候选；不表示交易/正式判断/过滤器或评估计划已批准。 |
| 真实完整零成交且无合法新价 | 真实覆盖/零量，可供合法对应输入，不以承接close撮合；实际价格依赖UNKNOWN。 |
| 正式起点后尚未达到策略需要样本/完整桶前缀 | 合法INSUFFICIENT_RANGE/相应信号UNKNOWN；不向起点前预热，不延后评分起点，不补半桶。 |
| 缺行、字段不适用、未完成、冲突、损坏或无原实际内容 | 依赖输入受限；实际关键模型/过滤条件无法核实或测试范围/字段不适用阻止启动；不填0/插值/用最终15m替代。 |
| 资源/校验未就绪 | WAITING/实际原因，未证不得选择替代输入或缩范围。 |

源市场规则/测试filters、费率、模型及固定策略由后续任务确认独立固定，数据集不预设或冒称历史真实交易规则。选区不得越原可信半开范围；选择起点可在15m桶内，未取得合法前缀的信号仍受限。原正式历史根只在 endExclusive ≤ knownThrough 且 openAt ≥ allowedFrom 时交付；不提前读取目标未来终值用于计算。示例：起点12:02:00，knownThrough12:02:03，最多交[12:02:00,12:02:03)三个已完成秒；即使集有12:00以前或12:02:03之后的数据，不提供给该轮。历史输入通过[MK-16][mk16] HistoryInput实际值及固定证据交Market，不伪造LIVE发布序/接收时间。

<a id="dataset-references"></a>
### 2. 引用取得、读取与释放

- 同一dataset短排他保护实际头及全部活动引用成员的取得、解除、删除封闭和原写结果；原操作排他在前，多对象按稳定身份全序。所有能新增引用的内部路径、后续队列确认/领取/恢复/读取，须实际使用该门；不能以早先READY、旧页面或已读空列表代最终核查。仅BT owner读取/写其私表，同库任务确认固定准确数据集内容及实际所有子运行自有排队引用和可靠任务/子运行登记；实际任务/子运行表及领取事务留P04-2。若整体确认失败，不留下无主引用或半个任务。
- 排队、执行、取消/终结未可靠完成、恢复待核及仍需正文的原责任，均保持准确自有持久活动引用；不能只看正在执行的历史槽。引用不是运行结果，任务/子运行原固定历史链接独立保存。可靠完成且确实不再需正文的原历史引用不永久阻删；取消未初始化或终结子项时也必须核其实际原责任及迟到路径，释放只限该子项自有引用，不误释其他子项/读者。异常终止四条件及实际任务收口留P04-2，不能凭失败标志直接解除。
- 文件在途读取用同一dataset门登记准确读者 pin（可复用本安装有界进程内实际读取登记；跨重启未证旧读者/进程封闭仍保守阻删；如无法证明内存pin完整则持久化准确实际读责任，不新建通用引用平台）。取得pin与删除封闭串行化；读取完并可靠结束实际句柄才释放；原任务引用解除不自动解除独立读pin。读取前核固定引用、原内容头和实际文件身份/块校验；发生DELETING或原资格已封闭时拒新读/新pin。pin成立的读者使删除无法取得封闭，不能在读途中被合法清理。文件操作不持DB短锁；不逆取文件门或跨确认持锁。
- readHistory只返回所需有界已完成秒/实际合法字段、真实质量/覆盖与原块/内容证据；游标绑定准确引用/固定内容/历史边界及页位置，读取失败不换来源或跳到下一块。不让调用方凭裸文件路径或自行构造HistoryInput绕过本owner。必要正式实际依据由S/T/P原owner可靠保存（R07必要关键事实/真实观察/经济/可信进度），保可读实际值或独立可靠引用，不能只依赖允许删除的1s文件。若某正式必要依据仍仅有该文件可读引用，该活动依赖阻止正文删除，直至原owner已可靠保存必要证据且封闭读取。
- 确认时发现活跃引用成员不完整、原释放未知或旧读取者/文件路径未证结束，保限制；原release未知按原键及新RC核原责任，不凭内存计数归零。新引用确认与删除竞争时，先可靠取得的合法活动引用阻删；删除先可靠封闭则新引用拒绝，不能用旧预览或旧持有的读取能力复活。
- 真正任务历史恢复、可靠历史槽、固定配置、终态及原检查点由P04-2展开；只允许精确原内容重读，内容丢失/损坏保原责任和实际不可精确复现/受限结果，不自动结束任务、清经济或释放历史槽。无新数据集、无重复初始化、无真实出口。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-06-T01 | READY但选区不覆盖、格式/字段不适用、文件损坏 | 真实限制，禁止启动；不因旧READY放行。 |
| BT-06-T02 | 有证零成交无价、缺行/冲突、首桶缺前缀 | 各自准确分类；不补0价、不预热、不造15m或未来输入。 |
| BT-06-T03 | 12:02起点、历史钟12:02:03，文件含前后秒 | 只交合法已完成范围；不泄露未来值给算法、不伪造LIVE时序。 |
| BT-06-T04 | 同集多任务/多子项、同币种其他集、跨symbol读 | 原内容可共享；各引用独立、拒跨范围、无共享经济或第二行情仓库。 |
| BT-06-T05 | 任务确认与删除并发、确认未知 | 原短门串行；可靠排队引用阻删；未知保原可能依赖，不给孤儿任务。 |
| BT-06-T06 | 取消一子项、另一排队/执行/读取/恢复未清 | 只释放已证自有引用；其余阻删，不释放历史槽。 |
| BT-06-T07 | 文件读pin与删除并发、读者重启未证停止 | pin保护真实句柄，清理先封则拒新pin；不以心跳/内存0判可删。 |
| BT-06-T08 | 已可靠完成且证据独立可读的旧任务、仍仅靠数据集的正式依据 | 前者不永久阻删；后者继续保护，原历史链接/结果不改。 |
| BT-06-T09 | 原释放/读结果未知、元数据改名、游标换内容 | 核原键及真实成员；改名不换内容，拒跨游标/换数据源。 |
| BT-06-T10 | 校验发现损坏、写保护结果未知 | 停相关输入，按真实范围待核；不继续依据旧AVAILABLE、不自动重新下载。 |

---

<a id="bt-07"></a>
## BT-07 数据集正文删除预览

**POST /datasets/{datasetId}/delete/preview → DatasetDeletePreview** — 只读准备准确影响，不建立持久草稿、预占或删除资格；一份预览加本人一次确认，不增加二次确认。

请求：expectedBodyRevision?（若提供须匹配当前）、symbol/datasetId路径。返回 previewRef或等价可验证完整依据、datasetId/symbol/name、metadataRevision/bodyRevision、saveState/bodyState、原保存终结/写入封闭及原执行者知识、实际可删原文件/清单范围与已知大小、完整活动引用/实际未知说明、受影响的已保存正式结果范围/数量（如可证，有界读取；必要精确成员或原可核引用）、willPreserve、willDelete、eligible、reasons、适用依据寿命。实际数量不明不填0；预览不得在用户阅读期间持锁或删除。完整范围影响及必要成员不能证明时不得给eligible=true。

| 真实影响 | 预览说明 |
| --- | --- |
| READY正文、已证无活动引用 | 只删除该独立数据集实际1s正文文件及不再需要的正文载体；保墓碑、来源/区间/内容身份及正式历史依据。 |
| FAILED部分保存 | 原保存可靠失败，原保存已可靠终结或迟到写全部有证封闭，实际自有文件及原未知责任可核，无仍需正文的引用；只清确定属本集的部分正文/暂存，保原失败及原证据。 |
| SAVING、原终结/写入封闭未知、活动/读pin/恢复引用 | 明确拒绝，显示实际原因；不以删除取消保存或强制解除引用。 |
| DAMAGED/UNVERIFIED | 损坏本身不证明可删除；须有证原内容身份/自有清理范围、真实关闭及无引用，并能保必要历史/失败依据，否则保持受限。 |
| DELETING/DELETED | 原删除处理中查原operation，已删不重复启动清理；历史仍保原结果。 |

普通后台查询不等于真实核清；预览仅基于实际可取得的证据，不调用Market、触发文件清理或启动恢复。UI显示“删除输入正文，不删除历史回测结果；历史可能无法精确复现”，与P04-A01整体历史删除明确分开。预览变更或失效须重新读取影响，不从旧确认扩大删除范围。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-07-T01 | 无活动引用的READY及原已完成任务 | 明确只删正文，保墓碑/结果并提示无法保证复现，不假称删任务。 |
| BT-07-T02 | 未完保存、未封旧写、失败部分已封且无引用 | 前者拒，后者准确展示自有范围和失败保留，不强制取消。 |
| BT-07-T03 | 活动引用/读者/成员覆盖未知、预览失效 | 不给可删资格；不将缺证填0或授长期许可。 |
| BT-07-T04 | 用户放弃预览、会话重配 | 无文件/业务状态写，无自动删除或恢复。 |

---

<a id="bt-08"></a>
## BT-08 确认删除及失败部分清理

**POST /datasets/{datasetId}/delete → OperationView + DatasetDeleteReceipt**

请求：operationId、expectedBodyRevision、expectedMetadataRevision、previewRef或等价完整可核确认依据、明确本人确认（准确原目标、影响和保留范围）。不接受用户传入文件路径、任意删除列表、force或批量删。原回执记录原目标、原封闭/完成修订、实际删除范围/结果、保留墓碑/原因。PENDING 表示可靠清理尚未完成；APPLIED仅实际正文清理已可靠完成。已删的准确原目标可可靠NO_CHANGE，但不得新建文件任务或改原删除记录；原同键结果优先。

### 1. 一次可靠关闭准入

在文件门外准备原影响；实际确认取得BT-04同一本dataset文件执行互斥（等待在DB外），再短事务取得原operation排他及dataset头/实际引用资源，等待原事务后用新RC核准确原结果及完整实际引用集合。不得持DB锁等文件门、网络或用户确认。锁核实际symbol、内容/清理范围、两个修订、原保存可靠结局及迟到写封闭、全部活动任务/读pin/恢复依赖及需保正式证据。原文件执行者/真实路径未证关闭时不清理，预览以来有实质影响变化则409重新预览。可靠失败部分仅在原保存可靠终结或全部迟到写可证封闭且原依赖均不存在时执行；保存结局未知且可能已可靠READY时先核原保存，不能冒称失败。

全部成立后同一短事务保存原删除operation、确切影响及文件清理计划/manifest、禁止新引用和保存写的可靠封闭头/代次、DELETING及原进度。该封闭对所有实际引用、读取、保存、回调入口生效。封闭提交未知不做文件删除，先核原operation及真实旧路径；只有可靠关闭已证才允许原清理执行者续办。不以切代/清进度代真实文件写封闭。状态封闭成功但响应未知保原责任，不重开AVAILABLE或换新删除键。原无变化/拒绝在有证未发生清理时返回。

### 2. 有界清理正文及墓碑发布

1. 复用原清理责任由共享后台按确切固定文件集合逐块处理。每次实际删除持同一文件互斥，门内短RC核预固定原删除身份、DELETING、实际epoch、文件范围/路径归属及可靠封闭；释放DB锁才做IO。路径仅服务器生成并核受控根及实际身份，禁止跟随链接、递归清理未知目录、删其他数据集、共享行情/正式证据/备份/密钥或其他owner文件。若文件中含必须保留的唯一正式依据，先证实独立可靠实际保留，未证则该依赖阻删。
2. 按固定清单逐个有证清理正文和属于本原保存的暂存；文件删除及必要父目录同步可靠后记录原进度/证据（可有界合并已证项，不每秒/每行记录）。同一原删除重复只核同一身份；单次ENOENT、暂时不可读、空列表或进程退出不证明整体清理完成。若文件不存在，仅在原已可靠关闭、真实路径/固定原成员、已证无残余及可靠删除/持久缺失依据成立时计该项完成；失去真实文件身份/范围、磁盘或同步未知时保未解范围，不以无证成功结束。不得自动替换原清单或删除陌生文件。
3. 文件部分清理失败/未知保持DELETING及已知/未知原责任，不开放新引用、不撤销原保存/历史结果。合法原清理可按原操作和有证固定范围续办，不要求本人重复批准已确认的同一影响；扩大发现的未知范围或不同目标须重新核查，不盲清。普通GET不触发续办。
4. 全部目标正文和原暂存可靠清理、无迟到写路径、必要保留证据与清理范围真实一致后，短事务核原封闭及完整实际清理集合，保存DELETED、墓碑及同一原删除最终回执。提交未知查原键，新读仍拒；无证不报“删除完成”。不重新建立原数据集或复用身份，后续新建另有datasetId/acquisitionId。
5. 墓碑保datasetId/symbol/原名称说明、原saveOperation/acquisition、请求和实际范围/质量、内容身份及原来源/格式/校验必要信息、原保存结果/失败原因、正式历史引用与实际删除范围/时点/证据、原删除operation及封闭修订。必要可读实际正式依据独立保留；清理可释放不再需的正文载体和纯文件定位明细（仍保核清需要的最小实际清单/证据）；不级联删除任务、策略固定配置、原关键判断、订单/观察/fill/fee、经济应用、结果或复现冲突记录。旧结果以原条件展示，明确输入已删、无法保证精确复现，不用另一集替换。

可靠登记、文件操作、最终可靠发布分开；非事务文件IO不假称与PG天然原子。文件封闭、可靠同步及恢复/清理证据仍需实际工程验证。不新增物理垃圾回收平台、自动TTL、数据集强删、恢复回收站或模拟任务历史删除。原REAL E05清理完全不适用。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-08-T01 | READY无活动引用，确认影响未变 | 一次确认可靠封闭→清理→墓碑及原回执；只删正文。 |
| BT-08-T02 | 预览后新增任务/读取/改名或正文状态变化 | 锁内重核实际成员/修订，拒绝或重新预览，不持旧确认删除。 |
| BT-08-T03 | 保存/删除、读pin/删除实际竞争，旧worker晚写 | 正确先后、关闭后所有新引用/迟到发布拒绝；未证旧路径停止不删。 |
| BT-08-T04 | 失败部分的保存已终结或可证封闭，另一未封闭 | 只清前者准确自有范围并保原失败/证据；后者不删。 |
| BT-08-T05 | 原封闭COMMIT未知或调用者响应丢失 | 查原键、新RC核结果，不先删、不换键、不恢复读准入。 |
| BT-08-T06 | 部分文件清理失败、暂时缺文件、清理中重启 | 保原DELETING/已证范围/未知，原键续办；不以空列表判全删。 |
| BT-08-T07 | 路径替换/未知文件、其他集/共享/备份 | 拒扩清理范围，不递归删除未知或他owner文件。 |
| BT-08-T08 | 清理完成但最终PG提交未知 | 保封闭，核完整原结果及证据；不重复恢复或伪APPLIED。 |
| BT-08-T09 | 原历史任务结果、复现冲突、正式证据依赖 | 不删历史、经济或原必要证据；依赖仍在阻删；结果注明输入删除。 |
| BT-08-T10 | 同键重送、已删再次确认、未知删除时另键 | 原回执优先/已证NO_CHANGE或待核/冲突；不重复工作、不复活旧集。 |

---

<a id="bt-09"></a>
## BT-09 查询原操作结果

**GET /dataset-operations/{operationId}** — 查询本symbol准确原CREATE_DATASET / UPDATE_DATASET_METADATA / DELETE_DATASET_BODY。query kind必填；datasetId除创建登记尚未知时可空外必填；若创建已知原datasetId须核一致。返回[OperationView][http]及相应原结果DTO；另可附独立currentDatasetSummary/实际读取时点（不作为原回执、不因当前读取失败改原结果）。

- GET只读原回执、已知未完责任/实际结果知识，不启动文件核查、获取、重新登记、取消或清理。原登记APPLIED与保存FAILED、删除PENDING与正文DELETING、原历史成功与后来删除/损坏均独立表达。
- 可靠写路径对原COMMIT未知先取得相同原operation和实际dataset排他，等待原事务结束，再独立新READ COMMITTED语句查完整原结果；文件副作用及旧路径封闭另核。只有查无且原写/文件路径可靠封闭、原效果确证未发生，才报告已证未生效；原封闭自身未知仍待核。合法原有界后台接续不造新原键或重启原获取；读到404、超时或缺回执不能证明未成。
- UI保原operationId、kind/原目标和规范内容（不得泄漏文件路径或内部秘密），查询原状态，必要时在有证原同键条件下重送原命令；无证未知不换键。新明确操作须真实新意图且原依赖已核，不从会话重新配对推断旧操作失败。原可靠回执不随当前meta/body或清理被覆盖。

| 用例 | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| BT-09-T01 | CREATE登记成功但保存失败、旧改名成功后再改、删除中 | 各原效果与当前状态分开，原回执不重写。 |
| BT-09-T02 | 锁前查无、等待旧提交、旧路径未封闭 | 必须新RC及真实封闭；无证保未知，不据404/超时重做。 |
| BT-09-T03 | 错symbol/kind/target、已删原操作及会话重配 | 精确作用域，原合法历史结果可读，不授当前写权限。 |
| BT-09-T04 | 多次GET、丢通知及网络重试 | 只读、有界，不启动后台工作/文件清理或重新下载。 |

---

<a id="dataset-data"></a>
## 本批逻辑数据与原子集合（正式DATABASE迁移前候选）

以现行[DATABASE Backtest骨架][db]为原主定义；下列为P04-1可开发的具体逻辑字段/键/事务候选，后续唯一DATABASE统一逐表详细设计及正式迁移，不成为第二权威。类型沿DATABASE现行词典；不预定最终物理表数。普通数据集管理可用一个头、按块的有界子集合、原操作回执及实际引用关系实现。任务/子运行实际关系在P04-2确定，不造空表。

| 逻辑对象 | 必要字段及约束 |
| --- | --- |
| backtest_dataset（候选头） | dataset_id ID PK 不可复用；symbol/base_asset/quote_asset Enum或TEXT 固定；save_operation_id/acquisition_id 唯一原关联；created_at TimeUs；name/description TEXT；metadata_revision Rev；requested_from/to TimeUs；fields/source_policy/format/source_plan Ref 固定；save_state/body_state Enum；body_revision/execution_epoch Rev；coverage/quality/save_failure/actual_progress Evidence（大成员按块）；content_identity/manifest_ref 条件READY；integrity_evidence/closed_writer_evidence 条件；delete_operation_id/cleanup_state/tombstone Evidence 条件。头保原内容及真实状态不以UI字段驱动。 |
| 原块/清单成员（候选 backtest_dataset_block） | dataset_id + block_no 唯一；symbol及原acquisition/fixed_content_id/content_revision、from/to、format、record_count/byte_length无损整数、checksum/实际固定文件身份、来源/完成/coverage/quality/原预期及实际文件发布证据、PERSISTED知识及修订、清理知识；同块键不覆盖异内容，完整范围/成员按原有序集合校验，不以count或max替完整。未成块预期与实际文件结果独立。 |
| 原操作及结果（本owner原回执） | operation_id 原域唯一、kind、symbol、dataset_id条件、规范原命令及确认依据、expected修订、实际原登记/封闭/终态结果、resultKnown及Reasons、原业务时点和回执。与本owner业务效果同可靠事务；不建程序级操作状态机。 |
| 活动引用（候选任务/子运行原引用及实际读pin） | dataset_id/content_identity/symbol + 准确consumer_ref/kind 唯一；实际需要范围、原取得/解除身份、状态/修订及封闭证据。原任务/子运行固定历史引用不因释放活动依赖丢失；独立读pin依BT-06，不能只存一个可丢失计数。 |
| 正文文件及manifest | 独立受控文件根下不可复用服务器分配名；实际完整固定CandleValue、原证据及清单；物理压缩/文件粒度/目录同步能力留实施及D类。墓碑保必要内容身份/实际证据、原结果和清理知识；文件名不作为业务ID。 |

候选索引：dataset(symbol,created_at,dataset_id)列表，原唯一save_operation/acquisition，block(dataset_id,block_no)及范围有界读，活动引用(dataset_id,active,consumer_ref)，原未完保存/清理状态有界扫描，operation_id唯一。实际SQL/索引、压缩、文件能力及资源测量留实施；不要为每秒创建数据表。原ID不复用、历史关系无级联删除。

| 可靠短事务 | 实际原子集合及外部边界 |
| --- | --- |
| CREATE登记 | 原操作排他、原dataset头/原获取身份/保存责任及登记回执同提交；登记未证不外部获取。 |
| 保存块/READY | 原固定块预期先登记；实际文件可靠发布后原块完整登记/游标；完整manifest文件先可靠保存，最终头/实际内容身份/保存结局原子发布。原失败保已成部分及未知，不回滚到未创建。 |
| 元数据修改 | 头管理修订+原回执，不改正文修订/原固定条件。 |
| 任务及读取 | 原任务确认固定条件和全体实际排队引用同事务（P04-2落实）；短门内取得真实读取pin、实际读完后原自有解除，删除共用实际排他及完整集合保护。 |
| 删除 | 先同事务原删除授权、准确计划、原准入封闭及DELETING；有证后分块清理外部文件；最终完整已证清理、墓碑/DELETED及原回执同事务。未知不提前放准入，不用数据库缺行替文件状态。 |

文件阶段实际互斥/文件路径核验及PG短事务依BT-04/08单向顺序；无长DB事务跨文件/网络。所有对外接口与后台工作禁止实际真实私有读、凭据、发/撤单、资金或REAL门。

<a id="verification"></a>
## 原验收覆盖及保留责任

| 原合同/验收 | 实际承接 |
| --- | --- |
| V3 BT-A01～03、V-13、X-14、X-23；MK-17-T01～05 | BT-01～05原独立管理、本次新获取、固定实际正文、原内容接续及故障；BT-06准确输入，不扩大MK-17能力。 |
| BT-A04、V-17 | BT-06～09活动引用、一次确认、失败部分、迟到路径封闭、墓碑及未知；整体任务/周期历史删除仍未确认。 |
| V-02/12/13/19、X-07/10/22 | 实际完成/覆盖、无未来/无预热、真实零成交与缺行、固定文件/有界资源、实际正式依据独立保全。 |
| F03-N01～06、F05-N07/08、P02-PRE-N06 | 本批落实数据集适用身份/实际输入/原操作/资源/引用设计；任务、历史槽、完整模拟及跨owner实际运行保后批；全部技术待验保留。 |
| 原P01/P02/P03全部合同与工程待验 | 不修改原正式正文、190功能2733验收、121HTTP/SSE、20组108公开方法、77详细表及R01～R10；本稿功能/接口/用例独立计为候选，不计入已验收成果。 |

本批C类选择：独立管理头与固定正文/清单，保存历史与当前正文知识分开；共享有界原保存工作，不新增SSE/公开Java组、逐秒表或下载平台；普通分页与名称元数据独立，原引用门/文件执行门和可靠原键承担必要闭环。LAB-08/09只承接实际适用轻量原则，不在本批宣告其正式全量吸纳或关闭原工程责任。实际文件同步/原目录身份、PG空键/并发/新RC及COMMIT未知、跨进程封闭、源真实完成/覆盖/精度、磁盘/大范围读取/共享资源、备份恢复、安全入口及所有用途真实出口零调用均待工程证据。

P04-2须完整落实任务确认真实原引用取得及全部原自有释放、固定配置、单历史槽/历史钟与可信接续；P04-A01整体历史删除留独立Human讨论，原任务/周期留存不变。未授权后批、正式DATABASE/模块修改、Codex、代码或真实账户。

[http]: ../../02-SYSTEM.md#http-contract
[security]: ../../02-SYSTEM.md#security
[resources]: ../../02-SYSTEM.md#resources
[recovery]: ../../02-SYSTEM.md#operation-recovery
[db]: ../../03-DATABASE.md#backtest-data
[r06]: ../../05-PENDING.md#r06
[r07]: ../../05-PENDING.md#r07
[f03]: ../../05-PENDING.md#f03
[mk17]: ../../modules/market/INPUT.md#mk-17
[mk16]: ../../modules/market/INPUT.md#mk-16
[candle]: ../../modules/market/INPUT.md#candle-value
[sim]: ../../modules/trading/SIMULATION.md#tr-14
