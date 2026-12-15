# Trading｜原执行事实与身份

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS（见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。 不据此启用真实出口。

## 功能目录

| 功能 | 实际调用入口 |
| --- | --- |
| [TR-01 原订单与成交身份归一](#tr-01) | Trading内部 normalizeExecutionFacts |
| [TR-02 逐项费用与原事实修订](#tr-02) | Trading内部 normalizeFees / classifyFactRevision |
| [TR-03 统一事实归并及经济待交](#tr-03) | Trading内部 mergeExecutionFacts |
| [TR-04 经济待交及ACK恢复](#tr-04) | Trading内部 deliverEconomicFacts / recoverEconomicDelivery |

入口为内部职责名称，不是新增跨模块API或实际Java实现。原 mergeExecutionFacts 统一归并入口见TR-03。无新增REST/SSE；页面只经后续权威查询展示事实与完整性，不由GET触发核对。

依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R10](../../01-INDEX.md#joint-contract-navigation)、[E05](../../01-INDEX.md#joint-legacy)、V3 Trading固定批准原文（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/FACTS tr-01](#tr-01)、[Trading/FACTS tr-03](#tr-03)）、V3经济合同（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md`；现行：[Portfolio/ECONOMICS pf-01](../portfolio/ECONOMICS.md#pf-01)、[Portfolio/ECONOMICS pf-03](../portfolio/ECONOMICS.md#pf-03)）、V3账户核对（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE ac-01](../account/SOURCE.md#ac-01)）、V3模拟合同（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md`；现行：[Trading/SIMULATION tr-14](SIMULATION.md#tr-14)、[Trading/SIMULATION tr-16](SIMULATION.md#tr-16)）。旧STOP/ONLY_NEW、固定T/F、单BTCUSDT、全量普通轮留存按最新决议替换。

<a id="tr-01"></a>

## TR-01 原订单与成交身份归一

### 1. 输入输出及用途隔离

Trading唯一拥有原请求、订单、Fill及费用事实。Account保存外部观察及覆盖，不替Trading认定订单；Portfolio消费自有经济应用命令，不读Trading私表。真实私有流、原发撤响应、REST和Account回补最终使用同一事实归一语义。模拟使用自身合法观察，不经过真实账户入口。

| 输入 | 类型/必要性 | 含义 |
| --- | --- | --- |
| executionDomain | REAL / SIMULATED，必填 | 与实际入口及purpose一致；不由调用者任意改写 |
| sourceContext | 固定类型，必填 | REAL：交易所/environment/稳定账户、来源类型、端点或流epoch、实际获取/观察身份及binding/activation修订；模拟：scope、固定模型与原观察身份 |
| rawEvidence | 有界不可变正文或可读引用，必填 | 原值、实际单位、覆盖/完整性、来源适配版本；hash仅完整性辅助 |
| originalAssociation | 原关联或缺证描述，必填 | 已证原请求、订单、运行或公共归属；未知不强填当前scope |
| observedAt/receivedAt | 时间证据 | 实际观察/接收时间；缺值如实表达，不作成交时间 |
| businessAt | 有证原业务时点或UNKNOWN | 保原值/单位/归一UTC微秒及适用顺序依据 |

输出为内部归一结果：原事实候选及准确根、已证字段与未证字段、原关联证据、来源引用、内容等价/冲突/后继分类、实际影响范围。分类不代表数据库提交、经济应用、账户核清或交易许可。输入错误与已经观察到的模型外真实事实分离；后者不能因业务约束拒存。

### 2. 稳定身份

所有外部ID无损字符串；不以展示名称、时间、接收顺序、随机UUID或当前运行替换原身份。以下为逻辑业务键，物理主键及索引待正式逐表设计/工程验收。

| 对象 | 业务键/关系 | 保护 |
| --- | --- | --- |
| RealAccountKey | exchange + environment + stableAccountIdentity | 稳定UID及账户类别/主子关系证据；bindingRevision/activationId非经济身份 |
| RunScope | purpose + businessRunId | 固定symbol及base/quote；REAL另固定RealAccountKey |
| Intent | scope + candidateId 或 scope + manualOperationId，各自唯一 | 来源互斥；一intent一原request；接纳前候选非订单 |
| OriginalRequest | 原requestId及准确scope | 固定原payload、量价、类型、原依据、原占用；REAL clientOrderId在同账户环境终身不复用 |
| RealOrderKey | RealAccountKey + symbol + orderId | orderId缺失时保原request/clientOrderId待核，后证补关联，不新建另一原责任 |
| RealFillRoot | RealAccountKey + symbol + tradeId | 同时保orderId及准确关联；同根不同orderId是冲突，不以orderId附加键制造第二成交 |
| SimOrderKey | scope + simOrderId | BACKTEST/SHADOW；固定原request、模型及合法首目标 |
| SimObservationKey | scope + simOrderId + targetInterval | 原观察、可知性、处理顺序、结果；同目标不可重撮合 |
| SimFillRoot | scope + simOrderId + 原合法成交观察身份 | 全成/零成模型；无成交不生成Fill；不伪造exchange tradeId |

REAL与SIMULATED使用可区分的根类型，不比较裸ID；真实自身订单/成交身份不含runId、绑定或激活代次。已证普通外部订单不建立QSP经济根、请求或成本；真正相关占用、反向单/STP及身份未证的可能自身责任只保实际必要证据。只有真实原关联可证才归入自身事实。不能将查无原QSP请求当外单证明。未知发送无远端orderId保原clientOrderId、请求及可能责任，不造订单号。

真实交易所ID的准确唯一范围及同根映射仍须B-02真实来源验证；上述采用原批准V3的tradeId根并核orderId，不在未证来源冲突时启用新的替代键。

### 3. 原事实内容与归一顺序

| 内容 | 必要语义 |
| --- | --- |
| OrderFact | RealOrderKey/SimOrderKey或准确待核原关联；方向、原委托量价/类型、外部状态、已证累计量/余量、原clientId及别名、外部时间、覆盖和来源；未知字段不填0 |
| FillFact | 根、原order关联、方向、实际名义成交数量、实际成交价、实际quote、businessAt、业务顺序及来源；quote采用实际可靠来源，不拿近似乘积覆盖原值 |
| Association | 原scope来源/当前运行、独立遗留、公共或待核归属；实际原request/有证legacyId、独立P资产/保护映射（由P核），仅活动适用logicalBuy/share分配及原快照；未证不伪造 |

R13-4：已可靠接纳的独立遗留SELL原request归属其真实独立资产及新独立订单，旧scope仅来源值，无旧份额/旧管理授权；经本人实际撤单、未发送取消及归还产生的证据/回执按真实原键与责任版本关联。普通外部资产/成交不因此成为QSP遗留。
| FactEvidence | 实际原值、来源身份/修订、适配版本、时间单位、已证范围及冲突/后继依据 |

1. 核入口执行域、稳定账户/模拟scope、symbol及原来源上下文。不同UID/environment隔离；旧同UID Key晚响应可提供历史事实，不能刷新当前凭据资格。模拟拒真实凭据、账户、订单及Claim/Permit。
2. 先按真实根或模拟根识别，再核原订单关联及既有原请求。原clientOrderId有证别名才归一；不能按当前symbol、相近时间/金额或未匹配订单直接归当前周期。
3. 保留无损十进制及原源字符串；非法表示/精度资源不足保原证据及待核，不截断。原业务时间、外部更新、观察/接收时间分开；同timestamp跨源顺序缺证只允许顺序无关已证分量。
4. 订单累计成交量、均价、终态仅是订单观察，不生成虚构逐Fill。Fill实际超预占、容量超目标、异常资产/费用照实保留及限制实际依赖；不为配平裁量。
5. 比较同根实际语义内容、字段覆盖和原关联；来源重复不产生第二根。依据TR-02确定补充、冲突或可证后继。原归属待核时保事实与可能影响，不发布运行经济资格。

原订单发送知识、交易所状态、Fill完整性、费用完整性、经济应用、账户核清分离。Claim存在非已发证明；终态非费用齐全；STP阻止数量非Fill；真实迟到Fill始终归原退出而非当前退出。firstFill最早可信业务成交，晚发现更早事实可修当前事实投影，不改历史正式轮。

### 4. 数据操作、边界与展示

本功能门外纯归一及比较准备，不单独持久提交或发出经济命令；原事实保存、修订推进、待交及Portfolio影响登记必须进入TR-03的同一可靠T-MERGE，不允许本批内部入口成为绕过它的第二写入口。现有候选OriginalRequest、ExchangeOrder、SimOrder/Observation、Fill/fee及EconomicDelivery足够组织，不预设新表。真实原根定位需在后续原事务内重新核准确事实头与必要资源；集合变化退出重取。网络/分页/大计算不入共同短门。GET/SSE仅展示已知阶段、真实原因及可用详情；未知不冒充未成交或已完成。

### 5. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| TR-01-T01 · V-05/08/20 X-03/25 | 相同真实tradeId经流、REST、Account回补；不同receivedAt | 同根，等价内容无第二Fill；保原来源 |
| TR-01-T02 · V-07/08 X-24/27 | 同RealFillRoot但orderId不同、相同orderId而symbol/UID不同 | 前者冲突保原值及双方证据；后者准确隔离，不跨根归并 |
| TR-01-T03 · V-05/17/20 | 发送未知无orderId，后证原clientId对应orderId，重复回补 | 同原责任补关联；不重发、不新预占、不以查无释放 |
| TR-01-T04 · V-18 X-31 | REAL/BACKTEST/SHADOW同裸ID；模拟携真实账户或凭据 | 根隔离，模拟拒绝真实路径，真实私有读/发撤/密钥调用0 |
| TR-01-T05 · V-06/07/08 X-06/27 | 累计量/均价/终态但缺逐Fill；迟到Fill超过原预算或容量 | 不虚构Fill，不拒实际事实；实际责任及影响如实保持 |
| TR-01-T06 · V-03/12 X-06/17 | firstFill晚到更早真实时点；同timestamp顺序未证 | 当前事实按可证原时点修订，原轮不改；缺序只应用无关分量 |
| TR-01-T07 · V-08/17/20 | 旧周期迟到、新同symbol周期、同UID换钥及错UID | 原身份保持，不自动归新运行；旧响应不刷新新资格 |
| TR-01-T08 · V-07/08/18 | 已证普通外部人工无QSP关联、疑似漏单、错误scope | 外部只保必要实际资源影响不入经济，疑似自身待核不造身份/归属；范围准确 |
| TR-01-T09 · V-12/14/15 | 同模拟订单目标观察重复、真实无成交、缺失或旧时序失效 | 同根不重撮合；无成交/缺失分别保原因，不造Fill、不移IOC目标 |
| TR-01-T10 · V-04/05/08 | 归一后新事实头变化、T-MERGE未可靠完成 | 归一结果非许可；无单独发布/清pending；具体事务待J01-2 |

<a id="tr-02"></a>

## TR-02 逐项费用与原事实修订

### 1. 费用归一输入及输出

输入为TR-01准确FillRoot、原费用观察、来源范围、真实业务时点、实际源字段与适配版本。输出为同根费用事实的已证分量、覆盖关系、原项身份、修订分类、未证范围和影响。原币与历史估值不同；Trading不计算第二经济账，历史估值及经济使用归Portfolio/Market现行合同。

| 逻辑字段 | 必要性及含义 |
| --- | --- |
| feeItemKey | fillRoot内稳定费用项身份；来源无ID仅用有证语义键，不随机造项 |
| feeKind | 来源可证种类；未知原样保留 |
| asset / amount | 实际费币及有符号无损十进制，未知分别表达 |
| sourceRef / sourceRevision | 实际来源身份及其可靠修订/覆盖 |
| businessAt | 真实费用业务时点或缺证，非receivedAt |
| coverage | TOTAL / COMPONENT / 其他有证覆盖语义；总额与分项关系 |
| completeness | UNKNOWN / PARTIAL / KNOWN / CONFLICT；最终性另有实际覆盖证明 |
| revisionEvidence | 原值、后继/替代关系、来源完整性及冲突证据 |

费用金额0必须有完整性证明；缺费币或缺数量不能代0。总commission与分项若覆盖同一费用仅一次，能证明互不重叠才相加。实际同订单不同Fill允许不同费资产及混合收费。退款/负费原值照存，仅有证原费后继或返还关系才减少原目标，不当常规负费率。模型外收费（额外USDT买费、额外基础资产卖费或其他币）保真实原值及实际影响，不改变正常收费模型、原B或自动执行量。

### 2. 修订分类

sourceRevision属于准确来源，factRevision属于Trading原事实，二者不同。后者表示可靠归并后可复核的本地事实版本，不把更大数字当外部可靠先后。不同来源的修订号不直接比较。

| 分类 | 判据与效果 |
| --- | --- |
| DUPLICATE | 同根、同有证经济内容/关联及覆盖，无新实际变化；不新增经济效果 |
| COMPLETION | 原事实缺失字段得到相容可信证据；推进必要覆盖/事实修订 |
| CORRECTION | 有证后继替代原已知内容，保原值及替代依据 |
| CONFLICT | 同根已知值或关联矛盾而无后继证明；保双方、限制依赖，不末写覆盖 |
| STALE_ANCESTOR | 可证旧祖先重送；不回退当前事实及经济 |
| UNRESOLVED | 根、覆盖、费项关系或先后缺证；保已证分量及可能影响 |

同值但真实覆盖、最终性、时间或有效来源改变时仍可能是必要事实变化，不按金额相等丢证据；单纯重复运输信息不强制推进经济修订。原值被质疑而新值未证，不先撤成0。事实修订、经济目标修订和消费回执由不同owner维护，见[PF-01](../portfolio/ECONOMICS.md#pf-01)。

### 3. 处理及数据边界

先按原FillRoot识别费用，再核每项来源、语义键及总/分项覆盖；保原币分量和证据，按实际可证关系计算归一集合，不把未知类别分到最方便的资产。仅历史BNB等值缺证与费币/数量缺证分开；前者不否认已证原币事实。后者按真实可能资产及运行/公共范围保护。预计费率、BNB现价、账户差额不是实际费项。历史费用价格证据按[Market PRICE](../market/PRICE.md)；不在Trading实现费用历史估值主定义。

实际写入仍仅通过TR-03统一归并事务，费用/事实修订、必要待交及Portfolio影响同一可靠提交，不能先发布新费用头再异步补保护。原归并未知查原身份，不能靠新revision或重取来源制造第二根。本批不定义完整经济差额事务或实际发送资格。

### 4. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| TR-02-T01 · V-07/08 X-24 | 同commission总额与重叠分项重复来源 | 仅一次；覆盖不明保待核，不全相加 |
| TR-02-T02 · V-07/20 X-24/26 | 零费有证、数量未知、费币未知、仅历史BNB价缺证 | 四种依赖准确区分；未知不填0，原币已证不丢 |
| TR-02-T03 · V-06/07 X-24 | 不同Fill混合USDT/BNB/基础资产费、模型外额外费用 | 真实原值全留；不改B、不虚构正常收费或额外发送 |
| TR-02-T04 · V-07/08 | 费未知→10→可靠更正5→旧10重送；同根无后继矛盾 | 补充/更正/旧祖先/冲突分别处理；不另造Fill或回退 |
| TR-02-T05 · V-07 X-24 | 负费或退款无可靠归属、后证原返还关系 | 原值保留，只有有证关系才调整原目标 |
| TR-02-T06 · V-07/08 | 同数值新完整性证据、纯重复收到时间 | 前者保必要证据变化，后者不重复经济效果 |
| TR-02-T07 · V-08 X-27 | 新事实归并但影响登记失败 | 不允许部分发布；实际T-MERGE/故障待J01-2 |
| TR-02-T08 · V-17/20 | 原周期清理后旧费再次到达、原费项身份未证 | 不能按当前周期或新根再次扣；保必要依据/限制 |


<a id="tr-03"></a>

## TR-03 统一事实归并及经济待交

**P04正式用途补充：** 模拟原归并在实际原BT gate或SH P早序/S门及原T资源内核真实已成观察、scope/原根/费用/实际完整影响；原T-MERGE与P pending同事务，不读真实Account、不造T-PAGE或真实根。真实旧路径封闭及原未解按原实际owner合同，不能以旧epoch拒真实合法既成责任。

### 1. 调用与公开交接

唯一内部入口 mergeExecutionFacts；接受自身原发撤响应、合法私有流、A固定目标必要观察及模拟合法观察。A不调用T；T按AC-01读取自身目标。已证无自身关系的普通外部活动不形成P经济根；真正相关外部占用/反向单/STP或未知自身关联保实际影响，实际自身原事实不丢。模拟不读Account，不取REAL门或真实凭据。无新增HTTP/SSE。

| 输入/结果 | 必要语义 |
| --- | --- |
| MergeCommand | 原输入身份、执行域、原scope/稳定账户及symbol（未知关联如实）、实际固定原内容/引用、来源修订及合法上下文；Account来源另含deliveryKey及完整接收范围 |
| MergeReceipt | 原输入身份、可靠归并结果/事实修订集合、实际已接收范围、原经济待交关联及未决原因；MERGED/ALREADY_MERGED/CONFLICT/PENDING_EVIDENCE/RESULT_UNKNOWN不等于经济完成 |
| EconomicDelivery | 原事实根或原责任影响身份、准确factRevision、Portfolio自有影响登记回执、实际原内容/可读依据、适用范围、待交/准确消费回执 |

Trading负责后续经济工作主动调用Portfolio公开入口；Portfolio不反向拉Trading。J01-2定版登记入口见[PF-02](../portfolio/ECONOMICS.md#pf-02)，完整应用及经济ACK见PF-03/TR-04。当前可靠待交可扫描；不新增第二对外公开接口组或事件总线。

### 2. T-MERGE 处理

1. 门外准备TR-01/02归一结果，确定原观察/请求/事实、已有修订、实际影响及所需资源。REAL原身份若已交接，按[TR-23](LEGACY.md#legacy-late-evidence)和[DATABASE](../../03-DATABASE.md#legacy-data)定位实际独立责任/原根、原行存续归属及必要后继资源；原scope仅来源，不要求旧周期实体存续。原输入身份固定；直接响应/流使用原请求或来源原观察上下文及有证内容身份，不用接收时间或随机ID创造经济根。尚不能定位Fill时以准确原请求/观察责任身份登记可能影响，后续有证关联原根，不能当作虚构Fill。

独立遗留SELL仍以原真实订单/成交/费用根归并：T-MERGE保护真实request、订单和实际成交的稳定键，不复制根、不推导假旧周期/份额；后继真实结算及更正沿T-ECON与P原应用分量，重复回执/根效果为零。已归还后续变化依据原根及实际RETURN效果映射定位当前归属；实际新资产事实与原已归还分量的更正分别处理，不以新事实自动恢复旧周期或覆盖现有独立责任。
2. REAL短门按SYSTEM全序取得原操作、实际scope/control、适用Account来源/影响、Trading原请求/事实、实际独立遗留稳定键及成员、Portfolio公共/运行及必要遗留资产责任、末端原根等必要资源；仅模拟自身scope等价顺序。核固定输入及实际当前头，集合变更退出重取；网络/分页/大计算门外。Account来源即使历史修订已过期也不能丢真实迟到事实，当前性只决定实际新资格及证据适用性。
3. 同一原操作排他下以新RC视图查原接收结果；同键同内容复用原结果，异内容保冲突证据及影响。按TR-01/02识别真实根、补全、后继、冲突及旧祖先；不因订单终态、超预占或旧周期结束拒收真实已发生事实。纯重复无新经济效果，新的真实完整性/归属/责任变化仍是必要影响。
4. 在同一PostgreSQL事务保存T原观察接收范围、自身原订单/Fill/fee及必要真实事实修订、实际经济待交、真实独立责任及必要原行存续归属/成员、自身头和原回执；P registerPendingImpact同事务登记准确原根/修订或真实未决责任及影响。仅已证普通外部相关占用等事实证据按实际相关影响更新，不产生虚构经济待交或QSP成本；疑似自身归属未证的实际影响保留。登记失败或实际完整性不证不得半提交；不先T后异步P补保护。普通无关外部活动不生成交易事实账。无实际新效果重复仅必要接收证据。
5. T-MERGE可靠后释放事务及业务锁，Account来源按AC-01准确接收范围ACK；直接/模拟来源无Account ACK。Portfolio经济应用由后续有界工作消费原EconomicDelivery，当前不宣称T-ECON已完成。旧运输ACK不释放资金、容量或订单；真实原事实始终可读。

### 3. 未知及直接来源的失败保护

T-MERGE提交未知保原输入、原待交、可能责任及受影响范围；取得原操作与资源排他、等待旧事务结束、新RC核完整接收/事实/待交及登记回执。已可靠成功返回原结果，未证不ACK；查无仅在旧迟到路径封闭后可认未生效。原输入仍可重交原身份，不重发交易请求。Account已存来源由其pending及影响头持续保护；直接响应/流若归并未可靠保存，必须保持原请求/事实可能责任与适用保护，不把失败当无事实；不能可靠登记该限制时停止依赖新增动作，恢复先核原来源/缺口和持久责任，不凭丢失内存输入放行。实际故障证据待验，不宣称网络接收与数据库原子。

### 4. 数据及读取

复用原候选ExchangeOrder、Fill/fee、EconomicDelivery及原操作回执；必要原输入接收唯一、根/修订、实际来源范围、登记回执及未清影响可追溯；不复制Portfolio成本、资金或NAV。原事实头变化只由Trading发布；Portfolio自有影响头在同事务由Portfolio更新。原经济待交未可靠应用前不得删除必要事实；已可靠应用但运输ACK晚可用准确Portfolio回执证明该修订完成，不能以旧回执清新待交。T-ECON、经济消费回执和ACK完整协议见PF-03/TR-04。页面只显示已证归并/经济/核清阶段，不将MERGED冒充已成交或可用资金。

### 5. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| TR-03-T01 · V-07/08 X-24 | 同Fill直接响应/流/Account回补 | 唯一根、同有证内容不重复经济待交 |
| TR-03-T02 · V-08 X-27 | T-MERGE各写点、Portfolio登记失败 | Trading事实/待交/头与P影响全成或全败 |
| TR-03-T03 · V-08/11 | 直接收到自身费用归并后普通外部资产变化/实际NAV观察竞争 | P自有影响可见，旧资格失效；普通外部资产不造经济根，无P→T私表依赖 |
| TR-03-T04 · V-05/08 | COMMIT未知、ACK丢失、旧worker迟到 | 原身份核结果，不新根、不重发、不提前ACK |
| TR-03-T05 · V-08 | 一页多原事实部分接收、重复来源 | 未证完整范围不ACK，已证原接收可重查 |
| TR-03-T06 · V-06/07/17 | 迟到Fill、模型外费、旧周期原责任 | 真实事实照存，原归属及影响保持，不归新周期 |
| TR-03-T07 · V-08/10 | 同数值新证据、冲突、可证旧祖先 | 必要影响更新，冲突不覆盖，旧祖先不回退 |
| TR-03-T08 · V-05/08 | 新事实发布与H先后；集合变化 | 发布先则旧资格拒绝，H先保原责任；不逆序补锁 |
| TR-03-T09 · V-12/18 X-31 | 模拟合法观察与REAL同裸ID | 原模拟根独立，真实门/Account/凭据调用0 |
| TR-03-T10 · V-08/19 | 直接响应保存失败、DB不可用或重启 | 保原可能责任及缺口，不能证明安全则限依赖，不以失败作零事实 |
| TR-03-T11 · V-08 | 已可靠应用原修订但ACK晚，另有新pending | 仅准确原项可证完成，新项保持；不全局冻结或全清 |


<a id="tr-04"></a>

## TR-04 经济待交、应用回执及ACK恢复

**P04正式用途补充：** 模拟实际原交付与P原差额、receipt及ACK分别核原键/范围；原实际S/P/T门及原可证收尾允许已成事实必要接续，永久封闭/删除后不产生新经济或ACK副作用。实际未清责任阻整体删除；原必要回执及真实证据保，已合法删内部历史不可取不证明未成。详见[共同模拟](SIMULATION.md#tr-17)及[删除参与](SIMULATION.md#trading-simulation-delete)。

### 1. 内部调用

Trading内部 deliverEconomicFacts / recoverEconomicDelivery；通过PortfolioEconomicDeliveryApi的[PF-03](../portfolio/ECONOMICS.md#pf-03) applyEconomicFacts/readEconomicReceipt主动交付及查回，不新增Trading公开接口组或HTTP。输入为TR-03可靠EconomicDelivery原键、准确事实修订、PF-02影响回执、实际事实/证据及原scope来源/account、实际独立遗留责任映射；P独立核当前归属，不以T旧scope或legacy引用代P权威；输出为原交付准确可靠接收/应用/未解结果及运输ACK状态。Trading不计算经济目标或清Portfolio业务pending。

对独立遗留订单，真实经济分量及P实际资源集合不要求旧运行或S管理接续；P在原根/已应用值、当前独立归属和实际RETURN效果证据下形成经济结果/差额。后继事实改变已准备的归属/资源/责任依据时原准备失效，按原重准备/原键处理；不得将旧快照应用于已归还或更新的责任。

### 2. 可靠交付及ACK

1. 启动/普通有界经济工作扫描原持久待交；通知只唤醒。稳定游标用于遍历，不永久跳过早期未清项；不重取网络才能交已存事实。不另建消息代理、租约或每币种线程。固定原交付及实际事实版本，按PF-03准备调用，不能用最新事实覆盖旧原输入。
2. 调用PF-03经济应用；真实与模拟入口严格分开。应用返回之前不结束待交。只读查回执不触发应用；准确可靠回执丢失可按原交付/依赖组合查回。PENDING_EVIDENCE或可靠CONFLICT须看实际已接收范围与P自身未解影响承接，不仅凭状态或回执ID清待交。
3. 若对应交付的全部必要事实已可靠接收/记录且未解责任由Portfolio可靠持有，可结束该准确运输待交；实际已应用分量及未解范围仍分别保存/展示。若部分接收、无法证明影响承接、STALE_INPUT或RESULT_UNKNOWN则保对应待交。不能用APPLIED笼统清其他根或更新修订。
4. 经济ACK（Trading自身短事务）核原交付键、准确事实依赖及Portfolio可靠回执，保存已接收/应用范围、原回执引用及运输结果并仅终结该对应待交；同键同回执幂等，异内容待核。按共同资源顺序，不持Portfolio私锁反取Trading；ACK在T-ECON事务释放后独立完成。不修改Portfolio经济、原订单、实际预占或容量，不替Account核清。
5. ACK丢失/提交未知沿原ACK身份及共同排他查可靠结果，必要时重复原确认，不再执行经济增量。应用未知先查原T-ECON结果；查无须原操作排他、等待旧事务、封闭迟到路径后才能判未生效，再由原键合法续办；不新建Fill/经济根，不重发交易请求。已证实际应用但ACK晚，按准确原回执识别已完成分量，未解影响及新修订仍保护。
6. 原事实、必要交付与回执在实际恢复/防重/遗留责任仍依赖时不得删除；END时真实必要原行迁属独立遗留或共享实际责任，不依赖旧周期专属详情；安全清理按PF-01/E05及J09。普通GET/SSE不恢复、不重提，不显示运输ACK为交易成功或净收益已核清。

<a id="share-handoff"></a>
### TR-04 附属｜真实管理证据、经济后初绑及可靠接续（P06-F01）

不改变T-MERGE、T-ECON、准确经济ACK原提交集合及真实源/经济根。复用现有EconomicDelivery、PF-03原回执与S权威状态/关键事件，T唯一组织原成交交付及合法后续初绑，不新增协调器、任务表、T公开组或HTTP。

**管理分配前置。** 仅尚实际适用原运行管理分配的BUY事实、迟到/更正或后继补证确需PF-14管理判断时，T门外通过P readShareAllocationWork(MANAGEMENT_BASIS)固定全部真实可能归并成员/原创建、经济前序、原时刻及相关头；经S readShareManagement(PREPARE)取得真实初始/历史绑定、实际epoch首建及相关管理边界的完整证据。T以自身trading_request_subject、原request/真实T-ACCEPT回执及实际生效先后取得准确份额的历史卖出接纳证明/覆盖；后来撤销或零成交不抹去，只有完整有证原范围才允许证明此前从未接纳，Candidate不算。不可用当前活动单列表、最大revision、收消息时点或空行证明从未管理。原业务时序不明且各可行结果不等价则保UNKNOWN；确证原分配的后继更正不重新选择份额。

T-ECON最终仍由原真实调用路径按SYSTEM全序组织：原管理适用的REAL共同门→原交付/应用排他→P原稳定scope（SHARE_HANDOFF）→S readShareManagement(CHECK_LOCKED)同scope/control保护→适用A/T事实及原接纳范围→P资本→实际末端稳定全序。BT沿原实际槽/子run及S gate，SH沿P早序guard及S control，不取REAL门/Account。所有相关S管理变化与T适用卖出接纳、终结/清理必须遵同一实际早序保护；T最终核真实T成员/头，P readShareAllocationWork(CHECK_LOCKED)核自身完整候选、分配/前序及头，P在同一T-ECON核实实际管理输入与真实保护，执行原PF-03/14/25差额，不以T自报布尔替代。准备集合或依赖变化退出重备；无证负判断不猜，独立已证资产照存及实际未解影响保留，不能用无证管理状态拒收真实事实。T-ACCEPT实际卖出同原request/subject/接纳回执保其历史边界，零成交核清亦不删仍被迟到/更正依赖的证据。可靠END后走独立遗留/实际公共路径：按原稳定键及必要实际受影响活动早序核交接与真实封闭，不要求旧P周期行或S管理史存续；原T事实、A来源、独立P资产/原占用/应用及末端资源仍按原共同全序取得。管理旧prepared在交接后失效并重准备；不调用旧scope SHARE_HANDOFF/旧S CHECK_LOCKED以取得真实事实应用资格，不创建旧share或初绑。交接或原归属不证时保实际影响及原事实、只应用独立已证分量。

**持久接续及恢复。** 仅对可能有管理分配/首次创建的真实原交付，在原T-MERGE同事务令EconomicDelivery的share_handoff进入待核（独立于transport_knowledge）；后续P独立补证确有PF-14待核由原PF-03持久影响通过PENDING_PAGE发现，原T根/交付关联须可恢复，即使ACK已完成也按原键合法接续，不为此造新事实版本。正常扫描以准确scope及实际稳定有界游标遍历经济待交、share_handoff未闭合和PENDING_PAGE，公平保旧项；模拟只由合法BT槽/SH实际编排驱动，禁止自主推进已封闭位置。不存在应管理创建的可靠完整证据才可关闭相应接续。

1. 原需管理分配的实际T-ECON调用前，在原T交付已有持久记录上可靠登记本次准确原应用键/依赖组合与待核范围（复用原版本及回执定位，不给每次retry新ID或任务）；旧尝试未知先原排他/封闭及新RC核完整结果，再合法续办。变化导致需要真正后继依赖才登记该真实后继，不覆盖仍需核查的原键。故P可靠COMMIT而T进程崩溃时，扫描原记录可按准确readEconomicReceipt原键/依赖查回；不凭最新回执或ACK倒推未成、不重复经济差额。若P已收但实际管理缺证，P保原未解且T继续必要管理接续，不假造完整share；仅实际有证后继补齐P原分配。
2. 读取准确可靠P回执中的本次全部实际首次创建引用及管理未解范围。用现有share_handoff保存每个实际原创建键、原P回执/分配引用和未完/已知效果或未知，归并/重复或已证原分配更正不另造初绑。不得凭P应用APPLIED/ALREADY_APPLIED或仅某个share存在将所有成员标完成。经济运输ACK依TR-04原第3～5步独立完成；ACK提交先于S、晚于S或丢失均不改变S接续发现及未解经济保护，不把初绑完成设为经济ACK新前提。实际PENDING_PAGE后继可恢复原交付管理接续；仅真正无待证管理/创建且该实际范围均已准确完成/可靠封闭才清对应share_handoff待办，不清别的原根或后继。保实际必要原键/回执及防重，普通无管理事实无新增写。
3. 每个真实新share按(scope,shareId,creationAllocationRef)原键门外读CREATION_POINT及S原固定配置/适用basis，按上述全序在独立后续短事务取得原交付/初绑排他及适用P/S早序、T原交付范围、P当前归属/经济及末端资源；适用A前序必须在T之前取得。P CHECK_LOCKED提供同一真实事务证据；S经initializeShareBinding按[ST-13](../strategy/APPLICATION.md#initial-share-binding)写自己原绑定/适用阶段/原关键事件/初绑身份。T原行及实际接续成员早已按序保护，可同外层保存对应可靠S回执引用/完成效果，外层COMMIT可靠才生效；若S原结果已成仅回收原效果，不重建/覆盖后来合法改绑。原P经济不在该后续事务重做。初绑所需依据缺证保真实待接续及相关限制，不能因为ACK已成或S状态不存在而新造配置、H、轮/触发或许可。
4. 原T-ECON未知、初绑事务请求未到/COMMIT响应丢失、T接续记录未知、旧worker迟到、集合/归属变化分别按原应用键或初绑键及真实资源排他等待旧事务、另发新RC查完整效果，原查无与旧路径实际封闭独立；原登记/封闭自身未知不推进。已成经济与已成初绑分别复用；只续已证未完原合法部分，不用后继修订或重启新键重立原经济/绑定，不借旧scope/代次恢复旧交易。普通GET/SSE/readExecutionProgress只报告，不执行恢复。
5. 真实结束竞争遵各原owner生命周期：原END/FINAL_SEAL实际封闭新管理写及所有接续旧路径，真实未成/未知及实际影响保原结果/证据；REAL E05不额外要求所有外部未清先结束，已可靠结束后只按独立遗留/公共实际事实及原责任处理，不创建旧S/P份额。BT/SH合法正常前序/执行进度或栅栏/必要终结必须核实际接续结果，不得将ACK当全闭包；原允许缺估值等情形不新增阻断，只有真实终结证明不再适用管理、无待执行旧路径且原正常条件成立，才按真实原终结记录不再适用而非伪造初绑成功。SH异常仍须原四条件及真实完整未解；SH受损未解不得据永久封闭直接删除。BT失败只核实际归属、原事务和全部旧执行/写入路径的可靠封闭，保存真实原已成效果与必要未知，按BT-20终结；不修复虚拟账本，满足真实依赖与整体范围条件后可依BT-26/27删除。原已成历史、未解依赖、实际防重及旧路径证据按TR-26/PF-45或P04-A01保留，无必要且合法可删后可精简，不新增永久历史账本。

6. 原创建后即形成数量尾量时，T按同一创建引用先核实际管理适用性。P可靠退出已成且无适用管理时，凭原效果、当前归属及S同一保护下的实际状态记录该成员已无初绑需要，保原创建及真实历史，不制造绑定或H；尚未证实退出且仍适用者按原初绑接续，不能相互等待。先成初绑保原证据并依实际退出结束资格。旧准备一律重核，运输ACK不能关闭此接续。

### 3. 数据与验收

沿TR-03 EconomicDelivery及原回执组织准确运输结束、已可靠接收/应用范围和未解状态，不建立第二套经济账或永久ACK历史平台；必要原身份及防重依据按实际责任保留。以下全部NOT_EXECUTED：

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| TR-04-T01 · V-07/08 | 通知丢失、重启、重复交原事实 | 扫原待交，不重下网络，不重复经济 |
| TR-04-T02 · V-08 | T-ECON成功回执丢失 | 查原可靠回执，准确原分量差额0 |
| TR-04-T03 · V-08 | 部分接收与完整接收但仍待证对照 | 仅后者在P可靠承接时可结束运输，经济pending保持 |
| TR-04-T04 · V-08 | 旧经济ACK晚于新事实修订/另一根 | 仅原交付结束，新项不清 |
| TR-04-T05 · V-08/19 | ACK写点失败/COMMIT未知、旧worker迟到 | 查原身份，不提前释放或另造根 |
| TR-04-T06 · V-05/08 | 应用未知、普通查询查无 | 不猜未生效，不重发原交易；原排他/封闭后才续办 |
| TR-04-T07 · V-08/10 | 可靠应用但ACK延迟、尚有未解费用 | 精确分量独立可证，不全局冻结或放行 |
| TR-04-T08 · V-17/18 | 旧周期清理及模拟原交付恢复 | 必要证据不丢、真实私有调用0 |

## 本批边界与开放责任

J01-1 TR-01/02原事实身份保持；J01-2 TR-03已展开统一T-MERGE及经济待交，AC-01/PF-02定版来源交付及影响登记；J01-3 TR-04/PF-03已展开T-ECON及经济ACK。保N1/N2/N3、B-01～05、V/X、52 NOTE、69原场景、539项验收、F05-N01/04/05/06、E05-N02/04、SEAM-01/05/06及P03-N01～08全部适用责任。真实端点ID范围、费用项/覆盖、精度、来源顺序、PG约束/故障及清理后去重均待验。不得以本稿关闭任何工程门槛。
