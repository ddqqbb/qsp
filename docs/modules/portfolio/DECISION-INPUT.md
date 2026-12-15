# Portfolio｜公开经济输入与当前性

> V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。

<a id="functions"></a>

## 功能目录

| 编号 | 公开Java方法 | 目的 |
| --- | --- | --- |
| [PF-33](#pf-33) | readRoundBasis(RunScope, DecisionDemand) → RoundEconomicBasis | 完整正式轮经济截面及实际动作所需事实投影 |
| [PF-34](#pf-34) | readApplicationBasis(RunScope, Set&lt;ShareId&gt;) → ShareApplicationBasis | 准确选中份额的经济、原责任及阶段影响依据 |
| [PF-35](#pf-35) | quoteExit(ShareEconomicBasis, PriceEvidence) → ExitQuote | 固定完整经济及实际价格用途下的精确预计利润 |
| [PF-36](#pf-36) | solvePrice(ShareEconomicBasis, ProtectionTarget) → ProtectionPrice | 固定目标及实际用途域的有证最低保护价 |
| [PF-37](#pf-37) | verifyCurrent(DecisionDependency) → BasisCheck | 原动作实际经济依赖、影响和当前适用性复核 |

原 [PortfolioDecisionInput](../strategy/TAKE-PROFIT.md#economic-api) 一组五项方法保持；PF-33～37已完整展开原五项方法；本批仅新增原最后一项当前性合同及联合衔接，不新增第六方法、REST/SSE、写入口、独立表或通用经济服务。共用数据形状为设计级逻辑合同，不强制每对象一类/一表。经济公式唯一主定义仍为 [ECONOMICS PF-01～03](ECONOMICS.md#pf-01)、[PF-20～32](ECONOMICS.md#pf-20)；[CAPITAL](CAPITAL.md#pf-05)、[POSITION](POSITION.md#pf-11)、[RISK](RISK.md#pf-17) 分别拥有资金/占用、份额/容量、NAV/风险。Strategy消费事实，不复制经济账；Trading负责接纳、原请求、实际执行及事实，Account/Market各守唯一权威。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="read-contract"></a>

## 共用只读输入合同

### 调用及作用域

```java
// 既有 PortfolioDecisionInput 的两个读取方法；纯计算见PF-35/36。
RoundEconomicBasis readRoundBasis(RunScope scope, DecisionDemand demand);
ShareApplicationBasis readApplicationBasis(RunScope scope, Set<ShareId> shares);
```

Strategy为正式轮、受控应用的实际调用者；Trading为接纳/执行、原责任相关经济事实读取的实际调用者；合法模拟调用沿自身scope及固定条件，Portfolio内部可复用事实投影。此处无前端直接调用、调用者身份/作用域绕过、真实账户新读写许可。普通查询可复用内部投影但不借此触发正式轮、恢复、取数、求解、补账或发撤单。沿 [SYSTEM模块依赖](../../02-SYSTEM.md#module-boundaries)、[资源顺序](../../02-SYSTEM.md#coordination)、[共同未知](../../02-SYSTEM.md#operation-recovery)；Portfolio依赖Account/Market，不依赖Strategy/Trading。公开返回为Portfolio自有事实类型或允许依赖的共用/Market类型，不把Account/Trading/Strategy私有类型、实体/仓储或可变对象暴露给调用方；Account证据用Portfolio侧准确引用及语义投影，不迫使Strategy导入Account。

| 共用逻辑类型 | 字段与约束 |
| --- | --- |
| ScopeIdentity | scope=(purpose,businessRunId)、symbol、适用生命周期/归属证据；REAL另有exchange/environment/stableAccountIdentity；BT为实际子运行固定配置身份，非父任务或REAL快照。已结束REAL不作为新动作scope。 |
| ReadBoundary | 实际业务时点/时间区间（TimeUs）、可知截止、已可靠应用的经济截面、实际采集边界及必要时钟/栅栏证据；LIVE经济边界与Market LiveCutoff分别固定，不假定同一序列；BT固定历史钟，Shadow实际处理栅栏。 |
| FactPart&lt;T&gt; | value或真实已知部分、实际覆盖范围/截止、可信性、精确证据/依赖、reasons；可证0/false/空集合才返回该值为可信；未请求/不适用与UNKNOWN分别表达，非新增持久状态机。必要值缺证不填默认值，诊断旧值明确非当前可信。 |
| EconomicReadEvidence | basisRef（本次不可变值/可靠原引用的身份）、ReadBoundary、准确资源/事实根/实际范围、各适用修订与原证据、原待交/未解影响及已证消费范围；真实值或可读可靠引用不可缺，hash仅辅助。 |
| DecisionDependency（共用读取输出，完整核查见[PF-37](#pf-37)） | 准确scope/symbol、subject/action及原身份、所核对象/资源集合与完整性、原资本/容量/经济/归属/影响/消费修订、适用Account已存实际证据/必要自身事实覆盖与Market价格/质量依赖、时效及实际必要原因；原控制/绑定/Trading前态由实际owner组合核查。不是全局版本或新授权头；最终核查按PF-37。 |

独立遗留本人实际动作不扩RunScope，也不伪造ShareEconomicBasis。其P归属、资源/保护成员、证据、已存经济应用及原责任依据通过[PortfolioActualResourceApi](CAPITAL.md#actual-resource-api)和适用PF-44只读准备取得；DecisionDependency保同一真实LEGACY_ASSET/LEGACY_ORDER目标、原scope来源值（非运行许可）、准确稳定账户/环境/symbol、原操作/请求/取消身份及实际依据与适用范围，供原verifyCurrent按实际独立分支短核；原RUN字段按原用途保持，不新增第六方法。
| ResultDisposition | AVAILABLE（实际所需分量已证）、PARTIAL（集合/结构可证且部分分量真实缺证）、UNAVAILABLE（必要整体不可证）、REJECTED（非法调用/身份等），为候选逻辑结果，不要求新增DB枚举。每项实际依赖仍有FactPart；STALE_INPUT、RESOURCE_LIMIT、SCOPE_MISMATCH等沿共用Reason表达。无结果不等于无事实。 |

数值沿[DATABASE无损语义](../../03-DATABASE.md#data-semantics)及PF-26/28：原Decimal、精确派生ExactRatio及适用decimal-r01投影/版本，时间UTC微秒、外部身份无损；不以展示舍入或double替代。诊断值不参与正向资格，可信局部结论也不能掩盖实际未解影响。所有返回均为固定不可变输入，后续新事实只影响其当前适用性，不能回填原轮。读取无业务写、预占、独立提交、行情/账户网络请求、恢复或状态推进；不为读取建立永久快照库。

<a id="share-basis"></a>

### 共用 ShareEconomicBasis

PF-33、PF-34及后续原纯计算复用同一个经济事实对象；不复制P02公式，使用PF-26/27主定义。字段标明实际适用性，必要缺失保真实原因。

| 字段 | 类型 / 实际必要性与含义 |
| --- | --- |
| identity | ScopeIdentity + ShareId + LogicalBuyId；必有准确份额和归属，原buySnapshotRef（REAL/SHADOW正常原买）或BT fixedConfigRef；原经济身份不随当前卖出绑定变化。未知关联不伪造。 |
| shareRevision / basisRef | Revision / EconomicReadEvidence引用；必有实际可证版本或明确UNKNOWN，含原数量/分配/成本及必要定义修订，不只留最新数字。 |
| B | FactPart&lt;ExactRatio&gt;；原logicalBuy冻结名义预算，实际适用金额换算需正值；非futureBudget或实际quote。 |
| C / cashCost | 两独立FactPart&lt;ExactRatio&gt;；C为完整剩余economicCost（含已证历史BNB买费价值），cashCost只在实际需要现金分类/相关经济证据时提供，不代C；未证分量不猜0。 |
| Q / q / tail | 各FactPart&lt;ExactRatio&gt;；Q为完整实际净量含尾量，q为按真实step对齐全量候选，tail=Q−q；合法性/可用性另核，不以free/未占用量缩Q/q、不自动拆单或核销尾量。q=0不造自动退出P。 可靠尾量退出以P新归属/经济头为准，旧basis立即失效，退出量不再进入activeRefs、P或新动作；已成事实与历史报价不改。 |
| W | FactPart&lt;ExactRatio&gt;；实际止损需要时为该share真实毛量加权买入价（PF-15），非logicalBuy VWAP或经济成本均价。无关功能不强求。 |
| rules | FactPart：实际step/tick、适用filters及修订、必要价格域/单位；仅已证适用规则可消费，动态执行约束独立。 |
| feeCoverage | FactPart：PF-27原FeeCoverageBasis/FeeScenario/BoundEvidence、完整覆盖、实际适用价格域及支付证据、原规则/来源/时效；预计费与实际feeItem及历史价值分开。 |
| allocations / remainingLiability | 实际原买入/分配/退出及成本来源、未清原责任、占用和影响引用；必要实际值或有证等价摘要；详见下方原责任合同。 |
| economicChangeEvidence | 可证旧新经济定义/实际量成本/真实变化根与修订、影响/闭包及相应证据；按实际追踪/计划/原责任需求读取，不做历史H转换。 |
| restrictions / dependencies | 分经济可计算、合法观察所需经济、资源/执行、相关原责任闭包及当前性缺证；本结果不判Strategy的H/控制或Trading最终许可。 |

同一份额基础事实可多处引用，缺费/价格/支付、归属或量化条件按实际依赖限制。已证P所需经济不自动表示有合法全量单；独立bid缺失不必阻止本轮合法观察，若必要q/P或合法观察证据不足仍受限。真实原事实先应用，模型外收费照存。当前BNB估值只在适用预计卖费/公共估值使用，历史费值按原费项时点；模拟只固定模型、不取真实Account/BNB/门。PF-27真实全部情景及精确上界不因复用而缩减。

<a id="responsibility-basis"></a>

### 原责任与跨owner事实接缝

复用 [PF-02/03](ECONOMICS.md#pf-02)、[PF-10](CAPITAL.md#pf-10)、[PF-12～16](POSITION.md#pf-12)、[TR-03/04](../trading/FACTS.md#tr-03) 及 [AC-01](../account/SOURCE.md#ac-01)。只读原实际责任投影，不是第二订单账或原事实状态机。

| 原责任事实 | 必须提供/核实的必要字段 |
| --- | --- |
| OriginalResponsibilityRef | 实际scope/symbol、原logicalBuy/share或原责任范围、candidateId（适用）、intent/requestId（有证正常原QSP必有）、订单身份（有证成立才有）、原side/exitKind及固定买卖依据、原固定量价、原reservationRef；历史/外单及未知关联如实表达，不造QSP身份。 |
| ResponsibilityEvidence | 原动作/发送知识与实际责任范围、准确名义已成/未成或可能余量、实际资产消耗/费用、仍可能发生责任、取消原身份与结果（适用）、原关闭/封闭证据、实际fact/impact/consumedRevision、覆盖和可信性；区分原固定授权、当前责任及终态字样。 |
| ResourceBasis | PF-10原reservation及实际total/free/locked、L/R/I/D实际占用并集的可证值或界限、运行/公共两层独立资格、来源及实际负担、本笔原映射/已消费/未清量；不重复占用或释放。 |
| ClosureEvidence | 准确相关原请求/事实/费用/经济/占用、未知原结果及可靠结局；已证关闭与仅查无/ACK/订单终态区分，未知范围保守。完整性仅对实际范围成立。 |

Trading在既有T-ACCEPT同事务向Portfolio原预占/经济作用提供真实原请求固定身份/必要授权及资源事实（实际写调用见 [Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[Portfolio/CAPITAL pf-38-transaction](CAPITAL.md#pf-38-transaction)）；其后相关原请求/订单/费用/取消/可能责任变更须按TR-03/PF-02同事务可靠登记影响，T-ECON按实际原根/责任消费准确证据，并以现有原预占/经济投影、可靠回执及必要引用提供上述所需事实。不得先有Trading新责任而Portfolio显示可靠无责任；未处理或未定位范围保UNKNOWN，不能由Portfolio私下查询Trading或等待SSE。无Fill但影响责任的原变化同样适用原交接；有证不影响经济的普通重复无需虚构应用。原单完整正文仍由Trading保存，Portfolio只保必要经济责任/授权关联及可核证据；不复制订单轨迹。原数据字段、写入、撤核及来源设计已由 [03-DATABASE portfolio-data](../../03-DATABASE.md#portfolio-data)、[Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[Trading/EXECUTION tr-13](../trading/EXECUTION.md#tr-13)、[Account/SOURCE ac-04](../account/SOURCE.md#ac-04)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05) 定义；真实能力及工程仍待验，缺证不能承诺可交易。

REAL Account已存待交的来源/缺口及影响通过现有readImpact按准确资源读取；Portfolio自有PF-02影响头承接Trading事实，已证精确消费及未解分量区分。T-PAGE后、T-MERGE后及T-ECON前各窗口即时限制实际依赖；已可靠应用且运输ACK晚可凭准确回执核已清分量，旧ACK不清新pending或其他根。直接响应/流归并失败/未知的原可能责任与客观保护沿TR-03，不从未可靠落库的无记录推断已清；不能可靠保护时停依赖新增动作。准确作用范围包含相关公共共享资产/跨运行/独立遗留资产及订单责任（含无挂单，不依赖旧活动scope），不按symbol天然隔离；独立有证无关事实不被全局冻结。

PF-14实际管理历史/成员/原时刻证据由Trading按[TR-04](../trading/FACTS.md#share-handoff)及[ST-19](../strategy/CONTROL.md#share-management-evidence)组织，同原T-ECON最终保护；P只消费准确证据，曾建立epoch（含未激活/已结束）或已开始卖出仍有效，缺当前行不证明历史否定。新share由P可靠成立后独立[ST-13初绑](../strategy/APPLICATION.md#initial-share-binding)，所需P创建及当前经济依据由[PF-03 readShareAllocationWork](ECONOMICS.md#share-allocation-work)提供，非PortfolioDecisionInput第六方法。PF-33/34保真实份额及必要经济/归属和影响知识，S/T独立核准确初绑及实际当前绑定/阶段；S未证或旧初绑结果不代现行依据，不能以P CURRENT/经济ACK授依赖新动作，不因此隐去实际对象。PF-37最终实际依赖仍全量锁核，变化退出重备。原经济、真实迟到事实及已证独立路径不因初绑未完被拒收；不反向读S/T、不猜H。

<a id="tracking-evidence"></a>

### J04经济证据与PF-32保护区分

[已获Human认可的J04合同](../strategy/TAKE-PROFIT.md#st-41) 唯一取代原历史H转换。Portfolio仅提供当前可信经济定义/原经济值、可靠更正身份、实际变化范围及必要闭包证据；Strategy以自身原阶段保存的basis/激活/峰值依据比较，作KEEP / NEW_STAGE / END / RESTRICTED决定。实际所需证据为原根/分量/前后定义及可信实际影响（可复用PF-25原更正闭包及原关键依据），不是旧H数值、a/b、历史P曲线或每个旧观察的变换证明。

| 实际证据 | 允许结论 |
| --- | --- |
| 已证无实变 | 原定义及必要影响不变可接续；普通行情/当前BNB、等价修订、兼容A/F/D/r不构成重置依据。 |
| 已证实变且相关责任及新basis核清 | Strategy沿J04原合法路径结束旧阶段，有余TRAILING建立未激活且无H的新阶段；原B/份额/logicalBuy/容量不变。 |
| 仅缺证、影响或责任不明 | 保旧证据/真实限制；不能因现在能计算P或当前状态缺行就重新追踪。 |
| 卖单未结、多partial或费用继续到达 | 原H冻结，真实经济照实应用；提供最终实际闭包前不得解除；阶段效果不自动清人工锁或控制。 |

历史更正只核实际受影响范围及原有必要引用；若无法证明无实变或确证影响，不凭最新revision、同C或旧记录丢失取肯定结论。不为未来可能更正建立永久经济版本库；真实引用/证据须按原责任保留，缺证如实受限。J04阶段可靠提交、同一轮不播种H、后续合法观察、精度及原独立冻结完整保持。

PF-32另需原订单保护数据，不能使用普通ShareEconomicBasis冒充原保护范围。原责任复核需求可读取同一原单准确经济事实：原固定M0/p0/q0及对应原授权/分配身份由Trading真实提供；Portfolio提供该原单实际已实现净收益R_done（PF-23～25）、原保护范围未结转完整Cr含尾量、真实更正闭包与可比收费依据；真实未成交名义qr由Trading实际事实证明，不能从Q/step或free反推。若缺原范围、原固定授权、实际责任、费用或可比归因则UNKNOWN。PF-32内核独立保原整体比较及数量保护，不由普通quoteExit替代、不为旧单另solvePrice、不由新阶段重设M0或原量价；本节只定必要读取/关联字段，实际整单保护调用及取消边界见 [Portfolio/ECONOMICS pf-32](ECONOMICS.md#pf-32)、[Trading/EXECUTION pf32-safety-cancel](../trading/EXECUTION.md#pf32-safety-cancel)、[Trading/EXECUTION tr-13](../trading/EXECUTION.md#tr-13)。不新增第六个方法；若后续实际调用合同不足须报告明确依赖与风险，不强行把原订单评估伪装成份额报价。R05 H01/H02及E05原独立保护保持。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pf-33"></a>

## PF-33 完整正式轮与实际动作经济事实读取

**P04正式用途补充：** BT和SH的原ScopeIdentity/ReadBoundary/DecisionDemand增真实固定ModelBasis（实际固定规则、两费率及记账单位/版本）、真实合法历史位置或实时F/前序及原scope实际epoch；原完整旧份额及轮初资金保持，不从当前费率/规则替换。详见[BT](LIFECYCLE.md#portfolio-backtest-lifecycle)、[SH](LIFECYCLE.md#portfolio-shadow-lifecycle)。

**readRoundBasis(RunScope scope, DecisionDemand demand) → RoundEconomicBasis** — 同一可证经济截面读取实际对象、资金/容量、份额经济、机会事实及必要原责任，供 [ST-47](../strategy/EVALUATION.md#st-47)、[ST-50](../strategy/EVALUATION.md#st-50)、[BUY机会事实](../strategy/BUY.md#opportunity-facts)、[ST-45](../strategy/STOP-LOSS.md#st-45) 等实际路径。非统一授权接口，不修改经济或策略。

### 1. 请求与响应

| DecisionDemand字段 | 类型 / 必要性 |
| --- | --- |
| symbol / use | Symbol、实际用途；必填。FORMAL_ROUND（实际正式轮）、ACTION_RECHECK（原候选/接纳/发送/接管及原责任实际事实复核）、APPLICATION_IMPACT（PF-34之外仅实际选中份额所需补充分量）为逻辑用途，精确原动作与身份必核，非新业务状态。 |
| boundary / originalRef | ReadBoundary请求的真实业务时点/可知边界；正式轮必有原roundKey及合法计划/clockBasis，复核必有原Candidate/request/order/取消等适用原身份及实际动作时点；预览补读绑定原选择/预览上下文。不可任意伪造旧时点或延长候选。 |
| subjectDemand | 正式轮固定实际旧份额全集（不得由调用方筛选），初次可仅需要完整对象与原事实头；补充读取带expectedSubjectIds及原截面依赖；其他用途必须带准确原subject或选中share/原责任范围，不强制扫全运行。 |
| buyDemand | 仅实际需要时：原未来B配置引用/真实新买或已接纳本笔身份、所需资金/容量/风险与OpportunityDemand；正式轮实际轮初本金及必要共同保护仍固定，即使关买仍保BUY_SLOT实际原因。 |
| shareDemands | 按真实旧份额固定卖出配置/原动作的必要量价/成本/规则/费用/W/原责任/变化证据需求；准确shareId、固定依据引用、必要原basisRef（J04实际比较）；调用方状态仅作为受核需求，不作为Portfolio权威。 |
| opportunityDemand | 已启用实际规则所需事实类别、合法now、各准确历史区间/最近值需求、原本笔ownKey/映射；无独立机会需求不读取独有历史/价格事实。 |
| responsibilityDemand | 实际原请求/订单/接管/保护范围及必要真实授权、原映射引用；原订单PF-32仅由实际Trading按原身份读取相应事实，不以当前share自动对应原单。 |
| fixedEvidence / expectedReadEvidence | 已有实际PriceEvidence/PriceDependency、固定输入边界及原截面/成员依赖（后续批次需一致性）；仅适用用途。Market价格准备独立，读取不隐式联网。无前一截面时首次读取核实际边界。 |

| RoundEconomicBasis字段 | 类型 / 实际返回 |
| --- | --- |
| identity / boundary / readEvidence | 共用ScopeIdentity、ReadBoundary、EconomicReadEvidence；准确用途、原动作/范围与原截面。 |
| objectSet | FactPart&lt;Set&lt;ShareId&gt;&gt; + 真实归属/管理范围、原集合修订/覆盖；FORMAL_ROUND必须有完整旧份额集合，其他用途返回准确所需对象且不冒充全轮。 |
| buyFacts | 原轮初可周转本金及分类/原占用/来源证据、实际未来B或原已固定B、容量目标/实际占用及原责任、两层资源资格、适用NAV风险及原因；各自FactPart，不以单一READY/账户free替代。 |
| shares | Map&lt;ShareId, ShareEconomicBasis&gt;，实际请求分量及独立可信性/原因；正式完整读取逐一对应全部objectSet（包括锁/占用/局部UNKNOWN），不因方向或利润条件删对象。 |
| opportunityFacts | 原OpportunityFacts投影（下节），真实需求时提供；实际无需求明确不适用，不伪造全TRUE结果。 |
| responsibilityFacts | 按准确原责任范围的共用ResponsibilityEvidence、ResourceBasis、ClosureEvidence及适用PF-32事实，不保存第二账；源/影响缺证显式。 |
| dependency / availability / reasons | 共用读取证据与实际必要修订、限制范围及局部/整体可用性；只读证明，不授Candidate、接纳或发送。 |

FORMAL_ROUND的对象预读可返回已证完整成员和截面证据，未读取的业务分量标未请求，不能作为完整RoundInput。Strategy依据实际成员批量固定自身每share卖出绑定/状态和当前买入配置，再用同一既有方法补齐实际需求；无需为获得完整集合而先猜所有旧份额当前配置。若预读与补读的实际截面/成员/必要依赖不再一致，重取本次准备；不固定任意历史SQL快照跨轮长期持有，不拼不同截面的分页。Strategy保自身前态、控制和每个对象固定依据，最终构造{BUY_SLOT, EXIT(shareId)...}；Portfolio只返回真实经济对象，绝不替Strategy造Decision或H。

<a id="opportunity-input"></a>

### 2. 真实机会、资金及容量

[PF-15](POSITION.md#pf-15)为事实主定义，[BUY](../strategy/BUY.md#opportunity-facts)为六机会算法主定义。

| OpportunityFacts分量 | 读取规则 |
| --- | --- |
| firstFills / latestFirstFill | 实际logicalBuyId、最早可证正成交业务时点及证据；COOLDOWN/BAR_INTERVAL核最近性（有证无历史才空），CURRENT_BUCKET_MAX含15m桶起点至now，ROLLING_MAX为(now−duration,now]；真实闭合的本运行历史仍计入，不只扫当前持仓。 |
| pendingLogicalBuyIds | 真实已接纳未首成交且仍可能承担有效责任的完整集合；按需包括所有仍有效责任而非只查当前时间窗或交易所可见单。 |
| activeRefs | 每logicalBuy真实余量、适用毛量VWAP、全部有效在途原固定报价及原责任/可信性；partial同时保VWAP与报价，尾量属于真实持仓，多个价格参考按原logicalBuy计笔。 |
| coverage / ownKey / affectedReasons | 各时间/数量/价格集合范围、实际原根/事实/影响、当前合法now、原本笔准确映射与未知原因；最近值/计数可有证等价聚合，但须足以证明集合基数、去重/原本笔及实际边界。 |

首成交时点与业务日、原接纳、ACK及应用时点分离；迟到更早Fill可修正当前真实事实，不能重写旧轮。已证他笔违例等真实独立事实可支持FALSE，否则必要证据不足UNKNOWN，由Strategy计算；不把不可读集合当空。Candidate阶段无实际占位，已接纳本笔仅按有证同一原request/logicalBuy映射排除自己，不能排除同价他笔、把首成交后余在途丢失或重申请容量；最终原本笔例外沿PF-10及J05-3，不由读时自动取得。

轮初资金取本次真实固定边界的已核清可周转本金（PF-08/10），不是总现金/free、盈利、待分类、未来回款或本轮新买后的值。固定后真实回款/新事实立即处理及影响旧依据，不回填轮初本金或让本轮买使用后来回款。新买完整固定B、运行/公共两层资格、实际资产归属、未清责任及占用并集核；纯策略、普通查询及PF-33～37已存依据读取不发起Account资产取证；实际动作资格由Trading按实际依赖取得资产证据，再沿[AC-22](../account/RECOVERY.md#ac-22)和[PortfolioActualResourceApi](CAPITAL.md#actual-resource-api)核最终完整实际资源及缺口，目标容量与真实占用、已接纳本笔、迟到责任独立，保3/2的真实责任，不据容量满撤已合法接纳L3。J09 A-01新配置正整数≥1、拒0；原历史兼容及实际表示保持，实际已接纳及迟到责任不改。PF-19风险锁存/非正及未知按原实际范围限制，不恢复已删日统计/浮亏四项门槛；独立可信卖出不被无关买入限制连带。

<a id="bounded-read"></a>

### 3. 有界一致截面读取（PF-33/34共用）

1. 核调用上下文、实际scope/symbol、原合法时钟/生命周期及实际需求形状；错误身份拒绝，不从裸ID或当前活动周期猜原归属。已发生事实及原合法前序按所属owner处理；本只读调用不自行执行T-ECON或等待所有无关外部来源。REAL、Shadow、BT分别按原边界；模拟已发生合法旧单观察及经济先于正式轮，实际P04细化。
2. 门外准备实际对象和资源集合、必要原证据、已发布Account readImpact（REAL）、Portfolio经济/待交头及适用Market固定证据。只读现有证据，未证范围记录真实原因；不要求网络成功，不能读到Account之后再用不一致的最新Portfolio页面。不同owner逻辑截面与Market时间不伪称全球原子快照。
3. 单次本地有界一致只读视图（候选：同库短寿命read-only一致快照；或分次准确头/对象/覆盖校验的等价实现），批量取成员、原经济、原分配/责任、占用、资金/容量及所需机会事实。稳定原键分批，建议128个对象键/批为实施初值，按实际参数/内存预算调整，不是持仓上限。可用原有证聚合或同一事实一份多引用，不能以最大revision、最新页、分页末页或SQL返回成功证明全集。无业务写、长持共同门或跨网络事务；不建立永久读取快照或强制一巨型SQL。
4. 分次读取携带同一实际成员/边界及相关修订和覆盖证据；若必要集合或头变化/截面不一致，退出本次准备并有界重取（不得忙循环）。可证无关变化不扩大限制；如果整体对象未知/不可完整读取，返回UNAVAILABLE，不给正式轮部分EXIT；如果对象完整但单分量缺证，保该成员/明确PARTIAL及真实局部限制。分批大小只控制查询，不截断真实业务对象，整体超资源或时间预算如实受限。合法轮初/旧对象固定后新到账不插入旧轮，不延长原候选时效。
5. 读取结果保真实不可变内容/可核引用和依赖集合；不让旧缓存或读中最新值覆盖已固定值。每次新动作重新取得其适用事实（时点、用途、价格/源与原责任）；有证相同不可变内容可在本次工作共享，禁止跨scope共享可变经济，不能用读取时刻替原业务时点。
6. 最终ST-49、ST-13、T-ACCEPT/发送前等按原全序核准备好的实际依赖/完整资源/原时效；读时有证不等于最终适用性。Account/Trading前序资源由实际允许方向取得，Portfolio只核自身及允许依赖，不持后序锁反查。REAL共同短门只读必要头/短核，不重新分页、联网、求解或长历史扫描；集合变化退出重取。J05-3完成verifyCurrent具体结果/例外/锁核合同，J06实际执行；未知提交沿原排他、新READ COMMITTED及封迟到核原结果，普通读无权恢复、释放或改账。

数据操作：读原候选portfolio_capital、logical_buy、share、reservation、application、nav及原可靠影响/证据与实际必要来源，不增表。可按scope/share、logicalBuy/原责任、实际首成交时间/覆盖及原根引用组织有界查询；物理索引、事务隔离及计划执行留实施和DATABASE正式迁移，须用实际PG证据验证，不声称N+1已实测消除。普通GET/SSE不取得REAL发送门或调用外部数据准备；原固定引用的释放按实际消费者及未清责任，不提前销毁唯一证据。

### 4. 验收（全部 NOT_EXECUTED）

| 编号及原覆盖 | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| PF-33-T01 · V-01/04/18 X-01/02 | REAL/SHADOW/BT错scope/symbol、同裸ID、已结束REAL、新周期、模拟调用真实Account | 准确隔离，错误拒绝；模拟真实私有调用0，无虚构原归属或真实快照 |
| PF-33-T02 · V-04/10 X-01 | 两旧EXIT不同绑定、新BUY固定配置；锁/占用/关方向 | 全部实际旧对象仍返回，Strategy唯一BUY_SLOT，绑定由自身权威组合，不删受限对象 |
| PF-33-T03 · V-04/18/19 X-01/08 | 已证空全集、缺页、归属/集合未知、读取失败 | 仅已证空可无EXIT；不把部分/失败作完整或空，整体受限 |
| PF-33-T04 · V-04/08/10 X-01/27 | 对象预读后批量补读；中间新增share/更正、同值不同依赖 | 同一真实截面才组合；变化重取，不拼页或插入旧轮，不以最大号证明一致 |
| PF-33-T05 · V-04/06/08 X-01/27 | 轮初本金1000、后到回款500；盈利/待分类与本金 | 旧轮本金仍1000，真实后到处理及当前性影响，不借未来回款、free或盈利 |
| PF-33-T06 · V-06/08 X-27 | 目标2、迟到3/2、已接纳L3、本笔/他笔、新配置target=0及旧值 | 保原容量责任与准确映射、不重占或仅因满撤L3；新配置正整数≥1拒0，旧历史不静默修改，真实不兼容受限 |
| PF-33-T07 · V-06/08/11 X-27 | 公共与运行资金、同资产外单/遗留、L/R有证部分重叠、来源未知 | PF-10两层分别核、并集不双扣/漏扣，未知不猜资格、无关运行不连带 |
| PF-33-T08 · V-03/06 X-06 | firstFill 12:00:10，partial 12:00:25，30s冷却、真实更早迟到、已关闭原历史 | 精确原时点及覆盖，12:00:40才满30s；partial不重启、迟到不重写旧轮 |
| PF-33-T09 · V-03/06 X-06 | 桶起点/滚动左界、相同时间不同逻辑身份、旧窗外仍有效pending | 按准确窗口/身份去重，pending不被历史窗删，不用业务日替机会窗 |
| PF-33-T10 · V-03/06/10 X-06/24 | 同logicalBuy两买2@100/1@110，后笔独立share，部分退出且余买有效 | VWAP=310/3，W分别100/110，持仓及全部在途报价保留，非按价数计笔 |
| PF-33-T11 · V-03/05/06 X-03/06 | ownKey未接纳、已接纳有证映射、同价他笔、未知原结局 | 本笔计一次，无提前预占，不排他笔或猜未知；当前性另核 |
| PF-33-T12 · V-07/10/20 X-24/26 | Q含tail、C历史费缺证、q=0/仅bid缺、未启用止损/价格机会 | 全量成本/尾量保持，缺证不填0；独立观察/执行区分，按需W/VWAP/BNB |
| PF-33-T13 · V-08/11/20 X-27 | T-PAGE后、T-MERGE后待经济、T-ECON后ACK晚、旧ACK晚于新根 | 实际依赖无放行空窗；精确已应用分量独立，不清新pending/其他根 |
| PF-33-T14 · V-05/08/19 X-03/27 | 直收响应归并失败/未知、原状态/限制无法可靠发布、无记录 | 保原可能责任/相关禁写，不把查无/通知当已清；原事实继续处理 |
| PF-33-T15 · V-07/09/10 X-04/30 | 卖T-ACCEPT/可能发送/撤中多Fill、人工锁、终态仍未清费 | 准确原责任与闭包独立，H仍冻；终态/取消ACK不证结清，不重复预占 |
| PF-33-T16 · V-07/10 X-04/24/30 | 可靠成本更正、普通BNB/修订、影响未知、曾建epoch及迟到买 | 提供实际变化/旧新依据，Strategy按J04分类，新epoch不恢复归并，不由P写H |
| PF-33-T17 · V-05/07/10 X-04/24 | PF-32同原订单已实现、准确qr、原Cr/尾量与其他订单收益、H01 | 只返回准确原保护经济事实，不用新share quote代原单，不重定价或授权撤核；缺归因UNKNOWN |
| PF-33-T18 · V-06/10/11/18 X-24/27 | DD锁存、缺NAV、旧原单、独立可信卖/人工/R05 | 实际风险限制新买，独立可信退出保持；不恢复四项已删门槛，不全局READY |
| PF-33-T19 · V-04/18/19 X-01/08/22 | 200旧对象分批、启用需求不同时、共享固定值、整体资源不足 | 完整一致集合优先批读，避免逐份额N+1，不强制巨型SQL；预算不足不截断报完整；实测仍待验 |
| PF-33-T20 · V-04/05/08/19/20 X-01/03/26/27 | 固定输入后新影响/自然到期，读接口、门内再次分页/求解尝试 | 旧依据不得越最终边界；门外准备、短核实际头，不重复大读；读取业务写/外部请求/发撤0 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pf-34"></a>

## PF-34 选中份额应用经济依据读取

**P04正式用途补充：** SH应用明确所选成员依实际P原资本/影响、同一早序scope保护；显示APPLICATION_PAGE不是明确所选集合、也不替原写条件。BT不造应用快照。见[实际页](QUERY.md#simulation-history-query)、[Shadow P合同](LIFECYCLE.md#portfolio-shadow-lifecycle)。

**readApplicationBasis(RunScope scope, Set&lt;ShareId&gt; shares) → ShareApplicationBasis** — 复用PF-33共同经济事实和有界一致读取，支持[ST-12/13](../strategy/APPLICATION.md#application-basis)原应用预览/确认所需准确所选份额；不读取所有旧仓、不重复定义Strategy应用、阶段或止损合同。

### 1. 请求与响应

| 参数 | 类型 / 约束 |
| --- | --- |
| scope | RunScope必填；解析实际固定symbol/归属及原运行身份，与调用者真实上下文核对。BT固定配置不提供运行中改绑，不借此开新应用入口。 |
| shares | Set&lt;ShareId&gt;必填，允许真实空集；准确原本人选中集合，不接受null代空、不以当前页面/所有持仓/同logicalBuy自动扩展；原请求层拒不合法/重复输入，读取按稳定唯一集合。 |

| ShareApplicationBasis字段 | 类型 / 实际语义 |
| --- | --- |
| identity / selectedShareIds / boundary | ScopeIdentity、原选中集合、实际读取边界与EconomicReadEvidence；结果与真实选择一致，空集只核必要运行/选择结构及实际适用共同限制，不扫全仓。 |
| selectedFacts | Map&lt;ShareId, SelectedShareFact&gt;；每个选中ID恰有一项明确有证事实、确证不存在/不适用或UNKNOWN结果，缺证不得静默剔除。无权/错scope拒，不能泄露外部scope资产。 |
| SelectedShareFact | 原身份及买入固定依据、真实存续/余量/归属、shareRevision、共用ShareEconomicBasis实际适用基础分量、原未清买/卖/费用/归属及占用/未知责任、人工logicalBuy锁、ClosureEvidence、必要真实变化/依赖及原因。 |
| actualResponsibilityEvidence | 相关原请求、可靠结局、实际占用/源及待交影响范围；即使原买单可能晚到同logicalBuy也核实际相关范围，不扫无关未选仓；原可靠无责任需完整证据。 |
| economicChangeEvidence / dependency | 当前经济定义及实际变化/闭包依据、适用修订/原证据与真实限制；供Strategy以自身旧阶段/绑定判断J04，P不返回当前或拟新H、不生成epoch。 |
| availability / reasons | 完整选择与每个实际经济分量的可用性/限制，整次是否可确认由Strategy按原应用准入决定，非Portfolio直接授权。 |

原方法签名不带目标策略或价格需求。基础读取仅取选中份额原经济/责任、实际归属/管理及已可靠存在的必要经济定义/证据；不假设所有目标需要W、BNB价格或全套求解。若实际目标需独有量价/规则/变化证据，Strategy在门外按原目标配置和实际所选集合确定需求，复用PF-33同一方法APPLICATION_IMPACT及已有Market合法固定证据补充分量，明确原选中范围及expectedReadEvidence，核同一可证截面；已返回足够证据不额外查询。不得隐式依赖线程局部目标、默认新H、任意第三个参数/重载或第六方法。已存在的原可核W/经济证据可复用；未请求与未证区分，目标实际必要缺证才受限。

### 2. 处理顺序与原应用边界

1. 原应用调用者先按ST-12/13核实际运行/源、PAUSED及可靠原轮封闭、适用恢复和控制；Portfolio只核自身真实身份、份额/经济/原责任，不反向读取Strategy状态或以读取成功证明应用准入。空选无自动旧份额改绑；仍核原新应用自身真实需要，不能将空选冒充全部资产/经济已核清。
2. 批量查准确选中ID的原实际份额/买入依据及相关原责任、费用、原占用及影响头，采用PF-33有界一致读取；相关同logicalBuy/共享资产的未清影响按真实必要范围取得（不是其他无关份额全量读取）。已确证全退出/不可管理、错身份、未清买入/卖出、未知发送/取消、费用/归属/占用不合格如实表达；缺证不猜无。人工锁独立表达，若其他原条件可信允许原合格锁中改绑，不解除锁。
3. 返回完整选择及各自真实经济/变化证据。Strategy自己读取原sellSnapshot、bindingRevision、H/激活/epoch/计划/trigger及控制，按[J04](../strategy/TAKE-PROFIT.md#transition-boundaries)核兼容保留、确证实变新阶段、结束或受限；缺旧状态、损坏、影响不明不得借此清H，普通参数切换保原激活。FIXED↔TRAILING合法阶段切换原规则保持；目标FIXED独立可信路径仍可用，不能因无关H缺证一概拒绝。
4. 原预览组合准确真实源/目的及完整选择、原状态及经济/原责任、当前性及必要Market证据，保持S02 A-01同源同完整配置复用与NO_CHANGE，无实际改绑不重建H/计划或推进代次；不生成实际epoch、转换H、正式止损S、预占或订单。价格/费用需要仅按原真实影响取，不将图表价或当前P冒充历史。新合法阶段成立时后续观察才激活，预览无权播种。
5. 确认前依原预览内容重读/核实际相关依赖；变化、过期或选中任一不合格/UNKNOWN须原整体拒或重预览，不半切、不暗剔除。按原资源全序最终短核原选择、经济/事实/源/影响、实际控制/绑定及必要时效；真正写入由Strategy原ST-13事务（快照、指针、选中绑定、必要阶段/计划失效及原回执）统一提交，Portfolio读取不另起事务。当前性方法见 [PF-37](#pf-37)；COMMIT未知按原应用身份排他/查回执，不因只读重复而重建新阶段。
6. 实际sellSnapshot变化仍独立执行R05 H02适用触发失效/计划核查，原固定S、已生效订单量价及PF-32原目标不变；普通BNB不重算S，J04阶段变化不自动授取消、解锁或交易许可。原买快照/原B、实际成本、原容量及曾管理历史保持；新epoch不恢复旧份额归并资格。未选份额默认不切换、不因新应用覆盖其旧绑定或原请求。普通GET/SSE及预览均业务写0。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原覆盖 | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| PF-34-T01 · V-01/18 X-02 | 空选择、null、真实选中子集、错scope/symbol、BT | 空选择有证不扫全仓；非法拒；不泄他scope，BT无运行中改绑入口 |
| PF-34-T02 · V-01/04/10 X-02/30 | 混选正常、已退出、未知身份、读取缺页 | 每个选择真实结果，整体拒/重预览，不静默剔除、用空或0冒充 |
| PF-34-T03 · V-01/10 X-02/30 | 原买单仍可能到账、费用未知、同logicalBuy相关与独立份额 | 相关原责任限制选中份额；有证无关不扩大，未清不猜可改绑 |
| PF-34-T04 · V-05/07/10 X-03/04/30 | 已接纳卖、发送/取消未知、终态但余责/费用未清 | 不释放/自动撤改单、不切可用子量；原可靠闭包必核 |
| PF-34-T05 · V-01/09/10 X-05/30 | 人工锁且其他条件可信、暂停/恢复待核 | 锁独立保留、合格锁中改绑原路径；实际PAUSED/原轮封闭由Strategy核 |
| PF-34-T06 · V-01/10 X-02/30 | FIXED↔TRAILING、兼容A/F/D/r、旧H损坏、仅普通revision/BNB | 实际阶段按J04，兼容保H；合法新阶段无H；缺证不清零，不以普通变化重置 |
| PF-34-T07 · V-07/10 X-04/30 | C400/H16卖半且可靠闭包；C1003→1005更正确证影响；仅影响未知对照 | P提供真实经济/闭包，S有证新阶段无H而非8/18，未知受限；不丢旧证据 |
| PF-34-T08 · V-01/10 X-02/30 | 旧epoch结束/新阶段、卖出后原买迟到、原状态缺行 | 曾管理历史仍约束归并，缺行不猜从未追踪，新份额绑定沿原合法路径 |
| PF-34-T09 · V-01/04/10 X-02 | S02同源同业务/版本、名称改、NO_CHANGE、明确合格旧份额改绑 | 准确原选择与经济，NO_CHANGE不写H/代次，真正改绑依原快照及回执 |
| PF-34-T10 · V-01/04/10/20 X-02/26/30 | 无目标参数的基础读取，目标需要独有W/价格证据；另选份额不需要 | 仅实际所选基础及必要补读，原截面一致；无关缺值不阻，必要缺证受限，不新增方法 |
| PF-34-T11 · V-04/08/10 X-01/02/27 | 预览后源/绑定、费用/实际责任、经济影响/价格到期 | 实际影响变化重预览/整体拒，已证无关不强求全局头相等，原固定历史不改 |
| PF-34-T12 · V-04/05/19 X-01/02/03 | 确认逐写故障、COMMIT未知、同键重送、原状态变更竞争 | 原应用事务全有全无，查原回执与封迟到，不由读另建epoch或提前发布 |
| PF-34-T13 · V-09/10/20 X-04/26/30 | 真绑定变化、无变化、H01普通BNB、H02有效/失效触发、已有原订单 | 原R05独立语义、原固定S/量价/PF-32保持，未选不动，不借阶段撤核 |
| PF-34-T14 · V-04/18/19 X-02/08/22 | 多选分批、资源上限、同一原选择重读、前台GET/SSE | 一致完整选择或受限，业务写/网络/状态推进0，不持锁等确认、不建预览表 |
| PF-34-T15 · V-08/10/12/13/15 X-04/27/30 | T-ECON先于绑定衔接、原管理证据不足、Shadow/BT固定条件 | 真实资产不丢，未证不发新候选；原owner允许方向、模拟不取REAL门/Account/BNB，BT不造改绑 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pure-calculation"></a>

## 共用纯计算约定（PF-35/36）

沿[原五方法](../strategy/TAKE-PROFIT.md#economic-api)及[PF-26～28](ECONOMICS.md#pf-26)、[PF-29～31](ECONOMICS.md#pf-29)。本节仅定版实际公开类型及调用闭环，公式/求解主定义不搬迁、不重写为第二套。两方法均为同进程纯计算，不读库、网络、当前时钟、可变缓存或其他owner；只消费调用者固定的原事实、实际业务边界、合法价格/收费证据与参数。真实资源预算可限制计算完成，但不改变精确数学结论。调用者门外准备readRoundBasis/readApplicationBasis、Market固定证据及真实原身份；既有可靠原依据仍需最终verifyCurrent等原owner合取检查，不提前授予交易许可。

```java
ExitQuote quoteExit(ShareEconomicBasis basis, PriceEvidence reference);
ProtectionPrice solvePrice(ShareEconomicBasis basis, ProtectionTarget target);
```

### 实际价格用途与条件字段

不新增Market价格用途、不伪造PriceEvidence，不把假设价变成市场成交证据。沿[PRICE实际类型](../market/PRICE.md#price-dto)、[时间证明](../market/PRICE.md#time-proof)、[ST-47](../strategy/EVALUATION.md#st-47)和PF-26/30/31。ShareEconomicBasis复用原固定经济成员；在纯计算调用时以同basisRef关联本次实际动作及不可变计算上下文（逻辑附加字段，不另立第二份经济权威）。

| 计算用途（内部逻辑标签） | 本次价格及必要证据 |
| --- | --- |
| FORMAL_OBSERVATION | REAL严格CURRENT_TRADE真实R、年龄上界小于3s及原合法截取、尾部和质量；Shadow/BT仅合法SIMULATION_REFERENCE、此前已知已完成1s及原栅栏/固定历史钟。reference必有真实适用证据，p=reference.price。不是盘口、K线high/承接close、后来补证或计算假设。 |
| EXECUTION_REFERENCE | REAL适用EXECUTION_BID、模拟合法SIMULATION_REFERENCE；reference必有实际证据，p为该真实参考价。仅预计经济参考，不当正式观察或已固定订单价；实际盘口时效独立待验。 |
| FIXED_PRICE_CHECK | p为准确原拟固定/已固定限价、原固定S或实际有证求解候选，不是市场成交。上下文必有exactPrice、priceOrigin（原动作/计划/请求或实际保护求解及有证网格推导）、准确scope/share及原依据/版本；若本动作依赖真实参考（如PF-30取高），reference必有并核原推导；若原固定价格本身已可靠成立且此项数学评价不需要新的市场参考，则reference条件可空，由真实固定价格证明代其数学输入，不得用null猜价。 |
| SOLVER_EVALUATION | solvePrice内部对实际域中精确tick调用同PF-26/27经济内核；不创建Market PriceEvidence或逐tick调用公开接口/读库。全部实际价格域与收费覆盖必须由固定证据证明。 |

上述是原签名内的C类类型组织：quoteExit的PriceEvidence仅在有真实固定价格来源且无需独立参考的路径允许条件空；ShareEconomicBasis计算上下文绑定真实价格来源与原身份，缺少必要价格证据仍UNKNOWN/REJECTED。reference为空不解除费用/市场/当前性或执行保护，不将假设价包装成CURRENT_TRADE；普通调用者不得任填p冒充有证原动作。实际最终固定请求价由Trading拥有，原S及计划由Strategy拥有；Portfolio只核提供的准确原依据，不能反读私表或自行改价。数学参考可在固定历史证据下重算原值作诊断，不代表现在可交易。若实际调用缺可靠价格来源，不虚构证明，受限并保原责任。

### 共用精确计算、收费及有效金额

复用[PF-26](ECONOMICS.md#pf-26)完整Q/C/q与尾量及[PF-27](ECONOMICS.md#pf-27)真实可达收费族；同一普通原内核输出完整非空覆盖、各情景u_s/V_s及P_s、最不利P、ratio。源价格/数量/费规则和实际推导为无损十进制及ExactRatio，比较、tick/step整数及量化沿[DATABASE](../../03-DATABASE.md#data-semantics)；仅在指定Strategy投影边界decimal-r01（34有效位HALF_EVEN）一次投影，保exact与版本，不反复舍入、不用展示值授保护。模拟独立固定费率及计费单位/版本，真实收费不猜成模拟模型。

PF-28原有效金额规则唯一：由实际固定卖出配置与完整B/C形成T_eff、A_eff/F_eff、D_eff或r、有效L。C类代码组织建议在Portfolio导出的不可变经济值类型内共用PF-28唯一纯派生逻辑（构造/派生值语义，不新增公开服务方法、网络或业务写入口）；Strategy提供原参数、单位、规范化/算法及固定依据引用，取得有效值后作自身判断及构造ProtectionTarget；Portfolio核目标同basis及有证派生内容。不得由调用者随意传低目标或通过第二套独立舍入公式选择目标。common仅提供无业务权威的精确数值/单位基础类型，不放经济公式；Portfolio不引用Strategy配置类。具体Java组织及ArchUnit验证留实施，不新增第六个经济输入方法。

| 实际分支 | 精确规则与保护 |
| --- | --- |
| FIXED | 原单T；金额T×C/B或规范化收益率T×C；M=T_eff>0。不强取F/A/H/W或限制合法高收益率。 |
| TRAILING | 同单位0<F<A，A/F金额按C/B或收益率按C；D金额始终按C/B，比例r一次规范化直接作用于USDT H。M=F_eff>0，不把A、line或H传为订单最低目标；原激活/回吐由Strategy唯一处理。 |
| STOP_PLAN | 独立启用的L，金额按C/B或净亏损比例按C，需实际B/C/Q/q/W可信且正、0<L<C；M=−L，不套T/F。 |
| 人工及原订单 | 人工依法原确认量价及独立保护，不强制自动盈利门槛；已生效原单用PF-32，不以当前新C下的M替代原M0。 |

每个人类百分数仅一次除100；原合法固定依据/版本、单位、规范化值及实际计算输入须可核。只有实际需C/B的换算需要数值B作除数；比例路径不为该换算读取无关B，原身份及止损完整B条件不减。未启用分支不求独有数据。原实质basis变化沿[J04](../strategy/TAKE-PROFIT.md#st-41)核阶段，不将阈值或P计算结果作为重置/激活/恢复许可。

### 资源、复用和原证据

两方法只读固定输入；数学结果与读时可证性、当前性、执行资格及可靠业务提交分别表达。复用仅当实际scope/symbol/share、用途、B/C/Q/q、经济依据及精度、真实规则/价格网格、全部收费情景/价格域、实际价格/目标及原依赖证明均有证等价；同一运行内共享兼容不可变收费/Market证明不代表跨份额共享利润/保护价。可按原实际轮或原动作使用临时局部引用，无全局结果缓存、跨轮可变对象或第二计算账。不为独立无关字段变化重算，但最终核实际必要依赖及自然到期。

PF-29既有单次4096情景求值/区间证明工作单位为C类待验初值，包含最终候选重核、真实每情景/域/分段证明；quoteExit及其被求解复用的内核共享该实际工作计量，另受原动作/计划截止和全程序CPU/内存/精确数值长度预算。不是固定产品价格上限、可持有数量或实测性能；重复调用、分段或嵌套quote不得重置同一次工作预算。可用更小额度，实际不足时RESOURCE_LIMIT，保已证诊断，不截断情景、采样tick、降精度或假报无解；不另起后台长搜索。计算以固定业务时点核证据用途/可知性，真实当前性及自然到期由调用者最终锁核；两纯方法不读取墙钟/新头伪更新原输入。原共同短门内只做必要短核/精确比较，不在门内求解、重做大计算或读取分页。R07随原关键轮、Candidate、计划/请求及必要原回执保存实际值/可复核依据；普通轮不保存完整P/每tick轨迹，不新增保护价或计算结果表。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pf-35"></a>

## PF-35 给定实际价格的公开经济纯计算

**quoteExit(ShareEconomicBasis basis, PriceEvidence reference) → ExitQuote** — [PF-26～28](ECONOMICS.md#pf-26) 的公开调用合同。计算完整份额预计经济，不是实际结算、卖出许可、H状态或旧单整单保护核查。

### 1. 输入/输出

| 输入 | 条件及真实含义 |
| --- | --- |
| basis | 必填原[ShareEconomicBasis](#share-basis)，含准确scope/symbol/share/logicalBuy、实际ReadBoundary、C>0、Q/q及真实step、尾量、必要适用规则、完整收费覆盖/上界及原依赖；B/W等按实际用途需要。q=0/完整成本未证不得造有意义自动退出P。 |
| reference | 按[实际价格用途](#pure-calculation)真实PriceEvidence或FIXED_PRICE_CHECK条件空；实际计算价p、原用途/来源及依赖明确，核非未来、适用时点/覆盖、必要有效性；BNB当前/历史及其它估值不能替代基础资产观察价。 |
| fixed calculation context | 实际原动作、价格用途/来源、固定经济/规则/费用的真实内容和依赖、必要固定价格推导；不接受调用者随意变C/q或任选费分支。实际支付与经济价值依赖独立。 |

| ExitQuote字段 | 类型 / 必要语义 |
| --- | --- |
| identity / basisRef / calculationUse | 原scope/share、实际basis及用途，原动作与可知边界；真实输入对应关系及原依赖。 |
| actualPrice / priceOrigin | 实际精确p（必有才计算）、真实用途/原PriceEvidence或固定价依据及原推导/版本；固定价非Market观察。 |
| quantity / fullBasis | 实际完整Q、全量候选q、tail、完整C的精确值或原可靠引用；B按实际需求；不得将q缩成free或扣减C尾量。 |
| gross / scenarioValues | G=q×p，逐实际ScenarioValue：u_s、BNB原币上界及可信V_s、同情景经济上界、覆盖/适用域/证明及独立支付状态；实际非空完整集合才有完整P。 |
| exactP / ratio / projection | FactPart&lt;ExactRatio&gt;，P为全部适用情景P_s最小值、ratio=P/C；指定Strategy场合才有适用decimal-r01投影（值及版本），保exact。不可用不填0，已知小计不冒完整P。 |
| availability / reasons / restrictions | 共用ResultDisposition及实际范围；分经济可计算、观察相关经济依据及独立执行限制，不判H、Candidate或Trading许可。完整覆盖UNKNOWN/CONFLICT、非法作用域、RESOURCE_LIMIT等真实原因，诊断部分明确标记。 |
| dependency | 精确经济、价格/质量、原收费规则/来源及覆盖、真实原依据、适用期与实际影响引用；后续verifyCurrent核实际依赖，非已获得最终许可。 |

### 2. 实际计算及失败

1. 核固定输入身份、原完整C/Q/q及证据，按真实价格用途解析p，不将缺费/成本/净量/step填0、不将q=0或缩量制造P。数学调用无权重新读原配置、修改原费用、求解器隐式刷新价格或构建H。正式合法观察与独立执行限制分离。
2. PF-27验证覆盖所有实际可达普通、BNB、混合及真实量化/额外费，按真实同情景联合上界计算，不枚举无界Fill组合或拼互斥最差项。估值需适用MK-20 REAL_BNB_EXIT_FEE_CURRENT，年龄上界小于5s，原历史实际费按MK-21原时点；已证无BNB依赖不强取BNB。缺可靠有限上界/计费价格域时整项P未知；P可算但支付能力缺证分别表达，不能以正常回退无证担保支付。
3. 用PF-26同纯内核计算P_s=q×p−u_s−V_s−C，P=min_s P_s及ratio；全量q不能形成合法单的真实限制保留，不为了盈利缩C或尾量。当前预计不写实际Fill/费/现金/NAV，不宣称真实盈利或成交保证。实际结算仍PF-20～25。
4. 返回精确值及实际可证性；复用原PF-28有效金额、适用投影与最终精确比较。调用者按原用途消费，不从可算P自动推出本轮有效H观察、触发或提交。FIXED单T及TRAILING原激活/回吐由Strategy，独立R05合法条件不因无关H/买入缺证阻断。
5. PF-30在有证p_min与合法bid/模拟提交参考取高、向上tick后，以FIXED_PRICE_CHECK重新核该准确p_order完整费用和精确M；若失败不退低价、追更高价、重选目标或缩量。已可靠固定原请求只核原价/量及最新实际适用保护，不重复取高、改价或重领Claim。真实动态filters/支付/原责任、来源、权限、STP及当前性由原执行路径完成。
6. 固定S已建立的H01普通估值变化，可用原S作真实固定价诊断，但P(S)<−L不单独禁止原S执行；不要求为止损取bid或历史建计划价格现在仍满足当前时效。实际新动作必要费用/支付及其它保护仍核。旧订单真实更正按PF-32独立保护，不能用本方法的当前完整份额P作为旧单整单值。

### 3. 功能验收（全部NOT_EXECUTED）

原PF-26～28、30/31算法验收完整继承，以下仅核公开输入/结果、实际跨功能使用及保护边界。

| 编号及原覆盖 | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| PF-35-T01 · V-02/10/18 X-07/24 | REAL真实R、错scope/用途、旧close或bid冒R | 合法输入才有正式观察所需P，非法/缺证不冒观察，准确归属 |
| PF-35-T02 · V-02/05/10/20 X-03/26 | 合法R、bid缺证或过期；参考与固定推导价不同 | 经济观察与执行分离；p_order核真实推导，不以R替bid或套统一TTL |
| PF-35-T03 · V-09/10 X-24/30 | 固定S/原request价、无独立参考，缺真实价格来源或任填价 | 有证FIXED_PRICE_CHECK条件空合法数学输入；缺依据不猜价、不造PriceEvidence或H观察 |
| PF-35-T04 · V-07/10 X-24 | PF-26尾量例、现金成本代C、free缩q、q=0 | 复用完整B/C/Q/q及真实尾量；不造P或缩量；实际结算不同 |
| PF-35-T05 · V-07/10/20 X-24/26 | 普通/BNB/合法混合，互斥上界、零费及UNKNOWN | 原完整非空覆盖、同情景取最不利；不漏/叠互斥、不猜0 |
| PF-35-T06 · V-07/10/20 X-24/26 | BNB当前达到5s、旧历史价冒当前、已证无BNB依赖 | 适用费用估值与原事实分离，必要缺证限制，无关不强取 |
| PF-35-T07 · V-06/07/10 X-24/27 | P可证但支付/实际占用缺证、BNB为0 | 预计P与执行限制各自表达，普通有证路径不因余额0自动禁止 |
| PF-35-T08 · V-05/10 X-24 | PF-28投影并列/显示相等、ExactRatio边界 | 保exact与一次适用投影，最终精确不满足不得放行 |
| PF-35-T09 · V-01/10 X-02/24 | 原T/A/F/D/r/L单位、百分比一次、原B与futureBudget | 共用PF-28精确派生，合法高T不拒，不造隐藏F或重复百分比 |
| PF-35-T10 · V-09/10 X-04/30 | 兼容参数切换、真实成本更正及仅缺证，原H状态 | 只返回经济证据，不写H/重置/激活，J04由Strategy原路径 |
| PF-35-T11 · V-05/10 X-03/24 | PF-29非单调例p_min100、bid100.01 | 实际p_order全情景P0.81低于0.9，限制新接纳，不退价/追价 |
| PF-35-T12 · V-05/08/10 X-03/27 | 已固定请求后bid变、费更正、新头或到期 | 原价量不变，实际当前性另核，旧结果不作新许可 |
| PF-35-T13 · V-09/10/20 X-04/26 | H01原S普通估值超L，当前支付缺证 | 诊断不重价/不单凭超L否决；必要当前保护缺证限制 |
| PF-35-T14 · V-07/09/10 X-04/24 | 同原单R_done/qr/Cr、旧M0与新完整C/P | PF-32独立，普通quote不得冒整单保护或授撤核，原事实/数量保持 |
| PF-35-T15 · V-12/13/18/19 X-07/24 | Shadow/BT固定单位/费率，目标未来秒、真实BNB/盘口 | 固定模拟模型及历史钟，拒错用途/未来，真实调用0 |
| PF-35-T16 · V-04/05/19 X-01/03/08/22 | 同依据复用/错share或fee域、预算耗尽、GET及原关键轮 | 有证等价才复用；缺证/资源不足不截情景；纯计算业务写/网络0，原必要证据保留 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pf-36"></a>

## PF-36 精确最低保护价的公开纯计算

**solvePrice(ShareEconomicBasis basis, ProtectionTarget target) → ProtectionPrice** — 直接复用[PF-29](ECONOMICS.md#pf-29)原有证求解算法，沿[PF-30](ECONOMICS.md#pf-30)止盈执行保护及[PF-31](ECONOMICS.md#pf-31)固定止损S。非定价服务/实际订单接口，不从市场自动找价。

### 1. 输入/输出

| 输入 | 必要性及语义 |
| --- | --- |
| basis | PF-35同完整经济基础，必有准确C/Q/q、实际价格网格/tick/step、原费用完整覆盖与在准确求解域适用的有证函数/上界、实际规则/精度/依赖；STOP_PLAN额外必有可信正B及真实share W，原固定配置/计划实际引用由Strategy提供，不查私表。 |
| ProtectionTarget.kind | PROFIT_FLOOR或STOP_PLAN；前者须真实原FIXED/TRAILING保护来源，后者独立原止损配置，非任意模式/人工/已生效原单重价。 |
| exactThreshold / basisRef | 精确M及同一实际经济basis引用；FIXED=T_eff、TRAILING=F_eff且M>0，STOP_PLAN=−L且0<L<C。 |
| target provenance | 实际固定卖出配置身份及版本、真实参数/单位/规范化与有效值派生证据、适用原动作/候选或原计划建立依据；禁止用line/A/H、新配置覆盖原固定目标或只传显示值。 |
| PriceDomain | 复用PF-29：实际网格原点o、tick t>0、真实域的开闭/正价边界及适用静态规则、完整价格/费用适用域；已证有限域或有证可行候选提供的有限前缀。域证据不足明确原因，不以任意工作上限当市场域。 |

| ProtectionPrice字段 | 类型 / 实际语义 |
| --- | --- |
| identity / basisRef / target | 原scope/share、实际固定经济和目标来源/精确值及用途，保原依赖。 |
| lowestProvenTickPrice / actualQ | 精确有证最低价及原完整q；仅在最小性、实际用途及需满足的静态条件均可靠时作为可用保护价。STOP_PLAN经济最低S已证但后验静态失败，可保诊断经济最低价与明确受限原因，不给可执行价。 |
| domain / minimalityProof | 实际域、网格及开闭、固定费用函数/情景和精确目标，实际采用的PF-29证明路径、已证必要下界、域内更低候选完整排除（精确公式/区间/有界枚举依据等）、最后候选完整证明；不保存永久逐tick日志。 |
| allApplicableScenariosProof | 最终实际价格及q的全情景PF-35精确P_s、费用覆盖及同一域证明；逐一满足原目标（建S时−L），不是对以后普通价格变化或交易支付的保证。 |
| result / restrictions / reasons | 区分PROVEN_MINIMUM、NO_FEASIBLE_PRICE（固定完整实际域确证全无）、STATIC_RESTRICTED（STOP_PLAN后验等实际静态失败）、UNPROVEN（未知、范围未证、RESOURCE_LIMIT、最低未证）、REJECTED（非法输入）。为内部逻辑结果，复用原可用性/Reason，不新增持久状态机；未证无可执行猜价。独立执行/支付/动态限制另表达。 |
| dependency / resourceEvidence | 实际经济、规则、收费、价格域/来源/精度与必要时效，实际证明所消耗工作范围及是否完整；后续原动作最终当前性核，不提供新许可或计算令牌平台。 |

### 2. 有证求解步骤（算法唯一主定义PF-29）

1. 固定原实际basis与同basis目标，核真实份额、原全量q、合法目标、网格与适用域，固定完整收费函数/上界。缺必要证据则UNPROVEN，非法调用REJECTED；不能把未知谓词当FALSE、不能在求解中换有利收费模型。
2. 选择PF-29已经定义的精确路径：有证必要下界与区间排除、完整仿射/分段等价约束、已证单调连续整数域二分、否则真实有限域/已证可行前缀的精确低价顺序检查。只有实际证明适用才能走快路径；严格区间失败才可跳过，等号/UNKNOWN不能跳。前tick失败本身不能证明非单调域全局最小。不重复编写PF-29数学算法；保同一准确网格和精确不等式、价格域、全部情景。无完整有限域且未得已证可行前缀，不宣称无解。
3. 最终核最低候选准确tick及实际全量q的全部情景/精确目标、最低前缀排除证明与适用静态条件。PROFIT_FLOOR可把有证价格相关静态规则组织进实际域，保持q/M，实际动态限制留原执行；STOP_PLAN先在真实网格、0<S<W域内求经济最低价，再对该准确S/q核其他静态filters，不为minNotional、价格范围等额外条件向上选另一个S。W等号排除，原Q/C/B及0<L<C保持。若经济最低S=98.10且q=10、minNotional990，名义981不合格，STATIC_RESTRICTED而非S99；不将有证诊断价当计划。
4. 预算按[共用资源](#pure-calculation)实际4096候选初值及全程序资源/时间限制，快路径及最终检查同计量。无完整证明时UNPROVEN/RESOURCE_LIMIT，区别全域确证无价；不以资源截断当最低、不降低精度/缩量、不重复调用绕过限额。返回真实输入/域/方法/最小性及最终全情景证明，原owner按实际业务保必要证据。
5. PF-30止盈由Trading在原实际Candidate/接纳路径取有证p_min与真实有效bid/模拟提交参考较高值并向上tick，按PF-35再次精确核最终价格所有情景和实际保护；更高价可能失败，失败不回低价、不搜索另高价。原T-ACCEPT后固定原量价、实际授权及原请求继续核，发送未知沿原键，求解结果不自动发单。
6. PF-31 STOP_PLAN只在Strategy原合法正式轮、确认适用止损开启且原计划确证不存在/实质失效并满足原条件时求解；结果由原ST-49事务建立计划/必要事件，不由solvePrice写planId、触发、H、候选或占用。已存在可信固定S不为每次价格/费用普通变化重新调用；需实质失效、真实依赖与原责任可靠核清才按原规则建新计划，旧H02触发适用性独立核。H01保原S/历史建立证明，实际当前支付/规则等仍核，不用新P(S)的普通估值超L作为单独否决。原固定S不得与bid取高或改市价。
7. 旧订单保护及替换分开：R05仅同share准确原自动止盈、有效触发及真实条件性替换可行性，按原固定S/全量q，仅假设有证同一原责任可靠解除，不再占位；未知/不可行不为此盲撤。PF-32原订单整体保护以原M0/p0/q0、同一原单R_done、准确qr及原范围Cr、可比收费与独立数量核查，既不是此求解域，也不为已生效原单另求价。Portfolio实际PF-32内部内核复用PF-26/27的精确算术；J06/J07须明确实际调用/原事务衔接，若现有公开合同不足须报告实质缺口，不伪造第六方法或借普通quote/solve授取消。E05旧周期原禁止新增出口保持。

### 3. 功能验收（全部NOT_EXECUTED）

原PF-29～31及ST-42/45等验收保持，下列只核公开调用、结果与接缝，不重复引入第二求解规则。

| 编号及原覆盖 | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| PF-36-T01 · V-01/10 X-02/24 | FIXED/TRAILING目标同basis、错配置/目标、传A/line或M≤0 | 只T/F精确有效值，真实目标来源可核；不悄悄修目标 |
| PF-36-T02 · V-09/10 X-24 | STOP_PLAN真实W、B/C/Q/q、L0/L≥C、W取logicalBuy均价 | 完整真实依据及0<L<C，非法/缺证受限，W不替换 |
| PF-36-T03 · V-10 X-24 | 网格原点、tick0.01、恰整tick、开闭边界及S=W | 精确整数网格及边界，不多加tick，S严格低于W |
| PF-36-T04 · V-10 X-24 | 多仿射/分段情景及斜率不同、覆盖未证 | 原PF-29有证等价路径，完整交集，不能盲用单比例或略边界 |
| PF-36-T05 · V-10 X-24 | 可证单调连续域与未证单调 | 二分须实际证明，未知不强行二分/用前tick |
| PF-36-T06 · V-10 X-24 | 非单调100.00通过、100.01失败、100.10通过 | 最低100.00，不能凭100.10前tick失败声称最小 |
| PF-36-T07 · V-10 X-24 | 区间排除严格失败/等号、低价未知高价已通过 | 仅可靠失败可排除；未知前缀保UNPROVEN，不换有利模型 |
| PF-36-T08 · V-10/19 X-24 | 有证必要界及有限前缀、全域无价、无完整上界或资源耗尽 | 最低与确证无价/未证明区分，不用工作上限代价格域 |
| PF-36-T09 · V-10/19 X-24/22 | 4096候选预算、嵌套/重试、精确长度及最终复核超预算 | 实际共享预算含全部工作；不足RESOURCE_LIMIT，不绕预算/降精度/猜价 |
| PF-36-T10 · V-09/10 X-24 | PROFIT静态域与STOP经济域，S98.10、minNotional990 | 止盈原合法静态域；STOP后验静态失败，不抬S99 |
| PF-36-T11 · V-09/10 X-24 | PF-31合成980/9.99，S98.10，前tick98.09 | 最低及全情景精确P−19.981/−20.0809证明返回；非执行许可 |
| PF-36-T12 · V-05/10 X-03/24 | p_min100、bid100.01、实际情景非单调或支付/动态不合格 | 原取高后精确重核失败则受限，不另找价、缩量或预占 |
| PF-36-T13 · V-09/10/20 X-04/26 | 已建S普通BNB估值超L、历史建计划证据、当前支付未知 | 原S不求新价，H01普通超L不单独否决；真实必要当前保护核 |
| PF-36-T14 · V-04/09/10 X-01/04/30 | 计划实质失效、原状态未知、有效H02、正式轮COMMIT未知 | 原合法阶段与事务，读/求解不建立计划/触发或播种H，未知查原键 |
| PF-36-T15 · V-07/09/10 X-04/30 | 原止盈同share接管、假设解除/撤中partial、S替换不可行 | 真实条件性替换，未证不盲撤；原可靠结清后新合法轮 |
| PF-36-T16 · V-05/07/09/10 X-03/04/24 | PF-32原M0、真实更正、部分成交、独立数量、E05旧周期 | 原整单及独立撤核保护，不调用solvePrice重价/新增许可，不重发旧单 |
| PF-36-T17 · V-05/08/10/20 X-03/26/27 | 源/收费/规则头新变、自然到期、原依赖不同，门内求解 | 结果固定非最终资格；原最终短核，必要变更门外重取，不改原请求 |
| PF-36-T18 · V-12/13/18/19 X-07/08/22 | 模拟固定费率/量化与历史钟、错真实门/Account、普通GET/SSE | 纯计算及用途隔离、无网络/写/预占/发撤，保必要原证据不建逐tick账 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="pf-37"></a>

## PF-37 原实际经济依赖及当前性核查

**P04正式用途补充：** 模拟固定模型/原费用及实际合法价格/时序与真实P头核当前性；P不以自己的可证经济当前性证明S原轮/控制或T事实、历史槽及资格。原五方法不增加第六经济输入；[BT](LIFECYCLE.md#portfolio-backtest-lifecycle)、[SH](LIFECYCLE.md#portfolio-shadow-lifecycle)。

**verifyCurrent(DecisionDependency dependency) → BasisCheck** — 原[PortfolioDecisionInput](../strategy/TAKE-PROFIT.md#economic-api) 最后一项。沿[SYSTEM全序与交接](../../02-SYSTEM.md#coordination)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[ST-49](../strategy/EVALUATION.md#st-49)、[ST-50](../strategy/EVALUATION.md#st-50) 核原实际动作的Portfolio经济及允许依赖证据是否仍适用；不是重新读全仓、重算正式轮、统一交易许可、风险恢复或授权平台。原PF-33/34固定实际集合/经济事实，PF-35/36纯计算只消费其不可变输入；本功能核已准备的准确依赖，不能回填新值、替换原候选、重新求解或在门内更新H。

### 1. 公开调用及实际输入输出

```java
BasisCheck verifyCurrent(DecisionDependency dependency);
```

Strategy/Trading为原合法动作调用者；Portfolio内部同语义复用原自身资金/经济核查。REAL通过Account公开readImpact、Market公开readHead及Portfolio自身原事实/影响/回执核必要证据；Trading事实经原交付在Portfolio有可靠影响和必要责任投影，Trading作为实际执行owner另核其原请求/事实；Strategy核自身控制、绑定、轮和状态。Portfolio不访问S/T私表、不接收它们私有类型，不反向依赖或认定原执行授权。模拟仅自身scope、固定历史/合法实际处理钟及等价本地顺序，不读Account、真实BNB或取REAL门。

| DecisionDependency实际分量（复用#read-contract类型，不另增公开方法） | 必要语义 |
| --- | --- |
| identity / action / originalRef | 准确ScopeIdentity、subject、实际原动作边界；正式轮原RoundKey/计划，应用原选择/操作，接纳原Candidate或本人原确认，已接纳原request/原映射，取消原cancelOperation/授权类别及原订单（依阶段条件必填）；REAL原账户/environment，BT固定子运行。未知真实关联如实受限，不由调用者裸ID/自报他笔绕过。 |
| fixedInputs / readBoundary | 原PF-33/34实际不可变经济截面、完整成员/选择、原轮初本金、实际必要ShareEconomicBasis/原责任、PF-35/36结果与其精确值/目标/价格用途、实际basisRef及真实原证据（或可核引用）；区分原历史观察、原固定授权与当前动作证据，计算失败不得当作合格准备。 |
| requiredParts / resources | 实际需核的分量/结论及其准确对象集合、资产/账户/运行/份额/原根及相关原责任、可证覆盖和必要资源全序；依真实动作、配置及不可变输入由各owner确定，不允许调用者任意删依赖。FORMAL_ROUND必须全成员、APPLICATION完整实际选择、ACTION_RECHECK准确原责任；无关字段可不请求，必要但缺证不算不适用。 |
| expectedEvidence | 各分量原真实值/引用、所依赖经济定义/归属/数量/成本/资金类别/占用/容量/风险/事实与影响/准确消费修订、覆盖/未解范围；适用源规则/费用及价格依赖；已表达局部UNKNOWN/限制及相应原因，不能只传最大revision或摘要hash。 |
| sourceAndMarket | REAL实际Account来源/影响/原覆盖引用及PF-02待应用范围；实际PriceDependency/qualityRevision、用途/目标/原截取/时钟证明/validUntil（可证时）；历史值原目标、当前值实际使用时点分别；固定假设价有真实来源但不伪造Market头；模拟原固定模型/证据及历史位置。 |
| ownReservationEvidence | 仅适用已可靠接纳本笔的有证原映射、原预占/容量原身份、实际未消费责任和原与当前对应分量/占用并集证据、原接纳结果及实际修订；不能仅传ownReservationIncluded=true。新接纳无此既成事实；未知不猜。 |
| boundaryContext | 原合法执行阶段、实际核查时点/时钟与适用期限、所属原事务/当前持有的必要资源及门外已准备头；由后端原实际路径可信提供，不能由请求参数指定虚假持锁或过去时点。前序资源保护/原控制/绑定/Trading事实由实际owner提供证据并独立合取，非Portfolio接管；纯诊断与最终事务核查明确区分。 |

| BasisCheck逻辑字段 | 必须结果 |
| --- | --- |
| identity / checkedBoundary | 本次准确原动作/scope/subject/原依赖与实际核查边界，是否仅诊断或属于实际原短事务最终核查；不返回新交易令牌或未来有效期承诺。 |
| parts / coverage | 每项实际必要分量的原/当前证据或准确引用、作用范围、适用性、真实变化/未解及Reason；已证不适用与未知区分，保原局部限制的真实语义，不把全部返回变成READY。 |
| verdict | CURRENT（实际要求复用的经济依据在本边界仍有证适用）、STALE_INPUT（已证原必要依据失效/变化需重新准备）、UNKNOWN（必要证据/覆盖/真实影响、资源或原结果不能核证）、REJECTED（非法身份/动作/形状）；逻辑分类复用原Reason/可用性，不新增持久状态机。已知失败可表达拒绝理由，仍保未知及实际责任；CURRENT不是交易条件TRUE或全账户核清。 |
| affectedScope / resourceCheck | 实际受影响原对象/根/分量、必须退出重取的集合/依据，以及有证无关或可保持的事实；未知范围保守，不按symbol或任意最新头缩小。 |
| ownReservationIncluded / applicableDependency | 仅充分证明原本笔例外才返回对应证据及本次派生适用依据（新不可变引用，原历史不改）；无例外不造新状态。CURRENT必须对应本次真实检查，而不是旧核查结果可跨动作缓存。 |
| reasons / originalResponsibility | 原限制/未知及真实需要查核的原身份/回执引用；不是执行、取消或释放回执，不承担原恢复写入。 |

CURRENT的含义是准备好的**实际事实及其已表达限制仍适用**，不表示准备中的每个分量都AVAILABLE。例：原正式轮已准确固定完整对象及某份额费用UNKNOWN并合法计算出其受限Decision；最终有证该缺证范围及其他所用依据均未变，可以提交原完整轮及独立合格结果，不由CURRENT授该份额卖资格。若实际动作必须有正向经济结论，则对应必要分量本身未证仍不得通过；未证原结构/成员/当前限制仍有效亦UNKNOWN，不以同一个UNKNOWN标签或旧缓存证明当前性。需要新计算时不得在短门删Candidate、替换成SKIP/UNKNOWN或部分提交伪完整轮。

<a id="current-scope"></a>

### 2. 实际必要依赖与作用范围

| 实际动作 | 核查必须覆盖（非一律取所有分量） |
| --- | --- |
| ST-49正式轮 | 原完整旧对象/归属、轮初资金及实际使用的容量/机会/风险、每对象所用经济/费用/量价/影响及必要状态衔接；Strategy核实际计划、整轮subjects/Decision同集、控制/各自绑定/前态及原Market输入。已知局部限制可原样保留；整体结构或必要输入失效不得提交旧计算。 |
| ST-13应用/改绑 | 原准确完整选择、实际必要份额、经济/相关买卖责任闭包、独立人工锁及适用源/影响；Strategy核PAUSED、原轮封闭、原目标/版本、预览期限/绑定、J04阶段及R05影响。空选择不扫全仓；无关未选仍保持原绑定。 |
| 新自动买入接纳 | 原可靠Candidate、原轮初足额B与原适用机会/容量依据、当前两层资金/来源/占用并集、真实预算配置依赖、容量新资格、实际风险、全量实际费用/支付及真实规则；Trading核原机会当前复核、控制/确认、原实际ask及最终量价、STP等；无本笔已预占例外。 |
| 新自动退出接纳 | 准确原份额完整Q/C/q、原归属/占用、已证原经济/价/费用/目标及实际全量保护，原策略绑定/触发/时效；FIXED T、TRAILING F，STOP_LOSS固定S/H01/H02分别核；不为独立路径强取无关H/买入依据。 |
| 已可靠接纳、尚未越真实发送H/模拟可靠建单 | 既有原请求、固定量价、实际唯一预占、原本笔/真实未清资源、原当前保护与实际资格，容量不重新申请；有证本笔例外仅按第4节。不将已接纳当已发；新来源/费/实际变化不能凭旧通过跳过。 |
| 原接管/安全撤核/本人准确单撤 | 分别核实际原授权及原责任、相关经济/来源/影响、取消对象及必要时效；R05条件性替换不是真实预占，PF-32确证失效不等同取消许可，本人单撤不套T/F或新买B；Trading核各自授权、客观禁写及原取消身份，E05原限制。 |
| 独立遗留本人SELL/RETURN/单撤/未H取消 | 精确独立目标及原操作/请求身份、实际独立归属/保护集合、P实际资源与适用A证据、真实未清/未应用范围、适用当前性。SELL初次接纳不使用旧run/share/容量/S或成本求解；已接纳H复核同一原预占，实际合法费用/量价/规则/权限等按TR-10。RETURN按PF-44整笔已核清、真实前后归属及实际公共影响，无新交易许可。准确单撤/未H取消只核各自真实必要范围及原客观安全，不借无关缺证阻独立有证动作；原固定R只依原本人ADJUST/COMPLETE。 |
| 已发生事实、历史查询 | 原事实/实际经济/原未知责任独立可靠处理；不以旧资格失效拒收迟到Fill或重写真实历史。普通查询不调用最终核查写路径、不开门、不触发恢复或发撤。 |

真实资源由实际共同保护和所有依赖共同确定；公共USDT/BNB及其他同资产相关外单、独立遗留资产与订单、真实未反映负担及未知归属可跨symbol/运行影响，不能按每运行独立而遗漏公共层。Scope隔离保证事实不混入，非公共安全隔离证明。必要新资源、成员或覆盖边界变化先退出重取，即使当前数值相同、数量恰好相等或hash相同也不据此证明原先后/依赖仍适用。已证无关根、资产、历史范围或字段变化不机械令所有动作失败。没有证据缩小影响时保护实际可能范围；不以缺证伪造全局停止用户开关，也不以独立可证结论绕过共同缺证。

<a id="handoff-currentness"></a>

### 3. 跨owner待交及实际时效

| 可靠阶段/变化 | 核查处理 |
| --- | --- |
| Account T-PAGE先可靠、T-MERGE尚未消费 | REAL适用readImpact核源头及必要覆盖/未清影响，旧依赖即受限；Portfolio旧正常值仍可作历史，不待通知或后台消费才限制。 |
| T-MERGE可靠、Account ACK前/后、T-ECON尚未应用 | TR-03经PF-02同事务保存自身影响，原事实与影响全有全无；Portfolio按实际根/修订/责任范围保护旧资格。旧Account ACK不清P影响。 |
| T-ECON可靠应用、经济ACK延迟 | 准确回执及consumedRevision证明本根对应已应用分量；若其余必要依赖均可信，不因运输ACK晚一概冻结。未解费用/来源、后继新修订、其他根仍保护；一个APPLIED不证全清。 |
| 真实后继更正/迟到事实、未知范围或直收归并失败 | PF-25完整实际后继闭包及PF-02必要影响先保护；无证缩范围保守，直收失败/未知保原可能责任及客观限制，不以未落库查无认定无事。不能可靠保护时停止依赖新增动作；真实事实照存。 |
| 普通新行情/质量失效/可靠历史更正 | MK-22按实际用途/依赖范围、原值及适用头判断，不用最新值替原观察；真正必要失效先发布，后到原边界不可沿旧依据；已证仍适用或无关继续。 |
| 自然到期/未知时钟 | 即使无消息、revision不变、无计时任务也核真实时效；不能证明必要实际合法时点则受限，不借旧轮evaluationAt或调用开始时刻越界。 |

源运输ACK与业务责任独立，[PF-02/03](ECONOMICS.md#pf-02)、[TR-03/04](../trading/FACTS.md#tr-03)、[AC-01](../account/SOURCE.md#ac-01) 原回执、known/final、准确实际消费范围保持；Portfolio不扫描Trading私表补事实，不用全局pending数或较大revision代替实际原根及影响证据。必要Account readImpact及readAccountEvidence仅取已存证据，在P私锁之前准备；实际交易在T外层按AC-03/22及PortfolioActualResourceApi全序锁核；Trading直收须经现有T-MERGE/登记影响，不能靠另一个当前性扫描平台补空窗。

[MK-22价格短门](../market/PRICE.md#price-interlock) 与[PRICE时效](../market/PRICE.md#time-proof)保持：REAL CURRENT_TRADE最坏年龄严格小于3s，预计BNB当前费值严格小于5s，执行ask/bid各自真实适用政策待验，不统一套TTL；历史实际费按原目标合法最近价和最坏年龄≤60s及真实覆盖/同刻证明，历史证据不会因现在墙钟较晚自动过期，另核可靠更正和适用质量。当前BNB价不能重估旧历史费。原固定S/原授权历史建计划证据与当前新动作实际必要费用/支付分别核。LIVE Candidate最迟下一原计划评估点严格前，漏轮不延期、等于边界不合格；BT按固定历史位置/阶段、Shadow合法实际处理栅栏，不能用机器墙钟假过期/复活或读取未来秒。普通新价如原政策证明历史固定观察仍适用，可保其事实；实际新动作所需当前价格自然到期不得沿旧资格继续。

<a id="own-reservation"></a>

### 4. ownReservationIncluded：本笔原预占例外

原[PF-10](CAPITAL.md#pf-10)、[PF-12/13](POSITION.md#pf-12)、[BUY本笔身份](../strategy/BUY.md#opportunity-own-key) 及[ST-50](../strategy/EVALUATION.md#candidate-currentness)保持。此例外不改变原事实、不增加资金或容量、不延长候选，仅对真实已经可靠接纳的原本笔派生本次适用证据。

1. 真正新接纳：从真实完整当前占用/容量集合及原轮初B核新需求；仅拟Candidate身份无真实预占/容量，不能把自己从他笔集合排除或预先造logicalBuy。原接纳同事务原请求、唯一预占、适用新logicalBuy/容量与回执，可靠后才成立。
2. 已接纳：核准确scope/candidateId或本人原操作→原request/intent→唯一reservation及适用logicalBuy/share、资产/归属/原固定B或卖出量价、可靠原T-ACCEPT结果。确证存在且本笔原未消费/未解除覆盖足额、实际原资源与其他责任均可证；已消费部分不能加回，实际超预占照存。单一reservationId、余额差相等、调用方布尔标记不能证明同一笔。
3. 以PF-10两层同一实际资产占用并集原公式O=L+R−I+D分别核当前真实责任，其中I为准确同责任已证重合。不得从free重复扣locked，不能无证加回整个B或双加本地预占与交易所锁定。仅实际本笔对应的未清资源可以在核其自身资格时按原语义计一次；不改变实际可用余额、账本、原预占或他笔可用量，不创建第二预占。
4. 只有对本次所需依赖的**唯一有证变化为本笔预占所致**、原事实与实际数值结论、其他所有适用依赖/原保护仍成立时，才派生ownReservationIncluded适用依据，保原与当前修订、真实变化分量、准确本笔映射及实际资源证据，供原边界最终核。若同时有相关其他费/价格/真实经济/风险/归属/责任变化，必须门外按实际最新合法依据复核；不能用本笔例外掩盖该变化。已证无关变化按第2节独立处理，不将其混为本笔预占。
5. 已可靠接纳的原logicalBuy已占一次容量；后续真实迟到责任导致3/2、target降低或已首成多share不为本笔重新申请新槽，容量满不单独撤销该已接纳原责任。新的相关事实仍需实际当前性/资金/机会/控制/费用等复核；这不是ownReservationIncluded放行所有变化。原六机会准确当前复核按PF-15/BUY原集合运算，排除有证同一本笔而非所有pending/同价他笔，已首成余在途不丢。J09 A-01新配置正整数≥1；原本笔/迟到责任及实际表示、历史兼容保持。
6. 原映射、结局、占用/释放或重合不明时UNKNOWN保可能责任，沿原键查证；不创建新request/ownKey、不猜未占位、不释放原占用或重领Claim/Permit。原历史Candidate、原B、原轮初事实及已固定量价不改；复核只返回派生适用依据，不给独立交易许可。

合成接口级算例（非账户实测）：同一已证资源total=1500、他笔占用100、原真实新接纳1000的B可靠建立唯一R=1000且无其他变化，则可供新动作的剩余为400，本笔已承诺1000应按自身真实未清需求核而非再从400扣1000；仍须核公共/运行两层及全部其他保护。若另有可靠新费/外部占用，则原“唯一变化”例外不成立，即使最终余额数字碰巧相同也需实际重核。原先确证部分重合的L=400、R=1000、I=200、D=50时O=1250，可用上界250；不能算1450或将整笔B无条件加回。该例不授权额外1000、不对实际市场余额推论。

<a id="protection-currentness"></a>

### 5. J04阶段、固定S及PF-32独立保护

| 接缝 | 本方法核的事实及禁止结果 |
| --- | --- |
| J04 H阶段 | PF-33/34经济定义、可靠更正影响/闭包、原实际scope/share/相关责任依赖；Strategy另核旧epoch/状态/绑定/真实前态及原阶段效果。只确证实变或可靠更正确切影响且相关责任核清，沿原合法事务建未激活无H新阶段；普通BNB/行情、仅revision变化、缺证、解锁/重启、未清partial不重置，独立冻结不清。旧候选/旧next依赖先失效，不能等待S写新epoch才阻旧资格。 |
| H01固定S及H02有效触发 | 区分历史建计划依据、原真实S/授权和当前动作所需证据。普通已覆盖费用估值使P(S)<−L不单独使S/触发失效；实质成本/数量/适用规则及真实绑定/控制变化按R05核，不能以无关H缺证连带阻独立可信止损。有效H02不再要求触价；旧候选仍核时效，关买不单独失效触发，实际失效后不复活。 |
| PF-32原整体保护 | 原M0及p0/q0、实际同原订单R_done、真实未成交qr、原范围Cr/尾量、可靠更正完整闭包与可比收费、独立数量和原责任；核已准备结论及其实际依赖，不用当前新份额C/P、当前T/F/H或新S替代旧授权。仅确证原经济或独立数量保护失效才有原独立安全撤核证据；UNKNOWN不等失效，普通波动/partial/新目标不授权撤改。qr=0且无有效未成交取消对象不发取消；原费用/经济未清仍保。 |
| R05接管/独立安全撤核/本人单撤 | 各自原授权、准确单张/原责任及实际当前条件；R05需同share原自动止盈、有效触发及有证条件性替换可行，不再预占，原取消/闭包后新合法轮；PF-32独立授权不因暂停/关卖/锁自动取消或取得，不要求替换证明/新Candidate；本人单撤不套新盈利目标。客观禁写及真实取消权限、原键/一次发送/未知保护共同保持。E05遗留原责任不新增自动出口。 |

PF-32公开接缝的实际组织（C类，沿既有PF-33责任读取而非第六方法）：Trading在原可靠更正/原独立保护核查动作的门外，通过readRoundBasis(ACTION_RECHECK)的实际responsibilityDemand提供准确OriginalProtection（原身份、原授权及M0/p0/q0）、自身已证原订单/Fill覆盖及qr、实际更正与所需保护证据引用；仅该真实用途可明确请求同一responsibilityFacts的FactPart&lt;ProtectionAssessment&gt;经济推导。Portfolio先按PF-33固定一致的必要经济/原责任分量，再在门外显式使用PF-32内部prepareOriginalProtectionBasis/evaluateOriginalProtection及PF-26/27唯一精确数学内核，返回有证的同一原单R_done/Cr/各情景、P_order、独立数量结论、可比归因、实际依赖/未解范围。此为已有只读经济事实投影的按需派生，不是隐式solvePrice、普通页面读时计算、独立服务、第二利润账或新增执行授权。不得将调用者提交的任意M0/qr当事实；必须核原有证身份和可靠事实，实际缺证保UNKNOWN。前置读取、准备、预算不足或需更新事实时只限原实际依赖，不在verifyCurrent最终短门重算PF-32或历史闭包。Trading最终独立核自身原事实/未成交取消对象、确证失效及取消许可。J06/J07实际调用、交易授权及回执写入/取消时序，J08真实规则/来源和工程验证仍开放；若实际证明此投影不能可靠承接原事实，相关路径不得放行并报告技术缺口，不新增接口绕过。

<a id="current-transaction"></a>

### 6. 共同短门、原事务及未知恢复

1. 原owner门外完成PF-33/34有界一致读取及必要Market/Account已有合法证据、PF-35/36精确纯计算和原机会/保护准备，固定实际原身份/集合、全部所用分量及原实际控制/执行/时钟依赖；若原可靠结果可能已存在，先按所属原操作核身份，不用新计算覆盖历史。
2. 最终核查参加所属原事务/原短操作。REAL按SYSTEM原全序：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→适用Trading请求/事实→Portfolio公共及运行资本（同层稳定身份序）→logicalBuy/share/application/flow。Strategy只能沿允许方向由Portfolio公开参与Account及自身资源核查，Trading实际事实以已可靠P影响/必要原发布栅栏及调用方真实owner核，不引入Strategy→Trading或Portfolio→Trading。Trading原执行路径组织自己的前序锁/控制等；不能让verifyCurrent先拿后序锁再调用Account/Trading获取前序。模拟用自身scope等价顺序、无真实门。普通诊断不争用真实发送门。
3. 在真实需要的原资源/发布保护下，以适用新的READ COMMITTED视图核已准备的准确资源集合、原依赖头/消费/覆盖/实际值及作用范围，Market只读已发布实际适用头/时间政策并核真实边界时效。若集合/相关修订/实际证据需重新准备或不能在有界短核中证明，退出原操作按实际范围重取；不在门内联网、历史分页、全仓扫描、费用大算、求解或重新计算H。依赖相同且所有必要头及合法时效可证时仅核头/必要短比较；等价无关变化需实际证据，不用“最大revision一致”替代。
4. BasisCheck返回时只证明该实际边界事实；必须由原owner在同一受保护实际路径合取自身全部许可并完成原可靠原子提交或实际出口边界。不能把门外诊断CURRENT或释放锁后的结果当许可。ST-49原整轮状态/阶段/计划/候选/进度同提交，ST-13绑定/必要状态/回执同提交，T-ACCEPT原请求/预占/容量及回执同提交；T-CLAIM/实际发送H按原N1真实顺序，实际资格在不可撤回发送边界仍核（见 [TR-08](../trading/EXECUTION.md#tr-08)，不由verifyCurrent持有Permit或另造事务）。新源/影响/失效先成立则后到原依赖不可越界；原合法H先发生保可能已发责任。实际线性化、短门时钟/COMMIT及多JVM/故障必须有工程证据，不能用事务开始时刻或本地互斥自动证明。
5. 原操作真实结果未知由所属原轮/应用/接纳/Claim/取消/T-ECON等路径限制相关新动作，取得原写相同原操作及受影响资源排他、等待旧事务结束、新RC查完整实际原效果/回执。可靠同键同内容复用，异内容冲突；只有证未生效且封闭全部旧迟到路径才能沿原键合法续办；锁/DB不可得、结果缺证保原责任，查无/404/超时/旧ACK不是未发生。verifyCurrent只返回准确UNKNOWN/Reason及需要查原身份，不自行执行恢复写、不重领Permit/Claim、不另键重发/释放或更新原历史。已发生真实事实/经济继续。
6. 不为核查建立持久dependency表、全局revision、失效广播、预占仲裁器或通用授权令牌。复用原事实/资本/份额/应用/影响头、Account/Market证据及原动作引用；普通局部结果不持久化。实际必要原值/证据、精确派生及原回执随原合法关键轮、应用/计划、请求、保护及取消证据保存，安全留存/释放依R07/E05/J09及真实防重/恢复依赖。C类实现优先按资源集合组织批量头核、稳定索引及普通模块内部值类型；真实锁查询次数、隔离、覆盖、资源/短门耗时及故障D类待验，不能强制一条SQL或持久缓存代替正确性。

### 7. 功能验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| PF-37-T01 · V-01/04/18 X-01/02 | 错scope/symbol/account、同裸ID、旧REAL/BT父任务、缺原身份 | REJECTED/UNKNOWN真实范围；不跨运行/泄露或取得旧周期新动作资格 |
| PF-37-T02 · V-04/08/10 X-01/27 | 同值/最大revision相同但原根或分量/覆盖变、确证无关变化 | 核真实依赖/证据；必要失效不沿旧值，充分无关可保持 |
| PF-37-T03 · V-04/18/19 X-01/08 | 原完整EXIT含锁/占用、后来成员新增/缺页/归属未证 | 完整结构证据必核；必要变化退出重取、不截断或插入旧轮 |
| PF-37-T04 · V-04/10/18 X-01/08 | 原已合法表达局部UNKNOWN与最终新增缺证/原整体未知 | 前者有证未变可随完整原轮保真实限制，后者不得门内降格或部分提交；CURRENT非许可 |
| PF-37-T05 · V-01/04/10 X-02/30 | 实际选中集合、空选、预览后责任/源/绑定变及无关未选 | 真实选择/依赖核、整体拒或重预览；不扫/改未选，不借空选全局放行 |
| PF-37-T06 · V-06/08/11 X-27 | 同公共资产他运行/外单/遗留，范围未知与有证无关 | 两层实际资源及真实影响，未知保守、有证无关独立，不按symbol漏保护 |
| PF-37-T07 · V-05/08/11 X-03/27 | T-PAGE先可靠、T-MERGE前争新动作 | Account适用影响立即限制旧依据，不等通知/经济 |
| PF-37-T08 · V-07/08 X-27 | 直收T-MERGE与PF-02登记失败/未知，ACK前/后尚未T-ECON | 同事务、无放行空窗；原可能责任保持，不凭查无无影响 |
| PF-37-T09 · V-07/08/10 X-27 | T-ECON已可靠应用且ACK晚、仅部分应用、旧ACK晚于新修订/他根 | 准确消费分量独立、未解保持，不全局冻结或清新pending |
| PF-37-T10 · V-02/05/20 X-03/26 | 真实R达到3s、BNB达到5s、盘口政策未知、无新消息 | 严格原用途及时效，必要到期/未知受限，不猜统一TTL或读时新写 |
| PF-37-T11 · V-07/10/20 X-24/26 | 历史费证据原目标≤60s且当前时间已久、可靠更正/质量头失效 | 历史年龄按原目标，另核实际当前修订；不以当前价补历史或冒原观察 |
| PF-37-T12 · V-04/05/09/15 X-03/05/18 | 下一计划点等值/漏轮、暂停重开/原代次、Shadow栅栏/BT历史钟 | 原时效/控制由owner合取，旧Candidate不复活/延期，模拟不套墙钟 |
| PF-37-T13 · V-04/06/08 X-01/27 | 轮初1000后到回款500，当前资金新变，风险锁存 | 原轮初不回填、真实后到照实应用，必要资格重核，独立退出不被无关买入限制 |
| PF-37-T14 · V-03/05/06 X-03/06 | 未接纳ownKey、真正新接纳，已接纳有证原映射、同价他笔 | 新接纳无本笔既成预占，原本笔一次，不能自报他笔或提前占位 |
| PF-37-T15 · V-05/06/08 X-03/06/27 | total1500、他笔100、本笔原唯一预占1000，唯一真实变化本笔 | 剩余400不重复扣本笔1000；原真实覆盖及两层其它保护仍核，派生依据不改变历史 |
| PF-37-T16 · V-06/08 X-27 | L400/R1000/I200/D50；重合未知、已消费分量、相关新增费/flow | O1250、上界250；不双扣/无证加回、相关其他变化不得走本笔例外 |
| PF-37-T17 · V-03/05/06/08 X-03/06/27 | 目标2真实迟到3/2、L3已接纳、容量降低、新配置targetCapacity=0 | 已接纳不重新申请或仅因满撤销，相关新事实及机会仍核；新配置拒0、最小1，不静默改历史，实际表示待验 |
| PF-37-T18 · V-05/08/19 X-03/27 | 原接纳/预占映射或释放未知、同键异内容、旧查无 | UNKNOWN原可能责任保留，查原操作，不换键、猜未占或重领 |
| PF-37-T19 · V-07/10 X-04/24/30 | J04真实更正确证实变、未清partial、普通BNB/revision、影响未知 | 旧依赖及时限制，可靠闭包才新阶段，缺证不重置；原锁/容量/订单保持 |
| PF-37-T20 · V-04/07/10/19 X-01/04/30 | 新阶段准备后又有经济影响、旧epoch迟到、COMMIT未知 | 旧next不覆盖，原阶段效果恰一次/原事务，未知不播种或解锁 |
| PF-37-T21 · V-09/10/20 X-04/26/30 | H01普通估值超L、当前必要支付缺证、H02回升/原控制或实质变化 | 保原S及适用触发，普通超L非单独否决；必要当前保护/真实失效仍核 |
| PF-37-T22 · V-07/09/10 X-04/24/30 | PF-32可靠更正，R_done/qr/Cr同原单、独立数量；普通变化与UNKNOWN | 原整体精确保护证据及独立数量，未知不冒失效，普通quote不替整单、不重价/授撤 |
| PF-37-T23 · V-05/07/09/17 X-03/04 | R05替换不可行、PF-32确证失效、本人单撤、撤中Fill及旧REAL遗留 | 三类授权独立，真原责任/客观禁写、未清不释放，E05不复活旧周期或增加自动出口；独立本人准确单撤按TR-25原条件 |
| PF-37-T24 · V-04/05/08/19 X-01/03/27 | 原共同全序、前序锁未取/集合变、门内分页/求解、两运行竞争 | 退出重取、不逆序补锁，不引入S→T/P→T、门外准备及实际短核；原事务全成全败 |
| PF-37-T25 · V-04/05/08/19/20 X-01/03/26/27 | 新失效先于T-ACCEPT/H、H先、锁释放后拿旧CURRENT、COMMIT耗时跨时效 | 实际边界合取，不越旧资格；H先保原责任；不能证明先后受限/按原键核，不以时间猜结果 |
| PF-37-T26 · V-04/05/08/19 X-01/03/08 | 原轮/应用/接纳/取消/Claim写点失败或ACK未知、旧worker迟到 | 原排他后新RC核完整结果、封迟到才续；verifyCurrent无恢复写/额外提交/重发/释放 |
| PF-37-T27 · V-12/13/15/18/19 X-07/08/22 | REAL/Shadow/BT固定依据、普通GET/SSE、诊断核查、旧历史清理 | 模拟无真实门/Account，普通读不启动最终门/恢复/行情，保必要原引用及隔离，无新表 |
| PF-37-T28 · V-04/07/10/19 X-01/04/24/27 | 现有ACTION_RECHECK显式PF-32原责任派生、错原M0/qr/范围、费用域未知或资源不足 | Portfolio按PF-32内核门外按需派生，原单独立证据及当前性；不足UNKNOWN，无新方法/隐式全历史扫描或撤单 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="joint-closure"></a>

## J05 整体联合收口

### 五方法纵向调用闭环（设计合同）

| 原实际路径 | 输入→计算→最终依赖核查 | 原唯一写入/执行owner |
| --- | --- | --- |
| 正式轮BUY_SLOT及全部EXIT | PF-33完整一致对象/原轮初/机会/份额与按需Market固定值→Strategy原组件及PF-35、适用PF-36→PF-37与Strategy自身对象/前态/控制/Market最终核 | Strategy ST-49原整轮一次提交；局部真实缺证保原完整Decision，整体未证不造轮 |
| 应用/明确旧份额改绑 | PF-34准确选择，必要PF-33按同一截面补分量→Strategy实际目标及J04/R05影响→PF-37、原预览/绑定/控制/期限 | Strategy ST-13原操作原子；不为预览求解正式S或产生epoch |
| 新自动买入/卖出接纳 | 原可靠Candidate→PF-33实际当前需求、原机会复核/必要价格→卖出PF-36最低保护及PF-35实际固定价精确复核→PF-37+各owner原保护 | Trading T-ACCEPT与Portfolio唯一预占/容量同事务；原请求量价不由P重写 |
| 已接纳后的真实发送或模拟建单 | 原固定请求及有证本笔→实际PF-33必要依据/原价保护（H01例外）→PF-37与Strategy/Trading/Account/Market适用最终核 | Trading原N1/共同模拟；不重复预占、容量、不另键/重领 |
| H阶段、固定S及原R05接管 | PF-33/34真实变化/闭包、适用PF-35/36；PF-37真实依赖与原owner状态/控制/时效→原合法阶段/触发或条件性替换 | Strategy阶段/计划/触发，Trading原接管及取消；无重叠卖出或独立恢复 |
| PF-32原整单安全保护 | 真实更正/原责任→PF-33显式责任投影及同PF-32内核→PF-37已准备证据+Trading真实原单/授权/当前权限 | Trading原独立安全撤核；不普通quote/solve、不重算原目标、实际执行按 [原PF-32安全撤核](../trading/EXECUTION.md#pf32-safety-cancel)；[TR-13接管](../trading/EXECUTION.md#tr-13) 独立，实际工程待验 |
| 原事实及T-ECON/未知/只读 | 原PF-02/03/TR-03/04/AC-01实际交付、必要影响及回执→后续合法动作PF-37核适用头；普通历史不回算 | 原owner独立原事务；不借verifyCurrent修复、清pending、释放或代发 |

五个公开方法签名保持原P02语义，不增第六项经济输入或第二服务；PF-32显式责任派生为PF-33原用途内C类数据组织，未改原PF-33～36功能正文与验收。纯计算公共值类型、固定价条件空reference及具体公开事务参与按J05-2已认可边界，实际Java依赖/类型、J06/07/08调用与来源尚需验证。不同owner不共享可变实体或私有仓储，不将公开接口一次成功当作全体授权。实际清理/查询/生命周期/三用途时序各保J09/10/P04及全部原技术责任。

### 原责任覆盖和联合自检

| 前置/已认可责任 | J05实际落点 |
| --- | --- |
| J05-PRE-N01～02、PERF-02、SEAM-04 | PF-33/34完整对象/真实空/UNKNOWN、经济及有界集合、两层资金与容量/机会；PF-37完整依赖及原轮初保护 |
| J05-PRE-N03、J05-1-N02、SEAM-01/02 | 原交付/影响、原本笔、PF-14管理证据与J04，PF-37无空窗/原事务，不新增反向依赖 |
| J05-PRE-N04、PERF-03、SEAM-03 | PF-35/36原PF-26～31全部公式/精度/价格用途/最低性及资源，PF-37最终适用性 |
| J05-PRE-N05、J04-N01～03、R09 NOTE-02 | J04原阶段、固定S/H01/H02、PF-32原保护/数量、三类取消独立；PF-33原责任与PF-37核查 |
| J05-PRE-N06、SEAM-05/06、J05-1/2全部NOTE | 原共同短门/本笔例外/未知/时效、原账户/来源/真实执行/生命周期及安全清理继续J06～10与工程验证 |
| V-01～20、X-01～31、B-01～05、N1/N2/N3及SEC | 原完整联合责任及P02历史保持；J05仅新增实际接口级用例，不删除原数学/故障/来源及详细场景，不以文档静态检查当工程执行 |

原P02的ST-47-T11/T12（实际依赖/完整对象）、ST-50-T09（本笔）、ST-41-T10/T11（按J04定向阶段/无空窗）及PF-02-T02、PF-32-T11等原合同与验收仍在，已通过本稿实际接口与对应原职责承接；不改原验收行、不提前正式迁移。J05-1/2原69项验收及完整PF-33～36功能正文逐字保留；本批PF-37新增28项，J05共5功能97验收，全部NOT_EXECUTED。原P03 37功能431验收及原P02 539验收保持；J05累计完成后P03为42功能528验收/14候选HTTP/3组12已编制候选公开Java方法，原PortfolioDecisionInput一组5方法全部完成候选文档合同，不等于实际代码或J06接纳写入接口已定版。 以上是J05当批历史编制状态；实际J06接纳写入合同已在 [Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[Portfolio/CAPITAL pf-38-transaction](CAPITAL.md#pf-38-transaction) 正式定义，原五方法保持，实际代码待验。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="closure"></a>

## 本批自检与开放责任

J05-1 PF-33/34完成两个原公开读取方法，35项候选验收（20+15），累计39功能466验收/14候选HTTP/3组9已编制候选公开Java方法，已获Human认可（实际远端b305fe3d11b7c2469ea1987a8856fa4118af7f72）。J05-2 PF-35/36完成原两个公开纯计算合同、34项候选验收（16+18），累计41功能500验收/14候选HTTP/3组11已编制候选公开Java方法，已获Human认可（实际远端9ae2a60bb867f548da2e44c3af53567f2b4bc5b3）。J05-3 PF-37新增1功能28验收，J05整体5功能97验收，累计42功能528验收/14候选HTTP/3组12已编制候选公开Java方法，原一组五方法全部编制。原431及J05-1/2全部69项验收不改；为P02已提出能力，非新增产品接口。无新增HTTP/SSE/表/独立经济账、后台线程、协调器或公开写入口。原J04不另计功能或验收；原P02 539验收与历史HUMAN_PASS保持，所有工程验收NOT_EXECUTED。

按J05-PRE-N01～06承接原五方法、实际作用域/覆盖、完整对象、有界读取、原责任/无空窗、J04/PF-32/R05及当前性。J05-2已定版原PF-26～31纯计算公开输入输出、价格用途、原有效目标、完整费用/精度/最低性、共享资源及原保护接缝；J05-3已完成verifyCurrent及原五方法设计级纵向衔接，实际执行、真实来源及工程不提前完成。无新增A/B已确认或待选事项；技术证据仍开放。

| 非阻断注意事项 | 实际后续责任 |
| --- | --- |
| J05-1-N01 | 真实一致截面/集合完整性、覆盖及按需分量、批量PG查询/聚合的等价性及资源实际验证；128键仅C类实施初值，不是业务上限或实测。PERF-02/SEAM-04保留。 |
| J05-1-N02 | 原T-ACCEPT责任事实/原T-MERGE与P影响、T-ECON准确投影/回执、源影响及未知无空窗；PF-14管理证据、初始绑定/曾管理历史与J04阶段必须在实际J06调用、J05-3及工程验证。禁止反向依赖或第二状态权威。 |
| J05-1-N03 | PF-32准确原保护读取/计算调用、R05实际条件性替换与独立价格/费用来源仍由J05-2/3、J06/07/08及工程闭合；普通quoteExit不能代整单，不提前关闭B-01/B-03/N1/N2/N3或R09 NOTE-02。 |
| J05-2-N01 | 真实PriceEvidence/固定价推导、条件空签名内语义、原有效目标值类型唯一纯派生/Java依赖及Decimal精确纵向证据仍待J05-3/J06与工程核验；不得伪造市场价或新增第六方法。 |
| J05-2-N02 | 全部实际收费情景/价格域、真实费率/时间/量化、精确最低性、非单调及资源计量待B-01/B-03、J08与实际实现/资源验证；4096非实测。 |
| J05-2-N03 | 原固定S/H01/H02、最终p_order精确复核、PF-32原整单/独立数量和实际计算调用、原当前性/取消与未知边界仍待J05-3/J06/07/08、P04及工程；不以公开纯计算结果授真实许可。 |
| J05-3-N01 | 实际依赖/覆盖/作用范围、原同库事务及允许owner参与、T-PAGE/T-MERGE/T-ECON无空窗、原资源全序与真实短门/时效/COMMIT先后、未知/迟到及多JVM须J06/08、P04与工程证据；原B-02/B-03/B-04/N1/N2/N3不关闭。 |
| J05-3-N02 | 原本笔例外、原机会/容量及两层资金资格、唯一预占/准确消费与影响证据、PF-14管理历史/初始绑定/J04状态原子性、实际有界读取与资源仍待J06、P04及工程纵向验证；targetCapacity=0开放。 |
| J05-3-N03 | PF-33显式原保护投影及PF-32内部计算、原价格类型/固定S/H01/H02、独立数量/真实可比费、取消实际授权及真实调用/来源仍待J06/07/08与工程；J09/10安全留存/查询、P04模拟及正式迁移覆盖保持。若实际可靠调用证据不足保护相关路径并报告，不新增第六方法。 |

J05-1/2-N01～03均已获Human认可并保持全部待验；J05-3及J05整体联合静态自检PASS_WITH_NOTES、J05-3-N01～03待Human认可，非Codex独立审核。R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、J01～J04全部成果、原431项验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM、OPT、S03～S09/MIG及全部原技术待验保持；targetCapacity=0原规则核对开放。未执行Java、PG、真实Binance/账户、故障、性能或模拟测试。不自动启动J06、Codex、正式迁移、P04、代码或真实账户操作。 以上是J05当批历史NOTE及授权状态，后续设计迁移和验收已完成；现行原整单及固定S执行/撤核、真实来源获取及容量值域见 [Portfolio/ECONOMICS pf-32](ECONOMICS.md#pf-32)、[Trading/EXECUTION pf32-safety-cancel](../trading/EXECUTION.md#pf32-safety-cancel)、[Trading/EXECUTION tr-13](../trading/EXECUTION.md#tr-13)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Portfolio/POSITION j09-a01-capacity](POSITION.md#j09-a01-capacity)。全部原实际工程待验保持。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)
