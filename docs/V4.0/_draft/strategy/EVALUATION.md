# Strategy / EVALUATION — 统一正式评估

> S07-1 部分临时编制稿 · ST-46～47完成，ST-48～51尚未编制；S07未整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；本批父基线 73cd037dd09561854d76818aa62b19338084f6d3；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按[WORKFLOW](../../06-WORKFLOW.md#checkpoint)及精简CHART标准，继承[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[Market目录](../market/README.md)。Human已认可S06整体收口、自检及远端同步，认可S07前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及三组安排；继承S03 A-01及R01～R10适用规则。无新增A/B决议，未开发、未独立审核或Human整体设计验收。

<a id="functions"></a>
## 功能目录

| 功能 | 调用入口 |
| --- | --- |
| [ST-46 正式评估调度](#st-46) | 原后端 StrategyEvaluationApi.evaluate(RoundTrigger) 的调度准入 |
| [ST-47 固定行情及经济事实](#st-47) | prepareRoundInput（evaluate内部，复用原owner公开能力） |

本批仅定义调度及固定实际输入。ST-48完整正式轮、ST-49原子提交由S07-2，ST-50 Candidate查询/复核、ST-51原轮未知恢复及整体收口由S07-3另获授权。不预建空章节或假链接。原[StrategyEvaluationApi六项能力][evaluation-api]保持，本批定义evaluate输入/准入及RoundInput，保后续原可靠结果、候选及恢复边界，不增HTTP、SSE、手工评估、动态调度或发单入口。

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

**StrategyEvaluationApi.evaluate(RoundTrigger trigger) → RoundOutcome** — 仅供后端合法编排；REAL由Strategy自有调度，Shadow/Backtest由各自owner按原时钟调用。统一正式轮的完整执行及提交留ST-48/49，候选/原未知留ST-50/51。浏览器、SSE、GET、打印、配置预览、行情回调、各指标均不得独立触发evaluate。原初始化、首次START、恢复及结束仍归原owner/CONTROL。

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

REAL首次锚不强制墙钟00/15/30/45秒相位，实际初始锚可自然错峰；不为错峰移动已成立计划或延后原合法首次资格隐藏漏点。START未知保原操作及限制，重复原成功回执不重取锚。实际首次START、初始化/任务确认事务P03/P04原owner承接，不新增本文件初始化方法。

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
3. BT按Backtest原编排、全程序唯一历史推进槽、固定数据集及可靠检查点逐步执行历史秒、计划点和后序。资源不足可靠边界等待/降速，墙钟慢不跳历史点；原历史轮确证未生效且旧尝试封闭才允许按原键/固定输入重算，已成功只续未完后序。旧历史执行者或责任未知不提前释放槽，不一概冻结无关实时。P04定实际时序、槽和检查点。
4. 原单轮执行资格与原RoundKey、执行代次及必要前态绑定。同运行不重叠包含尚未封闭的旧门外计算、可能提交及实际未清原轮路径。进程内串行/有界占位只是组织；原操作排他、运行头修订、实际原事务及封闭为权威。成功原键返回可证原结果不重算；旧已封闭键不复活（BT原历史重算是已证未生效且封旧尝试后的合法接续，不是重做成功键）；未知先核原身份。
5. LIVE Candidate最迟scheduledAt+I之前有效，相等即到期；不从实际开始/完成时间重新计I，漏点不延长。长计算跨窗口或必要控制/输入/前态资格失效时，不能以过期计算取得新提交/发布资格或移用到新点。最终资格核真实短门及实际可信时间，过期/迟到按原合同封闭；原轮若实际在合法边界可靠成立，后来ACK晚到或候选自然过期不倒推原成功失败、不改历史。不能确定实际先后则待核，ST-49/51主定义。
6. 共享轻量调度按真实容量执行；各scope独立资格，可并行不同scope门外计算而不重叠本scope。有界工作容量、合并过期唤醒，不为未来每点建任务，不积累实时补轮队列。不故意跳BT点或已准入必要计算、缩历史/降精度/删证据换性能；实际实时漏点/资源限制如实表达影响，不造逐点成功/失败历史。实时必要行情、正式保存、真实事实、控制/恢复及风险优先，普通历史/展示用剩余容量。

例：A=12:00:00、I=15s，00轮持续至16秒且未可靠封闭，15点不能重叠启动。00轮未通过最终合法资格不能补提交为成功；先核原结局并封闭；15点因前轮占用已经错过，不在16秒补做，若资格均成立可在30点继续，不回放旧漏点。原00轮若实际合法可靠成立，候选仍在15点到期，不因晚ACK延长。BT同历史计划即使机器执行用16秒，仍须完整处理原历史点/秒及后续阶段。

<a id="schedule-protection"></a>
### 控制、恢复及必要数据

复用[strategy_runtime][runtime]原schedule_anchor/interval/revision、execution_epoch、control_generation、application_revision、trusted_progress、closed_boundary、pending_round、realtime_fence、recovery_basis及revision。不新建每点job、永久attempt或独立定时器权威；不要求普通PREPARED行不等于只靠内存mutex承担恢复。原必要进度及实际未决责任必须可靠一致，何时保存原待核、封旧执行者及安全覆盖可信头留ST-49/51，不提前规定第二写入阶段。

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
| Portfolio RoundEconomicBasis | 原DecisionDemand对应真实完整对象、经济/容量/资金/事实及影响修订、余量、原B/C/Q/q/W（实际需要）、费用情景、实际原责任/占用/锁、原机会事实/ownKey及必要公开依据；各分量覆盖独立，实际字段由P03/P04定版。 |
| roundInitialCapital | 固定时已核清的运行可周转本金及实际分类/来源/占用/修订，不是Account free、预计回款、留存盈利、虚拟公共余额或后来资金头；缺证不填0。 |
| previousState / dependencies | 可信指标StateKey/完成/种子/格式/修订、各share绑定/H/计划/trigger、原待交/执行/控制修订及各实际依赖值/用途/证据/当前性条件；不复制无关完整历史。 |
| availability / reasons | 实际各对象及依赖缺证、受限、非法身份/完整性原因；部分可用不报全就绪。原完整对象或基本身份未证时不返回可供伪完整计算的RoundInput。 |

预备可计算仅表示原轮结构/完整对象可信且已固定实际值及缺证范围，不代表每项AVAILABLE、可靠正式轮或交易许可。实际依据不只留hash、最新缓存key或可变引用。

<a id="economic-frontier"></a>
### 原合法前序及经济事实截面

1. 实际准入/固定输入前，原owner处理已发生且合法需先处理的事实及经济。REAL消费可靠发布实际订单/Fill/fee/原来源及经济应用，不把未核验外部响应当事实。Shadow/BT先合法旧订单观察及已成经济，再固定正式轮；逐秒观察非额外轮。具体Trading/Portfolio/Account真实写及模拟观察/建单/检查点归P03/P04，Strategy不反向查私表或要求全账户网络取数完成才允许无关独立路径。
2. 通过原`PortfolioDecisionInput.readRoundBasis(scope,DecisionDemand)`读取。以有证旧share集合/归属、当前绑定及实际需求组织必要字段；可先读原对象/事实头，再据配置收集必要经济/行情依赖。若分次有界读取，须同一可证一致经济/对象截面，核原修订/覆盖/影响头，原截面无法取得则按实际缺证或终止该次准备，不拼最新分页和旧头。此为既有能力的逻辑组织，不增第二读取服务/永久快照表。
3. 轮初本金在该实际固定经济边界确定，快照前已可靠应用且完成原分类/资金保护的回款按原规则可用；固定后回款不增加本轮买资格。真实后到Fill/费/资金照实归owner并使相关旧依赖待复核，不冻结事实至下轮、不回写轮初本金、不借未来回款。
4. [SYSTEM可靠交接][coordination]：Account T-PAGE、Trading T-MERGE、Portfolio T-ECON实际待交影响按原公开入口发布。实际未清影响使依赖旧正常投影失效；准确修订已证全部应用不因运输ACK在途一概冻结，旧ACK不清新pending，完成一根不证明其余均清。真实公共BNB、账户及跨运行影响按实际范围；无证缩范围时保守限制相关依赖，有证无关路径继续。不自行同步订单/事实账本或用读失败代覆盖证明。
5. 各share经济、H兼容、止损计划/trigger、原旧责任按实际固定basis；S04～06原预测P、费用情景、精确价格求解、机会事实、接管条件分别复用。实际需要调用原quoteExit/solvePrice门外纯计算，不为关闭机会/止损强取独有字段，但共同保护及原旧责任需求保持。完整收费/模型外费、W与logicalBuy VWAP、原B/容量/真实替换可行性继续P03待验。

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

RoundInput固定后不变；新头只用于判断旧依据实际适用性，不回填旧观察。门外准备及纯计算后由ST-49统一最终短事务核原scope、计划/时效、精确对象、绑定、前态、实际经济/事实/影响、Market必要依赖及保护。沿[MK-22](../market/PRICE.md#price-interlock) readHead与Portfolio.verifyCurrent等既有能力，按[SYSTEM全序][coordination]仅核预备头及必要资源，门内不联网、文件I/O、历史分页或大计算/求解；集合变化退出重取。REAL用原共同门，模拟自身scope顺序不取REAL门。不以最大revision、时间、hash或全局READY代证明。

| 实际变化 | 边界 |
| --- | --- |
| 有证无关行情/依赖 | 不扩大限制，仍核原完整性及必要依赖，不因每条行情更新全轮失败。 |
| 普通合法新价 | 原观察仍真实；按实际用途、适用头、时效及影响核是否可继续，不能无条件接受过期或以新价改原结果。 |
| 实际质量/覆盖/历史更正或待交变化 | 受影响依赖先限制，当前可信前态/完整性或资格未证不提交旧next/候选；保原历史，新输入只供合法后序。 |
| 局部明确缺证 | 原完整对象及共同前提可信时，固定真实缺证及范围；ST-48仍须生成全应评估对象的真实Decision及适用必要状态，独立可证路径继续，不把未计算冒充已执行UNKNOWN。 |
| 原整体身份/对象/原子性/必要资源未证 | 不发布伪完整输入/成功轮或部分候选；保原身份/限制/恢复依据，核原封闭。 |

原计算及结果仍需的Market固定引用保留。有Candidate的完整轮保存实际共用输入一份多引用及各真实对象依据；普通轮保必要完成态、H/计划/触发、关键事件及进度所需证据，不保存完整普通输入副本。必要实际值/来源/质量/版本/前态不能只留hash或可丢缓存。证据可靠保存或原路径可靠封闭、已证无未清依赖后，原owner才releaseFixed相应引用（重复安全）；准备失败、超时、关页或提交未知不提前销毁唯一证据，不释放他消费者或业务已保存值，不建永久freeze/ACK账本。持续需求释放与固定引用释放分别沿SOURCE。ST-48～51主定义正式执行/提交/恢复/复核；S08真实历史及打印，本节无新HTTP或读时计算。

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

<a id="verification"></a>
## S07-1 批次自检及未完成范围

ST-46/47完成，0新增HTTP。复用原StrategyEvaluationApi、CONTROL固定计划、Market公开能力、Portfolio原经济接口及S04～06状态/输入，不增加服务、表、每点任务或第二状态权威。C类细化：REAL首次有证START业务锚、当前合法窗口及有界共享调度、原RoundKey与时间分离、经济及对象一致截面、RoundInput及实际依赖/固定引用组织。原固定计划、实时不补、BT完整历史、S03三项NOTE及[R07][r07]必要原子集合保持。无新增A/B阻断，S07未整体收口，未编制ST-48～51完整执行、事务、候选查询及未知恢复。

| 原RW01 verify-strategy-round 5条详细场景 | 本批实际适用覆盖及后续责任 |
| --- | --- |
| 第1项 V-04/05 / X-01/03：2EXIT+BUY、轮初1000/后来500、精确集合/迟到 | ST-46-T04/T05、ST-47-T01～04/T13；ST-48/49完整旧后新及原子集合。 |
| 第2项 V-04/19 / X-01/08：普通轮、逐写失败、未知、并发/封闭 | ST-46-T07/T11、ST-47-T11/T14；本批准入/证据边界，ST-49/51实际原子写/新RC/封闭。 |
| 第3项 V-04/19 / X-08/22：候选过期/未成单、多候选、H及关键证据 | ST-46-T04/T05、ST-47-T08/T14；ST-49/50完整关键轮/候选复核，S08只读历史。 |
| 第4项 V-18/19：局部缺证/独立卖出、错scope、普通读失败 | ST-46-T12、ST-47-T02/T11/T12/T16；ST-48全对象Decision、ST-50/S08读取。 |
| 第5项 V-04/05/19 / X-01/03/08：真实evaluate、2EXIT+BUY、逐写故障/并发 | ST-46-T01/T04/T07、ST-47-T01/T02/T13/T14；ST-48～51实际入口/事务/恢复联合验收，非本批工程通过。 |

[原正式轮验收][verify-round]5条已映射本批适用部分，原S03固定计划/控制、Market MK-16/PRICE/SOURCE、BUY/止盈/止损各自验收不删，S07-2/3完成联合映射。保Human接受三项编制注意事项：①真实时间/调度、原候选期限、固定可知边界与迟到；②完整对象、局部UNKNOWN与整体缺证区分、必要状态及候选同原子提交，不为R07减计算；③最小可靠恢复、原运行头/未决/可信封闭不冒称历史全成功，跨owner影响及迟到封闭待验。原[R03][r03]、[R04][r04]、[R05][r05]、[R06][r06]、[R07][r07]、[R08][r08]、[R09][r09]、[R10][r10]及全部R01～R10适用技术待验、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06原注意事项、R07/R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化专项及[原工程待验][notes]完整保留。实际时钟/锚/interval支持、资源及非重叠、真实LIVE接纳/固定历史/覆盖、经济影响/必要对象全集、精度/复用、PG原子性/原键/执行者封闭、BT检查点/Shadow栅栏、真实候选到接纳/发送/模拟链均待证。静态夹具及手拼DTO非真实工程测试，所有验收NOT_EXECUTED。

下一批仅获明确授权后编制ST-48～49及原子提交，保ST-50/51所需原身份/回执/恢复边界；不自动启动S07-2、S08、Codex、正式迁移、P03/P04或代码开发，不回写其他文件。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [固定V3 Strategy][v3-strategy] · [Backtest][v3-bt] · [Shadow][v3-shadow] · [共同模拟][v3-sim]

[evaluation-api]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#java-strategy-round
[runtime]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-runtime
[data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#data-semantics
[system]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#module-boundaries
[coordination]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#coordination
[verify-round]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items
[v3-strategy]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L136
[v3-bt]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md#L43
[v3-shadow]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md#L18
[v3-sim]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md
[r03]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r03
[r04]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r04
[r05]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r05
[r06]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r06
[r07]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r07
[r08]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r08
[r09]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r09
[r10]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10
