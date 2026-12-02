# Strategy / CONTROL — 运行控制、可信状态与恢复

> S03 临时编制稿 · ST-18～24；编制自检不等于独立审核或 Human 整体验收，未开发。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；本批父基线 4cc69dafd139034c366316eb658d634c827251a1；固定批准 V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。继承 [WORKFLOW](../../06-WORKFLOW.md#checkpoint)、[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md) 及已确认 R01～R10。A-01 方案 A 已由 Human 正式确认，三项非阻断 NOTE 已接受；不新增 R11。本稿为当前临时唯一控制定义，正式迁移另获授权。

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
**HUMAN_CONFIRMED / 方案 A**（S03 A-01，非 S02 A-01、非 R10-A01）。Human 已确认本决议及联合核查 PASS_WITH_NOTES、接受三项 NOTE。保默认15秒可配置的完整统一正式轮。评估间隔归原运行固定计划，不进入 StrategyConfig/应用快照身份，不是普通展示刷新或 15m 框架设置。原 R03/R07/R10 及 [固定 V3 Shadow][v3-shadow]、[Backtest][v3-bt] 的固定计划继续有效。

| 用途 | 配置入口、固定时点及生效 |
| --- | --- |
| REAL | 每次准确周期初始化前明确配置，默认15s；原初始化可靠成功时固定本周期实际 interval 及必要计划身份。待启动亦不提供改间隔；首次 START 另核原固定条件并建立实际合法调度边界。只有新周期可另选；不借结束旧周期绕资金/遗留责任。 |
| Shadow | 原模拟周期初始化固定评估计划，默认15s 可配置，anchor/interval 不得周期内修改；待启动若需改变原固定参数沿原结束重建；P04 承接。 |
| Backtest | 任务配置/确认时固定公共实际评估 anchor/interval，默认15s 可配置；各独立子运行复用准确固定条件，按原历史位置与检查点推进；不在领取、重试、恢复时改；新任务可另选；P04 承接。 |

实际计划每运行独立，普通暂停、恢复、方向、应用、重启及普通配置重载不改变已固定 interval，不重置原经济、H 或机会。默认仅在新初始化配置取值，不在已存在计划缺失时填15s。不得通过运行中设置 API、直接编辑普通配置、伪造 scheduleRevision、换 roundKey 或改 wall clock 取得新计划/重做旧轮。原合法固定计划可一份多引用（BT 公共条件），Strategy 不建第二权威。已确认 A-01 的正式落点为 Strategy 控制/评估、SYSTEM、DATABASE、DEVELOPMENT 和 P03/P04 运行初始化/任务 owner，正式迁移统一；本批不回写已验收正文/PENDING。

| ScheduleView 字段 | 规则 |
| --- | --- |
| intervalUs | IntegerText，准确正时长，默认 "15000000" 仅新初始化；秒转微秒须精确，拒零、负、溢出和实际不支持值，不能截断或默改。 |
| anchorAt? | TimeUs，原实际调度锚；待启动如原实际锚尚未成立明确 UNESTABLISHED，不用读时刻或零冒充。Shadow/BT 原已固定锚保持原值。 |
| scheduleRevision? | Revision，原计划身份/当前修订；未建立按真实状态。非用来热调间隔。 |
| state / reasons | FIXED / UNESTABLISHED / UNKNOWN（UNESTABLISHED 只用于原允许尚未建立实际锚等阶段；interval 已固定仍可读）；缺证限制实际依赖，不能声称计划已就绪。 |

数据复用 [strategy_runtime][runtime] 的 schedule_anchor、schedule_interval、schedule_revision；初始化/任务确认原 owner 通过公开能力同其可靠业务事务固定相应计划、初始控制及原回执，不新增控制初始化 HTTP；不为默认值或每个调度点建表。未证原计划/锚不能首次启动新轮；运行中损坏按真实恢复合同，不自建新 anchor 补跑。具体 REAL 首次合法锚和计划触发编排由 S07 落实；可在初始合法计划建立时使用统一轻量调度器、稳定错峰，不为币种设独立线程池、不强制墙钟 00/15/30/45 相位，不为错峰移动已固定计划。错峰为 C 类技术方向，不是新的产品授权或已证性能。

正式计划的稳定逻辑键为 (scope,scheduleRevision,scheduledAt)，另核 symbol、executionEpoch、controlGeneration、前态及实际调度/可知边界；同运行不重叠。同轮买入、FIXED、TRAILING/H、止损按统一固定输入及顺序；REAL/Shadow 候选最迟在下一计划点前有效，实际错过或延迟不延长旧候选，暂停、方向/应用/事实/保护可提前失效。Backtest 按历史钟，不套墙钟 TTL。恢复只继续当前合法计划的新点，不补停机、暂停、缺输入期间旧正式轮、H 或止损。具体迟到、漏轮及原子提交由 [原评估合同][evaluation]、S07 定义，真实秒/事件、成交、经济和客观保护不等待15s。15m 策略、默认5s普通展示、按行情驱动的图表通知和必要1s模拟观察各自独立，不额外触发正式轮；不引入事件驱动策略轮、自适应频率或独立止盈止损线程。Market 固定输入复用 [MK-16](../market/INPUT.md#freeze)，禁止轮间用未来/晚到内容伪造当时观察。

---

<a id="st-18"></a>
## ST-18 查询当前运行状态

**GET `/state`** — Portfolio/Shadow 页面、Backtest 结果及实际保留的历史运行读取 Strategy 可信头与有界份额摘要，合并原 /control；普通状态与控制共用主定义，不创建新许可。

### 请求 / 响应

| 参数 | 类型 / 必填 |
| --- | --- |
| symbol / purpose / businessRunId | 路径必有；精确归属，purpose=REAL/SHADOW/BACKTEST |
| cursor?, limit? | 份额分页，不透明 cursor、共同默认/上限100（工程初值）；绑定原 scope、真实稳定排序、适用读取修订；失效409重读 |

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

control 中 revision 为读到的实际运行头，不必因普通轮导致页面将控制代次混同为任意头修订。不同 owner 读取可能不同时，保各自修订/实际时点及限制，不能据此确认跨 owner 当前性。S08 接续原事件游标，丢通知后重取实际 owner；未取得合法游标不伪造连续。

### 处理与数据

1. 核准入、准确原运行，读取原 [strategy_runtime][runtime]，通过原公开生命周期投影及已保存恢复依据校验实际归属；不访问运行 owner 私表或即时核对账户。历史可证读与命令资格分离；结束、待核及实际清理如实返回。
2. 由 Portfolio 已有公开有界实际份额视图（P03 细化）取得实际 shareId/logicalBuyId 及修订；按 scope 与 [strategy_share_state][share] 关联；不以 Strategy 行数冒充实际份额全集。不把未取得的 Portfolio 页面解释成零持仓。分页用原稳定 ID/排序，限制读取量，不能漏/重原实际对象来伪造完整性。
3. 投影计划、当前指针、控制、未完轮及限制。原轮封闭证据不足时显示 UNKNOWN/PENDING，不以线程空闲、最大轮号、最后打印、最后评估时间证明已封闭。显示原可信状态及当前性，必要取不到 503 或部分可证响应附原因。
4. 页面只读展示各自运行，主控制、方向、恢复要求、计划及真实限制分别表示。恢复后仍受限的原因保留；显示“当前未核”与实际客观保护并存。应用按钮及交易按钮的后端准入仍各自重核，GET 不预览或确认。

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

跟踪和止损缺证不能显示“未激活/未触发”冒充已知。H 仅在实际语义/经济 basis 兼容时可作为当前可信峰值，原历史 H 在不兼容时可作明确历史诊断；停机、暂停等中断不伪造新观察。原计划仍保存不等于当前有效，关闭卖出后的旧 triggerId 仅可能作为必要原责任/历史依据，不能显示可执行 true。

### 处理与数据

经 Portfolio 公开事实读确认原份额身份、实际归属及可证状态，读 [strategy_share_state][share] 同 scope 的绑定、跟踪、计划和必要触发依据；若实际已成立份额而 Strategy 状态尚不可证，显式缺证，不能从现行应用补建绑定。当前快照来源删掉不影响原固定依据；按 [APPLICATION 原晚到规则](APPLICATION.md#late-fill) 保真实初始卖出快照及独立份额。读取不改任何 revision、不做 H 转换、重算 S、触发或释放占用。数量、成本、可卖量、收益及实际订单由 Portfolio/Trading 原公开查询组合展示；不重复保存，不用 Strategy 状态代替成交或经济核清。原公开事实/关联完整性由 P03 定版，S05/S06 定义实际 H/计划算法，S08 仅保存实际关键历史。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-19-T01 · V-01/10/18 / X-02/30 | 原买v1卖v2，已改绑余量、晚到独立新份额、BT固定及跨scope | 准确原身份/绑定；不继承旧 H，不跨运行，不从新快照补历史 |
| ST-19-T02 · V-09/10 / X-04/05 | FIXED、未激活TRAILING、H冻结多原因、经济不兼容、暂停 | 可证原值/单位及原因准确；FIXED不造H，缺证不清零或推进 |
| ST-19-T03 · V-09/10 / X-05 | 有效S及触发、暂停/关卖失效、原订单仍存在 | 展示真实计划及有效资格、原责任区别；不以旧triggerId恢复许可 |
| ST-19-T04 · V-10/18 / X-30 | 状态缺行、读取失败、原源删除、已清理原份额 | 缺证/不可取如实，不猜绑定、不复写、GET业务写0 |

---

<a id="st-20"></a>
## ST-20 暂停运行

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

T-ACCEPT 不等于发送，Strategy 不拥有实际 Claim/Permit、订单终态、释放预占权威。原已生效止损、止盈接管撤核及安全撤核仍由 Trading 依各自原身份/许可及客观限制处理。暂停不新增自动撤单，也不取消有证独立安全操作。不得在 Strategy 按订单状态猜测或直接修改 Trading/Portfolio 数据。P03 展开原请求与资金的最终复核和可靠关闭；P04 展开共同模拟建单及旧观察。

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
| ResumeEffects | {mainControlBefore?,mainControlAfter:RUNNING,buyEnabled?,sellEnabled?,schedule:ScheduleView,roundClosure,willClearRecoveryGate?,actualImpactSummary,keptRestrictions[],keptResponsibilities[]}；只说明已证效果、限制及原责任，不承诺立即成交/全局就绪。 |

<a id="resume-basis"></a>
### 预览依据与准入

| 真实情况 | 处理 |
| --- | --- |
| 已 START、PAUSED、无未完正式轮且相关依据可信 | 可预览本人恢复主控制，方向保持 |
| 重启后原 RUNNING/PAUSED、recoveryRequired | 逐准确运行本人恢复；若为PAUSED明确恢复表示转RUNNING，不静默恢复；仍须可靠原轮/状态/旧路径及保护 |
| 已 RUNNING 且不需恢复 | 不新增许可；已知同值的明确请求可按原合同 NO_CHANGE，不能用来解除限制 |
| 待启动 | 提示原所属 owner 首次 START，不由本入口启动 |
| 原提交/控制/必要恢复依据未知或旧路径未封 | 相关依赖不具确认资格，按原恢复核；不覆盖原未知 |
| 结束中、结束后、原资格未知或灾后禁写等实际阻断 | 不确认非法恢复；独立已证业务保留 |
| 局部可证暂缺输入、方向关闭或独立受限 | 区分实际恢复必需前提与单个后续动作限制；符合原恢复门且可证的局部等待仍显示真实原因，不能为获“全绿”解除原保护，也不以普通瞬时输入替代必需恢复证据 |

1. 只读核当前原 lifecycle、控制/执行/应用修订、已固定实际配置及算法可解释性、固定计划/原调度栅栏、原轮可信前态及原未决；不重新取最新源参数。原应用 NO_CHANGE 不影响固定计划；当前原快照与实际份额必要依据按准确修订。
2. 经允许方向的已保存可靠公开依据核适用恢复条件（原身份/权限、资金/风险、真实事实与待交影响、经济/H/计数及必要行情等按实际范围；模拟不读真实账户/密钥）。实际旧订单/费用依赖未清时不得假设已清；有证无关原因不扩成全局禁令。独立风险/客观禁写的解除仍按其 owner 原授权。预览不联网抓取、不调用实际核对或修复写。
3. 绑定本人会话、期限、准确scope/symbol、动作、预期控制代次、实际应用/执行/恢复依据、固定计划、原轮封闭与实际必要依赖修订、真实影响摘要（含原方向、恢复门及原限制/责任）。复用 [APPLICATION 预览](APPLICATION.md#preview-basis) 的有界临时引用或等价完整可验证摘要，不仅凭 hash；不存永久预览表、草稿、预占或跨确认锁。
4. 全部实际恢复必需前提可证才 confirmable=true 并给可核 previewBasis；证据缺失或预览已失效返回实际原因，不冒称可确认。页面显示恢复后仍关闭的方向、计划不可更改、已有责任继续及限制；不把恢复说成保证新订单。真正影响变化须重新预览本人确认，不强制无关高频显示变化使预览失效；最终必要价格/依据时效仍重核。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-21-T01 · V-09/18 / X-05/18 | PAUSED、已RUN且无门、待START、结束、错scope | 准确恢复/无变化/首次START提示或拒绝；不获全局资格 |
| ST-21-T02 · V-05/09/15 / X-05/18 | 原轮未决、恢复前态缺证、原未知责任、隔离/灾后及无关输入不足 | 实际依赖受限；不猜状态，不全局一刀切，不以可读代恢复证据 |
| ST-21-T03 · V-09/18 / X-05 | 原计划、方向、控制/应用/必要事实变化；过期/错会话/篡改 | 影响依据绑定准确，变化重新预览；不可借旧确认或改计划 |
| ST-21-T04 · V-09/15/18 / X-18 | 普通单进程未知、全重启多运行、已锁份额与已证旧单 | 两类恢复门分离；每个REAL/Shadow独立确认；原锁及原单责任如实；预览业务写0 |

---

<a id="st-22"></a>
## ST-22 确认恢复

**POST `/control/resume`** — 本人针对 ST-21 的准确预览确认一次；只恢复原运行的合法新自动判断授权，不自动重做历史或清客观保护。

### 请求 / 响应

| 请求字段 | 类型 / 必填 |
| --- | --- |
| operationId | Id 必有，稳定原键 |
| expectedControlGeneration | Revision 必有，与实际预览/当前代次核 |
| previewBasis | 不透明受保护依据必有；绑定原真实影响及本人确认 |

响应 OperationView，target=CONTROL_RESUME，data 为原可靠 ControlView（不代表目前仍在该状态）。确认必须经有效本人 POST；后端公开 Java 调用不能绕过真实用户授权。

### 处理及数据

依 [共同控制事务](#control-transaction)，已有可靠同键回执优先于预览期限及后来变化；未生效原请求重核全部实际恢复依据、原准确 lifecycle/资格、PAUSED或原 recoveryRequired、固定计划、原轮闭合及旧路径；原预览受影响事实变化409重新确认，独立当前限制不可绕过。必须在同一可靠事务核实际主控制/恢复门及适用 controlGeneration/必要 executionEpoch 与栅栏、必要 key_event、原回执，成功只对本运行将 mainControl=RUNNING 并解除本次已确认的相应自动恢复门；不清未解独立保护。固定 interval/原计划身份保持，方向保持，原 applicationRevision、绑定、经济与原订单责任不改。恢复不初始化新周期，不以结果回执触发正式轮或新建计划。

原实际已经 RUNNING 且无恢复门、无待核影响且原准入与确认有效时，可靠 NO_CHANGE 仅原回执，不再发授权或清任何限制。存在实际恢复门时即便原 mainControl=RUNNING 仍是实际恢复效果，不能误作 NO_CHANGE；若原 PAUSED，本次本人明确恢复转 RUNNING，不另造自动重启模式。暂停或恢复与方向变化、正式轮/接纳、结束及原事实变更按实际提交先后裁决，不凭 UI 或旧内存头放行。

<a id="recovery-boundary"></a>
| 恢复类别 | 保留行为 |
| --- | --- |
| 全程序重启 | 启动前核数据/安装/兼容及原真实出口，先保恢复门和原旧资格封闭；已生效旧责任继续，旧未接纳Candidate和未完自动触发失效。各REAL/Shadow 独立本人恢复，不以重新登录、解密、Market 恢复、账户核清或程序健康自动恢复。 |
| 单进程普通提交未知/短断线 | 同原身份有界核查，原授权及必要保护仍适用且实际可证时按当前合法点续评估，不要求逐轮本人确认；不清既有本人恢复门或客观禁写。 |
| BACKTEST | 原固定历史钟、实际检查点及全部必要前态可证才按原owner可信续跑，不使用本命令/真实资格，不跳秒/正式点。 |
| 灾后/旧库/关键源损坏 | 保护先于真实出口，保现场及独立已证读取/事实接续；真实发撤禁止，按原owner另行核证与本人确认，不经本resume解除。 |

恢复后新合法轮仍经 [正式评估计划](#evaluation-plan) 及 S07 当前性检查；不补停机/暂停漏轮、H或止损，不复活旧候选/触发或重新取得 Claim/Permit。已核旧模拟单按原合法新观察秒处理，P04 负责，不将正式恢复等同旧单重撮合。独立 H 冻结仍按原经济/锁定原因核，不能因恢复门解除就清所有 freezeReasons。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-22-T01 · V-09/10 / X-05 | PAUSED双关/单关→恢复、曾错过H/止损触价 | RUN保持方向、只新合法观察，不补H/触发/旧候选，不发撤 |
| ST-22-T02 · V-09/18 / X-05/18 | 已RUN无恢复门、重启RUN有门、重启PAUSED、同键重送 | 已知同值NO_CHANGE不新授权；真实恢复门解除为实际效果；本人明确逐运行确认，原回执不被后来状态覆盖 |
| ST-22-T03 · V-05/09/18 / X-03/05 | preview后控制/执行/应用/计划或必要依据变化、过期、未知旧轮 | 409重预览或实际受限，不能沿旧确认/缺证继续，不造新计划 |
| ST-22-T04 · V-09/15/18 / X-05/18 | REAL/Shadow重启与短断线、BT可信历史接续、客观灾后禁写 | 分层恢复独立；不全局恢复、重领真实请求、补旧模拟秒或绕保护 |
| ST-22-T05 · V-05/09 / X-03/05 | resume与pause/方向/结束/正式轮竞争，回执写失败/ACK丢 | 确定实际先后，旧代次拒；实际效果及回执一致，未知禁依赖动作不换键 |
| ST-22-T06 · V-09/10/15 / X-05/18 | 原风险、人工锁、卖出占用、经济不兼容及有效旧订单 | 只解除本恢复门；H独立冻结及原单继续，不清风险/占用，不误报可交易 |

---

<a id="st-23"></a>
## ST-23 修改买卖双开关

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

单一既有 controlGeneration 用于完整正式轮及 Candidate 当前性复核；实际变化后的旧完整轮不能晚到覆盖新控制，旧未接纳 Candidate 必须过原当前性（旧代次不再新接纳），无关方向由新合法完整轮重新判断。不为避免一次正常重新判断增加每方向独立调度/代次平台。已经接纳的固定原请求仍按其原身份、方向关闭的实际历史栅栏及当前适用控制/事实/保护复核；**不能只看到当前开=true 就使曾失去发送资格的原请求复活**。原方向未关闭亦不等于无条件可发，实际仍须原当前性复核；不能把单一代次变化当作删除其他方向既成责任或强制撤单的理由。沿原控制关键事件/可信栅栏、原请求依据及 owner 原保护确定可证先后；精确落点由 S07/P03/P04 对应原 owner 定义，缺证先限制，不建第二控制权威。原资格有效/失效与真实责任是否已发生分离。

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
}
```

read 及 readState 中 ControlView 复用同一真实投影；ControlBasis 供正式轮/执行的必要当前性复核，包含准确 scope/symbol、原生命周期/控制、实际恢复资格与适用限制、应用/执行及控制代次、实际计划身份/栅栏及必要实际修订；不是交易许可，BT 固定执行依据不伪造双开关。readBasis 不能用旧显示 DTO/缓存代替当前权威及实际时效。最终正式轮/执行需在各自原合法保护下锁核真实依赖，Trading 仍须各自当前性/接纳/发送检查。原 owner 通过其可靠初始化/START事务调用共同 Strategy 控制能力，恢复不替代 START；P03/P04 定实际入口和同事务公开参与，不在此虚构已实现 API。

[APPLICATION 原 StrategyApplicationApi](APPLICATION.md#st-17) 的 readOperation(RunScope,OperationId) 作为 ST-24 共享运行回执的一个实现入口，应用/控制共用查询，不新增第二公开回执权威（S09 统一 Java 接口清单）。源-only 原查询继续 [CONFIG](CONFIG.md#config-api)。所有 Java 调用从真实 scope 核 symbol；HTTP 路径另核 symbol。实际命令携稳定 operationId、原代次、方向或 previewBasis 及实际合法本人授权；公开调用不能替代预览确认/安全/生命周期约束。S07 的 Candidate 当前性及 S08 历史/SSE 只复用这些实际合同，不反向依赖 UI/打印。查询接口不在读时推进控制状态。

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

[R01～R10][pending]、P01 已验收共同基础及原全部适用 B/N/V/X/52 NOTE/69 详细验收场景保持；R03 原控制竞态、R05 触发/接管、R07 H及可信普通轮/未知证据、R08 NOTE-01～04、R09 NOTE-03/04、F05-N07/N08、P02-PRE-N02～N06、原 Market D 类及 [DEVELOPMENT 待验][notes] 不提前关闭。真实 PG/Java 资源全序、短门/实际保护发布、旧路径栅栏和原请求责任、跨owner公开锁核、真实资金/费用/H兼容、来源时效、故障恢复、同源多窗口、分页及资源性能未执行；所有用例 NOT_EXECUTED。S05/S06/S07/S08 依次负责 H/止损/正式轮/历史细化，P03 Trading/Portfolio/Account 负责真实 T-ACCEPT/Claim/发送 H、原费用/经济/原单、人工及安全撤核、REAL 初始化与结束，P04 负责 BT/Shadow 固定运行、旧合法观察、共同模拟及可信恢复。实际运行不承诺已开发或通过。下批 S04 BUY 需另授权；不启动正式迁移、Codex、P03。

[返回功能目录](#functions) · [CONFIG](CONFIG.md#functions) · [APPLICATION](APPLICATION.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[http]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#http-contract
[boundaries]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#module-boundaries
[coordination]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#coordination
[runtime]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-runtime
[share]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-share-state
[operation-table]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-operation
[transactions]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#transactions
[profit]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#trailing-profit
[stop]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#stop-loss
[evaluation]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#evaluation
[r07]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r07
[pending]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items
[v3-shadow]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md#L19
[v3-bt]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md#L43
