# Market / PRICE — 当前价格、执行报价与估值证据

> V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。

<a id="functions"></a>
## 功能目录

| 功能 | Java / 内部入口 |
| --- | --- |
| [MK-18 当前真实成交价](#mk-18) | MarketPriceApi.readPrice（CURRENT_TRADE / SIMULATION_REFERENCE） |
| [MK-19 执行买卖报价](#mk-19) | readPrice（EXECUTION_ASK / EXECUTION_BID） |
| [MK-20 公共BNB当前估值及预计费](#mk-20) | readPrice（PUBLIC_BNB_CURRENT / REAL_BNB_EXIT_FEE_CURRENT） |
| [MK-21 BNB历史费用及适用外部流估值](#mk-21) | preparePriceEvidence / readPrice（REAL_BNB_FEE_HISTORY / REAL_BNB_FLOW_HISTORY） |
| [MK-22 价格失效及可靠更正](#mk-22) | readHead / 内部 publishPriceQualityHead |

五项均为后端功能，不新增 HTTP。图表显示值由 [CHART](CHART.md#mk-01) 与 [SOURCE MK-07](SOURCE.md#mk-07) 负责；SOURCE 管需求、公开来源、共享预算及连接；INPUT 管时间归一、行情合法性、不可变内容、固定输入和必要质量保存。本文件统一定义价格用途、证据及有效性，不重建获取/缓存/订单/经济模块。

<a id="price-api"></a>
### 共用 Java 合同

```java
interface MarketPriceApi {
    PriceResult readPrice(PriceRequest request);
    PrepareView preparePriceEvidence(PriceEvidenceDemand demand);
    PriceHead readHead(PriceDependency dependency);
}
```

| 入口 | 实际调用及限制 |
| --- | --- |
| readPrice | Strategy/Trading/Portfolio 等合法owner查询已有固定价格依据，按本次用途、目标、时间和质量核验；只读不创建需求、不联网、不恢复写。可返回独立可信证据或明确缺证。 |
| preparePriceEvidence | 实际owner明确准备所需的公开价格依据；复用 SOURCE 的实际 demand/work/requestId、原范围/修订、共享源预算和有限获取。不是业务许可、不是读失败后的隐式无限重试。 |
| readHead | 读取实际适用的已发布不可变 price/qualityRevision 头；供原owner重核当前依赖，含已准备的精确时间有效性依据。最终共同短门内只读头并重新检查到期，不启动查询下载、扫描历史或经济重算。 |

<a id="price-dto"></a>
| 对象 | 字段 / 约束 |
| --- | --- |
| PriceRequest | symbol:Symbol（**证据品种**）, purpose:PricePurpose, kind:TRADE/BEST_ASK/BEST_BID, target:TimeInterval, knownThrough:TimeUs, policyRevision:Revision, demandId?, ownerContext:ConsumerContext（见SOURCE）, factRef?（历史fee/flow必有）, cutoff:LiveCutoff?（LIVE初次可空、复用同轮须完整）, fixedEvidence?（有证 HistoryInput 或原实际 PriceEvidence；由实际owner提供，核准确用途、原固定内容、目标及质量）。 |
| PriceEvidenceDemand | demandId:Id, requestId:Id, symbol, purpose:PricePurpose, kind, ownerContext:ConsumerContext, factRef?（历史必有）, target:TimeInterval, sourcePolicy, policyRevision, range?, resourceBudget；历史按MK-21推导范围，当前仅实际必要流或明确有限准备。普通复用实际允许的已证工作；原事实补证不要求先造运行或数据集。 |
| PriceResult | availability:InputAvailability, evidence:PriceEvidence?, priceHead:PriceHead?, dependency:PriceDependency?（依赖当前头的正式可用值必有；纯固定历史依据沿原固定内容/质量合同）, cutoff:LiveCutoff?（LIVE实际截取，与evidence.cutoff一致）, diagnosticValue?:Decimal；复用 [INPUT](INPUT.md#availability) 状态。缺价≠0；诊断旧值不能用于执行；可能有价而业务先后不明，见MK-21。 |
| PriceEvidence | evidenceId, symbol, unit, purpose, kind, price:Decimal, source/capability/policyRevision, sourceIdentity, sourceValue, eventInterval:{earliest,latest,precision}, ownerContext, factRef?, target:TimeInterval, orderProof, coverageProof, receivedAt?, acceptedAt?, epochSeq?, cutoff?, ageUpperUs?, validUntil?（可证时）, valueStatus, reason?, sourceRevision?；实际值/证据不可变。 |
| PriceDependency | symbol（证据品种）, purpose, kind, policyRevision, ownerContext:ConsumerContext, evidenceId, factRef?, target:TimeInterval, affectedRange（实际最近性/尾部及其他必要覆盖）, priceRevision, qualityRevision；绑定本次实际证据及其头，历史不得只查symbol最新价。 |
| PriceHead | symbol, purpose, kind, policyRevision, priceRevision, qualityRevision, currentEvidenceRef?（适用原头的实际内容/可靠引用）, availability:InputAvailability, applicableTimePolicy（足以精确复核年龄/有效期的实际原时点、区间/时钟及版本依据）, actualCutoff?, affectedRange, reason?。与所查依赖身份一致；当前内容可共享，历史按原证据/目标及适用质量头，不能换当前价。 |

PricePurpose：CURRENT_TRADE、EXECUTION_ASK、EXECUTION_BID、SIMULATION_REFERENCE、PUBLIC_BNB_CURRENT、REAL_BNB_EXIT_FEE_CURRENT、REAL_BNB_FEE_HISTORY、REAL_BNB_FLOW_HISTORY 及实际其他估值用途（明确政策及原目标，不用任意字符串绕验证）。CURRENT_TRADE、SIMULATION_REFERENCE 与BNB四个用途均配TRADE；EXECUTION_ASK/BID 只配BEST_ASK/BEST_BID。错配直接拒绝，不自动降级到另一用途。历史原事实身份含原owner提供的准确资产/数量事实归属、原业务时点、来源及修订；Market 不从余额推断时点、不读取私表。target 必须是该用途实际估值/观察/原事实目标，不允许调用者以伪造旧时点规避当前价到期。LIVE 无可证真实截取不得声称已知；HISTORY 补证必须在实际本次证据获取/核验截止内使用合法内容。

统一 [SOURCE 需求身份](SOURCE.md#demand-contract)：PriceRequest/PriceEvidenceDemand/PriceDependency 的 symbol 是实际证据品种，ownerContext=ConsumerContext 含消费scope及固定 consumerSymbol；有 demandId 时须核准确 DemandKey 的原消费者/用途/证据品种。公共BNB/其他必要估值是原明确用途例外，不能借此跨币种策略/订单/资金；独立公共估值或原事实补证不造运行。无已有需求时只读已有合法证据，仍核原实际用途及事实归属，不建立新需求。

LIVE 截取复用 [INPUT LiveCutoff](INPUT.md#input-api)：首次合法 readPrice 或 freeze 固定并返回一个实际截取；同轮后续读取须核同一完整边界及该时点实际内容/质量修订，不能拿后来当前头当当时头。源事件、实际接收/核验发布、内容截止独立，后到同时间数据不带回旧观察。HISTORY 区别原目标发生时刻与后来获取/核验证据时刻，允许合法补证历史价值，不冒称当时已知。固定历史模拟输入沿 INPUT 的 HistoryInput 或由owner交付的准确原固定细根及证明，不反向访问Backtest文件/私表、不虚造真实接收序。

preparePriceEvidence 以原 demandId 明确登记/复用对应 TRADE/QUOTE 需求（准确 use、ownerContext、目标/事实及政策），再由 [SOURCE 工作合同](SOURCE.md#work-contract) 准备，返回同一 PrepareView（Java含准确 demand:DemandKey）。同原键固定原目标，异内容拒；取消/重试/释放沿原工作入口。readPrice 按原 demandId/ownerContext/目标读取本次已固定且仍可证的候选，或复核调用方交付的原实际证据；不能用别的准备结果充原目标。已返回实际不可变 PriceEvidence 可由原owner独立可靠保存；release(demand) 封新工作并释放不再需的临时价格依据，不删除消费者实际保存值。明确历史重试仍固定原事实、目标、政策和实际所需证明范围，不修改原工作参数；若某个价格目标需要同时间桶或邻近后继证明，实际半开请求/页链须保存其准确包含边界，不将一般 K 线网格当成交分页规则。COMPLETE 仅说明本次准备所需证据范围达到条件（可有完整覆盖而没有合法成交价），不表示估值、交易或经济应用成功；读时仍核目标和最新适用性。

<a id="time-proof"></a>
### 时间、精度与共同有效性

| 项目 | 规则 |
| --- | --- |
| 表示 | 沿[共同数据语义][data]与 [INPUT](INPUT.md#mk-13)，UTC Unix微秒、无损十进制、原单位/精度及有证可能区间。JSON Decimal/TimeUs/IntegerText 字符串；Java BigDecimal/精确整数，不用显示舍入、tick/step、double 替代原值。 |
| 可能区间 | eventInterval 与 target 保实际最早/最晚可能时点及精度；毫秒字段只有有证截断/舍入语义时可确定可能区间，补三个0不增加精度或跨源顺序。源事件时间缺失不拿receivedAt补。 |
| 非未来 | 根据原时间区间及有证顺序判断相对目标在先或合法同刻；时间重叠时不得直接选最大ID/收到顺序。当前及普通唯一定值路径必须证明非未来；历史同时间不确定采用 MK-21 全部可行顺序判定。 |
| 最坏年龄 | ageUpperUs = target.latest − eventInterval.earliest + 适用可靠时钟不确定度（若已计入区间不得重复加）。先证明非未来及边界；不截负值为0，不能可靠比较时TIME_UNPROVEN/CLOCK_UNCERTAIN。 |
| 独立状态 | 连接健康、流新鲜度、范围/尾部完整、内容质量、真实成交年龄、报价有效性、原用途及执行资格分别核。AVAILABLE 只证明准确行情用途，不授交易许可。 |

实际政策（继承原版本、全部尚待工程证据）：

| 对象 / policy | 拒绝边界 |
| --- | --- |
| public-kline-r01 | 实时1s连续3s无合法更新、15m连续6s无合法更新，达到即STALE；这是流质量政策，不是价格年龄或 Candidate TTL。SOURCE 按原流证据维护，不为Backtest套墙钟。 |
| current-price-r01 | 基础资产当前真实成交年龄上界严格小于3s，且所需尾部连续、实际可知、质量合法；达到3s STALE_PRICE。 |
| bnb-price-r01（当前） | 公共BNB当前储备/预计卖费，年龄上界严格小于5s，适用源尾部/响应边界合法。 |
| bnb-price-r01（历史fee/flow） | 原目标前或同刻合法最近成交，最坏年龄≤60s；必须证明完整覆盖及同时间条件。 |
| 执行盘口 / 其他资产估值 | 独立实际用途、能力及适用有效性政策；原文没有已证通用盘口年龄阈值或任意其他资产统一政策。不能复用成交3s或BNB5/60s冒充。未证必要时效/能力时限制实际依赖（D 类待验）。 |

这些数值不是 Binance 活跃度保证或用户可调策略阈值；政策实测不满足时保持受限。变更需独立版本、影响说明及适用回归证据，改变实质规则按 A/B 重新确认。不将当前价阈值套历史；已证历史根不因距离今日很远而陈旧。

共用错误/状态使用 [SYSTEM HTTP][http]、[INPUT](INPUT.md#availability) 的 Reason/Gap；以下 code 为逻辑候选，不要求增加HTTP。SOURCE_UNVERIFIED、TIME_UNPROVEN、CLOCK_UNCERTAIN、GAP、COVERAGE_UNPROVEN、CONFLICT、INVALID_FIELD、CURRENT_PRICE_UNPROVEN、STALE_PRICE、CONTENT_GONE、ORDER_UNPROVEN、SATURATED_BUCKET、NO_TRADE_IN_WINDOW、HISTORICAL_PRICE_TOO_OLD 等对应真实限制，不能一律报无成交/零费用。所有用例 `NOT_EXECUTED`。

---

<a id="mk-18"></a>
## MK-18 当前真实成交价

**readPrice(purpose=CURRENT_TRADE, kind=TRADE)** — 基础资产实际当前估值、正式止盈/止损观察及人工低价提醒的真实成交依据。SIMULATION_REFERENCE 使用原共同模拟条件允许的此前已知细根，见下。

### 输入 / 处理

1. 核准确symbol、用途、需求、原时间/精度、当前截取及 policyRevision；读取已有实际发布成交头/有证1s输入，缺证可由owner另走明确 preparePriceEvidence，查询本身不取数。
2. 从已证明顺序及完整尾部中的真实成交取得最近合法值；来源有可信逐笔成交，或有成交的合法已知完整1s close（保实际末笔可能区间）。后续有证真实成交可作新依据；不能仅凭15m旧close、形成根close、bookTicker或未证次序推断末笔成交。
3. 若使用完整1s，事件区间为该秒内实际可能发生范围，末笔不必发生在闭时；最坏年龄按该秒openAt及实际不确定度计算。Kline eventAt/closedTime/receivedAt不作精确末笔时间。实时还核适用1s流及尾部至本次实际截取的连续性。零成交沿 [INPUT](INPUT.md#zero-trade)：完成、四量额/笔数及实际来源语义证明零成交即可保已证覆盖，不要求承接价关系；关系缺证只限制价格，不能制造新真实成交。缺行不是零成交。
4. 按 current-price-r01 先核非未来、实际可知和来源质量，再核年龄上界<3000000μs。无足够细成交证据 CURRENT_PRICE_UNPROVEN，达到边界 STALE_PRICE。低流动性交易对不放宽时效；合法历史信号/独立已证字段仍可用。
5. 返回 PriceEvidence、实际当前头、证据年龄及原因。重复成交/heartbeat、读缓存、重连或页面刷新不刷新真实成交时点；无新消息亦会自然过期。最终执行/经济使用时由原owner按 MK-22 重核适用头和到期，不把原观察价当发送资格。

```text
readCurrentTrade(request, actualFixedEvidence):
    require exact symbol/purpose and verified source policy
    require actual knowledge cutoff and nonfuture proof
    require proved latest real trade and required tail coverage
    if only carried close / insufficient fine input: CURRENT_PRICE_UNPROVEN
    if clock/precision cannot be proved: CLOCK_UNCERTAIN or TIME_UNPROVEN
    ageUpper = upperAge(request.target, actual trade interval)
    if ageUpper >= 3000000us: STALE_PRICE
    return immutable actual evidence + applicable head
```

图表 [PriceDisplay](SOURCE.md#price-display) 是展示投影，不是正式 PriceEvidence。Strategy 的正式评估默认15秒可配置，不随此接口、逐秒消息或图表更新新增正式轮。R05 用合法当前真实成交 R 判断止损，不能用high/low/后补历史补触发；H/止损的推进、冻结及保留由 Strategy 负责。

### SIMULATION_REFERENCE

Backtest 和 Shadow 建单使用此前合法已知、适用且未失效的已完成1s细根实际close；有新成交证据和适用覆盖才可用，承接旧价不造执行价。Backtest按固定数据集、历史可知钟及合法起点截取；没有历史真实接收证据标 HISTORICAL_AVAILABLE_AT_CLOSE，不用机器墙钟判断流断连。Shadow另核实际接收/核验/处理栅栏和控制，断线/重启不补旧观察。参考适用性沿原共同模拟合同，不读目标秒/未来终值反推限价，不要求真实ask/bid，不读真实费率、凭据或公共/虚拟BNB。实际 IOC/GTC 目标秒、成交判定、原限价及先后由 Trading/P04 主定义（[Trading/SIMULATION simulation-reference](../trading/SIMULATION.md#simulation-reference)、[Trading/SIMULATION simulation-common-order](../trading/SIMULATION.md#simulation-common-order)），不是本价格接口的授权结果。

**数据：** 普通必要当前成交、原不可变引用和质量头为有界临时内容，复用 INPUT/SOURCE；不建逐笔行情永久表。使用者按实际正式留存保存价格值、来源、时间/覆盖、修订及实际用途；普通读取不写经济或成交。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-18-T01 · V-02/20 / X-26 | 当前成交年龄上界2999/3000ms；1s流3s、15m流6s无合法更新；低流动性 | 2999满足年龄仍核尾部，3000拒；流陈旧独立；不以市场低流动放宽。 |
| MK-18-T02 · V-02/04/20 | 有成交完整1s、连续有证零成交秒、缺秒/冲突、只有15m终值、重复/心跳 | 保原末笔可能区间，承接不刷新成交年龄；尾部缺证拒当前；独立历史可用，不造精确末笔或新交易。 |
| MK-18-T03 · V-02/20 / X-26 | 源时钟/精度未知、未来成交、截取后核验的旧源事件、重启时钟 | 非未来/真实可知及年龄均须证明，不补精度、不截负值、不续用旧时钟锚。 |
| MK-18-T04 · V-12/13 / X-07/10 | 固定历史此前1s、未结束目标秒；Shadow早收晚核/晚到及断线 | 仅此前合法实际参考，不前填或预读未来，不补旧成交/H；两模拟无真实报价/私有接口要求，不跳历史点。 |
| MK-18-T05 · V-18/19/20 | GET status/chart、readPrice失败、页面重连或已显示的旧价 | 只读新增外部获取0，状态和年龄独立，旧值仅诊断；不恢复业务许可。 |

---

<a id="mk-19"></a>
## MK-19 执行买卖报价

**readPrice(purpose=EXECUTION_ASK/BID, kind=BEST_ASK/BEST_BID)** — 为 Trading 及实际需要报价的 Strategy/Portfolio 提供有证真实最优卖/买报价（ask用于拟买参考，bid用于适用止盈保护）。不输出订单指令。

### 处理与异常

| 步骤 | 实现约束 |
| --- | --- |
| 来源及类型 | 真实Binance Spot公开最优报价能力，准确symbol/方向、原报价身份、字段、原时间/精度/更新范围及有证先后；价格必须正且无损，数量/盘口关系按已验证协议核实际合法性。不能用成交流、K线close或模拟参考代替。 |
| 可知及最新性 | 核实际接纳截取、非未来、当前头、适用报价流/响应覆盖、无未解缺口/冲突，以及原独立报价有效性政策。真实源可能只提供更新身份或时间精度不足，需证明适用能力；不能猜测精确报价时间。 |
| 有效性 | 当前必要报价的独立时效/接缝规则须在工程实施前按实际能力定版并版本化，未证返回SOURCE_UNVERIFIED或准确报价缺证。保原必须有效ask/bid要求，不自造秒数、不使用current-price-r01或bnb-price-r01替代报价规则。最终门内复核适用修订及可证有效期。 |
| 缺失/不适用 | 返回实际 UNKNOWN/NOT_APPLICABLE 与原因；已有成交价可独立用于合法观察，不能以有成交价替代缺失盘口；反之有盘口也不证明当前真实成交。readPrice 不联网，实际需要时另走 SOURCE 准备。 |

报价仅保有证实际值和源/时间/质量/修订；下列规则是调用方使用边界，不在 Market 复制订单定价或资金算法：

| 实际用途 | 已确认使用 |
| --- | --- |
| REAL AUTO_BUY | 合法 best ask 为拟买上界/参考；Trading 按原固定B、向下tick/step、filters、费用/资金/容量及机会复核，不自动追价、缩B或用旧close。Strategy 最小价格间隔/附近数量亦用原合法拟买参考。 |
| REAL 自动止盈 | Trading 按原完整经济、合法全量q、T或F保护及有证最低保护价，与有效bid取较高者并按原tick规则最终复核；Market不求P、不解保护价。 |
| R05 固定止损 | 使用正式轮合法成交R触发，按原预定S发LIMIT GTC；不是止盈的 max(保护价,bid)。即使当前报价变化，也不自动改S、补触发或降低实际支付/执行保护。 |
| 人工 LIMIT GTC 卖出 | 原低价提醒使用可信最新真实成交R；θ为本人配置的百分数（建议初值5%，未实测），L<R且100×(R−L)≥θ×R时提醒，等于阈值也提醒。仅该提醒参考缺证时，允许本次专门风险确认（TR-A05=B）；本项例外不放宽任何必需执行报价、filters、费用/支付、账户、禁写或预览修订，不保存永久忽略开关，不改本人限价，不适用于自动卖出。 |
| 原单撤核 | 人工单张取消/原确证安全撤核不要求新单报价或新Candidate；准确原身份、权限、客观禁写及原责任由Trading核，不由Market阻断独立原事实。 |

Trading 的原完整合同见[现行Trading合同](../trading/EXECUTION.md#functions)，R05/R09的变更范围按[已确认决议][r05]、[完整经济][r09]。原合法请求量价及保护不因普通行情更新自动撤改；具体定价、接纳、费用及安全撤核见[PF-26～32](../portfolio/ECONOMICS.md#pf-26)、[TR-05～09](../trading/EXECUTION.md#tr-05)、[TR-11～13](../trading/EXECUTION.md#tr-11)。这里不将“价有效”写成“订单可发”。

**数据：** 仅有界实际报价头、必要原质量证据和正式owner留存；不建订单簿历史、完整市场深度仓库、报价永久任务或新HTTP。不为图表单独开启无关盘口。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-19-T01 · V-02/05/20 / X-26 | 准确ask/bid、错symbol/方向、非法或缺失字段、仅K线/真实成交可用 | 仅独立报价能力、实际时序及用途齐全才可用，不拿close代必须报价、不跨币种。 |
| MK-19-T02 · V-05/20 / X-03/26 | 报价时效/顺序/源能力未证，原头更新、自然过期，接纳与H竞争 | 失败/限制实际依赖；门内重核原政策/头及到期，不自动套成交3s；后发旧资格不越门。 |
| MK-19-T03 · V-03/05/10 | REAL拟买ask、自动止盈bid、固定S触发后价格反弹，模拟已知参考 | 适用方向分别使用，固定S不追价；不由Market选卖量/定价、复用模拟假设代REAL盘口或授许可。 |
| MK-19-T04 · V-05/09/20 | 人工R=100、θ=5、L=95.01/95/94.99；仅提醒R缺证与必需报价缺证；原单取消 | 前者不提醒、后两者提醒；仅提醒缺证可本次专门确认，其他保护缺证拒；取消独立核原责任，不因缺新单价一概禁。 |

---

<a id="mk-20"></a>
## MK-20 公共BNB当前估值及预计费

**readPrice(purpose=PUBLIC_BNB_CURRENT / REAL_BNB_EXIT_FEE_CURRENT, kind=TRADE)**

单公共BNB储备归账户，不参与各币种策略交易及运行NAV。一个兼容有证BNBUSDT当前成交来源及内容头可共享给公共首页、各活动REAL实际预计费需要，分别固定用途/目标/质量，不维护各币种独立BNB连接或估值仓库。

### 输入、处理与数据

| 项目 | 规则 |
| --- | --- |
| 实际目标 | 当前公共储备估值时刻，或本次实际预计BNB卖费估值目标及准确消费scope；证据symbol=BNBUSDT，unit=USDT/BNB。不能混同原历史fee/flow目标。 |
| 获取能力 | 仅有证Binance Spot真实成交（候选逐笔成交流/具可信响应边界的公开最近成交）。aggTrades 仅在其内部实际价格、原成交范围、时间及顺序不穿越目标边界可证时等价；缺能力 SOURCE_UNVERIFIED。 |
| 选择 | 共用时间/非未来/可知性核验；取本次截取前已接收、核验、发布且在有证实时前缀/响应边界内最新真实成交，必要尾部无未解接缝/冲突。 |
| 时效 | bnb-price-r01 当前 ageUpperUs<5000000。达到5秒失效；不使用基础资产3秒政策。heartbeat、重复、重连或显示不刷新真实成交时刻；重启重建可信时钟和当前证据。 |
| 输出 | PriceEvidence、实际头及有效性；公共首页显示实际当前价/估值依据和低余额提示所需状态，预计费调用取得本次固定实际证据。缺价不填0，不用15m/旧历史价冒充。 |

仅为实际需求登记必要TRADE来源并复用 [SOURCE](SOURCE.md#mk-10) 预算/连接，不建立BNBUSDT完整15m图表、30天策略缓存、自动交易或补BNB；其他非受管资产按实际必要公开估值能力，不能臆定所有资产使用BNB同一阈值。

**职责边界（R10-C01/C02、R09）：** Market只返回价格及证据，Account/Portfolio核实际公共储备、来源、归属、余额、真实费数量/资产与收费情景。公共BNB不进入任何独立运行NAV；当前公共储备价值由实际数量与有效当前价计算，当前估值不重估历史手续费。不设置独立BNB额度、逐订单BNB硬预占、自动补币或虚构USDT手续费资金池。

预计卖费数量/有限上界、所有可信可达费用情景（含合法混合费、量化及实际支付能力）由经济owner确定；以相应本次当前证据计预计V_s，并按原 R09 完整经济 P_s=q×p−u_s−V_s−C、P=min_s(P_s) 处理。不是把所有互斥费用相加、挑最有利情景或假定BNB一定支付。BNB不足/为零本身不是单独禁止；实际可信普通收费路径及全部适用保护成立才可继续。需要BNB价值的依赖缺证不能按0估值或只选择有利路径。Market不计算P/H或实际资产扣款；预计费不产生BNB/USDT实物变化，不改变cashCost或原历史买费。实际成交后另按MK-21原时点真实历史价值结算。

R05 固定S已建立后，普通BNB市价变化或原计划已覆盖收费情景变化不重算S、不单凭预计亏损超过L而阻止原价执行；实际必要费用来源/数量/支付能力、收费情景适用及独立执行保护仍核。有效止损触发按原明确失效边界保留，不把当前价格修订一律变成触发失效。真实经济更正另走原保护核查。

**缺证与复核：** 只限制公共储备估值或实际依赖该值的P/H/退出保护及动作，不否定已证原币余额、无关行情、历史费值或独立运行NAV。适用估值、风险应用、T-ACCEPT及发送H时重核原当前价格和实际费用依据（MK-22）；自然过期不等待消息。不由价格恢复解除资金/风险/恢复授权。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-20-T01 · V-20 / X-26 | BNB当前年龄4999/5000ms，时钟不确定、未来、重复/心跳/重启 | 4999满足年龄仍核覆盖；5000拒，不放宽或用3秒；无未来、无刷新真实年龄或旧时钟锚。 |
| MK-20-T02 · V-07/10/11/20 / X-24/26 | 两币种共享BNB当前证据，目标时点不同；一周期消耗，公共当前值波动 | 按用途/目标独立核，复用实际兼容流/证据；不共享运行经济、不直接计入NAV，不重估历史费或冻结成绩。 |
| MK-20-T03 · V-07/10/20 | BNB不足、已证普通费路径、混合/互斥收费情景、当前BNB缺价 | 仅全部适用真实保护成立继续；缺依赖不猜0或择利，不相加互斥费；预计值不扣实际币/USDT。 |
| MK-20-T04 · V-05/10/20 / X-03/26 | 已建S、普通BNB估值/已覆盖费变化，实际费用依据/支付能力缺失；新止盈观察 | 固定S不因普通变价或超L重算/单独禁止；其他必要保护仍核；新止盈P/H按合法当前依据，旧H不回填。 |
| MK-20-T05 · V-12/13/19/20 | 仅图表、实际BNB估值需求消失、两种模拟及公共页面读取 | 无需求不取数，不建BNB策略/cache，不用真实/虚拟BNB模拟费；读只观察，不触发私有查询。 |

---

<a id="mk-21"></a>
## MK-21 BNB历史费用及适用外部流估值

**preparePriceEvidence / readPrice(purpose=REAL_BNB_FEE_HISTORY / REAL_BNB_FLOW_HISTORY)**

实际fee与外部流由原owner提供有证业务发生/生效边界；本功能返回该原目标的最近合法BNBUSDT真实成交价值，不从余额变动或后来核清时点猜原时间。

### 请求 / 结果

| 用途 | 原目标及缺证影响 |
| --- | --- |
| REAL_BNB_FEE_HISTORY | 原Fill/fee的实际事实身份、费资产BNB、原业务时刻及精度/顺序/修订；支持实际费用历史价值与原fillRoot/application完整成本、净收益。仅等值缺证，已证原币费数量与归属仍可可靠应用。 |
| REAL_BNB_FLOW_HISTORY | 实际适用公共外部流的原流身份、业务生效可能区间、来源与原顺序/修订；如确有运行所属资产、未反映负担或实际NAV观察的历史估值依赖，保准确原目标及真实归属，不扩大本用途至其他资产或不适用历史价政策。真实外部流照存，必要价值或实际依赖待核；公共BNB流不直接改变运行E/E0/v/H_nav。 |

两类都使用 bnb-price-r01 历史≤60秒。Market不决定真实资产归属、初始化本金资格、经济应用或实际跨源事实先后，不以目标用途相同或symbol相同就直接复用另一次历史价；只有重新核各目标、非未来、最近性、时距及覆盖成立才复用实际证据。

<a id="historical-range"></a>
### 有界获取与最近性证据

1. 固定准确原事实、目标可能时间区间（含有证原精度/顺序）、政策及已知截止。先读取本次已有可靠实际价格证据或原owner保存并交付的实际不可变依据，重核实际适用范围及质量修订；无证再明确 preparePriceEvidence，不重估只影响已冻结旧成绩的费值。
2. 计算实际有限源范围：至少覆盖最早目标之前60秒至目标可能区间全部。按已证时间精度/端点包含语义及适用不确定度保证左等号边界、完整目标同时间桶和必要右边界。为证明覆盖可取必要紧邻后继，但后继不得作为历史估值价；不可因一般半开范围恰截在目标时间漏同桶成交。不放宽60秒年龄政策。
3. 通过 [SOURCE MK-11/12](SOURCE.md#mk-11) 使用真实来源的有界获取、原页/尝试/字节及共享预算。候选原始成交历史、官方原始成交归档；aggTrades 仅在证明原成交范围、同价、时间和顺序不穿越目标边界时等价。实际时间单位、精度、ID唯一范围、分页包含边界、页上限、重叠/顺序及归档格式仍 CONTRACT_OPEN；未证拒绝该路径。
4. 按实际成交身份与来源范围去重、核原始值/修订。完整性须覆盖查询左边界至目标全部可能时点，尤其合法候选至目标、跨页/归档接缝与同时间桶；ID数值连续、满页/短页/checksum/HTTP成功不是完整证明。桶饱和且无有证ID分页时 SATURATED_BUCKET，禁止 lastTime+1ms 跳过桶余项，或假定最大ID最近。缺页 COVERAGE_UNPROVEN，不能说没有成交。
5. 在证据完整的前提下按下述算法求最近非未来价，保足以复核的实际相邻记录、可行候选集合、时间边界、原顺序/覆盖证明及实际值。固定实际结果随原经济引用保存；历史工作完成/后来的当前价不等于本次历史价可用。

<a id="same-time"></a>
### 同时间与价值唯一性

BNBUSDT 内部可证 tradeId 顺序只在该来源实际范围有效，不证明与其他symbol的Fill或子账户划转跨源先后。即使归一为相同UTC微秒或存在更大ID，也不能任取桶尾；仅当已证明目标在整个桶之后且来源排序可靠时，才能取桶尾为最新。

采用原规则的有限候选证明，不建设通用跨源事件排序引擎。对实际已证总序，设有序真实成交为 t1…tn；按原目标可能区间与已证顺序检查每个可行插入边界 k=0…n：前 k 项先于或合法同刻于目标，后续项在目标之后。k=0 记无前序分支，否则候选为 tk。可先用原时间区间前缀最大 earliest、后缀最小 latest 与目标区间交集排除不可能边界，再按已证源顺序、原精度和同刻语义核可行性；该区间筛选不是跨源先后证明。若没有完整总序，须用有证能力确定等价的全部可行最近候选（含没有前序的可能分支）。实际顺序约束无可行解、证据矛盾或不能在资源预算内证明候选覆盖时返回 CONFLICT/ORDER_UNPROVEN 或准确缺证，不能抽样、剪掉不利分支或把空候选集合当全分支相同。

```text
selectHistorical(target, provedTradeRange):
    require verified source capability and full left-to-target/same-time coverage
    require proved time precision, source identity and feasible order constraints
    choices = complete set of feasible latest trades at/before target
              (include NO_PREDECESSOR where possible)
    if feasible branches cannot be established: return ORDER_UNPROVEN
    if all feasible branches have no predecessor:
        return NO_TRADE_IN_WINDOW (only with proved complete coverage)
    if any possible branch has no legal predecessor: return ORDER_UNPROVEN
    for c in choices:
        prove c nonfuture within the applicable feasible order
        compute worst age with target/source intervals and clock uncertainty
        if unknown or age > 60000000us: reject with accurate reason
    if more than one distinct exact price among choices: ORDER_UNPROVEN
    if unique proved latest identity/order:
        return actual fixed price and proved order
    return fixed exact common price + VALUE_UNIQUE_ORDER_UNPROVEN
           + complete actual candidate set and coverage/order proof
```

若完整范围内有候选但超龄，返回 HISTORICAL_PRICE_TOO_OLD；如果某个可能分支超龄/无前序而另一个有合格值，不能选有利分支。年龄仍按最坏时距及可靠不确定度核验；不以可行顺序排除无证分支来缩年龄。VALUE_UNIQUE_ORDER_UNPROVEN 表示**仅价格值**可用（availability 对价用途可AVAILABLE，valueStatus明示顺序未证），不是唯一成交身份、精确成交时间或流/费经济顺序已证。PriceEvidence.sourceIdentity/sourceValue 在此情形保存完整实际候选集合/其可靠实际引用；eventInterval 仅为各可能区间的有证外包络，保各候选原区间/精度及最坏年龄证明，不强造唯一tradeId或精确成交时点。仍需准确顺序的消费者继续受限（B-05，实际资产/费用及估值观察的先后、固定初始权益E0和真实E/v/H_nav/DD依赖由原owner独立核；终值相同不证明峰值/回撤或风险先后相同）。不得平均、取最大/最小值或按收到先后选择。

| 证据情形（合成） | 结果 |
| --- | --- |
| 同桶300/301均可能为目标前最近成交 | ORDER_UNPROVEN。 |
| 前桶299、同桶均300，但目标可能在本桶第一笔前 | 299与300皆可能，ORDER_UNPROVEN；不忽略前桶或取桶尾。 |
| 前桶与同桶所有可行最近成交均300，每分支存在且均合龄 | VALUE_UNIQUE_ORDER_UNPROVEN；只证明价格300。 |
| 无前桶候选且目标可能先于同桶全部成交 | ORDER_UNPROVEN（存在无合格前序的分支），不取未来价。 |
| 候选存在但至目标缺页/桶饱和 | COVERAGE_UNPROVEN / SATURATED_BUCKET，不证明最近。 |
| 完整范围只有未来成交、或唯一合格前序超龄 | NO_TRADE_IN_WINDOW / HISTORICAL_PRICE_TOO_OLD，按已证实际情况。 |

<a id="historical-storage"></a>
### 保存、修订与经济交接

同一原成交身份同无损内容为重复；异值保必要冲突，只有有证后继更正才形成新实际修订，保旧新实际值、理由及 sourceRevision。不以跨源较新/更有利价格覆盖，policyRevision 变更也不是源更正。原历史引用仍可核查，新的有效性及可靠更正由 MK-22 处理。

Market 仅临时持有实际需求、固定价格/候选及必要质量头，复用 INPUT 的 [market_quality_issue][issue] 等实际范围证据，不新增永久BNB逐笔库或历史费价账本。原消费者可靠保存实际价格值、真实来源/原值/身份、可能区间/精度、目标/原事实、策略/源能力及政策修订、相邻/候选及覆盖顺序证明、实际接纳和有效性/原因；不只存hash、priceHead指针或后来重算结果。使用已持久实际证据时按当前适用质量/修订重新核，不能把旧已存内容当当前一定有效；不反向查询owner私表。

经济应用边界（[R10公共BNB][r10-bnb]、[Portfolio/ECONOMICS pf-01](../portfolio/ECONOMICS.md#pf-01)、[Portfolio/ECONOMICS pf-20](../portfolio/ECONOMICS.md#pf-20)、[Account/SOURCE ac-01](../account/SOURCE.md#ac-01)）：

- 原币费数量和归属已证可先应用；未知费资产/数量与仅缺历史等值不同，按实际影响保护。现金本金/盈利分类仅在其实际USDT负担等必要依据已核清时继续，完整economicCost、净收益/P/H待核，不虚扣USDT。
- 例：原实际BNB买费0.01，历史价300→400，完整费值3→4，原币费已应用，原根经济价值差额+1，新增ΔBNB=0、真实ΔUSDT=0；若已部分退出由Portfolio沿原双成本结转及剩余/后继闭包处理，不能再扣币或再扣1USDT。实际卖费按原时点历史价计完整净收益，不代现金回款。
- 公共BNB不计任何运行NAV；纯BNB历史费值更正不改变其实际资产NAV，不二次扣资产。若实际影响运行所属资产、归属、尚未反映负担或原合法估值观察，则沿原准确根及[PF-17/18](../portfolio/RISK.md#pf-17)必要实际闭包处理。公共当前储备价值波动、其他周期消耗不自动改变本运行E或固定E0，不形成运行本金调整。
- 适用外部流历史价更正沿原真实EXTERNAL_FLOW及其实际已应用分量/后继处理，不另立初始化或其它经济根；仅实际影响运行资产、负担或原合法估值观察时，由Portfolio按[PF-18](../portfolio/RISK.md#pf-18)从最早受影响的有证边界重算必要后继E、v=E/E0、H_nav/DD及最大可信回撤，固定正E0不变。不能以价格值唯一代替资产/费用/观察先后证明；必要前序缺证保实际事实与依赖待核，不用当前价重建历史峰值、不补造观察、不新建转账/重复加币。
- 已结束REAL冻结成绩/原结束摘要不重算，不追补只影响旧成绩的历史价；仍有公共或活动运行实际影响按准确原根处理（R10-E04/E05）。补证与安全处置责任由原owner明确提供，不让Market自行遍历旧周期或建立历史估值维护任务。后来历史补证不证明旧正式轮当时已知，不补旧H/止损/Shadow成交；实际更正影响由Market可靠发布，Portfolio提供真实经济变化/闭包，Strategy按[J04](../strategy/TAKE-PROFIT.md#st-41)判断KEEP/NEW_STAGE/END/RESTRICTED；不转换旧H，不自动清零/比例缩放，不因补证重算旧正式轮或冻结成绩。

具体原fee/flow身份结构、实际费用/经济修订、原根差额原子提交、可靠交付及来源闭包由 [Portfolio/ECONOMICS pf-01](../portfolio/ECONOMICS.md#pf-01)、[Portfolio/ECONOMICS pf-03](../portfolio/ECONOMICS.md#pf-03)、[Trading/FACTS tr-03](../trading/FACTS.md#tr-03)、[Account/SOURCE ac-01](../account/SOURCE.md#ac-01) 承接；本功能不预建经济表或替代 N2/N3 责任。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-21-T01 · V-20 / X-26 | 历史fee/flow原目标、最坏年龄60000/60001ms；原精度/时钟未知，后来核清 | 60000合龄，60001拒；保原目标、非未来/精度；不使用当前价或补零时点。 |
| MK-21-T02 · V-20 / X-26 | 候选至目标缺页、同桶饱和、端点页能力未证、checksum/短页成功、仅未来成交 | 准确COVERAGE_UNPROVEN/SATURATED_BUCKET/SOURCE_UNVERIFIED或无合法价；不跳lastTime+1ms、不凭行数报完整。 |
| MK-21-T03 · V-20 / X-26 | 同桶300/301；前桶299及同桶300、目标可能先发生；无前序/超龄分支 | 不取最大ID/忽略前桶/挑有利分支，不任取未来值；ORDER_UNPROVEN或准确失败。 |
| MK-21-T04 · V-11/20 / X-26/28 | 所有可行最近候选均300且合龄；同值但跨源流/费先后不明 | 仅VALUE_UNIQUE_ORDER_UNPROVEN，保完整实际候选及证明；B-05实际资产/费用及估值观察先后、固定E0下的高点/回撤和风险依赖继续独立核，不冒称顺序或用同一终值证明全闭包。 |
| MK-21-T05 · V-20 / X-26 | 同一实际BNB成交分别请求当前、历史fee、历史flow不同目标；已保存原值/读失败/补证 | 各用途独立核，readPrice不隐式联网；明确准备走原预算；不以最新价、另一目标结果、旧引用丢失后新值代原证据。 |
| MK-21-T06 · V-07/10/11/20 / X-24/26 | 实际费0.01、历史价300→400、原币已应用、部分退出、仅缺历史值 | 3→4，完整经济差额+1，新增实物ΔBNB/USDT均0；已证原币/现金分量不被否定；后继闭包由原owner核，不重复计费。 |
| MK-21-T07 · V-07/10/11/20 / X-24/26/28 | 公共BNB当前值波动、他周期消耗、外部流/历史更正、旧周期结束冻结 | 独立运行NAV排除公共BNB；仅实际运行资产、负担或原估值观察确受影响才进入固定E0的必要闭包；真实流照存，不造本金、不修改E0、不重复应用；冻结成绩不追补，当前公共责任仍可靠核。 |

---

<a id="mk-22"></a>
## MK-22 价格失效及可靠更正

**readHead(PriceDependency) → PriceHead；内部 publishPriceQualityHead(实际已核证候选/失效)**

统一当前价格及必要质量修订的发布、自然到期、历史可靠更正和最终复核。复用 [INPUT](INPUT.md#storage-write) 的不可变头/质量及 [SOURCE](SOURCE.md#source-restrictions) 的来源控制，不新增独立风险门或经济协调器。

### 头与依赖

| 情况 | 处理 |
| --- | --- |
| 合法新当前价格 | 原实际证据与源顺序核证后发布不可变新priceRevision；重复不更新真实成交时刻。仅实际必要依赖变化使旧资格不适用，不为每个显示请求/消费者制造新版本。 |
| 新质量/来源限制 | 发现已证冲突、失效、源控制待核等实际影响，沿INPUT/SOURCE发布对应不可变qualityRevision，准确symbol/用途/字段/范围。证据独立的历史/其他源保持可用。旧正常更新不覆盖失效。 |
| 自然到期 | 读头同时以实际当前可信时点重核原时效，即使无新消息/未运行计时任务也拒绝到期证据；读不写新头、不请求外部。当前性与历史价值独立。 |
| 历史可靠更正 | 准确原成交/内容及旧新值、实际有证源修订、覆盖/影响范围。先限制实际依赖旧修订的结论，保原值及原已发生事实；新值按 MK-21 原目标重新核，不能改写已固定旧依据或只凭政策版本重估。 |
| 恢复 | 新合格价/覆盖/时钟及来源控制可证后才解除对应价格/质量限制；不解除其他风险锁存、未知责任、资金/账户/恢复授权或灾后禁写。 |

当前头只对实际需要的品种/来源/用途维护，兼容消费者共享不可变真实内容，各自目标/政策/依赖独立。readHead 不将历史值的年龄对照当前墙钟；历史证据以原目标/历史政策判断，另核其当前适用修订及质量。在用依赖若缺少原适用头的可核证版本，readHead 返回 UNKNOWN（不隐式重建或取数）；重核实际证据的准备在门外。历史不建一份永久Market per-fee头：持久必要冲突/更正及原范围证据在 [INPUT质量表][issue]，正式owner保存实际历史证据。实际依赖的有限在用引用/适用质量头需能在最终短操作中可靠核查；引用已淘汰、质量核查不全或适用修订不明时先在门外重核原证据/范围再固定头，门内不可证则退出受限，不读当前价替代、不建永久缓存锁。已固定实际依据与后来失效/更正分开。实际owner按原留存及保护处理依赖范围，P03 联合证明无失效空窗。

<a id="price-interlock"></a>
### 发布及最终检查

沿 [SYSTEM 共同短门][coordination]，影响REAL执行的必要 Market 自有不可变价格/质量头在全程序 REAL_WRITE_INTERLOCK 内发布；独立非REAL值按实际原owner适用的本地有界发布保护，不让模拟调用真实门或真实出口。网络、解码、来源证据核验、分页、历史证明、较大计算及批量DB均在门外。不能持下游私锁或已持后序源资源反取共同门；门内重核实际当前头/控制代次，按门→必要自有短资源顺序发布。与 [SOURCE](SOURCE.md#mk-08) 源出站封口边界一致：先禁止受限新增公开请求，释放后序锁；已证必要失效或控制待核产生的实际限制及时经共同门发布，不等待普通批量保存或控制保存成功。原保护未核清不得放行；旧正常更新在门内核当前实际控制/质量代次，不覆盖已生效限制。控制命令可靠结果与必要保护发布均有证才对外报完成（MK-09），不把控制保存或浏览器ACK当发布证明。失败或未知按 [INPUT 恢复](INPUT.md#storage-recovery)，不复用已知失效的旧正常标志。

```text
prepareOutsideGate:
    fix actual price evidence + applicable heads/time policy
    owner computes necessary economics/permissions on actual dependencies
underExistingRealInterlockAtAcceptOrH:
    read only prepared/published applicable Market heads
    check actual priceRevision + qualityRevision + purpose/policy/identity
    recompute validity at actual boundary time, even without a new message
    owner checks all other actual control/fee/account/funds/economic/pending heads
    if any applicable basis changed/expired/unknown: exit restricted
    else original owner follows its own acceptance or one-time sending contract
```

不在门内 preparePriceEvidence、访问网络、扫描价格历史或重算大经济闭包；不调用下游业务私有服务、不新增第二发送门。Market不取得交易Claim/Permit，也不负责发送。

| 实际先后 | 必须效果 |
| --- | --- |
| 新可靠价格/必要失效发布先于T-ACCEPT | 依赖旧头的计算不能接纳；门外准备新实际证据及重新核全部适用依据。 |
| 已T-ACCEPT、尚未越发送H时适用头变化/到期 | 原请求、量价及可能责任不因新价被删除/改写；不得沿旧资格越H，按原owner未发封闭/未知处理。 |
| H先合法发生 | 保留原可能已发责任，后续变化仅限制未来适用动作；不撤回H、不重领Claim或换键重发，不声称与未观察外部变化原子同步。 |
| 仅本笔预占造成有证变化 | 原共同 ownReservationIncluded 例外由owner证明全部适用依据仍成立；不忽略新Market/费/flow变化。若复用计算须证明全部依赖及数值结论仍成立并发布新的适用依据。 |

实际需要预计BNB卖费的动作，其有效当前BNB价和可靠费用依据都进入适用依赖。R05 固定S/有效触发继续按 [MK-20](#mk-20) 及 R05 原H01/H02核，不把普通估值变化或超L等同触发失效；必要支付、来源、filters、控制及独立保护仍核。不能把全部历史/当前价格修订一律当作所有动作必需依赖。已可靠发送的原单普通波动、切版、短暂失效或重启不自动撤改；仅可靠经济更正确证原保护失效时沿原Trading安全撤核授权处理。

<a id="price-recovery"></a>
### 异常与留存

| 问题 | 处理 |
| --- | --- |
| 普通存储故障 | 独立可信内存仍可观察，正式依据另由实际owner可靠保存；存储失败不单独全局禁止。 |
| 质量/更正保存失败或未知 | 沿 [INPUT MK-15](INPUT.md#storage-recovery) 隔离及原修订核查；旧正常行不能恢复资格，异常重启重核实际可能范围。 |
| 正式经济/价格依据保存未知 | 不把SSE/通知、Market返回或旧快照当经济应用成功；沿实际owner原事实/应用/回执、未知及N2/N3合同保未清影响；不重复扣费或改写真实事实。 |
| 进程恢复 | 恢复实际需求、来源控制及可信当前证据；原真实订单、Fill/fee等由其owner继续可靠处理，不补旧正式轮、停机H/止损或离线模拟成交。保独立本人恢复门、灾后禁写及正式证据。 |

Market保存范围限既有必要质量/更正依据；正式价格值随实际消费者留存合同可靠保存，不依赖可淘汰头/hash/诊断。历史更正与原经济差额的原子性、待交无空窗、已清责任及冻结旧成绩按 [PF-03原根应用](../portfolio/ECONOMICS.md#pf-03)、[PF-24实际收益](../portfolio/ECONOMICS.md#pf-24)、[TR-04经济待交及ACK](../trading/FACTS.md#tr-04) 与 [E04冻结摘要](../portfolio/LIFECYCLE.md#real-end-snapshot) 的已完成设计合同联合闭合，实际原子性及故障证据仍待工程验证；不得只用内存通知证明经济闭包已完成。已发现失效的持久/崩溃保证和真实源可知先后须实际工程验证。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-22-T01 · V-05/10/20 / X-03/26 | 新价/失效先于T-ACCEPT；接纳后H前新修订；H在先 | 旧资格在适用边界拒绝，H先保原可能已发责任；不重领Claim、不改原请求、不声称外部即时原子。 |
| MK-22-T02 · V-05/20 / X-26 | 无新消息，当前价恰到3/5秒或实际盘口有效期；费用依据变化；旧计算复用 | 终检查自然到期与实际依赖；仅实际全部结论仍证才复用新依据；门内readHead新增外部IO/大计算0。 |
| MK-22-T03 · V-02/07/10/11/20 | 同成交同值/异值、可靠更正、仅政策变化；历史原引用与新当前价 | 重复复用，冲突隔离，可靠更正保实际旧新；原历史价按原目标核，不随当前价/政策默默更新。 |
| MK-22-T04 · V-19/20 / X-22/26 | 质量写失败/COMMIT未知、旧正常值、异常重启、实际受影响范围不明 | 已发现失效先隔离，未知核原根；旧正常DB不放行，重启重核可能范围；不依赖通知或新进程假定安全。 |
| MK-22-T05 · V-04/05/10/13/20 | 价格恢复、已冻结H/止损计划及旧触发、风险锁存/本人恢复门、独立安全撤核 | 只恢复实际价格能力，不清其他保护、不补离线H/成交；R05普通变化不重价或自动触发失效，实际独立原保护仍核。 |
| MK-22-T06 · V-07/10/11/19/20 / X-24/26/28 | 历史价格更正并发原经济应用、在用引用淘汰、正式保存未知与既成事实 | 只按原实际依赖限制，原值留证、原经济根差额及可靠交付待P03证明；不重复扣币/虚扣USDT、冻结成绩不改。 |

---

<a id="verification"></a>
## 迁移与待验（M03 自检入口）

本稿五项功能，未新增 A/B 类产品/安全取舍。C 类细化：三入口 MarketPriceApi 复用共同固定值、来源获取及需求/工作；价格证据品种与实际消费scope分别核查，统一时间/精度/年龄及历史候选证明，公共BNB共享原成交证据但按目标/用途重新核值；readHead只读已准备的适用头，原价格/质量及可靠经济引用分离。保留9个Market候选HTTP入口，无新增永久价格表、通用跨源排序平台、BNB策略缓存或第二真实发送门。

| 原 RW01 verify-market-price | 本稿承接 |
| --- | --- |
| 第1项：流陈旧3/6s、当前成交2999/3000ms、真实报价 | MK-18-T01～03、MK-19-T01/T02、MK-22-T02 |
| 第2项：BNB当前4999/5000ms、历史60000/60001ms、精度及模拟隔离 | MK-20-T01/T05、MK-21-T01、MK-18-T04 |
| 第3项：同桶、前桶、缺页/饱和、未来、同值候选及顺序 | MK-21-T02～04 |
| 第4项：原BNB费值3→4、实际币/USDT差额0、独立NAV/流/冻结 | MK-20-T02/T03、MK-21-T06/T07、MK-22-T06 |
| 第5项：T-ACCEPT/H顺序及自然到期 | MK-22-T01/T02/T04 |
| 第6项：readPrice三用途、明确准备及最终复核 | MK-21-T05、MK-18-T05、MK-22-T02 |

D 类继续开放：B-03 P0 CONTRACT_OPEN 的实际公开端点/时间单位/精度、真实最近性、同桶顺序/等价候选及分页能力；独立必需盘口报价适用时效/覆盖政策（没有已验证通用秒数，不套成交年龄），其他资产按实际必要估值能力；真实时钟/到期、短门并发、可靠更正/失效保存与崩溃重核、正式经济/实际NAV观察时序及固定初始权益下的更正闭包及全程序资源性能。B-01～04 P0、B-05重要异常、N1/N2/N3、R06全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02 与全部原V/X/NOTE/B/N继续保留（[原待验][notes]、[工程验证][verify]）。不得以本稿、算例或公开字段说明冒称工程/真实账户验证完成；所有用例 NOT_EXECUTED。

M04 已统一 ConsumerContext、LiveCutoff、需求/工作及价格头依赖合同，明确零成交覆盖与承接价独立；[Market README](README.md#verification) 汇总跨文件核查。原验收、DATABASE/DEVELOPMENT及P03/P04责任保持；本次已迁入正式目录，独立审核及Human验收另获授权，不自动启动P03/Codex。

[返回功能目录](#functions) · [CHART](CHART.md#functions) · [INPUT](INPUT.md#functions) · [SOURCE](SOURCE.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[data]: ../../03-DATABASE.md#data-semantics
[http]: ../../02-SYSTEM.md#http-contract
[coordination]: ../../02-SYSTEM.md#coordination
[issue]: ../../03-DATABASE.md#table-market-quality-issue
[r05]: ../../01-INDEX.md#joint-stop-loss
[r09]: ../../01-INDEX.md#joint-profit
[r10-bnb]: ../../01-INDEX.md#joint-fees
<!-- 原引用 [trading] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [economics] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [sim] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md（仅追溯，非现行执行依赖） -->
[notes]: ../../04-DEVELOPMENT.md#decision-verification
[verify]: ../../04-DEVELOPMENT.md#verify-market-price

<a id="shadow-publication-interlock"></a>
## MK-18/22 附属｜Shadow实际发布短保护

原REAL门及价格时效合同保持。M自有实时短保护只核实际相关发布头及首次捕获，REAL相关发布仍在原REAL门内再取M短保护；独立Shadow调用不取REAL门，M持锁不等待下游/数据库。发布未知或实际头失效不得复用旧正常头；原各消费用途真实输入、完整覆盖及控制顺序独立。实际F捕获及固定引用由[MK-16](INPUT.md#shadow-live-fixation)主定义；S原可能窗口及真实前序由[SH-09](../shadow/EXECUTION.md#sh-09)负责。诊断不等F、固定后不移F；后续按实际原合法需求同F读取，缺证不取新价替代。无新增价格HTTP/组或时效假设。
