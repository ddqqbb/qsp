# Account｜外部观察、覆盖与有界核清

文档ID：`V2-ACCOUNT`　主基线：`r01 / CONFIRMED`；凭据定向修订：`credential-r02 / CONFIRMED`（Human凭据文档验收通过，其余r01范围保持，工程未验证）。

修订与历史：Human已接受`accbb37e408da87c90f42c2501e1da18b41c59f5`的P2-03独立审核PASS_WITH_NOTES并批准r01文档PASS。凭据修订最初以`12a73d717b72a5db3a94c35a4bea560fa2842d05`为基线，仅CredentialReference及凭据故障说明接续[Security r02](../architecture/SECURITY.md#secrets)的本地加密文件／自动解锁，Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收，不撤销原验收；本批只更新元数据，技术正文保持。身份、READ／TRADE、C/G、N2-C及恢复规则保持；原编制／待验收／后续安排按当时事实解释，P2-EXIT仍待Human验收。

P2-03文档设计；来源及审核基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`。Human已接受该提交P2-02独立审核PASS_WITH_NOTES并批准文档PASS；P1 EXIT及P2-01验收保持。本稿落实N3及N2-C账户边界，未做业务实现、数据库测试或实际账户验证，不表示P2-03 Human PASS。

依据：[账户共同合同](../contracts/ACCOUNT-RECONCILIATION.md)、[交易经济合同](../contracts/ORDER-ECONOMICS.md)、[TRADING](TRADING.md)、[PORTFOLIO](PORTFOLIO.md)、[SYSTEM](../architecture/SYSTEM.md)、[Account r02](../history/workspace/planning/qsp-account.md)、[Trading r02](../history/workspace/planning/qsp-trading.md)、[Portfolio r03](../history/workspace/planning/qsp-portfolio.md)、[总览](../history/workspace/planning/PRODUCT-OVERVIEW.md)、[COMMON](../history/workspace/planning/COMMON.md)、[PLAN-011](../history/DECISIONS.md#plan-011)／[015](../history/DECISIONS.md#plan-015)／[016](../history/DECISIONS.md#plan-016)、[HBP](../HANDBOOK-PLAN.md#coverage)及[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)。跨层实现见[API](../architecture/API.md#p203-api)、[界面](../architecture/FRONTEND.md#p203-frontend)、[保存](../architecture/PERSISTENCE.md#p203-model)、[恢复](../architecture/RECOVERY.md#p203-recovery)、[Security](../architecture/SECURITY.md)。

[概览](#overview) · [身份](#binding) · [对象](#model) · [读存N3](#coverage) · [预算](#bounded) · [核清](#comparison) · [N2-C](#pending) · [差异](#attribution) · [限制与恢复](#controls) · [接口](#interfaces) · [验收](#verification) · [覆盖](#handoff)

<a id="overview"></a>
## 1. 一页概览

用户接入准确的Binance现货账户，核验身份、环境及必要权限；初始资产保持未分配，只有本人授权的可证USDT进入Portfolio。此后启动、周期、重启、断线、原请求未知、本人核对和发现差异都进入同一个有界流程。停止自动交易后仍接收真实事实和核对；核对成功不会自动开启交易。

```mermaid
flowchart LR
    A["准确账户／凭据依据"] --> B["固定有限范围R读取"]
    B --> C["原页事务：观察＋覆盖C／缺口G＋待交付"]
    C --> D["Trading唯一事实归并"]
    D --> E["Portfolio原应用及可靠分量"]
    E --> F["Trading协调一致输入"]
    F --> G["Account按范围比较并保存依赖"]
    G --> H["核清／部分／未决；动作前再验证"]
    C --> I["中断按原页与待交关系接续"]
    I --> D
```

| 权威 | Account责任与禁止越界 |
| --- | --- |
| Account | 绑定身份、外部观察、可靠读取覆盖、差异、归属证据和核清结论；不建立第二订单、成交、费用或资金账本 |
| Trading | 唯一原请求／订单／fill／实际费用，协调核对和他方公开输入；Account交观察，不写其私有仓储 |
| Portfolio | 唯一经济应用、资金／成本／份额／预占及可分配量；Account比较实际资产与已证结果，不重算盈亏 |
| Strategy／Market | 原正式判断、版本、候选／行情；余额不能补造授权、判断、成本或可信峰值 |
| Security技术设施 | 秘密取用、同源和真实出口设施；账户业务修订仍归Account，技术设施不裁决运行资格 |

Account公开接口和DTO由Account拥有，**不导入Trading／Portfolio Java类型或调用其服务**。Trading按SYSTEM已有Trading→Account／Portfolio边协调，只适配数据和事务，不复制核清算法。七模块15条无环依赖保持；Security是架构约束，不增第八业务模块。

<a id="binding"></a>
## 2. 绑定、初始基线与身份

稳定键为`(exchange=BINANCE, environment, accountIdentity)`，真实业务scope再绑定唯一`bindingId`；同一活动QSP真实资金范围只有一个活动绑定，不做多账户调度。生产与测试的endpoint allowlist、身份和数据域隔离。API名称、Key尾号、成功ping或一次私有请求都不是身份。

Binance公开账户响应提供`uid`；以无损字符串UID及环境作为主要候选身份，保存响应原证据、凭据修订、准确主／子账户类别及本人在交易所当前账户页核对的UID／关系来源。首次、换Key、环境改变、灾后恢复须重验；若接口缺UID、不同来源不符或主／子账户归属无法证实，状态`IDENTITY_UNPROVEN/IDENTITY_CONFLICT`，禁止真实发撤单，保留只读可获得事实。人工填写名称不能替代来源；公开字段存在仍不等于当前账户已验证。[官方账户接口](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/account)、[UID变更说明](https://github.com/binance/binance-spot-api-docs/blob/master/CHANGELOG.md#2023-07-11)。

接入顺序：准备受保护凭据引用→限量只读验证身份／环境／权限→获取当前余额、涉及受管资产的活动订单和必要有限历史→展示来源、缺口、已有资产及受管影响→本人确认准确绑定和专用用途→Portfolio原授权操作划入可证未分配USDT。绑定确认本身不注资、不产生运行授权；可信初始余额可以作为外部基线，但不能凭它补造既有QSP账目。预存BTC及其他资产保留未分配，不用现价造成本或自动认领。

专用用途不要求空仓空单；必须辨清可能占用USDT／BTC／实际费用资产的其他交易对和外部活动。无法确定相关symbol集合时保留`SYMBOL_SCOPE_UNPROVEN`，不能只扫BTCUSDT就宣称受管总覆盖完整。不默认扫描全账户全生涯；初始可证未分配资源可单独建立基线，未知既有活动仍限制其影响范围。持续混用受管资产不支持自动交易，按§8停止新增自动买入并核清。

同账户换Key只推进`credentialRef/credentialRevision/bindingRevision`，资金、原订单、授权及历史身份不重建。新Key属于另一账户或环境，验证失败且不切换；不让原资金范围继承新余额。停用秘密不受未清订单阻止，绑定历史仍保留。归档仅停止日常使用／展示入口，不释放责任；解除活动绑定须无活动／未知单、持仓／尾量、待费、未决、受管本金现金或留存盈利，后两者须先经Portfolio既有减少授权处理。不能通过归档创建第二资金范围认领同一余额。

<a id="model"></a>
## 3. 最小对象与事实表示

对象是模块内逻辑结构，物理表合并见Persistence，不建立通用任务／审批平台。所有外部ID无损字符串，金额有限十进制，分类量沿Portfolio ExactRatio；比较不采用模糊容差。

| 对象 | 稳定身份和必要内容 | 状态／修订 |
| --- | --- | --- |
| AccountBinding | bindingId、真实scope、exchange/env/UID、identityEvidenceRefs、activeCredentialRef、用途确认、历史关联 | ACTIVE／DISABLED／ARCHIVED／DETACHED；bindingRevision，状态不表示核清 |
| CredentialReference／Validation | opaque credentialRef、不可复用revision、local-aesgcm-v1／storeId／keyId／fileFormatVersion及受控文件引用、stageOperationId、身份／READ／TRADE／canTrade／过滤器／费用证据、验证取得时间与失效原因 | STAGED／VALIDATED／ACTIVE／DISABLED，删除结果独立；无API Key／Secret／master.key明文，不接受任意路径 |
| ExternalObservation | observationId/revision、account/env、sourceKind、实际asset/symbol/order/fill范围、业务时间／sourceObservedAt／receivedAt、查询参数／订阅代次、取得时credentialRef/revision、bindingRevision及identityEvidenceRevision、实际内容、完整性／冲突、payloadHash、保存receipt、有效性及恢复引用 | 不同取得时间不因内容去重而伪造；不可变正式修订＋当前头 |
| SourceCoverage／CoverageGap | R、已证完整集合C、缺口G及原因、pageRangeKey/acquisitionId、接口／能力修订、合法下一参数、固定终点 | NOT_READ／PARTIAL／STORED，coverageRevision；不是业务状态 |
| ReconciliationScope／Result | reconciliationId、子范围、结果revision、comparisonInputHash、依赖元组、比较向量／差异、失效原因、本人操作或自动触发来源 | UNRESOLVED／PARTIALLY_RECONCILED／RECONCILED，历史结论不覆盖当前适用性 |
| UnresolvedDependency | 原范围／对象、缺什么、影响资产／动作、来源证据、允许继续的条件 | 费用、前序、交付、身份、历史、边界、归属分别表达；不靠清状态解除 |
| ExternalActivity／AttributionEvidence | 外部事实复合键、已知资产变化、来源／关系、目标份额证据、预览hash与确切revision、确认operation | 有证无关／唯一受管／待本人证据／无法归属；不存第二套经济结果 |
| BoundedReconciliationWork | account、有限R集合、workId与slice序号、触发合并、预算消耗／notBefore、原页接续、待交关系 | QUEUED／RUNNING／WAITING／SLICE_ENDED／COMPLETED；重启无租约自动夺真实出口 |

余额逐资产给`free/locked/total=free+locked`及实际来源；冻结对应订单、外部服务或未知责任分别标识。受管USDT包括本金、留存盈利及相关实际负担；BTC包括锁定、尾量和卖单占用。BTC成本不再加成USDT现金负担。本地reservation是内部权利分配；同笔订单的外部locked与本地reservation用原请求／订单映射去重，不能把两者相加。无映射的locked不能假定QSP所有，也不能作为新订单free。

普通未引用观察只保留当前值与必要取得元信息；正式判断／资金操作／核清／原请求／未决／恢复引用的内容、覆盖、原始来源和修订长期保留，不能仅剩hash或可回收缓存。已交付且无任何正式、未决、恢复引用的重复内容可收敛，不删除其唯一必要证据；容量不足限制依赖新可靠保存的动作，不自动删账腾位。

<a id="coverage"></a>
## 4. N3：固定范围、分页与可靠读存

### 4.1 R、C、G与页身份

`R=(account,env,sourceKind,assets/symbols,[lo,hi),timeUnit或ID边界,endpoint,normalizedParams,capabilityRevision,completenessPredicate)`不可在执行中移动终点。不同事实种类各自覆盖；余额快照的覆盖只证明该响应声明的资产，不冒充期间所有交易／转账。`C`是本次能力可证明已完整取得并可靠保存的区间／ID集合，`G=R-C`保留NOT_READ、来源截断、未完成分页、保存未知、参数变化等原因。单条事实已存不代表它所在时间段完整。

`NOT_READ`没有已证覆盖；`PARTIAL`有部分可靠页／观察而R尚有G；只有R所需各来源完整性条件成立、全部页提交已证且G为空才为`STORED`。连续前缀只到第一个G左边界；更后C独立保存，不用最大游标吞中间缺口。STORED不要求费用／归属／经济应用已核清，也不阻止后续独立R读存。

`pageRangeKey=hash(R身份+规范化合法参数+请求语义版)`固定，不含重试号、timestamp或签名。每次真实取得另有预先持久分配的`acquisitionId`；原acquisition保存未知必须先核原结果，不换ID。已核定后重叠复查可有新acquisition／观察revision，容纳迟到入库与状态变化，不被参数UNIQUE吞掉。内容相同可复用blob，实际来源时刻和接纳receipt仍分别保留。

### 4.2 页事务与交付

1. 先可靠保存原range/acquisition及合法请求参数；检查身份、READ能力、来源预算与存储可用，网络等待在锁外。真正提交私有读前，取准备好的准确秘密材料，在原REAL门内短核凭据／绑定当前头，再按REAL→limiter扣预算并固定本次签名GET交给只读适配器，随即释门；称READ_HANDOFF，只顺序化读取资格，不是写H／claim／Permit。停用先生效则拒新的读取交接；已交接读可晚回，不能换钥或扩大查询范围。初始STAGED验证只核本人准确验证operation、引用／revision、预期环境和未停用限制，不循环要求先有ACTIVE／READ证明；日常读取才核已证账户／READ。只读同范围重试仍受原预算，每次重验。DB不可用停止新外部扫描，避免连续取回却无处保存。
2. `T-PAGE`先取REAL_WRITE_INTERLOCK，再按原operation／range／page幂等根及Account范围evidence／coverage头排他，在单一本地事务保存实际页内容、查询及取得元信息、不可变观察、可证C增量／G、每个需Trading归并的`pendingDelivery(observationRef)`及receipt。同时推进Account evidenceRevision，新增相关事实／冲突立即使依赖旧证据的当前结论失效，不能等异步入账后才失效。提交前复核取得时身份关系；旧凭据／订阅代次的迟到响应只按其原可证账户留历史观察，不移给新绑定、不刷新新Key权限／当前新鲜度；同一准确账户的可靠订单／成交／费用仍原子创建pendingDelivery并沿原链应用，历史资格不等于丢弃经济事实。STAGED身份未证或冲突响应隔离保存，不并入旧账户C或Trading。COMMIT未知在释放门前安装准确范围未明保护，禁止依赖该范围的新H；原锁新视图核定后仅解除本故障原因。
3. 仅已知COMMIT成功或原键核实成功才能报告可靠覆盖。连接丢失按原range/page锁，待旧事务结束且封住原迟到保存路径，在**新READ COMMITTED**查原acquisition receipt、内容hash、C增量及待交完整性；找到则复用，查无且排他证明完整才同acquisition重新取得／保存。旧快照或无锁查无均不算未提交。
4. Trading工作循环从持久pendingDelivery发现已存观察，调用Trading唯一归并入口；Trading在自己的`T-MERGE`原子保存订单／fill／fee修订、observationRef接纳receipt和待Portfolio应用。Account不持自己的DB锁跨此调用。Account的接纳ACK另事务只改交付关系；ACK丢失先查Trading公开原observationRef结果，命中即补同回执，查无只重交**同观察**，不造第二fill。
5. Portfolio按原application独立可靠应用；Trading核原应用结果并补ACK。Account的STORED页无论交付是否完成均可发现，重启不必重查交易所来“重新发现”已存事实。重复传输按复合fill／原application归并，源冲突保留旧应用和保护，不覆盖成成功。

Account接收的私有流也以准确账户／环境／订阅代次／源事件身份可靠保存观察、pendingDelivery及证据失效，再交Trading；单条只证明该事件，不涂满C。Trading已有直接响应／私有流入口仍按已验收T-MERGE保存原来源和receipt，不强加第二扫描或改写入口；后续Account收到同事件仍按原复合身份归并，Trading事实修订变化同样参加N1门并使依赖旧输入失效。两条接收路径均不得只靠内存通知交付。没有跨Account→Trading→Portfolio的网络事务。只读结果查询不主动修复；恢复写仅由原有界内部工作处理。跨层事务、ACK的锁序见[Persistence](../architecture/PERSISTENCE.md#p203-transactions)。

### 4.3 Binance适配与终止证明

公开接口约束和QSP读法分列，真实账户历史完整性仍`ACCOUNT_UNVERIFIED`。[官方myTrades／allOrders](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/account)的默认500／最大1000、双时间参数最大24h是接口限制；本模块实际页limit取1000。myTrades支持的组合按官方白名单验证，特别是`fromId`不能与startTime/endTime混搭；allOrders不凭相似名称推断同样组合。

| 边界 | 确定读法和失败结果 |
| --- | --- |
| 时间分窗 | 内部无损微秒半开`[lo,hi)`；记录上游实际单位与含端点语义。采用边界向外取整并重叠一单位查询，再按内部边界筛选；上游闭区间跨度确保≤24h，必要多拆一窗。未保存边界桶全量不能将下一窗起点推进到lastTimestamp+1ms |
| 满页／同时间超过1000条 | 满页不宣称结束；在预算内二分时间窗至最小可表达桶。桶仍满则转已验证的独立ID链，携重叠锚、原时间R与子链映射，不混传非法时间参数。若adapter未证明排序／下界／终止能力，则保存`SATURATED_BUCKET`缺口并结束slice，不丢剩余事实 |
| ID接续／重复 | `fromId/orderId`按含起点重叠读取、复合ID去重；实际最大ID只是下一合法请求候选，不是连续完整水位。保存锚、请求参数、响应范围和边界结束证据；不要求ID连续、不把断号当丢单。重复末页、不前进、排序冲突／越窗且缺下界证据，结束为G，不无限翻页 |
| 迟到入库／历史不足 | 响应只证明其公开能力范围，空页、短页不证明异步数据库永不再迟到。固定窗口收齐可记该取得代次STORED，历史封口／用于核清的成熟边界另证；缺保留期、原起点、分页能力或负数不可得历史quote字段，明确SOURCE_HISTORY_GAP，不能补0 |
| 旧GTC与跨品种 | 不能只按创建时间allOrders扫当前窗；持续查本地未结／未知原订单、myTrades涉及成交范围及全品种openOrders中的相关资产占用。全品种响应受更高权重预算约束；发现新symbol只形成有限补充R，不扩成全生涯扫描 |
| 用户流 | 无过滤订阅为当前设计初值，保存subscriptionId／重连代次／原事件时间与字段；订阅成功仅连接事实，断线区间进入必要REST缺口。重复／乱序同源归并；E、u、T或订阅ID不是全账户连续序号，不据此涂满覆盖 |
| 中间失败／后页成功 | 中间G保留原参数；有预算可读取独立更后范围并分别存C。重启优先待交、原未知保存及最早G，不覆盖后页或从最初全扫 |
| 能力版变化 | 保留旧证据及当时范围；新能力不能直接给旧未证区间授完整性，重新规划受影响R并使旧适用结论失效 |

<a id="bounded"></a>
## 5. 唯一有界工作与预算

以下是减少同机占用和限制恢复放大的**QSP工程初值，均IMPLEMENTATION_UNVERIFIED**，不是Binance默认／性能承诺。参数由Account持有；同IP／来源的请求权重与等待复用infra来源计量，Market及其他私有读不能另开预算绕限流。以后改变涉及产品限制的结果需集中评审。

| 项目 | 初值／固定规则 |
| --- | --- |
| 单slice | 最多8个数据页、12次全部私有读取、30秒墙钟，先到者结束；身份／余额／原单查询／失败重试也计12；单请求总超时≤5秒且不超过剩余slice时间 |
| 并发 | 每账户活动work最多1，私有网络在途最多1；相同范围并入原work，其他需求形成一个有界后继，不能因新触发重置消耗／notBefore |
| 固定范围大小 | 每work最多16个端点子范围，单时间子范围≤24h；缺口按旧原R接续，多symbol按稳定排序分slice，超出留排队，不一次展开全历史。当前源要求优先，但每slice有历史G时至少保留2页预算给最早G；其余历史子范围稳定轮转，避免永远饥饿 |
| 普通周期／手动 | 正常30秒一次调度机会；手动、重连、原请求未知与差异只提高原范围优先级／合并，受同预算。两轮至少1秒间隔，未决不忙等；实时流只交事实不每事件触发全扫描 |
| 重叠与近期补读 | 周期最近120秒与上次边界重叠合并，原中间G另外保留；120秒是发现迟到的工程补读范围，**不是官方最大延迟或可删除更早G的证明** |
| 限流与普通失败 | 私有轮最多消耗当时官方已知剩余IP权重预算的20%，还受12次限制；来源预算未知时暂停新增私有扫描，先取合法公开限额依据。临时页失败本轮最多再试1次；跨轮notBefore按1/2/4/8/16/32/60秒退避封顶，持久失败计数，不换workId归零 |
| 429／418 | 立即限制对应源，取Retry-After／明确封禁截止与本地退避较晚者；无可信解除时刻保持未知等待，需新的可信来源或本人在来源处核实再有限探测，不猜1秒后解禁；不得换Key／环境／IP规避 |
| 比较重取 | 同slice最多2次一致输入重取／发布尝试，计入30秒及读取预算；仍变动则STALE_INPUT／BOUNDARY_UNPROVEN，下一合法触发继续 |
| DB／身份／认证失败 | DB不可用停新外读，待存储恢复且原COMMIT核定；认证／身份冲突停相应私有工作，只有准确凭据／环境／身份的可证修订才恢复验证；单纯刷新或新workId无效 |

**共享来源门：**infra按实际sourceKey（交易所／环境／出口IP及适用限额种类）维护唯一内存预算与限制投影，所有相关公开／私有请求发送前原子扣量（真实写只在原H技术检查中扣量），未知响应不退款；冷启动沿P1对全部适用窗口置零并等待完整窗口，不因换Key或Account work刷新。Market仍拥有原source_control/source_restriction，Account只保存本模块确证限制的必要恢复依据；二者经各自owner加载／发布不可变限制投影到infra，无互相仓储或Java业务依赖。生效限制取所有适用项的合取（有限notBefore取较晚值、未知等待单列）；同一限制重复不加额度，解除只能按owner的原restriction/revision及可靠证据，不能清别的owner或更晚限制。启动所有已配置owner投影（含无活动凭据的Account历史限制）加载完成前不开源；读取控制失败则对应源关闭。收到429/418立即在内存收紧，再各owner独立保存，不能等REAL门才停网络；发布真实动作依据失效沿P2-02门内短发布，不持sourceKey锁等门。最终H按Security既有门内REAL→limiter极短技术锁核即时限制及预算，没有第二Permit；出站IP不明按同源环境保守合并，域名别名／Key不能拆池。Account不新建第二限流决策器，infra只是合并既有约束；接收响应未持久即断电仍保留P1所述不可消除证据窗口，不伪称恢复原Retry-After。

有限工作完成、slice耗尽与业务核清分开。`SLICE_ENDED`保存未处理R、G、待交、预算及下一允许时刻；进程重启从这些记录继续，未知源等待保守恢复。长期历史不可得允许长期未决，不能无限递归承诺“最终一定自动核清”。已存事实归并／经济应用不消耗外部请求预算，仍各有本地有界批次及DB依赖，不能因一页失败阻断全账户可靠事实处理。

<a id="comparison"></a>
## 6. 可比较输入、保存及最终消费

### 6.1 Account自有ComparisonInput

Trading协调**同一个只读REPEATABLE READ本地事务**取得自己和Portfolio公开快照；输入存完整固定值或不可变正式引用，不把事务结束后的PostgreSQL snapshot编号当可重开的快照。Account只接自己的DTO：

- 身份：bindingId/account/env/scope、准确资产／订单／份额范围、inputRevision/hash及目的动作范围。
- 外部：observationRefs、coverageRefs/revisions、G、原始余额／占用、`ExternalBoundaryProof`、Account evidence／restriction／credential／identity revisions。
- Trading：executionFactRevision、订单／fill／fee来源版本、原请求状态、observation接纳manifest、待交Portfolio集合及所需经济前序；不能只给最新成交时间。
- Portfolio：economicRevision、resourceRevision、原applicationId/appliedRevision/resultHash、knownMask/finalMask、已应用资产分量、pendingClassification、未决费负担、受管资产及资金／占用映射；既有gross不能当net。
- 关联：每个外部locked对应原订单及本地reservation，已证非受管责任及未分配资产，各应用对源事实的准确引用，固定本地一致视图内容hash。

### 6.2 外部边界证明

`ExternalBoundaryProof={proofKind,anchorObservation,anchorAssets/sourceCut,coveredEventRefs,coverageRevision,bridgeAssetVector,lockingTransitions,targetBoundary,sourceCompletenessEvidence,limitations}`。`NATIVE_ASSET_OBSERVATION`只证明同一响应声明的free/locked资产向量及该观察点总覆盖子项；资产省略不当0，记录omitZeroBalances及实际返回集合，仅在能力证明省略等于0时转换。原生同响应不免除它与本地已应用／未决集合、必要占用的包含关系证明；若差异取决于另一观察的cut，就须确切桥接或重取，不能凭本地RR＋金额相等绕过。不能因同响应而把另取的openOrders／myTrades也说成同一cut。历史订单／成交子范围可用准确订单ID、成交全集和实际费用证据核清，资产当前准入另需要余额／占用的边界证据。

可接受的模式是：**原生同范围事实NATIVE_ASSET_OBSERVATION**，或**可靠锚＋完整有限事件桥接BOUNDED_EVENT_BRIDGE**。例如BTC总量0.01的原生观察可证，但locked0.006对应订单O5未证时，只能保存总量子项，不能放行新卖可用量。桥接须有覆盖到指定边界的来源证明、可判定的先后／包含关系、每事件真实资产变化和冻结迁移、对应Trading事实与Portfolio已应用receipt。Account只加总实际资产向量并验证映射，不重算成本／盈亏。若事件与锚相同时间而顺序不明，应证明两种顺序结果相同或缩小范围，否则未决。新成交／费用／转账在读取间到达，重取相关资产／订单或以上述证据桥到同一边界。

Binance异步REST和私有流公开字段未提供统一全账户连续序号及固定最大落库延迟；`account.updateTime`、事件E/u/T、myTrades最大ID、无新推送、两次余额相同或本地revision不变都不能独立证明完整桥接。[官方数据来源说明](https://developers.binance.com/en/docs/binance-spot-api-docs/rest-api/general-api-information)、[用户流](https://github.com/binance/binance-spot-api-docs/blob/master/user-data-stream.md)。adapter须把实际可证的原生范围、历史完备条件与不支持的证明明确输出；无法证明转账等影响受管资产的来源全集则`EXTERNAL_BOUNDARY_UNPROVEN`，保留相应范围，不能用等待固定秒数或本人点击取代。该限制可能阻止受影响动作；文档不承诺仅靠现有公开字段即可在所有实盘场景核清，N4需实际验证，不偷偷降低标准。

新接入的准确当前余额可作为“尚未分配”的原生资产基线，与可证活动占用、无既有受管历史的事实一起核当前入资范围，不要求追溯无关资产全生涯；这不允许灾后已有范围用余额再初始化。已有原订单可以先核其事实子范围，未清费用资产不污染已证无关范围，避免把“没有全账户序号”扩大为全账户永不读存。

### 6.3 状态判据与竞态

| 业务状态 | 必须满足及保存的内容 |
| --- | --- |
| UNRESOLVED | 尚无可独立成立子范围，或目标范围身份／覆盖／归属／边界／费用／前序／应用结果任一必要依赖缺证；保存差异、依赖及受限动作 |
| PARTIALLY_RECONCILED | 至少一个明确子范围满足以下全部条件，其他子范围尚未；每个子范围分别有结果与依赖，不能给父范围发通用许可 |
| RECONCILED | 准确scope所有必要来源实际存齐，外部比较边界可证，归属／经济前序及实际费用满足该范围，相关待交均已接纳且原应用结果与源版匹配，受管总覆盖／占用／非受管解释无未决差异；保存比较值、引用、依赖元组与结果revision |

数值相等只是必要检查之一。核清历史原订单可在余额当前陈旧时成立，但不提供当前新买／新卖许可；业务范围中费尚未知不能借“已知分量核清”宣称整笔核清。

发布分三步：锁外取得外部事实和RR输入→Account纯比较→Trading预收齐完整锁集合，在既定REAL_WRITE_INTERLOCK及operation→必要Strategy scope/catalog→Account→Trading→Portfolio顺序进入本地短事务；**持Account锁后才取得T/P锁**，新READ COMMITTED重验全部heads及manifest，匹配才调用Account `publishComparison`保存结论与依赖。Account只复用已持锁句柄，不能从Portfolio反向新取Account锁。不匹配记录旧依据为历史候选／返回`STALE_INPUT`，不发布当前RECONCILED，最多按§5重取。任何覆盖、观察冲突、身份、权限、禁写、经济／资源或相关事实变更使适用性失效，历史结论不删除。

Trading最终H再次以Account公开`verifyApplicable`核其自有依据，自己核Trading及Portfolio当前修订和本次准确动作条件。按动作区分所需资产／订单证据，撤单不凭新买预算／行情核，但仍需准确账户／目标／许可且不处于隔离或灾后禁写。当前余额／占用观察最大年龄工程初值5秒，账户权限常规再验60秒，实际费率／过滤器最长5分钟且已知变化立即失效；均IMPLEMENTATION_UNVERIFIED；年龄保守从真实acquisition的requestStart按本进程单调时钟计至检查点，保存requestStart/responseEnd及墙钟对应，业务updateTime/u、接收旧消息、缓存读取或内容去重均不续命。重启无法证明年龄的实时准入依据须重取；年龄达标不替代完整性证明，价格仍按P1独立3秒规则。

**本笔预占自失效防护：**T-ACCEPT增加reservation、T-CLAIM写claim不代表外部资产改变，却会推进资源／请求修订。不得忽略这些修订，也不强制每次重取网络使合法请求永远无法H。Trading可在原门及完整锁序内把准确原request/reservation的纯本地变化交给Account重算本次适用结果，记录旧→新输入、ownReservationIncluded及不改变外部资产的证明，产生新结果revision。不能沿用旧token；其他成交、费用、未知占用、真实余额或非本笔资源变化必须重新核相关依赖。Account不凭claim创造发送许可，唯一Permit仍属N1。

<a id="pending"></a>
## 7. N2-C：毛额、已知分量与最终净现金

逐资产`AssetComparisonItem`明确：externalFree/locked/total及边界、grossObserved、knownAppliedComponents、unknownFeeLiabilityRefs、pendingClassification、knownMask/finalMask、netAssetFinal、Portfolio给出的principal/profit/distributable、affectedResourceRefs；`ApplicationLink`带原fillRoot、sourceRevision/hash、applicationId、appliedRevision/resultHash、pendingDeliveryRef。Account不把单一cash数值充当所有状态，不自行计算本金盈利。knownCash非空不等于final；已知费项后仍缺另一费项时netAssetFinal仍false。费用资产未识别保留UNKNOWN_FEE_ASSET及保守影响集，不能假定只影响USDT或静默删掉负担。

| 固定原应用A，成本1000 | Account看到的事实与允许结果 |
| --- | --- |
| 毛回款1100，费未知 | 已知毛资产分量+1100，pending1100，最终净额未证，可分配增量0；外部1090的差10只能是待解释，不能猜成fee10；外部恰1100也不能解除费用／分类／预占保护 |
| 真实USDT费10到达 | Trading原fee修订→Portfolio原A结果净1090、本金1000／盈利90／损益90、pending0；Account须核来源、应用及ACK全链后才更新该范围，不因余额相等越过原应用 |
| A已提交，回执丢失 | 资产可已是1090；未证receipt前仍未决。查询A准确sourceRevision/resultHash补回原回执；再次交付经济delta0，不能重加1090 |
| 有证更正费5 | 原A只应用现金／盈利／损益各+5，本金差0，净1095；旧核清token失效，旧r1/r2回执不得覆盖r3 |
| 第三资产费0.01BNB，历史价值缺失 | 实际向量USDT+1100、BNB−0.01可分别保存；USDT相等不清BNB／分类依赖。历史价值3有证后按Portfolio原规则分类，也绝不造USDT−3或把余额要求改1097；未证资产来源／成本仍不借款、不认领、不复投 |

留存盈利仍参加外部总覆盖，不能作为新买本金。未知费用、待分类毛额、已知真实现金分量及其占用均从Portfolio公开快照分别取得；只读Account页面不得修改其可分配量。迟到费用与成本更正按已验收Portfolio目标减已应用算法和原经济顺序执行，不重新裁决该算法。

<a id="attribution"></a>
## 8. 外部活动、归属与差异

| 情形 | 核验与同一链处理 |
| --- | --- |
| 接入前资产／外部USDT转入 | 外部观察和未分配来源，可靠证明后本人可走Portfolio授权；不当盈利、不自动增组／本金，不把退出盈利重标外部新钱绕复投 |
| 外部转出／非QSP冻结 | 先核实际资产／订单／服务及受管影响，短缺限制相关动作；不自动减本地账、不擅自撤外部单 |
| 可证无关 | 保存来源和不影响受管资产的证明，只排除准确无关范围，不能因标签“外部”忽略同资产占用 |
| 唯一QSP漏记／已证受管人工成交 | 外部复合订单／fill、原请求或可靠份额／成本映射齐全，交Trading唯一事实入口再交Portfolio原应用；无须每笔额外审批，不制造原自动授权 |
| 需要本人归属证据 | 差异详情展示原事实、候选目标、数量／成本／费用／已有占用；本人提供可核来源，系统验证守恒及唯一映射后生成预览，确认绑定事实revision＋目标revision＋影响hash，变化409重新预览 |
| 疑似孤儿／来源仍不足 | QSP前缀只是线索；保留未知原请求／资产责任及查询来源，不能创建逻辑买入、填成本、清未知或凑余额 |
| 持续混用受管资源 | 停新增自动买入，展示冲突及证据；停止外部混用、核清并由本人按原运行恢复确认后接续。独立可信退出／撤单仍依当前限制核，已生效隔离不开放例外 |

本人确认的是有证事实的具体归属，不是“接受所有差异”。确认后仍沿页／观察交付、Trading事实与Portfolio应用，再产生新核清结果；确认操作成功只表示归属依据已保存，不保证经济应用、当前核清或恢复运行成功。不新增repair、逐成交审批或事故系统。

<a id="controls"></a>
## 9. 限制、停止与灾后恢复

限制集合按准确原因／范围合取，轻标签不能覆盖重保护。与[账户合同](../contracts/ACCOUNT-RECONCILIATION.md)及[Trading](TRADING.md#orders)一致：

| 当前情况 | 写动作与允许接续 |
| --- | --- |
| 网络断连／流重连 | 失效相关当前来源并补有限G；仅凭重连不核清、不解除用户停止。可独立证明的动作按原条件检查，网络未知不重发原请求 |
| READ失效／TRADE不足／canTrade=false | 分别禁止依赖读取／真实交易的动作；公开行情及本地历史可看，合法可得的只读事实可接收；不能用测试订单验权限 |
| 身份／环境不明 | 对应账户发撤单均拒绝；新Key或人工操作不能猜目标。保留旧身份下所有责任 |
| 局部资产／订单／份额缺口 | 只限制有证相关动作；无关独立资源仍逐项检查。BTC总覆盖不足且影响不能缩清时，不能随意指定无关份额，不自动升级新的全账户隔离 |
| 本人主动停止 | 不发新自动动作；原事实、经济应用继续。零成交自动单按准确ONLY_NEW路径处理，部分成交保留；不得把停止改成清仓／无条件撤 |
| 已生效账户隔离／禁全部写入／灾后只读 | 真实发单0、撤单0，包含人工／紧急操作；读取、归并、已证经济应用可继续。解除需各原保护条件与本人确认，核清改善不自动解除 |
| 凭据停用／删除 | 允许本人立即撤销本地新使用资格，即使有未完单；显示仍可能存在外部单／已H责任和无法查询。换可信同账户Key后核旧原身份，不重发 |
| 普通重启 | 保留原资金、份额、计数、H、订单／预占／claim／限制；恢复原页和待交，可信检查及原本人运行要求前不恢复实盘，不补停机判断 |
| 旧备份灾后 | 首先可靠标灾后只读；旧ACTIVE凭据或余额不恢复旧权限。恢复来源清单、原授权／request／成本／H缺口逐项记录；有证漏记同链补齐，无法补齐长期未决；本人恢复不能覆盖缺证或把交易所回滚 |

Account禁写／身份／凭据生效参与N1门，生效前已H的准确原请求不能撤回，之后不得新获H；详见[Security](../architecture/SECURITY.md#interlock)。隔离不抹去已H责任，“禁写后无新H”不虚报“所有历史网络写都已收回”。

<a id="interfaces"></a>
## 10. 自有公开服务与错误

所有方法带稳定account/env、原operation或原观察身份；首次接入及独立账户核对无需先有运行，scope可缺省，涉及受管运行／动作才必须带准确scope；另带expectedRevision及必要来源；读取返回asOf、适用性和原因，不能靠GET触发核对。调用者不能提交前端伪造T/P事实。

| Account公开服务／DTO | 输入与可靠输出 |
| --- | --- |
| accountBinding／identityEvidence | bindingId或准确候选账户；返回身份、凭据引用状态、验证证据及修订，不返回秘密 |
| currentAccountCapabilities／credentialReferenceStatus | 目的动作／环境；分项READ、TRADE、canTrade、filter/fee/STP/ONLY_NEW来源及待验状态，非布尔READY |
| observationQuery／coverageQuery | 原scope、sourceKind及有限范围／cursor；返回已存观察、C/G、订阅／页证据，不访问交易所 |
| requestBoundedReconciliation | 原operation、有限目标及expectedBindingRevision；同键同内容返回原work，重叠合并不重置预算；返回接受／等待及原结果引用，无交易所写入 |
| pendingObservationDeliveries／ackObservationAcceptance | Trading内部拉取原observationRef，ACK必须带Trading原receipt/hash；Account只持有自有记录，无反向调用 |
| acceptComparisonInput／publishComparison／verifyApplicable | 前者仅可信Trading适配的固定DTO，后者按§6完整锁与当前heads发布／核用；返回结果revision、依赖hash、作用范围和失效理由，不签发真实Permit |
| reconciliationResult／unresolvedReasons | 原reconciliationId及revision；历史与当前适用性分开，STORED和RECONCILED分开 |
| attributableExternalActivity／confirmAttribution | 原activity及准确份额证据、预览hash、当前修订；保存可靠归属结果，交原事实链；异内容／陈旧前提拒绝 |
| credentialActivate／bindingDeactivate／archive／detach | 凭据来源与binding/control预期修订；按Security及§2合法生效，未知沿原operation查，不删除历史 |

错误包括`IDENTITY_UNPROVEN/CONFLICT`、`ENVIRONMENT_MISMATCH`、`CREDENTIAL_UNAVAILABLE`、`CAPABILITY_UNPROVEN`、`SOURCE_WAIT`、`SOURCE_HISTORY_GAP`、`COVERAGE_INCOMPLETE`、`EXTERNAL_BOUNDARY_UNPROVEN`、`ECONOMIC_PENDING`、`ATTRIBUTION_UNPROVEN`、`STALE_INPUT`、`REVISION_CONFLICT`、`COMMIT_UNKNOWN`及`WRITE_ISOLATED`。分别带受影响范围、原操作／证据引用及下一合法条件；不把HTTP成功包装成整个账户成功，不泄露签名／密钥／原敏感URL。 凭据不可用的非秘密reason细分MASTER_KEY_MISSING／MASTER_KEY_INVALID、CIPHERTEXT_INVALID／AUTHENTICATION_FAILED、FILE_PERMISSION_DENIED／UNSAFE_SECRET_PATH、SECRET_STORAGE_UNVERIFIED／SECRET_WRITE_UNKNOWN。失败只限制依赖的私有取用与动作，历史／可靠事实继续；自动解密不解除原保护，主密钥缺损不自动重建，恢复仅沿Security原凭据身份。

<a id="verification"></a>
## 11. 固定故障验收设计

以下均**未执行**。新增离线fixture固定scope `LIVE-A`、测试环境 `ENV-T`、UID `U1`、binding `B1`／revision1、凭据 `K1`／revision1；它们是离线fixture标识，不是真实账户。后续分纯比较、适配替身、真实PostgreSQL Testcontainers事务／锁／提交故障、浏览器交互及另行授权N4账户验证；H／FileLock及HTTP故障沿Trading N1-V，不用内存库证明PostgreSQL语义。

### 11.1 RD-08原顺序与逐事务故障

本例继续P2-01合同固定`BINANCE/fixture/account-A/BTCUSDT`、核对R8、页P1／P2／P3；通用B1/K1等只作该原身份的新增引用别名，不替换原环境／账户。保持READINESS的原F1/F2身份、经济顺序及份额归属可证，F1费用先缺，**原案例无金额，不捏造替换数值**。令完整有序fixture的每资产向量及本金／盈利／损益为`V*`，比较须逐字段精确相等、每fill唯一数1、每root目标差额累计等于其最终目标，而非用容差或一条总余额代替。

| 原顺序／注入位置 | 必须已存／接续与预期 |
| --- | --- |
| F2先推送 | 若由Account接收，先原子保存流观察＋待交；此处提交前后断电分别无半页／由待交恢复。Trading原直接接收路径则T-MERGE原fill F2＋原receipt＋待应用一次；缺必要前序者pending。来源流不宣称整窗覆盖 |
| R8重叠页P1得到F1/F2；T-PAGE提交前断电 | 原acquisition待取，C不前进、无半页待交；原键核查后再取。提交后丢回执则原锁新视图找到整页／C／pending，网络重取不是发现既有事实的前提 |
| 下一中间页P2失败，更后范围P3取得 | G保留中间原R／参数，后C独立STORED；连续prefix止于G；F1缺费仍可读存后续范围 |
| 页STORED但尚未交Trading即断电 | 重启由pendingDelivery发现F1/F2，无须同页网络；重复F2不产生第二事实。T-MERGE提交前失败无半事实，提交后Account ACK丢失查原observationRef补回执 |
| 重启重读→补回失败P2页 | 相同复合ID归并，原G仅在可靠完整页后消除；持久预算／等待不重置，旧后C不丢。重复或冲突内容新修订，不覆盖旧证据 |
| F1费用迟到 | 原fee修订与原application接续；T-ECON提交前故障无部分账；提交后ACK丢失原application/resultHash核回，重复delta0，费用／经济前序未证时核清仍未决 |
| 最后Account发布前／提交后故障 | 依赖变动不发布当前结果；结果COMMIT未知原reconciliation/operation锁新视图核。最终完整C且无相关未决后V=V*，每fill／root无重复，相关范围RECONCILED |

可以长期`STORED + UNRESOLVED`，不得以此重发原订单、堵全部后页或余额配平。各故障点分别做提交前、已提交响应丢失、旧事务仍持锁、重复接续四分支；禁止以单元mock COMMIT成功代替真实数据库断连测试。历史策略动作不要求与先知完整fixture相同，不重放旧判断。

### 11.2 RD-12及关联固定夹具

| 编号／输入与顺序 | 预期状态／数值／禁止结果及责任 |
| --- | --- |
| RD-12原Z/P | 原授权、持仓、计数、可信H已存；零成交自动Z及部分成交P有效。正常停止→Z查询NEW后部分成交→ONLY_NEW失败→重启。新自动动作0，P保留、Z不降级无条件撤，原计数／资金／H不重注；Trading＋Account＋Portfolio／Strategy生命周期集成 |
| RD-12灾后分支 | 从缺授权／来源旧备份恢复，原凭据ACTIVE仍只读；补有限C/G、真实事实可入账，本人点恢复但证据未全仍拒；全部禁写期间send=0/cancel=0，历史已H未知单仍可见；真实DB恢复＋出口替身 |
| RD-07原I未知 | 保留原request／reservation／claim，暂查无及openOrders空后返回原单和fill；恢复新增发送0，总发送按原已发送分支1，不换clientID，Account查原身份不释放未知；N1故障集成 |
| RD-09占用冲突 | 原0.01BTC全占用，人工预览0.008；撤中成交0.004→余量撤核→Account新输入。真实剩余0.006，旧0.008发单0，成交效果1次，撤核未知仍占用；真实DB竞争＋API／浏览器 |
| RD-11／N2-C | 按§7 A 1100→1090→1095，重复delta0；同时覆盖B净900→1010本金+100／盈利+10／损益+110／现金+110，C净1100成本1000→1050本金+50／盈利−50／现金0；Account旧token失效，不因总余额相等释放pending；Portfolio属性＋DB／比较 |
| 第三币费用 | §7 USDT+1100、BNB−0.01及价值缺失；只核USDT已知分量不代表整笔核清；有证历史价值3也不造USDT−3；纯比较＋应用回执故障 |
| 满桶／中间G | 固定同一最小时间桶1001个不同tradeId，limit1000；边界重叠／合法独立ID链收全1001，或明确SATURATED_BUCKET；绝不得1000条即STORED。重复末页最多耗尽8页／12请求／30秒，无无限循环；适配替身 |
| 外部非原子／本地竞态 | 余额锚与订单间插新fill／fee／外部转账；或RR输入后改变T/P头。无桥证据UNRESOLVED，最多2次重取；发布持锁前修订变则STALE_INPUT，H前变则拒；Account、Trading与Portfolio真DB并发 |
| locked去重／本笔桥接 | 原买预算1000本地预占1000，对应外部locked1000不得算2000负担；准确ownReservation桥生成新结果revision，未知外部locked不能套同笔。BTC成本1000不另需现金1000；纯比较＋H竞争 |
| 绑定／归属／范围 | K2同U1保持同资金历史，K3=U2禁止切换；外部未分配BTC不造成本；归属preview后原事实变409且无应用；BNB局部待核不伪造全账户隔离，已隔离send/cancel均0；接口／DB／浏览器 |
| 预算／源等待 | 手动连点、周期、断线合并同work；429等待持续跨重启／新ID，DB不可用外读0、身份错真实写0；恢复条件未满足不再探测；调度时钟替身＋持久恢复 |

<a id="handoff"></a>
## 12. 来源覆盖与后续验证

HBP两位编号与旧三位提取编号不是同一功能树；以下按原HBP能力准确映射，旧ACC-001～014采用Account r02的有效去向，不继承旧双Enable、永久全量快照或自动认领例外。

| HBP能力／必要旧来源 | 本稿落点与验收 |
| --- | --- |
| ACC-01 专用用途绑定、权限与凭据；旧001／004／013 | §2身份／非空账户基线、Security；IRR-004～005 |
| ACC-02 外部余额／委托／成交／资金事实的来源时效作用域；旧002／003／011 | §3观察、§6来源边界／有效性；RD-08 |
| ACC-03 唯一有界核对及读存／核清分离；旧005／007／008 | §4～6与RD-08 |
| ACC-04 不连续分页／补查／缺费未决／重复及安全继续读存；旧005／007／008 | §4～7，RD-08／12 |
| ACC-05 外部人工交易／资金差异，不按余额补账；旧006／010 | §8及§7，RD-08／11 |
| ACC-06 不可信范围动作限制、无关事实继续；旧003／006／009／012 | §3总覆盖、§6当前准入、§9限制；RD-08／12 |
| ACC-07 停用／解绑／历史解释／敏感保护、灾后只读；旧001／011／014 | §2／3／9、Security；RD-12 |
| ACC-08 换钥／停用同账户验证、失败保留可信来源；旧001／003／011 | §2／9、Security生命周期及SEC-02～06 |
| ACC-09 BTC／USDT／费资产、外单／人工成交归属；旧004／006／009／010 | §2／3／7／8，RD-08／09／12 |
| ACC-10 停用／归档／解绑及现金／尾量／未知责任；旧001／011／014 | §2／9、Security；停用／解绑重复及删除未知 |

旧ACC-001绑定、002快照、003连接／权限／新鲜度、004初始基线、005触发、006差异、007接续、008补漏、009总覆盖／可用、010外部／孤儿、011只读查询、012就绪事实、013启用预检、014灾后均已覆盖；012不变成全局READY，013检查通过不授权发单。

IRR-002对应原请求／预占／Account最终准入，IRR-003对应真实费用／原应用／N2-C，IRR-004对应身份权限、ONLY_NEW／STP与Security，IRR-005对应外部非原子、G、保存未知与灾后。PLAN-015／L15两类临时日志仍进程内200行／8MiB有界且重启清空，不把正式核对／费用证据投入淘汰；独立普通摘要原30天及无引用条件保持。PLAN-016／L16-03对比只读、L16-04订单摘要展示原订单／费用／核清，L16-01固定／浮动出场主定义不变。

本批完成N3实现级**设计**，N1-V进程／HTTP、N2-V数值／真实DB、N2-C比较／恢复、N3分页／边界证明均未实测；N4准确账户UID／权限／费用／BNB设置／过滤器／ONLY_NEW／STP／历史能力仍ACCOUNT_UNVERIFIED，须另行明确授权。来源不能满足时按上述范围保守失败；实际能力若与现行产品决定冲突，提交准确证据、影响及最小推荐给Human裁决，不改已验收上游正文。P2-EXIT另行启动，本稿及跨层新增部分留待独立审核。
