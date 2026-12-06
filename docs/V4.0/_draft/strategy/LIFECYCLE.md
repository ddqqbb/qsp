# Strategy｜J09-1 REAL初始运行依据及首次启动专项

> DOCS_ONLY。Human确认J09前置、三项A类决议、Portfolio周期权威/Trading编排及本批六文件白名单；父基线 [8765517a](https://github.com/ddqqbb/qsp/commit/8765517a3181b5fadc6baebd0bddbda960c8fcec)。本专项补原[ST-17](../../modules/strategy/APPLICATION.md#st-17)、[控制固定计划](../../modules/strategy/CONTROL.md#a01-evaluation-interval)、[ST-46](../../modules/strategy/EVALUATION.md#schedule-anchor)尚缺的实际公开事务参与，不改正式P02正文及539验收、不增ST功能号或HTTP。与[PF-39/40](../portfolio/LIFECYCLE.md#pf-39)、[TR-18/19](../trading/LIFECYCLE.md#tr-18)共同构成实际合同。原J04、[J08-5恢复专项](CONTROL-RECOVERY.md#st-21-22-mixing-recovery)及正式CONTROL保持；终止/清理接缝留J09-2～5，P04另行授权。全部NOT_EXECUTED。

<a id="real-runtime-participation"></a>

## 原初始化/首次START最小真实参与

Strategy仍仅依赖Portfolio/Market；不导入Account/Trading类型、不直接查其私表、不成为第二生命周期权威。读实际REAL周期经[PortfolioRealLifecycleApi.readRealCycleBasis](../portfolio/LIFECYCLE.md#real-cycle-api)准确scope/symbol取得原P权威及实际头；正式轮、控制、应用、恢复、候选当前性使用该真实投影与原自身实际状态，待START/未知/结束无新正式轮。Trading组织原本人事务，Strategy独立核自身原资源及固定依据。原StrategyConfigApi.fixSavedConfig和原5个公开组/原签名不改。

### 1. 候选公开组 StrategyRealLifecycleApi（3方法）

| 方法 | 实际边界 |
| --- | --- |
| lockRealLifecycleControl(RealLifecycleControlCheck) → RealLifecycleControlLocked | T已持共同门/原操作及P稳定键，在scope/control位置取得S准确拟scope/原运行头及必要原控制资源，核CREATE无既有runtime/未清旧路径或FIRST_START原完整待启动依据、原预期控制/应用/计划/实际代次。仅同一RC内部锁核证据；不得先取源/应用/末端P资源，不访问A/T。 |
| initializeRealRuntime(InitialRealRuntimeCommand) → InitialRealRuntimeReceipt | 仅同一原CREATE事务，已有S早序保护、A/T/P前序真实核验，在末端资源位置调用原ST-17 fixSavedConfig（原源资源锁与save/delete同一保护），创建准确初始snapshot、runtime、固定interval/计划身份及原S分量回执；不独立COMMIT、授START/交易或调用原evaluate。 |
| startRealRuntime(FirstRealStartCommand) → FirstRealStartReceipt | 仅同一原FIRST_START事务，S早序保护及P实际必要经济/资格已核，核当前实际应用/版本/原计划及合法原未启动前态、本人确认/实际时间；保存一次首次START实际anchor及原控制变化/必要执行栅栏与回执。不再fixSavedConfig、不改原snapshot/interval或建轮。 |

| S自有值类型 | 必须表达 |
| --- | --- |
| RealLifecycleControlCheck / Locked | 精确REAL scope/symbol、原CREATE或START operationId与实际本人确认引用、P权威拟建/原待START的本次已保护证据（P自有可核实际投影引用或基础值）、预期S头/控制/应用/计划修订及实际完整必要资源、真实事务上下文；Locked只在本次真实同库新RC有效，返回实际所核资源/前态/缺证，不能由前端声明持锁或已确认。 |
| InitialRealRuntimeCommand | 原locked及合法本人CREATE内容、准确sourceId/expectedSourceRevision与本次预览的完整固定内容/版本身份、实际固定intervalUs、P本事务经济/资格锁核证据引用、原操作/候选准确scope、实际初始化业务时点。原初始身份不重复，不能传任意fixedConfig覆盖原源。 |
| InitialRealRuntimeReceipt | scope/symbol、实际snapshotId/不可变来源与版本引用、实际runtime/application/control/execution/plan修订、固定interval、anchor未成立的UNESTABLISHED状态、原创建时点/分量回执及实际保持项；内部结果暂定至T外层可靠COMMIT。 |
| FirstRealStartCommand / Receipt | 原locked及原本人START确认、准确已成CREATE/实际现行snapshot和计划身份/interval、真实P本事务核验引用、实际经原时钟核定的START业务时点，当前方向/预期控制及相关独立限制；返回原firstStartAt/anchor/plan修订、实际控制/执行代次、必要栅栏/事件及原分量回执。不得调用者任意指定anchor/清原因/重置状态。 |

### 2. CREATE固定实际内容（原ST-17）

1. T在门外通过StrategyConfigApi.readConfig/validate固定已保存准确源及完整配置/格式/组件版本、本人选源原修订与实际影响；普通预览不fix、不建snapshot。最终S在原scope/control位置先核实际拟scope无旧runtime/候选/未知，并依真实P锁核证据保证准确CREATE而非普通应用。A/T/P前序核后，在末端与源保存/删除共用原源排他调用fixSavedConfig(symbol,id,expectedRevision)，核原实际内容/版本及合法性；若实质变化/删除先生效拒旧确认，源固定先可靠成立后原删改不破坏已固定内容。不可用当前同名源、后来配置或hash替代，门内不做大验证/取行情；完整必要资源事先固定，变化退出全序。
2. 复用strategy_snapshot（原sourceStrategyId/name/revision、symbol、真实完整fixedConfig、formatVersion/algorithmVersions、原applyOperationId及固定时点）及strategy_runtime（scope/symbol、唯一当前snapshot指针、application/control/执行代次、固定interval/计划身份、实际可信初始化及原回执）。新run首个snapshot仅一次，不与其他run复用snapshot身份；同源同内容普通重复应用仍沿S02原规则。首个snapshot及实际指针、真实初始化原固定事实与P初始经济/T回执同事务，无独立strategy初始化命令/快照HTTP。
3. 初始方向true/true，待START通过P独立生命周期隔离全部新正式轮/自动/人工发撤。main_control在尚未首次START阶段仅作内部无自动推进的初始控制值（候选组织PAUSED，不把待START展示成已启动暂停），本人首次START明确启动才设RUNNING；原待START合法方向/应用及资金配置修改保持，START不把方向重设双开。计划固定实际正intervalUs（默认15000000仅新初始化省略值，精确微秒），分配本run稳定计划身份，scheduleRevision按实际计划建立，anchorAt缺省UNESTABLISHED而非0/创建时刻；不得存在原正式进度/未完轮/Candidate/机会累计/追踪份额。新空初始状态须有证，不为不存在share预建H/止损/指标递推结果；计算状态按首次合法正式输入建立，不能预造旧数据。新周期执行/控制原代次唯一、真实不继承旧许可，初始原恢复依据只表达尚未START与实际限制；不是解除风险、混用、灾后或其他原运行恢复门。
4. 同事务只存必要原固定/控制实际依据及原strategy_operation分量回执，原operationId与T/P原操作关联；不另立跨owner回执平台。S内返回非最终成功；外层失败整个CREATE无S/P新效果；未知保准确原身份和锁核证据，原S与P/T全部结果可靠一致才可进入后续。缺运行头不能由GET/恢复补建。

<a id="real-first-start-anchor"></a>

### 3. 首次START、实际anchor及调度交接

1. 只对准确P原完整待START的实际REAL scope核S当前头/现行应用snapshot（可能经原待START合法应用改变）、真实固定interval和计划身份、实际当前版本支持、原控制/方向与实际恢复/限制、无已成START/旧未决推进；不得重读源策略或要求原source仍存在，不重初始化指标/H/机会或资金。原待START合法方向设置保持。若源后来删除/编辑，原固定内容仍能独立使用；实际固定版本不兼容如实拒依赖启动，不静默升级。
2. 门外预览只读现行固定内容及实际计划、当前方向/实际保持项；T按真实依赖取A/T/P证据并锁核。在同一事务中，由T与S使用原系统可信业务UTC微秒时点（同次本人START实际生效边界，不用客户端时间、查询/ACK、事务开始时间代替实际资格），固定唯一firstStartAt和真实anchor=该次有证START业务时点；原interval不改，计划身份/修订只作本次实际锚建立所需推进，不生成第二固定计划。具体真实时间与COMMIT/线性化连续性待工程证据：若实际边界/时间不证，不发布可调度资格；可靠已成但响应/发布未知按原键查，不重取anchor；不能证明未生效且封旧路径不得重新提交。T/P保存同一实际START时点及S不可变计划引用，P生命周期与S主控制RUNNING、原必要执行/控制代次和可靠回执同事务；S不自行提前开调度。
3. 原CREATE/START仅一次；首次START不解除原独立风险锁存、持续混用、账户/灾后禁写或其他实际门，不以同一按钮替代ST-22或风险恢复。S当前性合取真实P生命周期、原S控制/应用/计划及实际其他依赖；START原可靠成立后按已保存P/S实际头激活原共享有界调度，不在DB门内注册外部任务/联网，不以异步通知作为唯一事实，不为每个symbol新线程。原业务失败/未知或必要发布未证时不启动；重启发现可靠START必须按原普通重启本人恢复（未START仍待START，不误当恢复）；若START实际结果未知先核原键，不能借普通resume补第一次anchor。
4. 实际计划点 point(n)=anchor+n×interval，n≥0，精确UTC微秒。仅真实有证的当前合法窗口、原生命周期/控制/恢复、实际原前态及行情/输入准入符合ST-46才触发新轮；不补CREATE至START间的点，也不补已错过的合法点；不强制墙钟相位或为调度延迟更换anchor。不把START响应、GET/SSE、页面进入、行情回调当一次正式轮。必要合法Market需求通过原MK-10实际owner按用途登记/共享，合法输入固定仍ST-47/MK-16，样本不足按原三态/限制而非预造历史判断；实际取证失败不改变已可靠START时点、原计划/控制或赋交易许可。
5. 普通暂停/方向、应用、风险/混用恢复不改固定interval/anchor；可靠START原回执优先且不复活后来失效原轮；结束A-02单向封闭在J09-2～3落实，本稿不新增撤回/结束或清理方法。原正式CONTROL与APPLICATION/EVALUATION及原H/止损全部保护。

联合验收编号见[PF-39/40](../portfolio/LIFECYCLE.md#pf-39)及[TR-18/19](../trading/LIFECYCLE.md#tr-18)，不重复计S功能及验收。实际S早序与末端锁、P/S/T同库传播、源删除竞争、原anchor真实时钟/持久化、实际共享调度和旧路径、ArchUnit、正式迁移及P04适配均NOT_EXECUTED。


<a id="real-end-runtime-participation"></a>

## J09-2 结束进入及Strategy实际封闭专项

> 父基线 [181999e0](https://github.com/ddqqbb/qsp/commit/181999e0343bb0fd593bcc8d09c5adfaf687fab5)。Human已认可J09-1及本批前置/四文件授权、A-02单向结束。原CREATE/START专项全文及正式P02不改。以下仅扩展实际结束进入/本地封闭证据，不编制最终结束/交接/清理。原[ST-20](../../modules/strategy/CONTROL.md#control-transaction)、[ST-49](../../modules/strategy/EVALUATION.md#st-49)/[ST-51](../../modules/strategy/EVALUATION.md#st-51)、[H02](../../modules/strategy/STOP-LOSS.md#st-44)、[J04](H-TRACKING.md)及[原恢复专项](CONTROL-RECOVERY.md#st-21-22-mixing-recovery)保持。联合验收在[PF-41](../portfolio/LIFECYCLE.md#pf-41)、[TR-20/21](../trading/LIFECYCLE.md#tr-20)，不另计ST功能/验收。

### 1. StrategyRealLifecycleApi原组增2方法及既有锁核扩展

S仍只依赖P/Market；T组织原本人结束命令，P持久生命周期权威；S不修改P/T私表、不取A/T前序、不授交易许可或最终结束。以下同库事务只接受真实后端上下文，前端不传持锁/封闭凭证。

| 实际入口 | 本批语义 |
| --- | --- |
| lockRealLifecycleControl | RealLifecycleControlCheck增END_ENTRY及END_CLOSURE_CHECK，精确scope、原endEntryOperationId/本次实际原核查身份、P已锁准确生命周期及稳定活动键证据、原S控制/执行/应用/计划/未决实际头；在scope/control位置锁核实际S早序资源。END_ENTRY核真实可执行禁止及原必要实际前态，允许既有未完/未知原轮须保留；不要求先证明所有远端事实。END_CLOSURE_CHECK只对准确原结束/未知续核，不能使已失效执行代次再次合法。旧CREATE/FIRST_START不变。 |
| sealRealRuntimeForEnd(RealEndSealCommand) → RealEndSealReceipt | 仅T本人END_ENTRY同一新RC，原P/S早序及实际A/T/P必要保护已核，持原S所需资源，在正确末端资源位置写一次准确结束栅栏/旧资格失效、必要S原回执/实际事件和原未清引用；不另COMMIT、不执行pause命令、不建新轮。成功仅证明禁止新推进的实际S效果，不假称旧轮结局全清。 |
| readRealEndClosure(RealEndClosureDemand) → RealEndClosureBasis | T按准确scope/原endEntryOperationId读取实际S旧路径禁止、原可信状态/计划/未决原键与封闭证据；初步预览可读拟结束的准确原S头（原结束键未有则明示），可靠进入后固定同一原结束身份。在同一实际RR只读固定实际内容/引用；需要最终短核时在已持原S scope/control保护下读真实当前分量。无外部获取、状态恢复或封闭写；不能把读取布尔值当最终资格。 |

| 类型 | 必须表达 |
| --- | --- |
| RealEndSealCommand / Receipt | 原Locked实际事务/资源、准确REAL scope/symbol、原P拟进入且已保护的生命周期、原本人确认引用、真实旧控制/执行代次及原计划/应用、实际受影响原路径/未完原轮/必要原状态与真实旧保护；返回实际前后栅栏/修订、真实失效范围、未决原键/实际闭包缺口及原S分量回执。实际同事务内暂定，不用它宣布P已结束。 |
| RealEndClosureDemand / Basis | 准确原scope/operation、实际用途（初步影响、已进入结束的本地续核/最终影响），真实读取事务/边界、原需要的控制/计划/计算/发布及未完阶段；实际S控制/执行代次/栅栏、原计划/当前snapshot及可信进度、实际旧可能原轮范围/各原结果、未清实际影响/恢复引用、可核原迟到路径是否封闭及缺证。禁止仅凭最大轮号、pending_round为空或新代次证明完整。 |

### 2. 进入结束的真实S效果

1. T门外只读原S实际头/作用范围，不调用pause/evaluate、应用、恢复或源fix；门内先按PF-41稳定活动键、原S scope/control及共同全序核本人实际结束确认/真实原前态，原A/T/P必要资源已按实际顺序取得后才调用sealRealRuntimeForEnd。原结束意图确认前S不写，未知不报已经可靠封闭。S真实头缺失/控制或旧路径身份不可证时不得制造空runtime、新anchor或假回执；若无法可靠取得实际所需栅栏，保P/T实际可能依赖新动作禁用而原进入结果待核。
2. 写原strategy_runtime实际控制/执行防迟到栅栏、controlGeneration及必要executionEpoch、原可信进度/未完引用与原operation回执，记录实际END_ENTRY失效原因。P真实ENDING与S栅栏及T所有出口禁止同一事务可靠成立；S可保原最后主控制/方向作为原历史配置（不另造第三主控制值），UI及执行优先用P生命周期表达结束中，不显示为仍在运行或可恢复。结束禁止不靠改开关为false、伪造PAUSED或删除全部candidate行。新旧候选、未完自动止损触发及其新执行资格均受准确scope的不可复活栅栏；原H02适用真实终止边界，不复活旧trigger，保原固定S/原实际触发与既成取消/接纳/订单证据；不逐share建立额外状态/任务。已有独立人工锁、原占用冻结及J04原责任不清除；保原H/激活/指标/应用和固定interval/anchor/原RoundKey（待START anchor原未建立，不填值）。
3. 仅在实际保护可以证明所有新轮、旧门外计算、候选发布、状态/控制/应用/恢复/旧写路径的最终保护均核原P生命周期及S栅栏时，才能认定新增推进禁止可靠生效。原轮先可靠提交保实际原历史/状态及可能已接纳责任，之后不得再新接纳；结束先可靠生效则后到计算不能写H/指标/计划/状态或发布可执行候选。普通读可展示原合法历史，不能被当前候选查询重新授资格。真实旧调用已在门内且未知须等待原事务、可靠封闭实际后继入口，不按超时夺门；在原门外有界等候及原排他下核，禁止在共同门内等旧线程或全扫历史。通知、scheduler cancel、Future.cancel、页关闭、心跳/单独代次推进均不足。
4. 本地封闭证明与禁止未来效果独立。ST-51在实际原键/原排他和新RC内核真实已提交/未提交、已封闭结果与必要原影响，保未决原键/实际可能效果及全部已发生事实；不能覆盖pending_round或按结束意图将未知轮改成功/失败。可由原实际S恢复/核查路径继续完成准确本地封闭，只推进相应可靠结果/引用/封闭证据，不恢复自动评估或生成新Candidate；T只调用readRealEndClosure取得已有证据，不反向要求S查T订单；必要原交易结果由T独立核。由原S合法内部有界责任发现已可靠进入结束或其实际保护/原未决，沿ST-51原身份续核（原已可靠进入不可回退），实际待核S分量由真实原权威发布；不再调用seal重做进入，不建新对外写方法或S恢复任务平台。未证旧路径/必要本地效果不得向TR-21报告可最终交接。若旧未决仍有实际安全可保全引用但不能证明影响范围完整，仍待核。
5. 已真实发生的交易/经济事实不属于被禁止的新正式判断；结束中经济事实仍按真实原身份归并应用，必要原证据及真实经济责任/追踪冻结原因如实处理，不为结束补H观察、重置或建立可交易的新追踪阶段。仅原真正经济责任/已成状态的必要事实性续接允许依原J04，不把它解释为新正式轮、重算S或恢复退出资格；最终原旧阶段终止与E04冻结留J09-3。原实际正式轮输入/历史及必要证据在责任未清时保留；已证无未完依赖才按MK-10释放本scope不再需要的策略计算需求及临时固定引用，保经济估值/原事实所需行情及其他消费者共享；不关闭整个共享source、释放未知原引用或改变原价格政策。原历史查询/打印仅合法已有内容，不启动旧判断。

### 3. 原未知、重启及最终预览接缝

同一可靠END_ENTRY原S回执只返回历史结果，不重复推进代次；实质原写失败/未知依SYSTEM原排他、旧事务/执行路径真实封闭和新RC核P/S/T原子集合。实际已成但必要发布未证先限制新动作，查原结果及真实保护；不据原S单行成功或查无断P/T。普通重启恢复已可靠ENDING为仅继续原结束责任，普通ST-21/22、J08-5混用恢复、应用、方向、人工锁及START不能恢复旧运行；初次进入未知先查原操作，不以普通重启本人恢复消去它。无真实必要证据不得假恢复或新建周期。

readRealEndClosure的真实本地完整性与T发送闭包、P资本/责任保持及A实际未解影响共同组成TR-21最终预览。S不对外部H是否发生、订单终态、经济归属或实际可交接性作替代判定；可证旧S路径封闭与已可靠原结果是该真实分量，最终新RC需重核实际当前栅栏/成员/原未决及发布。全部工程NOT_EXECUTED，原ST-20～24/46～51、J04及正式P02所有原验收不改；J09-3需在授权内实际完成最终结束事务，不从本附属方法推导已交接。


<a id="real-final-runtime"></a>

## J09-3 最终旧策略管理终止专项

> 父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-2及NOTE、J09-3前置/五文件授权。原CREATE/START、结束进入及可靠封闭专项、正式P02及J04/H01/H02全部原文保持。本节承接[E02/E04/E05](../../05-PENDING.md#r10-real-end)、[PF-42/43](../portfolio/LIFECYCLE.md#pf-42)、[TR-22](../trading/LIFECYCLE.md#tr-22)及[原J04](H-TRACKING.md)。只完成最终真实结束的S参与，不建立第三主控制/删除历史或提前编制J09-5。

### 1. 原StrategyRealLifecycleApi定向扩展（5→6方法）

| 入口 | 实际合同 |
| --- | --- |
| lockRealLifecycleControl | RealLifecycleControlCheck增加准确END_FINALIZE分支：T已持原共同门/原最终operation及P真实稳定活动键/原ENDING，核原endEntryOperationId、原实际S封闭/控制/执行代次、当前真实可信头/应用/计划、完整旧未决范围及实际旧路径可靠封闭；在scope/control位置取得S真实早序资源。不允许以仅END_CLOSURE_CHECK赋写权限。 |
| readRealEndClosure | 原只读方法增加FINALIZE_PREPARE用途及真实同一RR固定原scope/最终操作/原进入身份与必要完整封闭依据；最终在原S实际早序保护下核真实当前性，不靠已读布尔值。S不判定外部H、订单终态或P经济全部核清。 |
| finalizeRealRuntimeEnd(FinalRealRuntimeEndCommand) → FinalRealRuntimeEndReceipt | 仅T原本人END_FINALIZE同库新RC，P/S真实早序、A/T及P资本必要资源、实际S末端已按全序取得，原真实S旧路径已封闭及全部本地效果/必要证据可信，写原S最终管理终止及不可复活边界、必要回执/真实影响。内部返回暂定，实际外层COMMIT与P/T全部效果同一原子集合。不另COMMIT、提前结束、清空旧H/份额或调用交易。 |

FinalRealRuntimeEndCommand须准确scope/symbol、endEntry/finalOperationId、P本次受保护原生命周期/资格证据、原本人确认/实际保护上下文、原S真实前态/完整封闭及原必要未决证据、同一真实endedAt及原实际末端范围；Receipt返回准确原scope/结束操作及同一截止、原执行/控制栅栏和必要终止修订、可信计划/原已成结果及必要状态/历史引用保留、真实终止效果及分量回执。均S自有DTO与真实基础值/引用，不导入Account/Trading私有类型或自报持锁；原调用只在同一事务有效。

### 2. 最终终止、原阶段与真实数据

1. T门外固定原实际S readRealEndClosure及必要完整范围，最终新RC原早序处重核原已可靠ENDING、旧正式轮及其原提交结果、本地所有旧推进/发布/恢复的实际可靠封闭（ST-49/51原键及真实栅栏），不以pending_round为空/线程取消/epoch替代。原未决本地效果尚未证明/实际必要成员不可保全，拒最终参与；外部既成或可能H及真实订单费用未核清不由S强制补全。P/T保其真实未清责任，S不将它们改写为已结束订单。实际原相竞应用/状态/经济事实性续接先后以共同门及真实保护决定，变化退出重准备。
2. 在原S实际末端资源位置保存同一真实截止/原finalOperationId、必要可信终止回执与旧管理不可复活边界（复用strategy_runtime、原控制/执行及必要阶段/事件/operation；不强制新表/每share终止日志）。旧计划/interval/anchor、原snapshot、可信H/指标/机会、固定S及原trigger/绑定/实际已成状态及原必要证据作为历史保持，不补算旧轮、不重置H=0、不建立新追踪阶段、不伪造卖出/止损终态。未START的原anchor仍UNESTABLISHED。通过P真实ENDED及S同一可靠终止边界关闭旧scope全部H/固定S/触发、应用/控制/自动及人工新交易管理；若以scope级真实不可复活栅栏代逐share终止，必须证明所有现有及迟到调用实际核该栅栏，必要原阶段有效性可由真实原范围和终止边界确定，不靠异步事件逐行补封。原真实未清证据、旧冻结原因/固定依据保留，不因周期管理终止宣布原订单核清；J04真实经济basis实变的新阶段只用于合法活动运行，不在已结束scope建立新阶段。P旧根迟到按PF-43公共路由，不调用旧S经济管理路径推进H或绑定。
3. S分量、P冻结/归属/活动键、T原遗留/回执一并实际提交，任何失败不半终止/先放资格；已可靠进入结束的旧栅栏仍保，不能因最终失败自动恢复。COMMIT未知按同一最终键/真实资源排他和旧路径封闭、新RC核完整原P/S/T集合；不以S单行或临时需求清理证明结束，不再次推进已可靠终止的原代次。历史已可靠结束永不恢复，无论后续清理/读失败或同symbol新周期建立。
4. 可靠最终结束及必要业务保护后，由S原资源owner沿[ST-56/57](../../modules/strategy/HISTORY.md#st-57)关闭准确旧scope打印需求/临时内容并封迟到回调/通知，沿[MK-10](../../modules/market/SOURCE.md#mk-10)释放本scope不再需要的策略计算/固定输入引用；其它owner仍有实际公共估值/原事实需求或其它scope共享则保实际依赖及预算。真实终止身份在实际最终写前后提供拒绝新登记/投递的保护；内存释放在可靠提交后或有证无需引用时门外执行，可按原有界资源回收/真实ENDED发现续接，释放失败不恢复业务终态、不将异步清理成功作最终事务必要外部IO。未知未清原引用保必要安全证据；不以释放临时打印删除可靠关键历史/订单/原固定依据。普通GET/历史/合法已结束只读不重新登记打印/策略需求或启动计算。Account/T独立原事实工作不经S关闭，不全局停共享行情。后续历史安全删除独立J09-5。

联合验收见PF-42/43、TR-22/23；不新增ST功能号/HTTP或重复计验收。真实同库参与、旧栅栏及各调用真实当前性、资源释放/晚通知及故障、正式迁移及P04均NOT_EXECUTED。

<a id="real-runtime-cleanup"></a>

## J09-5 REAL旧策略运行明细安全清理参与

> DOCS_ONLY；父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human认可J09-5前置及五文件授权。承接[R01](../../05-PENDING.md#r01)/[R07](../../05-PENDING.md#r07)/[E05](../../05-PENDING.md#e05)、[TR-26](../trading/LIFECYCLE.md#tr-26)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)及本文件原REAL生命周期。仅补S实际公开参与，不改变P02正式功能、算法及539项验收，不另计ST功能号。

### 1. StrategyRealLifecycleApi定向扩展（6→9方法）

| 入口 | 实际输入输出及保护 |
| --- | --- |
| readRealRuntimeCleanupBasis(RealRuntimeCleanupDemand) → RealRuntimeCleanupBasis | T在实际同库短RR固定准确旧scope、实际S终止/关闭证据及旧候选对象、必要共享引用/保留集合、实际成员及应锁资源。仅只读，不启动评估/恢复/行情需求；锁外以固定内容准备。 |
| lockRealRuntimeCleanupEvidence(RealRuntimeCleanupEvidenceCheck) → RealRuntimeCleanupEvidenceLocked | T已持原共同门、原operation、必要P/S早序、A/T/P资本保护，同一新RC按原实际末端全序调用。只锁核已固定的S自有确切资源段（快照/应用/原状态、历史及引用实际资源），核成员/原值及当前引用；不能在S末端资源后取P/A/T前序；仅本事务有效。 |
| commitRealRuntimeCleanup(RealRuntimeCleanupCommit) → RealRuntimeCleanupReceipt | 仅TR-26的DETAIL_CLEANUP，全部实际所需资源段已锁核及全部owner安全条件可靠，执行S实际确认DeleteSet、必要证据保留及实际分量回执，不独立COMMIT、不重建runtime/快照、不调用交易或恢复。内部返回暂定。 |

原lockRealLifecycleControl定向增加DETAIL_CLEANUP分支（已可靠结束scope及原终止/封闭证据，原P早序保护，核S实际旧控制及引用/成员；只取scope/control层，不提前取得快照或其它末端资源）；SUMMARY_DELETE仅在确有S安全依赖时增加相同早序的只读锁核分支，readRealRuntimeCleanupBasis及lockRealRuntimeCleanupEvidence按此模式仅核必要S证据/真实引用，不产生S删除目标或调用S commit。同symbol新run的S头不得替代旧scope或受此写入；无旧完整runtime时以可靠保留的终止及旧路径证据核，缺证保原记录。原6方法及原正式ST-17等入口保持；SUMMARY_DELETE没有S业务清理动作，不因独立摘要删除调用S删除历史；只有实际安全依赖需要时参加原只读/锁核保护，不能附带S写入。

Demand含准确REAL旧scope/symbol、原finalOperationId、可信P已结束/交接引用、原清理操作/模式及真实必要引用范围、资源上界；Basis含S原控制/应用/调度永久关闭依据、真实终止回执、实际候选对象及引用闭包/未决事实、当前合法读取/复制所需保护、各对象身份/修订/可靠内容及应锁资源、缺证和实际保留原因。EvidenceCheck为已准备同一原操作、实际全序资源段与应核成员、原真实新RC保护及当前值；Locked只供该事务。Commit含实际本人确认的本S准确集合及真实各owner核验的基础值/可靠引用、S实际早序/末端保护及最终成员/依赖；Receipt为准确实际删除/保留集合或可核结果引用、实际成员/引用修订、必要S终止与旧路径封闭证明、原分量回执。类型属S，不导入T/A私有类型；只通过Portfolio公开真实生命周期值和T实际传递中立证据核准确旧scope，S不自行认定P/T经济已清。

### 2. 删除、共享引用和实际竞争

1. 旧S正式调度、控制、应用、执行及恢复均已永久关闭，原已发生事实由T/P/A继续。旧runtime、计算状态/指标、机会、H及固定S、正式轮/Candidate/关键事件、绑定、原旧应用快照、原操作显示明细仅在无当前实际安全依赖时列候选；不因旧周期结束就删除仍被真实原请求/订单/可能H、未清事实/原经济、必要授权/恢复或隔离所需的内容。原scope身份及终止/栅栏、必要原轮与操作闭包、防重及原结果保留或可证等价引用；未证实际所有旧调用依此拒绝旧管理则保原控制/运行行。原S各动作仍核P真实生命周期，不以缺行、删除代次或清理成功恢复旧轮/候选。对原管理终止后确无投资用途的旧状态不强制维持完整历史供重算。
2. 依[CONFIG ST-06/08及复制](../../modules/strategy/CONFIG.md#st-06)、[APPLICATION](../../modules/strategy/APPLICATION.md#st-14)、[HISTORY](../../modules/strategy/HISTORY.md#history-availability)及[SYSTEM源顺序](../../02-SYSTEM.md#source-application-order)，快照清理与本人从快照复制新源在实际同一snapshot资源保护下竞争；普通源-only复制/保存不反向取运行前序锁。清理先可靠生效则新复制必须准确拒绝，不凭旧预览/缓存/hash恢复快照；复制先可靠创建新源且独立完整内容，清理不得删该新源或改其配置。未完成复制/固定引用/真实正式证据尚未解除时按实际依赖保护；不能只因来源同名或快照属旧scope忽略其它真实消费者。原来源策略保留；源存在性、真实现存快照计数及历史查询依原权威，只因合法实际删除减少适用快照计数；不造累积计数、不借清理修改源、当前快照或其他REAL/SHADOW/BT固定内容。所有实际外键及引用保护待工程证实，禁止跨owner私表级联。
3. 候选集合在门外短RR读取及准备；按实际依赖闭包保所有原订单/经济/来源仍需的必要值、引用及未决回执；有证等价独立原安全内容可复用，不将全快照/判断另行永久归档。真实必要关联或引用全集不明则保该对象；可证无关安全集合仍允许本人确认。不以关闭打印、释放Market需求证明正式依据可删。原ST-56/57及MK-10/16/17准确旧需求/固定引用安全释放继续按实际owner，在可靠提交之后或原已证无需引用时门外办理，保仍有公共或其他运行消费者的共享资源及实际行情。无需全局停行情、删已保存15m根、删共享固定内容或重新启动旧scope。清理不要求所有遗留已处理。
4. T统一组织同一真实事务，在scope/control位置取得S早序，按实际全序在S末端各段锁核，实际资源变化退出重准备；锁核全部参与范围后按真实引用依赖顺序调用S commit。S写只在已锁确切集合执行，实际删除不符、仍需引用、实际FK顺序或锁核未证则回滚全体；不后取前序、不另COMMIT/网络/内存清理入门。S原必要终止证明/引用承接与实际清理效果和P/T/A原回执同一外层可靠提交。未知按同一原operation真实排他/旧路径封闭/新RC核原子集合，原已成先回结果；不凭runtime或snapshot查无断言成败、不复活旧scope，后续真正事实不进入旧S管理。
5. 历史GET及快照列表按原合法已清理/普通未留存/真实缺证/读取失败各自表达，原可靠回执及后续数据可用性独立，不为详情重算H/指标或重新登记临时资源；同一读结果不拼混清理前后相矛盾的实际引用。原OPT-01动态keyset及安全并发读取不改变，不新建SSE、清理队列或历史平台。

联合验收见[TR-26](../trading/LIFECYCLE.md#tr-26)/[PF-45](../portfolio/LIFECYCLE.md#pf-45)。真实FK/引用全序、无行锁边界、原终止证据及复制/删除/并发恢复、资源性能与P02定向迁移/P04均NOT_EXECUTED。原S所有功能及历史验收保持。


<a id="real-recovery-closure"></a>

## J10-5附属合同｜原REAL控制及旧执行路径灾后证据

> Human六文件授权定向增补。StrategyRealLifecycleApi原9方法增1必要非秘密只读方法；原P02正式CONTROL/EVALUATION、原ST-21/22、43项CONTROL验收及P02 HUMAN_PASS、J08-5混用恢复增补和本文件完整正文保持。不增加ST功能号、公开组、HTTP、表或独立服务。联合验收归[TR-36](../trading/EXECUTION.md#tr-36)/[AC-20](../account/RECONCILIATION.md#ac-20)，所有工程NOT_EXECUTED。

现有StrategyControlApi.readBasis给出当前控制、计划及实际恢复依据，原readRealEndClosure/readRealRuntimeCleanupBasis专用结束/安全清理，不能为灾后证明旧执行封闭而虚构原结束/清理操作。保留其签名及实际用途；仅新增真实灾后封闭证据只读：

```java
RealRecoveryClosureBasis readRealRecoveryClosure(RealRecoveryClosureDemand input);
```

### 1. 新增只读方法及原锁核分支

| S自有逻辑类型 | 必须语义 |
| --- | --- |
| RealRecoveryClosureDemand | 仅Trading真实TR-36，准确已存在或实际历史REAL scope/symbol、真实P原资格/生命周期及必要实际关联（P公开值或中立引用）、实际灾后保护ref/revision/恢复范围及真实旧执行边界引用、所需实际S自有证据/完整范围、caller真实短read-only RR；实际本人operation仅确认准备有才给。不能传任意“已封闭=true”、伪造终止或虚构scope。没有真实scope不调用。 |
| RealRecoveryClosureBasis | 准确scope/原生命周期依据、原控制及方向/恢复门、原固定应用/快照/计划及实际代次/可信头、原正式轮可靠结局及尚需保留的原未决/原候选及失效证据、原旧计算/调度/接纳调用、恢复/迟到发布路径实际封闭及原执行代次隔离证据；实际已证完整必要成员、真实安全保留引用/原时点、实际当前性及缺证/原因。本次仅S责任；不声称T的原H、A来源、P经济或安装/OS安全已经核清。 |
| lockRealLifecycleControl(RealLifecycleControlCheck) → RealLifecycleControlLocked | 原接口增加DISASTER_RELEASE_CHECK固定分支。T已持原共同门/原本人解除operation、实际P同键早序资格保护，按scope/control位置锁核准确原scope、原灾后ref/revision/真实恢复范围、原准备RealRecoveryClosureBasis、实际S资源/头/控制/执行/应用/计划及必要原轮/旧路径完整性证据。返回只在该次实际同库新RC有效的S原锁核结果/缺证；不取得后序A/T/P资本/快照等末端资源，不写控制、应用、计划或解除任何限制。原CREATE/START/END/清理用途不变。 |

### 2. 实际证据及事务

1. 只读方法参加T caller同一真实短read-only RR，读取原P公开生命周期及S自有实际安全证据、可信不可变内容或可靠可核引用；不读A/T私表或导入A/T类型，S仍只依赖P/M。原P生命周期是唯一资格权威；历史已结束/安全清理后只在原可靠终止/封闭及必要留存证据有证时返回该准确原scope的实际证明，不重建旧runtime。原运行未START且真实未创建正式轮/anchor有证时不补造旧轮；未知实际创建/START/结束或本次必要旧路径未证不得填空。
2. 对重启后的真实已START运行，核实际旧执行路径、候选/旧触发/迟到提交与恢复路径确已不可继续原未授权推进，原普通逐运行本人恢复门仍可靠存在（不能由旧备份中旧恢复成功、心跳消失、interrupt/Future.cancel证明）。实际旧正式轮未知/未完须沿原ST-51及可靠旧路径处理；无需强制所有历史普通轮成功或重建全历史，只要真实本次依赖所需原状态、旧路径及防重/可能责任能充分证明。原已越原执行边界的T事实仍归原T/P处理，不由S宣称未H/已释放。已可靠ENDED只保真实必要原终止及防重证据。真正合法当前计划/控制和原状态仍按其实际条件；本批不停止或复活其它独立真实运行/模拟。
3. 本人最终确认由T先按原REAL共同门→原operation→必要P/S scope/control取得实际早序。P同键真实资格保护后S锁核真实准备内容、原控制/计划/应用/执行/恢复头、实际必要成员与旧路径；实际保护持续至T外层COMMIT及头发布。必要不可变引用及真实安全前序须有证不受后续未锁写者改变；不能仅凭已读版本或缓存，实际相关写者不受原早序/共同门保护或还需未知前序/末端资源时退出UNKNOWN，不借清理锁/假结束补锁。真实范围或时效变化退出重准备，门内不读网/文件、分页、重算历史或持锁等本人。
4. S本批不保存解除回执、不写mainControl、buyEnabled/sellEnabled、controlGeneration/applicationRevision/executionEpoch、原固定plan/anchor、H、原恢复门或历史冻结依据。真实灾后解除不替代原ST-21/22；原重启后各真实运行独立本人恢复、混用四条件、PF-19风险等仍按既有owner办理。任何原Candidate/触发/旧Claim/Permit均不因解除复活，不补停机旧轮/秒/H，不自动START、resume、撤单或评估。模拟不调用本真实方法、真实凭据/门/发撤0。
5. 数据只读原runtime/control/plan/应用/轮及原安全留存和可靠旧路径证据，不持久化第二恢复状态、原运行副本或永久全景快照；真实缺损不从冻结摘要、旧日志、当前价格重建旧H或计划。实际S控制/真实同库事务与P早序/原旧执行者隔离、旧备份缺失、真实成员保护及工程性能保持D类；P02正式迁移差量及P04/P05另行授权。原9方法和原CONTROL所有规则保持。
