# Trading｜原执行事实与身份

> P03 J01-1 临时功能稿；DOCS_ONLY，未独立审核、未Human验收、工程NOT_EXECUTED。仅定义原事实身份、归一及修订契约；可靠归并/交付事务由J01-2展开，不能据此启用真实出口。

## 功能目录

| 功能 | 实际调用入口 |
| --- | --- |
| [TR-01 原订单与成交身份归一](#tr-01) | Trading内部 normalizeExecutionFacts |
| [TR-02 逐项费用与原事实修订](#tr-02) | Trading内部 normalizeFees / classifyFactRevision |

入口为内部职责名称，不是新增跨模块API或实际Java实现。后续原 mergeExecutionFacts 统一归并入口由J01-2定版。无新增REST/SSE；页面只经后续权威查询展示事实与完整性，不由GET触发核对。

依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R10](../../05-PENDING.md#r10)、[E05](../../05-PENDING.md#e05)、[V3 Trading固定批准原文](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[V3模拟合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md)。旧STOP/ONLY_NEW、固定T/F、单BTCUSDT、全量普通轮留存按最新决议替换。

<a id="tr-01"></a>

## TR-01 原订单与成交身份归一

### 1. 输入输出及用途隔离

Trading唯一拥有原请求、订单、Fill及费用事实。Account保存外部观察及覆盖，不替Trading认定订单；Portfolio消费自有经济应用命令，不读Trading私表。真实私有流、原发撤响应、REST和Account回补最终使用同一事实归一语义。模拟使用自身合法观察，不经过真实账户入口。

| 输入 | 类型/必要性 | 含义 |
| --- | --- | --- |
| executionDomain | REAL / SIMULATED，必填 | 与实际入口及purpose一致；不由调用者任意改写 |
| sourceContext | 固定类型，必填 | REAL：交易所/environment/稳定账户、来源类型、端点或流epoch、实际获取/观察身份及binding/credential修订；模拟：scope、固定模型与原观察身份 |
| rawEvidence | 有界不可变正文或可读引用，必填 | 原值、实际单位、覆盖/完整性、来源适配版本；hash仅完整性辅助 |
| originalAssociation | 原关联或缺证描述，必填 | 已证原请求、订单、运行或公共归属；未知不强填当前scope |
| observedAt/receivedAt | 时间证据 | 实际观察/接收时间；缺值如实表达，不作成交时间 |
| businessAt | 有证原业务时点或UNKNOWN | 保原值/单位/归一UTC微秒及适用顺序依据 |

输出为内部归一结果：原事实候选及准确根、已证字段与未证字段、原关联证据、来源引用、内容等价/冲突/后继分类、实际影响范围。分类不代表数据库提交、经济应用、账户核清或交易许可。输入错误与已经观察到的模型外真实事实分离；后者不能因业务约束拒存。

### 2. 稳定身份

所有外部ID无损字符串；不以展示名称、时间、接收顺序、随机UUID或当前运行替换原身份。以下为逻辑业务键，物理主键及索引待正式逐表设计/工程验收。

| 对象 | 业务键/关系 | 保护 |
| --- | --- | --- |
| RealAccountKey | exchange + environment + stableAccountIdentity | 稳定UID及账户类别/主子关系证据；bindingRevision/credentialRevision非经济身份 |
| RunScope | purpose + businessRunId | 固定symbol及base/quote；REAL另固定RealAccountKey |
| Intent | scope + candidateId 或 scope + manualOperationId，各自唯一 | 来源互斥；一intent一原request；接纳前候选非订单 |
| OriginalRequest | 原requestId及准确scope | 固定原payload、量价、类型、原依据、原占用；REAL clientOrderId在同账户环境终身不复用 |
| RealOrderKey | RealAccountKey + symbol + orderId | orderId缺失时保原request/clientOrderId待核，后证补关联，不新建另一原责任 |
| RealFillRoot | RealAccountKey + symbol + tradeId | 同时保orderId及准确关联；同根不同orderId是冲突，不以orderId附加键制造第二成交 |
| SimOrderKey | scope + simOrderId | BACKTEST/SHADOW；固定原request、模型及合法首目标 |
| SimObservationKey | scope + simOrderId + targetInterval | 原观察、可知性、处理顺序、结果；同目标不可重撮合 |
| SimFillRoot | scope + simOrderId + 原合法成交观察身份 | 全成/零成模型；无成交不生成Fill；不伪造exchange tradeId |

REAL与SIMULATED使用可区分的根类型，不比较裸ID。真实订单/成交身份不含runId、绑定或凭据修订；原运行归属作为独立不可随意改写的关联。已证外部订单可无QSP request；未证原QSP请求的查无结果不可当外部订单证明。未知发送尚无远端orderId时保原clientOrderId、原请求、可能责任和已知证据，不造交易所订单号。

真实交易所ID的准确唯一范围及同根映射仍须B-02真实来源验证；上述采用原批准V3的tradeId根并核orderId，不在未证来源冲突时启用新的替代键。

### 3. 原事实内容与归一顺序

| 内容 | 必要语义 |
| --- | --- |
| OrderFact | RealOrderKey/SimOrderKey或准确待核原关联；方向、原委托量价/类型、外部状态、已证累计量/余量、原clientId及别名、外部时间、覆盖和来源；未知字段不填0 |
| FillFact | 根、原order关联、方向、实际名义成交数量、实际成交价、实际quote、businessAt、业务顺序及来源；quote采用实际可靠来源，不拿近似乘积覆盖原值 |
| Association | 原scope/公共或待核归属、logicalBuy/share分配依据、原request/快照适用性；未证不伪造 |
| FactEvidence | 实际原值、来源身份/修订、适配版本、时间单位、已证范围及冲突/后继依据 |

1. 核入口执行域、稳定账户/模拟scope、symbol及原来源上下文。不同UID/environment隔离；旧同UID Key晚响应可提供历史事实，不能刷新当前凭据资格。模拟拒真实凭据、账户、订单及Claim/Permit。
2. 先按真实根或模拟根识别，再核原订单关联及既有原请求。原clientOrderId有证别名才归一；不能按当前symbol、相近时间/金额或未匹配订单直接归当前周期。
3. 保留无损十进制及原源字符串；非法表示/精度资源不足保原证据及待核，不截断。原业务时间、外部更新、观察/接收时间分开；同timestamp跨源顺序缺证只允许顺序无关已证分量。
4. 订单累计成交量、均价、终态仅是订单观察，不生成虚构逐Fill。Fill实际超预占、容量超目标、异常资产/费用照实保留及限制实际依赖；不为配平裁量。
5. 比较同根实际语义内容、字段覆盖和原关联；来源重复不产生第二根。依据TR-02确定补充、冲突或可证后继。原归属待核时保事实与可能影响，不发布运行经济资格。

原订单发送知识、交易所状态、Fill完整性、费用完整性、经济应用、账户核清分离。Claim存在非已发证明；终态非费用齐全；STP阻止数量非Fill；真实迟到Fill始终归原退出而非当前退出。firstFill最早可信业务成交，晚发现更早事实可修当前事实投影，不改历史正式轮。

### 4. 数据操作、边界与展示

本功能门外纯归一及比较准备，不单独持久提交或发出经济命令；原事实保存、修订推进、待交及Portfolio影响登记必须进入J01-2的同一可靠T-MERGE，不允许本批内部入口成为绕过它的第二写入口。现有候选OriginalRequest、ExchangeOrder、SimOrder/Observation、Fill/fee及EconomicDelivery足够组织，不预设新表。真实原根定位需在后续原事务内重新核准确事实头与必要资源；集合变化退出重取。网络/分页/大计算不入共同短门。GET/SSE仅展示已知阶段、真实原因及可用详情；未知不冒充未成交或已完成。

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
| TR-01-T08 · V-07/08/18 | 外部人工有证无request；疑似漏单；错误scope | 仅有证外部来源可无原请求，疑似原单待核，不造身份 |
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

先按原FillRoot识别费用，再核每项来源、语义键及总/分项覆盖；保原币分量和证据，按实际可证关系计算归一集合，不把未知类别分到最方便的资产。仅历史BNB等值缺证与费币/数量缺证分开；前者不否认已证原币事实。后者按真实可能资产及运行/公共范围保护。预计费率、BNB现价、账户差额不是实际费项。历史费用价格证据按[Market PRICE](../../modules/market/PRICE.md)；不在Trading实现费用历史估值主定义。

实际写入仍仅通过J01-2统一归并事务，费用/事实修订、必要待交及Portfolio影响同一可靠提交，不能先发布新费用头再异步补保护。原归并未知查原身份，不能靠新revision或重取来源制造第二根。本批不定义完整经济差额事务或实际发送资格。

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

## 本批边界与开放责任

本批TR-01/02仅建立事实身份及归一功能，不新增公开Java组/HTTP、表或业务状态权威；J01-2展开Account T-PAGE、Trading T-MERGE、Portfolio待应用影响；J01-3展开T-ECON及ACK。保N1/N2/N3、B-01～05、V/X、52 NOTE、69原场景、539项验收、F05-N01/04/05/06、E05-N02/04、SEAM-01/05/06及P03-N01～08全部适用责任。真实端点ID范围、费用项/覆盖、精度、来源顺序、PG约束/故障及清理后去重均待验。不得以本稿关闭任何工程门槛。
