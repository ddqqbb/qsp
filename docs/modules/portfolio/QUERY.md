# Portfolio｜权威查询、周期历史及原本人操作结果

> P03-MIG-5 正式迁入：本文为portfolio正式设计正文。原J01～J10批次题注、当时授权状态、自检和NOTE为历史记录，不是当前授权；J04 A-01方案B及J09 A-01（新targetCapacity正整数最小1、旧值不静默改写）等已确认规则不因历史待核措辞重新开启。原实际字段表示、历史兼容、全部安全、留存、责任及技术待验保持，以实际功能条款、[共同设计](../../02-SYSTEM.md)、[唯一DATABASE](../../03-DATABASE.md)及[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)为准。P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`；全部工程NOT_EXECUTED。 P04适用合同及增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P01～P03批准基线不变。

> P03 J10-1 临时功能正文（DOCS_ONLY）。候选接口与逻辑类型是开发合同，不是已实施接口。继承 [J10前置及协作停点](../../06-WORKFLOW.md#j10-query)，所有工程验收 NOT_EXECUTED。原owner、写入口、经济算法、留存及安全决议不变。

## 功能目录

| 功能 | 候选HTTP（runs=/api/portfolio/runs/{purpose}/{businessRunId}） |
| --- | --- |
| [PF-46 REAL活动周期、历史周期及冻结摘要查询](#pf-46) | GET /api/portfolio/real-cycles；GET runs/cycle |
| [PF-47 logicalBuy、share及实际持仓详情](#pf-47) | GET runs/logical-buys；GET runs/shares；GET runs/shares/{shareId} |
| [PF-48 必要资金流、经济及NAV历史](#pf-48) | GET runs/economic-history；GET runs/economic-history/{kind}/{recordId} |
| [PF-49 Portfolio原本人操作结果](#pf-49) | GET runs/operations/{operationId} |
| [PF-51 Portfolio权威变化通知](#pf-51) | GET /api/portfolio/public/events；GET runs/events（SSE） |

8个新增GET，0新增POST/SSE/公开Java方法或组；不新增持久表。原14个HTTP主定义及查询含义继续有效：[PF-05/06/07/08/09](CAPITAL.md#pf-05)公共资产、资格、BNB、capital及资金调整；[PF-11](POSITION.md#pf-11)三入口、[PF-16](POSITION.md#pf-16)两人工锁入口、[PF-19](RISK.md#pf-19)三风险入口。原TR-18跨owner生命周期/遗留/清理结果不迁移或重复；实际统一目录与SSE事件见 [Portfolio/README functions](README.md#functions)、[Portfolio/QUERY pf-51](#pf-51)、[Portfolio/QUERY p03-stream-seam](#p03-stream-seam)。

<a id="query-common"></a>

## 共同读取合同

依据 [SYSTEM共同HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[共同未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE精度](../../03-DATABASE.md#data-semantics)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)、[ST-59](../strategy/HISTORY.md#stream-seam)、[R10 E02/E04/E05](../../01-INDEX.md#joint-real)、[R07](../../01-INDEX.md#joint-history)及[PF-45](LIFECYCLE.md#pf-45)。旧V3固定批准继承 d6932fe28e0678db858b5ad14aea20b545ca5d7e，只在已确认变更范围内替代。以下为自有只读DTO，不把写入方法、锁对象、私有实体、内部依赖全集或密钥暴露给浏览器。

### 1. 请求、身份及字段

| 类型 | 传输与核查 |
| --- | --- |
| RunReadTarget | 路径purpose、businessRunId必填；query symbol必填；REAL query accountRef必填（后端稳定opaque账户身份，不是Key或绑定修订），核准确exchange/environment/原稳定账户。SHADOW/BACKTEST不得传真实accountRef；固定自身虚拟scope及实际子运行，非父任务。不因账户当前解绑、换钥、停用、旧历史合法删除丧失原合法历史访问，仍须有效session及真实授权；不能用当前绑定自动改写原历史账户。 |
| QueryScope | 返回准确scope/symbol、REAL原accountRef及environment、实际可知归属。公共REAL列表以accountRef为根，只有公共首页允许无symbol筛选的本人授权多symbol摘要；交易对窗口必带本窗口symbol，不接收其它symbol后前端过滤。无绑定/身份未知与可信空不同。 |
| QueryMeta | 复用CAPITAL共用元数据：asOf为本次实际读边界，不是事实时间；来源/经济/影响及生命周期等本资源实际适用修订、availability（KNOWN/PARTIAL/UNKNOWN/CONFLICT/UNAVAILABLE）、真实覆盖、reasons及必要观察/可知时点。不是全局revision；未请求、不适用、合法删除、缺证及暂不可读分别表达。具体SSE接续cursor仅沿J10-6实际定义。 |
| FactPart | 复用[PF-33共同事实](DECISION-INPUT.md#read-contract)的value/真实已知部分、可信性、覆盖、证据引用、实际时点及reasons；可以有lastKnown及原时点（明确非当前）。KNOWN的0、false、空集合必须有证；N/A无值，UNKNOWN无虚假零；PARTIAL的已知小计不能充完整值。精确Decimal/ExactRatio、TimeUs、Id/Revision无损字符串，不用JS Number；显示舍入不回流。 |
| HistoricalAvailability | 实际适用对象族/范围、保留证据及理由；区分实际可读记录、确证该范围无适用记录、已证安全移除（只在原清理证据覆盖时）、实际部分保留/缺证/不可读、不适用。不要求新持久枚举、逐记录删除清单或永久墓碑；不能证明删除的具体范围不猜。已ENDED的历史读不提供当前可交易经济。 |
| QueryPage<T> | Page<T>+QueryMeta，items、nextCursor?、revision?；默认100/最大100（新入口候选本地初值，CAPITAL原最大200不改）。可因实际资源限缩短页并带原因；仅可证后续排序位置才提供nextCursor。短页/空页只说明本次可读剩余范围，非全部业务历史完整或无责任。 |

PF-46仅REAL。PF-47/48共享原经济事实类型及准确用途隔离；REAL原合同保持，SHADOW/BACKTEST按本文件[实际模拟用途](#simulation-history-query)及P04固定运行、合法经济对象、原P读取能力复用同形查询；删除历史另按P04-A01，不扩其他用途。PF-49只适用原已允许本人操作的REAL/SHADOW；BACKTEST固定条件不生成此类操作。实际用途不支持返回明确422/Reason（无跨用途查找），合法已删除对象按原可用性区分。每个新请求由controller先执行同源Host/Origin与有效session、稳定身份、结构/查询条件校验；服务端在授权范围内以实际完整原关系再校归属，不靠前端过滤。不向无权请求泄露存在性、账户、结果、历史或cursor；安全错误按SYSTEM 401/403。

### 2. 同一次读取、资源及错误

1. 确定固定目标和真实对象族，先核合法身份及所需范围。仅使用已可靠保存的自有数据及已存在合法Account/Market公开事实/引用，绝不反查Trading/Strategy私表或调用其接口；不得为了取得新报价/完整费/当前资格而新登记Market/Account需求。外部事实的owner及已应用经济分量分离。
2. P内部普通短只读一致截面（同一数据库实际RR或单语句等价证明）读取自有生命周期/经济/影响头和本页必要关系；所有页面集合过滤及必要同页聚合在该真实边界核，不能将不同RC逐行读拼成同一截面。现有A/M公开事实如不能证与本P边界适用关系，只作独立有证时点/局部信息并标差异或缺证；不宣称跨owner/跨网络全局原子快照。没有可靠截面则有界退出、重读或准确返回部分/不可用。读取不持REAL_WRITE_INTERLOCK、不取得本人操作排他/经济写锁、不跨HTTP持数据库事务；不触发修订推进、缓存持久化、正式轮、经济计算推进、风险恢复、核清、外部读写、清理或历史补写。
3. 采用普通有界keyset；各对象族的稳定键、方向见各功能。cursor绑定接口族、真实account/scope/symbol、所有实际筛选、排序版本、最后真实排序键（不依赖最后行仍存在）。解析严格、拒越界及篡改/错条件；limit可调但不得突破上限；normal新增/删除、无关修订变化不单独使cursor失效。每次HTTP独立读实际剩余范围；迟到旧业务时间落入已浏览区允许本次漏，刷新从首屏重读，按真实组合身份去重，内容更新以实际修订/证据而非响应到达顺序判定。同一时间用原稳定ID次序只作显示，不证明实际因果；不建全局序列、跨页固定快照、永久查询结果表。
4. 使用数据库有界范围索引、limit+1或实际等价探测；先取必要键，再同页批量读实际必要P关系/证据，有真实集合的同页有限聚合可用SQL。不得为全账户/每份额/每原根N+1或为显示遍历无限原始事实；完整统计只读原可靠聚合/有证等价派生，页内小计标本页。大组件集合只能分页/按需读，响应/执行总量有实际共同预算；既有上限为初值，超过资源不得裁掉必要未知保护或降精度。索引建议按实际原scope/对象族/排序键，SQL计划、RR、物理FK、比较规则、数据量及响应成本留工程验证；不承诺固定SQL条数或实际耗时。
5. DTO组装只取实际展示所需字段；必要原防重/隐私/内部执行证据可只返回安全引用或准确Reason，不复制原内容。输出200表示读到该实际切面而非业务准入；400结构/范围错误、409真正非法或失效游标/身份或实际读取冲突、422不适用，404有权范围当前对象/详情不可得、429/503实际暂限/不可用（有证才带notBefore）。数据库错误、查无、超时、旧响应不等业务失败/合法删除；已知缺证按200局部状态或实际错误。HEAD同等鉴权、无业务动作，不强制生成完整DTO。
6. UI普通5秒显示、SSE补读、本人刷新、重挂共享同资源预算/退避（PERF-01）；每资源最多一GET在途，参数/窗口变化取消或丢弃旧响应，后到有效变更保待重读标记。隐藏列表/详情/历史按需读，不为每行启动轮询；同一实际资源共享读结果，页面不新建跨owner聚合服务。错误保最后可信内容与真实读取时间并标当前未核；显示成功不清业务保护。原操作有限观察另按PF-49，不能通过普通刷新重开预算。前端组合P/T/S/A各自准确视图，不能把跨GET时点相等、状态文字一致当同一经济/交易证据；不自动触发POST。

<a id="pf-46"></a>

## PF-46 REAL活动周期、历史周期及冻结摘要查询

### 1. 入口与响应

| 入口 | 请求 | 响应 |
| --- | --- | --- |
| GET /api/portfolio/real-cycles | accountRef、view=ACTIVE/HISTORY必填；symbol?（固定窗口必填），cursor?、limit? | RealCyclePage：QueryMeta+Page<RealCycleListItem>，实际所读资格/历史覆盖 |
| GET runs/cycle | RunReadTarget且purpose=REAL；referencePhase?=INITIAL/FINAL、referenceCursor?、referenceLimit?（有phase才允许，默认/上限100） | RealCycleView：原周期、真实生命周期/活动资格、历史可用性、冻结摘要可用性及适用的原摘要；可选原账户观察资产页 |

复用[PF-39](LIFECYCLE.md#pf-39) RealCycleKey/RealActiveKey/RealCycleBasis及原PortfolioRealLifecycleApi.readRealCycleBasis；[PF-41](LIFECYCLE.md#pf-41)原ENDING，[PF-42](LIFECYCLE.md#real-end-snapshot) FrozenRealEndSnapshot，[PF-43](LIFECYCLE.md#pf-43)真实公共交接，[PF-45](LIFECYCLE.md#real-cleanup-summary-proof)生成/清理证据。内部读复用相同权威P逻辑，不扩展14方法组或从S控制推断。

| DTO字段 | 必填及语义 |
| --- | --- |
| RealCycleListItem | 原QueryScope、已证createAt/firstStartedAt?/endEnteredAt?/endedAt?、lifecycleRevision、原可靠生命周期分量及resultKnowledge、实际活动资格或缺证、summaryPresence、必要详情可用性及Reason。HISTORY可附实际仍存摘要的有限展示分量（初始本金、结束前权益、完整已实现净收益、NAV收益率/最大回撤各独立FactPart），不在列表装载全部摘要/份额/观察明细。ACTIVE只读实际周期头及必要状态，不复制PF-08/11/19完整资金/风险。 |
| RealCycleView.identity / initial | 准确原稳定身份、原初始化时点及原初始本金/B/target/回撤阈值、固定初始快照/计划引用及期初实际已保存参考（实际可读者）；不把当前设置当初始值；已经合法不可取的初始显示字段标可用性，不补默认。 |
| lifecycle / activeQualification | 可靠待START/已START/ENDING/ENDED与真实可能在途/未证分量分开；实际owner scope/资格修订/原操作关联、可靠终止及截止证据或缺证。不是S控制状态、当前READ/TRADE或最终动作许可。ENDED只取可靠原终态证据。 |
| summaryPresence / frozenSummary? | PF-45 PRESENT / DELETED_PROVEN / UNAVAILABLE_OR_UNPROVEN；未到可靠结束的摘要不适用（未知最终结果单列真实未知，不能宣称未生成）。PRESENT且真实可读返回原FrozenRealEndSnapshot全部冻结分量，原snapshotId/唯一endedAt/原覆盖及每字段证据；明确冻结、非当前。原账户观察为原参考摘要，默认返回两阶段各自实际观察时间/覆盖/缺证及已存原引用，不加载无限资产集合；需展开时在本GET指定referencePhase，返回原对应观察的Page<AssetObservation>（asset、实际total/free/locked及各自证据/时间），仅取原真实存量摘要。INITIAL取该实际初始观察，可靠ENDED且冻结摘要在时优先取其中原期初固定值；FINAL仅原可靠ENDED且PRESENT的期末观察，合法删除/缺证返回相应不可用，不转读当前Account余额。每页按规范asset升序、cursor绑定原scope/阶段/实际固定观察身份及最后键，原摘要删除或观察不可读时不继续伪造页；有证同页不足标原因。不为分页复制原快照或扩大留存。不得生成新冻结对象。 |
| detailAvailability / cleanup | 自有旧经济明细各实际可用范围、原已证清理效果/必要保留/缺证；仅来源于原清理/原记录，不维护独立清理进度权威。摘要存在与明细存在独立。E05当前公共待办、T原清理操作结果及A/S自身可用性由相应owner独立查询，P不声称全owner清理完成。 |

### 2. 活动与历史读顺序

- ACTIVE按本人准确稳定账户及可选准确symbol读取真实活动键及有证未可靠结束周期；排序symbol升序、原businessRunId升序（稳定比较按无损原规范）。同一准确域至多一个可靠未结束周期；若证据冲突，保冲突及实际可能owner，不任意挑最新。可靠待START、已START（含S暂停或风险限制）、ENDING仍占活动资格，结束中的有限核对/远端缺证不改变这一点。
- CREATE实际在途/未知而未有可靠run不能制造RealCycleListItem。若P可证相应稳定活动键/可能占用，返回实际已知受限范围/Reason及已有原引用（不生成任意运行ID）；仅T已存的实际本人操作结果由[TR-18](../trading/LIFECYCLE.md#real-operation-result)查。没有可靠活动行并不等可创建；只有准确集合和实际资格边界已证空闲才表达空闲知识，普通列表绝不授资格。查询覆盖不含T未证分量时明确局限，不凭P表空或当前绑定空作全账户结论。
- HISTORY按原可靠ENDED头（原endedAt降序、businessRunId升序）读取准确范围。不能因当前同symbol新周期、账户换钥或摘要合法删除替换历史scope；可靠保留终态而原摘要已合法删时可显示最小原历史身份及删除状态（不是恢复历史成绩，也不为列表额外强制保展示记录）。只显示原安全保留中有权且适用的实际记录；原清理未强制全量历史可取，不从残余公共原根重建已删除周期或永久列出墓碑。
- 点读先核准确原RealCycle及真实资格/终态；ENDING只展示当前原经济查询链接及实际未证边界，最终预览不是冻结快照。可靠ENDED且摘要存在，直接读PF-42实际固定内容：identity/time、capital、realized、remaining、valuation、outstanding、nav、bnb、accountReference、completeness。时长取原started/ended，未START为N/A；估值、实际费用、NAV及参考账户余额保截止和原可知边界。已证Q=0且适用无依价分量时按原值0；成本缺证仍未知。绝不把交还后公共余额、当前价格、新周期资金、后来费用/核清结果补到旧摘要。
- 合法摘要删除且原结束及删除证据可靠，返回DELETED_PROVEN和最小终态事实，不把摘要字段填0，不因查无重算；非已证删除、异常缺失/不可读用UNAVAILABLE_OR_UNPROVEN及实际Reason，不能与合法删除混同。 摘要仍存与可靠删除证明实际相冲突时，QueryMeta标CONFLICT、summaryPresence为UNAVAILABLE_OR_UNPROVEN，保真实冲突及必要限制，不任选一方或自行修复。已ENDED不等远端已核清或无公共责任；原生成证明及清理状态独立查询，不改变冻结值。删除竞态读到删除前一致截面允许其当时可靠数据，下一次重读及时标实际删除；旧响应不得覆盖已知后续删除或另一个scope。

### 3. 页面、数据与验收

公共首页按本人授权账户读ACTIVE摘要、按需读HISTORY；固定交易对窗口携带symbol与实际scope，旧周期进入历史只读页面。当前资金/预算/风险使用PF-08/11/19，S运行控制ST-18及T实际结束/遗留/原操作入口独立组合；不得将P摘要中的资格替代本人预览及真实最终动作许可。复用原real_cycle/cycle_end_snapshot、原活动键、必要原操作/终止及清理证据；实际同页读取、原键和结束排序索引待验，业务写0。

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| PF-46-T01 · V-01/18/20 X-13/25 | 有效本人、缺session、错Host/Origin、错账户环境 | 按共同安全拒绝，无目标存在泄漏。 |
| PF-46-T02 · V-01/18 X-13/25 | 公共多symbol与固定窗口筛选 | 窗口仅原symbol；稳定账户不随Key替换。 |
| PF-46-T03 · V-04/17/18 X-03/25 | 待START、已START且PAUSED、ENDING | 保同一活动资格，不从控制状态推生命周期。 |
| PF-46-T04 · V-05/17/19 X-03/22 | CREATE未可靠成且未知、无run行 | 不造run；有证可能占用/缺证，原T操作独立。 |
| PF-46-T05 · V-17/18 X-25/27 | 活动键空、集合不完整、冲突owner | 可信空与未知/冲突区分；不推新建许可。 |
| PF-46-T06 · V-17/18 X-13/25 | ENDING、最终预览及最终提交未知 | 不列可靠ENDED或冻结预览；保实际限制。 |
| PF-46-T07 · V-06/11/17 X-25/28 | 原ENDED、新同symbol周期及换钥/解绑 | 按原账户/scope历史可读，不重用旧身份。 |
| PF-46-T08 · V-11/17 X-25/28 | 冻结含初始/期末、交还后实际余额变化 | 原摘要不变，交还后零不替代期末。 |
| PF-46-T09 · V-11/18 X-25/28 | 未START结束、暂停/停机后结束、冻结原账户观察翻页 | 未START绩效/时长N/A；已START原真实经过时间；分页保持原观察及阶段，不取当前余额。 |
| PF-46-T10 · V-02/11 X-07/28 | 截止价格缺证、Q真实0、成本未知 | 独立可信分量及原缺证，不取当前价格。 |
| PF-46-T11 · V-08/11/17 X-25/28 | 后来成交、费更正及遗留核清 | 旧冻结摘要字面经济不变；公共责任独立。 |
| PF-46-T12 · V-17/18/19 X-22/28 | 摘要在、明细清理及未证保留 | 原摘要不变；保实际明细可用性，不称全清。 |
| PF-46-T13 · V-17/18 X-25/28 | 摘要已证独立删除且仍有明细/待办 | DELETED_PROVEN，保原终态，不重建或级联。 |
| PF-46-T14 · V-17/19 X-22/28 | 摘要查无、生成证据不足、存储不可读 | 真实未知/异常而非合法删除或失败。 |
| PF-46-T15 · V-18/19 X-22 | 同时点历史、分页间合法删除/晚到记录 | 稳定排序、原cursor继续，刷新允许补读；不称完整遍历。 |
| PF-46-T16 · V-17/18/19 X-22/25 | 清理与读取竞争、旧HTTP响应 | 单页一致，后续重读实际状态，旧响应不覆盖新删除。 |
| PF-46-T17 · V-18/19 X-18/22 | GET/HEAD/重连、DB不可用、错误会话 | 业务写/取证/创建/恢复0；正确失败或旧可信标记。 |

<a id="pf-47"></a>

## PF-47 logicalBuy、share及实际持仓详情

### 1. 入口与数据

均用RunReadTarget及共同查询保护。原对象可有未解事实，不能用显示状态决定其实际容量或交易资格。

| 入口 | 附加请求 | 响应 |
| --- | --- | --- |
| GET runs/logical-buys | view=POSITION/RESPONSIBILITY/RETAINED（默认POSITION），cursor?、limit? | Page<LogicalBuyView> |
| GET runs/shares | logicalBuyId?（有则核实际原关系）、view同上、cursor?、limit? | Page<ShareView> |
| GET runs/shares/{shareId} | 真实shareId；不接受任意原根/分配目标或自由估值参数 | ShareDetail：ShareView+实际原经济依据、实际依赖及必要可用性 |

view含义：POSITION为有证真实余量>0（含尾量）及不能排除实际持仓的受影响原对象；RESPONSIBILITY为POSITION和仍有原占用/可能到账/未清经济责任的原对象（logicalBuy未首成交可只有logicalBuy，没有share）；RETAINED为实际仍保存且允许该历史展示的原对象，不包含仅供公共防重的无关内部安全记录。查询筛选不创造新持久业务状态，未知成员不可凭Q为空或0排除；不能证明实际集合完整则标覆盖缺口（无法定位对象时不造虚假ID）。

| DTO | 字段及条件 |
| --- | --- |
| LogicalBuyView | QueryScope、logicalBuyId、原requestId?（有证原QSP请求必有）、原B、原createAt/firstFillAt、原buySnapshotRef或BT固定引用、原人工锁及修订、真实容量责任（占用/已可靠关闭/未证）与原预占/影响引用；实际毛量VWAP、同一可信P截面真实余量及双成本合计、实际持仓share数量/覆盖。无真实首Fill不造share或W；容量非持仓share数；原B不取futureBudget。 |
| ShareView | QueryScope、shareId、原logicalBuyId、原买入依据、shareRevision/经济修订、Q实际完整剩余净量、cashCost/economicCost、W实际该share毛量均价；适用有证规则下q（原全量对齐）及tail，独立未清占用/责任和人工锁来源；实际可信估值p及观察时间/覆盖、marketValue与估值未实现盈亏（FactPart）。无必要估值时不强求；确证Q0可独立得市值0，成本未证仍不猜盈亏。 |
| ShareDetail | 上述原身份及事实、原买入/退出实际分配及原经济引用/已应用分量摘要、原毛量/净量/真实成本修订、实际未解影响、已证原预占和真实数量边界、实际适用估值及历史可用性。显示必要实际原root/分配关系的有界摘要/引用，不把全部原Fill/fee、分配或历史塞入详情；必要经济明细PF-48，Trading负责实际逐Fill及fee详情。原集合超预算明确覆盖/可按需查，不假称完整。 |

主定义：[PF-12～16](POSITION.md#pf-12)、[PF-10](CAPITAL.md#pf-10)、[PF-20～26](ECONOMICS.md#pf-20)、[ShareEconomicBasis](DECISION-INPUT.md#share-basis)、[PF-19](RISK.md#pf-19)。原ShareEconomicBasis中P/C/Q/W、预计费/完整P和执行当前性不是普通列表的必取全集。S负责当前卖出绑定、固定快照详情、H、止损计划/实际触发及控制；T负责真实请求、订单、成交与fee。P只返回自有经济、可靠原中立引用和已有合法事实，不复制S状态或T事实，不把预计P（含实际适用退出费）与普通市值减成本混为一谈；现有正式[ST-19状态](../strategy/CONTROL.md#st-19)/其他原S接口提供其真实已保存计划、可证当前P及原观察时间、原因；无已证依据显示未知，不为详情发起求解、历史正式计算或新报价。

### 2. 处理及数据边界

1. 原logicalBuy列表按固定原createAt降序、logicalBuyId升序；share按原logicalBuy稳定ID升序、shareId升序（不依赖P当前经济量/价/状态排序）。若实际历史原createAt不可读且排序必需，标明相应缺口，不拿更新时间替代或无限扫描。按真实scope+Id核原主键，logicalBuyId过滤不能跨scope；列表批量读原成员/数量/双成本/必要占用和影响，点查不依赖先查列表。
2. 经济聚合严格去重：logicalBuy可有多个Fill/share，实际有持仓logicalBuy去重数与容量责任集合各自独立；原待成交及已部分成交但仍有原责任者继续表达。W与logicalBuy VWAP分别以原真实毛成交及实际分配加权，普通卖出/费用不改变买入来源；同一原B不按share重复求和。真实Q含尾量，基础资产实费已计一次，USDT/BNB费不虚减Q。q/tail仅用已保存且适用于该实际截面的合法step和原PF-26纯量化；证据不适用/缺失则未知，不取最新无关规则、缩量、自动核销尾量或推可卖。真实负量/异常独立事实照显受限，不裁为0。
3. 真实市值=Q×适用已证成交估值；未实现估值=市值−剩余完整economicCost，非现金盈利/完整预计P或回款。只使用已存真实适用价格证据及其时效/范围；无真实价格或成本显示各独立部分，最后可信值标非当前。BNB历史费价值缺证时，实际数量/现金成本可独立有证，不把economicCost猜等现金成本。实际当前未应用影响/后继未核沿PF-02/03/25保护，显示已应用分量与当前未知并存，不由GET应用差额。
4. 活动/ENDING使用其实际当前原管理范围；未可靠结束/本地提交未知时不把公共或旧可能责任当成已结束冻结。可靠ENDED只允许读原实际留存且仍具有原历史展示语义的记录（例如原截止前实际仍可证的持仓清点/历史经济），标历史及其实际时点/覆盖；不得把交还后的公共reservation/新归属、迟到新经济分量或当前价格当旧持仓。PF-45允许删除，不强制保存逐笔截止快照；原截止值无法证明或原明细不可用则如实标原因，直接使用PF-46原汇总，不从残余P/T事实重建旧成本。历史读不能成为出售、锁定、切版或恢复入口；实际可管理状态及最终许可仍由原独立合同。
5. 同一P只读截面确认原scope、对象、数量/成本与必要相关头。可证局部读取优先，完整合计须有完整成员或原可靠等价聚合；页内合计不充全周期总量。原portfolio_logical_buy/share/reservation/application及原经济/影响关系复用，实际稳定索引与批量关系读取、事务/序列化待验。无需独立持仓投影表、全账户跨币种持仓服务、永久每次展示估值或读触发成本重算。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| PF-47-T01 · V-01/18 X-13/25 | 错scope/purpose/symbol/accountRef、同裸ID | 服务端原关系校验，无串数据。 |
| PF-47-T02 · V-04/06/17 X-03/27 | 接纳未首Fill、实际可能到账及预占 | RESPONSIBILITY有原logicalBuy；不造share/持仓/firstFill。 |
| PF-47-T03 · V-06/11 X-25/27 | 一logicalBuy三Fill两share | 持仓逻辑笔数去重，容量/份额数各独立；B不乘份额数。 |
| PF-47-T04 · V-06/11 X-25/27 | 目标2、实际占用3 | 显真实3/2，不裁剪或解除原责任。 |
| PF-47-T05 · V-11 X-25/28 | 毛2@100、毛1@110分别成share | logicalBuy VWAP=310/3；share W分别100/110；无损。 |
| PF-47-T06 · V-11 X-25/28 | 普通卖出/费用更正不改买入毛量 | 原W/VWAP保持；真实量价/分配更正才改变对应值。 |
| PF-47-T07 · V-06/11 X-25/28 | Q1.005、可信step0.01 | q1.00/tail0.005，Q含尾量，不把q作可卖许可。 |
| PF-47-T08 · V-06/11/20 X-25/28 | step未知、Q未知或实际异常负量 | 不猜q/tail、零或合法性，原异常照显受限。 |
| PF-47-T09 · V-11 X-25/28 | BNB历史费值缺证、现金及净量已证 | 现金成本和Q独立可信，完整C未知，不扣两次。 |
| PF-47-T10 · V-02/11 X-07/28 | Q2、p110、C190；成本或价格再缺证 | 市值220/估值盈亏30，非预计P；缺证分量独立。 |
| PF-47-T11 · V-11/17 X-25/28 | Q确证0、成本未证；Q未证 | 仅可证Q0市值0，未知不能补零。 |
| PF-47-T12 · V-04/06/11 X-13/25 | 人工锁、在途卖单、S H/计划及当前绑定 | 锁来自原logicalBuy，T/S事实独立组合，不复制/推许可。 |
| PF-47-T13 · V-06/11/17 X-25/28 | T真实事实待应用、原根更正/影响 | 显已应用和待核分量；GET不应用或掩盖影响。 |
| PF-47-T14 · V-06/11/18 X-25/28 | 局部页及原完整聚合缺证 | 小计与完整合计区分，无N+1全扫或假全集。 |
| PF-47-T15 · V-17/18 X-25/28 | ENDED旧明细仍在，交还后新公共影响 | 只读真实留存历史，不作为当前资产/可卖。 |
| PF-47-T16 · V-17/18 X-22/28 | 合法清理后旧share查无，只有必要公共根 | 明细不可取及实际原因，复用冻结摘要，不重建。 |
| PF-47-T17 · V-18/19 X-22 | 翻页、实际晚到、并发删、游标错logicalBuy | 稳定keyset/去重，错范围拒；正常变化不固定快照。 |
| PF-47-T18 · V-18/19 X-18/22 | 隐藏详情、重复刷新、切换symbol及旧响应 | 按需有界同资源GET，业务写/求解/外部获取0。 |

<a id="pf-48"></a>

## PF-48 必要资金流、经济及NAV历史

### 1. 查询范围与接口

只读原经济合同已可靠保存且有实际展示用途的历史，非审计导出、全量账本、投资分析、普通P/H判断历史或全采样NAV曲线。原[R07](../../01-INDEX.md#joint-history)、[E04](LIFECYCLE.md#pf-42)及PF-45保留限制优先。无实际保存的显示点不插值、补算、复原或强制追加留存。

| 入口 | 请求 | 响应 |
| --- | --- | --- |
| GET runs/economic-history | RunReadTarget；kind必填 FUNDING_FLOW / ECONOMIC_APPLICATION / NAV_OBSERVATION；from?/to?（原businessAt半开）；logicalBuyId?/shareId?仅ECONOMIC_APPLICATION且核原实际关系；cursor?、limit? | Page<EconomicHistoryItem>，QueryMeta+真实历史可用性/覆盖 |
| GET runs/economic-history/{kind}/{recordId} | RunReadTarget；准确实际对象族及recordId；logicalBuyId?/shareId?仅ECONOMIC_APPLICATION且与列表相同实际筛选语义；componentCursor?/componentLimit?（默认/上限100）仅该kind必要原经济分量详情 | EconomicHistoryDetail：该原记录实际字段及必要原引用；适用分量有界Page，不在单响应装载无限集合 |

recordId为原已保存对象的稳定不透明身份（原流根/原经济根及实际适用分量对象/原NAV观察ID的可逆或可证等价准确定位，不另建映射表）；kind区分真实对象族，必须与scope/symbol及实际原归属共同解析。原修订不是新的根；只有原实际展示用途要求并实际保存独立更正记录才返回原独立记录及关联，不能把每次重送、应用修订/累计目标当新交易。时间缺证保实际可证范围，不以接收、提交或现在时间伪造业务发生时刻。原资金流与其对应经济应用可分别引用同一原根，不把两个视图相加。

| kind及实际数据来源 | 列表字段及详情 |
| --- | --- |
| FUNDING_FLOW，[PF-09](CAPITAL.md#pf-09)、[PF-17/18](RISK.md#pf-17)原合法授权及流锚 | 原AUTHORIZATION_FLOW/适用实际原资金流身份、原本人操作引用、原业务时点及分类、真实有符号F及实际原资产/来源类别（合法范围）、已证实际前后E/U/v/H_nav或合法零锚、原应用/流修订、未证原因。只显示真实发生/可靠保存的原流，不把预览、失败、归属待定、费用更正、预占释放或公共资金移动造成本金流；真实发生但缺锚可展示事实及待核分量，不补造NAV。 |
| ECONOMIC_APPLICATION，[PF-01～04](ECONOMICS.md#pf-01)、[PF-20～25](ECONOMICS.md#pf-20) | 实际原root/ComponentKey及原关联（Fill/request/share/logicalBuy/适用无Fill流）、实际业务/可知时点、已证目标及实际应用修订/必要原分量、真实已应用差额或原实际金额、待分类/未解及实际前序依据。实际买入净到账/双成本、退出量/成本结转、原币fee影响、现金本金回收/留存盈利、完整已实现净盈利按原用途及已存值分列。累计目标与本次差额明确标型，不将两者合计；未应用真实事实仅标已知引用/真实缺口，不把T逐Fill事实复制为P历史。详情按原实际适用范围分页原经济分量，必要值/关联可证；Trading事实、Account真实外部观察由各owner查询。 |
| NAV_OBSERVATION，[PF-17](RISK.md#pf-17)/[PF-18](RISK.md#pf-18)原实际观察/流锚 | 原观察/合法边界身份、实际业务时间/可知时间、触发用途、E/U/v/H_nav/DD及最大可信回撤适用证据、合法零规模及原锚、原价格/实际影响、原观察及可靠更正投影的真实区别与依据。仅原实际保存的合法观察/流边界；原历史当时知识与后来可靠替代投影分别标时点、版本和可用性，不回写旧判断，不补停机轮/行情高点；未可靠保存的普通轮不生成历史记录。 |

各字段复用原精确FactPart，不要求保存新字段用于历史；详情原引用仅可访问本人准确scope且适用的原数据。recordId无任意SQL/实体名，kind不扩展为通用日志浏览器。原实际无Fill归属更正如已可靠归入该运行且有真实展示用途才展示其P经济分量，不把当前公共外部差异全量复制给运行窗口。

### 2. 处理、留存及数据

1. 验证原scope及对象族，实际from/to为TimeUs且from<to（同时有时），同一查询仅一个kind；允许无端点仍按实际索引和有限页，不无界返回。业务日统计仍PF-19 Asia/Shanghai，真实businessAt归日，不按浏览器时区、接收或fee补录日重分；BT/Shadow时钟沿原事实，P04再核实际入口。列表businessAt降序、recordId升序，原同刻tie-break只作显示，真正经济顺序仍原证据；实际业务时间缺证不能假排序，明确未纳入排序覆盖的缺口，已知真实ID按详情读取。
2. 原经济应用根及修订从原已保存目标/差额及必要真实引用读取，禁止仅看最后余额推应用成功、按最大revision删除原根、把修订分量当重复成本。对一个root的多个关联share，只在真实分配关系符合筛选时返回其实际适用范围，不把整个跨share金额当该share；同根多组件用实际原身份及分量键稳定分页，分量归属缺证不凑齐。点读沿列表真实筛选（如有）携带同一logicalBuyId/shareId；两者同时提供须核实际归属且取交集。不带筛选为该scope下实际完整原对象（仍有界），不是列表单share小计；响应明确echo筛选/实际成员覆盖。detail组件按原稳定ComponentKey及必要原子身份升序（不依赖当前金额/修订），游标绑定同一原root、kind、scope、symbol、筛选及真实组件键，动态keyset；单次完整性与跨页无固定快照区分。原前序/实际完整总值只能读已可靠保存或有证等价聚合，不全量回放。
3. NAV观察仅返回原已存事实或可靠更正结果；E=M+Q×p−L原口径，公共BNB不计，已反映负担不重复扣；合法零规模时E=U=0但当前v不作0/0，原正v/H_nav是接续锚而非当前交易许可；非正E/v及DD≥100%等有符号真实值不裁剪。资金流前后净值、风险锁存与完整交易净利润各独立。GET不能因缺值重跑PF-18、改资金流分母、求当前P/H、构造NAV采样或风险清除。
4. 活动期必要安全数据留存责任不因只读页面改变。可靠ENDED只允许实际仍存并可证属于原历史的值，明确非当前；后来真实公共影响不回填旧收益、旧NAV、旧成本、原结束时知识。若原保留只服务公共/活动防重，不能拿该公共影响当旧成绩；没有实际显示用途不返回原内部保护细节。合法明细清理后，历史列表与详情分别按实际可用性，冻结摘要用PF-46独立读取。旧曲线和历史收益没有恢复义务；不能要求为了展示额外保存原全部观察、逐笔归档或保全历史删去的原记录。
5. 数据复用原portfolio_application、portfolio_nav、原资金流/分配及必要原关系；建议以原scope+实际对象族/业务时点/稳定键范围索引及可证同页批量读；不新增历史表、重复经济投影、通用事件溯源、收益排行、累计手续费报表、永久账户级绩效或导出任务。页面默认近100条真实记录，隐藏详情按需打开；不强制NAV绘制连续曲线，不通过图表暗示缺失历史为直线或零。业务写0，实际大数据、闭包与来源能力待验。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| PF-48-T01 · V-01/18 X-13/25 | 错scope/account/kind及裸recordId复用 | 实际原对象族与归属校验，无越权查询。 |
| PF-48-T02 · V-18/19 X-22 | 半开范围端点、同时间、非法游标 | 原业务时间筛选/稳定tie-break；非真实因果。 |
| PF-48-T03 · V-06/11 X-25/27 | 预览、失败、授权真实流、旧原流 | 只显示可靠实际流，非失败/预占/资金移动。 |
| PF-48-T04 · V-06/11 X-25/28 | 减盈利、资金增减与交易盈利 | 原真实F及类别独立，不改完整历史收益。 |
| PF-48-T05 · V-11/17 X-25/28 | 已发生原流但流前锚未证 | 保存实际事实与缺证，不以后来v补分母。 |
| PF-48-T06 · V-06/11 X-25/28 | 原目标10→12、重送12 | 目标与差额2分列，重送非新流/新盈利。 |
| PF-48-T07 · V-11 X-25/28 | 一根跨两share且选择单share、点读及组件游标 | 列表及详情同一筛选，仅实际分配范围；错筛选游标拒，不将全额重复记入。 |
| PF-48-T08 · V-11/18 X-25/28 | 逐费/资产已应用与缺历史价值 | 已知量、现金分类、完整净收益分别显示，T事实独立。 |
| PF-48-T09 · V-11/17 X-25/28 | 原NAV观察、后来可信更正、同刻先后未证 | 原时点与替代依据分开，不任选真实先后。 |
| PF-48-T10 · V-11 X-25/28 | E=U=0合法零规模或E非正 | 不除0；保原锚/真实有符号值及限制。 |
| PF-48-T11 · V-11 X-25/28 | 公共BNB价变、历史BNB费补值 | 不虚减运行NAV；完整收益按原独立口径。 |
| PF-48-T12 · V-04/11/18 X-08/22 | 无原普通轮/H记录、停机空档、原数据缺失 | 不补历史、不生成连续曲线/零值/新正式轮。 |
| PF-48-T13 · V-11/18 X-25/28 | 迟到业务日首Fill/fee更正 | 原businessAt及归日，当前统计与历史知识分开。 |
| PF-48-T14 · V-17/18 X-25/28 | ENDED之后旧费修订产生公共影响 | 旧冻结及历史投资成绩不回算，不导入当前公共经济。 |
| PF-48-T15 · V-17/18/19 X-22/28 | 清理删旧经济/NAV，保必要防重根 | 可用性准确、摘要独立，不重建历史/全量档。 |
| PF-48-T16 · V-18/19 X-22 | 大分量列表、翻页时更正/删除、真实异常 | 组件有界分页、单页准确，缺证非普通并发。 |
| PF-48-T17 · V-18/19 X-18/22 | GET/HEAD/隐藏/错误重读 | 无写入、取价、闭包、恢复、统计重建或无限扫描。 |

<a id="pf-49"></a>

## PF-49 Portfolio原本人操作结果查询

### 1. 入口、原域及DTO

GET runs/operations/{operationId}；RunReadTarget；kind=FUNDING / BUY_SETTINGS / MANUAL_LOCK / RISK_RECOVERY必填，MANUAL_LOCK另需原logicalBuyId，其他kind不接受该字段。operationId为原本人实际确认键（非previewId、requestId、当前session或新UUID）。kind和原目标只用于准确定位并验证已有原回执域，不改变原操作唯一性、规范内容比较或原键冲突语义；不得通过kind/目标切换将同原键异内容转为新命令。当前无此类已允许操作的purpose拒绝，不自动新建回执。适用原REAL/SHADOW命令前提仍各自原合同；历史查询不要求目标当前合格、活动、已START或当前TRADE/READ可用，但须真实历史身份和访问授权。

| kind / 原入口 | data实际原回执 |
| --- | --- |
| FUNDING — [PF-09](CAPITAL.md#pf-09) | FundingReceipt：原action/amount、真实实际认领/释放、流根、原资产/类别及NAV前后值/合法零锚、原结果与依赖修订（依法仍保留者）。 |
| BUY_SETTINGS — [PF-11](POSITION.md#pf-11) | BuySettingsReceipt：原实际前后futureBudget/targetCapacity、原设置修订及原结果；不返回当前配置作为原结果。 |
| MANUAL_LOCK — [PF-16](POSITION.md#pf-16) | ManualLockReceipt：准确原logicalBuy、目标locked、原实际前后锁/修订/影响范围及原结果；后来份额/卖出绑定与当前锁独立。 |
| RISK_RECOVERY — [PF-19](RISK.md#pf-19) | RiskRecoveryReceipt：准确原风险原因/当次修订、原本人确认的实际解除效果及原回执；不将当前重新锁存改写为原失败或当前可交易。 |

返回SYSTEM OperationView={operationId,symbol,scope,target,status,data?,reasons[],revision?,resultKnown}；data为原对应回执（保原精确语义与实际可用性），可附其独立receiptDetailsAvailability及原可靠引用，已证删除的显示分量不重建。不新增结果包装或状态机；原ALREADY_APPLIED/可靠重复映射原已证结果，STALE_INPUT/CONFLICT等按原明确结果/Reason表达，不改变原POST契约或把查询当重新执行。原回执事实状态和当前读到的知识/数据可用性分开：200可读原已知拒绝/未知等，202仅实际处理中/待核，resultKnown=false；真实无记录可404且不证明未成，429/503不可读取亦不判原结果。实际原结果可靠、显示明细依法删去时保原结果已知及真实可取范围；无充分原结果证据不伪造成功或拒绝。

TR-18原GET /api/trading/real-cycles/operations/{operationId}及其原生命周期/准备/结束/清理/遗留操作域按原[TR-18](../trading/LIFECYCLE.md#real-operation-result)/[TR-25](../trading/LEGACY.md#tr-25)/[TR-27](../trading/LIFECYCLE.md#tr-27)维护，P分量回执不是完整跨owner结果。不得将它们转成PF-49的FUNDING或其它kind，不在P反向查T原回执。S本人命令仍由S原结果权威；T/A入口已在 [Trading/QUERY query-common](../trading/QUERY.md#query-common)、[Account/SOURCE public-reconciliation-http](../account/SOURCE.md#public-reconciliation-http)、[Account/SECURITY security-personal-http](../account/SECURITY.md#security-personal-http) 正式定义，不由P重复实现。

### 2. 原结果读取与异常

1. 以实际原scope/symbol/accountRef及kind/目标/operationId校验原操作域与有权访问。先读实际原操作及必要回执/保护结果，在同一P只读可靠截面核原身份及已证结果；原操作可靠结果优先于后来对象删除/变化、原预览到期或当前不再满足操作条件。必要保留终态/原身份用于核归属，不能要求原share/logicalBuy实体当前仍在而拒绝可靠原结果查询。原key域已有不相容记录不以其它kind扫库找“成功”；无权不泄露。
2. 只在原真实可靠提交/原明确拒绝（或可靠NO_CHANGE）已证且必要分量及实际保护符合原合同的情况下表达对应status；部分回执、业务效果不明、实际旧执行者未证或真实头发布未证按原待核/限制。原HTTP超时后数据库暂查无、旧RC/RR无结果、线程未见、当前余额相等、现配置正好目标值均不足以证明原未成或已成。原读能取得的真实PENDING/RESULT_UNKNOWN可显示并保原键；存储不可用仅准确读取错误，保调用方未知。
3. 普通GET/HEAD不取得原操作写排他、等待并核封闭旧写路径、调恢复事务、写回执、登记来源、补应用经济或重新本人确认。真实恢复按SYSTEM原同键排他、旧路径封闭、新RC完整核结果及真实依赖，由原owner的合法恢复机制另行处理，不在查询内部调用；同一原可靠结果重复读只返回原结果。原命令同键同内容/异内容规则仍原合同，GET没有规范命令内容，不能凭查询参数作为重送确认。
4. 实际原本人命令后UI保准确原scope/kind/operationId及目标；仅按原有界操作结果观察（SYSTEM窗口规则）查原键，显示原已成/拒绝/待核与当前状态的区别。观察预算耗尽停自动观察，保原键及真实未知；普通5秒展示、SSE重连、本人普通刷新、会话恢复、换窗不重开已耗尽预算或自动发原POST/新键。本人明确查看原结果可按共同读预算读取已保存结果，不重新启动原观察/核清工作。可靠原结果返回后按需刷新PF-08/11/47/19当前视图，刷新结果不改原结果；可靠结果不等恢复交易或原保护已解除。
5. 数据只复用PF-09/11/16/19原操作回执、原规范内容与必要原确认/分量/作用域证据；原实际唯一性、与原写提交原子性及安全保留见原合同。查询DTO不返回完整本人确认秘密/CSRF/内存锁对象或其它敏感内部材料，不另建永久原结果日志/通用跨owner查询服务。历史清理按PF-45保护原结果必要证据；真实安全用途已无且原合同允许的显示明细可不可取，仍保应有原结果/防重/稳定身份；不为恢复显示复活旧对象或额外留一整份回执副本。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| PF-49-T01 · V-01/18 X-13/25 | 错scope、账户、kind、logicalBuyId及无session | 原域与访问校验，不泄露他原结果。 |
| PF-49-T02 · V-17/18 X-03/25 | 原同键不同目标/内容、GET换kind | 不变原冲突/唯一性，查域不能新执行。 |
| PF-49-T03 · V-06/11/17 X-25/27 | 原可靠调资，后来余额变化/新周期 | 返回原实际流及前后值，不改原结果。 |
| PF-49-T04 · V-04/17/18 X-13/25 | 原设置成功，后来调整/容量超目标 | 原设置回执与当前值分开，不改容量。 |
| PF-49-T05 · V-04/17/18 X-13/25 | 原人工锁成功，后来份额/锁变化 | 原目标与原影响，非当前状态或再次锁定。 |
| PF-49-T06 · V-11/17 X-25/28 | 原风险恢复成功，后来再次锁存 | 原可靠解除效果，不授当前恢复/交易。 |
| PF-49-T07 · V-17/18/19 X-03/22 | APPLIED/NO_CHANGE/可靠重复/明确拒绝 | 复用原可靠结果，原Reason与结果知识准确。 |
| PF-49-T08 · V-05/17/19 X-03/22 | COMMIT未知、部分回执、头发布未证 | 实际待核，保原键及可能责任，不冒称成功。 |
| PF-49-T09 · V-17/19 X-03/22 | 查无、网络超时、旧读、当前值恰相等 | 不能证明未成或已成，不盲换键/重提。 |
| PF-49-T10 · V-17/18 X-25/28 | 原目标已结束、清理、摘要删除、换钥 | 真实原身份/有权原回执仍可查，不复活。 |
| PF-49-T11 · V-17/18 X-22/28 | 原可靠结果、纯显示明细不可取 | resultKnown与详情可用性独立，不重建结果正文。 |
| PF-49-T12 · V-17/18 X-25/27 | TR-18生命周期/遗留/清理原操作误查PF | 拒不适用，指实际原owner；P分量不冒完整结果。 |
| PF-49-T13 · V-17/19 X-03/22 | GET/HEAD/会话恢复/重复查询 | 无恢复排他、无原写、无取证/核清、无重发。 |
| PF-49-T14 · V-18/19 X-18/22 | 原观察预算耗尽后普通刷新/SSE/换窗 | 不重开预算，保未知；明确只读原结果与显示分离。 |
| PF-49-T15 · V-18/19 X-22 | 读取失败、有效结果后当前GET失败 | 保各自最后可靠时点/原因，不用当前失败改原结果。 |

<a id="closure"></a>

## 本批联合承接及开放责任

| 原责任 | 本批落点及剩余工程 |
| --- | --- |
| J10-PRE-N01/02 | 共同身份、安全、前端组合；PF-46实际P权威，PF-47/48真实scope，PF-49原操作域。不新增P→T/S；公共首页/完整页面及接口目录J10-6。 |
| J10-PRE-N03 | PF-46～49全部；原订单/逐Fill/fee、T实际阶段及遗留详情J10-2。 |
| J10-PRE-N04/05/06 | 仅引用原A/T/S真实证据及限制，不引入任何本人安全命令、E03或灾后解除；J10-3～5承接。 |
| J10-PRE-N07/08 | 有界只读/分页、共享5秒预算、REST权威/SSE提示；不增SSE或打印需求；J10-6联合收口，原83功能1662验收及P02 539验收保护，工程均NOT_EXECUTED。 |

- J10-1-N01：真实稳定账户/用途/对象归属和原活动键覆盖、终态/曾生成/删除证据、实际原历史可用性、同库读取与清理竞争、原真实缺失/原回执安全承载待Java/PG/真实场景验证；E05-N04保持。不得因查询新设额外强制永久历史。
- J10-1-N02：实际有界分页SQL/索引/同页RR或等价、精确序列化、同页关联/分量聚合、查询资源及前端陈旧响应、实际P/A/M引用和T/S页面组合、5秒共预算、SSE缺口及打印隔离待验；J10-2/6、P04/P05及实施承接。 原J10-2/6及P04/P05设计承接已完成，真实浏览器、PG和资源证据仍待验。
- J10-1-N03：原本人操作域/回执原子性与未知、真实旧执行者封闭及原保留、原结果观察预算和会话恢复、模拟实际入口及固定用途隔离待验；J10后批/P04/P05及独立审核/正式迁移不提前开始。保R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、全部J01～J09及J10-PRE、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、targetCapacity实际表示/历史兼容及所有原开放责任。无新增R11，不提前关闭D类。

以上为实际候选功能合同；所有新验收NOT_EXECUTED。独立审核、正式迁移、工程测试及真实账户操作不在本批授权。

---

<a id="real-control-display"></a>

## REAL控制页与应用页的Portfolio窄只读接缝

原PF-39/47、ST-11/18/19职责不变。复用[PortfolioRealLifecycleApi.readRealCycleBasis](LIFECYCLE.md#real-cycle-api)及原P自有查询，不新增签名、重载、公开组、HTTP、表、业务状态或真实许可。PF-47浏览器GET不是跨模块Java入口；PF-33 FORMAL_ROUND/ACTION_RECHECK/APPLICATION_IMPACT与PF-34本人所选集合均不能冒充页面分页。以下展示用途由实际服务端调用路径确定，浏览器不能指定内部用途来绕过原入口和归属核查。

| 原值类型的兼容逻辑分量 | 必要合同 |
| --- | --- |
| RealCycleDemand.displaySelection? | 仅Strategy对准确已存在REAL scope/symbol的合法展示；服务端由原运行关系核稳定账户/environment。包含use?:CONTROL/APPLICATION与原PAGE(cursor?,limit?)或POINT(shareId)。省略use保持CONTROL原语义；CONTROL仅ST-18 FULL的PAGE、ST-19的POINT；APPLICATION须显式指定且仅ST-11的PAGE，拒POINT、错误调用用途及用途混搭。无selection保持原签名/原用途，ST-18 CONTROL_SUMMARY不请求份额。 |
| PAGE及游标 | 默认/最大100，复用PF-47 POSITION真实成员范围及(logicalBuyId,shareId)原稳定键升序；不按量、价格、S绑定或可改绑性筛选/排序。游标绑定准确scope/symbol、原账户域、use、成员范围及排序定义；CONTROL、APPLICATION、PF-47浏览器游标不可互用。保原S页/游标合同，S游标包含或有证映射P原位置和实际读修订；不能解释原位置/范围/用途或原真实失效条件成立时由ST-11按原409要求重读，不把P/S修订当全局版本或承诺跨页固定快照。 |
| RealCycleBasis.displayShares? | 仅CONTROL返回：PAGE沿原Page<DisplayShareIdentity>及实际覆盖、读取修订、缺证/Reason；POINT沿准确原share的实际归属/存在与可读性/必要原关系或真实缺证。DisplayShareIdentity仍仅scope/symbol、原shareId/logicalBuyId、成员/关系修订与可用性、必要原身份依据，不增加应用事实、S绑定、完整经济账或交易许可。 |
| RealCycleBasis.applicationShares? | 仅APPLICATION返回QueryPage<ApplicationShareFacts>，复用本文件QueryPage/QueryMeta/FactPart语义；每个实际页内成员恰有一项身份及以下独立基础分量。不同时填displayShares复制同页；该页不是selectedShareIds、ShareApplicationBasis或RoundEconomicBasis。CONTROL与无selection不读取这些额外分量。 |
| 原结果及范围 | 同一次P短只读RR/等价有证截面取得周期归属、实际页/点成员及本用途所需P事实。活动/ENDING沿PF-47当前原管理范围；已ENDED只按ST-11/18/19原合法历史观察与真实留存语义读取，不能把交还后公共归属或残余P记录当旧可改绑资产。合法删除、未证查无、无适用事实与读取失败分开表达。 |

<a id="real-application-display"></a>

### ST-11同页基础事实与资格边界

ApplicationShareFacts为P自有只读值；FactPart使用已有value/availability/coverage/evidence/实际时点/reasons，不新设持久字段。真实0、false、无责任须有证；未请求、不适用、UNKNOWN、PARTIAL和不可读不合并成空值或假零。

| ApplicationShareFacts分量 | 类型与准确来源/范围 |
| --- | --- |
| identity | 原DisplayShareIdentity，含准确scope/symbol/shareId/logicalBuyId及P原成员/关系修订。已知真实成员不得因缺少S行、P部分分量未证或不可改绑而从页内剔除。 |
| quantity / managed / buyBasis | 分别为FactPart<Decimal>、FactPart<Boolean>、FactPart<Ref>；quantity为该share实际完整剩余净量Q（含尾量），非free、可卖量q或显示舍入；managed为其实际原可管理归属；buyBasis仅既有原买入固定依据及真实关联，不读取目标策略或当前源替代原值。异常事实照存照显，不能裁负量为0；必要缺证独立标明。 |
| manualLock | FactPart<{logicalBuyId,locked:Boolean,lockRevision:Revision}>，来自原logicalBuy及可信关联；人工锁单独表达，不从份额状态或余额猜测，不因显示读取解除锁；其本身不否定其它条件齐全时的合格改绑。 |
| responsibilities | 固定分量unclosedBuy、unclosedSell、unsettledFee、unresolvedOwnership、unclearedReservation、pendingEconomicImpact，各为FactPart<Boolean>。true表示该份额真实相关未清责任/影响存在，false须有本分量准确范围的完整证据；不能把未知当false。保必要有界原责任/影响/已接收或已应用依据引用与修订，含同logicalBuy可能晚到的真实影响；不返回T私有事实全集，不把原订单终态或运输ACK单独当闭合。 |
| 页及分量读取证据 | QueryMeta表达原scope/use、成员范围与覆盖、实际P readAt/适用修订；各FactPart保自己的实际证据、时点和Reason。只是既有事实的展示投影，不返回整体可确认、可交易或任意目标的最终资格，不要求读取价格、完整P/C/W、费率求解或历史全集。 |

1. 核实际REAL原scope/symbol及当前调用用途；普通ST-11 GET可观察原合法运行/历史，不因应用写入要求PAUSED而新增“读页必须暂停”。生命周期/控制及原应用准入仍由各自权威表达，缺证不能据读成功放行。
2. 按P实际成员稳定索引取本页，再批量读同页logicalBuy、真实Q、原买入依据、人工锁及上述相关责任/影响。复用PF-47和既有P事实/已交付证据；不扫描S行发现P份额、不全仓读入后裁页、不逐行反查S/T、不经HTTP自调用、不触发取证、机会/费率/价格求解或业务写。相关责任超有界资源时保实际已知分量与缺口，不为声称完整而无限追历史，不能据被截断的空集判无责任。
3. 未选页、锁定/受限页内成员及缺S状态的P真实份额仍按同一成员口径返回。原买入未首Fill可只有logicalBuy，不为它造share；确定有合法空页须有本次真实范围证据。真实成员不可定位时标覆盖缺口，不伪造ID；整页读取失败不得作为成功空页，沿共同错误合同返回不可读，客户端保原最后可信显示而不把它当当前值。
4. S只对该P页身份批量读取自己的绑定/快照、H/止损和控制。缺S行或相关关系不可证时保留原P成员与独立已知P值，S字段无值并标UNKNOWN/原因，不补建S行、不填默认快照/H、不漏份额。能证明P/S同库一致读才声明共同读边界；否则分别保实际读时点/修订，基础资格所需一致性不足时UNKNOWN，不拼成许可。有证不合格者表达INELIGIBLE；所需P/S条件均可信且满足ST-12基础准入时可表达ELIGIBLE，不以永久UNKNOWN代替已承诺的正常功能。
5. 页面成员集合和本人selectedShareIds严格分离。GET不建立、改写或扩展选择；ST-12/13仍按本人完整明确选择重新走PF-34及实际目标、当前性、原事务，不将本页或跨页显示拼成确认依据，不将空选择解释为全部持仓。任何展示分量均不得被CREATE/START/END、ST-49、T-ACCEPT/H、原恢复/清理等写保护消费为完整资格。
6. 原ST-18 FULL/ST-19 POINT身份展示、CONTROL_SUMMARY零份额读取、原十五方法及全部正式用途保持。SHADOW的ST-11功能承诺及原验收不删除，实际同形只读接线已在 [模拟读取及APPLICATION_PAGE](#simulation-history-query) 定义，使用 [readShadowBasis](LIFECYCLE.md#portfolio-shadow-lifecycle)；本REAL追加用途仍拒绝模拟身份，不借此开启真实账户。联合验收见原PF-51-T20～23及[ST-11](../strategy/APPLICATION.md#st-11)；控制摘要仍见[ST-18窄摘要](../strategy/CONTROL.md#st-18-control-summary)。

<a id="pf-51"></a>

## PF-51 Portfolio权威变化通知（SSE）

> J10-6 DOCS_ONLY。继承[SYSTEM SSE](../../02-SYSTEM.md#sse-contract)、[窗口](../../02-SYSTEM.md#workspaces)、[资源](../../02-SYSTEM.md#resources)、[ST-59](../strategy/HISTORY.md#st-59)、[MK-06](../market/CHART.md#mk-06)、原PF-05～10/11/16/19/39～50。SSE仅提示已有权威视图可能改变，不是业务、经济、操作回执或当前许可的权威。

### 1. 入口、范围、响应

| Method / URL | 必要请求及合法调用者 |
| --- | --- |
| GET /api/portfolio/public/events | accountRef必填（准确可访问稳定账户/environment）；symbol?：公共首页可省，固定交易对窗口仅允许该symbol的实际公共依赖提示。公共资源不虚构运行scope；无已证账户时不订阅虚假账户，首页先用AC-12。 |
| GET /api/portfolio/runs/{purpose}/{businessRunId}/events | RunReadTarget：symbol必填、REAL accountRef必填，原准确稳定账户/环境/scope；SHADOW/BACKTEST须实际虚拟scope且不带真实accountRef，SHADOW按本文件实际虚拟scope订阅，BACKTEST不建立新订阅；不适用用途明确拒绝而非回落REAL。 |

cursor?与Last-Event-ID沿SYSTEM/ST-59；合法同源Host、有效session、Origin存在则精确同源，缺Origin的正常同源SSE允许，跨源证据拒；错误结构400、无会话401、错归属/无权403、不适用422、实际连接资源不足429/503（仅可证notBefore）。先核准确实际对象/原访问权和筛选，不以当前绑定重定向有权旧运行，不向窗口推送其他交易对事实再前端筛选。200 text/event-stream，event、id及data遵SYSTEM；data={symbol?,scope?,revision?,payload}，运行须真实symbol/scope，公共事件按实际非运行范围，revision为本owner实际适用修订可空（不可比较或不证不猜）。payload只含本表固定resourceKinds、有证必要原引用/范围及真实Reason；affectedRefs有界，可省并标实际范围不全，不能截断后称完整；不输出财务全量、秘密、锁凭证或命令确认依据。scope、accountRef、symbol/筛选、session发布边界和epoch绑定opaque cursor，不以字符串排序判业务先后；不建永久序列、表或新业务状态机。

### 2. 事件与权威补读（固定有限类别）

| event / 合法域 | payload.resourceKinds及实际补读入口 |
| --- | --- |
| portfolio.public.changed / PUBLIC | ASSETS / FUNDING_ELIGIBILITY / BNB；按真实影响重读PF-05/06/07（PF-06准确拟建/活动用途条件仍独立）；共享影响只能标本窗口实际依赖或必要不含他symbol的摘要。 |
| portfolio.cycles.changed / PUBLIC或准确RUN | REAL_CYCLES / CYCLE；重读PF-46实际列表或原周期；只读原资格及终态，不从通知新建/启动/释放。真实CREATE无已证run时只提示准确公共范围，不造run。 |
| portfolio.run.changed / RUN | CAPITAL / BUY_SETTINGS / POSITION / RISK；按实际影响重读PF-08/11/47/19；必要经济头及应用影响变化、未存可能影响造成不可证时提示真实待核范围，不冒称经济已应用。 |
| portfolio.history.changed / RUN | ECONOMIC_HISTORY / POSITION / CYCLE；PF-48/47/46有界重读已打开的实际资源。明细清理或摘要删除不改变其它保留事实；不从事件重建历史。 |
| portfolio.effects.changed / PUBLIC | RECONCILIATION_EFFECTS；按真实原差异/来源/根及修订重读PF-50已打开的效果资源；A观察、T归并、P应用及ACK独立。 |
| resetRequired / 两域 | {reason,currentCursor?}；按实际订阅范围使有关已展示权威资源待核，有界补读。 |

只由P真实自有经济/影响/生命周期/风险/清理等已有可靠状态及实际安全失效知识发布，不消费A/T/S事件来复制权威；其他owner各自原事实传播路径不变。无需为每分量/原根/GET/每轮普通判断发一条事件，不新增P业务写、表、公开Java方法或回执。公共BNB和共享资本变化可能影响多个运行，按实际有证依赖通知；不能缩小则让本合法范围相关视图待核，不能输出其他窗口身份或推全部禁用。普通自然时效失效即使未收到事件，也按原真实时钟/GET当前性及后端保护独立生效。源事实、原经济应用及运输ACK不是同一阶段，通知和页面不改变原根/已应用分量。

<a id="p03-stream-seam"></a>

### 3. P03共同客户端接缝（T/A复用原SYSTEM语义）

1. 初始/换scope或筛选/重连：只在有证实际同范围游标及发布边界时接续；否则实际注册本订阅、建立通知接收边界（可在完成注册后发resetRequired作建立边界提示），标受影响当前展示资源待核再GET。若GET未提供真实同范围streamCursor，不伪造游标或要求所有旧DTO改版，采用先订阅再有界读；若无法证接收边界，按未核及普通有限REST探测处理。服务端在同一实际进程订阅/通知队列边界完成登记；不等待正式事务或持业务锁跨HTTP。可能漏通知由有界当前读取纠正；不承诺消息完整或永久重放。
2. 客户端按有效session代次、owner、接口资源族、准确稳定账户/environment或安装、symbol/scope、全部实际查询条件和页/游标建立只读资源键；同义规范请求共享同资源结果/一个GET在途，详情与分页按实际不同键且受共同调度/总资源限制。一个页面代次切换不清实际资源的失败/退避；在旧范围/旧会话/已释放页面返回的响应不得覆盖新范围，关闭页只释放临时展示需求。多标签可复用同源临时展示调度能力（实际可用才复用），不要求跨浏览器绝对共享物理GET，服务端总预算仍限制所有窗口；不以localStorage持久化业务/秘密/授权。
3. 每资源维持非业务的本地dirtyGeneration及在途开始代次。有效通知按准确resourceKinds合并待重读；GET开始后到达变化保dirty，响应即使有效也只可清已覆盖且无后到变化的标记。无法比较修订、同版冲突、读取切面不足或实际失效提示未覆盖则继续待核；可证合法后继才替换旧视图，禁止以字符串大小/到达时间/heartbeat猜先后。失败保最后可信值及其原读取时点、实际原因，只有正确资源的有效权威GET更新读取成功时间；保后端独立限制及源事实年龄。一次补读不足时依共享预算再读，资源不足保待核；不追每条通知逐条GET。
4. 普通展示5s，定时/本人刷新/SSE补读/失败探测共原有界调度、退避及实际资源预算；隐藏详情/历史/未展开列表不持续读，必要可见摘要按需更新。分页保持各原接口上限与动态keyset语义（PF-05/06原最大200不被统一100改写；其他按原），非全量常驻、跨页固定快照或证明完整性。SSE断而REST成功可恢复当前读取展示，源真实限制照存；5s不是实际源时效或实测延迟。
5. 每连接候选≤128条且≤256KiB同时满足并受全程序实际内存/连接/发送预算。可合并同范围可替代提示，必须保受影响resourceKinds并集；丢失实际必要失效/epoch或不可证接续时reset或断开，若reset亦无法入队则断开，不阻塞正式轮、可靠事实、经济、真实发撤或控制。SSE排队/编码/发送在业务关键门外；可靠业务提交/保护先于对应可靠效果发布，不因通知失败回滚真实业务。未证提交/保护仅发有证待核提示，不能发布APPLIED。会话撤销/到期实际停止发送与释放连接，不延长闲置会话，不接收旧回调；新会话重新核合法范围。原MK-06必要完成根/更正/质量与ST-59打印特殊语义独立保持。
6. 原operation有限结果观察与普通刷新严格分离。SSE不是原操作结局、不刷新原观察预算；不自动轮询所有回执，不重提旧/新键。原合法观察耗尽保原ID/目标/未知，本人显式查看原结果仅只读原已存回执；显示恢复、重配、窗口复用都不启动恢复写/新取证。任何GET/HEAD/SSE无隐式业务写、行情/私有出站、解密、核清、重算、预占、清理、发撤、交易资格或操作回执写。ST-56/57等显式临时需求命令按原自己的合法语义，关页不停止后台。

### 4. 数据与验收

原P自有经济/生命周期/影响头、原事实及有界进程内订阅/队列；仅当真实已发布状态或真实保护知识变化时作提示。没有新增持久数据或跨owner依赖。真实Java/PG读边界与提交后发布、丢通知/重连/会话/并发、限额、延迟、浏览器可用性及资源均D待验。以下均NOT_EXECUTED。

| 编号及原映射 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| PF-51-T01 · V-18/19 X-22/25 | 公共多symbol与固定窗口过滤、错accountRef/环境 | 仅合法实际域；窗口不接他symbol业务；非运行不造scope |
| PF-51-T02 · V-18/20 X-25/31 | REAL/SHADOW/BT同裸ID、当前新旧周期、无可信账户 | 准确原身份，模拟无REAL账户；不支持用途拒绝；无假账户 |
| PF-51-T03 · V-18/19 | 缺session、缺Origin同源、跨源/null、会话撤销 | 合法同源缺Origin可用；越权拒，撤销停推及释放 |
| PF-51-T04 · V-18/19 X-22 | 初次GET无cursor，注册前后真实变化 | 先证接收边界再读；未证保待核；GET权威 |
| PF-51-T05 · V-18/19 | GET有证cursor、Last-Event-ID与旧URL cursor、错筛选 | 仅同范围有证接续，错范围拒/重读，不移植 |
| PF-51-T06 · V-18/19 X-22 | 读取中连续两次变化、较旧GET后到 | 保后到dirty，按共享预算再读，不能清未覆盖变化 |
| PF-51-T07 · V-18/19 | 重复/迟到事件、同版不同内容、不可比较修订 | 不按字典或到达排序；冲突待核，有证后继才替换 |
| PF-51-T08 · V-08/19 X-22/24 | A已存、T已归并、P待应用、ACK晚 | 提示实际范围，阶段不混；未应用不称已应用 |
| PF-51-T09 · V-05/19 X-03 | 业务COMMIT未知或真实保护发布未证 | 只提示待核；SSE不证APPLIED、不续原键 |
| PF-51-T10 · V-06/08/19 X-25/27 | 共享资本/BNB变化、本窗口独立依赖 | 仅真实影响或合法范围待核，不泄漏他运行，不双占 |
| PF-51-T11 · V-17/18 X-25/28 | CREATE未知无run、结束及新同symbol周期 | 公共提示无假run；准确原资格；不自动转移页面 |
| PF-51-T12 · V-17/19 X-28 | 清理明细、独立删除摘要、晚事实 | 仅实际可见旧资源失效；摘要不重建/不改冻结值 |
| PF-51-T13 · V-18/19 X-22 | 不同页、自动5s/本人刷新/SSE并发 | 同资源一在途、统一预算；实际不同键仍受总预算 |
| PF-51-T14 · V-18/19 | 隐藏重挂、参数切换、旧会话响应 | 不重置退避；旧代次/范围不能覆盖新视图 |
| PF-51-T15 · V-19 X-22 | 连接129条、超过256KiB或全局耗尽 | 两上限及全局均约束；合并/重置/断开不反压业务 |
| PF-51-T16 · V-19 X-22 | 合并异resourceKinds或丢必要失效，reset无法排入 | 保影响并集；不能证则断开并有界重读 |
| PF-51-T17 · V-18/19 | SSE断而REST恢复、GET失败、heartbeat | 仅有效GET更新时间；保真实后端限制及源年龄 |
| PF-51-T18 · V-05/18/19 X-18 | 原操作观察耗尽、刷新/重连/重新配对 | 不续预算/重提；显式原结果读仅已有回执 |
| PF-51-T19 · V-04/18/19 X-08/22 | GET/HEAD/SSE/关页 | 业务写、取证、正式轮、H/发撤0；后台继续 |
| PF-51-T20 · V-09/18/19 X-05/22 | ST-18 CONTROL_SUMMARY及FULL原默认；ST-19 POINT，省略use及显式CONTROL，对照ST-11 APPLICATION | 摘要不读份额；原完整模式字段和原验收保持；CONTROL仍仅原身份/关系，不连带读取应用基础事实；无selection原用途不变。 |
| PF-51-T21 · V-09/18/19 X-22 | P PAGE/POINT实际身份、旧scope/错share/分页；固定101份额，1项缺S行，APPLICATION/CONTROL/PF-47游标互换及模拟身份 | 真实P成员及原稳定位置，拒错域；不读S行猜P份额；稳定无并发且事实可读时100+1，缺S行成员仍在；不全仓裁页，拒错用途/游标和REAL入口模拟身份；ST-11无POINT扩展。 |
| PF-51-T22 · V-18/19 X-22 | P读失败、动态成员变化、P/S不同读边界；数量/锁/责任部分未知、责任集合超预算及已ENDED合法清理 | 真实缺证/独立时点；不填空或宣称原子许可；各分量独立，原成员不能因缺S或不可改绑漏行；有证false/0与未知分开，失败不返回成功空页，原实际游标失效按既有合同重读；不把历史当当前资产或据截断判无责任。 |
| PF-51-T23 · V-09/18/19 | DISPLAY用途试图进入FORMAL_ROUND/写保护；APPLICATION页被冒作selectedShareIds、PF-34空选择，CONTROL_SUMMARY携带份额要求 | 原签名及正式完整输入不变；展示分量不得作准入；页面不生成本人选择、不替代ST-12/13，PF-34仍只读真实选中集合且空集不扫全仓；拒用途混搭，不触发业务写/外部取证。 |
| PF-51-T24 · V-18/19 X-22 | 公共首页活动页大集合、未读摘要、读资源不足 | 有界可见摘要；未读为未知，未假全账户完成 |

[返回本模块功能与接口目录](README.md#functions)。

全部工程NOT_EXECUTED。

<a id="simulation-history-query"></a>
## P04附属｜真实模拟经济读取、页面成员与历史可用性

PF-08资本、PF-19 GET风险、PF-47持仓/份额、PF-48经济历史支持已实际初始化的BACKTEST子scope。RunReadTarget purpose=BACKTEST，businessRunId为真实子运行、symbol核原P资本/固定依据及自有实际关系，不接受accountRef或父taskId；P不访问BT/S/T私表。原未初始化子项无P资产，返回准确不可取/不适用，B详情负责NOT_INITIALIZED，不造空资产行。终态由原P永久封闭及实际不可变EndBasis（原BT终结事务）表达，原截止资本/风险/持仓/预占及经济值按原固定事实/证据读取；原尚未可靠终结保当前实际截面/未知，不能凭P空行或显示值推BT已结束。已结束RETAINED只读真实历史，缺证/未存不重建；不套REAL公共交还/遗留或安全清理例外。PF-19原统计/回撤值及真实观察覆盖、实际固定历史时点同原结果；所有写类PF-09/11/16/19恢复、PF-49本人操作不对BACKTEST新增能力，PF-46仍REAL，PF-51不要求BT新订阅。原精确FactPart、同页一致性、有界分页/只读不取当前行情、不触发经济/恢复保持。BT的终态读取与固定经济值通过PortfolioBacktestLifecycleApi.readBacktestEndBasis及原封闭结果引用，重复读不更新原值。

PF-08/19及PF-47/48/49适用于实际SHADOW原虚拟scope（symbol准确、不带accountRef），按P自有真实窄生命周期投影及实际固定依据/原成员校验，P不反查Shadow/S/T私表。待START只显示实际已有初始经济/配置；已START按原P事实，ENDING/未知真实限制；SEALED仅历史已存事实/原固定EndBasis，不能把读结果当可交易或回到当前价格；原操作历史有权可读独立于当前阶段。写类PF-09/11/16/19沿[LIFECYCLE实际早序门](LIFECYCLE.md#portfolio-shadow-lifecycle)及独立本人前提，PF-49原查询不触发写。PF-46仍REAL，Shadow周期由SH-01/14/15。
PortfolioShadowLifecycleApi.readShadowBasis使用：
- LIFECYCLE只读准确原身份/生命周期投影/原固定依据与适用epoch及Reason，不扫份额。
- CONTROL_PAGE/POINT沿原PF-47 POSITION或历史实际可读成员，默认/最大100，PAGE稳定(logicalBuyId,shareId)，POINT准确shareId，返回DisplayShareIdentity（scope/symbol/shareId/logicalBuyId/成员关系修订、实际可用性）；仅ST-18 FULL与ST-19点读，不用于正式全集。CONTROL_SUMMARY不读成员。
- APPLICATION_PAGE仅ST-11实际入口，返回原同形ApplicationShareFacts Page：准确原成员身份、实际Q含尾量、managed、原buyBasis、人工锁及真实责任分量unclosedBuy/unclosedSell/unsettledFee/unresolvedOwnership/unclearedReservation/pendingEconomicImpact，各为原FactPart，有证false才无责任；不读取/求解完整P/C/W或费率、不扫S私表。原各页真实RR/等价边界、覆盖及独立Reason，游标绑定scope/symbol/use/范围/真实键（CONTROL、APPLICATION及PF-47浏览器游标不可互换）。缺S行不删P成员，不因未核责任伪空或永久UNKNOWN；S在其owner补实际绑定/控制，显示与PF-34原所选集合严格分开。
- END_BASIS仅真实原Shadow终结准备/有权历史读取，按SH-13/15准确截止/原P实际截面、成员/修订及实际固定证据或已存不可变原结果；有界必要成员/范围，缺证不重算或报完整。真实终结后固定经济原值及可用性，不以现在价格或其它scope替。
PF-51原runs/{purpose}/{businessRunId}/events启用实际SHADOW虚拟scope，不带真实账户。原portfolio.run.changed、history.changed和准确RUN/CYCLE的cycles.changed仅真实P已提交/保护变化，CYCLE补读SH-01/15而非PF-46；公共事件不向虚拟域传播。沿原客户端有界补读，无新事件名、可靠重放、业务写或独立订阅表。

**P04-A01可用性：** 已可靠结束的旧模拟scope只有在仍RETAINED时读取实际已存历史；DELETING不提供半份结果，DELETED准确不可取并核原scope墓碑知识。PF-49原本人可靠结果及必要原操作仍可查，不将当前正文不可取当原未成；PF-51不为旧已删scope登记业务需求或发布活动事件。实际删除只由原BT/SH本人授权的[P参与合同](LIFECYCLE.md#portfolio-simulation-delete)完成，GET/SSE无删除或恢复写。

| 增补验收 | 输入 | 预期（NOT_EXECUTED） |
| --- | --- | --- |
| PF-QUERY-BT-T01 | BT未初始化/活动/终态，错symbol或真实accountRef | 精确原P值/固定历史/缺证，无资金或恢复写。 |
| PF-QUERY-SH-T01 | 待START/进行中/ENDING/终态及错scope | 实际虚拟原值及固定历史，原P读0写，拒真实账户或其他周期。 |
| PF-QUERY-SH-T02 | CONTROL/APP页/点、缺证责任、游标错用途 | 实际P原成员及FactPart，显示不作资格/选择。 |
