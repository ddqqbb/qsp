# Trading｜REAL初始化与首次START跨owner编排

> J09-1 DOCS_ONLY；父基线 [8765517a](https://github.com/ddqqbb/qsp/commit/8765517a3181b5fadc6baebd0bddbda960c8fcec)。Human已认可J08整体及NOTE、J09前置PASS_WITH_NOTES/J09-PRE-N01～08、五批路线、Portfolio周期权威/Trading编排、J09 A-01～03及六文件白名单。本稿仅CREATE/START实际完整功能；结束单向A-02为已确认边界，J09-2～5才编制实际封闭、交接、遗留、清理；不预建未来命令。全部NOT_EXECUTED，非独立审核/工程验证或P03最终验收。

## 功能目录

| 功能 | 实际入口（候选HTTP，前缀 /api/trading/real-cycles 简称 cycles） |
| --- | --- |
| [TR-18 REAL初始化准备、CREATE及原结果](#tr-18) | POST cycles/evidence；POST cycles/create/preview；POST cycles/create；GET cycles/operations/{operationId} |
| [TR-19 独立首次START](#tr-19) | POST cycles/{businessRunId}/start/preview；POST cycles/{businessRunId}/start；原operation查询复用TR-18 |

6候选HTTP（实际操作4、显式取证1、原结果查询1），不新增SSE/Trading公开Java组。普通活动周期列表/页面查询统一J10，当前按[PF-39](../portfolio/LIFECYCLE.md#pf-39)权威内部读取；原ST-18只读控制/计划按真实生命周期投影。实际P经济[PF-40](../portfolio/LIFECYCLE.md#pf-40)、S初始/计划[专项](../strategy/LIFECYCLE.md#real-runtime-participation)为本批必要实际公开主定义。依据：[R01](../../05-PENDING.md#r01)、[R03](../../05-PENDING.md#r03)、[R10](../../05-PENDING.md#r10)、[R10资金](../../05-PENDING.md#r10-funds)、[E02/E05](../../05-PENDING.md#r10-real-end)、[SYSTEM生命周期](../../02-SYSTEM.md#real-lifecycle)/[模块边界](../../02-SYSTEM.md#module-boundaries)/[全序](../../02-SYSTEM.md#coordination)/[HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[固定V3 SYSTEM](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md)、[ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[原N3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[原经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)。只在R01/R10准确替代范围内变更原V3单活动REAL/三资产初始管理规则。

<a id="tr-18"></a>

## TR-18 REAL初始化准备、CREATE及原结果

### 1. 共用HTTP及实际字段

所有命令及POST预览沿原Host/Origin、同源本人有效session、JSON/CSRF、安全及准确归属；GET/HEAD仅有权只读。非REAL一律不进入真实分支。准入不是页面持有权、操作ID知晓或账户读取权限；仅本人明确对应操作授权。accountRef为后端真实稳定账户opaque引用，核环境/实际当前绑定，不接受任意UID/Key/交易所地址；无绑定、身份未证及凭据停用独立显示。本人手动填写基础资产代码，后端按原A01规范化并固定USDT报价、准确实际Spot symbol/base/quote及适用交易资格，拒BNB策略交易、非USDT/杠杆/合约及未知身份；不提供交易对搜索、白名单或逐键外部请求。已存在周期用原准确symbol/scope，不可直接换币。

| 请求 / 结果 | 实际字段、必填及语义 |
| --- | --- |
| RealTarget | accountRef、symbol（CREATE初次基础资产输入规范化结果，需与实际身份一致）、REAL域；CREATE拟建仅稳定账户/symbol键，不要求runId；START须准确path businessRunId及同symbol/account归属。 |
| CreateParameters | initialPrincipal:Decimal>0；futureBudget:Decimal>0；targetCapacity:IntegerText正整数；drawdownLimitPercent:Decimal必有且0＜x≤100；intervalUs:IntegerText正时长（仅新初始化未填写使用15000000，null/空/零不默填）；sourceStrategyId、expectedSourceRevision必有。规范化时按原精确表示、溢出及资源能力核；参数不入StrategyConfig或另建配置账。 |
| RealEvidenceRequest | RealTarget、phase=CREATE/START、准确原证据需求operationId、实际用途及原source/绑定修订（可核现有）；START有准确原scope。只表达待核真实必要范围/拟使用条件，不允许传任意端点、任意源参数、密钥或已核清声明。 |
| RealEvidenceReceipt | OperationView+实际Account acquisition原登记/关联、必要Market已登记原需求或准确未证、当前可用证据及真实等待/预算/未知；仅表示原准备需求实际登记/共享结果，不是核清、资金或运行授权。实际未完成PENDING，登记原结果与原work进度分开。 |
| CreatePreviewRequest / CreatePreview | RealTarget、完整CreateParameters及预期已有依赖（实际已知）；响应实际规范参数、合法来源/可授权量及影响、拟初始化的独立经济/期初摘要、真实固定策略及版本、实际控制/方向和计划、活动资格/原账户/来源/影响与所有缺证、confirmable、previewBasis、readAt/真实期限。无runId已成承诺、预占或锁。 |
| CreateCommand | 原operationId、RealTarget、完整规范参数、准确预览确认引用及实际预期依赖/修订。本人明确授权本次本金金额及原配置/初始固定策略；旧设置预填不等授权。 |
| RealCreateResult | OperationView data：实际成功scope/symbol/稳定账户、createAt、原P初始本金/实际经济首锚/原来源及账户参考观察、S初始snapshot/plan/interval/anchor未成立、活动资格/原生命周期修订、实际原保持项及原P/S分量引用；失败/未知仅准确已有或可能结果，不发布拟run为已成。 |
| RealOperationRead | GET cycles/operations/{operationId}，query accountRef、symbol必有，START须准确原scope；CREATE结果未知允许无businessRunId，返回原scope若已知，不能以当前活动run替换。只允许实际原T生命周期/准备操作的所属域；历史scope已结束/源删除不阻有权原结果查询。 |

复用SYSTEM OperationView/Reason及400/401/403/404/409/422/429/503；原可靠APPLIED仅指本次实际原操作可靠生效，PENDING/RESULT_UNKNOWN用202/resultKnown=false；REJECTED仅明确原拒绝/确证未生效；同值已成原结果返回可靠原回执，不另造成功。实质预览变化409重预览；同键异实际内容CONFLICT。实际原操作ID、稳定域、完整规范内容/原确认（非仅hash）及分量回执绑定；查询不尝试核未知的写入路径。无独立永久预览表、初始化任务队列或通用真实API代理。

<a id="real-evidence-preparation"></a>

### 2. 真实证据准备（显式命令与只读预览分离）

CREATE尚无run时，以AC-04准确PUBLIC_ACCOUNT和真实拟symbol/asset、原初始基线或资金授权必要范围；不能伪造REAL run、Candidate、请求或orderId。START按实际已有run及公共必要范围。复用原合法获取，不把GET/preview或用户反复点击变成自动新读。实际可用旧证据直接使用。

- POST evidence是本人显式准备合法初始化/首次启动依据的原操作；T核准确账户及合法范围/原内容、真实缺证，门外调用[AC-05 requestAcquisition/readAcquisition](../account/SOURCE.md#ac-05)（合法公共核对/实际执行依据需求），原R含身份/实际绑定/权限、真实symbol规则、必要资产/来源/旧外单/未知/遗留、实际核清必要分量及真实影响。按Account能力证明实际范围，不能以拟建symbol当全部公共集合。只在当前合法绑定及读权限、原AC-05共享预算/等待允许时取证；AC-02有限STAGED验证仍其原独立入口，不由CREATE激活Key。账户能力不明则先沿原本人绑定/验证流程。原注册不触发真实写、签名材料/Claim/Permit/H，重复请求共享兼容原work；不得开并行私有池、重置slice/旧G/退避或为每币种/每预览新worker。预算、自然到期及真实requestStart依原AC-03/05/07，B-02未证照实限制。
- 已可靠获取沿[AC-01](../account/SOURCE.md#ac-01)和[TR-03/04](FACTS.md#tr-03)/[PF-02/03/04](../portfolio/ECONOMICS.md#pf-02)真实交付、经济应用、准确ACK，T以[原N3编排](EXECUTION.md#n3-local-orchestration)完成AC-06/07实际同RR/新RC比较。首次公共基线可用AC-06初始取证供PF-05/01可靠初始根，基线可靠后按新头核必要资金资格；不循环要求有已START run，不把work登记/比较纯结果/ACK/空外单/余额相等冒充RECONCILED。旧待办及实际共享影响依原合同处理；独立已证事实不等待CREATE/START。
- 使用AC-07 readReconciliationResult(ReconciliationQuery)准确原目的/账户/范围及实际证据分量，AC-01 readImpact/readObservation必要引用；Account提供当前身份/绑定/能力/覆盖/影响及原核清证据，T/P自行核实际成员、原责任/未存影响、消费/资源当前性。非下单的CREATE/START不构造虚假ExecutionDemand BUY/SELL/CANCEL或原请求，也不调用prepareSigningMaterial。可从已保存真实能力/规则/权限等实际原证据引用核相应启动必要条件，不能仅有摘要/无凭据材料就声称有权限。若原公开结果不能提供实际必要分量/锁核证据，保持UNKNOWN/不准本次动作，列真实工程验证，不用未定义Account方法、反向私表或假数据补齐；本批复用的明确AC-07实际分量和最终短核合同即主调用。真正拟下单时仍由TR-05～09独立调用AC-03核该动作实际费用/规则及权限等。
- Market仅实际需要且原用途实际允许时在合法显式准备/原运行需求入口用[MK-10 register/release](../../modules/market/SOURCE.md#mk-10)准确symbol、purpose/ownerContext及所需公开证据用途建立有界临时需求（未建run仅限原MK-10实际合法非运行公共证据用途/原事实补证，绑定真实consumerId，不造运行或为拟配置新建普通策略持续需求；CREATE拟建symbol的真实身份/规则优先沿原AC证据；待START已具准确scope才由实际运行owner登记真正需要的策略输入）。不为未初始化所有币种订阅、为非受管资产估值建完整策略行情、为页面常驻轮询私有源。原MarketInputApi及MarketPriceApi公开读、固定输入、实际质量头/自然到期沿[MK-16](../../modules/market/INPUT.md#freeze)/[MK-18/22](../../modules/market/PRICE.md#mk-18)，需要实际新读走原显式准备及预算，GET/预览不登记需求；需要结束/不再使用释放临时引用，创建成功后实际合法待START/运行owner按实际所需登记共享，不把临时准备引用当固定计划或交易许可。初始Q=0且无依价负担不要求当前无关估值；START按真实必要输入/来源资格及原合法样本不足边界。真实Market源能力与Account私有规则分开。
- 原登记同键同内容可靠复用，异内容冲突；登记未知查原键，不无限重开。evidence使用同原operation派生的准确实际AC需求键及必要MK需求键，原AC登记回执和MK临时需求独立如实表达；不要求跨网络/内存与DB虚构全成原子性，不因已登记一项把另一项待核当成功。若可靠AC登记已有结果，后续仅查该原需求/合法续接，不能以MK失败或普通重复提交重开AC预算；临时需求已释放不复活，确需后续准备按原新的合法明确需求及现有预算，非未知重放。A/T/P实际work进度由已有只读结果及必要原引用表达，普通原结果查询无业务写/获取/调度/解密。实际只需要补证时无活动资格、预占、资金或配置变化。用户离开不产生CREATE/START；原合法有界work按自身条件接续/结束，不新建初始化长任务。

<a id="real-create-preview"></a>

### 3. CREATE预览及确认条件

1. 预览只读已保存合法证据，按PF-39准确活动键/真实可能在途及原责任核拟建资格；Account实际稳定身份/当前绑定、本人合法权限/所需来源与必要原保护可信。已有同symbol活动周期/结束中或未知则不可另建，历史/遗留本身不阻；实际旧影响/未知共享范围须能可靠覆盖。未证不猜空闲或可授权。
2. 固定真实PF-06 NEW_INITIALIZATION资金资格、公共资产/原责任/来源及P实际可认领X、原期初账户观察摘要，展示X、原未分配归属变动、初始受管base=0、公共BNB不重复认领、初始可信NAV首锚和实际独立限制。B/容量独立，显示真实参数及原方向默认双开、待START、不会产生轮/订单。真实本人确认前不得分配X/取得资格；禁止全账户余额一键自动认领。
3. 从StrategyConfigApi.readConfig/validate固定准确已保存同symbol源的实际配置/版本及预期修订（已删除/错symbol/不支持拒绝），不在预览调用fixSavedConfig；说明新run将固定原独立snapshot，源随后编辑/删除竞争在最终事务核。实际计划仅固定interval；初始控制/计划和资金字段与原参数决议吻合。风险阈值用户必须明确，不将旧周期值默认授权；原合法旧值只可预填供本人确认，非法输入拒。
4. 绑定本人session、期限、准确账户/环境/symbol、操作目的及原完整规范内容、实际受影响资源/原资格与原证据修订、源/配置及实际经济/初始目标。复用P02现有可验证摘要/有界临时引用；非持久草稿/预约。必要实际影响/内容变更重新预览确认，无关显示变化不机械作冲突；最终自然到期与原身份/影响/真实资源仍重核。实际证据不足返回confirmable=false/准确Reason及可由显式evidence或原合法途径准备的必要范围，不自动调后台或让用户强行接受差额。
5. 明确本人CREATE确认金额及配置，真实会话及原operation规范内容核。CREATE成功仅初始化本周期一次，首次START独立；不得同一次确认附带发送、自动START、结束旧周期、清理或复投资金许可。

<a id="real-create-transaction"></a>

### 4. 实际同库CREATE事务

门外先按原本人内容准备真实必要资源集合、证据/版本/原资金计算目标、原固定策略内容与实际可核时点，不能把预览锁带到确认。T是唯一该跨owner命令编排者，P为周期/经济权威；S仅写自有初始固定依据，A继续真实来源权威，不接收P/T私有类型。原操作可靠结果优先核，不为重复确认重新固定。

| 顺序 | 实际调用/保护及可靠结果 |
| --- | --- |
| 1. 原短门 | REAL_WRITE_INTERLOCK→原CREATE operation排他，新RC，先核原完整结果/异内容；锁不可得或需要等待旧事务，退出共同门，在适当原排他下等待并重取全序。原提交不明不能换键。 |
| 2. scope/control | P lockRealCycleScope在稳定RealActiveKey/拟scope位置核无未可靠结束周期及原未知；S lockRealLifecycleControl在准确拟scope/control位置核无既存/迟到路径，均仅锁核本事务；不能因无现存行失去稳定键保护。 |
| 3. Account | 在A资源位置调用AC-07 readReconciliationResult及AC-01 readImpact等实际原短核能力，核准确绑定/真实能力/来源及影响、必要范围/修订/真实时效；初始取证与已可靠公共基线关系准确。不得用原lockComparisonForPublish伪装本次CREATE为比较/归属写，不触发外部获取或A业务更新。 |
| 4. Trading | 在T资源位置核自己实际公共/原请求、外单/可能H、旧遗留及必要事实/未存影响、原交付/完整成员头及实际当前性，准备已核中立P证据。源/P头变化、成员不能短核或有实际未知影响则退出，不能扫大集合持门；没有旧运行不等无外单或遗留。 |
| 5. Portfolio | lockRealCycleCapital核P真实公共/拟运行资本、来源/占用/认领、实际初始E0/原参数及必要完整头，原A/T已核证据同事务传递，不反向读T；不能证当前或实际来源不足不提交。 |
| 6. 末端资源 | 完整所需末端集合预先固定，遵原logicalBuy/share/application/flow末端稳定顺序；新run没有旧share。S initializeRealRuntime经ST-17原源排他核实际源及固定内容，建立初始snapshot/runtime/plan、原S分量回执；P commitRealCreate以已经保护的真实P资本及相应末端原根/来源认领资源写实际唯一活动资格/周期/完整初始经济及原P分量。必须所有必要早序资源保持至真实COMMIT；P资本锁核阶段不得先占需在S源/应用之后取得的末端flow锁，实际成员/顺序无法证明即退出重取；不持后序补取前序。 |
| 7. 回执与提交 | T保存原operation固定内容、真实新scope及P/S可靠分量/原实际createAt、原必要影响及准确结果。同一数据库连接及新RC外层一成全成，P/S方法不得各开REQUIRES_NEW/异步提交。真实外层COMMIT及相关依赖保护头可证发布前不显示已初始化/可用资金。仅可靠成功后由合法owner接续必要Market需求；不在短门中联网/解密/文件/调度等待。 |

实际需要长时间或不完整数据、时效即将到期时退出并按原有界准备重核，不能把未证结论当放行；真实提交时效/成员及控制发布竞争须工程验证。本人CREATE确认未可靠成效时，任何失败不得留下半套P资本/活动资格或孤立S snapshot；原公共已证事实与公共基线、原独立获取不被业务回滚抹掉。真实原资格/新影响在原锁内保持，禁止原T接纳/H或S正式轮依赖半套数据。若实际写/回执或发布未知，按下节核，不重做初始化、认领/快照/首锚，不以旧余额/查询查无判失败。

<a id="real-operation-result"></a>

### 5. 原结果及提交未知

复用共同OperationView和原operation持久回执组织；T保跨owner本人命令原操作/规范内容、实际目标/分量引用、原结果及必要保护证据，不立第二周期/资金状态或每次预览历史。P/S保存自身必要原分量回执。同一可靠原结果优先于后来活动run/源修改/删除或普通配置变化；异内容409，不用新UUID重复提交。

- 实际COMMIT未知/头发布未证保原operation、准确RealActiveKey/scope及可能资金认领/实际资格、相关依赖限制；真实外层P/S/T所有效果在同一数据库事务中，不能只查P资本、S快照或原HTTP回执来判未成。其他真实独立事实继续，必要影响无法缩小保相关公共范围。
- 原合法核查/有界恢复（不是GET）按同一原operation和稳定活动键及全部可能受影响资源排他，等待旧事务结束，封闭旧执行者及迟到写/发布路径，再以新RC核完整P资格/周期/初始经济及原来源认领、S固定/计划/控制、T原结果/保护及实际回执；若已可靠生效返回原结果，不重做；若可靠证明未生效且实际旧路径全部封闭、原本人授权/实际预览仍合法才可沿同键合法重准入，实质变化重预览，不能跳过原冲突或误换键。数据库不可读或证据不足继续未知。
- 原可靠生效但通知/头发布未证仍保护依赖动作，回读/真实保护有证后才报告完成。原操作GET/HEAD仅读取已经证实的原回执/实际待核原因，404/超时非未成；普通刷新、会话恢复不触发获取、核未知、经济写/创建/启动。普通重启按原AC-11与SYSTEM核真实旧执行者/数据身份，已初始化待START保持，原未知先核原键，不能按空运行重建。
- 真实持久操作/预览、资金来源、固定快照的必要证据按原E05留存防重，J09-5才确定安全清理；未知不删除。历史与当前实际状态分开，可靠原CREATE回执即使以后结束也不复活原run。没有实际活动/合法真实scope时不接受人工卖、取消、T-ACCEPT/Claim/H；本功能真实发送/撤单/试单及签名材料为0。

### 6. 验收（NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-18-T01 · V-01/18/20 X-13/25 | 手填基础资产、真实Spot USDT，BNB/非USDT/合约/错账户 | 规范并核真实资格，拒非法；无选币平台/逐键请求。 |
| TR-18-T02 · V-08/18/20 X-25/31 | 无绑定、STAGED、UID/权限未知、模拟访问 | 不冒称资格、不激活Key/测试发撤；模拟真实入口0。 |
| TR-18-T03 · V-08/19 X-22/25 | 首次公共无run，显式evidence、旧外单/遗留 | PUBLIC_ACCOUNT准确范围，不造request/run；复用AC-05。 |
| TR-18-T04 · V-08/19 X-22/25 | 重复/共享工作、预算耗尽/旧G/登记未知 | 同原work/预算，旧未完保留；不新池/重开slice。 |
| TR-18-T05 · V-08/11 X-25/28 | 初始取证、公共基线未可靠保存 | 不循环要求run、不当当前完整N3；P原基线先可靠。 |
| TR-18-T06 · V-08/20 X-25/27 | AC-07实际权限/来源分量不足、无合法原单 | 不造ExecutionDemand、假请求/订单或READY；保缺证。 |
| TR-18-T07 · V-02/18/19 X-07/22 | 公共价格需要准备、页刷新/预览及释放 | 仅原显式有限需求；无隐式获取/全币种订阅。 |
| TR-18-T08 · V-01/06/11 X-13/25/27 | 参数合法及非法、缺回撤、0容量、interval省略/非法 | 精确校验；合法默认仅interval；不静默改参数。 |
| TR-18-T09 · V-01/04/18 X-13/18 | 错源/版本、已删除或真实源配置变更 | 只读预览不fix，确认过期拒或重预览。 |
| TR-18-T10 · V-06/08/11/17 X-25/27 | 预览拟X、旧周期专用来源及原占用 | 只读准确影响，不预占/授权/取得资格。 |
| TR-18-T11 · V-05/08/18 X-03/25 | 错会话、旧预览/规范参数/原scope篡改 | 拒，不能凭摘要hash或前端已确认布尔。 |
| TR-18-T12 · V-01/06/17 X-03/13/25 | 真实门→P/S早序→A→T→P→末端，源删竞态 | 源先删拒或固定先成独立；不逆序、无跨私表。 |
| TR-18-T13 · V-06/08/17 X-25/27 | 同symbol两CREATE、不同symbol争公共资金 | 唯一活动及来源同事务，失败不半成。 |
| TR-18-T14 · V-05/06/08 X-03/25 | 新T事实/待交、A自然到期、P成员变化 | 无旧许可/待交空窗，退出重核。 |
| TR-18-T15 · V-01/06/11/17 X-03/13/25 | 在S快照、P认领、NAV、T回执各点故障 | 同库原子回滚，无孤立快照/首锚/半周期。 |
| TR-18-T16 · V-05/17/19 X-03/22 | COMMIT未知/迟到/锁超时及第二键 | 原键/稳定资格保护，旧路径封闭后新RC完整核。 |
| TR-18-T17 · V-17/18/19 X-03/18 | 同键可靠已成重送、异内容、后来源/周期变化 | 原回执优先，不二次认领/初始化、不复活。 |
| TR-18-T18 · V-04/05/17 X-03/18 | CREATE成功但未START、试调S/T/真实出口 | 待START无新正式轮/请求/真实发撤/Claim/Permit。 |
| TR-18-T19 · V-17/18/19 X-18/22 | 关页、GET/HEAD/SSE/重启、原数据不可读 | 不创建/启动/核未知写；真实原资格保留。 |
| TR-18-T20 · V-06/11/17 X-25/28 | 期初账户观察/初始配置与后来当前值 | 原参考及原初值保留，不将后来余额当期初或重建旧根。 |

<a id="tr-19"></a>

## TR-19 独立首次START

### 1. 入口与合同

POST cycles/{businessRunId}/start/preview 与 POST cycles/{businessRunId}/start；准确REAL scope、accountRef/symbol原归属，使用TR-18共用安全/原operation结果查询及显式evidence准备。没有新初始化/恢复入口；原ST-21/22、PF-19、AC-10/11完全独立。

| 类型 | 必须字段及语义 |
| --- | --- |
| FirstStartPreviewRequest | 准确原RealTarget/scope、expectedLifecycleRevision、实际当前S控制/应用/计划修订及必要当前已知依赖；不传本金/源替换/interval或anchor覆盖。 |
| FirstStartPreview | 当前可靠待START及原CREATE结果、现行实际应用及固定计划interval/身份（anchor尚未成立）、方向/拟RUNNING效果、原必要账户/资金/规则/来源/风险/行情/保护及实际保持项、confirmable/previewBasis/真实时效、actualReadAt；不在预览固定START时点。 |
| FirstStartCommand | 原独立operationId、真实准确scope/RealTarget、预期原资格/生命周期/实际控制/应用/计划及必要依赖、原本人准确确认引用；不能从CREATE回执自动触发、前端传任意anchor或清锁。 |
| FirstStartResult | OperationView data：原scope/symbol/account、唯一firstStartedAt、实际anchor/interval/planRevision引用、原可靠生命周期/实际控制及方向、保留限制与实际结果/影响、原P/S分量回执；APPLIED只指该首次启动可靠生效，非保证立即有轮/下单或当前全部资格。 |

<a id="real-first-start-eligibility"></a>

### 2. 启动前置及影响预览

1. P唯一活动资格及准确原待START完整CREATE证据可信；原首次启动未成立且无其它原启动/结束未知或旧推进路径。S读当前实际runtime/应用快照与格式/算法支持、实际固定计划interval及身份，尚未建立anchor；核原控制/方向及待启动合法变更、无旧正式轮/候选/请求（有实际冲突/未证则不能猜空）。START不重新读源策略或重建快照，原源合法已删除不阻当时已固定且可解释的当前snapshot；实际版本不兼容须如实待核，不能静默迁移。本人原CREATED不等START；历史原已START异键不得二次启动。
2. A当前实际稳定身份/环境/合法绑定及必要能力、来源/真实核清范围及适用客观保护，T实际共同真实出口安全基础/原责任、P实际资金/归属、原来源及风险经济基础、S固定执行条件与Market必要实际合法输入路径均按原R01、SYSTEM、AC-03/07/10/11、PF-17～19及N1/N2/N3实际合取。需要当前许可/规则、余额/锁定等分量时用原实际时效；不要求先试单/试撤，或先有正在执行原订单。不可把缺证的真实启动必要基础说成可启动，原灾后禁写/数据与身份/原生命周期损坏及真实出口基础未证保持，不通过START解除。
3. 区分本次实际启动必需的可靠基础（准确身份/当前绑定及权限、运行/固定依据、实际资金/来源和原保护可证明，真实启用的必要环境与实际行情路径）与各后续具体动作自身独立限制。原CREATE初始有证正E0及原后续合法变化必须可解释；已有待START合法资金/配置调整以现值核，不复投新周期专用来源。B暂不能足额或没有可用新容量不是要求重新初始化/缩B的理由；真实已知零规模/非正NAV、回撤锁存、混用等原独立原因如实保持，不能通过START借用资金、假造正NAV或恢复这些原因。若实际条件使本次必要身份/来源/启动资格不成立则不启动；已可靠独立可启动的原合法运行只在相关后续实际保护允许时执行。不会将独立局部限制当全局READY，不提前替具体BUY/SELL/取消核全部收费情景、价格、STP等，也不降低原实际真实出口每笔完整合取。已知来源合法但样本/指标暂不足，按ST-46合法缺证正式判断/必要等待，不制造历史预热、旧Candidate或要求等策略必然买入。基础事实/合法输入路径本身未证则保对应限制。
4. 使用TR-18显式合法evidence及原work/Market需求（门外），预览本身只读；显示实际方向及保持项、固定interval及将在可靠START时建立一次anchor、原资金/当前风险及不承诺立即交易。绑定原本人会话/真实期限、准确原scope、实际当前P资格、S控制/应用/计划、A/T/P实际必要依赖/头和实际影响。实质变化重新预览，无关显示变化不机械冲突；最后实际时效/保护必核。不会因CREATE、GET/页面开关、普通重启/混用解除自动START。

<a id="real-start-transaction"></a>

### 3. START真实事务及启动后责任

同TR-18原共同门/原operation→scope/control→Account→Trading→Portfolio→末端稳定序。门外准备完整实际必要集合及实际证据；以新RC先查原可靠operation结果，再P lockRealCycleScope和S lockRealLifecycleControl核原待START、唯一资格、S当前固定应用/控制/方向/计划及实际旧路径；A原AC-07/01按实际范围锁核当前来源/影响/权限/时效；T核实际真实出口/责任/事实/未存影响及原必要成员；P lockRealCycleCapital核当前真实经济及启动必要资金/风险依据。相关新事实/来源、控制、改绑、资金变动或原结束先生效则重核/重预览，不在门内重新获取或做大计算；缺证不走半启动。全部前序必要保护已证，实际S startRealRuntime保存原本人START真实业务时点anchor、固定interval、实际运行控制/必要代次及分量回执；P commitRealStart在同一事务推进原待START到可靠已START、保存同一firstStartedAt/计划引用及实际原回执/影响；T保存原operation完整结果。保原scope/资金/初始经济、应用、原方向设置、原固定interval及原限制，不重新初始或清原风险/混用/灾后/恢复责任。所有实际锁保持至可靠COMMIT与实际保护发布，不跨owner开独立事务；实际锚选择/提交线性化由真实时钟及工程证据保证，不用客户端或后来ACK/重启时点补造；时间未知不发布调度资格。

START与初始化、当前合法配置/来源影响、方向/应用/暂停、后续结束的真实先后以共同门和原准确资源决定；START与结束竞态原单向A-02保护：已可靠进入结束或结果未知不准启动；结束操作正文以后编制。可靠首次START后的原动作许可仍按T-ACCEPT/Claim/H各自实时当前性及PF-33/37、真实Account/Market、原S控制/候选完全核；START不生成任何订单/预占/Claim/Permit/签名材料/H，不开启遗留出口，不新增自动撤单。

可靠首次START及实际头发布后，S以原ST-46固定网格、P真实生命周期及S控制/原恢复门启动既有共享有界调度（通知只是提示，可靠状态可重读发现）。actual anchor=唯一实际有证firstStartedAt，interval不变；只允许当前合法点，不补CREATE至START期间点或可靠错过窗口；首点合法延迟仍用实际合法evaluationAt/knownThrough，不倒填。真正行情需求沿原MK-10由owner合法登记/共享/释放，不因每个symbol启动独立线程/秒任务或在业务事务中注册网络，需求失败如实显示实际限制，不改变可靠START时点。没有合法新正式轮不能生成候选；原Strategy H/计数由之后真实合法轮/事实推进，无新轮不预造历史。

原START失败及COMMIT/回执/头发布未知沿[TR-18原结果](#real-operation-result)核完整P原资格/实际首启、S原anchor/控制/实际计划及回执、T原操作结果与旧路径保护。未知不调度、不建第二anchor、不释放活动资格，保准确原scope；同键可靠重读不再次启动，异键对已启动只报真实原结果/实际不准入原因。普通重启未启动保持待START；已可靠启动且重启后沿原AC-11/ST-21/22逐运行本人恢复，保实际原计划/时点及独立保护；原未知必须先核原START，不能用resume、换Key或新ID重新初始化。普通关闭页面/退出不停止后台或开始结束。原结束单向最终交接、旧路径和历史责任严格留J09-2～5。

### 4. 验收（NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-19-T01 · V-04/09/17 X-03/18 | CREATE可靠待START、无独立本人START | 无新正式轮/订单，原活动资格不释放。 |
| TR-19-T02 · V-17/18 X-03/18 | 准确待START、错scope/symbol/account、未CREATE | 只允许实际原周期，拒无原身份/旧周期。 |
| TR-19-T03 · V-01/04/17 X-13/18 | 初始源已删/编辑、待START合法新应用 | 核当前实际固定snapshot/版本，不重读源或改interval。 |
| TR-19-T04 · V-01/04/19 X-01/13 | 原固定版本不支持、anchor/计划异常缺失 | 实际缺证拒，不静默迁移/用15s重建已存在计划。 |
| TR-19-T05 · V-06/08/20 X-25/27 | 权限/绑定/来源失效、真实出口基础未证 | 原必要启动前提不成立不启动，不试单/假证。 |
| TR-19-T06 · V-06/11/17 X-25/28 | 待START合法调资/B/容量调整 | 用当前合法值，初始值保持，不重复授权/首锚。 |
| TR-19-T07 · V-06/09/11 X-18/28 | 原风险锁存、混用/非正/灾后及独立保护 | START不解除，不借此取得实际违规新动作资格。 |
| TR-19-T08 · V-02/04/20 X-07/10/22 | 合法行情路径但样本不足/来源缺证分别 | 样本不足按真实缺证/等待；必要来源路径未证保限制，不补历史。 |
| TR-19-T09 · V-09/17/18 X-05/18 | 待START合法方向改变、本人首次启动 | RUNNING真实生效但方向保持，不重置双开。 |
| TR-19-T10 · V-04/05/18 X-03/18 | 预览只读/重送/实质修订变/错会话 | 不固定anchor，不隐式读写/授权；过期重预览。 |
| TR-19-T11 · V-05/08/17 X-03/25 | 新来源/事实/绑定/配置变化竞争最终锁核 | 真实顺序及全部必要依赖，旧依据不放行。 |
| TR-19-T12 · V-04/05/17 X-03/18 | S anchor/控制、P首次时点、T回执故障 | 同事务全成全败，真实头发布前不启动调度。 |
| TR-19-T13 · V-04/17/19 X-01/03/22 | 实际可信START业务时点、ACK晚到、时钟未知 | 唯一同一时点/anchor；不取ACK/客户端；未知不调度。 |
| TR-19-T14 · V-04/19 X-01/22 | 固定15s或其他合法interval、CREATE久等、首次唤醒过窗 | 不补待START或漏点，不改固定计划/墙钟对齐。 |
| TR-19-T15 · V-04/05/17 X-03/18 | COMMIT未知/重启、旧执行者迟到、异键START | 原键及准确资格保护，封旧路径新RC核，不重领启动。 |
| TR-19-T16 · V-17/18 X-03/18 | 可靠START同键重送、已START异键、后结束 | 原可靠结果优先，异键不再START，不复活。 |
| TR-19-T17 · V-09/17/19 X-18/22 | 已START普通重启、待START重启、START未知 | 分别按原本人恢复/待启动/原未知；不补anchor/新轮。 |
| TR-19-T18 · V-05/09/17 X-03/18 | 与原结束先后、旧scope、关闭页面 | 结束中/未知不启动；不新增结束或撤回入口。 |
| TR-19-T19 · V-04/05/08 X-03/25 | START成功后实际新买、卖/撤、源到期 | 每笔原全部保护独立；START自身真实发撤、Claim/Permit/签名材料0。 |
| TR-19-T20 · V-18/19 X-22/31 | GET/HEAD/SSE/读取历史、模拟 | 无业务写/新取数/自动启动/真实模拟调用。 |

<a id="j09-1-closure"></a>

## J09-1联合编制收口及开放责任

实际新增PF-39/40（12+22项）与TR-18/19（20+20项），共4功能74验收；S专项联合承接不重复计功能或验收。新增候选6HTTP（显式证据准备1、CREATE/START预览及确认4、原结果查询1），2组8候选公开Java方法（P5/S3），无新SSE/Account/Trading公开组，PortfolioDecisionInput五方法保持。P03累计70功能1336验收/24候选HTTP/12组50候选公开Java方法；Account仍11功能362验收/四组22方法。原P02 539项及原P/T/A成果保持；原容量/风险的真实范围由已确认A-01/A-03定向增补承接，原验收编号/实质保护不删改。原J09 A-02单向结束待后续正文落实；结束/清理/遗留不在本批假定已编制。

| 编号 | 后续真实工程及衔接责任 |
| --- | --- |
| J09-1-N01 | 稳定账户/environment/symbol活动唯一、无现存行锁/原未知及真实P/S/T同库RC、实际共同资源全序、源删/保存/配置/绑定/启动竞争、COMMIT/实际保护发布/旧路径、物理约束与ArchUnit；原B-04/E05-N01/F05-N03/07及J09-PRE-N01/03/08保持。 |
| J09-1-N02 | AC-01～07实际公开证据分量及真实初始化/START适用范围、真实权限/端点/资产/外单/遗留/未存影响及N3、公共初始根/来源授权唯一/真实并集/精确NAV/首锚、期初观察及资源；ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、B-02/B-05/J06-5-N02及全部J08工程继续开放。 |
| J09-1-N03 | A-01/A-03统一参数边界及原显式验收映射、历史值/实际表示能力、原固定计划首次真实anchor/COMMIT时序/重启、共享Market准备和调度/性能、原P02定向正式迁移、P04固定条件适配、J09-2～5与J10/P05的可靠结束/遗留/清理/查询。A-02不提前落正文；原运行中风险配置权限不扩大。 |

继承J09-PRE-N01～08、J08全部前置及各批NOTE（含A-01恢复）、J01～J07全部NOTE、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景、UX/PERF/SEAM/OPT、B-01～04 P0/B-05、N1/N2/N3、V-01～20/X-01～31、SEC、E05-N01～05/F05-N01～08、J04方案B/固定S/H01/H02/PF-32方案A及P04责任。targetCapacity=0原取值选择已由Human J09 A-01明确；仅收口取值选择，实际验证/历史值保护不关闭。所有工程NOT_EXECUTED。无新增R11或未确认实质A/B，未启动J09-2～5、J10、Codex、正式迁移、P04、代码或真实账户操作。
