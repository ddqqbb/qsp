# Strategy / CONTROL — 运行控制、可信状态与恢复

> P03-MIG-5 正式定向合入：本文件原P02验收及独立审核结论仅适用于原批准基线；本次P03变化按[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)记录，P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`。原P02批次题注及当时审核/验收说明为历史记录。全部工程NOT_EXECUTED。 P04适用合同及增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P01～P03批准基线保持。

> P02 正式迁移稿（S03 收口） · ST-18～24；编制自检不等于独立审核或 Human 整体验收，未开发。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；本批父基线 4cc69dafd139034c366316eb658d634c827251a1；固定批准 V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。继承 [WORKFLOW](../../06-WORKFLOW.md#checkpoint)、[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md) 及已确认 R01～R10。A-01 方案 A 已由 Human 正式确认，三项非阻断 NOTE 已接受；不新增 R11。本稿为正式目录唯一控制定义，待独立审核及Human验收。

<a id="functions"></a>
## 功能目录

API 前缀：`/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`。

| 功能 | Method / 路径 |
| --- | --- |
| [ST-18 查询当前运行状态](#st-18) | GET `/state` |
| [ST-19 查询原份额策略状态](#st-19) | GET `/shares/{shareId}/state` |
| [ST-20 暂停运行](#st-20) | POST `/control/pause` |
| [ST-21 恢复预览](#st-21) | POST `/control/resume-preview` |
| [ST-22 确认恢复](#st-22) | POST `/control/resume` |
| [ST-23 修改买卖双开关](#st-23) | POST `/control/directions` |
| [ST-24 查询原运行操作结果](#st-24) | GET `/operations/{operationId}` |

7 个 HTTP 入口。合并原 GET /control 到 ST-18；应用及控制回执共用 ST-24，不新增 /control/operations、/application/operations。ST-18/19 可查询准确保留的 REAL、SHADOW、BACKTEST 运行；控制写只适用 REAL/SHADOW，首次 START、结束及其他运行参数、Backtest 取消不由这些入口替代。S08 负责历史及通知接口，S07 负责正式轮和 Candidate 的完整算法与提交。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 身份 | RunScope={purpose,businessRunId}；symbol 独立核实际归属，不能将请求路径、当前活动周期、sourceStrategyId、裸 shareId 当作权威。所有实际操作、份额、固定内容和原回执均按准确原 scope/symbol。历史运行不得改指新周期。 |
| 安全、类型 | 复用 [CONFIG](CONFIG.md#common)、[SYSTEM HTTP][http]。Id/Revision/Cursor 不透明字符串，TimeUs、Decimal、IntegerText 无损文本，Reason、Page、OperationView、错误体共用。有效同源本人会话；GET/HEAD/SSE 只读，正常同源缺 Origin 可接受，POST 含预览必须精确 Host/Origin、JSON、CSRF。400 形状错误，401/403 安全或归属拒绝，404 原对象实际不可取，409 原键/修订/预览冲突，422 明确不合格参数或业务前提，429/503 实际资源/存储受限；未知沿 202 OperationView，不把传输失败当拒绝。 |
| 权威 | Strategy 唯一自动控制及必要计算状态；生命周期、START、结束由所属运行 owner；Portfolio 为实际份额、资金、容量、风险与经济权威，Trading 为订单/Fill/交付/发送权威，Market 为行情与价格证据权威。依 [SYSTEM 模块边界][boundaries]、[APPLICATION](APPLICATION.md#common) 的允许方向与公开事务参与；不读其他 owner 私表，不让 Portfolio 后端反向依赖 Strategy。 |
| 隔离 | REAL 与 Shadow 共用控制语义，不共用状态/资金/订单；模拟无真实账户、Claim/Permit/发送 H 或 REAL 门。Backtest 固定条件无运行中双开关。共享客观限制按真实依赖传播，不设全局用户运行/暂停、全局方向开关或批量结束。 |
| 读取 | GET 不创建需求、外部获取、即时私有核对、业务写、修复、计算正式轮或恢复许可。每资源一个 GET 在途，刷新、探测、SSE 补读共用预算及退避；失败留最后可信视图与实际时点、标当前未核；原操作观察另有有限预算。无证字段显式原因，不填 false/0/空集合冒充已知。 |
| 资源 | 门外解析、准备真实公开依据及有界读取；REAL 相关短操作按 [SYSTEM 全序][coordination]，模拟按本 scope 等价本地保护；不得持后序锁反取前序资源。无网络、等待用户、分页、大计算或长等待在共同短门内。 |
| 数据 | [DATABASE][runtime] 与 [事务][transactions] 为现有数据主定义。复用 strategy_runtime、strategy_share_state、strategy_operation、strategy_key_event 及原必要轮/Candidate 依据，不新增控制表、回执表、恢复平台或普通全量轮历史。 |

所有验收 `NOT_EXECUTED`，下述字段、签名及处理为设计合同；真实 PostgreSQL、Java、来源、故障、前端和性能未验证。

<a id="control-semantics"></a>
### 共同运行语义

| 主控制 | 买入 | 卖出 | 新正式观察 | 新自动建议（其他适用条件均通过） |
| --- | --- | --- | --- | --- |
| RUNNING | 开 | 开 | 继续 | 买/卖 |
| RUNNING | 关 | 开 | 继续 | 卖 |
| RUNNING | 开 | 关 | 继续 | 买 |
| RUNNING | 关 | 关 | 继续 | 无 |
| PAUSED | 任意 | 任意 | 停止 | 无 |

以上仍受独立生命周期、恢复门、实际依据和客观限制；RUNNING 不是许可。待 START 不产生正式轮，新 REAL/SHADOW 初始化方向默认 true/true，首次 START 另由 owner 完成。改变开关不自动启动/恢复、不改策略或资金；暂停、恢复、切版和普通重启保持开关。取消 STOP/ONLY_NEW 专属撤单，不新增批撤。已知原订单、成交、费项、经济应用、NAV 合法观察及必要核对独立进行；暂停不授予或取消人工卖出、单张人工撤单、确证原保护失效安全撤核的独立资格，客观禁写始终适用。关闭页面/会话退出仅影响前端；正常后端退出保原周期和责任，不自动撤、平仓或结束。

### 控制与 H、止损及快照

| 事件 | 追踪状态 | 止损/候选 |
| --- | --- | --- |
| RUNNING 关买、关卖或双关 | 合格 TRAILING 继续正式观察、激活、推进 H；独立冻结仍适用 | 关闭方向无新 Candidate；关买不单独失效有效止损触发；关卖失效未完自动止损触发，不在关闭期间登记可执行触发 |
| 主暂停 | 停新正式观察和新行情 H；保可信 H/激活/依据 | 封旧资格，失效未完自动止损触发 |
| 重新开启/恢复 | 不补缺口；新合法 P 可抬 H 或按原合法阈值退出 | 只以新合法正式判断产生候选/新触发；旧触发及失效候选不复活 |
| 独立人工锁、原自动卖 T-ACCEPT 占用、经济/输入不兼容 | 原实际冻结原因并存，解除须全部相关原因消失且兼容可证 | 人工锁失效原未完触发；原卖单占用下止损接管独立核，不借此推进冻结 H |
| 切实际卖出绑定 | 仅实际选中合格份额按 [APPLICATION](APPLICATION.md#tracking-switch) 处理兼容或新阶段 | 原触发失效，原已生效订单不变 |
| 全程序重启 | 保可信 H、实际控制及固定计划；新自动判断待本人逐运行恢复 | 旧未接纳候选及未完自动触发失去新资格；原请求按原身份核 |
| 周期结束 | 可靠封闭旧 H 推进 | 由 owner 处理原终止与清理、遗留责任 |

H 为 USDT 完整经济净利润峰值，不是百分比、K 线 high 或发送 H/H_nav；普通控制不得重置/缩放 H，经济兼容证明及关键冻结依据仍按 [原追踪合同][profit]，S05 展开。FIXED 不造 H，R09 单 T 保持；止损固定 S 不因普通 BNB 估值变化重算，R05 有效触发可跨轮保留但不是 Candidate/预占/发送许可，普通候选过期不单独消灭有效触发。关卖/暂停仅失效未完成自动触发的**新执行资格**，已有撤核、接纳、发送或订单责任不能删除，沿 [原止损合同][stop]、P03 原身份收尾；恢复后重新判断，不套旧触发重新发送。独立经济安全撤核不借控制获得资格。S06 展开实际计划、接管和失效条件。

已 START 的应用必须先明确 PAUSED 且可靠封旧正式轮、当前无未完轮；双关、短暂无轮、恢复待核均不是暂停。复用 [S02 应用准入](APPLICATION.md#application-eligibility)、[S02 A-01](APPLICATION.md#a01-application-effect)：同源同完整配置及格式/版本无实际改绑 NO_CHANGE 不推进代次、不重建 H/指标/止损；仅合格实际改绑复用原快照。控制本身不改应用/绑定修订、原 buySnapshotId 或已固定订单。

<a id="evaluation-plan"></a>
### 正式评估计划（S03 A-01）

<a id="a01-evaluation-interval"></a>
**HUMAN_CONFIRMED / 方案 A**（S03 A-01，非 S02 A-01、非 R10-A01）。Human 已确认本决议及联合核查 PASS_WITH_NOTES、接受三项 NOTE。保默认15秒可配置的完整统一正式轮。评估间隔归原运行固定计划，不进入 StrategyConfig/应用快照身份，不是普通展示刷新或 15m 框架设置。原 R03/R07/R10 及 [Shadow/CYCLE sh-03](../shadow/CYCLE.md#sh-03)、[Strategy/EVALUATION schedule-anchor](EVALUATION.md#schedule-anchor)、[Backtest固定计划](../backtest/TASK.md#fixed-task) 的固定计划继续有效。

| 用途 | 配置入口、固定时点及生效 |
| --- | --- |
| REAL | 每次准确周期初始化前明确配置，默认15s；原初始化可靠成功时固定本周期实际 interval 及必要计划身份。待启动亦不提供改间隔；首次 START 另核原固定条件并建立实际合法调度边界。只有新周期可另选；不借结束旧周期绕资金/遗留责任。 |
| Shadow | 原模拟周期初始化固定评估计划，默认15s 可配置，anchor/interval 不得周期内修改；待启动若需改变原固定参数沿原结束重建；P04 承接。 |
| Backtest | 任务配置/确认时固定公共实际评估 anchor/interval，默认15s 可配置；各独立子运行复用准确固定条件，按原历史位置与检查点推进；不在领取、重试、恢复时改；新任务可另选；P04 承接。 |

实际计划每运行独立，普通暂停、恢复、方向、应用、重启及普通配置重载不改变已固定 interval，不重置原经济、H 或机会。默认仅在新初始化配置取值，不在已存在计划缺失时填15s。不得通过运行中设置 API、直接编辑普通配置、伪造 scheduleRevision、换 roundKey 或改 wall clock 取得新计划/重做旧轮。原合法固定计划可一份多引用（BT 公共条件），Strategy 不建第二权威。已确认 A-01 的正式落点为 Strategy 控制/评估、SYSTEM、DATABASE、DEVELOPMENT 和 P03/P04 运行初始化/任务 owner，现行 [Strategy/EVALUATION schedule-contract](EVALUATION.md#schedule-contract)、[Trading/LIFECYCLE tr-19](../trading/LIFECYCLE.md#tr-19)、[Backtest/TASK fixed-task](../backtest/TASK.md#fixed-task)、[Shadow/CYCLE sh-03](../shadow/CYCLE.md#sh-03) 已统一适用共同合同，保原P01已验收范围、原决议及全部技术待验。

| ScheduleView 字段 | 规则 |
| --- | --- |
| intervalUs | IntegerText，准确正时长，默认 "15000000" 仅新初始化；秒转微秒须精确，拒零、负、溢出和实际不支持值，不能截断或默改。 |
| anchorAt? | TimeUs，原实际调度锚；待启动如原实际锚尚未成立明确 UNESTABLISHED，不用读时刻或零冒充。Shadow/BT 原已固定锚保持原值。 |
| scheduleRevision? | Revision，原计划身份/当前修订；未建立按真实状态。非用来热调间隔。 |
| state / reasons | FIXED / UNESTABLISHED / UNKNOWN（UNESTABLISHED 只用于原允许尚未建立实际锚等阶段；interval 已固定仍可读）；缺证限制实际依赖，不能声称计划已就绪。 |

数据复用 [strategy_runtime][runtime] 的 schedule_anchor、schedule_interval、schedule_revision；初始化/任务确认原 owner 通过公开能力同其可靠业务事务固定相应计划、初始控制及原回执，不新增控制初始化 HTTP；不为默认值或每个调度点建表。未证原计划/锚不能首次启动新轮；运行中损坏按真实恢复合同，不自建新 anchor 补跑。具体 REAL 首次合法锚和计划触发编排见 [Strategy/CONTROL real-first-start-anchor](#real-first-start-anchor)、[Strategy/EVALUATION schedule-anchor](EVALUATION.md#schedule-anchor)、[Strategy/EVALUATION schedule-dispatch](EVALUATION.md#schedule-dispatch)；可在初始合法计划建立时使用统一轻量调度器、稳定错峰，不为币种设独立线程池、不强制墙钟 00/15/30/45 相位，不为错峰移动已固定计划。错峰为 C 类技术方向，不是新的产品授权或已证性能。

正式计划的稳定逻辑键为 (scope,scheduleRevision,scheduledAt)，另核 symbol、executionEpoch、controlGeneration、前态及实际调度/可知边界；同运行不重叠。同轮买入、FIXED、TRAILING/H、止损按统一固定输入及顺序；REAL/Shadow 候选最迟在下一计划点前有效，实际错过或延迟不延长旧候选，暂停、方向/应用/事实/保护可提前失效。Backtest 按历史钟，不套墙钟 TTL。恢复只继续当前合法计划的新点，不补停机、暂停、缺输入期间旧正式轮、H 或止损。具体迟到、漏轮及原子提交由 [原评估合同][evaluation]、S07 定义，真实秒/事件、成交、经济和客观保护不等待15s。15m 策略、默认5s普通展示、按行情驱动的图表通知和必要1s模拟观察各自独立，不额外触发正式轮；不引入事件驱动策略轮、自适应频率或独立止盈止损线程。Market 固定输入复用 [MK-16](../market/INPUT.md#freeze)，禁止轮间用未来/晚到内容伪造当时观察。

---

<a id="st-18"></a>
## ST-18 查询当前运行状态

**P04正式用途补充：** BT原readBasis/真实状态无snapshot/开关，原未初始化不造行；Shadow FULL按真实P CONTROL_PAGE、SUMMARY仅LIFECYCLE不扫成员，历史与原实际资格分开，详见[真实模拟页](HISTORY.md#simulation-history-query)及本文件窄生命周期组。

**GET `/state`** — Portfolio/Shadow 页面、Backtest 结果及实际保留的历史运行读取 Strategy 可信头与有界份额摘要，合并原 /control；普通状态与控制共用主定义，不创建新许可。

### 请求 / 响应

| 参数 | 类型 / 必填 |
| --- | --- |
| symbol / purpose / businessRunId | 路径必有；精确归属，purpose=REAL/SHADOW/BACKTEST |
| cursor?, limit? | 份额分页，不透明 cursor、共同默认/上限100（工程初值）；绑定原 scope、真实稳定排序、适用读取修订；失效409重读 |
| view? | 默认FULL，原完整响应及分页保持；CONTROL_SUMMARY仅准确REAL或SHADOW scope/symbol及有效本人会话、原归属可证，不接cursor/limit/shareId；BACKTEST保持原用途，不开放控制摘要。 |

<a id="control-view"></a>
**ControlView**（REAL/SHADOW；供 [ST-11](APPLICATION.md#st-11) 同名对象及控制回执复用）：

| 字段 | 类型与语义 |
| --- | --- |
| scope,symbol | RunScope,String；真实身份 |
| lifecycle | 所属 owner 实际生命周期投影，保原语义：初始化、待启动、已启动/结束中/结束等；受限/恢复不是第二生命周期；无法可靠取得不猜填 |
| mainControl | RUNNING/PAUSED；与 lifecycle 分离，缺证不可从页面或请求推断 |
| buyEnabled,sellEnabled | Boolean；实际方向，缺证不显示已知 false/true |
| controlGeneration,applicationRevision,executionEpoch,revision | Revision/Id；实际控制、应用、执行及可信头；不同维度不能互代 |
| recoveryRequired | Boolean；原恢复门；未知不能填 false |
| restrictions | Reason[]；适用原因及实际依赖范围，已证无原因才空；缺证显式标识 |

沿 S02 既有字段语义，完整可信投影保原类型；实际缺值或不可取得按共同错误/带原因的部分视图，不将未知编码为合法枚举或授权。BT 不构造 ControlView 的 RUNNING/PAUSED 或方向字段。

| StrategyStateView 字段 | 含义 |
| --- | --- |
| scope,symbol,control? | REAL/SHADOW 可证 ControlView；BT 无用户自动控制，显示原任务/子运行生命周期及进度 |
| lifecycle?,currentSnapshotId?,fixedConfigRef?,applicationState | 实际 owner 生命周期、REAL/SHADOW 当前快照或 BT 固定引用互斥；PRESENT/ABSENT/UNKNOWN，ABSENT 只在合法可证时使用 |
| schedule | [ScheduleView](#evaluation-plan)，当前可靠计划及可证缺口 |
| progress | {lastProvenBoundary?,phase?,revision?,roundClosure,readAt,reasons[]}；roundClosure=NO_PENDING_PROVEN/PENDING/UNKNOWN，实际可信闭合不等于所有历史轮均成功；原未决身份/阶段按可安全读取范围返回 |
| restrictions[],shares,streamCursor?,readAt | 实际适用限制，Page<ShareStateView>（缺证有原因、不用空页冒充无持仓），原通知游标和权威读取时间 |

control 中 revision 为读到的实际运行头，不必因普通轮导致页面将控制代次混同为任意头修订。不同 owner 读取可能不同时，保各自修订/实际时点及限制，不能据此确认跨 owner 当前性。事件游标按 [ST-59事件接缝](HISTORY.md#stream-seam)，丢通知后重取实际 owner；未取得合法游标不伪造连续。

### 处理与数据

1. 核准入、准确原运行，读取原 [strategy_runtime][runtime]，通过原公开生命周期投影及已保存恢复依据校验实际归属；不访问运行 owner 私表或即时核对账户。历史可证读与命令资格分离；结束、待核及实际清理如实返回。
2. FULL：REAL经[PortfolioRealLifecycleApi.readRealCycleBasis](../portfolio/QUERY.md#real-control-display)实际displaySelection=PAGE，取得同一实际短RR的周期身份及P真实shareId/logicalBuyId/成员修订、覆盖及缺证，S按scope批读自己实际strategy_share_state；不以PF-47浏览器GET、PF-33正式经济或PF-34应用集合冒充分页，不逐行反查、无外部取证。模拟沿P04原合法公开成员投影，不回落REAL。P/S可证同库截面则同读，否则各自时点/修订/缺证分开，不能拼成交易/控制资格。S原游标保持稳定位置并包含/可证映射P原位置，内部P展示游标不与PF-47浏览器游标互用；P不可用不以S行数/假空页代P权威。CONTROL_SUMMARY不请求份额。
3. FULL投影计划、当前指针、控制、未完轮及限制；CONTROL_SUMMARY只投影下述实际摘要字段。原轮封闭证据不足时显示 UNKNOWN/PENDING，不以线程空闲、最大轮号、最后打印、最后评估时间证明已封闭。显示原可信状态及当前性，必要取不到 503 或部分可证响应附原因。
4. 页面只读展示各自运行，主控制、方向、恢复要求、计划及真实限制分别表示。恢复后仍受限的原因保留；显示“当前未核”与实际客观保护并存。应用按钮及交易按钮的后端准入仍各自重核，GET 不预览或确认。

<a id="st-18-control-summary"></a>

### CONTROL_SUMMARY及公共首页兼容读取


| 现有ST-18 GET /state的兼容请求 | 实际响应/边界 |
| --- | --- |
| 省略view（原默认FULL）；可明确view=FULL | 原StrategyStateView、cursor?/limit?、控制、计划、进度、份额分页及实际通知游标保持；P实际成员经原公开只读展示用途核，不另造经济权威。 |
| view=CONTROL_SUMMARY | 仅已有可证准确REAL或SHADOW scope/symbol及有效本人会话（REAL公共首页可从PF-46实际活动页进入；SHADOW沿原准确周期读取入口）；不接cursor/limit或shareId；返回原identity、lifecycle、control?（原ControlView的mainControl、方向、恢复门、实际头、restrictions）、必要restrictions/readAt及真实适用streamCursor?。shares/schedule/progress及未请求的大分量省略，不返回假空/假NONE；不改变FULL原类型/语义。BACKTEST不开放控制摘要，原用途保持。 |

S先核准确P scope/symbol及实际归属/生命周期：REAL按原[REAL生命周期只读](#real-runtime-participation)，SHADOW按[原P虚拟生命周期只读](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle)的readShadowBasis(use=LIFECYCLE)，不带成员参数、不调用REAL分支；S仅读取自身实际控制及恢复知识，GET业务写0；模拟历史按[原实际可用性](HISTORY.md#simulation-history-query)核证，DELETING不返回半份完整历史、DELETED准确不可取；SUMMARY不读取P份额集合、不扫描S份额、历史、计划进度或触发正式轮，不调用PF-33正式经济输入或PF-34应用准备。P/S独立实际头、时点及必要缺证保持，不能从P可靠已START推S RUNNING或从S恢复门推真实生命周期；UNKNOWN不是false，待START/ENDING/ENDED不展示可普通恢复，原START/结束操作及结果独立。S无法证明当前或P/S关系缺证返回实际部分/不可用与Reason，不造默认控制/方向。完整FULL与ST-19点读沿原实际P成员页/点、同页S批读和原安全/可用性；不为显示建立P→S反向依赖或第二状态权威。

公共首页仅对已展示的真实活动周期按准确运行身份调度摘要读，按资源键复用结果、一GET在途、5s/本人刷新/SSE补读共享预算，限制并发/总量；不为每行创建独立轮询或永久订阅，不要求跨窗口绝对物理唯一；未读取的页/摘要、缺证及读取失败明确未核，不将当前页当全账户已恢复。若实际订阅ST-59准确scope，仅用于已显示所需变化提示，公共首页不为所有运行开流、不登记ST-56打印需求；REST独立有界读取即可。进入对应固定交易对窗口后按原ST-21预览及ST-22本人确认，准确普通恢复与混用独立效果按[原专项](#st-21-22-mixing-recovery)，无全局/批量恢复、无自动点击或自动START。旧页或响应不得替代新周期，原后端实际准入与P/T/A真实限制独立。

本兼容投影REAL沿原[Portfolio窄展示合同](../portfolio/QUERY.md#real-control-display)及PF-51联合验收，SHADOW沿[原模拟查询合同](../portfolio/QUERY.md#simulation-history-query)及ST-QUERY-SH/PF-QUERY-SH实际验收，不增ST号、HTTP/SSE、Java方法或表、服务；原43验收ID及未变覆盖保持，实际P/S一致读及浏览器资源待验。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-18-T01 · V-09/18 / X-05/18 | REAL、SHADOW、BT 同symbol，不同run；旧历史及错scope | 准确隔离；BT 不造控制；旧运行不跳当前；错归属拒 |
| ST-18-T02 · V-09/10/15 / X-05 | RUN、双关、PAUSED、待START、结束、重启门、风险限制 | 各维度分别真实投影；不从主控制推断许可或当前可改绑 |
| ST-18-T03 · V-05/09 / X-03/05 | 未完轮、未知提交、已可靠封闭普通轮详情丢弃 | 明确可信闭合/未知，不能推定每个旧轮成功或查无即未生效 |
| ST-18-T04 · V-18/19 | 有界分页、游标过期、Portfolio 读故障、SSE丢失 | 真份额分页、保已知及原因；未知不报0；有界补读，GET业务写0 |
| ST-18-T05 · V-09/15 / X-18 | 默认15s、自定义固定间隔、待启动、普通重启、损坏计划 | 原固定计划准确；缺锚/缺证明确；不自动填默认或启动轮 |

---

<a id="st-19"></a>
## ST-19 查询原份额策略状态

**GET `/shares/{shareId}/state`** — 查看准确份额的实际绑定、追踪、止损与必要可信证据；与 ST-18 的分页元素使用同一 ShareStateView。

### 请求 / 响应

路径原 scope/symbol/shareId 必有；不按 logicalBuyId、名称或当前活跃份额替换。读取原保留份额时允许合法历史诊断，已安全清理则如实不可取。

<a id="share-state-view"></a>
| ShareStateView 字段 | 类型 / 含义 |
| --- | --- |
| shareId,logicalBuyId,scope,symbol | 原实际 Portfolio 身份及运行归属；logicalBuyId 来自原可靠关系，不重新分组 |
| sellSnapshotId? 或 fixedConfigRef?,bindingRevision | 当前唯一实际卖出绑定；BT 固定配置，不造应用快照；原 buySnapshotId 由原 owner 提供，不能用现行卖出快照替代 |
| tracking | {epoch?,activated?,peakH?,basisRef?,freezeReasons[],lastObservation?}；TRAILING 适用的可信状态；peakH 为USDT及实际精确依据/投影，FIXED 不造0/H |
| stop | {enabled?,planId?,S?,W?,L?,planRevision?,triggerId?,validTrigger?,reasons[]}；各值取实际已保存计划/依据，S/W为价格，L为有效亏损金额；有效触发资格与原未清执行责任分开 |
| actualBasisRef?,stateReasons[],revision?,readAt | 原必要依据/限制及读取时点；可证当前 P 与原观察时间可选，未保留或已过期明确原因，不重新计算普通 P |

跟踪和止损缺证不能显示“未激活/未触发”冒充已知。H 仅在实际语义/经济 basis 兼容时可作为当前可信峰值，原历史 H 在不兼容时可作明确历史诊断；停机、暂停等中断不伪造新观察。原计划仍保存不等于当前有效，关闭卖出后的旧 triggerId 仅可能作为必要原责任/历史依据，不能显示可执行 true。 J04有证NEW_STAGE未激活且无H不同于UNKNOWN/旧阶段诊断，不在读取时处理阶段。

### 处理与数据

REAL经[PortfolioRealLifecycleApi.readRealCycleBasis](../portfolio/QUERY.md#real-control-display)实际displaySelection=POINT(shareId)确认原身份/归属/可证状态（模拟按 [原BT/SH读用途](HISTORY.md#simulation-history-query)，SHADOW点读见 [CONTROL_POINT](../portfolio/QUERY.md#simulation-history-query)，不调用REAL），读 [strategy_share_state][share] 同 scope 的绑定、跟踪、计划和必要触发依据；若实际已成立份额而 Strategy 状态尚不可证，显式缺证，不能从现行应用补建绑定。当前快照来源删掉不影响原固定依据；按 [APPLICATION 原晚到规则](APPLICATION.md#late-fill) 保真实初始卖出快照及独立份额。读取不改任何 revision、不建H阶段、重算 S、触发或释放占用。数量、成本、可卖量、收益及实际订单由 Portfolio/Trading 原公开查询组合展示；不重复保存，不用 Strategy 状态代替成交或经济核清。真实P原身份/关系与S实际原状态有界读取，合法已清理与未证查无分开，P失败不由S补全，实际 H/计划算法见 [ST-41](TAKE-PROFIT.md#st-41)、[ST-42～45](STOP-LOSS.md#st-42)，仅保存实际关键历史见 [HISTORY留存](HISTORY.md#retention-contract)。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-19-T01 · V-01/10/18 / X-02/30 | 原买v1卖v2，已改绑余量、晚到独立新份额、BT固定及跨scope | 准确原身份/绑定；不继承旧 H，不跨运行，不从新快照补历史 |
| ST-19-T02 · V-09/10 / X-04/05 | FIXED、未激活TRAILING、H冻结多原因、经济不兼容、暂停 | 可证原值/单位及原因准确；FIXED不造H，缺证不清零或推进 |
| ST-19-T03 · V-09/10 / X-05 | 有效S及触发、暂停/关卖失效、原订单仍存在 | 展示真实计划及有效资格、原责任区别；不以旧triggerId恢复许可 |
| ST-19-T04 · V-10/18 / X-30 | 状态缺行、读取失败、原源删除、已清理原份额 | 缺证/不可取如实，不猜绑定、不复写、GET业务写0 |

---

<a id="share-management-evidence"></a>
### ST-19 附属｜真实份额管理历史证据（P06-F01）

在原 StrategyStateQueryApi 增补一个仅后端 Trading 适用的读取/锁核方法 readShareManagement。readShareState 仍是当前只读投影，不承担历史完整性证明。此附属不新增 ST/HTTP、GET 副作用或新的业务权威。

| 类型 | 合同 |
| --- | --- |
| ShareManagementQuery | mode=PREPARE / CHECK_LOCKED；准确scope/symbol、logicalBuyId、原事实根/修订及真实原分配业务边界（时间、已证业务先后及覆盖，不以收到时间或随机ID排序）、P门外固定的实际可能归并成员/创建身份及成员证据；CHECK_LOCKED另带本次合法原事务/真实生命周期前序、准备结果及所需S头。调用者不能自报持锁或省略实际成员。 |
| ShareManagementEvidence | 对准确每个share给出原创建/初绑身份、原时刻适用的真实卖出绑定及版本、曾建立epoch的事实（含未激活及已结束）、相关首次建立/改绑/阶段生效的实际边界、完整性/覆盖、当前S管理头及可核值/引用、实际缺证及作用范围。原当前状态、历史事实、确证尚无初绑和UNKNOWN分别表达；T卖出接纳证据由T自行提供。 |
| CHECK_LOCKED结果 | 仅本次新RC真实短事务中对准备证据及适用S完整管理头的最终验证；CURRENT / STALE_INPUT / UNKNOWN / REJECTED，CURRENT不等于归并许可或交易资格。S不读取P/T私表、不在此阶段取得后序资本锁。 |

S以实际初绑关键事件、绑定实变及阶段建立/结束的原关键事件与当前权威状态组织必要管理历史，原初始/后继绑定、实际生效先后、第一真实epoch建立边界及其可靠来源必须可核。每次上述实变与原状态/回执同事务更新同一实际管理头，保存完整适用边界及连续性依据；可用有证等价摘要/原引用，不保逐轮H或重复状态流水。历史曾管理事实不因后续FIXED、零成交取消或普通状态清理而恢复为从未管理。真实原时刻之前/之后必须有可证先后；同时间但无法排除不等价顺序、旧记录缺口/不兼容、当前行空或仅有revision/readAt一律不能证明历史否定。仅P可靠新建回执、原初绑未成的完整可靠接续证据与S原创建键/管理历史实际覆盖共同证明时，才可表达尚未初绑；查无单独无效。

PREPARE门外有界取得真实适用历史，不假设已读页就是全部；绑定实际成员/头及真实可读证据。CHECK_LOCKED在SYSTEM原操作及适用P早序保护后、A/T/P资本之前取同一稳定S scope/control排他（含空键），等待旧事务后另发新RC核原范围/管理头、实际生命周期及原证据；仅必要短核，集合/历史/头变化退出重新准备。初绑、ST-13、ST-49及所有相关S管理历史写、终结/安全清理均在同一实际S早序保护内，不能绕过；T适用卖出接纳在同S早序之后保护实际T原成员。P最终核自身全部归并候选、真实原分配及其头，T最终核自身接纳/事实范围。S结果须在同一真实保护连续至T-ECON提交时使用，释放后不得复用为锁核结果；真实旧周期仅按原公共事实处理，不新建旧S状态。详见[TR-04](../trading/FACTS.md#share-handoff)、[PF-14](../portfolio/POSITION.md#pf-14)。

**三用途真实资格补充：** REAL按原P稳定周期SHARE_HANDOFF早序及S实际scope/control核对应原生命周期、实际结束/封闭边界；不从普通RUN状态获得新的交易许可。BT实际调用原lockBacktestExecution，以原合法任务/slot grant/epoch/position/phase、真实已成事实或未完责任的必要接续为动作依据；SH先取P原lockShadowScope再实际调用lockShadowExecution，核原真实生命周期、epoch及实际栅栏/原未完责任。以上只在同一真实最终事务复用原早序资源，不以单纯取得S锁或旧grant代替准入，不另领槽、不前推位置、不从当前epoch刷新旧worker。只允许原正常位置各phase或合法DRAIN、SH实际合法既成事实/未完接续范围内原动作；已永久SEALED拒新写，可靠历史回执只读。针对P实际新建份额，准备历史UNKNOWN不等于可初始化；早序锁核只确认实际scope、历史覆盖状态和当前性，后续必须以P完整原创建/分配及S真实初绑键、历史连续性证据证明原新份额且未曾初绑，才允许ST-13；无证缺行不能补建。所有S终端锁在原末端资源集合预先固定并按全序取得，不得在P末端锁后反取S早序或逆序补锁。

<a id="st-20"></a>
## ST-20 暂停运行

**P04正式用途补充：** SHADOW实际S/P动作保护：先P同一早序guard再S原scope，核真实阶段、控制/应用/epoch及实际栅栏；已成原事实独立，ENDING禁新轮/接纳/控制，SEALED及删除封闭拒新写。详见[实时资格](#strategy-shadow-lifecycle)。

**POST `/control/pause`** — 本人明确暂停准确 REAL/SHADOW 运行；停止新的正式评估和相应自动执行，保持所有既成事实及独立责任。不是结束/撤单、也不是风险状态解除。

### 请求 / 响应

| 请求字段 | 类型 / 必填 |
| --- | --- |
| operationId | Id，稳定原键，必有 |
| expectedControlGeneration | Revision，准确原控制代次，必有 |

响应共用 OperationView，target=CONTROL_PAUSE（准确原 scope/symbol）。data 为 ControlView 本次原可靠结果；保存必要实际原值、效果及修订，当前轮核查另读 ST-18，不用后来当前控制替代原回执。REJECTED/PENDING/RESULT_UNKNOWN 按共同协议。若原效果/必要保护尚不可靠，不显示暂停已完成或无责任。

<a id="control-transaction"></a>
### 共同控制写入及可靠生效

ST-20/22/23 共用以下实际顺序，动作差异见各节。

| 顺序 | 合同 |
| --- | --- |
| 1. 原操作 | 核有效会话、原scope/symbol、动作、operationId及固定内容。同键同内容已有可靠原结果优先返回（含后续控制改变）；异内容/目标冲突409，未知查原身份。未曾可靠成立的命令仍须核预期修订及原生命周期。 |
| 2. 门外准备 | 核准确原运行身份、动作所需依据，准备实际影响集合、已有待核状态；安全收紧不要求无关资金/行情/买入指标有效，不为暂停补做轮。恢复需原确认依据。 |
| 3. 短保护 | REAL 按 REAL_WRITE_INTERLOCK→原操作→scope/control→实际必要 Account/Trading/Portfolio 公开影响资源→末端应用/share 全序；模拟本scope等价顺序不取真实门。等待长事务或资源集合变化先退出短门、在适当原排他下等待，再取完整必要全序及新 READ COMMITTED 核原结果/实际版本；不持后序补前序。 |
| 4. 当前性 | 核实际生命周期、预期控制代次、原执行/应用及必要保护；检查原未决操作和轮的实际影响，不能覆盖唯一未决证据。已结束/原结束未知不能借控制恢复；原未知限制不被同值命令清除。 |
| 5. 效果 | 实际控制变化、必要控制代次/旧资格栅栏、受影响有效止损触发失效及必要关键事件、原可靠回执同一短事务。只更新真实必要状态，不把每个普通轮或 H 观察复制一份。实际同值且准入可证 NO_CHANGE 仅存必要原回执，不推进代次、不新授权、不重置触发/状态。 |
| 6. 发布 | 事务及必要限制/可信头发布均可证才对外报告可靠效果；未证期间实际依赖新动作保守受限。下游在相同合法顺序核实际头及适用原责任，不能等待异步通知才看到收紧。UI/SSE不授予许可。 |

如果数据库不能可靠提交收紧，先保护实际可能受影响新自动动作并显式待核，不声称持久 PAUSED；已发生独立事实仍处理。保护的具体发布/真实栅栏必须工程验证，不增加第二个真实写门。原控制事件只记录实质变化及必要实际证据；操作回执不是第二控制权威。

<a id="round-closure"></a>
### 暂停与原正式轮的封闭

原轮由 [R07][r07]、[正式轮][evaluation] 及 S07 统一负责。暂停的线性化与正式轮的最终提交、T-ACCEPT/Claim/发送 H 或模拟建单竞争，必须有确定的实际先后。

| 实际竞争 | 处理 |
| --- | --- |
| 原正式轮先可靠提交 | 保原实际状态/H/关键行为/候选证据；暂停后旧候选不得再获新资格 |
| 暂停先可靠生效 | 新轮不启动；旧锁外纯计算不得越原控制/执行代次和持久栅栏提交、发布H或Candidate；有证封闭后可放临时固定引用 |
| 原轮已证未提交 | 封全部原迟到写/发布路径，按原身份保必要证据；不重做旧轮 |
| 原轮提交结局未知 | 保 pending_round、原键、实际可能结果及限制；与原写相同排他等待旧事务结束，新 READ COMMITTED 核原子集合；不覆盖唯一未决状态，不凭超时/线程取消/最大轮号/404认定未生效 |
| 未能证明旧路径安全封闭 | 禁新依赖推进；真实主控制收紧已可证时仍显示该事实并单列原轮PENDING/UNKNOWN；未证收紧/必要防迟到生效不报暂停完成；应用与恢复必须另核无未完轮及全部实际准入 |

pause 成功不保证所有原业务责任核清；只有真实控制收紧、必须阻新路径的栅栏生效及原回执均可靠，才可显示 PAUSED；ST-18 roundClosure 独立表达实际闭合。不得以暂停回执替代 [S02 应用准入](APPLICATION.md#application-eligibility) 的无未完正式轮证据。普通轮不增 PREPARED/ABORTED 每点记录；已可靠封闭旧普通轮可无完整详情，不能假定全成功。执行者停顿、interrupt、Future.cancel、进程心跳消失不证明旧路径封闭；灾后和 OS 出口保护沿原合同。

<a id="order-boundary"></a>
### 原候选与订单责任

| 原阶段 | 暂停/关闭相应方向先可靠生效 | 原阶段先可靠发生 |
| --- | --- | --- |
| 未 T-ACCEPT Candidate | 旧控制代次/时效不合格，禁止新接纳；不重写原正式判断 | 进入下一真实阶段核 |
| 已 T-ACCEPT、尚未越真实发送 H | 固定量价、快照、原预占及原请求保留；关闭方向原请求失去新发送资格，不能开关再开复活；仅有证未交接且封旧路径后解除确定未用责任 | 不将已接纳冒充已发；仍在各边界复核 |
| 已 Claim、发送知识未知 | 查原请求，不能重复 Claim、Permit、换ID发送或猜测释放 | 原发送责任按准确身份核 |
| 已越发送 H 或真实有效订单 | 不倒推未发送、不自动撤改/重发，可能继续成交 | 原订单、成交、费项、经济继续 |
| 已合法建立模拟旧单 | 不回滚、不因暂停取消；后续合法模拟观察及经济独立 | Shadow owner/共同模拟按原时钟，重启不补旧秒 |

T-ACCEPT 不等于发送，Strategy 不拥有实际 Claim/Permit、订单终态、释放预占权威。原已生效止损、止盈接管撤核及安全撤核仍由 Trading 依各自原身份/许可及客观限制处理。暂停不新增自动撤单，也不取消有证独立安全操作。不得在 Strategy 按订单状态猜测或直接修改 Trading/Portfolio 数据。原请求与资金的最终复核和可靠关闭见 [TR-08](../trading/EXECUTION.md#tr-08)、[TR-12](../trading/EXECUTION.md#tr-12)；共同模拟建单及旧观察见 [TR-14～17](../trading/SIMULATION.md#tr-14)。

### 数据、页面与异常

按共同事务写 strategy_runtime 实际 main_control=PAUSED、control_generation/必要 execution_epoch 与 closed_boundary（准确旧路径所需，非每次强制重置计算状态）、可信 progress/recovery/pending_round 的必要真实变化；适用 strategy_share_state 原未完触发资格失效、必要 key_event 及 strategy_operation 回执。保持实际计划、买卖设置、当前应用、固定配置及可信 H；不清 pending、原锁/风险、原订单引用或资金。原结果未知沿 [ST-24](#st-24)。同值暂停须核原代次及可靠现状；已有可靠同键优先，必要保护未证不冒称 NO_CHANGE 成功。

页面提供暂停操作反馈及旧责任说明，不承诺暂停后交易所不再成交；未证效果显示待核，保最后可信控制和限制。原操作结果与 ST-18 当前状态分别读取。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-20-T01 · V-09/10 / X-05 | RUN 双开/单开/双关→PAUSE，已激活H/有效触发 | 停新轮/H，保持原H/开关，失效未完触发，同事务必要证据，不清独立锁 |
| ST-20-T02 · V-05/09 / X-03/05 | 正式轮提交先、暂停先、锁外迟到计算 | 原已成功事实保留，旧候选封闭，迟到不可写/发布；不补旧轮 |
| ST-20-T03 · V-05/09 / X-03/05 | 原轮 COMMIT 未知、旧事务等待、线程取消 | 保唯一未决、限制新轮；按原排他新视图及实际封闭证明；不把暂停回执当无未完轮 |
| ST-20-T04 · V-05/09/15 / X-03/05 | T-ACCEPT/Claim/H 前后与暂停竞争，部分成交/未清费 | H前受限且有证才释放；H后查原责任；独立已成事实继续，无自动撤改 |
| ST-20-T05 · V-09/15 / X-05/18 | 模拟建单前/后、原旧 GTC 合法观察、跨symbol/REAL | 新单受控，旧单继续合法观察；模拟不取得真实门；无关运行不改 |
| ST-20-T06 · V-09/18 / X-05 | pause/directions 同expected并发、重复同键、同值新键、异内容、结束竞态 | 实际先后、原键复用、可靠NO_CHANGE无新代次；旧修订/异内容冲突，结束不复活 |
| ST-20-T07 · V-05/09/18 / X-03/05 | 回执写失败、ACK丢、保护发布待核、DB不可写 | 不半提交、不冒称完成，待核保护准确；不换键、不覆盖真实状态 |
| ST-20-T08 · V-09/10/15 / X-05/18 | 暂停、人工卖/单撤、独立经济安全撤核、客观禁写、关页 | 人工及安全核自身资格；禁写不绕过；关页不改控制，不恢复STOP/批撤 |

---

<a id="st-21"></a>
## ST-21 恢复预览

**POST `/control/resume-preview`** — 本人准备恢复准确已 START 的 REAL/SHADOW；只读固定实际影响与确认依据，不是首次启动、经济修复或自动授权。

| 请求 / 响应 | 合同 |
| --- | --- |
| expectedControlGeneration | Revision 必有；准确原代次 |
| ResumePreview | {scope,symbol,control:ControlView?,confirmable:Boolean,previewBasis?,restrictions:Reason[],effects:ResumeEffects,readAt:TimeUs} |
| ResumeEffects | {mainControlBefore?,mainControlAfter?,buyEnabled?,sellEnabled?,schedule:ScheduleView,roundClosure,willClearRecoveryGate?,actualImpactSummary,keptRestrictions[],keptResponsibilities[]}；只说明已证效果、限制及原责任，不承诺立即成交/全局就绪。 原混用解除分量表达准确原因/代次/修订、作用域、停止及核清证据、保持项、实际普通恢复选择及缺证；仅混用效果保持主控制。 |

<a id="resume-basis"></a>
### 预览依据与准入

| 真实情况 | 处理 |
| --- | --- |
| 已 START、PAUSED、无未完正式轮且相关依据可信 | 可预览本人恢复主控制，方向保持 |
| 重启后原 RUNNING/PAUSED、recoveryRequired | 逐准确运行本人恢复；若为PAUSED明确恢复表示转RUNNING，不静默恢复；仍须可靠原轮/状态/旧路径及保护 |
| 已 RUNNING 且不需普通恢复 | 无实际混用解除请求或真实效果时按原NO_CHANGE，不清限制；已START REAL存在准确持续混用且原四项条件齐备时可原ST-21直接准备本人确认，无需先暂停，见下文。 |
| 待启动 | 提示原所属 owner 首次 START，不由本入口启动 |
| 原提交/控制/必要恢复依据未知或旧路径未封 | 相关依赖不具确认资格，按原恢复核；不覆盖原未知 |
| 结束中、结束后、原资格未知或灾后禁写等实际阻断 | 不确认非法恢复；独立已证业务保留 |
| 局部可证暂缺输入、方向关闭或独立受限 | 区分实际恢复必需前提与单个后续动作限制；符合原恢复门且可证的局部等待仍显示真实原因，不能为获“全绿”解除原保护，也不以普通瞬时输入替代必需恢复证据 |

1. 只读核当前原 lifecycle、控制/执行/应用修订、已固定实际配置及算法可解释性、固定计划/原调度栅栏、原轮可信前态及原未决；不重新取最新源参数。原应用 NO_CHANGE 不影响固定计划；当前原快照与实际份额必要依据按准确修订。
2. 经允许方向的已保存可靠公开依据核适用恢复条件（原身份/权限、资金/风险、真实事实与待交影响、经济/H/计数及必要行情等按实际范围；模拟不读真实账户/密钥）。实际旧订单/费用依赖未清时不得假设已清；有证无关原因不扩成全局禁令。独立风险/客观禁写的解除仍按其 owner 原授权。预览不联网抓取、不调用实际核对或修复写。
3. 绑定本人会话、期限、准确scope/symbol、动作、预期控制代次、实际应用/执行/恢复依据、固定计划、原轮封闭与实际必要依赖修订、真实影响摘要（含原方向、恢复门及原限制/责任）。复用 [APPLICATION 预览](APPLICATION.md#preview-basis) 的有界临时引用或等价完整可验证摘要，不仅凭 hash；不存永久预览表、草稿、预占或跨确认锁。
4. 全部实际恢复必需前提可证才 confirmable=true 并给可核 previewBasis；证据缺失或预览已失效返回实际原因，不冒称可确认。页面显示恢复后仍关闭的方向、计划不可更改、已有责任继续及限制；不把恢复说成保证新订单。真正影响变化须重新预览本人确认，不强制无关高频显示变化使预览失效；最终必要价格/依据时效仍重核。

### 持续混用解除的原预览及确认依据（J08-5 A-01）

<a id="st-21-22-mixing-recovery"></a>



原POST /control/resume-preview、POST /control/resume、StrategyControlApi原方法及原OperationView、ControlView与原operation查询保持。用户已START且RUNNING、无普通恢复门但存在实际持续混用原因时，允许为准确运行准备原恢复预览并明确确认混用解除，无需先暂停；四项原条件必须齐备。此时仅混用原因解除，不改变主控制、买卖方向、固定计划、普通恢复门、控制/执行代次（无实际控制改变不推进）、原轮、H/触发、经济/订单、NAV锁存、身份隔离、灾后禁写或其他未解保护。无实际混用解除请求或无真实效果时原RUNNING且不需恢复及同值NO_CHANGE保持；准确A-01效果是原恢复命令的明确独立效果，不能用NO_CHANGE清原因，也不把混用设为普通重启门、暂停或全局用户开关。

| 原实际状态/选择 | 准确混用/普通恢复效果 |
| --- | --- |
| RUNNING且无普通恢复门，存在实际可解除混用原因 | 原预览显示准确原因及范围、四条件和保持项；本人明确确认后，仅实际该运行混用解除。 |
| 原PAUSED或普通recoveryRequired | 原ST-21/22普通恢复语义与前提不变；如同次另明确确认准确混用效果且两套实际前提分别成立，按同一可靠事务分别表达原普通恢复效果及混用解除；不能由混用效果自动清原门或改变模式。仅普通恢复合法且混用未可解除时按原合同预览/确认普通恢复，混用原因继续。 |
| 待START/结束中/已结束、作用域或原前态未知 | 不借此启动/复活；J09原生命周期责任保持。 |
| 无准确原因、未证停止或必要核清、相关原模式/其他保护不允许、确认缺失 | 不解除。RUNNING无门且无实际恢复效果时，原合法NO_CHANGE不清任何限制；有待核如实显示，不能显示全绿。 |
| 客观禁写、灾后、身份隔离或真实基础不可信 | 原保护保留；普通resume不得解除客观禁写，实际发撤0。 |
| SHADOW/BACKTEST | 不调用REAL混用读写、不解析真实秘密或取REAL门；原用途恢复保持。 |


ST-21仍只读。通过[PortfolioControlRecoveryApi.readMixingRecoveryBasis](../portfolio/CAPITAL.md#mixing-recovery-participation)取得P自有固定事实，不直接导入Account/Trading类型。复用原ResumePreview/ResumeEffects/previewBasis及原Reason/actualImpactSummary/keptRestrictions，增加实际逻辑分量：准确可解除原因身份、代次/修订及受影响scope/共享范围、停止/核清及必要证据引用和缺证、原实际影响、是否仅混用效果或独立原普通恢复效果、保持项。与原session/期限/预期控制代次/原计划/原前态及完整实际依赖一起绑定；不只存hash，不建永久预览表；普通没有混用的原调用不额外制造账户请求。若无可证解除条件不提供该效果确认，允许原独立普通恢复按原合同。页面明确显示实际原因/范围与残留限制，不承诺马上新买或全部恢复。

ST-22沿原请求operationId、expectedControlGeneration、previewBasis及原有效本人POST；实际选择/效果绑定在原受保护预览确认依据，禁止后台自动确认、调用者布尔值冒充本人授权。原同键同内容的可靠OperationView优先返回；异内容或scope冲突409。旧预览若实质原因/依赖/原控制/成员/期限变化，未生效请求须重新预览确认；不借同一预览确认后来的新混用代次。实际确认不自动新取网络证据。

联合验收唯一归[AC-10-T25～36](../account/RECONCILIATION.md#ac-10)，不另建ST编号或接口。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-21-T01 · V-09/18 / X-05/18 | PAUSED、已RUN且无门（无混用或实际混用候选）、待START、结束、错scope | 准确普通恢复/无变化或原四条件的混用-only预览/首次START提示或拒绝；不获全局资格 |
| ST-21-T02 · V-05/09/15 / X-05/18 | 原轮未决、恢复前态缺证、原未知责任、隔离/灾后及无关输入不足 | 实际依赖受限；不猜状态，不全局一刀切，不以可读代恢复证据 |
| ST-21-T03 · V-09/18 / X-05 | 原计划、方向、控制/应用/必要事实变化；过期/错会话/篡改 | 影响依据绑定准确，变化重新预览；不可借旧确认或改计划 |
| ST-21-T04 · V-09/15/18 / X-18 | 普通单进程未知、全重启多运行、已锁份额与已证旧单 | 两类恢复门分离；每个REAL/Shadow独立确认；原锁及原单责任如实；预览业务写0 |

---

<a id="st-22"></a>
## ST-22 确认恢复

**P04正式用途补充：** SH全程序重启后仅本人普通恢复解除本scope新自动门及适用主控，不补漏轮、不清P风险/其他限制或复活触发；已合法旧单未来秒观察及独立本人操作仍按各owner原条件。详见[SH-11](../shadow/EXECUTION.md#sh-11)。

**POST `/control/resume`** — 本人针对 ST-21 的准确预览确认一次；按实际明确选择完成原普通恢复及/或准确持续混用解除的合法效果，不自动重做历史或清客观保护。

### 请求 / 响应

| 请求字段 | 类型 / 必填 |
| --- | --- |
| operationId | Id 必有，稳定原键 |
| expectedControlGeneration | Revision 必有，与实际预览/当前代次核 |
| previewBasis | 不透明受保护依据必有；绑定原真实影响及本人确认 |

响应 OperationView，target=CONTROL_RESUME，data 为原可靠 ControlView（不代表目前仍在该状态）。确认必须经有效本人 POST；后端公开 Java 调用不能绕过真实用户授权。 原回执data兼容表达实际混用解除的准确原因/范围/代次、保持限制及原普通恢复分量（若实际选择且有证），不增第二结果权威。

### 处理及数据

依[共同控制事务](#control-transaction)，可靠同键原结果优先；未生效重核实际lifecycle/资格、本人确认、原计划/实际旧路径及适用独立效果的全部原前提。普通恢复须原PAUSED或recoveryRequired及原合法条件，才设置RUNNING并解除本次确认的普通恢复门，保存必要代次/栅栏/事件及回执；混用-only不要求先暂停，不改主控制/方向/普通门/计划/控制或执行代次，按下述同库参与处理。已选实际效果任一必要条件变化整体回滚、409重预览，不部分冒充确认成功。保持interval、anchor、应用/绑定、真实经济及原订单，不清其它保护，不自动START、evaluate或重做历史。

原实际已经 RUNNING 且无恢复门、无实际混用解除请求或无真实效果且原准入与确认有效时，可靠 NO_CHANGE 仅原回执，不再发授权或清任何限制。存在实际恢复门时即便原 mainControl=RUNNING 仍是实际恢复效果，不能误作 NO_CHANGE；若原 PAUSED，本次本人明确恢复转 RUNNING，不另造自动重启模式。暂停或恢复与方向变化、正式轮/接纳、结束及原事实变更按实际提交先后裁决，不凭 UI 或旧内存头放行。 仅混用真实解除为APPLIED原效果，不以NO_CHANGE清原因，不推进没有真实变化的控制/执行代次。
<a id="mixing-control-transaction"></a>

### 持续混用解除的原共同事务

1. 门外固定准确实际影响及资源。REAL按[共同资源全序](../../02-SYSTEM.md#coordination)和[原控制事务](CONTROL.md#control-transaction)取得REAL_WRITE_INTERLOCK→原operation排他→准确scope/control，核真实生命周期、本人确认及原控制/必要保护、原实际轮/旧路径及普通恢复（若明确选择）的独立前提；不把混用-only变成补轮或原门解除。
2. 在取得P资源之前调用P participateMixingRecovery，由P完成A前序锁核、P实际必要事实/经济及T可证影响核验、A准确解除；没有P足够证明则保限制，不反查Account/Trading私表。整个实际新RC同一事务，P/A内部结果暂定，S只拥有原控制/确认及原回执，A拥有原因及解除；不跨用户确认持锁，不异步在S成功后补A解除，不另开事务或倒序补锁。
3. 仅混用效果：S原控制及方向、原recoveryRequired与其它保护不动；保存原CONTROL_RESUME可靠回执及必要准确关键事件/实际效果引用（原合同要求的实质事件，不复制普通轮），A原解除和影响头同提交。若同次本人明确选择并独立具备原普通恢复条件，才按原ST-22产生原控制变化、必要代次/栅栏/事件和回执，混用效果不能代替它。若实际已选混用效果但最终必要条件变化，整次实际确认不能部分冒充成功，按原原子事务回滚并重预览；原本人可另外明确选择仍合法的普通恢复。
4. 原操作回执附准确已解除原因/范围及保留限制，可靠外层COMMIT及实际保护头发布后才报成功。未知保准确受影响限制，原S operation与A同事务分量证据共同核查，旧执行者封闭后新RC，不以查无当未生效；同键已成立返回历史原结果，不再次解除。S不直接删除A原因、重置风险/追踪、释放占用、调用真实发送或重领Claim。
5. 原正式轮/接纳/H继续沿实际原依据及P原影响/当前性、A/T各自保护；旧已失效候选/触发、Claim/Permit不得因解除复活。用户退出/页面刷新/SSE不调用确认；一次运行确认不为其他symbol/旧新周期授权。原后续新合法轮、控制、实际资金与交易完整合取保持。

联合验收见AC-10-T25～36；原ST-21/22及全43原验收ID/未变责任保持。实际P/A同库事务传播、真实共同门/原操作/会话/故障回读、ArchUnit依赖无环仍待实际工程证据验证（原P02定向迁移及P03设计验收已完成），不声称已通过。


<a id="recovery-boundary"></a>
| 恢复类别 | 保留行为 |
| --- | --- |
| 全程序重启 | 启动前核数据/安装/兼容及原真实出口，先保恢复门和原旧资格封闭；已生效旧责任继续，旧未接纳Candidate和未完自动触发失效。各REAL/Shadow 独立本人恢复，不以重新登录、解密、Market 恢复、账户核清或程序健康自动恢复。 |
| 单进程普通提交未知/短断线 | 同原身份有界核查，原授权及必要保护仍适用且实际可证时按当前合法点续评估，不要求逐轮本人确认；不清既有本人恢复门或客观禁写。 |
| BACKTEST | 原固定历史钟、实际检查点及全部必要前态可证才按原owner可信续跑，不使用本命令/真实资格，不跳秒/正式点。 |
| 灾后/旧库/关键源损坏 | 保护先于真实出口，保现场及独立已证读取/事实接续；真实发撤禁止，按原owner另行核证与本人确认，不经本resume解除。 |

恢复后新合法轮仍经 [正式评估计划](#evaluation-plan) 及 [ST-50当前性检查](EVALUATION.md#candidate-currentness)；不补停机/暂停漏轮、H或止损，不复活旧候选/触发或重新取得 Claim/Permit。已核旧模拟单按原合法新观察秒处理，按 [共同模拟顺序](../trading/SIMULATION.md#simulation-common-order) 及 [TR-17](../trading/SIMULATION.md#tr-17)，不将正式恢复等同旧单重撮合。独立 H 冻结仍按原经济/锁定原因核，不能因恢复门解除就清所有 freezeReasons。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-22-T01 · V-09/10 / X-05 | PAUSED双关/单关→恢复、曾错过H/止损触价 | RUN保持方向、只新合法观察，不补H/触发/旧候选，不发撤 |
| ST-22-T02 · V-09/18 / X-05/18 | 已RUN无恢复门（无实际混用效果/有准确可解除原因）、重启RUN有门、重启PAUSED、同键重送 | 已知同值NO_CHANGE不新授权；真实普通门解除或经原确认的混用解除为独立实际效果；混用-only不改控制或代次；本人明确逐运行确认，原回执不被后来状态覆盖 |
| ST-22-T03 · V-05/09/18 / X-03/05 | preview后控制/执行/应用/计划或必要依据变化、过期、未知旧轮 | 409重预览或实际受限，不能沿旧确认/缺证继续，不造新计划 |
| ST-22-T04 · V-09/15/18 / X-05/18 | REAL/Shadow重启与短断线、BT可信历史接续、客观灾后禁写 | 分层恢复独立；不全局恢复、重领真实请求、补旧模拟秒或绕保护 |
| ST-22-T05 · V-05/09 / X-03/05 | resume与pause/方向/结束/正式轮竞争，回执写失败/ACK丢 | 确定实际先后，旧代次拒；实际效果及回执一致，未知禁依赖动作不换键 |
| ST-22-T06 · V-09/10/15 / X-05/18 | 原风险、人工锁、卖出占用、经济不兼容及有效旧订单 | 仅解除明确选择且实际成立的普通恢复门及/或准确混用原因；H独立冻结及原单继续，不清风险/占用，不误报可交易 |

---

<a id="st-23"></a>
## ST-23 修改买卖双开关

**P04正式用途补充：** SH方向控制真实生效在P早序/S实际门内与旧观察、固定F和T新动作按原真实先后核；方向关闭不自动撤已有有效旧单。BT无方向开关；已结束/删除旧scope不得复活。

**POST `/control/directions`** — 本人修改准确 REAL/SHADOW 运行两方向目标设置，不能替代暂停、恢复、首次 START 或调整计划。维持原合法生命周期准入，已初始化待启动的开关设置不授 START；结束及原资格未知不改变。两方向同时提交，避免不同窗口的半量 PATCH 覆盖。

| 请求字段 | 类型 / 必填 |
| --- | --- |
| operationId | Id，必有 |
| expectedControlGeneration | Revision，必有 |
| buyEnabled | Boolean，必有；不是 toggle |
| sellEnabled | Boolean，必有；不是 toggle |

响应 OperationView，target=CONTROL_DIRECTIONS，data 为本次原可靠 ControlView。两值实际同且当前性可信 NO_CHANGE（不推进代次、不重复失效原触发、不新授权）。实际变化同共同事务核原scope、生命周期、原操作、预期代次及适用影响，更新两个实际值和控制代次、必要旧资格栅栏、关卖触发失效及关键事件/回执；mainControl 与恢复门保持。安全收紧不能因无关行情/资金不就绪拒绝，但不能掩盖数据库/实际封闭未知；开启只是改变目标开关，绝非绕过现有客观保护。

<a id="direction-boundary"></a>
| 实际变化 | 结果 |
| --- | --- |
| true→false 买入 | 拒旧买入新资格；不单独失效止损有效触发，不改H/实际资金/旧买单 |
| true→false 卖出 | 拒旧卖出新资格、失效原未完自动止损触发；不冻结仅因开关的H，保独立冻结、实际原订单 |
| false→true 任一方向 | 只允许当前合法新判断产生新候选；不复活关断期间失效候选/触发/已接纳未发的旧关闭方向原请求 |
| PAUSED 下任意修改 | 保PAUSED、无新正式轮/H、不自动恢复 |
| 原 recoveryRequired 或独立保护 | 保相应真实门/限制，不因开关改变授新执行许可 |

单一既有 controlGeneration 用于完整正式轮及 Candidate 当前性复核；实际变化后的旧完整轮不能晚到覆盖新控制，旧未接纳 Candidate 必须过原当前性（旧代次不再新接纳），无关方向由新合法完整轮重新判断。不为避免一次正常重新判断增加每方向独立调度/代次平台。已经接纳的固定原请求仍按其原身份、方向关闭的实际历史栅栏及当前适用控制/事实/保护复核；**不能只看到当前开=true 就使曾失去发送资格的原请求复活**。原方向未关闭亦不等于无条件可发，实际仍须原当前性复核；不能把单一代次变化当作删除其他方向既成责任或强制撤单的理由。沿原控制关键事件/可信栅栏、原请求依据及 owner 原保护确定可证先后；精确落点见 [ST-50当前性](EVALUATION.md#candidate-currentness)、[原执行保护](../trading/EXECUTION.md#execution-common-protection) 及 [模拟控制顺序](../trading/SIMULATION.md#simulation-control-order)，缺证先限制，不建第二控制权威。原资格有效/失效与真实责任是否已发生分离。

不在控制命令中重新计算六机会、P/H、S 或重建指标；后续 RUN 双关仍合法正式观察并按独立条件推进 H。固定止损 S、有效触发保留及失效沿 [共同语义](#control-semantics)；关闭买入并不解除原容量或确定已占用本金。关闭方向期间已生效订单可能成交，前端必须显示原真实风险，不能把关卖描述为停止所有卖出事实。原开关及状态读取失败处理沿 ST-18/24，UI 不因迟到回执覆盖更新的权威当前视图。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-23-T01 · V-09/10 / X-05 | RUN双开→关买→双关→仅买→双开，合格TRAILING | 所有RUN继续合法观察/H；关方向无新对应Candidate；重开仅新判断 |
| ST-23-T02 · V-09/10 / X-05 | 有效止损触发、关买/关卖/重开、已有接管撤核 | 关买不单独失效；关卖同提交失效未完触发，原撤核/订单按原责任，重开不复活 |
| ST-23-T03 · V-05/09 / X-03/05 | T-ACCEPT未H、Claim未知、H已发生；关闭再开，另测未变方向 | 失去发送资格者不复活；可能已发不猜释放/重领；未变方向仍核当前性，不删除既成责任 |
| ST-23-T04 · V-09/18 / X-05 | 两窗同代次改不同值、pause并发、同值/同键/异内容 | 两实际值原子生效，旧代次拒，原回执复用；无变化不推进、不半写 |
| ST-23-T05 · V-09/15/18 / X-05/18 | PAUSED、重启门、待START、结束或错scope，关闭浏览器 | 不自动启动/恢复或清限制，固定间隔保持；非法范围拒，不影响其他运行 |
| ST-23-T06 · V-05/09/10 / X-03/05 | 正式轮在算、触发失效/回执事务失败、未知发布 | 无旧代次晚到，实际生效/触发失效/回执一致；未知保持限制及原键 |
| ST-23-T07 · V-09/10/15 / X-05/18 | 原人工锁、旧卖占用、经济basis不兼容、Shadow旧单 | H独立冻结原因保留，旧单合法处理，不造真实发送或自动撤单 |

---

<a id="st-24"></a>
## ST-24 查询原运行操作结果

**GET `/operations/{operationId}`** — ST-13 应用确认、ST-20/22/23 控制原操作结果合并查询。仅原运行作用域，不用本入口查 CONFIG 无scope的源操作；不代替 Portfolio/Trading/Account/Shadow 等 owner 的其他原业务回执。

### 请求 / 响应

| 参数 / DTO | 合同 |
| --- | --- |
| symbol,purpose,businessRunId,operationId | 路径必有，准确原运行/原操作。核实际 target 及允许动作，不按当前存在的快照/周期替换 |
| OperationView | 复用 [SYSTEM HTTP][http]、[CONFIG ST-08](CONFIG.md#st-08)：{operationId,symbol,scope,target,status,data?,reasons[],revision?,resultKnown} |
| target / data | APPLICATION_CONFIRM → [ApplicationResult](APPLICATION.md#st-13)；CONTROL_PAUSE / CONTROL_RESUME / CONTROL_DIRECTIONS → [ControlView](#control-view) 的原可靠结果；准确动作及原作用域不混查 |
| status | APPLIED/NO_CHANGE/REJECTED/PENDING/RESULT_UNKNOWN；前两者仅可靠效果，拒绝须明确/有证未生效，PENDING/RESULT_UNKNOWN resultKnown=false；实际原结局确定才 true |

示例（原方向修改可靠回执；当前状态仍须 ST-18，非实际运行数据）：

```json
{
  "operationId": "op-example",
  "symbol": "BTCUSDT",
  "scope": {"purpose": "REAL", "businessRunId": "run-example"},
  "target": "CONTROL_DIRECTIONS",
  "status": "APPLIED",
  "data": {
    "scope": {"purpose": "REAL", "businessRunId": "run-example"},
    "symbol": "BTCUSDT",
    "lifecycle": "STARTED",
    "mainControl": "RUNNING",
    "buyEnabled": false,
    "sellEnabled": true,
    "controlGeneration": "8",
    "applicationRevision": "2",
    "executionEpoch": "epoch-example",
    "recoveryRequired": false,
    "restrictions": [],
    "revision": "27"
  },
  "reasons": [],
  "revision": "27",
  "resultKnown": true
}
```

lifecycle 示例仅表示原 owner 已START 的实际投影，不定义所属 owner 完整枚举。原回执即使成功也不证明当前可交易。可靠返回原结果时不因现行快照/方向、源删除、后续操作或预览期限重新解释历史。原结果只保存实际必要内容和引用，非第二套全量运行历史；需保留原业务回执可独立表达其实际效果，不能用当前 ControlView 填补无法取得的历史结果。

<a id="operation-recovery"></a>
### 读取及原未知核查

GET 只读取 [strategy_operation][operation-table] 的准确原键及已有可靠核查状态；有效会话/原真实归属核，缺证不泄露其他作用域；可证保留历史仍可读，清理后如实不可取。HTTP 202 表示真实处理中/待核状态，不表示失败或完成。404/超时/空列表不能证明未生效，不能引导换新 operationId。普通 GET/SSE 恢复不续开耗尽的原结果观察预算；前端失败保最后可信值与读取时间，必要时提示查原身份，不自动重发命令。

真正的恢复由原 owner 已授权的有界路径进行，不在 GET 执行写：

1. 保存原键、真实请求内容/动作、预期修订、已知可能责任与实际受影响范围，未定期间限制相关新动作，继续独立已证事实。
2. 与原写相同原操作及受影响资源排他；等待旧事务结束，不持 REAL 短门长等待；取得保护后用新 READ COMMITTED 核完整原效果、可信头、必要触发/栅栏/关键事件及回执，不能从锁前 SELECT/旧 RR 推断未生效。
3. 有证已提交则返回该原结果（并核必要保护发布已证）；有证未提交且全部旧迟到路径封闭后才可给可靠拒绝或按原合同重新准入原键；仍未知保持待核，不新建同动作。
4. 已可靠原同键同内容即使后续发生变化仍原结果；同键异内容/target冲突。不能靠清原回执、重启、换键、旧心跳消失或取消线程解除真实责任。原交易 Claim/Permit 不重新领取。
5. 实际结束/清理沿所属 owner 原留存边界；不得清尚需回执、控制/旧路径栅栏、未完轮、事实或遗留责任。未可靠结束不能释放活动资格。R07 普通轮可无完整历史不等于原控制操作/实际影响证据可丢。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-24-T01 · V-01/09/18 / X-02/05/30 | 原应用、暂停、恢复、双开关依次发生；查询旧操作及同键重送 | 原target/data/revision保持，不用最新控制/指针解释旧回执；源查询独立 |
| ST-24-T02 · V-05/09/18 / X-03/05 | 同键异内容/动作/归属，源已删、运行已结束或安全清理 | 真实原归属核；原仍保留可读；不可取非未生效证明 |
| ST-24-T03 · V-05/09 / X-03/05 | COMMIT回执丢、旧事务未终、新RC、旧路径迟到、数据库故障 | 原同键可靠核结果，未知保原责任，不据查无释放或重做 |
| ST-24-T04 · V-09/18 / X-05/18 | 刷新/重挂/SSE/重新配对、预算耗尽、普通读恢复 | GET/SSE业务写0，不自动执行核对/恢复写，不续原观察预算/换键 |
| ST-24-T05 · V-05/09/15 / X-03/05 | 原效果与回执已保存但必要保护发布未知、之后核证 | 未证完成不报成功放行；可靠完成回原结果，实际独立保护继续 |

---

<a id="control-api"></a>
## Java 公开合同与实际 owner 边界

保留原 StrategyControlApi 六个方法语义；补明确状态/份额的共享只读投影，不把查询、控制和历史各自建立第二状态权威。签名为设计级，不强制定最终 Java 类型名或私有组织。

```java
interface StrategyControlApi {
    ControlView read(RunScope scope);
    OperationView pause(PauseCommand command);
    ResumePreview previewResume(RunScope scope, Revision generation);
    OperationView resume(ResumeCommand command);
    OperationView changeDirections(DirectionCommand command);
    ControlBasis readBasis(RunScope scope);
}
interface StrategyStateQueryApi {
    StrategyStateView readState(RunScope scope, PageRequest page);
    ShareStateView readShareState(RunScope scope, ShareId shareId);
    ShareManagementEvidence readShareManagement(ShareManagementQuery query);
}
```

read 及 readState 中 ControlView 复用同一真实投影；ControlBasis 供正式轮/执行的必要当前性复核，包含准确 scope/symbol、原生命周期/控制、实际恢复资格与适用限制、应用/执行及控制代次、实际计划身份/栅栏及必要实际修订；不是交易许可，BT 固定执行依据不伪造双开关。readBasis 不能用旧显示 DTO/缓存代替当前权威及实际时效。最终正式轮/执行需在各自原合法保护下锁核真实依赖，Trading 仍须各自当前性/接纳/发送检查。原 owner 通过其可靠初始化/START事务调用共同 Strategy 控制能力，恢复不替代 START；REAL实际公开参与见下述StrategyRealLifecycleApi；P04模拟实际参与见[Backtest](#strategy-backtest-lifecycle)、[Shadow](#strategy-shadow-lifecycle)，全部工程NOT_EXECUTED。 ST-18新增view为原HTTP兼容投影，CONTROL_SUMMARY复用原read/生命周期只读，readState原FULL签名及readShareState保留；ST-21/22沿原previewResume/resume及受保护预览依据确认实际效果，不增加公开方法。

[APPLICATION 原 StrategyApplicationApi](APPLICATION.md#st-17) 的 readOperation(RunScope,OperationId) 作为 ST-24 共享运行回执的一个实现入口，应用/控制共用查询，不新增第二公开回执权威（S09 统一 Java 接口清单）。源-only 原查询继续 [CONFIG](CONFIG.md#config-api)。所有 Java 调用从真实 scope 核 symbol；HTTP 路径另核 symbol。实际命令携稳定 operationId、原代次、方向或 previewBasis 及实际合法本人授权；公开调用不能替代预览确认/安全/生命周期约束。S07 的 Candidate 当前性及 S08 历史/SSE 只复用这些实际合同，不反向依赖 UI/打印。查询接口不在读时推进控制状态。

<a id="real-runtime-participation"></a>

## REAL生命周期公开参与（StrategyRealLifecycleApi）

既有P03附属一组十方法完整主定义如下；不增加ST号/HTTP/SSE或额外方法，不重复计P02五组23方法。以下各用途表定义真实DTO、保护及锁位置，原三→五→六→九→十为历史阶段，不产生多个接口。

```java
interface StrategyRealLifecycleApi {
    RealLifecycleControlLocked lockRealLifecycleControl(RealLifecycleControlCheck input);
    InitialRealRuntimeReceipt initializeRealRuntime(InitialRealRuntimeCommand input);
    FirstRealStartReceipt startRealRuntime(FirstRealStartCommand input);
    RealEndSealReceipt sealRealRuntimeForEnd(RealEndSealCommand input);
    RealEndClosureBasis readRealEndClosure(RealEndClosureDemand input);
    FinalRealRuntimeEndReceipt finalizeRealRuntimeEnd(FinalRealRuntimeEndCommand input);
    RealRuntimeCleanupBasis readRealRuntimeCleanupBasis(RealRuntimeCleanupDemand input);
    RealRuntimeCleanupEvidenceLocked lockRealRuntimeCleanupEvidence(RealRuntimeCleanupEvidenceCheck input);
    RealRuntimeCleanupReceipt commitRealRuntimeCleanup(RealRuntimeCleanupCommit input);
    RealRecoveryClosureBasis readRealRecoveryClosure(RealRecoveryClosureDemand input);
}
```

Strategy仍仅依赖Portfolio/Market；不导入Account/Trading类型、不直接查其私表、不成为第二生命周期权威。读实际REAL周期经[PortfolioRealLifecycleApi.readRealCycleBasis](../portfolio/LIFECYCLE.md#real-cycle-api)准确scope/symbol取得原P权威及实际头；正式轮、控制、应用、恢复、候选当前性使用该真实投影与原自身实际状态，待START/未知/结束无新正式轮。Trading组织原本人事务，Strategy独立核自身原资源及固定依据。原StrategyConfigApi.fixSavedConfig和原5个公开组/原签名不改。

### CREATE/START实际方法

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
5. 普通暂停/方向、应用、风险/混用恢复不改固定interval/anchor；可靠START原回执优先且不复活后来失效原轮；结束A-02单向封闭见本合同后续END_ENTRY/END_FINALIZE，清理独立，不提供撤回。原正式CONTROL与APPLICATION/EVALUATION及原H/止损全部保护。

联合验收编号见[PF-39/40](../portfolio/LIFECYCLE.md#pf-39)及[TR-18/19](../trading/LIFECYCLE.md#tr-18)，不重复计S功能及验收。实际S早序与末端锁、P/S/T同库传播、源删除竞争、原anchor真实时钟/持久化、实际共享调度和旧路径、ArchUnit、正式迁移及P04适配均NOT_EXECUTED。


<a id="real-end-runtime-participation"></a>

## J09-2 结束进入及Strategy实际封闭专项


### END_ENTRY与真实封闭方法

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
5. 已真实发生的交易/经济事实不属于被禁止的新正式判断；结束中经济事实仍按真实原身份归并应用，必要原证据及真实经济责任/追踪冻结原因如实处理，不为结束补H观察、重置或建立可交易的新追踪阶段。仅原真正经济责任/已成状态的必要事实性续接允许依原J04，不把它解释为新正式轮、重算S或恢复退出资格；最终原旧阶段终止与E04冻结见 [Strategy/CONTROL real-final-runtime](#real-final-runtime)、[Portfolio/LIFECYCLE real-end-snapshot](../portfolio/LIFECYCLE.md#real-end-snapshot)、[Trading/LIFECYCLE real-final-transaction](../trading/LIFECYCLE.md#real-final-transaction)。原实际正式轮输入/历史及必要证据在责任未清时保留；已证无未完依赖才按MK-10释放本scope不再需要的策略计算需求及临时固定引用，保经济估值/原事实所需行情及其他消费者共享；不关闭整个共享source、释放未知原引用或改变原价格政策。原历史查询/打印仅合法已有内容，不启动旧判断。

### 3. 原未知、重启及最终预览接缝

同一可靠END_ENTRY原S回执只返回历史结果，不重复推进代次；实质原写失败/未知依SYSTEM原排他、旧事务/执行路径真实封闭和新RC核P/S/T原子集合。实际已成但必要发布未证先限制新动作，查原结果及真实保护；不据原S单行成功或查无断P/T。普通重启恢复已可靠ENDING为仅继续原结束责任，普通ST-21/22、J08-5混用恢复、应用、方向、人工锁及START不能恢复旧运行；初次进入未知先查原操作，不以普通重启本人恢复消去它。无真实必要证据不得假恢复或新建周期。

readRealEndClosure的真实本地完整性与T发送闭包、P资本/责任保持及A实际未解影响共同组成TR-21最终预览。S不对外部H是否发生、订单终态、经济归属或实际可交接性作替代判定；可证旧S路径封闭与已可靠原结果是该真实分量，最终新RC需重核实际当前栅栏/成员/原未决及发布。全部工程NOT_EXECUTED，原ST-20～24/46～51、J04及正式P02所有原验收不改；最终结束实际事务见后续END_FINALIZE，不从本附属方法推导已交接。


<a id="real-final-runtime"></a>

## J09-3 最终旧策略管理终止专项


### END_FINALIZE方法及原锁核用途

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
4. 可靠最终结束及必要业务保护后，由S原资源owner沿[ST-56/57](HISTORY.md#st-57)关闭准确旧scope打印需求/临时内容并封迟到回调/通知，沿[MK-10](../market/SOURCE.md#mk-10)释放本scope不再需要的策略计算/固定输入引用；其它owner仍有实际公共估值/原事实需求或其它scope共享则保实际依赖及预算。真实终止身份在实际最终写前后提供拒绝新登记/投递的保护；内存释放在可靠提交后或有证无需引用时门外执行，可按原有界资源回收/真实ENDED发现续接，释放失败不恢复业务终态、不将异步清理成功作最终事务必要外部IO。未知未清原引用保必要安全证据；不以释放临时打印删除可靠关键历史/订单/原固定依据。普通GET/历史/合法已结束只读不重新登记打印/策略需求或启动计算。Account/T独立原事实工作不经S关闭，不全局停共享行情。历史安全删除独立见下述清理合同。

联合验收见PF-42/43、TR-22/23；不新增ST功能号/HTTP或重复计验收。真实同库参与、旧栅栏及各调用真实当前性、资源释放/晚通知及故障、P04均NOT_EXECUTED。

<a id="real-runtime-cleanup"></a>

## J09-5 REAL旧策略运行明细安全清理参与


### 安全清理方法及原锁核用途

| 入口 | 实际输入输出及保护 |
| --- | --- |
| readRealRuntimeCleanupBasis(RealRuntimeCleanupDemand) → RealRuntimeCleanupBasis | T在实际同库短RR固定准确旧scope、实际S终止/关闭证据及旧候选对象、必要共享引用/保留集合、实际成员及应锁资源。仅只读，不启动评估/恢复/行情需求；锁外以固定内容准备。 |
| lockRealRuntimeCleanupEvidence(RealRuntimeCleanupEvidenceCheck) → RealRuntimeCleanupEvidenceLocked | T已持原共同门、原operation、必要P/S早序、A/T/P资本保护，同一新RC按原实际末端全序调用。只锁核已固定的S自有确切资源段（快照/应用/原状态、历史及引用实际资源），核成员/原值及当前引用；不能在S末端资源后取P/A/T前序；仅本事务有效。 |
| commitRealRuntimeCleanup(RealRuntimeCleanupCommit) → RealRuntimeCleanupReceipt | 仅TR-26的DETAIL_CLEANUP，全部实际所需资源段已锁核及全部owner安全条件可靠，执行S实际确认DeleteSet、必要证据保留及实际分量回执，不独立COMMIT、不重建runtime/快照、不调用交易或恢复。内部返回暂定。 |

原lockRealLifecycleControl定向增加DETAIL_CLEANUP分支（已可靠结束scope及原终止/封闭证据，原P早序保护，核S实际旧控制及引用/成员；只取scope/control层，不提前取得快照或其它末端资源）；SUMMARY_DELETE仅在确有S安全依赖时增加相同早序的只读锁核分支，readRealRuntimeCleanupBasis及lockRealRuntimeCleanupEvidence按此模式仅核必要S证据/真实引用，不产生S删除目标或调用S commit。同symbol新run的S头不得替代旧scope或受此写入；无旧完整runtime时以可靠保留的终止及旧路径证据核，缺证保原记录。原6方法及原正式ST-17等入口保持；SUMMARY_DELETE没有S业务清理动作，不因独立摘要删除调用S删除历史；只有实际安全依赖需要时参加原只读/锁核保护，不能附带S写入。

Demand含准确REAL旧scope/symbol、原finalOperationId、可信P已结束/交接引用、原清理操作/模式及真实必要引用范围、资源上界；Basis含S原控制/应用/调度永久关闭依据、真实终止回执、实际候选对象及引用闭包/未决事实、当前合法读取/复制所需保护、各对象身份/修订/可靠内容及应锁资源、缺证和实际保留原因。EvidenceCheck为已准备同一原操作、实际全序资源段与应核成员、原真实新RC保护及当前值；Locked只供该事务。Commit含实际本人确认的本S准确集合及真实各owner核验的基础值/可靠引用、S实际早序/末端保护及最终成员/依赖；Receipt为准确实际删除/保留集合或可核结果引用、实际成员/引用修订、必要S终止与旧路径封闭证明、原分量回执。类型属S，不导入T/A私有类型；只通过Portfolio公开真实生命周期值和T实际传递中立证据核准确旧scope，S不自行认定P/T经济已清。

### 2. 删除、共享引用和实际竞争

1. 旧S正式调度、控制、应用、执行及恢复均已永久关闭，原已发生事实由T/P/A继续。旧runtime、计算状态/指标、机会、H及固定S、正式轮/Candidate/关键事件、绑定、原旧应用快照、原操作显示明细仅在无当前实际安全依赖时列候选；不因旧周期结束就删除仍被真实原请求/订单/可能H、未清事实/原经济、必要授权/恢复或隔离所需的内容。原scope身份及终止/栅栏、必要原轮与操作闭包、防重及原结果保留或可证等价引用；未证实际所有旧调用依此拒绝旧管理则保原控制/运行行。原S各动作仍核P真实生命周期，不以缺行、删除代次或清理成功恢复旧轮/候选。对原管理终止后确无投资用途的旧状态不强制维持完整历史供重算。
2. 依[CONFIG ST-06/08及复制](CONFIG.md#st-06)、[APPLICATION](APPLICATION.md#st-14)、[HISTORY](HISTORY.md#history-availability)及[SYSTEM源顺序](../../02-SYSTEM.md#source-application-order)，快照清理与本人从快照复制新源在实际同一snapshot资源保护下竞争；普通源-only复制/保存不反向取运行前序锁。清理先可靠生效则新复制必须准确拒绝，不凭旧预览/缓存/hash恢复快照；复制先可靠创建新源且独立完整内容，清理不得删该新源或改其配置。未完成复制/固定引用/真实正式证据尚未解除时按实际依赖保护；不能只因来源同名或快照属旧scope忽略其它真实消费者。原来源策略保留；源存在性、真实现存快照计数及历史查询依原权威，只因合法实际删除减少适用快照计数；不造累积计数、不借清理修改源、当前快照或其他REAL/SHADOW/BT固定内容。所有实际外键及引用保护待工程证实，禁止跨owner私表级联。
3. 候选集合在门外短RR读取及准备；按实际依赖闭包保所有原订单/经济/来源仍需的必要值、引用及未决回执；有证等价独立原安全内容可复用，不将全快照/判断另行永久归档。真实必要关联或引用全集不明则保该对象；可证无关安全集合仍允许本人确认。不以关闭打印、释放Market需求证明正式依据可删。原ST-56/57及MK-10/16/17准确旧需求/固定引用安全释放继续按实际owner，在可靠提交之后或原已证无需引用时门外办理，保仍有公共或其他运行消费者的共享资源及实际行情。无需全局停行情、删已保存15m根、删共享固定内容或重新启动旧scope。清理不要求所有遗留已处理。
4. T统一组织同一真实事务，在scope/control位置取得S早序，按实际全序在S末端各段锁核，实际资源变化退出重准备；锁核全部参与范围后按真实引用依赖顺序调用S commit。S写只在已锁确切集合执行，实际删除不符、仍需引用、实际FK顺序或锁核未证则回滚全体；不后取前序、不另COMMIT/网络/内存清理入门。S原必要终止证明/引用承接与实际清理效果和P/T/A原回执同一外层可靠提交。未知按同一原operation真实排他/旧路径封闭/新RC核原子集合，原已成先回结果；不凭runtime或snapshot查无断言成败、不复活旧scope，后续真正事实不进入旧S管理。
5. 历史GET及快照列表按原合法已清理/普通未留存/真实缺证/读取失败各自表达，原可靠回执及后续数据可用性独立，不为详情重算H/指标或重新登记临时资源；同一读结果不拼混清理前后相矛盾的实际引用。原OPT-01动态keyset及安全并发读取不改变，不新建SSE、清理队列或历史平台。

联合验收见[TR-26](../trading/LIFECYCLE.md#tr-26)/[PF-45](../portfolio/LIFECYCLE.md#pf-45)。真实FK/引用全序、无行锁边界、原终止证据及复制/删除/并发恢复、资源性能与P02定向迁移/P04均NOT_EXECUTED。原S所有功能及历史验收保持。


<a id="real-recovery-closure"></a>

## REAL灾后控制及旧执行路径证据


现有StrategyControlApi.readBasis给出当前控制、计划及实际恢复依据，原readRealEndClosure/readRealRuntimeCleanupBasis专用结束/安全清理，不能为灾后证明旧执行封闭而虚构原结束/清理操作。保留其签名及实际用途；仅新增真实灾后封闭证据只读：

```java
RealRecoveryClosureBasis readRealRecoveryClosure(RealRecoveryClosureDemand input);
```

### 原灾后只读方法及锁核分支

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
5. 数据只读原runtime/control/plan/应用/轮及原安全留存和可靠旧路径证据，不持久化第二恢复状态、原运行副本或永久全景快照；真实缺损不从冻结摘要、旧日志、当前价格重建旧H或计划。实际S控制/真实同库事务与P早序/原旧执行者隔离、旧备份缺失、真实成员保护及工程性能保持D类；原P04/P05设计已完成，实际工程另行授权。原九项其它方法及未变CONTROL规则保持。


<a id="verification"></a>
## S03 编制自检、原覆盖与待验

本稿完成 ST-18～24、7个HTTP，落实 A-01 方案 A；无剩余 A/B 阻断事项。C 类技术细化：单 ControlView、State/Share 只读投影、一个原运行回执、两方向目标命令、固定 interval 及实际独立计划、复用原轮/控制/执行代次和可信栅栏、轻量统一调度/初始错峰方向；无新表、永久预览、STOP替代、动态调频或服务。原业务控制/安全边界不变。S02 的已暂停且原轮可靠封闭、NO_CHANGE 及原快照和订单保护保留。

| 原 RW01 verify-strategy-control 实际详细场景 | 本稿承接 |
| --- | --- |
| 第1项 V-09/10 / X-05/18：RUN双开/单开/双关、PAUSE、恢复、新旧控制；关卖TRAILING | ST-18-T02、ST-19-T02/T03、ST-20-T01/T08、ST-22-T01/T06、ST-23-T01/T02/T07 |
| 第2项 V-05/09 / X-03/05：控制/应用先后、下一计划点/漏轮、BT历史钟、H前后、关页 | ST-18-T03/T05、ST-20-T02～05/T08、ST-22-T03/T04、ST-23-T03/T05/T06；固定计划共同合同及下列 A-01 验收；原应用 ST-12/13、S07 正式轮继续承接 |
| 第3项 V-09/18 / X-05：同代次pause/directions、迟到resume、重启、GET/SSE | ST-20-T06/T07、ST-21-T03/T04、ST-22-T02～05、ST-23-T02/T04～06、ST-24-T01～05 |

<a id="schedule-verification"></a>
### A-01 固定计划补充验收（归 ST-18/22 公共计划，后续 owner 联合验证）

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-18-T06 · V-05/09/15 / X-03/18 | 两 REAL 分别默认15s/自定义5s（若工程支持），Shadow/BT原固定；初始化原键重复/未知 | 精确独立 interval；不从全局配置覆盖，重复不重建计划；固定条件及原回执可靠，工程支持范围未证 |
| ST-18-T07 · V-09/15/18 / X-05/18 | REAL已初始化待START/运行/暂停/重启，切版、NO_CHANGE、试运行中修改或配置重载 | interval不变、无动态修改入口；只有独立新周期可选其他值，旧责任按原生命周期；Shadow/BT原计划不改 |
| ST-18-T08 · V-05/09/15 / X-03/05/18 | 原计划0/负/溢出/缺证、两个运行错峰、长计算漏轮 | 非法拒，缺证不填默认；各scope非重叠、实时漏轮不补、旧Candidate到原下一点前失效；BT完整历史钟 |
| ST-22-T07 · V-05/09/15 / X-03/18 | 15m/1s观察/5s显示/行情更新、两正式轮间短触价；全重启 | 不产生第二正式轮/回补H/止损；保原固定 interval及可信计划，恢复仅新合法轮；订单事实/安全保护及时独立 |

三项 Human 已接受的非阻断 NOTE 均保留为 D 类：
- S03-A01-NOTE-01：合法 interval 支持范围、最小值、资源承载待工程证据，不能从正时长推导任意频率可运行。
- S03-A01-NOTE-02：共享轻量调度、初始错峰、并发、资源上界及执行延迟待实测；不因负载改固定计划，不跳 BT 历史秒/点，不自动停其他运行。
- S03-A01-NOTE-03：真实 PostgreSQL 原子性、正式轮/原请求迟到封闭、防重、重启及固定计划恢复待验证。

[R01～R10正式落点][decision-navigation]、P01 已验收共同基础及原全部适用 B/N/V/X/52 NOTE/69 详细验收场景保持；R03 原控制竞态、R05 触发/接管、R07 H及可信普通轮/未知证据、R08 NOTE-01～04、R09 NOTE-03/04、F05-N07/N08、P02-PRE-N02～N06、原 Market D 类及 [DEVELOPMENT 待验][notes] 不提前关闭。真实 PG/Java 资源全序、短门/实际保护发布、旧路径栅栏和原请求责任、跨owner公开锁核、真实资金/费用/H兼容、来源时效、故障恢复、同源多窗口、分页及资源性能未执行；所有用例 NOT_EXECUTED。H/止损/正式轮/历史细化分别见 [TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[EVALUATION](EVALUATION.md)、[HISTORY](HISTORY.md)，P03 Trading/Portfolio/Account 负责真实 T-ACCEPT/Claim/发送 H、原费用/经济/原单、人工及安全撤核、REAL 初始化与结束，P04 负责 BT/Shadow 固定运行、旧合法观察、共同模拟及可信恢复。实际运行不承诺已开发或通过。S04 BUY 及 P02 正式迁移已完成；后续授权与停点见 [WORKFLOW](../../06-WORKFLOW.md#checkpoint)。

[返回功能目录](#functions) · [CONFIG](CONFIG.md#functions) · [APPLICATION](APPLICATION.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[http]: ../../02-SYSTEM.md#http-contract
[boundaries]: ../../02-SYSTEM.md#module-boundaries
[coordination]: ../../02-SYSTEM.md#coordination
[runtime]: ../../03-DATABASE.md#table-strategy-runtime
[share]: ../../03-DATABASE.md#table-strategy-share-state
[operation-table]: ../../03-DATABASE.md#table-strategy-operation
[transactions]: ../../03-DATABASE.md#transactions
[profit]: TAKE-PROFIT.md#st-39
[stop]: STOP-LOSS.md#st-42
[evaluation]: EVALUATION.md#st-48
[r07]: ../../01-INDEX.md#joint-history
[decision-navigation]: ../../01-INDEX.md#joint-contract-navigation
[notes]: ../../04-DEVELOPMENT.md#open-items
<!-- 原引用 [v3-shadow] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/SHADOW.md#L19（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-bt] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/BACKTEST.md#L43（仅追溯，非现行执行依赖） -->

<a id="strategy-backtest-lifecycle"></a>
## P04附属｜Backtest固定运行及窄历史资格

```java
interface StrategyBacktestLifecycleApi {
    BacktestGateLocked lockBacktestExecution(BacktestGateCheck input);
    BacktestRuntimeReceipt initializeBacktestRuntime(BacktestRuntimeInit input);
    BacktestGateReceipt advanceBacktestGate(BacktestGateTransition input);
    BacktestInputDemand planBacktestInput(BacktestInputDemandRequest input);
    BacktestSealReceipt sealBacktestRuntime(BacktestSealCommand input);
    SealedHistoryDeleteBasis readBacktestHistoryDeleteBasis(SealedHistoryDeleteRead input);
    SealedHistoryDeletePart participateBacktestHistoryDelete(SealedHistoryDeleteCommand input);
}
```

| S自有公开值 | 准确字段/约束 |
| --- | --- |
| BacktestGateCheck/Locked | scope=BACKTEST/symbol、准确taskId/原grant、executionEpoch、原业务键/动作类型及position/phase、expected gateRevision/实际固定条件引用；INIT可无旧runtime但须本次原真实拟建scope。Locked为S实际取得准确原scope/control资源后新RC所核真实前态/完整适用证据及同事务绑定，不是客户端/可序列化Permit或独立业务许可。 |
| BacktestRuntimeInit/Receipt | 原同事务初始Locked、原真实BT领取/唯一initKey、实际固定完整FixedConfig/版本及TaskFixedBasis中立实际必要字段（dataset/manifest/range/ModelBasis/固定schedule）、准确原grant/epoch、实际原初始化历史起点；输出S原runtime/固定依据/plan及原分量回执，可靠成功只随外层。 |
| BacktestGateTransition/Receipt | 原Locked及实际旧/新窄grant、原checkpoint/固定位置及真实前序/控制证据、唯一合法变更类型OPEN_POSITION / COMPLETE_OBSERVE / COMPLETE_ROUND / CLOSE_POSITION / BEGIN_CLOSE / RECOVER_EPOCH，原确切作用域/epoch/实际原键和必要影响；输出准确新gate及原分量知识，非任意设置状态或第二原操作。 |
| BacktestInputDemandRequest/BacktestInputDemand | 原已合法准入scope、原RoundKey/实际历史时点、原固定完整配置/版本及已固定身份、真实gate/前态修订；返回实际ST-47原对象/输入需求及适用范围字段、合法allowedFrom/knownThrough、必要前态/样本/价格路径、原需求修订和Reason；只读/纯准备，不推进轮、创建任务或联网。 |
| BacktestSealCommand/Receipt | 原Closing Locked、准确原终结键及实际截止、已证原S轮/候选封闭、实际必要原未解范围、正常或经四条件确认的异常依据及原真实旧路径停止/封闭证明；输出原S永久封闭及实际可信前态/未解引用，非BT最终结束或放槽回执。 |

1. BT唯一slot、task/run及业务进度由BT owner持有。S只在原strategy_runtime内保存原固定依据引用、实际schedule/执行代次、必要窄backtestGrant={taskId,slotGrantRevision,epoch,fixedBasisIdentity,admittedPosition?,phase,gateRevision,closingBoundary?,sealRef?}。此为同一BT可靠外层事务产生的下游可核准入投影，不能独立领取槽、变化固定条件、批准开始或自行推进。S只允许实际Backtest后端调用init/transition/seal/plan；无任意前端或T调用改权限。实际允许的模块调用、外层同连接/事务、scope真实锁及原分量回执是权限依据，不能仅用caller字段、hash/布尔持锁声明。原固定内容由BT唯一保存，S持准确实际引用及固定内容/版本身份，执行时经允许方向传入实际完整FixedConfig并核原固定身份/真实内容（内容摘要用于一致性，不替原全文），不反向查询BT、源当前行或生成snapshot。实际S算法/必要保留证据仍由S保存。
2. lockBacktestExecution须在原操作排他后、T/P前序位置取得同一S scope/control稳定排他，实际空键按稳定scope键保护，不凭查无行。等待旧事务后以真正新RC读取当前头、原唯一资格、旧路径、准确epoch及position/phase；返回仅当本次要求实际允许。T合法模拟写在原最终事务直接调用本方法，S自身ST-49同样取原资源核实际gate，原readBasis可投影真实gate/固定条件/生命周期及实际限制但普通read不锁、不授许可。已可靠历史回执仍可只读。S/T实际必要写/发布、候选接纳/止损接管、原观察/取消/交付及ACK均最终核实际适用gate；已成事实可在合法原未完责任下续，不拒已成效果。旧epoch不能通过重读获取新epoch；不产生新业务身份。
3. initializeBacktestRuntime仅原BT领取同事务，S早序锁下确证原scope未初始化/无旧责任；写原固定子运行引用及计划anchor=from、interval/scheduleRevision，初始可信前态、实际gate尚无已准入位置，executionEpoch与真实slot grant一致。BT无current_snapshot、buy_enabled/sell_enabled、main_control业务值或REAL首次START动作；无普通正式轮、H、候选、虚构LIVE序。原S分量回执与P资本初始化/BT槽同外层可靠成立，未知不得推进。
4. advanceBacktestGate只在BT同事务与原checkpoint/slot核真实一致后更新：OPEN_POSITION只准入准确最小下一合法秒/计划/截止（已证空秒压缩后亦须实际下一位置），OBSERVE允许仅该原目标及必要原经济；COMPLETE_OBSERVE以T原完整应处理集合/必要P前序真实证据，若实际计划点则开放ROUND否则仅允许CLOSE_POSITION。若该历史位置无已完成目标（含首点A），须先证本位置原应观察集合为空及必要前序，而非造零成交。COMPLETE_ROUND以原S实际可靠整轮/必要结果开放POST（只消费该原轮可靠候选及原后序）；CLOSE_POSITION以实际完整原后序或合法已证无效果封闭该位置，下一位置须BT新准入；同时关闭准确本位置窄资格及推进BT原checkpoint，不得以单个S头证明T/P前序。BEGIN_CLOSE由可靠取消/截止/已证失败设置DRAIN：禁新位置/轮/接纳；允许已准入且原同边界规则确实合法的旧观察及已成原经济/必要ACK，不允许新交易；准确记录实际截止/未完范围。RECOVER_EPOCH只在原slot所有者不变、原实际旧执行者/事务及迟到路径已证关闭、原结果/未完阶段核清后与BT及P更新同事务，不改变原业务点或恢复已封闭候选。未知不能提升资格。此窄投影和BT进度在同一事务改变，不允许独立写成两个权威；不为每个秒/轮写永久permit/attempt，已证空秒可按原BT完整范围证据合并。
5. ST-46/47 RoundTrigger对于BT增加实际historyContext={准确原BT fixedBasisRef及完整FixedConfig/版本、原HistoryInput或有证实际不可变分块/合法聚合值及原内容/范围证明、实际原gate/plan/epoch/position、原planBacktestInput需求身份}。BT实际输入规划通过planBacktestInput按ST-47/S04真实路径、旧份额/必要经济及可信前态计算所需范围/字段，返回合法需求及修订；不获取网络、不创建永久计划。BT从BT-06有界读取原值，沿MK-16合法聚合/固定实际页块转交；S以自身消费上下文核实际值/原证据与该需求及固定输入、原合法起止/可知截止，缺页不拼后来内容。历史大范围按真实固定页/连续算法有界处理，能证的不可变实际分块/聚合可共享，不能只交文件路径/hash或读取BT私表；不增加历史输入回调服务。最终ST-49核真实原完整对象/前态/依赖及锁内gate，准确ROUND原点才允许一次统一evaluate，禁止旧epoch/超期位置、CLOSING/SEALED或后来源。ST-50 Candidate固定原BT位置/来源/版本/稳定祖先键（同份额/买来源可复现比较规则见TR-17），仅POST原点消费；不套墙钟TTL。ST-51原成功只续原后序，原未成且旧尝试封闭才同RoundKey重算；不独立推进BT游标或放槽。
6. sealBacktestRuntime仅原BT最终短事务：已BEGIN_CLOSE、真实原旧轮/计算/候选/发布及控制路径停止或永久封闭，有证原正常完整责任或异常明确未解集合；写原S永久SEALED/原实际封闭及必要未决引用。仅本次实际同连接终结事务中，T FINAL_SEAL可使用原S已锁定的Closing→SEALED真实终结上下文和原终结键核自己的封闭结果；不得把本事务内尚未提交的S分量当跨事务许可，已可靠SEALED后的任何写入口均拒（可靠原结果只读）。旧runtime不可重启/再评估/切版/复活候选；只保实际历史。原回执/封闭与最终P/T/BT外层一致。原S普通历史精简及BACKTEST打印0、所有原ST验收保持。

| 增补验收（保原ST行） | 输入 | 预期 |
| --- | --- | --- |
| ST-BT-T01 | 原BT领取同事务或部分失败/未知 | 真实固定配置/计划、无snapshot/开关，原完整集合才生效。 |
| ST-BT-T02 | 旧epoch/错误位置/关闭gate及T晚到建单 | 实际同scope锁内拒旧，不凭readBasis/caller字段授权。 |
| ST-BT-T03 | 不同历史输入窗口/前态/版本、缺页/未来值 | 按原完整需求及真实固定值，拒替代/预热/墙钟。 |
| ST-BT-T04 | 原成功轮、已证未成及恢复/取消/终止竞争 | 原键复用或合法同键续，永久封闭后不推进，未知不移游标。 |

<a id="strategy-shadow-lifecycle"></a>
## P04附属｜Shadow初始快照、实际控制、资格及实时栅栏

```java
interface StrategyShadowLifecycleApi {
    ShadowExecutionLocked lockShadowExecution(ShadowExecutionCheck input);
    ShadowRuntimeReceipt initializeShadowRuntime(ShadowRuntimeInit input);
    ShadowRuntimeReceipt transitionShadowRuntime(ShadowRuntimeTransition input);
    ShadowFenceReceipt recordShadowFence(ShadowFenceCommand input);
    SealedHistoryDeleteBasis readShadowHistoryDeleteBasis(SealedHistoryDeleteRead input);
    SealedHistoryDeletePart participateShadowHistoryDelete(SealedHistoryDeleteCommand input);
}
```

| S自有逻辑类型 | 实际字段/语义 |
| --- | --- |
| ShadowExecutionCheck/Locked | scope/symbol、实际P早序Locked或同事务实际取得依据（允许类型方向S→P）、原operation/RoundKey或原T责任/动作类别、实际expected原P/S生命周期/epoch/控制/应用/计划/栅栏及实际边界；S取得同一scope/control资源后新RC核真实允许分量/原前态及实际限制，Locked仅本事务，不是交易token。 |
| ShadowRuntimeInit | 原Locked（拟建空键）、真实外层CREATE/原确认及P已保护初始实际引用、准确sourceId/expectedSourceRevision及原完整预览、实际anchor/interval/plan/epoch及固定模型引用；实际初始snapshot/runtime/计划/控制及原分量回执。 |
| ShadowRuntimeTransition | 闭合类型START / RESTART / BEGIN_END / SEAL；准确原Locked/生命周期键/实际前序及原预期头。START实际原firstStartAt/当前应用及方向/原固定anchor；RESTART真实旧路径及原事实/新epoch/恢复条件；BEGIN_END真实确认/截止及未解；SEAL正常闭包或异常四条件/真实完整影响和实际旧路径封闭。返回实际原S控制/封闭/栅栏及分量回执，无资格释放。 |
| ShadowFenceCommand/Receipt | 闭合类型 OPEN_FIXATION / RECORD_FIXATION / RECORD_PROCESS_CLOSURE / RECONCILE_FIXATION；原S Locked、真实原轮/控制/观察/断连身份、原epoch及预期头、原待固定范围、实际LiveCutoff/真实覆盖、必要T/P中立前序证据、真实已成或未知/原封闭范围；输出原实际可靠栅栏/未决知识及修订，不保存伪成功轮。 |

1. S原所有Shadow实际命令、ST-49最终提交及合法T实际动作核查先使用P同一早序lockShadowScope，再实际锁S scope/control，新RC核真实P窄生命周期、S实际控制/应用/epoch/计划/栅栏及原条件。待START禁止正式轮/自动接纳/人工交易；原合法方向/应用依真实原前提；STARTED按真实自动/旧单/人工三许可分别核，ENDING只允许原合法优先旧观察及原已成事实/结束责任核查，禁新轮/接纳/控制/应用/人工命令；SEALED全部新业务写拒，可靠旧结果只读。S的lockShadowExecution只提供真实原动作当前性分量，T仍核自己真实事实/订单/经济/P及M保护，不以S单一许可代所有条件。P直接动作不反取S；T晚到回调、S候选发布及所有原必要写均复核实际原epoch/生命周期及栅栏，不从当前头刷新旧worker授权。原控制收紧/保护发布未知保真实限制，不假可靠PAUSED。
2. initialize只在Shadow真实CREATE外层、原S早序保护与P必要资本资源已取得后、末端原源资源调用ST-17锁核真实源全文/修订及原本人确认；一次保存独立初始strategy_snapshot、唯一current_snapshot_id、原运行控制/固定计划anchor=真实初始化时点（待START内部PAUSED、方向true/true）、实际原执行/应用/控制代次及空可信状态。无旧H/计数/份额、正式轮或候选。原完整快照为唯一配置权威，不与BT源固定或其它scope共用快照ID；P/S/Shadow原子结果同外层。START核真实原已成CREATE及现行实际快照/方向/计划，真实firstStartAt独立，设置RUNNING并保原anchor/interval、当时跨过的原合法错过范围/实际新执行栅栏，原其它限制不清、不再fixSavedConfig或初始化；仅真实可靠START后后台正常派发。
3. ST-11/18/19实际Shadow页经PortfolioShadowLifecycleApi.readShadowBasis真实PAGE/POINT/应用页读取P成员（[原查询](HISTORY.md#simulation-history-query)定义），S按实际页批量读自己的状态/绑定，不从S行猜P成员，不用PF-34所选集合/正式轮全集替分页。ST-12/13已START须PAUSED及真实NO_PENDING_PROVEN，待START按原允许；按同一P早序/S及实际所选P经济/影响与末端源/快照/绑定锁，ST-17固定实际源；原选中完整集、NO_CHANGE、J04/R05/09及实际未清、旧单不改、未选份额保护保持。应用/方向/暂停/本人恢复实际生效与T原观察/新接纳在同一门核，实际已成事实独立；不新增自动恢复/STOP、控制状态权威或原写HTTP。ST-22本人普通恢复只解除原新自动门及适用主控，不能代P风险/其它限制，不补旧点或复活旧候选/触发。
4. recordShadowFence按SH-09的OPEN_FIXATION/RECORD_FIXATION/真实处理关闭及原核查短事务，在已有实际P/S保护内维护原runtime真实pending引用/realtime_fence/closed_boundary。精确F=原实际M首次捕获，原诊断/旧观察不当F。OPEN_FIXATION为实际可能F窗口必要保护，不是成功/普通轮PREPARED表；已有等价可靠原保护可复用，未知禁止后续依赖越过。RECORD_FIXATION在S自己实际合法需求内调用M窄捕获、保实际F/真实范围、原可知/处理及未解（不接受调用者伪造F），失败/未知同原键新RC及实际旧路径核查，不清已成过去。RECONCILE_FIXATION只有确证无F且实际旧捕获尝试已封，才可靠解除该未固定窗口阻塞以处理实际前序；原点仍合法且未错过才按同原RoundKey再准备；实际可能F未核不以此释放。处理/控制/断连真实边界只在有实际完整范围及原责任证据时压缩；不能把未完成目标提前封闭。ST-46固定原网格；ST-47首次正式捕获沿M窄分支及本实际保护，RoundTrigger增加SH-09真实shadowContext并由S核自己的原已可靠固定引用及原P/T证据，后续同真实F，无新截取回填；ST-49最终锁核实际P/S门、原F及真实前序/窗口/必要依赖，仍一次可靠整轮提交，未核前不发布候选；ST-50/51原真实当前性/未完/成功防重保留，旧执行代次或已封过去不得新计算/接纳。PAUSED无F、不造空轮。
5. RESTART实际旧执行者/事务及迟到路径关闭后在真实外层同事务更新原S执行epoch、保原控制/方向/快照/计划/经济独立，已START设置本人新自动恢复门，原旧未接纳Candidate及未完自动止损触发失效；实际原未知范围保留，不能自动重放。BEGIN_END真实原结束意图/截止可靠封新正式轮/接纳/人工/应用/控制/恢复，保实际旧合法责任；SEAL真实旧路径停止及原正常完整闭包或异常四条件，在同一真实外层终结保存S永久封闭与必要原引用。正常原ENDING；异常可从已ENDING或实际已经停止且具备永久封闭证据的PENDING_START/STARTED直接形成SEALED，核原确切T2及P真实早序Locked，不伪造正常结束。T FINAL_SEAL仅在本次已真实S锁定的同一原终结事务内使用其SEALED待提交分量、实际外层原终结键及原P Locked（正常ENDING、异常真实原允许阶段及四条件；不是已终结后的新许可），S/P/T原结果与Shadow外层一致。原普通打印发布及所有晚回调复核真实scope/生命周期/epoch/需求，旧终态不可复活，原R07历史保持。

| 增补验收（保原ST行） | 输入 | 预期 |
| --- | --- | --- |
| ST-SH-T01 | CREATE/START竞争、源修改、初始化锚/方向 | 同库初始快照及固定计划，START不重锚/重置方向。 |
| ST-SH-T02 | P直接写与S应用/控制/T新动作竞争 | 实际P早序及S门，原NO_CHANGE、未选份额和真实原责任保护。 |
| ST-SH-T03 | 实际F失败/未知/旧回调，普通轮无关键历史 | 原待固定窗口及真实F封闭保持，不补过去或造成功。 |
| ST-SH-T04 | 全重启/短断/旧Candidate/人工旧单 | 三许可与固定计划、旧路径不复活。 |
| ST-SH-T05 | BEGIN_END/SEAL及原未知 | 原新动作即时封闭、准确终结实际原子集合，无独立放资格。 |

<a id="strategy-simulation-delete"></a>
## P04-A01｜已可靠结束模拟历史的S删除参与

两组新增读准备及同库参与的结构语义和四phase遵[共同参与合同](../../02-SYSTEM.md#simulation-delete-participation)，S定义自身公开类型。S唯一拥有原策略头/快照/控制/轮及历史。上述方法仅服务准确已永久封闭模拟scope，沿原实际S早序、SH真实P早序guard（BT无需额外P早序）、原同库事务及必要末端资源，不能从P/T/BT/SH私表找许可。读准备实际原runtime/真实终态封闭/可能未完轮与控制应用、全部快照/绑定/关键轮/候选/状态/原操作及真实依赖成员；BT无应用快照；SH仅同scope专属快照，源策略不操作。实际源独立复制成功后保新源完整配置，原历史来源不成活动引用；复制读取若实际仍依赖旧历史须可靠封读或准确限制，不在用户确认间保旧路径权限。原已提交本人策略操作及必要真实参与回执精确保留，删除前实际应用、控制、固定F/候选原结果不改为失败。原ST-51内部readOutcome等历史事实若在全部旧责任实际封闭后已被合法删除，返回准确历史不可取及原终态/封闭知识，不冒称未成或重新evaluate；仅实际仍需原内部回执者保精确原值/引用，不为每普通轮建立永久回执。所有旧轮/应用/控制/恢复/打印发布写最终核原scope实际永久封闭及删除封闭；DELETING/DELETED只允许原删除参与和原可靠只读操作回执，不重新创建runtime、snapshot、H、止损、机会或普通打印。按实际成员及引用删除专属计算/份额状态、关键事件/轮、候选、应用快照及无必要固定状态正文；保原身份、必要永久封闭和原操作最小可靠原值；已删真实不可取不补旧配置。原ST-15/16从历史读取复制仅对仍可读原快照，已独立完成的ST-03不受影响；本人已经合法取得并明确提交的独立普通配置值按ST-03独立新建规则核验，不依赖已删历史，不得从旧对象再取值/恢复旧许可。原ST-52/53/54/55/56/57/59按删除后真实可用性读取；不把正常结束本身当删除，REAL原清理/源删除/历史NOTE保持。两组各7、6方法（原5+2/4+2），不加ST功能/HTTP。

| 验收 | 输入/操作 | 预期及禁止（NOT_EXECUTED） |
| --- | --- | --- |
| ST-DELETE-T01 | BT无快照/未初始化、SH有多次应用及已独立复制源 | 按真实scope删除专属历史，源/新策略不删；不造快照或运行。 |
| ST-DELETE-T02 | 未完轮/F/旧应用/控制/打印可能路径未知 | 原真实门内拒可删；已封闭后迟到写不能复活。 |
| ST-DELETE-T03 | 原ST-24/应用操作重送、删除后读快照/关键轮 | 原结果准确可查，旧正文不可取；无隐式写/补算或新源创建。 |
| ST-DELETE-T04 | 外层删除回滚/未知/有界接续与他scope并发 | 真实同库锁序、原分量回执及最小封闭；他scope及REAL不变。 |

[唯一DATABASE运行头](../../03-DATABASE.md#table-strategy-runtime)，全部NOT_EXECUTED。
