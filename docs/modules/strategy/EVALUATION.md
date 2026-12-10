# Strategy / EVALUATION — 统一正式评估

> P03-MIG-5 正式定向合入：本文件原P02验收及独立审核结论仅适用于原批准基线；本次P03变化按[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)记录，P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`。原P02批次题注及当时审核/验收说明为历史记录。全部工程NOT_EXECUTED。 P04适用合同及增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P01～P03批准基线保持。

> P02 正式迁移稿（S07 收口） · ST-46～51全部完成，静态自检PASS_WITH_NOTES；已迁入正式目录，未独立审核或Human整体设计验收。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S07-1父基线 73cd037dd09561854d76818aa62b19338084f6d3；S07-2父基线 e940398b1cbfba8ab77cf866dc334d41a5ffeb82；S07-3父基线 02fbd3e67076249c65a9f7d857bd0a5eb452f53e；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按[WORKFLOW](../../06-WORKFLOW.md#checkpoint)及精简CHART标准，继承[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[Market目录](../market/README.md)。Human已认可S06整体收口、自检及远端同步，认可S07前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及三组安排；继承S03 A-01及R01～R10适用规则。Human已认可S07-1/2编制、自检及远端同步，授权第三组及S07整体收口；无新增A/B决议，未开发。

<a id="functions"></a>
## 功能目录

| 功能 | 调用入口 |
| --- | --- |
| [ST-46 正式评估调度](#st-46) | 原后端 StrategyEvaluationApi.evaluate(RoundTrigger) 的调度准入 |
| [ST-47 固定行情及经济事实](#st-47) | prepareRoundInput（evaluate内部，复用原owner公开能力） |
| [ST-48 完整正式轮与统一编排](#st-48) | StrategyEvaluationApi.evaluate（完整后端执行） |
| [ST-49 原子提交](#st-49) | commitRound（evaluate内部） |
| [ST-50 Candidate 查询及复核](#st-50) | 原StrategyEvaluationApi查询/复核 |
| [ST-51 原轮未知恢复](#st-51) | 原合法后端核查及readOutcome（只读） |

六项功能全部完成。原[StrategyEvaluationApi六项能力][evaluation-api]保持，不增HTTP、SSE、手工评估、动态调度、发单或恢复写入口。S08另定义原历史/打印接口。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 固定身份 | RunScope={purpose:REAL/BACKTEST/SHADOW,businessRunId}，另核固定symbol、原owner及实际运行/任务条件；进程号、页面、策略名称、日期不是scope。各运行独立，同币种不同用途/周期不共享可变递推、资产、H或授权。 |
| 计划权威 | [CONTROL S03 A-01](CONTROL.md#evaluation-plan)、[strategy_runtime][runtime]；原运行/任务owner可靠建立计划，Strategy消费并保存必要可信进度。不把间隔混入StrategyConfig或快照。 |
| 时间精度 | [DATABASE数据语义][data]，UTC Unix微秒TimeUs/IntegerText无损文本，实际时钟证据/可能区间、价格及经济无损；业务日Asia/Shanghai，不随机器时区改变。15m策略框架、正式默认15s、普通展示默认5s、图表及必要1s观察独立。 |
| 公开方向 | 按[SYSTEM模块依赖][system]普通Java类型化调用；Strategy仅消费允许方向的Market、Portfolio公开能力及自身固定配置/状态，不反查Trading/Account/模拟私表、目录或共享可变对象。Backtest/Shadow各自编排，不相互调用或取真实Account/出口。 |
| 轻量化 | 单程序、单PostgreSQL、七模块；共享有界调度、普通依赖收集及内存固定值，不增每币种池、通用工作流、独立持久任务队列、事件总线、第二行情缓存/经济账本。 |
| 可靠性 | 准入/准备只产生临时原轮上下文及输入，不等于正式轮成功、预占、订单或实际状态推进。失败、漏轮、未知不能伪造成功/无动作历史；原子提交及原键防重/封闭由ST-49/51主定义。 |

所有功能验收 `NOT_EXECUTED`。字段、时序为设计合同，不预定物理DDL/类数、线程数、真实来源能力或已证性能。

---

<a id="st-46"></a>
## ST-46 固定正式评估调度

**P04正式用途补充：** BT固定历史from及I，按真实历史资格逐合法计划点；SH可靠初始化时固定anchor，START不改锚，重启/暂停/错过不补，原实际合法下一点及共享有界派发见[BT-17](../backtest/EXECUTION.md#bt-17)、[SH-08/09](../shadow/EXECUTION.md#sh-08)。

**StrategyEvaluationApi.evaluate(RoundTrigger trigger) → RoundOutcome** — 仅供后端合法编排；REAL由Strategy自有调度，Shadow/Backtest由各自owner按原时钟调用。统一正式轮完整执行及提交见[ST-48](#st-48)/[ST-49](#st-49)，候选/原未知见[ST-50](#st-50)/[ST-51](#st-51)。浏览器、SSE、GET、打印、配置预览、行情回调、各指标均不得独立触发evaluate。原初始化/首次START/END及清理实际P/T/S参与见[CONTROL生命周期](CONTROL.md#real-runtime-participation)，P为周期资格、T外层编排；原恢复仍ST-21/22。

<a id="schedule-contract"></a>
### 请求 / 响应及计划字段

| 对象 | 逻辑字段及约束 |
| --- | --- |
| ScheduleView | 复用CONTROL原{intervalUs,anchorAt?,scheduleRevision?,state:FIXED/UNESTABLISHED/UNKNOWN,reasons[]}。默认15000000微秒仅新初始化，缺失旧计划不补默认。 |
| RoundKey | {scope,scheduleRevision,scheduledAt}；实际symbol由scope固定并另核。稳定逻辑身份，不用随机UUID、接收时间、执行代次或计算结束时刻替代；关键轮实际roundId不改变原逻辑键。 |
| RoundTrigger | {scope,symbol,scheduledAt,scheduleRevision,evaluationAt,knownThrough,actualProcessingFence?,executionEpoch,controlGeneration}；原调度及owner资格、真实评估时点/可知截止。Shadow实际接收核验处理栅栏必有，BT原固定历史位置/检查点关联原条件；模拟不造真实Account/Claim，BT不造LIVE接纳序。 |
| 调度内部上下文 | 原RoundKey、准确计划/运行头revision、原前态/应用、实际执行资格及必要原在途/封闭引用；临时排他/工作占位可有界维护，不能成为跨重启权威或新roundKey。 |
| RoundOutcome / RoundStatus | 保原COMMITTED / REJECTED / RESULT_UNKNOWN / CLOSED_DETAIL_NOT_RETAINED及roundKey、可证candidateIds、revision、reasons/phase；最后一项只证明封闭不冒称成功。准入/准备成功不返回COMMITTED，完整结果及未知核查留ST-48～51。 |

scheduledAt为固定计划点，evaluationAt为实际业务评估时点，knownThrough为本轮合法可知截止，Market另返回实际capturedAt及LIVE接纳边界，提交时刻独立。不能把晚启动、晚接收、ACK、提交时点倒填为当时观察；不以伪造旧evaluationAt绕即时价格政策。时点和必要比较须有证，实际不确定则限制相关依赖。LIVE实际评估及可知截止受原当前计划窗口/真实时钟约束，不因墙钟回拨复用过去点；BT使用固定历史钟/区间，不用机器处理时间。

<a id="schedule-anchor"></a>
### 固定计划建立及生命周期

| 用途 | 可靠建立及生效 |
| --- | --- |
| REAL | 初始化配置正interval、默认15s；可靠初始化固定周期interval及必要计划身份，待START实际anchor未成立时UNESTABLISHED。C类落实：在本人首次合法START的原可靠业务事务中，以该次实际有证START业务时点为anchor基础，固定准确anchor及scheduleRevision，与原START效果/回执可靠一致。仅可靠START及其他实际准入成立才调度，不将后来ACK、查询或恢复时刻作为锚。 |
| SHADOW | 可靠初始化时固定原anchor/interval、模型及条件，首次START独立确认，不重设已固定锚，待START跨过的点不补。 |
| BACKTEST | 任务确认可靠登记时固定公共anchor/interval、历史区间/模型；各子运行复用准确公共条件及独立scope、原固定配置。领取/恢复不重读源、不改变历史计划。 |

REAL首次锚不强制墙钟00/15/30/45秒相位，实际初始锚可自然错峰；不为错峰移动已成立计划或延后原合法首次资格隐藏漏点。START未知保原操作及限制，重复原成功回执不重取锚。REAL实际CREATE/START由P/T及S生命周期公开参与同库固定，见[CONTROL](CONTROL.md#real-first-start-anchor)；BT/Shadow原owner确认见BT-12/16、SH-04及[实际控制接口](CONTROL.md#strategy-backtest-lifecycle)，不新增本文件初始化方法。

intervalUs须正且精确可表示，秒→微秒无损，拒零/负、不能精确表示、溢出及实际不支持值；不截断或默改15s。点计算精确整数并核范围/溢出。实际支持范围、资源与延迟留S03-A01-NOTE-01/02验证，不增产品固定上限。仅依法结束并新建运行/任务才能选不同间隔；源保存/删除、改绑、NO_CHANGE、方向、暂停恢复、跨日、普通重启均不改interval/anchor，不为重做旧轮造scheduleRevision。

<a id="schedule-dispatch"></a>
### 调度点、非重叠及实际窗口

设A为实际anchor、I为intervalUs：

```text
point(n) = A + n * I, n >= 0
nextPoint(n) = A + (n+1) * I
liveCurrentPoint(t) = A + floorDiv(t-A, I) * I, when t >= A
```

精确UTC微秒；末式仅用于定位LIVE当前合法点，不授运行资格。BT按固定计划及实际历史区间确定合法点集合，不用末式跳历史点。

1. 调度器/模拟owner核scope、symbol、实际计划、原调用方向、生命周期及控制。待START、PAUSED、结束、实际恢复门未解除时不启动新正式轮；RUN关任一/两个方向仍按原合法正式观察，不能跳H或必要连续状态。样本不足且其他准入可靠时可作合法缺证判断；原轮本身不可信则不造正式轮。
2. REAL/Shadow在当前合法窗口选择尚可首次准入的计划点：正常唤醒偏迟而该点仍可合法准入时，取实际有证时点，不倒填scheduledAt；已过窗口的点不排队补做。若同scope有在途轮或未决原责任，禁止第二轮。实际因前轮未闭合、暂停/恢复限制等已错过的点不在解除后补做，即使仍在其窗口内；从原固定网格的下一合法新点继续。未决期间不覆盖原可信进度，后续按实际可靠封闭证据组织错过范围，无需为每个漏点单列持久记录。不借新点掩盖原未知。
3. BT按Backtest原编排、全程序唯一历史推进槽、固定数据集及可靠检查点逐步执行历史秒、计划点和后序。资源不足可靠边界等待/降速，墙钟慢不跳历史点；原历史轮确证未生效且旧尝试封闭才允许按原键/固定输入重算，已成功只续未完后序。旧历史执行者或责任未知不提前释放槽，不一概冻结无关实时。实际时序、槽和检查点见 [BT-16](../backtest/EXECUTION.md#bt-16)、[BT-18](../backtest/EXECUTION.md#bt-18) 及 [共同历史顺序](../trading/SIMULATION.md#simulation-historical-order)。
4. 原单轮执行资格与原RoundKey、执行代次及必要前态绑定。同运行不重叠包含尚未封闭的旧门外计算、可能提交及实际未清原轮路径。进程内串行/有界占位只是组织；原操作排他、运行头修订、实际原事务及封闭为权威。成功原键返回可证原结果不重算；旧已封闭键不复活（BT原历史重算是已证未生效且封旧尝试后的合法接续，不是重做成功键）；未知先核原身份。
5. LIVE Candidate最迟scheduledAt+I之前有效，相等即到期；不从实际开始/完成时间重新计I，漏点不延长。长计算跨窗口或必要控制/输入/前态资格失效时，不能以过期计算取得新提交/发布资格或移用到新点。最终资格核真实短门及实际可信时间，过期/迟到按原合同封闭；原轮若实际在合法边界可靠成立，后来ACK晚到或候选自然过期不倒推原成功失败、不改历史。不能确定实际先后则待核，ST-49/51主定义。
6. 共享轻量调度按真实容量执行；各scope独立资格，可并行不同scope门外计算而不重叠本scope。有界工作容量、合并过期唤醒，不为未来每点建任务，不积累实时补轮队列。不故意跳BT点或已准入必要计算、缩历史/降精度/删证据换性能；实际实时漏点/资源限制如实表达影响，不造逐点成功/失败历史。实时必要行情、正式保存、真实事实、控制/恢复及风险优先，普通历史/展示用剩余容量。

例：A=12:00:00、I=15s，00轮持续至16秒且未可靠封闭，15点不能重叠启动。00轮未通过最终合法资格不能补提交为成功；先核原结局并封闭；15点因前轮占用已经错过，不在16秒补做，若资格均成立可在30点继续，不回放旧漏点。原00轮若实际合法可靠成立，候选仍在15点到期，不因晚ACK延长。BT同历史计划即使机器执行用16秒，仍须完整处理原历史点/秒及后续阶段。

<a id="schedule-protection"></a>
### 控制、恢复及必要数据

复用[strategy_runtime][runtime]原schedule_anchor/interval/revision、execution_epoch、control_generation、application_revision、trusted_progress、closed_boundary、pending_round、realtime_fence、recovery_basis及revision。不新建每点job、永久attempt或独立定时器权威；不要求普通PREPARED行不等于只靠内存mutex承担恢复。原必要进度及实际未决责任必须可靠一致，[ST-49](#st-49)定义原提交集合，原待核保存、封旧执行者及安全覆盖可信头见[ST-51](#recovery-evidence)，不提前规定第二写入阶段。

- 暂停/改绑/方向及实际保护的先后沿[CONTROL原轮封闭](CONTROL.md#round-closure)及SYSTEM全序；旧计算不得越原控制/执行代次发布。PAUSED不等于所有原轮/原请求闭合，应用和恢复分别核真实无未完轮及自身准入；关买不单独清H02触发，候选仍核原当前性。
- 全程序重启REAL/Shadow保原责任，旧未接纳候选/原未完成自动止损触发失去新资格，逐运行本人恢复；不补轮/H/止损/Shadow旧成交。普通同进程未知有界核查，不解除全重启恢复门。BT只在旧路径、固定条件、历史位置及未完阶段可证时续，不重置本金、重撮合或释放未知槽。
- 各用途既成事实及保护独立，不等待15s；Shadow合法旧单1s观察、REAL真实迟到Fill/fee、经济应用按原owner继续。正式轮不因事件立即追加，不因关页停止合法后台运行。
- 状态/打印只读原可信计划、进度及原因；读失败不重建锚、启动新轮、取数或增加恢复预算。必要实际异常可保关键事件，不为每个未开始点写ABORTED或伪成功SKIPPED。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-46-T01 · V-09/15 / X-05/18 | REAL默认/明确间隔、待START、首次START、同操作重复/ACK未知 | interval固定、待启动无伪锚；真实START时点锚与效果/回执一致，未知不调度，重复不重取锚。 |
| ST-46-T02 · V-09/15 | 零/负/不可精确表示、溢出、旧计划缺证；不同初始锚 | 无损时间网格，非法拒，旧缺证不补默认；不强制相位或移动固定锚。 |
| ST-46-T03 · V-09/15 / X-05/18 | Shadow固定锚迟START，BT公共计划、多子运行、领取/源删除 | 各用途可靠固定时点及scope；实时待启动点不补，BT不重读源。 |
| ST-46-T04 · V-04/09 / X-01/03/05 | 00/15/30点，唤醒延迟、00轮跨15、原路径未闭合 | 不重叠、不补旧点或倒填观察；过期计算不发布，原核查后当前合法点；候选不延期。 |
| ST-46-T05 · V-04/05 / X-01/03 | 实际观察≠计划点、下一点前一微秒/相等、晚ACK/时钟回拨或不确定 | 原expiry严格前；原合法可靠成功保事实，未知先查；不伪造时点或扩时效。 |
| ST-46-T06 · V-09/10/15 / X-05/18 | RUN双关/单关、PAUSED、改绑、源保存删除、跨日、普通重启 | 固定计划不改，双关合法观察/H保持，禁对应新动作；暂停不新轮、恢复不补峰/触发。 |
| ST-46-T07 · V-04/05/15 / X-01/03 | 原键成功/重复、旧执行者迟到、线程取消/退出、查无普通轮 | 不重复成功原键，不仅凭内存/查无认封闭；未知限依赖，原排他及栅栏核，ST-51完整恢复。 |
| ST-46-T08 · V-12/13/15 / X-11/22 | BT机器慢、资源等待、历史点/秒、检查点落后、原未生效或成功 | 不跳点/改businessAt；确证未生效且封旧才重算，成功续后序，未知保槽；独立实时继续。 |
| ST-46-T09 · V-12/13/15 | Shadow断线/停机、合法旧观察/处理栅栏、REAL真实晚到事实 | 不补Shadow旧成交/轮/H，合法既成事实独立；REAL事实回补非补轮，BT历史钟另核。 |
| ST-46-T10 · V-18/19 / X-18/22 | 多symbol三用途资源竞争、缺容量、图表/打印关闭 | 本scope串行、共享有界资源、实时优先，无每币种池/全局暂停/虚假就绪；不跳BT点或降精度。 |
| ST-46-T11 · V-04/09/15 / X-05 | 原轮未决、控制与原轮竞争、恢复门、候选时效 | 原先后及可靠封闭；不冒称可应用/恢复，H02与候选独立，不重领Claim/Permit。 |
| ST-46-T12 · V-18/19 | 错scope/symbol/owner、GET/SSE/行情1s、页面重挂/预览、无合法START | 拒错误身份/非正式调用；普通读写0、新轮0、出站0，无人工evaluate HTTP。 |

---

<a id="st-47"></a>
## ST-47 固定行情、经济事实及完整对象集合

**P04正式用途补充：** BT RoundTrigger实际historyContext含固定完整配置/版本、真实HistoryInput及合法allowedFrom/knownThrough、原gate/plan/epoch/position与planBacktestInput实际需求；不预热/未来或替换输入。SH真实首次固定F由M短保护捕获并经S原可能窗口可靠登记，门外固定同F实际输入/页和轮初P经济，不移F。具体DTO及真实约束见[BT](CONTROL.md#strategy-backtest-lifecycle)、[SH](CONTROL.md#strategy-shadow-lifecycle)。

**prepareRoundInput(RoundTrigger, 原合法准入上下文) → RoundInput或实际受限原因** — evaluate内部入口。准确固定旧份额、配置、实际经济/影响、Market及可信前态。纯准备不提交正式轮/订单/经济事实/控制；实际旧事实由原owner先可靠处理，来源准备沿明确需求/工作能力。无跨模块通用快照服务。

<a id="round-input"></a>
### 逻辑输入及返回对象

复用[原Java][evaluation-api]、[BUY CalculationContext](BUY.md#component-api)、[OpportunityFacts](BUY.md#opportunity-facts)、[TAKE-PROFIT经济接口](TAKE-PROFIT.md#economic-api)、[STOP-LOSS状态](STOP-LOSS.md#stop-state)，仅组织整轮聚合，不另定义第二StrategyConfig/MarketSnapshot/RoundEconomicBasis。

| RoundInput分量 | 必须实际内容 |
| --- | --- |
| roundKey / context | 原RoundKey、scope/symbol/计划、evaluationAt/knownThrough/实际处理栅栏、executionEpoch/controlGeneration/applicationRevision、原运行头及必要前态revision；同一合法LIVE截取或固定历史及时钟。 |
| expectedSubjects | 精确{BUY_SLOT,EXIT(shareId)...}、实际旧份额全集及完整性/归属证明、固定时点及事实修订。BUY_SLOT始终一项，关买或不合格仍保实际Decision原因，EXIT身份准确唯一。 |
| currentBuyFixedRef / perShareSellFixedRef | REAL/Shadow真实现行buy snapshot、各旧share自身sell snapshot/绑定修订；BT原子运行（sub-run）固定内容/算法/格式及公共条件，不造应用快照或真实开关；不读源行替代。 |
| Market input | 实际DemandKey/required paths、allowedFrom、同一LiveCutoff或HistoryInput、MarketSnapshot/PriceEvidence及实际值/可靠原固定页块、覆盖/可知性/质量/版本、适用policy/priceRevision/qualityRevision、缺证分量及原因。 |
| Portfolio RoundEconomicBasis | 原DecisionDemand对应真实完整对象、经济/容量/资金/事实及影响修订、余量、原B/C/Q/q/W（实际需要）、费用情景、实际原责任/占用/锁、原机会事实/ownKey及必要公开依据；各分量覆盖独立，实际字段见 [Portfolio/DECISION-INPUT pf-33](../portfolio/DECISION-INPUT.md#pf-33)、[Portfolio/DECISION-INPUT pf-37](../portfolio/DECISION-INPUT.md#pf-37)、[Portfolio/LIFECYCLE portfolio-backtest-lifecycle](../portfolio/LIFECYCLE.md#portfolio-backtest-lifecycle)、[Portfolio/LIFECYCLE portfolio-shadow-lifecycle](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle)。 |
| roundInitialCapital | 固定时已核清的运行可周转本金及实际分类/来源/占用/修订，不是Account free、预计回款、留存盈利、虚拟公共余额或后来资金头；缺证不填0。 |
| previousState / dependencies | 可信指标StateKey/完成/种子/格式/修订、各share绑定/H/计划/trigger、原待交/执行/控制修订及各实际依赖值/用途/证据/当前性条件；不复制无关完整历史。 |
| availability / reasons | 实际各对象及依赖缺证、受限、非法身份/完整性原因；部分可用不报全就绪。原完整对象或基本身份未证时不返回可供伪完整计算的RoundInput。 |

预备可计算仅表示原轮结构/完整对象可信且已固定实际值及缺证范围，不代表每项AVAILABLE、可靠正式轮或交易许可。实际依据不只留hash、最新缓存key或可变引用。

<a id="economic-frontier"></a>
### 原合法前序及经济事实截面

1. 实际准入/固定输入前，原owner处理已发生且合法需先处理的事实及经济。REAL消费可靠发布实际订单/Fill/fee/原来源及经济应用，不把未核验外部响应当事实。Shadow/BT先合法旧订单观察及已成经济，再固定正式轮；逐秒观察非额外轮。具体Trading/Portfolio/Account真实写及模拟观察/建单/检查点归P03/P04，Strategy不反向查私表或要求全账户网络取数完成才允许无关独立路径。
2. 通过原`PortfolioDecisionInput.readRoundBasis(scope,DecisionDemand)`读取。以有证旧share集合/归属、当前绑定及实际需求组织必要字段；可先读原对象/事实头，再据配置收集必要经济/行情依赖。若分次有界读取，须同一可证一致经济/对象截面，核原修订/覆盖/影响头，原截面无法取得则按实际缺证或终止该次准备，不拼最新分页和旧头。此为既有能力的逻辑组织，不增第二读取服务/永久快照表。 实际Portfolio PF-33/37按[原公开经济输入](../portfolio/DECISION-INPUT.md#pf-33)，保真实固定截面/完整expectedSubjects、轮初资金及各原影响；展示PAGE/POINT不能代正式轮完整成员。
3. 轮初本金在该实际固定经济边界确定，快照前已可靠应用且完成原分类/资金保护的回款按原规则可用；固定后回款不增加本轮买资格。真实后到Fill/费/资金照实归owner并使相关旧依赖待复核，不冻结事实至下轮、不回写轮初本金、不借未来回款。
4. [SYSTEM可靠交接][coordination]：Account T-PAGE、Trading T-MERGE、Portfolio T-ECON实际待交影响按原公开入口发布。实际未清影响使依赖旧正常投影失效；准确修订已证全部应用不因运输ACK在途一概冻结，旧ACK不清新pending，完成一根不证明其余均清。真实公共BNB、账户及跨运行影响按实际范围；无证缩范围时保守限制相关依赖，有证无关路径继续。不自行同步订单/事实账本或用读失败代覆盖证明。
5. 各share经济、H兼容、止损计划/trigger、原旧责任按实际固定basis；S04～06原预测P、费用情景、精确价格求解、机会事实、接管条件分别复用。实际需要调用原quoteExit/solvePrice门外纯计算，不为关闭机会/止损强取独有字段，但共同保护及原旧责任需求保持。完整收费/模型外费、W与logicalBuy VWAP、原B/容量/真实替换可行性沿 [原经济事实合同](../portfolio/DECISION-INPUT.md#read-contract)、[费用覆盖](../portfolio/ECONOMICS.md#pf-27) 及 [条件性接管](../trading/EXECUTION.md#tr-13) 继续实际工程待验。

P06-F01补充：原P实际新share已可靠成立但[初绑](APPLICATION.md#initial-share-binding)尚未可靠闭合时，ST-47保该真实旧对象及准确缺证原因，不能从当前应用、空state或P经济ACK构造绑定/阶段，不漏该对象或伪造完整正常轮；必要初绑先由TR-04原合法接续完成，ST-49在原S scope/control及P实际当前性保护下核准确对象/初绑身份及当前绑定/阶段，变化退出重备。未证不得发实际依赖该绑定/阶段的新Candidate或执行，独立既成事实及原有独立合法保护不误伤；初绑不是正式轮、不会补过去H/触发，也不能把本轮新增仓插入本轮。

<a id="subject-set"></a>
### 固定对象、配置及可信前态

原旧份额全集由Portfolio实际归属、可管理范围及必要原责任证明；不按free、H激活、方向开关、页面可见行、现行快照或利润条件筛除应评估对象。原应评估的锁定/占用份额保真实限制；已证结束/无适用对象按原owner规则排除，不以任意状态字样猜无。首次建计划的原旧share、晚到独立share按实际固定边界和归属，计算中新增份额不能插入本轮。

| 情况 | 必须处理 |
| --- | --- |
| 已证完整旧集合为空 | 仅BUY_SLOT，不造EXIT；空有实际完整性证据。 |
| 两旧share快照X/Y、买入Z | EXIT(a)、EXIT(b)、BUY_SLOT分别保固定依据，不用轮头一个snapshot覆盖。 |
| 已知share费用/H/必要价格缺证 | 保该EXIT及真实原因；独立止损/其他合法依赖可信则照原规则，不连带阻断无关对象。 |
| 旧集合完整性、归属或固定输入结构未知 | 不造伪完整轮，不用部分列表/缺页、旧缓存或读失败填空；限制实际依赖并核原身份。 |
| 固定后真实对象/绑定/控制/必要事实变化 | 保原实际集合和证据，最终核完整性/适用性；必要依据未证不以旧计算提交，不插删对象/混合后来值拼轮。 |

可信前态核实际同scope/symbol、绑定、算法/格式、参数、序列、合法起点/epoch及revision。读失败非未激活/空种子/无计划；S04合法重建只用原合法范围及当前可知证据，不补旧正式观察/H/止损，历史偏移不回写当前完成头。S05兼容及S06固定S/有效触发各守原规则；S02 A-01 NO_CHANGE不重置，版本不支持限制实际依赖，不替换新实现。GET/SSE/预览不推进状态。

<a id="market-freeze"></a>
### 同轮按需固定 Market 内容及价格

1. 复用[BUY按需输入](BUY.md#input-demand)、[SOURCE需求合同](../market/SOURCE.md#demand-contract)。按实际固定配置、活动树、旧份额及保护收集position/fields、连续样本/种子/前态、合法范围和用途。停用节点不取独有输入；独立旧仓及保护保持。兼容区间/字段合并保各自边界，同轮等价计算核[BUY复用身份](BUY.md#reuse-identity)，不合并itemId/权重、不跨scope共享可变状态。
2. 合法起点：REAL/Shadow无自动接续对象从Asia/Shanghai当日起准备，有接续责任按最早真实必要日期；已结束/仅锁定不独立扩大。BT从固定正式区间，非整桶不补起点前缀，不预热或延后起点。30天缓存/1000根展示不扩大范围，不套60天总上限、不减N/k。实际登记/准备/恢复沿原owner明确合法预算；freeze/read不隐式联网补历史。
3. LIVE首次合法`MarketInputApi.freeze`或`MarketPriceApi.readPrice`返回LiveCutoff={evaluationAt,knownThrough,capturedAt,inputEpoch,acceptedSeq}。后续同轮固定根、价格、必要BNB等估值严格同一完整截取及实际版本；源时间早但接收/核验发布晚于截取、内容超截止或另一epoch序均非旧轮已知。原内容取不到则缺证，不重新捕获最新补旧。LIVE行情截取与经济截面并不自动一致，最终核实际依赖。
4. HISTORY沿[MK-16](../market/INPUT.md#freeze)，Backtest原owner核固定datasetId/正文/manifest、schema/来源修订、实际不可变1s值/块及覆盖，历史钟只读已完成合法细根；无真实历史接收记录标HISTORICAL_AVAILABLE_AT_CLOSE，不伪造LIVE序。Shadow用LIVE及自身实际处理栅栏，不因补历史重演停机秒。
5. 按实际位置/字段取得合法直接15m或1s聚合。FORMING取当时合法前缀，CLOSED_OFFSET(k)按准确应完成网格及相邻根，缺根不跳；真实零成交覆盖与缺根独立，有证承接价仅适用合法指标字段，非新执行价。禁止混加累计/不同版本、缩k/N或用最终15m倒推形成/盘中秒，算法沿S04。
6. [PRICE用途](../market/PRICE.md#price-dto)、[时效](../market/PRICE.md#time-proof)：真实当前成交R（<3s）、执行ask/bid（独立政策待工程定版）、预计BNB卖费当前价（<5s）、历史fee/flow原目标（≤60s及原覆盖/先后）、模拟此前合法完成1s参考分别核。仅明确估值用途可异证据symbol，消费scope/归属仍准确；历史事实原目标与后来取得证明时点分开，不用当前价重估历史、后补冒充当时已知。图表close、观察R不当bid/ask，不套统一TTL；H01固定S不为重价强取bid，必要实际保护仍核。
7. readFixedPage按原demand/id/范围/游标读有界固定页块，核接缝、版本、覆盖；未读后页非缺口，CONTENT_GONE不补新值/伪空页。必要实际共享值一份多引用，资源不足真实受限/等待，不截断报完整、不建全量运行行情副本或永久freeze账本。

<a id="input-currentness"></a>
### 原固定证据、最终当前性及释放

RoundInput固定后不变；新头只用于判断旧依据实际适用性，不回填旧观察。门外准备及纯计算后由[ST-49](#st-49)统一最终短事务核原scope、计划/时效、精确对象、绑定、前态、实际经济/事实/影响、Market必要依赖及保护。沿[MK-22](../market/PRICE.md#price-interlock) readHead与Portfolio.verifyCurrent等既有能力，按[SYSTEM全序][coordination]仅核预备头及必要资源，门内不联网、文件I/O、历史分页或大计算/求解；集合变化退出重取。REAL用原共同门，模拟自身scope顺序不取REAL门。不以最大revision、时间、hash或全局READY代证明。

| 实际变化 | 边界 |
| --- | --- |
| 有证无关行情/依赖 | 不扩大限制，仍核原完整性及必要依赖，不因每条行情更新全轮失败。 |
| 普通合法新价 | 原观察仍真实；按实际用途、适用头、时效及影响核是否可继续，不能无条件接受过期或以新价改原结果。 |
| 实际质量/覆盖/历史更正或待交变化 | 受影响依赖先限制，当前可信前态/完整性或资格未证不提交旧next/候选；保原历史，新输入只供合法后序。 |
| 局部明确缺证 | 原完整对象及共同前提可信时，固定真实缺证及范围；ST-48仍须生成全应评估对象的真实Decision及适用必要状态，独立可证路径继续，不把未计算冒充已执行UNKNOWN。 |
| 原整体身份/对象/原子性/必要资源未证 | 不发布伪完整输入/成功轮或部分候选；保原身份/限制/恢复依据，核原封闭。 |

原计算及结果仍需的Market固定引用保留。有Candidate的完整轮保存实际共用输入一份多引用及各真实对象依据；普通轮保必要完成态、H/计划/触发、关键事件及进度所需证据，不保存完整普通输入副本。必要实际值/来源/质量/版本/前态不能只留hash或可丢缓存。证据可靠保存或原路径可靠封闭、已证无未清依赖后，原owner才releaseFixed相应引用（重复安全）；准备失败、超时、关页或提交未知不提前销毁唯一证据，不释放他消费者或业务已保存值，不建永久freeze/ACK账本。持续需求释放与固定引用释放分别沿SOURCE。[ST-48](#st-48)/[ST-49](#st-49)主定义正式执行/提交，[ST-50](#st-50)/[ST-51](#st-51)定义复核/恢复；S08真实历史及打印，本节无新HTTP或读时计算。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-47-T01 · V-04/05 / X-01/03 | 两旧EXIT快照X/Y、BUY Z、已证空或锁定/占用旧share | 准确集合与各自依据；BUY_SLOT一项，原应评估对象不因方向/free丢失。 |
| ST-47-T02 · V-04/05 / X-01/03 | 缺/多/重、同数错share、缺页/归属未知、固定后新share | 原集合及时点证明，不空填/拼页/纳入新仓；最终核实际变化。 |
| ST-47-T03 · V-04/05 / X-01/03 | 轮初1000/B1200、后回款500；固定前可靠回款、公共余额/留存盈利 | 仅轮初可信本金，后回款后轮用，真实事实继续；不缩B/借余额/复投。 |
| ST-47-T04 · V-04/05/07 / X-01/03/04 | T-PAGE/T-MERGE待交、旧投影、实际应用已证ACK迟、旧ACK与新pending | 真实影响阻旧资格，无空窗；准确应用不因运输ACK冻结，旧ACK不清新pending；真实纵向链P03。 |
| ST-47-T05 · V-02/04 / X-07/10 | 起点内外缓存、BT12:07非整桶、未满N、缺根/冲突、极大N/k | 合法起点/网格/覆盖，不预热/跳根/暗减，区分不足与缺口，不用最终15m倒推。 |
| ST-47-T06 · V-02/04/20 / X-07/26 | LIVE同轮freeze/readPrice、后续BNB、源早发布晚、另一epoch/未来内容 | 同LiveCutoff及原修订，晚/未来不进入旧轮；原截取缺证不切新，消费/证据symbol准确。 |
| ST-47-T07 · V-02/04/12/13 / X-07/10 | BT固定dataset/块、无接收记录、后来补齐、Shadow实际栅栏、零成交 | 固定历史及HISTORICAL_AVAILABLE_AT_CLOSE，不造LIVE序/取实时缓存；Shadow不补秒，零成交非执行价/缺根。 |
| ST-47-T08 · V-02/04 / X-07 | 同异参数/position/前态/epoch、多itemId、关信号/机会、独立旧仓需求 | 按需取数、等价同轮复用且节点独立，不跨scope、不污染完成头；停用不取独有依赖。 |
| ST-47-T09 · V-02/04/20 / X-07/26 | R、ask/bid、BNB当前/历史费、自然到期、固定S | 各用途政策独立，不跨用/猜盘口TTL；H01不为重价强求bid，实际必要保护仍核。 |
| ST-47-T10 · V-04/12/13/19 / X-07/22 | 缺页/CONTENT_GONE、错需求/游标、资源不足、缓存淘汰 | 核原页/覆盖，不换新/填空；真实受限，不隐式取数/降精度，必要证据保护。 |
| ST-47-T11 · V-01/04/10 / X-01/02/30 | 原绑定/H/止损/指标缺证、不兼容版本、NO_CHANGE、源改删 | 原固定依据及实际状态，不猜初始/清H/重算S；独立可信路径保持，不用新源/预览。 |
| ST-47-T12 · V-04/18/19 | 局部买入UNKNOWN、仅H缺证、实际全集未知、错symbol/旧周期 | 完整对象可信时保局部真实缺证，独立卖出；整体未证不造轮，后端拒跨scope。 |
| ST-47-T13 · V-04/05/19 / X-01/03/08 | 固定后控制/经济/对象/价格/质量变化、无关变化、自然到期 | 原证据不改，核实际依赖/适用性，不提交未证迟到next；无关变化不扩大限制。 |
| ST-47-T14 · V-04/19 / X-01/08/22 | 普通无动作、任一Candidate轮、准备失败/提交未知、重复释放 | R07必要证据或完整关键轮；未证不丢唯一依赖，原封闭后才释放适用引用，不释放他消费者。 |
| ST-47-T15 · V-12/13/15 / X-11/22 | 模拟旧观察→经济→固定，观察已成但应用未知，轮中回款/新买 | 保原前序/检查点，依赖未清不放行，不读未来或同轮资金循环，P04实际闭包。 |
| ST-47-T16 · V-18/19 | GET/SSE/图表/打印、来源受限、另运行同symbol、持续需求释放 | 普通读无新轮/出站/写；显式准备与读分开，scope独立，不因其他消费者释放丢固定引用。 |

---

<a id="st-48"></a>
## ST-48 完整正式轮与统一算法编排

**StrategyEvaluationApi.evaluate(RoundTrigger trigger) → RoundOutcome** — 原唯一后端正式执行入口，调度及固定输入沿[ST-46](#st-46)/[ST-47](#st-47)，一次最终可靠提交沿[ST-49](#st-49)。不增公开evaluateExit/evaluateBuy、单份额手工评估、止损触发、自动重试HTTP或第二正式轮。复用[原六项Java能力][evaluation-api]，本节主定义evaluate完整执行；提交见[ST-49](#st-49)，原公开读取/复核见[ST-50](#st-50)，原轮恢复见[ST-51](#st-51)。

<a id="round-result"></a>
### 请求、完整判断及临时下一状态

| 对象 | 合同 |
| --- | --- |
| RoundTrigger / RoundInput | 复用[原调度](#schedule-contract)和[固定输入](#round-input)，准确原RoundKey、scope/symbol、实际计划/观察/可知边界、完整expectedSubjects、各自固定配置、真实经济/行情/前态及适用原修订。固定后不变。 |
| Decision | 原{subject,snapshotOrFixedRef,outcome:BUY/EXIT/HOLD/SKIP/UNKNOWN,actual signal/group/opportunity/protection/exit data as applicable,reasons[],nextState?}；每个准确subject恰一项真实决定，所有实际适用路径、实际缺证及原因保留。EXIT可含止盈/止损/接管条件与选择依据，不为每个退出算法造独立subject。 |
| 内部RoundCalculation | {roundKey,actualInput,decisions,necessaryNextStates,keyEvents,proposedCandidates,dependencyBasis}；本批C类临时聚合名，逻辑字段/引用，非新公开对象、表或持久attempt。nextState/keyEvent/candidate均未生效；返回实际原算法结果及完整必要依据，不能以最后一次组件返回覆盖其他必要变化。 |
| CandidateView | 原scope/symbol、稳定candidateId、roundKey/实际roundId关联、subject、kind:BUY/FIXED/TRAILING/STOP_LOSS、真实固定配置/版本、量/价参考、完整经济/条件/保护/计划/触发及实际依赖、控制/应用/执行及原事实修订、REAL/Shadow expiresBeforeScheduledAt或BT实际历史位置。STOP_LOSS可附准确同份额接管依据（不另设CANCEL或TAKEOVER种类）。仅可靠提交后可作为原公开Candidate。 |
| RoundOutcome | 原状态、roundKey、实际可靠candidateIds（适用且保留）、revision及reasons/phase；普通轮详情可未保留。COMMITTED只代表准确整轮可靠成功，非交易成功；REJECTED只在原有证拒绝/未生效语义下返回；未知RESULT_UNKNOWN；旧封闭但详情不支持更精确结果CLOSED_DETAIL_NOT_RETAINED。ST-51完整恢复语义仍保留。 |

Decision.outcome为原共同结果，并非所有实际子判断都必须同一三态。BUY/EXIT表示本轮拟产生相应唯一候选（EXIT也可为同份额STOP_LOSS原接管建议）；HOLD表示本次有证不满足或继续持有，SKIP表示原合法控制/不适用/已证保护限制导致不执行相应动作，UNKNOWN表示必要判断依据未证。保真实细粒度条件和原因，不以HOLD或SKIP掩盖必要未知，不把所有UNKNOWN等价FALSE。已证禁止即使另一依赖未知，也应保实际两种原因而非声称全部已知；原完整合法组三态等价保持。

<a id="round-flow"></a>
### 统一执行顺序

```text
evaluate(trigger):
    verify backend caller, exact scope/symbol and legal schedule
    resolve original key / predecessor and single-round qualification
    if original success: return original reliable result, no replay
    if unresolved or logical point finally closed: preserve protection, no new effects
    # BT proven no-effect with prior attempt sealed may continue same historical key
    owner prelude: reliable existing facts, required economic order
                   (simulation old observations + actual economics first)
    input = prepareRoundInput(trigger)   # one immutable consistent basis
    require proven exact subject set and original round structure
    outside short gate:
        for each old EXIT in fixed set:
            produce actual decision and legal proposed state
            select at most one exit/stop-takeover advice
        evaluate sole BUY_SLOT using frozen initial capital
        reconcile compatible proposed state/evidence, verify complete results
        prepare one RoundCalculation with necessary commit set
    final verify + atomic commit per ST-49
    only reliable success: expose committed candidates, optional read-only print
    unknown/no-effect: retain protection, follow original identity and closure
```

上述顺序只组织原owner调用，既成事实处理不在本轮Strategy事务里重新写一遍；不以正式轮失败回滚此前真实Fill或经济。P03/P04仍主定义实际原事实前序、执行及模拟检查点。调度准入、原完整输入/实际状态、门外计算、最后可靠提交缺一不可。一次evaluate不循环调用自己补漏点/补观察，也不在不同份额各自启动正式轮。旧份额遍历可采用稳定shareId顺序便于可重现结果，不引入先后资金分配或新的跨份额优先规则；原共同事实/共享资产最终保护不依赖集合遍历次序。

<a id="exit-orchestration"></a>
### 每旧份额：止盈观察、止损及原接管

| 步骤 | 实际调用及约束 |
| --- | --- |
| 1. 原份额及真实资格 | 使用其自身不可变sell快照/BT固定配置、原买入依据、完整C/Q/q/适用B/W/费用和原责任、锁、实际控制/历史位置，复用[完整经济](TAKE-PROFIT.md#economic-basis)、[H冻结](TAKE-PROFIT.md#freeze-recovery)、[止损状态](STOP-LOSS.md#stop-state)。不从现行买入快照或当前free猜退出量。 |
| 2. 必要H状态及收益判断 | FIXED沿[ST-38](TAKE-PROFIT.md#st-38)无H；TRAILING沿[ST-39](TAKE-PROFIT.md#trailing-algorithm)、[ST-40](TAKE-PROFIT.md#tracking-lifecycle)、[ST-41](TAKE-PROFIT.md#compatibility-algorithm)核实际阶段、真实阶段/冻结、激活与峰值，先实际合法观察再回吐。已有实际止盈占用/人工锁冻结不推进；关卖不自动冻结合格观察。KEEP/NEW_STAGE/END/RESTRICTED按原有证路径；同轮建立阶段仅提交阶段效果，本轮旧P不激活；不得重复建立、重置或从预览/历史值播种。 |
| 3. 止损计划及有效触发 | 独立[ST-42](STOP-LOSS.md#st-42)、[ST-43](STOP-LOSS.md#trigger-algorithm)、[ST-44](STOP-LOSS.md#trigger-validity)。按实际启用及原状态保S、H01、H02；仅合法新观察及自动授权可登记新触发，原有效触发可跨轮不要求再次跌破，不因关买/候选过期清除。真实失效、未知及原未结责任按原规则。 |
| 4. 优先与接管 | 同份额合法有效止损优先；准确原自动止盈责任满足[ST-45](STOP-LOSS.md#takeover-feasibility)的条件性替换及[原责任分支](STOP-LOSS.md#takeover-flow)时只拟STOP_LOSS接管候选，不先取消/预占/释放或另造第二退出候选。有效触发但替换受限/实际原责任未知时保真实触发与限制，不绕优先用止盈发重叠单。 |
| 5. 唯一EXIT结果 | 没有合法优先止损时按本份额实际FIXED或TRAILING资格；无关未启用/缺证止损不一概阻断独立可信止盈，但不能把可能影响该动作的原责任/触发未知当作无。保实际H/止损next及每项必要依据；每EXIT最多一候选，收益触发不等于实际全量卖出资格。 |

表中第2、3项在同一固定份额输入上组织纯计算，不要求两次不同时间观察。止损优先只决定新自动退出候选选择，不抹原合法止盈观察、状态、必要证据或既成事实；当原H观察受限按原ST-40，不为止损额外解冻。计算不得因先发现合法止损而把其余实际应评估输入/状态伪成已完成或跳过。控制/人工锁/已有责任等确实不允许观察/动作时按原实际原因表达，不强行计算非法观察。原止盈收益条件可以可证满足但因优先止损或卖出占用不形成新候选；Decision应明确区别收益、触发、保护和最终选择。

| 典型同份额组合 | 真实结果 |
| --- | --- |
| 合法TRAILING观察提高H，同时独立有效止损及全部资格可证 | 保实际合法H更新及必要止损状态，仅STOP_LOSS候选；若旧占用已使H冻结则不得更新。 |
| H不兼容，但独立止损可信 | 原H限制/证据保留，合法STOP_LOSS不被无关H阻断。 |
| 已有效止损、价格回升、原止盈未结束且替换不明 | 原触发按H02保留，原责任不释放，不拟不合法替换或另一退出单。 |
| 未启用止损或仅止损特有依赖缺证、无影响独立止盈的优先/责任限制 | 依原实际FIXED/TRAILING保护判断；未启用不取其独有W/行情，缺证不猜止损已触发。 |
| RUN关卖、合法观察仍可信 | 允许原合格H及必要计划状态处理，不产生新自动卖出候选/可执行新触发；原H02实际失效已按所属控制事务处理。 |
| 原人工锁/已接纳卖出/未知责任 | 分别核真实冻结、触发、原事实及独立许可；旧真实事实继续，不重叠接纳，不由Strategy生成取消请求。 |

<a id="buy-orchestration"></a>
### 唯一BUY_SLOT、同轮复用及局部缺证

旧EXIT全部形成实际结果后才组织唯一BUY_SLOT。复用[BUY完整判断](BUY.md#st-37)、[两层组合](BUY.md#group-algorithm)、[六机会原事实](BUY.md#opportunity-facts)及[原复用身份](BUY.md#reuse-identity)，不再定义第二种买入算法。实际启用IND/SIG依赖可共享相同不可变输入及等价结果，但独立itemId、权重、position、实际版本/参数、连续状态身份及各自依据不合并。关闭买入只禁止新买资格，保依法应执行的正式观察及必要连续状态，不能因关买或已有EXIT候选而跳必要计算；实际停用节点不求值。整轮保真实已执行结果/合法不执行原因；OR/WEIGHTED允许真实局部UNKNOWN且组可证TRUE，不因其他无关输入异常虚假否决。六机会全启用项AND、共同保护及足额B均独立核，未启用机会不加额外门槛。轮初1000、B1200、轮中真实回款500仍不够资格；若B1000则只是资金条件通过，其他保护继续核。候选不占资金/容量，不使用本轮未来卖出回款、不卖本轮新仓、不按同轮多个候选预估利润或动态缩B。

状态合并在门外完成，不对每次组件返回即时写可信状态：

| 类型 | 合并及真实性 |
| --- | --- |
| 指标StateKey | 按[BUY连续状态](BUY.md#state-contract)精确键及原前态revision，只合并有证同一连续序列的相容推进，保最远合法完成位置及证明；形成临时值/历史偏移不推进或回退完成头，不任意跨缺口重种子。不同实际状态键独立。 |
| 同一share的追踪/计划/触发 | 以同一原share revision及实际绑定为基础合并合法H/阶段及止损字段变化，冻结/失效按真实原因，不以一份整行旧副本覆盖另一字段；同一实际激活/阶段效果/trigger只一次。绑定更新由原应用/事实owner负责，不借计算改绑。 |
| 关键事件 | 原scope、实际subject、状态变化/原操作/轮及适用修订唯一；同一实际事件多引用不重复写，不用显示时间作原键；必要状态未发生则不生成虚假关键事件。 |
| Candidate | 与唯一Decision对应，kind与subject一致：BUY_SLOT只BUY，EXIT只FIXED/TRAILING/STOP_LOSS；同轮每subject最多一项。保实际原固定依据、保护/量价及原身份，不产生独立取消候选。 |
| 计算冲突 | 相同状态键/原效果提出矛盾next、前态不一致、重复或错对象无法证实完整性时，拒绝不可信集合，不选择最后完成者；仅当能在原固定输入下合法解决并形成完整实际计算及真实限制才继续，不能在最终门内临时删改结果。 |

已知局部缺证与整轮结构/计算执行故障不同。业务定义内真实样本不足、质量/费用缺证、原不兼容等可以形成对应UNKNOWN或原合法受限Decision，并保该路径应有的可证必要状态/实际原因；其他独立可信对象仍计算。组件合法返回CALCULATION_ERROR等明确缺证须按原S04～06语义，不能捏造0/空H或有效S。未执行、意外异常导致无法证明真实结果/完整集合、共享前态冲突、整体身份/时钟/输入结构未证时，不以统一catch生成一组UNKNOWN冒充成功完整轮。异常只记录实际可证范围；若无法按原合同形成可信完整集合，进入原失败/未知处理。整体共用前提未证不以局部可用值拼出可交易Candidate。

<a id="round-completeness"></a>
### 完整性、自身输出及交付边界

在提交前准备并最终核：Decision subject集合与expectedSubjects逐身份精确相等（两边均无重），每项实际配置/输入/作用域/版本/依赖对应；所有必要实际路径和可证状态合并完整，候选与其真实Decision/实际优先及固定依据一致。只比数量、最大revision、hash、一个READY或BUY条件通过均不足。准备实际数据/必要序列化及原证据可靠引用在门外；最终事务不重新执行整个算法。无动作与有候选都由同一个完整正式入口处理，不能根据是否有打印订阅、是否即将到期或想节约历史写入抑制本来合法的Candidate或省略必要计算。实际到期/控制变化导致原轮不能合法提交则按ST-49封闭，不把原本的候选轮事后降格成一个成功普通无动作轮。

REAL/Shadow保原真实候选期限、BT原历史位置；Candidate只是可靠建议，不直接调用Trading发单或取消。原T-ACCEPT、真实发送H、模拟可靠建单、接管取消及原订单经济各自按原权限/事务，原 [T-ACCEPT](../trading/EXECUTION.md#acceptance-transaction)、[实际H](../trading/EXECUTION.md#tr-08)、[共同模拟](../trading/SIMULATION.md#tr-17) 及ST-50的适用复核仍独立。普通打印在可靠提交后才由实际结果生成，REAL/Shadow有界且不反压必要业务，Backtest不生成打印文本/缓存；读/历史/打印见 [HISTORY留存](HISTORY.md#retention-contract) 及 [打印合同](HISTORY.md#st-56)。准备结果、临时状态、未提交建议及失败计算不是正式历史，GET/SSE/打印不改变任何实际资格。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-48-T01 · V-04/05 / X-01/03 | 调真实后端evaluate，两个旧EXIT使用不同快照、BUY_SLOT使用现行快照 | 同一RoundInput、先旧后新、三真实Decision、原固定版本准确，不调用每份额独立正式轮。 |
| ST-48-T02 · V-03/04/05 / X-01/03/06 | 轮初1000/B1200或1000、轮中回款500、多个信号TRUE/旧仓候选 | 后回款不增加资格，足额B及共同保护，最多一BUY，不消费预期回款、不卖本轮新仓。 |
| ST-48-T03 · V-09/10 / X-24/30 | 合法TRAILING观察与同份额合法止损优先，或实际旧卖占用已冻结H | 原合格H更新仍保，冻结不推进；仅一个STOP_LOSS或原接管建议，非双卖/额外正式轮。 |
| ST-48-T04 · V-09/10/18 | 仅H不兼容、无关买入指标UNKNOWN、独立止损/旧仓可信 | 保真实局部限制，独立退出继续；不一概阻断或把未知当0。 |
| ST-48-T05 · V-09/10 / X-04 | 已有效H02、价格回升、原止盈未清/替换缺证、其他原卖出责任 | 不再要求触价，真实触发及原占用保留，不绕止损优先发另一单，未证接管不取消。 |
| ST-48-T06 · V-05/09/10 | 原同share止盈替换可证、其他份额/人工/外单/已有止损 | 仅准确STOP_LOSS附原接管依据，无独立CANCEL候选/预占/发撤，非目标不接管。 |
| ST-48-T07 · V-09/10/15 / X-05/18 | RUN关买/关卖/双关、PAUSED、人工锁及真实恢复门 | 按原实际合法观察/必要状态及动作开关；关卖不造新触发，暂停不新轮，不伪造资格或复活候选。 |
| ST-48-T08 · V-02/03/04 / X-06/07/10 | OR/WEIGHTED真实未知、停用叶/机会、等价指标多itemId及权重 | 原三态及独立必要保护；按需复用，不跳实际应算依赖/合并节点，停用不取独有输入。 |
| ST-48-T09 · V-02/04 / X-07/10 | 同StateKey相容next不同位置、形成/历史偏移、同位置重复及冲突 | 原精确键/前态及证据，必要完成态只推进一次，冲突不最后写赢、不回退或用临时值。 |
| ST-48-T10 · V-04/10 / X-01/30 | 同share H/计划/trigger均有真实变化，原阶段效果回执重复、绑定revision变化 | 一份合并合法下一状态，不整行互相覆盖或重复建阶段，同轮新阶段无H；前态冲突限制原轮，不偷改绑定。 |
| ST-48-T11 · V-04/05 / X-01/03 | Decision缺多重/同数错share、错快照或候选kind与subject不符、重复EXIT候选 | 真实精确集合及对应关系核，拒绝伪完整集合，不能只数个数/过滤掉冲突结果。 |
| ST-48-T12 · V-04/18/19 | 有证缺样本/费用、组件合法CALCULATION_ERROR、未执行组件/意外中断、共同结构缺证 | 局部真实UNKNOWN保原因及独立路径；无法证明完整计算不造一组UNKNOWN成功轮，不发布半轮。 |
| ST-48-T13 · V-04/19 / X-08/22 | 有任一候选的轮无打印、多个合法候选、普通轮无动作、候选未成单 | 完整实际评估保持，不抑制候选减记录；交ST-49原子留存，普通轮仍保存必要状态。 |
| ST-48-T14 · V-12/13/15 / X-11/22 | BT固定历史/Shadow实际栅栏、旧订单观察及经济先成、本轮新买 | 原owner合法前序及历史位置，Strategy不重复事实/跳秒/同轮循环，模拟无真实门/账户/Claim。 |
| ST-48-T15 · V-18/19 | 错scope/symbol、GET/SSE/打印重挂、原调用失败或未知 | 后端拒错误目标，读不触发评估/写/外部请求；未证结果不作为成功交付。 |

---

<a id="st-49"></a>
## ST-49 正式轮最终当前性与一次可靠原子提交

**P04正式用途补充：** BT原实际窄gate及位置，SH同一P早序/S原实际控制/epoch/F及真实T/P前序，锁后新RC核真实完整集合，再一次可靠整轮提交；已实际捕获F不因整轮失败回退，原未决可能范围不得被后轮覆盖；S不独立推进BT历史槽或Shadow生命周期。

**commitRound（evaluate内部）** — 使用ST-48的完整临时结果、准确原RoundKey及ST-47原固定输入，执行唯一必要短事务；保[原SYSTEM全序][coordination]、[DATABASE关键原子集合][transactions]、[R07][r07]及[CONTROL原轮封闭](CONTROL.md#round-closure)。不另设公开commit、部分对象提交、自动重试、持久PREPARED/EvaluationAttempt、通用事务平台或订单接纳入口。

<a id="commit-input"></a>
### 提交输入、实际身份及前置准备

| 输入 | 合同 |
| --- | --- |
| RoundCalculation | 准确原roundKey、实际完整固定输入和expectedSubjects、完整Decision、合并必要next、关键事件及proposedCandidates、全部实际依赖、合法时钟/前态及原资源集合；对应ST-48原真实结果，不接受调用者任意patch。 |
| 原身份/防重 | 原(scope,scheduleRevision,scheduledAt)、准确symbol及原executionEpoch/controlGeneration/applicationRevision、状态/运行头revision、原待核与封闭依据。关键轮实际roundId及原candidateId在本次准备确定并与原键/subject及实际内容关联，重复查原身份而非按新UUID造第二原轮。 |
| 原可靠结果 | COMMITTED仅实际完整必要集合可靠提交；可证无效果/拒绝及RESULT_UNKNOWN沿原结局；旧封闭可证而详情不足不冒称成功。输出不承诺T-ACCEPT、订单或资金释放。 |

在门外完成大指标/经济求解、完整对象/结果/合并检验、必要实际证据组织及预备资源集合。普通候选准备不产生预占。必要持久值/不可变证据引用须已可可靠交接，不能靠之后补写文件/外部请求使已提交候选才有依据；必要数据随原事务保存或引用已可靠存在且受保护的真实值。门外临时缓存不可作为下一轮可信前态。禁止网络、文件I/O、长分页、重新扫描全历史/大计算进入共同短门；实际必要有界写、索引/锁及序列化成本D类验证，不预先声称大N/多份额吞吐已证。

<a id="commit-currentness"></a>
### 最终锁核、原线性化及真实限制

按[SYSTEM资源全序][coordination]在REAL共同公平短门内获得该动作必要集合：

```text
REAL_WRITE_INTERLOCK
  -> original operation / round exclusion
  -> scope / control
  -> Account source / impact resources (applicable evidence)
  -> Trading request / fact resources (applicable evidence)
  -> Portfolio public and run capital resources
  -> logicalBuy / share / application / flow resources
```

各owner经允许方向的既有公开事实/事务能力参与；Strategy核自身数据库及公开依赖头，不直接持有或查询他owner私表；实际执行/事实影响沿Portfolio自身待应用合同与原发布栅栏，不为此创建Strategy→Trading反向依赖。资源层内稳定身份全序，只取真实需要；新增/变化集合退出再准备，不能持后序锁补前序锁。模拟不取REAL门、不读Account，按自身scope的原操作、控制、Trading、Portfolio同向顺序及固定历史/实际处理边界满足等价本地原子性。实际公开事务参与、同库锁/影响头按 [PF-37](../portfolio/DECISION-INPUT.md#pf-37)、[联合原子集合](../../03-DATABASE.md#joint-atomic-sets)、[TR-17](../trading/SIMULATION.md#tr-17)，仍须实际工程证明；不把所有模块或所有运行锁在一个长事务中。

| 最终核查 | 必须结果 |
| --- | --- |
| 原身份与在途 | 准确scope/symbol、原RoundKey、合法计划/执行者及原当前性；检查原可信进度/封闭/未决及已可靠原结果。成功原键不重做；未知不由后轮覆盖；旧封闭不取得新资格。 |
| 时间与控制 | 实际合法LIVE窗口及下一计划点、原时钟及真实生效先后；BT原固定历史位置/阶段。核controlGeneration、executionEpoch、applicationRevision、实际方向/恢复、原快照/绑定及必要前态，旧路径不可跨实际生效栅栏。 |
| 完整对象与输出 | 在原固定集合及公开当前完整性证据下核expectedSubjects与Decision准确同集、无缺多重；逐对象关联原固定配置、候选kind/唯一性、状态合并及真实证据。不得只数对象、比较hash或以实际取到的部分份额冒充全体。 |
| 经济/执行及事实 | 用原Portfolio.verifyCurrent/原实际公开头核准确经济/事实/来源/影响、账户/原占用/公共与运行资本及容量、原实际责任等所需分量。待交先行阻旧投影；真实已应用但运输ACK晚不一概冻结，旧ACK不清新pending。既成事实不等待本轮。 |
| Market | 按[原固定与当前性](#input-currentness)、[MK-22](../market/PRICE.md#price-interlock)核实际原值/内容/适用质量及价格头、真实用途及年龄/到期；无新消息仍可自然到期。普通合法新行情不回填旧观察；有证无关变化或仍适用的实际依据可继续，不机械全局比较最大revision。 |
| 必要状态/引用 | 核实际当前StateKey/绑定/状态格式及原前态revision，所有待写变化与实际原可用依赖及有效引用匹配。状态已更新、原阶段效果已成立或原经济实变时不把旧next覆盖新可信状态。 |

最终只确认准备好的完整集合仍合法；若原共同结构、实际前态或依赖结果失去可信适用性，退出本次提交，不能在短门内重做大计算、换最新输入、删Candidate、把已计算结果改成HOLD/UNKNOWN或挑出剩余一部分写入并宣称原轮成功。真正独立且有证不受变更影响的依赖按原实际范围不误伤；若某局部缺证在计算时已合法表达且最终该原结果仍适用，可以随完整轮提交其他独立可信结果。需要新计算/资源集合时先退出，遵原稳定身份/实际窗口及可靠封闭，不借重新准备改变历史观察、回放已错过的实时点或重做已成功轮。此处C类选择是保持一个已算完整集合的短事务，不建“门内自动降格/局部重算”引擎。

原控制/应用/实际保护生效与原轮提交须有确定真实先后。原轮先在合法边界可靠成立则原状态/关键历史及候选照存，后来的关方向/到期只限制新执行；保护先成立则旧计算不能提交新状态/候选。最终时间核不以开始事务时的墙钟假设整个提交仍有资格；真实短门/时效及实际提交先后如何证明、锁获取/等待及COMMIT耗时边界D类待验。不能证明原合法线性化或原未生效时保持未知/实际限制并核原身份，不以超时断言已回滚或事后更改成功事实。

<a id="atomic-set"></a>
### 原子写入集合及必要约束

在同一次原短事务内可靠保存所有实际必要变更及依据；数据库实际写入顺序可按原FK/约束实现，但任何中间写入不得被发布为可信新状态。下列是逻辑原子集合，不是每行各自提交：

| 已有表/实际写入 | 本轮必须一致的内容 |
| --- | --- |
| [strategy_calc_state][calc-state] | 仅合法必要StateKey、真实种子/完成态、位置/格式/版本、序列/allowedFrom/epoch、证据及revision。相容next只推进一次；普通形成缓存不持久，历史读取不回退；实际受限状态按原合同。 |
| [strategy_share_state][share-state] | 准确share及原绑定、同前态revision的合法H激活/峰值/冻结/兼容、止损plan/S/L/trigger及实际失效/必要原因；保原买入和固定订单依据，不因候选自动冻结或释放真实占用。原控制/应用/经济owner实际变化按其原事务。 |
| [strategy_key_event][key-event] | 本轮真实激活/必要冻结变化/真实阶段建立或结束、止损计划建立或实变、触发建立/失效/结束、重要实际限制及必要证据等按原合同；原事件身份/原轮或原操作引用及实际修订防重。普通重复UNKNOWN/普通峰值提高不逐轮造历史。 |
| [strategy_key_round][key-round] | 若实际候选非空，保存完整真实expectedSubjects、固定实际输入、所有Decision（含其他HOLD/SKIP/UNKNOWN）、必要实际算法/保护/状态/提交依据及真实时间/可知边界；共用真实输入一份多引用，不只保存触发者或hash。UNIQUE(scope,schedule_revision,scheduled_at)。无Candidate不建完整关键轮/最新普通副本。 |
| [strategy_candidate][candidate-table] | 只为本轮实际合法proposedCandidates逐项保存不可变原身份/真实内容、scope/symbol、round_id、准确subject/kind、固定配置、实际经济/量价/保护/计划/触发/接管依据及原时效/控制修订；UNIQUE(scope,candidate_id)与UNIQUE(round_id,subject)，同scope完整关键轮关联。 |
| [strategy_runtime][runtime] | 原可靠轮身份及实际提交结局、必要trusted_progress、实际状态/依赖修订、closed_boundary/realtime_fence/accepted_epoch_seq、pending_round实际阶段/未完引用及必要恢复依据；与上述必要状态同提交，原未决不丢。已无未完阶段才按原证明解除相关pending，不把正常成功写成无依据的全历史成功。 |

未发生的字段/事件不造虚假变化，合法必要状态无变化也必须可靠推进原轮进度/原结局及防重。候选表只存实际建议，不占B、资产或逻辑容量，不修改Trading消费、订单/Fill、Portfolio账本或原取消；真实T-ACCEPT及后序独立提交。不得把普通轮强制持久化成新strategy_operation回执表或把所有关键事件都强制关联完整关键轮；普通触发无候选可用原RoundKey及实际证据独立可靠保留必要事件。旧关键轮/候选/状态依据在仍需实际原责任、经济/更正、模拟后序及恢复时不可释放。物理约束、SQL、真实事务传播/锁、数据库隔离与故障D类待验。

<a id="retention-matrix"></a>
### R07实际写入与留存矩阵

| 完整可靠轮的实际结果 | 保存内容 |
| --- | --- |
| 普通HOLD/SKIP/未触发或重复UNKNOWN，无必要状态变化 | 真实原轮结局、可信进度及必要防重/封闭，不写完整普通判断或最后一次完整副本。 |
| 合法种子/完成态或普通H提高，无候选 | 必要可信状态及实际证据、可信进度；不增加普通P/H轨迹/指标全历史。 |
| 激活、必要冻结/真实阶段变化、止损计划/触发等实际关键行为，无候选 | 相关必要状态、实际关键事件及其真实依据（含当时实际观察/配置/原轮引用），可信进度；不为此写完整轮。 |
| 任一实际Candidate（一个或多个） | 整轮全部真实Decision/实际输入及必要依据、所有真实候选、必要状态/关键行为、可信进度同提交；即使后来过期、被拒、从未接纳或未成单仍保原关键轮。 |
| 失败/未知或重要异常 | 按实际可证原结局与必要恢复/保护证据处理，不造成功无动作或完整伪轮；原事务成功未证不发布。重要真实异常按原必要事件保存，不为每个漏点/失败尝试写完整记录。 |

R07已替代固定V3共同模拟中成功轮完整长期留存的旧规定，三用途均适用本矩阵；Backtest完整历史推进不等于完整普通判断历史。其他原模拟、经济与执行合同保持。不因历史精简跳应评估对象、不抑制合法Candidate、不以打印或普通缓存承担原状态/恢复权威。共用输入可以用已可靠保留的实际不可变内容及引用，仍须能够核实际值/版本/原事实/前态而非仅凭hash；删除历史不能丢当前可信状态、必要原订单和未完恢复依赖。历史查询/打印留存及实际展示见 [Strategy/HISTORY retention-contract](HISTORY.md#retention-contract)、[Strategy/HISTORY st-56](HISTORY.md#st-56)；订单/经济/运行结束清理边界见 [Trading/LIFECYCLE real-cleanup-plan](../trading/LIFECYCLE.md#real-cleanup-plan)、[Portfolio/LIFECYCLE pf-45](../portfolio/LIFECYCLE.md#pf-45)、[02-SYSTEM simulation-history-deletion](../../02-SYSTEM.md#simulation-history-deletion)。

<a id="commit-outcome"></a>
### 提交结局、发布及原待核边界

```text
under original exclusion and required resource protection:
    read actual original identity / progress and relevant revisions
    if proven prior success or final closure of this logical point: no new effects
    if pending outcome not resolved: restrict, no successor overwrite
    # BT proven no-effect and sealed prior attempt is not final closure of history point
    require exact complete calculation + final currentness
    one transaction:
        persist necessary compatible state changes and key events
        if proposedCandidates nonempty:
            persist complete key round and unique candidates
        persist consistent trusted progress / outcome and necessary fences
    commit
if reliable committed:
    expose original result, publish only reliable candidates
    optional bounded print from actual result for REAL/Shadow
else if no effect proven:
    seal original late paths before purpose-specific continuation
else:
    keep actual dependent restrictions, reconcile same original identity
```

| 实际原结局 | 处理边界 |
| --- | --- |
| 已可靠成功 | 只发布原实际结果及Candidate（仍须ST-50及Trading独立当前性/接纳复核），必要可信状态供合法后轮。原普通详情可未留存；返回可证结果而非重算打印。重复调用同原键查原结果，不第二次推进H/计划/指标/进度。 |
| 确证未生效 | 原可信状态不变，任何临时next/候选不发布；先可靠封闭原迟到写/发布路径，按ST-46实时新合法点或BT已证原历史接续规则处理。诊断不伪造成功历史。 |
| COMMIT、ACK、原写/封闭或实际结果不确定 | RESULT_UNKNOWN限制真实依赖，保持原键、必要未决阶段/可能效果、原状态及证据；不把临时结果供后轮，后轮不能覆盖唯一未决。不根据最大轮号、查无普通轮、超时、日志、页面/SSE或进程退出猜结果。 |
| 原键已有可信封闭证据而完整普通详情未保留 | 不执行原轮；仅返回实际可证结论，不能从closed_boundary宣称每个较早点均成功/无动作。详细查询及区分CLOSED_DETAIL_NOT_RETAINED由ST-51。 |

未知保最小真实原身份及必要恢复引用，复用runtime.pending_round/trusted_progress/closed_boundary及原实际排他；不要求每个计划点预写一行PREPARED，也不将“正常未写attempt行”当作已证无效果。原操作排他等待旧事务结束后用新READ COMMITTED视图核原完整原子效果；确证未生效还须有证封全部原迟到路径，才能按原用途继续；锁不可得/数据库不可读/证据不足保待核。需要独立可靠记录保护/核查时按实际原责任，不能把该保护记录伪装为一次成功正式轮或用它替代原必要原子集合；实际最小恢复字段、原查证及异常路径见[ST-51](#st-51)。若数据库无法可靠保存限制，仍阻断实际依赖新动作、不假称已可靠写入。独立真实事实/无关scope照原保护继续。

发布不是第二笔成功事务：可读Candidate的权威是实际可靠完整数据库集合与原身份确认，通知/内存返回/打印只为消费提示；通知丢失可按原合法只读查询获取已证结果，不以查询启动正式轮/写恢复或补候选。COMMIT未知时相关可执行读取需保持实际保护，不能仅因查询见某行即跳过原待核及完整性证明。ST-50主定义readOutcome、readCandidate、readEligibleCandidates与recheckStrategyBasis/recheckOpportunities的实际查询/复核，ST-51定义最小可靠原恢复。S08打印失败/订阅关闭/资源不足不回滚已可靠轮、不重做原轮；BT无打印。原固定引用沿ST-47，可靠保必要实际证据或原路径可靠封闭且无未清依赖后才释放；未证不丢恢复依据。P03/P04原接纳、发送/模拟建单及真实订单责任保持独立，不在本事务取得Claim/Permit或做真实撤单。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-49-T01 · V-04/05 / X-01/03 | 完整两EXIT+BUY及各自固定依据；缺/多/重/同数错subject、输出错kind或scope | 最终真实精确集合及关联核查，整体拒不可信集合，不以数量/hash证明。 |
| ST-49-T02 · V-04/05 / X-01/03 | 计算门外、实际资源集合变化、共享公共资产、模拟scope | 原全序及有界短事务；变化退出重取，无逆序、网络/文件/分页/大计算；模拟不取REAL门/账户。 |
| ST-49-T03 · V-04/05/19 / X-01/03/08 | 原控制/应用/执行、状态前态revision、真实经济/影响/行情头变化及无关变更 | 有证实际适用性才提交完整集合；必要变化不沿旧next、不门内改Decision/删候选，无关不扩大限制。 |
| ST-49-T04 · V-04/05/20 / X-01/03/26 | LIVE下一点前/相等、等待短门、价格自然到期、晚ACK、真实保护先后 | 核实际时间/线性化，过期不获新资格；先可靠成功保历史，未知查原结局，不事后重写成功。 |
| ST-49-T05 · V-04/19 / X-01/08 | 普通无动作/UNKNOWN，无状态变化或合法种子/完成态/H提高 | 完整计算后必要可信进度/原结局与实际状态同事务，不写完整普通/最新副本或每次H历史。 |
| ST-49-T06 · V-04/10/19 / X-01/08/30 | 无Candidate但真实激活/阶段建立或结束/计划建立/有效触发，重复同原观察或阶段效果 | 保存必要状态、实际事件及其自身证据、原进度；同一原效果一次，不强制完整关键轮，不重复建阶段、不以同轮旧观察激活。 |
| ST-49-T07 · V-04/19 / X-08/22 | 仅一个BUY或EXIT候选、多个不同subject候选；其他对象HOLD/UNKNOWN | 任一候选保存完整实际全轮及共用实际依据；每subject至多一候选，不能只保存触发对象。 |
| ST-49-T08 · V-04/05/19 / X-01/03/08 | 分别在calc_state、share_state、key_event、key_round、candidate、runtime各实际写点及COMMIT前失败 | 真实PG原子集合全有或全无，原状态/进度不提前推进，未证Candidate/打印不可发布；实际故障注入待验。 |
| ST-49-T09 · V-04/05/19 / X-01/03/08 | COMMIT成功但ACK丢、已证失败或锁不可得；成功结果未有完整普通历史 | 原身份及排他、新RC核原完整结果，成功不重复，未证保护，确证未生效且封旧路径才续；不凭查无或超时猜失败。 |
| ST-49-T10 · V-04/05 / X-01/03 | 同原RoundKey双调用、候选/状态写入冲突、成功后重送、不同真实内容同键 | 原唯一性、状态revision及可信进度防重，原可靠结果优先；不换键、不重复H/阶段效果/Candidate、异内容不覆盖。 |
| ST-49-T11 · V-04/09/15 / X-05/18 | 暂停/改绑/重启与原轮锁外计算/提交竞争，线程迟到、原未知被后轮尝试覆盖 | 真实先后、实际栅栏与原未决保护；旧路径不可越过，未证不推进、不重领Claim或释放原责任。 |
| ST-49-T12 · V-04/05/07 / X-01/03/04 | T-MERGE发布待交、Portfolio旧头、已证准确应用而ACK晚、旧ACK/新pending | 受影响资格即时失效，无空窗；真实应用不因运输ACK一概冻结；真实P03公开事务/头及纵向链待验。 |
| ST-49-T13 · V-04/19 / X-08/22 | Candidate过期/拒绝/未成单、普通观察释放、真实旧订单/恢复依赖、固定缓存淘汰 | 保完整关键轮及必要依赖；不抑制合法候选减记录，不丢原必要证据；releaseFixed按实际保护。 |
| ST-49-T14 · V-04/18/19 | 提交未知时读候选、通知丢、普通打印失败、BT打印请求/旧页面错scope | 未证不交付，可靠查询不写/不补轮；打印失败不回滚，BT无文本缓存，后端隔离。 |
| ST-49-T15 · V-12/13/15 / X-11/22 | 模拟旧观察/经济已成、原Strategy事务失败、BT检查点落后/未证、Shadow重启 | 原既成事实不回滚/重做；未证不越历史槽/阶段，BT依法原历史接续、实时不补轮；P04真实全链待验。 |
| ST-49-T16 · V-04/05/19 / X-01/03/08 | 已证无效果但未封迟到、原普通轮详情已删、最大轮号跳点、后轮成功 | 封闭不等全部成功，缺原封闭不放行；最小进度/待核证据保留，ST-51完整查证，非全量attempt历史。 |

---

<a id="st-50"></a>
## ST-50 Candidate 查询及原策略依据复核

**P04正式用途补充：** 真实候选复核须合取原BT准入位置/phase与固定历史条件或SH真实窗口/F及适用控制门，以及P/T实际当前性。可靠旧候选不可因重新读取获得新代次或过期后恢复；BT不套LIVE墙钟TTL。

**StrategyEvaluationApi** — 原[公开Java合同][evaluation-api]六项能力的完整入口。evaluate由ST-46～49定义；readOutcome读取原轮可靠结果（ST-51解释实际证据及最小恢复）；其余查询/复核在本节。普通Java接口，不新增HTTP、浏览器手工评估/交易入口、独立候选消费平台或恢复写接口。S08另定义原历史REST/临时打印/SSE。

<a id="evaluation-api-contract"></a>
### 公开方法与请求/响应

```java
interface StrategyEvaluationApi {
    RoundOutcome evaluate(RoundTrigger trigger);
    RoundStatus readOutcome(RoundKey key);
    CandidateView readCandidate(RunScope scope, CandidateId id);
    Page<CandidateView> readEligibleCandidates(RunScope scope, CandidateRead request);
    CandidateBasisCheck recheckStrategyBasis(CandidateCheck request);
    OpportunitySetResult recheckOpportunities(OpportunitySetInput actualFacts);
}
```

| 方法 | 实际请求及结果/用途 |
| --- | --- |
| evaluate | 原RoundTrigger及合法后端owner；完整真实执行/提交，唯一正式轮入口，见[ST-48](#st-48)。 |
| readOutcome | 准确RoundKey及调用者合法scope（由原owner核symbol/固定计划），返回原RoundStatus、实际可靠结局/原修订、可证保留的candidateIds、实际phase/reasons及详情可用性；不得为查询补轮或写恢复。 |
| readCandidate | 精确(scope,candidateId)，核原symbol/round/subject及实际完整可靠提交/留存；返回不可变原CandidateView。已过期/失效/未成单的原历史仍可按有证留存读取；此接口不是当前资格查询。 |
| readEligibleCandidates | 精确scope，CandidateRead按原实际调用用途、适用轮/历史位置/筛选条件及有界页要求；只返回当时可证可靠提交且策略依据仍适用的CandidateView，附原分页/读取依据与实际缺证原因（沿原Page/Reason表达）。不是全部执行保护证明或已消费队列。 |
| recheckStrategyBasis | CandidateCheck包含准确scope/symbol/candidateId、原执行代次/实际动作边界、原候选至本笔/原请求或原接管的有证关系、当前实际依赖/时钟及各owner公开依据；返回CandidateBasisCheck实际适用性、理由、原/当前修订及适用范围证据，不写原候选。 |
| recheckOpportunities | 复用[BUY原OpportunitySetInput/Result](BUY.md#opportunity-recheck)：固定原六项规则、scope/symbol、原候选及ownKey映射、实际now/clockBasis/OpportunityFacts及适用referencePrice；逐项结果、合取三态及实际原事实/价格/时钟依据，不改原候选、不授许可。 |

CandidateView沿[ST-48](#round-result)及[原候选表][candidate-table]（准确scope/symbol、candidateId/roundKey/roundId、subject/kind、原固定配置、实际量价/经济/阈值/计划/触发/接管依据、原控制/应用/执行/事实等及原时效）。逻辑CandidateRead/Check/Result投影沿原类型，不强制新增字段列、结果枚举或公共服务；适用性表达为可证仍适用/已证不适用/未证三种含义，分别保实际原因，不混同轮的COMMITTED及订单状态。空值/未找到仅是实际有证查找结果；读失败、不可读、缺原证据/未知未清不能假装空列表或明确未执行。原API未规定的新业务枚举不在本批新增；具体物理签名字段/异常映射实施时沿原合同，不增加第七项公开方法。

<a id="candidate-read"></a>
### 有界只读、历史与当前性分离

1. 所有读取先核后端调用者实际用途/原scope与固定symbol及归属。BT子运行ID不是批任务ID，REAL旧周期与现行周期、同币种Shadow、不同symbol及同裸ID绝不可混用。未知/错归属按原错误/限制返回，不先查跨scope数据交前端筛选、不泄露他scope存在性；可证保留的合法已结束历史仍可按原身份读，不能获得当前交易资格。
2. 可靠性依据是原ST-49完整原子集合和实际可靠结局。readCandidate从同scope原candidate/关键轮实际可靠内容返回，不凭临时内存proposedCandidates、通知、SSE或单个行/日志宣称整体可信；原结果未知的依赖按[ST-51](#st-51)受限。允许在已有可信证明范围读取历史，不靠普通读取清除未决/修复引用。
3. readEligibleCandidates复用原candidate索引和实际计划/历史位置进行有界候选预筛选，按准确稳定(scope,scheduledAt,roundId,subject或candidateId)等实际唯一顺序分页；游标绑定原scope及实际筛选/读取边界，核合法pageSize及原资源限制，分页不固定未来许可。每页仅收实际可证当时适用项；过滤掉失效项不能把原候选列表改成历史空，允许有后续游标的短页/空页并说明实际覆盖。扫描到预算边界或有未知时不报已穷尽、全就绪或无候选；不为凑满页无界扫描。排序为查询组织，不规定跨份额真实订单优先或资金分配。BT严格原历史点/后序阶段；LIVE按原实际当前时间窗，不扫描所有历史候选去找可执行旧项。
4. 每次列表及单项复核只对实际读取时点/原证据有效，响应晚到、分页头变化或并发接纳不延长授权。调用者重新核实际原候选，不把游标或页面版本当锁，不承诺整个分页过程一致可执行。若所需原引用/状态缺证，按真实范围限资格；已证无关变化不一概否定独立候选。
5. 普通readOutcome/readCandidate/readEligibleCandidates不触发evaluate、行情/私有取数、经济修复、状态推进、恢复写、取消/发单或续开原核查预算。允许只读已有公开证据及有界原状态；recheck使用调用者在原合法执行流程门外准备的真实当前事实，纯判定不独立发起网络、更新状态或新增正式轮。需要新实际数据时由合法原owner准备后重核；UI读失败保最后可信值/时点及真实未核标记，不能使用旧候选或旧资格继续执行。S08历史读取/展示及有界通知沿原合同。

<a id="candidate-currentness"></a>
### 原依据复核与实际执行边界

| 复核分量 | 适用条件 / 禁止 |
| --- | --- |
| 原身份及真实建议 | 核原scope/symbol、candidateId、原RoundKey、可靠整轮、准确subject/kind及原固定配置/版本与不可变实际依据；不是从当前配置重建一个相似候选。原买入/卖出绑定及前序实际依赖准确；无原建议不得补发。 |
| 控制、应用及执行代次 | 核原运行/任务资格、适用控制/方向/恢复、实际executionEpoch、applicationRevision及相关绑定/事实；未START/暂停、关闭对应方向、原实际失效或全程序重启后的旧未接纳候选不得获新资格，重新开启不能复活。关买不单独清H02有效触发，但旧Candidate仍核其原代次。 |
| 时间/阶段 | REAL/Shadow原expiresBeforeScheduledAt=scheduledAt+intervalUs的最迟严格前；原其他必要保护可更早失效。实际时间等于/晚于边界、不能证明当前时效则受限；漏轮、晚计算/ACK、页面停留/重试、历史读取均不延期。BT以准确固定历史位置及当前检查点/实际未完阶段核，不以机器墙钟、处理耗时判过期或复活。 |
| 事实/经济/影响及价格 | 依实际范围核原决策依据、公开当前事实/经济/执行/影响头、实际独立保护、原Market固定历史与当前执行价格/质量/时效用途。旧正常投影遇已发布待交不得放行，已证准确原应用而ACK在途不一概冻结。只改变无关分量且充分可证可以保资格；实际必要依据变化或无法证明适用则不沿旧许可。 |
| 原本笔责任 | T-ACCEPT前无原预占/逻辑容量消费；已接纳后只凭有证原映射核本笔、原固定请求及唯一预占。仅有证变化为本笔预占且全部适用依赖/实际数值仍成立时，按原ownReservationIncluded例外派生本次核查依据；不改历史Candidate或忽略价格/费/其他资金事实。映射或原结局未知保原责任查原身份，不新立本笔。 |
| 退出特殊依据 | FIXED原T_eff、TRAILING原F_eff及实际激活/H/回吐依据不被新值改写；STOP_LOSS原S及有效trigger、H01/H02和必要当前保护，已有效触发不要求再次触价。H缺证不阻独立可信止损。普通已覆盖费用估值超L不单独废固定S；实际新basis/原计划/授权失效仍核。接管候选须实际同share原自动止盈责任及有证条件替换，见[ST-45](STOP-LOSS.md#takeover-feasibility)。 |

recheckStrategyBasis核原策略依据/适用性，不重新执行完整正式轮或补算H/止损/指标，也不以重新评估一个局部信号来替换原Decision。若实际必要的原依据已失效，拒绝当前资格，后续只由新合法正式轮产生新Candidate；原历史保留。BUY机会实际当前复核走下述原同语义方法。门外固定必要公开证据、计算当前实际适用性及机会；最后Trading按原SYSTEM全序/短门核真实当前修订、时效、原操作及适用证据，不在门内联网/分页/重算大闭包。资源集合变化先退出重取。Strategy不反查Trading私表、不为Account/Portfolio/Trading提供第二许可权威，现行公开owner能力及锁/执行合同见 [Portfolio/DECISION-INPUT current-transaction](../portfolio/DECISION-INPUT.md#current-transaction)、[Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[Trading/SIMULATION trading-backtest-execution](../trading/SIMULATION.md#trading-backtest-execution)、[Trading/SIMULATION trading-shadow-execution](../trading/SIMULATION.md#trading-shadow-execution)；真实工程验证仍待验。

<a id="opportunity-recheck"></a>
### BUY六机会的同语义复核

沿[BUY共同复核](BUY.md#opportunity-recheck)及原[完整买入](BUY.md#buy-protections)，在原T-ACCEPT及实际发送H或可靠模拟建单的适用边界复用原六项机会算法，不重复实现计数/间隔或新建状态表。固定原候选的机会参数及算法版本；当前OpportunityFacts必须为准确同scope/symbol、真实事实/覆盖及实际合法now、按实际启用规则取必要窗口/最新firstFill/未首成交pending/活跃价格参考。原事实已发布待交则不沿旧正常投影；价格比较仍用原精确比值/绝对差、真实用途参考；无关规则不强取独有输入。每个启用规则都保自身真实结果/缺证，合取三态沿S04；空机会TRUE不解除共同保护。

| 原阶段 | 本笔与时间/价格处理 |
| --- | --- |
| 尚未接纳的原候选 | ownKey是原Candidate对应的拟买身份，本笔逻辑计数一次，不构造真实logicalBuy、预占或首成交；现有其他真实pending不被排除。 |
| 已接纳原买入 | 仅有证candidateId→logicalBuyId及实际原请求/占用关系时视为本笔；次数/附近集合并集恰计一次，冷却排除本笔未首成交pending，价格间隔不自撞。实际首成交、未成交余单及独立责任按原事实保持；不能排除全部pending或同价他笔。 |
| 原映射/请求未知 | 原可能责任保持，实际依赖新接纳/发送受限；不猜未占位、换新ownKey、重复申请容量或把已接纳当已发。 |
| 原适用复核时点 | REAL实际合法业务钟/当前合法报价，Shadow实际合法处理钟及此前已知适用参考，BT固定历史钟/合法参考。不能用旧evaluationAt当当前now，不读未来目标秒，不因变化修改原Candidate或已固定原请求量价、时效。 |

例：本桶已首成交A，未首成交pending含本笔B及他笔C；原候选有证映射B时，本笔次数为并集{A,B,C}=3，而不是4；最小间隔比较只排本笔有证原引用，另一逻辑买入同价仍比较。无本笔映射证据不能推导已占用B、不能擅排B；按实际未接纳有证身份或原未知限制区分。真实P03/P04事实来源、原本笔预占适用性及最终准确过滤仍待验。

<a id="candidate-execution-boundary"></a>
### 查询结果、接纳、发送及旧责任

| 边界 | 责任与防重 |
| --- | --- |
| ST-49 Candidate已可靠提交 | 只是不可变交易建议；无预占、订单或逻辑容量。readEligibleCandidates只是当前策略适用性读取，不是领取、标记消费或排他租约。 |
| 新T-ACCEPT | Trading核(scope,candidateId)原唯一接纳及同份额原责任、当前合法策略/机会、Account/Portfolio/Market全部适用共同保护；原意图/请求、实际唯一预占及原回执同可靠事务。重复原键查原结果，不能因多消费者读取重复预占。新买仍原足额B，不能借后来回款改变原正式轮资金资格。 |
| 已接纳至实际发送H/可靠模拟建单 | 固定原请求/量价/快照，按实际边界重新核适用依赖、原时效及授权、自己的唯一性；当前资格不足不偷偷改价/量、降门槛/延时效/重领Claim或用新候选替代未知原请求。实际N1 Claim/Permit及真实出口由Trading；模拟无真实门、账户、Claim/Permit/H。 |
| 真实发送H已发生/原可靠订单 | 原责任独立处理，后来候选过期、控制/策略变化不倒推未发、自动撤改或猜测释放；实际成交/费用/经济及未决沿原身份。 |
| R05接管 | 当前新取消/封闭原责任登记须当前有效Candidate及真实trigger/plan、替换可行性和授权。已可靠成立CancelOperation按其自身原操作、真实授权/适用依赖及发送知识核查，不机械用Candidate到期替代取消结果/责任终结。H02有效触发可跨轮，新取消/新卖出仍用新合法正式轮候选；取消成功不复活失效触发，不重叠卖出。 |

候选不可变记录和其原关键轮留存，与当前资格及真实订单结果分开；Strategy不写consumed/ordered/filled等Trading权威副本、不设置领取确认队列、过期扫描写状态或独立消费表。到期为实际时间/依据条件，可按需只读计算；必要原依据及未清引用安全保留。S08原历史接口只展示真实原候选/当前限制（若可证）和独立实际订单结果，不显示建议等同成交。原读取及复核实际异常仍按原Reason/限制；无写、不重做、不自动续预算。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-50-T01 · V-04/18/19 | 原六项Java、真实后端evaluate、浏览器手工触发、错owner/scope/symbol或同裸ID不同用途 | 保原方法及准确归属，拒错调用，不增人工HTTP，不先取跨scope数据再过滤。 |
| ST-50-T02 · V-04/19 / X-08/22 | 原Candidate有效、过期、未接纳、被拒/原订单结束；原关键轮完整保留 | readCandidate按原身份读真实不可变历史，历史非当前许可；未成单不删证据，不复制消费状态。 |
| ST-50-T03 · V-04/05/19 / X-01/03/08 | COMMIT未知、临时建议/SSE、孤立行或实际完整集合已证 | 未证不交可执行候选；可靠实际整轮及原证据成立才读可执行结果，不靠查询补恢复写。 |
| ST-50-T04 · V-18/19 / X-22 | 有界pageSize/游标、跨scope/改筛选、页内失效/未知、预算尽或短页/空页 | 准确游标与当时实际覆盖、只返回可证适用项，不报未知为已穷尽；不无界扫描、跨scope泄露或授分页锁。 |
| ST-50-T05 · V-04/05 / X-03 | LIVE原下一点前一微秒/相等、晚ACK、漏轮、请求响应迟到/时钟不确定 | 严格原期限且实际必要当前性，未知限资格，已到期不延期/复活，历史仍真实。 |
| ST-50-T06 · V-12/13/15 / X-11/18/22 | BT机器处理慢、原历史点/阶段变化或已消费、Shadow重启与旧候选 | BT核固定历史钟及实际阶段不套墙钟；实时重启旧未接纳候选不复活，已成责任独立。 |
| ST-50-T07 · V-01/04/05/09 / X-02/03/05 | 暂停/开关关再开、真实应用/改绑、执行代次变、NO_CHANGE与无关依赖变化 | 原实际适用资格核，不用新配置覆盖旧建议；旧失效不复活，无关已证变化不连带限制；H02独立。 |
| ST-50-T08 · V-04/05/07/20 / X-01/03/04/26 | 实际来源/事实待交、旧投影、ACK迟/旧ACK、新Market质量/时效或无关变动 | 实际必要当前性，待交阻旧资格，已证应用不因运输ACK一概冻结；不忽略自然到期或回填历史。 |
| ST-50-T09 · V-03/05/06 / X-03/06 | 未接纳ownKey、已接纳有证映射及仅本笔预占、另有真实变化/未知映射 | 本笔只计一次、无重复预占/容量；ownReservationIncluded仅充分证据适用，不猜未知或忽略他笔/费用。 |
| ST-50-T10 · V-03/05 / X-06 | 同原六机会、当前now/真实覆盖与价格变、A首次+B本笔+C他pending，同价他笔 | 原逐项规则同精确比较，计数并集3、间隔不自撞且他笔仍计；缺证UNKNOWN，不复用旧布尔值或改原候选。 |
| ST-50-T11 · V-05/09/10 / X-03/24/30 | FIXED T、TRAILING F/H、仅H不兼容、STOP_LOSS固定S及H01普通超L/H02回升 | 原实际保护和独立止损保持，不重算历史H/S、不再次强求触价、不忽略真实basis失效/共同保护。 |
| ST-50-T12 · V-05/09/10 / X-03/04 | R05接管新登记前候选到期、已可靠成立CancelOperation后到期、关卖或取消未知 | 新登记须当前候选；原取消自身条件/授权/结果核查，H02独立，不复活失效触发或生成重叠卖单。 |
| ST-50-T13 · V-05 / X-03 | 多次读取同Candidate、T-ACCEPT并发/原回执未知、固定原请求及发送资格变化 | Trading原唯一接纳/真实预占、同原键查回，复核不取得Claim/Permit、不改量价/重发或猜释放。 |
| ST-50-T14 · V-18/19 / X-08/22 | GET/普通Java只读/打印/SSE刷新，读失败、原观察预算耗尽 | 写0、外部请求0、正式轮0，不修复/清未决/重置预算；最后可信显示不授新许可。 |
| ST-50-T15 · V-04/05/12/13 / X-01/03/11 | 门外准备机会/经济，最终适用头变化/集合变化，模拟旧后序 | 原实际全序、退出重取、门内不联网/大计算；模拟无真实账户/出口，原事实/检查点保护保持。 |

---

<a id="st-51"></a>
## ST-51 原轮未知恢复、最小可靠进度及迟到封闭

**P04正式用途补充：** BT原效果优先于checkpoint，不以S原轮已成推断T/P后序；SH旧实际F/栅栏和三许可按原真实范围恢复。旧写/原责任全部封闭并合法整体删除后，已删内部事实如实不可取及原封闭，不认定未成、不重跑。详见[原删除参与](CONTROL.md#strategy-simulation-delete)。

**resolveOriginalRound（evaluate及原合法后台核查内部） / readOutcome(RoundKey)** — 继承[原未知合同][recovery]、[ST-49提交结局](#commit-outcome)、[CONTROL封闭](CONTROL.md#round-closure)、[R07][r07]。原readOutcome只读可靠结局/限制；真正取得原排他、查证/封闭和可靠保护写由原合法后端执行/控制/恢复路径负责。逻辑内部名非新增公开服务/恢复按钮。不建完整EvaluationAttempt、普通PREPARED/ABORTED表、第二协调器或自动无限重试。

<a id="recovery-evidence"></a>
### 最小可靠恢复证据

复用[strategy_runtime][runtime]及实际状态、关键轮/候选/事件原证据；下列为逻辑内容，不强制新增DDL/固定JSON字段全集。

| 原字段/证据 | 作用与最小必要内容 |
| --- | --- |
| schedule/原RoundKey | 固定scope、symbol、scheduleRevision、scheduledAt（在原计划上），另核实际执行代次、控制/应用、固定输入及适用历史位置。原业务身份不随进程/重启/核查次数变化。 |
| trusted_progress | 最近仍需可靠证明的实际原轮身份及有证结局、原前/后可信状态/必要修订、实际处理阶段、真实原子提交及实际候选/关键证据引用（适用）。普通无候选轮仍须原进度与必要状态同事务，不能仅存lastScheduledAt或计数。 |
| pending_round | 只在真实未完阶段/未知或必要核查责任存在时保准确原键、可能结果、原必要前态/输入及实际执行代次/原操作、受影响范围、未完写/发布或模拟后序及所需引用。并非每轮预写PREPARED；未知不能被后轮覆盖。 |
| closed_boundary / realtime_fence | 已有证最终封闭的原计划点/连续可证封闭范围、适用scope/计划修订及真实前后执行/控制栅栏、实际无迟到路径依据；实时还核实际处理与可知边界。证明“旧路径不得再执行”，不保证区间每点成功。BT失败尝试的可靠封闭须与该历史点最终完成/封闭分开表达。 |
| revision / recovery_basis / 真实原前后态 | 运行头、控制/应用、状态修订及实际恢复资格，拒迟到写与无权发布；按原实际需要保前态证明/引用，不能仅用进程内锁或最大revision证明过去结果。 |
| 原关键轮、Candidate、事件与原owner责任 | 有Candidate轮实际完整原子集合及准确原键，关键事件实际自身依据；原订单/取消/经济/模拟未完引用各由原owner可靠维护。关键事件单独存在不一定证明整轮成功，须核真实原子对应；没有普通关键轮记录也不证明未执行。 |

最小设计采用每运行可信头及当前真实未决引用，已可靠关闭的普通旧轮可不保逐点完整永久回执。必须能在实际执行故障后识别真实可能影响的原键/范围，检查原可靠前后态、实际唯一效果和原封闭资格；不能因不预写每轮attempt而丧失原身份。正常在途纯计算用原scope排他/执行代次及原键绑定；真正写入/未决和必要阶段按原事务保存。若进程在提交未知与保存待核引用之间退出，冷启动不能假设pending_round为空就无未知：先隔离旧执行代次及可能范围，核准确原运行头、仍可能的原逻辑键/实际结果、持久事务效果及未完阶段；无法证明范围或原状态时保守限制相关运行，不补写虚构失败/成功记录。原必要真实未决引用可靠恢复后才允许覆盖/推进；若数据库不可用不能声称已持久保存保护。实际崩溃窗口、最小可靠字段与旧事务排他实现均D类，须用真实PG/执行者故障测试证明，不以本设计保证其已经可用。

<a id="closure-proof"></a>
### 可信进度、最终封闭与防迟到

| 证据条件 | 可证明 / 不可证明 |
| --- | --- |
| 准确原成功事务及其必要原子效果可证 | 原轮COMMITTED，状态及候选恰一次；普通完整详情可以不留。即使后来已失效也不改历史。 |
| 仅可信头为较新成功轮/更大编号 | 不单独证明任一旧轮成功、失败、无动作或未提交，不能依此释放旧未决。 |
| 原逻辑点/范围有证最终封闭、无更精确结局 | 旧路径不能再写/发布或启动；可报CLOSED_DETAIL_NOT_RETAINED，不构造逐点成功/失败。 |
| 原已证无效果且全部旧尝试迟到路径封闭 | 当前原尝试不能再提交。LIVE原错过点不补；BT在固定历史点尚未最终完成且原前态/固定输入可信时允许合法重新计算该点。 |
| 原结果、必要原子效果、受影响范围或封闭仍未证 | RESULT_UNKNOWN及实际限制；无可用新后轮/依赖动作许可，原待核不被覆盖。 |

封闭证据必须来自真实原操作及资源排他、实际旧事务结局和可靠栅栏；在原共同保护下阻止旧写者与发布者跨过原控制/执行代次、运行头revision及闭合边界。所有能够写必要状态、提交Candidate、推进实际历史检查点或向后序交付原轮新资格的路径都核相同原身份/前态/实际栅栏；内存线程结束、Future.cancel、心跳消失、调用超时、日志无记录、普通SELECT/404均不够。已可靠成功的原历史值可只读展示，禁止重复业务效果；旧通知即使迟到也只能是原可靠事实，实际资格另核，不从旧临时结果发布新状态或取得发送权。正常可信提交同原子集合更新必要栅栏；有证无效果的原封闭/核查也必须可靠，不能仅靠内存设置“已结束”后启动新轮。

连续范围压缩仅当每个被覆盖原计划点的未来执行路径已被同一可靠栅栏阻止、必要原结果/责任均已核清或仍有独立受保护引用、无未完原轮被越过时允许推进closed_boundary。范围可覆盖未开始的真实漏点，不需要逐点记录其历史结果；不得按最新scheduledAt机械覆盖未知范围。原scope/计划身份不变，旧执行代次永久失效；新代次只是当前合法执行保护，不能成为新的业务RoundKey。BT允许原历史点的已证无效果接续时，封闭的是旧执行者/尝试，不将该点提前并入最终封闭范围；新的合法执行者按原固定历史内容/原可信前态及实际新资格进入，不能换原业务参数、历史位置或绕成功防重。不同原固定内容冲突时不覆盖原结果；已可靠最终封闭的历史点绝不重算。P04核真实历史槽/检查点及未完后序，不能仅用Strategy原轮已提交推导模拟订单/经济全部完成。

<a id="recover-flow"></a>
### 原结果核查及用途接续

```text
reconcile(originalKey, actualAffectedScope):
    restrict actual dependent new work; keep original refs/possible effects
    obtain original exclusion and required resources in SYSTEM order
    if protection unavailable or old transaction unresolved:
        leave short gate, retain restriction; no long wait inside global gate
    under proven exclusion after old transaction ends:
        read exact original result and necessary atomic set in fresh READ COMMITTED
    if proven committed:
        preserve original success, reconcile only still-unfinished actual phases
        no recompute, no second state advance or candidate
    else if proven no-effect:
        reliably fence all late write/advance/publication paths
        if closure unproven: keep restricted
        else follow purpose-specific continuation
    else:
        keep unknown and original evidence; no dependent successor overwrite
```

取得原排他及等待旧事务结束遵原SYSTEM全序/公平短门；不可在持有后序锁时反取共同门，不持全程序门长时间等未知事务/网络。无法短时取得必要保护时退出、保持真实限制，按原有界后端核查机会再处理；最后在原必要保护下以新READ COMMITTED视图核原结果/原子集合及当前前态。旧读快照/锁前查无无效；原实际提交与封闭之间发生竞争须核原可靠先后，不能只靠先前读过“没有”。若已成功则按真实结局返回，不再申请新执行效果；若缺必要状态/原结果或发现冲突，不猜回滚/直接修补半个原子集合，按原重要异常、实际可能影响限制并保留证据。确证未生效是原实际事务无效果证明（适用原可靠前态、实际排他/结果与必要原子集合等），不是单个表查无；需另证全部原迟到路径封闭。核查及保护写本身未知同样按原责任待核，不用“清pending成功”代替证据。

| 用途/事件 | 合法接续 |
| --- | --- |
| LIVE正常未生效、原错过点 | 封闭原迟到路径后按ST-46下一合法固定计划点继续，不能补做错过点、挪用旧输入或重立计划。 |
| LIVE可靠成功但后续实际ACK/候选消费未知 | 原正式轮保持成功，按原候选/请求/订单或必要后序身份查实际责任；不能再推进H/指标/计划或产生同原候选。已到期候选不获新资格。 |
| REAL/Shadow全程序重启 | 原执行者旧资格封闭、原未接纳Candidate及原未完自动止损触发失去新执行资格，保已成事实/原必要状态/未清责任。逐运行本人合法恢复，原控制回执与实际封闭/恢复资格分别核。不补过去H/止损/Shadow成交，真实迟到Fill独立应用。 |
| BT原轮已证未生效，原尝试可靠封闭 | 原历史点尚未完成、原前态及固定合法输入/检查点可信时按同原RoundKey合法重算，不用新的业务身份、墙钟或最新源；实际新执行资格须可靠。 |
| BT原轮已成功、检查点落后/后序未完 | 不重复正式轮；核原真实候选/后续模拟订单观察、Fill/fee与经济应用等原责任，只接续有证未完阶段；原历史槽未知不提前释放。 |
| PAUSED/应用/恢复竞争 | 原控制先生效则旧路径不再提交；原轮先成功保实际历史。实际控制收紧与roundClosure分别显示，pause回执不证明原轮无未完；已START的应用及恢复须核真实NO_PENDING_PROVEN及自身全部准入。 |

不创建独立恢复平台或后台全量扫描普通历史。核查由原正式执行/控制/合法恢复和所属owner真实事件按原有界规则组织，实际已证无关路径继续；普通readOutcome/GET/SSE、打印缺口、页面重挂不触发恢复写、不增加查询/重试预算。独立账户/真实成交/经济、安全撤核或其他scope的合法操作不被无关原轮未知一概冻结，实际公共影响按真实范围限制。原Strategy轮未知并不证明任何原Trading请求未发送/取消或占用可释放；真实N1原Claim/Permit不因核查重获，P03/P04独立原事实及执行/模拟责任继续。

<a id="round-status"></a>
### readOutcome：证据优先、无伪造历史

readOutcome(RoundKey key)先核准确scope、固定symbol及原计划点/归属；原非法键返回原明确错误/拒绝语义，不泄露他scope。使用已有可靠原结果、当前未决及实际封闭证据，只读返回原状态/实际可证阶段、修订、reason及详情可用性。暂不可读时按真实未知/读取失败，不能将错误当未执行。状态及详情留存是不同维度：

| 状态 | 返回条件与限制 |
| --- | --- |
| COMMITTED | 有证准确原轮完整必要效果已可靠提交，即使普通详情未保留、候选已到期。仅返回实际保留且可证候选ID，若详情不可取明确标识，不能把未知IDs填空冒称原无候选。 |
| REJECTED | 原实际有证拒绝/未生效结局（适用原身份及依据）。用于后续新推进仍须独立可靠封闭，不能从该标签自动获得新资格；BT同键接续的失败尝试不作为整个历史点最终失败的永久结局。 |
| RESULT_UNKNOWN | 原写/实际结果、关键阶段或必要证据仍未证；不等于失败，普通读不执行核查或清保护。若已证正式轮成功而后序未知，明确区分原COMMITTED与后序未决，不能倒推轮失败。 |
| CLOSED_DETAIL_NOT_RETAINED | 只在实际原逻辑点已可靠最终封闭且保留证据不足以区分原精确历史结局时返回；不能宣称成功、拒绝、无动作或补算当时结果。 |

证据优先：已有准确可靠成功/拒绝结果时返回该已证结果，封闭不覆盖更精确结果；若有矛盾或必要完整性未证则实际受限核查。普通旧轮可只剩封闭证明而没有原完整正文，必要原实际状态/事件、候选轮及未决证据仍须保存。readOutcome不把UI打印缓存当权威；CLOSED_DETAIL_NOT_RETAINED不等于NO_PENDING_PROVEN（后者须核整个受影响运行实际未完责任及封闭），也不向用户表示旧轮必然成功。例：00轮已证成功、15点实际漏、30轮已证成功；若原15点可靠最终封闭且其精确历史结果不再保留，查询15只能按实际封闭/详情不足返回，绝不补一条成功HOLD记录。若仍保留明确未生效结局则如实返回，不强制永久逐点保留。

<a id="recovery-retention"></a>
### 数据生命周期与实际待验

复用runtime原可信头、必要状态/关键事件/关键轮和候选，以及实际owner保留的未完引用；原控制/应用/恢复授权回执沿strategy_operation，不将所有普通轮变成独立operation记录。未决、实际可能影响、原未完后序/原订单等必要证据不能因正常进度覆盖、普通缓存清理或REAL周期结束删除；安全结束按原真实闭包/遗留交接/摘要规则，原执行资格封闭，不重新认领旧资源。原固定Market引用在实际证据可靠保存或实际闭包且无依赖时释放，不恢复完整普通行情/判断历史。模拟异常终止原四条件保持（旧执行者/事务停止、全部推进路径封闭、完整已知/未知影响可靠保存、本人明确接受）；不借此绕真实槽/活动资格或原经济保护。实际结束/检查点见 [BT-18](../backtest/EXECUTION.md#bt-18)、[BT-20/21](../backtest/EXECUTION.md#bt-20)、[SH-13](../shadow/EXECUTION.md#sh-13)、[共同恢复及结束](../trading/SIMULATION.md#simulation-restart-and-end)；真实责任及清理见 [TR-22](../trading/LIFECYCLE.md#tr-22)、[TR-25](../trading/LEGACY.md#tr-25)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)；[HISTORY](HISTORY.md#retention-contract) 只读状态/关键历史及临时展示。

真正工程验收须通过真实后端evaluate及原六项能力，实际PG唯一性/状态原子集合、原排他/短门、COMMIT ACK丢失、原迟到执行者和冷启动窗口、原owner影响纵向链、实际时效/资源竞争、BT检查点及Shadow栅栏测试；不能以静态伪代码/纯布尔夹具证明数据库、真实交易及恢复能力。原D类风险保留，不以新平台掩盖未证恢复。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-51-T01 · V-04/19 / X-01/08 | 普通无动作/UNKNOWN合法成功，可信状态/进度及原提交ACK丢，未写完整关键轮 | 原准确成功可证才COMMITTED，详情未留存如实；原效果不重复，不凭普通查无猜失败。 |
| ST-51-T02 · V-04/05/19 / X-01/03/08 | Candidate完整轮各必要写点故障、COMMIT未知、原事件单独存在或证据冲突 | 核原真实原子集合，未证限制，不能猜成功/无效果或修半个事务；成功原轮不二次产生候选。 |
| ST-51-T03 · V-04/05 / X-01/03 | 原排他不可得、旧事务仍在、旧读快照/锁前查无/超时/404 | 保实际未决与限制；须原排他、旧事务结束、新RC及实际效果证明，不仅凭查无认未生效。 |
| ST-51-T04 · V-04/05/19 / X-01/03/08 | 确证无效果但原worker迟到可写/发布，原执行代次及控制栅栏生效竞态 | 全部迟到路径可靠封闭后才允许后序；不只Future.cancel/心跳或内存锁，封闭结果未知不放行。 |
| ST-51-T05 · V-04/19 / X-01/08 | 00/30成功，15漏点，最大轮号/closed_boundary及旧详细结果有/无 | 范围封闭不证明逐点成功；有原精确证据返回原状态，否则可证最终封闭才CLOSED_DETAIL_NOT_RETAINED，不伪HOLD。 |
| ST-51-T06 · V-04/05/19 / X-01/03/08 | 同原键并发、成功后重复调用、异实际固定内容、旧执行者试图换UUID或epoch | 成功原效果唯一，异内容不覆盖，原键不随代次/进程改；旧最终封闭不重算。 |
| ST-51-T07 · V-04/05/15 / X-01/03/18 | 进程崩溃在COMMIT未知至保存pending之间，pending空、runtime/必要前后态及旧作用域未证 | 冷启动先隔离旧资格并核实际可能原键/范围与可靠效果；空pending非无未知，必要范围不明保限制，不预设逐轮PREPARED。 |
| ST-51-T08 · V-04/05/19 / X-01/08 | 后轮尝试覆盖唯一pending、保护保存失败/ACK未知、数据库不可读 | 不覆盖唯一未决或声称可靠收紧，限制依赖新动作；独立已证事实继续，原核查保同身份。 |
| ST-51-T09 · V-04/09/15 / X-05/18 | 暂停/改绑/恢复与原轮先后、pause成功但旧轮仍未闭合、roundClosure未知 | 控制与真实封闭分开，先可靠成功保历史，收紧先行阻旧写；应用/恢复另核无未完轮，查询不清未决。 |
| ST-51-T10 · V-04/05/15 / X-01/03/18 | LIVE旧尝试无效果且封闭、原点跨窗口/漏点、原轮已成功晚ACK | 仅下一合法固定新点，不补旧轮或延旧候选，实际成功保原结局，不重做状态。 |
| ST-51-T11 · V-12/13/15 / X-11/22 | BT原尝试未生效/已封闭且前态可信、历史点未最终关闭；另原成功或已最终封闭 | 仅前者同原历史键依法重算，旧尝试栅栏与逻辑点最终封闭分开，成功不重复、不换历史条件或跳点。 |
| ST-51-T12 · V-12/13/15 / X-11/22 | BT原轮已成功但模拟建单/旧观察/经济或检查点落后未知，历史槽竞争 | 保原COMMITTED与后序未决区别，只续有证未完阶段，未证不重复撮合/经济或提前放公共槽。 |
| ST-51-T13 · V-05/09/15 / X-04/05/18 | REAL/Shadow全程序重启，原候选、未完止损触发、H、已接纳/可能发送责任 | 旧新执行资格封闭、逐运行本人恢复，不补轮/H/停机模拟成交或复活旧触发；已成事实/原责任独立处理。 |
| ST-51-T14 · V-04/05/07/18 / X-03/04 | 原Strategy结果未知、原Trading可能已发/取消未知、另scope独立路径/真实费用待交 | 不由轮未知推未发/释放/重领Claim，不影响有证无关路径；共享实际影响按真实依赖保护，P03纵向链待验。 |
| ST-51-T15 · V-04/19 / X-08/22 | readOutcome有准确成功/拒绝/仅封闭/未知，普通详情或candidateIds无证；错scope/读失败/反复刷新 | 四类真实结局、详情与阶段分开，未知不填空冒结果；只读不写恢复/补轮/续预算，后端隔离。 |
| ST-51-T16 · V-04/19 / X-08/22 | 普通可信头推进、真实未决引用、关键轮/原订单仍依赖、固定缓存释放、周期清理 | 最小可靠进度及必要引用，旧未决不可覆盖/删，安全封闭且无未清依赖，或必要证据已可靠保存且原临时引用无剩余依赖才释放，不建全量attempt历史。 |
| ST-51-T17 · V-12/13/15 / X-11/18/22 | 模拟异常结束四条件缺一/全具备、旧槽/执行者仍未知、REAL旧责任 | 原四条件共同核，只释放该用途准确资格，保影响/证据及永久封闭；不提前放槽、不解除真实账户责任。 |
| ST-51-T18 · V-04/05/19 / X-01/03/08 | 真正evaluate/查询/复核配合真实PG逐写故障、重复原键、旧执行者及冷启动、公共事实纵向链 | 真实可证原子集合及防重/实际封闭，无未证候选发布；保存真实输入、注入点、原owner结果及禁止计数，全部工程验收仍NOT_EXECUTED。 |

---

<a id="verification"></a>
## S07 整体收口、自检及保留责任

6/6功能ST-46～51完成，0新增HTTP。前两批59项验收行及原算法/伪代码保留；仅更新目录、完成状态和前批五处必要正文交叉引用。复用CONTROL/Market/Portfolio及S04～06原算法与实际状态，原六项后端Java、完整正式轮、必要原子集合及最小可靠恢复。C类细化查询有界覆盖及当时适用性、原本笔与当前事实复核、原运行头最小未决/可信进度/封闭依据、真实原结果与详情区别、冷启动可能范围及BT尝试/历史点区别；不增数据库表、服务、完整EvaluationAttempt、第二恢复平台、候选消费队列或真实出口。无新增A/B阻断，编制自检PASS_WITH_NOTES，非独立审核、Human整体正式验收或工程通过。

<a id="coverage-map"></a>
### 原正式轮详细验收映射

| 原RW01 verify-strategy-round 5条详细场景 | 本稿覆盖及后续责任 |
| --- | --- |
| 第1项 V-04/05 / X-01/03：2EXIT+BUY、轮初1000/后来500、精确集合/迟到 | ST-46-T04/T05、ST-47-T01～04/T13、ST-48-T01/T02/T11、ST-49-T01～04、ST-50-T08/T15、ST-51-T04/T10；完整旧后新及原子集合。 |
| 第2项 V-04/19 / X-01/08：普通轮、逐写失败、未知、并发/封闭 | ST-46-T07/T11、ST-47-T11/T14、ST-48-T09/T10、ST-49-T05/T06/T08～11/T16、ST-51-T01～12/T15/T16/T18；真实原键/原子效果及封闭、详情未留存。 |
| 第3项 V-04/19 / X-08/22：候选过期/未成单、多候选、H及关键证据 | ST-46-T04/T05、ST-47-T08/T14、ST-48-T03/T13、ST-49-T05～07/T13、ST-50-T02～06/T11/T12、ST-51-T01/T15/T16；完整关键轮与原状态、查询非许可。 |
| 第4项 V-18/19：局部缺证/独立卖出、错scope、普通读失败 | ST-46-T12、ST-47-T02/T11/T12/T16、ST-48-T04/T05/T07/T12/T15、ST-49-T14、ST-50-T01/T04/T07/T08/T14、ST-51-T14/T15；独立可信路径及查询写0。 |
| 第5项 V-04/05/19 / X-01/03/08：真实evaluate、2EXIT+BUY、逐写故障/并发 | ST-46-T01/T04/T07、ST-47-T01/T02/T13/T14、ST-48-T01/T09～12、ST-49-T01～03/T08～12/T15/T16、ST-50-T03/T13/T15、ST-51-T02～08/T11/T12/T18；真实工程验收待执行。 |

| 其他原合同及联合验收（不替代原完整场景） | S07适用覆盖及责任 |
| --- | --- |
| [APPLICATION][verify-application]、[CONTROL][verify-control] | 原各自固定依据、暂停与真实无未完轮、NO_CHANGE/改绑及原回执、方向及恢复。ST-46/47适用、ST-48-T07、ST-49-T04/T11、ST-50-T07/T12、ST-51-T04/T09/T13；原命令/状态主定义保持。 |
| [BUY](BUY.md#buy-flow)、[信号][verify-signals]/[机会][verify-opportunity] | ST-47、ST-48-T01/T02/T08～12、ST-49-T01/T05/T07/T08、ST-50-T09/T10/T13；原算法、真实事实与本笔、轮初资金及独立保护。 |
| [TAKE-PROFIT](TAKE-PROFIT.md#tracking-commit)、[止盈验收][verify-profit] | ST-48-T03/T04/T07/T10、ST-49-T05/T06/T08/T11、ST-50-T11、ST-51-T01/T06/T13；原H及必要状态/冻结、J04真实阶段/原回执、无空窗及原精确当前性；实际工程待验保持。 |
| [STOP-LOSS](STOP-LOSS.md#round-commit)、[止损验收][verify-stop] | ST-48-T03～07/T10、ST-49-T06/T08/T11/T12、ST-50-T11/T12、ST-51-T13/T14；固定S、H01/H02、真实接管与原责任，P03/P04实际取消/替换。 |
| Market、SYSTEM、原经济及模拟 | ST-46/47、ST-48-T14、ST-49-T02～04/T12～15、ST-50-T08/T15、ST-51-T07/T11～14/T17/T18；真实来源/影响/公开owner事务、固定时钟及模拟后序与历史槽。 |
| [历史及打印][verify-history] | ST-47-T14/T16、ST-48-T13/T15、ST-49-T13/T14、ST-50-T02/T14、ST-51-T05/T12/T15/T16；原R07真实关键历史、普通详情缺失、查询写0、BT无打印等边界已落实，ST-52～59 已编制并正式迁移，见 [HISTORY](HISTORY.md)。 |

原正式轮5条全部映射，其他联合场景仅S07适用部分；原69详细场景、52 NOTE、V/X、B/N不删减。

<a id="s07-closure"></a>
### 交叉收口及全部技术待验

| 合同 | 收口结果 |
| --- | --- |
| CONFIG / APPLICATION / R02/R04/R08 | 原不可变固定配置与各份额绑定/实际原版本、源删/无变化保护；必要前态复用及原状态写，不重做源配置或回写旧订单。 |
| CONTROL / R03 / S03 A-01 | 原固定计划、各用途真实时钟、同scope非重叠及LIVE漏点不补、BT完整历史，控制/恢复、真实原轮封闭及实际候选资格分别核。 |
| BUY / TAKE-PROFIT / STOP-LOSS / R05/R09 | 原算法、必要H/计划/trigger、先旧后新及轮初本金、实际同份额止损优先且不丢合法观察；复用原机会、实际经济、固定S及接管，候选不占用、原责任不重写。 |
| Market / R06/R10 | 同轮固定实际值、可知截止、价格/质量时效及用途分离，原待交影响与真实必要当前性、共享资源及独立运行保护，临时固定引用不丢必要证据。 |
| R07 / SYSTEM/DATABASE | 原完整对象和全部实际必要状态/关键事件/候选及可信进度同原子提交，普通不留完整副本，任一Candidate保完整轮；实际最小原轮未决/封闭/结果查询，真实并发/故障待验。 |
| P03/P04 / S08 | 实际owner经济/原事实/订单及发送、原真实事务/纵向链、模拟观察/检查点/历史槽与结束，S08完整历史/打印读接口主定义仍保持。 |

保Human已接受三项编制注意事项：①真实时间/调度、原候选期限、固定可知边界与迟到；②完整对象、局部UNKNOWN与整体缺证区分、必要状态及候选同原子提交，不为R07精简减计算；③最小可靠恢复、原运行头/未决/可信封闭不冒称历史全成功，跨owner影响及真实迟到封闭待验。原[R03][r03]、[R04][r04]、[R05][r05]、[R06][r06]、[R07][r07]、[R08][r08]、[R09][r09]、[R10][r10]及全部R01～R10适用技术待验、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06原注意事项、R07/R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化专项及[原工程待验][notes]完整保留。重点真实时间/锚/支持范围/容量/延迟、实际固定来源/公开事实/精确对象及原状态/精度、真实PG完整原子集合/锁序/实际线性化/原键并发/逐写故障/COMMIT未知/冷启动及旧执行者栅栏、原候选/本笔真实复核/唯一接纳/真实发送与取消、原待交影响闭包、BT历史槽/检查点及Shadow实际处理栅栏、真实R07资源及留存收益均待证。全部功能验收NOT_EXECUTED；静态规则/独立夹具不是实际Java、SQL、行情、真实经济/交易或模拟测试，不能用手拼DTO替代原持久Fill→Portfolio→Strategy→Trading纵向链。

原批次已收口并迁入正式目录；相关后续功能已完成，见 [HISTORY](HISTORY.md) 与 [Strategy README](README.md)。P03/P04、独立审核及Human验收另获授权，原工程待验保持。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [现行正式轮](#schedule-contract) · [Backtest](../backtest/EXECUTION.md#bt-16) · [Shadow](../shadow/EXECUTION.md#sh-08) · [共同模拟](../trading/SIMULATION.md#tr-17)

[evaluation-api]: EVALUATION.md#evaluation-api-contract
[runtime]: ../../03-DATABASE.md#table-strategy-runtime
[data]: ../../03-DATABASE.md#data-semantics
[system]: ../../02-SYSTEM.md#module-boundaries
[coordination]: ../../02-SYSTEM.md#coordination
[verify-round]: ../../04-DEVELOPMENT.md#verify-strategy-round
[notes]: ../../04-DEVELOPMENT.md#open-items
<!-- 原引用 [v3-strategy] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/STRATEGY.md#L136（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-bt] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/BACKTEST.md#L43（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-shadow] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/SHADOW.md#L18（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-sim] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md（仅追溯，非现行执行依赖） -->
[r03]: ../../01-INDEX.md#joint-control
[r04]: ../../01-INDEX.md#joint-components
[r05]: ../../01-INDEX.md#joint-stop-loss
[r06]: ../../01-INDEX.md#joint-market
[r07]: ../../01-INDEX.md#joint-history
[r08]: ../../01-INDEX.md#joint-source-config
[r09]: ../../01-INDEX.md#joint-profit
[r10]: ../../01-INDEX.md#joint-contract-navigation
[transactions]: ../../03-DATABASE.md#transactions
[recovery]: ../../02-SYSTEM.md#operation-recovery
[calc-state]: ../../03-DATABASE.md#table-strategy-calc-state
[share-state]: ../../03-DATABASE.md#table-strategy-share-state
[key-event]: ../../03-DATABASE.md#table-strategy-key-event
[key-round]: ../../03-DATABASE.md#table-strategy-key-round
[candidate-table]: ../../03-DATABASE.md#table-strategy-candidate
[verify-control]: ../../04-DEVELOPMENT.md#verify-strategy-control
[verify-signals]: ../../04-DEVELOPMENT.md#verify-strategy-signals
[verify-opportunity]: ../../04-DEVELOPMENT.md#verify-strategy-opportunity
[verify-profit]: ../../04-DEVELOPMENT.md#verify-strategy-profit
[verify-stop]: ../../04-DEVELOPMENT.md#verify-strategy-stop
[verify-application]: ../../04-DEVELOPMENT.md#verify-strategy-application
[verify-history]: ../../04-DEVELOPMENT.md#verify-strategy-history
