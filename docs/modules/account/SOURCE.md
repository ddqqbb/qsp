# Account｜原观察与可靠来源交付

> P03-MIG-5 正式迁入：本文为Account正式设计正文。原J01～J10批次题注、当时授权状态、自检和NOTE为历史记录，不是当前授权；已确认的J04 A-01、J09 A-01等现行规则及原安全、留存、技术待验保持，以实际功能条款、[共同设计](../../02-SYSTEM.md)、[唯一DATABASE](../../03-DATABASE.md)及[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)为准。P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`；全部工程NOT_EXECUTED。

> P03 J01-2 临时功能稿，DOCS_ONLY；未独立审核、未Human验收，全部工程NOT_EXECUTED。本批AC-01仅定义可靠保存及公开交付；私有读取调度、具体端点与预算、账户比较及凭据操作留J08。

> P03 J08-2 DOCS_ONLY；父基线 df1ae751（历史出处：`ddqqbb/qsp@df1ae751eadcf7626586047ba6d8bcab4659d8eb`）。Human已认可J08-1成果、自检及J08-1-N01～03，现新增AC-04/05；原AC-01历史说明及完整功能正文保持。无工程执行、独立审核或Human验收。

## 功能目录

| 功能 | 入口 |
| --- | --- |
| [AC-01 原观察可靠保存及交付](#ac-01) | 内部 persistPage；公开 AccountSourceDeliveryApi |
| [AC-04 真实来源能力、必要覆盖及原观察接入](#ac-04) | 内部 planRequiredCoverage / prepareSourcePage / ingestPrivateObservation |
| [AC-05 新外部获取公开入口及持久有界工作](#ac-05) | AccountSourceDeliveryApi新增两方法；内部原统一work |
| [AC-17 公共本人按需核对](#ac-17) | POST /api/account/reconciliation/reconcile |
| [AC-18 公共核对及原获取进度](#ac-18) | GET /api/account/reconciliation；GET /api/account/reconciliation/progress |
| [AC-21 Account权威变化通知](#ac-21) | GET /api/account/events（SSE） |

依据：[SYSTEM共同顺序](../../02-SYSTEM.md#coordination)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[R10](../../01-INDEX.md#joint-contract-navigation)、固定V3账户核对（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE ac-01](#ac-01)、[Account/SOURCE required-coverage](#required-coverage)）、[Trading事实](../trading/FACTS.md#tr-03)、[Portfolio影响](../portfolio/ECONOMICS.md#pf-02)。不新增HTTP/SSE，普通GET不执行来源获取/交付或恢复。

<a id="ac-01"></a>

## AC-01 原观察可靠保存及交付

### 1. 调用及公开合同

Account只保存实际外部观察、覆盖、来源及影响权威，不认定Trading订单或Portfolio经济。Trading消费订单/Fill/费观察；Portfolio直接消费无Fill流。Account不回调两者，不读取其私表。下列为候选公开Java接口组（逻辑签名，非实现代码），只接受REAL准确稳定账户及合法来源范围：

| 方法 | 调用者及结果 |
| --- | --- |
| readPending(DeliveryQuery) → DeliveryPage | Trading / Portfolio按各自固定目标读取已可靠保存待交；只读、有界 |
| readObservation(ObservationRef) → ObservationView | 同目标读取实际不可变原内容、覆盖及修订；不重取网络 |
| readImpact(ImpactDemand) → SourceImpactBasis | Trading / Portfolio读准确范围的来源头、未清影响及必要来源回执；最终事务可按共同顺序锁核当前值 |
| acknowledge(SourceAck) → AckReceipt | 实际目标owner于接收事务可靠完成并释放原锁后确认准确来源修订 |

内部persistPage接收原合法READ_HANDOFF/acquisitionId及实际响应或流观察。私有读材料、权限、请求预算及网络工作仍遵守原Account合同；本批不新增读取许可或实际端点。模拟拒绝调用上述真实来源能力。

### 2. 逻辑类型与身份

| 类型/字段 | 必要语义 |
| --- | --- |
| SourceScope | exchange/environment/stableAccountIdentity、sourceKind、实际asset/symbol集合或明确未知范围、能力修订；不以当前runId限外单 |
| AcquisitionKey | 准确账户及原acquisitionId；真实获取前固定；pageRangeKey为规范端点/参数/边界，不含签名、重试次数；流使用稳定epoch/原观察身份及来源可证序 |
| ObservationRef | Account自有稳定观察ID及准确sourceRevision；原获取、原响应正文或可信可读引用、原业务时间/单位、实际观察接收时间、binding/credential修订、适配版本 |
| Coverage | R必要范围、C已证明完整范围、G缺口及续接依据；均含准确来源/能力、半开时间或有证ID边界 |
| DeliveryKey | observationRef + sourceRevision + 固定目标（TRADING或PORTFOLIO）；一观察多个目标须按实际可证分量分别交付，不重复同一经济效果 |
| DeliveryItem | deliveryKey、实际原内容或可靠引用、原范围及影响；无Fill流保sourceFlowRef及有证别名；不造Fill |
| DeliveryQuery / DeliveryPage | 准确账户、目标、范围、稳定游标、limit；返回有界已存项、下一游标、实际范围；默认100、最大200为本地候选读取上限，不是来源页大小 |
| SourceImpactBasis | 准确需求、覆盖/来源/影响头、相关未清delivery及未解来源证据；不能只用READY |
| SourceAck | deliveryKey、准确接收结果身份及修订、已可靠接收范围；不含秘密、不以运输确认替经济回执 |
| AckReceipt | 原key、ACKED/ALREADY_ACKED/CONFLICT/NOT_PROVEN/RESULT_UNKNOWN、准确范围及原结果引用 |

每项原观察保持实际正文及证据可读，hash仅辅助。原获取修订不等于外部事实修订。一个来源页含多个订单/费或流时，可按实际目标/有证子范围交付，未能拆分则保其可能影响；ACK必须覆盖对应原交付完整接收，不以单个子项成功确认整页。未证账户身份隔离，不向旧运行交付。旧同UID凭据晚响应仅可保存实际历史事实，不刷新当前权限或新鲜度。

### 3. T-PAGE 有序处理

1. 门外按原获取身份准备响应、验证实际来源身份/时间/字段、计算有证覆盖增量及缺口、固定目标和可能影响范围。仅网络成功或最大游标不证明完整。空/短/满页、同时间饱和、缺中页、旧GTC按实际来源判据处理；无法证明保G，不能lastTime+1跳记录。
2. REAL短门内按SYSTEM顺序取原操作排他及实际需要的Account来源/影响资源；核原获取、来源能力、当前头和集合，变化退出重新准备。原已合法读取但随后停用的响应仍核准确账户并保实际事实，不授新读写资格。
3. 新READ COMMITTED视图核原acquisitionId及完整原结果。同键同内容返回原回执；同键异内容保存冲突/实际影响，不能覆盖；确认新的外部获取才用新acquisitionId，不将重取当新经济事实。
4. 同一T-PAGE提交原观察实际内容、可靠C增量/G及续接、固定目标pendingDelivery、来源/影响头和原获取回执。已知新事实或未解影响先可靠使依赖旧头失效；未证范围不得标完整。纯重复运输不制造业务变化，新增实际覆盖/证据仍须推进必要头。
5. 提交可靠后才允许公开读取该delivery；通知只唤醒，不作为事实。提交未知不交未知摘要、不推进完成游标；保原键及限制，按SYSTEM原排他、等待旧事务、RC视图查原结果，查无需封闭旧迟到路径。DB不可用停止新外部扫描，已在途原响应按原身份处理；不把内存通知当持久交付。

### 4. 待交与ACK

readPending按稳定原身份/游标有界读取；重复读取、崩溃及通知丢失可扫描原持久待交，无须重新访问Binance。游标只用于遍历，不表示此前全部处理；扫描不能永久跳过更早未清项。无需独立消息代理、租约平台或每来源线程。readObservation仅返回合法目标及准确修订；不存在/不可读/冲突明确表达，不能据404判无责任。

Trading可靠T-MERGE覆盖全部该delivery所需接收范围后，或Portfolio按[PF-04](../portfolio/ECONOMICS.md#pf-04)无Fill来源可靠接收/应用原流并保存自身未决影响后，释放原事务锁，再调用acknowledge。ACK核原目标、原观察修订及可靠接收回执；只结束该准确交付，不清更新修订、其他目标、G、未解归属/核清原因。旧ACK不得推进新源头为已核清。相同ACK重送返回原结果；异内容冲突；结果未知查原ACK身份。接收证明不足保pending。Account不跨owner读私表，接收回执由合法目标公开契约提供，不能由浏览器伪造。运输ACK不代表T-ECON或RECONCILED。Portfolio来源ACK须有PF-04准确可靠接收回执及完整交付范围；已可靠接收但经济未齐时自身未决影响持续，部分接收不ACK整项。T-ECON结果未知不ACK，ACK未知按原确认身份核查，不再次应用原流。

### 5. 数据及保护

复用DATABASE的外部来源/获取、可靠待交、资金流来源及核清对象；必要原获取/观察/目标修订唯一性、覆盖/缺口、影响头和回执可追溯。不强制每字段独立表；物理DDL留后续。Account影响按实际账户/asset/symbol/原责任范围，未知共享影响保守覆盖可能依赖；有证无关不冻结。源页可靠提交后旧资格即失效，不等Trading消费。已证接收且对应经济/其他依赖全部完成时，允许凭准确证据判断该项已处理，不因运输ACK延迟一概冻结；Account不自行认定经济完成。具体外部一致比较及预算见 [Account/SOURCE acquisition-budget](#acquisition-budget)、[Account/RECONCILIATION ac-06](RECONCILIATION.md#ac-06)、[Account/RECONCILIATION ac-07](RECONCILIATION.md#ac-07)。GET/SSE仅展示已知来源、缺口及阶段，不触发核对。

### 6. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-01-T01 · V-08/20 X-25 | P1可靠、P2失败、P3可靠及重叠回读 | C/G准确，不最大游标填洞，已存P3可交 |
| AC-01-T02 · V-08/20 | 满页同桶1001、空页/短页能力未证、旧GTC | 不跳同时间、不宣称完整，保原责任 |
| AC-01-T03 · V-08 X-27 | T-PAGE各写点失败/COMMIT未知 | 全成或无已证提交，未知查原键，不推进游标 |
| AC-01-T04 · V-05/08 | 新页先提交与T-ACCEPT/H竞争 | 旧依赖即时失效；H先保原责任 |
| AC-01-T05 · V-08 | 通知丢失、重复读取、重启 | 扫原持久待交，不重取网络或造新经济根 |
| AC-01-T06 · V-08/11 X-28 | 同页订单与无Fill流、部分子项已接收 | 准确目标及完整接收范围，不提前整页ACK |
| AC-01-T07 · V-08 | 旧ACK晚到、新修订、新目标未交 | 仅准确原交付结束，新pending/G不清 |
| AC-01-T08 · V-08/18/20 | 同UID旧Key晚响应、错UID、停用先后 | 历史归属准确，旧响应不刷新资格，错UID隔离 |
| AC-01-T09 · V-18 X-31 | 模拟/错目标/跨账户调用及普通GET | 拒真实来源越权；GET业务写0 |
| AC-01-T10 · V-08/19 | 有证无关影响、未知共享影响、ACK在途 | 按实际依赖限制；准确已处理证据可独立核，不全局READY |

本批不关闭B-02/B-04/B-05、N3、F05-N05、E05或任何原工程待验；实际端点、覆盖、预算、PG原子性、故障及源时序待证。完整来源取得、账户比较、权限和安全已由 [Account/SOURCE ac-04](#ac-04)、[Account/SOURCE ac-05](#ac-05)、[Account/RECONCILIATION ac-06](RECONCILIATION.md#ac-06)、[Account/SECURITY ac-02](SECURITY.md#ac-02)、[Account/SECURITY ac-08](SECURITY.md#ac-08) 定义，实际来源及工程仍待证。

<a id="ac-04"></a>

## AC-04 真实来源能力、必要覆盖及原观察接入

### 1. 入口及分工

内部 planRequiredCoverage / prepareSourcePage / ingestPrivateObservation；只由Account原合法来源工作调用（AC-05）、原AC-02有限验证或已证私有流接收。AC-04定义实际来源范围、能力、覆盖计算及事实接入，不直接做外部核清比较，不另起工作/经济权威。依赖[AC-02/03](SECURITY.md#ac-02)、[AC-01](#ac-01)、[Trading原事实](../trading/FACTS.md#tr-01)、[TR-12](../trading/EXECUTION.md#tr-12)、[PF-04](../portfolio/ECONOMICS.md#pf-04)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#account-data)、[R10资金](../../01-INDEX.md#joint-capital)及[原E05](../../01-INDEX.md#joint-legacy)。固定V3 账户核对（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE required-coverage](#required-coverage)、[Account/SOURCE coverage-algorithm](#coverage-algorithm)、[Account/SOURCE ac-05](#ac-05)）、ACCOUNT（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/ACCOUNT.md`；现行：[Account/SECURITY ac-02](SECURITY.md#ac-02)、[Account/SECURITY ac-03](SECURITY.md#ac-03)）、经济（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md`；现行：[Portfolio/ECONOMICS pf-01](../portfolio/ECONOMICS.md#pf-01)、[Portfolio/ECONOMICS pf-20](../portfolio/ECONOMICS.md#pf-20)）、TRADING（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/FACTS tr-01](../trading/FACTS.md#tr-01)、[Trading/EXECUTION tr-12](../trading/EXECUTION.md#tr-12)）及VERIFICATION（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/VERIFICATION.md`；现行：[04-DEVELOPMENT p05-joint-verification](../../04-DEVELOPMENT.md#p05-joint-verification)、[04-DEVELOPMENT real-gate](../../04-DEVELOPMENT.md#real-gate)）的有效N1/N2/N3语义保持；单BTC及BNB旧运行NAV按R10替换。

只使用准确专属Spot子账户、真实环境、当前合法READ及原允许凭据，STAGED仅AC-02本人有限验证例外；无主账户Key、试单/试撤、自动划转/提现、借READ开其他产品交易。所有模拟真实解析凭据/私有调用/Claim/Permit/发送H为0。Account拥有原来源和影响，不认定订单最终责任/Portfolio归属及经济；不反向读T/P私表。独立公共范围无需活动运行；既有E05本人按需核对走同一工作，不增加遗留专属监控/定时查单或旧周期发撤入口。

<a id="required-coverage"></a>

### 2. 范围、证据与实际输出

复用AC-01 SourceScope/AcquisitionKey/ObservationRef/Coverage及AC-02 EvidencePart，不改原类型语义。以下为具体需要表达的逻辑分量（不是新表）：

| 分量 | 实际字段/不变量 |
| --- | --- |
| RequiredCoverage R | 准确StableAccountKey/environment、PUBLIC_ACCOUNT或实际REAL原scope（查询遗留仅准确原身份）、用途及触发原操作/责任、sourceKind、asset/symbol集合或明确未知集合、准确原orderId/origClientOrderId/flowRef或所需原历史、规范时间半开区间/有证ID上下界或明确点查询/快照需求、源时间单位/实际逻辑边界、能力及适配版本、实际完整性判据；说明本次为何足够。 |
| SourceCapability | 准确账户/环境/适用凭据与能力修订、端点/事件类型及允许参数、实际权限、字段/精度/ID域/过滤/排序/包含边界/保留期、最大返回与分页可证规则、时间/生效/跨源顺序及当前逻辑边界能力、响应重量/资源限制、证据引用与分量状态。公开资料为候选，不是PROVEN。 |
| C、G | 以原R的准确来源分区记录已可靠保存且有证完整的范围C、R尚未证明部分及饱和/未知集合/顺序/能力/边界/异步缺口G；保存原因、证据、影响及可靠续接。C可不连续、可有证撤回相应错误覆盖主张（保原观察），不以单调游标/最大值作权威。 |
| PagePlan | 规范pageRangeKey（稳定账户、端点/参数/范围、能力/适配语义；不含签名时间、尝试次数、Key尾号）、精确待取分区/点、必要限制及实际证明目标、原work/slice与源身份；acquisitionId每次实际获准尝试前固定。 |
| PreparedPage | 原真实获取/流身份及授权上下文、实际原响应正文或可读非秘密引用、原字段/单位/业务时点/接收时间、已证子范围/缺口/续接、拟原目标分量及可能影响、真实能力依赖；门外纯准备，不单独写C或经济。 |
| SourceReadResult | NOT_READ/PARTIAL/STORED（按准确读取/保存范围）、原观察及C/G/回执引用、必要源/影响头和原因。STORED允许已保存事实仍有G、pending或比较待核；不表示已核清。 |

实际R由合法caller需求和Account实际证据确定，不能把调用者给出的已知symbol当完整集合。公共USDT、BNB、所有实际受影响基础资产、其他已知相关资产、可能占用它们的外部symbol、外单、所有必要在途/未决请求/取消/旧GTC及E05遗留责任均须覆盖；T通过AC-05提交自己掌握的原责任身份/必要范围，不要求Account私查。发现新资产/symbol/原关联/未知范围时可靠保存实际观察及影响/新需求缺口，下一合法有限计划纳入；原R修订和原调用回执不悄悄改为“原已完整”。有证不相关的资产/活动保其真实公共事实，不自动纳入策略/强制清空/一概冻结；未知共享影响保守限制。

R按真实动作/原责任决定，不等全部账户生涯。首次未分配资产可以有证当前基线，不能因有限窗口而忘已有未清责任，旧库/灾后不能重建初始基线。新REAL周期受管基础资产0；公共BNB只一份，不进运行NAV。无Fill流/余额差及资金授权分别表达，Account不把转入USDT直接变本金，不把已有基础资产按现价认领，不将BNB交易费用造中性流；实际原币事实及归属影响仍留。

<a id="source-capability"></a>

### 3. 真实来源能力矩阵（公开候选，不是实测）

2026-12-05核读 Binance 官方 [Spot Account REST](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/account)、[Sub-account Asset Management](https://developers.binance.com/en/docs/catalog/vip-and-institutional-sub-account/api/rest-api/asset-management)、[Spot User Data Stream](https://developers.binance.com/en/docs/products/spot/user-data-stream)、[Spot WS User Data Stream](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/ws-api/user-data-stream)、[REST limits/security](https://developers.binance.com/en/docs/products/spot/rest-api)。本表具体能力及原字段映射是候选；必须另行取得准确子账户/环境、实际Key、实际版本、合法READ证据及覆盖/时序证明。公开资料差异不擅选便利解释；接口未证/不可访问保G/B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN，报告实际影响及必要Human取舍；不换主Key或扩大写权限。

| 来源 / 候选入口 | 需要保存和核证 |
| --- | --- |
| 身份、余额、锁定、权限及实际费率/filters | 复用AC-02/03 account、apiRestrictions、commission、myFilters、exchangeInfo等实际依据。余额按真实asset/free/locked、源边界/过滤与时间；未列资产不猜0；费率预测不是实际fee；公共和私有规则各自作用域。公开规则走Market实际有证来源或既有公开资源，不另建公共行情获取平台。 |
| 单张订单 GET /api/v3/order | symbol + 精确orderId或origClientOrderId；两者提供时官方先按orderId找再核client关联，不能接受错原身份。原状态/方向/实际量价/累计量/时间/原关联及适用STP、list等字段；历史累计quote负值为不可用，不作负金额/零成交。查无、404/-2013及空活动单不证明从未受理；取消查询不等远端取消。 |
| 活动订单 GET /api/v3/openOrders | 明确单symbol或无symbol实际账户活动集合，官方权重分别6/80候选；须证无symbol返回集合/过滤/大小/边界能力。保所有相关外单、订单组/实际锁定及很早创建仍未清GTC，必要以原键单查。若无symbol范围不能证明，不能把已知symbol列表当全部；缺证保未知集合G。 |
| 历史订单 GET /api/v3/allOrders | symbol必填，显式时间窗或已证orderId接续，默认近期；候选limit默认500/最多1000、窗口≤24h，orderId查询含自身且后继。其time按实际创建时间而非完整状态更新日志，旧活动单仍另核；ID范围和时窗组合、顺序/保留期实测。原orderId无损，累计量不是逐Fill。 |
| 成交/实际费 GET /api/v3/myTrades | symbol必填；候选支持单symbol、symbol+orderId、symbol+startTime、symbol+endTime、symbol+fromId、symbol+startTime+endTime、symbol+orderId+fromId，不声明三者时间窗+fromId或orderId+时间窗合法。limit默认500/最大1000，双时间≤24h，fromId含边界，默认近期；有orderId的权重5、无20为候选。真实id/orderId/qty/quoteQty/price/commission/commissionAsset/time/方向及maker原值；实际费总项/分项/特殊费或更正缺证仍待核；不将缺费填0或按预计费率重造真实费。 |
| 手工双向子账户流 GET /sapi/v1/sub-account/transfer/subUserHistory | 单独type=1转入、type=2转出，省略type默认仅转出，省略双时间默认近30日。显式asset或有证全资产范围、双向及实际时间，核returnFailHistory=true的PROCESS/SUCCESS/FAILURE范围和实际状态语义。官方limit上限200与默认500相矛盾，先用不超过200的显式候选限制并验证实际能力，不猜页号/ID接续或默认值；饱和桶无可靠续接留G。原tranId、资产、qty、type、counterParty、from/toAccountType、状态及time；保Spot实际转入/出，time不自动证明到账生效时点，非Spot/关系不明照实记影响。仅准确子账户合法读。 |
| 其他实际外部流/锁定/订单形态 | 余额变化、流/订单组/STP等若显示实际外部来源，按必要范围核真实原证据；不预设其他产品/充值/提现历史在本Key可读或上述transfer接口涵盖所有流，不因不支持相关交易类型拒收事实。无法证真实来源、身份、跨端点别名或覆盖则保对应G/未知影响，另获准只读能力验证，不开额外交易权限、不引入新常规资金功能。 |

SOURCE范围与能力分开，历史事实可证性与当前权限分开。原ID及数量精确无损；实际单位/时间精度按DATABASE原合同，原值可核，不能先经JS浮点；ms与us显式规范，signed请求时间与业务时间不混用。不能由同一ID在别symbol或账户出现推断同一事实。原订单/Fill/fee最终身份及修订只由TR-01/02/03归并，费用证据不等PF-20应用或N3比较。

<a id="coverage-algorithm"></a>

### 4. 有证分页、覆盖合并与同桶饱和

1. 先读已存准确范围/能力证据及未决根；稳定分区键至少含账户/环境、sourceKind、symbol/asset/方向、实际过滤及能力语义，按范围交集比较。对每个固定R分区，计算未证R∖C并附不可由数值区间表示的未知集合/顺序/边界G。已可靠历史C可复用的前提是其实际能力、身份、边界及需要的不可变事实仍适用；旧Key响应不刷新当前性。能力更正、晚事实或覆盖证据被否定时仅撤回受影响C及结论，保存原证据、G与影响；不能删除过去已可靠事实或将旧C移植新UID。
2. 将必要时间范围规范成无损离散半开区间[lo,hi)，源若已证使用包含端点且单位步长u，则在有证同一单位对齐的范围用startTime=lo、endTime=hi-u；需更宽源区间时明确保超出记录、以原值过滤用于证明的准确范围，不舍入漏记录。每个work端点时间范围≤24h，较严真实端点限制优先；点查/快照另为明确单项需求，不虚构全历史覆盖。ID模式要有同一实际分区的可靠上下界或明确有限停止条件（例如已证该单完整），不能用任意大ID作“24小时”替代。每次网络取证固定真实参数/能力及原acquisitionId，响应正文保存后才能推进有证覆盖/续接。
3. 空、短、满页的实际结果按独立能力判据判断。只有能证明指定范围内源返回完整（包括过滤、排序、保留期、异步边界及同桶）的子区间才加入C。已知某页记录可交付不等该页覆盖完整。满页且无法证明整个区间时，优先分割多时间桶区间为不重叠半开子区间；可靠已证部分保留、未证部分进入有限续接。一次分割计入实际work范围组织；超范围保父R/G和待续位置，不无限递归/丢另一半。单时间桶满页或实际截断，不能再时间二分，只有已证完整ID续接链才继续闭合该桶；否则SATURATED_BUCKET。不得把lastTime+1ms用作跳过未证桶的游标。
4. ID续接仅在实际同域、同过滤、排序及包含语义可证且前段完整、能证明无跳过本桶记录的条件下采用。对myTrades时间查询满桶，官方不支持直接附加fromId；先由实际有证前锚/起始ID或原准确orderId+fromId合法模式形成有限链，保存每页原边界并按原业务时间核到有证结束。若只知道时间页最大ID，不证明该ID之前全部已覆盖，不能从maxId+1直接宣布前半完整；ID不连续本身不证明缺失/完整。采用重叠续接并按真实复合ID去重，或在已证完整前缀时安全从严格后继开始；无损边界/溢出/同桶起点/结束未证保G。orderId点查和该订单全部成交链不替代symbol范围或外单集合。
5. AC-01 T-PAGE同事务保存实际原观察/目标待交、可靠C增量及G/续接、影响头及回执，AC-05追加对应work可靠进度；独立分区合并仅同语义有证区间并集，不能以最新成功页覆盖中间G。例：[0,30)三页，P1[0,10)及P3[20,30)可靠完整、P2失败，则C=[0,10)∪[20,30)，G=[10,20)；已存P3可交，回补P2只闭合经证明的实际子范围。一次120秒近期重叠只是回读策略，不是交易所最大迟到承诺，旧G仍优先安排。即使C覆盖全部R，未解订单、经济pending、外部同一逻辑边界或到期仍不得RECONCILED。
6. 旧请求/取消仍按TR-12原责任固定实际R和请求身份；已证外部拒绝或闭包由Trading原合同核，Account返回观察/缺口，不将读取失败、查无、满/短/空页、费用未知或工作结束变成NOT_ACCEPTED_PROVEN/释放命令。来源长期不可得可保持未决；本人原核对只能提交有证来源，不凭点击接受差异或余额配平。

<a id="private-stream"></a>

### 5. 私有流、外部流及真实影响

Spot私有流采用原Account统一来源工作管理。官方当前WebSocket API普通userDataStream.subscribe需Ed25519认证会话，签名订阅userDataStream.subscribe.signature为原HMAC方案候选，必须核真实Key/权限/签名/连接/订阅能力，不自动切换密钥体系、不复用Futures/Margin listenKey假定Spot能力。不证明可用则保持相应缺口，仍可按既定有界REST路径取证但不得据此假装完整事件桥。真实支持能力与订阅过滤/断线重放/事件排序/覆盖必须实测。若原已确认能力无法实现且需改变安全/业务取舍，另提A/B确认。

| 事件 | 接入合同 |
| --- | --- |
| outboundAccountPosition | 仅返回可能变动资产的free/locked片段，按准确asset及实际有证后继处理，未列资产沿原观察及其各自时效，不置0、不把局部更新刷新全资产，不凭u/E值或到达次序证明完整全账户截面。 |
| balanceUpdate | 保存资产、有符号变化、原清算/事件时点和epoch；无完整稳定transfer身份或可证别名时为实际变动观察及来源缺口，不能按金额/时间匹配造sourceFlowRef或直接注资；关联后同原真实流只应用一次。 |
| executionReport / listStatus | 保存实际symbol/order/client、执行与订单状态、last/cumulative量、原trade/fee及条件字段；STP prevented、取消、状态通知不是Fill，只有原真实成交证据归TR-01/02；订单组/外部交易形态相关实际责任照存，不新增支持其发单。 |
| externalLockUpdate等 | 保存实际锁定变化及影响，来源不明保公共/相关资产未知；不造外部转账、订单或经济根；不支持该事件不能静默忽略。 |
| eventStreamTerminated / 断线 / 缓冲缺失 / 订阅状态未知 | 可靠标准确流epoch及未证时间/范围/来源缺口，立即失效依赖旧头；未知范围保可能受影响公共资源。新epoch重订阅成功只证明新接收状态；不能填旧G。 |

一套当前合法订阅按准确账户及实际版本/连接管理，原epoch、订阅身份、凭据及本次真实接收身份固定；subscriptionId不能跨连接作为全局身份。实际签名订阅/必要控制请求计入AC-05全部私有读及适用连接/共享预算，不为每symbol重复订阅，不凭会话logout假定已停止签名订阅；停用/换钥封新交接及旧订阅继续接入路径，已合法接收/在途真实历史事实仍按原身份处理；本地关闭连接不证明远端历史完结。流推送不等网络请求次数，但接收、解码、缓冲、T-PAGE/直接TR-03及资源均有界，溢出/未知不能静默丢后继续声称覆盖；可靠保存受影响G/限制或若无法可靠保存则停止依赖新增动作。恢复后从可靠锚/旧G有界补证，不能以正常连接/无事件/连续相同余额代替。

Account接收的流/REST经AC-01同一T-PAGE，真实order/Fill/fee目标TRADING，已证无Fill真实流目标PORTFOLIO，余额/规则/能力及锁定证据按其实际需要发布本模块原观察/影响及必要固定目标。若同一实际输入由Trading原T-RECEIPT/直接TR-03合法接收，不强行转Account重存才归并；直接路径的T-MERGE同事务P影响保护及未存故障窗口保持。REST/流/直接响应/跨端点重送由原事实身份和有证覆盖/后继归一，不以不同观察ID造新经济根。来源流采用真实sourceFlowRef（准确账户/环境/真实事件身份域及有证别名），PROCESS→SUCCESS为同原流后继，FAILURE不假造成功流；真实方向/状态更正、原币及实际生效边界照实存。不能证明两个端点/流事件是否同一事件时保冲突及未知影响，不凭接近金额/时间猜去重或两次应用。USDT先公共未分配，合法授权与真实转入是不同根；原币事实照存，历史价格/归属/生效顺序缺证由P保原pending，不按当前价格或收到时刻猜。公共BNB原币费/外流不双扣、不直接进运行NAV、不自动补充。持续混用判断与四项恢复前提留AC-10/11，相关可靠影响和证据不丢，本批不清原限制。

### 6. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-04-T01 · V-01/08/18/20 X-25/31 | 无活动运行、公共账户、错环境/UID、模拟 | 准确公共范围；模拟真实私有调用0，错域拒 |
| AC-04-T02 · V-08/20 X-25 | 专属账户但外单消耗USDT、其他base/BNB | R含实际相关外单/资产，不只活动symbol |
| AC-04-T03 · V-08/17/20 X-25/27 | 旧GTC不在近期、旧周期遗留、原请求未知 | 必要原责任点查/覆盖，不漏、不新增旧周期发撤 |
| AC-04-T04 · V-08/20 X-25 | symbol集合未知，已知列表成功 | G保持，不冒充全账户覆盖 |
| AC-04-T05 · V-08/11/20 X-25/28 | 初次未分配基线与灾后已有运行 | 前者有证有限R；后者不以余额重建 |
| AC-04-T06 · V-08/18/20 X-25 | 公开API成功样本、实际Key权限缺、错子账户 | 候选非已证，ACCOUNT_UNVERIFIED，禁主Key旁路 |
| AC-04-T07 · V-08/20 X-25 | openOrders单symbol/全账户范围及实际过滤未证 | 仅有证范围，不以空页证明无外单 |
| AC-04-T08 · V-05/08/20 X-03/27 | 单查错client/order、历史累计quote负、-2013 | 保缺证/原责任，不判未受理或零成交 |
| AC-04-T09 · V-08/20 X-25 | allOrders创建窗、旧单状态变化 | 历史查询不替代旧单当前责任 |
| AC-04-T10 · V-07/08/20 X-24/25 | myTrades准确symbol/orderId/fromId与三时间ID非法组合 | 仅已证组合，真实费用原字段，不猜覆盖 |
| AC-04-T11 · V-08/20 X-25 | transfer省略type/时间 | 不证明双向/全部历史，分方向核 |
| AC-04-T12 · V-08/20 X-25/28 | transfer limit默认500/上限200矛盾、同桶饱和 | 显式保守候选且须验，未证续接保G |
| AC-04-T13 · V-08/11/20 X-25/28 | PROCESS→SUCCESS→重复、FAILURE、非Spot关系 | 同真实原流修订，失败不造资金，错域/归属待核 |
| AC-04-T14 · V-07/08/20 X-24/26 | fee总项/分项缺证、0/未知、真实异常费 | 原值保留，TR-02归一，预计费不冒充事实 |
| AC-04-T15 · V-08/18/20 X-25 | 64位ID、跨symbol同ID、ms/us及缺原时间 | 精确域/单位，不浮点合并或填接收时间 |
| AC-04-T16 · V-08/20 X-25 | [lo,hi)转换、端点包含、边界不明 | 只按已证单位及边界映射，不漏边缘记录 |
| AC-04-T17 · V-08/20 X-25 | P1/P3可靠、P2失败，重叠补P2 | C不连续、G准确，P3可交，补证不重复根 |
| AC-04-T18 · V-08/20 X-25 | 空/短页有证完整与无证对照 | 只前者闭合准确范围，后者G |
| AC-04-T19 · V-08/20 X-25 | 满页多桶、单桶1001、无续接 | 多桶有限分割，单桶SATURATED_BUCKET，不跳桶 |
| AC-04-T20 · V-08/20 X-25 | 时间页maxId、fromId合法模式但前缀/结束未证 | 不maxId+1填洞，保必要G |
| AC-04-T21 · V-08/20 X-25 | 有证ID前缀/重叠/边界及离散ID | 原域去重、只闭有证范围，不假设连续ID |
| AC-04-T22 · V-08/19/20 X-22/25 | 分割超16范围/24h、旧G和120s重叠 | 保存未完R及续点，不丢旧G/无限递归 |
| AC-04-T23 · V-05/08/20 X-03/27 | 能力/覆盖更正、旧C曾完整、新事实影响 | 撤回准确错误主张及旧资格，保原历史 |
| AC-04-T24 · V-08/20 X-25 | outboundAccountPosition只含BNB，USDT未列 | 不置零、不刷新未出现资产及全局快照 |
| AC-04-T25 · V-08/11/20 X-25/28 | balanceUpdate无transferID，与REST同额同时间 | 仅观察/缺口，不凭近似造/合并流或自动注资 |
| AC-04-T26 · V-07/08/20 X-24/27 | executionReport/STP prevented/listStatus/外部锁定 | 真实状态及影响照存，不伪Fill或无Fill流 |
| AC-04-T27 · V-08/18/20 X-25 | 断线/终止/重订阅/不同连接同subscriptionId | 原epoch及G保留，新订阅不闭旧缺口 |
| AC-04-T28 · V-08/19/20 X-22/27 | 流缓冲丢失/DB故障/状态未知 | 可靠G/影响或限制依赖新动作，不无声跳事件 |
| AC-04-T29 · V-08/11/20 X-25/28 | REST/流/直接响应重叠，sourceFlowRef别名未证 | 原事实链去重；未证冲突保留，不重复应用 |
| AC-04-T30 · V-08/11/20 X-25/28 | USDT入账/授权/减资后转出、公共BNB、旧基线 | 流与授权根分开，公共BNB不进运行NAV、不重认领 |
| AC-04-T31 · V-08/20 X-25/27 | C全覆盖但N3边界或T/P pending未齐、金额相等 | 不以完整读取/余额相等认RECONCILED |
| AC-04-T32 · V-05/08/17/20 X-03/27 | E05核对查无、外单终态但费未核、持续混用 | 原责任及准确影响保持，无释放/旧周期发撤或解除混用 |

<a id="ac-05"></a>

## AC-05 新外部获取公开入口及持久有界工作

### 1. 最小公开接缝（候选Java，实际主定义）

在原AccountSourceDeliveryApi同一公开组补充两个明确方法，原AC-01四方法及全部语义逐字保持。本节是TR-12/J06-5-N02提出的实际新获取接缝落点；旧稿中“未编制”是当批历史状态；现行调用已由 [TR-12原单有界核查](../trading/EXECUTION.md#bounded-original-check) 定向承接，不扩大授权。此处完成设计调用合同，实际Java/来源/事务待验。只允许Trading实际合法后端原责任/真实依据需求使用；Account内部首次/周期/核对/重连/恢复复用同一协调函数，Portfolio无Fill流仍直接消费AC-01，不新增从P触发私有取证旁路或反向依赖。实际公开比较接缝见 [Account/RECONCILIATION reconciliation-api](RECONCILIATION.md#reconciliation-api)、[Account/RECONCILIATION public-reconciliation-seam](RECONCILIATION.md#public-reconciliation-seam)。非HTTP/SSE、无通用外部API代理。

| 方法 | 输入输出及边界 |
| --- | --- |
| requestAcquisition(AcquisitionDemand) → AcquisitionReceipt | Trading合法已固定原请求/取消/执行依据/公共必要核对需求在门外短提交，登记或共享准确有限需求与原work/续接；不在调用栈同步网络等待、不持T/P私锁，返回可靠登记结果及已有状态，不生成事实、资金、写许可。只有此显式命令或Account原合法内部触发可申请新获取。 |
| readAcquisition(AcquisitionRead) → AcquisitionView | 只读准确原需求/回执/工作与当前已知进度；不触发新读、调度、解密、重试、恢复、T-MERGE/T-ECON或发撤；已存事实仍经AC-01四方法取得和ACK，不将work状态当事实权威。 |

| 类型 | 输入/输出字段 |
| --- | --- |
| AcquisitionDemand | 稳定account/environment、实际REAL scope/symbol或PUBLIC_ACCOUNT、caller及原合法purpose（原请求/取消/核查或真实执行依据，实际owner身份可信）、原demandId/operationId、准确原责任/原Candidate/实际依据引用、所需原R分量/范围及原因、expected binding/credential/能力/相关头（不得传任意URL/凭据/请求参数）；无活动运行可公共；跨旧周期仅原合法公共核查。 |
| AcquisitionReceipt | 原demandId、准确登记内容及可靠回执/修订、workId或已证已有满足依据/后续续接引用，REGISTERED/JOINED/ALREADY_REGISTERED/ALREADY_STORED/DEFERRED/REJECTED/CONFLICT/RESULT_UNKNOWN及准确原因。DEFERRED仅表示尚未进入可执行有限计划，保原需求/责任，不猜已登记；登记结果未知查原键。 |
| AcquisitionRead | 准确原账户/caller及demandId或该原需求合法关联workId，选有界范围/游标/limit（沿AC-01本地读取默认100/最大200候选），不可窥视其他用途/无关对象；原引用不存在或不可读与未发/无事实分开。 |
| AcquisitionView | 原需求登记结果/实际固定R及修订、work/slice身份和进度/状态、已处理范围及C/G/未解原因、原可靠观察/回执/源及影响头引用、实际已耗/剩余预算、notBefore/未知等待、必要待交引用、独立读取状态。可显示原N3结论引用/未证，不由本接口计算/发布核清；大集合有界，不以截断页作完整。 |

Trading调用顺序：TR-12先读自身原事实/原回执、AC-01已存观察/待交/影响及P公开回执（必要PF-33/37），只有实际证据不足才以准确原责任发requestAcquisition；原可靠登记后返回，不阻塞正式轮/持门等待。后续合法有界后台消费readAcquisition/readPending/readObservation/readImpact，按TR-03/04及P原接收链处理；AC-03真实依据只读已存，缺证沿本入口申请。可复用已可靠观察与来源覆盖；若有证当前完整无需新网读，返回已有依据但不授许可。普通页面GET/HEAD/SSE/结果查询不调用命令；本人核对HTTP已定义于 [AC-17](#ac-17)，须原本人明确受保护POST/原操作确认，重复提交合并工作。原获取不等新交易/撤单授权，不能通过某次查询结果自动发/撤。

<a id="acquisition-work"></a>

### 2. 同账户单work及逻辑持久字段

复用DATABASE外部来源与获取、原操作回执、R/C/G、原观察/待交、来源等待/控制等逻辑对象；不要求独立任务表、永久逐GET账本、租约平台、消息代理或每symbol/订单线程。最低持久信息：

| 对象 | 必须可核的值 |
| --- | --- |
| 原需求/回执 | demandId、实际完整规范非秘密内容及原责任/用途、绑定与依据修订、固定R/能力、原结果及准确工作关联、可靠登记状态；同键同内容返回原结果，异内容冲突，原未知查原键。 |
| 单账户work | workId、稳定账户/环境、workRevision/实际执行代次、已固定有限R（至多16端点范围及时间限制）、尚未处理原R及续接引用、原需求关联、C/G、已存/待交/业务pending引用、实际工作状态及终止/等待原因；只有实际原工作封闭、需要新有限范围且原条件允许才有新workId，保原关系/缺口/等待，不新开池。 |
| slice | 原sliceId/workId/代次、真实开始及单调期限/进程代次、已耗数据页尝试、全部私有读尝试、累计时间、比较次数、原页重试计数、旧G预留、失败/退避级别、source预算已占和保守边界、实际notBefore及未知等待；重启旧期限未知按原耗尽/未知保护，不恢复旧剩余额度。 |
| acquisition/原交接 | 固定acquisitionId及pageRangeKey、原work/slice/真实授权/凭据、实际尝试序及已耗计量、真实requestStart（实际外部获取开始的单调时刻及epoch；尚未发生不能伪造）、实际交接知识、来源结果/失败或缺口、原T-PAGE回执及续接；同一实际尝试不再次出站。 |

准确稳定账户最多一项active work、一个私有网络请求在途（源订阅长连接不是无限请求；实际订阅控制、读取和必要认证请求计入）。原未证STAGED通过本人原验证操作/预期绑定的同一共享协调资源，若与现绑定可能同一账户不能另发普通work；真实稳定身份确认后关联准确原工作/消耗而非清零。登记在共同顺序短事务内核原合法owner/原操作、实际账户/work修订/已有可靠证据；同合法重叠需求可共享兼容范围及已存结果，不重启slice或预算。不同需求不能让原固定work无限膨胀：若新必要分区超16、范围/能力不兼容或当前执行集合已固定，则保原需求关联或准确DEFERRED/原G/责任，待原有界工作合法续接/终止后按真实必要优先及最早旧G规划下一有限工作；不直接新建并行worker、不以无限队列持久保存重复点击。重复合并按真实原身份与范围，不因一个需求满足/终止而丢失其他原需求或更早G。实际存储/回执按必要责任安全留存，可清理边界见 [Account/RECONCILIATION real-reconciliation-cleanup](RECONCILIATION.md#real-reconciliation-cleanup)、[Trading/LIFECYCLE real-cleanup-plan](../trading/LIFECYCLE.md#real-cleanup-plan)、[02-SYSTEM retention](../../02-SYSTEM.md#retention)，不删除未清依据。

原触发：首次STAGED、启动/日常周期、私有流重连或已知缺口、原未决请求/取消/差异、原本人核对及灾后合法恢复；共享协调入口不等每种触发必须立即联网。常规公共核对覆盖必要遗留影响，但E05本人按需准确核对之外不为遗留订单设专属实时监控/周期任务。真实读仅合法身份/权限、预算、源控制及原保护允许。未能可靠登记原结果或获取/限制发布时，不开新外部扫描，保依赖动作限制。普通重启不产生新自动买卖/撤单。

<a id="acquisition-budget"></a>

### 3. 原有限预算及共享限流（待验初值，全部保留）

| 项目 | 原限制及候选实施细化 |
| --- | --- |
| 单slice | 最多8数据页、12次全部私有读、30s；单次总时限≤5s且≤本slice实际剩余时间。页/读预算按实际获准出站尝试计，失败、重试、未知也消耗；数据页重试同时计两者，权限/余额/必要订阅控制等至少计全部私有读；有证非页请求不扣页数，但不得将分页改称非页绕上限。 |
| 同账户及work | 一项active work、一个网络请求在途；固定有限计划至多16端点范围，每范围≤24h；点/有证ID请求仍属准确有限端点范围，保持真实时间边界或原责任所需有限停止证明。 |
| 旧G及周期 | 有最早旧G时至少为其保留2页预算，在实际权限/预算允许下先保障最早可合法续接；不能用追最新挤占预留。最早G暂不可取时记录原因，保预留，其他非冲突分量用剩余额度，未用预算不转为无限补页。通常30s周期，循环最小1s；120s近期重叠仅回读。 |
| 已知IP剩余量 | 私有读取至多用已知剩余IP预算20%，所有实际共享维度分别核。以slice开始时可证剩余量下取整20%作为该slice该维度的累计占用上界；不能按每次请求重新取20%无限增加额度；每次再核当前实际余量/更严限制，真实限额下降立即收紧。无可信余量/权重/适用窗口则不出站，不能凭新Key或新slice清原共享预算。具体窗口跨越/计量及政策仍待验证，此保守候选不增加原额度。 |
| 重试及退避 | 同slice同原pageRangeKey最多1次再试（含首试最多2次），受全部预算/真实权限/原迟到路径及原等待约束；跨slice连续实际失败退避1/2/4/8/16/32/60秒（之后封顶60），保存失败计数/准确notBefore；429/418取可证Retry-After与退避较晚者，等待不明不猜解除。对确定权限/参数/不可用能力缺证不盲重试；原成功只可按实际证据更新对应失败原因，不能清其他未到期/未知等待。 |
| 一致比较 | 每slice最多2次一致输入重取/发布尝试，AC-06/07实际比较复用此计数；须在开始该尝试前可靠计入，受同slice实际时间、私有读数及来源预算约束。持续变头/边界缺证保存STALE_INPUT/BOUNDARY_UNPROVEN，下一合法slice可续原work累计第3次，不是整项work终身仅2次，也不当slice立即换名重试。 |

计数为待验保守实现候选，实际出站计量/可靠性必须工程验证。数据页/私有读均按尝试保守计入，不退款未知请求，不按只成功保存页数统计；时限自真实slice开始包含准备/等待/读取/必要比较，若资源等待/保存不能在界内可靠完成，新外部获取停止，已收真实事实安全保存/原未知核查可继续，不为强制时钟截止丢事实或跳恢复。原页/旧G重试计数不能通过改pageRangeKey临时字段、重启或重复操作重置；真正规范子分区计划仍受同一预算/真实旧G及失败原因，不用于绕原页重试。

与[SYSTEM](../../02-SYSTEM.md#coordination)、[Market真实来源预算](../market/SOURCE.md#budget)、[TR-09](../trading/EXECUTION.md#tr-09)共享实际sourceKey/limiter：IP权重/RAW_REQUESTS、实际UID/SAPI/账户/订单数窗口、连接订阅等按真实作用域及证据，公共+私有+真实写共享重叠维度同时占用，有证独立维度分别核。官方当前REST限额/响应头仅为候选，私有接口不同权重及实际共用IP不得按域/Key/页面/symbol分池。采用共享有界进程资源及持久来源等待/实际私有slice消耗，不新建每GET永久预算账；冷启动各窗从零可用保守恢复，真实余量未知不能用试探私有请求无限探测。时钟/来源能力及共享窗口核取必须有实际可行路径，否则保限制并上报D；公共历史3次/12s/45s政策不套私有读，读重试绝不套到N1写。门→limiter，不持limiter反取REAL门，实际新限流先收紧适用保护；不在门内等待预算。实时必要事实/控制/风险/恢复优先、独立来源资源按原合同，不挤压正式轮或停止其他币种为本work让路。

<a id="read-handoff"></a>

### 4. READ_HANDOFF 及原可靠保存

1. 门外选当前work/slice及真实所需PagePlan，先读已存证据，核实际合法范围、能力、时间/预算和工作代次，取得AC-02/08原保护短期读取材料及实际签名时钟/受控HTTPS或已证Spot WS订阅入口。普通需当前稳定身份/绑定/credential/READ，STAGED仅本人原有限验证，不要求已ACTIVE；无任意URL/方法，私有读不经AC-03 Trading写材料公开入口。禁止代理隐藏重试/redirect等绕原计划，签名及读取不产生Claim/Permit/H。
2. 实际交接前在原REAL门内，按SYSTEM原操作→必要scope/control→Account实际来源资源及门→limiter顺序，核当前work/slice/执行代次、原授权/绑定/凭据/READ/时钟、期限、同账户无在途、原页尝试/全部预算/旧G预留、来源等待与实际共享计量。范围或头变化退出重准备。可靠记录唯一acquisitionId、真实规范pageRangeKey、原上下文、预算已占/在途责任及原获取尝试；提交明确可靠且原调用仍在同一连续保护内才固定一次真实READ_HANDOFF，释放门后有界网络等待（≤min(5s,剩余slice时间)）；实际requestStart在真实获取开始时记录，不能用准备或落库时间代替。实际交接前仍核期限/凭据/等待及计量，不将已准入计划留给可重领worker。若底层无法证明记录/预算/交接边界连续则不出站，保未知或有证未交接状态；实际Java/PG/limiter线性化待验。DB写锁不跨网络/门外I/O。
3. 交接记录COMMIT未知先保原键/预算及可能在途、限制新相关读取/动作；查原排他、等待旧事务及执行者实际结局、新READ COMMITTED完整记录并可靠封旧迟到路径，查无不证明未取。已证未交接的本地失败不复活旧尝试；保守已记消耗不因超时/重启返还（仅真实有证从未占用按原共享合同处理，不增加slice次数）。已合法读交接后停用/换钥仍接纳同账户真实晚事实，不刷新新权限/当前性；停用先于交接拒新请求。网络超时不证明旧回调已封闭；未证在途封闭不并发重取。终止旧实际请求且封闭可继续出站/旧回调的路径后，才允许按原预算有界新尝试用新acquisitionId；已合法迟到真实事实仍按原上下文保存，不让旧执行者推进当前work或覆盖新头。
4. 门外校验完整真实响应/原参数及实际身份、能力、单位、覆盖/影响、实际限制；429/418/权限/来源失效按真实影响先收紧，不因后来普通成功清其他限制。调用AC-01 persistPage（AC-04 PreparedPage）：同一T-PAGE可靠提交原内容/C/G及可靠续接、固定目标pendingDelivery、来源/影响头、原获取回执，并在同一原子集合更新准确work/slice该尝试的保存进度/失败/未完范围。无内容的真实失败也可靠保存准确原获取结果/G/限制和计量，不虚构空页覆盖/成功响应；实际限制发布按原共同顺序。原获取已耗计数不得在T-PAGE再重复扣。旧work/代次晚回仅接收合法历史事实/相应影响，当前R/C/G仅按实际可证同语义关系更新，不以旧执行进度推进新work。未知查原acquisitionId完整结果，不先重下网络；原同内容可重交同一原获取输入，异内容冲突；若响应丢失，保G/未知影响及原责任，只有实际封闭并符合预算才新获取，不以重新获取立新经济根。
5. 网络响应已到未可靠保存/提交未知与直接Trading T-RECEIPT/T-MERGE未存窗口分别保原影响。Account实际已知相关新观察/未解影响在可靠发布时即时使依赖旧头失效；若实际已知新影响尚未可靠发布，先在共同保护内限制对应依赖动作，不能保存限制则停依赖新动作，恢复从原在途/未存缺口、可靠观察/责任核起，不凭掉内存输入放行。外部网络与本地DB不宣称原子，不假设远端所有变化已观察；旧当前性及N3边界仍须实际证。已存订单/Fill/费沿AC-01→TR-03 T-MERGE（同事务P影响）→TR-04/PF-03 T-ECON；无Fill流P直接AC-01/PF-04，接收可靠释放锁后原ACK。已存事实的本地处理不消耗新外部预算，按原有界本地批次进行；未知/故障沿各owner原键，不等待下次联网才交付。
6. 实际slice结束可靠保存原work/slice的已耗数/时间/比较/失败/等待、R/C/G、未处理范围/续点及已存/待交/业务pending；达到上限不提前声明work完成。work仅对本次有限R实际达到可证终止条件时结束（包含已证完成或准确失败/不可取得终止及仍有缺口），继续尚未终结的同work在下一合法slice推进。新有限work仅真实独立需求/原合法继续条件且前项在途/执行路径封闭、共享限额/等待仍成立；不得换键逃逸旧G、失败、退避或本次已耗。普通重启依据原持久工作及已耗、可靠页/待交与原等待恢复；旧单调epoch无法证明剩余时限则旧slice不再新出站，可靠结束或保未知，等下一合法slice，不重置实际消耗/失败计数/来源等待。灾后旧库先禁写，真实读仍合法且有证；不以恢复读取或工作完成解除真实发撤/自动恢复门。AC-06/07、AC-10/11承担真实比较/分层恢复完整闭环。

<a id="acquisition-status"></a>

### 5. 结果与保护独立

| 层次 | 状态/准确含义 |
| --- | --- |
| 需求登记 | 可靠已登记/共享/已有证据、等待/拒绝/冲突/原结果未知；不代表已取网。 |
| 读取/获取 | 原acquisition未读/已交接/实际响应/保存结果知识，C/G及真实原因；STORED仅可靠存储，不证明完整经济或永无迟到。 |
| slice | 有限执行片到限/等待/结束，保实际消耗及未完；不等work完成。 |
| work | 有界当前固定范围继续/等待/实际终止，保G/pending及原因；不等RECONCILED。 |
| 交付/经济 | 原AC-01待交/ACK、TR-03/04及P应用/回执独立。ACK旧修订不清新项；T-ECON未知保持。 |
| N3核清及实际许可 | AC-06/07准确账户/范围/动作及全部必要依赖/修订；既有未证则UNRESOLVED，不能从readAcquisition的工作结束推导；原AC-03时效与最终N1/T/P/S条件独立。 |

具体enum/物理DDL按原模型必要语义实现，不新增独立状态平台；各限制仅能由真实证据解除对应原因，未知保准确影响，有证无关不全局冻结。余额/锁定5s、权限60s、费率/filters5min沿AC-03候选严格到期政策，自真实requestStart单调时钟算；旧响应落库/重放/刷新不延长，实际新读不必然取得可用逻辑边界。普通GET/HEAD/SSE、原结果查询无业务写/恢复/私有取数/解密/新增预算。本人核对可能沿原链可靠补记已发生经济事实，但不下单/撤单/任意改本金；实际交互、权限及原操作见 [Account/SOURCE public-reconciliation-http](#public-reconciliation-http)、[Account/SOURCE ac-17](#ac-17)、[Account/SOURCE ac-18](#ac-18)、[Account/RECONCILIATION ac-19](RECONCILIATION.md#ac-19)。

### 6. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-05-T01 · V-05/08/20 X-03/27 | TR-12已存事实足够/缺证 | 前者复用；后者明确requestAcquisition，不私读Account仓储 |
| AC-05-T02 · V-08/18/19 X-22/31 | readAcquisition/readObservation、GET/HEAD/SSE/重复刷新 | 仅已存结果，网络/解密/业务写/恢复0 |
| AC-05-T03 · V-01/18/20 X-25/31 | 错caller/账户/环境/scope、模拟、任意URL或伪原责任 | 拒绝；真实调用0，不授权限 |
| AC-05-T04 · V-05/08/19 X-03/27 | 原demand同键同/异内容、登记COMMIT未知 | 原回执或冲突，未知查原键，不换键发网 |
| AC-05-T05 · V-08/19 X-22/28 | 多symbol/页面/重连/原请求共享重叠范围 | 一项active work及实际共享预算，重复不重置 |
| AC-05-T06 · V-08/19 X-22/25 | 16范围满、新非兼容需求/旧G | 固定原范围，准确延后/续接，不并行或丢需求 |
| AC-05-T07 · V-08/18/20 X-25 | 无活动运行公共需求、STAGED与当前同账户候选 | 原合法有限验证/公共工作，共享资源不双开 |
| AC-05-T08 · V-08/17/20 X-25/27 | E05本人核对与普通公共核对 | 复用原work，无遗留专属轮询/新增发撤 |
| AC-05-T09 · V-08/19 X-22/28 | 8页已耗、第9页及失败/重试 | 不出站，失败/未知同样计数 |
| AC-05-T10 · V-08/19 X-22/28 | 8页+4非页已耗、第13私有读 | 不读，非页/订阅必要请求计入 |
| AC-05-T11 · V-08/19 X-22 | slice剩余4s、单次5s上限，30s到期 | 单次≤4s，到限无新出站，已收事实照存 |
| AC-05-T12 · V-08/19 X-22/25 | 同账户在途超时、第二请求/迟到回调未封 | 不并行，未证在途不重新取得 |
| AC-05-T13 · V-08/19 X-22/25 | 16范围/24h与更严来源、分割/ID续接 | 原有限边界保留，超限留G/续点 |
| AC-05-T14 · V-08/19 X-22/25 | 旧G存在且最新有8页需求、最早G不可取 | 至少预留2页，不挤占；原因及旧G保持 |
| AC-05-T15 · V-08/19 X-22 | 周期30s、循环最小1s、120s回读 | 不提前无限循环，不将重叠当迟到最大界 |
| AC-05-T16 · V-05/19/20 X-03/22 | 已知余IP101、已耗20及第21权重/余量未知 | 下取整20累计上限，未知或更严实际预算拒 |
| AC-05-T17 · V-05/19/20 X-03/22 | 公共/私有/写共享IP、不同Key/域/symbol、独立UID维度 | 重叠合计、独立有证分别核，不拆池 |
| AC-05-T18 · V-08/19 X-22 | 同页首试、一次再试、改签名时间/新ID第3次 | 同规范页计数，第三次拒 |
| AC-05-T19 · V-08/19 X-22 | 连续失败8次、重启/重复点击/换work | 1/2/4/8/16/32/60/60秒，原计数/等待保持 |
| AC-05-T20 · V-05/19/20 X-03/22 | 429/418 Retry-After较长/未知、后来普通成功 | 取较晚等待，未知不猜解除，不绕限制 |
| AC-05-T21 · V-08/19 X-22/27 | 同slice两次比较仍变头/缺边界，第三次 | 保STALE_INPUT/BOUNDARY_UNPROVEN及原work，次合法slice可续 |
| AC-05-T22 · V-05/08/18 X-03/27 | READ_HANDOFF材料准备成功但停用先/交接先 | 先停用拒新读；先交接晚事实照存，不刷新新资格 |
| AC-05-T23 · V-05/18/20 X-03/25 | STAGED本人原验证与普通读，未证READ/错域 | 仅原有限验证例外，不授Claim/Permit/H |
| AC-05-T24 · V-05/08/19 X-03/27 | 原获取登记/预算记录各写点失败/COMMIT未知 | 未证不出站，原键/计量/在途保护，查原完整集合 |
| AC-05-T25 · V-05/19/20 X-03/22 | 门内等待预算/文件/联网、逆取limiter/后序锁 | 退出准备，按全序，真实交接边界未证不取 |
| AC-05-T26 · V-05/08/19 X-03/27 | 已计额度但未交接/未知，网络失败、重启 | 保原消耗，不能用原尝试重取；封闭后合法新ID |
| AC-05-T27 · V-08/19 X-22/27 | 原响应收到、T-PAGE逐写故障/COMMIT未知 | 原观察/覆盖/待交/头/回执及work保存进度原子，未知先查原ID |
| AC-05-T28 · V-05/08/19 X-03/27 | DB不可用/直接响应未存/内存丢失 | 停新扫描/相关新动作，保原缺口责任，不猜未发 |
| AC-05-T29 · V-05/08/20 X-03/27 | 新页可靠先于T-ACCEPT/H、H先、无关源 | 相关旧依据即时失效，H先保原责任，有证无关不连带 |
| AC-05-T30 · V-08/11 X-24/28 | 同页T/P目标、部分接收、旧ACK、新修订 | 原准确待交及完整接收，旧ACK不清新项/经济pending |
| AC-05-T31 · V-08/19 X-22/27 | 网络读取预算耗尽，P3已存/通知丢失 | 本地交付继续，不重新联网、不丢后页 |
| AC-05-T32 · V-08/19 X-22/25 | 重启跨epoch、旧slice时间/在途/等待未知 | 原消耗不重置、旧slice不新出站，按原封闭续接 |
| AC-05-T33 · V-08/19 X-22/27 | 旧work代次晚回、不同当前R/新Key | 保合法历史事实/影响，不推进新work或刷新当前性 |
| AC-05-T34 · V-08/20 X-25/27 | slice结束/work终止失败/STORED/T-ECON/RECONCILED | 各层独立，终止/ACK不授核清、释放或真实许可 |
| AC-05-T35 · V-05/08/19/20 X-03/26 | requestStart后5s/60s/5min、晚落库/旧Key、时钟不明 | 原AC-03严格边界，缺当前性不放行 |
| AC-05-T36 · V-05/08/18/19 X-03/31 | 真实只读恢复、灾后旧ACTIVE、模拟、原未知请求 | 无Claim/Permit/H/发撤；已证事实照处理，不重建基线 |
| AC-05-T37 · V-08/19/20 X-22/25 | 私有WS签名订阅、普通认证方法、权限/断线重连与流接收 | 原Key能力待证、请求共享预算/流有界，不多开池或自动换密钥体系 |
| AC-05-T38 · V-08/11/20 X-25/28 | 合法本人核对、重复命令、真实已发生流/Fill | 可补记原真实效果，不自动发撤/改本金或以GET触发 |

<a id="j08-2-closure"></a>

## J08-2 本批收口及开放责任

AC-04/05新增2功能70验收（32+38），在原AccountSourceDeliveryApi四方法基础增加两候选方法，组数不增加；无新增HTTP/SSE、表/账本/消息系统或实际交易出口。原AC-01正文、10验收及四方法保持，AC-02/03及原J01～J07、P01/P02 HUMAN_PASS、R01～R10及全部原验收保持；全部NOT_EXECUTED。J06-5-N02的Trading→Account新获取公开调用设计已在AC-05实际落实，原真实来源能力/调用实现/工程验证责任不关闭；TR-12旧稿历史时态不代表当前接口未编制。N3一致本地公共截面及外部真实逻辑边界/比较发布按 [Account/RECONCILIATION ac-06](RECONCILIATION.md#ac-06)、[Account/RECONCILIATION ac-07](RECONCILIATION.md#ac-07)，不将本批覆盖当核清。

| 原实际覆盖（保持不替换） | 本批承接 |
| --- | --- |
| AC-01-T01、AC-01-T02、AC-01-T03、AC-01-T04、AC-01-T05、AC-01-T06、AC-01-T07、AC-01-T08、AC-01-T09、AC-01-T10 | 原T-PAGE、可靠观察/覆盖/待交/影响与ACK保持；AC-04/05补实际获取及持久续接 |
| AC-02-T08、AC-02-T09、AC-02-T10、AC-02-T14、AC-02-T16、AC-02-T18、AC-02-T23、AC-02-T24；AC-03-T02、AC-03-T03、AC-03-T14、AC-03-T17、AC-03-T18、AC-03-T19、AC-03-T28、AC-03-T32 | STAGED/同UID/旧Key、权限当前性及原读写保护 |
| TR-05-T15、TR-09-T09、TR-09-T11、TR-09-T13、TR-09-T14、TR-09-T20、TR-09-T23；TR-12-T05、TR-12-T10、TR-12-T13、TR-12-T14、TR-12-T15、TR-12-T34 | 原未知/准确R、同账户work/共享预算、READ_HANDOFF与实际消费接缝 |
| TR-03-T01、PF-04-T03、PF-05-T01、PF-05-T02、PF-05-T07、PF-06-T06、PF-07-T01、PF-20-T04、PF-20-T08、PF-20-T10、PF-33-T07、PF-37-T06 | 原事实归一、无Fill流直接交付、公共范围及两层资金/影响、不填未知费 |
| 固定V3 AC-T04～08/12～16、V-08/18/19/20、X-25/27/28/31、N1/N2/N3 | 原全链、R/C/G、旧G/预算/恢复及真实能力责任保持；SEC与N3工程均未关闭 |

| 编号 | 后续实际责任 |
| --- | --- |
| J08-2-N01 | 实际专属子账户双向transfer与默认/limit/保留期/状态生效、myTrades合法参数及同桶ID链、全账户外单及实际余额/费/源边界/实际能力验证；饱和或缺证保G，B-01/02/03/04及B-05保持，公开schema非实测。 |
| J08-2-N02 | requestAcquisition/readAcquisition实际owner调用、单账户work、原持久计量/READ_HANDOFF、共享IP/UID/连接/读写预算、旧G、退避/重启/未知及短门/PG故障；真实适配及资源性能待验，不以静态模型关闭J06-5-N02工程责任。 |
| J08-2-N03 | 私有Spot流真实Key/订阅/断线及完整边界、旧epoch/回调、实际未存影响和T-PAGE/MERGE/ECON/ACK无空窗、无Fill流原归属及公共N3比较、持续混用/灾后/E05；AC-06～11、J09/J10/P04与真实故障/来源工程保持。 |

J08-PRE-N01～08、J08-1-N01～03及全部原保护标识/待验继续继承，targetCapacity=0原规则核对开放。未新增A/B决议或R11；本批静态自检不替代Codex独立审核/Human验收，不自动启动下一批或真实账户/代码操作。


<a id="public-reconciliation-http"></a>

## J10-4｜公共本人核对共同合同

> DOCS_ONLY。继承[AC-01](#ac-01)、[AC-04/05](#ac-04)、[AC-06/07](RECONCILIATION.md#ac-06)、E03（历史出处：`ddqqbb/qsp@6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9:docs/V4.0/05-PENDING.md#e03`；现行：[Account/SOURCE public-reconciliation-http](#public-reconciliation-http)、[Account/RECONCILIATION ac-19](RECONCILIATION.md#ac-19)、[Trading/EXECUTION tr-35](../trading/EXECUTION.md#tr-35)、[Portfolio/ECONOMICS pf-50](../portfolio/ECONOMICS.md#pf-50)）、E05（历史出处：`ddqqbb/qsp@6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9:docs/V4.0/05-PENDING.md#e05`；现行：[Trading/LEGACY tr-23](../trading/LEGACY.md#tr-23)、[Trading/LEGACY tr-25](../trading/LEGACY.md#tr-25)、[Portfolio/LIFECYCLE pf-44](../portfolio/LIFECYCLE.md#pf-44)、[Portfolio/LIFECYCLE pf-45](../portfolio/LIFECYCLE.md#pf-45)、[Trading/LIFECYCLE tr-26](../trading/LIFECYCLE.md#tr-26)、[Account/RECONCILIATION real-reconciliation-cleanup](RECONCILIATION.md#real-reconciliation-cleanup)）、[J10-3公共本人安全入口](SECURITY.md#security-personal-http)、[SYSTEM HTTP/未知](../../02-SYSTEM.md#http-contract)、[共同全序](../../02-SYSTEM.md#coordination)、[DATABASE Account](../../03-DATABASE.md#account-data)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[TR-28～32共同读](../trading/QUERY.md#query-common)。Human已认可J10-4前置PASS_WITH_NOTES及八项责任、五功能和五文件白名单。本批只增加实际HTTP及原方法的必要用途，不重新设计来源、经济或核清；原AC-01/04/05全部正文和80项验收保持。固定V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e与全部已确认替代范围保持。所有工程NOT_EXECUTED。

### 1. 准确公共对象、原结果及安全

| 类型 | 必须语义 |
| --- | --- |
| PublicAccountTarget | 必填accountRef（后端稳定不透明身份，准确exchange/environment/StableAccountKey）；实际REAL PUBLIC_ACCOUNT非运行范围；允许合法有权历史身份/无活动REAL，不能用当前Key/绑定/symbol窗口代替原身份。无已证稳定账户不得伪造公共scope或借另一账户取证。当前绑定/credential及修订按实际新读取需要独立核，不改变历史账户。 |
| 原范围 | 公共按需核对默认真实必要账户范围（含跨symbol、公共及活动/待START/ENDING/未知和E05原责任），不接受客户端选择任意端点/币种/时间窗来缩小必要R。GET可按准确symbol/asset筛展示，筛选不证明全集或缩小核对责任；固定交易对窗口仅读取其实际有权范围。E05单张本人核对保TR-24准确legacyId原域。 |
| OperationView | 沿[SYSTEM原结果](../../02-SYSTEM.md#http-contract)及AC-12公共操作适用性，原operationId、准确target、status/data/reasons/revision/resultKnown；公共非运行symbol/scope不适用省略。AC-17原本人核对登记结果、AC-19的E03原归属确认回执与各自实际后续进度独立，不建新结果状态机。真实APPLIED仅本次原可靠效果，NO_CHANGE仅实际有证无变化，PENDING/RESULT_UNKNOWN非失败或成功。 |
| QueryMeta / FactPart / Page | 沿J10-1/2原无损精确表示、TimeUs、Decimal/ExactRatio及不透明Id/Revision；实际asOf仅读取边界，来源requestStart/epoch、业务时间、received/known、发布时点及各自实际修订分开。KNOWN零、空、false须证，UNKNOWN/CONFLICT/PARTIAL/UNAVAILABLE及合法删除/不适用分开；有界覆盖与真实缺口附Reason。 |
| 历史可用性 | 实际仍可读原记录及有证当前关系；旧历史原时点、实际可用性及当前影响独立。保J09-5/PF-45必要防重、来源及原回执，不为查询新增长久完整历史、逐项墓碑或归档平台。仅原清理证据覆盖才标实际已证安全移除。 |

同源精确Host、合法Origin、有效session及真实对象访问权；GET/HEAD正常同源可无Origin，明确跨源/null拒，POST（含只读预览）须精确存在的Origin、JSON、CSRF及原合法本人确认。错误按SYSTEM，结构/范围400、安全401/403、查无404（不证未成或无责任）、真实冲突409、确定不适用422、暂限/不可用429/503，有证才notBefore；未知写效果按原operationId，202待核，禁止盲换键。所有入口只REAL，模拟在真实账户/凭据/文件解析之前拒绝；无实际账户授权不读取真实私有源。普通业务读及预览不解密、不取网、不登记新work/attempt、不应用/归并、不发布比较/恢复、不发撤或清理。输出安全必要非秘密值/证据引用，不返回Key/Secret、master、签名/完整请求URL、敏感原始响应、锁对象、可重放认证材料；无任意端点代理或诊断导出。

共同GET默认/上限100（新增HTTP候选上限；原AC-01/05内部默认100/最大200不改）。实际资源不足可缩页并给真实原因，limit+1或实际等价有证才提供nextCursor；cursor绑定账户/环境、真实对象族/原引用、筛选及稳定排序键，动态keyset同页准确，无跨HTTP固定快照。每个HTTP独立真实短只读RR或有证等价截面；同页批读必要关系，不跨owner私表/逐行N+1；不同owner/跨GET实际时点及头独立，不能称同一核清截面。当前性真实失效不待通知。UI普通5秒、同资源一GET在途，自动/SSE补读/本人刷新/重挂共享预算、退避及真实范围；隐藏列表/详情按需、过期窗口及已知旧修订响应丢弃，读失败保最后可信内容/真实时点并标未核，不把空页当全清。原有界本人结果观察与普通显示独立；耗尽不因刷新/重连/会话恢复重开，不自动重提POST。SSE仅变化提示，缺口有限重读，J10-6实际目录及事件；不新增SSE。

<a id="ac-17"></a>

## AC-17 公共本人按需核对及原需求登记

### 1. 实际入口

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| POST /api/account/reconciliation/reconcile | PublicReconcileCommand | OperationView + PublicReconcileReceipt |

PublicReconcileCommand：PublicAccountTarget、原operationId、本人明确按需核对及准确预期绑定/安全关系修订（若有）、原已知账户关系及允许的真实公共核对用途。后端从真实原职责固定R；不接受任意网络地址、原始凭据、手工R/余额/成本/应锁集合、忽略差异/强制全清、指定预算或重置旧work。不把本人核对当E05的reconcile/ADJUST/COMPLETE、归属确认、恢复或真实交易许可。

PublicReconcileReceipt：原operationId/原完整规范内容关联及真实目标、可靠需求登记结果/原demandId、原workId/实际关联或可靠已有满足依据/续接引用、REGISTERED/JOINED/ALREADY_REGISTERED/ALREADY_STORED/DEFERRED/REJECTED/CONFLICT/RESULT_UNKNOWN等原AC-05登记知识、实际初始R/尚需补齐的范围/原因、真实原限制及回执。APPLIED仅可靠接受原合法需求（已可靠登记/共享/可靠保存确需处理的DEFERRED关系）；不能以计划中的workId、网络返回或“点击成功”冒称可靠登记。原已满足且无需新获取、也无必要新增本地比较/处理需求时才可NO_CHANGE/原可靠已证结果；仍需比较或本地处理的合法需求必须有证登记/共享，不因已有外部观察而直接终结，原登记与当前核清独立。实际尚未可靠登记的DEFERRED保真实未定/未进入及原因，不填APPLIED。新核对与当时已有结果知识分开，独立进度按AC-18。

### 2. 真实需求与原有界组织

1. A先核有效本人及准确历史/当前公共目标，先查原同键完整规范内容/可靠回执，同内容原结果优先（不因后来停用/绑定变化而改写），异内容拒。原未知按SYSTEM原排他、实际旧事务/执行者及迟到路径封闭、新RC完整结果核查，不能因GET查无或按钮再点换键逃未知。新合法操作才核当前原身份及实际影响，未证稳定账户拒新私有核对（初始STAGED有限验证仍AC-14独立入口）；无活动运行合法。对已停用/解绑历史，有权已存事实处理与新私有读分别核，必要现有READ缺证则明确限制，不借本人核对恢复Key/读取或新绑定。
2. Account读取已存原来源、实际R/C/G/影响、原待交及可核旧工作，按AC-04固定已有明确必要范围及真实尚未知集合。原公共USDT、BNB、全部实际相关基础资产及外单/跨symbol共享影响、真实来源流和未清范围不能只依当前交易对或近期历史。A不能凭自己的待交/订单观察或余额判断T/P实际全部成员；若T/P必要范围尚未核实，记录原真实未证需求及影响，不声称完整。原已可靠存储的事实先由各原owner有界消费，不为读取已有内容重新访问网络。
3. 复用Account内部原AC-05登记（与requestAcquisition同一协调函数），短事务按原共同顺序及原operation、必要Account资源核实际合法需求、原已存结果、原工作/计量及限制，稳定demandId由原本人operation与固定真实用途派生/关联，实际可靠需求/工作关联及原本人回执复用原AC-05登记事务及原规范内容（不是另建回执实体），同一实际A可靠提交；已有原工作按真实兼容范围JOIN/续接，不建独立本人任务。若已有足够证据或暂不能合法新读取，保真实已有满足/实际受限需求及原因，不伪造获取/比较成功。登记未知查原demandId/原operation实际完整结果；不先联网、不把未可靠原需求交后台。
4. 原真实工作（含Account内部本人触发、无需Trading预先demandId）由Trading原readComparisonWork发现需补齐实际范围或比较的原工作，详见[AC-19必要原接缝](RECONCILIATION.md#public-reconciliation-seam)。在实际已有合法需求下，T门外通过同库短RR读取自身原全部必要请求/Claim/可能H/订单/取消/Fill/fee/E05及非DB可能责任，原P readAccountReconciliationBasis按本次真实公共核查需求取得必要成员/资产/来源/占用/影响（复用原真实work引用，尚未开始比较不得造attempt；实际A已存范围用原readImpact及原需求/work读）。确定还需的真实R，按AC-05原requestAcquisition登记准确T补充需求及原关联，实际完整范围仍由A根据真实来源能力固定；补范围以真实父需求/工作、固定范围与实际依赖的可证稳定关联复用原demandId语义，重复发现同一真实范围不另立新需求，实际新范围/后继按原AC-05真实新需求及预算接续；尚不兼容或已固定work则保续接/DEFERRED，不并开工作。补范围只为真实原合法work，不调用beginComparisonAttempt冒充纯发现/计划；未证完整成员/可能范围保UNKNOWN/G。真正进入比较才计原attempt。Account不回调T/P、不读其私表；P不反向查T。
5. 原AC-05共享计量全部继承：单账户一active work、一个私有网络请求在途，单slice 8数据页/12全部私有读/30s、每次≤min(5s,实际剩余时间)，固定有限计划≤16端点范围、每范围≤24h及更严端点能力；最早旧G至少2页预留，已知IP剩余量20%在每slice累计上界及每次实际共享维度复核；同原页至多1次再试，连续失败1/2/4/8/16/32/60s封顶，429/418与真实等待取严，未知等待不猜解除；每slice最多2次一致比较尝试，通常30s周期/最小1s/120s重叠只原正常来源策略。所有为原待验初值而非已实测；重复请求、兼容新需求、重启、换Key/重连、普通5s刷新不增加并行池、清已耗/旧G/退避。新的合法有限slice按原协调器真实时限/封闭/等待及范围续接，不让本人按钮跳过限制。
6. 私有新获取仅原真实身份/绑定/READ、实际权限/来源能力及共享门/limiter/预算允许时由AC-05原READ_HANDOFF，文件、解密、网络及等待在共同门/DB写锁之外；真实合法先交接的晚事实照存，停用先则相关新交接0。无Claim/Permit/H、真实试单试撤/发撤、自动划转或恢复。DB不可用、实际原身份或新交接保护不能证则不出站，已有真实可靠事实继续各自合法处理。
7. 原结果登记后异步原事实链：T-PAGE原观察/C/G/待交及影响可靠保存；订单/Fill/fee由TR-03 T-MERGE同事务PF-02实际影响登记、TR-04/PF-03 T-ECON，真实无Fill流PF-04直接P；AC-01准确ACK仅可靠接收范围，经济闭包独立。复用AC-06/07真实同RR本地与外部同逻辑边界/事件桥、原有限比较、锁外纯计算、新RC最终实际全序可靠发布。已存本地处理不消耗新私有读预算，但仍受原有界资源。实际已知新事实/影响先限制依赖，未证原未存/保护不放行。工作结束不等RECONCILED；失败/未知原需求、实际未清责任和早G持续保留。AC-17不直接计算/发布核清、归属、经济、解除混用/灾后/风险或E05固定保留。关闭窗口不取消原合法工作，页面普通查询不恢复/再登记。
8. 数据仅原AC-05需求/回执、work/slice/acquisition、AC-01观察/覆盖/待交及AC-06原比较/影响；实际原唯一性、原可靠登记及T补范围发现/共享公平性、真实预算及旧路径待验。无新任务表、用户队列、额外轮询或工作服务。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-17-T01 · V-18/20 X-25/31 | 无session/错Host或Origin/CSRF、错账户/环境或模拟 | 拒真实越权，0真实凭据/网络，不造公共scope。 |
| AC-17-T02 · V-08/20 X-25 | 真实稳定身份无活动run、首次公共合法范围 | 允许真实公共需求，不自动初始化经济或授权。 |
| AC-17-T03 · V-08/20 X-25/27 | 未证UID、旧停用/解绑且READ不可用 | 不猜身份/恢复新读，已存有证事实合法处理。 |
| AC-17-T04 · V-05/18 X-03/25 | 同键同原规范内容，后来绑定/权限变化 | 可靠原回执优先；异内容冲突，不重登。 |
| AC-17-T05 · V-05/08 X-03/27 | 需求登记或回执COMMIT未知 | 保原demandId/operation，未证不出站，不换键。 |
| AC-17-T06 · V-08/19 X-22/25 | 可靠登记、共享、已有满足、实际DEFERRED | 真实原效果及未进入/待核区别，不报已核清。 |
| AC-17-T07 · V-08/20 X-25/27 | 仅A已知R，T有未见的跨symbol未知H/旧GTC | 真实未证集合与影响，T合法补范围，不A反查。 |
| AC-17-T08 · V-08/19 X-25/27 | T/P真实公共成员需补范围，无正式比较attempt | 原真实work/合法需求读与补充登记，不虚构attempt/计数。 |
| AC-17-T09 · V-08/19 X-22 | 兼容需求重复点击、新旧需求范围不兼容 | 共享实际work或DEFERRED续接，不扩无限集合/开并行池。 |
| AC-17-T10 · V-08/19 X-22/25 | 一active work/一在途，8页/12读/30s边界 | 原限制及实际等待保持，不重置或越界。 |
| AC-17-T11 · V-08/19 X-22/25 | 16端点范围/24h、较严端点能力 | 有限真实范围，超出保G/续接，不全历史扫。 |
| AC-17-T12 · V-08/19 X-22/25 | 最早旧G、已知IP剩余20%、重启/换Key | 保旧G至少2页、原累计/每次预算，不拆池。 |
| AC-17-T13 · V-08/19 X-22/25 | 同页再试、429/418及notBefore未知 | 原重试退避与实际等待，未知不猜解除。 |
| AC-17-T14 · V-08/19 X-22/27 | 真实比较两次耗尽、下次合法slice | 只真实attempt计量，原work续接，不新名绕限。 |
| AC-17-T15 · V-05/08 X-03/27 | 停用先于READ_HANDOFF，或合法交接后晚响应 | 前者新读0，后者真实原事实照存，不刷新权限。 |
| AC-17-T16 · V-08/19 X-22/27 | 已存P3与中间G，DB不可用或未存影响 | 独立有证事实可交，未证限制，不继续无证扫描。 |
| AC-17-T17 · V-08/17 X-25/27 | 普通公共核对发现旧遗留实际消耗 | 真实原事实照处理，固定保留/处理完成独立本人确认。 |
| AC-17-T18 · V-08/11 X-25/28 | 真实到账/费用、订单与无Fill流 | 原目标交付及经济根，不自动授权/造Fill/利润。 |
| AC-17-T19 · V-18/19 X-18/22 | 关闭窗口、GET/HEAD/SSE、会话恢复 | 原合法工作保持；查询不登记/取证/重开预算。 |
| AC-17-T20 · V-08/20 X-25/31 | 工作完成或已核清，灾后/混用/真实动作限制 | 原独立保护及真实许可不由核对解除。 |

<a id="ac-18"></a>

## AC-18 公共核对状态、来源及真实工作进度

### 1. 两个只读入口

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET /api/account/reconciliation | PublicAccountTarget；symbol?/asset?仅显示筛选（实际有权范围） | PublicReconciliationView：真实当前已知需求/来源及核清摘要、实际原引用/覆盖/限制 |
| GET /api/account/reconciliation/progress | PublicAccountTarget；selector=DEMAND/WORK/RESULT（恰一准确demandId/workId/resultRef及实际所需原修订）；part=SUMMARY/COVERAGE/ACQUISITIONS/DELIVERIES（默认SUMMARY）；cursor?/limit?仅分量页 | ProgressView或QueryPage<ProgressPart>，真实原身份、准确所属范围及独立阶段/证据 |

无真实需求/work时概览准确区分确证没有、当前不可读、未证身份/覆盖；不为GET创建或选择虚假work。selector按实际有权原关联定位，DEMAND通过其原可靠回执/实际合法work关联读取，不能以任意workId查另一账户/用途或以最新work替旧需求。RESULT只读其实际保存的核清结论及可证原工作/来源关联（若有），不要求旧work仍完整保存；已合法不可取标原因，不生成新记录。公共AC-17或原后台/合法公共核对、E05原关联按真实有权范围可读；精确遗留原操作继续TR-18 LEGACY域，不从progress推原本人结果；STAGED未证身份验证仍AC-12/14原VERIFY域，不混入公共。普通GET/HEAD无实际源请求或重新比较。

| DTO分量 | 真实字段与权威 |
| --- | --- |
| PublicReconciliationView | PublicAccountTarget、真实已存身份/READ/来源能力及实际影响摘要（不复制安全状态全集，AC-12链接）；当前可读work/原合法需求摘要及准确引用、实际R/C/G/未知范围摘要、最新实际有证适用的已发布原公共核清及其真实边界/范围/时效/头、独立当前A侧有效性与他owner依赖待核、实际差异/影响引用。不按最大revision/最近时间冒充相关范围全部已核；可按实际范围返回有界若干摘要并标缺口；精确原差异及证据AC-19。 |
| Demand/Work/SliceView | 原demandId/登记结果和work关联，workId/revision/执行代次/真实固定R、尚需范围和续接、sliceId及真实开始/单调期限/epoch，已耗/可证剩余页、读、比较次数、原共享预算/旧G预留、真实失败/退避/等待、实际notBefore或未知。不可读/原进程变更时剩余不能猜恢复；work、slice结局分开。 |
| CoveragePart | 原R分区/真实必要理由、准确sourceKind/真实范围和能力/适配/过滤语义、实际半开时间/有证ID或点查/快照边界、已证C区间及其证据、G具体缺口/原因/续接及非区间未知（集合/顺序/边界/能力/同桶饱和），实际来源/覆盖修订、各自原时点、已证覆盖撤回及实际影响。不把观察条数、最大ID、最近成功页或一项百分比当整体覆盖。 |
| AcquisitionPart | 原acquisitionId/pageRangeKey的安全非秘密定位、实际work/slice/原合法授权及原尝试、真实交接知识/实际requestStart及epoch/源时效、响应/可靠T-PAGE结果、保存观察/覆盖/回执/实际影响及缺口，失败/未存/提交未知独立；只返回必要安全原参数摘要，不返回认证URL/请求材料或任意原报文。 |
| DeliveryPart | 原ObservationRef/sourceRevision、实际固定目标TRADING/PORTFOLIO及deliveryKey/真实子范围、实际可靠待交/接收回执/运输ACK及原修订、实际未清/后继影响、必要原root/真实事实或来源关联（已证才给）、T/P原效果读取的安全引用。A只表达其实际可证接收/历史回执范围，不宣称当前T-MERGE/P经济完整；一个源页多目标/分量及新旧修订独立；A原比较已存证据可作为历史引用。 |
| Summary/Comparison | 原获取（NOT_READ/PARTIAL/STORED）、work/slice实际进度/终结、原交付/经济待核、已存原N3 resultRef/revision/真实适用范围与结论、A侧当前性及T/P当前依赖未核分列；原工作结束、ACK、比较历史RECONCILED和真实当前动作许可不相互替代，不以统一完成百分比或READY遮盖。 |

### 2. 读取、分页及真实效果链接

1. A在短read-only RR或有证等价实际边界读取自身原AC-01/04/05/06/07对象、真实头及实际安全保护知识。普通概览仅实际必要有界摘要，不装载全部原观察/全部差异或工作历史；同一账户只有一个active work，历史原结果按实际原关联读取而不构造新档案。已证当前工作、原需求结果、实际最新已发布的匹配核清和原来源时效独立，真正未证显示缺口。必要新事实/非DB未存影响未能核实则不把当前A状态标全面可信。
2. progress按selector的实际原归属、关联及真实安全读权限定位；只有真实存在的原关联才读其part。按原稳定分区键/原区间下界及稳定子身份（C/G分别）、原acquisitionId、原DeliveryKey稳定复合键升序分页；未知区间以原真实稳定身份独立组，不制造时间；必要动态排序以实际原修订/证据为准，不证明真实业务顺序。cursor绑定selector、实际原账户、part、原范围/原不可变引用（适用）及最后键；固定历史修订缺失不可用不偷偷转当前。动态正常变化不强制固定跨页快照；读过位置新增/撤回覆盖时刷新首屏，真实后继及覆盖变化分别标。只按需读一个part及同页必要原关系，实际资源不足准确缩页/缺证。列表只证明已读范围，不能由短页/最大号证明原R、差异或责任全集。
3. Coverage实际语义保持AC-04：R=[0,30)，P1[0,10)及P3[20,30)有证完整、P2失败，则C为两段，G=[10,20)，已存P3可交；只有真实补证闭合对应G。能力更正可撤实际错误C而保原观察；C覆盖R也需实际同边界/必要经济及责任才可核清。真实未知集合/顺序/能力不强行表示为整数计数。120s重叠不是最大迟到边界。源观察时效自原真实requestStart/epoch及最坏不确定度，AC-03/07原实际所需余额/锁定<5s、权限60s、费率/filters5min候选值保持；GET/桥/落库/ACK/换Key不刷新。
4. A不反查T/P，页面仅按需要打开真实引用调用[TR-35原归并效果](../trading/EXECUTION.md#tr-35)及[PF-50原经济效果](../portfolio/ECONOMICS.md#pf-50)。可从原差异/观察及真实子范围引用定位已存对应事实/原应用；没有可证关联时明确缺证，不猜根或构造当前run。当前实际P应用仅P权威；A历史已存比较引用只证明当时实际核准范围。T/P独立读取切面、各自头及原source/fact/target/consumed关系明确，不将三个成功GET拼成实时全账户原子结果；前端也不靠ACK推经济或用逐项效果的计数替全集。默认不为每行/每原根轮询，必要当前进度按同资源共有5s节奏/按需有界批读，隐藏详情不自动读取。
5. 已可靠ENDED旧周期原影响仍由真实当前公共责任/原历史范围区分；不依赖旧摘要/旧明细仍存才展示可证原公共责任，不为旧成绩恢复已删记录；E05固定保留及处理仍TR-24/25/PF-44，不在AC-18推新的可授权金额。数据复用原需求、来源、覆盖、工作、交付、核清及安全引用，无新状态/进度镜像表、永久事件日志或通用历史检索。实际读取/游标、资源、真实覆盖及非DB未知表达、前端独立截面和陈旧响应待验。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-18-T01 · V-18/20 X-25/31 | 错账户/环境、无session、模拟及裸workId | 准确原授权/关联校验，无真实秘密或存在性泄露。 |
| AC-18-T02 · V-08/18 X-25 | 无活动run、确证无work与读取失败 | 可信空/未知独立，不造scope/work。 |
| AC-18-T03 · V-08/19 X-22/25 | 旧DEMAND关联work、当前新work、旧RESULT | 按真实原关联，缺失不转读最新或伪造关联。 |
| AC-18-T04 · V-08/19 X-22 | work结束、slice耗尽、旧epoch/实际等待未知 | 独立实际预算知识，不恢复旧余额度。 |
| AC-18-T05 · V-08/20 X-25 | R三段，中页失败，P1/P3完整 | 真实C两段/G中段，最大游标不填洞。 |
| AC-18-T06 · V-08/20 X-25 | 同桶满页、未知集合/顺序/能力 | 准确缺口，非数值进度，不跳桶。 |
| AC-18-T07 · V-08/20 X-25 | 能力证据更正导致C撤回、已存事实仍可靠 | 真实覆盖后继与原观察独立，不删已存事实。 |
| AC-18-T08 · V-08/20 X-25 | C覆盖全部R但外部同边界未证 | 仍未核，不以覆盖或余额相等代证。 |
| AC-18-T09 · V-08/19 X-22/25 | requestStart旧epoch、实际时效到点、刷新回执 | 不刷新源时效，准确过期/历史。 |
| AC-18-T10 · V-05/08 X-03/27 | 实际已交接、响应未可靠存/提交未知 | 实际获取与T-PAGE独立，不报STORED。 |
| AC-18-T11 · V-08/19 X-25/27 | 一观察两个目标、部分子项接收 | 真实子范围及固定目标，不能整页ACK。 |
| AC-18-T12 · V-08/19 X-25/27 | 旧sourceRevision ACK、新修订未交 | 旧ACK只原范围，不清新pending/G。 |
| AC-18-T13 · V-08/11 X-25/28 | T已归并、P未应用或部分经济未知 | A仅自身原证据，P效果独立，ACK不证经济。 |
| AC-18-T14 · V-08/19 X-25/27 | 有历史RECONCILED、当前A或T/P头已变 | 历史结论/真实适用性分开，不宣称当前许可。 |
| AC-18-T15 · V-08/18 X-25/27 | 实际源/差异引用有证或root关联未证 | 仅按真实引用查效果，无假根或当前run。 |
| AC-18-T16 · V-18/19 X-22 | 不同owner独立asOf/旧响应到达在后 | 不拼全局原子，按真实头及范围保最新有证。 |
| AC-18-T17 · V-18/19 X-22 | 动态分页，区间新增撤回、末键删、错游标 | 稳定实际键/绑定/首屏刷新，单页准确。 |
| AC-18-T18 · V-18/19 X-22 | 大原集合/资源缩页、未知边界 | 准确覆盖及下一键，不以截断/空页证全集。 |
| AC-18-T19 · V-17/19 X-08/27 | 旧明细合法删、当前公共遗留仍在 | 必要实际可读安全证据及缺口，不重建旧历史。 |
| AC-18-T20 · V-18/19 X-18/22 | 普通GET/HEAD/SSE/刷新/重挂及隐藏详情 | 共5s预算/一GET，0解密、取证、恢复、归并、应用、清理。 |

本批AC-17/18复用原AccountSourceDeliveryApi六方法及原工作，不新增公开Java方法/组、HTTP之外新服务或表；原AC-19差异及结果、TR-35/PF-50实际归属、[联合开放责任](RECONCILIATION.md#j10-4-closure)保持。全部NOT_EXECUTED。
---

<a id="ac-21"></a>

## AC-21 Account权威变化通知（SSE）

> J10-6 DOCS_ONLY。继承[AC-12](SECURITY.md#ac-12)、[AC-17/18](#ac-17)、[AC-19/20](RECONCILIATION.md#ac-19)、[AC-01/05](#ac-01)、[共同SSE](../../02-SYSTEM.md#sse-contract)、[安全](../../02-SYSTEM.md#security)、[P03共同客户端接缝](../portfolio/QUERY.md#p03-stream-seam)。A无业务模块依赖；共同显示规则仅文档/前端/基础技术复用，不能让A后端调用P/T/S或通用业务事件协调器。

### 1. 入口及准确范围

GET /api/account/events（SSE）：view=INSTALLATION/ACCOUNT必填。INSTALLATION仅当前实际受控安装/存储及服务端合法environment的安全非秘密通知，不要求已证UID、绑定或运行；若有多个合法可访问历史环境须精确核允许environment，不能任意指定路径/存储。ACCOUNT须准确有权稳定accountRef、实际environment及原身份；绑定/Key代次变更不换稳定域，历史合法原身份不被当前指针替换。两个选择不混流；公共首页/Account区域按实际需要订阅，固定交易对窗口不订阅公共全账户业务流。无会话不开放通知。cursor?/Last-Event-ID绑定真实session/安装或账户/环境/筛选/epoch；换范围不移植，未知按有界重读。正常同源SSE可缺Origin，有跨源、非法/null拒；错误400/401/403/422/429/503按SYSTEM；无真实可用范围/资源时不返回假READY。200 text/event-stream，event、id、data={revision?,payload}（非运行，symbol/scope不适用省略），revision仅A真实适用修订，若不可证省略。payload仅本表固定resourceKinds及必要安全的原对象/实际范围/Reason，有界摘要，不泄漏他环境或无权对象存在。不得输出API Key/Secret、密文/master、签名/URL、文件路径/nonce、认证记录、内部锁、完整原确认、TTY配对码或可重建认证材料；不把错误/诊断作为秘密旁路。安全相关响应沿AC-12原no-store，实际浏览器缓存/日志仍待验。

### 2. 事件及实际补读

| event / 合法域 | resourceKinds与权威GET |
| --- | --- |
| account.security.changed / INSTALLATION或准确ACCOUNT | SECURITY；AC-12 OVERVIEW及实际已打开CREDENTIALS/CREDENTIAL/BINDING，真实已存存储知识、身份/关系/绑定/凭据、有限验证及资格影响分开；尚未知UID的STAGED仅安装域，不能归入当前账户。仅提示已存技术知识/真实限制变化，不为SSE现场文件诊断或解密。 |
| account.source.changed / ACCOUNT | RECONCILIATION / PROGRESS；AC-18实际当前来源/R/C/G/工作与待交，按需读实际原demandId/workId/resultRef及修订；已存≠已交≠应用≠核清。 |
| account.reconciliation.changed / ACCOUNT | RECONCILIATION / DIFFERENCES / PROGRESS；AC-18/19按真实原结论/差异/证据引用及修订重读，仅已有安全信息，不自动归属、重试核清或读其他owner。 |
| account.protection.changed / INSTALLATION或ACCOUNT | SECURITY / RECONCILIATION / DIFFERENCES（按实际域及有证影响）；A自身真实身份/能力/来源/混用等原因及实际缺证。安装域仅SECURITY的本安装合法非秘密失效；持续混用解除仍原ST-21/22独立流程，TR-36灾后实际守卫由T，NAV由P，A不发布统一READY。 |
| resetRequired / 实际域 | {reason,currentCursor?}；使实际受影响当前可见资源待核并按共同预算重读。 |

原AC-05单账户active work、单私有请求在途、R/C/G、8数据页/12全部读/30s、16范围/24h、旧G预留/累计共享预算及实际退避严格保持；SSE不建立需求、工作、页尝试、验证、核对、签名或来源预算，不因重复通知、断线、会话恢复或换钥补开任何工作。仅已有可靠事实/真实保护知识及原权威发布之后提示；实际结果未知如实待核，不把已存观察、文件最后已知状态、原验证成功或ACK视为真实当前许可。无新绑定/解密/重建master/密文操作；账户读取及后台原合法获取独立，SSE丢失不删除原待交或刷新requestStart/时效。

### 3. 有界接缝及独立原操作

沿PF-51共同客户端接缝及原SYSTEM/OPT-02：首次和重连同范围有证游标或先建立实际接收边界后读；按真实资源/实际账户和筛选合并待核，GET在途后新提示不被旧响应清除；每资源一GET，普通5s/本人刷新/探测/SSE补读共享预算/退避，隐藏详情按需。真实错误保最后可信内容/原时点，合法REST成功不自动解除来源/混用/秘密技术/灾后限制。每连接≤128条且≤256KiB及全局总资源，合并保影响，丢失必要提示或边界不证reset/断开，发送及格式化不占原业务短门/锁，不持久化事件或等待ACK。会话撤销/到期实际停推，重配不是新本人操作或交易授权。

原AC-12/19原结果读取准确原operationId/kind/目标，原安全/绑定/核对/E03回执与当前关系、实际取证及经济效果独立；普通通知不自动开启或重启原有限结果观察，原预算耗尽保原键及未知，本人可明确只读原结果。A不反查T/P/S、不能从A读成功推经济已应用/交易许可。GET/HEAD/SSE无业务写/取证/文件I/O或解密/核清或恢复/交易/清理；合法后台继续。不新增Java组/方法、表、回放服务或安全平台。真实会话、流范围、非秘密输出、提交发布/队列丢失、预算及工程D待验。

### 4. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| AC-21-T01 · V-18/20 X-25/31 | INSTALLATION尚无UID/绑定，STAGED未验证 | 合法非秘密状态；不造UID、不归入当前账户 |
| AC-21-T02 · V-18/20 X-25 | ACCOUNT错accountRef/environment、换Key及旧合法历史 | 准确原稳定域，不随当前绑定重定向 |
| AC-21-T03 · V-18/19 | 公共首页与固定窗口、不同流筛选游标 | 不向固定窗口推全账户业务；错范围拒 |
| AC-21-T04 · V-18/19 X-31 | Host/Origin/session、合法缺Origin、配对替换/到期 | 合法只读；失效立即停通知，不续会话 |
| AC-21-T05 · V-18/20 X-31 | 安全事件/错误/诊断尝试返回Secret、密文、路径、签名 | 敏感输出0，必要脱敏引用，不建秘密日志 |
| AC-21-T06 · V-18/20 | STAGED、CURRENT、文件最后已知、验证及绑定变化 | 各实际分量独立，未知不成READY |
| AC-21-T07 · V-08/20 X-24/31 | 新观察、R/C/G缺口、已存待交、ACK晚 | 实际覆盖/原引用及待核，不推RECONCILED |
| AC-21-T08 · V-08/19 X-22 | 多页面订阅/重连/重复通知 | 无新获取、页、私有请求、重置work预算 |
| AC-21-T09 · V-08/19/20 | 实际来源到期、换Key、GET成功、heartbeat | 不刷新原requestStart/epoch/证据年龄 |
| AC-21-T10 · V-08/20 X-24 | E03差异候选、T归并/P应用未完成 | 只A事实提示；不自动归属或代他owner核清 |
| AC-21-T11 · V-09/20 X-25/31 | 持续混用、NAV锁存、灾后独立保护 | 原原因分离，ST-21/22本人流程；无一键解除 |
| AC-21-T12 · V-05/19 X-03 | 原提交/保护真实发布未知 | 仅待核提示；不发布可靠成功 |
| AC-21-T13 · V-18/19 X-22 | 先GET后连接无证、先连接后GET、重连epoch变 | 只同范围有证接续，否则注册后有界读 |
| AC-21-T14 · V-18/19 X-22 | 读取中变化、迟到旧GET、同版冲突 | dirty保留，旧范围/不可比不覆盖 |
| AC-21-T15 · V-19 X-22 | 129条、256KiB超限、全局资源、reset失败 | 双限及总量；合并保真实影响或断开，不反压 |
| AC-21-T16 · V-18/19 | REST恢复但SSE断，后端仍受限 | 读取状态与真实保护独立，不清原限制 |
| AC-21-T17 · V-18/19 X-22 | 隐藏详情、多窗口定时/刷新/通知 | 共预算退避、同资源一在途，按需实际范围 |
| AC-21-T18 · V-05/18/19 X-18 | 原安全/核对/E03观察耗尽、重连/重配 | 不续原观察、不重复提交，原键保留 |
| AC-21-T19 · V-04/18/19 X-22 | GET/HEAD/SSE/关闭页面 | 业务写/解密/文件诊断/取证/发撤0；合法后台不停止 |
| AC-21-T20 · V-18/20 X-31 | 模拟客户端试图取得REAL秘密或通知 | 无真实域准入，不借模拟状态暴露账户 |
| AC-21-T21 · V-17/18/20 X-25 | 解绑/停用/删除旧密文，原历史结果可读 | 历史结果与当前能力独立，不恢复资格 |
| AC-21-T22 · V-18/19 X-22 | 本人首页无绑定、真空与读取失败 | 可信空与未知分开；不造账户/零余额 |

[返回本模块功能与接口目录](README.md#functions)。

全部工程NOT_EXECUTED。
