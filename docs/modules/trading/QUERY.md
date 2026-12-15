# Trading｜实际订单、原执行责任及遗留权威查询

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。

## 功能目录

| 功能 | 新候选HTTP（runs=/api/trading/runs/{purpose}/{businessRunId}） |
| --- | --- |
| [TR-28 实际订单列表与详情](#tr-28) | GET runs/orders；GET runs/orders/{orderRef} |
| [TR-29 原请求与真实执行阶段](#tr-29) | GET runs/requests；GET runs/requests/{requestId} |
| [TR-30 实际Fill及逐项fee](#tr-30) | GET runs/orders/{orderRef}/fills；GET runs/orders/{orderRef}/fills/{fillRef} |
| [TR-31 当前独立遗留资产及订单列表与详情](#tr-31) | GET /api/trading/legacy-orders；GET /api/trading/legacy-orders/{legacyId}；GET /api/trading/legacy-assets；GET /api/trading/legacy-assets/{legacyAssetId} |
| [TR-32 Trading原本人操作结果](#tr-32) | GET runs/operations/{operationId} |
| [TR-37 Trading权威变化通知](#tr-37) | GET /api/trading/public/events；GET runs/events（SSE） |

原J10-2 9新增GET；R13-4新增2资产GET及1个P原组只读方法，新增2实际资产动作POST见TR-24/25；原21个候选HTTP（20 POST、1 GET）继续由[TR-10/11](EXECUTION.md#manual-operation)、[TR-18～22/26/27](LIFECYCLE.md#tr-18)、[TR-24/25](LEGACY.md#tr-24)主定义。原TR-18结果入口及LEGACY域不复制。0新增POST/SSE/Trading公开Java方法或组/持久表；只在原PortfolioRealLifecycleApi追加1个必要的[PF-44遗留原保护批量只读](../portfolio/LIFECYCLE.md#legacy-protection-read)方法。真实接口总目录、SSE事件及页面联合收口见 [Trading/README functions](README.md#functions)、[Trading/QUERY tr-37](#tr-37)。

<a id="query-common"></a>

## 共同读取合同

依据[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[提交未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE数据语义](../../03-DATABASE.md#data-semantics)/[Trading数据](../../03-DATABASE.md#trading-data)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)/[ST-59](../strategy/HISTORY.md#stream-seam)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[R05](../../01-INDEX.md#joint-stop-loss)、[R07](../../01-INDEX.md#joint-history)、[R10 E02/E04/E05](../../01-INDEX.md#joint-real)。固定批准V3为d6932fe28e0678db858b5ad14aea20b545ca5d7e，原已确认替代范围之外的合同保持。

### 1. 准确目标、身份和范围

| 类型 | 传输及校验 |
| --- | --- |
| RunReadTarget | 路径purpose、businessRunId；query symbol必填；REAL accountRef必填（实际稳定opaque账户身份，后端解析准确exchange/environment/StableAccountKey）；历史按原稳定身份核本人访问权，不要求当前活动、当前Key或当前READ/TRADE。SHADOW/BACKTEST只允许自身准确虚拟scope及实际子运行，不接受真实accountRef。 |
| PublicLegacyReadTarget | REAL稳定accountRef必填；symbol可选（固定交易对窗口如有原合法入口必须传该symbol，公共Account区域可读取本人授权的多symbol当前遗留）。点读legacyId或legacyAssetId须核实际账户/环境及传入symbol；原scope仅为来源，不造公共虚拟run；不因当前未绑定或新同symbol运行重定向。 |
| OriginalRequestRef | 原scope+requestId，REAL另核稳定账户/环境/symbol及原clientOrderId关联。source为真实Candidate或原本人操作，二者不互换；拟生成ID不是可靠原请求。 |
| orderRef | 可逆或可证等价的opaque真实订单定位，REAL严格绑定RealOrderKey=exchange/environment/stableAccountIdentity/symbol/orderId，模拟绑定scope+simOrderId；解码后仍核原对象归属/关系与授权。复用TR-11单张取消orderRef语义；裸orderId、clientOrderId、requestId、legacyId不能冒作orderRef；未知发送无orderId时只有真实原请求/可能责任引用，不为之分配虚假交易所单号或新映射表。 |
| fillRef | 原真实RealFillRoot=(RealAccountKey,symbol,tradeId)或SimFillRoot=(scope,simOrderId,原合法成交观察身份)的不透明准确定位，核实际orderRef和原scope关系；同根不同orderId是冲突，不能把orderId并入真实FillRoot制造第二成交。 |
| QueryMeta / FactPart / Page | 复用PF-46～49的共同语义及SYSTEM Page/Reason。asOf为本次实际本地读取边界；来源观察/业务时间/可知时间、T事实修订/P应用及A核清修订各自独立。availability=KNOWN/PARTIAL/UNKNOWN/CONFLICT/UNAVAILABLE；每分量有实际值/覆盖/证据/原因，lastKnown标真实时点及非当前。可信0/false/空必须有证；N/A、未请求、合法删除与未知分开。QueryPage含items、nextCursor?、revision?、实际覆盖/缺口。 |
| HistoricalAvailability | 实际有权可读、可信无适用记录、已证安全移除、部分保留/缺证/不可读及不适用分别表达；仅原可靠清理证据覆盖具体范围才称已删除。不是新持久状态或逐对象墓碑。 |

本批完成REAL实际查询及E05公共遗留合同；TR-28～30的同形模拟DTO复用TR-14～17既有事实/原固定模型与实际时钟，实际模拟页面、合法固定scope及终态留存按[实际模拟查询](#simulation-history-query)；整体历史删除独立P04-A01，GET/SSE无写。TR-32仅原已允许本人卖/单撤的REAL/SHADOW；BACKTEST无该本人交易命令，不造回执。不适用用途明确422/Reason，不转读REAL或调用模拟观察推进。TR-31仅REAL。原P01同源Host/Origin、session、访问权及结构校验必经，不能从页面路由推授权；不向无权请求泄露对象是否存在、账户、原结果、游标或原身份。任何读取、错误或会话恢复不授交易许可。

### 2. 真实只读边界、精度及资源

1. Controller核结构及合法范围；T业务只读职责按真实原身份查T自有原对象及必要证据，不能从当前symbol、现Key、近似量价、最后更新或页面缓存猜原关系。先读实际可靠归属/原保护、再取实际页及有界相关记录；TR-28～30的REAL当前/历史分类复用[PF-39原readRealCycleBasis](../portfolio/LIFECYCLE.md#real-cycle-api)（按准确原scope/symbol及稳定账户的RealCycleDemand，每资源一次必要读取，不逐行调用），不得用T订单/控制/余额推可靠ENDED。原方法的实际只读事务传播按其原合同；若P独立读边界不能证与T同一截面，则分列实际读取边界及待核原因，不宣称当前分类与T整页原子一致。当前生命周期未证时只返回真实可证且有权的原事实/历史诊断及准确限制，不能标当前可交易/可靠结束；TR-32可靠原回执及TR-31原交接证据的可读性不要求当前P活动或当前绑定资格。同一页及点读组件需真实短read-only RR或可证明等价的同一截面，不能不同RC逐行拼一页。TR-31需要T与P同库真实RR只读接缝，详见其实际顺序。调用原P/A/S公开事实仅在合法范围和实际必要时使用；独立可证时点不能冒称全局原子快照。禁止跨owner私表、反向依赖和将新来源观察当T已归并。
2. GET/HEAD只读已可靠保存的业务事实及必要可证引用。普通读不触发AC-05获取、READ_HANDOFF、T-MERGE、T-ECON、ACK、外部实际资产取证、请求/取消恢复、真实写门、Claim/Permit、预占释放、风险/策略计算、清理或补历史；不取得写排他、REAL_WRITE_INTERLOCK或持事务等待网络。可按原实际范围读已有证据，但不能通过查询调用原有写/恢复路径。0新业务写、0真实发撤/私有源请求，不为GET增事实修订、收尾任务、永久查询日志或占用。已发生真实事实由原正常后端责任继续，不因页面读取失败或关页而丢弃。
3. Decimal/ExactRatio/IntegerText/TimeUs及ID无损传输；原业务时间、交易所更新时间、观察/接收/可知时间、本地提交及本次读取时间分列，不拿接收时点伪造业务时刻或因果。原价格/量/实际quote及费原值有证者直接读；可证明纯展示等价派生可用，不以显示舍入回流，不能用累计量/均价逆造Fill或用当前费率/BNB价补旧费。字段缺失附真实原因；模型外真实费/负量/异常照显实际值及受限，不裁成合法默认。原含凭据的URI、签名、密钥、原TransportMaterial、nonce/内部调用session、Permit、秘密/可重建认证材料、敏感原始响应不输出、不作日志。
4. 新分页候选默认100/最大100；实际总资源/响应字节/时限不足可少于100，给出真实部分覆盖和原因。limit+1或实际等价探测有证后续排序位置才给nextCursor；空/短页非原历史全集/当前无责任/可执行证明。普通动态keyset绑定接口对象族、真实账户/环境/scope/symbol、原关系、筛选、排序版本和最后实际排序键；只允许无损严格解析、结构与范围核验及真实不可篡改绑定（可验证opaque cursor或等价，非业务授权token）。最后行被安全清理不强制失效；普通并发增删、无关修订或真实时间补正允许本次遗漏/重复，刷新首屏重新读、按准确原身份去重。单页真实准确，不承诺跨HTTP固定快照、全量审计或强制补每条缺口。
5. 列表以实际原键范围索引及有限同页集合批读必要事实、原关系和覆盖；不按页内每订单/Fill/遗留逐次访问P/A/S，不全量扫历史后前端筛。大取消集合、费项及必要真实组件按本稿的详情参数有界读取；不另建逐记录轮询、通用展示计算平台、第二业务投影或永久快照。历史时间排序用已证原业务时间，缺时间独立排序组；非原业务顺序。具体索引、数据量、RR事务传播、字节预算、精确序列化、计划与性能D类待验；不得以削减安全/精度解决资源不足。
6. HTTP沿SYSTEM：200实际读取（允许明确缺证/部分），400结构/参数/游标非法，401/403安全，404有权范围当前对象/详情不可得（非原操作未成或未成交），409真实身份/实际数据冲突或失效游标，422用途不适用，429/503暂限/读取不可用且有证才带notBefore。对有权对象的事实冲突可200+CONFLICT及实际原因而非伪造完整结果；错误不填空、清限制或吞真实责任。202仅真实原操作处理中/待核的OperationView语义（TR-32）。HEAD同等权限，不强制完整序列化。
7. 保UX-01～04、PERF-01～03、OPT及ST-59：普通显示5秒、同实际资源最多一GET在途，自动/SSE补读、手动刷新及重挂共享预算/退避；隐藏详情按需，页离开丢过期范围响应，不让较旧响应清除已知后续修订/变化。读失败保最后可信内容和实际时间、标当前未核；不把HTTP恢复当来源恢复。REST为权威，SSE变化提示，缺口有界重读，不追逐条补偿；事件名/订阅和完整目录见 [Trading/QUERY tr-37](#tr-37)、[Trading/README functions](README.md#functions)，本节不重复新增SSE。原本人操作的有限结果观察与普通读取分别处理。

<a id="execution-parts"></a>

### 3. 共用真实执行分量（TR-28～31引用）

| 分量 | 实际主定义及显示语义 |
| --- | --- |
| acceptance | TR-05实际可靠T-ACCEPT原回执、原intent/request映射及原来源；接纳成功只证明该提交及原一份占用可靠，不是交易所受理。确证未接纳、仅候选、提交未知分别处理。 |
| dispatch | TR-08/09原Claim记录的可靠知识、实际H是否有证、原发送知识NOT_HANDED_OFF_PROVEN / MAY_HAVE_BEEN_SENT / ACCEPTED_PROVEN / NOT_ACCEPTED_PROVEN，及实际原原因/证据/时点。Claim存在不证H；本地查无不证未交接；尚未建立Claim且可靠未发生的情形只在实际已证时表达。真实发送H与Strategy追踪峰值H无关，模拟无REAL Claim/H/Permit。 |
| order / fillCoverage / feeCoverage | TR-01/02实际订单事实及外部状态、累计量/未成交量及覆盖；独立逐Fill及逐项fee已知范围、最终性、冲突/后继。订单NEW/终态等字样不是本地完整性、取消成功、经济完成或资产可用证明。 |
| cancellation | TR-11/13原CancelOperation及其独立登记/Claim/发送/结果，原单事实仍独立。三类MANUAL_SINGLE、ORIGINAL_PROTECTION_SAFETY、STOP_TAKEOVER原授权不转换；多个原取消不增加目标订单数或第二预占。取消结果UNKNOWN不等目标未成交。 |
| economicDelivery | TR-03/04实际归并、EconomicDelivery原键及factRevision、已证P接收/应用分量/原回执引用、T运输ACK及未交/待核范围。T可报告自身真实交付知识、原P回执实际证明的范围及修订；未核P当前性时不得声称P当前经济/资产/完整净利润已完成。PENDING_EVIDENCE/CONFLICT的已可靠接收与经济齐全分开，旧ACK不清新待交。 |
| closure / reconciliation | TR-12实际有证未用关闭、真实未清/已消费/未用解除/逻辑容量的原P回执引用、当前可能影响及缺证；Account原核清/来源证据及实际适用范围按原已存引用或其owner独立查询。T不由订单/ACK推P资金可用或A已核清，原可靠历史回执与当前实际影响独立；未知保真实限制。 |

上述仅组合原事实与Reason，不新增持久执行总状态、全局READY或新的恢复/交易入口。若UI需要简明提示，依UX-03从真实各分量显示处理中、部分受限或需本人处理；原Reason、真实范围及独立owner不变，不能用“完成”隐藏仍未清。

<a id="tr-28"></a>

## TR-28 实际订单列表与详情

### 1. 入口及实际数据

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET runs/orders | RunReadTarget；view=OPEN_RESPONSIBILITY/RETAINED（默认OPEN_RESPONSIBILITY）；side?=BUY/SELL，kind?为原可靠业务kind，logicalBuyId?/shareId?（原实际关联），from?/to?（原订单业务时间半开），cursor?/limit? | QueryPage<OrderView> |
| GET runs/orders/{orderRef} | RunReadTarget、orderRef；cancelCursor?/cancelLimit?（仅按需取消分量页；缺参数默认不读取消页，可用cancelLimit=100打开） | OrderDetail=OrderView+真实原请求/原授权/原事实依据与必要引用；按需Page<CancelView> |

view为读取条件而非新状态。OPEN_RESPONSIBILITY仅实际已证订单仍有效、未清、可能仍有实际未成交/费用/经济或取消责任的原对象；真实是否关闭缺证者不能因标签终态排除。RETAINED为准确原scope内有权且仍具历史展示用途的真实订单。ENDED只提供RETAINED历史（默认入口返回明确历史模式提示并要求RETAINED，不读取当前公共责任作为原管理订单）；原公共当前责任见TR-31。不能把无orderId的未知原请求放入订单列表；其真实影响由TR-29及独立QueryMeta提示覆盖，不伪造交易所订单。

| DTO | 字段及实际来源 |
| --- | --- |
| OrderView.identity | 原orderRef、scope/symbol、executionDomain、REAL原稳定accountRef/environment及原orderId、原clientOrderId及有证别名（适用），模拟simOrderId/固定模型引用；原requestId?/intentId?、原logicalBuy/share实际关联或已知范围/缺证，不假设所有订单均有QSP原请求。 |
| orderTerms / actual | 原方向、实际委托类型/时效类型、真实原price/quantity、原可靠状态及源状态、原订单业务时点/源更新时间、observedAt/receivedAt、真实累计毛成交量、实际quote/适用未成交量及各自覆盖。原固定请求条款与交易所实际事实不一致时分别列值/冲突，不覆盖原请求。实际状态原值保留；源未证不编造统一状态。 |
| stages / references | 共用真实执行分量，显示本订单的真实关联原接纳/发送（适用）、独立取消/实际余责、Fill/fee覆盖、经济交付/已证回执/未解、实际关闭及Account证据引用。必要原占用只给真实引用及实际已证范围，不把T原固定预算/未成交名义量当P现有保留或可用金额。 |
| originalBasis | 原kind、原Candidate/本人确认、原买入快照/固定配置及实际原卖出快照/BT固定配置、原固定保护依据及原量价；历史原T_eff/F_eff/S、W/B/C/q/适用阈值与H/计划/trigger只在该原授权实际保存且适用时返回已证值或可靠引用。MANUAL_EXIT无自动盈利门槛不造Candidate/目标；外单无QSP原授权不编造。 |
| OrderDetail | 上述实际字段和独立证据/修订、原requestRef、真实Fill详情入口、必要原分配关系/缺口、实际PF-32原整单保护及独立数量保护结论（已有证据才显示）与安全撤核/接管引用；当前P/C/H/止损计划或快照详情由P/S原owner读取。当前预计P仅可展示原owner实际已保存且适用依据及观察时间，不在订单GET求解或重跑策略。 |
| CancelView | 原cancelOperationId、准确目标orderRef、真实授权类别、实际固定范围/原授权证据及必要修订、原登记/结果知识、独立发送知识及当前目标事实引用、已证关闭或真实未解；安全字段不含原密钥、签名或可重放内容。每张订单可有多次历史取消，不假定每次均发出或成交/已撤；count/当前责任仅有证时给。 |

主定义：[TR-01/02](FACTS.md#tr-01)、[TR-05](EXECUTION.md#tr-05)、[TR-09](EXECUTION.md#send-knowledge)、[TR-11～13](EXECUTION.md#tr-11)、[PF-32](../portfolio/ECONOMICS.md#pf-32)、[ST-19](../strategy/CONTROL.md#st-19)。响应只使用实际原存储的完整性及关系，不要求新增永久订单详情快照。

### 2. 读取顺序与异常

1. 准确scope/symbol/稳定账户及真实OrderKey索引读取。订单成立须有实际可靠本地订单事实/有证原订单身份（例如真实Fill已证所属真实订单而头字段缺失时可返回准确有证身份和局部事实、绝不造订单头或推状态）；仅接纳、Claim、H可能发生、API响应未知或拟ID不构成真实订单。已证订单无原QSP request但确属该scope时按实际原关系展示N/A；仅查无本地请求、原关系冲突或公共外单不证明属于该scope；保可能影响/缺证，不向运行页串入其它订单。普通外部活动不纳入运行订单；真实相关占用与疑似自身未知按实际证据保护。
2. 筛选依据实际原side/kind及logicalBuy/share关系，有两个关系筛选时核其实际兼容并取交集；一单多share仅一次按orderRef去重，不按分配或Fill复制订单，不把单张全量/费用都归选中share。关联缺证或筛选依赖不可证则明确未覆盖范围，不能声称完整。时间from<to（均传时），按实际order业务建立时点；排序已证时点降序、同值orderRef稳定键升序；无时点者仅无时间筛选时进入独立未知时间组（之后按原键升序），带原因。不拿收到/更新时刻补排序业务时间；已证更正可以移动分页位置。传游标须绑定全部条件和实际排序键。
3. 同页批量读必要原request/订单、实际Fill/fee覆盖及原取消/交付状态；不强制扫描全量历史求合计。真实订单累计量、已证逐Fill合计和完整性分开；有证相容且完整才可互证实际已成量，差异/缺项保原证据。余量仅在原实际委托和必要累计/责任依据有证时按原语义显示；状态终态不强填0，STP阻止数量非Fill。对源修订冲突/后继/旧祖先沿TR-02原归并结果，不用查询自己选择最后值。
4. 点读按原orderRef核关系（不要求先访问列表）。取消详情可用本GET可选分页；cancelLimit省略且无cursor时不展开，cursor带实际订单目标及排序版本，limit默认/上限100，按原取消稳定ID升序（不证明真实因果）。只有有证原取消关联才展示，未知目标/身份保独立实际影响。取消已登记不是已撤，原自动止盈/止损接管闭包未证不能呈现替代单已合法。界面若适用原本人单张取消，使用原TR-11预览/确认；本GET不计算新confirmable或将可见按钮授实际许可。
5. ENDED读取保原历史原授权/事实和当时实际覆盖；后续有证晚到旧事实若仍有合法历史展示用途，标原业务时点、后来可知时点及当前公共影响引用，不能将其冒充冻结时知识或旧运行当前可交易状态。当前E05责任/金额以TR-31/P权威为准；不能读到旧订单不等无遗留责任。TR-26/PF-45安全删除后原明细/引用不可得按实际可用性表达，不重建已删原订单、源快照或旧P/H。原对象必要防重证据仍按安全合同保存，不因页面展示要求额外保留纯历史。
6. 数据复用OriginalRequest、ExchangeOrder/SimOrder、原事实/取消/交付、保留原关系及实际索引；建议原scope+实际时间/真实订单键和真实关系索引、取消目标键，实际SQL/RR/资源待验。无新订单状态写、跨owner聚合表或批量交易。原作用域条件及真实关闭集合不能由分页推断。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-28-T01 · V-18/20 X-25/31 | 缺session、错Host/Origin、同裸orderId不同账户/环境 | 拒绝越权；按实际原复合身份，无存在性泄露。 |
| TR-28-T02 · V-18 X-13/31 | 同symbol新旧scope、模拟与REAL裸ID相同 | 核真实scope/用途；不串旧订单或伪造真实账户。 |
| TR-28-T03 · V-04/05 X-03 | Candidate、已接纳无orderId、Claim/H未知 | 订单页无假单；真实可能责任由TR-29及覆盖提示。 |
| TR-28-T04 · V-05/20 X-03/25 | 有证真实Fill关联订单而头缺失 | 仅有证身份/局部事实，未知头字段不补造。 |
| TR-28-T05 · V-08/18 X-25/27 | 外单无request、原归属缺证或冲突 | 已证准确归属才展示；不因查无判外单或归当前run。 |
| TR-28-T06 · V-07/10 X-02/24 | 原固定卖出快照、T_eff/S与现配置不同 | 保原依据；不换现值、不求解当前P/H。 |
| TR-28-T07 · V-05/09 X-03/18 | 原请求条款与实际订单事实不一致 | 分列真实值/冲突，不覆盖原固定请求。 |
| TR-28-T08 · V-07/08 X-24/27 | 累计成交5、已证逐Fill3、覆盖未知 | 显示各自事实和缺口，不造Fill或确证未成交2。 |
| TR-28-T09 · V-05/09 X-03/18 | 终态但费用/取消/应用未清 | 各分量独立，仍实际未清，不推可用/关闭。 |
| TR-28-T10 · V-09/10 X-04/18 | 多个取消、登记成功、撤中成交 | 同一原订单；取消及目标事实独立，不重复预占。 |
| TR-28-T11 · V-09/10 X-04/24 | PF-32整单保护或数量保护未证、R05旧责任未清 | 保真实限制，不生成新撤核/替换许可。 |
| TR-28-T12 · V-07/18 X-24/27 | 订单多share，筛单share及不相容logicalBuy | 原关系过滤且订单仅一行；不重复/错归金额。 |
| TR-28-T13 · V-18/19 X-22 | 时间端点、同刻、原时间缺证 | 半开及稳定键；缺证独立，不用接收时刻冒充。 |
| TR-28-T14 · V-17/19 X-08/22 | 分页间迟到、时间补正、游标行删 | 动态keyset接续，刷新可重读；不要求固定快照。 |
| TR-28-T15 · V-18/19 X-22 | 错游标范围/筛选、大取消集合、隐藏详情 | 有界且单页准确，取消页按需，错绑定拒绝。 |
| TR-28-T16 · V-17/08 X-08/27 | ENDED仍有公共遗留、晚到旧事实 | 历史和后来知识/公共责任区分，不改变冻结成绩。 |
| TR-28-T17 · V-17/19 X-08/22 | 原P生命周期缺证、旧详情安全删除、异常缺失或读取失败 | 实际可用性/原因独立，不冒称可靠结束或当前可交易，不重建或推无责任。 |
| TR-28-T18 · V-18/19 X-18/22 | 5秒刷新、旧响应、SSE/HEAD/重挂 | 同资源一GET及共预算，不取证、发撤、恢复、清理。 |

<a id="tr-29"></a>

## TR-29 原请求与真实执行阶段

### 1. 入口与数据

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET runs/requests | RunReadTarget；view=UNRESOLVED/RETAINED（默认UNRESOLVED）；side?/kind?、logicalBuyId?/shareId?、from?/to?（原可靠接纳业务时点）、cursor?/limit? | QueryPage<OriginalRequestView> |
| GET runs/requests/{requestId} | RunReadTarget、准确原requestId | OriginalRequestDetail：真实原固定请求、原接纳、发送、实际原订单引用及独立阶段证据 |

UNRESOLVED为实际已可靠建立的原request中仍有未清/可能发送/取消/费用/经济等实际责任或该范围的关闭不可证者；不能因无远端单号排除。RETAINED仅实际留存原请求且有权、有展示用途。ENDED只读RETAINED；E05当前责任见TR-31。仅Candidate、拟ID或T-ACCEPT未知时不造已接纳请求行。若有原可靠候选/本人操作引用及实际未确定接纳责任，QueryMeta提供准确未证范围/有权真实引用（有界，非假行/假requestId），按ST-52/53候选历史或TR-32本人原键读取；已证原request可靠存在但其它字段缺证可展示局部原对象。

| DTO | 实际字段及限制 |
| --- | --- |
| OriginalRequestView.identity / terms | 原scope/symbol/executionDomain、requestId/intentId、AcceptanceKey的实际source类型及candidateId或manualOperationId（恰一）、原固定side/kind、原LIMIT及IOC/GTC、精确price/quantity、原规则/版本/实际固定业务依据、原clientOrderId（REAL）、原固定关联logicalBuy/share/原一份reservation引用及原真实接纳时点/修订。不是当前拟价、当前配置、原预算可用或新许可；模拟只原固定模型及自身原身份。 |
| acceptance / dispatch | 原可靠T-ACCEPT结果及原回执；原Claim实际可靠状态/原提交未知、H真实知识（如有证）、TR-09四种发送知识及真实响应/封闭证据与Reason。若可靠没有尝试与已Claim但H未知分别呈现，不从Claim查无或进程重启推未发；非REAL字段N/A。 |
| actualOrder / closure | 真实有证orderRef、原clientOrderId及有证别名、实际原Order状态/覆盖引用；无orderId时保准确原可能责任，不能用虚拟ref调取消。原取消结果及真实关闭、P实际应用/运输ACK、Account已存证据及其可用性按共同分量表达。 |
| OriginalRequestDetail | 上述及真实原固定授权、实际原确认/原规则/原经济/原保护的必要可读字段或原引用，原候选/快照及相关原请求/事实/回执，真实原未交/可能影响及具体缺证；只输出安全业务内容，不返回原完整敏感payload、H签名或Permit。对原真实止损接管，区分旧请求/原取消及后续独立新合法止损请求，不把条件可行或取消登记当新单成立。 |

主定义：[TR-05](EXECUTION.md#acceptance-input)、[TR-08](EXECUTION.md#n1-types)、[TR-09](EXECUTION.md#send-knowledge)、[TR-12](EXECUTION.md#closure-evidence)、[TR-13](EXECUTION.md#takeover-contract)、[TR-14/15/17](SIMULATION.md#tr-14)。本功能只读原acceptance/outcome证据，不调用acceptOriginalRequest/executeOriginalOnce/recoverOriginalOutcome或reconcileOriginal/observeTarget，不另建接纳任务队列或阶段日志。

### 2. 实际阶段读取

1. 以准确scope+requestId查实际原请求及原AcceptanceKey/真实可靠回执；原来源唯一、固定原内容及clientOrderId不可复用。原接纳结果未知但有部分行不显示APPLIED/ACCEPTED；若尚不能证明原请求可靠存在，只返回实际原未证范围/引用。已可靠接纳的原结果即使后来失败、候选过期、原配置改版或终止仍保持；同键可靠回执不得由当前数据重建。
2. 分页条件及排序与TR-28共同约定：原可靠接纳业务时点降序、requestId升序，同值仅展示；缺时点独立未知时间组，传时间范围时标未覆盖缺口。logicalBuy/share用真实原关联筛，不把同scope所有份额当本笔。仅实际可读的原记录及必要关联可有证批量读，原关闭集合不足要显真实缺证。
3. 已接纳而确证未交接，保原实际NOT_HANDED_OFF_PROVEN及真实封闭/已存原未用释放状态；不制造外单或重发。同一原唯一Claim COMMIT未知不能产生Permit；Claim存在但无H证明仍可能发送。NOT_ACCEPTED_PROVEN仅原真实响应与适配确证未受理；后续权限错误、一次-2013/404、空活动订单、超时或预算耗尽都不能倒推原未发/未受理；ACCEPTED_PROVEN也不等已成交，未知orderId先保准确原clientOrderId/可能关联。真实后证同一订单补原映射，不新增request/Claim，查询不写映射。
4. 读取实际已存T-RECEIPT/TR-03归并、P回执与T-ECON/ACK、TR-12原关闭的真实分量；已证未用释放及其它未清独立，零成结束不等容量关闭，实际未消费和P固定保留不由T重算。原真实影响尚待Account覆盖、Fee/前序/归属或P闭包时保Reason，不把实际未核标失败或已完成。P当前经济及A核清由原owner独立读，不从同一字符串状态推全局当前性。
5. 模拟同形读取实际原acceptance/原simOrder/观察结局，不引入REAL发送知识、交易所单号、历史补撮合或真实权限；原观察真实业务时点、固定模型及合法目标由TR-14～17唯一决定，现行入口/编排见 [Backtest/EXECUTION bt-16](../backtest/EXECUTION.md#bt-16)、[Shadow/EXECUTION sh-08](../shadow/EXECUTION.md#sh-08)、[Trading/SIMULATION trading-backtest-execution](SIMULATION.md#trading-backtest-execution)、[Trading/SIMULATION trading-shadow-execution](SIMULATION.md#trading-shadow-execution)，不借本功能重新启动历史槽/Shadow。
6. 历史清理保TR-26/27及PF-45安全记录和原回执，原实际不可复用及必要关联绝不删除/重领；历史点读缺失时按实际可用性，不从残余Claim或最新配置重建原业务正文。数据复用原intent/request、Claim、原回执、订单/取消/真实交付与关联证据；候选索引scope+requestId/原时点、原键及order映射，实际DDL/SQL/读取与旧路径竞争D类待验。前端按UX-03显示真实阶段/未解，不能用阶段标签启用自动交易或重试未知。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-29-T01 · V-04/05 X-03 | 候选未接纳、拟ID或接纳提交未知 | 无虚假可靠request行，保真实原未证范围/引用。 |
| TR-29-T02 · V-04/05 X-03 | 已接纳且可靠未交接、仍未清未用 | 原接纳和未用关闭分开，不造order/补发。 |
| TR-29-T03 · V-05 X-03 | Claim COMMIT未知 | 保真实可能责任，不重领Permit、不猜未发。 |
| TR-29-T04 · V-05 X-03 | Claim存在但H无证、旧进程退出 | 可能已经发送，不证明实际H或未H。 |
| TR-29-T05 · V-05/20 X-03/25 | H后404、超时、空活动单、预算耗尽 | 不证明未受理，不新键/重试发送。 |
| TR-29-T06 · V-05/20 X-03/25 | 原确证未受理、后来另一权限错误 | 仅原适配有证分量；后来错误不倒推原结果。 |
| TR-29-T07 · V-05/08 X-03/27 | 受理已证但无orderId、后来有证关联 | 保原clientOrderId及同一原身份；不造单、不写映射。 |
| TR-29-T08 · V-05/09 X-03/18 | 取消已登记或未知、订单仍部分成交 | 分别显示取消、发送、实际订单及未清。 |
| TR-29-T09 · V-04/10 X-02/03 | 同候选可靠接纳后过期、配置变更 | 原固定量价/原依据/原回执不改，不重新接纳。 |
| TR-29-T10 · V-09/10 X-04/18 | R05条件可行、旧取消已登记、新止损未接纳 | 旧责任/原取消/新合法请求独立，不造新止损单。 |
| TR-29-T11 · V-06/08 X-27 | 原零成终态、确定未用释放但logicalBuy仍占 | 仅真实P回执分量，不推容量/可用释放。 |
| TR-29-T12 · V-07/08 X-24/27 | T-MERGE可靠，P待交、旧ACK、新修订 | 各准确版本及接收/应用/运输分开，旧ACK不清新。 |
| TR-29-T13 · V-08/20 X-25/27 | 原A核清过期或未证、P原结果已成 | 不宣称当前核清/交易许可，不触发真实获取。 |
| TR-29-T14 · V-12/18 X-17/31 | 模拟原请求/观察；错REAL身份参数 | 只模拟合法事实；无Claim/H/真实源或新模拟推进。 |
| TR-29-T15 · V-18/19 X-22 | 错scope/requestId、关系筛选、同刻和缺时点 | 原关系及稳定排序准确，缺证非空，不串域。 |
| TR-29-T16 · V-17/19 X-08/22 | 旧请求正文合法删、保原Claim/不可复用 | 详情不可取，安全证据保持，不从Claim重建原正文。 |
| TR-29-T17 · V-05/17 X-03/18 | 原未知后GET、会话恢复或旧响应覆盖 | 保真实原键/状态，0恢复/Claim/Permit/发撤。 |
| TR-29-T18 · V-18/19 X-22 | 分页增删、晚到/隐藏详情/读取错误 | 同页真实范围、共享预算、不无限全扫或假完整。 |

<a id="tr-30"></a>

## TR-30 实际Fill及逐项fee

### 1. 入口与字段

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET runs/orders/{orderRef}/fills | RunReadTarget、准确原orderRef；from?/to?（原Fill业务时点半开）、cursor?/limit? | QueryPage<FillView>；该实际订单已证逐Fill覆盖/原订单观察与未证关系 |
| GET runs/orders/{orderRef}/fills/{fillRef} | RunReadTarget、orderRef、真实fillRef；feeCursor?/feeLimit?（默认/上限100） | FillDetail=FillView+真实原费项Page<FeeItemView>及实际原覆盖、修订/归属/交付证据 |

不要求原订单头所有展示字段存在，但须实际可靠证明orderRef、准确scope及该真实FillRoot与订单关联；原头安全清理后仍可读合法留存的实际关联，未证则不返回他单Fill或以当前周期替代。缺订单身份时不造路径，TR-29/TR-31表达真实可能责任。原归属待核/原同根order关联冲突按实际影响及缺证范围展示，不强行归某订单或填入两张单。

| 类型 | 实际字段及条件 |
| --- | --- |
| FillView | fillRef、真实根及准确原orderRef/orderId（REAL适用）或simOrderId/合法观察引用、scope/symbol/执行域、side、实际毛基础资产成交量、真实成交price、实际quote及原业务时间/精度、观察/接收/可知时点、sourceRef及factRevision、真实关联/归属及已证范围。REAL根以tradeId真实唯一域核验；模拟原全成事实只有真实合法观察，不给零成生成Fill。 |
| feeSummary | 同一Fill原币已证实际总额/已知小计按asset分列（仅覆盖关系有证、不重叠才聚合）、各资产实际覆盖/完整性、最终性证据及冲突/缺费币/缺数量。没有可信总额就保已知分量与真实未知，不将列表页fee总和充完整值；不跨币相加、不折算预计费或当前BNB价。 |
| FillDetail | 真实原Fill及原实际业务值/修订/冲突或有证后继、原关联/分配引用及实际可用性、按需有界费项页、实际原费用覆盖关系；原T-MERGE、P接收/应用/消费的实际已存引用和T运输ACK、各自修订与未解范围（共同分量）。成本、实际净到账/完整利润、历史Fee等值、资金分类由PF-20～25/PF-48主定义，T不计算第二套。 |
| FeeItemView | 原feeItemKey（FillRoot内稳定，真实源无ID仅用有证语义键）、feeKind、asset?/amount?（无损带符号原值）、sourceRef/sourceRevision、businessAt及实际时间精度、coverage=TOTAL/COMPONENT/其它原已证含义、completeness=UNKNOWN/PARTIAL/KNOWN/CONFLICT、实际最终性及revisionEvidence/有证覆盖或替代引用。负费/退款及额外资产收费按原事实；同覆盖总/分项并存不相加，无法判重叠保实际不完整/冲突。无原可读键的未解项只返回真实缺证范围，不造随机费项。 |

主定义：[TR-01](FACTS.md#tr-01)、[TR-02](FACTS.md#tr-02)、[TR-03/04](FACTS.md#tr-03)、[PF-01～04](../portfolio/ECONOMICS.md#pf-01)、[PF-20～25](../portfolio/ECONOMICS.md#pf-20)、[PF-48](../portfolio/QUERY.md#pf-48)。只读真实原费原币及其事实修订，不要求保存完整逐修订展示日志，不重做历史估值。

### 2. 处理、覆盖及数据

1. 先核合法原orderRef及真实scope，再按已可靠原FillRoot/真实order关联读取。REAL同一tradeId准确账户/环境/symbol根唯一，真实同根不同orderId保冲突证据及受影响范围，不按订单键生成两个Fill；未证关联不在某张单中作为完整成交。源重复、旧祖先不新增列表项或回退当前可靠factRevision。补全/更正依实际TR-02已可靠结果，显示真实当前原值及原可知/替代依据；没有实际保存的旧版本不重建。需要诊断冲突时只返回有权原实际可用证据及安全引用，非无界原始报文。
2. 实际时间范围from/to按Fill businessAt半开；排序已证业务时间降序、真实根稳定键升序；无业务时点组/筛选缺口按共同规则，不用receivedAt决定成交先后。同刻业务先后若未证，不能用分页排序推进经济或证明完整。按实际原订单键及根批读，原Fill合计若仅本页则明确小计；原真实完整已证集合才给全单合计。订单累计量、均价、STP数量、预期IOC和订单终态均不生成Fill。
3. 费项页按原feeItemKey及实际稳定子身份升序，游标绑定orderRef、fillRef、真实scope及费项实际范围，不能跨Fill/订单。只返回有证实际原项/覆盖及必要冲突、已证原币数值；保同币总额和分项的覆盖语义，只有独立可证分量才相加。已证完整0费与无费项/源字段缺失不同；未知费币或数量保护真实可能影响，不能猜USDT/BNB或0。模型外买/卖费、真实负费与退款照显真实值及依据，不按普通正常收费场景裁剪。
4. 若历史BNB费值缺证但原币有证，可显示原币已知而不冒称完整净收益；混合实际fee各资产独立。T只呈原实际quote/毛量/费及可靠来源，P负责净基础资产、双成本、真实费用价值、实际收益/资金/NAV；P应用引用对应准确root/ComponentKey与factRevision/consumedRevision，不因T存新费或收到ACK宣称经济齐全。详情只读，不触发回补来源、价格请求、经济差额或重新解释原费用。
5. ENDED及实际安全清理按PF-45/TR-26原规则，仅原留存且有展示用途的历史事实。晚事实沿原根的公共影响不是冻结旧收益；显示后来证据需真实标时点和归属，旧截止冻结内容不改。明细查无、实际删去及读取失败/安全留存分别表达，不重建完整历史或以公共残余费记录当旧收益。原安全保留足以防重并不承诺有完整历史页面。
6. 数据复用Fill/fee及原事实修订/证据、订单关系与经济交付；原RealFillRoot唯一保护不因展示索引改变。候选索引真实订单→FillRoot、业务时间及稳定键，fee按root+feeItemKey；组件查询和真实单页一致性及巨大费用/来源异常、精确表示/资源待工程验证。普通详情不单独下载完整原始来源/跨账户所有交易，不新增fee报表、永久逐笔归档或实时估值流水。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-30-T01 · V-18/20 X-25/31 | 错原账户/环境、symbol、scope及orderRef | 实际权限和复合根核验，不串数据。 |
| TR-30-T02 · V-07/08 X-24/27 | 同tradeId同根不同orderId | 冲突、实际未解，不造两成交根。 |
| TR-30-T03 · V-07/08 X-24/27 | 重复、旧祖先、可靠补全及更正 | 真实可靠factRevision及原值依据，不新增假Fill。 |
| TR-30-T04 · V-07/10 X-24/27 | 累计量/均价/STP、IOC预期和零成终态 | 不能逆造逐Fill；仅实际事实。 |
| TR-30-T05 · V-07 X-24 | 实际quote与近似p×g不同，原异常数量 | 真实源值/覆盖不裁剪，精确传输。 |
| TR-30-T06 · V-07/20 X-24/26 | 完整0费、fee字段缺失、币种或金额未知 | 独立可信0与未知，不猜零费或默认币。 |
| TR-30-T07 · V-07/20 X-24/26 | 总commission10与覆盖分项4+6 | 同覆盖只计10；未证重叠不宣称完整20。 |
| TR-30-T08 · V-07 X-24/26 | 多个实际独立fee及不同资产 | 同币且有证互斥才聚合；不跨币相加。 |
| TR-30-T09 · V-07/20 X-24/26 | 真实负费、返还、模型外收费 | 原带符号值及实际证据，非普通预计费。 |
| TR-30-T10 · V-07/11 X-24/26 | BNB原币有证，历史等值未证 | 原币可信；完整利润未知由P，不用现价补。 |
| TR-30-T11 · V-07/08 X-24/27 | T新fee修订未应用、旧P回执/ACK | 只原范围和修订，不宣称新经济完成。 |
| TR-30-T12 · V-07/08 X-24/27 | 同刻业务先后未证、receivedAt不同 | 稳定展示次序非经济先后，不推进应用。 |
| TR-30-T13 · V-18/19 X-22 | from/to端点、未知业务时间、游标末行删 | 半开及动态keyset，未知范围明确。 |
| TR-30-T14 · V-18/19 X-22 | fee组件翻页、错fillRef/orderRef或原范围 | 真实组件键及绑定，单页准确，错域拒。 |
| TR-30-T15 · V-07/19 X-24/22 | 费项页仅部分、同总额与分项 | 页内小计非完整；实际资源缩页/覆盖理由。 |
| TR-30-T16 · V-12/18 X-17/31 | 模拟真实全成/零成与REAL混用 | 仅合法模拟根，无真实tradeId、零成无Fill。 |
| TR-30-T17 · V-17/08 X-08/27 | 旧明细删除、迟到旧费/当前公共影响 | 合法留存与新公共影响分开，不重建冻结旧收益。 |
| TR-30-T18 · V-18/19 X-18/22 | 普通详情刷新、GET/HEAD/SSE、失败 | 无外部获取、历史估值、经济差额、清理或全量扫描。 |

<a id="tr-31"></a>

## TR-31 当前独立遗留资产及订单列表与详情

### 1. 入口、原对象与响应

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET /api/trading/legacy-orders | PublicLegacyReadTarget；symbol?、side?（原可靠方向）、cursor?/limit? | QueryPage<LegacyOrderView>；仅实际当前必要待办，准确账户/环境及实际范围 |
| GET /api/trading/legacy-orders/{legacyId} | PublicLegacyReadTarget、准确legacyId；symbol?（若传必须一致） | LegacyOrderDetail：当前待办及实际原事实/真实P原保护分量、原当次责任及真实核对引用 |
| GET /api/trading/legacy-assets | PublicLegacyReadTarget；symbol?、cursor?/limit? | QueryPage<LegacyAssetView>；P真实独立遗留资产，不要求T待办 |
| GET /api/trading/legacy-assets/{legacyAssetId} | PublicLegacyReadTarget、准确legacyAssetId；symbol?（若传必须一致） | LegacyAssetDetail：当前实际原币归属、保护及必要已存关联订单摘要 |

原Account公共区域入口不建立Account→T/P后端依赖；T唯一当前独立遗留订单owner，P唯一独立遗留资产/实际公共资源/固定保留及经济权威；无挂单资产不虚造T待办，A唯一真实来源及核清。依据[TR-23](LEGACY.md#tr-23)、[TR-24](LEGACY.md#legacy-user-contract)、[TR-25](LEGACY.md#tr-25)、[PF-43](../portfolio/LIFECYCLE.md#pf-43)、[PF-44](../portfolio/LIFECYCLE.md#pf-44)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[E05](../../01-INDEX.md#joint-legacy)。不提供完成历史列表、全账户外单浏览、批量处置或任意外单发撤改；独立本人操作沿TR-24/25。

| DTO | 必须表达 |
| --- | --- |
| LegacyOrderView.identity | legacyId、稳定原责任身份、准确REAL accountRef/environment/symbol、不可变原scope来源值、responsibilityOrigin及独立交接或新SELL接纳证据、原endedAt、原requestId/clientOrderId?及已证orderId/orderRef?、实际当次责任revision及必要真实成员/原回执引用。未知发送无真实orderId时保实际原请求；真实后继以同一有证原身份及当次修订区分，不因当前运行替换来源。 |
| order / stages | 原side、原固定委托量价/类型、实际已存成交/真实未成交/状态及覆盖、可能发送知识及原取消/未解原因、必要实际费用/经济应用/核清及原引用，遵循共同真实分量；读取已迁属独立真实事实及必要共享依据，不要求原周期、旧明细或原摘要存在。旧摘要删除、无当前活动周期/无当前READ不自动消除遗留。 |
| originReference | 真实原交接或新独立SELL原接纳时保留值/资产及原实际引用、原确定时间/实际覆盖（可读才有）；只作历史原交接/接纳事实，不充当前额度。 |
| protection | [PF-44批量只读](../portfolio/LIFECYCLE.md#legacy-protection-read)真实当前原P分量：逐asset/component实际固定R或无固定保留的有证语义/UNKNOWN、原消费与可靠解除、独立D/待核影响、实际L及有证同一责任重合I（仅实际可准确定位时）、P头/分量修订、原应用/消费、真实独立遗留资产legacyAssetId及其实际归属关联（多订单共同资产不重复计量）、剩余责任及实际公共资源保护的必要证据/限制引用及实际覆盖（按原PF-44有证范围返回，不按历史资金来源分类，不计算新周期可授权量）。分量不可归到单笔时不按比例分摊公共locked、余额或额度；不把P未知补成0/原交接额，不用T当次名义余量重算。 |
| LegacyOrderDetail | 上述及实际有证关联原订单/请求/取消、当前当次成员/必要原应用及未清证据、真实历史可用性，已有原本人reconcile/ADJUST/COMPLETE/CANCEL_ORDER/CANCEL_UNSENT及相关资产实际操作引用及已存结果知识/真实观察边界（适用有权且可读）；原获取进度/核清由A权威查询或原TR-24实际回执引用，J10-4补实际本人入口，不假称T查询会取证或刷新。只返回必要有界摘要/原引用；完整逐Fill/fee沿原可访问关联TR-30，若旧明细不再可取保真实原因；不另建公共逐笔成交账。 |

原P保护读返回的是当前已可靠保存的本地权威分量，外部观察是否真实当前及相关完整性仍分别标明；显示R=60、实际已证L=40不推自动可释放20。P当前固定R、已消费/独立负担、外部L、同责重合I、其它公共/活动/独立遗留责任、实际归属及公共可用量独立；真实占用并集以PF-10/PF-44为主定义，实际新周期初始化可用量以PF-05/PF-40为主定义。T不重新计算、跨行求和重复占用或凭当前单笔保护读推断新周期可授权额；已可靠释放资产按实际归属成为普通公共资产，不附历史来源用途。

### 2. 实际顺序及同库短读取接缝

1. 验证本人准确公共账户范围、symbol筛选及目标。只读实际当前legacy_pending_order，按原stable legacyId升序（不以可变状态、保留额或新证据时点排序）；游标绑定公共账户/环境、symbol/side及排序键。方向缺证在无side筛选时可显实际未知，筛选时标覆盖缺口。点读无需先查列表；本次当前对象确证不存在时404（原可靠结果另查TR-18 LEGACY域），实际数据不可读/覆盖未证不冒称空。无可靠已结束交接或真正后继的对象不能被查询新建/补建。
2. T开启普通同库短read-only RR，在同一实际截面读取本页/单项的稳定原责任、真实当次修订/成员及原交接/后继依据、原P reservation/component或真实原负担/影响引用，实际必要T事实及已存证据。固定本页准确去重主体（最多100，实际预算可少；空页不调用P）；完全相同的原主体/当次修订/实际P引用才去重，有真实别名或引用冲突按实际范围保留而非猜合并。为读取P经济字段最多调用一次原PortfolioRealLifecycleApi.readLegacyProtectionViews(LegacyProtectionRead)，不向P提交自由筛选的账户全集/应锁集合/ADJUST或COMPLETE动作/预览/本人操作号或假核清work。P输入为真实后端已校范围及中立原身份、实际原引用和当次责任证据；P独立验证自身独立遗留/实际公共归属、原引用及匹配性，不能把T传入金额当P权威。
3. P在同一真实RR中批量读取自己原已可靠保存的当前实际保留/消费/独立负担及必要证据，返回每个真实请求主体的准确对应结果及自身修订、覆盖/Reason。T核真实返回的稳定原身份、当次关联、原引用与实际读取边界。P实际匹配/覆盖未证或关联冲突时，独立真实T字段仍可显示，P受影响字段UNKNOWN/CONFLICT；只在有证匹配时显示实际P值。不能以T交接金额、旧P回执、当前资产合计或另一责任的金额代替；同一公共影响涉及多个待办时只显示各自有证对应和共享影响引用，不重复计入。实际外部L及必要来源覆盖的当前性依原AC-03/07真实requestStart等适用规则，P本地读取时间不能刷新源时效。无原reservation但P有证真实独立D/UNKNOWN的原责任仍显示，不强制造正R或虚假T-ACCEPT。
4. 实际同一数据库read-only RR事务传播、P参加caller连接/截面须工程证实（禁止REQUIRES_NEW、异步、事务外缓存补页及跨owner私表）；同页T/P共同截面不可证明时，不宣称组合一致。若真实读取失败导致事务无法继续则有界退出并返回实际503/读失败；允许已可靠完整读到的独立T分量以真实单独截面及P不可用返回PARTIAL（不得把不同截面拼作同一），不以回退后旧额度冒充当前。不能为达成组合一致持真实写门、获取写锁、等待网络或扩大读取到全账户全部原责任。无全账户完整性或最终确认保证。
5. 原reconcile为显式TR-24本人POST，原P调整/完成为独立原预览及TR-25本人确认；GET只显示当前真实待办、必要原因与已有证据引用，不调用prepareLegacyResolution、commitLegacyResolution、readActualResourceBasis虚构动作、获取、比较、修复或释放，不返回新的确认摘要、应锁集合、候选调整目标或可执行授权。普通列表不运行每笔完整预览或后台核对；按钮按UX-03进入原合法流程，原权限/依赖/确认在各原命令重新核。无“任填额度”“全部核对完成”“批量释放”或隐式确认。
6. 并发COMPLETE/安全清理：单页同一可靠读取边界，已读到删除前真实数据须保asOf及修订，后续真实变化重读；已可靠完成者从当前列表移除，原操作结果仍可按原域查询，旧回执不证明当前无责任。真实后继产生新必要责任时同一有证legacyId对应新的实际当次revision/成员，不能由GET复活或恢复旧R；仅重复/祖先或已核清独立费用差额不造待办。前端按稳定legacyId识别、当次责任及P分量修订更新，不让旧列表/完成结果覆盖真实后来责任；动态分页允许本次遗漏在已浏览位置出现的后继，刷新重读而不追逐条补偿。
7. 数据使用独立trading_legacy_pending_order、已迁属实际原事实/原操作及P独立资产/原reservation/impact/已应用关联；按独立键读取，不要求活旧周期。独立资产读取及实际操作沿本节及TR-24/25；不新增保留账、同步缓存、永久已处理待办史或遗留任务中心。实际索引为稳定账户/环境及symbol（适用）+legacyId、有证原责任/原P引用键；原唯一性、物理安全保留、同库RR、真实批读资源及并发清理/后继待验。P附属合同与本功能联合验收，不新增PF编号；R13-4新PF-44验收与本节独立资产查询联合。

<a id="legacy-asset-query"></a>

R13-4资产列表/详情：T在本人真实稳定账户/environment及可选symbol的授权范围内，以PortfolioRealLifecycleApi.readLegacyAssetPage一次同库短read-only RR调用P拥有的独立资产当前集合，输入准确范围、点读id或稳定assetId游标、limit≤100及真实读取上下文。点读不依赖订单列表，P不接收任意动作或外部读范围；T按实际本页已证关联引用有界批读自身当前订单/事实摘要，不能从T订单反推P资产集合。原资产已耗尽/归还且可靠无实际资产责任不列当前资产，实际未知/仍有责任不可当零隐藏；不存在404不证原操作未成。P/T实际同一RR不证按PARTIAL或503，不跨owner私表、拼缓存或扫描整个账户。

LegacyAssetView：准确legacyAssetId、accountRef/environment、symbol、asset、originScopeKey、真实归属数量及知识、已存有证可卖数量/必要占用/实际缺口（未知明确Reason、时点及来源覆盖）、assetRevision/实际保护修订、必要关联T责任引用及读取asOf。LegacyAssetDetail增加真实必要关联订单摘要、实际未核分量及原真实已存操作引用；不显示旧成本/NAV或复制公共余额。不由普通读取求新的卖出上界、触发核查、补证、签名、归还或写效果；未存有证值显示待核，按钮实际许可由TR-24/25重新判断。

订单列表按真实状态提供撤单、取消、核查、处理完成的只读提示及Reason，ADJUST仅详情有证时展示；资产只卖出/归还，不单设核查。页面组件复用原人工卖出及确认、TR-18 LEGACY原结果；原订单和独立资产归属分开显示、同一资产多订单不重复汇总。GET/普通刷新/SSE/切页签不触发私有获取。真实后继或RETURN/SELL实际效果改变权威修订时按原有界重读，旧可靠结果与当前新责任独立，不自动执行。 尾量待核时按现有Reason显示数量规则、未清责任或缺证，准确区分本人操作资格。可靠退出后按P当前实际成员重读，失效旧预览，原订单仍依自身状态展示，不新增操作按钮。


### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-31-T01 · V-18/20 X-25/31 | 公共多symbol、本窗口symbol、错账户/环境/无session | 按准确公共稳定身份过滤，错范围拒，无他币种泄露。 |
| TR-31-T02 · V-17/18 X-08/25 | 原已结束、旧摘要/明细合法删除、无活动run/换钥 | 真实当前待办独立；核真实原稳定身份不要求当前READ。 |
| TR-31-T03 · V-05/08 X-03/27 | 未知发送无orderId、后证同原真实orderId | 同一有证legacyId/原引用，不造单号/第二责任。 |
| TR-31-T04 · V-08/17 X-25/27 | 有证不同原责任、别名冲突或未知关联 | 保真实冲突/范围；不强合并或重复释放。 |
| TR-31-T05 · V-06/08 X-25/27 | 交接R100、当前P R60、实际L40 | 三者独立，当前权威60，不推可释放20。 |
| TR-31-T06 · V-06/08 X-25/27 | 同一P reservation含多component、共享L/I或D | 真实同责/分量引用及覆盖，不重复占用或猜分摊。 |
| TR-31-T07 · V-08/17 X-25/27 | 无原reservation但有实际D/UNKNOWN | 保真实责任，无固定R须有证，不伪造正额或T-ACCEPT。 |
| TR-31-T08 · V-08/17 X-25/27 | T传旧引用、错原scope/symbol或P关系不证 | P独立核自身原归属/关联，受影响分量待核/冲突。 |
| TR-31-T09 · V-08/19 X-25/22 | 空页、本页100主体、重复真实主体及越上限 | 空页0次P读，其余最多一次有界批读，真实去重/冲突准确，超限拒/缩页，不逐笔预览。 |
| TR-31-T10 · V-08/19 X-25/22 | 真实同库RR读取T/P，期间ADJUST或COMPLETE | 同一可靠截面；不混合两个事务或事务外缓存。 |
| TR-31-T11 · V-08/19 X-22/27 | P部分不可读、事务中断或不证同RR | 独立T已证局部/实际错误，P未知；不拼假一致或交接值代当前。 |
| TR-31-T12 · V-08/17 X-25/27 | P固定R变化但T头不变 | 保独立P修订及真实值，普通刷新可读，不以T头判P不变。 |
| TR-31-T13 · V-08/20 X-25/27 | 真实A核清过期、旧G或P经济待交 | 如实真实已存结论/实际缺证，不触发新核对。 |
| TR-31-T14 · V-08/17 X-25/27 | 普通核对完成、已证未用事实但未本人调整 | 原固定保留不由GET自动调整/解除。 |
| TR-31-T15 · V-08/09/17 X-18/27 | 点击详情、原reconcile及ADJUST/COMPLETE入口 | GET无新确认/预览；原POST各自独立确认，无任填/批量。 |
| TR-31-T16 · V-17/19 X-08/22 | COMPLETE后当前待办删除、仍有可靠原回执 | 当前404/空与原结果独立；不建已处理历史页或删公共安全依据。 |
| TR-31-T17 · V-08/17 X-08/27 | 重复旧事件/旧祖先/已核清独立差额 | 不复活待办、不恢复旧R、不重复应用。 |
| TR-31-T18 · V-08/17 X-25/27 | 真正新后继需保护，同legacyId新当次责任 | 读真实新修订和实际P范围，旧完成不清新，不靠GET创建。 |
| TR-31-T19 · V-17/19 X-08/22 | 分页时删除、后继落已浏览位置、旧响应 | 稳定keyset继续，刷新首屏；按当次/P修订，不覆盖后来责任。 |
| TR-31-T20 · V-08/17 X-25/27 | 旧留存费/根仅用于公共防重，实际详情不可取 | 不重建旧投资明细/成本，必要安全原证据保留。 |
| TR-31-T21 · V-18/19 X-18/22 | 同资源5秒/SSE/手动、关页重挂 | 共享预算，0新获取、归并、经济写、恢复、发撤、清理。 |
| TR-31-T22 · V-08/17/19 X-25/27 | P读取保护映射、E05实际归属/剩余责任及实际消耗；历史回款与其它活动保护并存 | 只读真实引用和分量，不按历史用途重建资金来源资格，不算可授权额、不重复消费或改实际归属，不凭单笔读解除他方保护。 |
| TR-31-T23 · V-17/18/20 X-25/31 | 独立资产无挂单、旧周期明细已删、错账户 | P实际独立资产可读且范围准确，不造T待办、活旧run或权限。 |
| TR-31-T24 · V-08/19 X-25/22 | 资产分页、点读、T关联多订单/同RR未证 | 一次P有界读及T真实关联；不重复数量、不跨owner私表，局部/错误准确。 |
| TR-31-T25 · V-08/17 X-25/27 | 未证可卖量、归还后0且无责、真正后继 | 真实未知不填0；当前列表不含已可靠无责任资产，后继读真实新责任，旧结果不覆盖。 |
| TR-31-T26 · V-18/19 X-18/22 | 页签切换、普通GET/刷新/SSE | 资产无独立核查命令，不新取私有证据，不启动操作，原有界读。 |

<a id="tr-32"></a>

## TR-32 Trading原本人操作结果

### 1. 入口与域

GET runs/operations/{operationId}；RunReadTarget；kind=MANUAL_EXIT/MANUAL_CANCEL必填，MANUAL_CANCEL另须原orderRef，MANUAL_EXIT不接受orderRef为原目标。operationId分别定位TR-10原manualOperationId、TR-11本人原operationId（与唯一原cancelOperationId按原有证映射）。kind与目标为准确原查询域及身份核验，不改变原操作唯一性/原完整规范内容冲突语义；不能通过换kind、orderRef、scope或新UUID另作确认。禁止查询任意内部Claim、系统安全撤核/STOP_TAKEOVER非本人操作或原自动Candidate消费作为本人命令。

| kind | 返回原结果 |
| --- | --- |
| MANUAL_EXIT — [TR-10](EXECUTION.md#tr-10)及[TR-05](EXECUTION.md#tr-05) | OperationView.data=AcceptanceReceipt，实际原manualOperationId/原固定选择及确认依据（安全字段）、原intent/request及原固定MANUAL_EXIT量价/真实原reservation引用、原真实接纳结果及修订。APPLIED为原接纳可靠成立，非已H/已受理/成交/经济应用；后续当前状态独立TR-29/28。 |
| MANUAL_CANCEL — [TR-11](EXECUTION.md#tr-11) | OperationView.data=CancelReceipt，准确本人原操作、原cancelOperationId/真实目标与原授权（MANUAL_SINGLE）、原可靠登记/实际无对象NO_CHANGE或明确拒绝/未知，原范围及实际原回执。APPLIED只指原取消登记，不能当已撤/无余量/释放；实际发送和目标订单仍由TR-28/29原分量查询。 |

复用SYSTEM OperationView={operationId,symbol,scope,target,status,data?,reasons[],revision?,resultKnown}。原ACCEPTED/ALREADY_ACCEPTED、可靠重复原回执按原本人命令APPLIED等对应语义返回，NO_CHANGE/明确拒绝及真实STALE_INPUT/CONFLICT保原结果和原因；不改变原POST返回合同或建立第二结果状态机。原data仅实际仍保留的原可靠字段/引用及独立receiptDetailsAvailability；若原CancelReceipt包含发送知识/目标事实等，只读原回执当时可靠内容及对应证据时点，当前分量另查，不能把后来实际结局覆盖原可靠登记结果。200可表示已知拒绝/已知原结果或实际读取到的未知，真实处理中/待核用202/resultKnown=false（沿原合同）；查无404、存储不可读429/503、原COMMIT未知与传输失败均不证未成。已证原结果及显示明细安全移除的知识独立，不能为显示恢复结果全文。

TR-18已有GET /api/trading/real-cycles/operations/{operationId}（原生命周期/准备/START/结束/清理及[TR-25 LEGACY](LEGACY.md#legacy-operation-read)原域）继续复用其原参数/准确历史身份，不转移到本入口；[PF-49](../portfolio/QUERY.md#pf-49)本人经济操作、S原本人命令及后续A安全/核对操作各自原owner。无通用跨owner操作浏览/查询服务。

### 2. 读取与未知保护

1. 服务端核真实会话/原稳定账户、scope/symbol、原operationId及kind/实际原目标；先读原可靠回执及原必要分量，可靠原结果优先于后来原对象删除、当前已ENDED/新同symbol周期、旧预览过期、当前无READ/TRADE或实际状态变化。查询真实原结果无需当前仍有order行或share可管理，但须有证原真实身份、原orderRef及本人访问权；保已证合法删除/不可取原因，不为显示重建订单/原正文。身份不能证明拒绝，不在其它scope/kind试探查找成功。
2. 原T-ACCEPT或取消登记必须实际可靠原子集合及保护可证，不能凭半套回执、当前出现同价订单、T单行、P余额/原占用或后来的取消结果推原操作已成或未成。原已证无取消对象的NO_CHANGE与可能发送/目标未知分开；取消登记成功及后续拒绝/撤中成交独立。实际原未证保原结果知识及原因/真实可能责任；GET查无/旧读/超时不满足封闭旧路径条件。原真实命令同键同规范内容/异内容冲突保护不变，GET不携带完整规范命令内容，不能当重送或确认。
3. 普通GET/HEAD不取得原写排他、不等待旧写事务结束并核封闭、不做新RC恢复写、不重领Claim/Permit、不补发或重新取消，不触发外部查单/AC-05、事实归并、经济应用/释放或清理；实际原未知恢复仍TR-12/SYSTEM原同键排他、真实旧路径封闭、新RC完整结果与全部必要影响，由合法后端执行。已可靠原结果重复读返回原结果，不改变事实、保护或原权限。
4. UI明确保存原scope/kind/operationId及真实目标，提交后按SYSTEM原有界结果观察与独立普通资源刷新处理。观察预算耗尽停自动观察，保原键及未知；5秒展示、SSE重连、重挂/换窗、会话恢复或普通刷新不重开预算、不自动重提旧/新键。本人明确查看已存原结果按普通共享读预算，不重新开启取证/恢复工作。读到可靠结果后按需重读当前requests/orders/持仓，独立当前GET失败不修改原结果；原成功不授任何当前发撤/恢复资格。
5. 复用原本人命令实际回执、规范内容/原目标/必要原分量与安全留存，不复制一整份原结果日志，不暴露确认秘密、CSRF、签名或内部锁。原可靠结果/实际旧路径不可复用与未清影响必要证据按TR-26/PF-45保留；可合法删除纯显示明细不等可删必要原回执。实际唯一性、回执原子性/真实保护发布、结果读取与清理/恢复竞态D类待验。模拟本人操作真实入口仍P04，不提前启用BACKTEST人工交易。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-32-T01 · V-18/20 X-25/31 | 错账户/scope/kind、无session、错原orderRef | 准确原域/权限，拒错目标不泄露结果。 |
| TR-32-T02 · V-05/17 X-03 | 同键异规范内容、换kind或目标查询 | 原唯一/冲突不变；GET非确认或新键。 |
| TR-32-T03 · V-04/05 X-03 | MANUAL_EXIT原可靠接纳，随后发送未知或拒绝 | APPLIED只原接纳；当前结局独立。 |
| TR-32-T04 · V-09/17 X-18/27 | MANUAL_CANCEL登记可靠，撤中Fill或后来失败 | 原登记回执不改，不能显示已撤/释放。 |
| TR-32-T05 · V-09/17 X-18/27 | 确证无取消对象NO_CHANGE vs 目标未知 | 可靠原结果与未知分开，不虚构取消。 |
| TR-32-T06 · V-05/17 X-03/18 | COMMIT未知、半套回执或实际保护发布未证 | 真实结果待核；不凭半套数据成功。 |
| TR-32-T07 · V-05/17 X-03/18 | 查无、超时、当前出现同价订单、余额相等 | 均非原未成/已成证明，不换键/盲重试。 |
| TR-32-T08 · V-17/18 X-08/18 | 原目标ENDED或合法清理、旧预览过期、换钥/无READ | 可靠有权原回执优先，不要求当前目标存在/合格。 |
| TR-32-T09 · V-17/19 X-08/22 | 可靠原结果但纯显示明细已删 | 结果知识与详情可用性分开，不重建原正文。 |
| TR-32-T10 · V-17/18 X-25/27 | TR-18生命周期/LEGACY或PF-49原操作误查 | 准确原域拒绝，原入口继续复用，不复制跨owner结果。 |
| TR-32-T11 · V-09/18 X-18/31 | 安全撤核/STOP_TAKEOVER、BT人工键、模拟错REAL | 非本人操作不冒充，本人用途沿原授权，不提前启用。 |
| TR-32-T12 · V-05/17 X-03/18 | GET/HEAD/SSE/会话恢复、真实旧执行者未封闭 | 0未知恢复写/Claim/Permit/真实发撤，不证未成。 |
| TR-32-T13 · V-18/19 X-18/22 | 结果观察耗尽后重挂、普通刷新/重连 | 保原键及未知，不重开预算或自动POST。 |
| TR-32-T14 · V-18/19 X-22 | 原结果已证，后当前GET失败/读到旧响应 | 原回执及当前状态独立，读失败不改历史。 |
| TR-32-T15 · V-18/19 X-18/22 | 查询重复、秘密/原内部传输材料或不相容关联 | 仅安全实际原回执；无秘密、恢复许可或永久结果日志。 |

<a id="closure"></a>

## 本批联合承接及开放责任

| 继承责任 | 实际落点 |
| --- | --- |
| J10-PRE-N01/02、J10-2-PRE-N01/02 | 共同范围、真实执行分量及TR-28/29；真实复合根/原请求不可复用/准确用途；原权威及合法读取依赖保持。 |
| J10-PRE-N03、J10-2-PRE-N03/04 | TR-28～30真实事实、逐Fill/fee、原根修订及交付/应用/ACK/核清各自独立；经济、H/止损和来源不复制。 |
| J10-PRE-N04/05/06、J10-2-PRE-N05 | TR-31及PF-44窄接缝保当前E05、原占用、实际资产归属/剩余责任与公共资源保护、真实后继及本人确认；A安全入口、灾后保护解除仍J10-3～5，不在查询中处理。 |
| J10-2-PRE-N06 | TR-32原本人接纳/取消回执，TR-18原域复用；原未知及历史清理保持，普通读取不恢复。 |
| J10-PRE-N07/08、J10-2-PRE-N07/08 | 有界只读、动态keyset、真实单页、共享预算及P03原87功能1729验收保护，J10-1全部正文及67验收原样保持；J10-6联合目录/SSE，P04/P05及工程待验。 |

- J10-2-N01：真实源ID/别名/FillRoot唯一范围、实际订单与原请求/发送知识、逐费覆盖/顺序/后继、原应用/消费与安全清理后的原事实可用性待B-02/N1/N2/N3/E05-N04及Java/PG真实验证。不可复用证据及原实际未清范围不因显示而缩减。
- J10-2-N02：PF-44真实当前保留与原责任/实际分量映射、同库RR连接/事务传播、批量关系/来源及共享影响覆盖、精确序列化、真实分页SQL/索引/资源、读取与ADJUST/COMPLETE/安全清理及新后继竞态、旧响应/5秒共预算及J10-6页面/SSE待验；不增第二占用或证明当前动作许可。
- J10-2-N03：原本人操作回执原子性/真实未知/保护发布/实际旧执行者封闭、同一原结果与当前数据可用性、观察预算及会话恢复、模拟实际入口/用途隔离及P04/P05真实接续待验。保J10-1-N01～03、J10-PRE-N01～08及J10-2-PRE-N01～08、R01～R10、P01/P02 HUMAN_PASS、原539验收/52NOTE/69场景、J01～J09全部原前置及批次NOTE、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、CREDENTIAL_MEMORY_UNVERIFIED、E05-N04、targetCapacity真实表示/历史兼容及全部原开放责任。

本批不新增R11、不关闭技术待验。所有工程验收NOT_EXECUTED；独立审核、正式迁移、J10-3～6、P04/P05、代码或真实账户操作未获本批授权。

---

<a id="tr-37"></a>

## TR-37 Trading权威变化通知（SSE）

> J10-6 DOCS_ONLY。继承[共同SSE](../../02-SYSTEM.md#sse-contract)、[共同窗口](../../02-SYSTEM.md#workspaces)、[PF-51共同客户端接缝](../portfolio/QUERY.md#p03-stream-seam)、[TR-28～32](#tr-28)、[TR-18](LIFECYCLE.md#tr-18)、[TR-24/25](LEGACY.md#tr-24)、[TR-36](EXECUTION.md#tr-36)。文档引用不改变Java依赖，T不承担通用事件总线。

### 1. 入口及范围

| Method / URL | 必要请求与校验 |
| --- | --- |
| GET /api/trading/public/events | view=ACCOUNT/INSTALLATION必填。ACCOUNT准确accountRef及实际environment，symbol?（固定窗口须准确symbol，公共首页可无）；通知公共原准备/周期操作相关范围、遗留和本范围真实客观保护。INSTALLATION由服务端实际安装/数据身份解析，仅本人公共首页的TR-36客观保护提示，可在无绑定/UID时合法使用；不接受任意安装路径/跨环境访问，不返回他账户列表。固定窗口不订阅全安装流。 |
| GET /api/trading/runs/{purpose}/{businessRunId}/events | RunReadTarget：symbol必填，REAL accountRef必填且核原稳定账户/environment及原scope；模拟严格自身虚拟scope，不带真实accountRef；P04实际接线前不冒称已启用。 |

有效session、Host/Origin、实际授权及过滤沿PF-51/SYSTEM；cursor?/Last-Event-ID同原范围，视图、筛选、真实安装/账户及epoch绑定；错域拒或有界reset，不能将安装/公共流游标转成运行游标。200 text/event-stream，event、id、data={symbol?,scope?,revision?,payload}。公共安装事件不造账户、symbol/run；公共账户事件仅准确实际域。revision为真实T实际头/原对象修订，有多个不比较则分列或省略；payload以固定resourceKinds和有证有界原引用/实际范围/Reason表达失效提示，不返回请求签名、client认证材料、Permit/Claim重建材料、内部transport对象、秘密或完整来源响应。错误400/401/403/422/429/503沿共同合同。真实旧周期/解绑/换钥的有权原事实不能用当前身份替换。

### 2. 事件及补读

| event / 域 | resourceKinds及实际权威GET |
| --- | --- |
| trading.orders.changed / RUN | ORDERS / FILLS；TR-28/30实际orderRef、fillRef及有界必要原修订；订单观察、逐Fill/费及P实际应用独立，不把通知累计量逆造成交或零余量。 |
| trading.requests.changed / RUN | REQUESTS / ORDERS；TR-29/28真实原request及可能责任、实际取消阶段；Candidate、接纳、Claim/H、受理、成交、归并、应用和ACK均独立。无可靠orderId不造orderRef；不为内部自动Claim生成本人结果。 |
| trading.legacy.changed / ACCOUNT | LEGACY_ORDERS / LEGACY_ASSETS（仅T自身实际订单/责任及操作相关失效提示）；TR-31原待办/资产及保护分量；所有独立实际操作结果以原TR-18域回执和当前TR-31独立读。固定窗口仅其合法原symbol过滤；不把遗留旧原scope投向当前新周期。 |
| trading.lifecycle.changed / ACCOUNT | LIFECYCLE_CONTEXT；实际原CREATE/START/END/cleanup准备或T侧责任变化的提示；页面按准确原上下文读TR-18原结果（只在原合法有限观察或本人显式查看），生命周期与冻结摘要继续PF-46权威，必要当前T视图按需读。没有可靠run不造身份；P实际生命周期通知由PF-51发布。 |
| trading.facts.changed / ACCOUNT | 实际相关自身订单/事实及责任影响；提示原权威必要重读，不将A资产刷新或P应用当T归并。 |
| trading.protection.changed / INSTALLATION或ACCOUNT或准确RUN | DISASTER_PROTECTION（TR-36）；仅实际可访问原因/本范围影响提示。公共客观禁写实际范围不明时保本范围相关保护待核，禁止借通知解除；固定窗口相关显示复用原T/P/S准确scope的实际限制，需操作/查看公共灾后原因进入公共首页TR-36，不在固定窗口读取全安装原因列表，不向窗口交付其他symbol详情。 |
| resetRequired / 实际域 | 原原因/currentCursor?，标实际受影响可见权威资源待核及有界重读。 |

T只发布自有真实原请求、事实、待办、实际责任及保护知识变化；P独立资产变化沿PF-51实际P资源通知，页面重读TR-31资产权威，不以T通知代P实际头；未可靠归并的源观察不当T已成，数据库提交/真实守卫发布未知不发布可靠解除成功。可靠历史回执优先于后来状态，旧解除回执不能清新原因。真实H唯一出口及原发撤/保护条件独立于SSE，灾后禁写期间真实发撤仍0，晚事实依真实原身份合法读存。正常后端事实/经济待交按原TR-03/04继续，不依赖浏览器订阅、ACK或消息是否成功。

### 3. 发布、恢复及页面调用

继承PF-51共同接缝：先证实际接收边界再读或同范围有证游标；同一资源一GET在途，5s/手动/SSE补读共享预算与退避；读取中后到变化保dirty，错域/旧会话/旧页面响应丢弃。每连接≤128条且≤256KiB及全局预算；合并保必要影响，丢失/epoch/不证则reset或断开；不在REAL短门、锁内或可靠提交路径等待客户端、逐条ACK、网络发送。关闭只释放展示，不停止原请求/收尾或自动撤单。读取成功不刷新外部事实时效或取消限制；原操作查询域严格沿TR-18/32/36、AC-12/19，不能用普通通知扫描全回执、续原观察预算、复发命令或调用恢复。GET/HEAD/SSE无新外部取证、签名/解密、归并、经济应用、释放、恢复、Claim/Permit、发撤或清理。临时订阅不建工作、表、持久事件/新接口组。真实事务发布边界、T/P/A影响接线、会话/队列/全局资源、浏览器及故障D待验。

### 4. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-37-T01 · V-18/20 X-25/31 | ACCOUNT/INSTALLATION/运行域错用、无绑定灾后 | 安装合法只读保护；无虚假UID/scope；错域拒绝 |
| TR-37-T02 · V-18/19 X-25 | 固定symbol、公共多symbol、旧新同symbol周期 | 不推他窗口事实；原scope/遗留不重定向 |
| TR-37-T03 · V-18/20 X-31 | 模拟裸ID同REAL、带真实账户 | 严格隔离，未落实用途拒；不触发真实能力 |
| TR-37-T04 · V-18/19 | 会话失效、Host/Origin错误、合法缺Origin | 合法同源规则；撤销停推、无泄漏 |
| TR-37-T05 · V-05/08 X-03/24 | 接纳、可能H、受理、归并、应用及ACK先后 | 只提示原实际阶段，不把接纳/ACK当成交 |
| TR-37-T06 · V-05/19 X-03 | COMMIT未知、无orderId、可能发送 | 不造单号、不确认未发、不恢复原Claim/Permit |
| TR-37-T07 · V-07/08 X-24 | 订单累计更新、fee缺失/补正、晚Fill | 逐Fill/fee原事实权威，不反推或重复应用 |
| TR-37-T08 · V-09/17 X-27 | 本人取消登记、撤中partial、原单后继 | 原回执与当前订单独立，未证不释放 |
| TR-37-T09 · V-17/18 X-25/27 | 遗留待办调整与新周期同symbol | 准确原待办/保护及当前原责任，不授遗留发撤 |
| TR-37-T10 · V-17/19 X-28 | 明细清理、摘要删除、旧晚事实 | 原冻结值不重建/改写；当前真实责任独立 |
| TR-37-T11 · V-05/17/20 X-03/25 | 旧灾后解除回执、新原因、实际发布未知 | 保真实客观禁写，不以通知开出口 |
| TR-37-T12 · V-08/20 X-24/31 | A资产截面、T自身事实归并与P经济应用不同时 | 各原阶段及引用独立，不互证资格，不生成普通外部归属效果。 |
| TR-37-T13 · V-18/19 X-22 | 首次/重连/过滤变化、游标不同域 | 先证边界或有证接续，错域拒/有界重读 |
| TR-37-T14 · V-18/19 X-22 | 读取中多事件、旧GET及同版冲突 | dirty保留，旧响应不清后到影响 |
| TR-37-T15 · V-19 X-22 | 队列/全局超限、reset发送失败 | 合并保实际影响或断开，业务不反压 |
| TR-37-T16 · V-18/19 X-22 | 多窗口重复刷新、隐藏重挂、SSE仍断 | 统一预算、一在途、正确GET可恢复显示 |
| TR-37-T17 · V-05/18/19 X-18 | 原观察耗尽、通知原命令/重新配对 | 不续观察/POST，原键/目标保持 |
| TR-37-T18 · V-18/20 X-31 | 通知payload含签名/内部Permit/秘密尝试 | 输出边界拒敏感材料，仅必要安全引用 |
| TR-37-T19 · V-04/05/18/19 X-03/22 | GET/HEAD/SSE/关页、通知丢失 | 新增取证、发撤、恢复、业务写0；合法后台继续 |
| TR-37-T20 · V-17/18 X-25 | CREATE未成、ENDING、冻结摘要查询 | 不造生命周期或第二结果权威，PF-46仍权威 |
| TR-37-T21 · V-05/20 X-31 | 真实限制作用域未能缩小、共享保护 | 本合法范围待核，不能推其他币种业务详情 |

[返回本模块功能与接口目录](README.md#functions)。

全部工程NOT_EXECUTED。

<a id="simulation-history-query"></a>
## TR-28～30/32/37附属｜真实模拟事实、观察分页及通知

TR-28～30同形读取支持BACKTEST已初始化准确子scope，核实际原S runtime/BacktestGate历史归属（使用原StrategyControlApi.readBasis只读实际固定scope及已证关闭投影，不推BT最终成功）、T自己原request/SimOrder/Observation/Fill/fee及关联，无A/私有调用、真实ID/账户、T→BT依赖。无订单时仅真实准确scope及完整可证空集合才给空；未知执行/原关联缺证不造虚假订单。已结束默认历史RETAINED，只读原实际截止未完成GTC/占用/IOC原目标及实际封闭知识，不标当前有效可交易、不虚构取消或真实发送H/Claim；原TR-31/32不扩BT。TR-28原订单详情增可选 observationLimit?（默认/上限100，仅显式请求）、observationCursor?（有cursor时必核同真实订单/过滤/排序及scope，非模拟拒不适用）。OrderDetail在该请求时返回Page<SimObservationView>：原SimObservationKey、准确targetRange、原实际1s值/合法覆盖/完成及质量、真实业务时点/原建单目标及处理序、观察结果/原因、原前后余量、实际原Fill/fee根和待交/经济/ACK引用、原观察/覆盖修订及实际可用性；实际保留普通GTC连续范围证据可按原已存范围表达，不生成不存在的逐秒观察行。按实际target from升序、原稳定身份及真实已存范围稳定分页，游标不跨order/scope，实际空/缺页/未保留/未知分开。原订单/Fill/fee详情及P经济读取独立，源值原引用必要可读，不用当前值替代。只读0恢复/观察/撮合/交易/新数据或历史补写。

TR-28～30及TR-32允许准确真实Shadow scope/symbol、不带accountRef；T经原P readShadowBasis(LIFECYCLE)或原S ControlBasis的真实独立投影及T自身真实原关系核归属/历史，不读取Shadow私表。原正常未结束、ENDING/未知、历史准确显示各原请求/订单/观察/Fill/fee/取消及实际应用/运输知识，不以空单推已ENDED，不用当前真实账户/真实H或模拟原建单称真实发送。历史RETAINED只读实际固定截止和原真实事实，正常全部未结收尾与异常保未解分别表达。TR-28订单详情共用同一实际SimObservationView及observationCursor/Limit（默认/上限100、显式展开），真实targetRange/原1s值/来源、实际完成/覆盖/质量、真实接收核验发布及处理/控制/固定边界、原观察结果/业务时点/前后余量、原Fill/fee/交付及实际经济/ACK引用；保原有证范围压缩，不造不存在逐秒记录，不用当前值填旧证据。TR-32保原MANUAL_EXIT/MANUAL_CANCEL及真实原本人键，可靠接纳/取消登记与实际建单/成交/撤核/经济独立，无真Claim/发送H，不把终止内部全未结收尾当普通本人批撤。原TR-31及公共账户/安装真实出口仍不适用。TR-37原准确runs/events启用本scope真实T原订单/请求/实际事实提示，仅TR-28～30补读，0真实账户/遗留/出站及恢复写，不新增事件/流。原BT查询及真实域不变。

P04-A01：RETAINED读取准确实际旧scope历史，DELETING不返回半份结果，DELETED真实不可取及墓碑知识；TR-32原本人可靠回执独立可查，内部已合法清除的旧事实不据查无判未成或重做原操作。TR-37不为已封旧scope新增业务订阅/通知，实际已知删除后旧响应不复活页面。原真实操作、REAL、E05、其他scope及SSE有界资源保持。见[原T删除参与](SIMULATION.md#trading-simulation-delete)。

| 增补验收 | 输入 | 预期（NOT_EXECUTED） |
| --- | --- | --- |
| TR-QUERY-BT-T01 | 真实无订单、原待核、原GTC/IOC截止 | 准确历史可读/责任与未知，不能假当前有效/真实发送。 |
| TR-QUERY-BT-T02 | 模拟观察分页、真实零成/缺证、重复页及错scope | 原实际值/真实观察范围，不造Fill或补观察。 |
| TR-QUERY-SH-T01 | 真实观察/订单/费用及原本人回执、正常/异常终态 | 原事实与原结果知识分开，保实际完整性，真实私有/写0。 |
| TR-QUERY-SH-T02 | P/T/S准确运行流、错scope/重连/旧响应 | 原通知仅实际范围、REST权威，不恢复或污染其它用途。 |
