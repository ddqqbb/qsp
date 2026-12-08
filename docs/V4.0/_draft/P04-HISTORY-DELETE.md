# P04-4A｜Backtest / Shadow 整体历史删除及正式合入候选

> DOCS_ONLY，固定父基线 c9dc380e6dc5cf4359643ccda540b1bb37922f91，Tree 1f05933ed4112114977fdd8f29f36ea71363ea28。P04-A01 方案A 已 HUMAN_CONFIRMED（015），016仅授权本次候选编制。P01/P02/P03 HUMAN_PASS及P04-1～3已认可候选完整保护。本稿为4B实际合入材料，不是正式功能/数据第二权威，不代表独立审核或工程验证。全部验收 NOT_EXECUTED。

<a id="delete-common"></a>
## 1. 已确认规则、准确目标及共同删除合同

**正式合入定位**：§1完整共同正文在4B合入SYSTEM retention段之后的 simulation-history-deletion 节（保原retention锚点），§4.1共用结构语义紧随该节；BT-26/27、SH-17/18分别引用SYSTEM主定义，各RESULT保自身完整功能、准确HTTP及验收。SYSTEM不复制具体功能。两owner分别拥有原生命周期及删除权威，Backtest与Shadow无Java相互依赖；无新的共同服务、历史管理模块或程序级清理平台。

P04-A01：本人可整体删除可靠结束且实际安全条件齐备的一个Backtest完整任务（所有原子运行，不得选单项）或一个Shadow完整历史周期。正常完成、可靠取消、责任核清的普通技术失败可删；缺估值、Backtest可靠期末留仓/GTC固定快照不独立阻删。未结束、原操作/封闭/依赖未知、受损未解、必须保留的复现冲突原结果及处理依据禁止删除。与END/取消、BT-08独立数据集正文删除、REAL E05交还/历史清理完全分开。不提供单项子运行/事实/快照、批量/强制/回收站/TTL/归档/通用清理。

### 1.1 真正安全资格（预览与最终核查同一业务判定）
- 精确目标=(BACKTEST,symbol,taskId,实际完整runId/ordinal成员)，或(SHADOW,symbol,runId)。路径与原固定身份一致，不按当前symbol活动头、名称或当前source替原目标；禁止父taskId充runId。已可靠终态只由BT/Shadow原owner证明。BT全体原子项可靠终结，slot不再属于目标（其他实际owner可继续）；SH原资格已可靠释放，可能另有新周期。原未初始化须证实原CREATE/领取可能效果已核清，不创建S/P/T数据来完成删除。
- 原正常/异常结束与实际关闭独立。必要终态、所有原推进、恢复、观察、交易、经济交付/ACK、控制/应用、写/发布回调、原操作和实际读者均须可靠核清或有证永久封闭；未解受损或实际未完后继责任不能删。异常结束本人已接受不完整仅证明原结束意图，不是核清或删除许可；无另建修账/异常解锁入口。真实已成原效果不借删除抹去未核责任。期末合法未成交GTC、原预占及持仓已固定且永久封闭，只是历史截面，不是未清活动责任，不为删除强平/撤核/释放活动资金/计算利润。缺合法估值但其他实际事实及闭包可信允许；不将真实费用/经济未知当估值缺项。
- 以完整实际关系/成员及原责任核查依赖。独立数据集（含正文、原保存/删除、其他读者）、源策略、已独立复制新策略、其他运行、共享Market输入、REAL/公共账户不在可删集合；普通历史来源说明只用原身份/可空历史引用，不赋持续父子/级联责任。目标无权改变他owner独立对象。目标的准确活动数据引用若仍为必要真实依据或读者未闭则阻删；只在真实证据不再需要、原读取路径已证封闭并由BT-06原门实际核验时解除该目标自己的残留引用；不取文件门清正文、不释放他人pin。必要证据若仍须依赖共享真实内容，保原可靠引用及实际必要内容；不能证明安全保留/解除时阻删。
- 复现保护（BT-24）：在原BT实际条件/成员稳定资源内串行登记实际比较依赖、可靠结果及删除封闭。轻量组织复用单历史槽的短登记资源（不占/转移执行slot），task/run稳定锁按ID全序。仅真实需比较的成员先登记可核CHECK_PENDING依赖（可复用原条件/成员记录），再在门外准备原值比较；有证无依赖、已闭读取且真实等价/差异核查完成才释放普通临时依赖。新的run尚未固定时仅登记真实拟结果/原读取依赖，原差异结论在实际新P/T结果及原修订锁核后、可靠终态同一事务形成；不能用预准备结果冒充已固定。已知可能影响而未核清的旧结果必须可靠保护；原比较成员未证、原读者可能在途、实际冲突原结果/处理依据必须保留时，涉及任一目标子项则全任务阻删。不得删冲突另一方、改原成绩或将真实冲突仅存hash；原错误归类有证解除依BT-24记录真实处理，仍有原冲突证据保留责任不删。对于实际不需要的已核普通比较关系可清真实专属引用，不为每个等值结果保存永久对。删除先可靠封闭时，后续比较只能从实际仍保留的可核成员重新准备；不能对已删成绩声称相等/无冲突，不能获得旧值或复活。依赖先成立则删除拒；新条件成员变化退出重备，不因历史槽已释放忽略实际后续核查。禁止通过删除把受限复现结果重新排名。
- 预览/准备必须区分确知可删、确知必要保留和无权操作的集合。必要大集合用真实完整可核的原成员关系、准确修订/范围及有界页/摘要；不以计数、最大ID、hash单独证明全体。无证集合/真实影响无法表达不报eligible。已证无关的其他运行不因一目标待核而冻结。

### 1.2 DTO、本人确认、可见性及错误

共同逻辑DTO（各模块自己的HTTP类型可复用普通Java record，不建公共跨owner服务）：

| 对象 | 精确字段及含义 |
| --- | --- |
| HistoryDeleteTarget | purpose固定本接口用途、symbol、taskId或runId；BT成员由服务器从原task真实读取，不接受客户端成员选择；实际终态及原revision。 |
| HistoryDeletePreview | target、actualTerminalSummary、完整childMembersRef（BT）/原cycleRevision（SH）、actualClosure/operationKnowledge、ownerBasisRefs（各owner实际范围、成员修订、原封闭、影响）、dependencyKnowledge（含复现/共享/读者/原操作）、willDelete（专属历史类别、准确范围及可证数量）、willPreserve（原身份、终态、必要原操作及共享证据）、excluded（非目标）、eligible/reasons、previewRef或等价可核完整依据、有效期。未知计数显式UNKNOWN，不能填0。 |
| HistoryDeleteCommand | operationId、expectedTargetRevision、BT原完整成员引用或SH原cycle修订、原预览依据及实际完整规范确认内容、本人明确确认。拒绝force、路径、任意行ID集合、batch、他scope、客户端自称安全/已结束。服务端锁核实际成员及原影响。 |
| HistoryDeleteReceipt | 原delete operationId、准确目标/原子项稳定身份及原可靠终态、原确认及封闭修订/依据、实际删除完成时点（未完成可空）、可靠清除知识及必要原保留引用、实际范围/结果（可证计数/分类而非完整旧成绩）、原终态不变、实际bodyKnowledge、未解原因（若有）。回执不复制可删历史正文。 |
| HistoryAvailability | 原可靠terminal与独立历史正文知识RETAINED / DELETING / DELETED；原未知用OperationView/FactPart/Reason表达，不增“未知即删完”状态。原结束/失败/取消的事实不改，处理中/已删不能交易或恢复。 |

原HTTP/安全/OperationView遵SYSTEM：准确会话本人授权，400结构错，401/403权限，404对象不可取（不证明原未成），409同键异内容/确认依据冲突，422真实业务不合格，429/503实际资源限制，202/PENDING或RESULT_UNKNOWN只表达真实原知识。既有同键同内容可靠结果优先于当前对象正文已删、原预览过期或源/其他周期改变；异内容仍拒。可靠原拒绝/未成按原合同返回，不能把未知换键继续。新键请求已经可靠删除的准确墓碑可返回NO_CHANGE及原删除结果引用，不另清、改原墓碑或复活；删除处理中仅查/接续原操作，不用新键抢占。

界面：准确历史对象的“删除历史”独立于结束、取消、数据集删除；活动/待核/受损不可删显示实际原因。一次准确影响确认，展示全部子运行、专属记录会实际删除、不能恢复历史/结果、必要身份/回执保留、独立数据集/源/新策略/其他周期不会删除。不加二次确认或输入式强制。关闭页面/退出会话不取消可靠已登记原删除；普通GET/HEAD/SSE/预览不写、不清理、不取证、不调用恢复、不取得新操作资格。沿原页面一GET在途、共享退避及只读原操作观察；失败/未知保原键及实际原因。无全局删除页、批量、通知平台或永久打印。

### 1.3 最小原保留集合及原回执

以各owner实际数据关系为准，逐表归类见 DATABASE-P04 候选 §3/4。BT保taskId、全部原runId/ordinal、purpose/symbol、可靠原终态/时点、真实不可复活及原初始化/结束/删除关键操作身份/回执、必要实际封闭/依赖证据；SH保runId、purpose/symbol、可靠原终态/时点、原CREATE/START（如有）/END/删除身份与必要原回执/封闭。保留稳定ID非全文历史。S/P/T已有实际封闭头可在同一删除事务收缩为最小永久封闭表示，未初始化没有真实头不新造；任何可能旧入口先核原准确scope实际封闭，查无不得新建。实际原操作结果保原域/键、准确规范命令内容/授权（原必须无损实际值，不以hash代）、原可靠效果/必要分量与原身份修订、实际历史正文已不可取的关联提示；原receipt若含安全/防重/原结果真实必要内容保一次可靠值/引用，非必要完整展示副本清除。不篡改原效果为失败、不复制完整快照/账本/结果到回执或墓碑。原请求若本身含必须用于同键比较的配置/实际内容，作为原操作最小必要内容保留，不另存一份策略配置档案。无真实依赖的普通逐轮、观察、专属事实、虚拟经济、应用快照、固定配置及结果正文实际清除；不只隐藏、归档或设deletedFlag仍保全部正文。

共享证据若为真实其他原责任依赖，原实际值和可靠引用须保持且不依赖将删行；仅可在同库实际安全承接中保持所需原值/引用，不能只留指针指向不存在的行。若必须保留整个受影响复现原结果或不能证实可分离的真实依赖，整个删除不合格。原主体无权删除其他主体。备份遵既有维护/灾后合同；历史删除不另承诺擦除已存在独立备份/介质，合法恢复必须维持可证原删除/不可复活责任；无法证连续性按原受控恢复保护，不造防回退账本。

<a id="delete-transaction"></a>
### 1.4 普通同库事务、必要有界接续

1. 门外只读准备完整目标、原终态、实际可删/保留分类、依赖及原owner实际成员/修订和影响；原事务不跨用户确认、网络、文件IO、分页大扫。后台有界读取只用于准备/原合法接续，原GET不启动工作。对大集合使用实际索引及原稳定成员资源，不用摘要代真实原值。
2. 确认先核原delete操作排他；按原BT slot短登记资源（只在真实成员/比较/原资格需要时）→task及全部run稳定顺序→必要dataset引用头；SH仅在原资格核证所需时取symbol稳定活动头→旧cycle→同一P早序scope保护。再按必要S scope门→T实际原事实资源→P资本/影响→末端成员稳定全序，跨run各层按稳定scope顺序取所需集合，不取REAL门、不读Account。原操作排他后等待旧事务结束，再新READ COMMITTED核实际原键及真实终态、实际全部成员/预期修订、原封闭/依赖、原确认及删除分类。S/T/P通过§4公开同库参与核自己的完整实际关系；不能从caller布尔、hash、旧页面、最大修订、仅scope字段或空列表取得安全资格。已可靠新依赖、确认实际影响变化或集合不一致退出重备；不存在的空键须真实稳定排他。先证目标删除与所有会新增依赖的路径共用实际门。
3. 通常一次真实同库事务：在原门内登记本原删除、关闭全部目标历史新依赖准入、各owner实际核查后删除专属正文并最小承接，清目标自身已核无必要残留引用，保存完整实际墓碑及可靠删除回执。S/T/P真实共同事务，不各自独立COMMIT；内部回执不提前报告成功。任一必要失败且证实未提交整体无效果。保留原可靠终态，绝不再结束/初始化/撤单/经济应用、改活动slot/新周期或向数据集发删除。
4. 仅当真实规模不能在合理事务资源内完成才采用有界原操作接续（同一本人确认、同一完整目标、同一原operationId）。第一真实事务在全部目标及必要owner原门内核完整安全资格，可靠登记准确完整授权范围/保留集合/原成员保护及所有目标DELETING，持久封闭新依赖、所有原写及新读者准入；预览不能取得此门。实际仍可能产生后继依赖、跨事务读者或外部正文引用的原读取路径未证封闭不得封闭为可删。普通仅数据库、同一实际短只读RR截面且无后继依赖的GET可按原可靠截面完成，不为其建永久读者表；不能证明该读取范围/后继独立则必须实际原门保护并核闭合。确认后若需分片，锁外准备仅该已确认范围内准确下批原键及保留引用；每片沿原全序及同一删除operation排他、新RC核可靠封闭、实际成员、原前序及保留责任，不持锁等外部IO。实际删除/安全承接及原片结果/可信进度同事务；复用原operation必要阶段和owner回执，不为每表/每行建独立任务或无限事件流水。已证片先核可靠原结果，缺行不能单独判成功。任何新发现的实际必要依赖/未知停止有关清理、保原剩余/必要证据及真实处理中知识；不擅自扩大确认或强制结束。真正原身份/同意范围不变、证据补齐后原键合法接续；若影响需扩大，原授权不得扩大，保真实未解并交本人按原规则处理，不新增通用撤销/部分删除功能。不恢复已删历史或宣称整份结果仍可读。可靠封闭后原终态不回退，旧scope不能复活；释放临时worker、连接不解除原删除保护。
5. 最后同库事务核整个原目标及所有子项、实际应清集合已无剩余、应保集合实际可读、各owner真实封闭及原片结果/引用全部核清、无新增实际依赖/未完；必要owner最小封闭头、BT/SH删除墓碑（DELETED）、原最终删除回执同可靠提交。不能以片数、游标最大、所有表扫空但缺原成员证明或旧ACK代完整。APPLIED仅实际删除完成；可靠封闭/部分清理为PENDING，未知为真实RESULT_UNKNOWN/限制。最终提交未知依原排他、新RC及真实旧路径证明核原原子集合，不重复整批/新操作。
6. 只读可见性：终态未删仍按原完整结果读；DELETING关闭历史详情/比较/复用设置/专属页的完整结果读取（已在途真实后继依赖/跨事务读者须实际保护并先封闭；已证独立同一短RR只读截面可完成，不新增依赖），显示“删除处理中”及原操作；DELETED通常从历史列表/可信比较成员中排除，不返伪造空成绩；直接目标旧ID/分页或详情返回明确不可取/原墓碑知识（原404合同可带准确原因，不暴露越权对象），原操作入口仍可核原可靠效果及删除知识。不得在删除事务内等待浏览器或SSE；已知可靠删除/新历史可用性修订后丢弃旧详情响应，不以稍晚到达的旧截面恢复页面历史或权限。原独立已成复制策略不受影响，旧已删除原配置不能重新复制；并发读要么可靠旧截面且在合法边界完成，要么准确删除/受限，不混接半份结果。后续独立新run按新原身份正常建立；旧scope不得以读/重送/恢复/旧打印创建状态。

<a id="bt-delete-functions"></a>
## 2. Backtest 完整任务删除（正式落点 modules/backtest/RESULT.md）

本段标题及锚点直接合入 RESULT 原BT-25后、数据及开放责任之前；共同规则引用SYSTEM#simulation-history-deletion。HTTP根为原 /api/backtest/{symbol}，下列相对此根。原BT-07/08数据集正文操作不变。

<a id="bt-26"></a>
### BT-26 完整任务历史删除预览

**POST /tasks/{taskId}/delete/preview → HistoryDeletePreview**。请求 expectedTaskRevision?、路径symbol/taskId。复用§1真实安全资格，服务端完整读取原task及所有实际runId/ordinal/可靠终态（含未初始化可靠终态）、原slot和取消/异常原操作、BT-24实际条件/成员/冲突、原数据引用及P/S/T实际原删除准备结果；无资格用真实Reason标记，不以当前比较结果或空列表代证据。实际显示完整任务、子项数与实际身份有界页、任务公共条件及原必要影响摘要；明确不删独立数据集/源/已复制策略、其他运行，不能选择子项。预览只读原可靠截面/实际有界成员，返回原完整可核影响依据；不提前占slot、封闭、解除pin、登记持久删除、开始获取或执行。原可删判断最终在BT-27真实事务重核。

| 验收 | 输入/操作 | 预期及禁止（全部 NOT_EXECUTED） |
| --- | --- | --- |
| BT-26-T01 | 准确完整任务、子运行含正常完成/可靠取消/普通技术失败 | 逐原run核可靠终态、原实际责任及封闭，完整影响可核才eligible；不以FINISHED展示替代。 |
| BT-26-T02 | 部分子运行仍排队、活动、关闭中或原初始化未知 | 整个任务不合格；预览不取消、不放槽、不改变阶段。 |
| BT-26-T03 | 缺期末估值、可靠留仓/GTC截止快照，原经济及执行闭包可证 | 不因上述显示或期末持仓独立阻删；实际结果和影响按原知识展示。 |
| BT-26-T04 | 异常受损未解、原未完经济/ACK或迟到路径未知 | 显示真实受影响成员/原因并拒绝；本人接受不完整结束不等于删除许可。 |
| BT-26-T05 | 跨任务已登记复现冲突，或比较关系/原待核可能依赖未清 | 核真实条件保护和成员；必须保留的原双边结果及处理证据阻删，不将候选列表缺行作无依赖。 |
| BT-26-T06 | 独立数据集仍由另一任务使用、原源及已独立复制新策略存在 | 仅列历史引用及不删除对象；其他任务的合法活动引用不单独阻目标任务删除。 |
| BT-26-T07 | 原目标自身仍有正文依赖、未闭文件读者或原输入证据只依赖正文 | 区分可可靠随目标解除的专属无后继引用与未证/必要依赖；后者拒绝，BT-08准入不改变。 |
| BT-26-T08 | 大量子运行/记录、实际成员或影响读取不全 | 可用实际完整可核成员引用及有界摘要；范围未证不报0/eligible。 |
| BT-26-T09 | 预览后成员修订/复现保护变化、错误symbol/子runId/REAL | 准确拒绝或需重新预览；只读无持久草稿、写、取数、资源解除。 |
| BT-26-T10 | 已删、删除处理中及操作结果未知 | 仅显示可靠删除知识及原操作入口；不返虚构历史或发起新删除。 |

<a id="bt-27"></a>
### BT-27 确认完整任务历史删除及原操作接续

**POST /tasks/{taskId}/delete → OperationView + HistoryDeleteReceipt**。请求原HistoryDeleteCommand（实际expectedTaskRevision、原全部成员依据；不接受任意run列表），准确本人一次确认。原操作域沿BT-15，kind=DELETE_TASK，目标taskId必有且无选定runId；先核可靠同键结果，再按§1.4完整事务。对全部原子运行逐准确scope调用实际S/T/P参与，仅证未初始化且无相应实际原数据者不造参与效果；原task公共固定条件、子运行配置/结果/可信状态和无必要专属事实清除；保真实最小原身份/终态/原回执、必须保持的真实共享依据。原数据集及文件、其原保存/删除操作和独立读者不动。原BT-24必要原冲突成员禁止删除，不为删除修改比较结果。整批可靠封闭前不得有部分子项开始删除；普通单事务优先，必要有界接续仍只有一个原task删除操作。原BT-15新增DELETE_TASK查询，可靠原CREATE/CANCEL/异常回执在正文删除后仍真实可查；不新建独立删除查询入口。结果页/列表按§1.4可用性；删除不释放活动slot、不新建任务、不给新策略许可。

| 验收 | 输入/操作 | 预期及禁止（全部 NOT_EXECUTED） |
| --- | --- | --- |
| BT-27-T01 | 正常任务含多个可靠子运行及完整P/S/T专属历史 | 同一次确认清除完整任务及全部子运行无必要保留责任的历史，保最小身份/终态/原回执；数据集/源/其他scope不变。 |
| BT-27-T02 | 未初始化的可靠取消/普通失败子运行 | 不造P/S/T运行、资本、零成绩或虚构原回执；保真实未初始化终态。 |
| BT-27-T03 | 可靠期末持仓/GTC快照及估值缺项 | 删除历史截面不是撤单/强平/经济应用；不清零、不重新估值、不新建Fill。 |
| BT-27-T04 | 任一原写/终结/封闭/依赖未知、原受损未解 | 整个任务不取得删除封闭，任何专属历史未删；不把异常接受代核清。 |
| BT-27-T05 | 复现比较先登记真实依赖或已有冲突 | 删除锁核拒绝整个任务；受影响双方原值和真实处理依据保持。 |
| BT-27-T06 | 删除先可靠封闭、后来新任务或比较读取 | 新依赖不得取得旧已封对象，重新准备实际可见成员；不重开旧运行、不假造比较一致。 |
| BT-27-T07 | 预览以后实际影响变化、旧确认重用 | 锁核后新RC重新比对完整必要集合；变化需重预览，不扩大删除范围。 |
| BT-27-T08 | 同键同内容重送、异内容、原成功ACK丢失 | 准确可靠原回执优先；异内容409；未知沿原排他/新RC和旧路径，禁止新键掩盖。 |
| BT-27-T09 | 小对象任一owner写失败或明确回滚 | 全部删除/最小承接/原回执同事务回滚，不独立COMMIT。 |
| BT-27-T10 | 真实大对象无法在短事务资源内完成 | 一次确认原操作可靠封闭全部目标后才有界接续；处理中不报已删或展示半份成绩。 |
| BT-27-T11 | 接续片COMMIT未知、进程重启、发现未预见的必要依赖 | 核同原键/实际成员/可靠片结果；不重复经济，不删未授权新成员，不自动恢复历史；未证停止相关删除并显示待核。 |
| BT-27-T12 | 最终仍有待删专属行、真实保留引用缺失或读者未封 | 不得APPLIED；完成核查与删除墓碑/回执原子成立后才完成。 |
| BT-27-T13 | 随后查询旧详情、比较、原设置、旧命令及原操作 | 真实不可取/删除状态，原成功仍可查；同键不复活，独立新策略仍可用。 |
| BT-27-T14 | 与BT-08、其他任务登记/领取及同symbol实时竞争 | 只操作目标task/run；仅取必要短资源，不卡住独立历史推进、数据集正文/其他消费者和REAL。 |

<a id="sh-delete-functions"></a>
## 3. Shadow 完整历史周期删除（正式落点 modules/shadow/RESULT.md）

本段直接合入原SH-16后、原跨owner查询候选和数据责任之前；共同规则引用SYSTEM#simulation-history-deletion。HTTP根为原 /api/shadow/{symbol}，不新增第二根。

<a id="sh-17"></a>
### SH-17 完整历史周期删除预览

**POST /cycles/{runId}/delete/preview → HistoryDeletePreview**。路径symbol/runId、expectedCycleRevision?。读准确旧cycle可靠终态、原CREATE/START/END及可能未决、实际symbol资格已经可靠释放、S/T/P原封闭及真实原历史/快照/经济/执行依赖、原实际M需求/临时读者/打印发布关闭知识。检查当前是否另有活动周期仅为准确归属/不作用于他周期，不将新周期存在作为独立拒绝理由。正常结束缺估值可以；未核受损、原T1/T2或依赖/旧回调未知拒绝。原预览无任何END、撤单、资金流、释放资格、删除、恢复、Market取数或打印控制。页面显示准确旧周期范围、会删除的专属原结果/实际历史及保留证据、明确独立策略及同symbol新/REAL周期不动。其他共同DTO、错误及确认依据见§1。

| 验收 | 输入/操作 | 预期及禁止（全部 NOT_EXECUTED） |
| --- | --- | --- |
| SH-17-T01 | 准确已正常结束周期、P/S/T闭包及封闭可证 | 显示完整实际目标/可删和保留集合，不因合法旧持仓或估值未知独立阻删。 |
| SH-17-T02 | 待START、STARTED、ENDING或CREATE/END未知 | 不可删除，不执行结束/撤单/释放当前资格。 |
| SH-17-T03 | 异常四条件已满足但真实经济/执行/依赖仍未核 | 结束可靠与责任未清分开，拒绝删除；不以本人确认替证据。 |
| SH-17-T04 | 旧历史周期已结束，同symbol另有合法活动周期 | 仅核旧scope；展示新周期不属于删除范围；不取当前周期控制权限。 |
| SH-17-T05 | 源删除/改名及已复制的新策略 | 专属快照可按安全集合删除，源和独立复制策略保留；普通来源说明不永久阻删。 |
| SH-17-T06 | 仍有原读者/必要固定输入或共享证据依赖 | 准确识别所需真实原值及封闭；可保独立必要证据时保留，否则不报eligible。 |
| SH-17-T07 | 原结果统计或成员范围缺证、大对象分页 | 未知不填0；必须有实际完整可核影响，页面可有界摘要。 |
| SH-17-T08 | 原临时打印、M需求释放/旧发布回调未知 | 区分已证无业务影响的独立已封资源与可能晚到路径；后者阻删，预览无清理写。 |
| SH-17-T09 | 错scope/symbol、已删或正在删除 | 拒绝错对象；仅准确原删除知识及原操作入口；不重开历史。 |

<a id="sh-18"></a>
### SH-18 确认完整周期历史删除及原操作接续

**POST /cycles/{runId}/delete → OperationView + HistoryDeleteReceipt**。原HistoryDeleteCommand（实际expectedCycleRevision）、本人一次准确确认；kind=DELETE_CYCLE，原cycle-operations域，runId必有。先原同键可靠结果/未知，再按共同事务及SH真实早序保护取得必要原资源。实际S/T/P专属历史及终态正文、原应用快照、原关键记录、虚拟经济/事实等按完整安全集合清除；保持旧cycle最小真实墓碑、各owner必要封闭、原本人及参与回执。原初始/后继快照引用若只属于该周期可删；源策略或从快照复制且已独立保存的新策略不删。原正常结束全未结收尾早已可靠成立才允许（异常未解禁删），删除不再撤单、结束、调整资金或重新计算；不改symbol活动头当前owner/资格修订、不改当前周期任何状态。M共享输入/其他消费者不动；实际旧需求/临时引用仅原合法自有释放责任核清，不用删除触发新取数或通用清理。原SH-07增加DELETE_CYCLE用途，原S/P/T本人操作仍各自真实查询。旧详情、历史列表、通知及普通读写按共同可见性和原权限，禁止重开旧scope。

| 验收 | 输入/操作 | 预期及禁止（全部 NOT_EXECUTED） |
| --- | --- | --- |
| SH-18-T01 | 正常历史周期含资金流、应用快照、订单/Fill、关键轮 | 一次确认全scope实际清除无必要专属历史，保最小原身份/可靠终态/必要证据和回执，不做资金流或撤单。 |
| SH-18-T02 | 可靠未START结束、真实空单与初始快照 | 按实际存在专属记录清除，不生成策略成绩、取消或新本金。 |
| SH-18-T03 | 缺合法估值但执行/经济和依赖可靠闭合 | 不独立阻删，不按今日行情补原终态。 |
| SH-18-T04 | 旧运行仍受损未解/原操作或真实封闭未知 | 拒绝整体删除，所有原责任及状态不动。 |
| SH-18-T05 | 旧周期删除和同symbol新周期CREATE/START/控制竞争 | 只按旧scope及稳定保护核；新周期的活动头owner/修订、原经济/快照/许可保持。 |
| SH-18-T06 | 锁后真实依赖或确认依据变化 | 新RC重核；不得从旧确认扩大集合或清理他scope。 |
| SH-18-T07 | 相同原键重送、异内容、提交结果未知 | 可靠原回执优先，异内容冲突；未知查原键/真实封闭，不自动换键或重开周期。 |
| SH-18-T08 | 单事务P/S/T任一必要写失败 | 删除结果、全部专属删除和最小保留原子回滚。 |
| SH-18-T09 | 大周期必要有界接续及重启 | 可靠整体封闭后原操作有限接续，部分清除不报完整/成功；原终态始终不变。 |
| SH-18-T10 | 接续未知或实际保留集合缺证 | 停相关清理，核原真实原操作/成员；不补经济、不强制删除、不借新周期完成。 |
| SH-18-T11 | 删除后GET、原控制/人工卖出/应用/旧打印回调 | 历史不可取且原可靠操作可查；新写拒绝，零旧行情/交易/打印复活。 |
| SH-18-T12 | 同symbol REAL、公共账户、其他运行及共享Market依赖 | 全部非目标保持；真实私有读/凭据/发撤及REAL门调用为零。 |

<a id="delete-participation"></a>
## 4. 完整跨owner正式增补（非本批正式修改）

所有以下合同为原有owner接口组的定向增补，不另建接口组、HTTP、SSE、权限服务。复用原参与普通实现，BT/SH用途各有窄公开签名，T一组共同模拟。原22候选Java方法、TradingSimulationApi原七方法全部保持，不借删除接口授运行写资格。本批建议增10方法（S四、P四、T二），原已存在读方法不被改作破坏性调用。

### 4.1 共同参与DTO及可靠调用（合入SYSTEM共同节，各owner仍定义自己真实关系）

以下为共享结构语义而非强制同一Java业务类型：各owner公开入口使用自身窄DTO及原实际事务上下文，BT/SH普通直接适配；P不导入S/T/BT/SH业务类型、不读其私表，S/T沿允许依赖方向。common不承载删除权限、业务协调或状态机。

- SealedHistoryDeleteRead = {scope,symbol,originalTerminalRef,originalOwnerTargetRef,expectedOwnerClosureRevision?,boundedPage?}，准确旧scope，终态/封闭证据是待核输入不是许可。SealedHistoryDeleteBasis = {scope,symbol,actualInitKnowledge,actualPermanentSeal/closure,originalOperationKnowledge,actualDependencyKnowledge,bodyKnowledge,memberRevision/actualMembershipRef,willDelete,willPreserve,actualReadCoverage/reasons}。由本owner同一有证只读截面提供真实完整成员依据，可有界分页准备；不能证完整不给可删结论。原查询无写、不锁跨用户、不读取他owner私表。
- SealedHistoryDeleteCommand = {scope,symbol,originalDeleteOperationRef,exactOuterTargetRef,actualConfirmedImpactRef,expectedOwnerBasis,phase,memberSliceRef?}；phase为LOCK_CHECK / SEAL / ERASE / FINAL_CHECK，仅本次准确整体删除内部原事务用途，不是通用命令路由。调用由真实BT/SH owner在原operation排他及当前实际事务中提供已核原上下文（实际锁/身份/原可靠封闭，不持久化新token，不信调用字段）。本owner验证实际同库事务、对应旧scope、已证原资格/永久封闭及真实依赖/成员，原未初始化仅在确证无本owner实际责任时返回准确NOT_APPLICABLE。原操作同键同内容，外层可靠结果优先；异内容/错scope/实际锁序/确认不符拒绝。LOCK_CHECK不得补取已跨越的早序guard；SH由外层先经P原lockShadowScope(HISTORY_DELETE)取得P早序，再S/T/P按层核查。
- LOCK_CHECK：依全序先取本owner必要早序/实际资源及真实成员保护，新RC查原头、原操作及全部真实依赖/修订；不清除、不释放任何资格，不在持后序锁后补早序。BT/SH外层先完成S、T、P各适用LOCK_CHECK，实际必要末端资源在后序取得，真实集合变化退出。SEAL：仅所有适用LOCK_CHECK实际完成且外层真实同一授权，保存最小不可复活及可靠历史删除封闭（单事务可与ERASE合一，必要接续必须先可靠封全部）。ERASE：仅完整实际封闭/原操作及当前准确全序下清本owner专属已授权实际成员并安全承接保留集合，原片实际清除结果同事务；FINAL_CHECK：验证本owner全部原待清集合及真实必要保留可读，返回实际可靠分量及真实剩余/未知，不能只据最大游标。所有phase调用内部普通方法，不对用户暴露，不为每个scope建额外后台；原分量回执随原外层实际COMMIT才有效。原必要锁保护内禁止新增依赖或旧写；不持锁等外部IO/长计算/用户。
- SealedHistoryDeletePart = {scope,originalDeleteOperationRef,participantOwner,phase,exactSliceRef?,actualClosureRevision,actualMemberRevision,removedKnowledge,preservedEvidenceRefs,remainingKnowledge,originalEffectRef,reasons}。原参与分量复用各owner原operation/原可靠效果组织，必要有界接续按实际原成员键及原操作，不新增每条回执行；最终结果不独立提交或自行报告整体APPLIED。外层终态、各owner历史删除知识及原回执在可靠集合内一致，接续途中只允许准确原删除责任。

### 4.2 Strategy 实际合入正文

正式目标 CONTROL.md 原control-api及ST-18/20/22/23、P04-2/3两窄组之后；APPLICATION.md ST-11～17、HISTORY.md ST-52～59 的原实际用途限定后。原REAL十方法及原五组、原ST功能和验收保持。

```java
// StrategyBacktestLifecycleApi 增补
SealedHistoryDeleteBasis readBacktestHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateBacktestHistoryDelete(SealedHistoryDeleteCommand input);
// StrategyShadowLifecycleApi 增补
SealedHistoryDeleteBasis readShadowHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateShadowHistoryDelete(SealedHistoryDeleteCommand input);
```

S唯一拥有原策略头/快照/控制/轮及历史。上述方法仅服务准确已永久封闭模拟scope，沿原实际S早序、SH真实P早序guard（BT无需额外P早序）、原同库事务及必要末端资源，不能从P/T/BT/SH私表找许可。读准备实际原runtime/真实终态封闭/可能未完轮与控制应用、全部快照/绑定/关键轮/候选/状态/原操作及真实依赖成员；BT无应用快照；SH仅同scope专属快照，源策略不操作。实际源独立复制成功后保新源完整配置，原历史来源不成活动引用；复制读取若实际仍依赖旧历史须可靠封读或准确限制，不在用户确认间保旧路径权限。原已提交本人策略操作及必要真实参与回执精确保留，删除前实际应用、控制、固定F/候选原结果不改为失败。原ST-51内部readOutcome等历史事实若在全部旧责任实际封闭后已被合法删除，返回准确历史不可取及原终态/封闭知识，不冒称未成或重新evaluate；仅实际仍需原内部回执者保精确原值/引用，不为每普通轮建立永久回执。所有旧轮/应用/控制/恢复/打印发布写最终核原scope实际永久封闭及删除封闭；DELETING/DELETED只允许原删除参与和原可靠只读操作回执，不重新创建runtime、snapshot、H、止损、机会或普通打印。按实际成员及引用删除专属计算/份额状态、关键事件/轮、候选、应用快照及无必要固定状态正文；保原身份、必要永久封闭和原操作最小可靠原值；已删真实不可取不补旧配置。原ST-15/16从历史读取复制仅对仍可读原快照，已独立完成的ST-03不受影响；本人已经合法取得并明确提交的独立普通配置值按ST-03独立新建规则核验，不依赖已删历史，不得从旧对象再取值/恢复旧许可。原ST-52/53/54/55/56/57/59按删除后真实可用性读取；不把正常结束本身当删除，REAL原清理/源删除/历史NOTE保持。README候选两组各7、6方法（原5+2/4+2），不加ST功能/HTTP。

| 验收 | 输入/操作 | 预期及禁止（NOT_EXECUTED） |
| --- | --- | --- |
| ST-DELETE-T01 | BT无快照/未初始化、SH有多次应用及已独立复制源 | 按真实scope删除专属历史，源/新策略不删；不造快照或运行。 |
| ST-DELETE-T02 | 未完轮/F/旧应用/控制/打印可能路径未知 | 原真实门内拒可删；已封闭后迟到写不能复活。 |
| ST-DELETE-T03 | 原ST-24/应用操作重送、删除后读快照/关键轮 | 原结果准确可查，旧正文不可取；无隐式写/补算或新源创建。 |
| ST-DELETE-T04 | 外层删除回滚/未知/有界接续与他scope并发 | 真实同库锁序、原分量回执及最小封闭；他scope及REAL不变。 |

### 4.3 Portfolio 实际合入正文

正式目标 LIFECYCLE.md PF-39附属模拟合同之后；CAPITAL.md PF-08/09/38、ECONOMICS.md PF-02/03、QUERY.md PF-47～49/51及RISK.md PF-19用途增补。原REAL15方法、五经济根、真实公共经济及五个PortfolioDecisionInput方法保持。

```java
// PortfolioBacktestLifecycleApi 增补
SealedHistoryDeleteBasis readBacktestHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateBacktestHistoryDelete(SealedHistoryDeleteCommand input);
// PortfolioShadowLifecycleApi 增补
SealedHistoryDeleteBasis readShadowHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateShadowHistoryDelete(SealedHistoryDeleteCommand input);
```

P仅按准确模拟scope拥有真实虚拟经济及必要实际原证据。SH实际P早序在S之前（复用lockShadowScope实际稳定资源；ShadowScopeCheck真实动作类别新增HISTORY_DELETE，仅取旧scope保护并核已永久封闭及真实外层原删除，不授活跃资格、不调用原START/END等转移），P资本/经济/成员锁仍在T后；BT沿原P资本及固定历史资格，不取REAL门。读取完整资本/原归属、实际原reservation及components、原经济根/分量/receipt/effect/待交、logicalBuy/share/allocation、合法流、NAV/风险、固定结果及原操作/真实共享依赖；所有不直接带scope的分量按原父键/实际根/关联核归属。必须区分可靠历史GTC原预占与活跃/未清可能效果，实际原未应用、经济/费用/ACK未清、缺失归属或跨scope依赖未知阻删；缺合法估值不冒充经济未知。删除不是PF-02应用、资金释放、流、清零、SELL、风险恢复或公共交接；不造第六经济根、不改其他run和实际公共来源/资产/BNB/Account。实际只删无必要专属原经济/风险/份额/观察/固定截面，保最小P永久封闭原头及原操作/已核必要证据，不能将旧原根/原授权作为新初始化输入；原已可靠效果同键查询不因正文删除失效。所有P直接HTTP、自主应用/回调和新预占最终门内核准确scope封闭；缺资本头或DELETED不自动建/补余额。删除后原PF只读/历史精确不可取，PF-49原可靠操作仍真实可查，PF-51不为旧已删scope建活动业务/发消息；README两组各7方法，原两组各5保持。原E04真实结束摘要/遗留清理及公共资产不适用。

| 验收 | 输入/操作 | 预期及禁止（NOT_EXECUTED） |
| --- | --- | --- |
| PF-DELETE-T01 | BT可靠留仓/GTC、缺估值、无未清原责任 | 清专属历史而非释放/结算旧资产，不造经济根或实时估值。 |
| PF-DELETE-T02 | 原SIM_FILL/费用/ACK或共享真实依赖未核、子表父键错 | 拒可删；精确根/分量及完整成员，不按空头/计数证明。 |
| PF-DELETE-T03 | SH虚拟流/实际份额/NAV及同symbol新/REAL周期 | 仅目标旧scope，不改公共/其他运行经济、B/风险/资格。 |
| PF-DELETE-T04 | 原P回执、迟到应用/接纳、回滚及有界未知 | 原同键结果优先，永久封闭拦复活，真实分量同外层事务。 |

### 4.4 Trading 实际合入正文

正式目标 SIMULATION.md simulation-api/TR-17及原BT/SH接缝后，FACTS.md TR-03/04、EXECUTION.md TR-10～13、QUERY.md TR-28～30/32/37 用途增补；原TradingSimulationApi七方法保持，追加两个窄方法，无新T功能号。

```java
SealedHistoryDeleteBasis readSealedHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateSealedHistoryDelete(SealedHistoryDeleteCommand input);
```

仅BACKTEST/SHADOW，实际S/P早序及真实T原资源保护内核准确终态、原真实封闭/结束模式、原请求/模拟单/目标观察及覆盖/Fill/fee/归并/交付/ACK、原取消与接管/本人操作、必要保护与真实依赖。BT合法截止保GTC和可靠未观察IOC真实历史知识，SH正常须已完成全部未结收尾；不得用closeExecutionForEnd作删除或把BT历史截面当活动余量去撤单。原未清建单/观察/费用/原应用/ACK、真实异常未解、其他真实原依赖未证则拒。T只删除已封旧scope无必要专属执行/事实/结果正文及实际子关系，保原不可复活、真实必要原操作及最小安全证据；不能按symbol删除真实订单/alias/Claim/Permit/H或他scope。实际交易和原交付所有可能路径门内核原S/P永久封闭及自己实际T头，原仍须保留的已成回执优先只读；TR-14/15原readAcceptanceOutcome/readObservationOutcome等内部历史事实若已在全部原责任封闭后合法清除，则明确历史不可取及原封闭知识，不以查无判未成、不重新建单/撮合。TR-32本人操作及必要原安全/防重回执仍准确可查；不把每个观察正文复制进永久回执。删除不产生新事实、恢复、经济或ACK。普通GET/SSE不触发删除；旧详情准确不可取，TR-32原本人操作可靠结果保持；真实账户、E05及原REAL清理完全不变。README原组7方法加2（9）。

| 验收 | 输入/操作 | 预期及禁止（NOT_EXECUTED） |
| --- | --- | --- |
| TR-DELETE-T01 | BT截止原GTC/IOC、SH正常已全收尾 | 不撮合、不撤/强平、不造Fill；只清无责任的已封旧历史。 |
| TR-DELETE-T02 | 原待交/取消/观察、真实根和跨scope依赖未知 | 完整核实际成员/前序，不以终态/空列表假闭包。 |
| TR-DELETE-T03 | 已删旧scope重送原accept/观察/人工操作、查询旧结果 | 原可靠回执仍可查，旧命令不复活，不输出真实请求。 |
| TR-DELETE-T04 | 删除部分失败/未知及REAL/新scope并发 | 共同事务/准确原片续接，仅目标模拟；真实私有/发撤及REAL门0。 |

<a id="delete-merge-map"></a>
## 5. 实际正式合入、现行合同替换及原验收映射

固定原正式目标（均在 docs/V4.0，原候选身份取本次父Tree；4B需重核实际Blob，不覆盖独立变化）：

| 目标文件 | 原固定Blob | 合入实际位置及责任 |
| --- | --- | --- |
| _draft/backtest/RESULT.md → modules/backtest/RESULT.md | f233c5ac3aec0db2ea37c9926a750c2e71d5cc9f | 原BT-25后插§2并引用SYSTEM共同主定义；BT-24原冲突保护及原查询用途补§1.1/1.4 |
| _draft/backtest/TASK.md → modules/backtest/TASK.md | 85fb1576962fa3fe1beae3a2c21cc6a361a9ca29 | BT-13/14列表详情、BT-15 kind及原回执；BT-12同键原结果不复活 |
| _draft/backtest/DATASET.md → modules/backtest/DATASET.md | b44c22b7ccff219f0b3b9df0c24c4b8f520141fe | BT-06独立活动引用、BT-07/08不变；当前待议改为独立已确认合同引用 |
| _draft/backtest/EXECUTION.md → modules/backtest/EXECUTION.md | 34d526d64abf4c325ebac724d1551e093454f70c | BT-20/21、P sealBacktestCapital末尾引用独立删除，终态不自动删 |
| _draft/shadow/RESULT.md → modules/shadow/RESULT.md | 4fcfb47df205b94e39e6ca1e14748342e5247f68 | SH-16后插§3，SH-14/15/16旧历史及UI可用性 |
| _draft/shadow/CYCLE.md → modules/shadow/CYCLE.md | eac9c59915406484ca195750df21a91a938aecc6 | SH-07原操作用途、原CREATE/START结果及永久封闭 |
| _draft/shadow/EXECUTION.md → modules/shadow/EXECUTION.md | e8fd4689152ed347dc9e3e30f111aee54b7ed7f2 | SH-13实际结束与临时资源，独立删除不改变终结 |
| modules/strategy/CONTROL.md | 076c454d2190f8d45c4caba8c9c69f4ffea6cba0 | §4.2原两窄组及ST-18/20/22/23 |
| modules/strategy/APPLICATION.md | 370f003f98f2934f06eedcceab24d2e23847eb84 | §4.2 ST-14～17快照/复制/留存 |
| modules/strategy/HISTORY.md | 1b9a0b0cf1d52f9316c4a4a65df3218e3b7f7b3c | §4.2 ST-52～59可用性/原打印 |
| modules/strategy/README.md | 7e0a7da395c28eabd3e987df457f3c82b645c5e5 | 原两候选组5→7、4→6及验收导航 |
| modules/portfolio/LIFECYCLE.md | d068da9a8128fba4d52a939a5499bafbadd54a0a | §4.3实际参与组 |
| modules/portfolio/CAPITAL.md | cc1d8b723e2b231ac67eda77a243b28c8e4df0ff | PF-08/09/38旧scope封闭及只读 |
| modules/portfolio/ECONOMICS.md | e05091e43c259b69d66e9316674fc211600c125b | PF-02/03实际原根/回执及永久封闭 |
| modules/portfolio/RISK.md | c713f8b4f940e3bac0a2facdec2b3b39786618a8 | PF-19历史可用性，不重新估值 |
| modules/portfolio/QUERY.md | 06dc458a12d7a68e739d311e04da965b58e42069 | PF-47～49/51准确不可取与原回执 |
| modules/portfolio/README.md | 8b42d358819c401c391e0d88aeddc8f72a928678 | 两候选组各5→7及验收导航 |
| modules/trading/SIMULATION.md | 45b30cede7d5d9cac4fc77c840c2068b80c3f49d | §4.4 TR-17原组及实际终态隔离 |
| modules/trading/FACTS.md | a48bca858d6737dcdbf7b3e511cb07094d826067 | TR-03/04原事实/待交/ACK |
| modules/trading/EXECUTION.md | 49762bd22af78059a6ebfe4779f9f78874700f42 | TR-10～13旧scope/原人工回执 |
| modules/trading/QUERY.md | 97bb731393407ca3875cc32de61fdab41981ab2a | TR-28～30/32/37查询/通知 |
| modules/trading/README.md | d9a08c3b0fac8a05377fdd4e500787bfeaa34d1f | 共同模拟组7→9及验收导航 |
| 02-SYSTEM.md | 02ae55f28ba164b478130df326754768212a5df9 | retention后插§1及§4.1，锚点simulation-history-deletion；coordination、共同生命周期定向对齐 |
| 03-DATABASE.md | 95d98dcec40017c6a4b869b0052df7944303ce0a | DATABASE-P04完整详细候选唯一权威合入 |
| 05-PENDING.md | dbed52ef8eda5726d0cb040fe7941f5e35edf58b | R08现行留存/F03/F04/当前P04议题与落实 |
| 04-DEVELOPMENT.md | 8216afdaf79c950f9dbb9ca8eb94475a7763a3eb | P04数据、真实联合验收、原开放责任 |
| 01-INDEX.md | fc4d2465f05e65d78fe1997238648c3a97ca6d39 | 两模块正式导航及统计 |

### 5.1 可直接替换/追加的当前业务句段（历史批次记录不改写）

- SYSTEM retention 表原“Backtest / Shadow 历史”行完整替换为：**可靠终态与整体历史删除分离；按P04-A01，仅本人一次明确影响确认、实际全部必要原操作/封闭/依赖及保留责任已核清的Backtest完整任务及全部子运行或Shadow完整历史周期可删除。实际清除无必要专属历史正文及结果，保最小原身份、可靠终态、不可复活、原操作及删除回执和真实必要共享证据；未结束、受损未解、未知或必须保留的复现冲突结果不得删。独立数据集、源策略、其他运行及REAL/公共不动。无单项/批量/强制/TTL/归档；详见两模块RESULT。** 原REAL行、R07普通轮和30日例外保持。coordination共同模拟段追加§1.4实际BT/SH锁序和仅实际原owner参与的限定；保原REAL全序及旧路径规则。
- PENDING R08原1518行、F03原2266行末未确认句、F04原2312行未确认句、2359路线及2367当前待议段，按实际原段落只替换当前“待议/未确认/保原留存”语义为：**P04-A01 已 HUMAN_CONFIRMED 方案A；可靠结束不自动删，满足实际安全条件可经独立完整任务/周期删除（BT-26/27、SH-17/18），保护原冲突、真实必要证据及所有非目标；原R08源/快照独立、BT-08数据集正文删除、REAL E05和历史NOTE不改变。** 在PENDING增加本决议准确独立小节，完整§1已确认规则及正式主定义引用，R08 NOTE-04保原历史文字加现行落实指引，不新R11。
- BT-24原L106句“原冲突、处理证据及所有旧结果长期保留；R07精简后不保证逐轮定位。”完整替换：**原冲突、实际处理证据及必须保留的受影响原结果长期保留；无必要复现依赖且满足BT-26/27全部安全资格的完整任务可按P04-A01整体删除，不准为解除复现限制删除任何必须保留的原结果。R07精简后不保证逐轮定位。** 在L104/105末增加§1.1实际比较成员/删除封闭同门规则；L162“原结果不删”限定“必须保留的复现冲突原结果不删；其他符合BT-26/27完整任务独立删除”。不改原等价条件、比较算法、原处理证据或成绩。
- BT-13/14、BT-22/23/25以及SH-14/15/16的查询返回处理在原终态/实际历史可用性段后追加§1.4第6项全文；目录分别增四功能及接口；不更改未删除对象排序/经济/页面功能。
- BT-15原kind枚举追加DELETE_TASK，并追加：**DELETE_TASK必有taskId，不接受选定runId；原已删目标仍以可靠原墓碑核归属，原可靠CREATE/CANCEL/ABNORMAL_END及删除回执不因正文删除而失效；附当前视图时如实表达DELETING/DELETED。** SH-07 kind追加DELETE_CYCLE，并追加同义准确runId/原CREATE/START/END及删除回执规则，原T1/T2知识不改。原操作重送遵§1.2；不增加HTTP。
- Strategy APPLICATION ST-14/15当前留存句“Shadow及Backtest不套REAL删除例外，整体历史删除留P04。”替换为：**Shadow及Backtest不套REAL删除例外；Shadow专属快照随符合P04-A01安全条件的完整历史周期实际删除，Backtest不建应用快照。可靠结束本身不删，源及已独立复制新策略不受影响，无单独快照删除。** HISTORY ST-52前共同留存增§1.4可用性规则；原30日例外、真实必要证据及普通轮精简不变。
- 七份候选当前正文的P04-A01未确认／整体历史留存不变措辞（DATASET末段、TASK末段、EXECUTION BT P封闭及末段、RESULT末段、CYCLE数据段、SH EXECUTION第5步/末段、SH RESULT末段），定向替换为：**P04-A01 已Human确认；可靠结束与删除独立，现行完整安全删除见BT-26/27或SH-17/18；原固定结果在未依法删除时保持，真实必要证据及其他scope不变。** 原批次“本批不编制删除”与历史题注在WORKFLOW固定历史追溯，不把当时授权改写。DATASET BT-08及原验收仍明确只删输入正文，不删任务结果。正式迁移消除候选副权威，保原完整验收与旧历史追溯。
- DEVELOPMENT P03数据责任末“P04...整体历史删除另议”当前句替换为实际已确认及两模块主定义引用。P04新增联合验收入口需逐功能、字段、原验收和D类映射，全部NOT_EXECUTED；既有B/N/SEC、69场景52NOTE及全部原责任保持。
- INDEX、各README正式导航：BT-26/27、SH-17/18四功能四POST，原BT-15/SH-07查询用途；M/P/S/T原43增补和本批新增12跨owner验收按实际落点各列一次。最终目录以实际合入机械统计，不预先标HUMAN_PASS。

### 5.2 原验收映射（保持原ID及除授权变动外的全部语义）

| 原验收/正文 | 迁移后精确语义与处理 |
| --- | --- |
| BT-08-T09 原历史结果、复现冲突及证据依赖 | 原文不变；本用例仅BT-08数据集正文删除不删历史，必要依赖阻删。BT-27独立新授权，不能混计或改BT-08。 |
| BT-20-T06 未初始化可靠取消/失败、task部分结束 | 原文不变；终结不会自动删历史，不造本金。随后独立BT-27仍要全体可靠终结及全部真实安全条件。 |
| BT-24-T01～06 | 原等价性、实际经济结果、双边冲突、真实核查/排行保护不变；必须保留的冲突及原处理证据不可删，BT-26/27新用例补删除竞争与全任务阻断。 |
| BT-15-T01～03、SH-07-T01～03 | 原文保持同键可靠结果、异内容冲突、准确归属及GET零写；增加删除kind的覆盖由BT-27/SH-18新验收承担，不修改原未知规则。 |
| ST-52-T09 原固定历史按实际保留可读，只按有证清理结果显示，不扩展REAL例外 | 原文保持；P04-A01独立删除不是扩展REAL例外。新增ST-DELETE覆盖实际模拟专属历史删除和原可取性。 |
| BT-22/23/25及SH-14/15/16原全部结果、比较、复制、显示验收 | 保持未依法删除的真实固定结果和可靠查询；合法删除后新验收检验不可取，原独立复制成果不动。不修改经济/真实覆盖/固定终态。 |
| ST-13-T08 原源删除、固定快照、同键及后清理；ST-15/16复制 | 保真实原操作及独立源，快照仍按scope/真实必要证据；只在独立P04-A01整体删除后原历史不可取。 |
| 原R08 NOTE-04、F03/F04、V/X及全部原技术待验 | 保原历史确认和技术验证，定向承接本新产品决议；不降低原源/快照独立、三用途隔离、原效果或恢复。 |

本批新验收只增BT-26/27的24项、SH-17/18的21项（合计45）、S/P/T各4项跨owner（12），原230/43与2733完整保持；原43增补对应候选实际行由4B定向重放。不提前混计为正式功能。实际移植时凡发现其他原验收明确要求与P04-A01已确认语义冲突，必须给实际原行及等价定向映射（不只数量）；新A/B及超白名单独立确认。

<a id="delete-open"></a>
## 6. 联合待验及本批边界

本批候选仅静态设计；实际完整成员锁/新RC、原键空排他、删除/比较/复制/读者/旧回调竞争、单事务回滚与必要有界接续故障、数据库和实际文件/备份恢复、跨owner原引用及真实SQL资源、共享调度、页面/分页/SSE、模拟真实出口0，均须工程验证。LAB-08/09原有限证据与全部NOTE保留；不重跑、不过度宣称生产通过。原P04-1～3全部候选及原R01～R10、H-A、N1/N2/N3、69场景、52NOTE、F03/F04/F05、V/X/B/SEC及全部原工程待验保持。本批不进行正式迁移、Codex、P05/P06或代码/真实账户操作。
