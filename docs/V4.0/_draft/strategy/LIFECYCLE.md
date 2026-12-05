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
