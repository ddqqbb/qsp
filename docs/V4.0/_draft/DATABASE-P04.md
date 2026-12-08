# P04-4A｜联合详细数据设计与唯一DATABASE实际合入候选

> DOCS_ONLY；固定父基线 c9dc380e6dc5cf4359643ccda540b1bb37922f91，原唯一DATABASE Blob 95d98dcec40017c6a4b869b0052df7944303ce0a。原77张详细表、P01/P02/P03 HUMAN_PASS及P04七份原候选完整保持，本稿只在4B获独立授权时定向合入唯一DATABASE。原P04-A01方案A已HUMAN_CONFIRMED；详细删除功能见同批 [P04-HISTORY-DELETE](P04-HISTORY-DELETE.md#delete-common)。本稿不预定最终物理表数、DDL、类组织或工程通过，全部验收NOT_EXECUTED。

<a id="db-p04-merge"></a>
## 1. 正式数据主定义合入定位及共同类型

目标 docs/V4.0/03-DATABASE.md 固定Blob 95d98dcec40017c6a4b869b0052df7944303ce0a。原L445～483 Backtest/Shadow骨架（保原 backtest-data、shadow-data锚点）替换为本稿§3的各自逐表内容及§2实际共同数据引用；原Market/Strategy、P03 A/P/T详细表原正文除§4列出的准确新增字段、条件和关系/保留段外不变。在原共同关系、全局ER、联合原子集合、事务导航增加§5～7完整内容；已有表按实际主定义内追加或局部替换，不能在正式DATABASE另建平行P04表定义。候选工作叙述在WORKFLOW及Git固定历史追溯；4B删除候选副权威，实际正式模块导航替换候选链接。

| 固定原候选 | Blob | 实际数据来源 |
| --- | --- | --- |
| backtest/DATASET.md | b44c22b7ccff219f0b3b9df0c24c4b8f520141fe | BT-03/04/06/08/09、dataset-data |
| backtest/TASK.md | 85fb1576962fa3fe1beae3a2c21cc6a361a9ca29 | fixed-task、BT-12/15、task-data |
| backtest/EXECUTION.md | 34d526d64abf4c325ebac724d1551e093454f70c | BT-16～21、S/P/T真实合入候选 |
| backtest/RESULT.md | f233c5ac3aec0db2ea37c9926a750c2e71d5cc9f | BT-22～25、固定结果及真实比较 |
| shadow/CYCLE.md | eac9c59915406484ca195750df21a91a938aecc6 | cycle-contract、SH-04/06/07、cycle-data |
| shadow/EXECUTION.md | e8fd4689152ed347dc9e3e30f111aee54b7ed7f2 | SH-08～13、真实早序/F及跨owner |
| shadow/RESULT.md | 4fcfb47df205b94e39e6ca1e14748342e5247f68 | SH-14～16、原结果及查询 |

类型严格沿现有 DATABASE §2、P03 §1.2 词典。ID程序分配UUID候选；外部及原opaque operationId、来源ID以TEXT无损；Rev BIGINT正值/适用局部修订，不跨owner比较；Integer精确整数（NUMERIC无小数或有证安全位宽，非时间/Rev）；TimeUs UTC微秒BIGINT；Decimal NUMERIC无损、Ratio精确约分正分母num/den整数字符串或等价表示；布尔/枚举只表实际已知事实；Ref/Evidence/Parts/Range结构化实际类型/原owner/原键/修订、实际可读原值及证据，不是任意Map/hash/最大ID。表中斜线列为各自独立列、类型按顺序；同一条件适用组，不能合并成无约束文本。必填指真实适用；缺证保知识/Reason，不填0、空列表、默认now或假成功。非空约束在明确真实用途/已可靠阶段内适用；已依法删除的最小墓碑是条件分支，不使正常非删除行放松。原真实异常已发生事实仍照存。

三用途scope=(purpose,business_run_id)；BT子运行、SH周期各自稳定身份与symbol核对；数据集/任务本身无scope。M共享不可变实际输入，S固定策略/快照/控制、P唯一经济、T唯一事实、BT/SH各生命周期原权威。模拟无真实Account/公共BNB/真实Claim/Permit/H及REAL门；所有原REAL约束不扩大。跨owner实际类型化引用/公开同库事务，不读私表、不跨owner cascade；同owner实际保留允许时RESTRICT/明确删除顺序。

<a id="p04-data-shapes"></a>
## 2. 共用实际值类型与外部文件边界

### 2.1 固定条件、精度和结果事实

| 实际值 / 原owner | 必须保存的真实内容及关系 |
| --- | --- |
| SimulationModelBasis（BT task / SH cycle原固定条件） | symbol/baseAsset/USDT，实际合法Spot LIMIT IOC/GTC、原filter字段和适用条件/范围（tick、step、量价/min/max名义额、动态合法参考要求）、买费基础资产单位ub/卖费USDT单位uu及各自真实来源/精度映射、本人rb/rs、规则实际响应/来源版本/核验时点/能力及固定假设、规则/模型/程序/适配/量化/排序版本、实际规则身份/修订及可读原值。不以LOT step或price tick代费单位，不自动默认费。M合法RuleWork临时结果在确认时真实固定；不建永久工作/规则缓存表，不以最新规则改旧任务。 |
| FixedConfig（BT run） | 原同symbol sourceId/name/revision，完整实际StrategyConfig/格式/算法版本、适用节点身份、确认时ST-17固定；无应用snapshotId。独立新策略不依赖原固定值。 |
| InitialSnapshot（SH） | 初始source实际ID/name/revision及S不可变snapshotId，固定原S全文/算法版本在strategy_snapshot；后续合法应用由S唯一权威，不重复存全文在cycle/P。 |
| ScheduleBasis | BT公共anchor=from；SH=实际可靠初始化createdAt（START不改），I正精确微秒，默认仅新合法省略15s，实际版本/计划修订，整数无溢出，真实业务时点与COMMIT/ACK分开。BT正式点A+nI<to；SH仅原网格合法未来点不补过去。 |
| 原业务序/祖先 | BT稳定相对序由原历史位置/round/实际原建单和逻辑祖先（原ordinal/真实业务子序）构成；S/T/P保存必要原祖先/关系，不能用随机run/UUID、接收墙钟、DB物理行序作业务排序。SH真实源事件/接收/核验(inputEpoch,acceptedSeq)/处理/F/控制实际序独立。 |
| P固定经济结果 | 唯一P实际原截面，采用§4.2原capital头的同scope一次冻结字段及必要实际引用；BT固定本金收益口径、SH单位净值流中性；原M/Q/L、双成本、E/U/v/H_nav/DD/maxDD、真实估值/覆盖/实际原费用及交易统计、前序/未解。无值按FactPart/Reason。BT/SH只保存原结果引用及必要P原投影，不另建账本，不套REAL E04摘要。 |
| 最小原操作内容 | 原operation域/键、实际目标、规范原内容/授权、真实原可靠效果及必要分量、实际终态/不可复活、原删除确认及可靠结果。删除后仅保真正必要实际值及可核引用，不复制旧完整成绩/快照，原同键比较必须保准确原请求所需实际内容。 |

### 2.2 数据集文件真实边界

受控数据根按服务器稳定datasetId、块身份和manifest文件身份，固定1s正文含原MK-13 CandleValue/MK-17实际证据：rootKey、openAt/endExclusive、contentThrough、真实完成/覆盖/质量、OHLC（无价真实零成交可缺价）、baseVolume/quoteVolume/takerBuyBase/takerBuyQuote、tradeCount、priceKind、fieldQuality/qualityRevision、原contentId/contentRevision、真实来源/单位/精度及实际可读原值/修订。固定历史标HISTORICAL_AVAILABLE_AT_CLOSE；不造真实LIVE接收/发布时点。不在普通Market 15m、逐秒DB表或任务复制正文。

真实文件执行资格与数据库短锁不同：同dataset实际文件执行互斥→原operation→dataset短门（等待文件互斥在DB外），原固定预期先可靠登记；写同文件系统暂存、实际校验/同步、不可覆盖发布及必要目录同步后短事务原块PERSISTED/进度。文件门持续至实际句柄/IO结束及原登记尝试，DB不跨文件/网络IO；真实旧路径必须封闭，epoch/interrupt不独立证明。已有同内容仅真实字节/身份/证据一致才复用；不覆盖不同内容，防路径逃逸/替换/符号链接。完整manifest实际文件先可靠保存，最终锁后新RC核完整块顺序/成员/每秒证据、原完成/覆盖和原获取结局，才READY/AVAILABLE及原结果同事务。READY不承诺所有策略/范围均可用。

原块文件已发布但DB未知先核原登记及旧实际路径；原预期与实际同内容文件有证才补原可靠登记，不能换源/改内容。失败保实际部分及原未知；BT-08准入须同一文件门及真实读/写封闭、无必要活动引用，先可靠DELETING及原完整计划，再有界真实文件清理/同步、原片进度，最终DELETED/原墓碑及回执。ENOENT或DB空行不单独证明文件清除。BT-27不调用BT-08、不删除文件/manifest/数据集原操作。所有正式关键依据必须能从实际独立可读原值或可靠必要引用取得；仍依赖正文者保活动引用，禁止提前删正文。

### 2.3 Backtest可信检查点及Shadow首次F保护实际字段结构

- BT checkpoint_basis={scope,symbol,fixedBasisRef,originalInitKey,grantRevision,epoch,position,phase,originalRoundKey?,actualTargetRange,actualExpectedMemberRef,originalTObservation/Fill/fee/Delivery/ACKRefs,actualPApplicationReceipt/impact,actualSOutcome/CandidateSet,originalAcceptance/cancelRefs,actualCompletionOrUnresolvedEvidence}。位置/下一秒/下一点及revision为显式列；原未完stage及相关原键不被更大位置覆盖。S窄gate同BT原推进事务；原效果先于可信进度，已有原效果先读原回执、只续必要ACK。连续无实际任务的空秒仅逐实际合法位置核完整前序/无正式点、旧单、NAV、未清影响并保必要输入后有证有界压缩，不建逐秒空任务。
- SH S runtime pending_round/realtime_fence/closed_boundary/trusted_progress原结构增补见§4.1；原可能首次固定窗口需持久定位实际原RoundKey/epoch/计划、实际诊断头、已证前序及真实可能影响范围。可靠登记可能窗口后才可捕获F；实际F为M合法首次freeze/截取在真实短发布保护内返回（不是计划点/诊断头/ACK），与原实际固定引用、真实前序/封闭/未解在S实际保护下可靠记录。捕获后登记失败/未知须保原可能范围及旧路径；确证无F且旧尝试已封才解除窗口，不能伪造F/补过往。实际F已发生不因正式轮失败回退，后续同轮不移动F。实际已成事实独立保全。M不持锁等待下游或DB，Shadow不取REAL门。S原未完字段仅保当前必要责任，不新增逐轮永久attempt或发布账。

<a id="p04-new-tables"></a>
## 3. Backtest / Shadow 逐表详细设计

本稿根据真实关系选择下列12个候选新增表（9 BT、3 SH），不是预设最终表数。复现成员需实际跨任务可检索反向关系，独立数据集块/引用不能装无界JSON；P固定经济结果与同scope资本生命周期一致，故复用既有capital头而不另建模拟摘要表；S/T复用已有真实头及事实。实际实施若有证等价调整物理组织须保全部约束、真实权威及原子集合，不改变产品规则。

<a id="backtest-data"></a>
### 3.1 Backtest 数据表
<a id="table-backtest-dataset"></a>

#### backtest_dataset — 独立固定历史数据集头

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id | ID | PK；不可复用 | 服务器稳定身份，非scope |
| symbol | TEXT | 必；不可变 | 准确规范Spot交易对 |
| base_asset / quote_asset | TEXT / TEXT | 必；quote=USDT | 原资产单位 |
| save_operation_ref / acquisition_id | Ref / ID | 必；原登记唯一 | BT-03原保存与MK-17本次独立获取 |
| created_at | TimeUs | 必 | 可靠原登记业务时点 |
| name / description | TEXT / TEXT | 名称非空；说明可空 | 仅管理信息，无名称唯一性 |
| metadata_revision | Rev | 必 | 名称说明独立版本 |
| requested_from / requested_to | TimeUs / TimeUs | 必；整秒且from<to | 固定请求半开范围 |
| requested_fields / source_plan | Evidence / Evidence | 必；不可变 | 字段/真实来源政策、适配/格式及原有限获取条件/预算 |
| format_version / source_policy_revision | TEXT / Ref | 必 | 实际原schema/规范值、来源政策版本 |
| save_state | Enum | 必；SAVING/READY/FAILED | 原保存事实，READY/FAILED不因后来正文删除损坏改写 |
| body_state | Enum | 必；STAGING/AVAILABLE/PARTIAL/UNVERIFIED/DAMAGED/DELETING/DELETED | 当前正文真实知识，独立于保存事实 |
| body_revision / execution_epoch | Rev / ID | 必 | 正文实际成员、发布/清理状态；真实旧执行代次不作内容ID |
| source_progress | Evidence | 条件 | 原MK-17工作/覆盖、实际预算已耗、真实下一块/未完、原取得/释放知识 |
| next_block_no / completed_through | Integer / TimeUs | 条件；有证原前序才推进 | 真实可靠保存进度，不以max块号或最大秒证明完整 |
| coverage / field_quality / save_outcome | Evidence / Evidence / Evidence | 按原实际；READY必有完成覆盖 | 原完整零成交与缺行/冲突分别表达，可靠失败原因及实际部分 |
| content_identity | TEXT | READY必；未完成不伪造 | 固定实际全体内容身份，索引线索非单hash证据 |
| manifest_file_ref / manifest_evidence | Ref / Evidence | READY必；删除后保最小原身份及必要证据 | 服务器受控清单实际文件身份/真实固定成员、格式、来源、区间、校验及同步；不让裸路径授读取 |
| integrity_evidence / writer_closure_evidence | Evidence / Evidence | 按当前实际；允许缺证但不准入 | 实际可读/损坏及旧路径停止、原时点/代次、完整真实封闭 |
| reference_revision | Rev | 必 | 实际活动引用成员头，新增/解除/实际pin变动须受同一dataset门，非单计数 |
| delete_operation_ref | Ref | DELETING/DELETED必 | BT-08独立原正文删除，不是BT-27 |
| delete_plan / delete_progress | Evidence / Evidence | DELETING按实际必要 | 准确原清理成员/文件身份、已有可靠效果及仍未解范围；原操作可承载同一原值引用，不重复整份计划 |
| deleted_at / tombstone_evidence | TimeUs / Evidence | DELETED必 | 原保存事实、原内容/来源及实际可靠删除，保必要原回执/历史依据 |

**键、关系及索引：** PK(dataset_id)，UQ(acquisition_id)、原CREATE稳定operation关联；索引(symbol,created_at DESC,dataset_id)、(save_state,body_state,稳定扫描键)、实际content_identity候选查找（非等价性证明）。同owner block/ref 仅RESTRICT/明确顺序，task/run固定历史引用不因数据集正文删除断原身份；dataset不接受真实账户/路径客户端输入。name修改只更新metadata_revision。

**生命周期、实际原子集合及安全保留：** BT-03头+原获取登记+原回执；BT-04真实文件预期/实际发布/可靠登记先后见§2.2。READY只在真实全体清单及原获取可靠完成后同事务发布。BT-05仅管理修订；BT-06真实引用门；BT-08文件互斥在DB外→原operation→dataset；可靠先DELETING后有界原正文清理，最终DELETED及原墓碑/回执同事务。保原独立数据集，不受BT-27目标清理；普通历史引用不永久阻正文删除。

**功能及验收：** BT-01～09，BT-12/16/18/20/21，BT-26/27，原BT-A01～04、V-17。全部NOT_EXECUTED。


<a id="table-backtest-dataset-block"></a>

#### backtest_dataset_block — 实际固定块及清单登记

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id / block_no | ID / Integer | 复合PK；block_no稳定非负 | 同原数据集固定成员序 |
| symbol / acquisition_id | TEXT / ID | 必；准确核父头 | 不能换来源/任务复用 |
| fixed_content_id / content_revision | TEXT / Ref | 真实预期登记必 | 实际MK-17原固定内容及修订 |
| from_us / to_us | TimeUs / TimeUs | 必；整秒半开且位于请求范围 | 实际固定块范围 |
| record_count / byte_length | Integer / Integer | 有证预期/发布必；无损非负 | 真实位置数量及规范字节长度；不是完整证明 |
| format_version / checksum | TEXT / TEXT | 原预期必 | 实际规范编码版本和真实校验；checksum不代实际内容 |
| relative_file_id / staging_file_ref | TEXT / Ref | 服务器受控稳定身份；后者按实际 | 原预期与同文件系统暂存，不接受裸路径；不覆盖不同内容 |
| source_basis / completion_coverage / quality_evidence | Evidence / Evidence / Evidence | 原预期及实际登记必 | 实际原来源/字段/每秒完成覆盖及质量、必要可读原值引用 |
| block_knowledge | Enum | 必；EXPECTED/PERSISTED；实际异常另证据 | 固定预期与可靠文件登记分离 |
| publication_evidence | Evidence | PERSISTED必 | 真实文件字节、校验、同步及目录发布、实际原身份/代次证明 |
| cleanup_evidence | Evidence | BT-08时条件 | 原成员实际清理及可靠缺失/未知，不以ENOENT独立认定 |
| block_revision | Rev | 必 | 实际可靠登记/清理知识修订 |

**键、关系及索引：** PK(dataset_id,block_no)，实际relative_file_id在受控根内唯一；索引(dataset_id,from_us,to_us,block_no)、原fixed_content_id及实际未完/待清范围。同dataset同实际区间合法固定块不重叠，完整范围/次序实际逐成员核证；不得以固定块粒度推定完整。

**生命周期、实际原子集合及安全保留：** 写文件前固定真实预期，文件可靠发布后登记PERSISTED及可信进度；原异内容拒绝，已发布未登记须真实原预期和全字节证据。READY后不再改内容。BT-08实际清除块正文及不再需要的登记细节，仅保必要manifest身份/原清理证据；必要共享依据仍保。BT-27不操作本表或文件。

**功能及验收：** BT-04/06/08，V-17，F03-N01～06。全部NOT_EXECUTED。


<a id="table-backtest-dataset-reference"></a>

#### backtest_dataset_reference — 原活动数据引用及必要实际读者责任

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id / content_identity | ID / TEXT | 必 | 真实原固定dataset及内容身份 |
| consumer_kind / consumer_key | Enum / TEXT | 必；原规范身份 | RUN_QUEUE_OR_EXECUTION / REQUIRED_EVIDENCE / READER_PIN（仅需要持久化时），按实际原run或真实读者/证据原键，不造任意计数 |
| symbol | TEXT | 必 | 核父与消费者原symbol |
| consumer_run_id / consumer_task_id | ID / ID | 原子运行适用必 | 准确原BT子scope及父task，非公共任务钱包 |
| owner_ref / required_range / required_fields | Ref / Range / Evidence | 必 | 真实实际原责任及固定所需范围/字段 |
| acquire_ref / acquired_at | Ref / TimeUs | 必 | 同原登记/合法读者准入及实际效果 |
| reference_state | Enum | 必；ACTIVE/RELEASED | 有证实际解除才RELEASED；未知附原责任/封闭证据仍阻删 |
| read_execution_ref | Ref | READER_PIN按实际必 | 真实读者安装/代次/句柄范围，不能靠心跳证明结束 |
| release_ref / release_evidence | Ref / Evidence | RELEASED必 | 真实原解除及读者/旧路径封闭 |
| reference_revision | Rev | 必 | 实际该成员版本 |

**键、关系及索引：** PK(dataset_id,content_identity,consumer_kind,consumer_key)，索引(dataset_id,reference_state,consumer_key)、(consumer_run_id,reference_state)、实际required evidence原关系；无跨owner级联。内存读pin仅在真实单安装、实际读者全集及停止/进程封闭可证明时复用本dataset受控登记；否则以该表真实持久责任承载，非通用引用平台。

**生命周期、实际原子集合及安全保留：** BT-12全部子项排队引用同task确认；实际读取先经BT-06同一dataset准入门，已在途实际句柄关闭才解除。BT-20/21仅释放本run不再需要的准确活动引用，独立读者及真正必要证据不动；可靠历史来源关系不等ACTIVE。删除先封则拒新增，引用先成阻BT-08。BT-27仅可清已经核无必要的本目标引用/已解除成员；有真实未解/必要正文依赖则整个任务拒删，禁止释放其他run/读者。无需为每秒写引用。

**功能及验收：** BT-06～08/12/16/18～21/26/27。全部NOT_EXECUTED。


<a id="table-backtest-operation"></a>

#### backtest_operation — 原数据集/任务操作及必要接续结果

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id | ID | PK；不可复用 | 原操作稳定定位 |
| operation_domain / operation_id | TEXT / TEXT | 必；原域+键唯一 | DATASET或TASK原用户操作域，不以kind/目标换键 |
| operation_kind | Enum | 必 | DATASET: CREATE_DATASET/UPDATE_DATASET_METADATA/DELETE_DATASET_BODY；TASK: CREATE_TASK/CANCEL_TASK/CANCEL_RUN/ABNORMAL_END/DELETE_TASK |
| symbol | TEXT | 必 | 原准确归属 |
| dataset_id / task_id / run_id | ID / ID / ID | 按原域/实际目标条件；CREATE未证目标可空 | DATASET不造task/run；CANCEL_RUN/ABNORMAL_END准确run；DELETE_TASK不得选run |
| original_command / expected_basis / confirmation | Evidence / Evidence / Evidence | 原规范实际内容必；其余按原动作 | 实际原目标、同键内容比较/修订、本人确认，不仅hash |
| effect_knowledge / original_receipt | Evidence / Evidence | 可靠原结果必有实际值或引用 | 原登记/取消意图/完整终态/失败/未知、原实际效果及必要分量；原历史与当前正文独立 |
| prepared_target_ref | Ref | 实际需稳定拟目标时条件 | 原拟dataset/task/run稳定身份，不表示可靠已成 |
| delete_scope / delete_preserve_basis | Range / Evidence | DELETE_DATASET_BODY/DELETE_TASK按实际必要 | 真实完整确认范围、原真实成员/所有子项、实际可删保留类别及依赖、可靠封闭；大集合引用原关系/成员，不塞无界JSON |
| delete_phase / delete_progress | Enum / Evidence | 删除原操作处理中必 | SEAL/ERASE/FINAL_CHECK或原BT-08文件阶段；实际前序、分组/下一稳定键、原完成覆盖、最后可靠slice键/真实效果/剩余/未知；无逐行任务 |
| closure_evidence / participant_refs | Evidence / Parts | 实际责任条件 | 原旧路径/实际同库P/S/T原分量，或BT-08真实文件证据；保原未知 |
| effect_at / completed_at | TimeUs / TimeUs | 真实可靠时条件 | 登记与实际完整完成时点独立 |
| revision | Rev | 必 | 原操作知识修订 |

**键、关系及索引：** PK(operation_record_id)，UQ(operation_domain,operation_id)；索引(symbol,operation_domain,operation_id)、dataset_id、task_id及run_id、实际未完原操作稳定扫描。原规范内容及目标为核对条件，不按新kind绕键；内部init/终结原键及可靠效果随run/slot及原P/S/T回执保存，不为每秒/片建额外用户operation。

**生命周期、实际原子集合及安全保留：** 原效果及对应可靠集合同事务；BT-09/15只读，不随对象删除/源改覆盖原效果。CREATE登记APPLIED不代表保存/运行完成；取消/删除原可靠意图PENDING与最终效果分开。必要接续保持同原operation，可靠片清除/原证据及可信进度同事务，未知新RC核实际原键。最终最小保留原规范命令、真实效果/终态/必要防重及删除回执；非必要原显示副本实际清，原回执内仍必需实际值不以hash替。

**功能及验收：** BT-03/05/08/09/12/15/19/21/27。全部NOT_EXECUTED。


<a id="table-backtest-task"></a>

#### backtest_task — 固定公共条件及完整任务

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| task_id | ID | PK；不可复用 | 单symbol原任务，不是run或资金池 |
| symbol / base_asset / quote_asset | TEXT / TEXT / TEXT | 必；固定；quote=USDT | 原准确用途 |
| create_operation_ref / queue_order | Ref / Integer | 必；各自唯一 | 可靠登记原操作及单历史队列序 |
| created_at | TimeUs | 必 | 可靠登记业务时点 |
| dataset_id / content_identity / manifest_ref | ID / TEXT / Ref | 正文保留时必；固定 | 原准确历史输入身份、清单实际证据引用 |
| dataset_body_revision_at_fix / input_basis | Rev / Evidence | 正文保留时必 | 原实际内容头、合法覆盖/字段/质量/来源及确认，不以今日可用性代历史 |
| from_us / to_us | TimeUs / TimeUs | 正文保留时必；整秒from<to | 固定半开历史范围，无前置预热 |
| initial_usdt / initial_budget | Decimal / Decimal | 正文保留时必；均>0 | 每子项独立X/B，不要求X≥B×target |
| target_capacity | Integer | 正文保留时必；≥1 | 原固定目标容量 |
| drawdown_limit / buy_fee_rate / sell_fee_rate | Ratio / Ratio / Ratio | 正文保留时必；0<d≤1、0≤r≤5/100 | 本人百分数精确转比例；0费明示，不补默认 |
| model_basis / model_identity | Evidence / TEXT | 正文保留时必；不可变 | 完整固定模型/规则/费单位/程序/来源证据，见§2.1 |
| schedule_anchor / schedule_interval / schedule_revision | TimeUs / Integer / Rev | 正文保留时必；anchor=from，I>0 | 固定计划、默认仅新任务省略15s；无运行中改 |
| config_format_context / confirmation_basis | Evidence / Evidence | 正文保留时必 | 实际公共版本、原确认及固定条件身份 |
| child_membership_revision / task_revision | Rev / Rev | 必 | 真实全部子项稳定成员及实际任务影响头 |
| cancel_operation_ref / cancel_effect | Ref / Evidence | 原整批取消存在时 | 准确原意图/禁止领取边界/真实全部原目标结果，不造第二取消 |
| finished_at / terminal_evidence | TimeUs / Evidence | 全部子项可靠终结后必 | 由实际原子项终态及必要封闭得出，非另一运行权威；在全部可靠终结成立时保存实际业务完成时点，不以最大墙钟时间推实际提交先后 |
| history_state / delete_operation_ref | Enum / Ref | 必；RETAINED/DELETING/DELETED；后两者原delete必 | 独立历史可用性，不改真实业务终态 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 最小原task/原成员身份、可靠终态、不可复活及必要原保留证据 |

**键、关系及索引：** PK(task_id)，UQ(create_operation_ref实际规范键)、UQ(queue_order)；索引(symbol,history_state,queue_order DESC,task_id)、原取消/未终结任务、dataset_id仅实际历史查询；单槽短资源可靠分配稳定队列序，不以墙钟或MAX+1无保护分配，序耗尽明确限制。子项FK同owner RESTRICT，任务完整终态墓碑不删除子项身份。

**生命周期、实际原子集合及安全保留：** BT-12可靠登记固定公共条件、所有run及自有引用和原回执同事务；不建经济或slot。任务显示状态由实际子项/原取消知识派生，finished_at非另一推进权威。正常固定条件不UPDATE。BT-27完整目标可靠封闭后才清专属公共条件及无必要历史正文；DELETING期间不返回半份结果，DELETED时上述正文列可空、原不可复用身份、原登记序/实际原操作必要值、终态与删除墓碑保留；不得复用序或taskId。无独立历史任务分组/草稿/优化平台。

**功能及验收：** BT-10～15/16/19～27，原BT-B/C/D/E、V-12/13/14/17。全部NOT_EXECUTED。


<a id="table-backtest-run"></a>

#### backtest_run — 独立子运行、原可信位置及固定终态

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id / task_id | ID / ID | PK(run)；task必 | 准确BACKTEST scope及原父task |
| ordinal / symbol | Integer / TEXT | 必；ordinal为原确认稳定次序，symbol固定 | 原实际选择顺序，非随机ID业务序 |
| source_strategy_id / source_name / source_revision | ID / TEXT / Ref | 正文保留时必；固定 | 实际选源历史身份，不FK级联当前源 |
| fixed_config / config_format / algorithm_versions | Evidence / TEXT / Evidence | 正文保留时必；不可变 | 原实际完整配置及版本，非应用snapshot |
| fixed_basis_identity / comparison_index_key | TEXT / TEXT | 正文保留时必；后者为候选筛选 | 实际固定条件身份/规范等价条件索引；命中仍核全文 |
| phase | Enum | 必；QUEUED/ACTIVE/CLOSING/TERMINAL | 实际子运行阶段，不混WAITING_CHECK知识 |
| init_key / init_knowledge / init_receipt | TEXT / Evidence / Evidence | key稳定唯一；实际知识必；回执按原可靠效果 | 已证未初始化与未知/已成区别，P初始根及S原runtime关联 |
| execution_epoch / slot_grant_revision | ID / Rev | 实际领取后条件 | 当前真实资格关联；不独立授slot |
| input_reference_ref | Ref | 未可靠释放的实际引用必 | BT-06原准确自有数据集/content/consumer |
| completed_through / next_second_end / next_round_at | TimeUs / TimeUs / TimeUs | 实际checkpoint按适用条件 | 已证前序、下一真实目标及计划点；无下一点可空并有证 |
| current_position / position_phase | TimeUs / Enum | 已准入原位置条件；OBSERVE/ECON/ROUND/POST/CHECKPOINT/CLOSING | 真实未完成位置及阶段，非墙钟 |
| checkpoint_basis / checkpoint_revision | Evidence / Rev | 领取后条件 | 真实原slot/epoch、固定依据、实际T/P/S完整前序/未完键及覆盖；§2.3 |
| cancel_intent_ref / closing_basis | Ref / Evidence | 实际取消/关闭条件 | 原整批/单项取消意图、真实截止及必要合法旧责任 |
| execution_knowledge | Evidence | 必 | 真实未解及WAITING_CHECK、原阶段限制，不假成功 |
| terminal_kind / terminal_reason | Enum / Evidence | TERMINAL必；COMPLETED/CANCELLED/FAILED | 真实终态及NORMAL/取消/技术失败/DAMAGED_ABNORMAL_TERMINATION等原原因 |
| cutoff_at / terminal_at | TimeUs / TimeUs | 实际可靠适用；TERMINAL必terminal_at | 历史停止推进截止与可靠终结时点独立；未初始化无虚假业务截止 |
| terminal_operation_ref / closure_evidence | Ref / Evidence | TERMINAL必 | 原唯一终结身份、实际旧路径封闭/释放、异常四条件及影响 |
| final_result_id / final_owner_refs | ID / Evidence | 实际固定结果条件 | 一次固定P/T/S真实截面/执行及策略封闭；未初始化真实NOT_INITIALIZED，不造P值 |
| result_coverage / unresolved_effects | Evidence / Parts | 实际终态必 | FINALISED/不完整、缺估值/真实未知分量及完成范围 |
| comparison_knowledge / comparison_revision | Evidence / Rev | 有可比较结果条件 | 实际等价/检查/冲突限制独立固定成绩 |
| comparison_return / comparison_max_drawdown | Ratio / Ratio | 原P可信值实际存在时 | 只读P可靠原值的必要索引/排序投影，保原精确值/原修订 |
| comparison_basis_ref | Ref | 有投影必 | 唯一原P固定结果及真实覆盖/修订 |
| run_revision | Rev | 必 | 实际子项/成员/执行保护修订 |
| history_state / delete_operation_ref | Enum / Ref | RETAINED/DELETING/DELETED；后两者必有delete | 仅原整体task删除改变，不是子项独立删除 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 稳定原run/ordinal/task/symbol、可靠init及终态、必要原操作/永久封闭及原删除回执 |

**键、关系及索引：** PK(business_run_id)，UQ(task_id,ordinal)、UQ(init_key)，原final_result_id若存在唯一；索引(task_id,ordinal)、(phase,task_id,ordinal)供与task.queue_order有界队列选择、(symbol,comparison_index_key,history_state,business_run_id)、(task_id,实际可比分类,ordinal)；原收益率/DD按精确Ratio比较，不能用num/den字典序或显示decimal排序。若无可证精确索引，用有界流式精确比较/按cursor取top-K，完整候选扫描可证后才返回正确页，资源不足真实限，不返假排名。

**生命周期、实际原子集合及安全保留：** BT-12固定源全文及引用；BT-16原slot/初始化/P/S实际效果；BT-17/18实际checkpoint落后可核，不能领先；BT-20/21真实终结一次固定原result/ref、真实可能影响及封闭/自有释放同事务；真实最后子项可靠终结时同一事务更新task.finished_at/terminal_evidence/task_revision及适用整批取消最终回执，不以显示聚合或异步写提前/推迟原结果。普通结果/配置不改写，比较知识独立可依法核查。DELETED仅BT-27完整task原事务：清原配置、结果、checkpoint/比较投影和无必要正文；保最小原身份/真实终态及旧路径/必要原回执（包括真实init知识），不造P/S/T原头。终态不可复活，必要冲突成员不得删除。

**功能及验收：** BT-12～27，原TR-17/ST-46～51/PF-17/19及原V/X。全部NOT_EXECUTED。


<a id="table-backtest-history-slot"></a>

#### backtest_history_slot — 全程序单历史槽及稳定登记资源

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| slot_key | TEXT | PK；固定单例 | 本安装全程序历史槽，不是worker |
| owner_run_id / owner_task_id / symbol | ID / ID / TEXT | 同组条件；真实占有必 | 准确当前历史资格；空必须实际有证 |
| grant_revision / execution_epoch | Rev / ID | revision必；占有或必要原封闭条件 | 实际原授予/恢复代次，不是业务根 |
| grant_ref / grant_at | Ref / TimeUs | 原取得可靠条件 | 真实init/领取原键及效果 |
| release_ref / closure_evidence | Ref / Evidence | 实际释放/原未知条件 | 真实旧执行者及原责任封闭、准确自有释放及原结果 |
| qualification_knowledge | Evidence | 必 | 原占有/空/未知，未知不授新资格 |
| last_queue_order | Integer | 可靠已分配序或确证初始时条件 | 稳定登记顺序短资源内分配，不因删除旧任务回退 |
| resource_revision | Rev | 必 | 原短登记/资格资源修订 |

**键、关系及索引：** PK固定slot_key，真实空键排他（初始化稳定键或实际唯一约束+同序锁）；占有时owner和task真实关系一致；不能靠缺行/心跳/租约抢占。队列登记、实际比较成员登记及删除封闭使用该稳定短资源串行必要BT成员关系，绝不以读写短资源等于领取slot。

**生命周期、实际原子集合及安全保留：** BT-12可靠登记分配队列序，不占slot；BT-16一次真实领取+init；BT-18原slot不变换epoch及旧路径封闭；BT-20/21真实终结同事务准确自有释放。保当前实际owner和必要旧释放证明；旧任务/子项永久身份及原回执独立，不删slot/序或修改他run。比较及删除短准备门不占历史执行资格，不持长锁。

**功能及验收：** BT-12/16～21/24/26/27，LAB-08/09。全部NOT_EXECUTED。


<a id="table-backtest-reproduction-case"></a>

#### backtest_reproduction_case — 真实复现检查/冲突及处理证据

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| case_id | ID | PK；不可复用 | 真实原核查/冲突身份，非每次GET/每对等值结果 |
| symbol / comparison_index_key | TEXT / TEXT | 必 | 准确symbol及候选等价条件索引 |
| actual_condition_basis | Evidence | 真实待核/冲突必 | 实际完整固定条件或可靠原值引用，命中hash不等于等价 |
| case_knowledge | Enum | 必；CHECK_PENDING/CONFLICT/RESOLVED/NOT_EQUIVALENT/NO_CONFLICT（后两者仅实际需要） | 真实原比较及处理知识；不直接改原成绩 |
| difference_evidence / investigation_ref | Evidence / Ref | 实际差异/待核条件 | 真实原差异/实际受影响范围、原稳定祖先及经济/输入依据 |
| resolution_evidence / resolution_at | Evidence / TimeUs | 真实处理条件 | 原证据核明或口径纠正/实际原因及影响；本人接受差异非核清 |
| required_retention | Evidence | 必 | 真实需要保留的冲突原值/成员/处理依据，不以状态RESOLVED自动解除原保护 |
| case_revision / membership_revision | Rev / Rev | 必 | 真实条件/原成员及处理修订 |
| registered_at | TimeUs | 必 | 真实原核查登记时点 |

**键、关系及索引：** PK(case_id)，索引(symbol,comparison_index_key,case_knowledge,case_id)、实际待核稳定扫描；不把condition hash作唯一真实等价组；同一实际条件/原差异的必要冲突不重复，按稳定短资源核实际原成员及证据。成员表RESTRICT；无跨task cascade。

**生命周期、实际原子集合及安全保留：** BT-24真实需要比较的成员先可靠登记CHECK_PENDING实际依赖，原值准备在门外；实际冲突及所有受影响成员限制/原可靠结果同真实事务；新结果尚未可靠固定时，成员只引用实际拟结果/原依赖，锁后新RC重新核真实P/T结果及修订才登记有证差异，不能凭旧准备值认定冲突。普通未核完诊断不阻已闭合slot释放。已证普通无冲突/无依赖可解除不必要临时关系；真实冲突及原处理证据和必要原结果保留。删除先封后拒新增依赖；不得删一方消除冲突或重排。

**功能及验收：** BT-23/24/26/27。全部NOT_EXECUTED。


<a id="table-backtest-reproduction-member"></a>

#### backtest_reproduction_member — 实际比较依赖及原结果成员

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| case_id / business_run_id | ID / ID | 复合PK | 真实原case及准确run（可跨task同symbol） |
| task_id / symbol / result_id | ID / TEXT / ID | task_id/symbol必；result_id在实际可靠固定时必 | 完整实际历史关联；待核尚未最终固定时result_id仅在有证时保存、其余真实原拟结果引用独立 |
| member_basis_ref | Ref | 必 | 真实原固定条件/原值/拟可靠结果证据及实际影响 |
| member_role / dependency_knowledge | Enum / Evidence | 必 | 真实候选/受影响/原冲突证据及读取/闭包/保护状态 |
| retention_evidence | Evidence | 必 | 实际需保原结果/处理证据、或已证普通依赖可解除，不用布尔猜 |
| reader_closure_ref | Ref | 实际准备读取存在时条件 | 实际有证读者及原核查路径封闭/原未完 |
| member_revision | Rev | 必 | 实际关系/依赖知识修订 |

**键、关系及索引：** PK(case_id,business_run_id)，索引(business_run_id,case_id)、(task_id,case_id)、case及原result检索键；同owner实际引用RESTRICT至原run稳定身份；run结果删除前检查所有case反向成员、真实条件登记资源及实际原读者，不能只看目标task。result_id待可靠发布时条件必，不造假值。

**生命周期、实际原子集合及安全保留：** 普通真实准备关系登记后才读原值；成员/原依赖与结果比较知识在同一BT保护事务维护，已证解除才清不必要普通关系。必须保留原冲突及原结果不允许删除；原未完/关系未知阻整task。最终确知无必要成员时按实际安全集合清目标普通关系，不改变其他run。

**功能及验收：** BT-24/26/27，原BT-24-T01～06。全部NOT_EXECUTED。

<a id="shadow-data"></a>
### 3.2 Shadow 数据表

<a id="table-shadow-active-head"></a>

#### shadow_active_head — 每symbol唯一稳定活动资格

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| symbol | TEXT | PK；固定规范交易对 | 真实稳定资源，空时仍存在修订 |
| owner_run_id | ID | 条件；真实占有必 | 准确当前SHADOW run；不指REAL/BT |
| qualification_revision | Rev | 必 | 实际资格取得/释放的稳定修订 |
| grant_ref / release_ref | Ref / Ref | 按真实原责任 | 原CREATE取得及原终结释放的实际结果 |
| qualification_knowledge / closure_evidence | Evidence / Evidence | 真实空/占有/未知必；封闭按实际 | 空须有证、原可能CREATE/END未知保保护 |
| updated_at | TimeUs | 必 | 真实可靠变化 |

**键、关系及索引：** PK(symbol)，实际原稳定空键排他及同owner唯一未结束资格，owner_run_id有值核相同symbol/cycle；不能仅条件唯一索引替真实原未知。无当前活动owner时也保稳定资源/修订。

**生命周期、实际原子集合及安全保留：** SH-04同事务取得活动头、cycle及P/S初始化，START不转移资格。SH-13正常或异常真实终结同事务准确释放旧owner并改revision；未知保原可能资格。SH-18只核已可靠释放旧run，不改当前活动头/owner/revision（即使另有新周期），不删稳定键。

**功能及验收：** SH-01/03～07/11～13/17/18。全部NOT_EXECUTED。


<a id="table-shadow-cycle"></a>

#### shadow_cycle — 独立固定周期及原可靠终态

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | PK；不可复用 | 准确SHADOW scope |
| symbol / base_asset / quote_asset | TEXT / TEXT / TEXT | 必；固定；quote=USDT | 真实交易对 |
| create_operation_ref / init_key | Ref / TEXT | 必；各原规范键唯一 | 准确原CREATE/一次初始化身份 |
| created_at | TimeUs | 必 | 实际可靠初始化业务时点 |
| initial_usdt / initial_budget | Decimal / Decimal | 正文保留时必；均>0 | 固定原初始X/B，不是当前资金/未来B |
| initial_target_capacity | Integer | 正文保留时必；≥1 | 原初始目标 |
| drawdown_limit / buy_fee_rate / sell_fee_rate | Ratio / Ratio / Ratio | 正文保留时必；0<d≤1，0≤r≤5/100 | 固定风险及本人模拟费率，不默认0 |
| model_basis / model_identity | Evidence / TEXT | 正文保留时必；不可变 | §2.1实际完整固定规则/来源/版本及精度 |
| initial_source_ref / initial_snapshot_id | Ref / ID | 正文保留时必 | 原source ID/name/revision及S唯一不可变快照；不复制S配置全文 |
| schedule_anchor / schedule_interval / schedule_revision | TimeUs / Integer / Rev | 正文保留时必；anchor=created_at，I>0 | 初始化同事务固定，独立START不改；省略才默认15s |
| initial_p_receipt / initial_s_receipt | Ref / Ref | 实际可靠初始化必 | 真实初始P根/首锚及S快照/runtime原分量 |
| qualification_ref / execution_epoch | Ref / ID | 可靠创建必 | 实际原资格修订和真实执行代次；原Shadow唯一权威 |
| lifecycle | Enum | 必；PENDING_START/STARTED/ENDING/ENDED | 可靠周期阶段；CREATE未决由原操作保护，PAUSED/受限非第二状态 |
| first_start_at / start_operation_ref | TimeUs / Ref | 可靠START时必；未启动可空 | 真实独立启动业务时点/原回执 |
| end_intent_ref / end_mode / end_entry_at | Ref / Enum / TimeUs | 实际正常/异常责任条件 | NORMAL/ABNORMAL原意图及真实开始封闭；异常可无正常ENDING，不伪造 |
| cutoff_at / cutoff_evidence | TimeUs / Evidence | 实际适用条件 | 真实停止推进与合法截止估值/观察边界；未知如实 |
| terminal_at / terminal_kind / terminal_reason | TimeUs / Enum / Evidence | ENDED必 | 可靠终结时点、NORMAL或FAILED/DAMAGED_ABNORMAL_TERMINATION及真实原因 |
| terminal_operation_ref / closure_evidence | Ref / Evidence | ENDED必 | 实际S/T/P永久封闭、正常闭包或异常四条件、原准确资格释放 |
| final_result_id / final_owner_refs | ID / Evidence | 真实可靠终态必 | P原不可变经济、T/S实际执行/快照及原分量引用；不复制第二账 |
| result_coverage / unresolved_effects | Evidence / Parts | 真实终态必 | 原完整/受限/INCOMPLETE、已知未知影响及观察/经济证据 |
| cycle_revision | Rev | 必 | 实际生命周期/固定结果及删除影响头 |
| history_state / delete_operation_ref | Enum / Ref | RETAINED/DELETING/DELETED；后两者原delete必 | 独立历史正文知识 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 原身份/可靠CREATE/START/END/终态/永久封闭、必要原操作及删除回执 |

**键、关系及索引：** PK(business_run_id)，UQ(create_operation_ref规范键)、UQ(init_key)、原final_result_id实际唯一；索引(symbol,history_state,terminal_at DESC,business_run_id)、(symbol,lifecycle,created_at,business_run_id)、实际未完原操作。active_head唯一实际资格，不能以cycle索引替未知；同symbol新周期独立。

**生命周期、实际原子集合及安全保留：** SH-04原固定条件+P/S初始化+active_head原可靠取得；SH-06原START/真实计划不改锚；SH-11重启三许可及换epoch；SH-12/13原END及永久封闭/真实终态/释放同事务；固定模型/初值不可UPDATE，当前P/S值各自权威。正常/异常原事实不随当前市场改。SH-18整体历史删除后正文专属条件/结果/快照引用实际清除，DELETED保原稳定身份/可靠原终态、原init/START/END及必要封闭/原回执；不改当前活动头、新周期或共享策略。

**功能及验收：** SH-01～18，原F04、R03/R07/R08/R10及V/X。全部NOT_EXECUTED。


<a id="table-shadow-operation"></a>

#### shadow_operation — 原周期操作、真实未完及删除接续

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id / operation_id | ID / TEXT | PK / UQ原Shadow域 | 真实原不可复用操作键 |
| operation_kind | Enum | 必；CREATE/START/END_NORMAL/END_ABNORMAL/DELETE_CYCLE | 不以kind绕同键 |
| symbol / business_run_id | TEXT / ID | symbol必；CREATE未证run可空，其他必 | 精确原scope，非当前活动周期 |
| prepared_scope_ref | Ref | 真实拟CREATE身份条件 | 不表示可靠成功 |
| original_command / expected_basis / confirmation | Evidence / Evidence / Evidence | 原规范内容必；按适用修订/确认 | 精确原意图/目标和实际影响；T2准确关联原T1 |
| effect_knowledge / original_receipt | Evidence / Evidence | 原可靠效果必实际值或引用 | PENDING意图与APPLIED终态、真实未成/未知、原实际分量 |
| related_end_operation_ref / related_end_knowledge | Ref / Evidence | 存在T1/T2关系条件 | 原已成意图与未正常完成/实际异常终结分别保，不冒称T1正常APPLIED |
| participant_refs / closure_evidence | Parts / Evidence | 实际责任条件 | 真实S/T/P分量/旧路径及原资格 |
| delete_scope / delete_preserve_basis | Range / Evidence | DELETE_CYCLE条件 | 完整已确认旧scope及真实成员/保留闭包 |
| delete_phase / delete_progress | Enum / Evidence | 删除处理中必 | SEAL/ERASE/FINAL_CHECK及真实前序、准确下一稳定键/last_slice、实际可靠片结果/未解，不另建任务 |
| effect_at / completed_at | TimeUs / TimeUs | 实际可靠边界条件 | 可靠登记与实际最终完成独立 |
| revision | Rev | 必 | 原结果知识 |

**键、关系及索引：** PK(operation_record_id)，UQ(operation_id)，索引(symbol,operation_id)、(business_run_id,operation_id)、实际未完责任稳定扫描；同键核kind/目标/规范内容，不扫描他owner操作。真实跨owner参与引用非第二回执权威。

**生命周期、实际原子集合及安全保留：** SH-04/06/12/13及SH-18真实原外层同库提交；SH-07只读。T1未知先核，T2真实独立本人确认，不覆盖原T1事实。DELETE同一原操作接续，可靠片清除/进度同事务，最终可靠墓碑与回执才APPLIED。保原操作精确必要身份/规范内容/结果，不复制完整可删历史。

**功能及验收：** SH-04/06/07/11～13/18。全部NOT_EXECUTED。

<a id="p04-existing-patches"></a>
## 4. 原详细表定向增补正文（不是另起表定义）

本节为原 DATABASE 实际各表的可合入字段行及约束/关系/生命周期段。原字段/原表索引和原REAL条件除准确列出的模拟适用范围扩展外保持；未列新字段表示使用原实际字段，非空/索引/关系按以下真实条件补齐。原P03全部数据和验收保护。对于仅scope引用而不带直接列的表，优先现有原父键和类型化原Ref的真实可检索组成值；仅确需索引时物理提取准确列，不复制第二业务值。跨owner真实依赖通过各owner公开准备及同库锁核，不SQL联查他owner私表。

<a id="p04-strategy-fields"></a>
### 4.1 Strategy 既有表

**strategy_runtime（#table-strategy-runtime，原L209～243）新增字段行：**

| 字段 | 类型 | 必填 / 条件 | 业务含义 |
| --- | --- | --- | --- |
| simulation_lifecycle_ref | Ref | BACKTEST/SHADOW实际初始化后条件 | 原BT/SH真实固定条件/原外层init/资格及真实封闭依据，非第二权威 |
| simulation_gate | Evidence | 模拟实际运行头必 | BT窄gate或SH窄阶段/真实资格/epoch，见下 |
| history_delete_ref | Ref | 模拟DELETING/DELETED必 | 原准确外层整体删除身份、可靠封闭及必要原修订 |
| history_body_state | Enum | 模拟实际头；RETAINED/DELETING/DELETED | 原真实历史可用性窄投影，仅同原BT/SH删除事务改变 |

在原main_control行说明中追加“SH生命周期权威归Shadow，PENDING_START内部PAUSED不显示已启动暂停；BT无主控和双开关，BT窄gate非业务主控”；原schedule_anchor/interval/revision字段约束在正常有正文的真实头原样保持（SH初始化固定，BT原from）。simulation_gate采用闭合用途结构：

| 用途 | 实际字段及条件 |
| --- | --- |
| BT | originalTaskId/原slotGrantRevision/epoch、固定run及inputRef、position/phase（OPEN_POSITION实际OBSERVE/ROUND/POST等、DRAIN/SEALED）、真实checkpointRevision及实际原前序证据、真实原取消/关闭/终结依据；只在BT原同库事务随原可信checkpoint推进或封闭，不能独立授slot/新位置。 |
| SH | qualificationRevision/原cycleRevision、stage=PENDING_START/STARTED/ENDING/SEALED、epoch、原init/START/END/永久封闭及实际恢复门；实际P早序guard后取S门，仅真实Shadow外层生命周期事务改变阶段；实际S控制/应用/轮仍S权威。 |
| SH pending_round | 原RoundKey、原epoch/control/application/schedule revision、实际准入位置、最近已证处理/封闭范围、M诊断publication head及真实可能目标范围、原固定尝试知识/原FRef（若实际已取得）、真实未解；只当前必要原窗口。 |
| SH realtime_fence/closed_boundary | 原scope/epoch、实际F（M真实fixedRef、inputEpoch、acceptedSeq、实际捕获时点/范围、实际合法需求、前序T/P refs及真实修订）、控制/处理/断连/结束实际边界、真实覆盖/缺口及原未解；不同用途观察引用独立；未知不填推测F，不以max序证完整。 |
| trusted_progress/recovery_basis | BT精确原RoundKey/阶段及已成效果；SH原实际可信轮及实际栅栏，重启三许可中S只持自身新自动门/真实恢复依据，旧T单和本人独立许可由原owner合取；不复活旧Candidate/H/止损。 |

原PK(scope)、symbol、索引及真实固定应用引用保持；加模拟实际head状态的范围扫描索引仅实际需要；不建新gate表。删除保留同一实际已存在runtime的最小永久封闭头：scope/symbol、revision/必要旧execution_epoch、closed_boundary（真实原永久封闭）、history_delete_ref/body_state及真正必要原操作引用；DELETED允许清current_snapshot_id/fixed_config_ref、main_control、开关、非必要control/application/schedule revisions、anchor/interval、trusted_progress/pending_round/realtime_fence/accepted_epoch_seq/recovery_basis及simulation_lifecycle_ref/gate历史正文（如封闭需要原代次或精确旧事实引用保实际必要值）。原这些列的正常NOT NULL/条件必填只对有正文真实适用运行头；删除态不再适用合法运行字段，不造0/假快照。DELETING只准原删除，实际未完/依赖未核不先SEAL。所有新写入口检查真实永久封闭，不因原正文缺失补建；已证未初始化无runtime不造。原REAL END/DETAIL_CLEANUP及SUMMARY_DELETE不改变。

以下各表增补实际关系/安全留存段（原全部字段及约束保持）：

| 表（原锚点） | 模拟字段/约束及真实作用 | 删除/保留 |
| --- | --- | --- |
| strategy_config | 原symbol唯一源、完整配置及版本；不增加BT源表/旧任务外键 | 共享源及ST-03已独立复制的新策略禁止由整体模拟删除操作。普通历史来源说明非持续活动引用。 |
| strategy_snapshot | REAL/SHADOW原scope；SH初始及实际应用快照不变，BT禁止snapshot；原source身份/全文不可变 | SH目标专属快照按真实绑定/请求/原回执/共享证据确定，先安全解除专属引用再删除，无独立快照删除；源及他scope保。 |
| strategy_calc_state | 原scope、固定配置/应用及连续状态、completed_position；BT严格原起点无预热，SH原F连续状态 | 删除已封目标专属连续状态，无逐普通轮副本。 |
| strategy_share_state | 原scope+share实际绑定/状态/H/固定S/触发，BT用固定配置而非snapshot | 仅旧目标份额真实专属状态，未核责任阻删；不改变原H01/H02/J04。 |
| strategy_key_round | 原完整产生Candidate轮、实际固定输入/原时钟及原依据；必要BT祖先/SH真实F引用须可读 | 专属关键轮可随整体删除，实际仍必要真实引用保原证据或阻删，不补普通轮。 |
| strategy_candidate | 原scope、RoundKey、真实固定配置/SH应用、稳定业务祖先及实际控制/epoch/前序引用；BT原历史顺序 | 目标专属候选，关联T真实接纳及原操作核清后按安全集合删；旧Candidate不可重新发布/接纳。 |
| strategy_key_event | 原真实行为/实际时间/依据、原scope | 专属历史事件清，原必要原回执/共享值保留；打印不持久化。 |
| strategy_operation | 原原域operation_id及规范内容；S真实BT/SH初始化、gate、结束或整体删除分量引用实际BT/SH外层原operation（原REAL引用T不改），原结果同外层提交 | 原可靠用户/参与操作、准确原规范内容/原效果及必要防重保，非必要历史展示副本清，不需要原snapshot/runtime全文存在才查可靠原回执。 |

在S原真实身份/成员的必要索引上核(scope,实际稳定键/原operation)，真实scope字段与原父/子关系一致，原行无scope不得猜symbol。原快照/关键轮/状态必要值按固定证据可读或安全承接；删除不创造新候选/原效果。原S全部正式验收及P04-2/3 S增补、ST-DELETE-T01～04保持。

<a id="p04-portfolio-fields"></a>
### 4.2 Portfolio 既有表及唯一模拟固定经济结果

**portfolio_capital（#table-portfolio-capital，原L1723～1759）新增字段行：**

| 字段 | 类型 | 必填 / 条件 | 业务含义 |
| --- | --- | --- | --- |
| simulation_model_ref | Ref | 模拟真实初始化后、正文保留必 | 原固定模型真实值/可靠引用，P不复制策略或规则权威 |
| simulation_lifecycle_ref | Ref | 模拟实际初始化后条件 | 原BT slot/SH cycle真实init及实际外层保护 |
| simulation_execution_epoch | ID | 模拟真实领取/初始化后条件 | 实际原epoch，恢复同外层更新，不重立经济根 |
| simulation_gate_basis | Evidence | 模拟有正文实际资本必 | BT原scope/slot关联及实际epoch/permanentSeal；SH stage/qualificationRevision/cycleRevision、真实START/END及原保护，不独立生命周期 |
| simulation_seal_evidence | Evidence | 模拟实际永久封闭必 | 正常闭包或异常真实影响及原终结/准确永久写封闭 |
| sim_final_result_id | ID | 实际已初始化可靠终态且保结果条件 | P原一次固定经济结果身份，UQ，非E04摘要 |
| sim_final_cutoff_at / sim_finalized_at | TimeUs / TimeUs | 可靠终态实际适用；前者缺证须Reason | 真实停止推进/估值截止与实际固定时点独立 |
| sim_final_basis | Evidence | 真实已初始化最终固定结果必 | 下列无损原经济截面及可读原值引用、原实际覆盖/未解 |
| sim_final_basis_revision / sim_final_operation_ref | Rev / Ref | 真实最终固定结果必 | 原不可变固定版本及真实BT/SH外层结束原键 |
| history_delete_ref / history_body_state | Ref / Enum | 模拟RETAINED/DELETING/DELETED；后两者原delete必 | 原准确删除封闭及正文可用性，仅原删除事务更新 |

**sim_final_basis 结构（原P唯一实际值，不是第二账本）**：

| 实际字段 | 类型 / 条件 | 真实语义 |
| --- | --- | --- |
| scope、symbol、initialRootRef、actualInitKnowledge | 原Scope/Ref/Evidence；实际适用 | 原独立初始化，未初始化无P结果；已初始化异常保真实未知 |
| initialPrincipal、fundingTotals、M/Q/assetParts、principalCash、retainedProfitCash、pendingClassification | Decimal/Parts，实际可证 | 原初始/合法后续资金类别、实际USDT含占用、Q含尾量；取唯一P归属及实际分类，不复制全量逐份额 |
| outstandingAndLiabilityParts、cashCost、economicCost | Parts/Ratio/Ratio，实际可证 | 原真实期末责任/未反映负担及实际双成本，必要真实原T/P引用；BT固定GTC保历史预占，SH正常已全未结收尾 |
| valuationPriceRef、valuationAt、marketValue、valuationKnowledge | Ref/TimeUs/Ratio/Evidence，合法有证时 | 原截止合法PriceEvidence及真实可知边界，缺估值不填旧值/0；无依价分量实际有证可不用价 |
| equityE、unitsU、unitNavV、highNav、drawdown、maxDrawdown | Ratio各自实际可证 | E=M+Q×p−L；原真实U/v/H_nav/DD及覆盖，非正/零规模原保护，不重估旧值 |
| realizedNetProfit、unrealizedProfit、exitEstimate | Ratio各自实际可证 | 完整原实际净利/双成本，预计退出仅原已有合法依据，不页面重算，不重复扣费 |
| returnValue、returnBasis、stats | Ratio/Evidence/Parts | BT真实固定本金收益（E−X）/X，SH实际v−1（合法资金流中性）；未START真实不适用绩效/原现金权益；实际logicalBuy去重、成交/费用及覆盖、原事实引用，已证0与缺证分开 |
| observationCoverage、riskKnowledge、originalApplicationRefs、unresolvedEffects、componentCompleteness | Evidence/Parts | 真实风险锁存、必要实际原NAV观察/完整原经济应用、实际已知未知；不造过去峰/插值或假正常闭包 |

原P资本/归属/应用/NAV唯一经济；固定结果字段只在真实BT-20/21或SH-13最终P SEAL同原外层事务形成一次，不更新旧结果、不复制逐笔全量、不从当前价格重算。BT/SH存sim_final_result_id及可靠修订/必要比较投影；P读原真实唯一截面。该1:1结果与原capital同寿命，复用现有头即可；原portfolio_end_snapshot及portfolio_cycle_asset_reference仍严格REAL E04/真实账户，不扩模拟、不造空账户引用。原PK(scope)，UQ(sim_final_result_id)实际非空条件；索引原scope、模拟实际历史/原operation，真实精确Ratio保持。

模拟P早序guard：SH复用实际事务级稳定scope排他（或有证原稳定行锁），无需新表；在S/T前取得，P实际资本/经济及末端仍在T后。BT按原gate/epoch及P实际资本保护。P原直接HTTP、S/T影响路径及自主待交/回调共同使用实际前序；不从S/T/SH/BT私表取权限。真实初始X/B/target和风险、P原唯一INITIAL_BASELINE、独立资产及E0=U=X,v=H_nav=1,DD=0同原外层初始化事务。BT排队/未初始化取消不造行；SH初始待START禁运行中资金调整。真实END封闭不清零或重算旧账。

删除仅当原所有实际责任/依赖可靠闭合。保已有capital最小永久封闭头(scope,symbol,必要旧epoch、revision/impact或membership实际必要修订、simulation_seal_evidence、history_delete_ref/body_state及必要原回执)；DELETED时初始根/本金、初始B/target、分类/当前设置、原固定配置/模型引用、stats、原经济/容量历史值、sim_final_result_id及正文等无必要字段实际清，原正常必填约束在此明确删除分支不适用（原身份/必要封闭及可靠证据仍必）。不得清实际需要的原操作内容；未初始化不造P墓碑行。原风险/经济/资金写门内先核scope永久封闭，查无不重建资本。原REAL约束不变。

**P其余逐表实际关系与用途补充（追加对应原表关系/生命周期段）：**

| 原表 | 精确实际用途、关系及必要键 | 整体模拟删除时 |
| --- | --- | --- |
| portfolio_asset_ownership | RUN(scope,asset)唯一；模拟account_id为空，独立USDT/base，实际applied_quantity/knowledge；不造PUBLIC_BNB | 目标专属真实资产历史清，不清零、不迁公共；真实共享/未知阻删。 |
| portfolio_funding_source | 真实稳定账户来源及授权资格，模拟不认领 | 不纳入删除。 |
| portfolio_funding_allocation | 原真实来源/认领及承接关系，模拟不造真实账户分配 | 不删除真实分配；若发现模拟异常关联真实来源，实际隔离未证阻删，不自动解绑。 |
| portfolio_reservation | 原request唯一预占，scope准确；模型引用及真实原责任/执行/关闭；BT正常固定GTC仍保历史R | 可靠永久封闭的旧专属R可清，未清原责任阻；不释放为活动资本。 |
| portfolio_reservation_component | PK(reservation_id,component_key)，由真实父reservation核scope；原实际consumed/released/remaining/coverage不重复 | 子项先按真实父键清，原必要真实责任保；不扫asset/symbol误删。 |
| portfolio_liability | 原真实执行域+responsibility_key+实际资产/范围UQ；模拟scope_ref准确可检索、account_id无；未知L与预占独立 | 实际未解负担不删；可靠专属历史清，无假0/重复负担。 |
| portfolio_application | SIM_FILL=(scope,simOrderId,原成交观察身份)；AUTHORIZATION_FLOW=(scope,operationId)仅SH合法调整，INITIAL_BASELINE=准确原运行scope（initKey为原初始化操作及关联核对条件，不参与重新立根）；BT无运行中AUTHORIZATION_FLOW，模拟无REAL_FILL/EXTERNAL_FLOW | 仅真实独占已核根及必要已应用证据；仍有他scope/原必要共享依赖或未核阻删，不改根/修订或重立。 |
| portfolio_application_component | ROOT/RESPONSIBILITY真实互斥原键、scope/对象及原实际已应用分量；无Fill真实责任原responsibility_key不造第六根 | 由真实root/责任、scope及完整成员核专属；原已应用和共享依赖不丢，必要最小原实际值保，不按root ID猜。 |
| portfolio_economic_receipt | receipt_key真实原交付/操作及完整依赖，root或responsibility_ref；实际accepted/applied/unresolved_scope，原delivery可检索 | 原本人及必要经济可靠回执保最小实际值及准确关联；全部原责任永久封闭且无后继依赖后，不需要为每个已依法删除的内部事实保完整回执，内部查询只可如实返回历史不可取/原封闭，不证明未成；无必要专属历史效果可清，真实未清ACK/依赖阻删。 |
| portfolio_application_effect | 原receipt+ROOT/RESPONSIBILITY+component_key；实际before/after/delta及原真实关系 | 按原父、成员、引用及必要原效果保留/清除，不丢安全前序；不建重复差额。 |
| portfolio_pending_impact | 原impact_key、root/responsibility、scope_ref、真实受影响范围/后继/原登记解决回执 | 未解或未知阻删，已核且无必要专属历史可清；不以删除处理pending。 |
| portfolio_logical_buy | 原scope及原真实firstFill/逻辑祖先、冻结B/容量/人工锁；BT稳定业务相对序 | 专属历史按原成员及必要原事实清，不改变他scope容量。 |
| portfolio_share | 原scope及logicalBuy真实关系、份额Q/双成本/W、原稳定业务祖先/分配；SH买入实际快照，BT固定配置 | 专属历史按真实关系清，不强平/卖尾量、不删除共享必要原输入。 |
| portfolio_share_allocation | 真实原买入/退出分配父键、scope、精确守恒关系及原经济分量 | 按实际分量/原根和父键顺序清专属；不扫随机ID或source推归属。 |
| portfolio_funding_flow | SH合法原AUTHORIZATION_FLOW+operation唯一，原流前NAV/零锚及实际类别；BT无此流，不造虚拟公共来源 | 仅旧SH专属流历史可清，原真实操作及必要证据保，不以流抵销或给新周期资金。 |
| portfolio_nav_state | 精确U/v/H_nav/DD及真实观察/零锚/实际原修订；三用途独立 | 专属当前/历史状态清，必要固定结果同原P头实际保留或依法删除，不补估值。 |
| portfolio_nav_observation | 原NavObservationKey、真实业务边界/实际经济/估值证据；BT历史位置，SH真实时序/合法PLAN/REQUIRED_ACTION/FINAL | 专属原实际观察清；原必要依赖/证据不丢；不补未观察峰。 |
| portfolio_risk_state | 固定总NAV风险、真实独立锁存；BT固定不新增恢复，SH原本人恢复及独立约束 | 专属历史清，不解除新运行风险、不改公共状态。 |
| portfolio_operation | 原operation_domain+operation_id+participant_key；BT/SH CREATE/START/END/删除实际外层权威归BT/SH，不套原REAL T；PF-49真实原四类仅合法SH/REAL用途 | 保必要可靠原操作实际值/确认/分量，不要求旧经济/份额行仍可读；不复制结果正文。 |
| portfolio_end_snapshot / portfolio_cycle_asset_reference / portfolio_public_capital / real_active_key / real_cycle | 原真实E04/账户观察/公共与REAL资格，不用于模拟 | 全部排除，不能经模拟删除访问修改。 |

必要祖先明确字段（在原对应字段表追加）：portfolio_logical_buy.stable_sim_origin、portfolio_share.stable_sim_origin，均Evidence，BACKTEST实际业务祖先存在必有，SH仅真实适用时；logical_buy承载原固定历史位置/计划点、真实BUY来源及稳定业务子序/排序版本；share承载该原logicalBuy稳定祖先、原成交观察业务序、实际分配子身份/稳定份额序及版本。portfolio_share_allocation复用原allocation_key、ordinal、predecessor_ref、dependency_refs及父键，dependency_refs补实际祖先引用及业务相对序，不增重复字段。S strategy_candidate.subject/basis与key_round.fixed_input/state_basis承载对应真实祖先/固定位置及前序，不新建祖先映射表。正常REAL不增条件，原主键不改，必要稳定业务键提取实际索引列，不以业务序替经济根或从随机ID推序。原P固定模型/费用单位由实际引用及原scope真实前序提供给PF-33/34/37原五方法，不增加第六经济输入或第二求解。

<a id="p04-trading-fields"></a>
### 4.3 Trading 既有表实际增补

**trading_impact_head（#table-trading-impact-head，原L3284起）新增字段行：**

| 字段 | 类型 | 必填 / 条件 | 业务含义 |
| --- | --- | --- | --- |
| simulation_seal_ref | Ref | 已有模拟T头且实际可靠永久封闭必 | 原准确scope、真实BT截止或SH全未结/异常封闭、原外层终结及实际原责任证据 |
| history_delete_ref / history_body_state | Ref / Enum | 已有模拟头RETAINED/DELETING/DELETED；后两者必 | 原实际删除封闭及真实历史正文知识 |
 
原head_key及实际purpose/scope/symbol、fact/membership/impact/execution/progress revision和真实range_evidence保持权威，原实际请求/订单/观察/交付/保护所有写者受同一资源；真实S/P资格门及原T最终锁核为真实合取，不用单头充授权。删除保实际已有最小原T头与simulation_seal_ref、原实际必要范围/修订及history_delete_ref/body_state；原不必要published_basis_ref/范围显示正文依法清，保真实永久封闭与原回执。没有实际T头且确证无任何T责任者不造新头。原REAL/账户/安装head不改。

| 原表 | 模拟用途/精确字段及关系增补 | 整体模拟删除 |
| --- | --- | --- |
| trading_request | scope必；原candidate或manual恰一，BT仅原自动合法候选、SH人工按TR-10/11真实许可；模型引用固定、BT原配置/SH原买入snapshot条件；原acceptance_receipt、首目标及真实epoch/业务序 | 按完整原请求/原事实闭包清专属；必须保留的同键操作仍可核必要原回执；已安全删除的内部历史事实明确不可取及原封闭，不能据此认定未成或造新request；REAL clientOrderId/原H责任不碰。 |
| trading_request_subject | 原request父键与scope/实际份额固定授权；不跨scope | 按真实父及专属成员清，保真实必要引用。 |
| trading_sim_order | PK(scope,sim_order_id)、UQ(request_id)；原固定model、build_at/first_target、stable_order_key及原稳定祖先；BT真实历史位置，SH真实实时顺序 | 可靠BT截止GTC/IOC真实历史与SH全收尾的原固定证据，专属历史可清；不撤单/撮合或改状态。 |
| trading_sim_observation | 原稳定观察键(scope,simOrderId,原合法目标/责任)、真实目标范围、完整合法输入/实际close/真实质量、实际可知/处理/control/fixation依据；BT历史无实时接收、SH实际F | 专属真实观察及原结果清；未核效果、必要前序/真实依赖阻删，不补过去。 |
| trading_sim_coverage | scope及实际coverage_kind/key、真实半开范围/应观察成员/已成未解及原前序；只在实际有证后推进，不造逐秒表 | 原实际必要终结封闭由真实最小头/原回执保；无必要专属观察范围清，未知不删。 |
| trading_fill | SIMULATED原(scope,sim_order_id,原成交观察身份)唯一；全成/零成、原限价及实际费用单位；异常真实原事实不被正常约束丢弃 | 按实际scope及原根/应用后继核；仅独占已核历史清，必要原安全证据保。 |
| trading_fee_item | PK(fill_id,fee_item_key)，原逐费项实际资产/amount/coverage/revision；由真实父核模拟scope，买扣base、卖扣USDT | 专属已核子项按父/真实原费用应用清，未知/共享阻删；不以删除重算费用。 |
| trading_fact_revision | 原执行域+family+fact_key+revision唯一、scope_ref及真实merge receipt/前序 | 真实原scope/版本/后继完整核；无必要专属修订清，真实共享/原未决保。 |
| trading_merge_receipt | 原input_key唯一，模拟scope_ref及sim_observation_ref真实必；不造A固定T-PAGE | 保实际必要原接收/防重复及原操作原值，非必要历史输入副本清；真实未清影响阻删。 |
| trading_merge_part | PK(merge_receipt_id,part_key)，实际原源子身份及fact/责任/经济交付关联 | 按真实父、原事实及交付完整成员清无必要专属；不以计数假完整。 |
| trading_economic_delivery | 原delivery_key/固定实际factRevision和P目标范围，scope_ref可检索；真实P-ECON/ACK/未解独立 | 原未完/未知或真实依赖阻删；已核必要原回执保，无必要历史清。 |
| trading_cancel_operation | scope及准确原单取消/本人或内部结束授权，BT截止非虚构取消，SH原全收尾真实取消 | 原本人/必要可靠原操作保，专属显示清；不重新执行取消。 |
| trading_operation | 原域/键/准确scope、本人MANUAL_EXIT/MANUAL_CANCEL及实际BT/SH结束/删除参与引用（外层归BT/SH），原真实结果同提交 | 原本人及参与可靠效果最小原值保，实际历史不可取不改原效果。 |
| trading_protection | 真实head_key及scope_ref、原触发/范围/必要证据及原影响，实际未解明确 | 实际未解阻删，必要永久封闭/防重保真实原证据；已证无必要旧专属保护可清。 |
| trading_dispatch_claim / trading_exchange_order / trading_order_alias / trading_legacy_pending_order | 真实账户/REAL/E05原权威及安全留存 | 模拟删除不读写清理；原Claim不删、真实clientOrderId不可复用。 |

trading_request、trading_sim_order的稳定模拟祖先使用原source_content/round_subject_ref/authorization_basis、stable_order_key/evidence，增补真实BT原位置/业务子序及P实际稳定祖先引用（已存在字段实际承载，不新增每轮ID表）；trading_sim_observation原输入实际值/业务序及coverage原依据中补精确SH F/实际控制与处理时序及原可能影响，不增新的F副权威。模拟scope_ref类型化真实组成列（purpose,business_run_id,symbol）可检索，必要真实父键及UQ不变；未知归属禁止按当前symbol或随机ID猜。T-MERGE原事实与P pending同事务；P-ECON原根差额及原可靠回执、准确原ACK分别实际核，删前原闭包必须可信。无第二模拟引擎或逐秒任务表。

<a id="p04-market-fields"></a>
### 4.4 Market、Account及跨用途保护

Market原三表及公开输入权威保持；不新增逐秒普通行情表、规则work表、发布日志表或删除引用账。MK-12实际公开规则准备原临时有界工作；M的LIVE诊断头/实际F固定引用是真实不可变发布证据，S runtime只保当前必要引用/原值及原范围。原market_kline_15m/market_source_control/market_quality_issue的共享实际输入及质量不受模拟删除；必要正式实际依据保独立可读原值/可靠引用，不以普通缓存或数据文件裸路径承担长期必要安全证据。M自己的实际消费者/固定页释放沿MK-10/11/16原合法责任，旧scope已封不新登记，不删除其他需求。Account全部原表不改、不参与模拟实际写或删除，模拟真实私有/凭据/真实发撤/REAL门为0。

<a id="p04-relationships"></a>
## 5. 真实核心关系、数据成员及删除保留

以下ER为逻辑关系，跨owner线表示实际公开事务/类型化引用，不表示物理级联FK或反向私表读取。原DATABASE全局REAL关系图保持；在全局核心ER增加下列模拟局部图。

```mermaid
erDiagram
    backtest_dataset ||--o{ backtest_dataset_block : contains
    backtest_dataset ||--o{ backtest_dataset_reference : guards
    backtest_dataset ||--o{ backtest_task : fixed_input
    backtest_task ||--|{ backtest_run : exact_children
    backtest_history_slot o|--o| backtest_run : current_grant
    backtest_run ||--o{ backtest_reproduction_member : original_result
    backtest_reproduction_case ||--|{ backtest_reproduction_member : protected_members
    backtest_operation }o--o| backtest_dataset : original_target
    backtest_operation }o--o| backtest_task : original_target
    shadow_active_head o|--o| shadow_cycle : current_grant
    shadow_operation }o--o| shadow_cycle : original_target
    backtest_run ||--o| strategy_runtime : fixed_scope
    shadow_cycle ||--o| strategy_runtime : live_scope
    shadow_cycle ||--o{ strategy_snapshot : original_application
    backtest_run ||--o| portfolio_capital : isolated_economy
    shadow_cycle ||--o| portfolio_capital : isolated_economy
    strategy_runtime ||--o{ strategy_candidate : original_round
    strategy_candidate ||--o| trading_request : original_accept
    trading_request ||--o| trading_sim_order : original_build
    trading_sim_order ||--o{ trading_sim_observation : actual_target
    trading_sim_observation ||--o| trading_fill : original_fill
    trading_fill ||--o{ trading_fee_item : actual_fees
    trading_request ||--o| portfolio_reservation : original_resource
    portfolio_capital ||--o{ portfolio_share : exact_scope
    portfolio_application ||--o{ portfolio_application_component : exact_effect
```

真实联系不由ER基数独立证明：BT未初始化无S/P/T行，SH可靠CREATE建立P/S，异常实际原缺证须真实保留；SH旧周期可无当前资格；S/P/T实际未知不能用“无行”当真实无效果。自动候选与人工原请求区别；本图省略原交付/真实公共/原父键细分，完整原表关系保持。

### 5.1 实际键和反向依赖闭包

| 关系 | 必须保护的真实键与取证 |
| --- | --- |
| 任务→子项→数据引用 | task_id+ordinal稳定全集、准确run scope/symbol、dataset_id+content_identity+consumer_kind/key。任务确认同库实际成员；真实引用头保护新增/解除/删除，非计数。 |
| 比较→原任务/结果 | case_id+run_id、真实完整条件索引候选、原P/T结果实际值及实际处理/差异证据。真实跨任务反向成员与真实读者依赖，待核/冲突阻目标整task。 |
| 周期→资格 | SH symbol稳定活动头/owner_run_id/qualification revision；BT单slot/原grant及run；旧终态最小墓碑独立于当前资格，删除不得释放别的owner。 |
| S原快照/配置→T请求→P | BT固定配置无快照；SH原买入/应用snapshot准确scope；原candidate/本人operation、request/reservation及实际份额/逻辑根、真实原祖先。 |
| T事实→P应用 | 真实模拟原scope+simOrderId+原观察成交身份、Fill/fee、fact revision/merge/part/delivery/ACK、P root/responsibility及component/receipt/effect。父键/原scope/类型化引用完整查询，不按symbol或缺scope猜。 |
| 原回执→删除墓碑 | 各owner原operation键、原规范内容/真实效果及实际原scope/目标；删除保最小可靠结果与必要值，旧历史正文不可取不使原回执失真。必要仍引用正文的回执在删除事务承接实际必需值/原引用，否则拒删。 |
| 共享输入/源/独立复制 | 共享原实际值/源配置独立；必要依赖真实保存，不以普通来源说明阻删；实际复制已经独立成功后原历史不再授权/依赖，新源不被删除。 |

### 5.2 删除成员的实际处理矩阵

| 对象族 | 专属无必要保留责任 | 最小必须保留 / 不可删除边界 |
| --- | --- | --- |
| BT task/run | 公共/子项固定配置、历史输入及模型正文、检查点/结果、比较投影、无必要普通关系 | task/run/ordinal/symbol/purpose稳定身份、真实可靠init/终态及原不可复活/原操作/删除回执；必须保留的复现原结果/处理证据阻整个任务。 |
| SH cycle | 初始条件/结果、快照历史引用、原控制/资金/执行展示正文 | 原准确周期身份/可靠CREATE/START/END、终态/真实封闭及回执；当前活动头及其他周期不动。 |
| BT dataset及block/manifest | BT-27无可删成员 | 独立数据集、正文/原保存/BT-08回执保持；仅本目标真实已核无必要引用可清，必要活动依赖/读者阻删。 |
| S | 已封目标专属连续状态/份额状态/关键轮/候选/事件/应用快照及历史正文 | 已有runtime最小封闭、原真实操作及必要共享原值；源、新复制策略/其他scope不动。 |
| P | 已封专属虚拟归属、预占/组件、根/应用/回执非必要副本、份额/分配、合法流、NAV/风险及固定截面 | 已有capital最小封闭、原可靠操作和真正必要原经济/防重依据；真实未核/共享依赖阻删；REAL/public/来源/E04不动。 |
| T | 已封专属请求/模拟单/观察/coverage/成交费/事实修订/归并及已闭交付/保护的无必要历史正文 | 已有T头最小封闭、原可靠本人操作/实际必要原事实与防重证据；未清可能责任阻删；真实订单/Claim/E05不动。 |
| M/A、其他scope | 无 | 共享实际输入、质量/来源、其他需求及全部真实账户、公共资产/秘密不动。 |

**删除顺序的真实安全语义：** 先可靠证实并锁定完整目标/实际各owner成员及保留集合、原永久封闭和真实依赖；必要原值/引用的安全承接先于移除对应正文，同一外层事务内消除目标专属关联，再按真实同owner父子关系清子后父（S状态/候选/快照、P component/effect/receipt及allocation/parent、T fee/part/交付及事实/请求等依实际真实关系和约束）；禁止通用cascade、删除他owner私表或持后序资源再取前序。跨owner旧可靠引用必须变成真实必要保留值/类型化墓碑引用或随专属正文清除，不留悬空仍声称可读的必要证据。原操作所需精确实际内容保留一次；不能证明安全承接/实际依赖解除即不删。所有实际owner成员由自己公开方法提供，同库参与。DELETING/DELETED原可靠终态不改，完整历史读取不可用；合法已完成读可依实际一致性截面返回，不能混读半份。普通只读可用同一短RR/有证等价读取；跨请求/实际可产生后继依赖的读取必须先取得真实目标合法边界、原引用/实际读者保护，删除确认前证其封闭或阻删，不建通用持久读pin平台。用户已经取到的独立普通配置值若按ST-03合法独立新建，不依赖旧对象；不得从已删对象再次取配置。删除不要求关闭浏览器页面，只核真实服务端读者及原可能责任。

<a id="p04-atomic-sets"></a>
## 6. 可靠事务、实际资源及恢复导航

### 6.1 真实全序

BT：原operation/业务原键 → 实际必要单历史槽短资源（队列/资格/实际比较成员及删除封闭） → task/run稳定顺序 → dataset真实引用头（文件门仅BT文件操作在DB外先取，持DB锁不等文件） → S scope/gate → T真实请求/事实 → P资本/影响 → 实际末端logicalBuy/share/application/flow/源等稳定全序。SH：原operation/round/原事实键 →（生命周期owner实际必要）symbol活动头/cycle → P早序scope guard → S scope/control → T真实请求/事实 → P资本/影响 → 实际末端。跨run集合每层按准确稳定身份全序，实际必要集合变化退出重备；P直接SH写同早序guard但不取无关S/T资源，不反查原生命周期owner。M短发布锁只核实际不可变头/捕获，不等DB或调用下游。无REAL门/Account。真实空键须实际排他；等待旧事务后另发新RC核原完整效果及真实成员，不能在等待锁的同一旧SQL快照读结果（LAB-07原保护）。外部IO/文件/长计算/用户确认/大分页在短锁外；有界读与最终锁内实际成员保护不同。删除准备锁不跨页面/确认。

| 原可靠集合 | 实际原子成员及效果 |
| --- | --- |
| BT-DATASET-REGISTER | 原op、dataset头及固定原获取责任/回执；未证不取源。 |
| BT-BLOCK-READY | 文件真实固定预期；门外可靠发布；短事务PERSISTED及原进度；最终真实清单/完整范围证据和READY/AVAILABLE/保存结局。 |
| BT-DATASET-DELETE | 真实文件互斥与原引用门、无必要依赖/实际旧路径封闭→原DELETING/操作；有界文件清理可靠结果；最终墓碑DELETED/原回执；与BT-27严格独立。 |
| BT-TASK-CREATE | 原CREATE_TASK排他、稳定登记序、准确task全部run及固定公共/各自实际配置（ST-17末端源锁核）、BT-06原所有自有排队引用、原回执同事务，不提前初始化。 |
| BT-CLAIM-INIT | 原slot/准确task/run/自有引用、S runtime/无快照/计划、P独立INITIAL_BASELINE及E0/U/v/H_nav/DD和真实初始资产、init receipt及真实ACTIVE/slot同事务。取消先可靠封则不建。 |
| BT-POSITION / CHECKPOINT | 原BT位置准入及S窄gate同事务；T旧目标原完整成员/实际观察、P原经济/ACK、S可靠整轮及全部应处理Candidate、T接纳/后序分别可靠，完整实际结果才advance；进度不可领先，允许原效果已成进度落后，恢复优先原键。 |
| BT-RECOVER / CANCEL | 原旧实际停止/完整结果及固定输入可证，原slot不换owner，BT/S/P新epoch同事务；整批/单项取消原意图与禁止新领取/位置同事务，先核已成初始化及实际旧责任。 |
| BT-END | 原真实到期/取消/可靠失败或本人异常四条件；真实S/T/P永久封闭、P固定结果及T截止原GTC/IOC真实知识、BT终态/原回执、自有slot及不再需正文自有引用释放同事务；全部子项可靠终结时同集合固定task.finished_at/terminal_evidence及适用整批最终回执；未初始化真实无P/S/T不造。 |
| BT-REPRO | 原实际条件/成员短保护下真实比较依赖先登记；实际差异/限制及可靠新结果/受影响旧项同真实事务，真实必要比较结果/处理证据保持；普通待核诊断不阻已经真实闭合的slot释放；与DELETE_TASK串行。 |
| SH-CREATE | 原symbol资格、准确cycle、P/S初始化及初始源快照、真实初始化anchor、原分量/回执同事务；不造正式轮/订单。 |
| SH-START | 同一资格、P早序/S实际控制、原真实firstStartAt/计划不改锚、原START效果同事务。 |
| SH-FIXATION | 真实原可能F窗口先可靠登记；原实际P/S及必要T/P前序/M短保护内捕获真实F及实际引用，S可靠原F/封闭/未解；F失败/未知保原可能窗口，不移F；正式轮随后独立原ST-49事务，F不因轮失败撤销。 |
| SH-CONTROL / FACTS | SH合法P早序保护，各原直接owner命令独立真实操作；T-MERGE+P pending同事务；P-ECON真实原根/分量及原receipt，实际ACK独立；合法S轮/候选/原可信状态原子提交。 |
| SH-RECOVERY | 原真实旧路径及原事实/未完核，原周期/epoch、P窄投影/S原恢复门同事务；三许可分别实际核，旧单合法未来秒可继续，不补停机轮/H/止损/成交。 |
| SH-BEGIN_END | 原正常END意图及真实截止/P/S封新动作，T真实门内即见；原已成责任合法收尾，不提前固定终态。 |
| SH-FINAL_SEAL | 正常全部未结可靠收尾、实际经济/必要ACK核清或异常真实四条件；S/T/P永久封闭及固定截面、原cycle可靠终态/原T1/T2知识、准确自有资格释放与原回执同事务。异常可直接封闭不伪造正常ENDING。 |
| HISTORY-DELETE ordinary | 原本人一次确认/原delete键、完整实际目标/依赖/保留核证、所有目标历史封闭、S/T/P及owner专属清除/必要安全承接、原墓碑和回执同一个真实外层COMMIT，终态不变。 |
| HISTORY-DELETE bounded | 仅真实资源必要：第一可靠事务核完整确认/成员/必要证据、全部目标DELETING及原删除封闭，后续原同键实际有界slice在准确原全序/新RC下可靠清除和原片效果/进度同事务，最后真实完整清除及保留可读、各owner最小封闭、原DELETED及最终回执同事务。未知保原责任，不以查无/max/片数推完成。 |

### 6.2 删除接续实际持久结构（不新增通用状态平台）

BT backtest_operation / SH shadow_operation原DELETE记录的delete_scope/plan保存真实完整确认目标、实际所有子项身份及真实成员修订/原可核关系、各owner真实已确认可清/必保类别和范围/依赖、原封闭效果引用；必要大集合沿原task/run及各owner真实受保护关系，不复制整个历史行集。原delete_progress结构={phase,participantOwner,actualGroup,originalScope,exactSliceKey/实际成员范围,lastCommittedSliceKey,lastReliableSliceEffectRef,actualCompletedCoverage,actualRemainingRange,unresolvedReasons,revision}，按真实稳定组/原键序，可靠片先效果后进度，必要实际片证明由原operation/owner原参与结果承载（可以有证压缩真实连续完整范围，不能仅最大键/空列表）。原所有已证完成范围、真实剩余和必要保留可读证据是最终核查条件，不以progress代实际成员。原精确同键/实际片核查等待旧事务、新RC；查无还须证实际旧路径封闭，不以COMMIT/ACK未知启动第二清理。最终可靠清除后可收缩无必要片细节，仅保原可靠实际删除效果/必要原证据。原S/P/T公开delete参与见删除候选§4，五个现有候选/正式接口组各增读准备及参与方法各一，共10候选方法，不增独立接口组。原22候选方法不改，原T七执行方法不用于删除。各owner仅原实际数据、真实同库事务，不独立COMMIT。

<a id="p04-data-coverage"></a>
## 7. 实际功能数据覆盖及原验收导航

表名使用本稿真实主定义及原既有表；每项功能不等于新增持久表或写权限。只读、预览、纯计算/临时工作仅依赖实际既有数据或合法原临时资源，GET/HEAD/SSE无隐式写。原P04-1～3全部230本owner验收及43跨owner原增补保持；新增45本owner、12跨owner验收见删除候选。原正式2733项、全部69场景/52NOTE/V/X/B/N/SEC/原决议、P03固定设计验收基线不动。

| 功能 | 真实主要数据 / 原子集合 |
| --- | --- |
| BT-01 | dataset真实管理头列表/索引，正文可用性独立 |
| BT-02 | dataset/实际block/manifest及真实覆盖、引用摘要 |
| BT-03 | dataset+backtest_operation+原获取登记，BT-DATASET-REGISTER |
| BT-04 | dataset/block/原操作实际文件预期/发布/进度，BT-BLOCK-READY |
| BT-05 | dataset.metadata_revision+原操作，正文不改 |
| BT-06 | dataset/reference/真实读者、合法历史范围及原输入证据 |
| BT-07 | dataset/完整原引用及文件实际原范围，只读影响 |
| BT-08 | dataset/block/reference/原操作及实际文件清理，BT-DATASET-DELETE |
| BT-09 | backtest_operation DATASET域真实结果，只读 |
| BT-10 | MK-12原临时规则work及固定SimulationModelBasis实际值，不建新表 |
| BT-11 | dataset/原源配置/实际规则条件，预览无任务 |
| BT-12 | task/run/reference/原操作/稳定登记序，BT-TASK-CREATE |
| BT-13 | task列表及真实run聚合/可用性 |
| BT-14 | task/run实际固定条件/终态及实际结果引用 |
| BT-15 | backtest_operation TASK域含DELETE_TASK，原可靠回执只读 |
| BT-16 | slot/run/reference/S runtime/P capital与初始化根，BT-CLAIM-INIT |
| BT-17 | run checkpoint/S gate/T模拟事实/P经济、真实固定历史输入，BT-POSITION/CHECKPOINT |
| BT-18 | 原slot/run及原P/S/T效果/回执，BT-RECOVER |
| BT-19 | task/run原取消意图及关闭边界/operation |
| BT-20 | run终态/slot/reference/P固定经济/S/T封闭及回执，BT-END |
| BT-21 | 原真实异常影响/四条件、原T1/T2及终态/自有释放 |
| BT-22 | run真实固定结果及原P/T/S准确引用/覆盖 |
| BT-23 | task/run原精确排序投影/真实比较知识、case/member |
| BT-24 | reproduction_case/member及原固定条件/真实原结果，BT-REPRO |
| BT-25 | 仍可读原固定配置及原源/数据合法性，只读独立新建预填 |
| BT-26 | 完整task/run及case/member、reference、P/S/T实际依赖与保留，只读 |
| BT-27 | task/run/operation、准确本目标reference及P/S/T真实安全集合，HISTORY-DELETE |
| SH-01 | shadow_active_head/实际cycle及P/S/T真实投影 |
| SH-02 | MK-12原临时规则及固定实际模型 |
| SH-03 | 原资格、源/真实模型及原预览，只读 |
| SH-04 | active_head/cycle/operation+S初始snapshot/runtime+P capital及初始根，SH-CREATE |
| SH-05 | 原cycle/资格及真实P/S前序，只读 |
| SH-06 | 原START/实际firstStartAt、P早序/S控制，SH-START |
| SH-07 | shadow_operation原可靠结果含DELETE_CYCLE |
| SH-08 | 真实M需求、原P/S/T头及有界共享资源，不建调度表 |
| SH-09 | S runtime真实F/原窗口、T模拟观察/P经济及原轮，SH-FIXATION |
| SH-10 | 原P/S/T直接命令、真实P早序/原操作/份额/经济，SH-CONTROL |
| SH-11 | cycle/epoch/S恢复门/T真实旧单/P原事实，SH-RECOVERY |
| SH-12 | 真实END原意图、准确影响及原操作，SH-BEGIN_END/异常条件 |
| SH-13 | cycle终态/active_head/P固定结果/S/T永久封闭及回执，SH-FINAL_SEAL |
| SH-14 | 历史cycle列表及真实可用性/终态 |
| SH-15 | 原cycle可靠终态及P/T/S固定实际结果/必要历史 |
| SH-16 | 原P/S/T页面及SSE准确scope、临时120块，无持久打印 |
| SH-17 | 旧cycle与真实P/S/T闭包、原依赖/资格释放，只读 |
| SH-18 | cycle/operation及P/S/T实际安全集合，HISTORY-DELETE |

### 7.1 原跨owner验收真实落点

| 原候选验收族 | 真实主定义/数据接缝 |
| --- | --- |
| MK-12-BT-T01～02、MK-SH-T01～03 | Market SOURCE/INPUT/PRICE实际规则/发布头，task/cycle固定ModelBasis，S原F窗口 |
| PF-BT-T01～05、PF-QUERY-BT-T01 | P原资本/经济/祖先/NAV/固定结果/准确查询 |
| PF-SH-T01～05、PF-QUERY-SH-T01～02 | P早序scope guard、原虚拟流/原经济/封闭及实际页 |
| ST-BT-T01～04、ST-QUERY-BT-T01 | S runtime窄历史资格/固定配置/可信轮、原只读 |
| ST-SH-T01～05、ST-QUERY-SH-T01～02 | S初始snapshot/实际控制/F窗口/恢复封闭及页/打印 |
| TR-BT-T01～04、TR-QUERY-BT-T01～02 | T原七方法/事实、稳定业务序、实际观察/经济/截止 |
| TR-SH-T01～05、TR-QUERY-SH-T01～02 | T真实门/观察/人工/原收尾、准确查询与通知 |
| ST-DELETE-T01～04、PF-DELETE-T01～04、TR-DELETE-T01～04 | 各owner真实专属/保留/回执、同库锁核/删除封闭及不可复活 |

原43项跨owner验收及新增12项必须在4B按实际原ID/原行语义重放，仅统计不能替代保护；BT-08-T09、BT-20-T06、BT-24-T01～06、ST-52-T09等原语义映射见删除候选§5.2。原D类不关闭。

<a id="p04-data-open"></a>
## 8. C类轻量化、原工程待验及正式合入要求

原有表字段/主键真正可复用才复用：不建立第二资金、模拟撮合/生命周期、统一清理/恢复平台、每秒任务/逐轮持久attempt、永久普通打印、历史文件副本或独立规则缓存。P资本原头承载同scope唯一固定经济截面而非扩REAL E04；三owner已存在的永久封闭头可收缩最小不可复活表示。原正常有正文的约束不为删除态/未知放松；保实际原身份和必要真实安全证据。精确类型、条件唯一性、稳定空键、事务级锁及成员变动、SQL索引/精确Ratio排序/真实物理DDL、真实文件同步及目录封闭、实际公开来源及费单位、所有模拟零真实出口、真实M/F/旧回调/ACK/故障、精度及完整经济纵向闭包、共享资源和大规模删除/恢复/备份灾后、页面/SSE/打印待实际工程证据。LAB-08固定0f9338a93e3e08ba72aabd51148127f85d52cd21与LAB-09固定d88a1e492ae80a0623cfaba01f9d2c02a636ef64原有限方向仅适用承接：共享有界worker/连接/队列/历史块、实际实时优先/资源保留，不硬编码实验限额；原效果优先、稳定业务序、实际进度/栅栏及原ACK，不以缩减夹具证明生产。原F03/F04/F05/P02-PRE-N06、P04-1/2/3全部NOTE及历史审核和D类保持。LAB-11/12/13实施参考独立，不改正式合同/不重复吸纳或实验。

4B在正式DATABASE原表内实际增补上述字段/条件、替换BT/SH骨架、更新原核心ER/联合事务导航及原P03模拟待议当前句，保持原历史记录与已验收固定基线。原table names及原owner章节全部保，原业务/验收前后按实际差异验证，不制造第二权威。本文没有授权正式迁移或工程执行。
